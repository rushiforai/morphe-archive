.class public final synthetic Lutr;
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

    .line 1
    iput p2, p0, Lutr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lutr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lutr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    sget-object v0, Lvhm;->a:Landroid/view/animation/DecelerateInterpolator;

    .line 8
    .line 9
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    sget-object v0, Lvhl;->a:Lj$/time/Duration;

    .line 16
    .line 17
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_1
    sget-object v0, Lvhl;->a:Lj$/time/Duration;

    .line 24
    .line 25
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_2
    sget-object v0, Lvhl;->a:Lj$/time/Duration;

    .line 32
    .line 33
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :pswitch_3
    sget-object v0, Lvhk;->a:[Laczx;

    .line 40
    .line 41
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_4
    sget-object v0, Lvhh;->a:Lj$/time/Duration;

    .line 48
    .line 49
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_5
    sget-object v0, Lvhh;->a:Lj$/time/Duration;

    .line 56
    .line 57
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_6
    sget-object v0, Lvhh;->a:Lj$/time/Duration;

    .line 64
    .line 65
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_7
    sget-object v0, Lvhh;->a:Lj$/time/Duration;

    .line 72
    .line 73
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_8
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 80
    .line 81
    :try_start_0
    invoke-interface {p0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    const-string v1, "Future was expected to be done: %s"

    .line 86
    .line 87
    invoke-static {v0, v1, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_9
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast p0, Lvfk;

    .line 97
    .line 98
    iget-object p0, p0, Lvfk;->c:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, Ljava/lang/Boolean;

    .line 105
    .line 106
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    if-eqz p0, :cond_7

    .line 111
    .line 112
    const-string p0, "PhenotypeProcessReaper"

    .line 113
    .line 114
    const-string v0, "Killing process to refresh experiment configuration"

    .line 115
    .line 116
    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 117
    .line 118
    .line 119
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 120
    .line 121
    .line 122
    move-result p0

    .line 123
    invoke-static {p0}, Landroid/os/Process;->killProcess(I)V

    .line 124
    .line 125
    .line 126
    invoke-static {v1}, Ljava/lang/System;->exit(I)V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_a
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 131
    .line 132
    new-instance v0, Ljava/lang/RuntimeException;

    .line 133
    .line 134
    check-cast p0, Ljava/util/concurrent/ExecutionException;

    .line 135
    .line 136
    invoke-virtual {p0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 141
    .line 142
    .line 143
    throw v0

    .line 144
    :pswitch_b
    new-instance v0, Lvey;

    .line 145
    .line 146
    invoke-direct {v0, v1}, Lvey;-><init>(I)V

    .line 147
    .line 148
    .line 149
    iget-object v2, p0, Lutr;->a:Ljava/lang/Object;

    .line 150
    .line 151
    move-object p0, v2

    .line 152
    check-cast p0, Lybg;

    .line 153
    .line 154
    iget-object p0, p0, Lybg;->a:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-interface {p0}, Ljava/util/concurrent/ConcurrentMap;->values()Ljava/util/Collection;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    if-eqz v1, :cond_0

    .line 169
    .line 170
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    check-cast v1, Lzww;

    .line 175
    .line 176
    invoke-virtual {v1, v0}, Lzww;->d(Lvew;)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :cond_0
    monitor-enter v2

    .line 181
    :try_start_1
    move-object p0, v2

    .line 182
    check-cast p0, Lybg;

    .line 183
    .line 184
    const/4 v0, 0x0

    .line 185
    iput-object v0, p0, Lybg;->b:Ljava/lang/Object;

    .line 186
    .line 187
    monitor-exit v2

    .line 188
    return-void

    .line 189
    :goto_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 190
    throw p0

    .line 191
    :catchall_0
    move-exception p0

    .line 192
    goto :goto_1

    .line 193
    :pswitch_c
    sget-object v0, Lyqc;->d:Lyqc;

    .line 194
    .line 195
    new-instance v2, Luyg;

    .line 196
    .line 197
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 198
    .line 199
    .line 200
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Lvfa;

    .line 203
    .line 204
    iget-object p0, p0, Lvfa;->b:Lvcz;

    .line 205
    .line 206
    iget-object p0, p0, Lvcz;->h:Lvfj;

    .line 207
    .line 208
    iget-object v3, p0, Lvfj;->c:Lwsj;

    .line 209
    .line 210
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    check-cast v3, Lvfk;

    .line 215
    .line 216
    if-nez v3, :cond_1

    .line 217
    .line 218
    sget-object p0, Lybx;->a:Lycb;

    .line 219
    .line 220
    return-void

    .line 221
    :cond_1
    iget v0, v0, Lyqc;->h:I

    .line 222
    .line 223
    iget v4, p0, Lvfj;->e:I

    .line 224
    .line 225
    const/4 v5, 0x1

    .line 226
    shl-int/2addr v5, v0

    .line 227
    and-int/2addr v4, v5

    .line 228
    if-nez v4, :cond_3

    .line 229
    .line 230
    iget-object v0, p0, Lvfj;->f:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 231
    .line 232
    monitor-enter v0

    .line 233
    :try_start_2
    iget v4, p0, Lvfj;->e:I

    .line 234
    .line 235
    and-int v6, v4, v5

    .line 236
    .line 237
    if-nez v6, :cond_2

    .line 238
    .line 239
    invoke-virtual {v0, v2}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    or-int/2addr v4, v5

    .line 243
    iput v4, p0, Lvfj;->e:I

    .line 244
    .line 245
    :cond_2
    monitor-exit v0

    .line 246
    goto :goto_3

    .line 247
    :goto_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 248
    throw p0

    .line 249
    :catchall_1
    move-exception p0

    .line 250
    goto :goto_2

    .line 251
    :cond_3
    :goto_3
    iget-object v0, p0, Lvfj;->h:Lycb;

    .line 252
    .line 253
    if-nez v0, :cond_7

    .line 254
    .line 255
    iget-object v0, p0, Lvfj;->g:Ljava/lang/Object;

    .line 256
    .line 257
    monitor-enter v0

    .line 258
    :try_start_3
    iget-object v2, p0, Lvfj;->h:Lycb;

    .line 259
    .line 260
    if-nez v2, :cond_5

    .line 261
    .line 262
    iget-object v2, p0, Lvfj;->a:Landroid/content/Context;

    .line 263
    .line 264
    invoke-static {v2}, Lmpr;->f(Landroid/content/Context;)Z

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    if-eqz v4, :cond_4

    .line 269
    .line 270
    new-instance v4, Lvfh;

    .line 271
    .line 272
    invoke-direct {v4, v1}, Lvfh;-><init>(I)V

    .line 273
    .line 274
    .line 275
    iget-object v1, p0, Lvfj;->b:Lwsj;

    .line 276
    .line 277
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v5

    .line 281
    check-cast v5, Ljava/util/concurrent/Executor;

    .line 282
    .line 283
    invoke-static {v2, v4, v5}, Lmpr;->c(Landroid/content/Context;Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    new-instance v4, Luba;

    .line 288
    .line 289
    const/16 v5, 0x14

    .line 290
    .line 291
    invoke-direct {v4, p0, v3, v5}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    check-cast v1, Ljava/util/concurrent/Executor;

    .line 299
    .line 300
    sget v3, Lyab;->c:I

    .line 301
    .line 302
    new-instance v3, Lxzz;

    .line 303
    .line 304
    invoke-direct {v3, v2, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 305
    .line 306
    .line 307
    invoke-static {v1, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    invoke-interface {v2, v3, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 312
    .line 313
    .line 314
    iput-object v3, p0, Lvfj;->h:Lycb;

    .line 315
    .line 316
    goto :goto_4

    .line 317
    :cond_4
    iget-object v1, p0, Lvfj;->d:Lwsj;

    .line 318
    .line 319
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v1

    .line 323
    check-cast v1, Lucg;

    .line 324
    .line 325
    new-instance v2, Lvfi;

    .line 326
    .line 327
    invoke-direct {v2, p0, v3}, Lvfi;-><init>(Lvfj;Lvfk;)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v1, v2}, Lucg;->m(Lvfi;)Lycb;

    .line 331
    .line 332
    .line 333
    move-result-object v3

    .line 334
    iput-object v3, p0, Lvfj;->h:Lycb;

    .line 335
    .line 336
    :goto_4
    new-instance v1, Lqvl;

    .line 337
    .line 338
    const/16 v2, 0x13

    .line 339
    .line 340
    invoke-direct {v1, v3, v2}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    iget-object p0, p0, Lvfj;->b:Lwsj;

    .line 344
    .line 345
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 350
    .line 351
    invoke-interface {v3, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 352
    .line 353
    .line 354
    :cond_5
    monitor-exit v0

    .line 355
    goto :goto_6

    .line 356
    :goto_5
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 357
    throw p0

    .line 358
    :catchall_2
    move-exception p0

    .line 359
    goto :goto_5

    .line 360
    :pswitch_d
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast p0, Lvfa;

    .line 363
    .line 364
    iget-boolean v0, p0, Lvfa;->e:Z

    .line 365
    .line 366
    if-eqz v0, :cond_6

    .line 367
    .line 368
    iget-object v0, p0, Lvfa;->b:Lvcz;

    .line 369
    .line 370
    iget-object v1, v0, Lvcz;->c:Landroid/content/Context;

    .line 371
    .line 372
    invoke-static {v1}, Lmpr;->e(Landroid/content/Context;)Z

    .line 373
    .line 374
    .line 375
    move-result v1

    .line 376
    if-nez v1, :cond_6

    .line 377
    .line 378
    sget-object p0, Lvfa;->g:Lybg;

    .line 379
    .line 380
    invoke-virtual {p0, v0}, Lybg;->d(Lvcz;)V

    .line 381
    .line 382
    .line 383
    goto :goto_6

    .line 384
    :cond_6
    invoke-virtual {p0}, Lvfa;->d()V

    .line 385
    .line 386
    .line 387
    goto :goto_6

    .line 388
    :pswitch_e
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast p0, Lvfa;

    .line 391
    .line 392
    invoke-virtual {p0}, Lvfa;->b()V

    .line 393
    .line 394
    .line 395
    goto :goto_6

    .line 396
    :pswitch_f
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 397
    .line 398
    check-cast p0, Landroid/content/BroadcastReceiver$PendingResult;

    .line 399
    .line 400
    invoke-virtual {p0}, Landroid/content/BroadcastReceiver$PendingResult;->finish()V

    .line 401
    .line 402
    .line 403
    goto :goto_6

    .line 404
    :pswitch_10
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 405
    .line 406
    new-instance v0, Luxs;

    .line 407
    .line 408
    check-cast p0, Luxt;

    .line 409
    .line 410
    invoke-direct {v0, p0}, Luxs;-><init>(Luxt;)V

    .line 411
    .line 412
    .line 413
    iget-object p0, p0, Luxt;->c:Ljava/util/concurrent/Executor;

    .line 414
    .line 415
    invoke-static {v0, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 416
    .line 417
    .line 418
    goto :goto_6

    .line 419
    :pswitch_11
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 420
    .line 421
    check-cast p0, Luwq;

    .line 422
    .line 423
    invoke-virtual {p0}, Luwq;->a()V

    .line 424
    .line 425
    .line 426
    goto :goto_6

    .line 427
    :pswitch_12
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 428
    .line 429
    check-cast p0, Lufs;

    .line 430
    .line 431
    invoke-virtual {p0}, Lufs;->close()V

    .line 432
    .line 433
    .line 434
    goto :goto_6

    .line 435
    :pswitch_13
    iget-object p0, p0, Lutr;->a:Ljava/lang/Object;

    .line 436
    .line 437
    new-instance v0, Luts;

    .line 438
    .line 439
    check-cast p0, Lvon;

    .line 440
    .line 441
    iget-object p0, p0, Lvon;->f:Ljava/lang/Object;

    .line 442
    .line 443
    check-cast p0, Lutt;

    .line 444
    .line 445
    invoke-direct {v0, p0}, Luts;-><init>(Lutt;)V

    .line 446
    .line 447
    .line 448
    iget-object p0, p0, Lutt;->g:Lutk;

    .line 449
    .line 450
    invoke-virtual {p0, v0}, Lutk;->a(Luti;)Lycb;

    .line 451
    .line 452
    .line 453
    :catch_0
    :cond_7
    :goto_6
    return-void

    .line 454
    nop

    .line 455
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
