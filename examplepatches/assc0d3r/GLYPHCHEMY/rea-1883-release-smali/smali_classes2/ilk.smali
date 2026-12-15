.class public final synthetic Lilk;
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
    iput p2, p0, Lilk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lilk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lilk;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lqxi;

    .line 14
    .line 15
    invoke-virtual {p0}, Lqxi;->l()V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :pswitch_0
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 20
    .line 21
    move-object v0, p0

    .line 22
    check-cast v0, Liuh;

    .line 23
    .line 24
    iget-object v0, v0, Liuh;->a:Lium;

    .line 25
    .line 26
    if-eqz v0, :cond_4

    .line 27
    .line 28
    invoke-virtual {v0}, Lqxi;->m()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_4

    .line 33
    .line 34
    sget-boolean v0, Lmqs;->a:Z

    .line 35
    .line 36
    if-nez v0, :cond_4

    .line 37
    .line 38
    check-cast p0, Lojv;

    .line 39
    .line 40
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    const v0, 0x7f140524

    .line 49
    .line 50
    .line 51
    new-array v1, v2, [Ljava/lang/Object;

    .line 52
    .line 53
    invoke-interface {p0, v0, v1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_1
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Liuc;

    .line 60
    .line 61
    invoke-virtual {p0}, Liuc;->a()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_2
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lity;

    .line 68
    .line 69
    invoke-virtual {p0}, Lity;->a()V

    .line 70
    .line 71
    .line 72
    return-void

    .line 73
    :pswitch_3
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p0, Lity;

    .line 76
    .line 77
    iget-object v0, p0, Lity;->f:Lesv;

    .line 78
    .line 79
    iget-object v0, v0, Lesv;->f:Lest;

    .line 80
    .line 81
    if-nez v0, :cond_0

    .line 82
    .line 83
    sget-object v0, Lest;->a:Lest;

    .line 84
    .line 85
    :cond_0
    iget-object p0, p0, Lity;->b:Liuc;

    .line 86
    .line 87
    iget-object p0, p0, Liuc;->f:Liqf;

    .line 88
    .line 89
    invoke-virtual {p0, v0}, Liqf;->f(Lest;)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_4
    sget-object v0, Litv;->b:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    check-cast v0, Lxhd;

    .line 100
    .line 101
    const/16 v1, 0x59

    .line 102
    .line 103
    const-string v2, "NgaKeyboardLanguageSwitcher.java"

    .line 104
    .line 105
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/shared/NgaKeyboardLanguageSwitcher"

    .line 106
    .line 107
    const-string v4, "performKeyboardLanguageSwitch"

    .line 108
    .line 109
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    check-cast v0, Lxhd;

    .line 114
    .line 115
    const-string v1, "Could not switch IME to %s [SDG]"

    .line 116
    .line 117
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 118
    .line 119
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :pswitch_5
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Lisv;

    .line 126
    .line 127
    invoke-virtual {p0}, Lisv;->a()V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p0}, Lisv;->k()V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :pswitch_6
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p0, Liqf;

    .line 137
    .line 138
    iget-object p0, p0, Liqf;->D:Loki;

    .line 139
    .line 140
    if-eqz p0, :cond_4

    .line 141
    .line 142
    invoke-static {}, Lojj;->b()Lojj;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    new-instance v2, Lqey;

    .line 147
    .line 148
    const/16 v4, -0x27bb

    .line 149
    .line 150
    invoke-direct {v2, v4, v3, v3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v0, v2}, Lojj;->o(Lqey;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :pswitch_7
    invoke-static {}, Lipw;->a()Lipu;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    iget-boolean v0, v0, Lipu;->d:Z

    .line 165
    .line 166
    if-eqz v0, :cond_4

    .line 167
    .line 168
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Liqf;

    .line 171
    .line 172
    iget-object p0, p0, Liqf;->D:Loki;

    .line 173
    .line 174
    if-eqz p0, :cond_4

    .line 175
    .line 176
    invoke-static {}, Lojj;->b()Lojj;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v2, Lqey;

    .line 181
    .line 182
    const/16 v4, -0x27b7

    .line 183
    .line 184
    invoke-direct {v2, v4, v3, v3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v0, v2}, Lojj;->o(Lqey;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :pswitch_8
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast p0, Lfzc;

    .line 197
    .line 198
    iget-object p0, p0, Lfzc;->a:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast p0, Lisv;

    .line 201
    .line 202
    invoke-virtual {p0}, Lisv;->a()V

    .line 203
    .line 204
    .line 205
    return-void

    .line 206
    :pswitch_9
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast p0, Lfzc;

    .line 209
    .line 210
    iget-object p0, p0, Lfzc;->a:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast p0, Lisv;

    .line 213
    .line 214
    invoke-virtual {p0}, Lisv;->a()V

    .line 215
    .line 216
    .line 217
    return-void

    .line 218
    :pswitch_a
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast p0, Landroid/speech/tts/TextToSpeech;

    .line 221
    .line 222
    invoke-virtual {p0}, Landroid/speech/tts/TextToSpeech;->shutdown()V

    .line 223
    .line 224
    .line 225
    return-void

    .line 226
    :pswitch_b
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast p0, Lhez;

    .line 229
    .line 230
    iget-object p0, p0, Lhez;->s:Lhgj;

    .line 231
    .line 232
    if-eqz p0, :cond_4

    .line 233
    .line 234
    iget-object v0, p0, Lhgj;->b:Lhfy;

    .line 235
    .line 236
    move-object v1, v0

    .line 237
    check-cast v1, Lhfq;

    .line 238
    .line 239
    iget-boolean v4, v1, Lhfq;->m:Z

    .line 240
    .line 241
    if-eqz v4, :cond_1

    .line 242
    .line 243
    iput-boolean v2, v1, Lhfq;->m:Z

    .line 244
    .line 245
    check-cast v0, Lpgl;

    .line 246
    .line 247
    invoke-virtual {v0}, Lpgl;->j()V

    .line 248
    .line 249
    .line 250
    iput-object v3, v1, Lhfq;->l:Lhem;

    .line 251
    .line 252
    invoke-virtual {v1}, Lhfq;->e()V

    .line 253
    .line 254
    .line 255
    :cond_1
    iget-object p0, p0, Lhgj;->c:Lhfy;

    .line 256
    .line 257
    move-object v0, p0

    .line 258
    check-cast v0, Lhfr;

    .line 259
    .line 260
    iget-boolean v1, v0, Lhfr;->a:Z

    .line 261
    .line 262
    if-eqz v1, :cond_4

    .line 263
    .line 264
    iput-boolean v2, v0, Lhfr;->a:Z

    .line 265
    .line 266
    check-cast p0, Lipv;

    .line 267
    .line 268
    invoke-virtual {p0}, Lipv;->e()V

    .line 269
    .line 270
    .line 271
    return-void

    .line 272
    :pswitch_c
    sget-object v0, Liqx;->a:Lxhg;

    .line 273
    .line 274
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 275
    .line 276
    if-eqz p0, :cond_4

    .line 277
    .line 278
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 279
    .line 280
    .line 281
    return-void

    .line 282
    :pswitch_d
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast p0, Lipb;

    .line 285
    .line 286
    iget-object v0, p0, Lipb;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 287
    .line 288
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 289
    .line 290
    .line 291
    move-result v0

    .line 292
    if-eqz v0, :cond_2

    .line 293
    .line 294
    sget-object p0, Lipb;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    check-cast p0, Lxhd;

    .line 301
    .line 302
    const/16 v0, 0xfa

    .line 303
    .line 304
    const-string v1, "P13nPostProcessor.java"

    .line 305
    .line 306
    const-string v2, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 307
    .line 308
    const-string v3, "preWarm"

    .line 309
    .line 310
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    check-cast p0, Lxhd;

    .line 315
    .line 316
    const-string v0, "Pre-warming aborted: post-processor closed [news3]"

    .line 317
    .line 318
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    return-void

    .line 322
    :cond_2
    iget-object p0, p0, Lipb;->e:Lwyx;

    .line 323
    .line 324
    :goto_0
    move-object v0, p0

    .line 325
    check-cast v0, Lxed;

    .line 326
    .line 327
    iget v0, v0, Lxed;->d:I

    .line 328
    .line 329
    if-ge v2, v0, :cond_4

    .line 330
    .line 331
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    check-cast v0, Lipc;

    .line 336
    .line 337
    invoke-interface {v0}, Lipc;->e()Z

    .line 338
    .line 339
    .line 340
    move-result v1

    .line 341
    if-eqz v1, :cond_3

    .line 342
    .line 343
    invoke-interface {v0}, Lipc;->d()V

    .line 344
    .line 345
    .line 346
    :cond_3
    add-int/lit8 v2, v2, 0x1

    .line 347
    .line 348
    goto :goto_0

    .line 349
    :pswitch_e
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast p0, Liny;

    .line 352
    .line 353
    iput-object v3, p0, Liny;->t:Lycd;

    .line 354
    .line 355
    invoke-virtual {p0}, Liny;->l()Z

    .line 356
    .line 357
    .line 358
    move-result v0

    .line 359
    if-nez v0, :cond_4

    .line 360
    .line 361
    sget-object v0, Liny;->a:Lxhg;

    .line 362
    .line 363
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    check-cast v0, Lxhd;

    .line 368
    .line 369
    const/16 v1, 0x378

    .line 370
    .line 371
    const-string v2, "NetworkSpeechRecognizer.java"

    .line 372
    .line 373
    const-string v3, "com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer"

    .line 374
    .line 375
    const-string v4, "cancelCallsIfStillOpenAfterStop"

    .line 376
    .line 377
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    check-cast v0, Lxhd;

    .line 382
    .line 383
    const-string v1, "S3 calls still open %s after stop, cancelling them [news3]"

    .line 384
    .line 385
    sget-object v2, Liny;->b:Lj$/time/Duration;

    .line 386
    .line 387
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    new-instance v0, Linw;

    .line 391
    .line 392
    const-string v1, "S3 calls still open after stop"

    .line 393
    .line 394
    invoke-direct {v0, v1}, Linw;-><init>(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {p0, v0}, Liny;->g(Ljava/lang/Exception;)V

    .line 398
    .line 399
    .line 400
    goto :goto_1

    .line 401
    :pswitch_f
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast p0, Liny;

    .line 404
    .line 405
    iget-object p0, p0, Liny;->e:Landroid/content/Context;

    .line 406
    .line 407
    invoke-static {p0}, Lsnb;->a(Landroid/content/Context;)V

    .line 408
    .line 409
    .line 410
    goto :goto_1

    .line 411
    :pswitch_10
    new-instance v0, Ljava/lang/Exception;

    .line 412
    .line 413
    const-string v1, "AUDIO"

    .line 414
    .line 415
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast p0, Liny;

    .line 421
    .line 422
    iget-object v2, p0, Liny;->p:Ljava/util/concurrent/atomic/AtomicReference;

    .line 423
    .line 424
    invoke-static {v2, v0}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 425
    .line 426
    .line 427
    new-instance v0, Ljava/lang/Exception;

    .line 428
    .line 429
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    invoke-virtual {p0, v0}, Liny;->g(Ljava/lang/Exception;)V

    .line 433
    .line 434
    .line 435
    goto :goto_1

    .line 436
    :pswitch_11
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast p0, Lpbv;

    .line 439
    .line 440
    iget-object p0, p0, Lpbv;->a:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 443
    .line 444
    const/4 v0, 0x1

    .line 445
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->z(Z)V

    .line 446
    .line 447
    .line 448
    goto :goto_1

    .line 449
    :pswitch_12
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 450
    .line 451
    check-cast p0, Lpbv;

    .line 452
    .line 453
    iget-object p0, p0, Lpbv;->a:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 456
    .line 457
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 458
    .line 459
    invoke-interface {p0, v2}, Lpac;->x(Z)V

    .line 460
    .line 461
    .line 462
    goto :goto_1

    .line 463
    :pswitch_13
    iget-object p0, p0, Lilk;->a:Ljava/lang/Object;

    .line 464
    .line 465
    invoke-interface {p0}, Lozz;->j()V

    .line 466
    .line 467
    .line 468
    :cond_4
    :goto_1
    return-void

    .line 469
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
