.class public final synthetic Lgae;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILjava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lgae;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lgae;->a:I

    .line 7
    .line 8
    iput-object p2, p0, Lgae;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lgae;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lgae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgae;->b:Ljava/lang/Object;

    iput p2, p0, Lgae;->a:I

    iput-object p3, p0, Lgae;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 14
    iput p4, p0, Lgae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgae;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgae;->c:Ljava/lang/Object;

    iput p3, p0, Lgae;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Llbi;Llaw;II)V
    .locals 0

    .line 15
    iput p4, p0, Lgae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgae;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgae;->b:Ljava/lang/Object;

    iput p3, p0, Lgae;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Lubo;ILubd;I)V
    .locals 0

    .line 16
    iput p4, p0, Lgae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgae;->c:Ljava/lang/Object;

    iput p2, p0, Lgae;->a:I

    iput-object p3, p0, Lgae;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    iget v0, p0, Lgae;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xb

    .line 5
    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    check-cast p1, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_11

    .line 20
    .line 21
    iget-object p1, p0, Lgae;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget v0, p0, Lgae;->a:I

    .line 24
    .line 25
    iget-object p0, p0, Lgae;->c:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {v0}, Lubd;->a(I)Lubd;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast p0, Lubo;

    .line 32
    .line 33
    iget-object v2, p0, Lubo;->a:Landroid/content/Context;

    .line 34
    .line 35
    invoke-static {v2, v1}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 36
    .line 37
    .line 38
    check-cast p1, Lubd;

    .line 39
    .line 40
    add-int/2addr v0, v6

    .line 41
    invoke-virtual {p0, p1, v0}, Lubo;->b(Lubd;I)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0

    .line 46
    :pswitch_0
    check-cast p1, Lwyx;

    .line 47
    .line 48
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    new-instance v0, Lmrx;

    .line 53
    .line 54
    const/16 v1, 0x14

    .line 55
    .line 56
    invoke-direct {v0, v1}, Lmrx;-><init>(I)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 64
    .line 65
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast p1, Lwyx;

    .line 70
    .line 71
    invoke-virtual {p1}, Lwyx;->size()I

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    iget v1, p0, Lgae;->a:I

    .line 76
    .line 77
    if-lt v0, v1, :cond_0

    .line 78
    .line 79
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0

    .line 84
    :cond_0
    iget-object v0, p0, Lgae;->c:Ljava/lang/Object;

    .line 85
    .line 86
    iget-object p0, p0, Lgae;->b:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v0, Lwyx;

    .line 89
    .line 90
    invoke-virtual {v0}, Lwyx;->size()I

    .line 91
    .line 92
    .line 93
    move-result v3

    .line 94
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    invoke-virtual {v0, v5, v3}, Lwyx;->c(II)Lwyx;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-static {p0, v0, v6, v1}, Lnvg;->a(Lntb;Lwyx;ZI)Lorm;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    new-instance v0, Ljsf;

    .line 107
    .line 108
    invoke-direct {v0, p1, v1, v2}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 109
    .line 110
    .line 111
    sget-object p1, Lnqi;->b:Lnqi;

    .line 112
    .line 113
    invoke-virtual {p0, v0, p1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    return-object p0

    .line 118
    :pswitch_1
    iget-object v0, p0, Lgae;->c:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast p1, Lnue;

    .line 121
    .line 122
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    new-instance v4, Lncd;

    .line 127
    .line 128
    invoke-direct {v4, v3}, Lncd;-><init>(I)V

    .line 129
    .line 130
    .line 131
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 136
    .line 137
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    check-cast v1, Lwyx;

    .line 142
    .line 143
    invoke-virtual {v1}, Lwyx;->size()I

    .line 144
    .line 145
    .line 146
    move-result v4

    .line 147
    check-cast v0, Lwyx;

    .line 148
    .line 149
    invoke-virtual {v0}, Lwyx;->size()I

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-eq v4, v0, :cond_1

    .line 154
    .line 155
    sget-object v0, Lnva;->a:Lxhg;

    .line 156
    .line 157
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Lxhd;

    .line 162
    .line 163
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/SqliteContentFetcher"

    .line 164
    .line 165
    const-string v7, "fetchContentForMixedEmojisInternal"

    .line 166
    .line 167
    const/16 v8, 0xcc

    .line 168
    .line 169
    const-string v9, "SqliteContentFetcher.java"

    .line 170
    .line 171
    invoke-interface {v0, v4, v7, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    check-cast v0, Lxhd;

    .line 176
    .line 177
    const-string v4, "The mixed emoji list contains invalid mixed emoji"

    .line 178
    .line 179
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    :cond_1
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    new-instance v1, Lmon;

    .line 187
    .line 188
    invoke-direct {v1, p1, v2}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 189
    .line 190
    .line 191
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    new-instance v1, Lnuz;

    .line 196
    .line 197
    invoke-direct {v1, v5}, Lnuz;-><init>(I)V

    .line 198
    .line 199
    .line 200
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    new-instance v1, Lmrx;

    .line 205
    .line 206
    const/16 v2, 0x12

    .line 207
    .line 208
    invoke-direct {v1, v2}, Lmrx;-><init>(I)V

    .line 209
    .line 210
    .line 211
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    new-instance v1, Lmrx;

    .line 216
    .line 217
    const/16 v2, 0x13

    .line 218
    .line 219
    invoke-direct {v1, v2}, Lmrx;-><init>(I)V

    .line 220
    .line 221
    .line 222
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-interface {v0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    check-cast v0, Lwyx;

    .line 235
    .line 236
    iget-object p1, p1, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 237
    .line 238
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 239
    .line 240
    .line 241
    move-result-object v8

    .line 242
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 243
    .line 244
    .line 245
    move-result p1

    .line 246
    if-eqz p1, :cond_2

    .line 247
    .line 248
    sget-object p1, Lxed;->a:Lwyx;

    .line 249
    .line 250
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    goto/16 :goto_3

    .line 255
    .line 256
    :cond_2
    new-instance p1, Ljava/util/ArrayList;

    .line 257
    .line 258
    invoke-virtual {v0}, Lwyx;->size()I

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    invoke-direct {p1, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 263
    .line 264
    .line 265
    new-instance v1, Ljava/util/ArrayList;

    .line 266
    .line 267
    invoke-virtual {v0}, Lwyx;->size()I

    .line 268
    .line 269
    .line 270
    move-result v2

    .line 271
    shl-int/2addr v2, v6

    .line 272
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 273
    .line 274
    .line 275
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    move v3, v5

    .line 280
    :goto_0
    if-ge v3, v2, :cond_3

    .line 281
    .line 282
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    check-cast v4, Landroid/util/Pair;

    .line 287
    .line 288
    const-string v6, "(emoji_1 = ? AND emoji_2 = ?)"

    .line 289
    .line 290
    invoke-interface {p1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    iget-object v6, v4, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v6, Ljava/lang/String;

    .line 296
    .line 297
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    iget-object v4, v4, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast v4, Ljava/lang/String;

    .line 303
    .line 304
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    add-int/lit8 v3, v3, 0x1

    .line 308
    .line 309
    goto :goto_0

    .line 310
    :cond_3
    new-instance v2, Ljava/lang/StringBuilder;

    .line 311
    .line 312
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 313
    .line 314
    .line 315
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 316
    .line 317
    .line 318
    move-result-object p1

    .line 319
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    if-eqz v3, :cond_4

    .line 324
    .line 325
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v3

    .line 329
    check-cast v3, Ljava/lang/CharSequence;

    .line 330
    .line 331
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 335
    .line 336
    .line 337
    move-result v3

    .line 338
    if-eqz v3, :cond_4

    .line 339
    .line 340
    const-string v3, " OR "

    .line 341
    .line 342
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v3

    .line 349
    check-cast v3, Ljava/lang/CharSequence;

    .line 350
    .line 351
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 352
    .line 353
    .line 354
    goto :goto_1

    .line 355
    :cond_4
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object p1

    .line 359
    const-string v2, "SELECT * FROM emoji_kitchen_images WHERE "

    .line 360
    .line 361
    const-string v3, " ORDER BY rowid ASC"

    .line 362
    .line 363
    invoke-static {p1, v2, v3}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 364
    .line 365
    .line 366
    move-result-object p1

    .line 367
    new-instance v2, Lcky;

    .line 368
    .line 369
    invoke-interface {v1}, Ljava/util/List;->toArray()[Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v1

    .line 373
    invoke-direct {v2, p1, v1}, Lcky;-><init>(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    iget-object p1, v2, Lcky;->a:Ljava/lang/String;

    .line 377
    .line 378
    iget-object v1, v2, Lcky;->b:[Ljava/lang/Object;

    .line 379
    .line 380
    if-eqz v1, :cond_5

    .line 381
    .line 382
    array-length v5, v1

    .line 383
    :cond_5
    sget-object v1, Lcim;->a:Ljava/util/TreeMap;

    .line 384
    .line 385
    monitor-enter v1

    .line 386
    :try_start_0
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 387
    .line 388
    .line 389
    move-result-object v3

    .line 390
    invoke-virtual {v1, v3}, Ljava/util/TreeMap;->ceilingEntry(Ljava/lang/Object;)Ljava/util/Map$Entry;

    .line 391
    .line 392
    .line 393
    move-result-object v3

    .line 394
    if-eqz v3, :cond_6

    .line 395
    .line 396
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 397
    .line 398
    .line 399
    move-result-object v4

    .line 400
    invoke-virtual {v1, v4}, Ljava/util/TreeMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v3

    .line 407
    check-cast v3, Lcim;

    .line 408
    .line 409
    invoke-virtual {v3, p1, v5}, Lcim;->h(Ljava/lang/String;I)V

    .line 410
    .line 411
    .line 412
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 413
    .line 414
    .line 415
    monitor-exit v1

    .line 416
    goto :goto_2

    .line 417
    :cond_6
    monitor-exit v1

    .line 418
    new-instance v3, Lcim;

    .line 419
    .line 420
    invoke-direct {v3, v5}, Lcim;-><init>(I)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v3, p1, v5}, Lcim;->h(Ljava/lang/String;I)V

    .line 424
    .line 425
    .line 426
    :goto_2
    new-instance p1, Lcil;

    .line 427
    .line 428
    invoke-direct {p1, v3}, Lcil;-><init>(Lcim;)V

    .line 429
    .line 430
    .line 431
    invoke-interface {v2, p1}, Lclf;->g(Lcle;)V

    .line 432
    .line 433
    .line 434
    new-instance v10, Lgna;

    .line 435
    .line 436
    invoke-virtual {v3}, Lcim;->f()Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    new-instance v1, Ladp;

    .line 441
    .line 442
    const/16 v2, 0xe

    .line 443
    .line 444
    invoke-direct {v1, v3, v2}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 445
    .line 446
    .line 447
    invoke-direct {v10, p1, v1}, Lgna;-><init>(Ljava/lang/String;Lacxs;)V

    .line 448
    .line 449
    .line 450
    iget-object v9, v10, Lgna;->a:Ljava/lang/Object;

    .line 451
    .line 452
    move-object p1, v8

    .line 453
    check-cast p1, Lnuv;

    .line 454
    .line 455
    iget-object p1, p1, Lnuv;->a:Lcig;

    .line 456
    .line 457
    new-instance v7, Lwv;

    .line 458
    .line 459
    const/4 v11, 0x7

    .line 460
    const/4 v12, 0x0

    .line 461
    invoke-direct/range {v7 .. v12}, Lwv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 462
    .line 463
    .line 464
    invoke-static {p1, v7}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 465
    .line 466
    .line 467
    move-result-object p1

    .line 468
    :goto_3
    iget v1, p0, Lgae;->a:I

    .line 469
    .line 470
    iget-object p0, p0, Lgae;->b:Ljava/lang/Object;

    .line 471
    .line 472
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    new-instance v2, Ljsf;

    .line 477
    .line 478
    const/16 v3, 0xa

    .line 479
    .line 480
    invoke-direct {v2, v0, v1, v3}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 481
    .line 482
    .line 483
    check-cast p0, Lnva;

    .line 484
    .line 485
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 486
    .line 487
    invoke-virtual {p1, v2, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 488
    .line 489
    .line 490
    move-result-object p0

    .line 491
    return-object p0

    .line 492
    :catchall_0
    move-exception v0

    .line 493
    move-object p0, v0

    .line 494
    monitor-exit v1

    .line 495
    throw p0

    .line 496
    :pswitch_2
    check-cast p1, Lntb;

    .line 497
    .line 498
    iget v0, p0, Lgae;->a:I

    .line 499
    .line 500
    iget-object v1, p0, Lgae;->c:Ljava/lang/Object;

    .line 501
    .line 502
    iget-object p0, p0, Lgae;->b:Ljava/lang/Object;

    .line 503
    .line 504
    check-cast p0, Lwyx;

    .line 505
    .line 506
    check-cast v1, Ljava/lang/String;

    .line 507
    .line 508
    invoke-interface {p1, p0, v1, v0}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 509
    .line 510
    .line 511
    move-result-object p0

    .line 512
    return-object p0

    .line 513
    :pswitch_3
    iget v0, p0, Lgae;->a:I

    .line 514
    .line 515
    check-cast p1, Ljava/lang/Exception;

    .line 516
    .line 517
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 518
    .line 519
    .line 520
    move-result-object v2

    .line 521
    new-array v7, v4, [Ljava/lang/Object;

    .line 522
    .line 523
    aput-object v2, v7, v5

    .line 524
    .line 525
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 526
    .line 527
    .line 528
    move-result-object v2

    .line 529
    aput-object v2, v7, v6

    .line 530
    .line 531
    iget-object v2, p0, Lgae;->b:Ljava/lang/Object;

    .line 532
    .line 533
    move-object v8, v2

    .line 534
    check-cast v8, Llaw;

    .line 535
    .line 536
    iget-object v8, v8, Llaw;->a:Ljava/net/URI;

    .line 537
    .line 538
    aput-object v8, v7, v3

    .line 539
    .line 540
    sget-object v3, Llbk;->a:Lxhg;

    .line 541
    .line 542
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 543
    .line 544
    .line 545
    move-result-object v3

    .line 546
    check-cast v3, Lxhd;

    .line 547
    .line 548
    invoke-interface {v3, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 549
    .line 550
    .line 551
    move-result-object v3

    .line 552
    check-cast v3, Lxhd;

    .line 553
    .line 554
    const-string v8, "com/google/android/downloader/FloggerDownloaderLogger"

    .line 555
    .line 556
    const-string v9, "logWarning"

    .line 557
    .line 558
    const/16 v10, 0x24

    .line 559
    .line 560
    const-string v11, "FloggerDownloaderLogger.java"

    .line 561
    .line 562
    invoke-interface {v3, v8, v9, v10, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 563
    .line 564
    .line 565
    move-result-object v3

    .line 566
    check-cast v3, Lxhd;

    .line 567
    .line 568
    const-string v8, "Error reading download result. attempt=%d/%d, uri=%s"

    .line 569
    .line 570
    invoke-interface {v3, v8, v7}, Lxhd;->W(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 571
    .line 572
    .line 573
    iget-object p0, p0, Lgae;->c:Ljava/lang/Object;

    .line 574
    .line 575
    move-object v3, p0

    .line 576
    check-cast v3, Llbi;

    .line 577
    .line 578
    iget-object v7, v3, Llbi;->f:Ljava/lang/Object;

    .line 579
    .line 580
    monitor-enter v7

    .line 581
    if-eqz p1, :cond_9

    .line 582
    .line 583
    :try_start_1
    invoke-static {p1}, Lwsn;->c(Ljava/lang/Throwable;)Ljava/util/List;

    .line 584
    .line 585
    .line 586
    move-result-object v8

    .line 587
    const-class v9, Llbp;

    .line 588
    .line 589
    new-instance v10, Lwrq;

    .line 590
    .line 591
    invoke-direct {v10, v9}, Lwrq;-><init>(Ljava/lang/Class;)V

    .line 592
    .line 593
    .line 594
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 595
    .line 596
    .line 597
    move-result-object v8

    .line 598
    invoke-static {v8}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 599
    .line 600
    .line 601
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 602
    .line 603
    .line 604
    move-result v9

    .line 605
    if-eqz v9, :cond_8

    .line 606
    .line 607
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 608
    .line 609
    .line 610
    move-result-object v9

    .line 611
    invoke-interface {v10, v9}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 612
    .line 613
    .line 614
    move-result v11

    .line 615
    if-eqz v11, :cond_7

    .line 616
    .line 617
    move-object v1, v9

    .line 618
    goto :goto_5

    .line 619
    :cond_7
    goto :goto_4

    .line 620
    :cond_8
    :goto_5
    check-cast v1, Llbp;

    .line 621
    .line 622
    :cond_9
    if-eqz v1, :cond_a

    .line 623
    .line 624
    iget-object v1, v1, Llbp;->a:Llbj;

    .line 625
    .line 626
    iget-boolean v1, v1, Llbj;->c:Z

    .line 627
    .line 628
    if-eqz v1, :cond_a

    .line 629
    .line 630
    if-ge v0, v4, :cond_a

    .line 631
    .line 632
    move-object p1, p0

    .line 633
    check-cast p1, Llbi;

    .line 634
    .line 635
    iget-object p1, p1, Llbi;->g:Ljava/util/Set;

    .line 636
    .line 637
    move-object v1, v2

    .line 638
    check-cast v1, Llaw;

    .line 639
    .line 640
    iget-object v1, v1, Llaw;->f:Lvnn;

    .line 641
    .line 642
    invoke-interface {p1, v1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 643
    .line 644
    .line 645
    add-int/2addr v0, v6

    .line 646
    check-cast p0, Llbi;

    .line 647
    .line 648
    check-cast v2, Llaw;

    .line 649
    .line 650
    invoke-virtual {p0, v2, v0}, Llbi;->e(Llaw;I)Lybv;

    .line 651
    .line 652
    .line 653
    move-result-object p0

    .line 654
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 655
    iget-object p1, v3, Llbi;->i:Llbk;

    .line 656
    .line 657
    new-array v0, v5, [Ljava/lang/Object;

    .line 658
    .line 659
    const-string v1, "Running queued downloads after handling request exception"

    .line 660
    .line 661
    invoke-virtual {p1, v1, v0}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v3}, Llbi;->b()V

    .line 665
    .line 666
    .line 667
    return-object p0

    .line 668
    :cond_a
    :try_start_2
    instance-of p0, p1, Llau;

    .line 669
    .line 670
    if-eqz p0, :cond_b

    .line 671
    .line 672
    check-cast p1, Llau;

    .line 673
    .line 674
    throw p1

    .line 675
    :cond_b
    new-instance p0, Llau;

    .line 676
    .line 677
    invoke-direct {p0, p1}, Llau;-><init>(Ljava/lang/Throwable;)V

    .line 678
    .line 679
    .line 680
    throw p0

    .line 681
    :goto_6
    monitor-exit v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 682
    throw p0

    .line 683
    :catchall_1
    move-exception v0

    .line 684
    move-object p0, v0

    .line 685
    goto :goto_6

    .line 686
    :pswitch_4
    check-cast p1, Ljava/lang/Integer;

    .line 687
    .line 688
    sget-object v0, Lhmj;->c:Lxhg;

    .line 689
    .line 690
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    check-cast v0, Lxhd;

    .line 695
    .line 696
    const-string v1, "com/google/android/apps/inputmethod/libs/hmm/superpacks/SuperpacksManagerBase"

    .line 697
    .line 698
    const-string v2, "registerSuperpackManifest"

    .line 699
    .line 700
    const/16 v4, 0x86

    .line 701
    .line 702
    const-string v7, "SuperpacksManagerBase.java"

    .line 703
    .line 704
    invoke-interface {v0, v1, v2, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 705
    .line 706
    .line 707
    move-result-object v0

    .line 708
    check-cast v0, Lxhd;

    .line 709
    .line 710
    iget v1, p0, Lgae;->a:I

    .line 711
    .line 712
    const-string v2, "registerSuperpackManifest(): current %d, required %d"

    .line 713
    .line 714
    invoke-interface {v0, v2, p1, v1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 715
    .line 716
    .line 717
    const/4 v0, -0x1

    .line 718
    if-nez p1, :cond_c

    .line 719
    .line 720
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 721
    .line 722
    .line 723
    move-result-object p1

    .line 724
    :cond_c
    iget-object v2, p0, Lgae;->b:Ljava/lang/Object;

    .line 725
    .line 726
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 727
    .line 728
    .line 729
    move-result p1

    .line 730
    if-ne p1, v0, :cond_d

    .line 731
    .line 732
    move-object p1, v2

    .line 733
    check-cast p1, Lhmj;

    .line 734
    .line 735
    iget-object p1, p1, Lhmj;->e:Lfza;

    .line 736
    .line 737
    invoke-interface {p1}, Lfza;->a()Lfyq;

    .line 738
    .line 739
    .line 740
    move-result-object p1

    .line 741
    invoke-interface {p1}, Lfyq;->a()Z

    .line 742
    .line 743
    .line 744
    move-result p1

    .line 745
    if-eqz p1, :cond_d

    .line 746
    .line 747
    move v5, v6

    .line 748
    :cond_d
    iget-object p0, p0, Lgae;->c:Ljava/lang/Object;

    .line 749
    .line 750
    invoke-static {}, Lukh;->j()Lukg;

    .line 751
    .line 752
    .line 753
    move-result-object p1

    .line 754
    check-cast p0, Ljava/lang/String;

    .line 755
    .line 756
    iput-object p0, p1, Lukg;->a:Ljava/lang/String;

    .line 757
    .line 758
    if-eq v6, v5, :cond_e

    .line 759
    .line 760
    move v6, v3

    .line 761
    :cond_e
    invoke-virtual {p1, v6}, Lukg;->g(I)V

    .line 762
    .line 763
    .line 764
    invoke-virtual {p1, v3}, Lukg;->d(I)V

    .line 765
    .line 766
    .line 767
    invoke-virtual {p1}, Lukg;->a()Lukh;

    .line 768
    .line 769
    .line 770
    move-result-object p0

    .line 771
    check-cast v2, Lhmj;

    .line 772
    .line 773
    iget-object p1, v2, Lhmj;->f:Ljava/lang/String;

    .line 774
    .line 775
    iget-object v0, v2, Lhmj;->e:Lfza;

    .line 776
    .line 777
    invoke-interface {v0, p1, v1, p0}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 778
    .line 779
    .line 780
    move-result-object p0

    .line 781
    return-object p0

    .line 782
    :pswitch_5
    check-cast p1, Ljava/lang/Integer;

    .line 783
    .line 784
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 785
    .line 786
    .line 787
    move-result v0

    .line 788
    iget-object v3, p0, Lgae;->c:Ljava/lang/Object;

    .line 789
    .line 790
    iget-object v5, p0, Lgae;->b:Ljava/lang/Object;

    .line 791
    .line 792
    iget p0, p0, Lgae;->a:I

    .line 793
    .line 794
    const-string v6, "JetsonLiteHandler.java"

    .line 795
    .line 796
    if-ne v0, v4, :cond_f

    .line 797
    .line 798
    sget-object p1, Lfkd;->a:Lxhg;

    .line 799
    .line 800
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 801
    .line 802
    .line 803
    move-result-object p1

    .line 804
    check-cast p1, Lxhd;

    .line 805
    .line 806
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler"

    .line 807
    .line 808
    const-string v1, "createLlmServiceFuture"

    .line 809
    .line 810
    const/16 v2, 0x12e

    .line 811
    .line 812
    invoke-interface {p1, v0, v1, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 813
    .line 814
    .line 815
    move-result-object p1

    .line 816
    check-cast p1, Lxhd;

    .line 817
    .line 818
    const-string v0, "[Lite] Feature %d available, creating LlmService."

    .line 819
    .line 820
    invoke-interface {p1, v0, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 821
    .line 822
    .line 823
    invoke-static {v5}, Leqx;->a(Lepa;)Laavh;

    .line 824
    .line 825
    .line 826
    move-result-object p0

    .line 827
    check-cast v3, Lepi;

    .line 828
    .line 829
    invoke-virtual {p0, v3}, Laavh;->J(Lepi;)V

    .line 830
    .line 831
    .line 832
    invoke-virtual {p0}, Laavh;->I()Leqx;

    .line 833
    .line 834
    .line 835
    move-result-object p0

    .line 836
    invoke-static {p0}, Leqv;->i(Leqx;)Leqv;

    .line 837
    .line 838
    .line 839
    move-result-object p0

    .line 840
    invoke-virtual {p0}, Leps;->a()Lycb;

    .line 841
    .line 842
    .line 843
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 844
    .line 845
    .line 846
    move-result-object p0

    .line 847
    return-object p0

    .line 848
    :cond_f
    sget-object v0, Lfkd;->a:Lxhg;

    .line 849
    .line 850
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 851
    .line 852
    .line 853
    move-result-object v0

    .line 854
    check-cast v0, Lxhd;

    .line 855
    .line 856
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler"

    .line 857
    .line 858
    const-string v7, "createLlmServiceFuture"

    .line 859
    .line 860
    const/16 v8, 0x136

    .line 861
    .line 862
    invoke-interface {v0, v4, v7, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 863
    .line 864
    .line 865
    move-result-object v0

    .line 866
    check-cast v0, Lxhd;

    .line 867
    .line 868
    const-string v4, "[Lite] Feature %d status %d, requesting download..."

    .line 869
    .line 870
    invoke-interface {v0, v4, p0, p1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 871
    .line 872
    .line 873
    new-instance p0, Lpx;

    .line 874
    .line 875
    invoke-direct {p0, v5, v3, v2, v1}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 876
    .line 877
    .line 878
    invoke-static {p0}, Lbou;->C(Lbdk;)Lycb;

    .line 879
    .line 880
    .line 881
    move-result-object p0

    .line 882
    return-object p0

    .line 883
    :pswitch_6
    check-cast p1, Ltwi;

    .line 884
    .line 885
    iget-object v1, p0, Lgae;->b:Ljava/lang/Object;

    .line 886
    .line 887
    iget v2, p0, Lgae;->a:I

    .line 888
    .line 889
    const-string v3, "MddSuperpacks.java"

    .line 890
    .line 891
    if-eqz p1, :cond_10

    .line 892
    .line 893
    iget v0, p1, Ltwi;->f:I

    .line 894
    .line 895
    if-ne v0, v2, :cond_10

    .line 896
    .line 897
    :try_start_3
    move-object v0, v1

    .line 898
    check-cast v0, Lgaf;

    .line 899
    .line 900
    invoke-virtual {v0, p1}, Lgaf;->c(Ltwi;)Luhz;

    .line 901
    .line 902
    .line 903
    move-result-object p1

    .line 904
    if-eqz p1, :cond_10

    .line 905
    .line 906
    move-object v0, v1

    .line 907
    check-cast v0, Lgaf;

    .line 908
    .line 909
    iput v4, v0, Lgaf;->m:I

    .line 910
    .line 911
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 912
    .line 913
    .line 914
    move-result-object p0
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 915
    goto :goto_7

    .line 916
    :catch_0
    move-exception v0

    .line 917
    move-object p1, v0

    .line 918
    sget-object v0, Lgaf;->a:Lxhg;

    .line 919
    .line 920
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 921
    .line 922
    .line 923
    move-result-object v0

    .line 924
    check-cast v0, Lxhd;

    .line 925
    .line 926
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 927
    .line 928
    .line 929
    move-result-object p1

    .line 930
    check-cast p1, Lxhd;

    .line 931
    .line 932
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 933
    .line 934
    const-string v4, "registerManifest"

    .line 935
    .line 936
    const/16 v5, 0xe5

    .line 937
    .line 938
    invoke-interface {p1, v0, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 939
    .line 940
    .line 941
    move-result-object p1

    .line 942
    check-cast p1, Lxhd;

    .line 943
    .line 944
    move-object v0, v1

    .line 945
    check-cast v0, Lgaf;

    .line 946
    .line 947
    iget-object v0, v0, Lgaf;->c:Lfzt;

    .line 948
    .line 949
    const-string v4, "Failed to parse existing manifest for %s v%d, re-downloading"

    .line 950
    .line 951
    iget-object v0, v0, Lfzt;->a:Ljava/lang/String;

    .line 952
    .line 953
    invoke-interface {p1, v4, v0, v2}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 954
    .line 955
    .line 956
    :cond_10
    iget-object p0, p0, Lgae;->c:Ljava/lang/Object;

    .line 957
    .line 958
    sget-object p1, Lgaf;->a:Lxhg;

    .line 959
    .line 960
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 961
    .line 962
    .line 963
    move-result-object p1

    .line 964
    check-cast p1, Lxhd;

    .line 965
    .line 966
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 967
    .line 968
    const-string v4, "registerManifest"

    .line 969
    .line 970
    const/16 v5, 0xea

    .line 971
    .line 972
    invoke-interface {p1, v0, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 973
    .line 974
    .line 975
    move-result-object p1

    .line 976
    check-cast p1, Lxhd;

    .line 977
    .line 978
    move-object v0, v1

    .line 979
    check-cast v0, Lgaf;

    .line 980
    .line 981
    iget-object v3, v0, Lgaf;->c:Lfzt;

    .line 982
    .line 983
    check-cast p0, Luiz;

    .line 984
    .line 985
    iget-object v4, p0, Luiz;->a:Ljava/lang/String;

    .line 986
    .line 987
    iget-object v3, v3, Lfzt;->a:Ljava/lang/String;

    .line 988
    .line 989
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 990
    .line 991
    .line 992
    move-result-object v5

    .line 993
    const-string v6, "downloading manifest for %s v%d from %s"

    .line 994
    .line 995
    invoke-interface {p1, v6, v3, v5, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 996
    .line 997
    .line 998
    iget-object p1, v0, Lgaf;->d:Lqbo;

    .line 999
    .line 1000
    iget-object p0, p0, Luiz;->b:Ljava/lang/String;

    .line 1001
    .line 1002
    invoke-virtual {v0, v2, v4, p0}, Lgaf;->b(ILjava/lang/String;Ljava/lang/String;)Ltwu;

    .line 1003
    .line 1004
    .line 1005
    move-result-object p0

    .line 1006
    invoke-virtual {p1, p0}, Lqbo;->d(Ltwu;)Lycb;

    .line 1007
    .line 1008
    .line 1009
    move-result-object p0

    .line 1010
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 1011
    .line 1012
    .line 1013
    move-result-object p0

    .line 1014
    new-instance p1, Lfdi;

    .line 1015
    .line 1016
    const/16 v2, 0xc

    .line 1017
    .line 1018
    invoke-direct {p1, v1, v2}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 1019
    .line 1020
    .line 1021
    iget-object v0, v0, Lgaf;->e:Lyce;

    .line 1022
    .line 1023
    invoke-virtual {p0, p1, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1024
    .line 1025
    .line 1026
    move-result-object p0

    .line 1027
    goto :goto_7

    .line 1028
    :cond_11
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1029
    .line 1030
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1031
    .line 1032
    .line 1033
    move-result-object p0

    .line 1034
    :goto_7
    return-object p0

    .line 1035
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
