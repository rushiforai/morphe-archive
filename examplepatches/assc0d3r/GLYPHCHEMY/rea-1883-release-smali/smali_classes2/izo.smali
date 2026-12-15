.class public final synthetic Lizo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lizo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lizo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lizo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lizo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lizo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lizo;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lizo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Landroid/view/View;

    .line 9
    .line 10
    new-instance v2, Lnrf;

    .line 11
    .line 12
    new-instance v0, Lacjv;

    .line 13
    .line 14
    iget-object v1, p0, Lizo;->b:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-direct {v0, v1}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Landroid/content/Context;

    .line 22
    .line 23
    invoke-direct {v2, p0, p1, v0}, Lnrf;-><init>(Landroid/content/Context;Landroid/view/View;Lacjv;)V

    .line 24
    .line 25
    .line 26
    return-object v2

    .line 27
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 28
    .line 29
    iget-object p1, p0, Lizo;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 32
    .line 33
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Ljava/lang/IllegalStateException;

    .line 38
    .line 39
    if-nez p1, :cond_0

    .line 40
    .line 41
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    return-object v2

    .line 50
    :cond_0
    throw p1

    .line 51
    :pswitch_1
    check-cast p1, Ljava/lang/Boolean;

    .line 52
    .line 53
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 54
    .line 55
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;

    .line 58
    .line 59
    check-cast v0, Lmaw;

    .line 60
    .line 61
    invoke-static {p0, v0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;->$r8$lambda$97OQ_75UeTG3jVunfznmec81ylw(Lcom/google/android/gms/learning/dynamite/training/InAppTrainerImpl;Lmaw;Ljava/lang/Boolean;)Lcom/google/android/gms/common/api/Status;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    return-object v2

    .line 66
    :pswitch_2
    check-cast p1, Ljava/util/List;

    .line 67
    .line 68
    sget-object v0, Lkex;->a:Lxhg;

    .line 69
    .line 70
    iget-object v0, p0, Lizo;->a:Ljava/lang/Object;

    .line 71
    .line 72
    if-eqz p1, :cond_2

    .line 73
    .line 74
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_2

    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    check-cast v1, Lznr;

    .line 89
    .line 90
    move-object v3, v0

    .line 91
    check-cast v3, Laawz;

    .line 92
    .line 93
    invoke-virtual {v3}, Laawz;->O()V

    .line 94
    .line 95
    .line 96
    move-object v3, v0

    .line 97
    check-cast v3, Lzbk;

    .line 98
    .line 99
    iget-object v3, v3, Lzbk;->b:Laaxe;

    .line 100
    .line 101
    check-cast v3, Lzbl;

    .line 102
    .line 103
    sget-object v4, Lzbl;->a:Lzbl;

    .line 104
    .line 105
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    iget-object v4, v3, Lzbl;->j:Laaxu;

    .line 109
    .line 110
    invoke-interface {v4}, Laaxu;->c()Z

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    if-nez v5, :cond_1

    .line 115
    .line 116
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    iput-object v4, v3, Lzbl;->j:Laaxu;

    .line 121
    .line 122
    :cond_1
    iget-object v3, v3, Lzbl;->j:Laaxu;

    .line 123
    .line 124
    invoke-interface {v3, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_2
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 129
    .line 130
    new-instance p1, Llso;

    .line 131
    .line 132
    check-cast v0, Laawz;

    .line 133
    .line 134
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Lzbl;

    .line 139
    .line 140
    invoke-virtual {v0}, Laavp;->j()[B

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    const-string v1, "decoder_report"

    .line 145
    .line 146
    invoke-direct {p1, v0, v1}, Llso;-><init>([BLjava/lang/String;)V

    .line 147
    .line 148
    .line 149
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 150
    .line 151
    .line 152
    return-object v2

    .line 153
    :pswitch_3
    check-cast p1, Ljava/lang/Throwable;

    .line 154
    .line 155
    sget-object v0, Lkcy;->a:Lxhg;

    .line 156
    .line 157
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Lxhd;

    .line 162
    .line 163
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    check-cast p1, Lxhd;

    .line 168
    .line 169
    const-string v0, "com/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertQueryHandler$SuggestionSession"

    .line 170
    .line 171
    const-string v1, "start"

    .line 172
    .line 173
    const/16 v2, 0x26e

    .line 174
    .line 175
    const-string v3, "SuperInsertQueryHandler.java"

    .line 176
    .line 177
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    check-cast p1, Lxhd;

    .line 182
    .line 183
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v0, Lkcw;

    .line 186
    .line 187
    iget-object v0, v0, Lkcw;->g:Lkcy;

    .line 188
    .line 189
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 190
    .line 191
    iget-object v0, v0, Lkcy;->b:Lkct;

    .line 192
    .line 193
    invoke-interface {v0}, Lkct;->B()Landroid/content/Context;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    invoke-interface {p0, v0}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    iget-object p0, p0, Lkbh;->b:Ljava/lang/String;

    .line 202
    .line 203
    const-string v0, "Provider %s failed to load zero state suggestions"

    .line 204
    .line 205
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    sget-object v2, Lxed;->a:Lwyx;

    .line 209
    .line 210
    return-object v2

    .line 211
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 212
    .line 213
    sget-object v0, Lkcy;->a:Lxhg;

    .line 214
    .line 215
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lxhd;

    .line 220
    .line 221
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    check-cast p1, Lxhd;

    .line 226
    .line 227
    const-string v0, "com/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertQueryHandler$QuerySession"

    .line 228
    .line 229
    const-string v1, "start"

    .line 230
    .line 231
    const/16 v2, 0xf1

    .line 232
    .line 233
    const-string v3, "SuperInsertQueryHandler.java"

    .line 234
    .line 235
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    check-cast p1, Lxhd;

    .line 240
    .line 241
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v0, Lkcv;

    .line 244
    .line 245
    iget-object v1, v0, Lkcv;->h:Lkcy;

    .line 246
    .line 247
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 248
    .line 249
    iget-object v1, v1, Lkcy;->b:Lkct;

    .line 250
    .line 251
    invoke-interface {v1}, Lkct;->B()Landroid/content/Context;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    invoke-interface {p0, v1}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    iget-object p0, p0, Lkbh;->b:Ljava/lang/String;

    .line 260
    .line 261
    iget-object v0, v0, Lkcv;->b:Ljava/lang/String;

    .line 262
    .line 263
    const-string v1, "Provider %s failed to load items for query: %s"

    .line 264
    .line 265
    invoke-interface {p1, v1, p0, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    sget-object v2, Lxed;->a:Lwyx;

    .line 269
    .line 270
    return-object v2

    .line 271
    :pswitch_5
    check-cast p1, Landroid/view/View;

    .line 272
    .line 273
    iget-object v0, p0, Lizo;->a:Ljava/lang/Object;

    .line 274
    .line 275
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 276
    .line 277
    new-instance v2, Ljvq;

    .line 278
    .line 279
    check-cast p0, Ljvv;

    .line 280
    .line 281
    check-cast v0, Lhac;

    .line 282
    .line 283
    invoke-direct {v2, p1, p0, v0}, Ljvq;-><init>(Landroid/view/View;Ljvv;Lhac;)V

    .line 284
    .line 285
    .line 286
    return-object v2

    .line 287
    :pswitch_6
    check-cast p1, Landroid/view/View;

    .line 288
    .line 289
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 290
    .line 291
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 292
    .line 293
    new-instance v2, Ljqo;

    .line 294
    .line 295
    invoke-direct {v2, p1, p0, v0}, Ljqo;-><init>(Landroid/view/View;Ltqj;Lwsj;)V

    .line 296
    .line 297
    .line 298
    return-object v2

    .line 299
    :pswitch_7
    check-cast p1, Landroid/view/View;

    .line 300
    .line 301
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 302
    .line 303
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 304
    .line 305
    new-instance v2, Ljpk;

    .line 306
    .line 307
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;

    .line 308
    .line 309
    invoke-direct {v2, p0, p1, v0}, Ljpk;-><init>(Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;Landroid/view/View;Ltqj;)V

    .line 310
    .line 311
    .line 312
    return-object v2

    .line 313
    :pswitch_8
    check-cast p1, Landroid/view/View;

    .line 314
    .line 315
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 316
    .line 317
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 318
    .line 319
    new-instance v2, Ljlk;

    .line 320
    .line 321
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 322
    .line 323
    invoke-direct {v2, p1, p0, v0}, Ljlk;-><init>(Landroid/view/View;Landroid/view/View$OnClickListener;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 324
    .line 325
    .line 326
    return-object v2

    .line 327
    :pswitch_9
    check-cast p1, Lwyx;

    .line 328
    .line 329
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 330
    .line 331
    invoke-interface {v0}, Lqib;->b()V

    .line 332
    .line 333
    .line 334
    if-eqz p1, :cond_3

    .line 335
    .line 336
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    if-nez v0, :cond_3

    .line 341
    .line 342
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p0, Ljko;

    .line 345
    .line 346
    invoke-virtual {p0, p1}, Ljko;->c(Ljava/lang/Iterable;)Lwyx;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    return-object v2

    .line 351
    :cond_3
    sget-object v2, Lxed;->a:Lwyx;

    .line 352
    .line 353
    return-object v2

    .line 354
    :pswitch_a
    iget-object v0, p0, Lizo;->a:Ljava/lang/Object;

    .line 355
    .line 356
    move-object v1, v0

    .line 357
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 358
    .line 359
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->e:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast p1, Lnjw;

    .line 362
    .line 363
    monitor-enter v3

    .line 364
    :try_start_0
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 365
    .line 366
    iget-boolean v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->g:Z

    .line 367
    .line 368
    if-eqz v0, :cond_4

    .line 369
    .line 370
    sget-object v2, Ljif;->a:Ljif;

    .line 371
    .line 372
    monitor-exit v3

    .line 373
    return-object v2

    .line 374
    :cond_4
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 375
    invoke-virtual {p1}, Lnjw;->a()J

    .line 376
    .line 377
    .line 378
    move-result-wide v2

    .line 379
    const-wide/16 v4, 0x0

    .line 380
    .line 381
    cmp-long p1, v2, v4

    .line 382
    .line 383
    if-nez p1, :cond_5

    .line 384
    .line 385
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->a:Lxhg;

    .line 386
    .line 387
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object p0

    .line 391
    check-cast p0, Lxhd;

    .line 392
    .line 393
    const-string p1, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni"

    .line 394
    .line 395
    const-string v0, "handle"

    .line 396
    .line 397
    const/16 v1, 0x83

    .line 398
    .line 399
    const-string v2, "EmojiKitchenRankerJni.java"

    .line 400
    .line 401
    invoke-interface {p0, p1, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    check-cast p0, Lxhd;

    .line 406
    .line 407
    const-string p1, "Request rank on null pointer"

    .line 408
    .line 409
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    sget-object v2, Ljif;->a:Ljif;

    .line 413
    .line 414
    return-object v2

    .line 415
    :cond_5
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 416
    .line 417
    check-cast p0, Laavp;

    .line 418
    .line 419
    invoke-virtual {p0}, Laavp;->j()[B

    .line 420
    .line 421
    .line 422
    move-result-object p0

    .line 423
    invoke-static {p0, v2, v3}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->nativeHandleRequest([BJ)[B

    .line 424
    .line 425
    .line 426
    move-result-object p0

    .line 427
    iget-object p1, v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->f:Lrcp;

    .line 428
    .line 429
    sget-object v0, Ljif;->a:Ljif;

    .line 430
    .line 431
    const-class v0, Ljif;

    .line 432
    .line 433
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    invoke-virtual {p1, v0, p0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    move-object v2, p0

    .line 442
    check-cast v2, Ljif;

    .line 443
    .line 444
    if-nez v2, :cond_8

    .line 445
    .line 446
    sget-object v2, Ljif;->a:Ljif;

    .line 447
    .line 448
    return-object v2

    .line 449
    :goto_1
    :try_start_1
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 450
    throw p0

    .line 451
    :catchall_0
    move-exception p0

    .line 452
    goto :goto_1

    .line 453
    :pswitch_b
    check-cast p1, Lwze;

    .line 454
    .line 455
    sget-object v0, Lgmg;->a:Lomh;

    .line 456
    .line 457
    new-instance v0, Laavh;

    .line 458
    .line 459
    invoke-direct {v0, v2}, Laavh;-><init>([B)V

    .line 460
    .line 461
    .line 462
    iget-object v1, p0, Lizo;->b:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast v1, Lywv;

    .line 465
    .line 466
    invoke-virtual {v0, v1}, Laavh;->F(Lywv;)V

    .line 467
    .line 468
    .line 469
    sget-object v1, Lqnz;->t:Lqnz;

    .line 470
    .line 471
    iput-object v1, v0, Laavh;->c:Ljava/lang/Object;

    .line 472
    .line 473
    invoke-virtual {v0, p1}, Laavh;->E(Lwze;)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v0}, Laavh;->D()Lgmg;

    .line 477
    .line 478
    .line 479
    move-result-object p1

    .line 480
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 481
    .line 482
    check-cast p0, Landroid/content/Context;

    .line 483
    .line 484
    invoke-static {p1, p0}, Lppj;->t(Lnei;Landroid/content/Context;)Lwrk;

    .line 485
    .line 486
    .line 487
    move-result-object v2

    .line 488
    return-object v2

    .line 489
    :pswitch_c
    check-cast p1, Landroid/view/View;

    .line 490
    .line 491
    const-string v0, "view"

    .line 492
    .line 493
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    iget-object v0, p0, Lizo;->a:Ljava/lang/Object;

    .line 497
    .line 498
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 499
    .line 500
    new-instance v2, Ljdh;

    .line 501
    .line 502
    invoke-direct {v2, p1, p0, v0}, Ljdh;-><init>(Landroid/view/View;Ladci;Ljdn;)V

    .line 503
    .line 504
    .line 505
    return-object v2

    .line 506
    :pswitch_d
    check-cast p1, Lwyx;

    .line 507
    .line 508
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 509
    .line 510
    .line 511
    move-result-object p1

    .line 512
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 513
    .line 514
    new-instance v1, Lhsr;

    .line 515
    .line 516
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 517
    .line 518
    const/4 v2, 0x4

    .line 519
    invoke-direct {v1, p0, v0, v2}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 520
    .line 521
    .line 522
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 527
    .line 528
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    move-object v2, p0

    .line 533
    check-cast v2, Lwyx;

    .line 534
    .line 535
    return-object v2

    .line 536
    :pswitch_e
    check-cast p1, Lwyx;

    .line 537
    .line 538
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 539
    .line 540
    .line 541
    move-result-object p1

    .line 542
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 543
    .line 544
    new-instance v2, Lhsr;

    .line 545
    .line 546
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 547
    .line 548
    invoke-direct {v2, p0, v0, v1}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 549
    .line 550
    .line 551
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 552
    .line 553
    .line 554
    move-result-object p0

    .line 555
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 556
    .line 557
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 558
    .line 559
    .line 560
    move-result-object p0

    .line 561
    move-object v2, p0

    .line 562
    check-cast v2, Lwyx;

    .line 563
    .line 564
    return-object v2

    .line 565
    :pswitch_f
    check-cast p1, Lwyx;

    .line 566
    .line 567
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 568
    .line 569
    .line 570
    move-result-object p1

    .line 571
    iget-object v0, p0, Lizo;->b:Ljava/lang/Object;

    .line 572
    .line 573
    new-instance v1, Lhsr;

    .line 574
    .line 575
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 576
    .line 577
    const/4 v2, 0x6

    .line 578
    invoke-direct {v1, p0, v0, v2}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 579
    .line 580
    .line 581
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 582
    .line 583
    .line 584
    move-result-object p0

    .line 585
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 586
    .line 587
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    move-object v2, p0

    .line 592
    check-cast v2, Lwyx;

    .line 593
    .line 594
    return-object v2

    .line 595
    :pswitch_10
    check-cast p1, Lwze;

    .line 596
    .line 597
    sget-object v0, Lgmg;->a:Lomh;

    .line 598
    .line 599
    new-instance v0, Laavh;

    .line 600
    .line 601
    invoke-direct {v0, v2}, Laavh;-><init>([B)V

    .line 602
    .line 603
    .line 604
    iget-object v1, p0, Lizo;->b:Ljava/lang/Object;

    .line 605
    .line 606
    check-cast v1, Lywv;

    .line 607
    .line 608
    invoke-virtual {v0, v1}, Laavh;->F(Lywv;)V

    .line 609
    .line 610
    .line 611
    sget-object v1, Lqnz;->u:Lqnz;

    .line 612
    .line 613
    iput-object v1, v0, Laavh;->c:Ljava/lang/Object;

    .line 614
    .line 615
    invoke-virtual {v0, p1}, Laavh;->E(Lwze;)V

    .line 616
    .line 617
    .line 618
    invoke-virtual {v0}, Laavh;->D()Lgmg;

    .line 619
    .line 620
    .line 621
    move-result-object p1

    .line 622
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 623
    .line 624
    check-cast p0, Ljaq;

    .line 625
    .line 626
    iget-object p0, p0, Ljaq;->e:Landroid/content/Context;

    .line 627
    .line 628
    invoke-static {p1, p0}, Lppj;->t(Lnei;Landroid/content/Context;)Lwrk;

    .line 629
    .line 630
    .line 631
    move-result-object v2

    .line 632
    goto :goto_2

    .line 633
    :pswitch_11
    check-cast p1, Lxaf;

    .line 634
    .line 635
    iget-object v2, p0, Lizo;->b:Ljava/lang/Object;

    .line 636
    .line 637
    sget v0, Lizp;->b:I

    .line 638
    .line 639
    iget-object p0, p0, Lizo;->a:Ljava/lang/Object;

    .line 640
    .line 641
    invoke-virtual {p1, p0}, Lxaf;->containsAll(Ljava/util/Collection;)Z

    .line 642
    .line 643
    .line 644
    move-result p1

    .line 645
    if-eqz p1, :cond_8

    .line 646
    .line 647
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 648
    .line 649
    .line 650
    move-result-object p1

    .line 651
    new-instance v0, Livj;

    .line 652
    .line 653
    invoke-direct {v0, p0, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 654
    .line 655
    .line 656
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 657
    .line 658
    .line 659
    move-result-object p0

    .line 660
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 661
    .line 662
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    move-result-object p0

    .line 666
    move-object v2, p0

    .line 667
    check-cast v2, Lwyx;

    .line 668
    .line 669
    goto :goto_2

    .line 670
    :pswitch_12
    check-cast p1, Lwrk;

    .line 671
    .line 672
    iget-object v0, p0, Lizo;->a:Ljava/lang/Object;

    .line 673
    .line 674
    sget v1, Lizp;->b:I

    .line 675
    .line 676
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 677
    .line 678
    .line 679
    move-result v1

    .line 680
    if-nez v1, :cond_6

    .line 681
    .line 682
    check-cast v0, Lwyx;

    .line 683
    .line 684
    invoke-static {v0}, Lizp;->n(Lwyx;)Lwyx;

    .line 685
    .line 686
    .line 687
    move-result-object v2

    .line 688
    goto :goto_2

    .line 689
    :cond_6
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 690
    .line 691
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object p1

    .line 695
    check-cast p1, Lwze;

    .line 696
    .line 697
    check-cast p0, Ljava/lang/String;

    .line 698
    .line 699
    check-cast v0, Lwyx;

    .line 700
    .line 701
    invoke-static {v0, p0, p1}, Lizp;->o(Lwyx;Ljava/lang/String;Lwze;)Lwyx;

    .line 702
    .line 703
    .line 704
    move-result-object v2

    .line 705
    goto :goto_2

    .line 706
    :pswitch_13
    check-cast p1, Lwrk;

    .line 707
    .line 708
    iget-object v2, p0, Lizo;->a:Ljava/lang/Object;

    .line 709
    .line 710
    sget v0, Lizp;->b:I

    .line 711
    .line 712
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 713
    .line 714
    .line 715
    move-result v0

    .line 716
    if-nez v0, :cond_7

    .line 717
    .line 718
    check-cast v2, Lwyx;

    .line 719
    .line 720
    invoke-static {v2}, Lizp;->n(Lwyx;)Lwyx;

    .line 721
    .line 722
    .line 723
    move-result-object v2

    .line 724
    goto :goto_2

    .line 725
    :cond_7
    iget-object p0, p0, Lizo;->b:Ljava/lang/Object;

    .line 726
    .line 727
    if-eqz p0, :cond_8

    .line 728
    .line 729
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 730
    .line 731
    .line 732
    move-result-object p1

    .line 733
    check-cast p1, Lwze;

    .line 734
    .line 735
    check-cast p0, Ljava/lang/String;

    .line 736
    .line 737
    check-cast v2, Lwyx;

    .line 738
    .line 739
    invoke-static {v2, p0, p1}, Lizp;->o(Lwyx;Ljava/lang/String;Lwze;)Lwyx;

    .line 740
    .line 741
    .line 742
    move-result-object v2

    .line 743
    :cond_8
    :goto_2
    return-object v2

    .line 744
    nop

    .line 745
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
