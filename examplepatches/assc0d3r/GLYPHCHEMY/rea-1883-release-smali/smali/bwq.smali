.class public final Lbwq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbws;Ladxy;I)V
    .locals 0

    .line 1
    iput p3, p0, Lbwq;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lbwq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p1, p0, Lbwq;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lcys;Ldbg;I)V
    .locals 0

    .line 11
    iput p3, p0, Lbwq;->$cid:I

    iput-object p2, p0, Lbwq;->b:Ljava/lang/Object;

    iput-object p1, p0, Lbwq;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p3, p0, Lbwq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbwq;->a:Ljava/lang/Object;

    iput-object p2, p0, Lbwq;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Lbwq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbwq;->b:Ljava/lang/Object;

    iput-object p2, p0, Lbwq;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget v0, p0, Lbwq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lksf;

    .line 12
    .line 13
    iget-object v1, v0, Lksf;->c:Lsmm;

    .line 14
    .line 15
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz v1, :cond_8

    .line 18
    .line 19
    move-object v2, p0

    .line 20
    check-cast v2, Lsna;

    .line 21
    .line 22
    invoke-interface {v1, v2}, Lsmm;->o(Lsna;)V

    .line 23
    .line 24
    .line 25
    goto/16 :goto_6

    .line 26
    .line 27
    :pswitch_0
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Lksf;

    .line 30
    .line 31
    iget-object v0, v0, Lksf;->c:Lsmm;

    .line 32
    .line 33
    if-eqz v0, :cond_9

    .line 34
    .line 35
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Ljava/lang/String;

    .line 38
    .line 39
    invoke-interface {v0, p0}, Lsmm;->y(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_1
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lkrx;

    .line 48
    .line 49
    check-cast v0, Lktt;

    .line 50
    .line 51
    invoke-virtual {p0, v0}, Lkrx;->o(Lktt;)V

    .line 52
    .line 53
    .line 54
    iput-object v1, p0, Lkrx;->C:Lycd;

    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_2
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v0, Lkrr;

    .line 60
    .line 61
    iget-object v2, v0, Lkrr;->c:Lsmk;

    .line 62
    .line 63
    if-eqz v2, :cond_0

    .line 64
    .line 65
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lsna;

    .line 68
    .line 69
    invoke-interface {v2, p0}, Lsmk;->c(Lsna;)V

    .line 70
    .line 71
    .line 72
    :cond_0
    iget-object p0, v0, Lkrr;->g:Lqpd;

    .line 73
    .line 74
    if-eqz p0, :cond_1

    .line 75
    .line 76
    invoke-virtual {p0}, Lqpd;->g()V

    .line 77
    .line 78
    .line 79
    iput-object v1, v0, Lkrr;->g:Lqpd;

    .line 80
    .line 81
    invoke-virtual {v0}, Lkrr;->n()V

    .line 82
    .line 83
    .line 84
    :cond_1
    invoke-virtual {v0}, Lkrr;->k()V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :pswitch_3
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast v0, Lkrr;

    .line 91
    .line 92
    iget-object v1, v0, Lkrr;->c:Lsmk;

    .line 93
    .line 94
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 95
    .line 96
    if-eqz v1, :cond_2

    .line 97
    .line 98
    move-object v2, p0

    .line 99
    check-cast v2, Lqge;

    .line 100
    .line 101
    invoke-interface {v1, v2}, Lsmk;->d(Lqge;)V

    .line 102
    .line 103
    .line 104
    :cond_2
    check-cast p0, Lqge;

    .line 105
    .line 106
    iput-object p0, v0, Lkrr;->f:Lqge;

    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_4
    sget-object v0, Lkqu;->a:Lxin;

    .line 110
    .line 111
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lxij;

    .line 116
    .line 117
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFactory"

    .line 118
    .line 119
    const-string v2, "maybeScheduleAutoPackDownloadForFallback"

    .line 120
    .line 121
    const/16 v3, 0xfd

    .line 122
    .line 123
    const-string v4, "SpeechRecognitionFactory.java"

    .line 124
    .line 125
    invoke-interface {v0, v1, v2, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lxij;

    .line 130
    .line 131
    const-string v1, "maybeScheduleAutoPackDownloadForFallback()"

    .line 132
    .line 133
    invoke-interface {v0, v1}, Lxij;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    sget-object v0, Lkqu;->d:Lktc;

    .line 137
    .line 138
    if-eqz v0, :cond_9

    .line 139
    .line 140
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p0, Lktt;

    .line 143
    .line 144
    iget-object v1, p0, Lktt;->b:Lskw;

    .line 145
    .line 146
    if-eqz v1, :cond_3

    .line 147
    .line 148
    invoke-interface {v0, v1}, Lktc;->e(Lskw;)V

    .line 149
    .line 150
    .line 151
    :cond_3
    iget-object p0, p0, Lktt;->c:Ljava/util/Collection;

    .line 152
    .line 153
    invoke-static {p0}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 154
    .line 155
    .line 156
    move-result v1

    .line 157
    if-nez v1, :cond_9

    .line 158
    .line 159
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    if-eqz v1, :cond_9

    .line 168
    .line 169
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    check-cast v1, Lskw;

    .line 174
    .line 175
    invoke-interface {v0, v1}, Lktc;->e(Lskw;)V

    .line 176
    .line 177
    .line 178
    goto :goto_0

    .line 179
    :pswitch_5
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 180
    .line 181
    move-object v1, v0

    .line 182
    check-cast v1, Lojv;

    .line 183
    .line 184
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Lkmy;

    .line 191
    .line 192
    iget p0, p0, Lkmy;->a:I

    .line 193
    .line 194
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    const/16 v2, -0x273d

    .line 199
    .line 200
    invoke-static {v2, p0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    invoke-virtual {v1, p0}, Loki;->O(Lojj;)V

    .line 205
    .line 206
    .line 207
    check-cast v0, Lkng;

    .line 208
    .line 209
    iget-object p0, v0, Lkng;->s:Lsgf;

    .line 210
    .line 211
    const-string v0, "undo_auto_correction_click"

    .line 212
    .line 213
    invoke-virtual {p0, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 214
    .line 215
    .line 216
    return-void

    .line 217
    :pswitch_6
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast v0, Ljjv;

    .line 220
    .line 221
    iget-object v0, v0, Ljjv;->h:Ljava/util/Set;

    .line 222
    .line 223
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 224
    .line 225
    invoke-interface {v0, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_7
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 230
    .line 231
    move-object v1, v0

    .line 232
    check-cast v1, Ljgk;

    .line 233
    .line 234
    iget-object v2, v1, Ljgk;->d:Ljava/util/Set;

    .line 235
    .line 236
    invoke-interface {v2}, Ljava/util/Set;->clear()V

    .line 237
    .line 238
    .line 239
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 240
    .line 241
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 242
    .line 243
    .line 244
    new-instance p0, Lpoa;

    .line 245
    .line 246
    iget-object v2, v1, Ljgk;->c:Landroid/content/Context;

    .line 247
    .line 248
    const v3, 0x7f17004c

    .line 249
    .line 250
    .line 251
    invoke-direct {p0, v0, v2, v3}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 252
    .line 253
    .line 254
    iput-object p0, v1, Ljgk;->g:Lpoa;

    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_8
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 258
    .line 259
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    new-instance v1, Lfdt;

    .line 264
    .line 265
    const/16 v2, 0x11

    .line 266
    .line 267
    invoke-direct {v1, v2}, Lfdt;-><init>(I)V

    .line 268
    .line 269
    .line 270
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    new-instance v1, Lglg;

    .line 275
    .line 276
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 277
    .line 278
    const/16 v2, 0x8

    .line 279
    .line 280
    invoke-direct {v1, p0, v2}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 281
    .line 282
    .line 283
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    sget-object v1, Lwwd;->b:Lj$/util/stream/Collector;

    .line 288
    .line 289
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Lxaf;

    .line 294
    .line 295
    check-cast p0, Ljek;

    .line 296
    .line 297
    iget-object p0, p0, Ljek;->e:Ljeg;

    .line 298
    .line 299
    iget-object p0, p0, Ljeg;->d:Lqcj;

    .line 300
    .line 301
    invoke-virtual {p0, v0}, Lqcj;->a(Lxaf;)V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :pswitch_9
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast v0, Lkxk;

    .line 308
    .line 309
    iget v1, v0, Lkxk;->b:I

    .line 310
    .line 311
    const/4 v2, 0x6

    .line 312
    if-ne v1, v2, :cond_4

    .line 313
    .line 314
    iget-object v0, v0, Lkxk;->c:Ljava/lang/Object;

    .line 315
    .line 316
    check-cast v0, Lkxj;

    .line 317
    .line 318
    goto :goto_1

    .line 319
    :cond_4
    sget-object v0, Lkxj;->a:Lkxj;

    .line 320
    .line 321
    :goto_1
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast p0, Lita;

    .line 324
    .line 325
    iget-object p0, p0, Lita;->a:Litb;

    .line 326
    .line 327
    iget-object p0, p0, Litb;->e:Liqf;

    .line 328
    .line 329
    invoke-virtual {p0, v0}, Liqf;->g(Lkxj;)V

    .line 330
    .line 331
    .line 332
    return-void

    .line 333
    :pswitch_a
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 334
    .line 335
    move-object v1, v0

    .line 336
    check-cast v1, Lojv;

    .line 337
    .line 338
    iget-object v1, v1, Lojv;->O:Lpho;

    .line 339
    .line 340
    if-eqz v1, :cond_9

    .line 341
    .line 342
    invoke-interface {v1}, Lpho;->a()Landroid/content/Context;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 347
    .line 348
    .line 349
    move-result-object v4

    .line 350
    invoke-static {v2, v4}, Lhjo;->u(Landroid/content/Context;Lskw;)V

    .line 351
    .line 352
    .line 353
    check-cast v0, Lhjo;

    .line 354
    .line 355
    iget-object v0, v0, Lhjo;->b:Lphq;

    .line 356
    .line 357
    invoke-static {}, Lphn;->a()Lwyx;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 362
    .line 363
    .line 364
    move-result v4

    .line 365
    move v5, v3

    .line 366
    :goto_2
    if-ge v5, v4, :cond_6

    .line 367
    .line 368
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v6

    .line 372
    check-cast v6, Lpho;

    .line 373
    .line 374
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 375
    .line 376
    .line 377
    move-result-object v7

    .line 378
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 379
    .line 380
    .line 381
    move-result-object v8

    .line 382
    invoke-virtual {v7, v8}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    move-result v7

    .line 386
    if-eqz v7, :cond_5

    .line 387
    .line 388
    invoke-interface {v6}, Lpho;->q()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v7

    .line 392
    const-string v8, "handwriting"

    .line 393
    .line 394
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 395
    .line 396
    .line 397
    move-result v7

    .line 398
    if-eqz v7, :cond_5

    .line 399
    .line 400
    invoke-static {v0, v6}, Lppj;->h(Lphq;Lpho;)V

    .line 401
    .line 402
    .line 403
    return-void

    .line 404
    :cond_5
    add-int/lit8 v5, v5, 0x1

    .line 405
    .line 406
    goto :goto_2

    .line 407
    :cond_6
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 408
    .line 409
    sget-object v0, Lnds;->a:Lndt;

    .line 410
    .line 411
    invoke-interface {v1}, Lpho;->a()Landroid/content/Context;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    const-string v2, "HandwritingPromo"

    .line 416
    .line 417
    invoke-interface {v0, v1, v2}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    sget-object v0, Lhjq;->b:Lhjq;

    .line 421
    .line 422
    new-array v1, v3, [Ljava/lang/Object;

    .line 423
    .line 424
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 425
    .line 426
    .line 427
    return-void

    .line 428
    :pswitch_b
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast v0, Landroid/content/Context;

    .line 431
    .line 432
    invoke-static {v0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    invoke-virtual {v0}, Lnzo;->h()Lwze;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast p0, Lgcc;

    .line 443
    .line 444
    iput-object v0, p0, Lgcc;->a:Ljava/lang/Object;

    .line 445
    .line 446
    return-void

    .line 447
    :pswitch_c
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 448
    .line 449
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 450
    .line 451
    :try_start_0
    check-cast p0, Lfsl;

    .line 452
    .line 453
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 454
    .line 455
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 456
    .line 457
    .line 458
    move-result-object p0

    .line 459
    check-cast v0, Landroid/database/ContentObserver;

    .line 460
    .line 461
    invoke-virtual {p0, v0}, Landroid/content/ContentResolver;->unregisterContentObserver(Landroid/database/ContentObserver;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 462
    .line 463
    .line 464
    return-void

    .line 465
    :catch_0
    move-exception v0

    .line 466
    goto :goto_3

    .line 467
    :catch_1
    move-exception v0

    .line 468
    :goto_3
    move-object p0, v0

    .line 469
    move-object v6, p0

    .line 470
    sget-object p0, Lfsl;->a:Lxhg;

    .line 471
    .line 472
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    const-string v1, "Failed to unregister screenshots content observer"

    .line 477
    .line 478
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 479
    .line 480
    const-string v3, "unregisterScreenshotsContentObserver"

    .line 481
    .line 482
    const/16 v4, 0x53c

    .line 483
    .line 484
    const-string v5, "ClipboardDataHandler.java"

    .line 485
    .line 486
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 487
    .line 488
    .line 489
    return-void

    .line 490
    :pswitch_d
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast v0, Lfsl;

    .line 493
    .line 494
    iget-object v1, v0, Lfsl;->b:Landroid/content/Context;

    .line 495
    .line 496
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 497
    .line 498
    check-cast p0, Landroid/net/Uri;

    .line 499
    .line 500
    invoke-static {v1, p0}, Lfsr;->o(Landroid/content/Context;Landroid/net/Uri;)Z

    .line 501
    .line 502
    .line 503
    move-result v1

    .line 504
    if-eqz v1, :cond_9

    .line 505
    .line 506
    invoke-virtual {v0, p0}, Lfsl;->q(Landroid/net/Uri;)V

    .line 507
    .line 508
    .line 509
    return-void

    .line 510
    :pswitch_e
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 511
    .line 512
    move-object v1, v0

    .line 513
    check-cast v1, Levi;

    .line 514
    .line 515
    iget-object v4, v1, Levi;->a:Lqzm;

    .line 516
    .line 517
    const-string v5, "has_disabled_language_switch_key_for_system_globe"

    .line 518
    .line 519
    invoke-virtual {v4, v5, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 520
    .line 521
    .line 522
    move-result v3

    .line 523
    if-eqz v3, :cond_7

    .line 524
    .line 525
    iget-object v1, v1, Levi;->b:Ljava/lang/String;

    .line 526
    .line 527
    invoke-virtual {v4, v1, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 528
    .line 529
    .line 530
    move-result v2

    .line 531
    if-nez v2, :cond_7

    .line 532
    .line 533
    const-string v2, "has_disabled_language_switch_key_for_system_globe"

    .line 534
    .line 535
    invoke-virtual {v4, v2}, Lqzm;->w(Ljava/lang/String;)V

    .line 536
    .line 537
    .line 538
    invoke-virtual {v4, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    :cond_7
    iget-object p0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 542
    .line 543
    new-instance v1, Lmi;

    .line 544
    .line 545
    const/16 v2, 0xb

    .line 546
    .line 547
    invoke-direct {v1, v0, v2}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 548
    .line 549
    .line 550
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 551
    .line 552
    .line 553
    return-void

    .line 554
    :pswitch_f
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 555
    .line 556
    check-cast v0, Laduy;

    .line 557
    .line 558
    iget-object v0, v0, Laduy;->c:Ljava/lang/Object;

    .line 559
    .line 560
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 561
    .line 562
    check-cast p0, Llut;

    .line 563
    .line 564
    check-cast v0, Ljcv;

    .line 565
    .line 566
    const/4 v1, 0x3

    .line 567
    invoke-virtual {v0, p0, v1}, Ljcv;->D(Llut;I)V

    .line 568
    .line 569
    .line 570
    goto :goto_7

    .line 571
    :pswitch_10
    invoke-static {}, Lcvy;->b()V

    .line 572
    .line 573
    .line 574
    sget v0, Lcys;->d:I

    .line 575
    .line 576
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 577
    .line 578
    check-cast v0, Ldbg;

    .line 579
    .line 580
    iget-object v1, v0, Ldbg;->b:Ljava/lang/String;

    .line 581
    .line 582
    new-array v1, v2, [Ldbg;

    .line 583
    .line 584
    aput-object v0, v1, v3

    .line 585
    .line 586
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 587
    .line 588
    check-cast p0, Lcys;

    .line 589
    .line 590
    iget-object p0, p0, Lcys;->a:Lcxe;

    .line 591
    .line 592
    invoke-interface {p0, v1}, Lcxe;->c([Ldbg;)V

    .line 593
    .line 594
    .line 595
    goto :goto_7

    .line 596
    :pswitch_11
    iget-object v0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 597
    .line 598
    move-object v1, v0

    .line 599
    check-cast v1, Lcxc;

    .line 600
    .line 601
    iget-object v1, v1, Lcxc;->l:Ljava/lang/Object;

    .line 602
    .line 603
    monitor-enter v1

    .line 604
    :try_start_1
    new-instance v2, Ljava/util/ArrayList;

    .line 605
    .line 606
    check-cast v0, Lcxc;

    .line 607
    .line 608
    iget-object v0, v0, Lcxc;->j:Ljava/util/List;

    .line 609
    .line 610
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 611
    .line 612
    .line 613
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 614
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 615
    .line 616
    .line 617
    move-result v0

    .line 618
    move v1, v3

    .line 619
    :goto_4
    if-ge v1, v0, :cond_9

    .line 620
    .line 621
    iget-object v4, p0, Lbwq;->b:Ljava/lang/Object;

    .line 622
    .line 623
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 624
    .line 625
    .line 626
    move-result-object v5

    .line 627
    check-cast v5, Lcwq;

    .line 628
    .line 629
    check-cast v4, Ldaz;

    .line 630
    .line 631
    invoke-interface {v5, v4, v3}, Lcwq;->a(Ldaz;Z)V

    .line 632
    .line 633
    .line 634
    add-int/lit8 v1, v1, 0x1

    .line 635
    .line 636
    goto :goto_4

    .line 637
    :goto_5
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 638
    throw p0

    .line 639
    :catchall_0
    move-exception v0

    .line 640
    move-object p0, v0

    .line 641
    goto :goto_5

    .line 642
    :pswitch_12
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 643
    .line 644
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 645
    .line 646
    check-cast p0, Lmr;

    .line 647
    .line 648
    check-cast v0, Lapc;

    .line 649
    .line 650
    invoke-virtual {p0, v0}, Lmr;->s(Lapc;)V

    .line 651
    .line 652
    .line 653
    goto :goto_7

    .line 654
    :pswitch_13
    iget-object v0, p0, Lbwq;->b:Ljava/lang/Object;

    .line 655
    .line 656
    iget-object p0, p0, Lbwq;->a:Ljava/lang/Object;

    .line 657
    .line 658
    check-cast p0, Ladxy;

    .line 659
    .line 660
    check-cast v0, Lbws;

    .line 661
    .line 662
    iput-object p0, v0, Lbws;->e:Ladxy;

    .line 663
    .line 664
    invoke-virtual {v0}, Lbws;->a()V

    .line 665
    .line 666
    .line 667
    goto :goto_7

    .line 668
    :cond_8
    :goto_6
    check-cast p0, Lsna;

    .line 669
    .line 670
    invoke-virtual {p0}, Lsna;->a()Z

    .line 671
    .line 672
    .line 673
    move-result p0

    .line 674
    if-eqz p0, :cond_9

    .line 675
    .line 676
    iput-boolean v3, v0, Lksf;->e:Z

    .line 677
    .line 678
    iput-boolean v3, v0, Lksf;->f:Z

    .line 679
    .line 680
    iput-boolean v3, v0, Lksf;->g:Z

    .line 681
    .line 682
    :cond_9
    :goto_7
    return-void

    .line 683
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
