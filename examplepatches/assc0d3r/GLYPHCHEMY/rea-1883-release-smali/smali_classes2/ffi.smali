.class public final synthetic Lffi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lffi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lffi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lffi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lffi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lffi;->b:Ljava/lang/Object;

    iput-object p2, p0, Lffi;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lffi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    sget-object v0, Ljhl;->a:Lxhg;

    .line 10
    .line 11
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 12
    .line 13
    sget-object v1, Lxej;->a:Lxej;

    .line 14
    .line 15
    check-cast v0, Lorm;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxaf;

    .line 22
    .line 23
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 24
    .line 25
    sget-object v1, Lxed;->a:Lwyx;

    .line 26
    .line 27
    check-cast p0, Lorm;

    .line 28
    .line 29
    invoke-virtual {p0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lwyx;

    .line 34
    .line 35
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    new-instance v1, Ljhj;

    .line 43
    .line 44
    invoke-direct {v1, v0, v2}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-interface {p0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 52
    .line 53
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    move-object v3, p0

    .line 58
    check-cast v3, Lwyx;

    .line 59
    .line 60
    return-object v3

    .line 61
    :pswitch_0
    new-instance v3, Ljava/util/ArrayList;

    .line 62
    .line 63
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 64
    .line 65
    .line 66
    :goto_0
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 67
    .line 68
    move-object v4, v0

    .line 69
    check-cast v4, Lxed;

    .line 70
    .line 71
    iget v4, v4, Lxed;->d:I

    .line 72
    .line 73
    if-ge v2, v4, :cond_11

    .line 74
    .line 75
    iget-object v4, p0, Lffi;->b:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Ljava/util/Locale;

    .line 82
    .line 83
    check-cast v4, Ljfk;

    .line 84
    .line 85
    iget-object v4, v4, Ljfk;->d:Lgmu;

    .line 86
    .line 87
    sget-object v5, Lgmv;->a:Lgmv;

    .line 88
    .line 89
    invoke-virtual {v4, v1, v0, v5}, Lgmu;->d(ZLjava/util/Locale;Lgmv;)Ljava/io/File;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    if-nez v4, :cond_0

    .line 94
    .line 95
    sget-object v4, Ljfk;->b:Lxhg;

    .line 96
    .line 97
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    check-cast v4, Lxhd;

    .line 102
    .line 103
    const/16 v5, 0x5d

    .line 104
    .line 105
    const-string v6, "EmojiSearchJniEngine.java"

    .line 106
    .line 107
    const-string v7, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchJniEngine"

    .line 108
    .line 109
    const-string v8, "getEmojiSearchFilePaths"

    .line 110
    .line 111
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    check-cast v4, Lxhd;

    .line 116
    .line 117
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    const-string v5, "activate() called before emoji data file readied for locale %s"

    .line 122
    .line 123
    invoke-interface {v4, v5, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_0
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 135
    .line 136
    goto :goto_0

    .line 137
    :pswitch_1
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 138
    .line 139
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p0, Lorm;

    .line 142
    .line 143
    check-cast v0, Lorm;

    .line 144
    .line 145
    invoke-static {p0, v0}, Lfhf;->aZ(Lorm;Lorm;)Ljava/lang/Boolean;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    return-object v3

    .line 150
    :pswitch_2
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 151
    .line 152
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Lorm;

    .line 155
    .line 156
    check-cast v0, Lorm;

    .line 157
    .line 158
    invoke-static {p0, v0}, Lfhf;->aZ(Lorm;Lorm;)Ljava/lang/Boolean;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    return-object v3

    .line 163
    :pswitch_3
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 164
    .line 165
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Lorm;

    .line 168
    .line 169
    check-cast v0, Lorm;

    .line 170
    .line 171
    invoke-static {p0, v0}, Lfhf;->aZ(Lorm;Lorm;)Ljava/lang/Boolean;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    return-object v3

    .line 176
    :pswitch_4
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast v0, Ljaa;

    .line 179
    .line 180
    iget-object v0, v0, Ljaa;->a:Lwsj;

    .line 181
    .line 182
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    check-cast v0, Lzzx;

    .line 187
    .line 188
    invoke-virtual {v0}, Lzzx;->q()Z

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    if-nez v1, :cond_1

    .line 193
    .line 194
    sget-object v3, Lxed;->a:Lwyx;

    .line 195
    .line 196
    return-object v3

    .line 197
    :cond_1
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 198
    .line 199
    iget-object v0, v0, Lzzx;->b:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast v0, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 202
    .line 203
    check-cast p0, Ljava/lang/String;

    .line 204
    .line 205
    invoke-virtual {v0, p0}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionPredictConcepts(Ljava/lang/String;)[Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    invoke-static {p0}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    return-object v3

    .line 214
    :pswitch_5
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 215
    .line 216
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast p0, Ligw;

    .line 219
    .line 220
    check-cast v0, Lskw;

    .line 221
    .line 222
    invoke-virtual {p0, v0}, Ligw;->a(Lskw;)Lwze;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    return-object v3

    .line 227
    :pswitch_6
    new-instance v0, Ljava/util/ArrayList;

    .line 228
    .line 229
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 230
    .line 231
    .line 232
    iget-object v3, p0, Lffi;->a:Ljava/lang/Object;

    .line 233
    .line 234
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 239
    .line 240
    .line 241
    move-result v4

    .line 242
    const-string v5, "enableEntryFutures"

    .line 243
    .line 244
    const-string v6, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    .line 245
    .line 246
    const-string v7, "LanguagePromoExtension.java"

    .line 247
    .line 248
    if-eqz v4, :cond_3

    .line 249
    .line 250
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v4

    .line 254
    check-cast v4, Lycb;

    .line 255
    .line 256
    invoke-static {v4}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    check-cast v4, Lpho;

    .line 261
    .line 262
    if-nez v4, :cond_2

    .line 263
    .line 264
    sget-object v4, Lifo;->a:Lxhg;

    .line 265
    .line 266
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    check-cast v4, Lxhd;

    .line 271
    .line 272
    const/16 v8, 0x1d4

    .line 273
    .line 274
    invoke-interface {v4, v6, v5, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object v4

    .line 278
    check-cast v4, Lxhd;

    .line 279
    .line 280
    const-string v5, "Failed to fetch entry."

    .line 281
    .line 282
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    goto :goto_3

    .line 286
    :cond_2
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 287
    .line 288
    .line 289
    :goto_3
    goto :goto_2

    .line 290
    :cond_3
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    if-eqz v3, :cond_4

    .line 295
    .line 296
    sget-object p0, Lifo;->a:Lxhg;

    .line 297
    .line 298
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    check-cast p0, Lxhd;

    .line 303
    .line 304
    const/16 v0, 0x1da

    .line 305
    .line 306
    invoke-interface {p0, v6, v5, v0, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    check-cast p0, Lxhd;

    .line 311
    .line 312
    const-string v0, "Failed to get any suggested entries."

    .line 313
    .line 314
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 318
    .line 319
    return-object v3

    .line 320
    :cond_4
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 321
    .line 322
    move-object v3, p0

    .line 323
    check-cast v3, Lifo;

    .line 324
    .line 325
    iget-object v3, v3, Lifo;->b:Lphq;

    .line 326
    .line 327
    invoke-interface {v3, v0}, Lphq;->k(Ljava/util/Collection;)V

    .line 328
    .line 329
    .line 330
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 331
    .line 332
    .line 333
    move-result v4

    .line 334
    move v5, v2

    .line 335
    :goto_4
    if-ge v5, v4, :cond_5

    .line 336
    .line 337
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v6

    .line 341
    check-cast v6, Lpho;

    .line 342
    .line 343
    move-object v7, p0

    .line 344
    check-cast v7, Lojv;

    .line 345
    .line 346
    invoke-virtual {v7}, Lojv;->af()Landroid/content/Context;

    .line 347
    .line 348
    .line 349
    move-result-object v7

    .line 350
    const/4 v8, 0x6

    .line 351
    invoke-static {v7, v6, v8}, Lpjh;->d(Landroid/content/Context;Lpho;I)V

    .line 352
    .line 353
    .line 354
    add-int/lit8 v5, v5, 0x1

    .line 355
    .line 356
    goto :goto_4

    .line 357
    :cond_5
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    check-cast p0, Lpho;

    .line 362
    .line 363
    invoke-static {v3, p0}, Lppj;->h(Lphq;Lpho;)V

    .line 364
    .line 365
    .line 366
    invoke-interface {p0, v1}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 367
    .line 368
    .line 369
    invoke-interface {p0, v2}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 370
    .line 371
    .line 372
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 373
    .line 374
    return-object v3

    .line 375
    :pswitch_7
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 376
    .line 377
    check-cast v0, Lrco;

    .line 378
    .line 379
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    sget-object v1, Loum;->G:Lomh;

    .line 384
    .line 385
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    check-cast v1, Ljava/lang/Boolean;

    .line 390
    .line 391
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 392
    .line 393
    .line 394
    move-result v1

    .line 395
    if-eqz v1, :cond_6

    .line 396
    .line 397
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 398
    .line 399
    check-cast p0, Landroid/content/Context;

    .line 400
    .line 401
    invoke-static {p0}, Lhqm;->c(Landroid/content/Context;)Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 406
    .line 407
    .line 408
    move-result v1

    .line 409
    if-nez v1, :cond_6

    .line 410
    .line 411
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    invoke-virtual {v0, p0}, Lrcm;->j(Lj$/util/Optional;)V

    .line 416
    .line 417
    .line 418
    :cond_6
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    return-object v3

    .line 423
    :pswitch_8
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 424
    .line 425
    check-cast v0, Lgmf;

    .line 426
    .line 427
    iget-object v0, v0, Lgmf;->c:Lwsj;

    .line 428
    .line 429
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    check-cast v0, Ljjw;

    .line 434
    .line 435
    iget-boolean v1, v0, Ljjw;->f:Z

    .line 436
    .line 437
    if-eqz v1, :cond_c

    .line 438
    .line 439
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 440
    .line 441
    check-cast p0, Ljava/lang/String;

    .line 442
    .line 443
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 448
    .line 449
    .line 450
    move-result v1

    .line 451
    if-eqz v1, :cond_7

    .line 452
    .line 453
    sget-object v3, Lxed;->a:Lwyx;

    .line 454
    .line 455
    goto/16 :goto_6

    .line 456
    .line 457
    :cond_7
    iget-object v1, v0, Ljjw;->g:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 458
    .line 459
    const-class v4, Ljka;

    .line 460
    .line 461
    invoke-virtual {v1, v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 462
    .line 463
    .line 464
    move-result-object v1

    .line 465
    check-cast v1, Ljka;

    .line 466
    .line 467
    const-string v4, "predictQueries"

    .line 468
    .line 469
    const-string v5, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsHelper"

    .line 470
    .line 471
    const-string v6, "ExpressiveConceptsHelper.java"

    .line 472
    .line 473
    if-nez v1, :cond_8

    .line 474
    .line 475
    sget-object p0, Ljjw;->a:Lxhg;

    .line 476
    .line 477
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    check-cast p0, Lxhd;

    .line 482
    .line 483
    const/16 v0, 0x80

    .line 484
    .line 485
    invoke-interface {p0, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 486
    .line 487
    .line 488
    move-result-object p0

    .line 489
    check-cast p0, Lxhd;

    .line 490
    .line 491
    const-string v0, "ExpressiveConceptsPredictionModule unavailable for the current locale."

    .line 492
    .line 493
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    goto :goto_6

    .line 497
    :cond_8
    invoke-interface {v1}, Ljka;->c()Z

    .line 498
    .line 499
    .line 500
    move-result v7

    .line 501
    if-nez v7, :cond_9

    .line 502
    .line 503
    sget-object p0, Ljjw;->a:Lxhg;

    .line 504
    .line 505
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 506
    .line 507
    .line 508
    move-result-object p0

    .line 509
    check-cast p0, Lxhd;

    .line 510
    .line 511
    const/16 v0, 0x84

    .line 512
    .line 513
    invoke-interface {p0, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    check-cast p0, Lxhd;

    .line 518
    .line 519
    const-string v0, "ExpressiveConceptsPredictionModule available but inactive."

    .line 520
    .line 521
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 522
    .line 523
    .line 524
    goto :goto_6

    .line 525
    :cond_9
    iget v3, v0, Ljjw;->c:I

    .line 526
    .line 527
    sget-object v4, Lfxd;->a:Lwsg;

    .line 528
    .line 529
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 534
    .line 535
    .line 536
    move-result v4

    .line 537
    if-eqz v4, :cond_a

    .line 538
    .line 539
    const-string p0, ""

    .line 540
    .line 541
    goto :goto_5

    .line 542
    :cond_a
    sget-object v4, Lfxd;->a:Lwsg;

    .line 543
    .line 544
    invoke-virtual {v4, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 545
    .line 546
    .line 547
    move-result-object p0

    .line 548
    if-gez v3, :cond_b

    .line 549
    .line 550
    sget-object v2, Lfxd;->b:Lwrg;

    .line 551
    .line 552
    invoke-virtual {v2, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 553
    .line 554
    .line 555
    move-result-object p0

    .line 556
    goto :goto_5

    .line 557
    :cond_b
    sget-object v4, Lfxd;->b:Lwrg;

    .line 558
    .line 559
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    sub-int/2addr v5, v3

    .line 564
    invoke-static {v2, v5}, Ljava/lang/Math;->max(II)I

    .line 565
    .line 566
    .line 567
    move-result v2

    .line 568
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 569
    .line 570
    .line 571
    move-result v3

    .line 572
    invoke-interface {p0, v2, v3}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 573
    .line 574
    .line 575
    move-result-object p0

    .line 576
    invoke-virtual {v4, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object p0

    .line 580
    :goto_5
    iget-object v0, v0, Ljjw;->e:Lomh;

    .line 581
    .line 582
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    check-cast v0, Ljava/lang/Long;

    .line 587
    .line 588
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 589
    .line 590
    .line 591
    move-result v0

    .line 592
    invoke-interface {v1, p0, v0}, Ljka;->a(Ljava/lang/String;I)Lwyx;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    new-instance v0, Ljhi;

    .line 597
    .line 598
    const/16 v1, 0xd

    .line 599
    .line 600
    invoke-direct {v0, v1}, Ljhi;-><init>(I)V

    .line 601
    .line 602
    .line 603
    invoke-static {p0, v0}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 604
    .line 605
    .line 606
    move-result-object p0

    .line 607
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 608
    .line 609
    .line 610
    move-result-object v3

    .line 611
    :cond_c
    :goto_6
    if-nez v3, :cond_11

    .line 612
    .line 613
    sget-object v3, Lxed;->a:Lwyx;

    .line 614
    .line 615
    return-object v3

    .line 616
    :pswitch_9
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 617
    .line 618
    check-cast p0, Lgba;

    .line 619
    .line 620
    iget-object p0, p0, Lgba;->g:Lgct;

    .line 621
    .line 622
    iget-object v0, p0, Lgct;->d:Llhc;

    .line 623
    .line 624
    invoke-virtual {v0}, Llhc;->m()J

    .line 625
    .line 626
    .line 627
    move-result-wide v3

    .line 628
    iget-object v0, p0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 629
    .line 630
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 631
    .line 632
    .line 633
    move-result-wide v5

    .line 634
    invoke-virtual {v0, v3, v4}, Lcom/google/android/keyboard/client/delight5/Decoder;->tryInitialize(J)Z

    .line 635
    .line 636
    .line 637
    move-result v0

    .line 638
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 639
    .line 640
    .line 641
    move-result-wide v7

    .line 642
    sub-long/2addr v7, v5

    .line 643
    iget-object p0, p0, Lgct;->b:Lqhw;

    .line 644
    .line 645
    sget-object v5, Lgbl;->a:Lgbl;

    .line 646
    .line 647
    invoke-interface {p0, v5, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 648
    .line 649
    .line 650
    sget-object v5, Lgbi;->I:Lgbi;

    .line 651
    .line 652
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 653
    .line 654
    .line 655
    move-result-object v3

    .line 656
    new-array v1, v1, [Ljava/lang/Object;

    .line 657
    .line 658
    aput-object v3, v1, v2

    .line 659
    .line 660
    invoke-interface {p0, v5, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 661
    .line 662
    .line 663
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 664
    .line 665
    .line 666
    move-result-object v3

    .line 667
    return-object v3

    .line 668
    :pswitch_a
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 669
    .line 670
    check-cast v0, Lgag;

    .line 671
    .line 672
    iget-object v0, v0, Lgag;->a:Lgai;

    .line 673
    .line 674
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 675
    .line 676
    check-cast p0, Ltzf;

    .line 677
    .line 678
    iget-object p0, p0, Ltzf;->a:Landroid/net/Uri;

    .line 679
    .line 680
    invoke-virtual {v0, p0}, Lgai;->t(Landroid/net/Uri;)Ljava/io/File;

    .line 681
    .line 682
    .line 683
    move-result-object v3

    .line 684
    return-object v3

    .line 685
    :pswitch_b
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v0, Ltzf;

    .line 688
    .line 689
    iget-object v1, v0, Ltzf;->b:Ljava/lang/String;

    .line 690
    .line 691
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 692
    .line 693
    const/16 v2, 0xa

    .line 694
    .line 695
    invoke-virtual {v1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 696
    .line 697
    .line 698
    move-result-object v1

    .line 699
    check-cast p0, Lfzu;

    .line 700
    .line 701
    iget-object p0, p0, Lfzu;->b:Lgai;

    .line 702
    .line 703
    iget-object v0, v0, Ltzf;->a:Landroid/net/Uri;

    .line 704
    .line 705
    invoke-virtual {p0, v0}, Lgai;->t(Landroid/net/Uri;)Ljava/io/File;

    .line 706
    .line 707
    .line 708
    move-result-object p0

    .line 709
    invoke-virtual {p0}, Ljava/io/File;->delete()Z

    .line 710
    .line 711
    .line 712
    invoke-virtual {p0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 713
    .line 714
    .line 715
    move-result-object v0

    .line 716
    if-eqz v0, :cond_d

    .line 717
    .line 718
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 719
    .line 720
    .line 721
    :cond_d
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 722
    .line 723
    .line 724
    move-result-object v0

    .line 725
    invoke-static {v1, v0}, Landroid/system/Os;->symlink(Ljava/lang/String;Ljava/lang/String;)V

    .line 726
    .line 727
    .line 728
    sget-object v0, Lfzu;->a:Lxhg;

    .line 729
    .line 730
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 731
    .line 732
    .line 733
    move-result-object v0

    .line 734
    check-cast v0, Lxhd;

    .line 735
    .line 736
    const/16 v1, 0x2e

    .line 737
    .line 738
    const-string v2, "MddMigrationDownloader.java"

    .line 739
    .line 740
    const-string v4, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddMigrationDownloader"

    .line 741
    .line 742
    const-string v5, "startDownloading"

    .line 743
    .line 744
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 745
    .line 746
    .line 747
    move-result-object v0

    .line 748
    check-cast v0, Lxhd;

    .line 749
    .line 750
    const-string v1, "symlink created at %s"

    .line 751
    .line 752
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 753
    .line 754
    .line 755
    return-object v3

    .line 756
    :pswitch_c
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 757
    .line 758
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 759
    .line 760
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->y:Landroid/content/Context;

    .line 761
    .line 762
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 763
    .line 764
    invoke-static {v0, p0}, Lfsg;->i(Landroid/content/Context;Ljava/util/Collection;)V

    .line 765
    .line 766
    .line 767
    return-object v3

    .line 768
    :pswitch_d
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 769
    .line 770
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 771
    .line 772
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->y:Landroid/content/Context;

    .line 773
    .line 774
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 775
    .line 776
    invoke-static {v0, p0}, Lfsg;->g(Landroid/content/Context;Ljava/util/Collection;)V

    .line 777
    .line 778
    .line 779
    return-object v3

    .line 780
    :pswitch_e
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 781
    .line 782
    check-cast v0, Lfsk;

    .line 783
    .line 784
    iget-object v0, v0, Lfsk;->a:Lfsl;

    .line 785
    .line 786
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 787
    .line 788
    iget-object v1, v0, Lfsl;->b:Landroid/content/Context;

    .line 789
    .line 790
    check-cast p0, Landroid/net/Uri;

    .line 791
    .line 792
    invoke-static {v1, p0}, Lfsr;->f(Landroid/content/Context;Landroid/net/Uri;)Ljava/lang/String;

    .line 793
    .line 794
    .line 795
    move-result-object v1

    .line 796
    invoke-static {v1}, Lfsr;->n(Ljava/lang/String;)Z

    .line 797
    .line 798
    .line 799
    move-result v4

    .line 800
    if-eqz v4, :cond_e

    .line 801
    .line 802
    invoke-virtual {v0, p0}, Lfsl;->q(Landroid/net/Uri;)V

    .line 803
    .line 804
    .line 805
    return-object v3

    .line 806
    :cond_e
    iget-object v4, v0, Lfsl;->q:Ljava/lang/String;

    .line 807
    .line 808
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 809
    .line 810
    .line 811
    move-result v4

    .line 812
    if-nez v4, :cond_11

    .line 813
    .line 814
    invoke-static {v1}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 815
    .line 816
    .line 817
    move-result-object v4

    .line 818
    const-string v5, "screenshot"

    .line 819
    .line 820
    invoke-virtual {v4, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 821
    .line 822
    .line 823
    move-result v5

    .line 824
    if-eqz v5, :cond_11

    .line 825
    .line 826
    const-string v5, "pending"

    .line 827
    .line 828
    invoke-virtual {v4, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 829
    .line 830
    .line 831
    move-result v4

    .line 832
    if-nez v4, :cond_11

    .line 833
    .line 834
    iput-object v1, v0, Lfsl;->q:Ljava/lang/String;

    .line 835
    .line 836
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 837
    .line 838
    .line 839
    move-result-object v4

    .line 840
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 841
    .line 842
    .line 843
    move-result-wide v4

    .line 844
    iget-object v6, v0, Lfsl;->b:Landroid/content/Context;

    .line 845
    .line 846
    invoke-virtual {p0}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 847
    .line 848
    .line 849
    move-result-object v7

    .line 850
    invoke-static {v6, v7}, Lfsr;->g(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 851
    .line 852
    .line 853
    move-result-object v6

    .line 854
    sget-object v7, Lfqz;->a:Lfqz;

    .line 855
    .line 856
    new-instance v7, Lfqy;

    .line 857
    .line 858
    invoke-direct {v7}, Lfqy;-><init>()V

    .line 859
    .line 860
    .line 861
    iput-wide v4, v7, Lfqy;->a:J

    .line 862
    .line 863
    invoke-virtual {v7, v3}, Lfqy;->f(Ljava/lang/String;)V

    .line 864
    .line 865
    .line 866
    invoke-virtual {v7, v3}, Lfqy;->b(Ljava/lang/String;)V

    .line 867
    .line 868
    .line 869
    invoke-virtual {v7, v2}, Lfqy;->d(I)V

    .line 870
    .line 871
    .line 872
    invoke-static {v4, v5}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 873
    .line 874
    .line 875
    move-result-object v2

    .line 876
    iput-object v2, v7, Lfqy;->b:Lj$/time/Instant;

    .line 877
    .line 878
    invoke-virtual {v7, p0}, Lfqy;->g(Landroid/net/Uri;)V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v7, v6}, Lfqy;->e(Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    new-instance v3, Lfqz;

    .line 885
    .line 886
    invoke-direct {v3, v7}, Lfqz;-><init>(Lfqy;)V

    .line 887
    .line 888
    .line 889
    iget-object p0, v0, Lfsl;->x:Lqhw;

    .line 890
    .line 891
    sget-object v0, Lqiu;->k:Lqiu;

    .line 892
    .line 893
    invoke-static {p0, v1, v0, v4, v5}, Lftd;->f(Lqhw;Ljava/lang/String;Lqiu;J)V

    .line 894
    .line 895
    .line 896
    return-object v3

    .line 897
    :pswitch_f
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 898
    .line 899
    check-cast v0, Lfmr;

    .line 900
    .line 901
    iput-object v3, v0, Lfmr;->h:Lycb;

    .line 902
    .line 903
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 904
    .line 905
    check-cast p0, Lqgi;

    .line 906
    .line 907
    invoke-virtual {v0, p0}, Lfmr;->c(Lqgi;)V

    .line 908
    .line 909
    .line 910
    goto :goto_7

    .line 911
    :pswitch_10
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 912
    .line 913
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 914
    .line 915
    check-cast p0, Lfjh;

    .line 916
    .line 917
    check-cast v0, Lojj;

    .line 918
    .line 919
    invoke-virtual {p0, v0}, Lfjh;->d(Lojj;)Z

    .line 920
    .line 921
    .line 922
    move-result p0

    .line 923
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 924
    .line 925
    .line 926
    move-result-object v3

    .line 927
    goto :goto_7

    .line 928
    :pswitch_11
    iget-object v0, p0, Lffi;->a:Ljava/lang/Object;

    .line 929
    .line 930
    sget-object v1, Lmvg;->a:Lmvg;

    .line 931
    .line 932
    invoke-interface {v0, v1}, Lmuq;->a(Lmvg;)Lwyx;

    .line 933
    .line 934
    .line 935
    move-result-object v0

    .line 936
    iget-object p0, p0, Lffi;->b:Ljava/lang/Object;

    .line 937
    .line 938
    check-cast p0, Lffr;

    .line 939
    .line 940
    iget-object p0, p0, Lffr;->h:Ljava/lang/String;

    .line 941
    .line 942
    invoke-virtual {v0, p0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 943
    .line 944
    .line 945
    move-result p0

    .line 946
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 947
    .line 948
    .line 949
    move-result-object v3

    .line 950
    goto :goto_7

    .line 951
    :pswitch_12
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 952
    .line 953
    check-cast v0, Lcom/airbnb/lottie/LottieAnimationView;

    .line 954
    .line 955
    iget-boolean v1, v0, Lcom/airbnb/lottie/LottieAnimationView;->d:Z

    .line 956
    .line 957
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 958
    .line 959
    invoke-virtual {v0}, Lcom/airbnb/lottie/LottieAnimationView;->getContext()Landroid/content/Context;

    .line 960
    .line 961
    .line 962
    move-result-object v0

    .line 963
    if-eqz v1, :cond_f

    .line 964
    .line 965
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 966
    .line 967
    .line 968
    move-result-object v1

    .line 969
    check-cast p0, Ljava/lang/String;

    .line 970
    .line 971
    const-string v2, "asset_"

    .line 972
    .line 973
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 974
    .line 975
    .line 976
    move-result-object v1

    .line 977
    invoke-static {v0, p0, v1}, Ldeg;->a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldet;

    .line 978
    .line 979
    .line 980
    move-result-object v3

    .line 981
    goto :goto_7

    .line 982
    :cond_f
    check-cast p0, Ljava/lang/String;

    .line 983
    .line 984
    invoke-static {v0, p0, v3}, Ldeg;->a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldet;

    .line 985
    .line 986
    .line 987
    move-result-object v3

    .line 988
    goto :goto_7

    .line 989
    :pswitch_13
    iget-object v0, p0, Lffi;->b:Ljava/lang/Object;

    .line 990
    .line 991
    check-cast v0, Landroid/content/Context;

    .line 992
    .line 993
    invoke-static {v0}, Lolo;->a(Landroid/content/Context;)Lolq;

    .line 994
    .line 995
    .line 996
    move-result-object v2

    .line 997
    sget-object v4, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDMODULENAME:Ljava/lang/String;

    .line 998
    .line 999
    invoke-interface {v2, v4}, Lolq;->d(Ljava/lang/String;)Z

    .line 1000
    .line 1001
    .line 1002
    move-result v4

    .line 1003
    iget-object p0, p0, Lffi;->a:Ljava/lang/Object;

    .line 1004
    .line 1005
    if-eqz v4, :cond_10

    .line 1006
    .line 1007
    move-object v4, p0

    .line 1008
    check-cast v4, Lffr;

    .line 1009
    .line 1010
    iput-boolean v1, v4, Lffr;->D:Z

    .line 1011
    .line 1012
    :cond_10
    invoke-static {v0}, Lffr;->e(Landroid/content/Context;)Ljava/lang/String;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v0

    .line 1016
    if-eqz v0, :cond_11

    .line 1017
    .line 1018
    invoke-interface {v2, v0}, Lolq;->d(Ljava/lang/String;)Z

    .line 1019
    .line 1020
    .line 1021
    move-result v0

    .line 1022
    if-eqz v0, :cond_11

    .line 1023
    .line 1024
    check-cast p0, Lffr;

    .line 1025
    .line 1026
    iput-boolean v1, p0, Lffr;->E:Z

    .line 1027
    .line 1028
    :cond_11
    :goto_7
    return-object v3

    .line 1029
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
