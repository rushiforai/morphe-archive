.class public final synthetic Lysi;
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
    iput p3, p0, Lysi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lysi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lysi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lysi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lysi;->b:Ljava/lang/Object;

    iput-object p2, p0, Lysi;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lysi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v1, Lgvn;

    .line 10
    .line 11
    check-cast v0, Lzxq;

    .line 12
    .line 13
    const/4 v2, 0x6

    .line 14
    invoke-direct {v1, v0, v2}, Lgvn;-><init>(Lzxq;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 18
    .line 19
    goto/16 :goto_1

    .line 20
    .line 21
    :pswitch_0
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Lzxl;

    .line 24
    .line 25
    iget-object v2, v0, Lzxl;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 26
    .line 27
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    not-int v3, v2

    .line 32
    ushr-int/lit8 v3, v3, 0x1f

    .line 33
    .line 34
    invoke-static {v3}, Llqe;->aq(Z)V

    .line 35
    .line 36
    .line 37
    if-nez v2, :cond_0

    .line 38
    .line 39
    invoke-virtual {v0}, Lzxl;->b()V

    .line 40
    .line 41
    .line 42
    iget-object v0, v0, Lzxl;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 49
    .line 50
    sget-object v0, Laasm;->b:Ljava/util/Map;

    .line 51
    .line 52
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 53
    .line 54
    .line 55
    sget-object v0, Laatm;->a:Ljava/util/Map;

    .line 56
    .line 57
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 58
    .line 59
    .line 60
    check-cast p0, Llhc;

    .line 61
    .line 62
    invoke-virtual {p0, v1}, Llhc;->l(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :pswitch_1
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 67
    .line 68
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 69
    .line 70
    :try_start_0
    invoke-interface {p0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0
    :try_end_0
    .catch Lzwr; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 74
    check-cast v0, Llhc;

    .line 75
    .line 76
    invoke-virtual {v0, p0}, Llhc;->l(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :catch_0
    move-exception p0

    .line 81
    new-instance v1, Lzwr;

    .line 82
    .line 83
    const-string v2, "Internal error has occurred when executing ML Kit tasks"

    .line 84
    .line 85
    invoke-direct {v1, v2, p0}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 86
    .line 87
    .line 88
    check-cast v0, Llhc;

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Llhc;->k(Ljava/lang/Exception;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :catch_1
    move-exception p0

    .line 95
    check-cast v0, Llhc;

    .line 96
    .line 97
    invoke-virtual {v0, p0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :pswitch_2
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 102
    .line 103
    :goto_0
    iget-object v1, p0, Lysi;->b:Ljava/lang/Object;

    .line 104
    .line 105
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result v1

    .line 109
    if-nez v1, :cond_4

    .line 110
    .line 111
    :try_start_1
    move-object v1, v0

    .line 112
    check-cast v1, Ljava/lang/ref/ReferenceQueue;

    .line 113
    .line 114
    invoke-virtual {v1}, Ljava/lang/ref/ReferenceQueue;->remove()Ljava/lang/ref/Reference;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, Lzwx;

    .line 119
    .line 120
    iget-object v2, v1, Lzwx;->a:Ljava/util/Set;

    .line 121
    .line 122
    invoke-interface {v2, v1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-eqz v2, :cond_1

    .line 127
    .line 128
    invoke-virtual {v1}, Lzwx;->clear()V

    .line 129
    .line 130
    .line 131
    iget-object v1, v1, Lzwx;->b:Ljava/lang/Runnable;
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_2

    .line 132
    .line 133
    :catch_2
    :cond_1
    goto :goto_0

    .line 134
    :pswitch_3
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 135
    .line 136
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Lzqf;

    .line 139
    .line 140
    invoke-virtual {p0, v0}, Lzqf;->c(Llua;)V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :pswitch_4
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 145
    .line 146
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast p0, Lywh;

    .line 149
    .line 150
    iget-object p0, p0, Lywh;->a:Lzwz;

    .line 151
    .line 152
    invoke-virtual {p0, v0}, Lzwz;->i(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_5
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 157
    .line 158
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Lywh;

    .line 161
    .line 162
    iget-object p0, p0, Lywh;->a:Lzwz;

    .line 163
    .line 164
    check-cast v0, Lacca;

    .line 165
    .line 166
    invoke-virtual {p0, v0}, Lzwz;->h(Lacca;)V

    .line 167
    .line 168
    .line 169
    return-void

    .line 170
    :pswitch_6
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v0, Lyvy;

    .line 173
    .line 174
    iget-boolean v1, v0, Lyvy;->a:Z

    .line 175
    .line 176
    if-nez v1, :cond_4

    .line 177
    .line 178
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 179
    .line 180
    iget-object v0, v0, Lyvy;->c:Lzwz;

    .line 181
    .line 182
    invoke-virtual {v0, p0}, Lzwz;->i(Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_7
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v0, Lyvy;

    .line 189
    .line 190
    iget-boolean v1, v0, Lyvy;->a:Z

    .line 191
    .line 192
    if-nez v1, :cond_4

    .line 193
    .line 194
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 195
    .line 196
    iget-object v0, v0, Lyvy;->c:Lzwz;

    .line 197
    .line 198
    check-cast p0, Lacca;

    .line 199
    .line 200
    invoke-virtual {v0, p0}, Lzwz;->h(Lacca;)V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_8
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 205
    .line 206
    :try_start_2
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 207
    .line 208
    .line 209
    return-void

    .line 210
    :catchall_0
    move-exception v0

    .line 211
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lywc;

    .line 214
    .line 215
    const/4 v2, 0x1

    .line 216
    iput-boolean v2, p0, Lywc;->h:Z

    .line 217
    .line 218
    iget-object v2, p0, Lywc;->j:Lzwz;

    .line 219
    .line 220
    if-eqz v2, :cond_4

    .line 221
    .line 222
    invoke-static {v0}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    new-instance v4, Lacca;

    .line 227
    .line 228
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v2, v3, v4}, Lzwz;->a(Lacdg;Lacca;)V

    .line 232
    .line 233
    .line 234
    iget-object v2, p0, Lywc;->i:Lzwz;

    .line 235
    .line 236
    if-eqz v2, :cond_4

    .line 237
    .line 238
    iget-object p0, p0, Lywc;->e:Lywb;

    .line 239
    .line 240
    iget p0, p0, Lywb;->e:I

    .line 241
    .line 242
    const/4 v3, 0x4

    .line 243
    if-ne p0, v3, :cond_4

    .line 244
    .line 245
    invoke-virtual {v2, v1, v0}, Lzwz;->d(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_9
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 250
    .line 251
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 252
    .line 253
    new-instance v1, Lyvz;

    .line 254
    .line 255
    check-cast p0, Lywc;

    .line 256
    .line 257
    invoke-direct {v1, p0, v0}, Lyvz;-><init>(Lywc;Ljava/lang/Object;)V

    .line 258
    .line 259
    .line 260
    iget-object v0, p0, Lywc;->c:Ljava/util/Deque;

    .line 261
    .line 262
    invoke-interface {v0, v1}, Ljava/util/Deque;->add(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    invoke-virtual {p0}, Lywc;->l()V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :pswitch_a
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 270
    .line 271
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p0, Lywc;

    .line 274
    .line 275
    check-cast v0, Lacca;

    .line 276
    .line 277
    invoke-virtual {p0, v0}, Lywc;->m(Lacca;)V

    .line 278
    .line 279
    .line 280
    return-void

    .line 281
    :pswitch_b
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast v0, Lyvr;

    .line 284
    .line 285
    iget-object v0, v0, Lyvr;->c:Lzwz;

    .line 286
    .line 287
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 288
    .line 289
    invoke-virtual {v0, p0}, Lzwz;->g(Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    return-void

    .line 293
    :pswitch_c
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v0, Lyvr;

    .line 296
    .line 297
    iget-boolean v1, v0, Lyvr;->b:Z

    .line 298
    .line 299
    if-nez v1, :cond_4

    .line 300
    .line 301
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 302
    .line 303
    iget-object v1, v0, Lyvr;->c:Lzwz;

    .line 304
    .line 305
    if-eqz v1, :cond_2

    .line 306
    .line 307
    :try_start_3
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 308
    .line 309
    .line 310
    return-void

    .line 311
    :catchall_1
    move-exception p0

    .line 312
    iget-object v0, v0, Lyvr;->d:Lzwz;

    .line 313
    .line 314
    invoke-static {p0}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    new-instance v1, Lacca;

    .line 319
    .line 320
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 321
    .line 322
    .line 323
    invoke-virtual {v0, p0, v1}, Lzwz;->a(Lacdg;Lacca;)V

    .line 324
    .line 325
    .line 326
    return-void

    .line 327
    :cond_2
    iget-object v0, v0, Lyvr;->a:Ljava/util/Queue;

    .line 328
    .line 329
    invoke-interface {v0, p0}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    return-void

    .line 333
    :pswitch_d
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast v0, Lyvr;

    .line 336
    .line 337
    iget-object v1, v0, Lyvr;->c:Lzwz;

    .line 338
    .line 339
    iget-object v0, v0, Lyvr;->d:Lzwz;

    .line 340
    .line 341
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast p0, Lacca;

    .line 344
    .line 345
    invoke-virtual {v1, v0, p0}, Lzwz;->b(Lzwz;Lacca;)V

    .line 346
    .line 347
    .line 348
    goto :goto_2

    .line 349
    :pswitch_e
    sget v0, Lysm;->c:I

    .line 350
    .line 351
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 352
    .line 353
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 354
    .line 355
    :try_start_4
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 356
    .line 357
    .line 358
    move-object p0, v0

    .line 359
    check-cast p0, Lacjv;

    .line 360
    .line 361
    invoke-virtual {p0, v1}, Lacjv;->a(Ljava/lang/Object;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_3

    .line 362
    .line 363
    .line 364
    goto :goto_2

    .line 365
    :catch_3
    move-exception p0

    .line 366
    check-cast v0, Lacjv;

    .line 367
    .line 368
    invoke-virtual {v0, p0}, Lacjv;->b(Ljava/lang/Throwable;)V

    .line 369
    .line 370
    .line 371
    goto :goto_2

    .line 372
    :pswitch_f
    sget v0, Lysm;->c:I

    .line 373
    .line 374
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 375
    .line 376
    :try_start_5
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_4

    .line 377
    .line 378
    .line 379
    goto :goto_2

    .line 380
    :catch_4
    move-exception v0

    .line 381
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast p0, Lacjv;

    .line 384
    .line 385
    invoke-virtual {p0, v0}, Lacjv;->b(Ljava/lang/Throwable;)V

    .line 386
    .line 387
    .line 388
    throw v0

    .line 389
    :pswitch_10
    sget v0, Lysm;->c:I

    .line 390
    .line 391
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 392
    .line 393
    :try_start_6
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_5

    .line 394
    .line 395
    .line 396
    goto :goto_2

    .line 397
    :catch_5
    move-exception v0

    .line 398
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Lacjv;

    .line 401
    .line 402
    invoke-virtual {p0, v0}, Lacjv;->b(Ljava/lang/Throwable;)V

    .line 403
    .line 404
    .line 405
    goto :goto_2

    .line 406
    :pswitch_11
    sget v0, Lysm;->c:I

    .line 407
    .line 408
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 409
    .line 410
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 411
    .line 412
    :try_start_7
    invoke-interface {p0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    move-object v1, v0

    .line 417
    check-cast v1, Lacjv;

    .line 418
    .line 419
    invoke-virtual {v1, p0}, Lacjv;->a(Ljava/lang/Object;)V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_6

    .line 420
    .line 421
    .line 422
    goto :goto_2

    .line 423
    :catch_6
    move-exception p0

    .line 424
    check-cast v0, Lacjv;

    .line 425
    .line 426
    invoke-virtual {v0, p0}, Lacjv;->b(Ljava/lang/Throwable;)V

    .line 427
    .line 428
    .line 429
    goto :goto_2

    .line 430
    :pswitch_12
    iget-object v0, p0, Lysi;->b:Ljava/lang/Object;

    .line 431
    .line 432
    iget-object p0, p0, Lysi;->a:Ljava/lang/Object;

    .line 433
    .line 434
    check-cast p0, Lysa;

    .line 435
    .line 436
    invoke-virtual {p0, v0}, Lysa;->b(Lyuk;)V

    .line 437
    .line 438
    .line 439
    goto :goto_2

    .line 440
    :pswitch_13
    iget-object v0, p0, Lysi;->a:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast v0, Lysj;

    .line 443
    .line 444
    iget v1, v0, Lysj;->a:I

    .line 445
    .line 446
    invoke-static {v1}, Landroid/os/Process;->setThreadPriority(I)V

    .line 447
    .line 448
    .line 449
    iget-object v0, v0, Lysj;->b:Landroid/os/StrictMode$ThreadPolicy;

    .line 450
    .line 451
    if-eqz v0, :cond_3

    .line 452
    .line 453
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 454
    .line 455
    .line 456
    :cond_3
    iget-object p0, p0, Lysi;->b:Ljava/lang/Object;

    .line 457
    .line 458
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 459
    .line 460
    .line 461
    goto :goto_2

    .line 462
    :goto_1
    :try_start_8
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 463
    .line 464
    .line 465
    invoke-virtual {v1}, Lgvn;->close()V

    .line 466
    .line 467
    .line 468
    :cond_4
    :goto_2
    return-void

    .line 469
    :catchall_2
    move-exception p0

    .line 470
    :try_start_9
    invoke-virtual {v1}, Lgvn;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 471
    .line 472
    .line 473
    goto :goto_3

    .line 474
    :catchall_3
    move-exception v0

    .line 475
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 476
    .line 477
    .line 478
    :goto_3
    throw p0

    .line 479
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
