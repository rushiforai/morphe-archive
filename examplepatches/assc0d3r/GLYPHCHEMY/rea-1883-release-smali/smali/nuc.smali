.class public final synthetic Lnuc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lnuc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnuc;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lozi;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnuc;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnuc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lpdb;I)V
    .locals 0

    .line 13
    iput p2, p0, Lnuc;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnuc;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpdb;I[B)V
    .locals 0

    .line 14
    iput p2, p0, Lnuc;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnuc;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lnuc;->$cid:I

    .line 4
    .line 5
    const-string v2, "GoogleInputMethodService.java"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 8
    .line 9
    const-string v4, "reload_sub_reason"

    .line 10
    .line 11
    const-string v5, "EmojiKitchenDataCleanupWorker.java"

    .line 12
    .line 13
    const-string v6, "enqueueWork"

    .line 14
    .line 15
    const-string v7, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker"

    .line 16
    .line 17
    const/4 v8, 0x5

    .line 18
    const/4 v9, 0x3

    .line 19
    const/4 v10, 0x4

    .line 20
    const/4 v11, 0x0

    .line 21
    const/4 v12, 0x2

    .line 22
    const/4 v13, 0x0

    .line 23
    const/4 v14, 0x1

    .line 24
    packed-switch v1, :pswitch_data_0

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Lnuc;->a:Ljava/lang/Object;

    .line 28
    .line 29
    move-object v3, v1

    .line 30
    check-cast v3, Lprd;

    .line 31
    .line 32
    iget-object v6, v3, Lprd;->h:Landroid/view/View;

    .line 33
    .line 34
    if-eqz v6, :cond_13

    .line 35
    .line 36
    iget-object v0, v3, Lprd;->d:Lqzm;

    .line 37
    .line 38
    if-eqz v0, :cond_13

    .line 39
    .line 40
    iget-object v2, v3, Lprd;->g:Lqxf;

    .line 41
    .line 42
    if-nez v2, :cond_10

    .line 43
    .line 44
    return-void

    .line 45
    :pswitch_0
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v0, Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {v0}, Landroid/view/View;->requestLayout()V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :pswitch_1
    invoke-static {}, Lply;->a()V

    .line 54
    .line 55
    .line 56
    invoke-static {}, Lpmj;->g()Z

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    sget-object v2, Lqaw;->c:Lqaw;

    .line 61
    .line 62
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    new-array v4, v14, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v3, v4, v13

    .line 69
    .line 70
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 71
    .line 72
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    if-eqz v1, :cond_13

    .line 76
    .line 77
    sget-object v0, Lplg;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lxhd;

    .line 84
    .line 85
    const/16 v1, 0x38

    .line 86
    .line 87
    const-string v2, "ManagedConfigListenerModuleProvider.java"

    .line 88
    .line 89
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/module/ManagedConfigListenerModuleProvider$Module"

    .line 90
    .line 91
    const-string v4, "<init>"

    .line 92
    .line 93
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    check-cast v0, Lxhd;

    .line 98
    .line 99
    const-string v1, "Re-show keyboard due to managed configs change"

    .line 100
    .line 101
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-static {}, Lplu;->a()V

    .line 105
    .line 106
    .line 107
    invoke-static {}, Lplv;->c()V

    .line 108
    .line 109
    .line 110
    return-void

    .line 111
    :pswitch_2
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 112
    .line 113
    sget-object v1, Lqfy;->a:Lxhg;

    .line 114
    .line 115
    move-object v1, v0

    .line 116
    check-cast v1, Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {v1}, Lqev;->E(Landroid/content/Context;)Lqfy;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-virtual {v1}, Lqfy;->a()V

    .line 123
    .line 124
    .line 125
    check-cast v0, Lpki;

    .line 126
    .line 127
    iget-object v1, v0, Lpki;->j:Lppu;

    .line 128
    .line 129
    invoke-virtual {v1, v14}, Lppu;->a(Z)V

    .line 130
    .line 131
    .line 132
    invoke-static {}, Lpof;->a()V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0}, Lpki;->m()V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v0}, Lpki;->u()V

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :pswitch_3
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast v0, Lpki;

    .line 145
    .line 146
    iget-boolean v1, v0, Lpki;->o:Z

    .line 147
    .line 148
    if-eqz v1, :cond_13

    .line 149
    .line 150
    sget-object v1, Lpki;->d:Lxhg;

    .line 151
    .line 152
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    check-cast v1, Lxhd;

    .line 157
    .line 158
    const-string v4, "onDeviceLockStateChanged"

    .line 159
    .line 160
    const/16 v5, 0xd40

    .line 161
    .line 162
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    check-cast v1, Lxhd;

    .line 167
    .line 168
    const-string v2, "Device lock state changed after input view started"

    .line 169
    .line 170
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    sget-object v1, Lpki;->e:Locc;

    .line 174
    .line 175
    const-string v2, "onDeviceLockStateChanged()"

    .line 176
    .line 177
    invoke-virtual {v1, v2}, Locc;->a(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    iget-object v1, v0, Lpki;->I:Lokm;

    .line 181
    .line 182
    invoke-interface {v1}, Lokm;->j()V

    .line 183
    .line 184
    .line 185
    iget-object v1, v0, Lpki;->i:Lpdu;

    .line 186
    .line 187
    invoke-interface {v1, v14}, Lpdu;->f(Z)V

    .line 188
    .line 189
    .line 190
    iget-object v1, v0, Lpki;->i:Lpdu;

    .line 191
    .line 192
    invoke-virtual {v0}, Lpki;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    invoke-interface {v1, v2}, Lpdu;->l(Landroid/view/inputmethod/EditorInfo;)V

    .line 197
    .line 198
    .line 199
    iget-object v0, v0, Lpki;->I:Lokm;

    .line 200
    .line 201
    invoke-interface {v0, v13, v13}, Lokm;->o(ZZ)V

    .line 202
    .line 203
    .line 204
    return-void

    .line 205
    :pswitch_4
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v0, Lpki;

    .line 208
    .line 209
    invoke-virtual {v0}, Lpki;->isInputViewShown()Z

    .line 210
    .line 211
    .line 212
    move-result v1

    .line 213
    if-nez v1, :cond_13

    .line 214
    .line 215
    iget-object v1, v0, Lpki;->G:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 216
    .line 217
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 218
    .line 219
    .line 220
    move-result v1

    .line 221
    if-eqz v1, :cond_13

    .line 222
    .line 223
    sget-object v1, Lpki;->d:Lxhg;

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
    const-string v4, "resetInputViewIfInputViewIsNotShownOnDeferredUiThread"

    .line 232
    .line 233
    const/16 v5, 0xc87

    .line 234
    .line 235
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object v1

    .line 239
    check-cast v1, Lxhd;

    .line 240
    .line 241
    const-string v2, "Resetting input view while keyboard is inactive."

    .line 242
    .line 243
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v0}, Lpki;->as()V

    .line 247
    .line 248
    .line 249
    return-void

    .line 250
    :pswitch_5
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 251
    .line 252
    move-object v1, v0

    .line 253
    check-cast v1, Lpiq;

    .line 254
    .line 255
    iput-object v11, v1, Lpiq;->r:Lycb;

    .line 256
    .line 257
    iget-boolean v2, v1, Lpiq;->q:Z

    .line 258
    .line 259
    if-nez v2, :cond_0

    .line 260
    .line 261
    iget-object v2, v1, Lpiq;->o:Ljava/util/Set;

    .line 262
    .line 263
    new-instance v11, Ljava/util/ArrayList;

    .line 264
    .line 265
    invoke-direct {v11, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 266
    .line 267
    .line 268
    :cond_0
    iget-object v2, v1, Lpiq;->D:Lpio;

    .line 269
    .line 270
    if-eqz v2, :cond_1

    .line 271
    .line 272
    iget-object v2, v2, Lpio;->b:Lxaf;

    .line 273
    .line 274
    goto :goto_0

    .line 275
    :cond_1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 276
    .line 277
    .line 278
    move-result-object v2

    .line 279
    new-instance v3, Loxp;

    .line 280
    .line 281
    const/4 v4, 0x6

    .line 282
    invoke-direct {v3, v4}, Loxp;-><init>(I)V

    .line 283
    .line 284
    .line 285
    invoke-static {v2, v3}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    invoke-static {v2}, Lxaf;->j(Ljava/lang/Iterable;)Lxaf;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    :goto_0
    iget-object v3, v1, Lpiq;->D:Lpio;

    .line 294
    .line 295
    if-eqz v3, :cond_2

    .line 296
    .line 297
    iget-boolean v3, v1, Lpiq;->E:Z

    .line 298
    .line 299
    if-nez v3, :cond_3

    .line 300
    .line 301
    :cond_2
    move v14, v13

    .line 302
    :cond_3
    iget-object v3, v1, Lpiq;->v:Lphv;

    .line 303
    .line 304
    if-eqz v3, :cond_4

    .line 305
    .line 306
    iget-object v3, v1, Lpiq;->p:Ljava/util/Set;

    .line 307
    .line 308
    new-instance v4, Lazp;

    .line 309
    .line 310
    check-cast v3, Lazq;

    .line 311
    .line 312
    invoke-direct {v4, v3}, Lazp;-><init>(Lazq;)V

    .line 313
    .line 314
    .line 315
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 316
    .line 317
    .line 318
    move-result v3

    .line 319
    if-eqz v3, :cond_4

    .line 320
    .line 321
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    check-cast v3, Ljava/lang/String;

    .line 326
    .line 327
    iget-object v5, v1, Lpiq;->v:Lphv;

    .line 328
    .line 329
    invoke-virtual {v5, v11, v3}, Lphv;->d(Ljava/util/Collection;Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    iget-object v5, v1, Lpiq;->R:Lphc;

    .line 333
    .line 334
    invoke-virtual {v5, v11, v3}, Lphc;->d(Ljava/util/Collection;Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    goto :goto_1

    .line 338
    :cond_4
    iget-object v3, v1, Lpiq;->v:Lphv;

    .line 339
    .line 340
    if-eqz v3, :cond_6

    .line 341
    .line 342
    invoke-virtual {v1}, Lpiq;->O()V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v2}, Lxaf;->isEmpty()Z

    .line 346
    .line 347
    .line 348
    move-result v3

    .line 349
    if-nez v3, :cond_5

    .line 350
    .line 351
    invoke-virtual {v1, v2}, Lpiq;->E(Lxaf;)Lpio;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    invoke-virtual {v1, v2, v14}, Lpiq;->ai(Lpio;Z)V

    .line 356
    .line 357
    .line 358
    new-instance v3, Lmgh;

    .line 359
    .line 360
    const/16 v4, 0xe

    .line 361
    .line 362
    invoke-direct {v3, v0, v11, v4}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 363
    .line 364
    .line 365
    iget-object v0, v2, Lpio;->a:Lycb;

    .line 366
    .line 367
    sget-object v2, Lnqi;->a:Lnqi;

    .line 368
    .line 369
    invoke-interface {v0, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 370
    .line 371
    .line 372
    goto :goto_2

    .line 373
    :cond_5
    invoke-virtual {v1}, Lpiq;->ah()V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v1, v11}, Lpiq;->Z(Ljava/util/Collection;)V

    .line 377
    .line 378
    .line 379
    goto :goto_2

    .line 380
    :cond_6
    invoke-virtual {v1}, Lpiq;->ah()V

    .line 381
    .line 382
    .line 383
    :goto_2
    iget-object v0, v1, Lpiq;->o:Ljava/util/Set;

    .line 384
    .line 385
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 386
    .line 387
    .line 388
    iget-object v0, v1, Lpiq;->p:Ljava/util/Set;

    .line 389
    .line 390
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 391
    .line 392
    .line 393
    iput-boolean v13, v1, Lpiq;->q:Z

    .line 394
    .line 395
    return-void

    .line 396
    :pswitch_6
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 397
    .line 398
    check-cast v0, Lpiq;

    .line 399
    .line 400
    iget-object v1, v0, Lpiq;->V:Landroid/content/BroadcastReceiver;

    .line 401
    .line 402
    iget-object v0, v0, Lpiq;->k:Landroid/content/Context;

    .line 403
    .line 404
    invoke-virtual {v0, v1}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V

    .line 405
    .line 406
    .line 407
    return-void

    .line 408
    :pswitch_7
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 409
    .line 410
    move-object v1, v0

    .line 411
    check-cast v1, Lpiq;

    .line 412
    .line 413
    iput-object v11, v1, Lpiq;->A:Lqpd;

    .line 414
    .line 415
    iput-boolean v14, v1, Lpiq;->z:Z

    .line 416
    .line 417
    const-string v1, "InputMethodEntryManager.onUserUnlocked"

    .line 418
    .line 419
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    :try_start_0
    move-object v1, v0

    .line 423
    check-cast v1, Lpiq;

    .line 424
    .line 425
    iget-object v1, v1, Lpiq;->n:Lpid;

    .line 426
    .line 427
    invoke-virtual {v1}, Lpid;->f()V

    .line 428
    .line 429
    .line 430
    move-object v1, v0

    .line 431
    check-cast v1, Lpiq;

    .line 432
    .line 433
    iget-object v1, v1, Lpiq;->C:Lpiw;

    .line 434
    .line 435
    if-eqz v1, :cond_a

    .line 436
    .line 437
    move-object v1, v0

    .line 438
    check-cast v1, Lpiq;

    .line 439
    .line 440
    iget-object v1, v1, Lpiq;->C:Lpiw;

    .line 441
    .line 442
    new-instance v2, Landroid/util/SparseIntArray;

    .line 443
    .line 444
    invoke-direct {v2}, Landroid/util/SparseIntArray;-><init>()V

    .line 445
    .line 446
    .line 447
    iget-object v3, v1, Lpiw;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 448
    .line 449
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d:[I

    .line 450
    .line 451
    iget-object v5, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e:[I

    .line 452
    .line 453
    iget-object v6, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f:[I

    .line 454
    .line 455
    iget-object v7, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->g:[I

    .line 456
    .line 457
    iget-object v11, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->h:[I

    .line 458
    .line 459
    new-array v15, v8, [[I

    .line 460
    .line 461
    aput-object v4, v15, v13

    .line 462
    .line 463
    aput-object v5, v15, v14

    .line 464
    .line 465
    aput-object v6, v15, v12

    .line 466
    .line 467
    aput-object v7, v15, v9

    .line 468
    .line 469
    aput-object v11, v15, v10

    .line 470
    .line 471
    invoke-static {v2, v15}, Lpiw;->a(Landroid/util/SparseIntArray;[[I)V

    .line 472
    .line 473
    .line 474
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a:Ljava/util/Map;

    .line 475
    .line 476
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 477
    .line 478
    .line 479
    move-result-object v3

    .line 480
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 481
    .line 482
    .line 483
    move-result-object v3

    .line 484
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 485
    .line 486
    .line 487
    move-result v4

    .line 488
    if-eqz v4, :cond_7

    .line 489
    .line 490
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    move-result-object v4

    .line 494
    check-cast v4, Ljava/util/Map$Entry;

    .line 495
    .line 496
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 501
    .line 502
    iget-object v5, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->h:[I

    .line 503
    .line 504
    iget-object v6, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->i:[I

    .line 505
    .line 506
    iget-object v7, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->j:[I

    .line 507
    .line 508
    iget-object v11, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->k:[I

    .line 509
    .line 510
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->l:[I

    .line 511
    .line 512
    new-array v15, v8, [[I

    .line 513
    .line 514
    aput-object v5, v15, v13

    .line 515
    .line 516
    aput-object v6, v15, v14

    .line 517
    .line 518
    aput-object v7, v15, v12

    .line 519
    .line 520
    aput-object v11, v15, v9

    .line 521
    .line 522
    aput-object v4, v15, v10

    .line 523
    .line 524
    invoke-static {v2, v15}, Lpiw;->a(Landroid/util/SparseIntArray;[[I)V

    .line 525
    .line 526
    .line 527
    goto :goto_3

    .line 528
    :cond_7
    move v3, v13

    .line 529
    move v4, v3

    .line 530
    :goto_4
    invoke-virtual {v2}, Landroid/util/SparseIntArray;->size()I

    .line 531
    .line 532
    .line 533
    move-result v5

    .line 534
    if-ge v3, v5, :cond_9

    .line 535
    .line 536
    invoke-virtual {v2, v3}, Landroid/util/SparseIntArray;->keyAt(I)I

    .line 537
    .line 538
    .line 539
    move-result v5

    .line 540
    iget-object v6, v1, Lpiw;->b:Luci;

    .line 541
    .line 542
    invoke-virtual {v6, v5}, Luci;->a(I)Ltuj;

    .line 543
    .line 544
    .line 545
    move-result-object v5

    .line 546
    invoke-interface {v5}, Ltuj;->d()Z

    .line 547
    .line 548
    .line 549
    move-result v5

    .line 550
    if-nez v5, :cond_8

    .line 551
    .line 552
    if-nez v4, :cond_8

    .line 553
    .line 554
    move v4, v13

    .line 555
    goto :goto_5

    .line 556
    :cond_8
    move v4, v14

    .line 557
    :goto_5
    add-int/lit8 v3, v3, 0x1

    .line 558
    .line 559
    goto :goto_4

    .line 560
    :cond_9
    if-eqz v4, :cond_a

    .line 561
    .line 562
    move-object v1, v0

    .line 563
    check-cast v1, Lpiq;

    .line 564
    .line 565
    iget-object v1, v1, Lpiq;->v:Lphv;

    .line 566
    .line 567
    if-eqz v1, :cond_a

    .line 568
    .line 569
    move-object v1, v0

    .line 570
    check-cast v1, Lpiq;

    .line 571
    .line 572
    iget-object v1, v1, Lpiq;->v:Lphv;

    .line 573
    .line 574
    invoke-virtual {v1}, Lphv;->b()V

    .line 575
    .line 576
    .line 577
    :cond_a
    move-object v1, v0

    .line 578
    check-cast v1, Lpiq;

    .line 579
    .line 580
    iget-object v1, v1, Lpiq;->R:Lphc;

    .line 581
    .line 582
    invoke-virtual {v1}, Lphc;->f()V

    .line 583
    .line 584
    .line 585
    check-cast v0, Lpiq;

    .line 586
    .line 587
    invoke-virtual {v0}, Lpiq;->V()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 588
    .line 589
    .line 590
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 591
    .line 592
    .line 593
    sget-object v0, Lpiq;->b:Lqpc;

    .line 594
    .line 595
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 596
    .line 597
    .line 598
    return-void

    .line 599
    :catchall_0
    move-exception v0

    .line 600
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 601
    .line 602
    .line 603
    throw v0

    .line 604
    :pswitch_8
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 605
    .line 606
    check-cast v0, Lpgj;

    .line 607
    .line 608
    iget-object v1, v0, Lpgj;->e:Lpgg;

    .line 609
    .line 610
    iget-boolean v2, v1, Lpgg;->b:Z

    .line 611
    .line 612
    if-eqz v2, :cond_13

    .line 613
    .line 614
    iput-boolean v13, v1, Lpgg;->b:Z

    .line 615
    .line 616
    iput-boolean v14, v0, Lpgj;->u:Z

    .line 617
    .line 618
    invoke-virtual {v0}, Lpgj;->x()V

    .line 619
    .line 620
    .line 621
    sget-object v1, Lpgb;->f:Lpgb;

    .line 622
    .line 623
    new-instance v2, Lwza;

    .line 624
    .line 625
    invoke-direct {v2, v10}, Lwza;-><init>(I)V

    .line 626
    .line 627
    .line 628
    sget-object v3, Lpfy;->c:Lpfy;

    .line 629
    .line 630
    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 631
    .line 632
    .line 633
    invoke-static {v1, v2}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 634
    .line 635
    .line 636
    move-result-object v1

    .line 637
    invoke-virtual {v0, v1}, Lpgj;->k(Lpgc;)V

    .line 638
    .line 639
    .line 640
    return-void

    .line 641
    :pswitch_9
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 642
    .line 643
    check-cast v0, Lpgj;

    .line 644
    .line 645
    iget-object v1, v0, Lpgj;->e:Lpgg;

    .line 646
    .line 647
    iget-boolean v2, v1, Lpgg;->b:Z

    .line 648
    .line 649
    if-nez v2, :cond_13

    .line 650
    .line 651
    iput-boolean v14, v1, Lpgg;->b:Z

    .line 652
    .line 653
    invoke-virtual {v0}, Lpgj;->x()V

    .line 654
    .line 655
    .line 656
    sget-object v1, Lpgb;->f:Lpgb;

    .line 657
    .line 658
    new-instance v2, Lwza;

    .line 659
    .line 660
    invoke-direct {v2, v10}, Lwza;-><init>(I)V

    .line 661
    .line 662
    .line 663
    sget-object v3, Lpfy;->b:Lpfy;

    .line 664
    .line 665
    invoke-virtual {v2, v4, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 666
    .line 667
    .line 668
    invoke-static {v1, v2}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 669
    .line 670
    .line 671
    move-result-object v1

    .line 672
    invoke-virtual {v0, v1}, Lpgj;->k(Lpgc;)V

    .line 673
    .line 674
    .line 675
    return-void

    .line 676
    :pswitch_a
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 677
    .line 678
    check-cast v0, Lpfw;

    .line 679
    .line 680
    iget-wide v1, v0, Lpfw;->l:J

    .line 681
    .line 682
    const-wide/16 v3, 0x0

    .line 683
    .line 684
    cmp-long v3, v1, v3

    .line 685
    .line 686
    if-lez v3, :cond_13

    .line 687
    .line 688
    const-wide/16 v3, -0x1

    .line 689
    .line 690
    add-long/2addr v1, v3

    .line 691
    iput-wide v1, v0, Lpfw;->l:J

    .line 692
    .line 693
    return-void

    .line 694
    :pswitch_b
    sget-object v1, Lpfw;->e:Lomh;

    .line 695
    .line 696
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 697
    .line 698
    .line 699
    move-result-object v1

    .line 700
    check-cast v1, Ljava/lang/Long;

    .line 701
    .line 702
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 703
    .line 704
    .line 705
    move-result-wide v1

    .line 706
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 707
    .line 708
    check-cast v0, Lpfw;

    .line 709
    .line 710
    iput-wide v1, v0, Lpfw;->l:J

    .line 711
    .line 712
    return-void

    .line 713
    :pswitch_c
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 714
    .line 715
    check-cast v0, Lpdb;

    .line 716
    .line 717
    iget-boolean v1, v0, Lpdb;->u:Z

    .line 718
    .line 719
    if-eqz v1, :cond_13

    .line 720
    .line 721
    iget-object v1, v0, Lpdb;->w:Landroid/view/View;

    .line 722
    .line 723
    if-eqz v1, :cond_13

    .line 724
    .line 725
    invoke-virtual {v0}, Lpdb;->a()V

    .line 726
    .line 727
    .line 728
    return-void

    .line 729
    :pswitch_d
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 730
    .line 731
    check-cast v0, Lpdb;

    .line 732
    .line 733
    iget-boolean v1, v0, Lpdb;->u:Z

    .line 734
    .line 735
    if-eqz v1, :cond_13

    .line 736
    .line 737
    iput-boolean v14, v0, Lpdb;->q:Z

    .line 738
    .line 739
    iget-object v1, v0, Lpdb;->g:Lozm;

    .line 740
    .line 741
    if-eqz v1, :cond_13

    .line 742
    .line 743
    iget-object v2, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 744
    .line 745
    if-eqz v2, :cond_13

    .line 746
    .line 747
    invoke-virtual {v0, v1, v13}, Lpdb;->r(Lozm;Z)Z

    .line 748
    .line 749
    .line 750
    return-void

    .line 751
    :pswitch_e
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 752
    .line 753
    invoke-interface {v0}, Lozz;->j()V

    .line 754
    .line 755
    .line 756
    return-void

    .line 757
    :pswitch_f
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast v0, Lozi;

    .line 760
    .line 761
    iput-boolean v13, v0, Lozi;->h:Z

    .line 762
    .line 763
    iput-object v11, v0, Lozi;->k:Lozh;

    .line 764
    .line 765
    iget-object v0, v0, Lozi;->p:Ladxy;

    .line 766
    .line 767
    iget-object v0, v0, Ladxy;->a:Ljava/lang/Object;

    .line 768
    .line 769
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 770
    .line 771
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->x:Lgcm;

    .line 772
    .line 773
    invoke-virtual {v1}, Lgcm;->i()V

    .line 774
    .line 775
    .line 776
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->P(Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;)V

    .line 777
    .line 778
    .line 779
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->G:Lpac;

    .line 780
    .line 781
    invoke-virtual {v1}, Lgcm;->s()Z

    .line 782
    .line 783
    .line 784
    move-result v1

    .line 785
    invoke-interface {v0, v1}, Lpac;->x(Z)V

    .line 786
    .line 787
    .line 788
    return-void

    .line 789
    :pswitch_10
    const-string v1, "FlagPersistModuleProvider$Module.initializeSync"

    .line 790
    .line 791
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 792
    .line 793
    .line 794
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 795
    .line 796
    :try_start_1
    move-object v1, v0

    .line 797
    check-cast v1, Lone;

    .line 798
    .line 799
    iget-object v1, v1, Lone;->b:Landroid/content/Context;

    .line 800
    .line 801
    const-string v2, "context"

    .line 802
    .line 803
    if-nez v1, :cond_b

    .line 804
    .line 805
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 806
    .line 807
    .line 808
    :cond_b
    invoke-static {}, Lpjh;->bc()Lnfp;

    .line 809
    .line 810
    .line 811
    move-result-object v2

    .line 812
    const/4 v3, -0x1

    .line 813
    if-eqz v2, :cond_c

    .line 814
    .line 815
    iget-boolean v2, v2, Lnfp;->d:Z

    .line 816
    .line 817
    if-eqz v2, :cond_c

    .line 818
    .line 819
    move v1, v12

    .line 820
    goto :goto_6

    .line 821
    :cond_c
    sget-object v2, Lqam;->a:Lxhg;

    .line 822
    .line 823
    invoke-static {v1}, Lpjh;->r(Landroid/content/Context;)Z

    .line 824
    .line 825
    .line 826
    move-result v1

    .line 827
    if-eqz v1, :cond_d

    .line 828
    .line 829
    move v1, v14

    .line 830
    goto :goto_6

    .line 831
    :cond_d
    move v1, v3

    .line 832
    :goto_6
    if-eq v1, v3, :cond_f

    .line 833
    .line 834
    move-object v2, v0

    .line 835
    check-cast v2, Lone;

    .line 836
    .line 837
    iget-object v2, v2, Lone;->c:Lqhw;

    .line 838
    .line 839
    sget-object v3, Lomt;->a:Lomt;

    .line 840
    .line 841
    invoke-interface {v2, v3}, Lqhw;->e(Lqif;)Lqib;

    .line 842
    .line 843
    .line 844
    move-result-object v3

    .line 845
    sget-object v4, Lonp;->c:Lonp;

    .line 846
    .line 847
    move-object v5, v0

    .line 848
    check-cast v5, Lone;

    .line 849
    .line 850
    invoke-virtual {v5, v4}, Lone;->b(Lonp;)V

    .line 851
    .line 852
    .line 853
    if-ne v1, v12, :cond_e

    .line 854
    .line 855
    sget-object v4, Lonp;->f:Lonp;

    .line 856
    .line 857
    check-cast v0, Lone;

    .line 858
    .line 859
    invoke-virtual {v0, v4}, Lone;->c(Lonp;)V

    .line 860
    .line 861
    .line 862
    goto :goto_7

    .line 863
    :cond_e
    sget-object v4, Lonp;->f:Lonp;

    .line 864
    .line 865
    check-cast v0, Lone;

    .line 866
    .line 867
    invoke-virtual {v0, v4}, Lone;->b(Lonp;)V

    .line 868
    .line 869
    .line 870
    :goto_7
    sget-object v0, Lomr;->c:Lomr;

    .line 871
    .line 872
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 873
    .line 874
    .line 875
    move-result-object v1

    .line 876
    new-array v4, v14, [Ljava/lang/Object;

    .line 877
    .line 878
    aput-object v1, v4, v13

    .line 879
    .line 880
    invoke-interface {v2, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 881
    .line 882
    .line 883
    goto :goto_8

    .line 884
    :cond_f
    move-object v1, v0

    .line 885
    check-cast v1, Lone;

    .line 886
    .line 887
    iget-object v1, v1, Lone;->c:Lqhw;

    .line 888
    .line 889
    sget-object v2, Lomt;->b:Lomt;

    .line 890
    .line 891
    invoke-interface {v1, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 892
    .line 893
    .line 894
    move-result-object v3

    .line 895
    sget-object v1, Lonp;->f:Lonp;

    .line 896
    .line 897
    move-object v2, v0

    .line 898
    check-cast v2, Lone;

    .line 899
    .line 900
    invoke-virtual {v2, v1}, Lone;->c(Lonp;)V

    .line 901
    .line 902
    .line 903
    sget-object v1, Lonp;->c:Lonp;

    .line 904
    .line 905
    check-cast v0, Lone;

    .line 906
    .line 907
    invoke-virtual {v0, v1}, Lone;->c(Lonp;)V

    .line 908
    .line 909
    .line 910
    :goto_8
    invoke-interface {v3}, Lqib;->b()V

    .line 911
    .line 912
    .line 913
    sget-object v0, Lskh;->b:Lqpc;

    .line 914
    .line 915
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 916
    .line 917
    .line 918
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 919
    .line 920
    .line 921
    return-void

    .line 922
    :catchall_1
    move-exception v0

    .line 923
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 924
    .line 925
    .line 926
    throw v0

    .line 927
    :pswitch_11
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 928
    .line 929
    sget-object v1, Lomq;->a:Lomq;

    .line 930
    .line 931
    new-instance v1, Lwwb;

    .line 932
    .line 933
    invoke-direct {v1, v14}, Lwwb;-><init>(I)V

    .line 934
    .line 935
    .line 936
    invoke-static {v0, v1}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 937
    .line 938
    .line 939
    return-void

    .line 940
    :pswitch_12
    sget-object v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 941
    .line 942
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 943
    .line 944
    .line 945
    move-result-object v1

    .line 946
    check-cast v1, Lxhd;

    .line 947
    .line 948
    const/16 v2, 0xba

    .line 949
    .line 950
    invoke-interface {v1, v7, v6, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 951
    .line 952
    .line 953
    move-result-object v1

    .line 954
    check-cast v1, Lxhd;

    .line 955
    .line 956
    const-string v2, "Successfully enqueued emoji kitchen data cleanup work."

    .line 957
    .line 958
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 959
    .line 960
    .line 961
    sget-object v1, Lntv;->b:Lntv;

    .line 962
    .line 963
    new-array v2, v14, [Ljava/lang/Object;

    .line 964
    .line 965
    sget-object v3, Lntq;->a:Lntq;

    .line 966
    .line 967
    aput-object v3, v2, v13

    .line 968
    .line 969
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 970
    .line 971
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 972
    .line 973
    .line 974
    return-void

    .line 975
    :pswitch_13
    sget-object v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataCleanupWorker;->d:Lxhg;

    .line 976
    .line 977
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 978
    .line 979
    .line 980
    move-result-object v1

    .line 981
    check-cast v1, Lxhd;

    .line 982
    .line 983
    const/16 v2, 0xc0

    .line 984
    .line 985
    invoke-interface {v1, v7, v6, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 986
    .line 987
    .line 988
    move-result-object v1

    .line 989
    check-cast v1, Lxhd;

    .line 990
    .line 991
    const-string v2, "Failed to enqueue emoji kitchen data cleanup work."

    .line 992
    .line 993
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 994
    .line 995
    .line 996
    sget-object v1, Lntv;->b:Lntv;

    .line 997
    .line 998
    new-array v2, v14, [Ljava/lang/Object;

    .line 999
    .line 1000
    sget-object v3, Lntq;->b:Lntq;

    .line 1001
    .line 1002
    aput-object v3, v2, v13

    .line 1003
    .line 1004
    iget-object v0, v0, Lnuc;->a:Ljava/lang/Object;

    .line 1005
    .line 1006
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1007
    .line 1008
    .line 1009
    return-void

    .line 1010
    :cond_10
    invoke-virtual {v6}, Landroid/view/View;->getWidth()I

    .line 1011
    .line 1012
    .line 1013
    move-result v2

    .line 1014
    if-eqz v2, :cond_12

    .line 1015
    .line 1016
    invoke-virtual {v6}, Landroid/view/View;->getHeight()I

    .line 1017
    .line 1018
    .line 1019
    move-result v2

    .line 1020
    if-eqz v2, :cond_12

    .line 1021
    .line 1022
    invoke-virtual {v6}, Landroid/view/View;->getVisibility()I

    .line 1023
    .line 1024
    .line 1025
    move-result v2

    .line 1026
    if-nez v2, :cond_12

    .line 1027
    .line 1028
    iget-object v2, v3, Lprd;->j:Ljava/lang/Runnable;

    .line 1029
    .line 1030
    invoke-virtual {v6, v2}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 1031
    .line 1032
    .line 1033
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v5

    .line 1037
    iput-object v6, v3, Lprd;->h:Landroid/view/View;

    .line 1038
    .line 1039
    const-string v2, "exit_floating_keyboard_hint_shown_times"

    .line 1040
    .line 1041
    invoke-virtual {v0, v2, v13}, Lcgm;->b(Ljava/lang/String;I)I

    .line 1042
    .line 1043
    .line 1044
    move-result v0

    .line 1045
    if-ge v0, v12, :cond_13

    .line 1046
    .line 1047
    iget-object v0, v3, Lprd;->e:Landroid/view/View;

    .line 1048
    .line 1049
    if-eqz v0, :cond_11

    .line 1050
    .line 1051
    iget-object v2, v3, Lprd;->g:Lqxf;

    .line 1052
    .line 1053
    invoke-interface {v2, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 1054
    .line 1055
    .line 1056
    move-result v0

    .line 1057
    if-nez v0, :cond_13

    .line 1058
    .line 1059
    :cond_11
    iget-object v2, v3, Lprd;->g:Lqxf;

    .line 1060
    .line 1061
    invoke-static {}, Loyz;->a()Loyq;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v10

    .line 1065
    const-string v0, "exit_floating_keyboard_tooltip_hint"

    .line 1066
    .line 1067
    invoke-virtual {v10, v0}, Loyq;->s(Ljava/lang/String;)V

    .line 1068
    .line 1069
    .line 1070
    sget-object v0, Loyw;->a:Loyw;

    .line 1071
    .line 1072
    iput-object v0, v10, Loyq;->a:Loyw;

    .line 1073
    .line 1074
    iput-object v6, v10, Loyq;->d:Landroid/view/View;

    .line 1075
    .line 1076
    sget-object v0, Lprd;->b:Lj$/time/Duration;

    .line 1077
    .line 1078
    invoke-virtual {v10, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 1079
    .line 1080
    .line 1081
    const v0, 0x7f0e001d

    .line 1082
    .line 1083
    .line 1084
    invoke-virtual {v10, v0}, Loyq;->A(I)V

    .line 1085
    .line 1086
    .line 1087
    const v0, 0x7f14038f

    .line 1088
    .line 1089
    .line 1090
    invoke-virtual {v5, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v0

    .line 1094
    invoke-virtual {v10, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 1095
    .line 1096
    .line 1097
    new-instance v0, Lkrb;

    .line 1098
    .line 1099
    const/16 v4, 0x8

    .line 1100
    .line 1101
    invoke-direct {v0, v6, v4}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 1102
    .line 1103
    .line 1104
    iput-object v0, v10, Loyq;->b:Loyy;

    .line 1105
    .line 1106
    const v0, 0x7f02000a

    .line 1107
    .line 1108
    .line 1109
    invoke-virtual {v10, v0}, Loyq;->o(I)V

    .line 1110
    .line 1111
    .line 1112
    move-object v4, v2

    .line 1113
    new-instance v2, Lhpa;

    .line 1114
    .line 1115
    const/16 v7, 0xb

    .line 1116
    .line 1117
    invoke-direct/range {v2 .. v7}, Lhpa;-><init>(Lprd;Lqxf;Landroid/content/Context;Landroid/view/View;I)V

    .line 1118
    .line 1119
    .line 1120
    move-object/from16 v16, v6

    .line 1121
    .line 1122
    move-object v6, v3

    .line 1123
    move-object/from16 v3, v16

    .line 1124
    .line 1125
    iput-object v2, v10, Loyq;->k:Ljava/lang/Runnable;

    .line 1126
    .line 1127
    new-instance v2, Lprb;

    .line 1128
    .line 1129
    invoke-direct {v2, v3}, Lprb;-><init>(Landroid/view/View;)V

    .line 1130
    .line 1131
    .line 1132
    iput-object v2, v10, Loyq;->f:Loys;

    .line 1133
    .line 1134
    invoke-virtual {v10, v0}, Loyq;->k(I)V

    .line 1135
    .line 1136
    .line 1137
    new-instance v0, Lozb;

    .line 1138
    .line 1139
    invoke-direct {v0, v9}, Lozb;-><init>(I)V

    .line 1140
    .line 1141
    .line 1142
    iput-object v0, v10, Loyq;->g:Loys;

    .line 1143
    .line 1144
    new-instance v0, Lgnr;

    .line 1145
    .line 1146
    move-object v2, v4

    .line 1147
    const/16 v4, 0x12

    .line 1148
    .line 1149
    const/4 v5, 0x0

    .line 1150
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 1151
    .line 1152
    .line 1153
    iput-object v0, v10, Loyq;->j:Ljava/util/function/Consumer;

    .line 1154
    .line 1155
    new-instance v0, Ljsj;

    .line 1156
    .line 1157
    invoke-direct {v0, v3, v8}, Ljsj;-><init>(Ljava/lang/Object;I)V

    .line 1158
    .line 1159
    .line 1160
    iput-object v0, v10, Loyq;->e:Loyv;

    .line 1161
    .line 1162
    invoke-virtual {v10}, Loyq;->a()Loyz;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v0

    .line 1166
    invoke-static {v0}, Loyi;->a(Loyz;)V

    .line 1167
    .line 1168
    .line 1169
    iput-boolean v14, v6, Lprd;->f:Z

    .line 1170
    .line 1171
    goto :goto_9

    .line 1172
    :cond_12
    move-object/from16 v16, v6

    .line 1173
    .line 1174
    move-object v6, v3

    .line 1175
    move-object/from16 v3, v16

    .line 1176
    .line 1177
    iget-object v0, v6, Lprd;->j:Ljava/lang/Runnable;

    .line 1178
    .line 1179
    const-wide/16 v1, 0x12c

    .line 1180
    .line 1181
    invoke-virtual {v3, v0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 1182
    .line 1183
    .line 1184
    :cond_13
    :goto_9
    return-void

    .line 1185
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
