.class public final synthetic Lawc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laun;Landroid/os/Handler;Ljava/util/concurrent/Callable;I)V
    .locals 0

    .line 18
    iput p4, p0, Lawc;->$cid:I

    iput-object p2, p0, Lawc;->b:Ljava/lang/Object;

    iput-object p3, p0, Lawc;->c:Ljava/lang/Object;

    iput-object p1, p0, Lawc;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p4, p0, Lawc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lawc;->a:Ljava/lang/Object;

    iput-object p2, p0, Lawc;->b:Ljava/lang/Object;

    iput-object p3, p0, Lawc;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 16
    iput p4, p0, Lawc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lawc;->b:Ljava/lang/Object;

    iput-object p2, p0, Lawc;->a:Ljava/lang/Object;

    iput-object p3, p0, Lawc;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 17
    iput p4, p0, Lawc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lawc;->b:Ljava/lang/Object;

    iput-object p2, p0, Lawc;->c:Ljava/lang/Object;

    iput-object p3, p0, Lawc;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/concurrent/Executor;Lacxh;I)V
    .locals 0

    .line 1
    iput p3, p0, Lawc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lawc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, "setForegroundAsync"

    .line 9
    .line 10
    iput-object p1, p0, Lawc;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p2, p0, Lawc;->c:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Lawc;->$cid:I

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
    move-object v4, p1

    .line 10
    sget-object p1, Lqpg;->a:Ljava/util/Map;

    .line 11
    .line 12
    iget-object p1, p0, Lawc;->c:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p1, [Lqpc;

    .line 15
    .line 16
    array-length v0, p1

    .line 17
    move v1, v2

    .line 18
    goto/16 :goto_3

    .line 19
    .line 20
    :pswitch_0
    iget-object v0, p0, Lawc;->a:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v1, p0, Lawc;->b:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance v3, Lqom;

    .line 25
    .line 26
    check-cast v1, Luhj;

    .line 27
    .line 28
    check-cast v0, Lqon;

    .line 29
    .line 30
    invoke-direct {v3, v0, p1, v1}, Lqom;-><init>(Lqon;Lbdi;Luhj;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lawc;->c:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v0, v0, Lqon;->b:Lqoq;

    .line 36
    .line 37
    invoke-virtual {v0}, Lqoq;->a()Ladsw;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    new-instance v1, Laduv;

    .line 42
    .line 43
    check-cast p0, Ladsz;

    .line 44
    .line 45
    invoke-direct {v1, v0, p0}, Laduv;-><init>(Ladsw;Ladsz;)V

    .line 46
    .line 47
    .line 48
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    new-instance p0, Lpyg;

    .line 52
    .line 53
    const/16 v0, 0x13

    .line 54
    .line 55
    invoke-direct {p0, v1, v0}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    sget-object v0, Lyav;->a:Lyav;

    .line 59
    .line 60
    invoke-virtual {p1, p0, v0}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v1, v3}, Ladrz;->b(Ladsa;)V

    .line 64
    .line 65
    .line 66
    return-object v3

    .line 67
    :pswitch_1
    iget-object v0, p0, Lawc;->a:Ljava/lang/Object;

    .line 68
    .line 69
    sget-object v1, Lohu;->instance:Lohu;

    .line 70
    .line 71
    new-instance v3, Loim;

    .line 72
    .line 73
    check-cast v0, Loin;

    .line 74
    .line 75
    invoke-direct {v3, v0, p1}, Loim;-><init>(Loin;Lbdi;)V

    .line 76
    .line 77
    .line 78
    iget-object p1, v1, Lohu;->k:Landroid/graphics/Typeface;

    .line 79
    .line 80
    iget-object p1, p0, Lawc;->b:Ljava/lang/Object;

    .line 81
    .line 82
    sget-object v0, Lohu;->e:Lbma;

    .line 83
    .line 84
    check-cast p1, Landroid/content/Context;

    .line 85
    .line 86
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-virtual {v1}, Llut;->o()Lnqm;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    if-eqz v1, :cond_0

    .line 95
    .line 96
    invoke-interface {v1}, Lnqm;->aS()Lj$/util/Optional;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    if-eqz v1, :cond_0

    .line 101
    .line 102
    invoke-static {v1}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    check-cast v1, Lycf;

    .line 107
    .line 108
    if-nez v1, :cond_1

    .line 109
    .line 110
    :cond_0
    sget-object v1, Lnqi;->a:Lnqi;

    .line 111
    .line 112
    const-string v4, "getUiExecutor(...)"

    .line 113
    .line 114
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    :cond_1
    iget-object p0, p0, Lawc;->c:Ljava/lang/Object;

    .line 118
    .line 119
    new-instance v4, Lbxi;

    .line 120
    .line 121
    invoke-direct {v4, v3, v1}, Lbxi;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-static {v0}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-static {p1, v0, v2, p0, v4}, Lbme;->b(Landroid/content/Context;Ljava/util/List;ILjava/util/concurrent/Executor;Lbxi;)Landroid/graphics/Typeface;

    .line 133
    .line 134
    .line 135
    const-string v3, "loadEmojiCompatTypefaceAsync"

    .line 136
    .line 137
    return-object v3

    .line 138
    :pswitch_2
    iget-object v0, p0, Lawc;->b:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 141
    .line 142
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->c:Landroid/view/translation/TranslationManager;

    .line 143
    .line 144
    if-nez v2, :cond_2

    .line 145
    .line 146
    invoke-virtual {p1, v3}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    return-object v3

    .line 150
    :cond_2
    iget-object v4, p0, Lawc;->c:Ljava/lang/Object;

    .line 151
    .line 152
    iget-object p0, p0, Lawc;->a:Ljava/lang/Object;

    .line 153
    .line 154
    iput-object p1, v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->translatorCompleter:Lbdi;

    .line 155
    .line 156
    new-instance v5, Landroid/view/translation/TranslationSpec;

    .line 157
    .line 158
    check-cast p0, Ljava/lang/String;

    .line 159
    .line 160
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/String;)Landroid/icu/util/ULocale;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-direct {v5, p0, v1}, Landroid/view/translation/TranslationSpec;-><init>(Landroid/icu/util/ULocale;I)V

    .line 165
    .line 166
    .line 167
    new-instance p0, Landroid/view/translation/TranslationSpec;

    .line 168
    .line 169
    check-cast v4, Ljava/lang/String;

    .line 170
    .line 171
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/String;)Landroid/icu/util/ULocale;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    invoke-direct {p0, v4, v1}, Landroid/view/translation/TranslationSpec;-><init>(Landroid/icu/util/ULocale;I)V

    .line 176
    .line 177
    .line 178
    new-instance v1, Landroid/view/translation/TranslationContext$Builder;

    .line 179
    .line 180
    invoke-direct {v1, v5, p0}, Landroid/view/translation/TranslationContext$Builder;-><init>(Landroid/view/translation/TranslationSpec;Landroid/view/translation/TranslationSpec;)V

    .line 181
    .line 182
    .line 183
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationContext$Builder;)Landroid/view/translation/TranslationContext;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    new-instance v1, Lkak;

    .line 191
    .line 192
    const/16 v4, 0xb

    .line 193
    .line 194
    invoke-direct {v1, p1, v4}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 195
    .line 196
    .line 197
    iget-object p1, v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->d:Lyce;

    .line 198
    .line 199
    invoke-static {v2, p0, p1, v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationManager;Landroid/view/translation/TranslationContext;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V

    .line 200
    .line 201
    .line 202
    return-object v3

    .line 203
    :pswitch_3
    iget-object v0, p0, Lawc;->b:Ljava/lang/Object;

    .line 204
    .line 205
    check-cast v0, Liea;

    .line 206
    .line 207
    iget-object v0, v0, Liea;->b:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 208
    .line 209
    iget-object v1, p0, Lawc;->a:Ljava/lang/Object;

    .line 210
    .line 211
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 212
    .line 213
    check-cast v1, Lped;

    .line 214
    .line 215
    invoke-virtual {v1, v0}, Lped;->r(Ljava/lang/String;)Lpea;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    if-eqz v0, :cond_3

    .line 220
    .line 221
    iget-object p0, p0, Lawc;->c:Ljava/lang/Object;

    .line 222
    .line 223
    new-instance v1, Lidx;

    .line 224
    .line 225
    invoke-direct {v1, p1}, Lidx;-><init>(Lbdi;)V

    .line 226
    .line 227
    .line 228
    check-cast p0, Lqge;

    .line 229
    .line 230
    invoke-virtual {v0, p0, v1}, Lpea;->D(Lqge;Lpdx;)V

    .line 231
    .line 232
    .line 233
    goto :goto_0

    .line 234
    :cond_3
    invoke-virtual {p1, v3}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    :goto_0
    const-string v3, "RequestKeyboard"

    .line 238
    .line 239
    return-object v3

    .line 240
    :pswitch_4
    new-instance v0, Ldsw;

    .line 241
    .line 242
    iget-object v3, p0, Lawc;->c:Ljava/lang/Object;

    .line 243
    .line 244
    const/4 v4, 0x6

    .line 245
    invoke-direct {v0, v3, v4}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 246
    .line 247
    .line 248
    sget-object v4, Lyav;->a:Lyav;

    .line 249
    .line 250
    invoke-virtual {p1, v0, v4}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 251
    .line 252
    .line 253
    iget-object v0, p0, Lawc;->a:Ljava/lang/Object;

    .line 254
    .line 255
    new-instance v4, Leqe;

    .line 256
    .line 257
    invoke-direct {v4, p1, v0, v2}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 258
    .line 259
    .line 260
    iget-object p0, p0, Lawc;->b:Ljava/lang/Object;

    .line 261
    .line 262
    move-object v0, p0

    .line 263
    check-cast v0, Lefl;

    .line 264
    .line 265
    iget-object v2, v0, Lefl;->c:Ljava/lang/Object;

    .line 266
    .line 267
    monitor-enter v2

    .line 268
    :try_start_0
    move-object v5, p0

    .line 269
    check-cast v5, Lefl;

    .line 270
    .line 271
    iget-boolean v5, v5, Lefl;->a:Z

    .line 272
    .line 273
    if-eqz v5, :cond_4

    .line 274
    .line 275
    invoke-interface {v4}, Ljava/lang/Runnable;->run()V

    .line 276
    .line 277
    .line 278
    monitor-exit v2

    .line 279
    goto :goto_1

    .line 280
    :cond_4
    check-cast p0, Lefl;

    .line 281
    .line 282
    iget-object p0, p0, Lefl;->b:Ljava/lang/Object;

    .line 283
    .line 284
    invoke-interface {p0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 288
    :goto_1
    new-instance p0, Lmps;

    .line 289
    .line 290
    invoke-direct {p0, v0, p1, v4, v1}, Lmps;-><init>(Lefl;Lbdi;Ljava/lang/Runnable;I)V

    .line 291
    .line 292
    .line 293
    sget-object p1, Lyav;->a:Lyav;

    .line 294
    .line 295
    invoke-static {v3, p0, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 296
    .line 297
    .line 298
    const-string v3, "FailureSignal.propagate"

    .line 299
    .line 300
    return-object v3

    .line 301
    :goto_2
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 302
    throw p0

    .line 303
    :catchall_0
    move-exception v0

    .line 304
    move-object p0, v0

    .line 305
    goto :goto_2

    .line 306
    :pswitch_5
    iget-object v0, p0, Lawc;->a:Ljava/lang/Object;

    .line 307
    .line 308
    iget-object v1, p0, Lawc;->b:Ljava/lang/Object;

    .line 309
    .line 310
    iget-object p0, p0, Lawc;->c:Ljava/lang/Object;

    .line 311
    .line 312
    const-string v7, "Failed to run inference."

    .line 313
    .line 314
    :try_start_2
    check-cast v1, Lepr;

    .line 315
    .line 316
    iget-object v1, v1, Lepr;->a:Ljava/lang/Object;

    .line 317
    .line 318
    new-instance v2, Lepq;

    .line 319
    .line 320
    move-object v4, v0

    .line 321
    check-cast v4, Leps;

    .line 322
    .line 323
    invoke-direct {v2, v4, p1}, Lepq;-><init>(Leps;Lbdi;)V

    .line 324
    .line 325
    .line 326
    move-object v4, v0

    .line 327
    check-cast v4, Leps;

    .line 328
    .line 329
    invoke-virtual {v4, v1, p0, v2}, Leps;->c(Ljava/lang/Object;Ljava/lang/Object;Leqh;)Lene;

    .line 330
    .line 331
    .line 332
    move-result-object p0
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 333
    new-instance v1, Ldsw;

    .line 334
    .line 335
    const/4 v2, 0x3

    .line 336
    invoke-direct {v1, p0, v2}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 337
    .line 338
    .line 339
    check-cast v0, Leps;

    .line 340
    .line 341
    iget-object p0, v0, Leps;->d:Lyce;

    .line 342
    .line 343
    invoke-virtual {p1, v1, p0}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 344
    .line 345
    .line 346
    const-string v3, "runInferenceFuture"

    .line 347
    .line 348
    return-object v3

    .line 349
    :catch_0
    move-exception v0

    .line 350
    move-object p0, v0

    .line 351
    move-object v8, p0

    .line 352
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 353
    .line 354
    invoke-static {p0, v7, v8}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 355
    .line 356
    .line 357
    new-instance v4, Lepg;

    .line 358
    .line 359
    const/4 v6, 0x0

    .line 360
    const/4 v9, 0x0

    .line 361
    const/4 v5, 0x2

    .line 362
    invoke-direct/range {v4 .. v9}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 363
    .line 364
    .line 365
    invoke-virtual {p1, v4}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 366
    .line 367
    .line 368
    return-object v3

    .line 369
    :catch_1
    move-exception v0

    .line 370
    move-object p0, v0

    .line 371
    move-object v8, p0

    .line 372
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 373
    .line 374
    invoke-static {p0, v7, v8}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 375
    .line 376
    .line 377
    new-instance v4, Lepg;

    .line 378
    .line 379
    const/4 v6, 0x6

    .line 380
    const/4 v9, 0x0

    .line 381
    const/4 v5, 0x2

    .line 382
    invoke-direct/range {v4 .. v9}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {p1, v4}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 386
    .line 387
    .line 388
    return-object v3

    .line 389
    :pswitch_6
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 390
    .line 391
    invoke-direct {v4, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 392
    .line 393
    .line 394
    new-instance v0, Lbzi;

    .line 395
    .line 396
    const/16 v1, 0xc

    .line 397
    .line 398
    invoke-direct {v0, v4, v1}, Lbzi;-><init>(Ljava/lang/Object;I)V

    .line 399
    .line 400
    .line 401
    sget-object v1, Lcvo;->a:Lcvo;

    .line 402
    .line 403
    invoke-virtual {p1, v0, v1}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 404
    .line 405
    .line 406
    iget-object v6, p0, Lawc;->c:Ljava/lang/Object;

    .line 407
    .line 408
    new-instance v3, Lpf;

    .line 409
    .line 410
    const/16 v7, 0x11

    .line 411
    .line 412
    const/4 v8, 0x0

    .line 413
    move-object v5, p1

    .line 414
    invoke-direct/range {v3 .. v8}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 415
    .line 416
    .line 417
    iget-object p1, p0, Lawc;->a:Ljava/lang/Object;

    .line 418
    .line 419
    invoke-interface {p1, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 420
    .line 421
    .line 422
    iget-object v3, p0, Lawc;->b:Ljava/lang/Object;

    .line 423
    .line 424
    return-object v3

    .line 425
    :pswitch_7
    move-object v4, p1

    .line 426
    iget-object v3, p0, Lawc;->c:Ljava/lang/Object;

    .line 427
    .line 428
    iget-object p1, p0, Lawc;->b:Ljava/lang/Object;

    .line 429
    .line 430
    new-instance v0, Lew;

    .line 431
    .line 432
    iget-object v1, p0, Lawc;->a:Ljava/lang/Object;

    .line 433
    .line 434
    move-object v2, p1

    .line 435
    check-cast v2, Lalf;

    .line 436
    .line 437
    const/4 v5, 0x7

    .line 438
    invoke-direct/range {v0 .. v5}, Lew;-><init>(Ljava/lang/Object;Lalf;Ljava/util/Map;Lbdi;I)V

    .line 439
    .line 440
    .line 441
    check-cast v1, Lawz;

    .line 442
    .line 443
    invoke-virtual {v1, v0}, Lawz;->b(Ljava/lang/Runnable;)V

    .line 444
    .line 445
    .line 446
    const-string v3, "Init GlRenderer"

    .line 447
    .line 448
    return-object v3

    .line 449
    :pswitch_8
    move-object v4, p1

    .line 450
    iget-object p1, p0, Lawc;->b:Ljava/lang/Object;

    .line 451
    .line 452
    new-instance v0, Laqg;

    .line 453
    .line 454
    check-cast p1, Landroid/os/Handler;

    .line 455
    .line 456
    const/4 v1, 0x7

    .line 457
    invoke-direct {v0, p0, p1, v1}, Laqg;-><init>(Lawc;Landroid/os/Handler;I)V

    .line 458
    .line 459
    .line 460
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 461
    .line 462
    .line 463
    move-result-object p1

    .line 464
    invoke-virtual {v4, v0, p1}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 465
    .line 466
    .line 467
    iget-object p1, p0, Lawc;->a:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p1, Laun;

    .line 470
    .line 471
    iget-object p1, p1, Laun;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 472
    .line 473
    invoke-virtual {p1, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 474
    .line 475
    .line 476
    iget-object p0, p0, Lawc;->c:Ljava/lang/Object;

    .line 477
    .line 478
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    const-string p1, "HandlerScheduledFuture-"

    .line 487
    .line 488
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    goto :goto_5

    .line 493
    :pswitch_9
    move-object v4, p1

    .line 494
    iget-object v3, p0, Lawc;->c:Ljava/lang/Object;

    .line 495
    .line 496
    iget-object p1, p0, Lawc;->b:Ljava/lang/Object;

    .line 497
    .line 498
    new-instance v0, Lew;

    .line 499
    .line 500
    iget-object v1, p0, Lawc;->a:Ljava/lang/Object;

    .line 501
    .line 502
    move-object v2, p1

    .line 503
    check-cast v2, Lalf;

    .line 504
    .line 505
    const/4 v5, 0x6

    .line 506
    invoke-direct/range {v0 .. v5}, Lew;-><init>(Ljava/lang/Object;Lalf;Ljava/util/Map;Lbdi;I)V

    .line 507
    .line 508
    .line 509
    check-cast v1, Lawg;

    .line 510
    .line 511
    invoke-virtual {v1, v0}, Lawg;->b(Ljava/lang/Runnable;)V

    .line 512
    .line 513
    .line 514
    const-string v3, "Init GlRenderer"

    .line 515
    .line 516
    goto :goto_5

    .line 517
    :goto_3
    if-ge v1, v0, :cond_6

    .line 518
    .line 519
    aget-object v5, p1, v1

    .line 520
    .line 521
    invoke-static {v5}, Lqpg;->f(Lqpc;)Z

    .line 522
    .line 523
    .line 524
    move-result v5

    .line 525
    if-nez v5, :cond_5

    .line 526
    .line 527
    iget-object p1, p0, Lawc;->a:Ljava/lang/Object;

    .line 528
    .line 529
    move-object v5, v4

    .line 530
    iget-object v4, p0, Lawc;->b:Ljava/lang/Object;

    .line 531
    .line 532
    sget-object p0, Lwrx;->a:Ljava/util/Random;

    .line 533
    .line 534
    invoke-virtual {p0}, Ljava/util/Random;->nextInt()I

    .line 535
    .line 536
    .line 537
    move-result p0

    .line 538
    new-instance v0, Ljava/lang/StringBuilder;

    .line 539
    .line 540
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 541
    .line 542
    .line 543
    check-cast p1, Lryh;

    .line 544
    .line 545
    iget-object v1, p1, Lryh;->a:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 548
    .line 549
    .line 550
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 551
    .line 552
    .line 553
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v6

    .line 557
    new-instance v3, Lnwf;

    .line 558
    .line 559
    const/16 v7, 0xb

    .line 560
    .line 561
    const/4 v8, 0x0

    .line 562
    invoke-direct/range {v3 .. v8}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 563
    .line 564
    .line 565
    new-array p0, v2, [Lqpc;

    .line 566
    .line 567
    iget-object p1, p1, Lryh;->d:Lwyx;

    .line 568
    .line 569
    invoke-virtual {p1, p0}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    check-cast p0, [Lqpc;

    .line 574
    .line 575
    invoke-static {v3, p0}, Lqpg;->b(Ljava/lang/Runnable;[Lqpc;)Lqpd;

    .line 576
    .line 577
    .line 578
    move-result-object p0

    .line 579
    check-cast v4, Lrye;

    .line 580
    .line 581
    iget-object p1, v4, Lrye;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 582
    .line 583
    invoke-virtual {p1, v6, p0}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 584
    .line 585
    .line 586
    iget-object p1, v4, Lrye;->b:Ljava/util/concurrent/Executor;

    .line 587
    .line 588
    invoke-virtual {p0, p1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 589
    .line 590
    .line 591
    goto :goto_4

    .line 592
    :cond_5
    add-int/lit8 v1, v1, 0x1

    .line 593
    .line 594
    goto :goto_3

    .line 595
    :cond_6
    invoke-virtual {v4, v3}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 596
    .line 597
    .line 598
    :goto_4
    const-string v3, "components-ready-future"

    .line 599
    .line 600
    :goto_5
    return-object v3

    .line 601
    :pswitch_data_0
    .packed-switch 0x0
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
