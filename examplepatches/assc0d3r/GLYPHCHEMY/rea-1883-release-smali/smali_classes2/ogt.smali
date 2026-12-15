.class public final synthetic Logt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Logt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Logt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Logt;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Logt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Logt;->b:Ljava/lang/Object;

    iput-object p2, p0, Logt;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Logt;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lqjf;

    .line 13
    .line 14
    check-cast v0, Lqjb;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lqjf;->l(Lqjb;)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lqip;

    .line 23
    .line 24
    iget-object v3, v0, Lqip;->e:Llgt;

    .line 25
    .line 26
    iget-object v0, v3, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-virtual {v4}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 36
    .line 37
    :try_start_0
    iget-object v4, v3, Llgt;->i:Ljava/util/Map;

    .line 38
    .line 39
    invoke-interface {v4, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    check-cast v4, Llgj;

    .line 44
    .line 45
    if-nez v4, :cond_0

    .line 46
    .line 47
    new-instance v0, Lhnm;

    .line 48
    .line 49
    invoke-direct {v0, v3, p0, v1, v2}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    check-cast p0, Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v3, p0, v0}, Llgt;->b(Ljava/lang/String;Lwsj;)Llgj;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    move-object v4, p0

    .line 59
    check-cast v4, Llgn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    iget-object p0, v3, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 62
    .line 63
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_0

    .line 68
    :cond_0
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    :goto_0
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 73
    .line 74
    .line 75
    check-cast v4, Llgn;

    .line 76
    .line 77
    const-wide/16 v0, 0x0

    .line 78
    .line 79
    sget-object p0, Llgt;->b:Llgo;

    .line 80
    .line 81
    invoke-virtual {v4, v0, v1, p0}, Llgj;->a(JLlgo;)V

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :catchall_0
    move-exception v0

    .line 86
    move-object p0, v0

    .line 87
    iget-object v0, v3, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 88
    .line 89
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 94
    .line 95
    .line 96
    throw p0

    .line 97
    :pswitch_1
    iget-object v0, p0, Logt;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v0, Lpxz;

    .line 100
    .line 101
    iget-object v0, v0, Lpxz;->b:Landroid/app/Dialog;

    .line 102
    .line 103
    if-eqz v0, :cond_2

    .line 104
    .line 105
    iget-object p0, p0, Logt;->b:Ljava/lang/Object;

    .line 106
    .line 107
    const/4 v1, -0x1

    .line 108
    invoke-interface {p0, v0, v1}, Landroid/content/DialogInterface$OnClickListener;->onClick(Landroid/content/DialogInterface;I)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_2
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v0, Lpqd;

    .line 115
    .line 116
    iget v0, v0, Lpqd;->a:I

    .line 117
    .line 118
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast p0, Lcqa;

    .line 121
    .line 122
    const/4 v1, 0x0

    .line 123
    invoke-virtual {p0, v0, v1}, Lcqa;->fk(IZ)V

    .line 124
    .line 125
    .line 126
    return-void

    .line 127
    :pswitch_3
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 128
    .line 129
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast p0, Lpmz;

    .line 132
    .line 133
    check-cast v0, Landroid/content/Intent;

    .line 134
    .line 135
    invoke-virtual {p0, v0}, Lpmz;->c(Landroid/content/Intent;)V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :pswitch_4
    iget-object v0, p0, Logt;->a:Ljava/lang/Object;

    .line 140
    .line 141
    iget-object p0, p0, Logt;->b:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast p0, Lpmz;

    .line 144
    .line 145
    check-cast v0, [Landroid/content/Intent;

    .line 146
    .line 147
    invoke-virtual {p0, v0}, Lpmz;->a([Landroid/content/Intent;)V

    .line 148
    .line 149
    .line 150
    return-void

    .line 151
    :pswitch_5
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 152
    .line 153
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Lpmw;

    .line 156
    .line 157
    check-cast v0, Landroid/content/Intent;

    .line 158
    .line 159
    invoke-virtual {p0, v0}, Lpmw;->W(Landroid/content/Intent;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_6
    iget-object v0, p0, Logt;->a:Ljava/lang/Object;

    .line 164
    .line 165
    iget-object p0, p0, Logt;->b:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Lpmw;

    .line 168
    .line 169
    check-cast v0, [Landroid/content/Intent;

    .line 170
    .line 171
    invoke-virtual {p0, v0}, Lpmw;->U([Landroid/content/Intent;)V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :pswitch_7
    sget-object v0, Lpfp;->a:Lxhg;

    .line 176
    .line 177
    sget-object v0, Lpfu;->a:Lxhg;

    .line 178
    .line 179
    const-string v0, "InputConnectionUtil.commitCompletion"

    .line 180
    .line 181
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 185
    .line 186
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 187
    .line 188
    :try_start_1
    move-object v1, v0

    .line 189
    check-cast v1, Landroid/view/inputmethod/CompletionInfo;

    .line 190
    .line 191
    invoke-virtual {v1}, Landroid/view/inputmethod/CompletionInfo;->getText()Ljava/lang/CharSequence;

    .line 192
    .line 193
    .line 194
    sget-object v1, Lpfu;->b:Locc;

    .line 195
    .line 196
    const-string v2, "commitCompletion(<completionInfo>)"

    .line 197
    .line 198
    invoke-virtual {v1, v2}, Locc;->a(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    check-cast v0, Landroid/view/inputmethod/CompletionInfo;

    .line 202
    .line 203
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->commitCompletion(Landroid/view/inputmethod/CompletionInfo;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 204
    .line 205
    .line 206
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 207
    .line 208
    .line 209
    return-void

    .line 210
    :catchall_1
    move-exception v0

    .line 211
    move-object p0, v0

    .line 212
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 213
    .line 214
    .line 215
    throw p0

    .line 216
    :pswitch_8
    sget-object v0, Lpfp;->a:Lxhg;

    .line 217
    .line 218
    sget-object v0, Lpfu;->a:Lxhg;

    .line 219
    .line 220
    const-string v0, "InputConnectionUtil.sendKeyEvent"

    .line 221
    .line 222
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 226
    .line 227
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 228
    .line 229
    :try_start_2
    sget-object v1, Lpfu;->b:Locc;

    .line 230
    .line 231
    const-string v2, "sendKeyEvent(<event>)"

    .line 232
    .line 233
    invoke-virtual {v1, v2}, Locc;->a(Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    check-cast v0, Landroid/view/KeyEvent;

    .line 237
    .line 238
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->sendKeyEvent(Landroid/view/KeyEvent;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 239
    .line 240
    .line 241
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :catchall_2
    move-exception v0

    .line 246
    move-object p0, v0

    .line 247
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 248
    .line 249
    .line 250
    throw p0

    .line 251
    :pswitch_9
    sget-object v0, Lpfp;->a:Lxhg;

    .line 252
    .line 253
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 254
    .line 255
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 256
    .line 257
    check-cast v0, Landroid/view/inputmethod/CorrectionInfo;

    .line 258
    .line 259
    invoke-static {p0, v0}, Lpfu;->e(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/CorrectionInfo;)V

    .line 260
    .line 261
    .line 262
    return-void

    .line 263
    :pswitch_a
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 264
    .line 265
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Lpaq;

    .line 268
    .line 269
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 270
    .line 271
    check-cast v0, Landroid/view/inputmethod/CompletionInfo;

    .line 272
    .line 273
    invoke-interface {p0, v0}, Lpac;->gs(Landroid/view/inputmethod/CompletionInfo;)V

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :pswitch_b
    iget-object v0, p0, Logt;->a:Ljava/lang/Object;

    .line 278
    .line 279
    iget-object p0, p0, Logt;->b:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p0, Lpaq;

    .line 282
    .line 283
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 284
    .line 285
    check-cast v0, Ljava/lang/String;

    .line 286
    .line 287
    invoke-interface {p0, v0}, Lpac;->L(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :pswitch_c
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 292
    .line 293
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast p0, Lpaq;

    .line 296
    .line 297
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 298
    .line 299
    check-cast v0, Lojj;

    .line 300
    .line 301
    invoke-interface {p0, v0}, Lpac;->h(Lojj;)V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :pswitch_d
    iget-object v0, p0, Logt;->a:Ljava/lang/Object;

    .line 306
    .line 307
    iget-object p0, p0, Logt;->b:Ljava/lang/Object;

    .line 308
    .line 309
    check-cast p0, Lpaq;

    .line 310
    .line 311
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 312
    .line 313
    invoke-interface {p0, v0}, Lpac;->N(Ljava/util/List;)V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :pswitch_e
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast v0, Loot;

    .line 320
    .line 321
    iget-object v0, v0, Loot;->h:Loki;

    .line 322
    .line 323
    invoke-virtual {v0}, Loki;->k()Landroid/view/View;

    .line 324
    .line 325
    .line 326
    move-result-object v1

    .line 327
    if-eqz v1, :cond_2

    .line 328
    .line 329
    const v2, 0x7f0b05ab

    .line 330
    .line 331
    .line 332
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 333
    .line 334
    .line 335
    move-result-object v1

    .line 336
    if-eqz v1, :cond_2

    .line 337
    .line 338
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 339
    .line 340
    invoke-virtual {v0}, Loki;->E()Lqxf;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    invoke-static {}, Lqyi;->v()Lqye;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    move-object v3, p0

    .line 349
    check-cast v3, Landroid/view/View;

    .line 350
    .line 351
    invoke-virtual {v2, v3}, Lqye;->F(Landroid/view/View;)V

    .line 352
    .line 353
    .line 354
    invoke-virtual {v2, v1}, Lqye;->e(Landroid/view/View;)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {v2}, Lqye;->Q()V

    .line 358
    .line 359
    .line 360
    invoke-virtual {v2}, Lqye;->P()V

    .line 361
    .line 362
    .line 363
    const/4 v1, 0x1

    .line 364
    invoke-virtual {v2, v1}, Lqye;->B(Z)V

    .line 365
    .line 366
    .line 367
    invoke-virtual {v2, v1}, Lqye;->o(Z)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {v2}, Lqye;->c()Lqyi;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    invoke-interface {v0, v1}, Lqxf;->v(Lqyi;)V

    .line 375
    .line 376
    .line 377
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 378
    .line 379
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->f()V

    .line 380
    .line 381
    .line 382
    return-void

    .line 383
    :pswitch_f
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 384
    .line 385
    check-cast v0, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;

    .line 386
    .line 387
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;->t()Landroid/widget/TextView;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 392
    .line 393
    check-cast p0, Ljava/lang/Exception;

    .line 394
    .line 395
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    const-string v1, "\n"

    .line 404
    .line 405
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->append(Ljava/lang/CharSequence;)V

    .line 410
    .line 411
    .line 412
    return-void

    .line 413
    :pswitch_10
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 414
    .line 415
    check-cast v0, Lokz;

    .line 416
    .line 417
    invoke-virtual {v0}, Lokz;->a()Ljava/util/Collection;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    new-instance v3, Lylb;

    .line 422
    .line 423
    invoke-direct {v3, v2}, Lylb;-><init>([B)V

    .line 424
    .line 425
    .line 426
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 427
    .line 428
    .line 429
    move-result-object v2

    .line 430
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 431
    .line 432
    .line 433
    move-result v4

    .line 434
    if-eqz v4, :cond_1

    .line 435
    .line 436
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v4

    .line 440
    check-cast v4, Ljava/lang/String;

    .line 441
    .line 442
    invoke-virtual {v3, v4}, Lylb;->d(Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    goto :goto_1

    .line 446
    :cond_1
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 447
    .line 448
    move-object v2, p0

    .line 449
    check-cast v2, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;

    .line 450
    .line 451
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;->y()Lwid;

    .line 452
    .line 453
    .line 454
    move-result-object v2

    .line 455
    new-instance v4, Lwig;

    .line 456
    .line 457
    invoke-direct {v4, v3}, Lwig;-><init>(Lylb;)V

    .line 458
    .line 459
    .line 460
    invoke-interface {v2, v4}, Lwid;->b(Lwig;)Lmgt;

    .line 461
    .line 462
    .line 463
    move-result-object v2

    .line 464
    new-instance v3, Ldnh;

    .line 465
    .line 466
    const/16 v4, 0x13

    .line 467
    .line 468
    invoke-direct {v3, p0, v0, v4}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 469
    .line 470
    .line 471
    new-instance v0, Ljnu;

    .line 472
    .line 473
    invoke-direct {v0, v3, v1}, Ljnu;-><init>(Ljava/lang/Object;I)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v2, v0}, Lmgt;->n(Lmgp;)V

    .line 477
    .line 478
    .line 479
    new-instance v0, Ljog;

    .line 480
    .line 481
    const/4 v1, 0x2

    .line 482
    invoke-direct {v0, p0, v1}, Ljog;-><init>(Ljava/lang/Object;I)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v2, v0}, Lmgt;->m(Lmgo;)V

    .line 486
    .line 487
    .line 488
    goto :goto_2

    .line 489
    :pswitch_11
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 490
    .line 491
    check-cast v0, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;

    .line 492
    .line 493
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;->t()Landroid/widget/TextView;

    .line 494
    .line 495
    .line 496
    move-result-object v0

    .line 497
    iget-object v1, p0, Logt;->a:Ljava/lang/Object;

    .line 498
    .line 499
    const/4 v5, 0x0

    .line 500
    const/16 v6, 0x3f

    .line 501
    .line 502
    const/4 v2, 0x0

    .line 503
    const/4 v3, 0x0

    .line 504
    const/4 v4, 0x0

    .line 505
    invoke-static/range {v1 .. v6}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    move-result-object p0

    .line 509
    new-instance v1, Ljava/lang/StringBuilder;

    .line 510
    .line 511
    const-string v2, "startInstall(): "

    .line 512
    .line 513
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 517
    .line 518
    .line 519
    const/16 p0, 0xa

    .line 520
    .line 521
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 522
    .line 523
    .line 524
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object p0

    .line 528
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->append(Ljava/lang/CharSequence;)V

    .line 529
    .line 530
    .line 531
    goto :goto_2

    .line 532
    :pswitch_12
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 533
    .line 534
    move-object v1, v0

    .line 535
    check-cast v1, Loaz;

    .line 536
    .line 537
    iget-object v3, v1, Loaz;->g:Lycb;

    .line 538
    .line 539
    if-eqz v3, :cond_2

    .line 540
    .line 541
    iput-object v2, v1, Loaz;->g:Lycb;

    .line 542
    .line 543
    iget-object v1, v1, Loaz;->c:Loaw;

    .line 544
    .line 545
    if-eqz v1, :cond_2

    .line 546
    .line 547
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 548
    .line 549
    check-cast v0, Lojv;

    .line 550
    .line 551
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    sget-object v1, Lqge;->b:Lqge;

    .line 556
    .line 557
    invoke-virtual {v0, v1, p0}, Loki;->ac(Lqge;Lpdx;)V

    .line 558
    .line 559
    .line 560
    goto :goto_2

    .line 561
    :pswitch_13
    iget-object v0, p0, Logt;->b:Ljava/lang/Object;

    .line 562
    .line 563
    check-cast v0, Logs;

    .line 564
    .line 565
    iget-object v0, v0, Logs;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 566
    .line 567
    iget-object p0, p0, Logt;->a:Ljava/lang/Object;

    .line 568
    .line 569
    check-cast p0, Logv;

    .line 570
    .line 571
    iget-object p0, p0, Logv;->b:Landroid/content/Context;

    .line 572
    .line 573
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 574
    .line 575
    .line 576
    move-result-object p0

    .line 577
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    check-cast v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 582
    .line 583
    invoke-virtual {p0, v0}, Lmrb;->i(Landroid/view/View;)V

    .line 584
    .line 585
    .line 586
    :cond_2
    :goto_2
    return-void

    .line 587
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
