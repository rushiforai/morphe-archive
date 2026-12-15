.class public final Lscr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;

.field private final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;I)V
    .locals 0

    .line 1
    iput p4, p0, Lscr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lscr;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lscr;->a:Labug;

    .line 9
    .line 10
    iput-object p3, p0, Lscr;->b:Labug;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;I[C)V
    .locals 0

    .line 13
    iput p4, p0, Lscr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lscr;->a:Labug;

    iput-object p2, p0, Lscr;->c:Ljava/lang/Object;

    iput-object p3, p0, Lscr;->b:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;I[F)V
    .locals 0

    .line 14
    iput p4, p0, Lscr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lscr;->b:Labug;

    iput-object p2, p0, Lscr;->c:Ljava/lang/Object;

    iput-object p3, p0, Lscr;->a:Labug;

    return-void
.end method

.method public constructor <init>(Labug;Labug;Labug;I[[I)V
    .locals 0

    .line 15
    iput p4, p0, Lscr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lscr;->b:Labug;

    iput-object p2, p0, Lscr;->a:Labug;

    iput-object p3, p0, Lscr;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Labug;Labug;I)V
    .locals 0

    .line 16
    iput p4, p0, Lscr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lscr;->c:Ljava/lang/Object;

    iput-object p2, p0, Lscr;->b:Labug;

    iput-object p3, p0, Lscr;->a:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lscr;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lscr;->b:Labug;

    .line 7
    .line 8
    check-cast v0, Labuc;

    .line 9
    .line 10
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v1, p0, Lscr;->a:Labug;

    .line 13
    .line 14
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Labui;

    .line 17
    .line 18
    invoke-virtual {p0}, Labui;->a()Ljava/util/Set;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast v1, Labui;

    .line 23
    .line 24
    invoke-virtual {v1}, Labui;->a()Ljava/util/Set;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v0, Ljava/util/Set;

    .line 29
    .line 30
    new-instance v3, Lysr;

    .line 31
    .line 32
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-direct {v3, p0, v1, v0}, Lysr;-><init>(Ljava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 45
    .line 46
    .line 47
    return-object v3

    .line 48
    :pswitch_0
    iget-object v0, p0, Lscr;->a:Labug;

    .line 49
    .line 50
    iget-object v1, p0, Lscr;->b:Labug;

    .line 51
    .line 52
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Luch;

    .line 55
    .line 56
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast v1, Leud;

    .line 61
    .line 62
    invoke-virtual {v1}, Leud;->a()Lwrk;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v0, Lvch;

    .line 67
    .line 68
    invoke-virtual {v0}, Lvch;->a()Lvcg;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    new-instance v2, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;

    .line 73
    .line 74
    invoke-direct {v2}, Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;-><init>()V

    .line 75
    .line 76
    .line 77
    new-instance v3, Lvql;

    .line 78
    .line 79
    invoke-direct {v3, p0, v1, v0, v2}, Lvql;-><init>(Landroid/content/Context;Lwrk;Lvcg;Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;)V

    .line 80
    .line 81
    .line 82
    return-object v3

    .line 83
    :pswitch_1
    iget-object v0, p0, Lscr;->a:Labug;

    .line 84
    .line 85
    check-cast v0, Labuc;

    .line 86
    .line 87
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 88
    .line 89
    iget-object v1, p0, Lscr;->b:Labug;

    .line 90
    .line 91
    invoke-static {v1}, Labua;->a(Labug;)Labso;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v0, Lwrk;

    .line 96
    .line 97
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 98
    .line 99
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 104
    .line 105
    new-instance v3, Luyf;

    .line 106
    .line 107
    invoke-direct {v3, v1, v0, p0}, Luyf;-><init>(Labso;Lwrk;Ljava/util/concurrent/Executor;)V

    .line 108
    .line 109
    .line 110
    return-object v3

    .line 111
    :pswitch_2
    iget-object v0, p0, Lscr;->b:Labug;

    .line 112
    .line 113
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Lycf;

    .line 118
    .line 119
    iget-object v1, p0, Lscr;->a:Labug;

    .line 120
    .line 121
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    check-cast v1, Lucg;

    .line 126
    .line 127
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 128
    .line 129
    new-instance v3, Lusf;

    .line 130
    .line 131
    invoke-direct {v3, v0, v1, p0}, Lusf;-><init>(Lycf;Lucg;Lactd;)V

    .line 132
    .line 133
    .line 134
    return-object v3

    .line 135
    :pswitch_3
    iget-object v0, p0, Lscr;->a:Labug;

    .line 136
    .line 137
    iget-object v1, p0, Lscr;->b:Labug;

    .line 138
    .line 139
    check-cast v1, Luch;

    .line 140
    .line 141
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lwrk;

    .line 150
    .line 151
    sget-object v2, Lvmn;->a:Ljava/util/regex/Pattern;

    .line 152
    .line 153
    new-instance v2, Lvmm;

    .line 154
    .line 155
    invoke-direct {v2, v1}, Lvmm;-><init>(Landroid/content/Context;)V

    .line 156
    .line 157
    .line 158
    const-string v3, "mdd_pds_config"

    .line 159
    .line 160
    invoke-virtual {v2, v3}, Lvmm;->d(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    const-string v3, "LoggingState"

    .line 164
    .line 165
    invoke-static {v3, v0}, Lvki;->ag(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    invoke-virtual {v2, v3}, Lvmm;->e(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v2}, Lvmm;->a()Landroid/net/Uri;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    invoke-static {}, Lvom;->a()Lvol;

    .line 177
    .line 178
    .line 179
    move-result-object v3

    .line 180
    invoke-virtual {v3, v2}, Lvol;->e(Landroid/net/Uri;)V

    .line 181
    .line 182
    .line 183
    sget-object v2, Ltxz;->a:Ltxz;

    .line 184
    .line 185
    invoke-virtual {v3, v2}, Lvol;->d(Laayi;)V

    .line 186
    .line 187
    .line 188
    const/4 v2, 0x0

    .line 189
    invoke-virtual {v3, v2}, Lvol;->f(Z)V

    .line 190
    .line 191
    .line 192
    new-instance v2, Lvoo;

    .line 193
    .line 194
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast p0, Lucn;

    .line 201
    .line 202
    iget-object v4, p0, Lucn;->a:Ljava/lang/Object;

    .line 203
    .line 204
    invoke-direct {v2, v1, v4}, Lvoo;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 205
    .line 206
    .line 207
    const-string v1, "gms_icing_mdd_network_usage_monitor"

    .line 208
    .line 209
    invoke-static {v1, v0}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    iput-object v0, v2, Lvoo;->c:Ljava/lang/String;

    .line 214
    .line 215
    invoke-virtual {v2}, Lvoo;->b()V

    .line 216
    .line 217
    .line 218
    new-instance v0, Luda;

    .line 219
    .line 220
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v2, v0}, Lvoo;->c(Lvop;)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v2}, Lvoo;->a()Lvoq;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    invoke-virtual {v3, v0}, Lvol;->b(Lvoq;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v3}, Lvol;->a()Lvom;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 238
    .line 239
    check-cast p0, Lvon;

    .line 240
    .line 241
    invoke-virtual {p0, v0}, Lvon;->a(Lvom;)Lvow;

    .line 242
    .line 243
    .line 244
    move-result-object v3

    .line 245
    if-nez v3, :cond_0

    .line 246
    .line 247
    new-instance p0, Ljava/lang/NullPointerException;

    .line 248
    .line 249
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 250
    .line 251
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    throw p0

    .line 255
    :pswitch_4
    iget-object v0, p0, Lscr;->c:Ljava/lang/Object;

    .line 256
    .line 257
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    check-cast v0, Lvow;

    .line 262
    .line 263
    iget-object v1, p0, Lscr;->a:Labug;

    .line 264
    .line 265
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v1

    .line 269
    check-cast v1, Lucg;

    .line 270
    .line 271
    iget-object p0, p0, Lscr;->b:Labug;

    .line 272
    .line 273
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    check-cast p0, Ljava/util/concurrent/Executor;

    .line 278
    .line 279
    new-instance v3, Ludb;

    .line 280
    .line 281
    sget-object v2, Lwrx;->a:Ljava/util/Random;

    .line 282
    .line 283
    invoke-direct {v3, v0, v1, p0}, Ludb;-><init>(Lvow;Lucg;Ljava/util/concurrent/Executor;)V

    .line 284
    .line 285
    .line 286
    return-object v3

    .line 287
    :pswitch_5
    iget-object v0, p0, Lscr;->b:Labug;

    .line 288
    .line 289
    check-cast v0, Lsyd;

    .line 290
    .line 291
    invoke-virtual {v0}, Lsyd;->a()Llhc;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    iget-object v1, p0, Lscr;->c:Ljava/lang/Object;

    .line 296
    .line 297
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    check-cast v1, Ltea;

    .line 302
    .line 303
    iget-object p0, p0, Lscr;->a:Labug;

    .line 304
    .line 305
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    check-cast p0, Ltas;

    .line 310
    .line 311
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    iget-object v2, v2, Lnqa;->b:Lycf;

    .line 316
    .line 317
    new-instance v3, Ltbk;

    .line 318
    .line 319
    invoke-direct {v3, v0, v1, p0, v2}, Ltbk;-><init>(Llhc;Ltea;Ltas;Lycf;)V

    .line 320
    .line 321
    .line 322
    return-object v3

    .line 323
    :pswitch_6
    iget-object v0, p0, Lscr;->b:Labug;

    .line 324
    .line 325
    check-cast v0, Luch;

    .line 326
    .line 327
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    iget-object v1, p0, Lscr;->c:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast v1, Labuc;

    .line 334
    .line 335
    iget-object v1, v1, Labuc;->a:Ljava/lang/Object;

    .line 336
    .line 337
    check-cast v1, Llhc;

    .line 338
    .line 339
    iget-object p0, p0, Lscr;->a:Labug;

    .line 340
    .line 341
    check-cast p0, Labuc;

    .line 342
    .line 343
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Llhc;

    .line 346
    .line 347
    const-string v2, "capabilitiesFactory"

    .line 348
    .line 349
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    const-string v2, "factory"

    .line 353
    .line 354
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    sget-object v2, Lszc;->a:Lszc;

    .line 358
    .line 359
    sget-object v2, Lesx;->a:Lesx;

    .line 360
    .line 361
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    const-string v3, "builder"

    .line 366
    .line 367
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 371
    .line 372
    .line 373
    move-result-object v2

    .line 374
    const-string v3, "build(...)"

    .line 375
    .line 376
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    check-cast v2, Lesx;

    .line 380
    .line 381
    invoke-static {v2}, Lvki;->aW(Lesx;)Lszc;

    .line 382
    .line 383
    .line 384
    move-result-object v2

    .line 385
    invoke-virtual {v1, v2}, Llhc;->Q(Lszc;)Ltjz;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    invoke-virtual {p0, v0, v1}, Llhc;->P(Landroid/content/Context;Ltjz;)Ltay;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    return-object v3

    .line 394
    :pswitch_7
    iget-object v0, p0, Lscr;->c:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast v0, Labuc;

    .line 397
    .line 398
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 399
    .line 400
    iget-object v1, p0, Lscr;->a:Labug;

    .line 401
    .line 402
    check-cast v0, Llhc;

    .line 403
    .line 404
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 405
    .line 406
    .line 407
    move-result-object v1

    .line 408
    check-cast v1, Ljava/util/concurrent/Executor;

    .line 409
    .line 410
    iget-object p0, p0, Lscr;->b:Labug;

    .line 411
    .line 412
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    check-cast p0, Luci;

    .line 417
    .line 418
    new-instance v3, Lsqi;

    .line 419
    .line 420
    invoke-direct {v3, v0, v1, p0}, Lsqi;-><init>(Llhc;Ljava/util/concurrent/Executor;Luci;)V

    .line 421
    .line 422
    .line 423
    return-object v3

    .line 424
    :pswitch_8
    iget-object v0, p0, Lscr;->c:Ljava/lang/Object;

    .line 425
    .line 426
    check-cast v0, Luch;

    .line 427
    .line 428
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    iget-object v1, p0, Lscr;->b:Labug;

    .line 433
    .line 434
    check-cast v1, Lspb;

    .line 435
    .line 436
    invoke-virtual {v1}, Lspb;->a()Lspa;

    .line 437
    .line 438
    .line 439
    move-result-object v1

    .line 440
    iget-object p0, p0, Lscr;->a:Labug;

    .line 441
    .line 442
    check-cast p0, Leue;

    .line 443
    .line 444
    invoke-virtual {p0}, Leue;->a()Lj$/util/Optional;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    invoke-static {}, Lnqj;->a()Lycf;

    .line 449
    .line 450
    .line 451
    move-result-object v2

    .line 452
    new-instance v3, Lspd;

    .line 453
    .line 454
    sget-object v4, Labmw;->a:Labmw;

    .line 455
    .line 456
    sget-object v5, Lnzx;->a:Lxhg;

    .line 457
    .line 458
    new-instance v5, Lnzv;

    .line 459
    .line 460
    const-string v6, "smart_dictation_corrections"

    .line 461
    .line 462
    const-string v7, "shared/CorrectionsDataProtoStore.pb"

    .line 463
    .line 464
    invoke-direct {v5, v0, v6, v7, v4}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v5, v1}, Lnzv;->a(Lbsj;)V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v5, v2}, Lnzv;->b(Ljava/util/concurrent/Executor;)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v5}, Lnzv;->c()Lluk;

    .line 474
    .line 475
    .line 476
    move-result-object v0

    .line 477
    invoke-direct {v3, v0, p0, v2}, Lspd;-><init>(Lluk;Lj$/util/Optional;Ljava/util/concurrent/Executor;)V

    .line 478
    .line 479
    .line 480
    return-object v3

    .line 481
    :pswitch_9
    iget-object v0, p0, Lscr;->a:Labug;

    .line 482
    .line 483
    iget-object v1, p0, Lscr;->c:Ljava/lang/Object;

    .line 484
    .line 485
    iget-object p0, p0, Lscr;->b:Labug;

    .line 486
    .line 487
    check-cast p0, Luch;

    .line 488
    .line 489
    invoke-virtual {p0}, Luch;->a()Landroid/content/Context;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v1

    .line 497
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    invoke-static {}, Lppx;->a()Lqhw;

    .line 502
    .line 503
    .line 504
    move-result-object v2

    .line 505
    new-instance v3, Lsoj;

    .line 506
    .line 507
    check-cast v1, Lsok;

    .line 508
    .line 509
    check-cast v0, Lsom;

    .line 510
    .line 511
    invoke-direct {v3, p0, v1, v0, v2}, Lsoj;-><init>(Landroid/content/Context;Lsok;Lsom;Lqhw;)V

    .line 512
    .line 513
    .line 514
    return-object v3

    .line 515
    :pswitch_a
    iget-object v0, p0, Lscr;->a:Labug;

    .line 516
    .line 517
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    move-result-object v0

    .line 521
    check-cast v0, Ltdy;

    .line 522
    .line 523
    iget-object v1, p0, Lscr;->b:Labug;

    .line 524
    .line 525
    iget-object p0, p0, Lscr;->c:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast p0, Ltjj;

    .line 528
    .line 529
    invoke-virtual {p0}, Ltjj;->a()Lvon;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    invoke-interface {v1}, Labug;->get()Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v1

    .line 537
    check-cast v1, Lwcx;

    .line 538
    .line 539
    new-instance v3, Lsoa;

    .line 540
    .line 541
    invoke-direct {v3, v0, p0, v1}, Lsoa;-><init>(Ltdy;Lvon;Lwcx;)V

    .line 542
    .line 543
    .line 544
    goto :goto_0

    .line 545
    :pswitch_b
    iget-object v0, p0, Lscr;->c:Ljava/lang/Object;

    .line 546
    .line 547
    check-cast v0, Luch;

    .line 548
    .line 549
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 550
    .line 551
    .line 552
    move-result-object v1

    .line 553
    invoke-static {}, Lfad;->a()Lgkj;

    .line 554
    .line 555
    .line 556
    move-result-object v2

    .line 557
    sget-object v3, Lhbr;->b:Lhbr;

    .line 558
    .line 559
    invoke-static {v3}, Lzws;->l(Ljava/lang/Object;)V

    .line 560
    .line 561
    .line 562
    iget-object v0, p0, Lscr;->a:Labug;

    .line 563
    .line 564
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    move-object v4, v0

    .line 569
    check-cast v4, Ljava/util/Random;

    .line 570
    .line 571
    iget-object v5, p0, Lscr;->b:Labug;

    .line 572
    .line 573
    invoke-static {}, Lppx;->a()Lqhw;

    .line 574
    .line 575
    .line 576
    move-result-object v6

    .line 577
    new-instance v0, Lgje;

    .line 578
    .line 579
    invoke-direct/range {v0 .. v6}, Lgje;-><init>(Landroid/content/Context;Lgkj;Lhbr;Ljava/util/Random;Lactd;Lqhw;)V

    .line 580
    .line 581
    .line 582
    move-object v3, v0

    .line 583
    goto :goto_0

    .line 584
    :pswitch_c
    iget-object v0, p0, Lscr;->c:Ljava/lang/Object;

    .line 585
    .line 586
    check-cast v0, Leue;

    .line 587
    .line 588
    invoke-virtual {v0}, Leue;->a()Lj$/util/Optional;

    .line 589
    .line 590
    .line 591
    move-result-object v0

    .line 592
    iget-object v1, p0, Lscr;->a:Labug;

    .line 593
    .line 594
    check-cast v1, Leue;

    .line 595
    .line 596
    invoke-virtual {v1}, Leue;->a()Lj$/util/Optional;

    .line 597
    .line 598
    .line 599
    move-result-object v1

    .line 600
    iget-object p0, p0, Lscr;->b:Labug;

    .line 601
    .line 602
    check-cast p0, Labuc;

    .line 603
    .line 604
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 605
    .line 606
    check-cast p0, Lj$/util/Optional;

    .line 607
    .line 608
    new-instance v3, Lscq;

    .line 609
    .line 610
    const-string v2, "trainingcache_stub.db"

    .line 611
    .line 612
    invoke-virtual {v0, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    check-cast v0, Ljava/lang/String;

    .line 617
    .line 618
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 619
    .line 620
    .line 621
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 622
    .line 623
    .line 624
    move-result-object v1

    .line 625
    check-cast v1, Ljava/util/Set;

    .line 626
    .line 627
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 628
    .line 629
    .line 630
    move-result-object v1

    .line 631
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 632
    .line 633
    .line 634
    move-result-object v1

    .line 635
    sget-object v2, Lxed;->a:Lwyx;

    .line 636
    .line 637
    invoke-virtual {v1, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 638
    .line 639
    .line 640
    move-result-object v1

    .line 641
    check-cast v1, Lwyx;

    .line 642
    .line 643
    const/4 v2, 0x0

    .line 644
    invoke-virtual {p0, v2}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object p0

    .line 648
    check-cast p0, Lscv;

    .line 649
    .line 650
    invoke-direct {v3, v0, v1, p0}, Lscq;-><init>(Ljava/lang/String;Lwyx;Lscv;)V

    .line 651
    .line 652
    .line 653
    :cond_0
    :goto_0
    return-object v3

    .line 654
    nop

    :pswitch_data_0
    .packed-switch 0x0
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
