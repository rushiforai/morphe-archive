.class public final synthetic Ltko;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Ljava/util/Locale;


# direct methods
.method public synthetic constructor <init>(Ljava/util/Locale;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltko;->a:Ljava/util/Locale;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    check-cast p1, Lety;

    .line 2
    .line 3
    new-instance v0, Lya;

    .line 4
    .line 5
    iget-object p0, p0, Ltko;->a:Ljava/util/Locale;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lya;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    sget-object p0, Lsnk;->O:Lomh;

    .line 11
    .line 12
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Ljava/lang/Boolean;

    .line 17
    .line 18
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_6

    .line 23
    .line 24
    new-instance p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;

    .line 25
    .line 26
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;-><init>()V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->b:Ljava/util/concurrent/locks/Lock;

    .line 30
    .line 31
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 32
    .line 33
    .line 34
    :try_start_0
    iget-wide v1, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->d:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 35
    .line 36
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->b:Ljava/util/concurrent/locks/Lock;

    .line 37
    .line 38
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 39
    .line 40
    .line 41
    const-wide/16 v3, 0x0

    .line 42
    .line 43
    cmp-long v1, v1, v3

    .line 44
    .line 45
    const-string v2, "readProto"

    .line 46
    .line 47
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesLoader"

    .line 48
    .line 49
    const-string v6, "SpeechAlternativesLoader.java"

    .line 50
    .line 51
    if-eqz v1, :cond_5

    .line 52
    .line 53
    sget-object v1, Ltks;->a:Ltks;

    .line 54
    .line 55
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    iget-object p1, p1, Lety;->b:Laaxu;

    .line 60
    .line 61
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 66
    .line 67
    .line 68
    move-result v7

    .line 69
    if-eqz v7, :cond_2

    .line 70
    .line 71
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, Letz;

    .line 76
    .line 77
    sget-object v8, Ltkr;->a:Ltkr;

    .line 78
    .line 79
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    iget-object v9, v7, Letz;->b:Ljava/lang/String;

    .line 84
    .line 85
    invoke-virtual {v0, v9}, Lya;->q(Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    invoke-virtual {v8}, Laawz;->O()V

    .line 90
    .line 91
    .line 92
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 93
    .line 94
    check-cast v10, Ltkr;

    .line 95
    .line 96
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    iget v11, v10, Ltkr;->b:I

    .line 100
    .line 101
    or-int/lit8 v11, v11, 0x1

    .line 102
    .line 103
    iput v11, v10, Ltkr;->b:I

    .line 104
    .line 105
    iput-object v9, v10, Ltkr;->c:Ljava/lang/String;

    .line 106
    .line 107
    iget-object v7, v7, Letz;->c:Laaxu;

    .line 108
    .line 109
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    new-instance v9, Ltcj;

    .line 114
    .line 115
    const/16 v10, 0x10

    .line 116
    .line 117
    invoke-direct {v9, v10}, Ltcj;-><init>(I)V

    .line 118
    .line 119
    .line 120
    invoke-interface {v7, v9}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    sget-object v9, Lwwd;->a:Lj$/util/stream/Collector;

    .line 125
    .line 126
    invoke-interface {v7, v9}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v7

    .line 130
    check-cast v7, Ljava/lang/Iterable;

    .line 131
    .line 132
    invoke-virtual {v8}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast v9, Ltkr;

    .line 138
    .line 139
    iget-object v10, v9, Ltkr;->d:Laaxu;

    .line 140
    .line 141
    invoke-interface {v10}, Laaxu;->c()Z

    .line 142
    .line 143
    .line 144
    move-result v11

    .line 145
    if-nez v11, :cond_0

    .line 146
    .line 147
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 148
    .line 149
    .line 150
    move-result-object v10

    .line 151
    iput-object v10, v9, Ltkr;->d:Laaxu;

    .line 152
    .line 153
    :cond_0
    iget-object v9, v9, Ltkr;->d:Laaxu;

    .line 154
    .line 155
    invoke-static {v7, v9}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object v7

    .line 162
    check-cast v7, Ltkr;

    .line 163
    .line 164
    invoke-virtual {v1}, Laawz;->O()V

    .line 165
    .line 166
    .line 167
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 168
    .line 169
    check-cast v8, Ltks;

    .line 170
    .line 171
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    iget-object v9, v8, Ltks;->b:Laaxu;

    .line 175
    .line 176
    invoke-interface {v9}, Laaxu;->c()Z

    .line 177
    .line 178
    .line 179
    move-result v10

    .line 180
    if-nez v10, :cond_1

    .line 181
    .line 182
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 183
    .line 184
    .line 185
    move-result-object v9

    .line 186
    iput-object v9, v8, Ltks;->b:Laaxu;

    .line 187
    .line 188
    :cond_1
    iget-object v8, v8, Ltks;->b:Laaxu;

    .line 189
    .line 190
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    goto :goto_0

    .line 194
    :cond_2
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    check-cast p1, Ltks;

    .line 199
    .line 200
    invoke-virtual {p1}, Laavp;->j()[B

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->c:Ljava/util/concurrent/locks/Lock;

    .line 205
    .line 206
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 207
    .line 208
    .line 209
    const-string v7, "SpeechAlternativesTrie.java"

    .line 210
    .line 211
    :try_start_1
    iget-wide v8, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->d:J

    .line 212
    .line 213
    cmp-long v3, v8, v3

    .line 214
    .line 215
    if-nez v3, :cond_3

    .line 216
    .line 217
    sget-object p1, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->a:Lxhg;

    .line 218
    .line 219
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    check-cast p1, Lxhd;

    .line 224
    .line 225
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie"

    .line 226
    .line 227
    const-string v4, "insertAll"

    .line 228
    .line 229
    const/16 v8, 0x44

    .line 230
    .line 231
    invoke-interface {p1, v3, v4, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    check-cast p1, Lxhd;

    .line 236
    .line 237
    const-string v3, "Failed to insertAll: Native object is null. [SD]"

    .line 238
    .line 239
    invoke-interface {p1, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 240
    .line 241
    .line 242
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 243
    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_3
    :try_start_2
    invoke-virtual {p0, v8, v9, p1}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->insertAll(J[B)Z

    .line 247
    .line 248
    .line 249
    move-result p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 250
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 251
    .line 252
    .line 253
    if-nez p1, :cond_4

    .line 254
    .line 255
    :goto_1
    sget-object p1, Ltkp;->a:Lxhg;

    .line 256
    .line 257
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    check-cast p1, Lxhd;

    .line 262
    .line 263
    const/16 v1, 0x54

    .line 264
    .line 265
    invoke-interface {p1, v5, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    check-cast p1, Lxhd;

    .line 270
    .line 271
    const-string v1, "Failed to insert all speech alternatives into trie [SD]"

    .line 272
    .line 273
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    :cond_4
    new-instance p1, Ltkm;

    .line 277
    .line 278
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    invoke-direct {p1, v0, v1, p0}, Ltkm;-><init>(Lya;Lj$/util/Optional;Lj$/util/Optional;)V

    .line 287
    .line 288
    .line 289
    goto :goto_5

    .line 290
    :catchall_0
    move-exception p1

    .line 291
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->c:Ljava/util/concurrent/locks/Lock;

    .line 292
    .line 293
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 294
    .line 295
    .line 296
    throw p1

    .line 297
    :cond_5
    sget-object p0, Ltkp;->a:Lxhg;

    .line 298
    .line 299
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    check-cast p0, Lxhd;

    .line 304
    .line 305
    const/16 v1, 0x59

    .line 306
    .line 307
    invoke-interface {p0, v5, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    check-cast p0, Lxhd;

    .line 312
    .line 313
    const-string v1, "Failed to create SpeechAlternativesTrie. Falling back to ImmutableListMultimap [SD]"

    .line 314
    .line 315
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    goto :goto_2

    .line 319
    :catchall_1
    move-exception p1

    .line 320
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesTrie;->b:Ljava/util/concurrent/locks/Lock;

    .line 321
    .line 322
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 323
    .line 324
    .line 325
    throw p1

    .line 326
    :cond_6
    :goto_2
    new-instance p0, Lwyy;

    .line 327
    .line 328
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 329
    .line 330
    .line 331
    iget-object p1, p1, Lety;->b:Laaxu;

    .line 332
    .line 333
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 334
    .line 335
    .line 336
    move-result-object p1

    .line 337
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 338
    .line 339
    .line 340
    move-result v1

    .line 341
    if-eqz v1, :cond_8

    .line 342
    .line 343
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    check-cast v1, Letz;

    .line 348
    .line 349
    iget-object v2, v1, Letz;->c:Laaxu;

    .line 350
    .line 351
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 356
    .line 357
    .line 358
    move-result v3

    .line 359
    if-eqz v3, :cond_7

    .line 360
    .line 361
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v3

    .line 365
    check-cast v3, Letx;

    .line 366
    .line 367
    iget-object v4, v1, Letz;->b:Ljava/lang/String;

    .line 368
    .line 369
    invoke-virtual {v0, v4}, Lya;->q(Ljava/lang/String;)Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v4

    .line 373
    iget-object v3, v3, Letx;->b:Ljava/lang/String;

    .line 374
    .line 375
    invoke-virtual {p0, v4, v3}, Lwyy;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 376
    .line 377
    .line 378
    goto :goto_4

    .line 379
    :cond_7
    goto :goto_3

    .line 380
    :cond_8
    new-instance p1, Ltkm;

    .line 381
    .line 382
    invoke-virtual {p0}, Lwyy;->a()Lwyz;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    invoke-direct {p1, v0, p0, v1}, Ltkm;-><init>(Lya;Lj$/util/Optional;Lj$/util/Optional;)V

    .line 395
    .line 396
    .line 397
    :goto_5
    return-object p1
.end method
