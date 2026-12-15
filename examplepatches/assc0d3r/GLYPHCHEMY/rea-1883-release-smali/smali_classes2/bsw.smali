.class public final Lbsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lbsw;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbsw;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lbsw;->$cid:I

    .line 2
    .line 3
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 4
    .line 5
    const/high16 v2, -0x80000000

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lacyx;

    .line 15
    .line 16
    iget-object p2, p0, Lacyx;->a:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object v0, Ladke;->a:Ladme;

    .line 19
    .line 20
    if-ne p2, v0, :cond_16

    .line 21
    .line 22
    iput-object p1, p0, Lacyx;->a:Ljava/lang/Object;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_0
    check-cast p1, [B

    .line 26
    .line 27
    sget-object v0, Lvgi;->a:Lvgi;

    .line 28
    .line 29
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-static {v0}, Lvge;->g(Laawz;)Lcdy;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {p1}, Laawg;->s([B)Laawg;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-string v1, "copyFrom(...)"

    .line 42
    .line 43
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, p1}, Lcdy;->L(Laawg;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Lcdy;->K()Lvgi;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    sget-object p1, Lacwf;->a:Lacwf;

    .line 60
    .line 61
    if-eq p0, p1, :cond_15

    .line 62
    .line 63
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_1
    check-cast p1, Lvgi;

    .line 67
    .line 68
    iget-object p1, p1, Lvgi;->c:Laawg;

    .line 69
    .line 70
    invoke-virtual {p1}, Laawg;->A()[B

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    sget-object p1, Lacwf;->a:Lacwf;

    .line 81
    .line 82
    if-eq p0, p1, :cond_15

    .line 83
    .line 84
    sget-object p0, Lactx;->a:Lactx;

    .line 85
    .line 86
    return-object p0

    .line 87
    :pswitch_2
    check-cast p1, Ljava/util/List;

    .line 88
    .line 89
    invoke-static {p1}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Ljava/lang/Iterable;

    .line 94
    .line 95
    invoke-static {p1}, Lzws;->aY(Ljava/lang/Iterable;)Ljava/util/List;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    const/4 v4, 0x0

    .line 100
    const/16 v5, 0x3e

    .line 101
    .line 102
    const-string v1, " "

    .line 103
    .line 104
    const/4 v2, 0x0

    .line 105
    const/4 v3, 0x0

    .line 106
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 111
    .line 112
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    sget-object p1, Lacwf;->a:Lacwf;

    .line 117
    .line 118
    if-eq p0, p1, :cond_15

    .line 119
    .line 120
    sget-object p0, Lactx;->a:Lactx;

    .line 121
    .line 122
    return-object p0

    .line 123
    :pswitch_3
    move-object v0, p1

    .line 124
    check-cast v0, Ljava/util/List;

    .line 125
    .line 126
    invoke-static {v0}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    invoke-static {v0}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    if-eqz v0, :cond_0

    .line 139
    .line 140
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 141
    .line 142
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    sget-object p1, Lacwf;->a:Lacwf;

    .line 147
    .line 148
    if-eq p0, p1, :cond_15

    .line 149
    .line 150
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 151
    .line 152
    return-object p0

    .line 153
    :pswitch_4
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Ladgg;

    .line 156
    .line 157
    invoke-virtual {p0, p1, p2}, Ladgg;->h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    sget-object p1, Lacwf;->a:Lacwf;

    .line 162
    .line 163
    if-eq p0, p1, :cond_15

    .line 164
    .line 165
    sget-object p0, Lactx;->a:Lactx;

    .line 166
    .line 167
    return-object p0

    .line 168
    :pswitch_5
    check-cast p1, Ljava/lang/Number;

    .line 169
    .line 170
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 171
    .line 172
    .line 173
    move-result p1

    .line 174
    if-gtz p1, :cond_1

    .line 175
    .line 176
    const/4 v3, 0x0

    .line 177
    :cond_1
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 178
    .line 179
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    sget-object p1, Lacwf;->a:Lacwf;

    .line 188
    .line 189
    if-eq p0, p1, :cond_15

    .line 190
    .line 191
    sget-object p0, Lactx;->a:Lactx;

    .line 192
    .line 193
    return-object p0

    .line 194
    :pswitch_6
    invoke-static {p1}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    invoke-static {p1}, Lfhf;->ac(Landroid/service/personalcontext/insight/ContextInsight;)Ldos;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    instance-of v0, p1, Ldqg;

    .line 203
    .line 204
    if-ne v3, v0, :cond_2

    .line 205
    .line 206
    move-object v4, p1

    .line 207
    :cond_2
    check-cast v4, Ldqg;

    .line 208
    .line 209
    if-eqz v4, :cond_3

    .line 210
    .line 211
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 212
    .line 213
    invoke-interface {p0, v4, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    sget-object p1, Lacwf;->a:Lacwf;

    .line 218
    .line 219
    if-eq p0, p1, :cond_15

    .line 220
    .line 221
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 222
    .line 223
    return-object p0

    .line 224
    :pswitch_7
    check-cast p1, Ldnl;

    .line 225
    .line 226
    iget-object p1, p1, Ldnl;->b:Ldmg;

    .line 227
    .line 228
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 229
    .line 230
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    sget-object p1, Lacwf;->a:Lacwf;

    .line 235
    .line 236
    if-eq p0, p1, :cond_15

    .line 237
    .line 238
    sget-object p0, Lactx;->a:Lactx;

    .line 239
    .line 240
    return-object p0

    .line 241
    :pswitch_8
    check-cast p1, Ldnl;

    .line 242
    .line 243
    iget-object p1, p1, Ldnl;->a:Ldoe;

    .line 244
    .line 245
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 246
    .line 247
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    sget-object p1, Lacwf;->a:Lacwf;

    .line 252
    .line 253
    if-eq p0, p1, :cond_15

    .line 254
    .line 255
    sget-object p0, Lactx;->a:Lactx;

    .line 256
    .line 257
    return-object p0

    .line 258
    :pswitch_9
    instance-of v0, p2, Ldcw;

    .line 259
    .line 260
    if-eqz v0, :cond_4

    .line 261
    .line 262
    move-object v0, p2

    .line 263
    check-cast v0, Ldcw;

    .line 264
    .line 265
    iget v5, v0, Ldcw;->b:I

    .line 266
    .line 267
    and-int v6, v5, v2

    .line 268
    .line 269
    if-eqz v6, :cond_4

    .line 270
    .line 271
    sub-int/2addr v5, v2

    .line 272
    iput v5, v0, Ldcw;->b:I

    .line 273
    .line 274
    goto :goto_1

    .line 275
    :cond_4
    new-instance v0, Ldcw;

    .line 276
    .line 277
    invoke-direct {v0, p0, p2}, Ldcw;-><init>(Lbsw;Lacvx;)V

    .line 278
    .line 279
    .line 280
    :goto_1
    iget-object p2, v0, Ldcw;->a:Ljava/lang/Object;

    .line 281
    .line 282
    sget-object v2, Lacwf;->a:Lacwf;

    .line 283
    .line 284
    iget v5, v0, Ldcw;->b:I

    .line 285
    .line 286
    if-eqz v5, :cond_6

    .line 287
    .line 288
    if-ne v5, v3, :cond_5

    .line 289
    .line 290
    iget-object p0, v0, Ldcw;->f:Ljava/lang/Object;

    .line 291
    .line 292
    iget-object p0, v0, Ldcw;->e:Ljava/lang/Object;

    .line 293
    .line 294
    iget-object p0, v0, Ldcw;->d:Ljava/lang/Object;

    .line 295
    .line 296
    iget-object p0, v0, Ldcw;->c:Ljava/lang/Object;

    .line 297
    .line 298
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    goto :goto_2

    .line 302
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 303
    .line 304
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 305
    .line 306
    .line 307
    throw p0

    .line 308
    :cond_6
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 312
    .line 313
    instance-of p2, p1, Lcyz;

    .line 314
    .line 315
    if-eqz p2, :cond_7

    .line 316
    .line 317
    iput-object v4, v0, Ldcw;->c:Ljava/lang/Object;

    .line 318
    .line 319
    iput-object v4, v0, Ldcw;->d:Ljava/lang/Object;

    .line 320
    .line 321
    iput-object v4, v0, Ldcw;->e:Ljava/lang/Object;

    .line 322
    .line 323
    iput-object v4, v0, Ldcw;->f:Ljava/lang/Object;

    .line 324
    .line 325
    iput v3, v0, Ldcw;->b:I

    .line 326
    .line 327
    invoke-interface {p0, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    if-eq p0, v2, :cond_10

    .line 332
    .line 333
    :cond_7
    :goto_2
    sget-object p0, Lactx;->a:Lactx;

    .line 334
    .line 335
    return-object p0

    .line 336
    :pswitch_a
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 337
    .line 338
    invoke-interface {p0, p1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 339
    .line 340
    .line 341
    sget-object p0, Lactx;->a:Lactx;

    .line 342
    .line 343
    return-object p0

    .line 344
    :pswitch_b
    instance-of v0, p2, Lqh;

    .line 345
    .line 346
    if-eqz v0, :cond_8

    .line 347
    .line 348
    move-object v0, p2

    .line 349
    check-cast v0, Lqh;

    .line 350
    .line 351
    iget v5, v0, Lqh;->b:I

    .line 352
    .line 353
    and-int v6, v5, v2

    .line 354
    .line 355
    if-eqz v6, :cond_8

    .line 356
    .line 357
    sub-int/2addr v5, v2

    .line 358
    iput v5, v0, Lqh;->b:I

    .line 359
    .line 360
    goto :goto_3

    .line 361
    :cond_8
    new-instance v0, Lqh;

    .line 362
    .line 363
    invoke-direct {v0, p0, p2}, Lqh;-><init>(Lbsw;Lacvx;)V

    .line 364
    .line 365
    .line 366
    :goto_3
    move-object p2, v0

    .line 367
    iget-object v0, p2, Lqh;->a:Ljava/lang/Object;

    .line 368
    .line 369
    sget-object v2, Lacwf;->a:Lacwf;

    .line 370
    .line 371
    iget v5, p2, Lqh;->b:I

    .line 372
    .line 373
    if-eqz v5, :cond_a

    .line 374
    .line 375
    if-ne v5, v3, :cond_9

    .line 376
    .line 377
    iget-object p0, p2, Lqh;->f:Ljava/lang/Object;

    .line 378
    .line 379
    iget-object p0, p2, Lqh;->e:Ljava/lang/Object;

    .line 380
    .line 381
    iget-object p0, p2, Lqh;->d:Ljava/lang/Object;

    .line 382
    .line 383
    iget-object p0, p2, Lqh;->c:Ljava/lang/Object;

    .line 384
    .line 385
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 386
    .line 387
    .line 388
    goto :goto_6

    .line 389
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 390
    .line 391
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    throw p0

    .line 395
    :cond_a
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 396
    .line 397
    .line 398
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p1, Ljava/util/List;

    .line 401
    .line 402
    new-instance v1, Ljava/util/ArrayList;

    .line 403
    .line 404
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 405
    .line 406
    .line 407
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 408
    .line 409
    .line 410
    move-result-object p1

    .line 411
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 412
    .line 413
    .line 414
    move-result v0

    .line 415
    if-eqz v0, :cond_c

    .line 416
    .line 417
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    check-cast v0, Laju;

    .line 422
    .line 423
    iget-object v5, v0, Laju;->a:Ljava/lang/String;

    .line 424
    .line 425
    :try_start_0
    invoke-static {v5}, Laki;->g(Ljava/lang/String;)Lakr;

    .line 426
    .line 427
    .line 428
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 429
    goto :goto_5

    .line 430
    :catch_0
    move-exception v0

    .line 431
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object v5

    .line 435
    const-string v6, "PipePresenceSrc"

    .line 436
    .line 437
    const-string v7, "Failed to create CameraIdentifier for pipeId: "

    .line 438
    .line 439
    invoke-virtual {v7, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 440
    .line 441
    .line 442
    move-result-object v5

    .line 443
    invoke-static {v6, v5, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 444
    .line 445
    .line 446
    move-object v0, v4

    .line 447
    :goto_5
    if-eqz v0, :cond_b

    .line 448
    .line 449
    invoke-interface {v1, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 450
    .line 451
    .line 452
    :cond_b
    goto :goto_4

    .line 453
    :cond_c
    iput-object v4, p2, Lqh;->c:Ljava/lang/Object;

    .line 454
    .line 455
    iput-object v4, p2, Lqh;->d:Ljava/lang/Object;

    .line 456
    .line 457
    iput-object v4, p2, Lqh;->e:Ljava/lang/Object;

    .line 458
    .line 459
    iput-object v4, p2, Lqh;->f:Ljava/lang/Object;

    .line 460
    .line 461
    iput v3, p2, Lqh;->b:I

    .line 462
    .line 463
    invoke-interface {p0, v1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    move-result-object p0

    .line 467
    if-eq p0, v2, :cond_10

    .line 468
    .line 469
    :goto_6
    sget-object p0, Lactx;->a:Lactx;

    .line 470
    .line 471
    goto :goto_9

    .line 472
    :pswitch_c
    instance-of v0, p2, Lbsv;

    .line 473
    .line 474
    if-eqz v0, :cond_d

    .line 475
    .line 476
    move-object v0, p2

    .line 477
    check-cast v0, Lbsv;

    .line 478
    .line 479
    iget v5, v0, Lbsv;->b:I

    .line 480
    .line 481
    and-int v6, v5, v2

    .line 482
    .line 483
    if-eqz v6, :cond_d

    .line 484
    .line 485
    sub-int/2addr v5, v2

    .line 486
    iput v5, v0, Lbsv;->b:I

    .line 487
    .line 488
    goto :goto_7

    .line 489
    :cond_d
    new-instance v0, Lbsv;

    .line 490
    .line 491
    invoke-direct {v0, p0, p2}, Lbsv;-><init>(Lbsw;Lacvx;)V

    .line 492
    .line 493
    .line 494
    :goto_7
    iget-object p2, v0, Lbsv;->a:Ljava/lang/Object;

    .line 495
    .line 496
    sget-object v2, Lacwf;->a:Lacwf;

    .line 497
    .line 498
    iget v5, v0, Lbsv;->b:I

    .line 499
    .line 500
    if-eqz v5, :cond_f

    .line 501
    .line 502
    if-ne v5, v3, :cond_e

    .line 503
    .line 504
    iget-object p0, v0, Lbsv;->g:Ljava/lang/Object;

    .line 505
    .line 506
    iget-object p0, v0, Lbsv;->f:Ljava/lang/Object;

    .line 507
    .line 508
    iget-object p0, v0, Lbsv;->e:Ljava/lang/Object;

    .line 509
    .line 510
    iget-object p0, v0, Lbsv;->c:Ljava/lang/Object;

    .line 511
    .line 512
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 513
    .line 514
    .line 515
    goto :goto_8

    .line 516
    :cond_e
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 517
    .line 518
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 519
    .line 520
    .line 521
    throw p0

    .line 522
    :cond_f
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    iget-object p0, p0, Lbsw;->a:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast p1, Lbut;

    .line 528
    .line 529
    instance-of p2, p1, Lbun;

    .line 530
    .line 531
    if-nez p2, :cond_14

    .line 532
    .line 533
    instance-of p2, p1, Lbsi;

    .line 534
    .line 535
    if-eqz p2, :cond_12

    .line 536
    .line 537
    check-cast p1, Lbsi;

    .line 538
    .line 539
    iget-object p1, p1, Lbsi;->a:Ljava/lang/Object;

    .line 540
    .line 541
    iput-object v4, v0, Lbsv;->c:Ljava/lang/Object;

    .line 542
    .line 543
    iput-object v4, v0, Lbsv;->e:Ljava/lang/Object;

    .line 544
    .line 545
    iput-object v4, v0, Lbsv;->f:Ljava/lang/Object;

    .line 546
    .line 547
    iput-object v4, v0, Lbsv;->g:Ljava/lang/Object;

    .line 548
    .line 549
    iput v3, v0, Lbsv;->b:I

    .line 550
    .line 551
    invoke-interface {p0, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    move-result-object p0

    .line 555
    if-ne p0, v2, :cond_11

    .line 556
    .line 557
    :cond_10
    move-object p0, v2

    .line 558
    goto :goto_9

    .line 559
    :cond_11
    :goto_8
    sget-object p0, Lactx;->a:Lactx;

    .line 560
    .line 561
    goto :goto_9

    .line 562
    :cond_12
    instance-of p0, p1, Lbul;

    .line 563
    .line 564
    if-nez p0, :cond_13

    .line 565
    .line 566
    instance-of p0, p1, Lbuw;

    .line 567
    .line 568
    if-nez p0, :cond_13

    .line 569
    .line 570
    instance-of p0, p1, Lbum;

    .line 571
    .line 572
    if-nez p0, :cond_13

    .line 573
    .line 574
    new-instance p0, Lacti;

    .line 575
    .line 576
    invoke-direct {p0}, Lacti;-><init>()V

    .line 577
    .line 578
    .line 579
    throw p0

    .line 580
    :cond_13
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 581
    .line 582
    const-string p1, "This is a bug in DataStore. Please file a bug at: https://issuetracker.google.com/issues/new?component=907884&template=1466542"

    .line 583
    .line 584
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 585
    .line 586
    .line 587
    throw p0

    .line 588
    :cond_14
    check-cast p1, Lbun;

    .line 589
    .line 590
    iget-object p0, p1, Lbun;->a:Ljava/lang/Throwable;

    .line 591
    .line 592
    throw p0

    .line 593
    :cond_15
    :goto_9
    return-object p0

    .line 594
    :cond_16
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 595
    .line 596
    const-string p1, "Flow has more than one element"

    .line 597
    .line 598
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    throw p0

    .line 602
    nop

    .line 603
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
