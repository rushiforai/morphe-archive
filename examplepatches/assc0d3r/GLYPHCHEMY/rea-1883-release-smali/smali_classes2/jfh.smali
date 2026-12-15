.class public final synthetic Ljfh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljfh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljfh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Ljfh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/16 v2, 0x11

    .line 5
    .line 6
    const/16 v3, 0xb

    .line 7
    .line 8
    const/4 v4, 0x4

    .line 9
    const/16 v5, 0xf

    .line 10
    .line 11
    const/16 v6, 0xd

    .line 12
    .line 13
    const/4 v7, 0x0

    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    check-cast p1, Landroid/view/View;

    .line 18
    .line 19
    new-instance v0, Ljwg;

    .line 20
    .line 21
    new-instance v1, Ljtz;

    .line 22
    .line 23
    invoke-direct {v1, v3}, Ljtz;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Ljwh;

    .line 29
    .line 30
    iget-object v2, p0, Ljwh;->c:Lnyp;

    .line 31
    .line 32
    iget-object p0, p0, Ljwh;->a:Ljava/util/function/BiConsumer;

    .line 33
    .line 34
    invoke-direct {v0, p1, v1, p0, v2}, Ljwg;-><init>(Landroid/view/View;Lwqz;Ljava/util/function/BiConsumer;Lnyp;)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_0

    .line 38
    .line 39
    :pswitch_0
    check-cast p1, Lwyx;

    .line 40
    .line 41
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    new-instance v0, Livj;

    .line 46
    .line 47
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 48
    .line 49
    invoke-direct {v0, p0, v2}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 57
    .line 58
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Ljava/util/List;

    .line 63
    .line 64
    return-object p0

    .line 65
    :pswitch_1
    check-cast p1, Landroid/view/View;

    .line 66
    .line 67
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 68
    .line 69
    new-instance v0, Ljvt;

    .line 70
    .line 71
    check-cast p0, Landroid/content/Context;

    .line 72
    .line 73
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    const v1, 0x7f0404b9

    .line 78
    .line 79
    .line 80
    invoke-static {p0, v7, v1}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    invoke-direct {v0, p1, p0}, Ljvt;-><init>(Landroid/view/View;I)V

    .line 85
    .line 86
    .line 87
    goto/16 :goto_0

    .line 88
    .line 89
    :pswitch_2
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Ljvn;

    .line 92
    .line 93
    iget-object p0, p0, Ljvn;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 94
    .line 95
    check-cast p1, Lzzx;

    .line 96
    .line 97
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    goto/16 :goto_4

    .line 101
    .line 102
    :pswitch_3
    check-cast p1, Lwyx;

    .line 103
    .line 104
    sget-object v0, Lhbm;->a:Lhbm;

    .line 105
    .line 106
    new-instance v0, Lhbl;

    .line 107
    .line 108
    invoke-direct {v0}, Lhbl;-><init>()V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v0, v7}, Lhbl;->g(Z)V

    .line 112
    .line 113
    .line 114
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast p0, Ljtx;

    .line 117
    .line 118
    iget-object p0, p0, Ljtx;->h:Ldis;

    .line 119
    .line 120
    invoke-virtual {v0, p1, p0}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0

    .line 128
    :pswitch_4
    check-cast p1, Landroid/view/View;

    .line 129
    .line 130
    sget v0, Lner;->y:I

    .line 131
    .line 132
    new-instance v0, Lneq;

    .line 133
    .line 134
    invoke-direct {v0}, Lneq;-><init>()V

    .line 135
    .line 136
    .line 137
    iput-object p1, v0, Lneq;->a:Landroid/view/View;

    .line 138
    .line 139
    new-instance p1, Ljnc;

    .line 140
    .line 141
    invoke-direct {p1, v5}, Ljnc;-><init>(I)V

    .line 142
    .line 143
    .line 144
    iput-object p1, v0, Lneq;->c:Lwqz;

    .line 145
    .line 146
    new-instance p1, Ljsg;

    .line 147
    .line 148
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 149
    .line 150
    invoke-direct {p1, p0, v4}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    iput-object p1, v0, Lneq;->b:Lwsj;

    .line 154
    .line 155
    new-instance p1, Ljqg;

    .line 156
    .line 157
    const/16 v1, 0x10

    .line 158
    .line 159
    invoke-direct {p1, p0, v1}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    iput-object p1, v0, Lneq;->d:Ljava/util/function/BiConsumer;

    .line 163
    .line 164
    new-instance p1, Ljsh;

    .line 165
    .line 166
    const/4 v1, 0x3

    .line 167
    invoke-direct {p1, p0, v1}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    iput-object p1, v0, Lneq;->e:Ljava/util/function/BiFunction;

    .line 171
    .line 172
    check-cast p0, Ljto;

    .line 173
    .line 174
    iget-object p0, p0, Ljto;->x:Lnyp;

    .line 175
    .line 176
    iput-object p0, v0, Lneq;->g:Lnyp;

    .line 177
    .line 178
    new-instance p0, Ljnc;

    .line 179
    .line 180
    invoke-direct {p0, v2}, Ljnc;-><init>(I)V

    .line 181
    .line 182
    .line 183
    iput-object p0, v0, Lneq;->f:Lwqz;

    .line 184
    .line 185
    invoke-virtual {v0}, Lneq;->a()Lner;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    return-object p0

    .line 190
    :pswitch_5
    check-cast p1, Landroid/view/View;

    .line 191
    .line 192
    new-instance v0, Ljvh;

    .line 193
    .line 194
    new-instance v1, Ljoe;

    .line 195
    .line 196
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 197
    .line 198
    invoke-direct {v1, p0, v3}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 199
    .line 200
    .line 201
    invoke-direct {v0, p1, v1}, Ljvh;-><init>(Landroid/view/View;Landroid/view/View$OnClickListener;)V

    .line 202
    .line 203
    .line 204
    goto/16 :goto_0

    .line 205
    .line 206
    :pswitch_6
    check-cast p1, Landroid/view/View;

    .line 207
    .line 208
    sget v0, Lner;->y:I

    .line 209
    .line 210
    new-instance v0, Lneq;

    .line 211
    .line 212
    invoke-direct {v0}, Lneq;-><init>()V

    .line 213
    .line 214
    .line 215
    iput-object p1, v0, Lneq;->a:Landroid/view/View;

    .line 216
    .line 217
    new-instance p1, Ljnc;

    .line 218
    .line 219
    invoke-direct {p1, v6}, Ljnc;-><init>(I)V

    .line 220
    .line 221
    .line 222
    iput-object p1, v0, Lneq;->c:Lwqz;

    .line 223
    .line 224
    new-instance p1, Ljqg;

    .line 225
    .line 226
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 227
    .line 228
    invoke-direct {p1, p0, v5}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 229
    .line 230
    .line 231
    iput-object p1, v0, Lneq;->d:Ljava/util/function/BiConsumer;

    .line 232
    .line 233
    new-instance p1, Ljsh;

    .line 234
    .line 235
    const/4 v1, 0x2

    .line 236
    invoke-direct {p1, p0, v1}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 237
    .line 238
    .line 239
    iput-object p1, v0, Lneq;->e:Ljava/util/function/BiFunction;

    .line 240
    .line 241
    check-cast p0, Ljto;

    .line 242
    .line 243
    iget-object p0, p0, Ljto;->x:Lnyp;

    .line 244
    .line 245
    iput-object p0, v0, Lneq;->g:Lnyp;

    .line 246
    .line 247
    new-instance p0, Ljnc;

    .line 248
    .line 249
    const/16 p1, 0xe

    .line 250
    .line 251
    invoke-direct {p0, p1}, Ljnc;-><init>(I)V

    .line 252
    .line 253
    .line 254
    iput-object p0, v0, Lneq;->f:Lwqz;

    .line 255
    .line 256
    invoke-virtual {v0}, Lneq;->a()Lner;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    return-object p0

    .line 261
    :pswitch_7
    check-cast p1, Lwyx;

    .line 262
    .line 263
    sget-object v0, Lhbm;->a:Lhbm;

    .line 264
    .line 265
    new-instance v0, Lhbl;

    .line 266
    .line 267
    invoke-direct {v0}, Lhbl;-><init>()V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v0, v7}, Lhbl;->g(Z)V

    .line 271
    .line 272
    .line 273
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast p0, Ljta;

    .line 276
    .line 277
    iget-object p0, p0, Ljta;->d:Ldis;

    .line 278
    .line 279
    invoke-virtual {v0, p1, p0}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    return-object p0

    .line 287
    :pswitch_8
    check-cast p1, Lwyx;

    .line 288
    .line 289
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 290
    .line 291
    .line 292
    move-result v0

    .line 293
    if-nez v0, :cond_0

    .line 294
    .line 295
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast p0, Ljrs;

    .line 298
    .line 299
    iget-object p0, p0, Ljrs;->c:Ldis;

    .line 300
    .line 301
    invoke-virtual {p0, p1}, Ldis;->k(Ljava/util/List;)Lwyx;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    return-object p0

    .line 306
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 307
    .line 308
    const-string p1, "No favorites exist"

    .line 309
    .line 310
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    throw p0

    .line 314
    :pswitch_9
    check-cast p1, Landroid/view/View;

    .line 315
    .line 316
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 317
    .line 318
    new-instance v0, Ljmx;

    .line 319
    .line 320
    check-cast p0, Lacjv;

    .line 321
    .line 322
    invoke-direct {v0, p1, p0}, Ljmx;-><init>(Landroid/view/View;Lacjv;)V

    .line 323
    .line 324
    .line 325
    :goto_0
    move-object p0, v0

    .line 326
    return-object p0

    .line 327
    :pswitch_a
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 328
    .line 329
    move-object v0, p0

    .line 330
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 331
    .line 332
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->e:Ljava/lang/Object;

    .line 333
    .line 334
    check-cast p1, Lnjw;

    .line 335
    .line 336
    monitor-enter v2

    .line 337
    :try_start_0
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 338
    .line 339
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->g:Z

    .line 340
    .line 341
    if-eqz p0, :cond_1

    .line 342
    .line 343
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 344
    .line 345
    monitor-exit v2

    .line 346
    return-object p0

    .line 347
    :cond_1
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 348
    invoke-virtual {p1}, Lnjw;->a()J

    .line 349
    .line 350
    .line 351
    move-result-wide p0

    .line 352
    const-wide/16 v2, 0x0

    .line 353
    .line 354
    cmp-long p0, p0, v2

    .line 355
    .line 356
    if-nez p0, :cond_2

    .line 357
    .line 358
    move v1, v7

    .line 359
    :cond_2
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    return-object p0

    .line 364
    :goto_1
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 365
    throw p0

    .line 366
    :catchall_0
    move-exception v0

    .line 367
    move-object p0, v0

    .line 368
    goto :goto_1

    .line 369
    :pswitch_b
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 370
    .line 371
    move-object v0, p0

    .line 372
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 373
    .line 374
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->e:Ljava/lang/Object;

    .line 375
    .line 376
    move-object v8, p1

    .line 377
    check-cast v8, Ljava/lang/Throwable;

    .line 378
    .line 379
    monitor-enter v1

    .line 380
    :try_start_2
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;

    .line 381
    .line 382
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->g:Z

    .line 383
    .line 384
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 385
    if-nez p0, :cond_3

    .line 386
    .line 387
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v2

    .line 393
    const-string v3, "Failed to get native pointer or handle request"

    .line 394
    .line 395
    const-string v4, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni"

    .line 396
    .line 397
    const-string v5, "handle"

    .line 398
    .line 399
    const/16 v6, 0x94

    .line 400
    .line 401
    const-string v7, "EmojiKitchenRankerJni.java"

    .line 402
    .line 403
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 404
    .line 405
    .line 406
    :cond_3
    sget-object p0, Ljif;->a:Ljif;

    .line 407
    .line 408
    return-object p0

    .line 409
    :goto_2
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 410
    throw p0

    .line 411
    :catchall_1
    move-exception v0

    .line 412
    move-object p0, v0

    .line 413
    goto :goto_2

    .line 414
    :pswitch_c
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 415
    .line 416
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    return-object p0

    .line 421
    :pswitch_d
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 422
    .line 423
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    move-result-object p0

    .line 427
    return-object p0

    .line 428
    :pswitch_e
    check-cast p1, Lwyx;

    .line 429
    .line 430
    sget-object v0, Ljhl;->a:Lxhg;

    .line 431
    .line 432
    new-instance v0, Lwys;

    .line 433
    .line 434
    invoke-direct {v0, v4}, Lwym;-><init>(I)V

    .line 435
    .line 436
    .line 437
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 438
    .line 439
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 440
    .line 441
    .line 442
    invoke-virtual {v0, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    return-object p0

    .line 450
    :pswitch_f
    check-cast p1, Lwyx;

    .line 451
    .line 452
    sget-object v0, Ljhl;->a:Lxhg;

    .line 453
    .line 454
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 455
    .line 456
    .line 457
    move-result-object p1

    .line 458
    new-instance v0, Livj;

    .line 459
    .line 460
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 461
    .line 462
    invoke-direct {v0, p0, v6}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 463
    .line 464
    .line 465
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 466
    .line 467
    .line 468
    move-result-object p0

    .line 469
    new-instance p1, Ljhb;

    .line 470
    .line 471
    invoke-direct {p1, v6}, Ljhb;-><init>(I)V

    .line 472
    .line 473
    .line 474
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 475
    .line 476
    .line 477
    move-result-object p0

    .line 478
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 479
    .line 480
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    move-result-object p0

    .line 484
    check-cast p0, Lwyx;

    .line 485
    .line 486
    return-object p0

    .line 487
    :pswitch_10
    check-cast p1, Lwyx;

    .line 488
    .line 489
    sget-object v0, Ljhl;->a:Lxhg;

    .line 490
    .line 491
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 492
    .line 493
    .line 494
    move-result-object p1

    .line 495
    new-instance v0, Livj;

    .line 496
    .line 497
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 498
    .line 499
    const/16 v1, 0xc

    .line 500
    .line 501
    invoke-direct {v0, p0, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 502
    .line 503
    .line 504
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 505
    .line 506
    .line 507
    move-result-object p0

    .line 508
    new-instance p1, Ljhb;

    .line 509
    .line 510
    invoke-direct {p1, v6}, Ljhb;-><init>(I)V

    .line 511
    .line 512
    .line 513
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 514
    .line 515
    .line 516
    move-result-object p0

    .line 517
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 518
    .line 519
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    check-cast p0, Lwyx;

    .line 524
    .line 525
    return-object p0

    .line 526
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 527
    .line 528
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 529
    .line 530
    return-object p0

    .line 531
    :pswitch_12
    check-cast p1, Lwyx;

    .line 532
    .line 533
    sget-object v0, Lgyq;->p:Lgyq;

    .line 534
    .line 535
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 536
    .line 537
    .line 538
    move-result v2

    .line 539
    if-eqz v2, :cond_4

    .line 540
    .line 541
    sget-object v2, Lgyg;->d:Lgyg;

    .line 542
    .line 543
    goto :goto_3

    .line 544
    :cond_4
    sget-object v2, Lgyg;->e:Lgyg;

    .line 545
    .line 546
    :goto_3
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 547
    .line 548
    new-array v1, v1, [Ljava/lang/Object;

    .line 549
    .line 550
    aput-object v2, v1, v7

    .line 551
    .line 552
    check-cast p0, Ljaq;

    .line 553
    .line 554
    iget-object p0, p0, Ljaq;->f:Lqhw;

    .line 555
    .line 556
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    :goto_4
    move-object p0, p1

    .line 560
    goto :goto_6

    .line 561
    :pswitch_13
    check-cast p1, Lwze;

    .line 562
    .line 563
    iget-object p0, p0, Ljfh;->a:Ljava/lang/Object;

    .line 564
    .line 565
    invoke-static {}, Lodx;->a()I

    .line 566
    .line 567
    .line 568
    move-result v0

    .line 569
    check-cast p0, Ljfi;

    .line 570
    .line 571
    iget-object p0, p0, Ljfi;->c:Landroid/content/Context;

    .line 572
    .line 573
    invoke-static {p0, v0}, Lodx;->c(Landroid/content/Context;I)Ljava/util/List;

    .line 574
    .line 575
    .line 576
    move-result-object p0

    .line 577
    invoke-virtual {p1}, Lwze;->size()I

    .line 578
    .line 579
    .line 580
    move-result v0

    .line 581
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 582
    .line 583
    .line 584
    move-result v1

    .line 585
    if-ne v0, v1, :cond_5

    .line 586
    .line 587
    const v0, 0x7f13003e

    .line 588
    .line 589
    .line 590
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    invoke-interface {p0, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 595
    .line 596
    .line 597
    move-result p0

    .line 598
    if-eqz p0, :cond_5

    .line 599
    .line 600
    invoke-virtual {p1, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object p0

    .line 604
    check-cast p0, Lwyx;

    .line 605
    .line 606
    if-eqz p0, :cond_5

    .line 607
    .line 608
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 609
    .line 610
    .line 611
    move-result-object p0

    .line 612
    new-instance p1, Ljae;

    .line 613
    .line 614
    invoke-direct {p1, v5}, Ljae;-><init>(I)V

    .line 615
    .line 616
    .line 617
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 618
    .line 619
    .line 620
    move-result-object p0

    .line 621
    new-instance p1, Lipi;

    .line 622
    .line 623
    const/16 v0, 0x9

    .line 624
    .line 625
    invoke-direct {p1, v0}, Lipi;-><init>(I)V

    .line 626
    .line 627
    .line 628
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 629
    .line 630
    .line 631
    move-result-object p0

    .line 632
    sget-object p1, Lwwd;->b:Lj$/util/stream/Collector;

    .line 633
    .line 634
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 635
    .line 636
    .line 637
    move-result-object p0

    .line 638
    check-cast p0, Lxaf;

    .line 639
    .line 640
    goto :goto_5

    .line 641
    :cond_5
    sget-object p0, Lxej;->a:Lxej;

    .line 642
    .line 643
    :goto_5
    sget-object p1, Lgoj;->j:Lona;

    .line 644
    .line 645
    invoke-virtual {p1}, Lona;->l()Laayi;

    .line 646
    .line 647
    .line 648
    move-result-object p1

    .line 649
    check-cast p1, Labaq;

    .line 650
    .line 651
    iget-object p1, p1, Labaq;->b:Laaxu;

    .line 652
    .line 653
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 654
    .line 655
    .line 656
    move-result-object p1

    .line 657
    invoke-virtual {p1}, Lxaf;->isEmpty()Z

    .line 658
    .line 659
    .line 660
    move-result v0

    .line 661
    if-nez v0, :cond_6

    .line 662
    .line 663
    new-instance v0, Lxad;

    .line 664
    .line 665
    invoke-direct {v0}, Lxad;-><init>()V

    .line 666
    .line 667
    .line 668
    invoke-virtual {v0, p0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 669
    .line 670
    .line 671
    invoke-virtual {v0, p1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 672
    .line 673
    .line 674
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 675
    .line 676
    .line 677
    move-result-object p0

    .line 678
    :cond_6
    :goto_6
    return-object p0

    .line 679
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
