.class public final synthetic Lgeg;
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
    iput p2, p0, Lgeg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgeg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lgeg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Lxaf;

    .line 11
    .line 12
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 13
    .line 14
    sget-object v0, Lpiq;->a:Lxhg;

    .line 15
    .line 16
    new-instance v0, Loni;

    .line 17
    .line 18
    invoke-direct {v0, p1, v1}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0, v0}, Lwcs;->at(Ljava/lang/Iterable;Lwrm;)Ljava/lang/Iterable;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    return-object p1

    .line 30
    :pswitch_0
    check-cast p1, Lpho;

    .line 31
    .line 32
    sget-object v0, Lpiq;->a:Lxhg;

    .line 33
    .line 34
    if-eqz p1, :cond_0

    .line 35
    .line 36
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    return-object p1

    .line 41
    :cond_0
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 42
    .line 43
    new-instance p1, Ljava/lang/NullPointerException;

    .line 44
    .line 45
    new-instance v0, Ljava/lang/StringBuilder;

    .line 46
    .line 47
    const-string v1, "The default entry of default language "

    .line 48
    .line 49
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    check-cast p0, Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    const-string p0, "is null"

    .line 58
    .line 59
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-direct {p1, p0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p1

    .line 70
    :pswitch_1
    check-cast p1, Lwze;

    .line 71
    .line 72
    if-eqz p1, :cond_13

    .line 73
    .line 74
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-virtual {p1, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    move-object p1, p0

    .line 81
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 82
    .line 83
    return-object p1

    .line 84
    :pswitch_2
    sget-object v0, Lorm;->a:Lxhg;

    .line 85
    .line 86
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 87
    .line 88
    invoke-interface {p0, p1}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-eqz p0, :cond_19

    .line 93
    .line 94
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 95
    .line 96
    const-string p1, "result is invalid"

    .line 97
    .line 98
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    throw p0

    .line 102
    :pswitch_3
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Lodv;

    .line 105
    .line 106
    iget-object v5, p0, Lodv;->c:Loef;

    .line 107
    .line 108
    check-cast p1, Loei;

    .line 109
    .line 110
    invoke-virtual {v5}, Loef;->a()Landroid/content/SharedPreferences;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    const-string v6, "emoji_variant_global_prefs"

    .line 115
    .line 116
    const-string v7, ""

    .line 117
    .line 118
    invoke-interface {v0, v6, v7}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    :try_start_0
    sget-object v0, Lxnn;->d:Lxnn;

    .line 123
    .line 124
    invoke-virtual {v0, v6}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-static {}, Laawt;->a()Laawt;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    sget-object v8, Loei;->a:Loei;

    .line 133
    .line 134
    array-length v9, v0

    .line 135
    invoke-static {v8, v0, v4, v9, v7}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 140
    .line 141
    .line 142
    check-cast v0, Loei;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 143
    .line 144
    move-object v2, v0

    .line 145
    goto :goto_1

    .line 146
    :catch_0
    move-exception v0

    .line 147
    goto :goto_0

    .line 148
    :catch_1
    move-exception v0

    .line 149
    :goto_0
    move-object v13, v0

    .line 150
    sget-object v0, Loef;->a:Lxhg;

    .line 151
    .line 152
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object v7

    .line 156
    const-string v8, "Unable to parse the retrieved backup proto"

    .line 157
    .line 158
    const-string v9, "com/google/android/libraries/inputmethod/emoji/data/EmojiVariantPreferencesBackupHelper"

    .line 159
    .line 160
    const-string v10, "retrieveBackupForGlobalPreference"

    .line 161
    .line 162
    const/16 v11, 0x64

    .line 163
    .line 164
    const-string v12, "EmojiVariantPreferencesBackupHelper.java"

    .line 165
    .line 166
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 167
    .line 168
    .line 169
    :goto_1
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    if-nez v0, :cond_1

    .line 174
    .line 175
    iget-object v0, v5, Loef;->e:Lqhw;

    .line 176
    .line 177
    sget-object v5, Loeh;->a:Loeh;

    .line 178
    .line 179
    const/4 v6, 0x3

    .line 180
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 181
    .line 182
    .line 183
    move-result-object v6

    .line 184
    new-array v7, v3, [Ljava/lang/Object;

    .line 185
    .line 186
    aput-object v6, v7, v4

    .line 187
    .line 188
    invoke-interface {v0, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    :cond_1
    new-instance v0, Ljava/util/HashMap;

    .line 192
    .line 193
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 194
    .line 195
    .line 196
    sget-object v5, Loef;->d:Lomh;

    .line 197
    .line 198
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v5

    .line 202
    check-cast v5, Ljava/lang/Boolean;

    .line 203
    .line 204
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 205
    .line 206
    .line 207
    move-result v5

    .line 208
    if-eqz v5, :cond_3

    .line 209
    .line 210
    if-eqz v2, :cond_3

    .line 211
    .line 212
    iget-object v4, v2, Loei;->c:Loer;

    .line 213
    .line 214
    if-nez v4, :cond_2

    .line 215
    .line 216
    sget-object v4, Loer;->a:Loer;

    .line 217
    .line 218
    :cond_2
    iget-object v4, v4, Loer;->b:Laaxu;

    .line 219
    .line 220
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    invoke-static {v4}, Lodv;->c(Lwyx;)I

    .line 225
    .line 226
    .line 227
    move-result v5

    .line 228
    invoke-static {v4}, Lodv;->b(Lwyx;)I

    .line 229
    .line 230
    .line 231
    move-result v4

    .line 232
    iget-object v2, v2, Loei;->d:Laayf;

    .line 233
    .line 234
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    invoke-interface {v0, v2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 239
    .line 240
    .line 241
    move v2, v4

    .line 242
    move v4, v5

    .line 243
    goto :goto_2

    .line 244
    :cond_3
    move v2, v4

    .line 245
    :goto_2
    iget-object v5, p1, Loei;->c:Loer;

    .line 246
    .line 247
    if-nez v5, :cond_4

    .line 248
    .line 249
    sget-object v5, Loer;->a:Loer;

    .line 250
    .line 251
    :cond_4
    iget-object v5, v5, Loer;->b:Laaxu;

    .line 252
    .line 253
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 254
    .line 255
    .line 256
    move-result-object v5

    .line 257
    invoke-static {v5}, Lodv;->c(Lwyx;)I

    .line 258
    .line 259
    .line 260
    move-result v6

    .line 261
    if-eqz v6, :cond_5

    .line 262
    .line 263
    move v4, v6

    .line 264
    :cond_5
    invoke-static {v5}, Lodv;->b(Lwyx;)I

    .line 265
    .line 266
    .line 267
    move-result v5

    .line 268
    if-eqz v5, :cond_6

    .line 269
    .line 270
    move v2, v5

    .line 271
    :cond_6
    iget-object v5, p1, Loei;->d:Laayf;

    .line 272
    .line 273
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 274
    .line 275
    .line 276
    move-result-object v5

    .line 277
    invoke-interface {v0, v5}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 278
    .line 279
    .line 280
    sget-object v5, Loer;->a:Loer;

    .line 281
    .line 282
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object v5

    .line 286
    if-eqz v4, :cond_7

    .line 287
    .line 288
    sget-object v6, Loeq;->a:Loeq;

    .line 289
    .line 290
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 291
    .line 292
    .line 293
    move-result-object v6

    .line 294
    invoke-virtual {v6}, Laawz;->O()V

    .line 295
    .line 296
    .line 297
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast v7, Loeq;

    .line 300
    .line 301
    add-int/lit8 v4, v4, -0x1

    .line 302
    .line 303
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    iput-object v4, v7, Loeq;->c:Ljava/lang/Object;

    .line 308
    .line 309
    iput v3, v7, Loeq;->b:I

    .line 310
    .line 311
    invoke-virtual {v5, v6}, Laawz;->bT(Laawz;)V

    .line 312
    .line 313
    .line 314
    :cond_7
    if-eqz v2, :cond_8

    .line 315
    .line 316
    sget-object v4, Loeq;->a:Loeq;

    .line 317
    .line 318
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 319
    .line 320
    .line 321
    move-result-object v4

    .line 322
    invoke-virtual {v4}, Laawz;->O()V

    .line 323
    .line 324
    .line 325
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 326
    .line 327
    check-cast v6, Loeq;

    .line 328
    .line 329
    add-int/lit8 v2, v2, -0x1

    .line 330
    .line 331
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    iput-object v2, v6, Loeq;->c:Ljava/lang/Object;

    .line 336
    .line 337
    iput v1, v6, Loeq;->b:I

    .line 338
    .line 339
    invoke-virtual {v5, v4}, Laawz;->bT(Laawz;)V

    .line 340
    .line 341
    .line 342
    :cond_8
    sget-object v1, Loei;->a:Loei;

    .line 343
    .line 344
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 349
    .line 350
    .line 351
    move-result-object v2

    .line 352
    check-cast v2, Loer;

    .line 353
    .line 354
    invoke-virtual {v1}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 358
    .line 359
    check-cast v4, Loei;

    .line 360
    .line 361
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    iput-object v2, v4, Loei;->c:Loer;

    .line 365
    .line 366
    iget v2, v4, Loei;->b:I

    .line 367
    .line 368
    or-int/2addr v2, v3

    .line 369
    iput v2, v4, Loei;->b:I

    .line 370
    .line 371
    invoke-virtual {v1, v0}, Laawz;->aw(Ljava/util/Map;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    check-cast v0, Loei;

    .line 379
    .line 380
    invoke-virtual {v0, p1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 381
    .line 382
    .line 383
    move-result p1

    .line 384
    if-nez p1, :cond_11

    .line 385
    .line 386
    invoke-virtual {p0, v0}, Lodv;->a(Loei;)V

    .line 387
    .line 388
    .line 389
    goto/16 :goto_4

    .line 390
    .line 391
    :pswitch_4
    check-cast p1, Lodd;

    .line 392
    .line 393
    sget-object p0, Lodd;->a:Lodd;

    .line 394
    .line 395
    invoke-virtual {p0, p1}, Laaxe;->o(Laaxe;)Laawz;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    iget-object p1, p1, Lodd;->b:Laayf;

    .line 404
    .line 405
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 406
    .line 407
    .line 408
    move-result-object p1

    .line 409
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 410
    .line 411
    .line 412
    move-result-object p1

    .line 413
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 414
    .line 415
    .line 416
    move-result-object p1

    .line 417
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 418
    .line 419
    .line 420
    move-result v1

    .line 421
    if-eqz v1, :cond_b

    .line 422
    .line 423
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    check-cast v1, Ljava/util/Map$Entry;

    .line 428
    .line 429
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v2

    .line 433
    check-cast v2, Lodc;

    .line 434
    .line 435
    iget-object v2, v2, Lodc;->e:Laazg;

    .line 436
    .line 437
    if-nez v2, :cond_9

    .line 438
    .line 439
    sget-object v2, Laazg;->a:Laazg;

    .line 440
    .line 441
    :cond_9
    sget-object v3, Locn;->c:Laazg;

    .line 442
    .line 443
    invoke-virtual {v2, v3}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 444
    .line 445
    .line 446
    move-result v3

    .line 447
    if-nez v3, :cond_a

    .line 448
    .line 449
    invoke-static {v2}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 450
    .line 451
    .line 452
    move-result-object v2

    .line 453
    invoke-virtual {v0, v2}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 454
    .line 455
    .line 456
    move-result v2

    .line 457
    if-eqz v2, :cond_a

    .line 458
    .line 459
    sget-object v2, Locn;->a:Lxhg;

    .line 460
    .line 461
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    check-cast v2, Lxhd;

    .line 466
    .line 467
    const-string v3, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageDataStore"

    .line 468
    .line 469
    const-string v4, "removeOutdatedDynamicLanguages"

    .line 470
    .line 471
    const/16 v5, 0x7c

    .line 472
    .line 473
    const-string v6, "DynamicLanguageDataStore.java"

    .line 474
    .line 475
    invoke-interface {v2, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 476
    .line 477
    .line 478
    move-result-object v2

    .line 479
    check-cast v2, Lxhd;

    .line 480
    .line 481
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object v3

    .line 485
    const-string v4, "Remove outdated dynamic language: %s"

    .line 486
    .line 487
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 488
    .line 489
    .line 490
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    move-result-object v1

    .line 494
    check-cast v1, Ljava/lang/String;

    .line 495
    .line 496
    invoke-virtual {p0, v1}, Laawz;->au(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    :cond_a
    goto :goto_3

    .line 500
    :cond_b
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 501
    .line 502
    .line 503
    move-result-object p0

    .line 504
    move-object p1, p0

    .line 505
    check-cast p1, Lodd;

    .line 506
    .line 507
    return-object p1

    .line 508
    :pswitch_5
    check-cast p1, Lwyx;

    .line 509
    .line 510
    sget-object v0, Lnva;->a:Lxhg;

    .line 511
    .line 512
    invoke-virtual {p1}, Lwyx;->size()I

    .line 513
    .line 514
    .line 515
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 516
    .line 517
    .line 518
    move-result-object p1

    .line 519
    new-instance v0, Lmon;

    .line 520
    .line 521
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 522
    .line 523
    const/16 v1, 0xa

    .line 524
    .line 525
    invoke-direct {v0, p0, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 526
    .line 527
    .line 528
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 533
    .line 534
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    move-result-object p0

    .line 538
    move-object p1, p0

    .line 539
    check-cast p1, Lwyx;

    .line 540
    .line 541
    return-object p1

    .line 542
    :pswitch_6
    check-cast p1, Ljava/lang/Boolean;

    .line 543
    .line 544
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 545
    .line 546
    check-cast p0, Lnun;

    .line 547
    .line 548
    iget-object p1, p0, Lnun;->a:Lnue;

    .line 549
    .line 550
    if-nez p1, :cond_19

    .line 551
    .line 552
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 553
    .line 554
    const-string p1, "No database is ready to use."

    .line 555
    .line 556
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    throw p0

    .line 560
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 561
    .line 562
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 563
    .line 564
    check-cast p0, Lnun;

    .line 565
    .line 566
    iget-object p0, p0, Lnun;->a:Lnue;

    .line 567
    .line 568
    if-nez p0, :cond_c

    .line 569
    .line 570
    move v3, v4

    .line 571
    :cond_c
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 572
    .line 573
    .line 574
    move-result-object p1

    .line 575
    return-object p1

    .line 576
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 577
    .line 578
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 579
    .line 580
    .line 581
    move-result p1

    .line 582
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 583
    .line 584
    check-cast p0, Lntg;

    .line 585
    .line 586
    if-eqz p1, :cond_d

    .line 587
    .line 588
    iget-object p1, p0, Lntg;->a:Lntb;

    .line 589
    .line 590
    return-object p1

    .line 591
    :cond_d
    invoke-virtual {p0}, Lntg;->a()Lntb;

    .line 592
    .line 593
    .line 594
    move-result-object p1

    .line 595
    return-object p1

    .line 596
    :pswitch_9
    check-cast p1, Lmvd;

    .line 597
    .line 598
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 599
    .line 600
    check-cast p0, Lmtx;

    .line 601
    .line 602
    invoke-virtual {p0, p1}, Lmtx;->hC(Lmvd;)Z

    .line 603
    .line 604
    .line 605
    move-result p0

    .line 606
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 607
    .line 608
    .line 609
    move-result-object p1

    .line 610
    return-object p1

    .line 611
    :pswitch_a
    check-cast p1, Llfx;

    .line 612
    .line 613
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 614
    .line 615
    sget-object v0, Llgz;->a:Llgz;

    .line 616
    .line 617
    check-cast p0, Llhh;

    .line 618
    .line 619
    invoke-virtual {p0, p1, v0}, Llhh;->a(Llfx;Llgz;)Lmgt;

    .line 620
    .line 621
    .line 622
    move-result-object p1

    .line 623
    return-object p1

    .line 624
    :pswitch_b
    check-cast p1, Llgg;

    .line 625
    .line 626
    if-eqz p1, :cond_13

    .line 627
    .line 628
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 629
    .line 630
    check-cast p0, Llfx;

    .line 631
    .line 632
    iget-object p0, p0, Llfx;->m:Laaxb;

    .line 633
    .line 634
    iget-object v0, p0, Laaxb;->b:Laaxe;

    .line 635
    .line 636
    check-cast v0, Labpv;

    .line 637
    .line 638
    iget-object v0, v0, Labpv;->k:Labpw;

    .line 639
    .line 640
    if-nez v0, :cond_e

    .line 641
    .line 642
    sget-object v0, Labpw;->a:Labpw;

    .line 643
    .line 644
    :cond_e
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 645
    .line 646
    .line 647
    move-result-object v0

    .line 648
    check-cast v0, Laaxb;

    .line 649
    .line 650
    iget-object v1, p0, Laaxb;->b:Laaxe;

    .line 651
    .line 652
    check-cast v1, Labpv;

    .line 653
    .line 654
    iget-object v1, v1, Labpv;->k:Labpw;

    .line 655
    .line 656
    if-nez v1, :cond_f

    .line 657
    .line 658
    sget-object v1, Labpw;->a:Labpw;

    .line 659
    .line 660
    :cond_f
    iget-object v1, v1, Labpw;->e:Lyze;

    .line 661
    .line 662
    if-nez v1, :cond_10

    .line 663
    .line 664
    sget-object v1, Lyze;->a:Lyze;

    .line 665
    .line 666
    :cond_10
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 667
    .line 668
    .line 669
    move-result-object v1

    .line 670
    invoke-virtual {p1}, Llgg;->b()Ljava/lang/String;

    .line 671
    .line 672
    .line 673
    move-result-object v4

    .line 674
    invoke-virtual {v1}, Laawz;->O()V

    .line 675
    .line 676
    .line 677
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 678
    .line 679
    check-cast v5, Lyze;

    .line 680
    .line 681
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 682
    .line 683
    .line 684
    iput-object v4, v5, Lyze;->c:Ljava/lang/String;

    .line 685
    .line 686
    invoke-virtual {p1}, Llgg;->a()Lyzd;

    .line 687
    .line 688
    .line 689
    move-result-object p1

    .line 690
    invoke-virtual {v1}, Laawz;->O()V

    .line 691
    .line 692
    .line 693
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 694
    .line 695
    check-cast v4, Lyze;

    .line 696
    .line 697
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 698
    .line 699
    .line 700
    iput-object p1, v4, Lyze;->d:Lyzd;

    .line 701
    .line 702
    iget p1, v4, Lyze;->b:I

    .line 703
    .line 704
    or-int/2addr p1, v3

    .line 705
    iput p1, v4, Lyze;->b:I

    .line 706
    .line 707
    invoke-virtual {v0}, Laawz;->O()V

    .line 708
    .line 709
    .line 710
    iget-object p1, v0, Laaxb;->b:Laaxe;

    .line 711
    .line 712
    check-cast p1, Labpw;

    .line 713
    .line 714
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 715
    .line 716
    .line 717
    move-result-object v1

    .line 718
    check-cast v1, Lyze;

    .line 719
    .line 720
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 721
    .line 722
    .line 723
    iput-object v1, p1, Labpw;->e:Lyze;

    .line 724
    .line 725
    iget v1, p1, Labpw;->b:I

    .line 726
    .line 727
    or-int/lit8 v1, v1, 0x4

    .line 728
    .line 729
    iput v1, p1, Labpw;->b:I

    .line 730
    .line 731
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 732
    .line 733
    .line 734
    move-result-object p1

    .line 735
    check-cast p1, Labpw;

    .line 736
    .line 737
    invoke-virtual {p0}, Laawz;->O()V

    .line 738
    .line 739
    .line 740
    iget-object p0, p0, Laaxb;->b:Laaxe;

    .line 741
    .line 742
    check-cast p0, Labpv;

    .line 743
    .line 744
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 745
    .line 746
    .line 747
    iput-object p1, p0, Labpv;->k:Labpw;

    .line 748
    .line 749
    iget p1, p0, Labpv;->b:I

    .line 750
    .line 751
    const/high16 v0, 0x10000000

    .line 752
    .line 753
    or-int/2addr p1, v0

    .line 754
    iput p1, p0, Labpv;->b:I

    .line 755
    .line 756
    goto :goto_5

    .line 757
    :pswitch_c
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 760
    .line 761
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 762
    .line 763
    .line 764
    move-result-object v0

    .line 765
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    if-eqz p1, :cond_12

    .line 769
    .line 770
    new-instance v0, Lheh;

    .line 771
    .line 772
    move-object v1, p0

    .line 773
    check-cast v1, Lhec;

    .line 774
    .line 775
    iget-object v1, v1, Lhec;->c:Landroid/content/Context;

    .line 776
    .line 777
    invoke-static {p1}, Lhec;->F(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 778
    .line 779
    .line 780
    move-result-object v2

    .line 781
    invoke-direct {v0, v1, p0, p1, v2}, Lheh;-><init>(Landroid/content/Context;Lheg;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 782
    .line 783
    .line 784
    :cond_11
    :goto_4
    move-object p1, v0

    .line 785
    return-object p1

    .line 786
    :cond_12
    sget-object p0, Lhec;->b:Lxhg;

    .line 787
    .line 788
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 789
    .line 790
    .line 791
    move-result-object p0

    .line 792
    check-cast p0, Lxhd;

    .line 793
    .line 794
    const-string p1, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 795
    .line 796
    const-string v0, "createKeyboardGroupManagerListenableFuture"

    .line 797
    .line 798
    const/16 v1, 0xa6

    .line 799
    .line 800
    const-string v3, "AbstractOpenableExtension.java"

    .line 801
    .line 802
    invoke-interface {p0, p1, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 803
    .line 804
    .line 805
    move-result-object p0

    .line 806
    check-cast p0, Lxhd;

    .line 807
    .line 808
    const-string p1, " keyboardGroupDef is null"

    .line 809
    .line 810
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    :cond_13
    :goto_5
    move-object p1, v2

    .line 814
    return-object p1

    .line 815
    :pswitch_d
    check-cast p1, Ljava/util/List;

    .line 816
    .line 817
    new-instance v0, Ljava/util/HashSet;

    .line 818
    .line 819
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 820
    .line 821
    .line 822
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 823
    .line 824
    .line 825
    move-result-object p1

    .line 826
    :goto_6
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 827
    .line 828
    .line 829
    move-result v1

    .line 830
    if-eqz v1, :cond_15

    .line 831
    .line 832
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 833
    .line 834
    .line 835
    move-result-object v1

    .line 836
    check-cast v1, Lwyx;

    .line 837
    .line 838
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 839
    .line 840
    .line 841
    move-result v2

    .line 842
    move v3, v4

    .line 843
    :goto_7
    if-ge v3, v2, :cond_14

    .line 844
    .line 845
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 846
    .line 847
    .line 848
    move-result-object v5

    .line 849
    check-cast v5, Loea;

    .line 850
    .line 851
    iget-object v5, v5, Loea;->a:Ljava/lang/String;

    .line 852
    .line 853
    invoke-interface {v0, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 854
    .line 855
    .line 856
    add-int/lit8 v3, v3, 0x1

    .line 857
    .line 858
    goto :goto_7

    .line 859
    :cond_14
    goto :goto_6

    .line 860
    :cond_15
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 861
    .line 862
    new-instance p1, Ljava/util/HashSet;

    .line 863
    .line 864
    invoke-direct {p1}, Ljava/util/HashSet;-><init>()V

    .line 865
    .line 866
    .line 867
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 868
    .line 869
    .line 870
    move-result-object p0

    .line 871
    :goto_8
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 872
    .line 873
    .line 874
    move-result v1

    .line 875
    if-eqz v1, :cond_19

    .line 876
    .line 877
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 878
    .line 879
    .line 880
    move-result-object v1

    .line 881
    check-cast v1, Ljava/lang/String;

    .line 882
    .line 883
    invoke-interface {v0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 884
    .line 885
    .line 886
    move-result v2

    .line 887
    if-eqz v2, :cond_16

    .line 888
    .line 889
    invoke-interface {p1, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 890
    .line 891
    .line 892
    :cond_16
    goto :goto_8

    .line 893
    :pswitch_e
    check-cast p1, Lwyx;

    .line 894
    .line 895
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 896
    .line 897
    sget v0, Lgkw;->c:I

    .line 898
    .line 899
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 900
    .line 901
    .line 902
    move-result-object p1

    .line 903
    invoke-static {p1, p0}, Lxku;->m(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 904
    .line 905
    .line 906
    move-result-object p0

    .line 907
    invoke-virtual {p0}, Lxeu;->f()Lxaf;

    .line 908
    .line 909
    .line 910
    move-result-object p1

    .line 911
    return-object p1

    .line 912
    :pswitch_f
    check-cast p1, Lwze;

    .line 913
    .line 914
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 915
    .line 916
    sget v0, Lgkw;->c:I

    .line 917
    .line 918
    invoke-virtual {p1}, Lwze;->f()Lxaf;

    .line 919
    .line 920
    .line 921
    move-result-object p1

    .line 922
    invoke-static {p1, p0}, Lxku;->m(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 923
    .line 924
    .line 925
    move-result-object p0

    .line 926
    invoke-virtual {p0}, Lxeu;->f()Lxaf;

    .line 927
    .line 928
    .line 929
    move-result-object p1

    .line 930
    return-object p1

    .line 931
    :pswitch_10
    check-cast p1, Ljava/util/List;

    .line 932
    .line 933
    sget-object v0, Lgey;->a:Lomh;

    .line 934
    .line 935
    invoke-static {}, Luhz;->f()Luhy;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    const-string v1, "delight"

    .line 940
    .line 941
    invoke-virtual {v0, v1}, Luhy;->e(Ljava/lang/String;)V

    .line 942
    .line 943
    .line 944
    invoke-virtual {v0, v3}, Luhy;->f(I)V

    .line 945
    .line 946
    .line 947
    :goto_9
    iget-object v1, p0, Lgeg;->a:Ljava/lang/Object;

    .line 948
    .line 949
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 950
    .line 951
    .line 952
    move-result v2

    .line 953
    if-ge v4, v2, :cond_17

    .line 954
    .line 955
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 956
    .line 957
    .line 958
    move-result-object v1

    .line 959
    check-cast v1, Ljava/util/Locale;

    .line 960
    .line 961
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 962
    .line 963
    .line 964
    move-result-object v2

    .line 965
    check-cast v2, Ljava/lang/Long;

    .line 966
    .line 967
    invoke-static {}, Lulo;->p()Luln;

    .line 968
    .line 969
    .line 970
    move-result-object v3

    .line 971
    invoke-virtual {v1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 972
    .line 973
    .line 974
    move-result-object v5

    .line 975
    invoke-virtual {v3, v5}, Luln;->l(Ljava/lang/String;)V

    .line 976
    .line 977
    .line 978
    const-string v5, "delight"

    .line 979
    .line 980
    invoke-virtual {v3, v5}, Luln;->m(Ljava/lang/String;)V

    .line 981
    .line 982
    .line 983
    invoke-virtual {v1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 984
    .line 985
    .line 986
    move-result-object v5

    .line 987
    const-string v6, "language"

    .line 988
    .line 989
    invoke-virtual {v3, v6, v5}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 990
    .line 991
    .line 992
    invoke-virtual {v1}, Ljava/util/Locale;->getCountry()Ljava/lang/String;

    .line 993
    .line 994
    .line 995
    move-result-object v1

    .line 996
    const-string v5, "country"

    .line 997
    .line 998
    invoke-virtual {v3, v5, v1}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 999
    .line 1000
    .line 1001
    const-string v1, "version"

    .line 1002
    .line 1003
    invoke-virtual {v3, v1, v2}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1004
    .line 1005
    .line 1006
    invoke-virtual {v3}, Luln;->a()Lulo;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v1

    .line 1010
    invoke-virtual {v0, v1}, Luhy;->b(Lulo;)V

    .line 1011
    .line 1012
    .line 1013
    add-int/lit8 v4, v4, 0x1

    .line 1014
    .line 1015
    goto :goto_9

    .line 1016
    :cond_17
    invoke-virtual {v0}, Luhy;->a()Luhz;

    .line 1017
    .line 1018
    .line 1019
    move-result-object p1

    .line 1020
    goto :goto_b

    .line 1021
    :pswitch_11
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 1022
    .line 1023
    check-cast p0, Lgeh;

    .line 1024
    .line 1025
    iget-object p0, p0, Lgeh;->a:Landroid/content/Context;

    .line 1026
    .line 1027
    check-cast p1, Lfyv;

    .line 1028
    .line 1029
    const-string v0, "delight_overrides"

    .line 1030
    .line 1031
    invoke-static {p0, p1, v0}, Lccz;->T(Landroid/content/Context;Lfyv;Ljava/lang/String;)V

    .line 1032
    .line 1033
    .line 1034
    goto :goto_b

    .line 1035
    :pswitch_12
    check-cast p1, Lfyv;

    .line 1036
    .line 1037
    iget-object v1, p0, Lgeg;->a:Ljava/lang/Object;

    .line 1038
    .line 1039
    monitor-enter v1

    .line 1040
    :try_start_1
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 1041
    .line 1042
    .line 1043
    move-result p0

    .line 1044
    if-nez p0, :cond_18

    .line 1045
    .line 1046
    invoke-virtual {p1}, Lfyv;->b()Lfyv;

    .line 1047
    .line 1048
    .line 1049
    move-result-object p0

    .line 1050
    move-object v0, v1

    .line 1051
    check-cast v0, Lfxw;

    .line 1052
    .line 1053
    iput-object p0, v0, Lfxw;->h:Lfyv;

    .line 1054
    .line 1055
    :cond_18
    monitor-exit v1

    .line 1056
    goto :goto_b

    .line 1057
    :goto_a
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1058
    throw p0

    .line 1059
    :catchall_0
    move-exception v0

    .line 1060
    move-object p0, v0

    .line 1061
    goto :goto_a

    .line 1062
    :pswitch_13
    iget-object p0, p0, Lgeg;->a:Ljava/lang/Object;

    .line 1063
    .line 1064
    check-cast p0, Lgeh;

    .line 1065
    .line 1066
    iget-object p0, p0, Lgeh;->a:Landroid/content/Context;

    .line 1067
    .line 1068
    check-cast p1, Lfyv;

    .line 1069
    .line 1070
    const-string v0, "bundled_delight"

    .line 1071
    .line 1072
    invoke-static {p0, p1, v0}, Lccz;->T(Landroid/content/Context;Lfyv;Ljava/lang/String;)V

    .line 1073
    .line 1074
    .line 1075
    :cond_19
    :goto_b
    return-object p1

    .line 1076
    nop

    .line 1077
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
