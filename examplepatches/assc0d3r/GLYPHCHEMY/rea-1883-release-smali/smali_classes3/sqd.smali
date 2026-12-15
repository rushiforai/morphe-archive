.class public final synthetic Lsqd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lsqd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsqd;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lsqd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-boolean p3, p0, Lsqd;->a:Z

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lsqf;Ltjn;ZI)V
    .locals 0

    .line 13
    iput p4, p0, Lsqd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqd;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsqd;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Lsqd;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Lsxy;ZLesx;I)V
    .locals 0

    .line 14
    iput p4, p0, Lsqd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqd;->c:Ljava/lang/Object;

    iput-boolean p2, p0, Lsqd;->a:Z

    iput-object p3, p0, Lsqd;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;ZLjava/lang/Object;I)V
    .locals 0

    .line 15
    iput p4, p0, Lsqd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqd;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lsqd;->a:Z

    iput-object p3, p0, Lsqd;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    iget v0, p0, Lsqd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Ljava/lang/Void;

    .line 8
    .line 9
    iget-object p1, p0, Lsqd;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p1, Lubk;

    .line 12
    .line 13
    iget-object p1, p1, Lubk;->m:Lubv;

    .line 14
    .line 15
    iget-boolean v0, p0, Lsqd;->a:Z

    .line 16
    .line 17
    iget-object p0, p0, Lsqd;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Ltxx;

    .line 20
    .line 21
    invoke-virtual {p1, p0, v0}, Lubv;->q(Ltxx;Z)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0

    .line 26
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 27
    .line 28
    iget-object p1, p0, Lsqd;->b:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v0, p1

    .line 31
    check-cast v0, Laaxe;

    .line 32
    .line 33
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-virtual {v0}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v2, Ltxx;

    .line 43
    .line 44
    iget v3, v2, Ltxx;->b:I

    .line 45
    .line 46
    or-int/lit8 v3, v3, 0x8

    .line 47
    .line 48
    iput v3, v2, Ltxx;->b:I

    .line 49
    .line 50
    iput-boolean v1, v2, Ltxx;->f:Z

    .line 51
    .line 52
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    move-object v2, v0

    .line 57
    check-cast v2, Ltxx;

    .line 58
    .line 59
    iget-object v0, p0, Lsqd;->c:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v0, Lubk;

    .line 62
    .line 63
    iget-object v1, v0, Lubk;->m:Lubv;

    .line 64
    .line 65
    iget-object v0, v1, Lubv;->j:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {v0, v2}, Luau;->g(Ltxx;)Lycb;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    iget-boolean v4, p0, Lsqd;->a:Z

    .line 72
    .line 73
    new-instance v0, Livx;

    .line 74
    .line 75
    move-object v3, p1

    .line 76
    check-cast v3, Ltxx;

    .line 77
    .line 78
    const/16 v5, 0x8

    .line 79
    .line 80
    invoke-direct/range {v0 .. v5}, Livx;-><init>(Lubv;Ltxx;Ltxx;ZI)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, v6, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    return-object p0

    .line 88
    :pswitch_1
    check-cast p1, Ljava/util/List;

    .line 89
    .line 90
    new-instance v0, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 93
    .line 94
    .line 95
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    :goto_0
    iget-object v1, p0, Lsqd;->b:Ljava/lang/Object;

    .line 100
    .line 101
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    if-eqz v2, :cond_1

    .line 106
    .line 107
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    move-object v5, v2

    .line 112
    check-cast v5, Ltxx;

    .line 113
    .line 114
    iget-boolean v2, v5, Ltxx;->f:Z

    .line 115
    .line 116
    if-nez v2, :cond_0

    .line 117
    .line 118
    iget-object v6, p0, Lsqd;->c:Ljava/lang/Object;

    .line 119
    .line 120
    iget-boolean v4, p0, Lsqd;->a:Z

    .line 121
    .line 122
    move-object v3, v1

    .line 123
    check-cast v3, Lubv;

    .line 124
    .line 125
    iget-object v1, v3, Lubv;->j:Ljava/lang/Object;

    .line 126
    .line 127
    invoke-interface {v1, v5}, Luau;->g(Ltxx;)Lycb;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    new-instance v2, Livx;

    .line 132
    .line 133
    const/16 v7, 0x9

    .line 134
    .line 135
    invoke-direct/range {v2 .. v7}, Livx;-><init>(Lubv;ZLtxx;Lyah;I)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v3, v1, v2}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    :cond_0
    goto :goto_0

    .line 146
    :cond_1
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    new-instance p1, Lrhf;

    .line 151
    .line 152
    const/4 v0, 0x5

    .line 153
    invoke-direct {p1, v0}, Lrhf;-><init>(I)V

    .line 154
    .line 155
    .line 156
    check-cast v1, Lubv;

    .line 157
    .line 158
    iget-object v0, v1, Lubv;->e:Ljava/lang/Object;

    .line 159
    .line 160
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    return-object p0

    .line 165
    :pswitch_2
    check-cast p1, Ljava/lang/Boolean;

    .line 166
    .line 167
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 168
    .line 169
    .line 170
    move-result p1

    .line 171
    if-nez p1, :cond_2

    .line 172
    .line 173
    new-instance p0, Ljava/io/IOException;

    .line 174
    .line 175
    const-string p1, "Unable to update file group metadata"

    .line 176
    .line 177
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    new-instance p1, Lyco;

    .line 181
    .line 182
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 183
    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_2
    iget-object p1, p0, Lsqd;->c:Ljava/lang/Object;

    .line 187
    .line 188
    iget-boolean p0, p0, Lsqd;->a:Z

    .line 189
    .line 190
    const-string v0, "Future was expected to be done: %s"

    .line 191
    .line 192
    if-eqz p0, :cond_3

    .line 193
    .line 194
    invoke-interface {p1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 195
    .line 196
    .line 197
    move-result p0

    .line 198
    invoke-static {p0, v0, p1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    invoke-static {p1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    check-cast p0, Ltxq;

    .line 206
    .line 207
    invoke-static {p0}, Lvki;->ak(Ltxq;)V

    .line 208
    .line 209
    .line 210
    :cond_3
    invoke-interface {p1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 211
    .line 212
    .line 213
    move-result p0

    .line 214
    invoke-static {p0, v0, p1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    invoke-static {p1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    check-cast p0, Ltxq;

    .line 222
    .line 223
    if-nez p0, :cond_4

    .line 224
    .line 225
    sget-object p0, Lybx;->a:Lycb;

    .line 226
    .line 227
    return-object p0

    .line 228
    :cond_4
    new-instance p1, Lybx;

    .line 229
    .line 230
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    :goto_1
    move-object p0, p1

    .line 234
    return-object p0

    .line 235
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 236
    .line 237
    iget-boolean p1, p0, Lsqd;->a:Z

    .line 238
    .line 239
    iget-object v0, p0, Lsqd;->b:Ljava/lang/Object;

    .line 240
    .line 241
    iget-object p0, p0, Lsqd;->c:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast p0, Ltgj;

    .line 244
    .line 245
    check-cast v0, Lya;

    .line 246
    .line 247
    invoke-virtual {p0, v0, p1}, Ltgj;->g(Lya;Z)Lycb;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    return-object p0

    .line 252
    :pswitch_4
    check-cast p1, Lkxj;

    .line 253
    .line 254
    iget v0, p1, Lkxj;->c:I

    .line 255
    .line 256
    invoke-static {v0}, Lkxh;->b(I)Lkxh;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    if-nez v0, :cond_5

    .line 261
    .line 262
    sget-object v0, Lkxh;->T:Lkxh;

    .line 263
    .line 264
    :cond_5
    iget-boolean v1, p0, Lsqd;->a:Z

    .line 265
    .line 266
    iget-object v2, p0, Lsqd;->c:Ljava/lang/Object;

    .line 267
    .line 268
    if-nez v1, :cond_6

    .line 269
    .line 270
    iget-object p0, p0, Lsqd;->b:Ljava/lang/Object;

    .line 271
    .line 272
    move-object v1, v2

    .line 273
    check-cast v1, Lsxy;

    .line 274
    .line 275
    iget-object v3, v1, Lsxy;->g:Ltea;

    .line 276
    .line 277
    iget-object v1, v1, Lsxy;->p:Lkyd;

    .line 278
    .line 279
    check-cast p0, Lesx;

    .line 280
    .line 281
    invoke-interface {v3, p0, v0, v1}, Ltea;->s(Lesx;Lkxh;Lkyd;)V

    .line 282
    .line 283
    .line 284
    :cond_6
    check-cast v2, Lsxy;

    .line 285
    .line 286
    iget-object p0, v2, Lsxy;->e:Lsxt;

    .line 287
    .line 288
    invoke-virtual {p0, p1}, Lsxt;->c(Lkxj;)Lycb;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    return-object p0

    .line 293
    :pswitch_5
    check-cast p1, Lepi;

    .line 294
    .line 295
    iget-boolean v0, p0, Lsqd;->a:Z

    .line 296
    .line 297
    iget-object v1, p0, Lsqd;->b:Ljava/lang/Object;

    .line 298
    .line 299
    iget-object p0, p0, Lsqd;->c:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Lfnz;

    .line 302
    .line 303
    check-cast v1, Lfnr;

    .line 304
    .line 305
    invoke-virtual {p0, p1, v1, v0}, Lfnz;->d(Lepi;Lfnr;Z)Lycb;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    return-object p0

    .line 310
    :pswitch_6
    check-cast p1, Ljava/lang/Boolean;

    .line 311
    .line 312
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 313
    .line 314
    .line 315
    move-result v0

    .line 316
    iget-object v2, p0, Lsqd;->b:Ljava/lang/Object;

    .line 317
    .line 318
    if-eqz v0, :cond_7

    .line 319
    .line 320
    iget-object v0, p0, Lsqd;->c:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast v0, Ltjn;

    .line 323
    .line 324
    iget-object v0, v0, Ltjn;->d:Lkxd;

    .line 325
    .line 326
    move-object v3, v2

    .line 327
    check-cast v3, Lsqf;

    .line 328
    .line 329
    invoke-virtual {v3, v0}, Lsqf;->h(Lkxd;)V

    .line 330
    .line 331
    .line 332
    :cond_7
    iget-boolean p0, p0, Lsqd;->a:Z

    .line 333
    .line 334
    if-nez p0, :cond_8

    .line 335
    .line 336
    move-object v0, v2

    .line 337
    check-cast v0, Lsqf;

    .line 338
    .line 339
    iget-object v3, v0, Lsqf;->m:Ltjn;

    .line 340
    .line 341
    iget-object v3, v3, Ltjn;->c:Ljava/lang/String;

    .line 342
    .line 343
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 344
    .line 345
    .line 346
    move-result v3

    .line 347
    if-eqz v3, :cond_8

    .line 348
    .line 349
    iget-object p0, v0, Lsqf;->r:Lacjv;

    .line 350
    .line 351
    new-instance p1, Ltjo;

    .line 352
    .line 353
    sget-object v0, Labat;->K:Labat;

    .line 354
    .line 355
    invoke-direct {p1, v0, p0}, Ltjo;-><init>(Labat;Lacjv;)V

    .line 356
    .line 357
    .line 358
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    goto :goto_3

    .line 363
    :cond_8
    check-cast v2, Lsqf;

    .line 364
    .line 365
    invoke-virtual {v2}, Lsqf;->i()V

    .line 366
    .line 367
    .line 368
    sget-object v0, Lsnk;->ac:Lomh;

    .line 369
    .line 370
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    check-cast v0, Ljava/lang/Boolean;

    .line 375
    .line 376
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 377
    .line 378
    .line 379
    move-result v0

    .line 380
    const/4 v3, 0x1

    .line 381
    if-eqz v0, :cond_9

    .line 382
    .line 383
    if-nez p0, :cond_9

    .line 384
    .line 385
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 386
    .line 387
    .line 388
    move-result p0

    .line 389
    if-nez p0, :cond_9

    .line 390
    .line 391
    iget-object p0, v2, Lsqf;->m:Ltjn;

    .line 392
    .line 393
    iget-object p0, p0, Ltjn;->h:Lkyd;

    .line 394
    .line 395
    invoke-static {p0}, Lvki;->bf(Lkyd;)Z

    .line 396
    .line 397
    .line 398
    move-result p0

    .line 399
    if-eqz p0, :cond_9

    .line 400
    .line 401
    move v8, v3

    .line 402
    goto :goto_2

    .line 403
    :cond_9
    move v8, v1

    .line 404
    :goto_2
    iget-object p0, v2, Lsqf;->c:Ltgb;

    .line 405
    .line 406
    iget-object v0, v2, Lsqf;->m:Ltjn;

    .line 407
    .line 408
    iget-object v5, v0, Ltjn;->b:Ljava/util/Locale;

    .line 409
    .line 410
    iget-object v6, v0, Ltjn;->c:Ljava/lang/String;

    .line 411
    .line 412
    iget-object v7, v2, Lsqf;->r:Lacjv;

    .line 413
    .line 414
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 415
    .line 416
    .line 417
    move-result p1

    .line 418
    xor-int/lit8 v11, p1, 0x1

    .line 419
    .line 420
    iget-object p1, v2, Lsqf;->m:Ltjn;

    .line 421
    .line 422
    iget-object v12, p1, Ltjn;->h:Lkyd;

    .line 423
    .line 424
    new-instance v4, Ltjy;

    .line 425
    .line 426
    const/4 v10, 0x0

    .line 427
    move v9, v8

    .line 428
    invoke-direct/range {v4 .. v12}, Ltjy;-><init>(Ljava/util/Locale;Ljava/lang/String;Lacjv;ZZZZLkyd;)V

    .line 429
    .line 430
    .line 431
    invoke-virtual {p0, v4}, Ltgb;->a(Ltjy;)Lycb;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    new-instance p1, Ltjo;

    .line 436
    .line 437
    sget-object v0, Labat;->K:Labat;

    .line 438
    .line 439
    invoke-direct {p1, v0, v7}, Ltjo;-><init>(Labat;Lacjv;)V

    .line 440
    .line 441
    .line 442
    invoke-static {p0, p1}, Ltjs;->i(Lycb;Ljava/lang/Object;)Lycb;

    .line 443
    .line 444
    .line 445
    move-result-object p0

    .line 446
    :goto_3
    return-object p0

    .line 447
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
