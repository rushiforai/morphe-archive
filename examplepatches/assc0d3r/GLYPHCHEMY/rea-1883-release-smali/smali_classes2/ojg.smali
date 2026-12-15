.class public final synthetic Lojg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Landroid/content/Context;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:[Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;Ljava/lang/String;[Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lojg;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lojg;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lojg;->c:[Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lojh;->a:Lwyx;

    .line 4
    .line 5
    iget-object v1, v0, Lojg;->c:[Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v2, Ljava/util/ArrayList;

    .line 12
    .line 13
    sget-object v3, Lojh;->a:Lwyx;

    .line 14
    .line 15
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 16
    .line 17
    .line 18
    invoke-interface {v2, v1}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 19
    .line 20
    .line 21
    sget-object v3, Lcmu;->a:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v3, v0, Lojg;->a:Landroid/content/Context;

    .line 24
    .line 25
    invoke-static {v3}, Lbou;->m(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sget-object v4, Lcmu;->a:Ljava/lang/Object;

    .line 29
    .line 30
    monitor-enter v4

    .line 31
    :try_start_0
    sget-object v5, Lcmu;->b:Ljava/util/WeakHashMap;

    .line 32
    .line 33
    invoke-virtual {v5, v3}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    check-cast v6, Ljava/lang/ref/WeakReference;

    .line 38
    .line 39
    const/4 v7, 0x0

    .line 40
    if-eqz v6, :cond_0

    .line 41
    .line 42
    invoke-virtual {v6}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    check-cast v6, Lcmu;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    move-object v6, v7

    .line 50
    :goto_0
    if-nez v6, :cond_1

    .line 51
    .line 52
    new-instance v6, Lcmu;

    .line 53
    .line 54
    invoke-direct {v6, v3}, Lcmu;-><init>(Landroid/content/Context;)V

    .line 55
    .line 56
    .line 57
    new-instance v8, Ljava/lang/ref/WeakReference;

    .line 58
    .line 59
    invoke-direct {v8, v6}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v5, v3, v8}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    :cond_1
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 66
    iget-object v3, v6, Lcmu;->c:Ljava/lang/Object;

    .line 67
    .line 68
    monitor-enter v3

    .line 69
    :try_start_1
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 70
    iget-object v0, v0, Lojg;->b:Ljava/lang/String;

    .line 71
    .line 72
    iget-object v3, v6, Lcmu;->d:Lcmx;

    .line 73
    .line 74
    new-instance v4, Lcmw;

    .line 75
    .line 76
    invoke-direct {v4, v1, v2}, Lcmw;-><init>(Ljava/util/Collection;Ljava/util/Collection;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v0}, Landroid/text/SpannedString;->valueOf(Ljava/lang/CharSequence;)Landroid/text/SpannedString;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    if-eq v2, v5, :cond_1b

    .line 92
    .line 93
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 94
    .line 95
    const/16 v5, 0x1c

    .line 96
    .line 97
    const/4 v6, 0x4

    .line 98
    const/4 v8, 0x1

    .line 99
    const/4 v9, 0x0

    .line 100
    if-lt v2, v5, :cond_5

    .line 101
    .line 102
    check-cast v3, Lcmt;

    .line 103
    .line 104
    iget-object v2, v3, Lcmt;->a:Landroid/view/textclassifier/TextClassifier;

    .line 105
    .line 106
    new-instance v3, Landroid/view/textclassifier/TextLinks$Request$Builder;

    .line 107
    .line 108
    invoke-direct {v3, v1}, Landroid/view/textclassifier/TextLinks$Request$Builder;-><init>(Ljava/lang/CharSequence;)V

    .line 109
    .line 110
    .line 111
    invoke-static {v3, v7}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$Request$Builder;Landroid/os/LocaleList;)Landroid/view/textclassifier/TextLinks$Request$Builder;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 116
    .line 117
    const/16 v7, 0x1d

    .line 118
    .line 119
    if-lt v5, v7, :cond_2

    .line 120
    .line 121
    new-instance v5, Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;

    .line 122
    .line 123
    invoke-direct {v5}, Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;-><init>()V

    .line 124
    .line 125
    .line 126
    iget-object v7, v4, Lcmw;->c:Ljava/util/List;

    .line 127
    .line 128
    invoke-static {v5, v7}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;Ljava/util/Collection;)Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;

    .line 129
    .line 130
    .line 131
    move-result-object v5

    .line 132
    iget-object v7, v4, Lcmw;->b:Ljava/util/List;

    .line 133
    .line 134
    invoke-static {v5, v7}, Ley$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;Ljava/util/Collection;)Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    iget-object v4, v4, Lcmw;->a:Ljava/util/List;

    .line 139
    .line 140
    invoke-static {v5, v4}, Ley$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;Ljava/util/Collection;)Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;

    .line 141
    .line 142
    .line 143
    move-result-object v4

    .line 144
    invoke-static {v4, v8}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;Z)Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-static {v4}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextClassifier$EntityConfig$Builder;)Landroid/view/textclassifier/TextClassifier$EntityConfig;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    goto :goto_1

    .line 153
    :cond_2
    iget-object v5, v4, Lcmw;->a:Ljava/util/List;

    .line 154
    .line 155
    iget-object v7, v4, Lcmw;->c:Ljava/util/List;

    .line 156
    .line 157
    iget-object v4, v4, Lcmw;->b:Ljava/util/List;

    .line 158
    .line 159
    invoke-static {v5, v7, v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/Collection;Ljava/util/Collection;Ljava/util/Collection;)Landroid/view/textclassifier/TextClassifier$EntityConfig;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    :goto_1
    invoke-static {v3, v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$Request$Builder;Landroid/view/textclassifier/TextClassifier$EntityConfig;)Landroid/view/textclassifier/TextLinks$Request$Builder;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$Request$Builder;)Landroid/view/textclassifier/TextLinks$Request;

    .line 168
    .line 169
    .line 170
    move-result-object v3

    .line 171
    invoke-static {v2, v3}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/textclassifier/TextClassifier;Landroid/view/textclassifier/TextLinks$Request;)Landroid/view/textclassifier/TextLinks;

    .line 172
    .line 173
    .line 174
    move-result-object v2

    .line 175
    sget v3, Lcmz;->b:I

    .line 176
    .line 177
    invoke-static {v2}, Lbou;->m(Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    invoke-static {v1}, Lbou;->m(Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    invoke-static {v2}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/textclassifier/TextLinks;)Ljava/util/Collection;

    .line 184
    .line 185
    .line 186
    move-result-object v2

    .line 187
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    invoke-static {v1}, Lbou;->m(Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    new-instance v3, Ljava/util/ArrayList;

    .line 195
    .line 196
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 197
    .line 198
    .line 199
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 204
    .line 205
    .line 206
    move-result v4

    .line 207
    if-eqz v4, :cond_4

    .line 208
    .line 209
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v4

    .line 213
    invoke-static {v4}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Ljava/lang/Object;)Landroid/view/textclassifier/TextLinks$TextLink;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    invoke-static {v4}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/textclassifier/TextLinks$TextLink;)I

    .line 218
    .line 219
    .line 220
    move-result v5

    .line 221
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$TextLink;)I

    .line 222
    .line 223
    .line 224
    move-result v7

    .line 225
    invoke-static {v4}, Lbou;->m(Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/textclassifier/TextLinks$TextLink;)I

    .line 229
    .line 230
    .line 231
    move-result v8

    .line 232
    new-instance v10, Lazo;

    .line 233
    .line 234
    invoke-direct {v10, v8}, Lbar;-><init>(I)V

    .line 235
    .line 236
    .line 237
    move v11, v9

    .line 238
    :goto_3
    if-ge v11, v8, :cond_3

    .line 239
    .line 240
    invoke-static {v4, v11}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$TextLink;I)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v12

    .line 244
    invoke-static {v4, v12}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLinks$TextLink;Ljava/lang/String;)F

    .line 245
    .line 246
    .line 247
    move-result v13

    .line 248
    invoke-static {v13}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 249
    .line 250
    .line 251
    move-result-object v13

    .line 252
    invoke-interface {v10, v12, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    add-int/lit8 v11, v11, 0x1

    .line 256
    .line 257
    goto :goto_3

    .line 258
    :cond_3
    invoke-static {v5, v7, v10, v3}, Lefr;->b(IILjava/util/Map;Ljava/util/ArrayList;)V

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :cond_4
    new-instance v2, Lcmz;

    .line 263
    .line 264
    invoke-direct {v2, v1, v3}, Lcmz;-><init>(Ljava/lang/CharSequence;Ljava/util/List;)V

    .line 265
    .line 266
    .line 267
    goto/16 :goto_e

    .line 268
    .line 269
    :cond_5
    sget-object v2, Lcmr;->a:Ljava/util/List;

    .line 270
    .line 271
    new-instance v3, Lazq;

    .line 272
    .line 273
    invoke-direct {v3, v9}, Lazq;-><init>(I)V

    .line 274
    .line 275
    .line 276
    if-eqz v2, :cond_6

    .line 277
    .line 278
    invoke-interface {v3, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 279
    .line 280
    .line 281
    :cond_6
    iget-object v2, v4, Lcmw;->c:Ljava/util/List;

    .line 282
    .line 283
    invoke-interface {v3, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 284
    .line 285
    .line 286
    iget-object v2, v4, Lcmw;->b:Ljava/util/List;

    .line 287
    .line 288
    invoke-interface {v3, v2}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 289
    .line 290
    .line 291
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableCollection(Ljava/util/Collection;)Ljava/util/Collection;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    invoke-static {v1}, Lbou;->m(Ljava/lang/Object;)V

    .line 300
    .line 301
    .line 302
    new-instance v3, Ljava/util/ArrayList;

    .line 303
    .line 304
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 305
    .line 306
    .line 307
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 308
    .line 309
    .line 310
    move-result-object v2

    .line 311
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 312
    .line 313
    .line 314
    move-result v4

    .line 315
    if-eqz v4, :cond_19

    .line 316
    .line 317
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v4

    .line 321
    check-cast v4, Ljava/lang/String;

    .line 322
    .line 323
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 324
    .line 325
    .line 326
    move-result v10

    .line 327
    const v11, 0x1c56f

    .line 328
    .line 329
    .line 330
    if-eq v10, v11, :cond_8

    .line 331
    .line 332
    const v11, 0x5c24b9c

    .line 333
    .line 334
    .line 335
    if-eq v10, v11, :cond_7

    .line 336
    .line 337
    const v11, 0x65b3d6e

    .line 338
    .line 339
    .line 340
    if-ne v10, v11, :cond_9

    .line 341
    .line 342
    const-string v10, "phone"

    .line 343
    .line 344
    invoke-virtual {v4, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 345
    .line 346
    .line 347
    move-result v10

    .line 348
    if-eqz v10, :cond_9

    .line 349
    .line 350
    move v10, v6

    .line 351
    goto :goto_5

    .line 352
    :cond_7
    const-string v10, "email"

    .line 353
    .line 354
    invoke-virtual {v4, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 355
    .line 356
    .line 357
    move-result v10

    .line 358
    if-eqz v10, :cond_9

    .line 359
    .line 360
    const/4 v10, 0x2

    .line 361
    goto :goto_5

    .line 362
    :cond_8
    const-string v10, "url"

    .line 363
    .line 364
    invoke-virtual {v4, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 365
    .line 366
    .line 367
    move-result v10

    .line 368
    if-eqz v10, :cond_9

    .line 369
    .line 370
    move v10, v8

    .line 371
    goto :goto_5

    .line 372
    :cond_9
    move v10, v9

    .line 373
    :goto_5
    if-eqz v10, :cond_18

    .line 374
    .line 375
    new-instance v11, Landroid/text/SpannableString;

    .line 376
    .line 377
    invoke-direct {v11, v1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 378
    .line 379
    .line 380
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 381
    .line 382
    if-lt v12, v5, :cond_a

    .line 383
    .line 384
    invoke-static {v11, v10}, Landroid/text/util/Linkify;->addLinks(Landroid/text/Spannable;I)Z

    .line 385
    .line 386
    .line 387
    move-result v10

    .line 388
    if-eqz v10, :cond_18

    .line 389
    .line 390
    goto/16 :goto_c

    .line 391
    .line 392
    :cond_a
    invoke-interface {v11}, Landroid/text/Spannable;->length()I

    .line 393
    .line 394
    .line 395
    move-result v12

    .line 396
    const-class v13, Landroid/text/style/URLSpan;

    .line 397
    .line 398
    invoke-interface {v11, v9, v12, v13}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v12

    .line 402
    check-cast v12, [Landroid/text/style/URLSpan;

    .line 403
    .line 404
    array-length v13, v12

    .line 405
    const/4 v14, -0x1

    .line 406
    add-int/2addr v13, v14

    .line 407
    :goto_6
    if-ltz v13, :cond_b

    .line 408
    .line 409
    aget-object v15, v12, v13

    .line 410
    .line 411
    invoke-interface {v11, v15}, Landroid/text/Spannable;->removeSpan(Ljava/lang/Object;)V

    .line 412
    .line 413
    .line 414
    add-int/lit8 v13, v13, -0x1

    .line 415
    .line 416
    goto :goto_6

    .line 417
    :cond_b
    and-int/lit8 v12, v10, 0x4

    .line 418
    .line 419
    if-eqz v12, :cond_c

    .line 420
    .line 421
    invoke-static {v11, v6}, Landroid/text/util/Linkify;->addLinks(Landroid/text/Spannable;I)Z

    .line 422
    .line 423
    .line 424
    :cond_c
    new-instance v12, Ljava/util/ArrayList;

    .line 425
    .line 426
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 427
    .line 428
    .line 429
    and-int/lit8 v13, v10, 0x1

    .line 430
    .line 431
    if-eqz v13, :cond_d

    .line 432
    .line 433
    const-string v13, "http://"

    .line 434
    .line 435
    sget-object v15, Lbmu;->d:Ljava/util/regex/Pattern;

    .line 436
    .line 437
    const-string v5, "https://"

    .line 438
    .line 439
    const-string v8, "rtsp://"

    .line 440
    .line 441
    filled-new-array {v13, v5, v8}, [Ljava/lang/String;

    .line 442
    .line 443
    .line 444
    move-result-object v5

    .line 445
    sget-object v8, Landroid/text/util/Linkify;->sUrlMatchFilter:Landroid/text/util/Linkify$MatchFilter;

    .line 446
    .line 447
    invoke-static {v12, v11, v15, v5, v8}, Lbmq;->a(Ljava/util/ArrayList;Landroid/text/Spannable;Ljava/util/regex/Pattern;[Ljava/lang/String;Landroid/text/util/Linkify$MatchFilter;)V

    .line 448
    .line 449
    .line 450
    :cond_d
    and-int/lit8 v10, v10, 0x2

    .line 451
    .line 452
    if-eqz v10, :cond_e

    .line 453
    .line 454
    sget-object v5, Lbmu;->e:Ljava/util/regex/Pattern;

    .line 455
    .line 456
    const-string v8, "mailto:"

    .line 457
    .line 458
    filled-new-array {v8}, [Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object v8

    .line 462
    invoke-static {v12, v11, v5, v8, v7}, Lbmq;->a(Ljava/util/ArrayList;Landroid/text/Spannable;Ljava/util/regex/Pattern;[Ljava/lang/String;Landroid/text/util/Linkify$MatchFilter;)V

    .line 463
    .line 464
    .line 465
    :cond_e
    invoke-interface {v11}, Landroid/text/Spannable;->length()I

    .line 466
    .line 467
    .line 468
    move-result v5

    .line 469
    const-class v8, Landroid/text/style/URLSpan;

    .line 470
    .line 471
    invoke-interface {v11, v9, v5, v8}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v5

    .line 475
    check-cast v5, [Landroid/text/style/URLSpan;

    .line 476
    .line 477
    array-length v8, v5

    .line 478
    move v10, v9

    .line 479
    :goto_7
    if-ge v10, v8, :cond_f

    .line 480
    .line 481
    aget-object v13, v5, v10

    .line 482
    .line 483
    new-instance v15, Lbmp;

    .line 484
    .line 485
    invoke-direct {v15}, Ljava/lang/Object;-><init>()V

    .line 486
    .line 487
    .line 488
    iput-object v13, v15, Lbmp;->c:Ljava/lang/Object;

    .line 489
    .line 490
    invoke-interface {v11, v13}, Landroid/text/Spannable;->getSpanStart(Ljava/lang/Object;)I

    .line 491
    .line 492
    .line 493
    move-result v7

    .line 494
    iput v7, v15, Lbmp;->a:I

    .line 495
    .line 496
    invoke-interface {v11, v13}, Landroid/text/Spannable;->getSpanEnd(Ljava/lang/Object;)I

    .line 497
    .line 498
    .line 499
    move-result v7

    .line 500
    iput v7, v15, Lbmp;->b:I

    .line 501
    .line 502
    invoke-virtual {v12, v15}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 503
    .line 504
    .line 505
    add-int/lit8 v10, v10, 0x1

    .line 506
    .line 507
    goto :goto_7

    .line 508
    :cond_f
    sget-object v5, Lbmq;->a:Ljava/util/Comparator;

    .line 509
    .line 510
    invoke-static {v12, v5}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 511
    .line 512
    .line 513
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 514
    .line 515
    .line 516
    move-result v5

    .line 517
    move v7, v9

    .line 518
    :goto_8
    add-int/lit8 v8, v5, -0x1

    .line 519
    .line 520
    if-ge v7, v8, :cond_15

    .line 521
    .line 522
    invoke-virtual {v12, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object v10

    .line 526
    check-cast v10, Lbmp;

    .line 527
    .line 528
    add-int/lit8 v13, v7, 0x1

    .line 529
    .line 530
    invoke-virtual {v12, v13}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 531
    .line 532
    .line 533
    move-result-object v15

    .line 534
    check-cast v15, Lbmp;

    .line 535
    .line 536
    iget v6, v10, Lbmp;->a:I

    .line 537
    .line 538
    iget v9, v15, Lbmp;->a:I

    .line 539
    .line 540
    if-gt v6, v9, :cond_14

    .line 541
    .line 542
    iget v10, v10, Lbmp;->b:I

    .line 543
    .line 544
    if-le v10, v9, :cond_14

    .line 545
    .line 546
    iget v15, v15, Lbmp;->b:I

    .line 547
    .line 548
    if-le v15, v10, :cond_10

    .line 549
    .line 550
    sub-int/2addr v10, v6

    .line 551
    sub-int/2addr v15, v9

    .line 552
    if-le v10, v15, :cond_11

    .line 553
    .line 554
    :cond_10
    move v6, v13

    .line 555
    goto :goto_9

    .line 556
    :cond_11
    if-ge v10, v15, :cond_12

    .line 557
    .line 558
    move v6, v7

    .line 559
    goto :goto_9

    .line 560
    :cond_12
    move v6, v14

    .line 561
    :goto_9
    if-eq v6, v14, :cond_14

    .line 562
    .line 563
    invoke-virtual {v12, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    move-result-object v5

    .line 567
    check-cast v5, Lbmp;

    .line 568
    .line 569
    iget-object v5, v5, Lbmp;->c:Ljava/lang/Object;

    .line 570
    .line 571
    if-eqz v5, :cond_13

    .line 572
    .line 573
    invoke-interface {v11, v5}, Landroid/text/Spannable;->removeSpan(Ljava/lang/Object;)V

    .line 574
    .line 575
    .line 576
    :cond_13
    invoke-virtual {v12, v6}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 577
    .line 578
    .line 579
    move v5, v8

    .line 580
    goto :goto_a

    .line 581
    :cond_14
    move v7, v13

    .line 582
    :goto_a
    goto :goto_8

    .line 583
    :cond_15
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 584
    .line 585
    .line 586
    move-result v5

    .line 587
    if-eqz v5, :cond_18

    .line 588
    .line 589
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 590
    .line 591
    .line 592
    move-result v5

    .line 593
    const/4 v6, 0x0

    .line 594
    :goto_b
    if-ge v6, v5, :cond_17

    .line 595
    .line 596
    invoke-interface {v12, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v7

    .line 600
    check-cast v7, Lbmp;

    .line 601
    .line 602
    iget-object v8, v7, Lbmp;->c:Ljava/lang/Object;

    .line 603
    .line 604
    if-nez v8, :cond_16

    .line 605
    .line 606
    iget-object v8, v7, Lbmp;->d:Ljava/lang/Object;

    .line 607
    .line 608
    iget v9, v7, Lbmp;->a:I

    .line 609
    .line 610
    iget v7, v7, Lbmp;->b:I

    .line 611
    .line 612
    new-instance v10, Landroid/text/style/URLSpan;

    .line 613
    .line 614
    check-cast v8, Ljava/lang/String;

    .line 615
    .line 616
    invoke-direct {v10, v8}, Landroid/text/style/URLSpan;-><init>(Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    const/16 v8, 0x21

    .line 620
    .line 621
    invoke-interface {v11, v10, v9, v7, v8}, Landroid/text/Spannable;->setSpan(Ljava/lang/Object;III)V

    .line 622
    .line 623
    .line 624
    :cond_16
    add-int/lit8 v6, v6, 0x1

    .line 625
    .line 626
    goto :goto_b

    .line 627
    :cond_17
    :goto_c
    invoke-interface {v11}, Landroid/text/Spannable;->length()I

    .line 628
    .line 629
    .line 630
    move-result v5

    .line 631
    const-class v6, Landroid/text/style/URLSpan;

    .line 632
    .line 633
    const/4 v7, 0x0

    .line 634
    invoke-interface {v11, v7, v5, v6}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 635
    .line 636
    .line 637
    move-result-object v5

    .line 638
    check-cast v5, [Landroid/text/style/URLSpan;

    .line 639
    .line 640
    array-length v6, v5

    .line 641
    const/4 v7, 0x0

    .line 642
    :goto_d
    if-ge v7, v6, :cond_18

    .line 643
    .line 644
    aget-object v8, v5, v7

    .line 645
    .line 646
    invoke-interface {v11, v8}, Landroid/text/Spannable;->getSpanStart(Ljava/lang/Object;)I

    .line 647
    .line 648
    .line 649
    move-result v9

    .line 650
    invoke-interface {v11, v8}, Landroid/text/Spannable;->getSpanEnd(Ljava/lang/Object;)I

    .line 651
    .line 652
    .line 653
    move-result v8

    .line 654
    const/high16 v10, 0x3f800000    # 1.0f

    .line 655
    .line 656
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 657
    .line 658
    .line 659
    move-result-object v10

    .line 660
    invoke-static {v4, v10}, Ljava/util/Collections;->singletonMap(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;

    .line 661
    .line 662
    .line 663
    move-result-object v10

    .line 664
    invoke-static {v9, v8, v10, v3}, Lefr;->b(IILjava/util/Map;Ljava/util/ArrayList;)V

    .line 665
    .line 666
    .line 667
    add-int/lit8 v7, v7, 0x1

    .line 668
    .line 669
    goto :goto_d

    .line 670
    :cond_18
    const/16 v5, 0x1c

    .line 671
    .line 672
    const/4 v6, 0x4

    .line 673
    const/4 v7, 0x0

    .line 674
    const/4 v8, 0x1

    .line 675
    const/4 v9, 0x0

    .line 676
    goto/16 :goto_4

    .line 677
    .line 678
    :cond_19
    new-instance v2, Lcmz;

    .line 679
    .line 680
    invoke-direct {v2, v1, v3}, Lcmz;-><init>(Ljava/lang/CharSequence;Ljava/util/List;)V

    .line 681
    .line 682
    .line 683
    :goto_e
    new-instance v1, Lwys;

    .line 684
    .line 685
    const/4 v3, 0x4

    .line 686
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 687
    .line 688
    .line 689
    iget-object v2, v2, Lcmz;->a:Ljava/util/List;

    .line 690
    .line 691
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 692
    .line 693
    .line 694
    move-result-object v2

    .line 695
    :goto_f
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 696
    .line 697
    .line 698
    move-result v3

    .line 699
    if-eqz v3, :cond_1a

    .line 700
    .line 701
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 702
    .line 703
    .line 704
    move-result-object v3

    .line 705
    check-cast v3, Lcmy;

    .line 706
    .line 707
    iget v4, v3, Lcmy;->b:I

    .line 708
    .line 709
    invoke-static {}, Loje;->a()Lojd;

    .line 710
    .line 711
    .line 712
    move-result-object v5

    .line 713
    iget v6, v3, Lcmy;->c:I

    .line 714
    .line 715
    invoke-virtual {v0, v4, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 716
    .line 717
    .line 718
    move-result-object v6

    .line 719
    invoke-virtual {v5, v6}, Lojd;->d(Ljava/lang/String;)V

    .line 720
    .line 721
    .line 722
    iget-object v3, v3, Lcmy;->a:Lcmp;

    .line 723
    .line 724
    iget-object v3, v3, Lcmp;->b:Ljava/util/ArrayList;

    .line 725
    .line 726
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 727
    .line 728
    .line 729
    move-result-object v3

    .line 730
    const/4 v7, 0x0

    .line 731
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 732
    .line 733
    .line 734
    move-result-object v3

    .line 735
    check-cast v3, Ljava/lang/String;

    .line 736
    .line 737
    invoke-static {v3}, Lkwf;->F(Ljava/lang/String;)I

    .line 738
    .line 739
    .line 740
    move-result v3

    .line 741
    invoke-virtual {v5, v3}, Lojd;->b(I)V

    .line 742
    .line 743
    .line 744
    invoke-virtual {v5, v4}, Lojd;->c(I)V

    .line 745
    .line 746
    .line 747
    invoke-virtual {v5}, Lojd;->a()Loje;

    .line 748
    .line 749
    .line 750
    move-result-object v3

    .line 751
    invoke-virtual {v1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 752
    .line 753
    .line 754
    goto :goto_f

    .line 755
    :cond_1a
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 756
    .line 757
    .line 758
    move-result-object v0

    .line 759
    return-object v0

    .line 760
    :cond_1b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 761
    .line 762
    const-string v1, "Must not be on main thread"

    .line 763
    .line 764
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 765
    .line 766
    .line 767
    throw v0

    .line 768
    :goto_10
    :try_start_2
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 769
    throw v0

    .line 770
    :catchall_0
    move-exception v0

    .line 771
    goto :goto_10

    .line 772
    :goto_11
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 773
    throw v0

    .line 774
    :catchall_1
    move-exception v0

    .line 775
    goto :goto_11
.end method
