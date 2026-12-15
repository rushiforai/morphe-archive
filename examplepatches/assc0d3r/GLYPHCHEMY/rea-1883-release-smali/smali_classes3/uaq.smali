.class public final synthetic Luaq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Luaq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luaq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    iget v0, p0, Luaq;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    const/16 v2, 0xe

    .line 6
    .line 7
    const-string v3, "gms_icing_mdd_manager_metadata"

    .line 8
    .line 9
    const/16 v4, 0xc

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x7

    .line 13
    const/4 v7, 0x0

    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    check-cast p1, Ljava/lang/Void;

    .line 18
    .line 19
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lubk;

    .line 22
    .line 23
    iget-object p0, p0, Lubk;->c:Luau;

    .line 24
    .line 25
    invoke-interface {p0}, Luau;->c()Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0

    .line 30
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 31
    .line 32
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Luce;

    .line 35
    .line 36
    iget-object p0, p0, Luce;->b:Ltxq;

    .line 37
    .line 38
    invoke-static {p0}, Lubk;->f(Ltxq;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0

    .line 43
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 44
    .line 45
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lubk;

    .line 48
    .line 49
    iget-object p1, p0, Lubk;->i:Ltxg;

    .line 50
    .line 51
    invoke-interface {p1}, Ltxg;->u()V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lubk;->j:Lucz;

    .line 55
    .line 56
    invoke-interface {p0}, Lucz;->b()Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    new-instance p1, Ltyp;

    .line 65
    .line 66
    invoke-direct {p1, v1}, Ltyp;-><init>(I)V

    .line 67
    .line 68
    .line 69
    sget-object v0, Lyav;->a:Lyav;

    .line 70
    .line 71
    const-class v1, Ljava/io/IOException;

    .line 72
    .line 73
    invoke-virtual {p0, v1, p1, v0}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    new-instance p1, Ltyp;

    .line 78
    .line 79
    invoke-direct {p1, v2}, Ltyp;-><init>(I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p0, p1, v0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0

    .line 87
    :pswitch_2
    check-cast p1, Ljava/lang/Void;

    .line 88
    .line 89
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 90
    .line 91
    move-object p1, p0

    .line 92
    check-cast p1, Lubk;

    .line 93
    .line 94
    iget-object v0, p1, Lubk;->i:Ltxg;

    .line 95
    .line 96
    sget-object v1, Lybx;->a:Lycb;

    .line 97
    .line 98
    invoke-interface {v0}, Ltxg;->q()V

    .line 99
    .line 100
    .line 101
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    new-instance v1, Lsnv;

    .line 106
    .line 107
    const/16 v2, 0x13

    .line 108
    .line 109
    invoke-direct {v1, p0, v2}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    iget-object p0, p1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 113
    .line 114
    invoke-virtual {v0, v1, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    new-instance v0, Ltir;

    .line 119
    .line 120
    invoke-direct {v0, v6}, Ltir;-><init>(I)V

    .line 121
    .line 122
    .line 123
    const-class v1, Ljava/lang/Exception;

    .line 124
    .line 125
    invoke-virtual {p1, v1, v0, p0}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0

    .line 130
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 131
    .line 132
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Lubk;

    .line 135
    .line 136
    iget-object p0, p0, Lubk;->c:Luau;

    .line 137
    .line 138
    invoke-interface {p0}, Luau;->f()Lycb;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    return-object p0

    .line 143
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 144
    .line 145
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 146
    .line 147
    move-object p1, p0

    .line 148
    check-cast p1, Lubk;

    .line 149
    .line 150
    iget-object v0, p1, Lubk;->e:Lubx;

    .line 151
    .line 152
    invoke-interface {v0}, Lubx;->d()Lycb;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    new-instance v1, Lsnv;

    .line 157
    .line 158
    const/16 v2, 0x11

    .line 159
    .line 160
    invoke-direct {v1, p0, v2}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 161
    .line 162
    .line 163
    sget p0, Lwnx;->a:I

    .line 164
    .line 165
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    new-instance v2, Lyaj;

    .line 170
    .line 171
    invoke-direct {v2, p0, v1, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 172
    .line 173
    .line 174
    iget-object p0, p1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 175
    .line 176
    sget p1, Lyab;->c:I

    .line 177
    .line 178
    new-instance p1, Lxzz;

    .line 179
    .line 180
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 181
    .line 182
    .line 183
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 188
    .line 189
    .line 190
    goto/16 :goto_0

    .line 191
    .line 192
    :pswitch_5
    check-cast p1, Ljava/lang/Void;

    .line 193
    .line 194
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 195
    .line 196
    move-object p1, p0

    .line 197
    check-cast p1, Lubk;

    .line 198
    .line 199
    iget-object v0, p1, Lubk;->d:Lubv;

    .line 200
    .line 201
    iget-object v1, v0, Lubv;->h:Ljava/lang/Object;

    .line 202
    .line 203
    const-string v2, "gms_icing_mdd_shared_file_manager_metadata"

    .line 204
    .line 205
    check-cast v1, Lwrk;

    .line 206
    .line 207
    invoke-static {v2, v1}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    iget-object v0, v0, Lubv;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast v0, Landroid/content/Context;

    .line 214
    .line 215
    invoke-virtual {v0, v1, v7}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    const-string v2, "migrated_to_new_file_key"

    .line 220
    .line 221
    invoke-interface {v1, v2}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 222
    .line 223
    .line 224
    move-result v3

    .line 225
    if-eqz v3, :cond_1

    .line 226
    .line 227
    invoke-interface {v1, v2, v7}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    .line 228
    .line 229
    .line 230
    move-result v3

    .line 231
    if-eqz v3, :cond_0

    .line 232
    .line 233
    invoke-static {v0}, Lvki;->ar(Landroid/content/Context;)V

    .line 234
    .line 235
    .line 236
    :cond_0
    invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    invoke-interface {v0, v2}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 245
    .line 246
    .line 247
    :cond_1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 248
    .line 249
    new-instance v1, Lybx;

    .line 250
    .line 251
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    new-instance v0, Luaq;

    .line 255
    .line 256
    invoke-direct {v0, p0, v4}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 257
    .line 258
    .line 259
    iget-object p0, p1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 260
    .line 261
    sget p1, Lwnx;->a:I

    .line 262
    .line 263
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 264
    .line 265
    .line 266
    move-result-object p1

    .line 267
    new-instance v2, Lyaj;

    .line 268
    .line 269
    invoke-direct {v2, p1, v0, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 270
    .line 271
    .line 272
    sget p1, Lyab;->c:I

    .line 273
    .line 274
    new-instance p1, Lxzz;

    .line 275
    .line 276
    invoke-direct {p1, v1, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 277
    .line 278
    .line 279
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    invoke-interface {v1, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 284
    .line 285
    .line 286
    goto/16 :goto_0

    .line 287
    .line 288
    :pswitch_6
    check-cast p1, Ljava/lang/Void;

    .line 289
    .line 290
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast p0, Lubk;

    .line 293
    .line 294
    iget-object p1, p0, Lubk;->f:Lwrk;

    .line 295
    .line 296
    invoke-static {v3, p1}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object p1

    .line 300
    iget-object v0, p0, Lubk;->b:Landroid/content/Context;

    .line 301
    .line 302
    invoke-virtual {v0, p1, v7}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    const-string v0, "mdd_migrated_to_offroad"

    .line 307
    .line 308
    invoke-interface {p1, v0, v7}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    .line 309
    .line 310
    .line 311
    move-result v0

    .line 312
    if-nez v0, :cond_2

    .line 313
    .line 314
    sget v0, Lucy;->a:I

    .line 315
    .line 316
    invoke-virtual {p0}, Lubk;->b()Lycb;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    new-instance v1, Luam;

    .line 321
    .line 322
    const/4 v2, 0x6

    .line 323
    invoke-direct {v1, p1, v2}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 324
    .line 325
    .line 326
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 327
    .line 328
    sget p1, Lwnx;->a:I

    .line 329
    .line 330
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 331
    .line 332
    .line 333
    move-result-object p1

    .line 334
    new-instance v2, Lwnv;

    .line 335
    .line 336
    invoke-direct {v2, p1, v1}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 337
    .line 338
    .line 339
    new-instance p1, Lyaa;

    .line 340
    .line 341
    invoke-direct {p1, v0, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 342
    .line 343
    .line 344
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 349
    .line 350
    .line 351
    goto :goto_0

    .line 352
    :cond_2
    sget-object p0, Lybx;->a:Lycb;

    .line 353
    .line 354
    return-object p0

    .line 355
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 356
    .line 357
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 358
    .line 359
    .line 360
    move-result p1

    .line 361
    if-nez p1, :cond_3

    .line 362
    .line 363
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 364
    .line 365
    const-string p1, "%s Clearing MDD since FileManager failed or needs migration."

    .line 366
    .line 367
    const-string v0, "MDDManager"

    .line 368
    .line 369
    invoke-static {p1, v0}, Lucy;->g(Ljava/lang/String;Ljava/lang/Object;)V

    .line 370
    .line 371
    .line 372
    check-cast p0, Lubk;

    .line 373
    .line 374
    invoke-virtual {p0}, Lubk;->b()Lycb;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    return-object p0

    .line 379
    :cond_3
    sget-object p0, Lybx;->a:Lycb;

    .line 380
    .line 381
    return-object p0

    .line 382
    :pswitch_8
    check-cast p1, Luat;

    .line 383
    .line 384
    sget-object v0, Luat;->b:Luat;

    .line 385
    .line 386
    if-ne p1, v0, :cond_4

    .line 387
    .line 388
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 389
    .line 390
    invoke-interface {p0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 391
    .line 392
    .line 393
    move-result p1

    .line 394
    const-string v0, "Future was expected to be done: %s"

    .line 395
    .line 396
    invoke-static {p1, v0, p0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 397
    .line 398
    .line 399
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    check-cast p0, Ltxq;

    .line 404
    .line 405
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 406
    .line 407
    .line 408
    :cond_4
    sget-object p0, Lybx;->a:Lycb;

    .line 409
    .line 410
    return-object p0

    .line 411
    :pswitch_9
    check-cast p1, Ljava/lang/Void;

    .line 412
    .line 413
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 414
    .line 415
    move-object p1, p0

    .line 416
    check-cast p1, Lubk;

    .line 417
    .line 418
    iget-object v0, p1, Lubk;->e:Lubx;

    .line 419
    .line 420
    invoke-interface {v0}, Lubx;->a()Lycb;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    new-instance v1, Lsnv;

    .line 425
    .line 426
    invoke-direct {v1, p0, v2}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 427
    .line 428
    .line 429
    sget p0, Lwnx;->a:I

    .line 430
    .line 431
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    new-instance v2, Lyaj;

    .line 436
    .line 437
    invoke-direct {v2, p0, v1, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 438
    .line 439
    .line 440
    iget-object p0, p1, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 441
    .line 442
    sget p1, Lyab;->c:I

    .line 443
    .line 444
    new-instance p1, Lxzz;

    .line 445
    .line 446
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 447
    .line 448
    .line 449
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 450
    .line 451
    .line 452
    move-result-object p0

    .line 453
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 454
    .line 455
    .line 456
    :goto_0
    move-object p0, p1

    .line 457
    return-object p0

    .line 458
    :pswitch_a
    check-cast p1, Ljava/lang/Void;

    .line 459
    .line 460
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 461
    .line 462
    check-cast p0, Lubk;

    .line 463
    .line 464
    iget-object p1, p0, Lubk;->b:Landroid/content/Context;

    .line 465
    .line 466
    invoke-static {p1}, Lvki;->ao(Landroid/content/Context;)V

    .line 467
    .line 468
    .line 469
    iget-object p0, p0, Lubk;->f:Lwrk;

    .line 470
    .line 471
    invoke-static {p1, v3, p0}, Lvki;->K(Landroid/content/Context;Ljava/lang/String;Lwrk;)Landroid/content/SharedPreferences;

    .line 472
    .line 473
    .line 474
    move-result-object p0

    .line 475
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 476
    .line 477
    .line 478
    move-result-object p0

    .line 479
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->clear()Landroid/content/SharedPreferences$Editor;

    .line 480
    .line 481
    .line 482
    move-result-object p0

    .line 483
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 484
    .line 485
    .line 486
    sput-boolean v7, Lubk;->a:Z

    .line 487
    .line 488
    sget-object p0, Lybx;->a:Lycb;

    .line 489
    .line 490
    return-object p0

    .line 491
    :pswitch_b
    check-cast p1, Ljava/lang/Void;

    .line 492
    .line 493
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 494
    .line 495
    check-cast p0, Lubk;

    .line 496
    .line 497
    invoke-virtual {p0}, Lubk;->a()Lycb;

    .line 498
    .line 499
    .line 500
    move-result-object p0

    .line 501
    return-object p0

    .line 502
    :pswitch_c
    check-cast p1, Ljava/lang/Void;

    .line 503
    .line 504
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 505
    .line 506
    check-cast p0, Lubk;

    .line 507
    .line 508
    iget-object p0, p0, Lubk;->k:Lucv;

    .line 509
    .line 510
    invoke-virtual {p0}, Lucv;->f()Lycb;

    .line 511
    .line 512
    .line 513
    move-result-object p0

    .line 514
    return-object p0

    .line 515
    :pswitch_d
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 516
    .line 517
    move-object v0, p0

    .line 518
    check-cast v0, Lubb;

    .line 519
    .line 520
    iget-object v1, v0, Lubb;->b:Lubo;

    .line 521
    .line 522
    check-cast p1, Ludg;

    .line 523
    .line 524
    invoke-virtual {v1}, Lubo;->a()Lycb;

    .line 525
    .line 526
    .line 527
    move-result-object v1

    .line 528
    invoke-virtual {v0, v1}, Lubb;->b(Lycb;)Lycb;

    .line 529
    .line 530
    .line 531
    move-result-object v1

    .line 532
    new-instance v2, Luba;

    .line 533
    .line 534
    const/4 v3, 0x3

    .line 535
    invoke-direct {v2, p0, p1, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 536
    .line 537
    .line 538
    iget-object p0, v0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 539
    .line 540
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 541
    .line 542
    .line 543
    move-result-object p0

    .line 544
    return-object p0

    .line 545
    :pswitch_e
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 546
    .line 547
    move-object v0, p0

    .line 548
    check-cast v0, Lubb;

    .line 549
    .line 550
    iget-object v1, v0, Lubb;->a:Lucb;

    .line 551
    .line 552
    check-cast p1, Ljava/lang/Boolean;

    .line 553
    .line 554
    invoke-virtual {v1}, Lucb;->c()Lycb;

    .line 555
    .line 556
    .line 557
    move-result-object v1

    .line 558
    new-instance v2, Luba;

    .line 559
    .line 560
    invoke-direct {v2, p0, p1, v7}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 561
    .line 562
    .line 563
    iget-object p0, v0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 564
    .line 565
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 566
    .line 567
    .line 568
    move-result-object p0

    .line 569
    return-object p0

    .line 570
    :pswitch_f
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 571
    .line 572
    move-object v0, p0

    .line 573
    check-cast v0, Luay;

    .line 574
    .line 575
    iget-object v1, v0, Luay;->a:Lubm;

    .line 576
    .line 577
    check-cast p1, Ludg;

    .line 578
    .line 579
    invoke-virtual {v1}, Lubm;->e()Lycb;

    .line 580
    .line 581
    .line 582
    move-result-object v1

    .line 583
    invoke-virtual {v0, v1}, Luay;->n(Lycb;)Lycb;

    .line 584
    .line 585
    .line 586
    move-result-object v1

    .line 587
    new-instance v2, Luav;

    .line 588
    .line 589
    invoke-direct {v2, p0, p1, v6}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 590
    .line 591
    .line 592
    iget-object p0, v0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 593
    .line 594
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 595
    .line 596
    .line 597
    move-result-object p0

    .line 598
    return-object p0

    .line 599
    :pswitch_10
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 600
    .line 601
    move-object v0, p0

    .line 602
    check-cast v0, Luay;

    .line 603
    .line 604
    iget-object v1, v0, Luay;->a:Lubm;

    .line 605
    .line 606
    check-cast p1, Ludg;

    .line 607
    .line 608
    invoke-virtual {v1}, Lubm;->k()Lycb;

    .line 609
    .line 610
    .line 611
    move-result-object v1

    .line 612
    invoke-virtual {v0, v1}, Luay;->n(Lycb;)Lycb;

    .line 613
    .line 614
    .line 615
    move-result-object v1

    .line 616
    new-instance v2, Luav;

    .line 617
    .line 618
    const/4 v3, 0x4

    .line 619
    invoke-direct {v2, p0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 620
    .line 621
    .line 622
    iget-object p0, v0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 623
    .line 624
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 625
    .line 626
    .line 627
    move-result-object p0

    .line 628
    goto :goto_2

    .line 629
    :pswitch_11
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 630
    .line 631
    move-object v0, p0

    .line 632
    check-cast v0, Luay;

    .line 633
    .line 634
    iget-object v1, v0, Luay;->a:Lubm;

    .line 635
    .line 636
    check-cast p1, Ludg;

    .line 637
    .line 638
    invoke-virtual {v1}, Lubm;->b()Lycb;

    .line 639
    .line 640
    .line 641
    move-result-object v1

    .line 642
    invoke-virtual {v0, v1}, Luay;->n(Lycb;)Lycb;

    .line 643
    .line 644
    .line 645
    move-result-object v1

    .line 646
    new-instance v2, Luav;

    .line 647
    .line 648
    invoke-direct {v2, p0, p1, v4}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 649
    .line 650
    .line 651
    iget-object p0, v0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 652
    .line 653
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 654
    .line 655
    .line 656
    move-result-object p0

    .line 657
    goto :goto_2

    .line 658
    :pswitch_12
    check-cast p1, Lwze;

    .line 659
    .line 660
    invoke-virtual {p1}, Lwze;->d()Lwyn;

    .line 661
    .line 662
    .line 663
    move-result-object p1

    .line 664
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 665
    .line 666
    .line 667
    move-result-object p1

    .line 668
    iget-object p0, p0, Luaq;->a:Ljava/lang/Object;

    .line 669
    .line 670
    check-cast p0, Lubv;

    .line 671
    .line 672
    iget-object p0, p0, Lubv;->f:Ljava/lang/Object;

    .line 673
    .line 674
    check-cast p0, Lubv;

    .line 675
    .line 676
    iget-object p0, p0, Lubv;->b:Ljava/lang/Object;

    .line 677
    .line 678
    invoke-interface {p0, p1}, Lubx;->f(Lxaf;)Lycb;

    .line 679
    .line 680
    .line 681
    move-result-object p0

    .line 682
    goto :goto_2

    .line 683
    :pswitch_13
    check-cast p1, Ljava/util/List;

    .line 684
    .line 685
    new-instance v0, Ljava/util/ArrayList;

    .line 686
    .line 687
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 688
    .line 689
    .line 690
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 691
    .line 692
    .line 693
    move-result-object p1

    .line 694
    :goto_1
    iget-object v2, p0, Luaq;->a:Ljava/lang/Object;

    .line 695
    .line 696
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 697
    .line 698
    .line 699
    move-result v3

    .line 700
    if-eqz v3, :cond_6

    .line 701
    .line 702
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    move-result-object v3

    .line 706
    check-cast v3, Ltxx;

    .line 707
    .line 708
    iget-boolean v4, v3, Ltxx;->f:Z

    .line 709
    .line 710
    if-nez v4, :cond_5

    .line 711
    .line 712
    move-object v4, v2

    .line 713
    check-cast v4, Lubv;

    .line 714
    .line 715
    iget-object v5, v4, Lubv;->j:Ljava/lang/Object;

    .line 716
    .line 717
    invoke-interface {v5, v3}, Luau;->g(Ltxx;)Lycb;

    .line 718
    .line 719
    .line 720
    move-result-object v3

    .line 721
    new-instance v5, Lsnv;

    .line 722
    .line 723
    invoke-direct {v5, v2, v1}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 724
    .line 725
    .line 726
    invoke-virtual {v4, v3, v5}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 727
    .line 728
    .line 729
    move-result-object v2

    .line 730
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 731
    .line 732
    .line 733
    :cond_5
    goto :goto_1

    .line 734
    :cond_6
    invoke-static {v0}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 735
    .line 736
    .line 737
    move-result-object p0

    .line 738
    new-instance p1, Llai;

    .line 739
    .line 740
    invoke-direct {p1, v6}, Llai;-><init>(I)V

    .line 741
    .line 742
    .line 743
    check-cast v2, Lubv;

    .line 744
    .line 745
    iget-object v0, v2, Lubv;->e:Ljava/lang/Object;

    .line 746
    .line 747
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 748
    .line 749
    .line 750
    move-result-object p0

    .line 751
    :goto_2
    return-object p0

    .line 752
    nop

    .line 753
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
