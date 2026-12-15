.class public final synthetic Lfnv;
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
    iput p3, p0, Lfnv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfnv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfnv;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lfnv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfnv;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lfnv;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    move-object v4, p1

    .line 12
    check-cast v4, Lwyx;

    .line 13
    .line 14
    iget-object p1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 17
    .line 18
    invoke-virtual {p1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Ljava/util/concurrent/ScheduledFuture;

    .line 30
    .line 31
    if-eqz p0, :cond_15

    .line 32
    .line 33
    invoke-interface {p0, v3}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 34
    .line 35
    .line 36
    return-object v4

    .line 37
    :pswitch_0
    check-cast p1, Ljava/lang/Throwable;

    .line 38
    .line 39
    iget-object p1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 40
    .line 41
    sget-object v0, Losd;->c:Losd;

    .line 42
    .line 43
    check-cast p1, Livr;

    .line 44
    .line 45
    invoke-virtual {p1, v0}, Livr;->e(Losd;)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 51
    .line 52
    .line 53
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 54
    .line 55
    return-object v4

    .line 56
    :pswitch_1
    check-cast p1, Losd;

    .line 57
    .line 58
    iget-object v0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v0, Livr;

    .line 61
    .line 62
    invoke-virtual {v0, p1}, Livr;->e(Losd;)V

    .line 63
    .line 64
    .line 65
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 68
    .line 69
    .line 70
    sget-object p0, Losd;->e:Losd;

    .line 71
    .line 72
    if-ne p1, p0, :cond_0

    .line 73
    .line 74
    sget-object p0, Livs;->f:Lomh;

    .line 75
    .line 76
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    check-cast p0, Ljava/lang/Boolean;

    .line 81
    .line 82
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    if-eqz p0, :cond_0

    .line 87
    .line 88
    iget-object p0, v0, Livr;->b:Landroid/content/Context;

    .line 89
    .line 90
    invoke-static {p0}, Liuz;->e(Landroid/content/Context;)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-nez p0, :cond_0

    .line 95
    .line 96
    invoke-virtual {v0}, Livr;->h()V

    .line 97
    .line 98
    .line 99
    :cond_0
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 100
    .line 101
    return-object v4

    .line 102
    :pswitch_2
    move-object v4, p1

    .line 103
    check-cast v4, Ljava/lang/Boolean;

    .line 104
    .line 105
    iget-object p1, p0, Lfnv;->a:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 115
    .line 116
    if-eqz p1, :cond_1

    .line 117
    .line 118
    sget-object p1, Losd;->b:Losd;

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_1
    sget-object p1, Losd;->e:Losd;

    .line 122
    .line 123
    :goto_0
    check-cast p0, Livr;

    .line 124
    .line 125
    iput-object p1, p0, Livr;->a:Losd;

    .line 126
    .line 127
    return-object v4

    .line 128
    :pswitch_3
    check-cast p1, Lrqj;

    .line 129
    .line 130
    invoke-virtual {p1}, Lrqj;->b()Z

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    iget-object v1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 135
    .line 136
    if-eqz v0, :cond_2

    .line 137
    .line 138
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Lrco;

    .line 141
    .line 142
    invoke-static {p0}, Lrco;->r(Lrco;)Lrcm;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    invoke-virtual {p0, p1}, Lrcm;->h(Lrqj;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p0}, Lrcm;->a()Lrco;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast v1, Liqx;

    .line 154
    .line 155
    invoke-virtual {v1, p0, v3}, Liqx;->v(Lrco;Z)V

    .line 156
    .line 157
    .line 158
    return-object v4

    .line 159
    :cond_2
    new-instance p0, Liqs;

    .line 160
    .line 161
    const/16 p1, 0xb

    .line 162
    .line 163
    invoke-direct {p0, p1}, Liqs;-><init>(I)V

    .line 164
    .line 165
    .line 166
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 167
    .line 168
    .line 169
    check-cast v1, Liqx;

    .line 170
    .line 171
    invoke-virtual {v1, v3}, Liqx;->s(Z)V

    .line 172
    .line 173
    .line 174
    iput-object v4, v1, Liqx;->s:Ljava/lang/String;

    .line 175
    .line 176
    return-object v4

    .line 177
    :pswitch_4
    check-cast p1, Ljava/lang/String;

    .line 178
    .line 179
    sget-object v0, Liow;->a:Lxhg;

    .line 180
    .line 181
    sget-object v0, Liou;->a:Lxhg;

    .line 182
    .line 183
    const-string v0, ""

    .line 184
    .line 185
    if-nez p1, :cond_3

    .line 186
    .line 187
    move-object p1, v0

    .line 188
    goto :goto_1

    .line 189
    :cond_3
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    const-string v1, "\""

    .line 194
    .line 195
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 196
    .line 197
    .line 198
    move-result v3

    .line 199
    if-eqz v3, :cond_4

    .line 200
    .line 201
    invoke-virtual {p1, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 202
    .line 203
    .line 204
    move-result v1

    .line 205
    if-nez v1, :cond_5

    .line 206
    .line 207
    :cond_4
    const-string v1, "\'"

    .line 208
    .line 209
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 210
    .line 211
    .line 212
    move-result v3

    .line 213
    if-eqz v3, :cond_6

    .line 214
    .line 215
    invoke-virtual {p1, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 216
    .line 217
    .line 218
    move-result v1

    .line 219
    if-eqz v1, :cond_6

    .line 220
    .line 221
    :cond_5
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 222
    .line 223
    .line 224
    move-result v1

    .line 225
    add-int/lit8 v1, v1, -0x1

    .line 226
    .line 227
    invoke-virtual {p1, v2, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    :cond_6
    :goto_1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    if-nez v1, :cond_8

    .line 240
    .line 241
    iget-object v1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v1, Lnyp;

    .line 244
    .line 245
    iget-object v1, v1, Lnyp;->a:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast v1, Lwze;

    .line 248
    .line 249
    invoke-virtual {v1}, Lwze;->isEmpty()Z

    .line 250
    .line 251
    .line 252
    move-result v2

    .line 253
    if-nez v2, :cond_8

    .line 254
    .line 255
    invoke-virtual {v1}, Lwze;->js()Lxaf;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 260
    .line 261
    .line 262
    move-result-object v1

    .line 263
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 264
    .line 265
    .line 266
    move-result v2

    .line 267
    if-eqz v2, :cond_9

    .line 268
    .line 269
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    check-cast v2, Ljava/util/Map$Entry;

    .line 274
    .line 275
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v3

    .line 279
    check-cast v3, Ljava/lang/String;

    .line 280
    .line 281
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    check-cast v2, Ljava/lang/String;

    .line 286
    .line 287
    invoke-virtual {p1, v3, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    const-string v4, "-"

    .line 292
    .line 293
    invoke-virtual {v3, v4, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v4

    .line 297
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    move-result v3

    .line 301
    if-nez v3, :cond_7

    .line 302
    .line 303
    invoke-virtual {p1, v4, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    :cond_7
    goto :goto_2

    .line 308
    :cond_8
    if-nez p1, :cond_9

    .line 309
    .line 310
    move-object v4, v0

    .line 311
    goto :goto_3

    .line 312
    :cond_9
    move-object v4, p1

    .line 313
    :goto_3
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 314
    .line 315
    .line 316
    move-result p1

    .line 317
    const-string v0, "restore"

    .line 318
    .line 319
    const-string v1, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneP13nSkill"

    .line 320
    .line 321
    const-string v2, "ContactPhoneP13nSkill.java"

    .line 322
    .line 323
    if-eqz p1, :cond_a

    .line 324
    .line 325
    iget-object v4, p0, Lfnv;->a:Ljava/lang/Object;

    .line 326
    .line 327
    sget-object p0, Liow;->a:Lxhg;

    .line 328
    .line 329
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    check-cast p0, Lxhd;

    .line 334
    .line 335
    const/16 p1, 0xa9

    .line 336
    .line 337
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    check-cast p0, Lxhd;

    .line 342
    .line 343
    const-string p1, "LLM returned empty phone replacement, using original transcript [news3]"

    .line 344
    .line 345
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    return-object v4

    .line 349
    :cond_a
    sget-object p0, Liow;->a:Lxhg;

    .line 350
    .line 351
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    check-cast p0, Lxhd;

    .line 356
    .line 357
    const/16 p1, 0xad

    .line 358
    .line 359
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    check-cast p0, Lxhd;

    .line 364
    .line 365
    const-string p1, "LLM replaced phone number [news3]"

    .line 366
    .line 367
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    return-object v4

    .line 371
    :pswitch_5
    check-cast p1, Ljava/util/List;

    .line 372
    .line 373
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 374
    .line 375
    .line 376
    move-result-object p1

    .line 377
    iget-object v0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 378
    .line 379
    new-instance v1, Lfqu;

    .line 380
    .line 381
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 382
    .line 383
    const/16 v2, 0x14

    .line 384
    .line 385
    invoke-direct {v1, p0, v0, v2, v4}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 386
    .line 387
    .line 388
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 393
    .line 394
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    move-object v4, p0

    .line 399
    check-cast v4, Lwyx;

    .line 400
    .line 401
    return-object v4

    .line 402
    :pswitch_6
    check-cast p1, Ljava/util/List;

    .line 403
    .line 404
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 405
    .line 406
    .line 407
    move-result v0

    .line 408
    if-eqz v0, :cond_b

    .line 409
    .line 410
    sget-object v4, Lxed;->a:Lwyx;

    .line 411
    .line 412
    return-object v4

    .line 413
    :cond_b
    iget-object v0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 414
    .line 415
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 416
    .line 417
    new-instance v2, Lkbi;

    .line 418
    .line 419
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 420
    .line 421
    .line 422
    move-result-object v3

    .line 423
    new-instance v4, Liab;

    .line 424
    .line 425
    const/16 v5, 0xd

    .line 426
    .line 427
    invoke-direct {v4, v5}, Liab;-><init>(I)V

    .line 428
    .line 429
    .line 430
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 431
    .line 432
    .line 433
    move-result-object v3

    .line 434
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 435
    .line 436
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v3

    .line 440
    check-cast v3, Ljava/util/List;

    .line 441
    .line 442
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 443
    .line 444
    .line 445
    move-result-object v5

    .line 446
    new-instance v6, Labs;

    .line 447
    .line 448
    invoke-direct {v6, p0, v1}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 449
    .line 450
    .line 451
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 452
    .line 453
    .line 454
    move-result-object p0

    .line 455
    invoke-interface {p0, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 456
    .line 457
    .line 458
    move-result-object p0

    .line 459
    check-cast p0, Ljava/util/List;

    .line 460
    .line 461
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 462
    .line 463
    .line 464
    move-result-object p1

    .line 465
    new-instance v1, Labs;

    .line 466
    .line 467
    const/16 v5, 0x10

    .line 468
    .line 469
    invoke-direct {v1, v0, v5}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 470
    .line 471
    .line 472
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    invoke-interface {p1, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object p1

    .line 480
    check-cast p1, Ljava/util/List;

    .line 481
    .line 482
    new-instance v0, Lkdh;

    .line 483
    .line 484
    const v1, 0x7f080475

    .line 485
    .line 486
    .line 487
    invoke-direct {v0, v1, v3, p0, p1}, Lkdh;-><init>(ILjava/util/List;Ljava/util/List;Ljava/util/List;)V

    .line 488
    .line 489
    .line 490
    const-string p0, "image bundle"

    .line 491
    .line 492
    invoke-direct {v2, v0, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 496
    .line 497
    .line 498
    move-result-object v4

    .line 499
    return-object v4

    .line 500
    :pswitch_7
    check-cast p1, Landroid/os/Bundle;

    .line 501
    .line 502
    if-eqz p1, :cond_15

    .line 503
    .line 504
    iget-object v0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 505
    .line 506
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 507
    .line 508
    check-cast v0, Ljava/lang/String;

    .line 509
    .line 510
    invoke-interface {p0, v0, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 511
    .line 512
    .line 513
    return-object v4

    .line 514
    :pswitch_8
    check-cast p1, Landroid/os/Bundle;

    .line 515
    .line 516
    sget-object v0, Lieh;->a:Lxhg;

    .line 517
    .line 518
    if-eqz p1, :cond_15

    .line 519
    .line 520
    iget-object v0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 521
    .line 522
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 523
    .line 524
    check-cast v0, Ljava/lang/String;

    .line 525
    .line 526
    invoke-interface {p0, v0, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 527
    .line 528
    .line 529
    return-object v4

    .line 530
    :pswitch_9
    check-cast p1, Ljava/lang/Boolean;

    .line 531
    .line 532
    iget-object v0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 533
    .line 534
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p0, Lhzw;

    .line 537
    .line 538
    check-cast v0, Landroid/view/View;

    .line 539
    .line 540
    invoke-virtual {p0, v0, p1}, Lhzw;->c(Landroid/view/View;Ljava/lang/Boolean;)Ljava/lang/Boolean;

    .line 541
    .line 542
    .line 543
    move-result-object v4

    .line 544
    return-object v4

    .line 545
    :pswitch_a
    check-cast p1, Lrqj;

    .line 546
    .line 547
    invoke-virtual {p1}, Lrqj;->b()Z

    .line 548
    .line 549
    .line 550
    move-result v0

    .line 551
    iget-object v1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 552
    .line 553
    if-eqz v0, :cond_c

    .line 554
    .line 555
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 556
    .line 557
    check-cast p0, Lrco;

    .line 558
    .line 559
    invoke-static {p0}, Lrco;->r(Lrco;)Lrcm;

    .line 560
    .line 561
    .line 562
    move-result-object p0

    .line 563
    invoke-virtual {p0, p1}, Lrcm;->h(Lrqj;)V

    .line 564
    .line 565
    .line 566
    invoke-virtual {p0}, Lrcm;->a()Lrco;

    .line 567
    .line 568
    .line 569
    move-result-object p0

    .line 570
    check-cast v1, Lhqg;

    .line 571
    .line 572
    invoke-virtual {v1, p0}, Lhqg;->f(Lrco;)V

    .line 573
    .line 574
    .line 575
    return-object v4

    .line 576
    :cond_c
    check-cast v1, Lhqg;

    .line 577
    .line 578
    invoke-virtual {v1}, Lhqg;->b()V

    .line 579
    .line 580
    .line 581
    return-object v4

    .line 582
    :pswitch_b
    check-cast p1, Lwyx;

    .line 583
    .line 584
    sget-object v0, Lhpn;->a:Lxhg;

    .line 585
    .line 586
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 587
    .line 588
    .line 589
    move-result-object p1

    .line 590
    iget-object v0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 591
    .line 592
    new-instance v2, Lfqu;

    .line 593
    .line 594
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 595
    .line 596
    invoke-direct {v2, p0, v0, v1, v4}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 597
    .line 598
    .line 599
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 600
    .line 601
    .line 602
    move-result-object p0

    .line 603
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 604
    .line 605
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 606
    .line 607
    .line 608
    move-result-object p0

    .line 609
    move-object v4, p0

    .line 610
    check-cast v4, Lwyx;

    .line 611
    .line 612
    return-object v4

    .line 613
    :pswitch_c
    move-object v4, p1

    .line 614
    check-cast v4, Lwyx;

    .line 615
    .line 616
    sget-object p1, Lhnh;->a:Locc;

    .line 617
    .line 618
    iget-object p1, p0, Lfnv;->a:Ljava/lang/Object;

    .line 619
    .line 620
    check-cast p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 621
    .line 622
    invoke-virtual {p1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 623
    .line 624
    .line 625
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 626
    .line 627
    invoke-interface {p0, v3}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 628
    .line 629
    .line 630
    return-object v4

    .line 631
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 632
    .line 633
    iget-object p1, p0, Lfnv;->b:Ljava/lang/Object;

    .line 634
    .line 635
    sget-object v0, Losd;->c:Losd;

    .line 636
    .line 637
    check-cast p1, Lhmw;

    .line 638
    .line 639
    invoke-virtual {p1, v0}, Lhmw;->d(Losd;)V

    .line 640
    .line 641
    .line 642
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 643
    .line 644
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 645
    .line 646
    .line 647
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 648
    .line 649
    return-object v4

    .line 650
    :pswitch_e
    check-cast p1, Losd;

    .line 651
    .line 652
    iget-object v0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 653
    .line 654
    check-cast v0, Lhmw;

    .line 655
    .line 656
    invoke-virtual {v0, p1}, Lhmw;->d(Losd;)V

    .line 657
    .line 658
    .line 659
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 660
    .line 661
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 662
    .line 663
    .line 664
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 665
    .line 666
    return-object v4

    .line 667
    :pswitch_f
    check-cast p1, Ltwi;

    .line 668
    .line 669
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 670
    .line 671
    invoke-interface {v0}, Laaxu;->size()I

    .line 672
    .line 673
    .line 674
    move-result v0

    .line 675
    iget-object v1, p0, Lfnv;->a:Ljava/lang/Object;

    .line 676
    .line 677
    const-string v2, "downloadFile"

    .line 678
    .line 679
    const-string v5, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/DownloadUtils"

    .line 680
    .line 681
    const-string v6, "DownloadUtils.java"

    .line 682
    .line 683
    if-nez v0, :cond_d

    .line 684
    .line 685
    sget-object p0, Lhfh;->a:Lxhg;

    .line 686
    .line 687
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 688
    .line 689
    .line 690
    move-result-object p0

    .line 691
    check-cast p0, Lxhd;

    .line 692
    .line 693
    const/16 p1, 0x3b

    .line 694
    .line 695
    invoke-interface {p0, v5, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 696
    .line 697
    .line 698
    move-result-object p0

    .line 699
    check-cast p0, Lxhd;

    .line 700
    .line 701
    const-string p1, "Error downloading fileId: %s"

    .line 702
    .line 703
    invoke-interface {p0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 704
    .line 705
    .line 706
    return-object v4

    .line 707
    :cond_d
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 708
    .line 709
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 710
    .line 711
    invoke-interface {p1, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 712
    .line 713
    .line 714
    move-result-object p1

    .line 715
    check-cast p1, Ltwh;

    .line 716
    .line 717
    check-cast p0, Lqbo;

    .line 718
    .line 719
    invoke-virtual {p0, p1}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 720
    .line 721
    .line 722
    move-result-object v4

    .line 723
    if-eqz v4, :cond_e

    .line 724
    .line 725
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 726
    .line 727
    .line 728
    return-object v4

    .line 729
    :cond_e
    sget-object p0, Lhfh;->a:Lxhg;

    .line 730
    .line 731
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 732
    .line 733
    .line 734
    move-result-object p0

    .line 735
    check-cast p0, Lxhd;

    .line 736
    .line 737
    const/16 p1, 0x42

    .line 738
    .line 739
    invoke-interface {p0, v5, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 740
    .line 741
    .line 742
    move-result-object p0

    .line 743
    check-cast p0, Lxhd;

    .line 744
    .line 745
    const-string p1, "Downloading yielded null result, fileId: %s"

    .line 746
    .line 747
    invoke-interface {p0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 748
    .line 749
    .line 750
    return-object v4

    .line 751
    :pswitch_10
    check-cast p1, Ljava/io/File;

    .line 752
    .line 753
    invoke-static {p1}, Lgtg;->a(Ljava/io/File;)Lwrk;

    .line 754
    .line 755
    .line 756
    move-result-object v0

    .line 757
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 758
    .line 759
    .line 760
    move-result v1

    .line 761
    iget-object v5, p0, Lfnv;->b:Ljava/lang/Object;

    .line 762
    .line 763
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 764
    .line 765
    if-eqz v1, :cond_12

    .line 766
    .line 767
    :try_start_0
    move-object v1, p0

    .line 768
    check-cast v1, Lozf;

    .line 769
    .line 770
    iget-object v1, v1, Lozf;->p:Ljava/lang/String;

    .line 771
    .line 772
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 773
    .line 774
    .line 775
    move-result-object v6

    .line 776
    check-cast v6, Lgtg;

    .line 777
    .line 778
    invoke-virtual {v6}, Lgtg;->s()Ljava/lang/String;

    .line 779
    .line 780
    .line 781
    move-result-object v6

    .line 782
    check-cast v5, Landroid/content/Context;

    .line 783
    .line 784
    invoke-static {v5, v1, v6}, Lgtv;->b(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 785
    .line 786
    .line 787
    move-result-object v1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 788
    :try_start_1
    invoke-static {p1, v1}, Lxku;->I(Ljava/io/File;Ljava/io/File;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 789
    .line 790
    .line 791
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 792
    .line 793
    .line 794
    check-cast p0, Lozf;

    .line 795
    .line 796
    iget-object p0, p0, Lozf;->j:Landroid/net/Uri;

    .line 797
    .line 798
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 799
    .line 800
    .line 801
    move-object v4, v1

    .line 802
    return-object v4

    .line 803
    :catch_0
    move-exception p0

    .line 804
    goto :goto_4

    .line 805
    :catch_1
    move-exception p0

    .line 806
    move-object v1, v4

    .line 807
    :goto_4
    if-eqz v1, :cond_f

    .line 808
    .line 809
    invoke-virtual {v1}, Ljava/io/File;->delete()Z

    .line 810
    .line 811
    .line 812
    move-result v0

    .line 813
    if-nez v0, :cond_f

    .line 814
    .line 815
    move v0, v3

    .line 816
    goto :goto_5

    .line 817
    :cond_f
    move v0, v2

    .line 818
    :goto_5
    new-instance v5, Ljava/lang/IllegalStateException;

    .line 819
    .line 820
    if-eqz p1, :cond_10

    .line 821
    .line 822
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 823
    .line 824
    .line 825
    move-result-object p1

    .line 826
    goto :goto_6

    .line 827
    :cond_10
    move-object p1, v4

    .line 828
    :goto_6
    if-eqz v1, :cond_11

    .line 829
    .line 830
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 831
    .line 832
    .line 833
    move-result-object v4

    .line 834
    :cond_11
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 835
    .line 836
    .line 837
    move-result-object v0

    .line 838
    const/4 v1, 0x3

    .line 839
    new-array v1, v1, [Ljava/lang/Object;

    .line 840
    .line 841
    aput-object p1, v1, v3

    .line 842
    .line 843
    aput-object v4, v1, v2

    .line 844
    .line 845
    const/4 p1, 0x2

    .line 846
    aput-object v0, v1, p1

    .line 847
    .line 848
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 849
    .line 850
    const-string v0, "Copying [%s] to [%s] failed. Target cleaned up = %s"

    .line 851
    .line 852
    invoke-static {p1, v0, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 853
    .line 854
    .line 855
    move-result-object p1

    .line 856
    invoke-direct {v5, p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 857
    .line 858
    .line 859
    throw v5

    .line 860
    :cond_12
    check-cast p0, Lozf;

    .line 861
    .line 862
    iget-object p0, p0, Lozf;->t:Ljava/lang/Object;

    .line 863
    .line 864
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 865
    .line 866
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 867
    .line 868
    .line 869
    move-result-object p0

    .line 870
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 871
    .line 872
    .line 873
    move-result-object p0

    .line 874
    const-string v0, "Failed to decode glide cache file at "

    .line 875
    .line 876
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 877
    .line 878
    .line 879
    move-result-object p0

    .line 880
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 881
    .line 882
    .line 883
    throw p1

    .line 884
    :pswitch_11
    check-cast p1, Ljava/util/List;

    .line 885
    .line 886
    new-instance v0, Lwys;

    .line 887
    .line 888
    const/4 v1, 0x4

    .line 889
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 890
    .line 891
    .line 892
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 893
    .line 894
    .line 895
    move-result-object v1

    .line 896
    new-instance v3, Lequ;

    .line 897
    .line 898
    const/16 v4, 0x9

    .line 899
    .line 900
    invoke-direct {v3, v4}, Lequ;-><init>(I)V

    .line 901
    .line 902
    .line 903
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 904
    .line 905
    .line 906
    move-result-object v1

    .line 907
    const-wide/16 v3, 0x3

    .line 908
    .line 909
    invoke-interface {v1, v3, v4}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 910
    .line 911
    .line 912
    move-result-object v1

    .line 913
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 914
    .line 915
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 916
    .line 917
    .line 918
    move-result-object v1

    .line 919
    check-cast v1, Lwyx;

    .line 920
    .line 921
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 922
    .line 923
    .line 924
    move-result v3

    .line 925
    iget-object v4, p0, Lfnv;->a:Ljava/lang/Object;

    .line 926
    .line 927
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 928
    .line 929
    if-nez v3, :cond_13

    .line 930
    .line 931
    move-object v3, p0

    .line 932
    check-cast v3, Landroid/view/View;

    .line 933
    .line 934
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 935
    .line 936
    .line 937
    move-result-object v3

    .line 938
    invoke-static {v3, v1, v4}, Lfuo;->o(Landroid/content/Context;Ljava/util/List;Lkbf;)Lkbi;

    .line 939
    .line 940
    .line 941
    move-result-object v1

    .line 942
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 943
    .line 944
    .line 945
    :cond_13
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 946
    .line 947
    .line 948
    move-result-object p1

    .line 949
    new-instance v1, Lequ;

    .line 950
    .line 951
    const/16 v3, 0xa

    .line 952
    .line 953
    invoke-direct {v1, v3}, Lequ;-><init>(I)V

    .line 954
    .line 955
    .line 956
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 957
    .line 958
    .line 959
    move-result-object p1

    .line 960
    const-wide/16 v5, 0x5

    .line 961
    .line 962
    invoke-interface {p1, v5, v6}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 963
    .line 964
    .line 965
    move-result-object p1

    .line 966
    new-instance v1, Lgnr;

    .line 967
    .line 968
    invoke-direct {v1, v0, v4, p0, v2}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 969
    .line 970
    .line 971
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 972
    .line 973
    .line 974
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 975
    .line 976
    .line 977
    move-result-object v4

    .line 978
    return-object v4

    .line 979
    :pswitch_12
    check-cast p1, Ljava/lang/Boolean;

    .line 980
    .line 981
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 982
    .line 983
    .line 984
    move-result p1

    .line 985
    if-eqz p1, :cond_15

    .line 986
    .line 987
    iget-object p1, p0, Lfnv;->a:Ljava/lang/Object;

    .line 988
    .line 989
    iget-object p0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 990
    .line 991
    move-object v0, p0

    .line 992
    check-cast v0, Lffr;

    .line 993
    .line 994
    iget-object v1, v0, Lffr;->h:Ljava/lang/String;

    .line 995
    .line 996
    sget-object v5, Lmvg;->b:Lmvg;

    .line 997
    .line 998
    sget-object v6, Lmvg;->a:Lmvg;

    .line 999
    .line 1000
    invoke-interface {p1, v1, v5, v6}, Lmuq;->g(Ljava/lang/String;Lmvg;Lmvg;)Lnrb;

    .line 1001
    .line 1002
    .line 1003
    move-result-object p1

    .line 1004
    iput-object p1, v0, Lffr;->N:Lnrb;

    .line 1005
    .line 1006
    invoke-static {}, Lnrp;->I()Loyq;

    .line 1007
    .line 1008
    .line 1009
    move-result-object p1

    .line 1010
    const-string v0, "signboard_move_ap_prompt"

    .line 1011
    .line 1012
    invoke-virtual {p1, v0}, Loyq;->s(Ljava/lang/String;)V

    .line 1013
    .line 1014
    .line 1015
    new-instance v0, Lffj;

    .line 1016
    .line 1017
    invoke-direct {v0, p0, v3}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 1018
    .line 1019
    .line 1020
    iput-object v0, p1, Loyq;->b:Loyy;

    .line 1021
    .line 1022
    const-wide/16 v0, 0xa

    .line 1023
    .line 1024
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v0

    .line 1028
    invoke-virtual {p1, v0}, Loyq;->u(Lj$/time/Duration;)V

    .line 1029
    .line 1030
    .line 1031
    new-instance v0, Lfcw;

    .line 1032
    .line 1033
    const/16 v1, 0x13

    .line 1034
    .line 1035
    invoke-direct {v0, p0, v1}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 1036
    .line 1037
    .line 1038
    iput-object v0, p1, Loyq;->k:Ljava/lang/Runnable;

    .line 1039
    .line 1040
    new-instance p0, Lffk;

    .line 1041
    .line 1042
    invoke-direct {p0, v3}, Lffk;-><init>(I)V

    .line 1043
    .line 1044
    .line 1045
    iput-object p0, p1, Loyq;->j:Ljava/util/function/Consumer;

    .line 1046
    .line 1047
    invoke-virtual {p1, v2}, Loyq;->y(Z)V

    .line 1048
    .line 1049
    .line 1050
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 1051
    .line 1052
    .line 1053
    move-result-object p0

    .line 1054
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 1055
    .line 1056
    .line 1057
    sget-object p0, Lffr;->a:Lxhg;

    .line 1058
    .line 1059
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 1060
    .line 1061
    .line 1062
    move-result-object p0

    .line 1063
    check-cast p0, Lxhd;

    .line 1064
    .line 1065
    const/16 p1, 0x395

    .line 1066
    .line 1067
    const-string v0, "SignboardExtension.java"

    .line 1068
    .line 1069
    const-string v1, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 1070
    .line 1071
    const-string v2, "maybeShowPrompt"

    .line 1072
    .line 1073
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1074
    .line 1075
    .line 1076
    move-result-object p0

    .line 1077
    check-cast p0, Lxhd;

    .line 1078
    .line 1079
    const-string p1, "moving signboard access point to bar"

    .line 1080
    .line 1081
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1082
    .line 1083
    .line 1084
    goto :goto_7

    .line 1085
    :pswitch_13
    check-cast p1, Ljava/lang/Boolean;

    .line 1086
    .line 1087
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1088
    .line 1089
    .line 1090
    move-result p1

    .line 1091
    iget-object v0, p0, Lfnv;->b:Ljava/lang/Object;

    .line 1092
    .line 1093
    if-eqz p1, :cond_14

    .line 1094
    .line 1095
    iget-object p0, p0, Lfnv;->a:Ljava/lang/Object;

    .line 1096
    .line 1097
    check-cast v0, Lepi;

    .line 1098
    .line 1099
    invoke-static {v0}, Lfnz;->h(Lepi;)Ljava/lang/String;

    .line 1100
    .line 1101
    .line 1102
    move-result-object p1

    .line 1103
    check-cast p0, Lfnz;

    .line 1104
    .line 1105
    iput-object p1, p0, Lfnz;->d:Ljava/lang/String;

    .line 1106
    .line 1107
    iget-object p1, p0, Lfnz;->c:Lfno;

    .line 1108
    .line 1109
    iget-object p0, p0, Lfnz;->e:Lfnt;

    .line 1110
    .line 1111
    invoke-interface {p0, v0, p1}, Lfnt;->c(Lepi;Lfno;)Leph;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v4

    .line 1115
    goto :goto_7

    .line 1116
    :cond_14
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 1117
    .line 1118
    check-cast v0, Lepi;

    .line 1119
    .line 1120
    invoke-static {v0}, Lfnz;->h(Lepi;)Ljava/lang/String;

    .line 1121
    .line 1122
    .line 1123
    move-result-object p1

    .line 1124
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1125
    .line 1126
    .line 1127
    move-result-object p1

    .line 1128
    const-string v0, "AiCore feature not available: "

    .line 1129
    .line 1130
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1131
    .line 1132
    .line 1133
    move-result-object p1

    .line 1134
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1135
    .line 1136
    .line 1137
    throw p0

    .line 1138
    :cond_15
    :goto_7
    return-object v4

    .line 1139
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
