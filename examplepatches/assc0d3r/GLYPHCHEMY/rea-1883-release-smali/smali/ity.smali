.class public final Lity;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lkny;

.field public final b:Liuc;

.field public c:Landroid/content/Context;

.field public d:Lipm;

.field public e:Z

.field public f:Lesv;

.field public final g:Lkpa;

.field public final h:Loki;

.field public final i:Llut;

.field private final j:Litw;


# direct methods
.method public constructor <init>(Landroid/content/Context;Loki;Liqf;Llut;Lkpa;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lipm;->a:Lipm;

    .line 5
    .line 6
    iput-object v0, p0, Lity;->d:Lipm;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lity;->e:Z

    .line 10
    .line 11
    sget-object v0, Lesv;->a:Lesv;

    .line 12
    .line 13
    iput-object v0, p0, Lity;->f:Lesv;

    .line 14
    .line 15
    iput-object p2, p0, Lity;->h:Loki;

    .line 16
    .line 17
    iput-object p5, p0, Lity;->g:Lkpa;

    .line 18
    .line 19
    new-instance v0, Lkny;

    .line 20
    .line 21
    invoke-direct {v0, p2}, Lkny;-><init>(Loki;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lity;->a:Lkny;

    .line 25
    .line 26
    iput-object p5, v0, Lkny;->e:Lkpa;

    .line 27
    .line 28
    new-instance p5, Liuc;

    .line 29
    .line 30
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-direct {p5, p2, p1, p3}, Liuc;-><init>(Loki;Lqzm;Liqf;)V

    .line 35
    .line 36
    .line 37
    iput-object p5, p0, Lity;->b:Liuc;

    .line 38
    .line 39
    new-instance p1, Litw;

    .line 40
    .line 41
    invoke-direct {p1, p3}, Litw;-><init>(Liqf;)V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lity;->j:Litw;

    .line 45
    .line 46
    iput-object p4, p0, Lity;->i:Llut;

    .line 47
    .line 48
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lity;->b:Liuc;

    .line 2
    .line 3
    invoke-virtual {p0}, Liuc;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lity;->b:Liuc;

    .line 2
    .line 3
    invoke-virtual {p0}, Liuc;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Leta;)V
    .locals 13

    .line 1
    if-eqz p1, :cond_10

    .line 2
    .line 3
    iget-object v0, p0, Lity;->b:Liuc;

    .line 4
    .line 5
    iget-object v1, p0, Lity;->c:Landroid/content/Context;

    .line 6
    .line 7
    iget-object v2, p0, Lity;->d:Lipm;

    .line 8
    .line 9
    new-instance v3, Ljsh;

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    invoke-direct {v3, p0, v4}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iget p0, p1, Leta;->b:I

    .line 16
    .line 17
    invoke-static {p0}, Lfhf;->e(I)I

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    const/4 v6, 0x0

    .line 22
    if-eqz v5, :cond_f

    .line 23
    .line 24
    add-int/lit8 v5, v5, -0x1

    .line 25
    .line 26
    const/4 v7, 0x7

    .line 27
    const v8, 0x7f0b04ff

    .line 28
    .line 29
    .line 30
    const-string v9, "handleUiCommand"

    .line 31
    .line 32
    const-string v10, "com/google/android/apps/inputmethod/libs/nga/impl/ui/UniversalDictationUiProxy"

    .line 33
    .line 34
    const/4 v11, 0x0

    .line 35
    const-string v12, "UniversalDictationUiProxy.java"

    .line 36
    .line 37
    packed-switch v5, :pswitch_data_0

    .line 38
    .line 39
    .line 40
    :pswitch_0
    sget-object p0, Liuc;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const/16 v0, 0xeb

    .line 49
    .line 50
    invoke-interface {p0, v10, v9, v0, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    iget p1, p1, Leta;->b:I

    .line 57
    .line 58
    invoke-static {p1}, Lfhf;->e(I)I

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    add-int/lit8 v0, p1, -0x1

    .line 63
    .line 64
    if-eqz p1, :cond_e

    .line 65
    .line 66
    const-string p1, "Unimplemented/unknown ui command: %s [SDG]"

    .line 67
    .line 68
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_1
    const/16 v2, 0x11

    .line 73
    .line 74
    if-ne p0, v2, :cond_0

    .line 75
    .line 76
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Lesz;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    sget-object p0, Lesz;->a:Lesz;

    .line 82
    .line 83
    :goto_0
    iget-object p0, p0, Lesz;->c:Lkyt;

    .line 84
    .line 85
    if-nez p0, :cond_1

    .line 86
    .line 87
    sget-object p0, Lkyt;->a:Lkyt;

    .line 88
    .line 89
    :cond_1
    iget v4, p1, Leta;->b:I

    .line 90
    .line 91
    if-ne v4, v2, :cond_2

    .line 92
    .line 93
    iget-object p1, p1, Leta;->c:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p1, Lesz;

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_2
    sget-object p1, Lesz;->a:Lesz;

    .line 99
    .line 100
    :goto_1
    iget p1, p1, Lesz;->d:I

    .line 101
    .line 102
    invoke-static {p1}, Lkxr;->b(I)Lkxr;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    if-nez p1, :cond_3

    .line 107
    .line 108
    sget-object p1, Lkxr;->I:Lkxr;

    .line 109
    .line 110
    :cond_3
    invoke-virtual {p1}, Lkxr;->ordinal()I

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    packed-switch p1, :pswitch_data_1

    .line 115
    .line 116
    .line 117
    goto :goto_2

    .line 118
    :pswitch_2
    const v11, 0x7f1406f9

    .line 119
    .line 120
    .line 121
    goto :goto_2

    .line 122
    :pswitch_3
    const v11, 0x7f1406fa

    .line 123
    .line 124
    .line 125
    :goto_2
    invoke-virtual {v0, v1, p0, v11, v3}, Liuc;->e(Landroid/content/Context;Lkyt;ILjava/util/function/BiFunction;)V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_4
    sget-object p0, Lipj;->h:Lomh;

    .line 130
    .line 131
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    check-cast p0, Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 138
    .line 139
    .line 140
    move-result p0

    .line 141
    if-eqz p0, :cond_10

    .line 142
    .line 143
    if-eqz v1, :cond_10

    .line 144
    .line 145
    invoke-static {}, Loyz;->a()Loyq;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    const-string v2, "NGA_MULTILANG_TIP"

    .line 150
    .line 151
    invoke-virtual {p0, v2}, Loyq;->s(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    sget-object v2, Loyw;->a:Loyw;

    .line 155
    .line 156
    iput-object v2, p0, Loyq;->a:Loyw;

    .line 157
    .line 158
    invoke-virtual {p0, v8}, Loyq;->g(I)V

    .line 159
    .line 160
    .line 161
    sget-object v2, Loyx;->c:Loyx;

    .line 162
    .line 163
    iput-object v2, p0, Loyq;->h:Loyx;

    .line 164
    .line 165
    new-instance v2, Ljsj;

    .line 166
    .line 167
    const/4 v3, 0x3

    .line 168
    invoke-direct {v2, v1, v3}, Ljsj;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    iput-object v2, p0, Loyq;->e:Loyv;

    .line 172
    .line 173
    const v2, 0x7f1416be

    .line 174
    .line 175
    .line 176
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    invoke-virtual {p0, v2}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 181
    .line 182
    .line 183
    move-object v5, v1

    .line 184
    new-instance v1, Lkpj;

    .line 185
    .line 186
    invoke-direct {v1, v5, p0}, Lkpj;-><init>(Landroid/content/Context;Loyq;)V

    .line 187
    .line 188
    .line 189
    iget p0, p1, Leta;->b:I

    .line 190
    .line 191
    const/16 v2, 0x10

    .line 192
    .line 193
    if-ne p0, v2, :cond_4

    .line 194
    .line 195
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Letf;

    .line 198
    .line 199
    goto :goto_3

    .line 200
    :cond_4
    sget-object p0, Letf;->a:Letf;

    .line 201
    .line 202
    :goto_3
    move-object v2, p0

    .line 203
    sget-object v3, Lkyk;->z:Lkyk;

    .line 204
    .line 205
    sget-object v4, Lkyk;->A:Lkyk;

    .line 206
    .line 207
    const v5, 0x7f0e0823

    .line 208
    .line 209
    .line 210
    invoke-virtual/range {v0 .. v5}, Liuc;->g(Lkpl;Letf;Lkyk;Lkyk;I)V

    .line 211
    .line 212
    .line 213
    return-void

    .line 214
    :pswitch_5
    move-object v5, v1

    .line 215
    sget-object p0, Liuc;->a:Lxhg;

    .line 216
    .line 217
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    check-cast p0, Lxhd;

    .line 222
    .line 223
    const/16 v1, 0xd4

    .line 224
    .line 225
    invoke-interface {p0, v10, v9, v1, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lxhd;

    .line 230
    .line 231
    const-string v1, "Language switch triggered by UI command [SDG]"

    .line 232
    .line 233
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    iget p0, p1, Leta;->b:I

    .line 237
    .line 238
    const/16 v1, 0xf

    .line 239
    .line 240
    if-ne p0, v1, :cond_5

    .line 241
    .line 242
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lesu;

    .line 245
    .line 246
    goto :goto_4

    .line 247
    :cond_5
    sget-object p0, Lesu;->a:Lesu;

    .line 248
    .line 249
    :goto_4
    iget-object p0, p0, Lesu;->b:Ljava/lang/String;

    .line 250
    .line 251
    invoke-static {p0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    iget-object p1, v2, Lipm;->i:Lkxf;

    .line 256
    .line 257
    sget-object v1, Litv;->a:Litv;

    .line 258
    .line 259
    iget-boolean p1, p1, Lkxf;->i:Z

    .line 260
    .line 261
    if-eqz p1, :cond_6

    .line 262
    .line 263
    iget-object p1, v0, Liuc;->g:Loki;

    .line 264
    .line 265
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    new-instance v6, Lirf;

    .line 269
    .line 270
    invoke-direct {v6, p1, v7}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    :cond_6
    invoke-virtual {v1, p0, v5, v6}, Litv;->b(Lskw;Landroid/content/Context;Ljava/util/function/Consumer;)V

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :pswitch_6
    move-object v5, v1

    .line 278
    const/16 v1, 0xd

    .line 279
    .line 280
    if-ne p0, v1, :cond_7

    .line 281
    .line 282
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast p0, Letf;

    .line 285
    .line 286
    goto :goto_5

    .line 287
    :cond_7
    sget-object p0, Letf;->a:Letf;

    .line 288
    .line 289
    :goto_5
    sget-object p1, Lkyk;->o:Lkyk;

    .line 290
    .line 291
    sget-object v1, Lkyk;->p:Lkyk;

    .line 292
    .line 293
    invoke-virtual {v0, v5, p0, p1, v1}, Liuc;->f(Landroid/content/Context;Letf;Lkyk;Lkyk;)V

    .line 294
    .line 295
    .line 296
    return-void

    .line 297
    :pswitch_7
    const/16 v1, 0xc

    .line 298
    .line 299
    if-ne p0, v1, :cond_8

    .line 300
    .line 301
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast p0, Less;

    .line 304
    .line 305
    goto :goto_6

    .line 306
    :cond_8
    sget-object p0, Less;->a:Less;

    .line 307
    .line 308
    :goto_6
    iget-object p1, v0, Liuc;->g:Loki;

    .line 309
    .line 310
    invoke-virtual {p1}, Loki;->dB()Lmrd;

    .line 311
    .line 312
    .line 313
    move-result-object p1

    .line 314
    iget-object p0, p0, Less;->b:Ljava/lang/String;

    .line 315
    .line 316
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 317
    .line 318
    .line 319
    move-result v0

    .line 320
    if-nez v0, :cond_10

    .line 321
    .line 322
    invoke-interface {p1, p0}, Lmrd;->g(Ljava/lang/CharSequence;)V

    .line 323
    .line 324
    .line 325
    return-void

    .line 326
    :pswitch_8
    invoke-virtual {v0}, Liuc;->b()V

    .line 327
    .line 328
    .line 329
    return-void

    .line 330
    :pswitch_9
    move-object v5, v1

    .line 331
    if-eqz v5, :cond_10

    .line 332
    .line 333
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    const v1, 0x7f0709ff

    .line 338
    .line 339
    .line 340
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 341
    .line 342
    .line 343
    move-result p0

    .line 344
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    const v2, 0x7f0709fe

    .line 349
    .line 350
    .line 351
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 352
    .line 353
    .line 354
    move-result v1

    .line 355
    neg-int v1, v1

    .line 356
    invoke-static {}, Loyz;->a()Loyq;

    .line 357
    .line 358
    .line 359
    move-result-object v2

    .line 360
    const-string v3, "NGA_LEARNING_TIP"

    .line 361
    .line 362
    invoke-virtual {v2, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    sget-object v3, Loyw;->a:Loyw;

    .line 366
    .line 367
    iput-object v3, v2, Loyq;->a:Loyw;

    .line 368
    .line 369
    const v3, 0x7f0b061a

    .line 370
    .line 371
    .line 372
    invoke-virtual {v2, v3}, Loyq;->g(I)V

    .line 373
    .line 374
    .line 375
    new-instance v3, Lkph;

    .line 376
    .line 377
    const/4 v4, 0x2

    .line 378
    invoke-direct {v3, v1, p0, v4}, Lkph;-><init>(III)V

    .line 379
    .line 380
    .line 381
    iput-object v3, v2, Loyq;->e:Loyv;

    .line 382
    .line 383
    const p0, 0x7f1416ba

    .line 384
    .line 385
    .line 386
    invoke-virtual {v5, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    invoke-virtual {v2, p0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 391
    .line 392
    .line 393
    new-instance v1, Lkpj;

    .line 394
    .line 395
    invoke-direct {v1, v5, v2}, Lkpj;-><init>(Landroid/content/Context;Loyq;)V

    .line 396
    .line 397
    .line 398
    iget p0, p1, Leta;->b:I

    .line 399
    .line 400
    const/16 v2, 0xa

    .line 401
    .line 402
    if-ne p0, v2, :cond_9

    .line 403
    .line 404
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast p0, Letf;

    .line 407
    .line 408
    goto :goto_7

    .line 409
    :cond_9
    sget-object p0, Letf;->a:Letf;

    .line 410
    .line 411
    :goto_7
    move-object v2, p0

    .line 412
    sget-object v3, Lkyk;->m:Lkyk;

    .line 413
    .line 414
    sget-object v4, Lkyk;->n:Lkyk;

    .line 415
    .line 416
    const v5, 0x7f0e0822

    .line 417
    .line 418
    .line 419
    invoke-virtual/range {v0 .. v5}, Liuc;->g(Lkpl;Letf;Lkyk;Lkyk;I)V

    .line 420
    .line 421
    .line 422
    return-void

    .line 423
    :pswitch_a
    move-object v5, v1

    .line 424
    const/16 v1, 0x8

    .line 425
    .line 426
    if-ne p0, v1, :cond_a

    .line 427
    .line 428
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast p0, Lkyt;

    .line 431
    .line 432
    goto :goto_8

    .line 433
    :cond_a
    sget-object p0, Lkyt;->a:Lkyt;

    .line 434
    .line 435
    :goto_8
    invoke-virtual {v0, v5, p0, v11, v3}, Liuc;->e(Landroid/content/Context;Lkyt;ILjava/util/function/BiFunction;)V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :pswitch_b
    move-object v5, v1

    .line 440
    if-eqz v5, :cond_10

    .line 441
    .line 442
    if-ne p0, v7, :cond_b

    .line 443
    .line 444
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p0, Letg;

    .line 447
    .line 448
    goto :goto_9

    .line 449
    :cond_b
    sget-object p0, Letg;->a:Letg;

    .line 450
    .line 451
    :goto_9
    iget-object p0, p0, Letg;->b:Ljava/lang/String;

    .line 452
    .line 453
    new-array p1, v4, [Ljava/lang/Object;

    .line 454
    .line 455
    aput-object p0, p1, v11

    .line 456
    .line 457
    const p0, 0x7f140815

    .line 458
    .line 459
    .line 460
    invoke-static {v5, v11, p0, p1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 461
    .line 462
    .line 463
    goto :goto_c

    .line 464
    :pswitch_c
    move-object v5, v1

    .line 465
    const/4 v1, 0x6

    .line 466
    if-ne p0, v1, :cond_c

    .line 467
    .line 468
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 469
    .line 470
    check-cast p0, Letf;

    .line 471
    .line 472
    goto :goto_a

    .line 473
    :cond_c
    sget-object p0, Letf;->a:Letf;

    .line 474
    .line 475
    :goto_a
    sget-object p1, Lkyk;->i:Lkyk;

    .line 476
    .line 477
    sget-object v1, Lkyk;->j:Lkyk;

    .line 478
    .line 479
    invoke-virtual {v0, v5, p0, p1, v1}, Liuc;->f(Landroid/content/Context;Letf;Lkyk;Lkyk;)V

    .line 480
    .line 481
    .line 482
    goto :goto_c

    .line 483
    :pswitch_d
    move-object v5, v1

    .line 484
    if-eqz v5, :cond_10

    .line 485
    .line 486
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 487
    .line 488
    .line 489
    move-result-object p0

    .line 490
    const v1, 0x7f070a00

    .line 491
    .line 492
    .line 493
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 494
    .line 495
    .line 496
    move-result p0

    .line 497
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    const v2, 0x7f070a01

    .line 502
    .line 503
    .line 504
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 505
    .line 506
    .line 507
    move-result v1

    .line 508
    invoke-static {}, Loyz;->a()Loyq;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    const-string v3, "NGA_MIC_TIP"

    .line 513
    .line 514
    invoke-virtual {v2, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 515
    .line 516
    .line 517
    sget-object v3, Loyw;->a:Loyw;

    .line 518
    .line 519
    iput-object v3, v2, Loyq;->a:Loyw;

    .line 520
    .line 521
    invoke-virtual {v2, v8}, Loyq;->g(I)V

    .line 522
    .line 523
    .line 524
    new-instance v3, Lkph;

    .line 525
    .line 526
    invoke-direct {v3, p0, v1, v11}, Lkph;-><init>(III)V

    .line 527
    .line 528
    .line 529
    iput-object v3, v2, Loyq;->e:Loyv;

    .line 530
    .line 531
    const p0, 0x7f1416bb

    .line 532
    .line 533
    .line 534
    invoke-virtual {v5, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 535
    .line 536
    .line 537
    move-result-object p0

    .line 538
    invoke-virtual {v2, p0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 539
    .line 540
    .line 541
    new-instance v1, Lkpj;

    .line 542
    .line 543
    invoke-direct {v1, v5, v2}, Lkpj;-><init>(Landroid/content/Context;Loyq;)V

    .line 544
    .line 545
    .line 546
    iget p0, p1, Leta;->b:I

    .line 547
    .line 548
    const/4 v2, 0x5

    .line 549
    if-ne p0, v2, :cond_d

    .line 550
    .line 551
    iget-object p0, p1, Leta;->c:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast p0, Letf;

    .line 554
    .line 555
    goto :goto_b

    .line 556
    :cond_d
    sget-object p0, Letf;->a:Letf;

    .line 557
    .line 558
    :goto_b
    move-object v2, p0

    .line 559
    sget-object v3, Lkyk;->g:Lkyk;

    .line 560
    .line 561
    sget-object v4, Lkyk;->h:Lkyk;

    .line 562
    .line 563
    const v5, 0x7f0e0821

    .line 564
    .line 565
    .line 566
    invoke-virtual/range {v0 .. v5}, Liuc;->g(Lkpl;Letf;Lkyk;Lkyk;I)V

    .line 567
    .line 568
    .line 569
    goto :goto_c

    .line 570
    :cond_e
    throw v6

    .line 571
    :cond_f
    throw v6

    .line 572
    :cond_10
    :goto_c
    return-void

    .line 573
    :pswitch_data_0
    .packed-switch 0x5
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_0
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_0
        :pswitch_5
        :pswitch_4
        :pswitch_1
    .end packed-switch

    .line 574
    .line 575
    .line 576
    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    :pswitch_data_1
    .packed-switch 0x19
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
    .end packed-switch
.end method

.method public final d()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lity;->a()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lity;->b:Liuc;

    .line 5
    .line 6
    iget-object v0, v0, Liuc;->d:Lknn;

    .line 7
    .line 8
    iget-object v1, v0, Lknn;->a:Lkpl;

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    iput-object v2, v0, Lknn;->a:Lkpl;

    .line 14
    .line 15
    invoke-interface {v1}, Lkpl;->h()V

    .line 16
    .line 17
    .line 18
    :cond_0
    invoke-virtual {p0}, Lity;->b()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final e(Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lity;->f:Lesv;

    .line 2
    .line 3
    iget v0, v0, Lesv;->b:I

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    and-int/2addr v0, v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lity;->a:Lkny;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    move-object v3, p1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance p1, Lilk;

    .line 18
    .line 19
    const/16 v3, 0x10

    .line 20
    .line 21
    invoke-direct {p1, p0, v3}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    new-instance v3, Lilk;

    .line 25
    .line 26
    const/16 v4, 0x11

    .line 27
    .line 28
    invoke-direct {v3, p0, v4}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    move-object v6, v3

    .line 32
    move-object v3, p1

    .line 33
    move-object p1, v6

    .line 34
    :goto_0
    invoke-virtual {v0, v3, p1, v2}, Lkny;->d(Ljava/lang/Runnable;Ljava/lang/Runnable;Z)V

    .line 35
    .line 36
    .line 37
    :cond_1
    iget-object p1, p0, Lity;->a:Lkny;

    .line 38
    .line 39
    iget-object v0, p0, Lity;->f:Lesv;

    .line 40
    .line 41
    iget-boolean v0, v0, Lesv;->e:Z

    .line 42
    .line 43
    invoke-virtual {p1, v0}, Lkny;->l(Z)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Lity;->f:Lesv;

    .line 47
    .line 48
    iget-object p1, p1, Lesv;->c:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    const-string v3, ""

    .line 55
    .line 56
    if-nez v0, :cond_2

    .line 57
    .line 58
    iget-object v0, p0, Lity;->a:Lkny;

    .line 59
    .line 60
    sget-object v4, Lpvy;->c:Lpvy;

    .line 61
    .line 62
    invoke-virtual {v0, p1, v4, v1}, Lkny;->h(Ljava/lang/String;Lpvy;Z)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    sget-object p1, Lsnk;->af:Lomh;

    .line 67
    .line 68
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Ljava/lang/Boolean;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    if-eqz p1, :cond_3

    .line 79
    .line 80
    iget-object p1, p0, Lity;->f:Lesv;

    .line 81
    .line 82
    iget-object p1, p1, Lesv;->d:Laaxu;

    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-eqz p1, :cond_3

    .line 89
    .line 90
    iget-object p1, p0, Lity;->a:Lkny;

    .line 91
    .line 92
    sget-object v0, Lxed;->a:Lwyx;

    .line 93
    .line 94
    invoke-virtual {p1, v0}, Lkny;->i(Lwyx;)V

    .line 95
    .line 96
    .line 97
    iget-object p1, p0, Lity;->a:Lkny;

    .line 98
    .line 99
    iget-object p1, p1, Lkny;->b:Lkoa;

    .line 100
    .line 101
    if-eqz p1, :cond_5

    .line 102
    .line 103
    iget-object p1, p1, Lkoa;->e:Ljava/lang/String;

    .line 104
    .line 105
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    if-eqz p1, :cond_5

    .line 110
    .line 111
    iget-object p1, p0, Lity;->a:Lkny;

    .line 112
    .line 113
    invoke-virtual {p1}, Lkny;->e()V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_3
    iget-object p1, p0, Lity;->a:Lkny;

    .line 118
    .line 119
    invoke-virtual {p1, v3}, Lkny;->n(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object p1, p0, Lity;->j:Litw;

    .line 123
    .line 124
    iget-object v0, p0, Lity;->h:Loki;

    .line 125
    .line 126
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    if-eqz v0, :cond_4

    .line 131
    .line 132
    const v4, 0x7f140816

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    iput-object v0, p1, Litw;->b:Ljava/lang/String;

    .line 140
    .line 141
    :cond_4
    iget-object v0, p0, Lity;->f:Lesv;

    .line 142
    .line 143
    iget-object v0, v0, Lesv;->d:Laaxu;

    .line 144
    .line 145
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    new-instance v4, Litx;

    .line 153
    .line 154
    invoke-direct {v4, p1}, Litx;-><init>(Litw;)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 162
    .line 163
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    check-cast p1, Lwyx;

    .line 168
    .line 169
    iget-object v0, p0, Lity;->a:Lkny;

    .line 170
    .line 171
    invoke-virtual {v0, p1}, Lkny;->i(Lwyx;)V

    .line 172
    .line 173
    .line 174
    :cond_5
    :goto_1
    sget-object p1, Lipj;->f:Lomh;

    .line 175
    .line 176
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    check-cast p1, Ljava/lang/Boolean;

    .line 181
    .line 182
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 183
    .line 184
    .line 185
    move-result p1

    .line 186
    if-eqz p1, :cond_c

    .line 187
    .line 188
    iget-object p1, p0, Lity;->f:Lesv;

    .line 189
    .line 190
    iget-object p1, p1, Lesv;->h:Ljava/lang/String;

    .line 191
    .line 192
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    if-eqz v0, :cond_6

    .line 197
    .line 198
    iget-object p0, p0, Lity;->a:Lkny;

    .line 199
    .line 200
    iget-object p1, p0, Lkny;->b:Lkoa;

    .line 201
    .line 202
    if-eqz p1, :cond_c

    .line 203
    .line 204
    iget-object p1, p0, Lkny;->a:Lqgi;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Lkny;->a(Lqgi;)Lkno;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    if-eqz p1, :cond_c

    .line 211
    .line 212
    invoke-interface {p1}, Lkno;->c()V

    .line 213
    .line 214
    .line 215
    iget-object p1, p0, Lkny;->b:Lkoa;

    .line 216
    .line 217
    if-eqz p1, :cond_c

    .line 218
    .line 219
    new-instance v0, Lknz;

    .line 220
    .line 221
    invoke-direct {v0, p1}, Lknz;-><init>(Lkoa;)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {v0, v3}, Lknz;->d(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {v0, v2}, Lknz;->b(Z)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v0, v2}, Lknz;->h(Z)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v0}, Lknz;->a()Lkoa;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    iput-object p1, p0, Lkny;->b:Lkoa;

    .line 238
    .line 239
    return-void

    .line 240
    :cond_6
    iget-object v0, p0, Lity;->i:Llut;

    .line 241
    .line 242
    invoke-static {}, Laakf;->l()Lpho;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    invoke-static {}, Lsmp;->a()Lj$/util/Optional;

    .line 247
    .line 248
    .line 249
    move-result-object v4

    .line 250
    sget-object v5, Lipj;->g:Lomh;

    .line 251
    .line 252
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v5

    .line 256
    check-cast v5, Ljava/lang/Boolean;

    .line 257
    .line 258
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 259
    .line 260
    .line 261
    move-result v5

    .line 262
    if-eqz v5, :cond_8

    .line 263
    .line 264
    sget-object v5, Lipj;->h:Lomh;

    .line 265
    .line 266
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v5

    .line 270
    check-cast v5, Ljava/lang/Boolean;

    .line 271
    .line 272
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 273
    .line 274
    .line 275
    move-result v5

    .line 276
    if-eqz v5, :cond_8

    .line 277
    .line 278
    invoke-virtual {v0}, Llut;->G()Z

    .line 279
    .line 280
    .line 281
    move-result v0

    .line 282
    if-eqz v0, :cond_8

    .line 283
    .line 284
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    if-ne v1, v0, :cond_7

    .line 289
    .line 290
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Ljcv;

    .line 295
    .line 296
    invoke-virtual {v0}, Ljcv;->b()Z

    .line 297
    .line 298
    .line 299
    move-result v0

    .line 300
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 305
    .line 306
    .line 307
    move-result-object v4

    .line 308
    :cond_7
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 309
    .line 310
    invoke-virtual {v4, v0}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Ljava/lang/Boolean;

    .line 315
    .line 316
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 317
    .line 318
    .line 319
    move-result v0

    .line 320
    if-eqz v0, :cond_8

    .line 321
    .line 322
    move v0, v1

    .line 323
    goto :goto_2

    .line 324
    :cond_8
    move v0, v2

    .line 325
    :goto_2
    sget-object v4, Lsnk;->Q:Lomh;

    .line 326
    .line 327
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v4

    .line 331
    check-cast v4, Ljava/lang/Boolean;

    .line 332
    .line 333
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 334
    .line 335
    .line 336
    move-result v4

    .line 337
    if-eqz v4, :cond_a

    .line 338
    .line 339
    iget-object v4, p0, Lity;->d:Lipm;

    .line 340
    .line 341
    iget-object v4, v4, Lipm;->j:Lkyd;

    .line 342
    .line 343
    invoke-static {v4}, Lvki;->bf(Lkyd;)Z

    .line 344
    .line 345
    .line 346
    move-result v4

    .line 347
    if-nez v4, :cond_a

    .line 348
    .line 349
    if-eqz v3, :cond_9

    .line 350
    .line 351
    invoke-interface {v3}, Lpho;->j()Lxaf;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    new-instance v3, Lima;

    .line 360
    .line 361
    const/4 v4, 0x4

    .line 362
    invoke-direct {v3, p0, v4}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 363
    .line 364
    .line 365
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 366
    .line 367
    .line 368
    move-result v0

    .line 369
    if-nez v0, :cond_b

    .line 370
    .line 371
    :cond_9
    move v1, v2

    .line 372
    goto :goto_3

    .line 373
    :cond_a
    move v1, v0

    .line 374
    :cond_b
    :goto_3
    iget-object v0, p0, Lity;->a:Lkny;

    .line 375
    .line 376
    iget-object p0, p0, Lity;->f:Lesv;

    .line 377
    .line 378
    iget-boolean p0, p0, Lesv;->i:Z

    .line 379
    .line 380
    invoke-virtual {v0, v1, p1, p0}, Lkny;->g(ZLjava/lang/String;Z)V

    .line 381
    .line 382
    .line 383
    :cond_c
    return-void
.end method

.method public final f(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lity;->a:Lkny;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkny;->m(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
