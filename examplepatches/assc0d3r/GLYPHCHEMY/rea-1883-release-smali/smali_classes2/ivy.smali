.class public final synthetic Livy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Livy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Livy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Livy;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Livy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Livy;->b:Ljava/lang/Object;

    iput-object p2, p0, Livy;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Livy;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0x9

    .line 6
    .line 7
    const-class v3, Ljava/lang/Throwable;

    .line 8
    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x5

    .line 11
    const-string v6, "SpeechPackManager.java"

    .line 12
    .line 13
    const/16 v7, 0xa

    .line 14
    .line 15
    const-string v8, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager"

    .line 16
    .line 17
    const/4 v9, 0x3

    .line 18
    const/4 v10, 0x2

    .line 19
    const/4 v11, 0x0

    .line 20
    const/4 v12, 0x1

    .line 21
    const/4 v13, 0x0

    .line 22
    packed-switch v1, :pswitch_data_0

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Livy;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v1, Llba;

    .line 28
    .line 29
    iget-object v1, v1, Llba;->g:Lxnu;

    .line 30
    .line 31
    move-object/from16 v2, p1

    .line 32
    .line 33
    check-cast v2, Ljava/nio/channels/WritableByteChannel;

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {v0, v2}, Llbt;->b(Ljava/nio/channels/WritableByteChannel;)Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    return-object v0

    .line 45
    :pswitch_0
    move-object/from16 v1, p1

    .line 46
    .line 47
    check-cast v1, Ljava/lang/Void;

    .line 48
    .line 49
    iget-object v1, v0, Livy;->a:Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v2, Llba;->a:Ljava/util/regex/Pattern;

    .line 52
    .line 53
    invoke-interface {v1}, Llbt;->a()I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    const/16 v3, 0xce

    .line 58
    .line 59
    if-eq v2, v3, :cond_0

    .line 60
    .line 61
    const-wide/16 v2, 0x0

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_0
    invoke-interface {v1}, Llbt;->d()Ljava/util/Map;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    const-string v3, "Content-Range"

    .line 69
    .line 70
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    check-cast v2, Ljava/util/List;

    .line 75
    .line 76
    if-eqz v2, :cond_1

    .line 77
    .line 78
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    if-nez v3, :cond_1

    .line 83
    .line 84
    move v3, v12

    .line 85
    goto :goto_0

    .line 86
    :cond_1
    move v3, v13

    .line 87
    :goto_0
    new-array v4, v13, [Ljava/lang/Object;

    .line 88
    .line 89
    const-string v5, "Host returned 206/PARTIAL response code but didn\'t provide a \'Content-Range\' response header"

    .line 90
    .line 91
    invoke-static {v3, v5, v4}, Llba;->c(ZLjava/lang/String;[Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    invoke-static {v2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    check-cast v2, Ljava/lang/String;

    .line 102
    .line 103
    sget-object v3, Llba;->a:Ljava/util/regex/Pattern;

    .line 104
    .line 105
    invoke-virtual {v3, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->matches()Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-eqz v5, :cond_2

    .line 114
    .line 115
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->groupCount()I

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    if-lez v5, :cond_2

    .line 120
    .line 121
    move v5, v12

    .line 122
    goto :goto_1

    .line 123
    :cond_2
    move v5, v13

    .line 124
    :goto_1
    invoke-virtual {v3}, Ljava/util/regex/Pattern;->pattern()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    new-array v6, v10, [Ljava/lang/Object;

    .line 129
    .line 130
    aput-object v2, v6, v13

    .line 131
    .line 132
    aput-object v3, v6, v12

    .line 133
    .line 134
    const-string v2, "Content-Range response header didn\'t match expected pattern. Was \'%s\', expected \'%s\'"

    .line 135
    .line 136
    invoke-static {v5, v2, v6}, Llba;->c(ZLjava/lang/String;[Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v4, v12}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    invoke-static {v2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    invoke-static {v2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 147
    .line 148
    .line 149
    move-result-wide v2

    .line 150
    :goto_2
    move-wide v4, v2

    .line 151
    invoke-interface {v1}, Llbt;->d()Ljava/util/Map;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    const-string v3, "ETag"

    .line 156
    .line 157
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    check-cast v2, Ljava/util/List;

    .line 162
    .line 163
    if-eqz v2, :cond_3

    .line 164
    .line 165
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-nez v3, :cond_3

    .line 170
    .line 171
    invoke-interface {v2, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v2

    .line 175
    check-cast v2, Ljava/lang/String;

    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_3
    const-string v2, ""

    .line 179
    .line 180
    :goto_3
    iget-object v3, v0, Livy;->b:Ljava/lang/Object;

    .line 181
    .line 182
    invoke-static {v1}, Llba;->a(Llbt;)J

    .line 183
    .line 184
    .line 185
    move-result-wide v0

    .line 186
    new-instance v6, Llav;

    .line 187
    .line 188
    invoke-direct {v6, v2, v0, v1}, Llav;-><init>(Ljava/lang/String;J)V

    .line 189
    .line 190
    .line 191
    move-object v0, v3

    .line 192
    check-cast v0, Lvnn;

    .line 193
    .line 194
    invoke-virtual {v0}, Lvnn;->b()Lycb;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    new-instance v2, Lvnm;

    .line 199
    .line 200
    const/4 v7, 0x0

    .line 201
    invoke-direct/range {v2 .. v7}, Lvnm;-><init>(Ljava/lang/Object;JLjava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    iget-object v0, v0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 205
    .line 206
    invoke-static {v1, v2, v0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    return-object v0

    .line 211
    :pswitch_1
    move-object/from16 v1, p1

    .line 212
    .line 213
    check-cast v1, Luhz;

    .line 214
    .line 215
    sget-object v2, Lksp;->a:Lxhg;

    .line 216
    .line 217
    const-string v2, "isPackAvailableToDownload"

    .line 218
    .line 219
    if-nez v1, :cond_4

    .line 220
    .line 221
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 222
    .line 223
    sget-object v1, Lksp;->a:Lxhg;

    .line 224
    .line 225
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    check-cast v1, Lxhd;

    .line 230
    .line 231
    const/16 v3, 0xe0

    .line 232
    .line 233
    invoke-interface {v1, v8, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    check-cast v1, Lxhd;

    .line 238
    .line 239
    const-string v2, "isPackAvailableToDownload() : No manifest for URL %s"

    .line 240
    .line 241
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 242
    .line 243
    .line 244
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 245
    .line 246
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    return-object v0

    .line 251
    :cond_4
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 252
    .line 253
    invoke-virtual {v1}, Luhz;->i()Ljava/util/Collection;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    move-object v3, v0

    .line 258
    check-cast v3, Lskw;

    .line 259
    .line 260
    invoke-static {v1, v3}, Lksr;->b(Ljava/util/Collection;Lskw;)Lulo;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    if-nez v1, :cond_5

    .line 265
    .line 266
    move v12, v13

    .line 267
    :cond_5
    if-nez v12, :cond_6

    .line 268
    .line 269
    sget-object v1, Lksp;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v1

    .line 275
    check-cast v1, Lxhd;

    .line 276
    .line 277
    const/16 v3, 0xe8

    .line 278
    .line 279
    invoke-interface {v1, v8, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    check-cast v1, Lxhd;

    .line 284
    .line 285
    const-string v2, "isPackAvailableToDownload() : No pack for language tag %s"

    .line 286
    .line 287
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    :cond_6
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    return-object v0

    .line 299
    :pswitch_2
    move-object/from16 v2, p1

    .line 300
    .line 301
    check-cast v2, Ljava/lang/Integer;

    .line 302
    .line 303
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 304
    .line 305
    .line 306
    move-result v1

    .line 307
    iget-object v3, v0, Livy;->a:Ljava/lang/Object;

    .line 308
    .line 309
    const/4 v4, -0x1

    .line 310
    if-ne v1, v4, :cond_7

    .line 311
    .line 312
    sget-object v0, Lksp;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Lxhd;

    .line 319
    .line 320
    const-string v1, "getLanguageTagAssociatedWithPackName"

    .line 321
    .line 322
    const/16 v2, 0x296

    .line 323
    .line 324
    invoke-interface {v0, v8, v1, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    check-cast v0, Lxhd;

    .line 329
    .line 330
    check-cast v3, Lksp;

    .line 331
    .line 332
    iget-object v1, v3, Lksp;->e:Ljava/lang/String;

    .line 333
    .line 334
    const-string v2, "Could not find registered version for superpack %s"

    .line 335
    .line 336
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 337
    .line 338
    .line 339
    invoke-static {v11}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    return-object v0

    .line 344
    :cond_7
    move-object v1, v3

    .line 345
    iget-object v3, v0, Livy;->b:Ljava/lang/Object;

    .line 346
    .line 347
    move-object v6, v1

    .line 348
    check-cast v6, Lksp;

    .line 349
    .line 350
    iget-object v0, v6, Lksp;->c:Lfza;

    .line 351
    .line 352
    iget-object v4, v6, Lksp;->e:Ljava/lang/String;

    .line 353
    .line 354
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 355
    .line 356
    .line 357
    move-result v5

    .line 358
    invoke-interface {v0, v4, v5}, Lfza;->h(Ljava/lang/String;I)Lycb;

    .line 359
    .line 360
    .line 361
    move-result-object v7

    .line 362
    new-instance v0, Lfnx;

    .line 363
    .line 364
    const/16 v4, 0x13

    .line 365
    .line 366
    const/4 v5, 0x0

    .line 367
    invoke-direct/range {v0 .. v5}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 368
    .line 369
    .line 370
    iget-object v1, v6, Lksp;->d:Ljava/util/concurrent/Executor;

    .line 371
    .line 372
    invoke-static {v7, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    return-object v0

    .line 377
    :pswitch_3
    invoke-static/range {p1 .. p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/Translator;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 382
    .line 383
    if-eqz v1, :cond_8

    .line 384
    .line 385
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/Translator;)V

    .line 386
    .line 387
    .line 388
    :cond_8
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 389
    .line 390
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    return-object v0

    .line 395
    :pswitch_4
    move-object/from16 v1, p1

    .line 396
    .line 397
    check-cast v1, Luhz;

    .line 398
    .line 399
    iget-object v2, v0, Livy;->a:Ljava/lang/Object;

    .line 400
    .line 401
    const-string v3, "sync"

    .line 402
    .line 403
    const-string v4, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/sanitycheckeval/superpacks/SanityCheckEvalSuperpacksManager"

    .line 404
    .line 405
    const-string v5, "SanityCheckEvalSuperpacksManager.java"

    .line 406
    .line 407
    if-nez v1, :cond_9

    .line 408
    .line 409
    sget-object v0, Lkjk;->a:Lxhg;

    .line 410
    .line 411
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    check-cast v0, Lxhd;

    .line 416
    .line 417
    const/16 v1, 0xf9

    .line 418
    .line 419
    invoke-interface {v0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    check-cast v0, Lxhd;

    .line 424
    .line 425
    const-string v1, "sync() : Manifest = null"

    .line 426
    .line 427
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    check-cast v2, Lkjk;

    .line 431
    .line 432
    iget-object v0, v2, Lkjk;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 433
    .line 434
    invoke-virtual {v0, v11}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 435
    .line 436
    .line 437
    sget-object v0, Lxed;->a:Lwyx;

    .line 438
    .line 439
    invoke-static {v0, v0, v11, v11, v12}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 440
    .line 441
    .line 442
    move-result-object v0

    .line 443
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    return-object v0

    .line 448
    :cond_9
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 449
    .line 450
    sget-object v6, Lkjk;->a:Lxhg;

    .line 451
    .line 452
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 453
    .line 454
    .line 455
    move-result-object v6

    .line 456
    check-cast v6, Lxhd;

    .line 457
    .line 458
    const/16 v7, 0xfe

    .line 459
    .line 460
    invoke-interface {v6, v4, v3, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 461
    .line 462
    .line 463
    move-result-object v3

    .line 464
    check-cast v3, Lxhd;

    .line 465
    .line 466
    const-string v4, "sync() : Manifest version %d"

    .line 467
    .line 468
    invoke-virtual {v1}, Luhz;->a()I

    .line 469
    .line 470
    .line 471
    move-result v5

    .line 472
    invoke-interface {v3, v4, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 473
    .line 474
    .line 475
    check-cast v2, Lkjk;

    .line 476
    .line 477
    iget-object v3, v2, Lkjk;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 478
    .line 479
    invoke-virtual {v3, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 480
    .line 481
    .line 482
    iget-object v1, v2, Lkjk;->c:Lfza;

    .line 483
    .line 484
    new-instance v2, Lkji;

    .line 485
    .line 486
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 487
    .line 488
    .line 489
    check-cast v0, Lukc;

    .line 490
    .line 491
    const-string v3, "sanitycheckevaluation"

    .line 492
    .line 493
    invoke-interface {v1, v3, v2, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 494
    .line 495
    .line 496
    move-result-object v0

    .line 497
    return-object v0

    .line 498
    :pswitch_5
    move-object/from16 v1, p1

    .line 499
    .line 500
    check-cast v1, Lpho;

    .line 501
    .line 502
    invoke-interface {v1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    iget-object v3, v0, Livy;->a:Ljava/lang/Object;

    .line 507
    .line 508
    check-cast v3, Landroid/content/Context;

    .line 509
    .line 510
    invoke-static {v3, v2}, Lfhf;->bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I

    .line 511
    .line 512
    .line 513
    move-result v2

    .line 514
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 515
    .line 516
    .line 517
    move-result-object v3

    .line 518
    invoke-interface {v1}, Lpho;->q()Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v1

    .line 522
    new-array v4, v12, [Ltuh;

    .line 523
    .line 524
    invoke-static {v2}, Ltuq;->g(I)Ltuh;

    .line 525
    .line 526
    .line 527
    move-result-object v2

    .line 528
    aput-object v2, v4, v13

    .line 529
    .line 530
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 531
    .line 532
    invoke-interface {v0, v3, v1, v4}, Lphq;->i(Lskw;Ljava/lang/String;[Ltuh;)Lycb;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    return-object v0

    .line 537
    :pswitch_6
    move-object/from16 v1, p1

    .line 538
    .line 539
    check-cast v1, Luiu;

    .line 540
    .line 541
    iget-object v1, v0, Livy;->a:Ljava/lang/Object;

    .line 542
    .line 543
    check-cast v1, Lkgk;

    .line 544
    .line 545
    iget-object v1, v1, Lkgk;->c:Lfza;

    .line 546
    .line 547
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 548
    .line 549
    check-cast v0, Ljava/lang/String;

    .line 550
    .line 551
    invoke-interface {v1, v0}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    return-object v0

    .line 556
    :pswitch_7
    move-object/from16 v1, p1

    .line 557
    .line 558
    check-cast v1, Luhz;

    .line 559
    .line 560
    new-instance v1, Ljzo;

    .line 561
    .line 562
    invoke-direct {v1, v13}, Ljzo;-><init>(I)V

    .line 563
    .line 564
    .line 565
    iget-object v2, v0, Livy;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast v2, Ljzq;

    .line 568
    .line 569
    iget-object v3, v2, Ljzq;->c:Ljava/lang/String;

    .line 570
    .line 571
    iget-object v2, v2, Ljzq;->d:Lfza;

    .line 572
    .line 573
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 574
    .line 575
    check-cast v0, Lukc;

    .line 576
    .line 577
    invoke-interface {v2, v3, v1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    return-object v0

    .line 582
    :pswitch_8
    move-object/from16 v1, p1

    .line 583
    .line 584
    check-cast v1, Lwyx;

    .line 585
    .line 586
    iget-object v2, v0, Livy;->b:Ljava/lang/Object;

    .line 587
    .line 588
    invoke-static {v2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 589
    .line 590
    .line 591
    move-result-object v2

    .line 592
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 593
    .line 594
    .line 595
    move-result-object v3

    .line 596
    new-instance v6, Ljhb;

    .line 597
    .line 598
    invoke-direct {v6, v7}, Ljhb;-><init>(I)V

    .line 599
    .line 600
    .line 601
    invoke-interface {v3, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 602
    .line 603
    .line 604
    move-result-object v3

    .line 605
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 606
    .line 607
    move-object v13, v0

    .line 608
    check-cast v13, Ljhl;

    .line 609
    .line 610
    iget v6, v13, Ljhl;->h:I

    .line 611
    .line 612
    int-to-long v7, v6

    .line 613
    shl-long/2addr v7, v12

    .line 614
    invoke-interface {v3, v7, v8}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 615
    .line 616
    .line 617
    move-result-object v3

    .line 618
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 619
    .line 620
    invoke-interface {v3, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 621
    .line 622
    .line 623
    move-result-object v3

    .line 624
    check-cast v3, Lwyx;

    .line 625
    .line 626
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 627
    .line 628
    .line 629
    move-result v8

    .line 630
    if-eqz v8, :cond_a

    .line 631
    .line 632
    iget-object v3, v13, Ljhl;->c:Lntb;

    .line 633
    .line 634
    const-string v5, "curated_ek"

    .line 635
    .line 636
    invoke-interface {v3, v5}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 637
    .line 638
    .line 639
    move-result-object v3

    .line 640
    new-instance v5, Ljhi;

    .line 641
    .line 642
    invoke-direct {v5, v4}, Ljhi;-><init>(I)V

    .line 643
    .line 644
    .line 645
    iget-object v4, v13, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 646
    .line 647
    invoke-virtual {v3, v5, v4}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 648
    .line 649
    .line 650
    move-result-object v3

    .line 651
    goto :goto_4

    .line 652
    :cond_a
    iget-object v4, v13, Ljhl;->c:Lntb;

    .line 653
    .line 654
    invoke-interface {v4, v3, v11, v6}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 655
    .line 656
    .line 657
    move-result-object v3

    .line 658
    new-instance v4, Ljhi;

    .line 659
    .line 660
    invoke-direct {v4, v5}, Ljhi;-><init>(I)V

    .line 661
    .line 662
    .line 663
    iget-object v5, v13, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 664
    .line 665
    invoke-virtual {v3, v4, v5}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 666
    .line 667
    .line 668
    move-result-object v3

    .line 669
    :goto_4
    sget-object v4, Ljhn;->c:Lomh;

    .line 670
    .line 671
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 672
    .line 673
    .line 674
    move-result-object v4

    .line 675
    check-cast v4, Ljava/lang/Long;

    .line 676
    .line 677
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 678
    .line 679
    .line 680
    move-result v4

    .line 681
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 682
    .line 683
    .line 684
    move-result-object v1

    .line 685
    const-wide/16 v5, 0x28

    .line 686
    .line 687
    invoke-interface {v1, v5, v6}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 688
    .line 689
    .line 690
    move-result-object v1

    .line 691
    invoke-interface {v1, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v1

    .line 695
    check-cast v1, Lwyx;

    .line 696
    .line 697
    const/16 v5, 0x2c

    .line 698
    .line 699
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    .line 700
    .line 701
    .line 702
    move-result-object v5

    .line 703
    invoke-virtual {v5}, Lwsg;->a()Lwsg;

    .line 704
    .line 705
    .line 706
    move-result-object v5

    .line 707
    sget-object v6, Lntc;->c:Lomh;

    .line 708
    .line 709
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 710
    .line 711
    .line 712
    move-result-object v6

    .line 713
    check-cast v6, Ljava/lang/CharSequence;

    .line 714
    .line 715
    invoke-virtual {v5, v6}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 716
    .line 717
    .line 718
    move-result-object v5

    .line 719
    invoke-static {v5}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 720
    .line 721
    .line 722
    move-result-object v5

    .line 723
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 724
    .line 725
    .line 726
    move-result v6

    .line 727
    if-nez v6, :cond_b

    .line 728
    .line 729
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 730
    .line 731
    .line 732
    move-result v6

    .line 733
    if-nez v6, :cond_b

    .line 734
    .line 735
    int-to-float v6, v4

    .line 736
    invoke-virtual {v1}, Lwyx;->size()I

    .line 737
    .line 738
    .line 739
    move-result v8

    .line 740
    int-to-float v8, v8

    .line 741
    invoke-virtual {v5}, Lwyx;->size()I

    .line 742
    .line 743
    .line 744
    move-result v12

    .line 745
    int-to-float v12, v12

    .line 746
    div-float/2addr v6, v8

    .line 747
    const/high16 v8, 0x3f800000    # 1.0f

    .line 748
    .line 749
    invoke-static {v6, v8, v12}, Lbou;->q(FFF)F

    .line 750
    .line 751
    .line 752
    move-result v6

    .line 753
    float-to-double v14, v6

    .line 754
    invoke-static {v14, v15}, Ljava/lang/Math;->ceil(D)D

    .line 755
    .line 756
    .line 757
    move-result-wide v14

    .line 758
    double-to-int v6, v14

    .line 759
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 760
    .line 761
    .line 762
    move-result-object v1

    .line 763
    new-instance v8, Lhrp;

    .line 764
    .line 765
    invoke-direct {v8, v5, v6, v9}, Lhrp;-><init>(Ljava/lang/Object;II)V

    .line 766
    .line 767
    .line 768
    invoke-interface {v1, v8}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 769
    .line 770
    .line 771
    move-result-object v1

    .line 772
    invoke-interface {v1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 773
    .line 774
    .line 775
    move-result-object v1

    .line 776
    invoke-interface {v1, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 777
    .line 778
    .line 779
    move-result-object v1

    .line 780
    check-cast v1, Lwyx;

    .line 781
    .line 782
    goto :goto_5

    .line 783
    :cond_b
    sget-object v1, Lxed;->a:Lwyx;

    .line 784
    .line 785
    :goto_5
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 786
    .line 787
    .line 788
    move-result v5

    .line 789
    if-eqz v5, :cond_c

    .line 790
    .line 791
    sget-object v1, Lxed;->a:Lwyx;

    .line 792
    .line 793
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 794
    .line 795
    .line 796
    move-result-object v1

    .line 797
    goto :goto_6

    .line 798
    :cond_c
    iget-object v5, v13, Ljhl;->c:Lntb;

    .line 799
    .line 800
    invoke-interface {v5, v1, v11, v4}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 801
    .line 802
    .line 803
    move-result-object v1

    .line 804
    :goto_6
    new-instance v5, Lfnw;

    .line 805
    .line 806
    invoke-direct {v5, v0, v4, v10}, Lfnw;-><init>(Ljava/lang/Object;II)V

    .line 807
    .line 808
    .line 809
    iget-object v0, v13, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 810
    .line 811
    invoke-virtual {v1, v5, v0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 816
    .line 817
    .line 818
    move-result-object v14

    .line 819
    invoke-static {v3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 820
    .line 821
    .line 822
    move-result-object v15

    .line 823
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 824
    .line 825
    .line 826
    move-result-object v16

    .line 827
    sget-object v0, Ljhn;->d:Lomh;

    .line 828
    .line 829
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    move-result-object v0

    .line 833
    check-cast v0, Ljava/lang/Long;

    .line 834
    .line 835
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 836
    .line 837
    .line 838
    move-result v18

    .line 839
    const/16 v17, 0x0

    .line 840
    .line 841
    invoke-virtual/range {v13 .. v18}, Ljhl;->e(Lwyx;Lwyx;Lwyx;ZI)Lorm;

    .line 842
    .line 843
    .line 844
    move-result-object v0

    .line 845
    return-object v0

    .line 846
    :pswitch_9
    iget-object v1, v0, Livy;->b:Ljava/lang/Object;

    .line 847
    .line 848
    check-cast v1, Lnvp;

    .line 849
    .line 850
    iget v3, v1, Lnvp;->b:I

    .line 851
    .line 852
    move-object/from16 v6, p1

    .line 853
    .line 854
    check-cast v6, Lwyx;

    .line 855
    .line 856
    if-gtz v3, :cond_d

    .line 857
    .line 858
    sget-object v0, Lxed;->a:Lwyx;

    .line 859
    .line 860
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 861
    .line 862
    .line 863
    move-result-object v0

    .line 864
    return-object v0

    .line 865
    :cond_d
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 866
    .line 867
    .line 868
    move-result-object v7

    .line 869
    new-instance v8, Lnve;

    .line 870
    .line 871
    invoke-direct {v8, v12}, Lnve;-><init>(I)V

    .line 872
    .line 873
    .line 874
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 875
    .line 876
    .line 877
    move-result-object v7

    .line 878
    sget-object v8, Lwwd;->a:Lj$/util/stream/Collector;

    .line 879
    .line 880
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 881
    .line 882
    .line 883
    move-result-object v7

    .line 884
    check-cast v7, Lwyx;

    .line 885
    .line 886
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    .line 887
    .line 888
    .line 889
    move-result v7

    .line 890
    if-eqz v7, :cond_e

    .line 891
    .line 892
    sget-object v0, Lxed;->a:Lwyx;

    .line 893
    .line 894
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 895
    .line 896
    .line 897
    move-result-object v0

    .line 898
    return-object v0

    .line 899
    :cond_e
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 900
    .line 901
    iget v1, v1, Lnvp;->a:I

    .line 902
    .line 903
    check-cast v0, Ljak;

    .line 904
    .line 905
    iget-object v0, v0, Ljak;->a:Lntb;

    .line 906
    .line 907
    if-eqz v1, :cond_10

    .line 908
    .line 909
    if-eq v1, v10, :cond_f

    .line 910
    .line 911
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 912
    .line 913
    .line 914
    move-result-object v1

    .line 915
    new-instance v4, Lnuz;

    .line 916
    .line 917
    invoke-direct {v4, v10}, Lnuz;-><init>(I)V

    .line 918
    .line 919
    .line 920
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 921
    .line 922
    .line 923
    move-result-object v1

    .line 924
    new-instance v4, Lnve;

    .line 925
    .line 926
    invoke-direct {v4, v13}, Lnve;-><init>(I)V

    .line 927
    .line 928
    .line 929
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 930
    .line 931
    .line 932
    move-result-object v1

    .line 933
    invoke-interface {v1, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 934
    .line 935
    .line 936
    move-result-object v1

    .line 937
    check-cast v1, Lwyx;

    .line 938
    .line 939
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 940
    .line 941
    .line 942
    move-result-object v4

    .line 943
    new-instance v5, Lnuz;

    .line 944
    .line 945
    invoke-direct {v5, v9}, Lnuz;-><init>(I)V

    .line 946
    .line 947
    .line 948
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 949
    .line 950
    .line 951
    move-result-object v4

    .line 952
    invoke-interface {v4, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 953
    .line 954
    .line 955
    move-result-object v4

    .line 956
    check-cast v4, Lwyx;

    .line 957
    .line 958
    invoke-interface {v0, v1, v11, v3}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 959
    .line 960
    .line 961
    move-result-object v1

    .line 962
    new-instance v5, Lnta;

    .line 963
    .line 964
    invoke-direct {v5, v2}, Lnta;-><init>(I)V

    .line 965
    .line 966
    .line 967
    sget-object v2, Lnqi;->b:Lnqi;

    .line 968
    .line 969
    invoke-virtual {v1, v5, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 970
    .line 971
    .line 972
    move-result-object v1

    .line 973
    invoke-static {v0, v4, v12, v3}, Lnvg;->a(Lntb;Lwyx;ZI)Lorm;

    .line 974
    .line 975
    .line 976
    move-result-object v0

    .line 977
    new-array v4, v10, [Lycb;

    .line 978
    .line 979
    aput-object v1, v4, v13

    .line 980
    .line 981
    aput-object v0, v4, v12

    .line 982
    .line 983
    invoke-static {v4}, Lorm;->L([Lycb;)Llut;

    .line 984
    .line 985
    .line 986
    move-result-object v4

    .line 987
    new-instance v5, Loic;

    .line 988
    .line 989
    invoke-direct {v5, v1, v0, v3, v12}, Loic;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 990
    .line 991
    .line 992
    invoke-virtual {v4, v5, v2}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 993
    .line 994
    .line 995
    move-result-object v0

    .line 996
    return-object v0

    .line 997
    :cond_f
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 998
    .line 999
    .line 1000
    move-result-object v1

    .line 1001
    new-instance v2, Lnuz;

    .line 1002
    .line 1003
    invoke-direct {v2, v4}, Lnuz;-><init>(I)V

    .line 1004
    .line 1005
    .line 1006
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v1

    .line 1010
    new-instance v2, Lnve;

    .line 1011
    .line 1012
    invoke-direct {v2, v13}, Lnve;-><init>(I)V

    .line 1013
    .line 1014
    .line 1015
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v1

    .line 1019
    invoke-interface {v1, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v1

    .line 1023
    check-cast v1, Lwyx;

    .line 1024
    .line 1025
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v2

    .line 1029
    new-instance v4, Lnuz;

    .line 1030
    .line 1031
    invoke-direct {v4, v5}, Lnuz;-><init>(I)V

    .line 1032
    .line 1033
    .line 1034
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v2

    .line 1038
    invoke-interface {v2, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v2

    .line 1042
    check-cast v2, Lwyx;

    .line 1043
    .line 1044
    invoke-interface {v0, v1, v11, v3}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v1

    .line 1048
    new-instance v4, Lgae;

    .line 1049
    .line 1050
    const/4 v5, 0x6

    .line 1051
    invoke-direct {v4, v3, v0, v2, v5}, Lgae;-><init>(ILjava/lang/Object;Ljava/lang/Object;I)V

    .line 1052
    .line 1053
    .line 1054
    sget-object v0, Lnqi;->b:Lnqi;

    .line 1055
    .line 1056
    invoke-virtual {v1, v4, v0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 1057
    .line 1058
    .line 1059
    move-result-object v0

    .line 1060
    return-object v0

    .line 1061
    :cond_10
    invoke-static {v0, v6, v13, v3}, Lnvg;->a(Lntb;Lwyx;ZI)Lorm;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v0

    .line 1065
    return-object v0

    .line 1066
    :pswitch_a
    move-object/from16 v1, p1

    .line 1067
    .line 1068
    check-cast v1, Ljie;

    .line 1069
    .line 1070
    iget-object v2, v1, Ljie;->b:Laaxu;

    .line 1071
    .line 1072
    invoke-interface {v2}, Laaxu;->size()I

    .line 1073
    .line 1074
    .line 1075
    iget-object v2, v1, Ljie;->b:Laaxu;

    .line 1076
    .line 1077
    invoke-interface {v2}, Laaxu;->size()I

    .line 1078
    .line 1079
    .line 1080
    move-result v2

    .line 1081
    if-nez v2, :cond_11

    .line 1082
    .line 1083
    sget-object v0, Lxed;->a:Lwyx;

    .line 1084
    .line 1085
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 1086
    .line 1087
    .line 1088
    move-result-object v0

    .line 1089
    return-object v0

    .line 1090
    :cond_11
    iget-object v2, v0, Livy;->a:Ljava/lang/Object;

    .line 1091
    .line 1092
    check-cast v2, Ljaf;

    .line 1093
    .line 1094
    iget-object v3, v2, Ljaf;->b:Landroid/content/Context;

    .line 1095
    .line 1096
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v3

    .line 1100
    const-class v4, Ljih;

    .line 1101
    .line 1102
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v3

    .line 1106
    check-cast v3, Ljih;

    .line 1107
    .line 1108
    if-nez v3, :cond_12

    .line 1109
    .line 1110
    sget-object v1, Ljif;->a:Ljif;

    .line 1111
    .line 1112
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v1

    .line 1116
    goto :goto_7

    .line 1117
    :cond_12
    invoke-interface {v3}, Ljih;->a()Lorm;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v4

    .line 1121
    new-instance v5, Livy;

    .line 1122
    .line 1123
    const/16 v6, 0x8

    .line 1124
    .line 1125
    invoke-direct {v5, v3, v1, v6, v11}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1126
    .line 1127
    .line 1128
    iget-object v1, v2, Ljaf;->d:Ljava/util/concurrent/Executor;

    .line 1129
    .line 1130
    invoke-virtual {v4, v5, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v1

    .line 1134
    :goto_7
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 1135
    .line 1136
    new-instance v3, Lisx;

    .line 1137
    .line 1138
    const/16 v4, 0x14

    .line 1139
    .line 1140
    invoke-direct {v3, v0, v4}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 1141
    .line 1142
    .line 1143
    iget-object v0, v2, Ljaf;->d:Ljava/util/concurrent/Executor;

    .line 1144
    .line 1145
    invoke-virtual {v1, v3, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1146
    .line 1147
    .line 1148
    move-result-object v0

    .line 1149
    return-object v0

    .line 1150
    :pswitch_b
    move-object/from16 v1, p1

    .line 1151
    .line 1152
    check-cast v1, Ljava/lang/Boolean;

    .line 1153
    .line 1154
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1155
    .line 1156
    .line 1157
    move-result v1

    .line 1158
    if-nez v1, :cond_13

    .line 1159
    .line 1160
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1161
    .line 1162
    const-string v1, "Request to rank candidates on a not ready ranker"

    .line 1163
    .line 1164
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1165
    .line 1166
    .line 1167
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 1168
    .line 1169
    .line 1170
    move-result-object v0

    .line 1171
    return-object v0

    .line 1172
    :cond_13
    iget-object v1, v0, Livy;->a:Ljava/lang/Object;

    .line 1173
    .line 1174
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 1175
    .line 1176
    check-cast v1, Ljie;

    .line 1177
    .line 1178
    invoke-interface {v0, v1}, Ljih;->b(Ljie;)Lorm;

    .line 1179
    .line 1180
    .line 1181
    move-result-object v0

    .line 1182
    return-object v0

    .line 1183
    :pswitch_c
    move-object/from16 v1, p1

    .line 1184
    .line 1185
    check-cast v1, Ljava/lang/String;

    .line 1186
    .line 1187
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 1188
    .line 1189
    .line 1190
    move-result v2

    .line 1191
    iget-object v3, v0, Livy;->b:Ljava/lang/Object;

    .line 1192
    .line 1193
    if-eqz v2, :cond_14

    .line 1194
    .line 1195
    invoke-static {v3}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 1196
    .line 1197
    .line 1198
    move-result-object v0

    .line 1199
    return-object v0

    .line 1200
    :cond_14
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1201
    .line 1202
    check-cast v0, Lizp;

    .line 1203
    .line 1204
    invoke-virtual {v0}, Lizp;->h()Lorm;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v2

    .line 1208
    new-instance v4, Lizo;

    .line 1209
    .line 1210
    invoke-direct {v4, v3, v1, v12}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1211
    .line 1212
    .line 1213
    iget-object v0, v0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 1214
    .line 1215
    invoke-virtual {v2, v4, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1216
    .line 1217
    .line 1218
    move-result-object v0

    .line 1219
    return-object v0

    .line 1220
    :pswitch_d
    move-object/from16 v1, p1

    .line 1221
    .line 1222
    check-cast v1, Lwyx;

    .line 1223
    .line 1224
    iget-object v2, v0, Livy;->b:Ljava/lang/Object;

    .line 1225
    .line 1226
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1227
    .line 1228
    check-cast v0, Lizp;

    .line 1229
    .line 1230
    check-cast v2, Ljava/lang/String;

    .line 1231
    .line 1232
    invoke-virtual {v0, v1, v2}, Lizp;->l(Lwyx;Ljava/lang/String;)Lorm;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v0

    .line 1236
    return-object v0

    .line 1237
    :pswitch_e
    move-object/from16 v1, p1

    .line 1238
    .line 1239
    check-cast v1, Lwyx;

    .line 1240
    .line 1241
    iget-object v2, v0, Livy;->a:Ljava/lang/Object;

    .line 1242
    .line 1243
    check-cast v2, Lizp;

    .line 1244
    .line 1245
    invoke-virtual {v2}, Lizp;->h()Lorm;

    .line 1246
    .line 1247
    .line 1248
    move-result-object v3

    .line 1249
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 1250
    .line 1251
    new-instance v4, Lizo;

    .line 1252
    .line 1253
    invoke-direct {v4, v1, v0, v13}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1254
    .line 1255
    .line 1256
    iget-object v0, v2, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 1257
    .line 1258
    invoke-virtual {v3, v4, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1259
    .line 1260
    .line 1261
    move-result-object v0

    .line 1262
    return-object v0

    .line 1263
    :pswitch_f
    move-object/from16 v1, p1

    .line 1264
    .line 1265
    check-cast v1, Ljava/lang/Integer;

    .line 1266
    .line 1267
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 1268
    .line 1269
    .line 1270
    move-result v2

    .line 1271
    iget-object v3, v0, Livy;->a:Ljava/lang/Object;

    .line 1272
    .line 1273
    check-cast v3, Liwf;

    .line 1274
    .line 1275
    iput v2, v3, Liwf;->j:I

    .line 1276
    .line 1277
    sget-object v2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 1278
    .line 1279
    new-array v4, v12, [Ljava/lang/Object;

    .line 1280
    .line 1281
    aput-object v1, v4, v13

    .line 1282
    .line 1283
    const-string v1, "rewriter.%s"

    .line 1284
    .line 1285
    invoke-static {v2, v1, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1286
    .line 1287
    .line 1288
    move-result-object v1

    .line 1289
    iput-object v1, v3, Liwf;->h:Ljava/lang/String;

    .line 1290
    .line 1291
    sget-object v1, Liwf;->a:Locc;

    .line 1292
    .line 1293
    const-string v2, "Rewriter version: %s"

    .line 1294
    .line 1295
    iget-object v4, v3, Liwf;->h:Ljava/lang/String;

    .line 1296
    .line 1297
    invoke-virtual {v1, v2, v4}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1298
    .line 1299
    .line 1300
    iget-object v0, v0, Livy;->b:Ljava/lang/Object;

    .line 1301
    .line 1302
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1303
    .line 1304
    .line 1305
    new-instance v1, Livw;

    .line 1306
    .line 1307
    check-cast v0, Laasx;

    .line 1308
    .line 1309
    invoke-direct {v1, v0, v9}, Livw;-><init>(Laasx;I)V

    .line 1310
    .line 1311
    .line 1312
    sget-object v0, Liuz;->a:Lj$/time/Duration;

    .line 1313
    .line 1314
    iget-object v2, v3, Liwf;->l:Lycf;

    .line 1315
    .line 1316
    iget-object v3, v3, Liwf;->n:Landroid/content/Context;

    .line 1317
    .line 1318
    invoke-static {v1, v3, v0, v2}, Livd;->d(Liva;Landroid/content/Context;Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 1319
    .line 1320
    .line 1321
    move-result-object v0

    .line 1322
    return-object v0

    .line 1323
    :pswitch_10
    move-object/from16 v1, p1

    .line 1324
    .line 1325
    check-cast v1, Lzyd;

    .line 1326
    .line 1327
    iget-object v4, v0, Livy;->b:Ljava/lang/Object;

    .line 1328
    .line 1329
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1330
    .line 1331
    check-cast v0, Liwf;

    .line 1332
    .line 1333
    invoke-virtual {v0, v4}, Liwf;->j(Lycb;)Z

    .line 1334
    .line 1335
    .line 1336
    move-result v4

    .line 1337
    if-eqz v4, :cond_15

    .line 1338
    .line 1339
    sget-object v0, Lybx;->a:Lycb;

    .line 1340
    .line 1341
    return-object v0

    .line 1342
    :cond_15
    if-nez v1, :cond_16

    .line 1343
    .line 1344
    sget-object v0, Lybx;->a:Lycb;

    .line 1345
    .line 1346
    return-object v0

    .line 1347
    :cond_16
    invoke-virtual {v0, v1, v11}, Liwf;->h(Lzyd;Lj$/time/Duration;)Lycb;

    .line 1348
    .line 1349
    .line 1350
    move-result-object v0

    .line 1351
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1352
    .line 1353
    .line 1354
    move-result-object v0

    .line 1355
    new-instance v1, Lfyx;

    .line 1356
    .line 1357
    invoke-direct {v1, v2}, Lfyx;-><init>(I)V

    .line 1358
    .line 1359
    .line 1360
    sget-object v2, Lyav;->a:Lyav;

    .line 1361
    .line 1362
    invoke-virtual {v0, v3, v1, v2}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1363
    .line 1364
    .line 1365
    move-result-object v0

    .line 1366
    return-object v0

    .line 1367
    :pswitch_11
    move-object/from16 v1, p1

    .line 1368
    .line 1369
    check-cast v1, Lzyd;

    .line 1370
    .line 1371
    iget-object v2, v0, Livy;->b:Ljava/lang/Object;

    .line 1372
    .line 1373
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1374
    .line 1375
    move-object v3, v0

    .line 1376
    check-cast v3, Liwf;

    .line 1377
    .line 1378
    invoke-virtual {v3, v2}, Liwf;->j(Lycb;)Z

    .line 1379
    .line 1380
    .line 1381
    move-result v2

    .line 1382
    if-eqz v2, :cond_17

    .line 1383
    .line 1384
    sget-object v0, Losd;->a:Losd;

    .line 1385
    .line 1386
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1387
    .line 1388
    .line 1389
    move-result-object v0

    .line 1390
    return-object v0

    .line 1391
    :cond_17
    if-nez v1, :cond_18

    .line 1392
    .line 1393
    sget-object v0, Losd;->c:Losd;

    .line 1394
    .line 1395
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1396
    .line 1397
    .line 1398
    move-result-object v0

    .line 1399
    return-object v0

    .line 1400
    :cond_18
    sget-object v2, Liwf;->a:Locc;

    .line 1401
    .line 1402
    iget-object v4, v3, Liwf;->g:Lovu;

    .line 1403
    .line 1404
    iget-object v5, v3, Liwf;->f:Lskw;

    .line 1405
    .line 1406
    const-string v6, "Rewriter.checkFeatureStatus %s,%s start"

    .line 1407
    .line 1408
    invoke-virtual {v2, v6, v4, v5}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1409
    .line 1410
    .line 1411
    invoke-virtual {v3, v1}, Liwf;->g(Lzyd;)Lycb;

    .line 1412
    .line 1413
    .line 1414
    move-result-object v1

    .line 1415
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 1416
    .line 1417
    .line 1418
    move-result-object v1

    .line 1419
    new-instance v2, Lisx;

    .line 1420
    .line 1421
    const/16 v3, 0x10

    .line 1422
    .line 1423
    invoke-direct {v2, v0, v3}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 1424
    .line 1425
    .line 1426
    sget-object v0, Lyav;->a:Lyav;

    .line 1427
    .line 1428
    invoke-virtual {v1, v2, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1429
    .line 1430
    .line 1431
    move-result-object v0

    .line 1432
    goto :goto_8

    .line 1433
    :pswitch_12
    move-object/from16 v1, p1

    .line 1434
    .line 1435
    check-cast v1, Lzxx;

    .line 1436
    .line 1437
    iget-object v2, v0, Livy;->b:Ljava/lang/Object;

    .line 1438
    .line 1439
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1440
    .line 1441
    check-cast v0, Liwa;

    .line 1442
    .line 1443
    invoke-virtual {v0, v2}, Liwa;->j(Lycb;)Z

    .line 1444
    .line 1445
    .line 1446
    move-result v2

    .line 1447
    if-eqz v2, :cond_19

    .line 1448
    .line 1449
    sget-object v0, Lybx;->a:Lycb;

    .line 1450
    .line 1451
    goto :goto_8

    .line 1452
    :cond_19
    if-nez v1, :cond_1a

    .line 1453
    .line 1454
    sget-object v0, Lybx;->a:Lycb;

    .line 1455
    .line 1456
    goto :goto_8

    .line 1457
    :cond_1a
    invoke-virtual {v0, v1, v11}, Liwa;->h(Lzxx;Lj$/time/Duration;)Lycb;

    .line 1458
    .line 1459
    .line 1460
    move-result-object v0

    .line 1461
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1462
    .line 1463
    .line 1464
    move-result-object v0

    .line 1465
    new-instance v1, Lfyx;

    .line 1466
    .line 1467
    const/4 v2, 0x7

    .line 1468
    invoke-direct {v1, v2}, Lfyx;-><init>(I)V

    .line 1469
    .line 1470
    .line 1471
    sget-object v2, Lyav;->a:Lyav;

    .line 1472
    .line 1473
    invoke-virtual {v0, v3, v1, v2}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1474
    .line 1475
    .line 1476
    move-result-object v0

    .line 1477
    goto :goto_8

    .line 1478
    :pswitch_13
    move-object/from16 v1, p1

    .line 1479
    .line 1480
    check-cast v1, Lzxx;

    .line 1481
    .line 1482
    iget-object v2, v0, Livy;->b:Ljava/lang/Object;

    .line 1483
    .line 1484
    iget-object v0, v0, Livy;->a:Ljava/lang/Object;

    .line 1485
    .line 1486
    move-object v3, v0

    .line 1487
    check-cast v3, Liwa;

    .line 1488
    .line 1489
    invoke-virtual {v3, v2}, Liwa;->j(Lycb;)Z

    .line 1490
    .line 1491
    .line 1492
    move-result v2

    .line 1493
    if-eqz v2, :cond_1b

    .line 1494
    .line 1495
    sget-object v0, Losd;->a:Losd;

    .line 1496
    .line 1497
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1498
    .line 1499
    .line 1500
    move-result-object v0

    .line 1501
    goto :goto_8

    .line 1502
    :cond_1b
    if-nez v1, :cond_1c

    .line 1503
    .line 1504
    sget-object v0, Losd;->c:Losd;

    .line 1505
    .line 1506
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1507
    .line 1508
    .line 1509
    move-result-object v0

    .line 1510
    goto :goto_8

    .line 1511
    :cond_1c
    sget-object v2, Liwa;->a:Locc;

    .line 1512
    .line 1513
    iget-object v4, v3, Liwa;->f:Lskw;

    .line 1514
    .line 1515
    const-string v5, "Proofreader.checkFeatureStatus %s start"

    .line 1516
    .line 1517
    invoke-virtual {v2, v5, v4}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1518
    .line 1519
    .line 1520
    invoke-virtual {v3, v1}, Liwa;->g(Lzxx;)Lycb;

    .line 1521
    .line 1522
    .line 1523
    move-result-object v1

    .line 1524
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 1525
    .line 1526
    .line 1527
    move-result-object v1

    .line 1528
    new-instance v2, Lisx;

    .line 1529
    .line 1530
    invoke-direct {v2, v0, v7}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 1531
    .line 1532
    .line 1533
    sget-object v0, Lyav;->a:Lyav;

    .line 1534
    .line 1535
    invoke-virtual {v1, v2, v0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1536
    .line 1537
    .line 1538
    move-result-object v0

    .line 1539
    :goto_8
    return-object v0

    .line 1540
    nop

    .line 1541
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
