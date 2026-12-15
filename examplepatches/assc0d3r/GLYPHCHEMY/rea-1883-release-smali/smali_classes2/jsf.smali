.class public final synthetic Ljsf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILj$/time/Instant;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljsf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Ljsf;->a:I

    .line 7
    .line 8
    iput-object p2, p0, Ljsf;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 11
    iput p3, p0, Ljsf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljsf;->b:Ljava/lang/Object;

    iput p2, p0, Ljsf;->a:I

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Ljsf;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Lkzj;

    .line 11
    .line 12
    iget-object p1, p1, Lkzj;->b:Laaxu;

    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x3

    .line 19
    if-eqz v0, :cond_4

    .line 20
    .line 21
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lstu;

    .line 24
    .line 25
    iget-object p0, p0, Lstu;->e:Ltea;

    .line 26
    .line 27
    const/16 p1, 0xa

    .line 28
    .line 29
    invoke-interface {p0, p1}, Ltea;->I(I)V

    .line 30
    .line 31
    .line 32
    new-instance v4, Lstd;

    .line 33
    .line 34
    sget-object p0, Lxed;->a:Lwyx;

    .line 35
    .line 36
    sget-object p1, Lstu;->b:Lssw;

    .line 37
    .line 38
    invoke-direct {v4, v1, p0, p1}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 39
    .line 40
    .line 41
    return-object v4

    .line 42
    :pswitch_0
    check-cast p1, Lwyx;

    .line 43
    .line 44
    iget-object v0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 45
    .line 46
    new-array v1, v1, [Lj$/util/stream/Stream;

    .line 47
    .line 48
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    aput-object v0, v1, v3

    .line 53
    .line 54
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    aput-object p1, v1, v2

    .line 59
    .line 60
    invoke-static {v1}, Lxlq;->b([Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    iget p0, p0, Ljsf;->a:I

    .line 65
    .line 66
    int-to-long v0, p0

    .line 67
    invoke-interface {p1, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 72
    .line 73
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    move-object v4, p0

    .line 78
    check-cast v4, Lwyx;

    .line 79
    .line 80
    return-object v4

    .line 81
    :pswitch_1
    check-cast p1, Lwyx;

    .line 82
    .line 83
    iget-object v0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 84
    .line 85
    sget-object v1, Lnva;->a:Lxhg;

    .line 86
    .line 87
    move-object v1, v0

    .line 88
    check-cast v1, Lwyx;

    .line 89
    .line 90
    invoke-virtual {v1}, Lwyx;->size()I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    invoke-static {v3, v1}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    invoke-interface {v1}, Lj$/util/stream/IntStream;->boxed()Lj$/util/stream/Stream;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    new-instance v2, Lmon;

    .line 106
    .line 107
    const/16 v3, 0x9

    .line 108
    .line 109
    invoke-direct {v2, v0, v3}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    invoke-static {}, Lj$/util/function/Function$-CC;->identity()Ljava/util/function/Function;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    invoke-static {v2, v0}, Lwwd;->a(Ljava/util/function/Function;Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-interface {v1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lwze;

    .line 125
    .line 126
    new-instance v1, Lkbt;

    .line 127
    .line 128
    const/4 v2, 0x7

    .line 129
    invoke-direct {v1, v0, v2}, Lkbt;-><init>(Ljava/lang/Object;I)V

    .line 130
    .line 131
    .line 132
    invoke-static {v1, p1}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-static {p1}, Lnva;->l(Lwyx;)Lwyx;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    new-instance v0, Lmrx;

    .line 145
    .line 146
    const/16 v1, 0x11

    .line 147
    .line 148
    invoke-direct {v0, v1}, Lmrx;-><init>(I)V

    .line 149
    .line 150
    .line 151
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    iget p0, p0, Ljsf;->a:I

    .line 160
    .line 161
    int-to-long v0, p0

    .line 162
    invoke-interface {p1, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 167
    .line 168
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    move-object v4, p0

    .line 173
    check-cast v4, Lwyx;

    .line 174
    .line 175
    return-object v4

    .line 176
    :pswitch_2
    check-cast p1, Landroid/view/View;

    .line 177
    .line 178
    sget v0, Lner;->y:I

    .line 179
    .line 180
    new-instance v0, Lneq;

    .line 181
    .line 182
    invoke-direct {v0}, Lneq;-><init>()V

    .line 183
    .line 184
    .line 185
    iput-object p1, v0, Lneq;->a:Landroid/view/View;

    .line 186
    .line 187
    new-instance p1, Lkka;

    .line 188
    .line 189
    const/16 v2, 0x14

    .line 190
    .line 191
    invoke-direct {p1, v2}, Lkka;-><init>(I)V

    .line 192
    .line 193
    .line 194
    iput-object p1, v0, Lneq;->c:Lwqz;

    .line 195
    .line 196
    iget p1, p0, Ljsf;->a:I

    .line 197
    .line 198
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 199
    .line 200
    new-instance v2, Lnrn;

    .line 201
    .line 202
    check-cast p0, Lnrt;

    .line 203
    .line 204
    invoke-direct {v2, p0, p1, v1}, Lnrn;-><init>(Lnrt;II)V

    .line 205
    .line 206
    .line 207
    iput-object v2, v0, Lneq;->d:Ljava/util/function/BiConsumer;

    .line 208
    .line 209
    iget-object p0, p0, Lnrt;->p:Lnyp;

    .line 210
    .line 211
    iput-object p0, v0, Lneq;->g:Lnyp;

    .line 212
    .line 213
    sget-object p0, Lduk;->b:Lduk;

    .line 214
    .line 215
    invoke-virtual {v0, p0}, Lneq;->b(Lduk;)V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v0}, Lneq;->a()Lner;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    return-object v4

    .line 223
    :pswitch_3
    check-cast p1, Landroid/view/View;

    .line 224
    .line 225
    new-instance v4, Lnxk;

    .line 226
    .line 227
    new-instance v0, Lkka;

    .line 228
    .line 229
    const/16 v1, 0x12

    .line 230
    .line 231
    invoke-direct {v0, v1}, Lkka;-><init>(I)V

    .line 232
    .line 233
    .line 234
    iget v1, p0, Ljsf;->a:I

    .line 235
    .line 236
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 237
    .line 238
    new-instance v3, Lnrn;

    .line 239
    .line 240
    check-cast p0, Lnrt;

    .line 241
    .line 242
    invoke-direct {v3, p0, v1, v2}, Lnrn;-><init>(Lnrt;II)V

    .line 243
    .line 244
    .line 245
    sget-object p0, Lduk;->b:Lduk;

    .line 246
    .line 247
    invoke-direct {v4, p1, v0, v3, p0}, Lnxk;-><init>(Landroid/view/View;Lwqz;Ljava/util/function/BiConsumer;Lduk;)V

    .line 248
    .line 249
    .line 250
    return-object v4

    .line 251
    :pswitch_4
    check-cast p1, Landroid/view/View;

    .line 252
    .line 253
    sget v0, Lner;->y:I

    .line 254
    .line 255
    new-instance v0, Lneq;

    .line 256
    .line 257
    invoke-direct {v0}, Lneq;-><init>()V

    .line 258
    .line 259
    .line 260
    iput-object p1, v0, Lneq;->a:Landroid/view/View;

    .line 261
    .line 262
    new-instance p1, Lkka;

    .line 263
    .line 264
    const/16 v1, 0x13

    .line 265
    .line 266
    invoke-direct {p1, v1}, Lkka;-><init>(I)V

    .line 267
    .line 268
    .line 269
    iput-object p1, v0, Lneq;->c:Lwqz;

    .line 270
    .line 271
    iget p1, p0, Ljsf;->a:I

    .line 272
    .line 273
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 274
    .line 275
    new-instance v1, Lnrn;

    .line 276
    .line 277
    check-cast p0, Lnrt;

    .line 278
    .line 279
    invoke-direct {v1, p0, p1, v3}, Lnrn;-><init>(Lnrt;II)V

    .line 280
    .line 281
    .line 282
    iput-object v1, v0, Lneq;->d:Ljava/util/function/BiConsumer;

    .line 283
    .line 284
    iget-object p0, p0, Lnrt;->p:Lnyp;

    .line 285
    .line 286
    iput-object p0, v0, Lneq;->g:Lnyp;

    .line 287
    .line 288
    sget-object p0, Lduk;->b:Lduk;

    .line 289
    .line 290
    invoke-virtual {v0, p0}, Lneq;->b(Lduk;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v0}, Lneq;->a()Lner;

    .line 294
    .line 295
    .line 296
    move-result-object v4

    .line 297
    return-object v4

    .line 298
    :pswitch_5
    check-cast p1, Lsft;

    .line 299
    .line 300
    if-eqz p1, :cond_0

    .line 301
    .line 302
    iget-object v0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 303
    .line 304
    iget p0, p0, Ljsf;->a:I

    .line 305
    .line 306
    check-cast v0, Lj$/time/Instant;

    .line 307
    .line 308
    invoke-virtual {p1, p0, v0}, Lsft;->a(ILj$/time/Instant;)I

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    :cond_0
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 313
    .line 314
    .line 315
    move-result-object v4

    .line 316
    return-object v4

    .line 317
    :pswitch_6
    check-cast p1, Ljava/io/IOException;

    .line 318
    .line 319
    sget-object p1, Lxxt;->d:Lxxt;

    .line 320
    .line 321
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 322
    .line 323
    .line 324
    move-result-object p1

    .line 325
    iget v0, p0, Ljsf;->a:I

    .line 326
    .line 327
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 328
    .line 329
    sget-object v1, Lwpr;->a:Lwpr;

    .line 330
    .line 331
    check-cast p0, Lmaw;

    .line 332
    .line 333
    invoke-virtual {p0, v0, p1, v1}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 334
    .line 335
    .line 336
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 337
    .line 338
    const/16 p1, 0x8

    .line 339
    .line 340
    const-string v0, "IOException"

    .line 341
    .line 342
    invoke-direct {p0, p1, v0, v4, v4}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 343
    .line 344
    .line 345
    goto :goto_0

    .line 346
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 347
    .line 348
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 349
    .line 350
    .line 351
    move-result p1

    .line 352
    iget v0, p0, Ljsf;->a:I

    .line 353
    .line 354
    iget-object p0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 355
    .line 356
    if-eqz p1, :cond_1

    .line 357
    .line 358
    sget-object p1, Lwpr;->a:Lwpr;

    .line 359
    .line 360
    check-cast p0, Lmaw;

    .line 361
    .line 362
    invoke-virtual {p0, v0, p1, p1}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 363
    .line 364
    .line 365
    sget-object v4, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 366
    .line 367
    return-object v4

    .line 368
    :cond_1
    sget-object p1, Lxxt;->c:Lxxt;

    .line 369
    .line 370
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 371
    .line 372
    .line 373
    move-result-object p1

    .line 374
    sget-object v1, Lwpr;->a:Lwpr;

    .line 375
    .line 376
    check-cast p0, Lmaw;

    .line 377
    .line 378
    invoke-virtual {p0, v0, p1, v1}, Lmaw;->n(ILwrk;Lwrk;)V

    .line 379
    .line 380
    .line 381
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 382
    .line 383
    const/16 p1, 0x61a9

    .line 384
    .line 385
    const-string v0, "Error occurs when deleting output directory!"

    .line 386
    .line 387
    invoke-direct {p0, p1, v0, v4, v4}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 388
    .line 389
    .line 390
    :goto_0
    move-object v4, p0

    .line 391
    return-object v4

    .line 392
    :pswitch_8
    iget-object v0, p0, Ljsf;->b:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast v0, Lkgo;

    .line 395
    .line 396
    iget-object v1, v0, Lkgo;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 397
    .line 398
    move-object v4, p1

    .line 399
    check-cast v4, Luhz;

    .line 400
    .line 401
    invoke-virtual {v1, v4}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    iget-object p1, v0, Lkgo;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 405
    .line 406
    iget p0, p0, Ljsf;->a:I

    .line 407
    .line 408
    invoke-virtual {p1, p0}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 409
    .line 410
    .line 411
    return-object v4

    .line 412
    :pswitch_9
    iget-object p1, p0, Ljsf;->b:Ljava/lang/Object;

    .line 413
    .line 414
    check-cast p1, Ljuf;

    .line 415
    .line 416
    iget-object p1, p1, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 417
    .line 418
    invoke-virtual {p1}, Lcql;->a()I

    .line 419
    .line 420
    .line 421
    move-result p1

    .line 422
    iget p0, p0, Ljsf;->a:I

    .line 423
    .line 424
    if-ne p1, p0, :cond_2

    .line 425
    .line 426
    sget-object v4, Lduk;->b:Lduk;

    .line 427
    .line 428
    return-object v4

    .line 429
    :cond_2
    sget-object v4, Lduk;->d:Lduk;

    .line 430
    .line 431
    return-object v4

    .line 432
    :pswitch_a
    check-cast p1, Ltwi;

    .line 433
    .line 434
    iget-object v1, p0, Ljsf;->b:Ljava/lang/Object;

    .line 435
    .line 436
    if-eqz p1, :cond_6

    .line 437
    .line 438
    iget p0, p0, Ljsf;->a:I

    .line 439
    .line 440
    iget v0, p1, Ltwi;->f:I

    .line 441
    .line 442
    if-ne v0, p0, :cond_6

    .line 443
    .line 444
    :try_start_0
    move-object v0, v1

    .line 445
    check-cast v0, Lgaf;

    .line 446
    .line 447
    invoke-virtual {v0, p1}, Lgaf;->c(Ltwi;)Luhz;

    .line 448
    .line 449
    .line 450
    move-result-object v4
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 451
    return-object v4

    .line 452
    :catch_0
    move-exception v0

    .line 453
    move-object p1, v0

    .line 454
    sget-object v0, Lgaf;->a:Lxhg;

    .line 455
    .line 456
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v0

    .line 460
    check-cast v0, Lxhd;

    .line 461
    .line 462
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 463
    .line 464
    .line 465
    move-result-object p1

    .line 466
    check-cast p1, Lxhd;

    .line 467
    .line 468
    const/16 v0, 0x2b6

    .line 469
    .line 470
    const-string v2, "MddSuperpacks.java"

    .line 471
    .line 472
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 473
    .line 474
    const-string v5, "getSuperpackManifest"

    .line 475
    .line 476
    invoke-interface {p1, v3, v5, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 477
    .line 478
    .line 479
    move-result-object p1

    .line 480
    check-cast p1, Lxhd;

    .line 481
    .line 482
    check-cast v1, Lgaf;

    .line 483
    .line 484
    iget-object v0, v1, Lgaf;->c:Lfzt;

    .line 485
    .line 486
    const-string v1, "Failed to parse manifest for %s v%d"

    .line 487
    .line 488
    iget-object v0, v0, Lfzt;->a:Ljava/lang/String;

    .line 489
    .line 490
    invoke-interface {p1, v1, v0, p0}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 491
    .line 492
    .line 493
    goto :goto_2

    .line 494
    :pswitch_b
    iget-object p1, p0, Ljsf;->b:Ljava/lang/Object;

    .line 495
    .line 496
    check-cast p1, Ljso;

    .line 497
    .line 498
    iget-object p1, p1, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 499
    .line 500
    invoke-virtual {p1}, Lcql;->a()I

    .line 501
    .line 502
    .line 503
    move-result p1

    .line 504
    iget p0, p0, Ljsf;->a:I

    .line 505
    .line 506
    if-ne p1, p0, :cond_3

    .line 507
    .line 508
    sget-object v4, Lduk;->b:Lduk;

    .line 509
    .line 510
    goto :goto_2

    .line 511
    :cond_3
    sget-object v4, Lduk;->d:Lduk;

    .line 512
    .line 513
    goto :goto_2

    .line 514
    :cond_4
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    move-object v4, v0

    .line 519
    check-cast v4, Ljava/lang/String;

    .line 520
    .line 521
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 522
    .line 523
    .line 524
    move-result v0

    .line 525
    if-le v0, v2, :cond_5

    .line 526
    .line 527
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 528
    .line 529
    .line 530
    move-result v0

    .line 531
    invoke-interface {p1, v2, v0}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 532
    .line 533
    .line 534
    move-result-object p1

    .line 535
    goto :goto_1

    .line 536
    :cond_5
    sget-object p1, Lxed;->a:Lwyx;

    .line 537
    .line 538
    :goto_1
    move-object v6, p1

    .line 539
    iget p0, p0, Ljsf;->a:I

    .line 540
    .line 541
    invoke-static {v4, p0}, Lswa;->g(Ljava/lang/String;I)Ljava/lang/String;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    sget-object p1, Labhy;->o:Labhy;

    .line 546
    .line 547
    invoke-static {p0, p1}, Lswj;->e(Ljava/lang/String;Labhy;)Lwoh;

    .line 548
    .line 549
    .line 550
    move-result-object p0

    .line 551
    const/4 v8, 0x0

    .line 552
    const/4 v9, 0x0

    .line 553
    const-string v5, ""

    .line 554
    .line 555
    const/4 v7, 0x6

    .line 556
    invoke-static/range {v4 .. v9}, Lstu;->b(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;IZZ)Lwoh;

    .line 557
    .line 558
    .line 559
    move-result-object p1

    .line 560
    invoke-static {p0, p1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 561
    .line 562
    .line 563
    move-result-object p0

    .line 564
    sget-object p1, Lkzp;->a:Lkzp;

    .line 565
    .line 566
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 567
    .line 568
    .line 569
    move-result-object p1

    .line 570
    invoke-virtual {p1}, Laawz;->O()V

    .line 571
    .line 572
    .line 573
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 574
    .line 575
    check-cast v0, Lkzp;

    .line 576
    .line 577
    const/4 v2, 0x6

    .line 578
    invoke-static {v2}, La;->aq(I)I

    .line 579
    .line 580
    .line 581
    move-result v2

    .line 582
    iput v2, v0, Lkzp;->b:I

    .line 583
    .line 584
    invoke-virtual {p1}, Laawz;->O()V

    .line 585
    .line 586
    .line 587
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 588
    .line 589
    check-cast v0, Lkzp;

    .line 590
    .line 591
    iput-boolean v3, v0, Lkzp;->c:Z

    .line 592
    .line 593
    invoke-virtual {p1}, Laawz;->O()V

    .line 594
    .line 595
    .line 596
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 597
    .line 598
    check-cast v0, Lkzp;

    .line 599
    .line 600
    iput-boolean v3, v0, Lkzp;->d:Z

    .line 601
    .line 602
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 603
    .line 604
    .line 605
    move-result-object p1

    .line 606
    check-cast p1, Lkzp;

    .line 607
    .line 608
    new-instance v4, Lstd;

    .line 609
    .line 610
    new-instance v0, Lssw;

    .line 611
    .line 612
    invoke-direct {v0, p1}, Lssw;-><init>(Lkzp;)V

    .line 613
    .line 614
    .line 615
    invoke-direct {v4, v1, p0, v0}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 616
    .line 617
    .line 618
    :cond_6
    :goto_2
    return-object v4

    .line 619
    :pswitch_data_0
    .packed-switch 0x0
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
