.class public final Lsrr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;


# direct methods
.method public constructor <init>(Labug;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsrr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsrr;->a:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lsrr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const-string v2, "factory"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 11
    .line 12
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Laalh;

    .line 17
    .line 18
    const-string v0, "channelProvider"

    .line 19
    .line 20
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    new-instance v0, Lacca;

    .line 24
    .line 25
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 26
    .line 27
    .line 28
    sget-object v2, Lacca;->c:Lacbr;

    .line 29
    .line 30
    sget v4, Lacbv;->d:I

    .line 31
    .line 32
    new-instance v4, Lacbq;

    .line 33
    .line 34
    const-string v5, "X-Goog-Api-Key"

    .line 35
    .line 36
    invoke-direct {v4, v5, v2}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 37
    .line 38
    .line 39
    const-string v5, "AIzaSyDbHU30I-v5OpOJm1-uff09-NJbd6I8InU"

    .line 40
    .line 41
    invoke-virtual {v0, v4, v5}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    new-instance v4, Lacbq;

    .line 45
    .line 46
    const-string v5, "X-Android-Package"

    .line 47
    .line 48
    invoke-direct {v4, v5, v2}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 49
    .line 50
    .line 51
    const-string v5, "com.google.android.googlequicksearchbox"

    .line 52
    .line 53
    invoke-virtual {v0, v4, v5}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    new-instance v4, Lacbq;

    .line 57
    .line 58
    const-string v5, "X-Android-Cert"

    .line 59
    .line 60
    invoke-direct {v4, v5, v2}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 61
    .line 62
    .line 63
    const-string v2, "58E1C4133F7441EC3D2C270270A14802DA47BA0E"

    .line 64
    .line 65
    invoke-virtual {v0, v4, v2}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    sget-object v2, Labjw;->b:Labjw;

    .line 69
    .line 70
    invoke-virtual {p0, v2}, Laalh;->a(Lyva;)Labza;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    new-array v1, v1, [Labzc;

    .line 75
    .line 76
    new-instance v2, Lthy;

    .line 77
    .line 78
    invoke-direct {v2, v0}, Lthy;-><init>(Lacca;)V

    .line 79
    .line 80
    .line 81
    const/4 v0, 0x0

    .line 82
    aput-object v2, v1, v0

    .line 83
    .line 84
    invoke-static {p0, v1}, Lzwz;->v(Labza;[Labzc;)Labza;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    new-instance v0, Labjq;

    .line 89
    .line 90
    sget-object v1, Labyz;->a:Labyz;

    .line 91
    .line 92
    const-string v2, "DEFAULT"

    .line 93
    .line 94
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-direct {v0, p0, v1}, Labjq;-><init>(Labza;Labyz;)V

    .line 98
    .line 99
    .line 100
    sget-object p0, Lyvh;->a:Labyy;

    .line 101
    .line 102
    new-instance v1, Lyvh;

    .line 103
    .line 104
    invoke-direct {v1, v3}, Lyvh;-><init>([B)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0, p0, v1}, Lacrs;->h(Labyy;Ljava/lang/Object;)Lacrs;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    move-object v0, p0

    .line 112
    check-cast v0, Labjq;

    .line 113
    .line 114
    return-object v0

    .line 115
    :pswitch_0
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 116
    .line 117
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    check-cast p0, Lsow;

    .line 122
    .line 123
    new-instance v0, Ltgt;

    .line 124
    .line 125
    invoke-direct {v0, p0}, Ltgt;-><init>(Lsow;)V

    .line 126
    .line 127
    .line 128
    return-object v0

    .line 129
    :pswitch_1
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 130
    .line 131
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    check-cast p0, Ladci;

    .line 136
    .line 137
    new-instance v0, Ltgq;

    .line 138
    .line 139
    invoke-direct {v0, p0}, Ltgq;-><init>(Ladci;)V

    .line 140
    .line 141
    .line 142
    return-object v0

    .line 143
    :pswitch_2
    sget v0, Lqht;->a:I

    .line 144
    .line 145
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 146
    .line 147
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    check-cast v0, Lqhw;

    .line 152
    .line 153
    const-string v1, "get(...)"

    .line 154
    .line 155
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    if-eqz v0, :cond_0

    .line 159
    .line 160
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 161
    .line 162
    check-cast p0, Ltjj;

    .line 163
    .line 164
    invoke-virtual {p0}, Ltjj;->a()Lvon;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    new-instance v1, Lteq;

    .line 169
    .line 170
    invoke-direct {v1, v0, p0}, Lteq;-><init>(Lqhw;Lvon;)V

    .line 171
    .line 172
    .line 173
    move-object v0, v1

    .line 174
    return-object v0

    .line 175
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 176
    .line 177
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 178
    .line 179
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    throw p0

    .line 183
    :pswitch_3
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 184
    .line 185
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Ltdz;

    .line 190
    .line 191
    new-instance v0, Lsl;

    .line 192
    .line 193
    invoke-direct {v0, p0, v3}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 194
    .line 195
    .line 196
    return-object v0

    .line 197
    :pswitch_4
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 198
    .line 199
    check-cast p0, Luch;

    .line 200
    .line 201
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    invoke-static {}, Lnqj;->c()Lycf;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    new-instance v2, Limy;

    .line 210
    .line 211
    invoke-direct {v2, p0, v3}, Limy;-><init>(Landroid/content/Context;[B)V

    .line 212
    .line 213
    .line 214
    new-instance v3, Ltdz;

    .line 215
    .line 216
    check-cast p0, Landroid/app/Application;

    .line 217
    .line 218
    invoke-direct {v3, v0, v2, p0}, Ltdz;-><init>(Ljava/util/concurrent/ScheduledExecutorService;Limy;Landroid/app/Application;)V

    .line 219
    .line 220
    .line 221
    iget-object p0, v3, Ltdz;->b:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Lvqg;

    .line 224
    .line 225
    iput-boolean v1, p0, Lvqg;->c:Z

    .line 226
    .line 227
    move-object v0, v3

    .line 228
    return-object v0

    .line 229
    :pswitch_5
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 230
    .line 231
    check-cast p0, Ltcx;

    .line 232
    .line 233
    invoke-virtual {p0}, Ltcx;->a()Lylb;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    new-instance v0, Ltco;

    .line 238
    .line 239
    invoke-direct {v0, p0}, Ltco;-><init>(Lylb;)V

    .line 240
    .line 241
    .line 242
    return-object v0

    .line 243
    :pswitch_6
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 244
    .line 245
    check-cast p0, Ltcu;

    .line 246
    .line 247
    invoke-virtual {p0}, Ltcu;->a()Ltct;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    new-instance v0, Ltcn;

    .line 252
    .line 253
    invoke-direct {v0, p0}, Ltcn;-><init>(Ltct;)V

    .line 254
    .line 255
    .line 256
    return-object v0

    .line 257
    :pswitch_7
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 258
    .line 259
    check-cast p0, Luch;

    .line 260
    .line 261
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    new-instance v0, Luci;

    .line 266
    .line 267
    invoke-direct {v0, p0, v3}, Luci;-><init>(Landroid/content/Context;[C)V

    .line 268
    .line 269
    .line 270
    return-object v0

    .line 271
    :pswitch_8
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 272
    .line 273
    check-cast p0, Luch;

    .line 274
    .line 275
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 284
    .line 285
    sget-object v1, Lkzv;->a:Lkzv;

    .line 286
    .line 287
    sget-object v2, Lnzx;->a:Lxhg;

    .line 288
    .line 289
    new-instance v2, Lnzv;

    .line 290
    .line 291
    const-string v3, "protodatastore"

    .line 292
    .line 293
    const-string v4, "shared/edu_state.pb"

    .line 294
    .line 295
    invoke-direct {v2, p0, v3, v4, v1}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {v2, v0}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {v2}, Lnzv;->c()Lluk;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    return-object v0

    .line 306
    :pswitch_9
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 307
    .line 308
    check-cast p0, Labuc;

    .line 309
    .line 310
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 311
    .line 312
    check-cast p0, Llhc;

    .line 313
    .line 314
    new-instance v0, Luci;

    .line 315
    .line 316
    invoke-direct {v0, p0}, Luci;-><init>(Llhc;)V

    .line 317
    .line 318
    .line 319
    return-object v0

    .line 320
    :pswitch_a
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 321
    .line 322
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    check-cast p0, Lsxq;

    .line 327
    .line 328
    new-instance v0, Lsl;

    .line 329
    .line 330
    invoke-direct {v0, p0}, Lsl;-><init>(Lsxq;)V

    .line 331
    .line 332
    .line 333
    return-object v0

    .line 334
    :pswitch_b
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 335
    .line 336
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    check-cast p0, Lsxq;

    .line 341
    .line 342
    new-instance v0, Lsl;

    .line 343
    .line 344
    invoke-direct {v0, p0, v3}, Lsl;-><init>(Lsxq;[B)V

    .line 345
    .line 346
    .line 347
    return-object v0

    .line 348
    :pswitch_c
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 349
    .line 350
    check-cast p0, Labuc;

    .line 351
    .line 352
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 353
    .line 354
    check-cast p0, Lacsc;

    .line 355
    .line 356
    if-nez p0, :cond_1

    .line 357
    .line 358
    const-string v0, "delegate"

    .line 359
    .line 360
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    :cond_1
    new-instance v0, Ltkh;

    .line 364
    .line 365
    invoke-direct {v0, p0}, Ltkh;-><init>(Lacsc;)V

    .line 366
    .line 367
    .line 368
    goto :goto_0

    .line 369
    :pswitch_d
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 370
    .line 371
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    check-cast p0, Ltea;

    .line 376
    .line 377
    new-instance v0, Lswi;

    .line 378
    .line 379
    invoke-direct {v0, p0}, Lswi;-><init>(Ltea;)V

    .line 380
    .line 381
    .line 382
    goto :goto_0

    .line 383
    :pswitch_e
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 384
    .line 385
    invoke-static {}, Ltbz;->a()Lylb;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    check-cast p0, Lsss;

    .line 390
    .line 391
    invoke-virtual {p0}, Lsss;->a()Lssr;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    invoke-static {}, Lnqj;->c()Lycf;

    .line 396
    .line 397
    .line 398
    move-result-object v1

    .line 399
    new-instance v2, Lssp;

    .line 400
    .line 401
    invoke-direct {v2, v0, p0, v1}, Lssp;-><init>(Lylb;Lssr;Lycf;)V

    .line 402
    .line 403
    .line 404
    move-object v0, v2

    .line 405
    goto :goto_0

    .line 406
    :pswitch_f
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 407
    .line 408
    check-cast p0, Labuc;

    .line 409
    .line 410
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 411
    .line 412
    check-cast p0, Llhc;

    .line 413
    .line 414
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 415
    .line 416
    .line 417
    new-instance v0, Lsrg;

    .line 418
    .line 419
    const/4 v1, 0x5

    .line 420
    invoke-direct {v0, p0, v1}, Lsrg;-><init>(Llhc;I)V

    .line 421
    .line 422
    .line 423
    goto :goto_0

    .line 424
    :pswitch_10
    new-instance v0, Lsru;

    .line 425
    .line 426
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 427
    .line 428
    invoke-direct {v0, p0}, Lsru;-><init>(Lactd;)V

    .line 429
    .line 430
    .line 431
    goto :goto_0

    .line 432
    :pswitch_11
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 433
    .line 434
    check-cast p0, Labuc;

    .line 435
    .line 436
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast p0, Llhc;

    .line 439
    .line 440
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    new-instance v0, Lsrg;

    .line 444
    .line 445
    const/4 v1, 0x4

    .line 446
    invoke-direct {v0, p0, v1}, Lsrg;-><init>(Llhc;I)V

    .line 447
    .line 448
    .line 449
    goto :goto_0

    .line 450
    :pswitch_12
    new-instance v0, Lsl;

    .line 451
    .line 452
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 453
    .line 454
    invoke-direct {v0, p0, v3}, Lsl;-><init>(Ljava/lang/Object;[B)V

    .line 455
    .line 456
    .line 457
    goto :goto_0

    .line 458
    :pswitch_13
    iget-object p0, p0, Lsrr;->a:Labug;

    .line 459
    .line 460
    check-cast p0, Labuc;

    .line 461
    .line 462
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast p0, Llhc;

    .line 465
    .line 466
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 467
    .line 468
    .line 469
    new-instance v0, Lsrg;

    .line 470
    .line 471
    const/4 v1, 0x3

    .line 472
    invoke-direct {v0, p0, v1}, Lsrg;-><init>(Llhc;I)V

    .line 473
    .line 474
    .line 475
    :goto_0
    return-object v0

    .line 476
    nop

    .line 477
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
