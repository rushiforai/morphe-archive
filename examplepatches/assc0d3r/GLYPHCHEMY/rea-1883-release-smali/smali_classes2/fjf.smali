.class public final synthetic Lfjf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lfjf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfjf;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfjf;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-boolean p3, p0, Lfjf;->a:Z

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;ZI[B)V
    .locals 0

    .line 13
    iput p4, p0, Lfjf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfjf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfjf;->b:Ljava/lang/Object;

    iput-boolean p3, p0, Lfjf;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ZLjava/lang/Object;I)V
    .locals 0

    .line 14
    iput p4, p0, Lfjf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfjf;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lfjf;->a:Z

    iput-object p3, p0, Lfjf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ZLjava/lang/Object;I[B)V
    .locals 0

    .line 15
    iput p4, p0, Lfjf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfjf;->c:Ljava/lang/Object;

    iput-boolean p2, p0, Lfjf;->a:Z

    iput-object p3, p0, Lfjf;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(ZLandroid/content/Context;Landroid/content/Intent;I)V
    .locals 0

    .line 16
    iput p4, p0, Lfjf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Lfjf;->a:Z

    iput-object p2, p0, Lfjf;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfjf;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 12

    .line 1
    iget v0, p0, Lfjf;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iget-boolean v3, p0, Lfjf;->a:Z

    .line 11
    .line 12
    if-eqz v3, :cond_19

    .line 13
    .line 14
    move-object v3, v0

    .line 15
    check-cast v3, Landroid/content/Context;

    .line 16
    .line 17
    const-string v4, "Note: Sharing audio older than 24h. Please verify content."

    .line 18
    .line 19
    invoke-static {v3, v2, v4, v1}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 20
    .line 21
    .line 22
    goto/16 :goto_8

    .line 23
    .line 24
    :pswitch_0
    iget-boolean v0, p0, Lfjf;->a:Z

    .line 25
    .line 26
    iget-object v1, p0, Lfjf;->c:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v2, Ltlg;

    .line 29
    .line 30
    check-cast v1, Lpgo;

    .line 31
    .line 32
    invoke-direct {v2, v1, v0}, Ltlg;-><init>(Lpgo;Z)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Ltli;

    .line 38
    .line 39
    iput-object v2, p0, Ltli;->s:Ltlg;

    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_1
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v0, Ltfv;

    .line 45
    .line 46
    iget-object v0, v0, Ltfv;->a:Ltfx;

    .line 47
    .line 48
    iget-boolean v1, v0, Ltfx;->p:Z

    .line 49
    .line 50
    const-string v3, "handleSetIsLangIdThinking"

    .line 51
    .line 52
    if-eqz v1, :cond_0

    .line 53
    .line 54
    sget-object p0, Ltfx;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    const/16 v1, 0x299

    .line 63
    .line 64
    const-string v2, "Oration.java"

    .line 65
    .line 66
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$OrationAsrEventProcessor"

    .line 67
    .line 68
    invoke-interface {p0, v4, v3, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    iget-object v0, v0, Ltfx;->q:Ljava/lang/String;

    .line 75
    .line 76
    const-string v1, "%s stopped, ignoring handleSetIsLangIdThinking [SD]"

    .line 77
    .line 78
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :cond_0
    iget-object v1, p0, Lfjf;->b:Ljava/lang/Object;

    .line 83
    .line 84
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 85
    .line 86
    iget-object v0, v0, Ltfx;->e:Ltgj;

    .line 87
    .line 88
    sget-object v4, Ltgj;->a:Lxhg;

    .line 89
    .line 90
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    check-cast v4, Lxhd;

    .line 95
    .line 96
    const/16 v5, 0xbf

    .line 97
    .line 98
    const-string v6, "ProcessingQueue.java"

    .line 99
    .line 100
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/ProcessingQueue"

    .line 101
    .line 102
    invoke-interface {v4, v7, v3, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    check-cast v3, Lxhd;

    .line 107
    .line 108
    const-string v4, "#handleSetIsLangIdThinking: %s [SD]"

    .line 109
    .line 110
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    invoke-interface {v3, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    new-instance v3, Lya;

    .line 118
    .line 119
    new-instance v4, Ltgf;

    .line 120
    .line 121
    check-cast v1, Lj$/util/Optional;

    .line 122
    .line 123
    invoke-direct {v4, p0, v1, v2}, Ltgf;-><init>(ZLj$/util/Optional;I)V

    .line 124
    .line 125
    .line 126
    invoke-direct {v3, v4}, Lya;-><init>(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0, v3}, Ltgj;->h(Lya;)V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :pswitch_2
    sget-object v0, Ltfk;->a:Lxhg;

    .line 134
    .line 135
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lxhd;

    .line 140
    .line 141
    const/16 v1, 0x215

    .line 142
    .line 143
    const-string v2, "AsrSession.java"

    .line 144
    .line 145
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 146
    .line 147
    const-string v4, "setIsLangIdThinking"

    .line 148
    .line 149
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Lxhd;

    .line 154
    .line 155
    iget-boolean v1, p0, Lfjf;->a:Z

    .line 156
    .line 157
    const-string v2, "setIsLangIdThinking %s [SD]"

    .line 158
    .line 159
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 167
    .line 168
    check-cast v0, Lacjv;

    .line 169
    .line 170
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v0, Ltfk;

    .line 173
    .line 174
    iget-object v0, v0, Ltfk;->b:Lspw;

    .line 175
    .line 176
    iget-object p0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast p0, Lj$/util/Optional;

    .line 179
    .line 180
    invoke-interface {v0, v1, p0}, Lspw;->f(ZLj$/util/Optional;)V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :pswitch_3
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v0, Ltai;

    .line 187
    .line 188
    iget-object v0, v0, Ltai;->m:Ltba;

    .line 189
    .line 190
    iget-object v1, p0, Lfjf;->b:Ljava/lang/Object;

    .line 191
    .line 192
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 193
    .line 194
    check-cast v1, Lj$/util/Optional;

    .line 195
    .line 196
    invoke-interface {v0, p0, v1}, Ltba;->c(ZLj$/util/Optional;)V

    .line 197
    .line 198
    .line 199
    return-void

    .line 200
    :pswitch_4
    iget-object v0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast v0, Ltai;

    .line 203
    .line 204
    invoke-virtual {v0}, Ltai;->F()V

    .line 205
    .line 206
    .line 207
    iget-boolean v1, p0, Lfjf;->a:Z

    .line 208
    .line 209
    if-eqz v1, :cond_5

    .line 210
    .line 211
    iget-object v3, v0, Ltai;->i:Ltas;

    .line 212
    .line 213
    invoke-virtual {v3}, Ltas;->b()Lkyi;

    .line 214
    .line 215
    .line 216
    move-result-object v3

    .line 217
    iget-boolean v4, v3, Lkyi;->c:Z

    .line 218
    .line 219
    if-eqz v4, :cond_1

    .line 220
    .line 221
    iget-object v4, v0, Ltai;->m:Ltba;

    .line 222
    .line 223
    invoke-interface {v4}, Ltba;->j()V

    .line 224
    .line 225
    .line 226
    :cond_1
    iget v3, v3, Lkyi;->b:I

    .line 227
    .line 228
    invoke-static {v3}, Lkyh;->b(I)Lkyh;

    .line 229
    .line 230
    .line 231
    move-result-object v4

    .line 232
    if-nez v4, :cond_2

    .line 233
    .line 234
    sget-object v4, Lkyh;->j:Lkyh;

    .line 235
    .line 236
    :cond_2
    sget-object v5, Lkyh;->f:Lkyh;

    .line 237
    .line 238
    if-eq v4, v5, :cond_4

    .line 239
    .line 240
    invoke-static {v3}, Lkyh;->b(I)Lkyh;

    .line 241
    .line 242
    .line 243
    move-result-object v3

    .line 244
    if-nez v3, :cond_3

    .line 245
    .line 246
    sget-object v3, Lkyh;->j:Lkyh;

    .line 247
    .line 248
    :cond_3
    sget-object v4, Lkyh;->g:Lkyh;

    .line 249
    .line 250
    if-ne v3, v4, :cond_5

    .line 251
    .line 252
    :cond_4
    iget-object v3, v0, Ltai;->m:Ltba;

    .line 253
    .line 254
    invoke-interface {v3}, Ltba;->i()V

    .line 255
    .line 256
    .line 257
    :cond_5
    invoke-virtual {v0}, Ltai;->J()Z

    .line 258
    .line 259
    .line 260
    move-result v3

    .line 261
    if-eqz v3, :cond_6

    .line 262
    .line 263
    iget-object v4, v0, Ltai;->j:Labso;

    .line 264
    .line 265
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v4

    .line 269
    check-cast v4, Lszv;

    .line 270
    .line 271
    invoke-interface {v4}, Lszv;->h()Lycb;

    .line 272
    .line 273
    .line 274
    move-result-object v4

    .line 275
    new-array v5, v2, [Ljava/lang/Object;

    .line 276
    .line 277
    const-string v6, "Education handling for onUtteranceTextUpdated failed. [SD]"

    .line 278
    .line 279
    invoke-static {v4, v6, v5}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    :cond_6
    iget-object p0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 283
    .line 284
    iget-object v4, v0, Ltai;->i:Ltas;

    .line 285
    .line 286
    const-string v5, "text"

    .line 287
    .line 288
    invoke-static {p0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    new-instance v5, Ltal;

    .line 292
    .line 293
    check-cast p0, Lkxw;

    .line 294
    .line 295
    invoke-direct {v5, v1, p0, v2}, Ltal;-><init>(ZLkxw;I)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {v4, v5}, Ltas;->j(Lacxs;)V

    .line 299
    .line 300
    .line 301
    iget-object v5, v4, Ltas;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 302
    .line 303
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v5

    .line 307
    check-cast v5, Ltaq;

    .line 308
    .line 309
    iget-object v5, v5, Ltaq;->j:Lwyx;

    .line 310
    .line 311
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 312
    .line 313
    .line 314
    move-result-object v5

    .line 315
    new-instance v6, Lssl;

    .line 316
    .line 317
    const/16 v7, 0xd

    .line 318
    .line 319
    invoke-direct {v6, v7}, Lssl;-><init>(I)V

    .line 320
    .line 321
    .line 322
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 323
    .line 324
    .line 325
    move-result v5

    .line 326
    if-eqz v5, :cond_7

    .line 327
    .line 328
    sget-object v5, Ltai;->d:Lj$/time/Duration;

    .line 329
    .line 330
    goto :goto_0

    .line 331
    :cond_7
    sget-object v5, Ltai;->c:Lj$/time/Duration;

    .line 332
    .line 333
    :goto_0
    iget-object v6, v0, Ltai;->m:Ltba;

    .line 334
    .line 335
    iget-object v7, v0, Ltai;->h:Labso;

    .line 336
    .line 337
    invoke-interface {v7}, Labso;->get()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v7

    .line 341
    check-cast v7, Laalr;

    .line 342
    .line 343
    invoke-virtual {v4}, Ltas;->d()Ltaq;

    .line 344
    .line 345
    .line 346
    move-result-object v8

    .line 347
    invoke-virtual {v7, v8}, Laalr;->i(Ltaq;)Lycb;

    .line 348
    .line 349
    .line 350
    move-result-object v7

    .line 351
    const-string v8, "listening"

    .line 352
    .line 353
    invoke-interface {v6, v7, v8, v5}, Ltba;->h(Lycb;Ljava/lang/String;Lj$/time/Duration;)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v4}, Ltas;->c()Ltan;

    .line 357
    .line 358
    .line 359
    move-result-object v4

    .line 360
    iget-boolean v4, v4, Ltan;->a:Z

    .line 361
    .line 362
    if-eqz v4, :cond_8

    .line 363
    .line 364
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 365
    .line 366
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 367
    .line 368
    .line 369
    move-result-object v3

    .line 370
    goto :goto_1

    .line 371
    :cond_8
    if-eqz v3, :cond_9

    .line 372
    .line 373
    iget-object v3, v0, Ltai;->j:Labso;

    .line 374
    .line 375
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v3

    .line 379
    check-cast v3, Lszv;

    .line 380
    .line 381
    invoke-interface {v3}, Lszv;->m()Lycb;

    .line 382
    .line 383
    .line 384
    move-result-object v3

    .line 385
    goto :goto_1

    .line 386
    :cond_9
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 387
    .line 388
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 389
    .line 390
    .line 391
    move-result-object v3

    .line 392
    :goto_1
    new-instance v4, Ltah;

    .line 393
    .line 394
    invoke-direct {v4, v0, p0, v1, v2}, Ltah;-><init>(Ltai;Lkxw;ZI)V

    .line 395
    .line 396
    .line 397
    iget-object p0, v0, Ltai;->l:Ljava/util/concurrent/Executor;

    .line 398
    .line 399
    invoke-static {v3, v4, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    new-array v0, v2, [Ljava/lang/Object;

    .line 404
    .line 405
    const-string v1, "Education handling for emoji suggestions failed. [SD]"

    .line 406
    .line 407
    invoke-static {p0, v1, v0}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 408
    .line 409
    .line 410
    return-void

    .line 411
    :pswitch_5
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 412
    .line 413
    check-cast v0, Loxu;

    .line 414
    .line 415
    iget-object v1, v0, Loxu;->c:Ljava/util/Map;

    .line 416
    .line 417
    iget-object v2, p0, Lfjf;->b:Ljava/lang/Object;

    .line 418
    .line 419
    invoke-interface {v1, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v1

    .line 423
    if-eqz v1, :cond_1a

    .line 424
    .line 425
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 426
    .line 427
    iget-object v1, v0, Loxu;->d:Lhka;

    .line 428
    .line 429
    check-cast v2, Ljava/lang/String;

    .line 430
    .line 431
    invoke-virtual {v1, v2}, Lhka;->k(Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    if-eqz p0, :cond_1a

    .line 435
    .line 436
    invoke-virtual {v0}, Loxu;->e()V

    .line 437
    .line 438
    .line 439
    return-void

    .line 440
    :pswitch_6
    iget-boolean v0, p0, Lfjf;->a:Z

    .line 441
    .line 442
    iget-object v1, p0, Lfjf;->b:Ljava/lang/Object;

    .line 443
    .line 444
    iget-object p0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p0, Lokc;

    .line 447
    .line 448
    check-cast v1, Ljava/lang/Class;

    .line 449
    .line 450
    invoke-virtual {p0, v1, v0}, Lokc;->m(Ljava/lang/Class;Z)V

    .line 451
    .line 452
    .line 453
    return-void

    .line 454
    :pswitch_7
    iget-object v0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast v0, Lmsi;

    .line 457
    .line 458
    iget-object v0, v0, Lmsi;->b:Lmsk;

    .line 459
    .line 460
    invoke-virtual {v0}, Lmsk;->c()V

    .line 461
    .line 462
    .line 463
    iget-object v1, p0, Lfjf;->c:Ljava/lang/Object;

    .line 464
    .line 465
    check-cast v1, Landroid/view/View;

    .line 466
    .line 467
    const v2, 0x7f0b03e9

    .line 468
    .line 469
    .line 470
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 471
    .line 472
    .line 473
    move-result-object v2

    .line 474
    check-cast v2, Landroid/view/ViewGroup;

    .line 475
    .line 476
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getWidth()I

    .line 477
    .line 478
    .line 479
    move-result v3

    .line 480
    int-to-float v3, v3

    .line 481
    const/high16 v4, 0x40000000    # 2.0f

    .line 482
    .line 483
    div-float/2addr v3, v4

    .line 484
    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->setPivotX(F)V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getHeight()I

    .line 488
    .line 489
    .line 490
    move-result v3

    .line 491
    int-to-float v3, v3

    .line 492
    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->setPivotY(F)V

    .line 493
    .line 494
    .line 495
    new-instance v3, Lbwe;

    .line 496
    .line 497
    sget-object v4, Lbwe;->d:Lbvy;

    .line 498
    .line 499
    const/high16 v5, 0x3f800000    # 1.0f

    .line 500
    .line 501
    invoke-direct {v3, v2, v4, v5}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 502
    .line 503
    .line 504
    new-instance v4, Lbwe;

    .line 505
    .line 506
    sget-object v6, Lbwe;->e:Lbvy;

    .line 507
    .line 508
    invoke-direct {v4, v2, v6, v5}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 509
    .line 510
    .line 511
    new-instance v6, Lbwf;

    .line 512
    .line 513
    invoke-direct {v6, v5}, Lbwf;-><init>(F)V

    .line 514
    .line 515
    .line 516
    invoke-virtual {v6, v5}, Lbwf;->c(F)V

    .line 517
    .line 518
    .line 519
    const/high16 v5, 0x44480000    # 800.0f

    .line 520
    .line 521
    invoke-virtual {v6, v5}, Lbwf;->e(F)V

    .line 522
    .line 523
    .line 524
    iput-object v6, v3, Lbwe;->t:Lbwf;

    .line 525
    .line 526
    const/high16 v5, 0x41200000    # 10.0f

    .line 527
    .line 528
    iput v5, v3, Lbvz;->l:F

    .line 529
    .line 530
    iput-object v6, v4, Lbwe;->t:Lbwf;

    .line 531
    .line 532
    iput v5, v4, Lbvz;->l:F

    .line 533
    .line 534
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 535
    .line 536
    new-instance v5, Lmsg;

    .line 537
    .line 538
    invoke-direct {v5, v0, v1, p0}, Lmsg;-><init>(Lmsk;Landroid/view/View;Z)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {v3, v5}, Lbvz;->l(Lbvw;)V

    .line 542
    .line 543
    .line 544
    iput-object v3, v0, Lmsk;->g:Lbwe;

    .line 545
    .line 546
    invoke-static {v2}, Lmsk;->a(Landroid/view/View;)Landroid/view/View;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    const/4 v1, 0x2

    .line 551
    new-array v1, v1, [F

    .line 552
    .line 553
    fill-array-data v1, :array_0

    .line 554
    .line 555
    .line 556
    const-string v2, "alpha"

    .line 557
    .line 558
    invoke-static {p0, v2, v1}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 559
    .line 560
    .line 561
    move-result-object p0

    .line 562
    iget v0, v0, Lmsk;->i:I

    .line 563
    .line 564
    int-to-long v0, v0

    .line 565
    invoke-virtual {p0, v0, v1}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 566
    .line 567
    .line 568
    invoke-virtual {v3}, Lbvz;->j()V

    .line 569
    .line 570
    .line 571
    invoke-virtual {v4}, Lbvz;->j()V

    .line 572
    .line 573
    .line 574
    invoke-virtual {p0}, Landroid/animation/ObjectAnimator;->start()V

    .line 575
    .line 576
    .line 577
    return-void

    .line 578
    :pswitch_8
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 579
    .line 580
    check-cast v0, Lkrl;

    .line 581
    .line 582
    iget-object v0, v0, Lkrl;->i:Lksk;

    .line 583
    .line 584
    invoke-static {}, Lphf;->a()Landroid/content/Context;

    .line 585
    .line 586
    .line 587
    move-result-object v1

    .line 588
    if-eqz v1, :cond_1a

    .line 589
    .line 590
    iget-object v2, v0, Lksk;->c:Lndy;

    .line 591
    .line 592
    if-nez v2, :cond_1a

    .line 593
    .line 594
    iget-object v2, p0, Lfjf;->b:Ljava/lang/Object;

    .line 595
    .line 596
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 597
    .line 598
    new-instance v3, Lksj;

    .line 599
    .line 600
    check-cast v2, Lqey;

    .line 601
    .line 602
    invoke-direct {v3, v0, p0, v2}, Lksj;-><init>(Lksk;ZLqey;)V

    .line 603
    .line 604
    .line 605
    iput-object v3, v0, Lksk;->c:Lndy;

    .line 606
    .line 607
    iget-object p0, v0, Lksk;->c:Lndy;

    .line 608
    .line 609
    invoke-virtual {p0}, Lndy;->g()V

    .line 610
    .line 611
    .line 612
    const-string p0, "VoicePermissionRationale"

    .line 613
    .line 614
    sget-object v0, Lnds;->a:Lndt;

    .line 615
    .line 616
    invoke-interface {v0, v1, p0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 617
    .line 618
    .line 619
    return-void

    .line 620
    :pswitch_9
    iget-boolean v0, p0, Lfjf;->a:Z

    .line 621
    .line 622
    iget-object v1, p0, Lfjf;->c:Ljava/lang/Object;

    .line 623
    .line 624
    if-eqz v0, :cond_a

    .line 625
    .line 626
    iget-object p0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 627
    .line 628
    check-cast p0, Lnok;

    .line 629
    .line 630
    iget-object p0, p0, Lnok;->a:Ljava/lang/Object;

    .line 631
    .line 632
    check-cast p0, Lrrg;

    .line 633
    .line 634
    invoke-virtual {p0}, Lrrg;->s()V

    .line 635
    .line 636
    .line 637
    move-object p0, v1

    .line 638
    check-cast p0, Landroid/content/Context;

    .line 639
    .line 640
    invoke-static {p0}, Lrrg;->u(Landroid/content/Context;)Z

    .line 641
    .line 642
    .line 643
    move-result v0

    .line 644
    if-eqz v0, :cond_a

    .line 645
    .line 646
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 647
    .line 648
    .line 649
    move-result-object p0

    .line 650
    const-string v0, "pref_voice_minimize_click_count"

    .line 651
    .line 652
    const/4 v2, 0x3

    .line 653
    invoke-virtual {p0, v0, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 654
    .line 655
    .line 656
    :cond_a
    check-cast v1, Landroid/content/Context;

    .line 657
    .line 658
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 659
    .line 660
    .line 661
    move-result-object p0

    .line 662
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    const-wide/16 v1, 0x0

    .line 667
    .line 668
    const-string v3, "voice_collapse_button_click_count"

    .line 669
    .line 670
    invoke-virtual {v0, v3, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 671
    .line 672
    .line 673
    move-result-wide v0

    .line 674
    const-wide/16 v4, 0x1

    .line 675
    .line 676
    add-long/2addr v0, v4

    .line 677
    invoke-virtual {p0, v3, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 678
    .line 679
    .line 680
    invoke-static {}, Lmtq;->p()V

    .line 681
    .line 682
    .line 683
    return-void

    .line 684
    :pswitch_a
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 685
    .line 686
    move-object v1, v0

    .line 687
    check-cast v1, Litq;

    .line 688
    .line 689
    iget-object v2, v1, Litq;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 690
    .line 691
    iget-object v3, p0, Lfjf;->b:Ljava/lang/Object;

    .line 692
    .line 693
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 694
    .line 695
    .line 696
    move-result v2

    .line 697
    if-nez v2, :cond_b

    .line 698
    .line 699
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 700
    .line 701
    .line 702
    goto :goto_2

    .line 703
    :cond_b
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 704
    .line 705
    const-string v2, "runDeferredUiIfOrationStillActive"

    .line 706
    .line 707
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/service/OrationRequestObserver"

    .line 708
    .line 709
    const-string v5, "OrationRequestObserver.java"

    .line 710
    .line 711
    if-eqz p0, :cond_c

    .line 712
    .line 713
    sget-object p0, Litq;->c:Lxhg;

    .line 714
    .line 715
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 716
    .line 717
    .line 718
    move-result-object p0

    .line 719
    check-cast p0, Lxhd;

    .line 720
    .line 721
    const/16 v6, 0x1f8

    .line 722
    .line 723
    invoke-interface {p0, v4, v2, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 724
    .line 725
    .line 726
    move-result-object p0

    .line 727
    check-cast p0, Lxhd;

    .line 728
    .line 729
    const-string v2, "Update would have been dropped, but handling regardless [SDG]"

    .line 730
    .line 731
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 732
    .line 733
    .line 734
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 735
    .line 736
    .line 737
    goto :goto_2

    .line 738
    :cond_c
    sget-object p0, Litq;->c:Lxhg;

    .line 739
    .line 740
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 741
    .line 742
    .line 743
    move-result-object p0

    .line 744
    check-cast p0, Lxhd;

    .line 745
    .line 746
    const/16 v3, 0x1fb

    .line 747
    .line 748
    invoke-interface {p0, v4, v2, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 749
    .line 750
    .line 751
    move-result-object p0

    .line 752
    check-cast p0, Lxhd;

    .line 753
    .line 754
    const-string v2, "Dropping update for invalidated oration. [SDG]"

    .line 755
    .line 756
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 757
    .line 758
    .line 759
    :goto_2
    iget-object p0, v1, Litq;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 760
    .line 761
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 762
    .line 763
    .line 764
    move-result p0

    .line 765
    if-nez p0, :cond_1a

    .line 766
    .line 767
    sget-object p0, Litq;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 768
    .line 769
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 770
    .line 771
    .line 772
    move-result-object p0

    .line 773
    if-eq p0, v0, :cond_1a

    .line 774
    .line 775
    sget-object p0, Lkyp;->k:Lkyp;

    .line 776
    .line 777
    invoke-virtual {v1, p0}, Litq;->e(Lkyp;)V

    .line 778
    .line 779
    .line 780
    return-void

    .line 781
    :pswitch_b
    sget-object v0, Lhgh;->a:Lxhg;

    .line 782
    .line 783
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 784
    .line 785
    .line 786
    move-result-object v0

    .line 787
    check-cast v0, Lxhd;

    .line 788
    .line 789
    const/16 v3, 0xf9

    .line 790
    .line 791
    const-string v4, "PromoUiManager.java"

    .line 792
    .line 793
    const-string v5, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoUiManager"

    .line 794
    .line 795
    const-string v6, "createPromoBanner"

    .line 796
    .line 797
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    check-cast v0, Lxhd;

    .line 802
    .line 803
    iget-boolean v3, p0, Lfjf;->a:Z

    .line 804
    .line 805
    const-string v4, "Gen AI voice command promo banner displayed: isVoiceWritingTools=%b"

    .line 806
    .line 807
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 808
    .line 809
    .line 810
    move-result-object v5

    .line 811
    invoke-interface {v0, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 812
    .line 813
    .line 814
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 815
    .line 816
    iget-object p0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 817
    .line 818
    if-eqz v3, :cond_d

    .line 819
    .line 820
    check-cast p0, Lhgh;

    .line 821
    .line 822
    iget-object p0, p0, Lhgh;->g:Lqhw;

    .line 823
    .line 824
    sget-object v3, Lisb;->f:Lisb;

    .line 825
    .line 826
    new-array v1, v1, [Ljava/lang/Object;

    .line 827
    .line 828
    aput-object v0, v1, v2

    .line 829
    .line 830
    invoke-interface {p0, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 831
    .line 832
    .line 833
    return-void

    .line 834
    :cond_d
    check-cast p0, Lhgh;

    .line 835
    .line 836
    iget-object p0, p0, Lhgh;->g:Lqhw;

    .line 837
    .line 838
    sget-object v3, Lisg;->m:Lisg;

    .line 839
    .line 840
    new-array v1, v1, [Ljava/lang/Object;

    .line 841
    .line 842
    aput-object v0, v1, v2

    .line 843
    .line 844
    invoke-interface {p0, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 845
    .line 846
    .line 847
    return-void

    .line 848
    :pswitch_c
    iget-object v0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 849
    .line 850
    check-cast v0, Lgrm;

    .line 851
    .line 852
    iget-object v0, v0, Lgrm;->a:Lgrl;

    .line 853
    .line 854
    if-eqz v0, :cond_1a

    .line 855
    .line 856
    iget-boolean v1, p0, Lfjf;->a:Z

    .line 857
    .line 858
    iget-object p0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 859
    .line 860
    check-cast p0, Lgrj;

    .line 861
    .line 862
    iget-object p0, p0, Lgrj;->e:Lgrc;

    .line 863
    .line 864
    invoke-interface {v0, p0, v1}, Lgrl;->a(Lgrc;Z)V

    .line 865
    .line 866
    .line 867
    return-void

    .line 868
    :pswitch_d
    iget-object v0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 869
    .line 870
    check-cast v0, Lfsl;

    .line 871
    .line 872
    iget-object v1, v0, Lfsl;->k:Lfqx;

    .line 873
    .line 874
    if-eqz v1, :cond_e

    .line 875
    .line 876
    iget-object v2, p0, Lfjf;->c:Ljava/lang/Object;

    .line 877
    .line 878
    check-cast v2, Landroid/net/Uri;

    .line 879
    .line 880
    invoke-virtual {v2}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 881
    .line 882
    .line 883
    move-result-object v2

    .line 884
    invoke-virtual {v1, v2}, Lfqx;->l(Ljava/lang/String;)V

    .line 885
    .line 886
    .line 887
    :cond_e
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 888
    .line 889
    if-eqz p0, :cond_1a

    .line 890
    .line 891
    iget-object p0, v0, Lfsl;->t:Ljava/util/Set;

    .line 892
    .line 893
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 894
    .line 895
    .line 896
    move-result-object p0

    .line 897
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 898
    .line 899
    .line 900
    move-result v0

    .line 901
    if-eqz v0, :cond_1a

    .line 902
    .line 903
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 904
    .line 905
    .line 906
    move-result-object v0

    .line 907
    check-cast v0, Lftg;

    .line 908
    .line 909
    invoke-interface {v0}, Lftg;->I()V

    .line 910
    .line 911
    .line 912
    goto :goto_3

    .line 913
    :pswitch_e
    iget-object v0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 914
    .line 915
    check-cast v0, Lfgp;

    .line 916
    .line 917
    iget-object v3, v0, Lfgp;->m:Lffr;

    .line 918
    .line 919
    invoke-virtual {v3}, Lojv;->ai()Z

    .line 920
    .line 921
    .line 922
    move-result v4

    .line 923
    if-eqz v4, :cond_1a

    .line 924
    .line 925
    iget-object v4, p0, Lfjf;->b:Ljava/lang/Object;

    .line 926
    .line 927
    iget-boolean v5, v0, Lfgp;->H:Z

    .line 928
    .line 929
    const-string v6, " "

    .line 930
    .line 931
    if-eqz v5, :cond_f

    .line 932
    .line 933
    move-object v5, v4

    .line 934
    check-cast v5, Ljava/lang/String;

    .line 935
    .line 936
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 937
    .line 938
    .line 939
    move-result v5

    .line 940
    if-nez v5, :cond_f

    .line 941
    .line 942
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 943
    .line 944
    .line 945
    move-result-object v5

    .line 946
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 947
    .line 948
    .line 949
    move-result-object v5

    .line 950
    goto :goto_4

    .line 951
    :cond_f
    move-object v5, v4

    .line 952
    :goto_4
    move-object v7, v5

    .line 953
    check-cast v7, Ljava/lang/String;

    .line 954
    .line 955
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    .line 956
    .line 957
    .line 958
    move-result v8

    .line 959
    if-nez v8, :cond_10

    .line 960
    .line 961
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 962
    .line 963
    .line 964
    move-result v8

    .line 965
    invoke-virtual {v7, v8}, Ljava/lang/String;->codePointBefore(I)I

    .line 966
    .line 967
    .line 968
    move-result v7

    .line 969
    invoke-static {v7}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 970
    .line 971
    .line 972
    move-result v7

    .line 973
    if-nez v7, :cond_10

    .line 974
    .line 975
    invoke-static {}, Lfgp;->d()Lpfx;

    .line 976
    .line 977
    .line 978
    move-result-object v7

    .line 979
    if-eqz v7, :cond_10

    .line 980
    .line 981
    invoke-virtual {v7}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 982
    .line 983
    .line 984
    move-result-object v7

    .line 985
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 986
    .line 987
    .line 988
    move-result v8

    .line 989
    if-nez v8, :cond_10

    .line 990
    .line 991
    invoke-static {v7, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 992
    .line 993
    .line 994
    move-result v7

    .line 995
    invoke-static {v7}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 996
    .line 997
    .line 998
    move-result v7

    .line 999
    if-eqz v7, :cond_10

    .line 1000
    .line 1001
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v5

    .line 1005
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v5

    .line 1009
    :cond_10
    iget-boolean p0, p0, Lfjf;->a:Z

    .line 1010
    .line 1011
    iget-boolean v6, v3, Lffr;->x:Z

    .line 1012
    .line 1013
    const/4 v7, 0x0

    .line 1014
    if-eqz v6, :cond_12

    .line 1015
    .line 1016
    invoke-static {}, Laakf;->l()Lpho;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v6

    .line 1020
    if-nez v6, :cond_11

    .line 1021
    .line 1022
    move-object v6, v7

    .line 1023
    goto :goto_5

    .line 1024
    :cond_11
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v6

    .line 1028
    :goto_5
    if-eqz v6, :cond_12

    .line 1029
    .line 1030
    iget-object v8, v6, Lskw;->g:Ljava/lang/String;

    .line 1031
    .line 1032
    iget-object v6, v6, Lskw;->j:Ljava/lang/String;

    .line 1033
    .line 1034
    new-instance v9, Ljava/util/Locale;

    .line 1035
    .line 1036
    invoke-static {v8}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v8

    .line 1040
    invoke-static {v6}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v6

    .line 1044
    const-string v10, "sign"

    .line 1045
    .line 1046
    invoke-direct {v9, v8, v6, v10}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 1047
    .line 1048
    .line 1049
    invoke-static {v9, v5}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v6

    .line 1053
    if-eqz p0, :cond_13

    .line 1054
    .line 1055
    instance-of v8, v6, Landroid/text/Spannable;

    .line 1056
    .line 1057
    if-eqz v8, :cond_13

    .line 1058
    .line 1059
    move-object v8, v6

    .line 1060
    check-cast v8, Landroid/text/Spannable;

    .line 1061
    .line 1062
    new-instance v9, Landroid/text/style/UnderlineSpan;

    .line 1063
    .line 1064
    invoke-direct {v9}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 1065
    .line 1066
    .line 1067
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 1068
    .line 1069
    .line 1070
    move-result v10

    .line 1071
    const/16 v11, 0x111

    .line 1072
    .line 1073
    invoke-interface {v8, v9, v2, v10, v11}, Landroid/text/Spannable;->setSpan(Ljava/lang/Object;III)V

    .line 1074
    .line 1075
    .line 1076
    goto :goto_6

    .line 1077
    :cond_12
    move-object v6, v5

    .line 1078
    :cond_13
    :goto_6
    if-eqz p0, :cond_15

    .line 1079
    .line 1080
    iget-boolean v2, v0, Lfgp;->J:Z

    .line 1081
    .line 1082
    if-nez v2, :cond_14

    .line 1083
    .line 1084
    iget-object v2, v0, Lfgp;->K:Lfhg;

    .line 1085
    .line 1086
    invoke-virtual {v2}, Lfhg;->c()V

    .line 1087
    .line 1088
    .line 1089
    iget-object v2, v0, Lfgp;->X:Loki;

    .line 1090
    .line 1091
    invoke-static {v2}, Lpjh;->H(Loki;)Lpfg;

    .line 1092
    .line 1093
    .line 1094
    move-result-object v2

    .line 1095
    invoke-interface {v2}, Lpfg;->b()V

    .line 1096
    .line 1097
    .line 1098
    :cond_14
    iput-boolean v1, v0, Lfgp;->J:Z

    .line 1099
    .line 1100
    iget-object v2, v0, Lfgp;->X:Loki;

    .line 1101
    .line 1102
    const v5, -0xc3501

    .line 1103
    .line 1104
    .line 1105
    invoke-static {v5, v7}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v5

    .line 1109
    invoke-virtual {v2, v5}, Loki;->O(Lojj;)V

    .line 1110
    .line 1111
    .line 1112
    iget-object v5, v0, Lfgp;->K:Lfhg;

    .line 1113
    .line 1114
    invoke-virtual {v5, v6}, Lfhg;->h(Ljava/lang/CharSequence;)V

    .line 1115
    .line 1116
    .line 1117
    invoke-static {v2}, Lpjh;->H(Loki;)Lpfg;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v2

    .line 1121
    invoke-interface {v2, v6}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 1122
    .line 1123
    .line 1124
    goto :goto_7

    .line 1125
    :cond_15
    iput-boolean v2, v0, Lfgp;->J:Z

    .line 1126
    .line 1127
    iget-object v7, v0, Lfgp;->K:Lfhg;

    .line 1128
    .line 1129
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 1130
    .line 1131
    .line 1132
    move-result-object v8

    .line 1133
    invoke-virtual {v7, v8}, Lfhg;->h(Ljava/lang/CharSequence;)V

    .line 1134
    .line 1135
    .line 1136
    invoke-virtual {v7}, Lfhg;->c()V

    .line 1137
    .line 1138
    .line 1139
    iget-object v7, v0, Lfgp;->X:Loki;

    .line 1140
    .line 1141
    invoke-static {v7}, Lpjh;->H(Loki;)Lpfg;

    .line 1142
    .line 1143
    .line 1144
    move-result-object v7

    .line 1145
    invoke-interface {v7, v6}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 1146
    .line 1147
    .line 1148
    move-object v6, v4

    .line 1149
    check-cast v6, Ljava/lang/String;

    .line 1150
    .line 1151
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 1152
    .line 1153
    .line 1154
    move-result v6

    .line 1155
    if-nez v6, :cond_16

    .line 1156
    .line 1157
    check-cast v5, Ljava/lang/String;

    .line 1158
    .line 1159
    invoke-static {v5}, Lfgp;->C(Ljava/lang/String;)Z

    .line 1160
    .line 1161
    .line 1162
    move-result v5

    .line 1163
    iput-boolean v5, v0, Lfgp;->H:Z

    .line 1164
    .line 1165
    :cond_16
    iget-object v5, v0, Lfgp;->k:Lqhw;

    .line 1166
    .line 1167
    sget-object v6, Lfhh;->e:Lfhh;

    .line 1168
    .line 1169
    new-array v7, v1, [Ljava/lang/Object;

    .line 1170
    .line 1171
    aput-object v4, v7, v2

    .line 1172
    .line 1173
    invoke-interface {v5, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1174
    .line 1175
    .line 1176
    :goto_7
    if-eq v1, p0, :cond_17

    .line 1177
    .line 1178
    const-string v4, ""

    .line 1179
    .line 1180
    :cond_17
    check-cast v4, Ljava/lang/String;

    .line 1181
    .line 1182
    iput-object v4, v0, Lfgp;->V:Ljava/lang/String;

    .line 1183
    .line 1184
    iput-boolean v1, v0, Lfgp;->p:Z

    .line 1185
    .line 1186
    iput-boolean v1, v3, Lffr;->t:Z

    .line 1187
    .line 1188
    goto :goto_9

    .line 1189
    :pswitch_f
    iget-object v0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 1190
    .line 1191
    check-cast v0, Lfjh;

    .line 1192
    .line 1193
    iget-object v1, v0, Lfjh;->e:Lkrm;

    .line 1194
    .line 1195
    iget-boolean v2, p0, Lfjf;->a:Z

    .line 1196
    .line 1197
    iget-object p0, p0, Lfjf;->c:Ljava/lang/Object;

    .line 1198
    .line 1199
    if-eqz v1, :cond_18

    .line 1200
    .line 1201
    move-object v3, p0

    .line 1202
    check-cast v3, Landroid/view/inputmethod/EditorInfo;

    .line 1203
    .line 1204
    invoke-virtual {v1, v3, v2}, Lkrm;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 1205
    .line 1206
    .line 1207
    :cond_18
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 1208
    .line 1209
    iput-object p0, v0, Lfjh;->f:Landroid/view/inputmethod/EditorInfo;

    .line 1210
    .line 1211
    iput-boolean v2, v0, Lfjh;->g:Z

    .line 1212
    .line 1213
    goto :goto_9

    .line 1214
    :cond_19
    :goto_8
    iget-object p0, p0, Lfjf;->b:Ljava/lang/Object;

    .line 1215
    .line 1216
    check-cast p0, Landroid/content/Intent;

    .line 1217
    .line 1218
    check-cast v0, Landroid/content/Context;

    .line 1219
    .line 1220
    invoke-virtual {v0, p0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 1221
    .line 1222
    .line 1223
    :cond_1a
    :goto_9
    return-void

    .line 1224
    nop

    .line 1225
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

    .line 1226
    .line 1227
    .line 1228
    .line 1229
    .line 1230
    .line 1231
    .line 1232
    .line 1233
    .line 1234
    .line 1235
    .line 1236
    .line 1237
    .line 1238
    .line 1239
    .line 1240
    .line 1241
    .line 1242
    .line 1243
    .line 1244
    .line 1245
    .line 1246
    .line 1247
    .line 1248
    .line 1249
    .line 1250
    .line 1251
    .line 1252
    .line 1253
    .line 1254
    .line 1255
    .line 1256
    .line 1257
    .line 1258
    .line 1259
    .line 1260
    .line 1261
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method
