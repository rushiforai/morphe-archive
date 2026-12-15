.class public final synthetic Lfbg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfbg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfbg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 11

    .line 1
    iget v0, p0, Lfbg;->$cid:I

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
    move-object v5, p1

    .line 10
    move-object p1, v5

    .line 11
    check-cast p1, Lojj;

    .line 12
    .line 13
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :pswitch_0
    check-cast p1, Lojj;

    .line 20
    .line 21
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Loki;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_1
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 30
    .line 31
    sget v0, Lcom/google/android/apps/inputmethod/libs/chinese/ime/hmm/AbstractHmmChineseDecodeProcessor;->m:I

    .line 32
    .line 33
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lhkq;

    .line 36
    .line 37
    iget-object v0, p0, Lhkq;->a:Ljava/lang/String;

    .line 38
    .line 39
    iget-object v1, p0, Lhkq;->b:[Ljava/lang/String;

    .line 40
    .line 41
    iget-object p0, p0, Lhkq;->c:[I

    .line 42
    .line 43
    invoke-virtual {p1, v1, p0, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->c([Ljava/lang/String;[ILjava/lang/String;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_2
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 48
    .line 49
    sget v0, Lcom/google/android/apps/inputmethod/libs/chinese/ime/hmm/AbstractHmmChineseDecodeProcessor;->m:I

    .line 50
    .line 51
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lhkq;

    .line 54
    .line 55
    iget-object v0, p0, Lhkq;->a:Ljava/lang/String;

    .line 56
    .line 57
    iget-object v1, p0, Lhkq;->b:[Ljava/lang/String;

    .line 58
    .line 59
    iget-object p0, p0, Lhkq;->c:[I

    .line 60
    .line 61
    invoke-virtual {p1, v1, p0, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->c([Ljava/lang/String;[ILjava/lang/String;)V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_3
    check-cast p1, Loyr;

    .line 66
    .line 67
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lfop;

    .line 70
    .line 71
    iget-object p1, p0, Lfop;->c:Lmph;

    .line 72
    .line 73
    invoke-interface {p1}, Lmph;->e()Lj$/time/Instant;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iget-object v0, p0, Lfop;->e:Lj$/time/Instant;

    .line 78
    .line 79
    sget-object v2, Lfop;->a:Lj$/time/Duration;

    .line 80
    .line 81
    invoke-virtual {v0, v2}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-virtual {p1, v0}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-nez p1, :cond_3

    .line 90
    .line 91
    invoke-virtual {p0}, Lfop;->b()I

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    if-nez p1, :cond_0

    .line 96
    .line 97
    invoke-virtual {p0, v1}, Lfop;->c(I)V

    .line 98
    .line 99
    .line 100
    :cond_0
    iget-object p0, p0, Lfop;->b:Lqhw;

    .line 101
    .line 102
    sget-object p1, Lfot;->c:Lfot;

    .line 103
    .line 104
    new-array v0, v3, [Ljava/lang/Object;

    .line 105
    .line 106
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    return-void

    .line 110
    :pswitch_4
    check-cast p1, Ljava/lang/Boolean;

    .line 111
    .line 112
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 113
    .line 114
    .line 115
    move-result p1

    .line 116
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lfol;

    .line 119
    .line 120
    invoke-virtual {p0, p1, v2}, Lfol;->g(ZLjava/lang/Throwable;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_5
    check-cast p1, Loyr;

    .line 125
    .line 126
    sget-object v0, Lfmv;->a:Lxhg;

    .line 127
    .line 128
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lxhd;

    .line 133
    .line 134
    const/16 v1, 0x329

    .line 135
    .line 136
    const-string v2, "DefaultAgenticDictationPromoManager.java"

    .line 137
    .line 138
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 139
    .line 140
    const-string v5, "onTooltipDismissed"

    .line 141
    .line 142
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lxhd;

    .line 147
    .line 148
    const-string v1, "Promo banner tooltip dismissed via source: %s"

    .line 149
    .line 150
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Lfmv;

    .line 156
    .line 157
    iput-boolean v3, p0, Lfmv;->d:Z

    .line 158
    .line 159
    invoke-virtual {p0}, Lfmv;->h()V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_6
    check-cast p1, Landroid/content/Context;

    .line 164
    .line 165
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Lflt;

    .line 168
    .line 169
    iget-object v0, p0, Lflt;->l:Lndy;

    .line 170
    .line 171
    if-nez v0, :cond_3

    .line 172
    .line 173
    new-instance v0, Lfln;

    .line 174
    .line 175
    invoke-direct {v0, p0}, Lfln;-><init>(Lflt;)V

    .line 176
    .line 177
    .line 178
    iput-object v0, p0, Lflt;->l:Lndy;

    .line 179
    .line 180
    iget-object p0, p0, Lflt;->l:Lndy;

    .line 181
    .line 182
    invoke-virtual {p0}, Lndy;->g()V

    .line 183
    .line 184
    .line 185
    const-string p0, "offline_mode_info_dialog"

    .line 186
    .line 187
    sget-object v0, Lnds;->a:Lndt;

    .line 188
    .line 189
    invoke-interface {v0, p1, p0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 194
    .line 195
    new-instance v0, Leqe;

    .line 196
    .line 197
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 198
    .line 199
    const/16 v1, 0xf

    .line 200
    .line 201
    invoke-direct {v0, p0, p1, v1}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    check-cast p0, Lfjh;

    .line 205
    .line 206
    iget-object p0, p0, Lfjh;->d:Lycf;

    .line 207
    .line 208
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 209
    .line 210
    .line 211
    return-void

    .line 212
    :pswitch_8
    check-cast p1, Landroid/content/Context;

    .line 213
    .line 214
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast p0, Lfiu;

    .line 217
    .line 218
    iget-object p0, p0, Lfiu;->t:Lflj;

    .line 219
    .line 220
    if-eqz p0, :cond_3

    .line 221
    .line 222
    invoke-virtual {p0, p1}, Lflj;->d(Landroid/content/Context;)V

    .line 223
    .line 224
    .line 225
    return-void

    .line 226
    :pswitch_9
    check-cast p1, Lflr;

    .line 227
    .line 228
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 229
    .line 230
    check-cast p0, Lfiu;

    .line 231
    .line 232
    invoke-virtual {p0, p1, v3}, Lfiu;->E(Lflr;Z)Z

    .line 233
    .line 234
    .line 235
    return-void

    .line 236
    :pswitch_a
    check-cast p1, Lojj;

    .line 237
    .line 238
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast p0, Lfgp;

    .line 241
    .line 242
    const-string v0, ""

    .line 243
    .line 244
    invoke-virtual {p0, v0, v3}, Lfgp;->n(Ljava/lang/String;Z)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {p1}, Lojj;->a()I

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    const/16 v2, -0x274c

    .line 252
    .line 253
    if-ne v0, v2, :cond_1

    .line 254
    .line 255
    invoke-virtual {p0, v1}, Lfgp;->i(Z)V

    .line 256
    .line 257
    .line 258
    return-void

    .line 259
    :cond_1
    iget-object p0, p0, Lfgp;->X:Loki;

    .line 260
    .line 261
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 262
    .line 263
    .line 264
    return-void

    .line 265
    :pswitch_b
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Lvqp;

    .line 268
    .line 269
    iget-object p0, p0, Lvqp;->b:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p1, Ljava/lang/String;

    .line 272
    .line 273
    check-cast p0, Lfgp;

    .line 274
    .line 275
    invoke-virtual {p0, p1, v3}, Lfgp;->n(Ljava/lang/String;Z)V

    .line 276
    .line 277
    .line 278
    return-void

    .line 279
    :pswitch_c
    check-cast p1, Landroid/graphics/Canvas;

    .line 280
    .line 281
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 284
    .line 285
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->b(Landroid/graphics/Canvas;)V

    .line 286
    .line 287
    .line 288
    return-void

    .line 289
    :pswitch_d
    check-cast p1, Landroid/graphics/Canvas;

    .line 290
    .line 291
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 294
    .line 295
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->a(Landroid/graphics/Canvas;)V

    .line 296
    .line 297
    .line 298
    return-void

    .line 299
    :pswitch_e
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p1, Lwim;

    .line 302
    .line 303
    move-object v0, p0

    .line 304
    check-cast v0, Lojv;

    .line 305
    .line 306
    invoke-virtual {v0}, Lojv;->ah()Z

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    if-nez v0, :cond_3

    .line 311
    .line 312
    sget-object v0, Lffr;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Lxhd;

    .line 319
    .line 320
    const/16 v1, 0x25c

    .line 321
    .line 322
    const-string v2, "SignboardExtension.java"

    .line 323
    .line 324
    const-string v4, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 325
    .line 326
    const-string v5, "onDownloadStatusChanged"

    .line 327
    .line 328
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    move-object v4, v0

    .line 333
    check-cast v4, Lxhd;

    .line 334
    .line 335
    iget-wide v6, p1, Lwim;->d:J

    .line 336
    .line 337
    iget-wide v8, p1, Lwim;->e:J

    .line 338
    .line 339
    const-string v5, "downloading module %d/%d"

    .line 340
    .line 341
    invoke-interface/range {v4 .. v9}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 342
    .line 343
    .line 344
    const-wide/16 v0, 0x0

    .line 345
    .line 346
    cmp-long p1, v8, v0

    .line 347
    .line 348
    if-eqz p1, :cond_2

    .line 349
    .line 350
    const-wide/16 v0, 0x64

    .line 351
    .line 352
    mul-long/2addr v6, v0

    .line 353
    div-long/2addr v6, v8

    .line 354
    long-to-int v3, v6

    .line 355
    :cond_2
    check-cast p0, Lffr;

    .line 356
    .line 357
    iput v3, p0, Lffr;->n:I

    .line 358
    .line 359
    iget-object p0, p0, Lffr;->K:Lfeo;

    .line 360
    .line 361
    iput v3, p0, Lfeo;->c:I

    .line 362
    .line 363
    invoke-virtual {p0}, Lfeo;->c()V

    .line 364
    .line 365
    .line 366
    goto :goto_0

    .line 367
    :pswitch_f
    check-cast p1, Loyr;

    .line 368
    .line 369
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Lfeo;

    .line 372
    .line 373
    iput-object v2, p0, Lfeo;->a:Landroid/widget/TextView;

    .line 374
    .line 375
    goto :goto_0

    .line 376
    :pswitch_10
    check-cast p1, Loyr;

    .line 377
    .line 378
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast p0, Lfeo;

    .line 381
    .line 382
    iput-object v2, p0, Lfeo;->b:Landroid/widget/TextView;

    .line 383
    .line 384
    goto :goto_0

    .line 385
    :pswitch_11
    sget-object v0, Lfbh;->a:Lxhg;

    .line 386
    .line 387
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v4

    .line 391
    const/16 v9, 0x1a9

    .line 392
    .line 393
    const-string v10, "LatinMetricsProcessor.java"

    .line 394
    .line 395
    const-string v6, "Failed to fetch recent emojis"

    .line 396
    .line 397
    const-string v7, "com/google/android/apps/inputmethod/latin/metrics/LatinMetricsProcessor"

    .line 398
    .line 399
    const-string v8, "processPeriodicTaskServiceRun"

    .line 400
    .line 401
    move-object v5, p1

    .line 402
    invoke-static/range {v4 .. v10}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 403
    .line 404
    .line 405
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 406
    .line 407
    check-cast p0, Lfbh;

    .line 408
    .line 409
    invoke-virtual {p0, v3}, Lfbh;->e(I)V

    .line 410
    .line 411
    .line 412
    goto :goto_0

    .line 413
    :pswitch_12
    move-object v5, p1

    .line 414
    invoke-static {v5}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/hardware/SyncFence;

    .line 415
    .line 416
    .line 417
    move-result-object p1

    .line 418
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 419
    .line 420
    if-eqz p0, :cond_3

    .line 421
    .line 422
    new-instance v0, Lcbw;

    .line 423
    .line 424
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 425
    .line 426
    .line 427
    invoke-direct {v0, p1}, Lcbw;-><init>(Landroid/hardware/SyncFence;)V

    .line 428
    .line 429
    .line 430
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    goto :goto_0

    .line 434
    :pswitch_13
    move-object v5, p1

    .line 435
    move-object p1, v5

    .line 436
    check-cast p1, Ljava/lang/Integer;

    .line 437
    .line 438
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 439
    .line 440
    .line 441
    move-result p1

    .line 442
    iget-object p0, p0, Lfbg;->a:Ljava/lang/Object;

    .line 443
    .line 444
    check-cast p0, Lfbh;

    .line 445
    .line 446
    invoke-virtual {p0, p1}, Lfbh;->e(I)V

    .line 447
    .line 448
    .line 449
    :cond_3
    :goto_0
    return-void

    .line 450
    nop

    .line 451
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lfbg;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
