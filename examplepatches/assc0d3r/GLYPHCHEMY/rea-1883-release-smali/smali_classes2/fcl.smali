.class public final Lfcl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# static fields
.field private static final a:Lxhg;

.field private static final b:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/LatinAboutPreferenceInitializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfcl;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "[0-9]+"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfcl;->b:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 17

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    const v1, 0x7f140b29

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    const/4 v3, 0x1

    .line 11
    if-eqz v2, :cond_10

    .line 12
    .line 13
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    const/4 v4, 0x0

    .line 18
    move-object/from16 v5, p1

    .line 19
    .line 20
    invoke-static {v5, v2, v4}, Lsle;->d(Landroid/content/Context;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    if-nez v2, :cond_0

    .line 25
    .line 26
    sget-object v0, Lfcl;->a:Lxhg;

    .line 27
    .line 28
    sget-object v1, Lood;->a:Lood;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const/16 v1, 0x29

    .line 35
    .line 36
    const-string v2, "LatinAboutPreferenceInitializer.java"

    .line 37
    .line 38
    const-string v3, "com/google/android/apps/inputmethod/latin/preference/LatinAboutPreferenceInitializer"

    .line 39
    .line 40
    const-string v4, "initializePreference"

    .line 41
    .line 42
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const-string v1, "Failed to initialize about preference"

    .line 49
    .line 50
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :cond_0
    new-instance v6, Ljava/lang/StringBuilder;

    .line 55
    .line 56
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 57
    .line 58
    .line 59
    iget-object v7, v2, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 60
    .line 61
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    const/16 v7, 0xa

    .line 65
    .line 66
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    iget v8, v2, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 70
    .line 71
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-static {v5}, Lgqi;->aa(Landroid/content/Context;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v8

    .line 81
    if-eqz v8, :cond_1

    .line 82
    .line 83
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    :cond_1
    invoke-static {}, Lkqu;->e()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v8

    .line 93
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    sget-object v8, Lhkt;->a:Lxaf;

    .line 97
    .line 98
    invoke-static {v5}, Lhkw;->c(Landroid/content/Context;)Lhkw;

    .line 99
    .line 100
    .line 101
    move-result-object v8

    .line 102
    new-instance v9, Ljava/lang/StringBuilder;

    .line 103
    .line 104
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 105
    .line 106
    .line 107
    new-instance v10, Ljava/util/HashSet;

    .line 108
    .line 109
    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    .line 110
    .line 111
    .line 112
    invoke-static {v5}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 113
    .line 114
    .line 115
    invoke-static {}, Lphn;->a()Lwyx;

    .line 116
    .line 117
    .line 118
    move-result-object v11

    .line 119
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 120
    .line 121
    .line 122
    move-result v12

    .line 123
    move v13, v4

    .line 124
    :goto_0
    if-ge v13, v12, :cond_5

    .line 125
    .line 126
    invoke-interface {v11, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v14

    .line 130
    check-cast v14, Lpho;

    .line 131
    .line 132
    invoke-interface {v14}, Lpho;->h()Lskw;

    .line 133
    .line 134
    .line 135
    move-result-object v14

    .line 136
    invoke-virtual {v14}, Lskw;->t()Ljava/util/Locale;

    .line 137
    .line 138
    .line 139
    move-result-object v14

    .line 140
    invoke-virtual {v14}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v15

    .line 144
    sget-object v1, Lhkt;->a:Lxaf;

    .line 145
    .line 146
    invoke-virtual {v1, v15}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-eqz v1, :cond_2

    .line 151
    .line 152
    const-string v1, "zh_CN"

    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_2
    sget-object v1, Lhkt;->b:Lxaf;

    .line 156
    .line 157
    invoke-virtual {v1, v15}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    if-eqz v1, :cond_3

    .line 162
    .line 163
    const-string v1, "zh_HK"

    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_3
    sget-object v1, Lhkt;->c:Lxaf;

    .line 167
    .line 168
    invoke-virtual {v1, v15}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    if-eqz v1, :cond_4

    .line 173
    .line 174
    const-string v1, "zh_TW"

    .line 175
    .line 176
    goto :goto_1

    .line 177
    :cond_4
    invoke-virtual {v14}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v1

    .line 181
    :goto_1
    invoke-interface {v10, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    add-int/lit8 v13, v13, 0x1

    .line 185
    .line 186
    goto :goto_0

    .line 187
    :cond_5
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 192
    .line 193
    .line 194
    move-result v10

    .line 195
    const/4 v11, 0x0

    .line 196
    if-eqz v10, :cond_c

    .line 197
    .line 198
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v10

    .line 202
    check-cast v10, Ljava/lang/String;

    .line 203
    .line 204
    sget-object v12, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 205
    .line 206
    invoke-virtual {v12}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v12

    .line 210
    invoke-virtual {v10, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    move-result v12

    .line 214
    if-nez v12, :cond_7

    .line 215
    .line 216
    iget-object v12, v8, Lhkw;->d:Ljava/util/Map;

    .line 217
    .line 218
    invoke-interface {v12}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 219
    .line 220
    .line 221
    move-result-object v13

    .line 222
    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 223
    .line 224
    .line 225
    move-result-object v13

    .line 226
    :goto_3
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 227
    .line 228
    .line 229
    move-result v14

    .line 230
    if-eqz v14, :cond_7

    .line 231
    .line 232
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v14

    .line 236
    check-cast v14, Lhkv;

    .line 237
    .line 238
    invoke-interface {v12, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v15

    .line 242
    check-cast v15, Ljava/lang/String;

    .line 243
    .line 244
    invoke-virtual {v15, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 245
    .line 246
    .line 247
    move-result v15

    .line 248
    if-eqz v15, :cond_6

    .line 249
    .line 250
    iget-object v12, v8, Lhkw;->b:Lj$/util/concurrent/ConcurrentHashMap;

    .line 251
    .line 252
    invoke-virtual {v12, v14}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v12

    .line 256
    check-cast v12, Lhmg;

    .line 257
    .line 258
    if-eqz v12, :cond_7

    .line 259
    .line 260
    iget-object v12, v12, Lhmg;->a:Lhkr;

    .line 261
    .line 262
    goto :goto_4

    .line 263
    :cond_6
    goto :goto_3

    .line 264
    :cond_7
    move-object v12, v11

    .line 265
    :goto_4
    if-eqz v12, :cond_a

    .line 266
    .line 267
    new-instance v11, Ljava/lang/StringBuilder;

    .line 268
    .line 269
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 270
    .line 271
    .line 272
    iget-object v13, v8, Lhkw;->e:Landroid/content/Context;

    .line 273
    .line 274
    invoke-virtual {v13}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 275
    .line 276
    .line 277
    move-result-object v14

    .line 278
    new-array v15, v3, [Ljava/lang/Object;

    .line 279
    .line 280
    aput-object v10, v15, v4

    .line 281
    .line 282
    const v10, 0x7f140b2e

    .line 283
    .line 284
    .line 285
    invoke-virtual {v14, v10, v15}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v10

    .line 289
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 290
    .line 291
    .line 292
    const-string v10, "\n  "

    .line 293
    .line 294
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    iget v14, v12, Lhkr;->c:I

    .line 298
    .line 299
    invoke-virtual {v13}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 300
    .line 301
    .line 302
    move-result-object v13

    .line 303
    if-ne v14, v3, :cond_8

    .line 304
    .line 305
    const v10, 0x7f140b2b

    .line 306
    .line 307
    .line 308
    invoke-virtual {v13, v10}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v10

    .line 312
    move/from16 v16, v4

    .line 313
    .line 314
    goto :goto_6

    .line 315
    :cond_8
    new-instance v15, Ljava/lang/StringBuilder;

    .line 316
    .line 317
    invoke-direct {v15}, Ljava/lang/StringBuilder;-><init>()V

    .line 318
    .line 319
    .line 320
    iget v12, v12, Lhkr;->b:I

    .line 321
    .line 322
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 323
    .line 324
    .line 325
    move-result-object v12

    .line 326
    move/from16 v16, v4

    .line 327
    .line 328
    new-array v4, v3, [Ljava/lang/Object;

    .line 329
    .line 330
    aput-object v12, v4, v16

    .line 331
    .line 332
    const v12, 0x7f140b31

    .line 333
    .line 334
    .line 335
    invoke-virtual {v13, v12, v4}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v4

    .line 339
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    invoke-virtual {v15, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    const/4 v4, 0x2

    .line 346
    if-ne v14, v4, :cond_9

    .line 347
    .line 348
    const v4, 0x7f140b2d

    .line 349
    .line 350
    .line 351
    goto :goto_5

    .line 352
    :cond_9
    const v4, 0x7f140b2c

    .line 353
    .line 354
    .line 355
    :goto_5
    invoke-virtual {v13, v4}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v4

    .line 359
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 360
    .line 361
    .line 362
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 363
    .line 364
    .line 365
    move-result-object v10

    .line 366
    :goto_6
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v11

    .line 373
    goto :goto_7

    .line 374
    :cond_a
    move/from16 v16, v4

    .line 375
    .line 376
    :goto_7
    invoke-static {v11}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    if-nez v4, :cond_b

    .line 381
    .line 382
    invoke-virtual {v9, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 383
    .line 384
    .line 385
    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 386
    .line 387
    .line 388
    :cond_b
    move/from16 v4, v16

    .line 389
    .line 390
    goto/16 :goto_2

    .line 391
    .line 392
    :cond_c
    move/from16 v16, v4

    .line 393
    .line 394
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object v1

    .line 398
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 399
    .line 400
    .line 401
    move-result v4

    .line 402
    if-nez v4, :cond_d

    .line 403
    .line 404
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    move-result-object v11

    .line 408
    :cond_d
    if-eqz v11, :cond_e

    .line 409
    .line 410
    invoke-virtual {v6, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 411
    .line 412
    .line 413
    :cond_e
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object v1

    .line 417
    new-instance v4, Landroid/text/SpannableString;

    .line 418
    .line 419
    invoke-direct {v4, v1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 420
    .line 421
    .line 422
    sget-object v6, Lfcl;->b:Ljava/util/regex/Pattern;

    .line 423
    .line 424
    invoke-virtual {v6, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 425
    .line 426
    .line 427
    move-result-object v6

    .line 428
    iget-object v2, v2, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 429
    .line 430
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 431
    .line 432
    .line 433
    move-result v2

    .line 434
    add-int/2addr v2, v3

    .line 435
    :goto_8
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 436
    .line 437
    .line 438
    move-result v7

    .line 439
    if-ge v2, v7, :cond_f

    .line 440
    .line 441
    invoke-virtual {v6, v2}, Ljava/util/regex/Matcher;->find(I)Z

    .line 442
    .line 443
    .line 444
    move-result v2

    .line 445
    if-eqz v2, :cond_f

    .line 446
    .line 447
    new-instance v2, Landroid/text/style/TtsSpan;

    .line 448
    .line 449
    const-string v7, "android.type.digits"

    .line 450
    .line 451
    sget-object v8, Landroid/os/PersistableBundle;->EMPTY:Landroid/os/PersistableBundle;

    .line 452
    .line 453
    invoke-direct {v2, v7, v8}, Landroid/text/style/TtsSpan;-><init>(Ljava/lang/String;Landroid/os/PersistableBundle;)V

    .line 454
    .line 455
    .line 456
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->start()I

    .line 457
    .line 458
    .line 459
    move-result v7

    .line 460
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->end()I

    .line 461
    .line 462
    .line 463
    move-result v8

    .line 464
    move/from16 v9, v16

    .line 465
    .line 466
    invoke-virtual {v4, v2, v7, v8, v9}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->end()I

    .line 470
    .line 471
    .line 472
    move-result v2

    .line 473
    goto :goto_8

    .line 474
    :cond_f
    const v1, 0x7f140b29

    .line 475
    .line 476
    .line 477
    invoke-virtual {v0, v1, v4}, Lrfs;->d(ILjava/lang/CharSequence;)V

    .line 478
    .line 479
    .line 480
    goto :goto_9

    .line 481
    :cond_10
    move-object/from16 v5, p1

    .line 482
    .line 483
    :goto_9
    invoke-static {v5}, Lttq;->c(Landroid/content/Context;)Z

    .line 484
    .line 485
    .line 486
    move-result v1

    .line 487
    if-eqz v1, :cond_12

    .line 488
    .line 489
    invoke-static {v5}, Lttq;->f(Landroid/content/Context;)Z

    .line 490
    .line 491
    .line 492
    move-result v1

    .line 493
    const v2, 0x7f140a3e

    .line 494
    .line 495
    .line 496
    invoke-virtual {v0, v2}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    if-eqz v0, :cond_12

    .line 501
    .line 502
    if-eq v3, v1, :cond_11

    .line 503
    .line 504
    const v1, 0x7f140cbd

    .line 505
    .line 506
    .line 507
    goto :goto_a

    .line 508
    :cond_11
    const v1, 0x7f140cbe

    .line 509
    .line 510
    .line 511
    :goto_a
    invoke-virtual {v0, v1}, Landroidx/preference/Preference;->S(I)V

    .line 512
    .line 513
    .line 514
    :cond_12
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method
