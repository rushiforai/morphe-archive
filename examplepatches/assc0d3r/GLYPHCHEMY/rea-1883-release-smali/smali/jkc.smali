.class public Ljkc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljka;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:Lfxq;

.field private final c:Ljava/util/concurrent/atomic/AtomicReference;

.field private d:Lfxy;

.field private e:Ljava/util/Locale;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljkc;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;I)Lwyx;
    .locals 13

    .line 1
    iget-object p0, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljjx;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lxed;->a:Lwyx;

    .line 12
    .line 13
    return-object p0

    .line 14
    :cond_0
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_13

    .line 19
    .line 20
    if-lez p2, :cond_13

    .line 21
    .line 22
    invoke-virtual {p0}, Ljjx;->c()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    const-string v1, "ExpressiveConceptsPredictionManager.java"

    .line 27
    .line 28
    if-nez v0, :cond_1

    .line 29
    .line 30
    sget-object p0, Ljjx;->a:Lxhg;

    .line 31
    .line 32
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 39
    .line 40
    const-string p2, "predict"

    .line 41
    .line 42
    const/16 v0, 0xf2

    .line 43
    .line 44
    invoke-interface {p0, p1, p2, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxhd;

    .line 49
    .line 50
    const-string p1, "predict(): emotion model not initialized"

    .line 51
    .line 52
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    sget-object p0, Lxed;->a:Lwyx;

    .line 56
    .line 57
    return-object p0

    .line 58
    :cond_1
    sget-object v0, Ljjx;->b:Lwsg;

    .line 59
    .line 60
    invoke-virtual {v0, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-static {v0}, Lwcs;->aI(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Ljava/lang/String;

    .line 69
    .line 70
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-nez v2, :cond_6

    .line 75
    .line 76
    invoke-virtual {p0}, Ljjx;->b()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    sget-object v3, Ljki;->a:Ljava/util/Locale;

    .line 81
    .line 82
    invoke-virtual {v3}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v4

    .line 90
    if-eqz v4, :cond_2

    .line 91
    .line 92
    sget-object v4, Ljkh;->a:Lxaf;

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    sget-object v4, Ljki;->b:Ljava/util/Locale;

    .line 96
    .line 97
    invoke-virtual {v4}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    invoke-virtual {v4, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-eqz v4, :cond_3

    .line 106
    .line 107
    sget-object v4, Ljkg;->a:Lxaf;

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_3
    sget-object v4, Ljkf;->a:Lxaf;

    .line 111
    .line 112
    :goto_0
    invoke-virtual {v3}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    invoke-virtual {v5, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v5

    .line 120
    if-eqz v5, :cond_4

    .line 121
    .line 122
    invoke-virtual {v0, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    goto :goto_1

    .line 127
    :cond_4
    sget-object v3, Ljki;->b:Ljava/util/Locale;

    .line 128
    .line 129
    invoke-virtual {v3}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    invoke-virtual {v5, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_5

    .line 138
    .line 139
    invoke-virtual {v0, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    goto :goto_1

    .line 144
    :cond_5
    sget-object v2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 145
    .line 146
    invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    :goto_1
    invoke-virtual {v4, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    if-eqz v0, :cond_6

    .line 155
    .line 156
    sget-object p0, Ljjx;->a:Lxhg;

    .line 157
    .line 158
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    check-cast p0, Lxhd;

    .line 163
    .line 164
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 165
    .line 166
    const-string p2, "predict"

    .line 167
    .line 168
    const/16 v0, 0xf6

    .line 169
    .line 170
    invoke-interface {p0, p1, p2, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    check-cast p0, Lxhd;

    .line 175
    .line 176
    const-string p1, "predict(): emotion model not triggered on incomplete sentences."

    .line 177
    .line 178
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    sget-object p0, Lxed;->a:Lwyx;

    .line 182
    .line 183
    return-object p0

    .line 184
    :cond_6
    iget-object v0, p0, Ljjx;->f:Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;

    .line 185
    .line 186
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 187
    .line 188
    invoke-virtual {p1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 193
    .line 194
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v4

    .line 198
    check-cast v4, Lwyx;

    .line 199
    .line 200
    if-nez v4, :cond_7

    .line 201
    .line 202
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->a:Lomh;

    .line 203
    .line 204
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v4

    .line 208
    check-cast v4, Ljava/lang/String;

    .line 209
    .line 210
    sget-object v5, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->c:Lwsg;

    .line 211
    .line 212
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 213
    .line 214
    invoke-virtual {v4, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v4

    .line 218
    invoke-virtual {v5, v4}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 223
    .line 224
    .line 225
    move-result-object v4

    .line 226
    invoke-virtual {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 227
    .line 228
    .line 229
    :cond_7
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 230
    .line 231
    .line 232
    move-result v3

    .line 233
    const/4 v5, 0x0

    .line 234
    move v6, v5

    .line 235
    :goto_2
    if-ge v6, v3, :cond_8

    .line 236
    .line 237
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v7

    .line 241
    check-cast v7, Ljava/lang/String;

    .line 242
    .line 243
    invoke-virtual {v2, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 244
    .line 245
    .line 246
    move-result v7

    .line 247
    add-int/lit8 v6, v6, 0x1

    .line 248
    .line 249
    if-nez v7, :cond_9

    .line 250
    .line 251
    goto :goto_2

    .line 252
    :cond_8
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->f:Ljava/lang/String;

    .line 253
    .line 254
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->nativeLoadExpressiveConceptModelBlocklistIfNeeded(Ljava/lang/String;)Z

    .line 255
    .line 256
    .line 257
    move-result v0

    .line 258
    if-eqz v0, :cond_a

    .line 259
    .line 260
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->nativeContainsBlocklistTerm(Ljava/lang/String;)Z

    .line 261
    .line 262
    .line 263
    move-result v0

    .line 264
    if-eqz v0, :cond_a

    .line 265
    .line 266
    :cond_9
    sget-object p0, Ljjx;->a:Lxhg;

    .line 267
    .line 268
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lxhd;

    .line 273
    .line 274
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 275
    .line 276
    const-string p2, "predict"

    .line 277
    .line 278
    const/16 v0, 0xfa

    .line 279
    .line 280
    invoke-interface {p0, p1, p2, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    check-cast p0, Lxhd;

    .line 285
    .line 286
    const-string p1, "predict(): emotion model not triggered on blocklist words."

    .line 287
    .line 288
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    sget-object p0, Lxed;->a:Lwyx;

    .line 292
    .line 293
    return-object p0

    .line 294
    :cond_a
    sget-object v0, Ljjx;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    check-cast v0, Lxhd;

    .line 301
    .line 302
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 303
    .line 304
    const-string v3, "predict"

    .line 305
    .line 306
    const/16 v4, 0xfe

    .line 307
    .line 308
    invoke-interface {v0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    check-cast v0, Lxhd;

    .line 313
    .line 314
    const-string v1, "predict(): Fetching candidates from emotion model"

    .line 315
    .line 316
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 320
    .line 321
    .line 322
    iget-object v1, p0, Ljjx;->g:Ljava/lang/Object;

    .line 323
    .line 324
    monitor-enter v1

    .line 325
    :try_start_0
    iget-object v0, p0, Ljjx;->h:Ljjz;

    .line 326
    .line 327
    if-eqz v0, :cond_c

    .line 328
    .line 329
    iget-object v2, v0, Ljjz;->e:Ljjy;

    .line 330
    .line 331
    iget-object v3, v2, Ljjy;->b:Ljava/lang/String;

    .line 332
    .line 333
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    move-result v3

    .line 337
    if-eqz v3, :cond_b

    .line 338
    .line 339
    iget-object p1, v2, Ljjy;->c:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 340
    .line 341
    goto :goto_3

    .line 342
    :cond_b
    :try_start_1
    iget-object v2, v0, Ljjz;->b:Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/BaseExpressiveConceptsPredictor;

    .line 343
    .line 344
    iget-wide v3, v2, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/BaseExpressiveConceptsPredictor;->b:J

    .line 345
    .line 346
    invoke-virtual {v2, v3, v4, p1}, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/BaseExpressiveConceptsPredictor;->predictJni(JLjava/lang/String;)Ljava/util/List;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 351
    .line 352
    .line 353
    move-result-object v2

    .line 354
    new-instance v3, Ljjy;

    .line 355
    .line 356
    invoke-direct {v3, p1, v2}, Ljjy;-><init>(Ljava/lang/String;Lwyx;)V

    .line 357
    .line 358
    .line 359
    iput-object v3, v0, Ljjz;->e:Ljjy;

    .line 360
    .line 361
    iget-object p1, v0, Ljjz;->e:Ljjy;

    .line 362
    .line 363
    iget-object p1, p1, Ljjy;->c:Lwyx;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 364
    .line 365
    goto :goto_3

    .line 366
    :catch_0
    move-exception v0

    .line 367
    move-object p1, v0

    .line 368
    move-object v12, p1

    .line 369
    :try_start_2
    sget-object p1, Ljjz;->a:Lxhg;

    .line 370
    .line 371
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 372
    .line 373
    .line 374
    move-result-object v6

    .line 375
    const-string v9, "predict"

    .line 376
    .line 377
    const-string v8, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModel"

    .line 378
    .line 379
    const-string v11, "ExpressiveConceptsPredictionModel.java"

    .line 380
    .line 381
    const-string v7, "Predictor is active but failed to make predictions"

    .line 382
    .line 383
    const/16 v10, 0x4a

    .line 384
    .line 385
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 386
    .line 387
    .line 388
    sget-object p1, Lxed;->a:Lwyx;

    .line 389
    .line 390
    :goto_3
    monitor-exit v1

    .line 391
    goto :goto_4

    .line 392
    :cond_c
    sget-object p1, Lxed;->a:Lwyx;

    .line 393
    .line 394
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 395
    :goto_4
    sget-object v0, Ljjx;->d:Lomh;

    .line 396
    .line 397
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    check-cast v0, Ljava/lang/Double;

    .line 402
    .line 403
    invoke-virtual {v0}, Ljava/lang/Double;->floatValue()F

    .line 404
    .line 405
    .line 406
    move-result v0

    .line 407
    new-instance v1, Ljava/util/ArrayList;

    .line 408
    .line 409
    invoke-direct {v1, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 410
    .line 411
    .line 412
    sget-object p1, Ljjx;->c:Ljava/util/Comparator;

    .line 413
    .line 414
    invoke-static {v1, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 415
    .line 416
    .line 417
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 418
    .line 419
    .line 420
    move-result p1

    .line 421
    if-nez p1, :cond_d

    .line 422
    .line 423
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object p1

    .line 427
    check-cast p1, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;

    .line 428
    .line 429
    iget-object p1, p1, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->a:Ljava/lang/Object;

    .line 430
    .line 431
    check-cast p1, Ljava/lang/String;

    .line 432
    .line 433
    const-string v2, "neutral"

    .line 434
    .line 435
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    move-result p1

    .line 439
    if-eqz p1, :cond_d

    .line 440
    .line 441
    sget-object p0, Lxed;->a:Lwyx;

    .line 442
    .line 443
    goto :goto_7

    .line 444
    :cond_d
    new-instance p1, Ljava/util/ArrayList;

    .line 445
    .line 446
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 447
    .line 448
    .line 449
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 450
    .line 451
    .line 452
    move-result v2

    .line 453
    :goto_5
    if-ge v5, v2, :cond_12

    .line 454
    .line 455
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    move-result-object v3

    .line 459
    check-cast v3, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;

    .line 460
    .line 461
    iget v4, v3, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->b:F

    .line 462
    .line 463
    cmpg-float v6, v4, v0

    .line 464
    .line 465
    if-ltz v6, :cond_12

    .line 466
    .line 467
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 468
    .line 469
    .line 470
    move-result v6

    .line 471
    if-ge v6, p2, :cond_12

    .line 472
    .line 473
    iget-object v3, v3, Lcom/google/learning/expander/pod/inferenceapi/core/PredictionResult;->a:Ljava/lang/Object;

    .line 474
    .line 475
    check-cast v3, Ljava/lang/String;

    .line 476
    .line 477
    const-string v6, "neutral"

    .line 478
    .line 479
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 480
    .line 481
    .line 482
    move-result v6

    .line 483
    if-nez v6, :cond_11

    .line 484
    .line 485
    new-instance v6, Ljkj;

    .line 486
    .line 487
    invoke-virtual {p0}, Ljjx;->b()Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v7

    .line 491
    sget-object v8, Ljki;->a:Ljava/util/Locale;

    .line 492
    .line 493
    invoke-virtual {v8}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    move-result-object v8

    .line 497
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 498
    .line 499
    .line 500
    move-result v8

    .line 501
    if-eqz v8, :cond_e

    .line 502
    .line 503
    sget-object v7, Ljkh;->b:Lwze;

    .line 504
    .line 505
    goto :goto_6

    .line 506
    :cond_e
    sget-object v8, Ljki;->b:Ljava/util/Locale;

    .line 507
    .line 508
    invoke-virtual {v8}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object v8

    .line 512
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 513
    .line 514
    .line 515
    move-result v7

    .line 516
    if-eqz v7, :cond_f

    .line 517
    .line 518
    sget-object v7, Ljkg;->b:Lwze;

    .line 519
    .line 520
    goto :goto_6

    .line 521
    :cond_f
    sget-object v7, Ljkf;->b:Lwze;

    .line 522
    .line 523
    :goto_6
    invoke-virtual {v7, v3}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v7

    .line 527
    check-cast v7, Ljava/lang/String;

    .line 528
    .line 529
    if-nez v7, :cond_10

    .line 530
    .line 531
    const/16 v7, 0x5f

    .line 532
    .line 533
    const/16 v8, 0x20

    .line 534
    .line 535
    invoke-virtual {v3, v7, v8}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v7

    .line 539
    :cond_10
    invoke-direct {v6, v7, v4}, Ljkj;-><init>(Ljava/lang/String;F)V

    .line 540
    .line 541
    .line 542
    invoke-interface {p1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 543
    .line 544
    .line 545
    :cond_11
    add-int/lit8 v5, v5, 0x1

    .line 546
    .line 547
    goto :goto_5

    .line 548
    :cond_12
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 549
    .line 550
    .line 551
    move-result-object p0

    .line 552
    :goto_7
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 553
    .line 554
    .line 555
    goto :goto_9

    .line 556
    :goto_8
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 557
    throw p0

    .line 558
    :catchall_0
    move-exception v0

    .line 559
    move-object p0, v0

    .line 560
    goto :goto_8

    .line 561
    :cond_13
    sget-object p0, Lxed;->a:Lwyx;

    .line 562
    .line 563
    :goto_9
    return-object p0
.end method

.method public final b(Lfxq;)V
    .locals 12

    .line 1
    const-string v0, "Error getting native address of native library: expressive_concepts_model_less_predictor_jni_native from fileDescriptor: "

    .line 2
    .line 3
    iget-object v1, p0, Ljkc;->e:Ljava/util/Locale;

    .line 4
    .line 5
    invoke-virtual {p1, v1}, Lfxq;->a(Ljava/util/Locale;)Lfxp;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p1}, Lfxp;->r()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const-string v2, "Error getting native address of native library: expressive_concepts_model_less_predictor_jni_native"

    .line 14
    .line 15
    const-string v3, "ExpressiveConceptsPredictionModuleImpl.java"

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    sget-object p0, Ljkc;->b:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 28
    .line 29
    const-string v0, "setupPredictorIfNeeded"

    .line 30
    .line 31
    const/16 v1, 0x40

    .line 32
    .line 33
    invoke-interface {p0, p1, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string p1, "Model files package is invalid"

    .line 40
    .line 41
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_0
    iget-object v1, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    check-cast v1, Ljjx;

    .line 52
    .line 53
    if-eqz v1, :cond_7

    .line 54
    .line 55
    iget-object v4, p1, Lfxp;->b:Ljava/lang/String;

    .line 56
    .line 57
    new-instance v5, Ljava/io/File;

    .line 58
    .line 59
    invoke-direct {v5, v4}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    iget v4, p1, Lfxp;->d:I

    .line 63
    .line 64
    iget-object p0, p0, Ljkc;->e:Ljava/util/Locale;

    .line 65
    .line 66
    iget-object v6, v1, Ljjx;->g:Ljava/lang/Object;

    .line 67
    .line 68
    monitor-enter v6

    .line 69
    :try_start_0
    iget-object v7, v1, Ljjx;->h:Ljjz;

    .line 70
    .line 71
    const/4 v8, 0x0

    .line 72
    if-eqz v7, :cond_1

    .line 73
    .line 74
    iget v9, v7, Ljjz;->c:I

    .line 75
    .line 76
    if-ne v4, v9, :cond_1

    .line 77
    .line 78
    iget-object v7, v7, Ljjz;->d:Ljava/util/Locale;

    .line 79
    .line 80
    invoke-virtual {p0, v7}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    if-eqz v7, :cond_1

    .line 85
    .line 86
    const/4 v8, 0x1

    .line 87
    :cond_1
    monitor-exit v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 88
    const-string v6, "ExpressiveConceptsPredictionManager.java"

    .line 89
    .line 90
    if-eqz v8, :cond_2

    .line 91
    .line 92
    sget-object v0, Ljjx;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lxhd;

    .line 99
    .line 100
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 101
    .line 102
    const-string v5, "setUpPredictor"

    .line 103
    .line 104
    const/16 v7, 0x8b

    .line 105
    .line 106
    invoke-interface {v0, v2, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxhd;

    .line 111
    .line 112
    const-string v2, "Predictor already exists: version %s locale %s"

    .line 113
    .line 114
    invoke-interface {v0, v2, v4, p0}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    goto/16 :goto_3

    .line 118
    .line 119
    :cond_2
    :try_start_1
    sget-object v7, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/ExpressiveConceptsModelLessPredictor;->a:Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_4

    .line 120
    .line 121
    const/4 v7, 0x0

    .line 122
    :try_start_2
    sget-object v8, Lzwd;->a:Ljava/lang/String;
    :try_end_2
    .catch Lzwc; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_4

    .line 123
    .line 124
    const/high16 v8, 0x10000000

    .line 125
    .line 126
    :try_start_3
    invoke-static {v5, v8}, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    if-nez v8, :cond_3

    .line 131
    .line 132
    new-instance v0, Landroid/util/Pair;

    .line 133
    .line 134
    const-wide/16 v8, 0x0

    .line 135
    .line 136
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    invoke-direct {v0, v2, v7}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    goto :goto_0

    .line 144
    :cond_3
    new-instance v9, Landroid/util/Pair;
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Lzwc; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_4

    .line 145
    .line 146
    :try_start_4
    invoke-static {}, Lzwd;->a()V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1

    .line 147
    .line 148
    .line 149
    :try_start_5
    invoke-virtual {v8}, Landroid/os/ParcelFileDescriptor;->getFd()I

    .line 150
    .line 151
    .line 152
    move-result v10

    .line 153
    invoke-static {v10}, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/ExpressiveConceptsModelLessPredictor;->initJniWithFd(I)J

    .line 154
    .line 155
    .line 156
    move-result-wide v10
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0

    .line 157
    :try_start_6
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    invoke-direct {v9, v0, v8}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Lzwc; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_4

    .line 162
    .line 163
    .line 164
    move-object v0, v9

    .line 165
    :goto_0
    :try_start_7
    new-instance v2, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/ExpressiveConceptsModelLessPredictor;

    .line 166
    .line 167
    iget-object v8, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast v8, Ljava/lang/Long;

    .line 170
    .line 171
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 172
    .line 173
    .line 174
    move-result-wide v8

    .line 175
    invoke-direct {v2, v8, v9}, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/ExpressiveConceptsModelLessPredictor;-><init>(J)V

    .line 176
    .line 177
    .line 178
    iget-object v0, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast v0, Landroid/os/ParcelFileDescriptor;

    .line 181
    .line 182
    iput-object v0, v2, Lzwb;->c:Landroid/os/ParcelFileDescriptor;
    :try_end_7
    .catch Lzwc; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_4

    .line 183
    .line 184
    goto :goto_1

    .line 185
    :catch_0
    move-exception v9

    .line 186
    :try_start_8
    sget-object v10, Lzwd;->a:Ljava/lang/String;

    .line 187
    .line 188
    invoke-static {v10, v2, v9}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 189
    .line 190
    .line 191
    new-instance v10, Lzwc;

    .line 192
    .line 193
    invoke-direct {v10, v2, v9}, Lzwc;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 194
    .line 195
    .line 196
    throw v10
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_1

    .line 197
    :catch_1
    move-exception v2

    .line 198
    :try_start_9
    invoke-virtual {v8}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v8

    .line 202
    new-instance v9, Ljava/lang/StringBuilder;

    .line 203
    .line 204
    invoke-direct {v9, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    sget-object v8, Lzwd;->a:Ljava/lang/String;

    .line 215
    .line 216
    invoke-static {v8, v0, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 217
    .line 218
    .line 219
    new-instance v8, Lzwc;

    .line 220
    .line 221
    invoke-direct {v8, v0, v2}, Lzwc;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 222
    .line 223
    .line 224
    throw v8
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_2
    .catch Lzwc; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_4

    .line 225
    :catch_2
    move-exception v0

    .line 226
    :try_start_a
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    const-string v8, "Error opening FileDescriptor from "

    .line 231
    .line 232
    invoke-virtual {v8, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    sget-object v8, Lzwd;->a:Ljava/lang/String;

    .line 237
    .line 238
    invoke-static {v8, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 239
    .line 240
    .line 241
    new-instance v8, Lzwc;

    .line 242
    .line 243
    invoke-direct {v8, v2, v0}, Lzwc;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 244
    .line 245
    .line 246
    throw v8
    :try_end_a
    .catch Lzwc; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_4

    .line 247
    :catch_3
    move-exception v0

    .line 248
    :try_start_b
    sget-object v2, Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/ExpressiveConceptsModelLessPredictor;->a:Ljava/lang/String;

    .line 249
    .line 250
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 251
    .line 252
    .line 253
    move-result-object v5

    .line 254
    const-string v8, "Failed to create BaseExpressiveConceptsPredictor from file: "

    .line 255
    .line 256
    invoke-virtual {v8, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v5

    .line 260
    invoke-static {v2, v5, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 261
    .line 262
    .line 263
    move-object v2, v7

    .line 264
    :goto_1
    if-eqz v2, :cond_5

    .line 265
    .line 266
    new-instance v0, Ljjz;

    .line 267
    .line 268
    invoke-direct {v0, v2, v4, p0}, Ljjz;-><init>(Lcom/google/learning/expander/pod/inferenceapi/expressiveconcepts/BaseExpressiveConceptsPredictor;ILjava/util/Locale;)V

    .line 269
    .line 270
    .line 271
    iget-object v2, v1, Ljjx;->g:Ljava/lang/Object;

    .line 272
    .line 273
    monitor-enter v2
    :try_end_b
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_4

    .line 274
    :try_start_c
    iget-object v5, v1, Ljjx;->h:Ljjz;

    .line 275
    .line 276
    if-eqz v5, :cond_4

    .line 277
    .line 278
    move-object v7, v5

    .line 279
    :cond_4
    iput-object v0, v1, Ljjx;->h:Ljjz;

    .line 280
    .line 281
    monitor-exit v2
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_0

    .line 282
    if-eqz v7, :cond_6

    .line 283
    .line 284
    :try_start_d
    iget-object v0, v1, Ljjx;->e:Lycf;

    .line 285
    .line 286
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    new-instance v2, Ljhh;

    .line 290
    .line 291
    const/4 v5, 0x5

    .line 292
    invoke-direct {v2, v7, v5}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 293
    .line 294
    .line 295
    invoke-interface {v0, v2}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_d
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_4

    .line 296
    .line 297
    .line 298
    goto :goto_3

    .line 299
    :goto_2
    :try_start_e
    monitor-exit v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 300
    :try_start_f
    throw v0

    .line 301
    :catchall_0
    move-exception v0

    .line 302
    goto :goto_2

    .line 303
    :cond_5
    sget-object v0, Ljjx;->a:Lxhg;

    .line 304
    .line 305
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 306
    .line 307
    .line 308
    move-result-object v0

    .line 309
    check-cast v0, Lxhd;

    .line 310
    .line 311
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 312
    .line 313
    const-string v5, "setUpPredictor"

    .line 314
    .line 315
    const/16 v7, 0x96

    .line 316
    .line 317
    invoke-interface {v0, v2, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    check-cast v0, Lxhd;

    .line 322
    .line 323
    const-string v2, "Failed to create predictor: version %s locale %s"

    .line 324
    .line 325
    invoke-interface {v0, v2, v4, p0}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V
    :try_end_f
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_f} :catch_4

    .line 326
    .line 327
    .line 328
    goto :goto_3

    .line 329
    :catch_4
    move-exception v0

    .line 330
    sget-object v2, Ljjx;->a:Lxhg;

    .line 331
    .line 332
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v2

    .line 336
    check-cast v2, Lxhd;

    .line 337
    .line 338
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    check-cast v0, Lxhd;

    .line 343
    .line 344
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionManager"

    .line 345
    .line 346
    const-string v5, "setUpPredictor"

    .line 347
    .line 348
    const/16 v7, 0x99

    .line 349
    .line 350
    invoke-interface {v0, v2, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    check-cast v0, Lxhd;

    .line 355
    .line 356
    const-string v2, "Failed to create predictor: version %s locale %s"

    .line 357
    .line 358
    invoke-interface {v0, v2, v4, p0}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 359
    .line 360
    .line 361
    :cond_6
    :goto_3
    iget-object p0, p1, Lfxp;->c:Ljava/lang/String;

    .line 362
    .line 363
    iget-object p1, v1, Ljjx;->f:Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;

    .line 364
    .line 365
    iput-object p0, p1, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->f:Ljava/lang/String;

    .line 366
    .line 367
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->nativeLoadExpressiveConceptModelBlocklistIfNeeded(Ljava/lang/String;)Z

    .line 368
    .line 369
    .line 370
    move-result p1

    .line 371
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager;->b:Lxhg;

    .line 372
    .line 373
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    check-cast v0, Lxhd;

    .line 378
    .line 379
    const-string v1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/BlocklistManager"

    .line 380
    .line 381
    const-string v2, "loadFileBasedBlocklist"

    .line 382
    .line 383
    const/16 v4, 0x43

    .line 384
    .line 385
    const-string v5, "BlocklistManager.java"

    .line 386
    .line 387
    invoke-interface {v0, v1, v2, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    check-cast v0, Lxhd;

    .line 392
    .line 393
    invoke-static {p1}, Ljava/lang/String;->valueOf(Z)Ljava/lang/String;

    .line 394
    .line 395
    .line 396
    move-result-object p1

    .line 397
    const-string v1, "Blocklist is loaded with %s, load result is %s"

    .line 398
    .line 399
    invoke-interface {v0, v1, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 400
    .line 401
    .line 402
    sget-object p0, Ljkc;->b:Lxhg;

    .line 403
    .line 404
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    check-cast p0, Lxhd;

    .line 409
    .line 410
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 411
    .line 412
    const-string v0, "setupPredictorIfNeeded"

    .line 413
    .line 414
    const/16 v1, 0x4b

    .line 415
    .line 416
    invoke-interface {p0, p1, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    check-cast p0, Lxhd;

    .line 421
    .line 422
    const-string p1, "Prediction manager has been set up."

    .line 423
    .line 424
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 425
    .line 426
    .line 427
    :cond_7
    return-void

    .line 428
    :goto_4
    :try_start_10
    monitor-exit v6
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_1

    .line 429
    throw p0

    .line 430
    :catchall_1
    move-exception p0

    .line 431
    goto :goto_4
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljjx;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Ljjx;->c()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    iget-object p2, p0, Ljkc;->e:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    const-string v0, "lastSyncLocale = "

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Ljkc;->c()Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    new-instance p2, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v0, "isActive = "

    .line 27
    .line 28
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 42
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 6

    .line 1
    const-string p2, "ExpressiveConceptsPredictionModuleImpl.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p2, "ExpressiveConceptsPredictionModuleImpl.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v0, Ljkc;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lxhd;

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 17
    .line 18
    const-string v3, "onCreate"

    .line 19
    .line 20
    const/16 v4, 0x24

    .line 21
    .line 22
    invoke-interface {v1, v2, v3, v4, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    const-string v2, "onCreate()"

    .line 29
    .line 30
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string v1, "expressive_concepts"

    .line 34
    .line 35
    const/4 v2, 0x0

    .line 36
    invoke-static {v1, v2}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-nez v1, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 49
    .line 50
    const-string v0, "onCreate"

    .line 51
    .line 52
    const/16 v1, 0x26

    .line 53
    .line 54
    invoke-interface {p0, p1, v0, v1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const-string p1, "Failed to load module \'expressive_concepts\'."

    .line 61
    .line 62
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    goto/16 :goto_3

    .line 66
    .line 67
    :cond_0
    const-string v1, "expressive_concepts_blocklist"

    .line 68
    .line 69
    invoke-static {v1, v2}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-nez v1, :cond_1

    .line 74
    .line 75
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxhd;

    .line 80
    .line 81
    const-string p1, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 82
    .line 83
    const-string v0, "onCreate"

    .line 84
    .line 85
    const/16 v1, 0x2a

    .line 86
    .line 87
    invoke-interface {p0, p1, v0, v1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const-string p1, "Failed to load module \'expressive_concepts_blocklist\'."

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    goto/16 :goto_3

    .line 99
    .line 100
    :cond_1
    sget-object v1, Lfxq;->a:Lfxq;

    .line 101
    .line 102
    if-nez v1, :cond_3

    .line 103
    .line 104
    const-class v1, Lfxq;

    .line 105
    .line 106
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 107
    :try_start_1
    sget-object v2, Lfxq;->a:Lfxq;

    .line 108
    .line 109
    if-nez v2, :cond_2

    .line 110
    .line 111
    new-instance v2, Lfxq;

    .line 112
    .line 113
    sget v3, Lfyz;->a:I

    .line 114
    .line 115
    sget-object v3, Lfza;->b:Lnik;

    .line 116
    .line 117
    new-instance v4, Lfdr;

    .line 118
    .line 119
    const/16 v5, 0x9

    .line 120
    .line 121
    invoke-direct {v4, p1, v5}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v3, v4}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    check-cast p1, Lfza;

    .line 129
    .line 130
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    iget-object v3, v3, Lnqa;->d:Lycf;

    .line 135
    .line 136
    invoke-direct {v2, p1, v3}, Lfxq;-><init>(Lfza;Lyce;)V

    .line 137
    .line 138
    .line 139
    sput-object v2, Lfxq;->a:Lfxq;

    .line 140
    .line 141
    :cond_2
    monitor-exit v1

    .line 142
    move-object v1, v2

    .line 143
    goto :goto_1

    .line 144
    :goto_0
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 145
    :try_start_2
    throw p0

    .line 146
    :catchall_0
    move-exception p0

    .line 147
    goto :goto_0

    .line 148
    :cond_3
    :goto_1
    iput-object v1, p0, Ljkc;->a:Lfxq;

    .line 149
    .line 150
    iget-object p1, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 151
    .line 152
    new-instance v1, Ljjx;

    .line 153
    .line 154
    invoke-direct {v1}, Ljjx;-><init>()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    const-class v1, Lphf;

    .line 165
    .line 166
    invoke-virtual {p1, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    check-cast p1, Lphf;

    .line 171
    .line 172
    const/4 v1, 0x0

    .line 173
    if-eqz p1, :cond_4

    .line 174
    .line 175
    iget-object p1, p1, Lphf;->a:Lpho;

    .line 176
    .line 177
    goto :goto_2

    .line 178
    :cond_4
    move-object p1, v1

    .line 179
    :goto_2
    invoke-static {p1}, Lphf;->f(Lpho;)Ljava/util/Locale;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    if-nez p1, :cond_5

    .line 184
    .line 185
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    :cond_5
    iput-object p1, p0, Ljkc;->e:Ljava/util/Locale;

    .line 190
    .line 191
    new-instance p1, Ljkb;

    .line 192
    .line 193
    invoke-direct {p1, p0}, Ljkb;-><init>(Ljkc;)V

    .line 194
    .line 195
    .line 196
    iput-object p1, p0, Ljkc;->d:Lfxy;

    .line 197
    .line 198
    iget-object v2, p0, Ljkc;->a:Lfxq;

    .line 199
    .line 200
    invoke-virtual {v2, p1}, Lfxw;->l(Lfxy;)V

    .line 201
    .line 202
    .line 203
    iget-object p1, p0, Ljkc;->a:Lfxq;

    .line 204
    .line 205
    iget-object v2, p0, Ljkc;->e:Ljava/util/Locale;

    .line 206
    .line 207
    invoke-virtual {p1, v2}, Lfxq;->a(Ljava/util/Locale;)Lfxp;

    .line 208
    .line 209
    .line 210
    move-result-object p1

    .line 211
    invoke-virtual {p1}, Lfxp;->r()Z

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    if-eqz p1, :cond_6

    .line 216
    .line 217
    iget-object p1, p0, Ljkc;->a:Lfxq;

    .line 218
    .line 219
    invoke-virtual {p0, p1}, Ljkc;->b(Lfxq;)V

    .line 220
    .line 221
    .line 222
    goto :goto_3

    .line 223
    :cond_6
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object p1

    .line 227
    check-cast p1, Lxhd;

    .line 228
    .line 229
    const-string v0, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 230
    .line 231
    const-string v2, "onCreate"

    .line 232
    .line 233
    const/16 v3, 0x37

    .line 234
    .line 235
    invoke-interface {p1, v0, v2, v3, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    check-cast p1, Lxhd;

    .line 240
    .line 241
    const-string p2, "Syncing expressive concept model."

    .line 242
    .line 243
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    iget-object p0, p0, Ljkc;->a:Lfxq;

    .line 247
    .line 248
    invoke-virtual {p0, v1}, Lfxw;->k(Ljava/util/Locale;)Lycb;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 249
    .line 250
    .line 251
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 252
    .line 253
    .line 254
    return-void

    .line 255
    :catchall_1
    move-exception p0

    .line 256
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 257
    .line 258
    .line 259
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "ExpressiveConceptsPredictionModuleImpl.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "ExpressiveConceptsPredictionModuleImpl.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v1, Ljkc;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lxhd;

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/search/expressiveconcepts/ExpressiveConceptsPredictionModuleImpl"

    .line 17
    .line 18
    const-string v3, "onDestroy"

    .line 19
    .line 20
    const/16 v4, 0x50

    .line 21
    .line 22
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "onDestroy()"

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Ljkc;->a:Lfxq;

    .line 34
    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    iget-object v1, p0, Ljkc;->d:Lfxy;

    .line 38
    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Lfxw;->n(Lfxy;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    iget-object p0, p0, Ljkc;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 45
    .line 46
    const/4 v0, 0x0

    .line 47
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Ljjx;

    .line 52
    .line 53
    if-eqz p0, :cond_1

    .line 54
    .line 55
    invoke-virtual {p0}, Ljjx;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    .line 57
    .line 58
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "ExpressiveConceptsPredictionModuleImpl"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
