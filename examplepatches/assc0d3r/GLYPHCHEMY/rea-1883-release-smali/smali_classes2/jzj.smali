.class public final synthetic Ljzj;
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
    iput p2, p0, Ljzj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljzj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    const-string v0, "detectedSourceLanguage"

    .line 2
    .line 3
    iget v1, p0, Ljzj;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x6

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x1

    .line 9
    const/4 v6, 0x0

    .line 10
    packed-switch v1, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    move-object v1, p1

    .line 14
    move-object p1, v1

    .line 15
    check-cast p1, Lnxc;

    .line 16
    .line 17
    invoke-virtual {p1}, Lnxc;->b()Lnst;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object p1, p1, Lnst;->a:Lozf;

    .line 22
    .line 23
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lnwi;

    .line 26
    .line 27
    iget-object p0, p0, Lnwi;->b:Landroid/content/Context;

    .line 28
    .line 29
    invoke-static {p0, p1}, Lnsx;->d(Landroid/content/Context;Lozf;)Lozf;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    return-object v3

    .line 34
    :pswitch_0
    check-cast p1, Lnxc;

    .line 35
    .line 36
    invoke-virtual {p1}, Lnxc;->d()Lnst;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iget-object p1, p1, Lnst;->a:Lozf;

    .line 41
    .line 42
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Landroid/content/Context;

    .line 45
    .line 46
    invoke-static {p0, p1}, Lnsx;->d(Landroid/content/Context;Lozf;)Lozf;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    return-object v3

    .line 51
    :pswitch_1
    check-cast p1, Lnxc;

    .line 52
    .line 53
    invoke-virtual {p1}, Lnxc;->b()Lnst;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iget-object p1, p1, Lnst;->a:Lozf;

    .line 58
    .line 59
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lnwi;

    .line 62
    .line 63
    iget-object p0, p0, Lnwi;->b:Landroid/content/Context;

    .line 64
    .line 65
    invoke-static {p0, p1}, Lnsx;->d(Landroid/content/Context;Lozf;)Lozf;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    return-object v3

    .line 70
    :pswitch_2
    check-cast p1, Landroid/view/View;

    .line 71
    .line 72
    new-instance v3, Lnxe;

    .line 73
    .line 74
    new-instance v0, Ljub;

    .line 75
    .line 76
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-direct {v0, p0, v4}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    invoke-direct {v3, p1, v0}, Lnxe;-><init>(Landroid/view/View;Ljava/util/function/BiConsumer;)V

    .line 82
    .line 83
    .line 84
    return-object v3

    .line 85
    :pswitch_3
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lnvj;

    .line 88
    .line 89
    iget-object p0, p0, Lnvj;->h:Lnoi;

    .line 90
    .line 91
    check-cast p1, Lozf;

    .line 92
    .line 93
    iget-object p0, p0, Lnoi;->b:Ljava/lang/Object;

    .line 94
    .line 95
    if-eqz p0, :cond_0

    .line 96
    .line 97
    sget-object v0, Lgyr;->M:Lgyr;

    .line 98
    .line 99
    invoke-interface {p0, v0}, Lqib;->c(Lqif;)V

    .line 100
    .line 101
    .line 102
    :cond_0
    new-instance p0, Loze;

    .line 103
    .line 104
    invoke-direct {p0, p1}, Loze;-><init>(Lozf;)V

    .line 105
    .line 106
    .line 107
    sget-object p1, Lxri;->l:Lxri;

    .line 108
    .line 109
    invoke-virtual {p0, p1}, Loze;->g(Lxri;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0}, Loze;->a()Lozf;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    sget-object p1, Lnss;->f:Lnss;

    .line 117
    .line 118
    invoke-static {p0, p1}, Lnst;->a(Lozf;Lnss;)Lnst;

    .line 119
    .line 120
    .line 121
    move-result-object v3

    .line 122
    return-object v3

    .line 123
    :pswitch_4
    check-cast p1, Lnue;

    .line 124
    .line 125
    iget-object p1, p1, Lnue;->e:Lxaf;

    .line 126
    .line 127
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 128
    .line 129
    sget-object v0, Lnva;->a:Lxhg;

    .line 130
    .line 131
    invoke-virtual {p1, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    return-object v3

    .line 140
    :pswitch_5
    check-cast p1, Lnue;

    .line 141
    .line 142
    iget-object p1, p1, Lnue;->d:Lxaf;

    .line 143
    .line 144
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 145
    .line 146
    sget-object v0, Lnva;->a:Lxhg;

    .line 147
    .line 148
    invoke-virtual {p1, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    return-object v3

    .line 157
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 158
    .line 159
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 160
    .line 161
    check-cast p0, Lntg;

    .line 162
    .line 163
    invoke-virtual {p0}, Lntg;->a()Lntb;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    return-object v3

    .line 168
    :pswitch_7
    check-cast p1, Lxaf;

    .line 169
    .line 170
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 171
    .line 172
    sget-object v0, Lnsx;->a:Lxhg;

    .line 173
    .line 174
    invoke-virtual {p1}, Lwyn;->g()Lwyx;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    invoke-virtual {p1}, Lwyx;->size()I

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    invoke-static {v6, v0}, Lj$/util/stream/IntStream$-CC;->range(II)Lj$/util/stream/IntStream;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-interface {v0}, Lj$/util/stream/IntStream;->boxed()Lj$/util/stream/Stream;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    new-instance v1, Lmon;

    .line 191
    .line 192
    const/4 v3, 0x7

    .line 193
    invoke-direct {v1, p1, v3}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 194
    .line 195
    .line 196
    invoke-static {}, Lj$/util/function/Function$-CC;->identity()Ljava/util/function/Function;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    invoke-static {v1, p1}, Lwwd;->a(Ljava/util/function/Function;Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    invoke-interface {v0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    check-cast p1, Lwze;

    .line 209
    .line 210
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    new-instance v0, Lkbt;

    .line 215
    .line 216
    invoke-direct {v0, p1, v2}, Lkbt;-><init>(Ljava/lang/Object;I)V

    .line 217
    .line 218
    .line 219
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 224
    .line 225
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    move-object v3, p0

    .line 230
    check-cast v3, Lwyx;

    .line 231
    .line 232
    return-object v3

    .line 233
    :pswitch_8
    check-cast p1, Lwyx;

    .line 234
    .line 235
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 240
    .line 241
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    new-instance v0, Lmon;

    .line 245
    .line 246
    invoke-direct {v0, p0, v2}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 258
    .line 259
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    move-object v3, p0

    .line 264
    check-cast v3, Lwyx;

    .line 265
    .line 266
    return-object v3

    .line 267
    :pswitch_9
    check-cast p1, Ljava/lang/Boolean;

    .line 268
    .line 269
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 270
    .line 271
    .line 272
    move-result p1

    .line 273
    if-nez p1, :cond_f

    .line 274
    .line 275
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 276
    .line 277
    sget-object p1, Lmaw;->a:Luey;

    .line 278
    .line 279
    const-string v0, "JobScheduler returned failure after successful run!"

    .line 280
    .line 281
    invoke-virtual {p1, v0}, Luey;->h(Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    sget-object p1, Lufj;->cL:Lufj;

    .line 285
    .line 286
    check-cast p0, Lmaw;

    .line 287
    .line 288
    iget-object p0, p0, Lmaw;->d:Llug;

    .line 289
    .line 290
    invoke-interface {p0, p1}, Llug;->e(Lufj;)V

    .line 291
    .line 292
    .line 293
    return-object v3

    .line 294
    :pswitch_a
    check-cast p1, Ljava/lang/String;

    .line 295
    .line 296
    sget-object v0, Llba;->a:Ljava/util/regex/Pattern;

    .line 297
    .line 298
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 299
    .line 300
    if-eqz p1, :cond_1

    .line 301
    .line 302
    const-string v0, "Authorization"

    .line 303
    .line 304
    const-string v1, "Bearer "

    .line 305
    .line 306
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object p1

    .line 310
    invoke-interface {p0, v0, p1}, Llbr;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    :cond_1
    invoke-interface {p0}, Llbr;->a()Llbs;

    .line 314
    .line 315
    .line 316
    move-result-object v3

    .line 317
    return-object v3

    .line 318
    :pswitch_b
    check-cast p1, Ljava/lang/String;

    .line 319
    .line 320
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast p0, Lkmb;

    .line 323
    .line 324
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 325
    .line 326
    if-eqz v0, :cond_2

    .line 327
    .line 328
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 329
    .line 330
    iget-object p0, p0, Lklq;->b:Lklo;

    .line 331
    .line 332
    iget-object p0, p0, Lkln;->d:Ljava/lang/String;

    .line 333
    .line 334
    invoke-interface {v0, p0, p1}, Lkkq;->f(Ljava/lang/String;Ljava/lang/String;)Z

    .line 335
    .line 336
    .line 337
    move-result p0

    .line 338
    if-nez p0, :cond_3

    .line 339
    .line 340
    :cond_2
    move v5, v6

    .line 341
    :cond_3
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 342
    .line 343
    .line 344
    move-result-object v3

    .line 345
    return-object v3

    .line 346
    :pswitch_c
    check-cast p1, Ljava/lang/String;

    .line 347
    .line 348
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 349
    .line 350
    check-cast p0, Lkmb;

    .line 351
    .line 352
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 353
    .line 354
    if-eqz v0, :cond_4

    .line 355
    .line 356
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 357
    .line 358
    iget-object p0, p0, Lklq;->c:Lklp;

    .line 359
    .line 360
    iget-object p0, p0, Lkln;->d:Ljava/lang/String;

    .line 361
    .line 362
    invoke-interface {v0, p1, p0}, Lkkq;->f(Ljava/lang/String;Ljava/lang/String;)Z

    .line 363
    .line 364
    .line 365
    move-result p0

    .line 366
    if-nez p0, :cond_5

    .line 367
    .line 368
    :cond_4
    move v5, v6

    .line 369
    :cond_5
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    return-object v3

    .line 374
    :pswitch_d
    check-cast p1, Lqnx;

    .line 375
    .line 376
    iget-boolean v1, p1, Lqnx;->c:Z

    .line 377
    .line 378
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 379
    .line 380
    const-string v2, "parseResponse"

    .line 381
    .line 382
    const-string v7, "com/google/android/apps/inputmethod/libs/translate/GoogleCloudTranslator"

    .line 383
    .line 384
    const-string v8, "GoogleCloudTranslator.java"

    .line 385
    .line 386
    if-nez v1, :cond_6

    .line 387
    .line 388
    sget-object v0, Lkkk;->a:Lxhg;

    .line 389
    .line 390
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    check-cast v0, Lxhd;

    .line 395
    .line 396
    iget-object v1, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 397
    .line 398
    invoke-interface {v0, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    check-cast v0, Lxhd;

    .line 403
    .line 404
    const/16 v1, 0x9b

    .line 405
    .line 406
    invoke-interface {v0, v7, v2, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    check-cast v0, Lxhd;

    .line 411
    .line 412
    iget p1, p1, Lqnx;->b:I

    .line 413
    .line 414
    const-string v1, "Translation HTTP request failed with code: %d"

    .line 415
    .line 416
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 417
    .line 418
    .line 419
    check-cast p0, Lkkk;

    .line 420
    .line 421
    iget-object p0, p0, Lkkk;->f:Lqhw;

    .line 422
    .line 423
    sget-object v0, Lklr;->g:Lklr;

    .line 424
    .line 425
    const/4 v1, 0x4

    .line 426
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 427
    .line 428
    .line 429
    move-result-object v2

    .line 430
    new-array v3, v5, [Ljava/lang/Object;

    .line 431
    .line 432
    aput-object v2, v3, v6

    .line 433
    .line 434
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 435
    .line 436
    .line 437
    sget-object v0, Lklr;->k:Lklr;

    .line 438
    .line 439
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    new-array v2, v5, [Ljava/lang/Object;

    .line 444
    .line 445
    aput-object p1, v2, v6

    .line 446
    .line 447
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 448
    .line 449
    .line 450
    new-instance v3, Lacnx;

    .line 451
    .line 452
    invoke-direct {v3, v1}, Lacnx;-><init>(I)V

    .line 453
    .line 454
    .line 455
    return-object v3

    .line 456
    :cond_6
    check-cast p0, Lkkk;

    .line 457
    .line 458
    iget-object v1, p0, Lkkk;->f:Lqhw;

    .line 459
    .line 460
    sget-object v9, Lklr;->g:Lklr;

    .line 461
    .line 462
    const/4 v10, 0x2

    .line 463
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 464
    .line 465
    .line 466
    move-result-object v10

    .line 467
    new-array v11, v5, [Ljava/lang/Object;

    .line 468
    .line 469
    aput-object v10, v11, v6

    .line 470
    .line 471
    invoke-interface {v1, v9, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 472
    .line 473
    .line 474
    sget-object v9, Lklr;->i:Lklr;

    .line 475
    .line 476
    iget v10, p1, Lqnx;->g:I

    .line 477
    .line 478
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 479
    .line 480
    .line 481
    move-result-object v10

    .line 482
    new-array v11, v5, [Ljava/lang/Object;

    .line 483
    .line 484
    aput-object v10, v11, v6

    .line 485
    .line 486
    invoke-interface {v1, v9, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 487
    .line 488
    .line 489
    iget-object p1, p1, Lqnx;->e:Laawg;

    .line 490
    .line 491
    invoke-virtual {p1}, Laawg;->A()[B

    .line 492
    .line 493
    .line 494
    move-result-object p1

    .line 495
    new-instance v1, Ljava/lang/String;

    .line 496
    .line 497
    invoke-direct {v1, p1}, Ljava/lang/String;-><init>([B)V

    .line 498
    .line 499
    .line 500
    new-instance p1, Lacnx;

    .line 501
    .line 502
    invoke-direct {p1, v6}, Lacnx;-><init>(I)V

    .line 503
    .line 504
    .line 505
    :try_start_0
    new-instance v9, Lorg/json/JSONObject;

    .line 506
    .line 507
    invoke-direct {v9, v1}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    const-string v10, "data"

    .line 511
    .line 512
    invoke-virtual {v9, v10}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    .line 513
    .line 514
    .line 515
    move-result-object v9

    .line 516
    if-nez v9, :cond_7

    .line 517
    .line 518
    iput v4, p1, Lacnx;->b:I

    .line 519
    .line 520
    goto :goto_0

    .line 521
    :cond_7
    const-string v10, "translations"

    .line 522
    .line 523
    invoke-virtual {v9, v10}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    .line 524
    .line 525
    .line 526
    move-result-object v9

    .line 527
    if-eqz v9, :cond_a

    .line 528
    .line 529
    invoke-virtual {v9}, Lorg/json/JSONArray;->length()I

    .line 530
    .line 531
    .line 532
    move-result v10

    .line 533
    if-ne v10, v5, :cond_a

    .line 534
    .line 535
    invoke-virtual {v9, v6}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    .line 536
    .line 537
    .line 538
    move-result-object v9

    .line 539
    const-string v10, "translatedText"

    .line 540
    .line 541
    invoke-virtual {v9, v10}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 542
    .line 543
    .line 544
    move-result-object v10

    .line 545
    invoke-virtual {v9, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    .line 546
    .line 547
    .line 548
    move-result v11

    .line 549
    if-eqz v11, :cond_8

    .line 550
    .line 551
    invoke-virtual {v9, v0}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 552
    .line 553
    .line 554
    move-result-object v3

    .line 555
    :cond_8
    if-nez v10, :cond_9

    .line 556
    .line 557
    iput v4, p1, Lacnx;->b:I

    .line 558
    .line 559
    goto :goto_0

    .line 560
    :cond_9
    iput v6, p1, Lacnx;->b:I

    .line 561
    .line 562
    iput-object v10, p1, Lacnx;->c:Ljava/lang/Object;

    .line 563
    .line 564
    iget-object v0, p1, Lacnx;->a:Ljava/lang/Object;

    .line 565
    .line 566
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 567
    .line 568
    .line 569
    if-eqz v3, :cond_b

    .line 570
    .line 571
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 572
    .line 573
    .line 574
    goto :goto_0

    .line 575
    :cond_a
    iput v4, p1, Lacnx;->b:I
    :try_end_0
    .catch Lorg/json/JSONException; {:try_start_0 .. :try_end_0} :catch_0

    .line 576
    .line 577
    goto :goto_0

    .line 578
    :catch_0
    iput v4, p1, Lacnx;->b:I

    .line 579
    .line 580
    :cond_b
    :goto_0
    iget v0, p1, Lacnx;->b:I

    .line 581
    .line 582
    if-ne v0, v4, :cond_c

    .line 583
    .line 584
    sget-object v0, Lkkk;->a:Lxhg;

    .line 585
    .line 586
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    check-cast v0, Lxhd;

    .line 591
    .line 592
    const/16 v3, 0xa8

    .line 593
    .line 594
    invoke-interface {v0, v7, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 595
    .line 596
    .line 597
    move-result-object v0

    .line 598
    check-cast v0, Lxhd;

    .line 599
    .line 600
    const-string v2, "Failed to parse translate response: %s"

    .line 601
    .line 602
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 603
    .line 604
    .line 605
    iget-object p0, p0, Lkkk;->f:Lqhw;

    .line 606
    .line 607
    sget-object v0, Lklr;->g:Lklr;

    .line 608
    .line 609
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 610
    .line 611
    .line 612
    move-result-object v1

    .line 613
    new-array v2, v5, [Ljava/lang/Object;

    .line 614
    .line 615
    aput-object v1, v2, v6

    .line 616
    .line 617
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 618
    .line 619
    .line 620
    :cond_c
    move-object v3, p1

    .line 621
    return-object v3

    .line 622
    :pswitch_e
    check-cast p1, Lscn;

    .line 623
    .line 624
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 625
    .line 626
    new-instance v3, Lkix;

    .line 627
    .line 628
    check-cast p0, Lkiy;

    .line 629
    .line 630
    iget-object p0, p0, Lkiy;->a:Lmph;

    .line 631
    .line 632
    invoke-direct {v3, p1, p0}, Lkix;-><init>(Lscn;Lmph;)V

    .line 633
    .line 634
    .line 635
    return-object v3

    .line 636
    :pswitch_f
    check-cast p1, Ljava/lang/Throwable;

    .line 637
    .line 638
    sget-object v0, Lkcy;->a:Lxhg;

    .line 639
    .line 640
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    check-cast v0, Lxhd;

    .line 645
    .line 646
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 647
    .line 648
    .line 649
    move-result-object p1

    .line 650
    check-cast p1, Lxhd;

    .line 651
    .line 652
    const/16 v0, 0x1c5

    .line 653
    .line 654
    const-string v1, "SuperInsertQueryHandler.java"

    .line 655
    .line 656
    const-string v2, "com/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertQueryHandler$TargetProviderQuerySession"

    .line 657
    .line 658
    const-string v3, "start"

    .line 659
    .line 660
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 661
    .line 662
    .line 663
    move-result-object p1

    .line 664
    check-cast p1, Lxhd;

    .line 665
    .line 666
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast p0, Lkcx;

    .line 669
    .line 670
    iget-object v0, p0, Lkcx;->i:Lkcy;

    .line 671
    .line 672
    iget-object v0, v0, Lkcy;->b:Lkct;

    .line 673
    .line 674
    invoke-interface {v0}, Lkct;->B()Landroid/content/Context;

    .line 675
    .line 676
    .line 677
    move-result-object v0

    .line 678
    iget-object v1, p0, Lkcx;->c:Lkbl;

    .line 679
    .line 680
    invoke-interface {v1, v0}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 681
    .line 682
    .line 683
    move-result-object v0

    .line 684
    iget-object v0, v0, Lkbh;->b:Ljava/lang/String;

    .line 685
    .line 686
    iget-object p0, p0, Lkcx;->b:Ljava/lang/String;

    .line 687
    .line 688
    const-string v1, "Target provider %s failed to load items for query: %s"

    .line 689
    .line 690
    invoke-interface {p1, v1, v0, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 691
    .line 692
    .line 693
    sget-object v3, Lxed;->a:Lwyx;

    .line 694
    .line 695
    goto :goto_1

    .line 696
    :pswitch_10
    check-cast p1, Lfyw;

    .line 697
    .line 698
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 699
    .line 700
    check-cast p0, Ljzl;

    .line 701
    .line 702
    iput-object p1, p0, Ljzl;->c:Lfyw;

    .line 703
    .line 704
    iget-object p1, p0, Ljzl;->c:Lfyw;

    .line 705
    .line 706
    if-eqz p1, :cond_f

    .line 707
    .line 708
    invoke-virtual {p0}, Ljzl;->a()Ljava/lang/String;

    .line 709
    .line 710
    .line 711
    move-result-object v3

    .line 712
    goto :goto_1

    .line 713
    :pswitch_11
    check-cast p1, Lfyv;

    .line 714
    .line 715
    if-eqz p1, :cond_d

    .line 716
    .line 717
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 718
    .line 719
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 720
    .line 721
    .line 722
    move-result-object p1

    .line 723
    check-cast p0, Ljzn;

    .line 724
    .line 725
    invoke-virtual {p0, p1}, Ljzn;->d(Ljava/util/Collection;)V

    .line 726
    .line 727
    .line 728
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 729
    .line 730
    goto :goto_1

    .line 731
    :cond_d
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 732
    .line 733
    goto :goto_1

    .line 734
    :pswitch_12
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 735
    .line 736
    check-cast p0, Ljzn;

    .line 737
    .line 738
    iget-object v0, p0, Ljzn;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 739
    .line 740
    check-cast p1, Lfyv;

    .line 741
    .line 742
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 743
    .line 744
    .line 745
    iget-object v0, p0, Ljzn;->k:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 746
    .line 747
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 748
    .line 749
    .line 750
    iget-object v0, p0, Ljzn;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 751
    .line 752
    invoke-virtual {v0, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 753
    .line 754
    .line 755
    iget-object v0, p0, Ljzn;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 756
    .line 757
    const-wide/16 v1, 0x0

    .line 758
    .line 759
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 760
    .line 761
    .line 762
    if-eqz p1, :cond_e

    .line 763
    .line 764
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 765
    .line 766
    .line 767
    move-result-object p1

    .line 768
    invoke-virtual {p0, p1}, Ljzn;->d(Ljava/util/Collection;)V

    .line 769
    .line 770
    .line 771
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 772
    .line 773
    goto :goto_1

    .line 774
    :cond_e
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 775
    .line 776
    goto :goto_1

    .line 777
    :pswitch_13
    sget-object v0, Ljzn;->a:Lxhg;

    .line 778
    .line 779
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 780
    .line 781
    .line 782
    move-result-object v0

    .line 783
    const/16 v5, 0x315

    .line 784
    .line 785
    const-string v6, "SpellCheckerDataManager.java"

    .line 786
    .line 787
    const-string v2, "Failed to sync pack set."

    .line 788
    .line 789
    const-string v3, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerDataManager"

    .line 790
    .line 791
    const-string v4, "maybeSyncSuperpacks"

    .line 792
    .line 793
    move-object v1, p1

    .line 794
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 795
    .line 796
    .line 797
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 798
    .line 799
    .line 800
    move-result-object p1

    .line 801
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 802
    .line 803
    .line 804
    move-result-wide v0

    .line 805
    iget-object p0, p0, Ljzj;->a:Ljava/lang/Object;

    .line 806
    .line 807
    check-cast p0, Ljzn;

    .line 808
    .line 809
    iget-object p0, p0, Ljzn;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 810
    .line 811
    invoke-virtual {p0, v0, v1}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 812
    .line 813
    .line 814
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 815
    .line 816
    :cond_f
    :goto_1
    return-object v3

    .line 817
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
