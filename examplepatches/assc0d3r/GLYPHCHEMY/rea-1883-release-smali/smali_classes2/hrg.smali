.class public final synthetic Lhrg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Libd;Libc;Liay;I)V
    .locals 0

    .line 1
    iput p4, p0, Lhrg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhrg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhrg;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lhrg;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lhrg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhrg;->a:Ljava/lang/Object;

    iput-object p3, p0, Lhrg;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p4, p0, Lhrg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhrg;->c:Ljava/lang/Object;

    iput-object p3, p0, Lhrg;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 15
    iput p4, p0, Lhrg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrg;->c:Ljava/lang/Object;

    iput-object p2, p0, Lhrg;->a:Ljava/lang/Object;

    iput-object p3, p0, Lhrg;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 16
    iput p4, p0, Lhrg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrg;->c:Ljava/lang/Object;

    iput-object p2, p0, Lhrg;->b:Ljava/lang/Object;

    iput-object p3, p0, Lhrg;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Lhrg;->$cid:I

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
    iget-object v0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_f

    .line 18
    .line 19
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 26
    .line 27
    .line 28
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lybv;

    .line 35
    .line 36
    invoke-virtual {p0, v3}, Lxzq;->cancel(Z)Z

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_0
    iget-object v0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object v1, p0, Lhrg;->a:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Litv;

    .line 47
    .line 48
    check-cast v1, Lskw;

    .line 49
    .line 50
    check-cast v0, Landroid/content/Context;

    .line 51
    .line 52
    invoke-virtual {p0, v1, v0}, Litv;->a(Lskw;Landroid/content/Context;)V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :pswitch_1
    sget-object v0, Lkzc;->a:Lkzc;

    .line 57
    .line 58
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sget-object v1, Lkyx;->a:Lkyx;

    .line 63
    .line 64
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-virtual {v1}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v3, Lkyx;

    .line 74
    .line 75
    iget-object v4, p0, Lhrg;->b:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast v4, Lkyp;

    .line 78
    .line 79
    invoke-virtual {v4}, Lkyp;->a()I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    iput v4, v3, Lkyx;->b:I

    .line 84
    .line 85
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Lkyx;

    .line 90
    .line 91
    invoke-virtual {v0}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast v3, Lkzc;

    .line 97
    .line 98
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    iput-object v1, v3, Lkzc;->c:Ljava/lang/Object;

    .line 102
    .line 103
    const/4 v1, 0x3

    .line 104
    iput v1, v3, Lkzc;->b:I

    .line 105
    .line 106
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lkzc;

    .line 111
    .line 112
    iget-object v1, p0, Lhrg;->c:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v1, Litq;

    .line 115
    .line 116
    iget-object v1, v1, Litq;->e:Lacsc;

    .line 117
    .line 118
    invoke-interface {v1, v0}, Lacsc;->c(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    iget-object p0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Lacdg;

    .line 124
    .line 125
    invoke-virtual {p0}, Lacdg;->g()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-eqz v0, :cond_0

    .line 130
    .line 131
    invoke-interface {v1}, Lacsc;->a()V

    .line 132
    .line 133
    .line 134
    return-void

    .line 135
    :cond_0
    new-instance v0, Lacdh;

    .line 136
    .line 137
    invoke-direct {v0, p0, v2}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 138
    .line 139
    .line 140
    invoke-interface {v1, v0}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :pswitch_2
    iget-object v0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast v0, Lirj;

    .line 147
    .line 148
    iget-object v1, v0, Lirj;->c:Lsmi;

    .line 149
    .line 150
    invoke-interface {v1}, Lsmi;->e()Lqhw;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    iget-object v0, v0, Lirj;->f:Lkrl;

    .line 155
    .line 156
    iget-object v2, p0, Lhrg;->a:Ljava/lang/Object;

    .line 157
    .line 158
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Lkqg;

    .line 161
    .line 162
    check-cast v2, Lqey;

    .line 163
    .line 164
    invoke-virtual {v0, v1, p0, v2}, Lkrl;->d(Lqhw;Lkqg;Lqey;)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :pswitch_3
    iget-object v0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast v0, Linv;

    .line 171
    .line 172
    iget-object v4, v0, Linv;->b:Liog;

    .line 173
    .line 174
    iget-object v5, p0, Lhrg;->a:Ljava/lang/Object;

    .line 175
    .line 176
    if-eqz v4, :cond_1

    .line 177
    .line 178
    check-cast v5, Ljava/lang/Throwable;

    .line 179
    .line 180
    invoke-virtual {v4, v5}, Liog;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 181
    .line 182
    .line 183
    iput-object v2, v0, Linv;->b:Liog;

    .line 184
    .line 185
    goto :goto_0

    .line 186
    :cond_1
    move-object v4, v5

    .line 187
    :goto_0
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 188
    .line 189
    iget-object v2, v0, Linv;->e:Liny;

    .line 190
    .line 191
    iget-object v5, v2, Liny;->p:Ljava/util/concurrent/atomic/AtomicReference;

    .line 192
    .line 193
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v5

    .line 197
    check-cast v5, Ljava/lang/Throwable;

    .line 198
    .line 199
    if-eqz v5, :cond_2

    .line 200
    .line 201
    move-object v4, v5

    .line 202
    :cond_2
    sget-object v5, Lsnj;->d:Lsnj;

    .line 203
    .line 204
    iget v0, v0, Linv;->a:I

    .line 205
    .line 206
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    new-array v1, v1, [Ljava/lang/Object;

    .line 211
    .line 212
    aput-object v0, v1, v3

    .line 213
    .line 214
    iget-object v0, v2, Liny;->f:Lqhw;

    .line 215
    .line 216
    invoke-interface {v0, v5, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    check-cast v4, Ljava/lang/Throwable;

    .line 220
    .line 221
    invoke-interface {p0, v4}, Lino;->d(Ljava/lang/Throwable;)V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :pswitch_4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 226
    .line 227
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 228
    .line 229
    .line 230
    iget-object v4, p0, Lhrg;->c:Ljava/lang/Object;

    .line 231
    .line 232
    iget-object v5, p0, Lhrg;->b:Ljava/lang/Object;

    .line 233
    .line 234
    new-instance v6, Lins;

    .line 235
    .line 236
    check-cast v5, Lkpp;

    .line 237
    .line 238
    move-object v7, v4

    .line 239
    check-cast v7, Liny;

    .line 240
    .line 241
    invoke-direct {v6, v7, v0, v5}, Lins;-><init>(Liny;Ljava/util/concurrent/atomic/AtomicReference;Lkpp;)V

    .line 242
    .line 243
    .line 244
    iget-boolean v5, v7, Liny;->s:Z

    .line 245
    .line 246
    const-string v8, "NetworkSpeechRecognizer.java"

    .line 247
    .line 248
    if-eqz v5, :cond_3

    .line 249
    .line 250
    sget-object p0, Liny;->a:Lxhg;

    .line 251
    .line 252
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    check-cast p0, Lxhd;

    .line 257
    .line 258
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer"

    .line 259
    .line 260
    const-string v1, "runBatchCall"

    .line 261
    .line 262
    const/16 v2, 0x2a7

    .line 263
    .line 264
    invoke-interface {p0, v0, v1, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Lxhd;

    .line 269
    .line 270
    const-string v0, "Batch call not started after stop [news3]"

    .line 271
    .line 272
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :cond_3
    iget-object v5, v7, Liny;->e:Landroid/content/Context;

    .line 277
    .line 278
    invoke-static {v5}, Ltma;->a(Landroid/content/Context;)V

    .line 279
    .line 280
    .line 281
    iget-boolean v5, v7, Liny;->s:Z

    .line 282
    .line 283
    if-nez v5, :cond_8

    .line 284
    .line 285
    iget-object v5, v7, Liny;->d:Labjo;

    .line 286
    .line 287
    invoke-virtual {v7}, Liny;->a()Lini;

    .line 288
    .line 289
    .line 290
    move-result-object v8

    .line 291
    invoke-static {v8}, Linj;->a(Lini;)Lacca;

    .line 292
    .line 293
    .line 294
    move-result-object v8

    .line 295
    new-array v1, v1, [Labzc;

    .line 296
    .line 297
    new-instance v9, Lacsb;

    .line 298
    .line 299
    invoke-direct {v9, v8, v3}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 300
    .line 301
    .line 302
    aput-object v9, v1, v3

    .line 303
    .line 304
    invoke-virtual {v5, v1}, Lacrs;->g([Labzc;)Lacrs;

    .line 305
    .line 306
    .line 307
    move-result-object v1

    .line 308
    check-cast v1, Labjo;

    .line 309
    .line 310
    sget-object v5, Lyvh;->a:Labyy;

    .line 311
    .line 312
    new-instance v8, Lyvh;

    .line 313
    .line 314
    invoke-direct {v8, v2}, Lyvh;-><init>([B)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v1, v5, v8}, Lacrs;->h(Labyy;Ljava/lang/Object;)Lacrs;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    check-cast v1, Labjo;

    .line 322
    .line 323
    iget-object v2, v1, Lacrs;->a:Labza;

    .line 324
    .line 325
    sget-object v5, Labjp;->a:Lacce;

    .line 326
    .line 327
    if-nez v5, :cond_5

    .line 328
    .line 329
    const-class v8, Labjp;

    .line 330
    .line 331
    monitor-enter v8

    .line 332
    :try_start_0
    sget-object v5, Labjp;->a:Lacce;

    .line 333
    .line 334
    if-nez v5, :cond_4

    .line 335
    .line 336
    invoke-static {}, Lacce;->c()Laccb;

    .line 337
    .line 338
    .line 339
    move-result-object v5

    .line 340
    sget-object v9, Laccd;->a:Laccd;

    .line 341
    .line 342
    iput-object v9, v5, Laccb;->c:Laccd;

    .line 343
    .line 344
    const-string v9, "speech.s3.S3StubbyClientConnectorService"

    .line 345
    .line 346
    const-string v10, "RunBlocking"

    .line 347
    .line 348
    invoke-static {v9, v10}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 349
    .line 350
    .line 351
    move-result-object v9

    .line 352
    iput-object v9, v5, Laccb;->d:Ljava/lang/String;

    .line 353
    .line 354
    invoke-virtual {v5}, Laccb;->b()V

    .line 355
    .line 356
    .line 357
    sget-object v9, Labjr;->a:Labjr;

    .line 358
    .line 359
    sget-object v10, Lacro;->a:Laawt;

    .line 360
    .line 361
    new-instance v10, Lacrm;

    .line 362
    .line 363
    invoke-direct {v10, v9}, Lacrm;-><init>(Laayi;)V

    .line 364
    .line 365
    .line 366
    iput-object v10, v5, Laccb;->a:Laccc;

    .line 367
    .line 368
    sget-object v9, Labjs;->a:Labjs;

    .line 369
    .line 370
    new-instance v10, Lacrm;

    .line 371
    .line 372
    invoke-direct {v10, v9}, Lacrm;-><init>(Laayi;)V

    .line 373
    .line 374
    .line 375
    iput-object v10, v5, Laccb;->b:Laccc;

    .line 376
    .line 377
    invoke-virtual {v5}, Laccb;->a()Lacce;

    .line 378
    .line 379
    .line 380
    move-result-object v5

    .line 381
    sput-object v5, Labjp;->a:Lacce;

    .line 382
    .line 383
    :cond_4
    monitor-exit v8

    .line 384
    goto :goto_2

    .line 385
    :goto_1
    monitor-exit v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 386
    throw p0

    .line 387
    :catchall_0
    move-exception p0

    .line 388
    goto :goto_1

    .line 389
    :cond_5
    :goto_2
    iget-object p0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 390
    .line 391
    iget-object v1, v1, Lacrs;->b:Labyz;

    .line 392
    .line 393
    invoke-virtual {v2, v5, v1}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 394
    .line 395
    .line 396
    move-result-object v1

    .line 397
    invoke-static {v1, p0, v6, v3}, Lacrz;->d(Lzwz;Ljava/lang/Object;Lacsc;Z)V

    .line 398
    .line 399
    .line 400
    iget-boolean p0, v7, Liny;->l:Z

    .line 401
    .line 402
    if-eqz p0, :cond_f

    .line 403
    .line 404
    monitor-enter v4

    .line 405
    :try_start_1
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    check-cast p0, Lacrt;

    .line 410
    .line 411
    if-nez p0, :cond_6

    .line 412
    .line 413
    monitor-exit v4

    .line 414
    return-void

    .line 415
    :cond_6
    move-object v0, v4

    .line 416
    check-cast v0, Liny;

    .line 417
    .line 418
    iget-boolean v0, v0, Liny;->s:Z

    .line 419
    .line 420
    if-nez v0, :cond_7

    .line 421
    .line 422
    move-object v0, v4

    .line 423
    check-cast v0, Liny;

    .line 424
    .line 425
    iput-object p0, v0, Liny;->u:Lacrt;

    .line 426
    .line 427
    monitor-exit v4

    .line 428
    return-void

    .line 429
    :cond_7
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 430
    invoke-static {p0}, Liny;->m(Lacrt;)V

    .line 431
    .line 432
    .line 433
    return-void

    .line 434
    :goto_3
    :try_start_2
    monitor-exit v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 435
    throw p0

    .line 436
    :catchall_1
    move-exception p0

    .line 437
    goto :goto_3

    .line 438
    :cond_8
    iget-object p0, v7, Liny;->e:Landroid/content/Context;

    .line 439
    .line 440
    invoke-static {p0}, Ltma;->b(Landroid/content/Context;)V

    .line 441
    .line 442
    .line 443
    sget-object p0, Liny;->a:Lxhg;

    .line 444
    .line 445
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    check-cast p0, Lxhd;

    .line 450
    .line 451
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer"

    .line 452
    .line 453
    const-string v1, "runBatchCall"

    .line 454
    .line 455
    const/16 v2, 0x2b0

    .line 456
    .line 457
    invoke-interface {p0, v0, v1, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 458
    .line 459
    .line 460
    move-result-object p0

    .line 461
    check-cast p0, Lxhd;

    .line 462
    .line 463
    const-string v0, "Batch call not started after stop [news3]"

    .line 464
    .line 465
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    return-void

    .line 469
    :pswitch_5
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 470
    .line 471
    iget-object v1, p0, Lhrg;->b:Ljava/lang/Object;

    .line 472
    .line 473
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 474
    .line 475
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;

    .line 476
    .line 477
    check-cast v1, Lmkt;

    .line 478
    .line 479
    check-cast v0, Lojj;

    .line 480
    .line 481
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->X(Lmkt;Lojj;)V

    .line 482
    .line 483
    .line 484
    return-void

    .line 485
    :pswitch_6
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 486
    .line 487
    iget-object v1, p0, Lhrg;->b:Ljava/lang/Object;

    .line 488
    .line 489
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 490
    .line 491
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;

    .line 492
    .line 493
    check-cast v1, Lmkt;

    .line 494
    .line 495
    check-cast v0, Lojj;

    .line 496
    .line 497
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->X(Lmkt;Lojj;)V

    .line 498
    .line 499
    .line 500
    return-void

    .line 501
    :pswitch_7
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 502
    .line 503
    if-eqz v0, :cond_f

    .line 504
    .line 505
    iget-object v1, p0, Lhrg;->b:Ljava/lang/Object;

    .line 506
    .line 507
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 508
    .line 509
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;

    .line 510
    .line 511
    check-cast v1, Lmkt;

    .line 512
    .line 513
    check-cast v0, Lojj;

    .line 514
    .line 515
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->X(Lmkt;Lojj;)V

    .line 516
    .line 517
    .line 518
    return-void

    .line 519
    :pswitch_8
    iget-object v0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast v0, Ligo;

    .line 522
    .line 523
    iget-object v2, v0, Ligo;->j:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 524
    .line 525
    if-eqz v2, :cond_f

    .line 526
    .line 527
    iget-object v4, p0, Lhrg;->a:Ljava/lang/Object;

    .line 528
    .line 529
    invoke-virtual {v2, v4}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 530
    .line 531
    .line 532
    move-result v5

    .line 533
    if-eqz v5, :cond_f

    .line 534
    .line 535
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;->b:Ljava/util/List;

    .line 536
    .line 537
    invoke-interface {v2, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 538
    .line 539
    .line 540
    move-result v5

    .line 541
    if-eqz v5, :cond_9

    .line 542
    .line 543
    invoke-interface {v2, v4}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 544
    .line 545
    .line 546
    goto :goto_4

    .line 547
    :cond_9
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 548
    .line 549
    .line 550
    :goto_4
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 551
    .line 552
    iget-object v2, v0, Ligo;->f:Ljava/util/List;

    .line 553
    .line 554
    invoke-interface {v2, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 555
    .line 556
    .line 557
    move-result v2

    .line 558
    if-eqz v2, :cond_a

    .line 559
    .line 560
    iget-object v1, v0, Ligo;->d:Landroid/content/Context;

    .line 561
    .line 562
    check-cast p0, Lonl;

    .line 563
    .line 564
    invoke-virtual {p0, v3, v1}, Lonl;->F(ZLandroid/content/Context;)V

    .line 565
    .line 566
    .line 567
    iget-object p0, v0, Ligo;->f:Ljava/util/List;

    .line 568
    .line 569
    invoke-interface {p0, v4}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 570
    .line 571
    .line 572
    sget-boolean p0, Lmqs;->a:Z

    .line 573
    .line 574
    if-nez p0, :cond_f

    .line 575
    .line 576
    iget-object p0, v0, Ligo;->i:Lmrb;

    .line 577
    .line 578
    const v0, 0x7f140c03

    .line 579
    .line 580
    .line 581
    new-array v1, v3, [Ljava/lang/Object;

    .line 582
    .line 583
    invoke-virtual {p0, v0, v1}, Lmrb;->g(I[Ljava/lang/Object;)V

    .line 584
    .line 585
    .line 586
    return-void

    .line 587
    :cond_a
    iget-object v2, v0, Ligo;->d:Landroid/content/Context;

    .line 588
    .line 589
    check-cast p0, Lonl;

    .line 590
    .line 591
    invoke-virtual {p0, v1, v2}, Lonl;->F(ZLandroid/content/Context;)V

    .line 592
    .line 593
    .line 594
    iget-object p0, v0, Ligo;->f:Ljava/util/List;

    .line 595
    .line 596
    invoke-interface {p0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 597
    .line 598
    .line 599
    sget-boolean p0, Lmqs;->a:Z

    .line 600
    .line 601
    if-nez p0, :cond_f

    .line 602
    .line 603
    iget-object p0, v0, Ligo;->i:Lmrb;

    .line 604
    .line 605
    const v0, 0x7f140c02

    .line 606
    .line 607
    .line 608
    new-array v1, v3, [Ljava/lang/Object;

    .line 609
    .line 610
    invoke-virtual {p0, v0, v1}, Lmrb;->g(I[Ljava/lang/Object;)V

    .line 611
    .line 612
    .line 613
    return-void

    .line 614
    :pswitch_9
    iget-object v0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 615
    .line 616
    check-cast v0, Liga;

    .line 617
    .line 618
    iget-object v0, v0, Liga;->b:Ligb;

    .line 619
    .line 620
    iget-object v1, p0, Lhrg;->b:Ljava/lang/Object;

    .line 621
    .line 622
    check-cast v1, Lwyx;

    .line 623
    .line 624
    iput-object v1, v0, Ligb;->e:Lwyx;

    .line 625
    .line 626
    iget-object p0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 627
    .line 628
    check-cast p0, Lxaf;

    .line 629
    .line 630
    iput-object p0, v0, Ligb;->f:Lxaf;

    .line 631
    .line 632
    return-void

    .line 633
    :pswitch_a
    iget-object v0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 634
    .line 635
    check-cast v0, Libc;

    .line 636
    .line 637
    iget-object v1, v0, Libc;->s:Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;

    .line 638
    .line 639
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->getHeight()I

    .line 640
    .line 641
    .line 642
    move-result v2

    .line 643
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 644
    .line 645
    .line 646
    move-result-object v1

    .line 647
    instance-of v4, v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 648
    .line 649
    if-eqz v4, :cond_b

    .line 650
    .line 651
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 652
    .line 653
    iget v4, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 654
    .line 655
    iget v1, v1, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 656
    .line 657
    add-int/2addr v4, v1

    .line 658
    add-int/2addr v2, v4

    .line 659
    :cond_b
    iget-object v1, p0, Lhrg;->c:Ljava/lang/Object;

    .line 660
    .line 661
    iget-object p0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 662
    .line 663
    check-cast v1, Liay;

    .line 664
    .line 665
    iget-boolean v1, v1, Liay;->d:Z

    .line 666
    .line 667
    if-eqz v1, :cond_c

    .line 668
    .line 669
    iget-object v0, v0, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 670
    .line 671
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->getHeight()I

    .line 672
    .line 673
    .line 674
    move-result v0

    .line 675
    goto :goto_5

    .line 676
    :cond_c
    iget-object v1, v0, Libc;->z:Limy;

    .line 677
    .line 678
    iget-object v1, v1, Limy;->a:Ljava/lang/Object;

    .line 679
    .line 680
    move-object v4, p0

    .line 681
    check-cast v4, Libd;

    .line 682
    .line 683
    iget-object v4, v4, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 684
    .line 685
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getPaddingStart()I

    .line 686
    .line 687
    .line 688
    move-result v5

    .line 689
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getPaddingEnd()I

    .line 690
    .line 691
    .line 692
    move-result v6

    .line 693
    add-int/2addr v5, v6

    .line 694
    iget-object v0, v0, Libc;->a:Landroid/view/View;

    .line 695
    .line 696
    invoke-virtual {v0}, Landroid/view/View;->getPaddingStart()I

    .line 697
    .line 698
    .line 699
    move-result v6

    .line 700
    invoke-virtual {v0}, Landroid/view/View;->getPaddingEnd()I

    .line 701
    .line 702
    .line 703
    move-result v0

    .line 704
    add-int/2addr v6, v0

    .line 705
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 706
    .line 707
    .line 708
    move-result v0

    .line 709
    sub-int/2addr v0, v5

    .line 710
    sub-int/2addr v0, v6

    .line 711
    const/high16 v4, 0x40000000    # 2.0f

    .line 712
    .line 713
    invoke-static {v0, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 714
    .line 715
    .line 716
    move-result v0

    .line 717
    check-cast v1, Landroid/view/View;

    .line 718
    .line 719
    invoke-virtual {v1, v0, v3}, Landroid/view/View;->measure(II)V

    .line 720
    .line 721
    .line 722
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredHeight()I

    .line 723
    .line 724
    .line 725
    move-result v0

    .line 726
    :goto_5
    check-cast p0, Libd;

    .line 727
    .line 728
    iget v1, p0, Libd;->i:I

    .line 729
    .line 730
    add-int/2addr v1, v2

    .line 731
    iget v2, p0, Libd;->f:I

    .line 732
    .line 733
    iget v3, p0, Libd;->h:I

    .line 734
    .line 735
    iget-object v4, p0, Libd;->e:Landroid/content/Context;

    .line 736
    .line 737
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 738
    .line 739
    .line 740
    move-result-object v4

    .line 741
    const v5, 0x7f0703a4

    .line 742
    .line 743
    .line 744
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 745
    .line 746
    .line 747
    move-result v4

    .line 748
    add-int/2addr v1, v0

    .line 749
    add-int/2addr v1, v2

    .line 750
    add-int/2addr v1, v3

    .line 751
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 752
    .line 753
    .line 754
    move-result v0

    .line 755
    iget v1, p0, Libd;->m:I

    .line 756
    .line 757
    if-ge v1, v0, :cond_f

    .line 758
    .line 759
    iput v0, p0, Libd;->m:I

    .line 760
    .line 761
    iget-object p0, p0, Libd;->d:Liba;

    .line 762
    .line 763
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 764
    .line 765
    .line 766
    move-result-object v1

    .line 767
    invoke-interface {p0, v0, v1}, Liba;->s(ILj$/util/Optional;)V

    .line 768
    .line 769
    .line 770
    return-void

    .line 771
    :pswitch_b
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 772
    .line 773
    if-eqz v0, :cond_d

    .line 774
    .line 775
    check-cast v0, Lrco;

    .line 776
    .line 777
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 778
    .line 779
    .line 780
    move-result-object v0

    .line 781
    sget-object v1, Lxtw;->t:Lxtw;

    .line 782
    .line 783
    iput-object v1, v0, Lrcm;->a:Lxtw;

    .line 784
    .line 785
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 786
    .line 787
    .line 788
    move-result-object v1

    .line 789
    invoke-virtual {v0, v1}, Lrcm;->i(Lj$/util/Optional;)V

    .line 790
    .line 791
    .line 792
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 793
    .line 794
    .line 795
    move-result-object v0

    .line 796
    goto :goto_6

    .line 797
    :cond_d
    sget-object v0, Lxtw;->t:Lxtw;

    .line 798
    .line 799
    invoke-static {v0}, Lrco;->t(Lxtw;)Lrco;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    :goto_6
    iget-object v1, p0, Lhrg;->b:Ljava/lang/Object;

    .line 804
    .line 805
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 806
    .line 807
    sget-object v2, Lojw;->a:Lojw;

    .line 808
    .line 809
    check-cast p0, Lhec;

    .line 810
    .line 811
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 812
    .line 813
    .line 814
    move-result-object p0

    .line 815
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 816
    .line 817
    .line 818
    new-instance v4, Lhiz;

    .line 819
    .line 820
    const/16 v5, 0xc

    .line 821
    .line 822
    invoke-direct {v4, p0, v5}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 823
    .line 824
    .line 825
    check-cast v1, Lovu;

    .line 826
    .line 827
    invoke-static {v2, v0, v3, v1, v4}, Lfhf;->bF(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V

    .line 828
    .line 829
    .line 830
    goto :goto_7

    .line 831
    :pswitch_c
    iget-object v0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 832
    .line 833
    const/16 v1, -0x2728

    .line 834
    .line 835
    invoke-static {v1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 836
    .line 837
    .line 838
    move-result-object v1

    .line 839
    check-cast v0, Lhsn;

    .line 840
    .line 841
    iget-object v0, v0, Lhsn;->k:Lhwf;

    .line 842
    .line 843
    if-eqz v0, :cond_e

    .line 844
    .line 845
    invoke-interface {v0, v1}, Lhwf;->P(Lojj;)V

    .line 846
    .line 847
    .line 848
    :cond_e
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 849
    .line 850
    iget-object p0, p0, Lhrg;->c:Ljava/lang/Object;

    .line 851
    .line 852
    check-cast p0, Landroid/content/Context;

    .line 853
    .line 854
    check-cast v0, Llsl;

    .line 855
    .line 856
    invoke-static {p0, v0}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 857
    .line 858
    .line 859
    goto :goto_7

    .line 860
    :pswitch_d
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 861
    .line 862
    iget-object v1, p0, Lhrg;->c:Ljava/lang/Object;

    .line 863
    .line 864
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 865
    .line 866
    check-cast v0, Lhqz;

    .line 867
    .line 868
    check-cast p0, Lhrk;

    .line 869
    .line 870
    check-cast v1, Lhrj;

    .line 871
    .line 872
    invoke-virtual {p0, v0, v1}, Lhrk;->G(Lhqz;Lhrj;)V

    .line 873
    .line 874
    .line 875
    goto :goto_7

    .line 876
    :pswitch_e
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 877
    .line 878
    iget-object v1, p0, Lhrg;->c:Ljava/lang/Object;

    .line 879
    .line 880
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 881
    .line 882
    check-cast v0, Lhqy;

    .line 883
    .line 884
    check-cast p0, Lhrf;

    .line 885
    .line 886
    check-cast v1, Lhre;

    .line 887
    .line 888
    invoke-virtual {p0, v0, v1}, Lhrf;->G(Lhqy;Lhre;)V

    .line 889
    .line 890
    .line 891
    goto :goto_7

    .line 892
    :pswitch_f
    iget-object v0, p0, Lhrg;->a:Ljava/lang/Object;

    .line 893
    .line 894
    iget-object v1, p0, Lhrg;->c:Ljava/lang/Object;

    .line 895
    .line 896
    iget-object p0, p0, Lhrg;->b:Ljava/lang/Object;

    .line 897
    .line 898
    check-cast v0, Lhqz;

    .line 899
    .line 900
    check-cast p0, Lhrk;

    .line 901
    .line 902
    check-cast v1, Lhrj;

    .line 903
    .line 904
    invoke-virtual {p0, v0, v1}, Lhrk;->G(Lhqz;Lhrj;)V

    .line 905
    .line 906
    .line 907
    :cond_f
    :goto_7
    return-void

    .line 908
    nop

    .line 909
    :pswitch_data_0
    .packed-switch 0x0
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
