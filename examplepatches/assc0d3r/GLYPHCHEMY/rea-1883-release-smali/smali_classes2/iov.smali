.class public final synthetic Liov;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Liov;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liov;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Liov;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Liov;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liov;->b:Ljava/lang/Object;

    iput-object p2, p0, Liov;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Liov;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x5

    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x7

    .line 9
    const/4 v5, 0x0

    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x1

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Ljava/lang/String;

    .line 20
    .line 21
    invoke-interface {p0, v0}, Lote;->a(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Liuc;

    .line 30
    .line 31
    check-cast v0, Lkyk;

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Liuc;->c(Lkyk;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_1
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Liuc;

    .line 42
    .line 43
    check-cast v0, Lkyk;

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Liuc;->c(Lkyk;)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :pswitch_2
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast v0, Lkza;

    .line 52
    .line 53
    iget v2, v0, Lkza;->c:I

    .line 54
    .line 55
    const/16 v3, 0x9

    .line 56
    .line 57
    if-ne v2, v3, :cond_0

    .line 58
    .line 59
    iget-object v2, v0, Lkza;->d:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v2, Lkxo;

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    sget-object v2, Lkxo;->a:Lkxo;

    .line 65
    .line 66
    :goto_0
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 67
    .line 68
    sget-object v3, Liqf;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Lxhd;

    .line 75
    .line 76
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 77
    .line 78
    const-string v6, "handleBiasingPhrasesEvent"

    .line 79
    .line 80
    const/16 v7, 0x51e

    .line 81
    .line 82
    const-string v8, "NgaExtension.java"

    .line 83
    .line 84
    invoke-interface {v3, v4, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    check-cast v3, Lxhd;

    .line 89
    .line 90
    const-string v4, "handleBiasingPhrasesEvent. [SDG]"

    .line 91
    .line 92
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    new-instance v3, Lqey;

    .line 96
    .line 97
    const/16 v4, -0x27e3

    .line 98
    .line 99
    invoke-direct {v3, v4, v5, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    check-cast p0, Litq;

    .line 107
    .line 108
    iget-object v2, p0, Litq;->l:Liqf;

    .line 109
    .line 110
    iget-object v2, v2, Liqf;->D:Loki;

    .line 111
    .line 112
    invoke-virtual {v2, v1}, Loki;->O(Lojj;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, v0}, Litq;->g(Lkza;)V

    .line 116
    .line 117
    .line 118
    return-void

    .line 119
    :pswitch_3
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v0, Lkza;

    .line 122
    .line 123
    iget v1, v0, Lkza;->c:I

    .line 124
    .line 125
    if-ne v1, v2, :cond_1

    .line 126
    .line 127
    iget-object v1, v0, Lkza;->d:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast v1, Lkyr;

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_1
    sget-object v1, Lkyr;->a:Lkyr;

    .line 133
    .line 134
    :goto_1
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 135
    .line 136
    iget-object v1, v1, Lkyr;->b:Ljava/lang/String;

    .line 137
    .line 138
    invoke-static {v1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    sget-object v2, Liqf;->a:Lxhg;

    .line 143
    .line 144
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v2

    .line 148
    check-cast v2, Lxhd;

    .line 149
    .line 150
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 151
    .line 152
    const-string v4, "handleLanguageChangeEvent"

    .line 153
    .line 154
    const/16 v6, 0x49f

    .line 155
    .line 156
    const-string v8, "NgaExtension.java"

    .line 157
    .line 158
    invoke-interface {v2, v3, v4, v6, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    check-cast v2, Lxhd;

    .line 163
    .line 164
    const-string v3, "Language switch triggered by oration request [SDG]"

    .line 165
    .line 166
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    sget-object v2, Litv;->a:Litv;

    .line 170
    .line 171
    check-cast p0, Litq;

    .line 172
    .line 173
    iget-object v3, p0, Litq;->l:Liqf;

    .line 174
    .line 175
    iget-object v4, v3, Liqf;->d:Liqo;

    .line 176
    .line 177
    iget-object v4, v4, Liqo;->l:Lipm;

    .line 178
    .line 179
    iget-object v4, v4, Lipm;->i:Lkxf;

    .line 180
    .line 181
    iget-boolean v4, v4, Lkxf;->i:Z

    .line 182
    .line 183
    if-eqz v4, :cond_2

    .line 184
    .line 185
    iget-object v4, v3, Liqf;->D:Loki;

    .line 186
    .line 187
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    new-instance v5, Lirf;

    .line 191
    .line 192
    invoke-direct {v5, v4, v7}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    :cond_2
    iget-object v4, v3, Liqf;->f:Landroid/content/Context;

    .line 196
    .line 197
    invoke-virtual {v2, v1, v4, v5}, Litv;->b(Lskw;Landroid/content/Context;Ljava/util/function/Consumer;)V

    .line 198
    .line 199
    .line 200
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 201
    .line 202
    iput-object v1, v3, Liqf;->o:Ljava/lang/String;

    .line 203
    .line 204
    sget-object v1, Labna;->i:Labna;

    .line 205
    .line 206
    iget-object v2, v3, Liqf;->o:Ljava/lang/String;

    .line 207
    .line 208
    invoke-virtual {v3, v1, v2}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0, v0}, Litq;->g(Lkza;)V

    .line 212
    .line 213
    .line 214
    return-void

    .line 215
    :pswitch_4
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast v0, Lkza;

    .line 218
    .line 219
    iget v1, v0, Lkza;->c:I

    .line 220
    .line 221
    const/4 v2, 0x3

    .line 222
    if-ne v1, v2, :cond_3

    .line 223
    .line 224
    iget-object v1, v0, Lkza;->d:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast v1, Lkxm;

    .line 227
    .line 228
    goto :goto_2

    .line 229
    :cond_3
    sget-object v1, Lkxm;->a:Lkxm;

    .line 230
    .line 231
    :goto_2
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Litq;

    .line 234
    .line 235
    iget-object v2, p0, Litq;->l:Liqf;

    .line 236
    .line 237
    iget-object v2, v2, Liqf;->C:Lity;

    .line 238
    .line 239
    iget v1, v1, Lkxm;->b:I

    .line 240
    .line 241
    invoke-virtual {v2, v1}, Lity;->f(I)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {p0, v0}, Litq;->g(Lkza;)V

    .line 245
    .line 246
    .line 247
    return-void

    .line 248
    :pswitch_5
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast v0, Litj;

    .line 251
    .line 252
    iget-object v0, v0, Litj;->k:Labso;

    .line 253
    .line 254
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    check-cast v0, Lsnl;

    .line 259
    .line 260
    sget-object v1, Lsnl;->a:Lxhg;

    .line 261
    .line 262
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    check-cast v1, Lxhd;

    .line 267
    .line 268
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/inputcontextshare/DataShareHelper"

    .line 269
    .line 270
    const-string v3, "clearData"

    .line 271
    .line 272
    const/16 v4, 0x26

    .line 273
    .line 274
    const-string v5, "DataShareHelper.java"

    .line 275
    .line 276
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    check-cast v1, Lxhd;

    .line 281
    .line 282
    const-string v2, "clearData() [SD]"

    .line 283
    .line 284
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    iget-object v0, v0, Lsnl;->b:Ljava/util/Set;

    .line 288
    .line 289
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 294
    .line 295
    .line 296
    move-result v1

    .line 297
    if-eqz v1, :cond_25

    .line 298
    .line 299
    iget-object v1, p0, Liov;->b:Ljava/lang/Object;

    .line 300
    .line 301
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    check-cast v2, Lsnm;

    .line 306
    .line 307
    check-cast v1, Labhl;

    .line 308
    .line 309
    iget-object v1, v1, Labhl;->c:Labmu;

    .line 310
    .line 311
    if-nez v1, :cond_4

    .line 312
    .line 313
    sget-object v1, Labmu;->a:Labmu;

    .line 314
    .line 315
    :cond_4
    invoke-interface {v2}, Lsnm;->b()V

    .line 316
    .line 317
    .line 318
    goto :goto_3

    .line 319
    :pswitch_6
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast v0, Litj;

    .line 322
    .line 323
    iget-object v0, v0, Litj;->k:Labso;

    .line 324
    .line 325
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    check-cast v0, Lsnl;

    .line 330
    .line 331
    sget-object v1, Lsnl;->a:Lxhg;

    .line 332
    .line 333
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    check-cast v1, Lxhd;

    .line 338
    .line 339
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/inputcontextshare/DataShareHelper"

    .line 340
    .line 341
    const-string v3, "shareCorrections"

    .line 342
    .line 343
    const/16 v4, 0x18

    .line 344
    .line 345
    const-string v5, "DataShareHelper.java"

    .line 346
    .line 347
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    check-cast v1, Lxhd;

    .line 352
    .line 353
    const-string v2, "shareCorrections() [SD]"

    .line 354
    .line 355
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    iget-object v0, v0, Lsnl;->b:Ljava/util/Set;

    .line 359
    .line 360
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 365
    .line 366
    .line 367
    move-result v1

    .line 368
    if-eqz v1, :cond_25

    .line 369
    .line 370
    iget-object v1, p0, Liov;->b:Ljava/lang/Object;

    .line 371
    .line 372
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v2

    .line 376
    check-cast v2, Lsnm;

    .line 377
    .line 378
    check-cast v1, Labhm;

    .line 379
    .line 380
    iget-object v3, v1, Labhm;->c:Labmu;

    .line 381
    .line 382
    if-nez v3, :cond_5

    .line 383
    .line 384
    sget-object v3, Labmu;->a:Labmu;

    .line 385
    .line 386
    :cond_5
    iget-object v1, v1, Labhm;->d:Labmx;

    .line 387
    .line 388
    if-nez v1, :cond_6

    .line 389
    .line 390
    sget-object v1, Labmx;->a:Labmx;

    .line 391
    .line 392
    :cond_6
    invoke-interface {v2, v3, v1}, Lsnm;->a(Labmu;Labmx;)V

    .line 393
    .line 394
    .line 395
    goto :goto_4

    .line 396
    :pswitch_7
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 397
    .line 398
    check-cast v0, Litj;

    .line 399
    .line 400
    iget-object v0, v0, Litj;->k:Labso;

    .line 401
    .line 402
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    check-cast v0, Lsnl;

    .line 407
    .line 408
    sget-object v1, Lsnl;->a:Lxhg;

    .line 409
    .line 410
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object v1

    .line 414
    check-cast v1, Lxhd;

    .line 415
    .line 416
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/inputcontextshare/DataShareHelper"

    .line 417
    .line 418
    const-string v3, "shareTextSelection"

    .line 419
    .line 420
    const/16 v4, 0x1f

    .line 421
    .line 422
    const-string v5, "DataShareHelper.java"

    .line 423
    .line 424
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 425
    .line 426
    .line 427
    move-result-object v1

    .line 428
    check-cast v1, Lxhd;

    .line 429
    .line 430
    const-string v2, "shareTextSelection() [SD]"

    .line 431
    .line 432
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 433
    .line 434
    .line 435
    iget-object v0, v0, Lsnl;->b:Ljava/util/Set;

    .line 436
    .line 437
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 438
    .line 439
    .line 440
    move-result-object v0

    .line 441
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 442
    .line 443
    .line 444
    move-result v1

    .line 445
    if-eqz v1, :cond_25

    .line 446
    .line 447
    iget-object v1, p0, Liov;->b:Ljava/lang/Object;

    .line 448
    .line 449
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v2

    .line 453
    check-cast v2, Lsnm;

    .line 454
    .line 455
    check-cast v1, Labho;

    .line 456
    .line 457
    iget-object v3, v1, Labho;->c:Labmu;

    .line 458
    .line 459
    if-nez v3, :cond_7

    .line 460
    .line 461
    sget-object v3, Labmu;->a:Labmu;

    .line 462
    .line 463
    :cond_7
    iget-object v1, v1, Labho;->d:Ljava/lang/String;

    .line 464
    .line 465
    invoke-interface {v2, v1}, Lsnm;->c(Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    goto :goto_5

    .line 469
    :pswitch_8
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast v0, Lkxk;

    .line 472
    .line 473
    iget v2, v0, Lkxk;->b:I

    .line 474
    .line 475
    const/4 v3, 0x4

    .line 476
    if-ne v2, v3, :cond_8

    .line 477
    .line 478
    iget-object v0, v0, Lkxk;->c:Ljava/lang/Object;

    .line 479
    .line 480
    check-cast v0, Leta;

    .line 481
    .line 482
    goto :goto_6

    .line 483
    :cond_8
    sget-object v0, Leta;->a:Leta;

    .line 484
    .line 485
    :goto_6
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 486
    .line 487
    iget v2, v0, Leta;->b:I

    .line 488
    .line 489
    check-cast p0, Lita;

    .line 490
    .line 491
    iget-object p0, p0, Lita;->a:Litb;

    .line 492
    .line 493
    iget-object p0, p0, Litb;->e:Liqf;

    .line 494
    .line 495
    const/16 v3, 0xe

    .line 496
    .line 497
    if-ne v2, v3, :cond_d

    .line 498
    .line 499
    if-ne v2, v3, :cond_9

    .line 500
    .line 501
    iget-object v0, v0, Leta;->c:Ljava/lang/Object;

    .line 502
    .line 503
    check-cast v0, Leth;

    .line 504
    .line 505
    goto :goto_7

    .line 506
    :cond_9
    sget-object v0, Leth;->a:Leth;

    .line 507
    .line 508
    :goto_7
    iget v0, v0, Leth;->b:I

    .line 509
    .line 510
    invoke-static {v0}, La;->aI(I)I

    .line 511
    .line 512
    .line 513
    move-result v0

    .line 514
    if-nez v0, :cond_a

    .line 515
    .line 516
    move v0, v7

    .line 517
    :cond_a
    add-int/lit8 v0, v0, -0x2

    .line 518
    .line 519
    if-ne v0, v7, :cond_25

    .line 520
    .line 521
    iget-object v0, p0, Liqf;->D:Loki;

    .line 522
    .line 523
    const-string v2, "NgaExtension.java"

    .line 524
    .line 525
    if-nez v0, :cond_b

    .line 526
    .line 527
    sget-object p0, Liqf;->a:Lxhg;

    .line 528
    .line 529
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    check-cast p0, Lxhd;

    .line 534
    .line 535
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 536
    .line 537
    const-string v1, "startRegularDictationAfterLanguageChangedDuringDictation"

    .line 538
    .line 539
    const/16 v3, 0x4dc

    .line 540
    .line 541
    invoke-interface {p0, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    check-cast p0, Lxhd;

    .line 546
    .line 547
    const-string v0, "Unable to trigger dictation because delegate is null. [SDG]"

    .line 548
    .line 549
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :cond_b
    const-string v3, "auto start voice"

    .line 554
    .line 555
    new-instance v4, Lqey;

    .line 556
    .line 557
    const/16 v6, -0x273a

    .line 558
    .line 559
    invoke-direct {v4, v6, v5, v3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 560
    .line 561
    .line 562
    invoke-static {v4}, Lojj;->d(Lqey;)Lojj;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 567
    .line 568
    .line 569
    iget-object p0, p0, Liqf;->l:Lpho;

    .line 570
    .line 571
    if-nez p0, :cond_c

    .line 572
    .line 573
    sget-object p0, Liqf;->a:Lxhg;

    .line 574
    .line 575
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object p0

    .line 579
    check-cast p0, Lxhd;

    .line 580
    .line 581
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 582
    .line 583
    const-string v1, "startRegularDictationAfterLanguageChangedDuringDictation"

    .line 584
    .line 585
    const/16 v3, 0x4e8

    .line 586
    .line 587
    invoke-interface {p0, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    check-cast p0, Lxhd;

    .line 592
    .line 593
    const-string v0, "inputMethodEntry is null: Skipping potential language download prompt. [SDG]"

    .line 594
    .line 595
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 596
    .line 597
    .line 598
    return-void

    .line 599
    :cond_c
    invoke-interface {p0}, Lpho;->a()Landroid/content/Context;

    .line 600
    .line 601
    .line 602
    move-result-object p0

    .line 603
    if-nez p0, :cond_25

    .line 604
    .line 605
    sget-object p0, Liqf;->a:Lxhg;

    .line 606
    .line 607
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 608
    .line 609
    .line 610
    move-result-object p0

    .line 611
    check-cast p0, Lxhd;

    .line 612
    .line 613
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 614
    .line 615
    const-string v1, "startRegularDictationAfterLanguageChangedDuringDictation"

    .line 616
    .line 617
    const/16 v3, 0x4ee

    .line 618
    .line 619
    invoke-interface {p0, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object p0

    .line 623
    check-cast p0, Lxhd;

    .line 624
    .line 625
    const-string v0, "keyboardContext is null: Skipping potential language download prompt. [SDG]"

    .line 626
    .line 627
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 628
    .line 629
    .line 630
    return-void

    .line 631
    :cond_d
    iget-object v1, p0, Liqf;->d:Liqo;

    .line 632
    .line 633
    iget-object v2, v1, Liqo;->l:Lipm;

    .line 634
    .line 635
    iget-boolean v3, v2, Lipm;->h:Z

    .line 636
    .line 637
    if-eqz v3, :cond_e

    .line 638
    .line 639
    iget-boolean v2, v2, Lipm;->d:Z

    .line 640
    .line 641
    if-eqz v2, :cond_e

    .line 642
    .line 643
    iget v2, v0, Leta;->b:I

    .line 644
    .line 645
    const/16 v3, 0xc

    .line 646
    .line 647
    if-ne v2, v3, :cond_e

    .line 648
    .line 649
    move v2, v7

    .line 650
    goto :goto_8

    .line 651
    :cond_e
    move v2, v6

    .line 652
    :goto_8
    iget v3, v0, Leta;->b:I

    .line 653
    .line 654
    if-ne v3, v4, :cond_10

    .line 655
    .line 656
    if-ne v3, v4, :cond_f

    .line 657
    .line 658
    iget-object v3, v0, Leta;->c:Ljava/lang/Object;

    .line 659
    .line 660
    check-cast v3, Letg;

    .line 661
    .line 662
    goto :goto_9

    .line 663
    :cond_f
    sget-object v3, Letg;->a:Letg;

    .line 664
    .line 665
    :goto_9
    iget-boolean v3, v3, Letg;->c:Z

    .line 666
    .line 667
    if-eqz v3, :cond_10

    .line 668
    .line 669
    move v6, v7

    .line 670
    :cond_10
    if-nez v2, :cond_11

    .line 671
    .line 672
    iget-object v2, v1, Liqo;->l:Lipm;

    .line 673
    .line 674
    invoke-virtual {v2}, Lipm;->a()Z

    .line 675
    .line 676
    .line 677
    move-result v2

    .line 678
    if-nez v2, :cond_11

    .line 679
    .line 680
    if-nez v6, :cond_11

    .line 681
    .line 682
    sget-object p0, Liqf;->a:Lxhg;

    .line 683
    .line 684
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 685
    .line 686
    .line 687
    move-result-object p0

    .line 688
    check-cast p0, Lxhd;

    .line 689
    .line 690
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 691
    .line 692
    const-string v2, "handleUiCommand"

    .line 693
    .line 694
    const/16 v3, 0x4c9

    .line 695
    .line 696
    const-string v4, "NgaExtension.java"

    .line 697
    .line 698
    invoke-interface {p0, v0, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 699
    .line 700
    .line 701
    move-result-object p0

    .line 702
    check-cast p0, Lxhd;

    .line 703
    .line 704
    iget-object v0, v1, Liqo;->l:Lipm;

    .line 705
    .line 706
    const-string v1, "cannot update UI in state %s [SDG]"

    .line 707
    .line 708
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 709
    .line 710
    .line 711
    return-void

    .line 712
    :cond_11
    iget-object p0, p0, Liqf;->C:Lity;

    .line 713
    .line 714
    invoke-virtual {p0, v0}, Lity;->c(Leta;)V

    .line 715
    .line 716
    .line 717
    return-void

    .line 718
    :pswitch_9
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 719
    .line 720
    check-cast v0, Lkxk;

    .line 721
    .line 722
    iget v1, v0, Lkxk;->b:I

    .line 723
    .line 724
    if-ne v1, v7, :cond_12

    .line 725
    .line 726
    iget-object v0, v0, Lkxk;->c:Ljava/lang/Object;

    .line 727
    .line 728
    check-cast v0, Lkxi;

    .line 729
    .line 730
    goto :goto_a

    .line 731
    :cond_12
    sget-object v0, Lkxi;->a:Lkxi;

    .line 732
    .line 733
    :goto_a
    iget-boolean v1, v0, Lkxi;->e:Z

    .line 734
    .line 735
    if-nez v1, :cond_15

    .line 736
    .line 737
    iget v1, v0, Lkxi;->d:I

    .line 738
    .line 739
    invoke-static {v1}, Lkxh;->b(I)Lkxh;

    .line 740
    .line 741
    .line 742
    move-result-object v1

    .line 743
    if-nez v1, :cond_13

    .line 744
    .line 745
    sget-object v1, Lkxh;->T:Lkxh;

    .line 746
    .line 747
    :cond_13
    invoke-virtual {v1}, Lkxh;->ordinal()I

    .line 748
    .line 749
    .line 750
    move-result v1

    .line 751
    if-eq v1, v7, :cond_14

    .line 752
    .line 753
    if-ne v1, v4, :cond_16

    .line 754
    .line 755
    :cond_14
    move v6, v7

    .line 756
    goto :goto_b

    .line 757
    :cond_15
    move v6, v1

    .line 758
    :cond_16
    :goto_b
    sget-object v1, Lkxj;->a:Lkxj;

    .line 759
    .line 760
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 761
    .line 762
    .line 763
    move-result-object v1

    .line 764
    iget v2, v0, Lkxi;->c:I

    .line 765
    .line 766
    invoke-virtual {v1}, Laawz;->O()V

    .line 767
    .line 768
    .line 769
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 770
    .line 771
    check-cast v4, Lkxj;

    .line 772
    .line 773
    iput v2, v4, Lkxj;->c:I

    .line 774
    .line 775
    invoke-virtual {v1}, Laawz;->O()V

    .line 776
    .line 777
    .line 778
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 779
    .line 780
    check-cast v2, Lkxj;

    .line 781
    .line 782
    iput-boolean v6, v2, Lkxj;->f:Z

    .line 783
    .line 784
    iget-object v2, v0, Lkxi;->f:Ljava/lang/String;

    .line 785
    .line 786
    invoke-virtual {v1}, Laawz;->O()V

    .line 787
    .line 788
    .line 789
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 790
    .line 791
    check-cast v4, Lkxj;

    .line 792
    .line 793
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 794
    .line 795
    .line 796
    iput-object v2, v4, Lkxj;->g:Ljava/lang/String;

    .line 797
    .line 798
    iget v2, v0, Lkxi;->b:I

    .line 799
    .line 800
    and-int/2addr v2, v3

    .line 801
    if-eqz v2, :cond_18

    .line 802
    .line 803
    iget-object v0, v0, Lkxi;->g:Lkxf;

    .line 804
    .line 805
    if-nez v0, :cond_17

    .line 806
    .line 807
    sget-object v0, Lkxf;->a:Lkxf;

    .line 808
    .line 809
    :cond_17
    invoke-virtual {v1}, Laawz;->O()V

    .line 810
    .line 811
    .line 812
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 813
    .line 814
    check-cast v2, Lkxj;

    .line 815
    .line 816
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 817
    .line 818
    .line 819
    iput-object v0, v2, Lkxj;->h:Lkxf;

    .line 820
    .line 821
    iget v0, v2, Lkxj;->b:I

    .line 822
    .line 823
    or-int/2addr v0, v7

    .line 824
    iput v0, v2, Lkxj;->b:I

    .line 825
    .line 826
    :cond_18
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 827
    .line 828
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 829
    .line 830
    .line 831
    move-result-object v0

    .line 832
    check-cast v0, Lkxj;

    .line 833
    .line 834
    check-cast p0, Lita;

    .line 835
    .line 836
    iget-object p0, p0, Lita;->a:Litb;

    .line 837
    .line 838
    iget-object p0, p0, Litb;->e:Liqf;

    .line 839
    .line 840
    invoke-virtual {p0, v0}, Liqf;->g(Lkxj;)V

    .line 841
    .line 842
    .line 843
    return-void

    .line 844
    :pswitch_a
    sget-object v0, Lisv;->a:Lxhg;

    .line 845
    .line 846
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 847
    .line 848
    .line 849
    move-result-object v0

    .line 850
    check-cast v0, Lxhd;

    .line 851
    .line 852
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/service/DictationClient"

    .line 853
    .line 854
    const-string v2, "connectInternal"

    .line 855
    .line 856
    const/16 v5, 0x69

    .line 857
    .line 858
    const-string v8, "DictationClient.java"

    .line 859
    .line 860
    invoke-interface {v0, v1, v2, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 861
    .line 862
    .line 863
    move-result-object v0

    .line 864
    check-cast v0, Lxhd;

    .line 865
    .line 866
    const-string v1, "Attempting to connect [SDG]"

    .line 867
    .line 868
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 869
    .line 870
    .line 871
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 872
    .line 873
    check-cast v0, Lisv;

    .line 874
    .line 875
    iget-object v1, v0, Lisv;->h:Liqf;

    .line 876
    .line 877
    if-eqz v1, :cond_25

    .line 878
    .line 879
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 880
    .line 881
    iget-object v1, v0, Lisv;->d:Lsxj;

    .line 882
    .line 883
    sget-object v2, Lkzk;->a:Lkzk;

    .line 884
    .line 885
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 886
    .line 887
    .line 888
    move-result-object v2

    .line 889
    invoke-virtual {v2}, Laawz;->O()V

    .line 890
    .line 891
    .line 892
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 893
    .line 894
    check-cast v5, Lkzk;

    .line 895
    .line 896
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    check-cast p0, Lesx;

    .line 900
    .line 901
    iput-object p0, v5, Lkzk;->c:Lesx;

    .line 902
    .line 903
    iget p0, v5, Lkzk;->b:I

    .line 904
    .line 905
    or-int/2addr p0, v7

    .line 906
    iput p0, v5, Lkzk;->b:I

    .line 907
    .line 908
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 909
    .line 910
    .line 911
    move-result-object p0

    .line 912
    check-cast p0, Lkzk;

    .line 913
    .line 914
    iget-object p0, p0, Lkzk;->c:Lesx;

    .line 915
    .line 916
    if-nez p0, :cond_19

    .line 917
    .line 918
    sget-object p0, Lesx;->a:Lesx;

    .line 919
    .line 920
    :cond_19
    iget-object v2, v1, Lsxj;->b:Lsyv;

    .line 921
    .line 922
    iget-boolean v5, v1, Lsxj;->g:Z

    .line 923
    .line 924
    invoke-virtual {v2, p0}, Lsyv;->a(Lesx;)Lycb;

    .line 925
    .line 926
    .line 927
    move-result-object v2

    .line 928
    if-eqz v5, :cond_1a

    .line 929
    .line 930
    iget-object v5, v1, Lsxj;->c:Labso;

    .line 931
    .line 932
    invoke-interface {v5}, Labso;->get()Ljava/lang/Object;

    .line 933
    .line 934
    .line 935
    move-result-object v5

    .line 936
    check-cast v5, Lszi;

    .line 937
    .line 938
    invoke-virtual {v5, p0}, Lszi;->a(Lesx;)Lycb;

    .line 939
    .line 940
    .line 941
    move-result-object p0

    .line 942
    goto :goto_c

    .line 943
    :cond_1a
    sget-object p0, Lkyv;->a:Lkyv;

    .line 944
    .line 945
    if-nez p0, :cond_1b

    .line 946
    .line 947
    sget-object p0, Lybx;->a:Lycb;

    .line 948
    .line 949
    goto :goto_c

    .line 950
    :cond_1b
    new-instance v5, Lybx;

    .line 951
    .line 952
    invoke-direct {v5, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 953
    .line 954
    .line 955
    move-object p0, v5

    .line 956
    :goto_c
    new-array v3, v3, [Lycb;

    .line 957
    .line 958
    aput-object v2, v3, v6

    .line 959
    .line 960
    aput-object p0, v3, v7

    .line 961
    .line 962
    new-instance v5, Laccp;

    .line 963
    .line 964
    invoke-static {v3}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 965
    .line 966
    .line 967
    move-result-object v3

    .line 968
    invoke-direct {v5, v7, v3}, Laccp;-><init>(ZLwyx;)V

    .line 969
    .line 970
    .line 971
    new-instance v3, Lgbc;

    .line 972
    .line 973
    invoke-direct {v3, v2, p0, v4}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 974
    .line 975
    .line 976
    iget-object p0, v1, Lsxj;->e:Ljava/util/concurrent/Executor;

    .line 977
    .line 978
    invoke-static {v3, p0, v5}, Lwcs;->M(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;Laccp;)Lycb;

    .line 979
    .line 980
    .line 981
    move-result-object p0

    .line 982
    new-instance v1, Lfzc;

    .line 983
    .line 984
    const/16 v2, 0x8

    .line 985
    .line 986
    invoke-direct {v1, v0, v2}, Lfzc;-><init>(Lisv;I)V

    .line 987
    .line 988
    .line 989
    iget-object v0, v0, Lisv;->b:Lycf;

    .line 990
    .line 991
    new-instance v2, Lybp;

    .line 992
    .line 993
    invoke-direct {v2, p0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 994
    .line 995
    .line 996
    invoke-interface {p0, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 997
    .line 998
    .line 999
    return-void

    .line 1000
    :pswitch_b
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 1001
    .line 1002
    move-object v1, v0

    .line 1003
    check-cast v1, Lisv;

    .line 1004
    .line 1005
    iget-object v2, v1, Lisv;->e:Litb;

    .line 1006
    .line 1007
    if-eqz v2, :cond_1c

    .line 1008
    .line 1009
    move-object v5, v2

    .line 1010
    goto :goto_d

    .line 1011
    :cond_1c
    iget-object v1, v1, Lisv;->h:Liqf;

    .line 1012
    .line 1013
    if-nez v1, :cond_1d

    .line 1014
    .line 1015
    sget-object v0, Lisv;->a:Lxhg;

    .line 1016
    .line 1017
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v0

    .line 1021
    check-cast v0, Lxhd;

    .line 1022
    .line 1023
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/service/DictationClient"

    .line 1024
    .line 1025
    const-string v2, "getStreamManager"

    .line 1026
    .line 1027
    const/16 v3, 0x169

    .line 1028
    .line 1029
    const-string v4, "DictationClient.java"

    .line 1030
    .line 1031
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v0

    .line 1035
    check-cast v0, Lxhd;

    .line 1036
    .line 1037
    const-string v1, "using client without callback [SDG]"

    .line 1038
    .line 1039
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1040
    .line 1041
    .line 1042
    goto :goto_d

    .line 1043
    :cond_1d
    monitor-enter v0

    .line 1044
    :try_start_0
    move-object v1, v0

    .line 1045
    check-cast v1, Lisv;

    .line 1046
    .line 1047
    iget-object v1, v1, Lisv;->e:Litb;

    .line 1048
    .line 1049
    if-nez v1, :cond_1e

    .line 1050
    .line 1051
    new-instance v1, Litb;

    .line 1052
    .line 1053
    move-object v2, v0

    .line 1054
    check-cast v2, Lisv;

    .line 1055
    .line 1056
    iget-object v2, v2, Lisv;->h:Liqf;

    .line 1057
    .line 1058
    move-object v3, v0

    .line 1059
    check-cast v3, Lisv;

    .line 1060
    .line 1061
    iget-object v3, v3, Lisv;->d:Lsxj;

    .line 1062
    .line 1063
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 1064
    .line 1065
    .line 1066
    move-result-object v4

    .line 1067
    iget-object v4, v4, Lnqa;->d:Lycf;

    .line 1068
    .line 1069
    invoke-direct {v1, v0, v2, v3, v4}, Litb;-><init>(Litc;Liqf;Lsxj;Ljava/util/concurrent/ScheduledExecutorService;)V

    .line 1070
    .line 1071
    .line 1072
    move-object v2, v0

    .line 1073
    check-cast v2, Lisv;

    .line 1074
    .line 1075
    iput-object v1, v2, Lisv;->e:Litb;

    .line 1076
    .line 1077
    :cond_1e
    move-object v1, v0

    .line 1078
    check-cast v1, Lisv;

    .line 1079
    .line 1080
    iget-object v5, v1, Lisv;->e:Litb;

    .line 1081
    .line 1082
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1083
    :goto_d
    if-eqz v5, :cond_25

    .line 1084
    .line 1085
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 1086
    .line 1087
    invoke-interface {p0, v5}, Lisu;->a(Litb;)V

    .line 1088
    .line 1089
    .line 1090
    return-void

    .line 1091
    :goto_e
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1092
    throw p0

    .line 1093
    :catchall_0
    move-exception p0

    .line 1094
    goto :goto_e

    .line 1095
    :pswitch_c
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 1096
    .line 1097
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 1098
    .line 1099
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/preference/VoiceCommandsListFragment;

    .line 1100
    .line 1101
    check-cast v0, Lkyt;

    .line 1102
    .line 1103
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/nga/impl/preference/VoiceCommandsListFragment;->aK(Lkyt;)V

    .line 1104
    .line 1105
    .line 1106
    return-void

    .line 1107
    :pswitch_d
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 1108
    .line 1109
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 1110
    .line 1111
    check-cast p0, Lirj;

    .line 1112
    .line 1113
    check-cast v0, Lsna;

    .line 1114
    .line 1115
    invoke-virtual {p0, v0}, Lirj;->h(Lsna;)V

    .line 1116
    .line 1117
    .line 1118
    return-void

    .line 1119
    :pswitch_e
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 1120
    .line 1121
    check-cast v0, Liqx;

    .line 1122
    .line 1123
    invoke-virtual {v0}, Liqx;->C()V

    .line 1124
    .line 1125
    .line 1126
    iget-object p0, p0, Liov;->b:Ljava/lang/Object;

    .line 1127
    .line 1128
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 1129
    .line 1130
    .line 1131
    return-void

    .line 1132
    :pswitch_f
    invoke-static {}, Losq;->c()Losq;

    .line 1133
    .line 1134
    .line 1135
    move-result-object v0

    .line 1136
    invoke-virtual {v0}, Losq;->h()V

    .line 1137
    .line 1138
    .line 1139
    sget-object v0, Lovu;->e:Lovu;

    .line 1140
    .line 1141
    invoke-static {v0}, Liqx;->G(Lovu;)Z

    .line 1142
    .line 1143
    .line 1144
    move-result v1

    .line 1145
    iget-object v2, p0, Liov;->a:Ljava/lang/Object;

    .line 1146
    .line 1147
    if-eqz v1, :cond_1f

    .line 1148
    .line 1149
    check-cast v2, Liqx;

    .line 1150
    .line 1151
    invoke-virtual {v2, v0, v5}, Liqx;->A(Lovu;Ljava/lang/Runnable;)V

    .line 1152
    .line 1153
    .line 1154
    return-void

    .line 1155
    :cond_1f
    iget-object p0, p0, Liov;->b:Ljava/lang/Object;

    .line 1156
    .line 1157
    check-cast v2, Liqx;

    .line 1158
    .line 1159
    invoke-virtual {v2, v0, v5, v5, p0}, Liqx;->z(Lovu;Ljava/lang/Runnable;Lhfd;Lsmi;)V

    .line 1160
    .line 1161
    .line 1162
    return-void

    .line 1163
    :pswitch_10
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 1164
    .line 1165
    move-object v0, p0

    .line 1166
    check-cast v0, Liqx;

    .line 1167
    .line 1168
    invoke-virtual {v0}, Liqx;->D()Z

    .line 1169
    .line 1170
    .line 1171
    move-result v1

    .line 1172
    if-eqz v1, :cond_25

    .line 1173
    .line 1174
    iget-object v1, v0, Liqx;->j:Lhqh;

    .line 1175
    .line 1176
    sget-object v4, Lxtw;->j:Lxtw;

    .line 1177
    .line 1178
    sget-object v8, Lhxj;->a:Lhxj;

    .line 1179
    .line 1180
    new-array v3, v3, [Ljava/lang/Object;

    .line 1181
    .line 1182
    aput-object v4, v3, v6

    .line 1183
    .line 1184
    sget-object v9, Lxty;->b:Lxty;

    .line 1185
    .line 1186
    aput-object v9, v3, v7

    .line 1187
    .line 1188
    invoke-virtual {v1, v8, v3}, Lhqh;->n(Lqic;[Ljava/lang/Object;)V

    .line 1189
    .line 1190
    .line 1191
    iget-object v1, v0, Liqx;->e:Lhwf;

    .line 1192
    .line 1193
    invoke-interface {v1, v6}, Lhwf;->x(Z)Lpgo;

    .line 1194
    .line 1195
    .line 1196
    move-result-object v1

    .line 1197
    invoke-virtual {v1}, Lpgo;->q()Z

    .line 1198
    .line 1199
    .line 1200
    move-result v3

    .line 1201
    if-nez v3, :cond_21

    .line 1202
    .line 1203
    invoke-virtual {v1}, Lpgo;->toString()Ljava/lang/String;

    .line 1204
    .line 1205
    .line 1206
    move-result-object v3

    .line 1207
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v3

    .line 1211
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 1212
    .line 1213
    .line 1214
    move-result v3

    .line 1215
    if-nez v3, :cond_21

    .line 1216
    .line 1217
    invoke-static {v4, v1}, Lrco;->s(Lxtw;Lpgo;)Lrcm;

    .line 1218
    .line 1219
    .line 1220
    move-result-object v3

    .line 1221
    invoke-virtual {v3}, Lrcm;->a()Lrco;

    .line 1222
    .line 1223
    .line 1224
    move-result-object v3

    .line 1225
    iget-object v4, v3, Lrco;->d:Lrqj;

    .line 1226
    .line 1227
    invoke-virtual {v4}, Lrqj;->b()Z

    .line 1228
    .line 1229
    .line 1230
    move-result v4

    .line 1231
    if-eqz v4, :cond_20

    .line 1232
    .line 1233
    invoke-virtual {v0, v3, v6}, Liqx;->v(Lrco;Z)V

    .line 1234
    .line 1235
    .line 1236
    return-void

    .line 1237
    :cond_20
    iget-object v4, v0, Liqx;->n:Lycb;

    .line 1238
    .line 1239
    invoke-interface {v4, v6}, Lycb;->cancel(Z)Z

    .line 1240
    .line 1241
    .line 1242
    iget-object v4, v0, Liqx;->m:Lycf;

    .line 1243
    .line 1244
    new-instance v6, Lftq;

    .line 1245
    .line 1246
    invoke-direct {v6, p0, v1, v3, v2}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1247
    .line 1248
    .line 1249
    invoke-interface {v4, v6}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 1250
    .line 1251
    .line 1252
    move-result-object v1

    .line 1253
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v1

    .line 1257
    new-instance v2, Lfnv;

    .line 1258
    .line 1259
    const/16 v4, 0x10

    .line 1260
    .line 1261
    invoke-direct {v2, p0, v3, v4, v5}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1262
    .line 1263
    .line 1264
    iget-object p0, v0, Liqx;->l:Lycf;

    .line 1265
    .line 1266
    invoke-virtual {v1, v2, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1267
    .line 1268
    .line 1269
    move-result-object p0

    .line 1270
    iput-object p0, v0, Liqx;->n:Lycb;

    .line 1271
    .line 1272
    goto :goto_f

    .line 1273
    :cond_21
    invoke-virtual {v0, v7}, Liqx;->s(Z)V

    .line 1274
    .line 1275
    .line 1276
    goto :goto_f

    .line 1277
    :pswitch_11
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 1278
    .line 1279
    check-cast v0, Liqf;

    .line 1280
    .line 1281
    iget-object v1, v0, Liqf;->d:Liqo;

    .line 1282
    .line 1283
    iget-object v1, v1, Liqo;->l:Lipm;

    .line 1284
    .line 1285
    invoke-virtual {v1}, Lipm;->d()Z

    .line 1286
    .line 1287
    .line 1288
    move-result v1

    .line 1289
    if-eqz v1, :cond_22

    .line 1290
    .line 1291
    iget-object p0, p0, Liov;->b:Ljava/lang/Object;

    .line 1292
    .line 1293
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 1294
    .line 1295
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 1296
    .line 1297
    .line 1298
    iput-boolean v6, p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->o:Z

    .line 1299
    .line 1300
    iget-object p0, v0, Liqf;->h:Litc;

    .line 1301
    .line 1302
    sget-object v1, Lkyp;->i:Lkyp;

    .line 1303
    .line 1304
    invoke-interface {p0, v1}, Litc;->i(Lkyp;)V

    .line 1305
    .line 1306
    .line 1307
    :cond_22
    sget-object p0, Labna;->j:Labna;

    .line 1308
    .line 1309
    iget-object v1, v0, Liqf;->o:Ljava/lang/String;

    .line 1310
    .line 1311
    invoke-virtual {v0, p0, v1}, Liqf;->i(Labna;Ljava/lang/String;)V

    .line 1312
    .line 1313
    .line 1314
    goto :goto_f

    .line 1315
    :pswitch_12
    iget-object v0, p0, Liov;->b:Ljava/lang/Object;

    .line 1316
    .line 1317
    check-cast v0, Linv;

    .line 1318
    .line 1319
    iget-object v1, v0, Linv;->b:Liog;

    .line 1320
    .line 1321
    if-eqz v1, :cond_24

    .line 1322
    .line 1323
    iget-object p0, p0, Liov;->a:Ljava/lang/Object;

    .line 1324
    .line 1325
    iget-object v2, v0, Linv;->e:Liny;

    .line 1326
    .line 1327
    sget-object v3, Lsnj;->d:Lsnj;

    .line 1328
    .line 1329
    iget v4, v0, Linv;->a:I

    .line 1330
    .line 1331
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1332
    .line 1333
    .line 1334
    move-result-object v4

    .line 1335
    new-array v7, v7, [Ljava/lang/Object;

    .line 1336
    .line 1337
    aput-object v4, v7, v6

    .line 1338
    .line 1339
    iget-object v4, v2, Liny;->f:Lqhw;

    .line 1340
    .line 1341
    invoke-interface {v4, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1342
    .line 1343
    .line 1344
    iget-object v2, v2, Liny;->p:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1345
    .line 1346
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1347
    .line 1348
    .line 1349
    move-result-object v2

    .line 1350
    check-cast v2, Ljava/lang/Throwable;

    .line 1351
    .line 1352
    if-eqz v2, :cond_23

    .line 1353
    .line 1354
    move-object v1, v2

    .line 1355
    :cond_23
    iput-object v5, v0, Linv;->b:Liog;

    .line 1356
    .line 1357
    invoke-interface {p0, v1}, Lino;->d(Ljava/lang/Throwable;)V

    .line 1358
    .line 1359
    .line 1360
    goto :goto_f

    .line 1361
    :cond_24
    iget-object p0, v0, Linv;->e:Liny;

    .line 1362
    .line 1363
    sget-object v1, Lsnj;->b:Lsnj;

    .line 1364
    .line 1365
    iget v0, v0, Linv;->a:I

    .line 1366
    .line 1367
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1368
    .line 1369
    .line 1370
    move-result-object v0

    .line 1371
    new-array v2, v7, [Ljava/lang/Object;

    .line 1372
    .line 1373
    aput-object v0, v2, v6

    .line 1374
    .line 1375
    iget-object p0, p0, Liny;->f:Lqhw;

    .line 1376
    .line 1377
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1378
    .line 1379
    .line 1380
    goto :goto_f

    .line 1381
    :pswitch_13
    iget-object v0, p0, Liov;->a:Ljava/lang/Object;

    .line 1382
    .line 1383
    check-cast v0, Liow;

    .line 1384
    .line 1385
    iget-object v0, v0, Liow;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1386
    .line 1387
    iget-object p0, p0, Liov;->b:Ljava/lang/Object;

    .line 1388
    .line 1389
    invoke-static {v0, p0}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 1390
    .line 1391
    .line 1392
    :cond_25
    :goto_f
    return-void

    .line 1393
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
