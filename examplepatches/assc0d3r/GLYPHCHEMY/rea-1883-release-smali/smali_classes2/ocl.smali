.class public final synthetic Locl;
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
    iput p2, p0, Locl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Locl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    const-string v0, "parsePromptToMultiModalGenAiMessages"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl"

    .line 4
    .line 5
    iget v2, p0, Locl;->$cid:I

    .line 6
    .line 7
    const/4 v3, 0x4

    .line 8
    const-class v4, Ljava/nio/ByteBuffer;

    .line 9
    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v6, 0x1

    .line 12
    const/4 v7, 0x0

    .line 13
    packed-switch v2, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    move-object v1, p1

    .line 17
    move-object p1, v1

    .line 18
    check-cast p1, Landroid/database/Cursor;

    .line 19
    .line 20
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-static {}, Lrcu;->a()Lacdp;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast p0, Lrdn;

    .line 27
    .line 28
    iget-object v1, p0, Lrdn;->c:Ljava/lang/String;

    .line 29
    .line 30
    iput-object v1, v0, Lacdp;->b:Ljava/lang/Object;

    .line 31
    .line 32
    move v1, v7

    .line 33
    goto/16 :goto_6

    .line 34
    .line 35
    :pswitch_0
    check-cast p1, Lwze;

    .line 36
    .line 37
    new-instance v0, Lwza;

    .line 38
    .line 39
    invoke-direct {v0, v3}, Lwza;-><init>(I)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    new-instance v1, Lnwe;

    .line 49
    .line 50
    const/16 v2, 0x11

    .line 51
    .line 52
    invoke-direct {v1, p1, v0, v2}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p0, v1}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v7}, Lwza;->f(Z)Lwze;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    return-object v5

    .line 63
    :pswitch_1
    check-cast p1, Lqne;

    .line 64
    .line 65
    iget-object p1, p1, Lqne;->a:Laawg;

    .line 66
    .line 67
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lqnf;

    .line 70
    .line 71
    iget-object p0, p0, Lqnf;->c:Lwqn;

    .line 72
    .line 73
    invoke-virtual {p0}, Lwqn;->e()Lwqn;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-virtual {p0, p1}, Lwqn;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    return-object v5

    .line 82
    :pswitch_2
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 83
    .line 84
    new-instance v0, Lqne;

    .line 85
    .line 86
    check-cast p0, Lqnf;

    .line 87
    .line 88
    iget-object v1, p0, Lqnf;->c:Lwqn;

    .line 89
    .line 90
    invoke-virtual {v1, p1}, Lwqn;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 99
    .line 100
    .line 101
    move-result-wide v1

    .line 102
    check-cast p1, Laawg;

    .line 103
    .line 104
    invoke-direct {v0, p1, v1, v2}, Lqne;-><init>(Laawg;J)V

    .line 105
    .line 106
    .line 107
    sget-object p1, Lqnh;->a:Lqnh;

    .line 108
    .line 109
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    iget-wide v1, v0, Lqne;->b:J

    .line 114
    .line 115
    invoke-virtual {p1}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v3, Lqnh;

    .line 121
    .line 122
    iput-wide v1, v3, Lqnh;->b:J

    .line 123
    .line 124
    iget-object v1, v0, Lqne;->a:Laawg;

    .line 125
    .line 126
    invoke-virtual {p1}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast v2, Lqnh;

    .line 132
    .line 133
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    iput-object v1, v2, Lqnh;->c:Laawg;

    .line 137
    .line 138
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    check-cast p1, Lqnh;

    .line 143
    .line 144
    iget-object v1, p0, Lqnf;->d:Ljava/io/File;

    .line 145
    .line 146
    sget-object v2, Lskp;->b:Lskp;

    .line 147
    .line 148
    invoke-virtual {v2, v1, p1}, Lskp;->k(Ljava/io/File;Laayi;)Z

    .line 149
    .line 150
    .line 151
    move-result p1

    .line 152
    if-nez p1, :cond_0

    .line 153
    .line 154
    invoke-virtual {v2, v1, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 155
    .line 156
    .line 157
    sget-object p1, Lqnf;->a:Lxhg;

    .line 158
    .line 159
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    check-cast p1, Lxhd;

    .line 164
    .line 165
    const/16 v2, 0xc6

    .line 166
    .line 167
    const-string v3, "BackupCache.java"

    .line 168
    .line 169
    const-string v4, "com/google/android/libraries/inputmethod/net/cache/BackupCache$CachedData"

    .line 170
    .line 171
    const-string v6, "saveToFile"

    .line 172
    .line 173
    invoke-interface {p1, v4, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Lxhd;

    .line 178
    .line 179
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    const-string v2, "Failed to cache data to %s"

    .line 184
    .line 185
    invoke-interface {p1, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    :cond_0
    iput-object v5, p0, Lqnf;->i:Lorm;

    .line 189
    .line 190
    goto/16 :goto_5

    .line 191
    .line 192
    :pswitch_3
    check-cast p1, Lpho;

    .line 193
    .line 194
    sget-object v0, Lpiq;->a:Lxhg;

    .line 195
    .line 196
    if-eqz p1, :cond_11

    .line 197
    .line 198
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 199
    .line 200
    invoke-interface {p0}, Lpho;->h()Lskw;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    invoke-interface {p1}, Lpho;->h()Lskw;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    invoke-virtual {p0, v0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result p0

    .line 212
    if-eqz p0, :cond_11

    .line 213
    .line 214
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 215
    .line 216
    .line 217
    move-result-object v5

    .line 218
    return-object v5

    .line 219
    :pswitch_4
    check-cast p1, Ljava/lang/String;

    .line 220
    .line 221
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-static {p0, p1}, Lpid;->d(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    return-object v5

    .line 228
    :pswitch_5
    check-cast p1, Loyz;

    .line 229
    .line 230
    iget-object p1, p1, Loyz;->a:Ljava/lang/String;

    .line 231
    .line 232
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 233
    .line 234
    check-cast p0, Loxu;

    .line 235
    .line 236
    iget-object p0, p0, Loxu;->c:Ljava/util/Map;

    .line 237
    .line 238
    invoke-interface {p0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    move-result p0

    .line 242
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 243
    .line 244
    .line 245
    move-result-object v5

    .line 246
    return-object v5

    .line 247
    :pswitch_6
    check-cast p1, Lowh;

    .line 248
    .line 249
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 250
    .line 251
    new-instance v5, Lows;

    .line 252
    .line 253
    sget-object v0, Lwrb;->a:Lwrb;

    .line 254
    .line 255
    check-cast p0, Lebc;

    .line 256
    .line 257
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Landroid/content/Context;

    .line 260
    .line 261
    invoke-direct {v5, p0, p1, v4, v0}, Lows;-><init>(Landroid/content/Context;Lowh;Ljava/lang/Class;Lwqz;)V

    .line 262
    .line 263
    .line 264
    return-object v5

    .line 265
    :pswitch_7
    check-cast p1, Lean;

    .line 266
    .line 267
    new-instance v5, Lows;

    .line 268
    .line 269
    new-instance v0, Losu;

    .line 270
    .line 271
    const/16 v1, 0xc

    .line 272
    .line 273
    invoke-direct {v0, v1}, Losu;-><init>(I)V

    .line 274
    .line 275
    .line 276
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Lebc;

    .line 279
    .line 280
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Landroid/content/Context;

    .line 283
    .line 284
    const-class v1, Ljava/io/InputStream;

    .line 285
    .line 286
    invoke-direct {v5, p0, p1, v1, v0}, Lows;-><init>(Landroid/content/Context;Lean;Ljava/lang/Class;Lwqz;)V

    .line 287
    .line 288
    .line 289
    return-object v5

    .line 290
    :pswitch_8
    check-cast p1, Lean;

    .line 291
    .line 292
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 293
    .line 294
    new-instance v5, Lows;

    .line 295
    .line 296
    sget-object v0, Lwrb;->a:Lwrb;

    .line 297
    .line 298
    check-cast p0, Lebc;

    .line 299
    .line 300
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast p0, Landroid/content/Context;

    .line 303
    .line 304
    invoke-direct {v5, p0, p1, v4, v0}, Lows;-><init>(Landroid/content/Context;Lean;Ljava/lang/Class;Lwqz;)V

    .line 305
    .line 306
    .line 307
    return-object v5

    .line 308
    :pswitch_9
    check-cast p1, Ljava/lang/String;

    .line 309
    .line 310
    sget-object v2, Loum;->q:Lomh;

    .line 311
    .line 312
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v2

    .line 316
    check-cast v2, Ljava/lang/Boolean;

    .line 317
    .line 318
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 319
    .line 320
    .line 321
    move-result v2

    .line 322
    if-eqz v2, :cond_5

    .line 323
    .line 324
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->nativeSplitIntoContentParts(Ljava/lang/String;)[[B

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    new-instance v2, Lwys;

    .line 329
    .line 330
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 331
    .line 332
    .line 333
    array-length v3, p1

    .line 334
    const-string v4, "ConversationalRewritePrompterImpl.java"

    .line 335
    .line 336
    move v5, v7

    .line 337
    :goto_0
    if-ge v5, v3, :cond_4

    .line 338
    .line 339
    aget-object v8, p1, v5

    .line 340
    .line 341
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 342
    .line 343
    .line 344
    move-result-object v9

    .line 345
    sget-object v10, Lelo;->a:Lelo;

    .line 346
    .line 347
    invoke-static {v10, v8, v9}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 348
    .line 349
    .line 350
    move-result-object v8

    .line 351
    check-cast v8, Lelo;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 352
    .line 353
    iget-object v9, p0, Locl;->a:Ljava/lang/Object;

    .line 354
    .line 355
    iget-object v10, v8, Lelo;->c:Ljava/lang/String;

    .line 356
    .line 357
    check-cast v9, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;

    .line 358
    .line 359
    iget-object v11, v9, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->e:Ljava/lang/String;

    .line 360
    .line 361
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 362
    .line 363
    .line 364
    move-result v10

    .line 365
    if-eqz v10, :cond_1

    .line 366
    .line 367
    move v9, v6

    .line 368
    goto :goto_1

    .line 369
    :cond_1
    iget-object v10, v8, Lelo;->c:Ljava/lang/String;

    .line 370
    .line 371
    iget-object v9, v9, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->f:Ljava/lang/String;

    .line 372
    .line 373
    invoke-virtual {v10, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 374
    .line 375
    .line 376
    move-result v9

    .line 377
    if-eqz v9, :cond_3

    .line 378
    .line 379
    const/4 v9, 0x2

    .line 380
    :goto_1
    iget-object v10, v8, Lelo;->b:Laaxu;

    .line 381
    .line 382
    invoke-interface {v10}, Laaxu;->size()I

    .line 383
    .line 384
    .line 385
    move-result v10

    .line 386
    if-nez v10, :cond_2

    .line 387
    .line 388
    sget-object v8, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 389
    .line 390
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v8

    .line 394
    check-cast v8, Lxhd;

    .line 395
    .line 396
    const/16 v9, 0x16a

    .line 397
    .line 398
    invoke-interface {v8, v1, v0, v9, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 399
    .line 400
    .line 401
    move-result-object v8

    .line 402
    check-cast v8, Lxhd;

    .line 403
    .line 404
    const-string v9, "Content has no parts."

    .line 405
    .line 406
    invoke-interface {v8, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    goto :goto_2

    .line 410
    :cond_2
    new-instance v10, Ljava/lang/StringBuilder;

    .line 411
    .line 412
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 413
    .line 414
    .line 415
    iget-object v8, v8, Lelo;->b:Laaxu;

    .line 416
    .line 417
    invoke-static {v8}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 418
    .line 419
    .line 420
    move-result-object v8

    .line 421
    new-instance v11, Lnuz;

    .line 422
    .line 423
    const/16 v12, 0xe

    .line 424
    .line 425
    invoke-direct {v11, v12}, Lnuz;-><init>(I)V

    .line 426
    .line 427
    .line 428
    invoke-interface {v8, v11}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 429
    .line 430
    .line 431
    move-result-object v8

    .line 432
    new-instance v11, Louh;

    .line 433
    .line 434
    invoke-direct {v11, v10, v7}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 435
    .line 436
    .line 437
    invoke-interface {v8, v11}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 438
    .line 439
    .line 440
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v8

    .line 444
    invoke-static {v8, v9}, Lurl;->g(Ljava/lang/String;I)Lurl;

    .line 445
    .line 446
    .line 447
    move-result-object v8

    .line 448
    invoke-virtual {v2, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 449
    .line 450
    .line 451
    :goto_2
    add-int/lit8 v5, v5, 0x1

    .line 452
    .line 453
    goto :goto_0

    .line 454
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 455
    .line 456
    iget-object p1, v8, Lelo;->c:Ljava/lang/String;

    .line 457
    .line 458
    new-array v0, v6, [Ljava/lang/Object;

    .line 459
    .line 460
    aput-object p1, v0, v7

    .line 461
    .line 462
    const-string p1, "Invalid role: %s"

    .line 463
    .line 464
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object p1

    .line 468
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw p0

    .line 472
    :catch_0
    sget-object p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 473
    .line 474
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 475
    .line 476
    .line 477
    move-result-object p0

    .line 478
    check-cast p0, Lxhd;

    .line 479
    .line 480
    const/16 p1, 0x15e

    .line 481
    .line 482
    invoke-interface {p0, v1, v0, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    check-cast p0, Lxhd;

    .line 487
    .line 488
    const-string p1, "Failed to parse content for LLM prompt. Returning empty messages."

    .line 489
    .line 490
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    sget-object v5, Lxed;->a:Lwyx;

    .line 494
    .line 495
    return-object v5

    .line 496
    :cond_4
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    return-object v5

    .line 501
    :cond_5
    invoke-static {p1}, Lurl;->e(Ljava/lang/String;)Lurl;

    .line 502
    .line 503
    .line 504
    move-result-object p0

    .line 505
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 506
    .line 507
    .line 508
    move-result-object v5

    .line 509
    return-object v5

    .line 510
    :pswitch_a
    check-cast p1, Ljava/lang/Void;

    .line 511
    .line 512
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 513
    .line 514
    const-string p1, "Saved writing info item added: "

    .line 515
    .line 516
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object p0

    .line 524
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a(Ljava/lang/String;)V

    .line 525
    .line 526
    .line 527
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 528
    .line 529
    return-object v5

    .line 530
    :pswitch_b
    sget-object v0, Lotn;->a:Lxhg;

    .line 531
    .line 532
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    const/16 v5, 0xda

    .line 537
    .line 538
    const-string v6, "PromptTemplateManager.java"

    .line 539
    .line 540
    const-string v2, "Failed to download templates"

    .line 541
    .line 542
    const-string v3, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 543
    .line 544
    const-string v4, "reloadTemplates"

    .line 545
    .line 546
    move-object v1, p1

    .line 547
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 548
    .line 549
    .line 550
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 551
    .line 552
    check-cast p0, Lotn;

    .line 553
    .line 554
    invoke-virtual {p0}, Lotn;->d()V

    .line 555
    .line 556
    .line 557
    const-string p1, ""

    .line 558
    .line 559
    iput-object p1, p0, Lotn;->d:Ljava/lang/String;

    .line 560
    .line 561
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 562
    .line 563
    .line 564
    move-result-object v5

    .line 565
    return-object v5

    .line 566
    :pswitch_c
    move-object v1, p1

    .line 567
    move-object p1, v1

    .line 568
    check-cast p1, Ljava/lang/Void;

    .line 569
    .line 570
    sget-object p1, Losv;->a:Lxhg;

    .line 571
    .line 572
    iget-object v5, p0, Locl;->a:Ljava/lang/Object;

    .line 573
    .line 574
    return-object v5

    .line 575
    :pswitch_d
    move-object v1, p1

    .line 576
    move-object p1, v1

    .line 577
    check-cast p1, Ljava/lang/Void;

    .line 578
    .line 579
    sget-object p1, Losv;->a:Lxhg;

    .line 580
    .line 581
    iget-object v5, p0, Locl;->a:Ljava/lang/Object;

    .line 582
    .line 583
    return-object v5

    .line 584
    :pswitch_e
    move-object v1, p1

    .line 585
    move-object p1, v1

    .line 586
    check-cast p1, Ljava/lang/Throwable;

    .line 587
    .line 588
    sget-object p1, Lorm;->a:Lxhg;

    .line 589
    .line 590
    iget-object v5, p0, Locl;->a:Ljava/lang/Object;

    .line 591
    .line 592
    return-object v5

    .line 593
    :pswitch_f
    move-object v1, p1

    .line 594
    move-object p1, v1

    .line 595
    check-cast p1, Lwze;

    .line 596
    .line 597
    new-instance v0, Lxad;

    .line 598
    .line 599
    invoke-direct {v0}, Lxad;-><init>()V

    .line 600
    .line 601
    .line 602
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 603
    .line 604
    invoke-static {}, Lodx;->b()I

    .line 605
    .line 606
    .line 607
    move-result v1

    .line 608
    check-cast p0, Landroid/content/Context;

    .line 609
    .line 610
    invoke-static {p0, v1}, Lodx;->c(Landroid/content/Context;I)Ljava/util/List;

    .line 611
    .line 612
    .line 613
    move-result-object p0

    .line 614
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 615
    .line 616
    .line 617
    move-result-object p0

    .line 618
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 619
    .line 620
    .line 621
    move-result v1

    .line 622
    if-eqz v1, :cond_7

    .line 623
    .line 624
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 625
    .line 626
    .line 627
    move-result-object v1

    .line 628
    check-cast v1, Ljava/lang/Integer;

    .line 629
    .line 630
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 631
    .line 632
    .line 633
    invoke-virtual {p1, v1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object v1

    .line 637
    check-cast v1, Lwyx;

    .line 638
    .line 639
    if-eqz v1, :cond_6

    .line 640
    .line 641
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 642
    .line 643
    .line 644
    move-result v2

    .line 645
    move v3, v7

    .line 646
    :goto_4
    if-ge v3, v2, :cond_6

    .line 647
    .line 648
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 649
    .line 650
    .line 651
    move-result-object v4

    .line 652
    check-cast v4, Loea;

    .line 653
    .line 654
    iget-object v5, v4, Loea;->a:Ljava/lang/String;

    .line 655
    .line 656
    invoke-virtual {v0, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 657
    .line 658
    .line 659
    iget-object v4, v4, Loea;->b:Lwyx;

    .line 660
    .line 661
    invoke-virtual {v0, v4}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 662
    .line 663
    .line 664
    add-int/lit8 v3, v3, 0x1

    .line 665
    .line 666
    goto :goto_4

    .line 667
    :cond_6
    goto :goto_3

    .line 668
    :cond_7
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 669
    .line 670
    .line 671
    move-result-object v5

    .line 672
    return-object v5

    .line 673
    :pswitch_10
    move-object v1, p1

    .line 674
    move-object p1, v1

    .line 675
    check-cast p1, Lpho;

    .line 676
    .line 677
    sget-object v0, Lodb;->a:Lxhg;

    .line 678
    .line 679
    new-instance v0, Loda;

    .line 680
    .line 681
    if-eqz p1, :cond_8

    .line 682
    .line 683
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 684
    .line 685
    .line 686
    move-result-object v5

    .line 687
    :cond_8
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 688
    .line 689
    check-cast p0, Lpix;

    .line 690
    .line 691
    invoke-direct {v0, p0, v5}, Loda;-><init>(Lpix;Lpix;)V

    .line 692
    .line 693
    .line 694
    :goto_5
    move-object v5, v0

    .line 695
    return-object v5

    .line 696
    :pswitch_11
    move-object v1, p1

    .line 697
    move-object v5, v1

    .line 698
    check-cast v5, Lodd;

    .line 699
    .line 700
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 701
    .line 702
    check-cast p0, Locz;

    .line 703
    .line 704
    invoke-static {p0}, Locn;->c(Locz;)Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object p0

    .line 708
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    iget-object p1, v5, Lodd;->b:Laayf;

    .line 712
    .line 713
    invoke-virtual {p1, p0}, Laayf;->containsKey(Ljava/lang/Object;)Z

    .line 714
    .line 715
    .line 716
    move-result p1

    .line 717
    if-eqz p1, :cond_11

    .line 718
    .line 719
    sget-object p1, Lodd;->a:Lodd;

    .line 720
    .line 721
    invoke-virtual {p1, v5}, Laaxe;->o(Laaxe;)Laawz;

    .line 722
    .line 723
    .line 724
    move-result-object p1

    .line 725
    invoke-virtual {p1, p0}, Laawz;->au(Ljava/lang/String;)V

    .line 726
    .line 727
    .line 728
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 729
    .line 730
    .line 731
    move-result-object p0

    .line 732
    move-object v5, p0

    .line 733
    check-cast v5, Lodd;

    .line 734
    .line 735
    return-object v5

    .line 736
    :pswitch_12
    move-object v1, p1

    .line 737
    move-object p1, v1

    .line 738
    check-cast p1, Ljava/lang/Boolean;

    .line 739
    .line 740
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 741
    .line 742
    .line 743
    move-result p1

    .line 744
    if-eqz p1, :cond_9

    .line 745
    .line 746
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 747
    .line 748
    check-cast p0, Lnvo;

    .line 749
    .line 750
    iget-object p0, p0, Lnvo;->b:Lwsj;

    .line 751
    .line 752
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 753
    .line 754
    .line 755
    move-result-object p0

    .line 756
    check-cast p0, Ljava/lang/Boolean;

    .line 757
    .line 758
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 759
    .line 760
    .line 761
    move-result p0

    .line 762
    if-nez p0, :cond_a

    .line 763
    .line 764
    :cond_9
    move v6, v7

    .line 765
    :cond_a
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 766
    .line 767
    .line 768
    move-result-object v5

    .line 769
    return-object v5

    .line 770
    :pswitch_13
    move-object v1, p1

    .line 771
    move-object p1, v1

    .line 772
    check-cast p1, Lodd;

    .line 773
    .line 774
    iget-object p0, p0, Locl;->a:Ljava/lang/Object;

    .line 775
    .line 776
    check-cast p0, Locz;

    .line 777
    .line 778
    invoke-static {p0}, Locn;->c(Locz;)Ljava/lang/String;

    .line 779
    .line 780
    .line 781
    move-result-object p0

    .line 782
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 783
    .line 784
    .line 785
    iget-object p1, p1, Lodd;->b:Laayf;

    .line 786
    .line 787
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 788
    .line 789
    .line 790
    move-result-object p0

    .line 791
    check-cast p0, Lodc;

    .line 792
    .line 793
    if-nez p0, :cond_b

    .line 794
    .line 795
    move-object p0, v5

    .line 796
    :cond_b
    if-eqz p0, :cond_11

    .line 797
    .line 798
    iget-object p1, p0, Lodc;->c:Ljava/lang/String;

    .line 799
    .line 800
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 801
    .line 802
    .line 803
    move-result-object p1

    .line 804
    iget-object p0, p0, Lodc;->d:Ljava/lang/String;

    .line 805
    .line 806
    new-instance v5, Lpix;

    .line 807
    .line 808
    invoke-direct {v5, p1, p0}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 809
    .line 810
    .line 811
    return-object v5

    .line 812
    :goto_6
    iget-object v2, p0, Lrdn;->k:[Ljava/lang/String;

    .line 813
    .line 814
    array-length v3, v2

    .line 815
    if-ge v1, v3, :cond_10

    .line 816
    .line 817
    aget-object v2, v2, v1

    .line 818
    .line 819
    iget-object v3, p0, Lrdn;->l:[Laayc;

    .line 820
    .line 821
    aget-object v3, v3, v1

    .line 822
    .line 823
    const-string v4, "_blob_"

    .line 824
    .line 825
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 826
    .line 827
    .line 828
    move-result v4

    .line 829
    if-eqz v4, :cond_c

    .line 830
    .line 831
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getBlob(I)[B

    .line 832
    .line 833
    .line 834
    move-result-object v2

    .line 835
    iput-object v2, v0, Lacdp;->d:Ljava/lang/Object;

    .line 836
    .line 837
    goto/16 :goto_8

    .line 838
    .line 839
    :cond_c
    const-string v4, "_file_id_"

    .line 840
    .line 841
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 842
    .line 843
    .line 844
    move-result v4

    .line 845
    if-eqz v4, :cond_d

    .line 846
    .line 847
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 848
    .line 849
    .line 850
    move-result-object v3

    .line 851
    invoke-static {v3}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 852
    .line 853
    .line 854
    move-result-object v3

    .line 855
    invoke-virtual {v0, v2, v3}, Lacdp;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 856
    .line 857
    .line 858
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 859
    .line 860
    .line 861
    move-result v2

    .line 862
    if-nez v2, :cond_f

    .line 863
    .line 864
    iget-object v2, p0, Lrdn;->f:Ljava/io/File;

    .line 865
    .line 866
    new-instance v4, Ljava/io/File;

    .line 867
    .line 868
    invoke-direct {v4, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 869
    .line 870
    .line 871
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 872
    .line 873
    .line 874
    move-result-object v2

    .line 875
    iput-object v2, v0, Lacdp;->e:Ljava/lang/Object;

    .line 876
    .line 877
    goto/16 :goto_8

    .line 878
    .line 879
    :cond_d
    sget-object v4, Laayc;->a:Laayc;

    .line 880
    .line 881
    invoke-virtual {v3}, Laayc;->ordinal()I

    .line 882
    .line 883
    .line 884
    move-result v3

    .line 885
    packed-switch v3, :pswitch_data_1

    .line 886
    .line 887
    .line 888
    goto :goto_8

    .line 889
    :pswitch_14
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getInt(I)I

    .line 890
    .line 891
    .line 892
    move-result v3

    .line 893
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 894
    .line 895
    .line 896
    move-result-object v4

    .line 897
    invoke-virtual {v4, v2, v3}, Llut;->B(Ljava/lang/String;I)V

    .line 898
    .line 899
    .line 900
    goto :goto_8

    .line 901
    :pswitch_15
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getBlob(I)[B

    .line 902
    .line 903
    .line 904
    move-result-object v3

    .line 905
    invoke-static {v3}, Laawg;->s([B)Laawg;

    .line 906
    .line 907
    .line 908
    move-result-object v3

    .line 909
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 910
    .line 911
    .line 912
    move-result-object v4

    .line 913
    invoke-virtual {v4, v2, v3}, Llut;->y(Ljava/lang/String;Laawg;)V

    .line 914
    .line 915
    .line 916
    goto :goto_8

    .line 917
    :pswitch_16
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 918
    .line 919
    .line 920
    move-result-object v3

    .line 921
    invoke-static {v3}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 922
    .line 923
    .line 924
    move-result-object v3

    .line 925
    invoke-virtual {v0, v2, v3}, Lacdp;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 926
    .line 927
    .line 928
    goto :goto_8

    .line 929
    :pswitch_17
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getInt(I)I

    .line 930
    .line 931
    .line 932
    move-result v3

    .line 933
    if-eqz v3, :cond_e

    .line 934
    .line 935
    move v3, v6

    .line 936
    goto :goto_7

    .line 937
    :cond_e
    move v3, v7

    .line 938
    :goto_7
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 939
    .line 940
    .line 941
    move-result-object v4

    .line 942
    invoke-virtual {v4, v2, v3}, Llut;->x(Ljava/lang/String;Z)V

    .line 943
    .line 944
    .line 945
    goto :goto_8

    .line 946
    :pswitch_18
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getDouble(I)D

    .line 947
    .line 948
    .line 949
    move-result-wide v3

    .line 950
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 951
    .line 952
    .line 953
    move-result-object v5

    .line 954
    invoke-virtual {v5, v2, v3, v4}, Llut;->z(Ljava/lang/String;D)V

    .line 955
    .line 956
    .line 957
    goto :goto_8

    .line 958
    :pswitch_19
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getFloat(I)F

    .line 959
    .line 960
    .line 961
    move-result v3

    .line 962
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 963
    .line 964
    .line 965
    move-result-object v4

    .line 966
    invoke-virtual {v4, v2, v3}, Llut;->A(Ljava/lang/String;F)V

    .line 967
    .line 968
    .line 969
    goto :goto_8

    .line 970
    :pswitch_1a
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getLong(I)J

    .line 971
    .line 972
    .line 973
    move-result-wide v3

    .line 974
    invoke-virtual {v0, v2, v3, v4}, Lacdp;->h(Ljava/lang/String;J)V

    .line 975
    .line 976
    .line 977
    goto :goto_8

    .line 978
    :pswitch_1b
    invoke-interface {p1, v1}, Landroid/database/Cursor;->getInt(I)I

    .line 979
    .line 980
    .line 981
    move-result v3

    .line 982
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 983
    .line 984
    .line 985
    move-result-object v4

    .line 986
    invoke-virtual {v4, v2, v3}, Llut;->B(Ljava/lang/String;I)V

    .line 987
    .line 988
    .line 989
    :cond_f
    :goto_8
    add-int/lit8 v1, v1, 0x1

    .line 990
    .line 991
    goto/16 :goto_6

    .line 992
    .line 993
    :cond_10
    invoke-virtual {v0}, Lacdp;->g()Lrcu;

    .line 994
    .line 995
    .line 996
    move-result-object v5

    .line 997
    :cond_11
    return-object v5

    .line 998
    nop

    .line 999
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

    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
    .end packed-switch
.end method
