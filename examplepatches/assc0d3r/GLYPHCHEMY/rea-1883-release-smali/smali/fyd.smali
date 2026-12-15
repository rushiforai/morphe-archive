.class public final synthetic Lfyd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lfyd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfyd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lfyd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfyd;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfyd;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 14

    .line 1
    iget v0, p0, Lfyd;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-nez p1, :cond_19

    .line 19
    .line 20
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Ltxx;

    .line 23
    .line 24
    iget-object p1, p0, Ltxx;->c:Ljava/lang/String;

    .line 25
    .line 26
    iget-object v0, p0, Ltxx;->e:Ljava/lang/String;

    .line 27
    .line 28
    const/4 v1, 0x3

    .line 29
    new-array v1, v1, [Ljava/lang/Object;

    .line 30
    .line 31
    const-string v2, "FileGroupManager"

    .line 32
    .line 33
    aput-object v2, v1, v4

    .line 34
    .line 35
    aput-object p1, v1, v5

    .line 36
    .line 37
    aput-object v0, v1, v3

    .line 38
    .line 39
    const-string p1, "%s: Failed to remove pending version for group: \'%s\'; account: \'%s\'"

    .line 40
    .line 41
    invoke-static {p1, v1}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    new-instance p1, Ljava/io/IOException;

    .line 45
    .line 46
    iget-object p0, p0, Ltxx;->c:Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    const-string v0, "Failed to remove pending group: "

    .line 53
    .line 54
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    new-instance p0, Lyco;

    .line 62
    .line 63
    invoke-direct {p0, p1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 64
    .line 65
    .line 66
    return-object p0

    .line 67
    :pswitch_0
    check-cast p1, Ljava/util/List;

    .line 68
    .line 69
    new-instance v0, Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 72
    .line 73
    .line 74
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    :goto_0
    iget-object v1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    if-eqz v2, :cond_1

    .line 85
    .line 86
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    check-cast v2, Ltxx;

    .line 91
    .line 92
    iget-boolean v3, v2, Ltxx;->f:Z

    .line 93
    .line 94
    if-nez v3, :cond_0

    .line 95
    .line 96
    iget-object v3, p0, Lfyd;->b:Ljava/lang/Object;

    .line 97
    .line 98
    move-object v6, v1

    .line 99
    check-cast v6, Lubv;

    .line 100
    .line 101
    invoke-virtual {v6, v2, v4}, Lubv;->q(Ltxx;Z)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object v7

    .line 105
    new-instance v8, Luaw;

    .line 106
    .line 107
    invoke-direct {v8, v1, v2, v3, v5}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v6, v7, v8}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    :cond_0
    goto :goto_0

    .line 118
    :cond_1
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    new-instance p1, Llai;

    .line 123
    .line 124
    const/16 v0, 0xa

    .line 125
    .line 126
    invoke-direct {p1, v0}, Llai;-><init>(I)V

    .line 127
    .line 128
    .line 129
    check-cast v1, Lubv;

    .line 130
    .line 131
    iget-object v0, v1, Lubv;->e:Ljava/lang/Object;

    .line 132
    .line 133
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    return-object p0

    .line 138
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 139
    .line 140
    iget-object p1, p0, Lfyd;->b:Ljava/lang/Object;

    .line 141
    .line 142
    move-object v0, p1

    .line 143
    check-cast v0, Ljava/io/PrintWriter;

    .line 144
    .line 145
    const-string v2, "MDD_STALE_FILE_GROUPS:"

    .line 146
    .line 147
    invoke-virtual {v0, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Lubv;

    .line 153
    .line 154
    iget-object v0, p0, Lubv;->j:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-interface {v0}, Luau;->e()Lycb;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    new-instance v2, Ltgh;

    .line 161
    .line 162
    invoke-direct {v2, p1, v1}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p0, v0, v2}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    return-object p0

    .line 170
    :pswitch_2
    check-cast p1, Ljava/lang/Void;

    .line 171
    .line 172
    iget-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p1, Ltxq;

    .line 175
    .line 176
    invoke-static {p1}, Lvki;->ab(Ltxq;)Z

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    if-eqz v0, :cond_2

    .line 181
    .line 182
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast p0, Lubv;

    .line 185
    .line 186
    invoke-virtual {p0, p1}, Lubv;->n(Ltxq;)Lycb;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    return-object p0

    .line 191
    :cond_2
    sget-object p0, Lybx;->a:Lycb;

    .line 192
    .line 193
    return-object p0

    .line 194
    :pswitch_3
    check-cast p1, Ltxq;

    .line 195
    .line 196
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 197
    .line 198
    if-eqz p1, :cond_3

    .line 199
    .line 200
    iget p1, p1, Ltxq;->f:I

    .line 201
    .line 202
    move-object v1, v0

    .line 203
    check-cast v1, Laawz;

    .line 204
    .line 205
    invoke-virtual {v1}, Laawz;->O()V

    .line 206
    .line 207
    .line 208
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 209
    .line 210
    check-cast v1, Lxyj;

    .line 211
    .line 212
    sget-object v2, Lxyj;->a:Lxyj;

    .line 213
    .line 214
    iget v2, v1, Lxyj;->b:I

    .line 215
    .line 216
    or-int/2addr v2, v3

    .line 217
    iput v2, v1, Lxyj;->b:I

    .line 218
    .line 219
    iput p1, v1, Lxyj;->d:I

    .line 220
    .line 221
    :cond_3
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Ltxe;

    .line 224
    .line 225
    iget-object p1, p0, Ltxe;->a:Ltxd;

    .line 226
    .line 227
    iget p1, p1, Ltxd;->aL:I

    .line 228
    .line 229
    check-cast v0, Laawz;

    .line 230
    .line 231
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    check-cast p1, Lxyj;

    .line 236
    .line 237
    iget p0, p0, Ltxe;->b:I

    .line 238
    .line 239
    sget-object p0, Lybx;->a:Lycb;

    .line 240
    .line 241
    return-object p0

    .line 242
    :pswitch_4
    check-cast p1, Ltxq;

    .line 243
    .line 244
    iget-object v0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast v0, Laaxe;

    .line 247
    .line 248
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    invoke-virtual {v0}, Laawz;->O()V

    .line 253
    .line 254
    .line 255
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 256
    .line 257
    check-cast v1, Ltxx;

    .line 258
    .line 259
    iget v2, v1, Ltxx;->b:I

    .line 260
    .line 261
    or-int/lit8 v2, v2, 0x8

    .line 262
    .line 263
    iput v2, v1, Ltxx;->b:I

    .line 264
    .line 265
    iput-boolean v4, v1, Ltxx;->f:Z

    .line 266
    .line 267
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    check-cast v0, Ltxx;

    .line 272
    .line 273
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast p0, Lubv;

    .line 276
    .line 277
    iget-object p0, p0, Lubv;->j:Ljava/lang/Object;

    .line 278
    .line 279
    invoke-interface {p0, v0, p1}, Luau;->l(Ltxx;Ltxq;)Lycb;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    return-object p0

    .line 284
    :pswitch_5
    check-cast p1, Ljava/lang/Void;

    .line 285
    .line 286
    iget-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 287
    .line 288
    if-eqz p1, :cond_4

    .line 289
    .line 290
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 291
    .line 292
    new-instance v0, Lxad;

    .line 293
    .line 294
    invoke-direct {v0}, Lxad;-><init>()V

    .line 295
    .line 296
    .line 297
    move-object v1, p0

    .line 298
    check-cast v1, Lubv;

    .line 299
    .line 300
    iget-object v4, v1, Lubv;->j:Ljava/lang/Object;

    .line 301
    .line 302
    invoke-interface {v4}, Luau;->c()Lycb;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    new-instance v5, Luam;

    .line 307
    .line 308
    invoke-direct {v5, v0, v3}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v1, v4, v5}, Lubv;->y(Lycb;Lwqz;)Lycb;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    new-instance v3, Ltcc;

    .line 316
    .line 317
    const/16 v4, 0x10

    .line 318
    .line 319
    invoke-direct {v3, p0, p1, v4, v2}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v1, v0, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    return-object p0

    .line 327
    :cond_4
    sget-object p0, Lybx;->a:Lycb;

    .line 328
    .line 329
    return-object p0

    .line 330
    :pswitch_6
    check-cast p1, Ljava/lang/Boolean;

    .line 331
    .line 332
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 333
    .line 334
    .line 335
    move-result p1

    .line 336
    if-nez p1, :cond_5

    .line 337
    .line 338
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 339
    .line 340
    new-instance p1, Ljava/io/IOException;

    .line 341
    .line 342
    check-cast p0, Ltxx;

    .line 343
    .line 344
    iget-object p0, p0, Ltxx;->c:Ljava/lang/String;

    .line 345
    .line 346
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    const-string v0, "Failed to write updated group: "

    .line 351
    .line 352
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 353
    .line 354
    .line 355
    move-result-object p0

    .line 356
    invoke-direct {p1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 357
    .line 358
    .line 359
    new-instance p0, Lyco;

    .line 360
    .line 361
    invoke-direct {p0, p1}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 362
    .line 363
    .line 364
    return-object p0

    .line 365
    :cond_5
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 366
    .line 367
    return-object p0

    .line 368
    :pswitch_7
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v0, Lsxy;

    .line 371
    .line 372
    iget-object v0, v0, Lsxy;->m:Ltka;

    .line 373
    .line 374
    check-cast p1, Lacjv;

    .line 375
    .line 376
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 377
    .line 378
    check-cast p0, Lkyi;

    .line 379
    .line 380
    invoke-virtual {v0, p0}, Ltka;->a(Lkyi;)Z

    .line 381
    .line 382
    .line 383
    move-result p0

    .line 384
    if-eqz p0, :cond_6

    .line 385
    .line 386
    sget-object p0, Lsxy;->a:Lxhg;

    .line 387
    .line 388
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    check-cast p0, Lxhd;

    .line 393
    .line 394
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEventHandler"

    .line 395
    .line 396
    const-string v1, "handleJarvisState"

    .line 397
    .line 398
    const/16 v2, 0x168

    .line 399
    .line 400
    const-string v3, "KeyboardEventHandler.java"

    .line 401
    .line 402
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    check-cast p0, Lxhd;

    .line 407
    .line 408
    const-string v0, "Extending idle timeout by: %s [SD]"

    .line 409
    .line 410
    sget-object v1, Lsxy;->b:Lj$/time/Duration;

    .line 411
    .line 412
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 413
    .line 414
    .line 415
    iget-object p0, p1, Lacjv;->a:Ljava/lang/Object;

    .line 416
    .line 417
    check-cast p0, Lsqf;

    .line 418
    .line 419
    iget-object p0, p0, Lsqf;->f:Ltjz;

    .line 420
    .line 421
    invoke-virtual {p0}, Ltjz;->a()Lj$/time/Duration;

    .line 422
    .line 423
    .line 424
    move-result-object p1

    .line 425
    invoke-virtual {p1, v1}, Lj$/time/Duration;->plus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 426
    .line 427
    .line 428
    move-result-object p1

    .line 429
    sget-object v0, Lsqf;->a:Lxhg;

    .line 430
    .line 431
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    check-cast v0, Lxhd;

    .line 436
    .line 437
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation$Controller"

    .line 438
    .line 439
    const-string v2, "oneOffExtendIdleTimeout"

    .line 440
    .line 441
    const/16 v3, 0x1e5

    .line 442
    .line 443
    const-string v4, "Dictation.java"

    .line 444
    .line 445
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    check-cast v0, Lxhd;

    .line 450
    .line 451
    const-string v1, "Setting idle timeout to %s [SD]"

    .line 452
    .line 453
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 454
    .line 455
    .line 456
    iget-object v0, p0, Ltjz;->b:Ljava/lang/Object;

    .line 457
    .line 458
    iget-object v1, p0, Ltjz;->a:Ljava/lang/Object;

    .line 459
    .line 460
    invoke-static {v1, p1, v0}, Ltjs;->c(Ljava/lang/Runnable;Lj$/time/Duration;Lycf;)Lycb;

    .line 461
    .line 462
    .line 463
    move-result-object p1

    .line 464
    invoke-virtual {p0, p1}, Ltjz;->c(Lycb;)V

    .line 465
    .line 466
    .line 467
    :cond_6
    sget-object p0, Lybx;->a:Lycb;

    .line 468
    .line 469
    return-object p0

    .line 470
    :pswitch_8
    check-cast p1, Ljava/util/List;

    .line 471
    .line 472
    new-instance p1, Ljava/util/ArrayList;

    .line 473
    .line 474
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 475
    .line 476
    .line 477
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 478
    .line 479
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 488
    .line 489
    .line 490
    move-result v1

    .line 491
    if-eqz v1, :cond_9

    .line 492
    .line 493
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v1

    .line 497
    check-cast v1, Ljava/util/Map$Entry;

    .line 498
    .line 499
    new-instance v2, Llud;

    .line 500
    .line 501
    invoke-direct {v2}, Llud;-><init>()V

    .line 502
    .line 503
    .line 504
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v6

    .line 508
    check-cast v6, Ljava/lang/String;

    .line 509
    .line 510
    invoke-virtual {v2, v6}, Llud;->e(Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v6

    .line 517
    check-cast v6, Ljava/lang/String;

    .line 518
    .line 519
    invoke-virtual {v2, v6}, Llud;->c(Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    invoke-static {v3}, Llue;->b(I)Z

    .line 523
    .line 524
    .line 525
    move-result v6

    .line 526
    if-eqz v6, :cond_8

    .line 527
    .line 528
    iget-object v6, v2, Llud;->c:Landroid/net/Uri;

    .line 529
    .line 530
    if-nez v6, :cond_7

    .line 531
    .line 532
    iget-object v6, p0, Lfyd;->a:Ljava/lang/Object;

    .line 533
    .line 534
    iput v3, v2, Llud;->b:I

    .line 535
    .line 536
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    check-cast v1, Ljava/lang/String;

    .line 541
    .line 542
    invoke-static {v1}, Lpjh;->aF(Ljava/lang/String;)I

    .line 543
    .line 544
    .line 545
    move-result v1

    .line 546
    iput v1, v2, Llud;->a:I

    .line 547
    .line 548
    check-cast v6, Lsdd;

    .line 549
    .line 550
    invoke-virtual {v6}, Lsdd;->c()[B

    .line 551
    .line 552
    .line 553
    move-result-object v1

    .line 554
    array-length v7, v1

    .line 555
    invoke-static {v1, v7}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 556
    .line 557
    .line 558
    move-result-object v1

    .line 559
    iput-object v1, v2, Llud;->h:[B

    .line 560
    .line 561
    invoke-virtual {v2}, Llud;->a()Llue;

    .line 562
    .line 563
    .line 564
    move-result-object v1

    .line 565
    invoke-virtual {v6, v1}, Lsdd;->a(Llue;)Lycb;

    .line 566
    .line 567
    .line 568
    move-result-object v1

    .line 569
    new-instance v2, Lsdc;

    .line 570
    .line 571
    invoke-direct {v2, v4}, Lsdc;-><init>(I)V

    .line 572
    .line 573
    .line 574
    iget-object v6, v6, Lsdd;->d:Ljava/util/concurrent/Executor;

    .line 575
    .line 576
    sget v7, Lyab;->c:I

    .line 577
    .line 578
    new-instance v7, Lxzz;

    .line 579
    .line 580
    invoke-direct {v7, v1, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 581
    .line 582
    .line 583
    invoke-static {v6, v7}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 584
    .line 585
    .line 586
    move-result-object v2

    .line 587
    invoke-interface {v1, v7, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 588
    .line 589
    .line 590
    invoke-interface {p1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 591
    .line 592
    .line 593
    goto :goto_1

    .line 594
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 595
    .line 596
    const-string p1, "Attestation is not supported for local computation."

    .line 597
    .line 598
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    throw p0

    .line 602
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 603
    .line 604
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 605
    .line 606
    .line 607
    throw p0

    .line 608
    :cond_9
    new-instance p0, Lyaq;

    .line 609
    .line 610
    invoke-static {p1}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 611
    .line 612
    .line 613
    move-result-object p1

    .line 614
    invoke-direct {p0, p1, v5}, Lyaq;-><init>(Lwyn;Z)V

    .line 615
    .line 616
    .line 617
    return-object p0

    .line 618
    :pswitch_9
    check-cast p1, Ltwi;

    .line 619
    .line 620
    iget-object v0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 621
    .line 622
    if-eqz p1, :cond_a

    .line 623
    .line 624
    move-object v1, v0

    .line 625
    check-cast v1, Lqbs;

    .line 626
    .line 627
    iget-object v1, v1, Lqbs;->c:Lqbp;

    .line 628
    .line 629
    move-object v6, v0

    .line 630
    check-cast v6, Lqbs;

    .line 631
    .line 632
    iget-object v6, v6, Lqbs;->d:Ljava/util/function/Consumer;

    .line 633
    .line 634
    invoke-static {v6, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 635
    .line 636
    .line 637
    goto :goto_2

    .line 638
    :cond_a
    move-object p1, v0

    .line 639
    check-cast p1, Lqbs;

    .line 640
    .line 641
    iget-object v1, p1, Lqbs;->b:Lqbp;

    .line 642
    .line 643
    :goto_2
    check-cast v0, Lqbs;

    .line 644
    .line 645
    iget-object p1, v0, Lqbs;->h:Lona;

    .line 646
    .line 647
    invoke-virtual {p1}, Lona;->l()Laayi;

    .line 648
    .line 649
    .line 650
    move-result-object p1

    .line 651
    instance-of v6, p1, Ltwu;

    .line 652
    .line 653
    if-eqz v6, :cond_b

    .line 654
    .line 655
    move-object v6, p1

    .line 656
    check-cast v6, Ltwu;

    .line 657
    .line 658
    iget-object v7, v0, Lqbs;->i:Lwqz;

    .line 659
    .line 660
    if-nez v7, :cond_b

    .line 661
    .line 662
    move-object v2, v6

    .line 663
    goto :goto_3

    .line 664
    :cond_b
    iget-object v6, v0, Lqbs;->i:Lwqz;

    .line 665
    .line 666
    if-eqz v6, :cond_c

    .line 667
    .line 668
    invoke-interface {v6, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 669
    .line 670
    .line 671
    move-result-object p1

    .line 672
    move-object v2, p1

    .line 673
    check-cast v2, Ltwu;

    .line 674
    .line 675
    :cond_c
    :goto_3
    if-nez v2, :cond_d

    .line 676
    .line 677
    new-instance p0, Ljava/lang/RuntimeException;

    .line 678
    .line 679
    iget-object p1, v0, Lqbs;->a:Ljava/lang/String;

    .line 680
    .line 681
    new-array v0, v5, [Ljava/lang/Object;

    .line 682
    .line 683
    aput-object p1, v0, v4

    .line 684
    .line 685
    const-string p1, "cannot start download %s because there\'s no DataFileGroup in flags"

    .line 686
    .line 687
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 688
    .line 689
    .line 690
    move-result-object p1

    .line 691
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    new-instance p1, Lyco;

    .line 695
    .line 696
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 697
    .line 698
    .line 699
    goto :goto_4

    .line 700
    :cond_d
    iget-object p1, v0, Lqbs;->a:Ljava/lang/String;

    .line 701
    .line 702
    iget-object v0, v2, Ltwu;->c:Ljava/lang/String;

    .line 703
    .line 704
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 705
    .line 706
    .line 707
    move-result v0

    .line 708
    if-eqz v0, :cond_e

    .line 709
    .line 710
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 711
    .line 712
    check-cast p0, Lqbu;

    .line 713
    .line 714
    iget-object p0, p0, Lqbu;->c:Lqbo;

    .line 715
    .line 716
    invoke-virtual {p0, v2, v1}, Lqbo;->c(Ltwu;Lqbp;)Lycb;

    .line 717
    .line 718
    .line 719
    move-result-object p0

    .line 720
    return-object p0

    .line 721
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 722
    .line 723
    iget-object v0, v2, Ltwu;->c:Ljava/lang/String;

    .line 724
    .line 725
    new-array v1, v3, [Ljava/lang/Object;

    .line 726
    .line 727
    aput-object v0, v1, v4

    .line 728
    .line 729
    aput-object p1, v1, v5

    .line 730
    .line 731
    const-string p1, "group_name in proto is different from addDataByFlag parameter (%s vs %s)"

    .line 732
    .line 733
    invoke-static {p1, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 734
    .line 735
    .line 736
    move-result-object p1

    .line 737
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 738
    .line 739
    .line 740
    throw p0

    .line 741
    :pswitch_a
    check-cast p1, Ljava/lang/Boolean;

    .line 742
    .line 743
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 744
    .line 745
    .line 746
    move-result p1

    .line 747
    if-eqz p1, :cond_f

    .line 748
    .line 749
    iget-object p1, p0, Lfyd;->b:Ljava/lang/Object;

    .line 750
    .line 751
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 752
    .line 753
    check-cast p0, Lqbo;

    .line 754
    .line 755
    iget-object p0, p0, Lqbo;->i:Ltyt;

    .line 756
    .line 757
    check-cast p1, Ltwn;

    .line 758
    .line 759
    invoke-virtual {p0, p1}, Ltyt;->c(Ltwn;)Lycb;

    .line 760
    .line 761
    .line 762
    move-result-object p0

    .line 763
    return-object p0

    .line 764
    :cond_f
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 765
    .line 766
    new-instance p1, Lybx;

    .line 767
    .line 768
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 769
    .line 770
    .line 771
    :goto_4
    move-object p0, p1

    .line 772
    return-object p0

    .line 773
    :pswitch_b
    move-object v13, p1

    .line 774
    check-cast v13, Ljava/lang/Throwable;

    .line 775
    .line 776
    instance-of p1, v13, Ljava/util/concurrent/CancellationException;

    .line 777
    .line 778
    iget-object v0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 779
    .line 780
    iget-object v3, p0, Lfyd;->b:Ljava/lang/Object;

    .line 781
    .line 782
    const-string v12, "DownloadManager.java"

    .line 783
    .line 784
    if-eqz p1, :cond_10

    .line 785
    .line 786
    sget-object p0, Lqbo;->a:Lxhg;

    .line 787
    .line 788
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 789
    .line 790
    .line 791
    move-result-object p0

    .line 792
    check-cast p0, Lxhd;

    .line 793
    .line 794
    const-string p1, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 795
    .line 796
    const-string v0, "startDownload"

    .line 797
    .line 798
    const/16 v1, 0x297

    .line 799
    .line 800
    invoke-interface {p0, p1, v0, v1, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 801
    .line 802
    .line 803
    move-result-object p0

    .line 804
    check-cast p0, Lxhd;

    .line 805
    .line 806
    const-string p1, "download canceled, will reschedule later."

    .line 807
    .line 808
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 809
    .line 810
    .line 811
    sget-object p0, Lybw;->a:Lybw;

    .line 812
    .line 813
    if-nez p0, :cond_1a

    .line 814
    .line 815
    new-instance p0, Lybw;

    .line 816
    .line 817
    invoke-direct {p0}, Lybw;-><init>()V

    .line 818
    .line 819
    .line 820
    return-object p0

    .line 821
    :cond_10
    sget-object p0, Lqbo;->a:Lxhg;

    .line 822
    .line 823
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 824
    .line 825
    .line 826
    move-result-object v6

    .line 827
    move-object p1, v0

    .line 828
    check-cast p1, Lqbn;

    .line 829
    .line 830
    iget-object v8, p1, Lqbn;->a:Ljava/lang/String;

    .line 831
    .line 832
    const-string v9, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 833
    .line 834
    const-string v10, "startDownload"

    .line 835
    .line 836
    const-string v7, "error downloading %s"

    .line 837
    .line 838
    const/16 v11, 0x29a

    .line 839
    .line 840
    invoke-static/range {v6 .. v13}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 841
    .line 842
    .line 843
    monitor-enter v3

    .line 844
    :try_start_0
    move-object p1, v0

    .line 845
    check-cast p1, Lqbn;

    .line 846
    .line 847
    iget p1, p1, Lqbn;->e:I

    .line 848
    .line 849
    add-int/2addr p1, v5

    .line 850
    move-object v1, v0

    .line 851
    check-cast v1, Lqbn;

    .line 852
    .line 853
    iput p1, v1, Lqbn;->e:I

    .line 854
    .line 855
    int-to-long v4, p1

    .line 856
    sget-object p1, Lqbo;->c:Lomh;

    .line 857
    .line 858
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 859
    .line 860
    .line 861
    move-result-object v1

    .line 862
    check-cast v1, Ljava/lang/Long;

    .line 863
    .line 864
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 865
    .line 866
    .line 867
    move-result-wide v6

    .line 868
    cmp-long v1, v4, v6

    .line 869
    .line 870
    if-ltz v1, :cond_11

    .line 871
    .line 872
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 873
    .line 874
    .line 875
    move-result-object p0

    .line 876
    check-cast p0, Lxhd;

    .line 877
    .line 878
    const-string p1, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 879
    .line 880
    const-string v1, "startDownload"

    .line 881
    .line 882
    const/16 v2, 0x29e

    .line 883
    .line 884
    invoke-interface {p0, p1, v1, v2, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 885
    .line 886
    .line 887
    move-result-object p0

    .line 888
    check-cast p0, Lxhd;

    .line 889
    .line 890
    const-string p1, "filegroup %s failed %d times, removed from task list"

    .line 891
    .line 892
    move-object v1, v0

    .line 893
    check-cast v1, Lqbn;

    .line 894
    .line 895
    iget v1, v1, Lqbn;->e:I

    .line 896
    .line 897
    invoke-interface {p0, p1, v8, v1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 898
    .line 899
    .line 900
    check-cast v0, Lqbn;

    .line 901
    .line 902
    iget-object p0, v0, Lqbn;->g:Lbdi;

    .line 903
    .line 904
    invoke-virtual {p0, v13}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 905
    .line 906
    .line 907
    move-object p0, v3

    .line 908
    check-cast p0, Lqbo;

    .line 909
    .line 910
    iget-object p0, p0, Lqbo;->h:Ljava/util/HashMap;

    .line 911
    .line 912
    invoke-virtual {p0, v8}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 913
    .line 914
    .line 915
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 916
    invoke-virtual {v13}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 917
    .line 918
    .line 919
    new-instance p0, Lyco;

    .line 920
    .line 921
    invoke-direct {p0, v13}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 922
    .line 923
    .line 924
    return-object p0

    .line 925
    :cond_11
    :try_start_1
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 926
    .line 927
    .line 928
    move-result-object p0

    .line 929
    check-cast p0, Lxhd;

    .line 930
    .line 931
    const-string v1, "com/google/android/libraries/inputmethod/mdd/DownloadManager"

    .line 932
    .line 933
    const-string v4, "startDownload"

    .line 934
    .line 935
    const/16 v5, 0x2a5

    .line 936
    .line 937
    invoke-interface {p0, v1, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 938
    .line 939
    .line 940
    move-result-object p0

    .line 941
    check-cast p0, Lxhd;

    .line 942
    .line 943
    const-string v1, "Retry download filegroup %s %d/%d"

    .line 944
    .line 945
    move-object v4, v0

    .line 946
    check-cast v4, Lqbn;

    .line 947
    .line 948
    iget v4, v4, Lqbn;->e:I

    .line 949
    .line 950
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 951
    .line 952
    .line 953
    move-result-object v4

    .line 954
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 955
    .line 956
    .line 957
    move-result-object p1

    .line 958
    invoke-interface {p0, v1, v8, v4, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 959
    .line 960
    .line 961
    move-object p0, v0

    .line 962
    check-cast p0, Lqbn;

    .line 963
    .line 964
    iput-object v2, p0, Lqbn;->f:Lycb;

    .line 965
    .line 966
    move-object p0, v3

    .line 967
    check-cast p0, Lqbo;

    .line 968
    .line 969
    check-cast v0, Lqbn;

    .line 970
    .line 971
    invoke-virtual {p0, v0}, Lqbo;->j(Lqbn;)Lycb;

    .line 972
    .line 973
    .line 974
    move-result-object p0

    .line 975
    monitor-exit v3

    .line 976
    return-object p0

    .line 977
    :goto_5
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 978
    throw p0

    .line 979
    :catchall_0
    move-exception v0

    .line 980
    move-object p0, v0

    .line 981
    goto :goto_5

    .line 982
    :pswitch_c
    check-cast p1, Ljava/util/List;

    .line 983
    .line 984
    new-instance v0, Loej;

    .line 985
    .line 986
    const/4 v2, 0x5

    .line 987
    invoke-direct {v0, v2}, Loej;-><init>(I)V

    .line 988
    .line 989
    .line 990
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 991
    .line 992
    .line 993
    iget-object v2, p0, Lfyd;->a:Ljava/lang/Object;

    .line 994
    .line 995
    new-instance v3, Lxat;

    .line 996
    .line 997
    invoke-direct {v3, p1, v0}, Lxat;-><init>(Ljava/lang/Iterable;Lwrm;)V

    .line 998
    .line 999
    .line 1000
    invoke-static {v3}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 1001
    .line 1002
    .line 1003
    move-result-object p1

    .line 1004
    check-cast v2, Lpiq;

    .line 1005
    .line 1006
    iget-boolean v0, v2, Lpiq;->y:Z

    .line 1007
    .line 1008
    if-eqz v0, :cond_15

    .line 1009
    .line 1010
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1011
    .line 1012
    new-instance v0, Losu;

    .line 1013
    .line 1014
    invoke-direct {v0, v1}, Losu;-><init>(I)V

    .line 1015
    .line 1016
    .line 1017
    new-instance v1, Lwwi;

    .line 1018
    .line 1019
    invoke-direct {v1, p0, v0}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 1020
    .line 1021
    .line 1022
    invoke-static {v1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 1023
    .line 1024
    .line 1025
    move-result-object v0

    .line 1026
    new-instance v1, Losu;

    .line 1027
    .line 1028
    const/16 v3, 0xe

    .line 1029
    .line 1030
    invoke-direct {v1, v3}, Losu;-><init>(I)V

    .line 1031
    .line 1032
    .line 1033
    new-instance v3, Lwwi;

    .line 1034
    .line 1035
    invoke-direct {v3, p1, v1}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 1036
    .line 1037
    .line 1038
    invoke-static {v3}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v1

    .line 1042
    invoke-virtual {v0, v1}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 1043
    .line 1044
    .line 1045
    move-result v0

    .line 1046
    if-nez v0, :cond_15

    .line 1047
    .line 1048
    iget-object v0, v2, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 1049
    .line 1050
    if-eqz v0, :cond_15

    .line 1051
    .line 1052
    new-instance p1, Ljava/util/ArrayList;

    .line 1053
    .line 1054
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 1055
    .line 1056
    .line 1057
    new-instance v0, Ljava/util/HashSet;

    .line 1058
    .line 1059
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 1060
    .line 1061
    .line 1062
    check-cast p0, Lxaf;

    .line 1063
    .line 1064
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 1065
    .line 1066
    .line 1067
    move-result-object p0

    .line 1068
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 1069
    .line 1070
    .line 1071
    move-result v3

    .line 1072
    if-eqz v3, :cond_14

    .line 1073
    .line 1074
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v3

    .line 1078
    check-cast v3, Lpix;

    .line 1079
    .line 1080
    iget-object v4, v3, Lpix;->a:Lskw;

    .line 1081
    .line 1082
    invoke-virtual {v1, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 1083
    .line 1084
    .line 1085
    move-result v5

    .line 1086
    if-eqz v5, :cond_12

    .line 1087
    .line 1088
    iget-object v3, v3, Lpix;->b:Ljava/lang/String;

    .line 1089
    .line 1090
    invoke-virtual {v2, v4, v3}, Lpiq;->h(Lskw;Ljava/lang/String;)Lycb;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v3

    .line 1094
    invoke-virtual {p1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1095
    .line 1096
    .line 1097
    goto :goto_7

    .line 1098
    :cond_12
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1099
    .line 1100
    .line 1101
    move-result v3

    .line 1102
    if-eqz v3, :cond_13

    .line 1103
    .line 1104
    sget-object v3, Lpiq;->a:Lxhg;

    .line 1105
    .line 1106
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1107
    .line 1108
    .line 1109
    move-result-object v3

    .line 1110
    check-cast v3, Lxhd;

    .line 1111
    .line 1112
    const-string v5, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 1113
    .line 1114
    const-string v6, "reloadDefaultEntryForUnReloadedLanguages"

    .line 1115
    .line 1116
    const/16 v7, 0x367

    .line 1117
    .line 1118
    const-string v8, "InputMethodEntryManager.java"

    .line 1119
    .line 1120
    invoke-interface {v3, v5, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1121
    .line 1122
    .line 1123
    move-result-object v3

    .line 1124
    check-cast v3, Lxhd;

    .line 1125
    .line 1126
    const-string v5, "reload default layout for %s"

    .line 1127
    .line 1128
    invoke-interface {v3, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1129
    .line 1130
    .line 1131
    iget-object v3, v2, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 1132
    .line 1133
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 1134
    .line 1135
    .line 1136
    move-result-object v3

    .line 1137
    invoke-virtual {v2, v4, v3}, Lpiq;->h(Lskw;Ljava/lang/String;)Lycb;

    .line 1138
    .line 1139
    .line 1140
    move-result-object v3

    .line 1141
    invoke-virtual {p1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 1142
    .line 1143
    .line 1144
    :cond_13
    :goto_7
    goto :goto_6

    .line 1145
    :cond_14
    invoke-static {p1}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    .line 1146
    .line 1147
    .line 1148
    move-result-object p0

    .line 1149
    new-instance p1, Losu;

    .line 1150
    .line 1151
    const/16 v0, 0x11

    .line 1152
    .line 1153
    invoke-direct {p1, v0}, Losu;-><init>(I)V

    .line 1154
    .line 1155
    .line 1156
    sget-object v0, Lyav;->a:Lyav;

    .line 1157
    .line 1158
    invoke-static {p0, p1, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 1159
    .line 1160
    .line 1161
    move-result-object p0

    .line 1162
    return-object p0

    .line 1163
    :cond_15
    if-nez p1, :cond_16

    .line 1164
    .line 1165
    sget-object p0, Lybx;->a:Lycb;

    .line 1166
    .line 1167
    return-object p0

    .line 1168
    :cond_16
    new-instance p0, Lybx;

    .line 1169
    .line 1170
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1171
    .line 1172
    .line 1173
    return-object p0

    .line 1174
    :pswitch_d
    check-cast p1, Llgg;

    .line 1175
    .line 1176
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1177
    .line 1178
    if-eqz p1, :cond_17

    .line 1179
    .line 1180
    move-object p0, v0

    .line 1181
    return-object p0

    .line 1182
    :cond_17
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1183
    .line 1184
    check-cast p0, Llfx;

    .line 1185
    .line 1186
    iget-object p0, p0, Llfx;->j:Lycb;

    .line 1187
    .line 1188
    if-nez p0, :cond_1a

    .line 1189
    .line 1190
    sget-object p0, Lybx;->a:Lycb;

    .line 1191
    .line 1192
    return-object p0

    .line 1193
    :pswitch_e
    check-cast p1, Ljava/lang/Integer;

    .line 1194
    .line 1195
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 1196
    .line 1197
    .line 1198
    move-result v0

    .line 1199
    if-ltz v0, :cond_18

    .line 1200
    .line 1201
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1202
    .line 1203
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1204
    .line 1205
    sget-object v1, Lgey;->j:Lxin;

    .line 1206
    .line 1207
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v1

    .line 1211
    check-cast v1, Lxij;

    .line 1212
    .line 1213
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager"

    .line 1214
    .line 1215
    const-string v3, "syncOverridesLanguageModels"

    .line 1216
    .line 1217
    const/16 v4, 0x236

    .line 1218
    .line 1219
    const-string v5, "SuperDelightManager.java"

    .line 1220
    .line 1221
    invoke-interface {v1, v2, v3, v4, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1222
    .line 1223
    .line 1224
    move-result-object v1

    .line 1225
    check-cast v1, Lxij;

    .line 1226
    .line 1227
    const-string v2, "SuperDelightManager#syncOverridesLanguageModels(%s): Syncing for version %d"

    .line 1228
    .line 1229
    const-string v3, "delight_overrides"

    .line 1230
    .line 1231
    invoke-interface {v1, v2, v3, p1}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1232
    .line 1233
    .line 1234
    new-instance p1, Lgez;

    .line 1235
    .line 1236
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 1237
    .line 1238
    .line 1239
    check-cast p0, Lgey;

    .line 1240
    .line 1241
    iget-object p0, p0, Lgey;->l:Lfza;

    .line 1242
    .line 1243
    check-cast v0, Lukc;

    .line 1244
    .line 1245
    const-string v1, "delight_overrides"

    .line 1246
    .line 1247
    invoke-interface {p0, v1, p1, v0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 1248
    .line 1249
    .line 1250
    move-result-object p0

    .line 1251
    return-object p0

    .line 1252
    :cond_18
    new-instance p0, Lgel;

    .line 1253
    .line 1254
    const-string p1, "delight_overrides"

    .line 1255
    .line 1256
    invoke-direct {p0, p1}, Lgel;-><init>(Ljava/lang/String;)V

    .line 1257
    .line 1258
    .line 1259
    throw p0

    .line 1260
    :pswitch_f
    check-cast p1, Luiu;

    .line 1261
    .line 1262
    iget-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1263
    .line 1264
    check-cast p1, Lgey;

    .line 1265
    .line 1266
    iget-object p1, p1, Lgey;->l:Lfza;

    .line 1267
    .line 1268
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1269
    .line 1270
    check-cast p0, Ljava/lang/String;

    .line 1271
    .line 1272
    invoke-interface {p1, p0}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 1273
    .line 1274
    .line 1275
    move-result-object p0

    .line 1276
    return-object p0

    .line 1277
    :pswitch_10
    check-cast p1, Ljava/lang/Integer;

    .line 1278
    .line 1279
    sget-object v0, Lgey;->j:Lxin;

    .line 1280
    .line 1281
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1282
    .line 1283
    .line 1284
    move-result-object v0

    .line 1285
    check-cast v0, Lxij;

    .line 1286
    .line 1287
    const-string v1, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightManager"

    .line 1288
    .line 1289
    const-string v2, "syncBundledLanguageModels"

    .line 1290
    .line 1291
    const/16 v3, 0x295

    .line 1292
    .line 1293
    const-string v4, "SuperDelightManager.java"

    .line 1294
    .line 1295
    invoke-interface {v0, v1, v2, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1296
    .line 1297
    .line 1298
    move-result-object v0

    .line 1299
    check-cast v0, Lxij;

    .line 1300
    .line 1301
    const-string v1, "SuperDelightManager#syncBundledLanguageModels(): Syncing for version %d"

    .line 1302
    .line 1303
    invoke-interface {v0, v1, p1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1304
    .line 1305
    .line 1306
    iget-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1307
    .line 1308
    new-instance v0, Lges;

    .line 1309
    .line 1310
    check-cast p1, Lgey;

    .line 1311
    .line 1312
    iget-object v1, p1, Lgey;->k:Landroid/content/Context;

    .line 1313
    .line 1314
    invoke-direct {v0, v1}, Lges;-><init>(Landroid/content/Context;)V

    .line 1315
    .line 1316
    .line 1317
    iget-object p1, p1, Lgey;->l:Lfza;

    .line 1318
    .line 1319
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1320
    .line 1321
    check-cast p0, Lukc;

    .line 1322
    .line 1323
    const-string v1, "bundled_delight"

    .line 1324
    .line 1325
    invoke-interface {p1, v1, v0, p0}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 1326
    .line 1327
    .line 1328
    move-result-object p0

    .line 1329
    goto :goto_8

    .line 1330
    :pswitch_11
    check-cast p1, Ljava/lang/Void;

    .line 1331
    .line 1332
    iget-object p1, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1333
    .line 1334
    check-cast p1, Lfzq;

    .line 1335
    .line 1336
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1337
    .line 1338
    new-instance v0, Lfyv;

    .line 1339
    .line 1340
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 1341
    .line 1342
    .line 1343
    move-result-object p1

    .line 1344
    check-cast p1, Luin;

    .line 1345
    .line 1346
    iget-object p0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1347
    .line 1348
    check-cast p0, Ljava/lang/String;

    .line 1349
    .line 1350
    invoke-virtual {p1, p0}, Luin;->b(Ljava/lang/String;)Lulq;

    .line 1351
    .line 1352
    .line 1353
    move-result-object p0

    .line 1354
    invoke-direct {v0, p0}, Lfyv;-><init>(Lulq;)V

    .line 1355
    .line 1356
    .line 1357
    new-instance p0, Lybx;

    .line 1358
    .line 1359
    invoke-direct {p0, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1360
    .line 1361
    .line 1362
    goto :goto_8

    .line 1363
    :pswitch_12
    check-cast p1, Ljava/util/Set;

    .line 1364
    .line 1365
    iget-object v0, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1366
    .line 1367
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1368
    .line 1369
    check-cast p0, Lfye;

    .line 1370
    .line 1371
    check-cast v0, Lfyg;

    .line 1372
    .line 1373
    invoke-virtual {p0, v0, p1}, Lfye;->b(Lfyg;Ljava/util/Set;)Lycb;

    .line 1374
    .line 1375
    .line 1376
    move-result-object p0

    .line 1377
    goto :goto_8

    .line 1378
    :pswitch_13
    check-cast p1, Ljava/lang/Throwable;

    .line 1379
    .line 1380
    sget-object p1, Lfye;->a:Lxhg;

    .line 1381
    .line 1382
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 1383
    .line 1384
    .line 1385
    move-result-object p1

    .line 1386
    check-cast p1, Lxhd;

    .line 1387
    .line 1388
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/transformerexpression/TransformerExpressionEngineLoader"

    .line 1389
    .line 1390
    const-string v1, "loadCrankEngine"

    .line 1391
    .line 1392
    const/16 v2, 0xab

    .line 1393
    .line 1394
    const-string v3, "TransformerExpressionEngineLoader.java"

    .line 1395
    .line 1396
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1397
    .line 1398
    .line 1399
    move-result-object p1

    .line 1400
    check-cast p1, Lxhd;

    .line 1401
    .line 1402
    const-string v0, "cannot get the emoji data"

    .line 1403
    .line 1404
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 1405
    .line 1406
    .line 1407
    iget-object p1, p0, Lfyd;->b:Ljava/lang/Object;

    .line 1408
    .line 1409
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1410
    .line 1411
    sget-object v0, Lxej;->a:Lxej;

    .line 1412
    .line 1413
    check-cast p0, Lfye;

    .line 1414
    .line 1415
    check-cast p1, Lfyg;

    .line 1416
    .line 1417
    invoke-virtual {p0, p1, v0}, Lfye;->b(Lfyg;Ljava/util/Set;)Lycb;

    .line 1418
    .line 1419
    .line 1420
    move-result-object p0

    .line 1421
    goto :goto_8

    .line 1422
    :cond_19
    iget-object p0, p0, Lfyd;->a:Ljava/lang/Object;

    .line 1423
    .line 1424
    new-array p1, v5, [Ljava/lang/Object;

    .line 1425
    .line 1426
    aput-object p0, p1, v4

    .line 1427
    .line 1428
    invoke-static {p1, v5}, Lxku;->y([Ljava/lang/Object;I)V

    .line 1429
    .line 1430
    .line 1431
    new-instance p0, Lxed;

    .line 1432
    .line 1433
    invoke-direct {p0, p1, v5}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 1434
    .line 1435
    .line 1436
    sget-object p0, Lybx;->a:Lycb;

    .line 1437
    .line 1438
    :cond_1a
    :goto_8
    return-object p0

    .line 1439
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
