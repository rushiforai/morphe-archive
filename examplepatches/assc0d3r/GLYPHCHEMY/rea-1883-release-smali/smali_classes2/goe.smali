.class public final Lgoe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lqhw;

.field final synthetic b:Lgof;

.field final synthetic c:Ljava/util/Locale;

.field final synthetic d:Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;Lqhw;Lgof;Ljava/util/Locale;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lgoe;->a:Lqhw;

    .line 2
    .line 3
    iput-object p3, p0, Lgoe;->b:Lgof;

    .line 4
    .line 5
    iput-object p4, p0, Lgoe;->c:Ljava/util/Locale;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lgoe;->d:Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x52

    .line 8
    .line 9
    const-string v5, "EmojifyModelApi.java"

    .line 10
    .line 11
    const-string v1, "Emojify model sync failed."

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lgoe;->a:Lqhw;

    .line 22
    .line 23
    sget-object p1, Lgyk;->j:Lgyk;

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    new-array v0, v0, [Ljava/lang/Object;

    .line 27
    .line 28
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 14

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Lxhd;

    .line 10
    .line 11
    const/16 v0, 0x47

    .line 12
    .line 13
    const-string v1, "EmojifyModelApi.java"

    .line 14
    .line 15
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi$1"

    .line 16
    .line 17
    const-string v3, "onSuccess"

    .line 18
    .line 19
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxhd;

    .line 24
    .line 25
    const-string v0, "Emojify model sync is complete."

    .line 26
    .line 27
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Lgoe;->a:Lqhw;

    .line 31
    .line 32
    sget-object v0, Lgyk;->i:Lgyk;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    new-array v2, v1, [Ljava/lang/Object;

    .line 36
    .line 37
    invoke-interface {p1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    sget-object p1, Lzat;->a:Lzat;

    .line 41
    .line 42
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iget-object v0, p0, Lgoe;->b:Lgof;

    .line 47
    .line 48
    iget-object v2, p0, Lgoe;->c:Ljava/util/Locale;

    .line 49
    .line 50
    const/4 v3, 0x0

    .line 51
    invoke-virtual {v0, v2, v3}, Lfxw;->j(Ljava/util/Locale;Ljava/lang/String;)Lfyw;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    const-string v2, "num_emojis_for_append"

    .line 56
    .line 57
    const-string v3, "emojify_append_score_threshold"

    .line 58
    .line 59
    const-string v4, "emojify_append_unk_threshold"

    .line 60
    .line 61
    if-nez v0, :cond_0

    .line 62
    .line 63
    sget-object v0, Lgnq;->a:Lgnq;

    .line 64
    .line 65
    goto/16 :goto_3

    .line 66
    .line 67
    :cond_0
    invoke-virtual {v0}, Lfyw;->b()Ljava/io/File;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    if-nez v5, :cond_1

    .line 72
    .line 73
    sget-object v0, Lgnq;->a:Lgnq;

    .line 74
    .line 75
    goto/16 :goto_3

    .line 76
    .line 77
    :cond_1
    invoke-virtual {v5}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    if-nez v5, :cond_2

    .line 82
    .line 83
    sget-object v0, Lgnq;->a:Lgnq;

    .line 84
    .line 85
    goto/16 :goto_3

    .line 86
    .line 87
    :cond_2
    invoke-static {}, Lgnq;->a()Lgnp;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    :goto_0
    array-length v7, v5

    .line 92
    if-ge v1, v7, :cond_6

    .line 93
    .line 94
    aget-object v7, v5, v1

    .line 95
    .line 96
    invoke-virtual {v7}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    const-string v8, ".tflite"

    .line 101
    .line 102
    invoke-virtual {v7, v8}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 103
    .line 104
    .line 105
    move-result v8

    .line 106
    if-eqz v8, :cond_3

    .line 107
    .line 108
    invoke-virtual {v6, v7}, Lgnp;->e(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    const-string v8, "token.csym"

    .line 113
    .line 114
    invoke-virtual {v7, v8}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 115
    .line 116
    .line 117
    move-result v8

    .line 118
    if-eqz v8, :cond_4

    .line 119
    .line 120
    invoke-virtual {v6, v7}, Lgnp;->g(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_4
    const-string v8, "emoji.csym"

    .line 125
    .line 126
    invoke-virtual {v7, v8}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 127
    .line 128
    .line 129
    move-result v8

    .line 130
    if-eqz v8, :cond_5

    .line 131
    .line 132
    invoke-virtual {v6, v7}, Lgnp;->b(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_5
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_6
    invoke-virtual {v0}, Lfyw;->a()Lulo;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-virtual {v0}, Lulo;->n()Lukc;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    :try_start_0
    invoke-virtual {v0}, Lukc;->d()Ljava/util/Set;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    invoke-interface {v1, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    if-eqz v1, :cond_7

    .line 155
    .line 156
    invoke-virtual {v0, v4}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    check-cast v1, Ljava/lang/String;

    .line 161
    .line 162
    invoke-static {v1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    invoke-virtual {v6, v1}, Lgnp;->d(F)V

    .line 167
    .line 168
    .line 169
    :cond_7
    invoke-virtual {v0}, Lukc;->d()Ljava/util/Set;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    invoke-interface {v1, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result v1

    .line 177
    if-eqz v1, :cond_8

    .line 178
    .line 179
    invoke-virtual {v0, v3}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    check-cast v1, Ljava/lang/String;

    .line 184
    .line 185
    invoke-static {v1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    invoke-virtual {v6, v1}, Lgnp;->c(F)V

    .line 190
    .line 191
    .line 192
    :cond_8
    invoke-virtual {v0}, Lukc;->d()Ljava/util/Set;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    invoke-interface {v1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v1

    .line 200
    if-eqz v1, :cond_9

    .line 201
    .line 202
    invoke-virtual {v0, v2}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    check-cast v0, Ljava/lang/String;

    .line 207
    .line 208
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    invoke-virtual {v6, v0}, Lgnp;->f(I)V
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 213
    .line 214
    .line 215
    goto :goto_2

    .line 216
    :catch_0
    move-exception v0

    .line 217
    move-object v13, v0

    .line 218
    sget-object v0, Lgof;->a:Lxhg;

    .line 219
    .line 220
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object v7

    .line 224
    const/16 v11, 0xb1

    .line 225
    .line 226
    const-string v12, "EmojifyModelManager.java"

    .line 227
    .line 228
    const-string v8, "Failed to parse parameters"

    .line 229
    .line 230
    const-string v9, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelManager"

    .line 231
    .line 232
    const-string v10, "getModelFiles"

    .line 233
    .line 234
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 235
    .line 236
    .line 237
    :cond_9
    :goto_2
    invoke-virtual {v6}, Lgnp;->a()Lgnq;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    :goto_3
    sget-object v1, Lgnq;->a:Lgnq;

    .line 242
    .line 243
    invoke-virtual {v0, v1}, Lgnq;->r(Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move-result v1

    .line 247
    const/4 v5, 0x1

    .line 248
    if-nez v1, :cond_a

    .line 249
    .line 250
    iget-object v1, v0, Lgnq;->b:Ljava/lang/String;

    .line 251
    .line 252
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 253
    .line 254
    .line 255
    move-result v6

    .line 256
    if-nez v6, :cond_a

    .line 257
    .line 258
    iget-object v6, v0, Lgnq;->c:Ljava/lang/String;

    .line 259
    .line 260
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 261
    .line 262
    .line 263
    move-result v7

    .line 264
    if-nez v7, :cond_a

    .line 265
    .line 266
    iget-object v7, v0, Lgnq;->d:Ljava/lang/String;

    .line 267
    .line 268
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 269
    .line 270
    .line 271
    move-result v8

    .line 272
    if-nez v8, :cond_a

    .line 273
    .line 274
    sget-object v8, Lzax;->a:Lzax;

    .line 275
    .line 276
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 277
    .line 278
    .line 279
    move-result-object v8

    .line 280
    sget-object v9, Lzaw;->a:Lzaw;

    .line 281
    .line 282
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object v10

    .line 286
    iget v11, v0, Lgnq;->e:F

    .line 287
    .line 288
    invoke-virtual {v10}, Laawz;->O()V

    .line 289
    .line 290
    .line 291
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 292
    .line 293
    check-cast v12, Lzaw;

    .line 294
    .line 295
    iget v13, v12, Lzaw;->b:I

    .line 296
    .line 297
    or-int/lit8 v13, v13, 0x4

    .line 298
    .line 299
    iput v13, v12, Lzaw;->b:I

    .line 300
    .line 301
    iput v11, v12, Lzaw;->e:F

    .line 302
    .line 303
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 304
    .line 305
    .line 306
    move-result-object v10

    .line 307
    check-cast v10, Lzaw;

    .line 308
    .line 309
    invoke-virtual {v8, v4, v10}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 310
    .line 311
    .line 312
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 313
    .line 314
    .line 315
    move-result-object v4

    .line 316
    iget v10, v0, Lgnq;->f:F

    .line 317
    .line 318
    invoke-virtual {v4}, Laawz;->O()V

    .line 319
    .line 320
    .line 321
    iget-object v11, v4, Laawz;->b:Laaxe;

    .line 322
    .line 323
    check-cast v11, Lzaw;

    .line 324
    .line 325
    iget v12, v11, Lzaw;->b:I

    .line 326
    .line 327
    or-int/lit8 v12, v12, 0x4

    .line 328
    .line 329
    iput v12, v11, Lzaw;->b:I

    .line 330
    .line 331
    iput v10, v11, Lzaw;->e:F

    .line 332
    .line 333
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 334
    .line 335
    .line 336
    move-result-object v4

    .line 337
    check-cast v4, Lzaw;

    .line 338
    .line 339
    invoke-virtual {v8, v3, v4}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 343
    .line 344
    .line 345
    move-result-object v3

    .line 346
    sget-object v4, Lgnw;->o:Lomh;

    .line 347
    .line 348
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    check-cast v4, Ljava/lang/Long;

    .line 353
    .line 354
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 355
    .line 356
    .line 357
    move-result v4

    .line 358
    invoke-virtual {v3}, Laawz;->O()V

    .line 359
    .line 360
    .line 361
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 362
    .line 363
    check-cast v10, Lzaw;

    .line 364
    .line 365
    iget v11, v10, Lzaw;->b:I

    .line 366
    .line 367
    or-int/lit8 v11, v11, 0x2

    .line 368
    .line 369
    iput v11, v10, Lzaw;->b:I

    .line 370
    .line 371
    iput v4, v10, Lzaw;->d:I

    .line 372
    .line 373
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 374
    .line 375
    .line 376
    move-result-object v3

    .line 377
    check-cast v3, Lzaw;

    .line 378
    .line 379
    const-string v4, "num_emojis_for_summary"

    .line 380
    .line 381
    invoke-virtual {v8, v4, v3}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 385
    .line 386
    .line 387
    move-result-object v3

    .line 388
    iget v0, v0, Lgnq;->g:I

    .line 389
    .line 390
    invoke-virtual {v3}, Laawz;->O()V

    .line 391
    .line 392
    .line 393
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 394
    .line 395
    check-cast v4, Lzaw;

    .line 396
    .line 397
    iget v9, v4, Lzaw;->b:I

    .line 398
    .line 399
    or-int/lit8 v9, v9, 0x2

    .line 400
    .line 401
    iput v9, v4, Lzaw;->b:I

    .line 402
    .line 403
    iput v0, v4, Lzaw;->d:I

    .line 404
    .line 405
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    check-cast v0, Lzaw;

    .line 410
    .line 411
    invoke-virtual {v8, v2, v0}, Laawz;->bN(Ljava/lang/String;Lzaw;)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    check-cast v0, Lzax;

    .line 419
    .line 420
    invoke-virtual {p1}, Laawz;->O()V

    .line 421
    .line 422
    .line 423
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 424
    .line 425
    check-cast v2, Lzat;

    .line 426
    .line 427
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    iput-object v0, v2, Lzat;->e:Lzax;

    .line 431
    .line 432
    iget v0, v2, Lzat;->b:I

    .line 433
    .line 434
    or-int/lit8 v0, v0, 0x2

    .line 435
    .line 436
    iput v0, v2, Lzat;->b:I

    .line 437
    .line 438
    sget-object v0, Lziq;->a:Lziq;

    .line 439
    .line 440
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 441
    .line 442
    .line 443
    move-result-object v2

    .line 444
    invoke-virtual {v2}, Laawz;->O()V

    .line 445
    .line 446
    .line 447
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 448
    .line 449
    check-cast v3, Lziq;

    .line 450
    .line 451
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    iget v4, v3, Lziq;->b:I

    .line 455
    .line 456
    or-int/2addr v4, v5

    .line 457
    iput v4, v3, Lziq;->b:I

    .line 458
    .line 459
    iput-object v1, v3, Lziq;->c:Ljava/lang/String;

    .line 460
    .line 461
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 462
    .line 463
    .line 464
    move-result-object v1

    .line 465
    check-cast v1, Lziq;

    .line 466
    .line 467
    invoke-virtual {p1, v1}, Laawz;->bK(Lziq;)V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 471
    .line 472
    .line 473
    move-result-object v1

    .line 474
    invoke-virtual {v1}, Laawz;->O()V

    .line 475
    .line 476
    .line 477
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 478
    .line 479
    check-cast v2, Lziq;

    .line 480
    .line 481
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    iget v3, v2, Lziq;->b:I

    .line 485
    .line 486
    or-int/2addr v3, v5

    .line 487
    iput v3, v2, Lziq;->b:I

    .line 488
    .line 489
    iput-object v6, v2, Lziq;->c:Ljava/lang/String;

    .line 490
    .line 491
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 492
    .line 493
    .line 494
    move-result-object v1

    .line 495
    check-cast v1, Lziq;

    .line 496
    .line 497
    invoke-virtual {p1, v1}, Laawz;->bK(Lziq;)V

    .line 498
    .line 499
    .line 500
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-virtual {v0}, Laawz;->O()V

    .line 505
    .line 506
    .line 507
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 508
    .line 509
    check-cast v1, Lziq;

    .line 510
    .line 511
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    iget v2, v1, Lziq;->b:I

    .line 515
    .line 516
    or-int/2addr v2, v5

    .line 517
    iput v2, v1, Lziq;->b:I

    .line 518
    .line 519
    iput-object v7, v1, Lziq;->c:Ljava/lang/String;

    .line 520
    .line 521
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 522
    .line 523
    .line 524
    move-result-object v0

    .line 525
    check-cast v0, Lziq;

    .line 526
    .line 527
    invoke-virtual {p1, v0}, Laawz;->bK(Lziq;)V

    .line 528
    .line 529
    .line 530
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 531
    .line 532
    .line 533
    move-result-object p1

    .line 534
    check-cast p1, Lzat;

    .line 535
    .line 536
    goto :goto_4

    .line 537
    :cond_a
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 538
    .line 539
    .line 540
    move-result-object p1

    .line 541
    check-cast p1, Lzat;

    .line 542
    .line 543
    :goto_4
    iget-object p0, p0, Lgoe;->d:Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;

    .line 544
    .line 545
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;->b:Lzat;

    .line 546
    .line 547
    iput-boolean v5, p0, Lcom/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyModelApi;->c:Z

    .line 548
    .line 549
    return-void
.end method
