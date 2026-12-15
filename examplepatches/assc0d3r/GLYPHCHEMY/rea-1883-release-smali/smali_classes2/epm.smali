.class public final synthetic Lepm;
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
    iput p2, p0, Lepm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lepm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget v0, p0, Lepm;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Ljava/lang/Void;

    .line 11
    .line 12
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lgaf;

    .line 15
    .line 16
    iget-object p1, p0, Lgaf;->g:Ljava/lang/String;

    .line 17
    .line 18
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0

    .line 25
    :pswitch_0
    check-cast p1, Ljava/lang/Boolean;

    .line 26
    .line 27
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Lgaf;

    .line 30
    .line 31
    iget-object p1, p0, Lgaf;->g:Ljava/lang/String;

    .line 32
    .line 33
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 34
    .line 35
    invoke-virtual {p0, p1, v3}, Lqbo;->i(Ljava/lang/String;Z)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0

    .line 40
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 41
    .line 42
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lgaf;

    .line 45
    .line 46
    iget-object p1, p0, Lgaf;->g:Ljava/lang/String;

    .line 47
    .line 48
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0

    .line 55
    :pswitch_2
    check-cast p1, Ljava/lang/Boolean;

    .line 56
    .line 57
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lgaf;

    .line 60
    .line 61
    iget-object p0, p0, Lgaf;->d:Lqbo;

    .line 62
    .line 63
    iget-object p0, p0, Lqbo;->i:Ltyt;

    .line 64
    .line 65
    iget-object p1, p0, Ltyt;->c:Lubk;

    .line 66
    .line 67
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    new-instance v0, Lgqq;

    .line 71
    .line 72
    invoke-direct {v0, p1, v1}, Lgqq;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    iget-object p1, p0, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 76
    .line 77
    iget-object p0, p0, Ltyt;->h:Lucg;

    .line 78
    .line 79
    invoke-virtual {p0, v0, p1}, Lucg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0

    .line 84
    :pswitch_3
    check-cast p1, Ljava/lang/Boolean;

    .line 85
    .line 86
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 87
    .line 88
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-eqz p1, :cond_0

    .line 93
    .line 94
    invoke-static {}, Lxku;->ag()Lycb;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0

    .line 99
    :cond_0
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 100
    .line 101
    new-instance p1, Lrkp;

    .line 102
    .line 103
    check-cast p0, Lfuq;

    .line 104
    .line 105
    iget-object p0, p0, Lfuq;->f:Lsgf;

    .line 106
    .line 107
    const/4 v0, 0x0

    .line 108
    const/4 v1, 0x4

    .line 109
    invoke-direct {p1, p0, v0, v1}, Lrkp;-><init>(Lsgf;Lacvx;I)V

    .line 110
    .line 111
    .line 112
    iget-object p0, p0, Lsgf;->c:Ladci;

    .line 113
    .line 114
    const/4 v0, 0x3

    .line 115
    invoke-static {p0, v3, p1, v0}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    return-object p0

    .line 120
    :pswitch_4
    check-cast p1, Luiu;

    .line 121
    .line 122
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast p0, Lfph;

    .line 125
    .line 126
    iget-object p0, p0, Lfph;->b:Lfza;

    .line 127
    .line 128
    const-string p1, "bad_word"

    .line 129
    .line 130
    invoke-interface {p0, p1}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    return-object p0

    .line 135
    :pswitch_5
    check-cast p1, Losd;

    .line 136
    .line 137
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Lfol;

    .line 140
    .line 141
    invoke-virtual {p0, p1}, Lfol;->d(Losd;)Lycb;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    return-object p0

    .line 146
    :pswitch_6
    check-cast p1, Leph;

    .line 147
    .line 148
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Lfnz;

    .line 151
    .line 152
    invoke-virtual {p0, p1, v2}, Lfnz;->g(Leph;Z)Lycb;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    return-object p0

    .line 157
    :pswitch_7
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 158
    .line 159
    move-object v0, p0

    .line 160
    check-cast v0, Lfnz;

    .line 161
    .line 162
    iget-object v1, v0, Lfnz;->e:Lfnt;

    .line 163
    .line 164
    check-cast p1, Lepi;

    .line 165
    .line 166
    invoke-interface {v1}, Lfnt;->b()I

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    new-instance v4, Lfnr;

    .line 171
    .line 172
    new-instance v5, Lfnu;

    .line 173
    .line 174
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 175
    .line 176
    .line 177
    invoke-direct {v4, v5}, Lfnr;-><init>(Lfnq;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v0, p1, v4, v3}, Lfnz;->d(Lepi;Lfnr;Z)Lycb;

    .line 181
    .line 182
    .line 183
    move-result-object v4

    .line 184
    invoke-static {v4}, Lorm;->i(Lycb;)Lorm;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    new-instance v5, Lfnv;

    .line 189
    .line 190
    invoke-direct {v5, p0, p1, v3}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    sget-object p0, Lyav;->a:Lyav;

    .line 194
    .line 195
    invoke-virtual {v4, v5, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    new-instance v3, Loga;

    .line 200
    .line 201
    invoke-direct {v3, v0, v1, v2}, Loga;-><init>(Lfnz;II)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {p1, v3, p0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 205
    .line 206
    .line 207
    move-object p0, p1

    .line 208
    return-object p0

    .line 209
    :pswitch_8
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 210
    .line 211
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 212
    .line 213
    sget-object p1, Lfnz;->a:Locc;

    .line 214
    .line 215
    check-cast p0, Lfnz;

    .line 216
    .line 217
    iget-object v0, p0, Lfnz;->e:Lfnt;

    .line 218
    .line 219
    invoke-interface {v0}, Lfnt;->f()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    iget-object p0, p0, Lfnz;->d:Ljava/lang/String;

    .line 224
    .line 225
    const-string v1, "%s prepareInferenceEngine %s timed out."

    .line 226
    .line 227
    invoke-virtual {p1, v1, v0, p0}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    new-instance p0, Lfoa;

    .line 231
    .line 232
    invoke-direct {p0}, Lfoa;-><init>()V

    .line 233
    .line 234
    .line 235
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    return-object p0

    .line 240
    :pswitch_9
    check-cast p1, Leph;

    .line 241
    .line 242
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lfnz;

    .line 245
    .line 246
    invoke-virtual {p0, p1, v2}, Lfnz;->g(Leph;Z)Lycb;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    return-object p0

    .line 251
    :pswitch_a
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 252
    .line 253
    check-cast p0, Lfnz;

    .line 254
    .line 255
    iget-object p0, p0, Lfnz;->c:Lfno;

    .line 256
    .line 257
    check-cast p1, Lepi;

    .line 258
    .line 259
    invoke-virtual {p0, p1}, Lfno;->a(Lepi;)Lycb;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    new-instance p1, Lfch;

    .line 264
    .line 265
    invoke-direct {p1, v1}, Lfch;-><init>(I)V

    .line 266
    .line 267
    .line 268
    sget-object v0, Lyav;->a:Lyav;

    .line 269
    .line 270
    invoke-static {p0, p1, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    return-object p0

    .line 275
    :pswitch_b
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast p0, Lepi;

    .line 278
    .line 279
    iget v0, p0, Lepi;->c:I

    .line 280
    .line 281
    iget p0, p0, Lepi;->d:I

    .line 282
    .line 283
    check-cast p1, Ljava/lang/Throwable;

    .line 284
    .line 285
    sget-object v1, Lfno;->a:Locc;

    .line 286
    .line 287
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 292
    .line 293
    .line 294
    move-result-object p0

    .line 295
    new-array v2, v2, [Ljava/lang/Object;

    .line 296
    .line 297
    aput-object p1, v2, v3

    .line 298
    .line 299
    const-string v3, "requestDownloadableFeature: failed for %d, %d due to %s"

    .line 300
    .line 301
    invoke-virtual {v1, v3, v0, p0, v2}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 305
    .line 306
    .line 307
    move-result-object p0

    .line 308
    return-object p0

    .line 309
    :pswitch_c
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast p0, Lepi;

    .line 312
    .line 313
    iget v0, p0, Lepi;->c:I

    .line 314
    .line 315
    check-cast p1, Ljava/lang/Throwable;

    .line 316
    .line 317
    sget-object v1, Lfno;->a:Locc;

    .line 318
    .line 319
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    iget p0, p0, Lepi;->d:I

    .line 324
    .line 325
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    new-array v2, v2, [Ljava/lang/Object;

    .line 330
    .line 331
    aput-object p1, v2, v3

    .line 332
    .line 333
    const-string v3, "getFeatureStatus: failed for %d, %d due to %s"

    .line 334
    .line 335
    invoke-virtual {v1, v3, v0, p0, v2}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    return-object p0

    .line 343
    :pswitch_d
    check-cast p1, Lsft;

    .line 344
    .line 345
    if-eqz p1, :cond_1

    .line 346
    .line 347
    invoke-virtual {p1}, Lsft;->b()I

    .line 348
    .line 349
    .line 350
    move-result p1

    .line 351
    if-eqz p1, :cond_1

    .line 352
    .line 353
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 354
    .line 355
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    return-object p0

    .line 360
    :cond_1
    sget-object p1, Lffr;->c:Lomh;

    .line 361
    .line 362
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    check-cast v0, Ljava/lang/Boolean;

    .line 367
    .line 368
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 369
    .line 370
    .line 371
    move-result v0

    .line 372
    if-eqz v0, :cond_2

    .line 373
    .line 374
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 375
    .line 376
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 377
    .line 378
    .line 379
    move-result-object p0

    .line 380
    return-object p0

    .line 381
    :cond_2
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 382
    .line 383
    move-object v0, p0

    .line 384
    check-cast v0, Lffr;

    .line 385
    .line 386
    iget-boolean v1, v0, Lffr;->x:Z

    .line 387
    .line 388
    if-eqz v1, :cond_3

    .line 389
    .line 390
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 391
    .line 392
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    return-object p0

    .line 397
    :cond_3
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 398
    .line 399
    .line 400
    move-result-wide v1

    .line 401
    iget-wide v3, v0, Lffr;->k:J

    .line 402
    .line 403
    sub-long v3, v1, v3

    .line 404
    .line 405
    sget-wide v5, Lffr;->d:J

    .line 406
    .line 407
    cmp-long v3, v3, v5

    .line 408
    .line 409
    if-gez v3, :cond_4

    .line 410
    .line 411
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    check-cast p1, Ljava/lang/Boolean;

    .line 416
    .line 417
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 418
    .line 419
    .line 420
    move-result p1

    .line 421
    if-nez p1, :cond_4

    .line 422
    .line 423
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 424
    .line 425
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    return-object p0

    .line 430
    :cond_4
    iput-wide v1, v0, Lffr;->k:J

    .line 431
    .line 432
    new-instance p1, Lakz;

    .line 433
    .line 434
    const/16 v0, 0xd

    .line 435
    .line 436
    invoke-direct {p1, p0, v0}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 437
    .line 438
    .line 439
    invoke-static {p1}, Lbou;->C(Lbdk;)Lycb;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    return-object p0

    .line 444
    :pswitch_e
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p1, Leoz;

    .line 447
    .line 448
    :try_start_0
    iget-object p1, p1, Leoz;->a:Lena;

    .line 449
    .line 450
    check-cast p0, Leps;

    .line 451
    .line 452
    iget-object p0, p0, Leps;->c:Lepi;

    .line 453
    .line 454
    invoke-virtual {p0}, Lepi;->a()Lemn;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 459
    .line 460
    .line 461
    move-result-object v0

    .line 462
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 463
    .line 464
    .line 465
    const/16 p0, 0x27

    .line 466
    .line 467
    invoke-virtual {p1, p0, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 468
    .line 469
    .line 470
    move-result-object p0

    .line 471
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 472
    .line 473
    .line 474
    move-result p1

    .line 475
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 476
    .line 477
    .line 478
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 483
    .line 484
    .line 485
    move-result-object p0
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 486
    return-object p0

    .line 487
    :catch_0
    move-exception v0

    .line 488
    move-object p0, v0

    .line 489
    move-object v4, p0

    .line 490
    new-instance v0, Lepg;

    .line 491
    .line 492
    const-string v3, "Failed to connect to AICore service."

    .line 493
    .line 494
    const/4 v5, 0x0

    .line 495
    const/4 v1, 0x4

    .line 496
    const/4 v2, 0x6

    .line 497
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 498
    .line 499
    .line 500
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 501
    .line 502
    .line 503
    move-result-object p0

    .line 504
    return-object p0

    .line 505
    :pswitch_f
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 506
    .line 507
    check-cast p1, Lepr;

    .line 508
    .line 509
    new-instance v0, Lpx;

    .line 510
    .line 511
    const/16 v1, 0xa

    .line 512
    .line 513
    invoke-direct {v0, p0, p1, v1}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 514
    .line 515
    .line 516
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    iget-object p1, p1, Lepr;->b:Lefl;

    .line 521
    .line 522
    new-instance v0, Lepn;

    .line 523
    .line 524
    invoke-direct {v0, v3}, Lepn;-><init>(I)V

    .line 525
    .line 526
    .line 527
    invoke-virtual {p1, p0, v0}, Lefl;->d(Lycb;Lwsj;)Lycb;

    .line 528
    .line 529
    .line 530
    move-result-object p0

    .line 531
    return-object p0

    .line 532
    :pswitch_10
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 533
    .line 534
    check-cast p1, Leoz;

    .line 535
    .line 536
    const-string v3, "Failed to initialize service."

    .line 537
    .line 538
    :try_start_1
    iget-object v0, p1, Leoz;->a:Lena;

    .line 539
    .line 540
    check-cast p0, Leps;

    .line 541
    .line 542
    invoke-virtual {p0, v0}, Leps;->g(Lena;)Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object p0
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 546
    iget-object p1, p1, Leoz;->b:Lefl;

    .line 547
    .line 548
    new-instance v0, Lepr;

    .line 549
    .line 550
    invoke-direct {v0, p0, p1}, Lepr;-><init>(Ljava/lang/Object;Lefl;)V

    .line 551
    .line 552
    .line 553
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    return-object p0

    .line 558
    :catch_1
    move-exception v0

    .line 559
    move-object p0, v0

    .line 560
    move-object v4, p0

    .line 561
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 562
    .line 563
    invoke-static {p0, v3, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 564
    .line 565
    .line 566
    new-instance v0, Lepg;

    .line 567
    .line 568
    const/4 v2, 0x0

    .line 569
    const/4 v5, 0x0

    .line 570
    const/4 v1, 0x2

    .line 571
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 572
    .line 573
    .line 574
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 575
    .line 576
    .line 577
    move-result-object p0

    .line 578
    return-object p0

    .line 579
    :catch_2
    move-exception v0

    .line 580
    move-object p0, v0

    .line 581
    move-object v4, p0

    .line 582
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 583
    .line 584
    invoke-static {p0, v3, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 585
    .line 586
    .line 587
    new-instance v0, Lepg;

    .line 588
    .line 589
    const/4 v2, 0x6

    .line 590
    const/4 v5, 0x0

    .line 591
    const/4 v1, 0x2

    .line 592
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 593
    .line 594
    .line 595
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 596
    .line 597
    .line 598
    move-result-object p0

    .line 599
    goto :goto_0

    .line 600
    :pswitch_11
    check-cast p1, Ljava/lang/Integer;

    .line 601
    .line 602
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 603
    .line 604
    .line 605
    move-result v0

    .line 606
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 607
    .line 608
    if-eqz v0, :cond_5

    .line 609
    .line 610
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 611
    .line 612
    .line 613
    move-result v0

    .line 614
    const v1, 0x7ffffffe

    .line 615
    .line 616
    .line 617
    if-eq v0, v1, :cond_5

    .line 618
    .line 619
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 620
    .line 621
    .line 622
    move-result p1

    .line 623
    move-object v0, p0

    .line 624
    check-cast v0, Leps;

    .line 625
    .line 626
    iget-object v1, v0, Leps;->b:Lepa;

    .line 627
    .line 628
    new-instance v2, Lepl;

    .line 629
    .line 630
    invoke-direct {v2, p1}, Lepl;-><init>(I)V

    .line 631
    .line 632
    .line 633
    check-cast v1, Leqb;

    .line 634
    .line 635
    iget-object p1, v1, Leqb;->d:Lyce;

    .line 636
    .line 637
    invoke-static {v2, p1}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 638
    .line 639
    .line 640
    move-result-object p1

    .line 641
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 642
    .line 643
    .line 644
    move-result-object p1

    .line 645
    new-instance v1, Lepm;

    .line 646
    .line 647
    invoke-direct {v1, p0, v3}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 648
    .line 649
    .line 650
    iget-object p0, v0, Leps;->d:Lyce;

    .line 651
    .line 652
    invoke-virtual {p1, v1, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 653
    .line 654
    .line 655
    move-result-object p0

    .line 656
    goto :goto_0

    .line 657
    :cond_5
    check-cast p0, Leps;

    .line 658
    .line 659
    invoke-virtual {p0}, Leps;->e()Lycb;

    .line 660
    .line 661
    .line 662
    move-result-object p0

    .line 663
    goto :goto_0

    .line 664
    :pswitch_12
    check-cast p1, Ljava/lang/Void;

    .line 665
    .line 666
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast p0, Leps;

    .line 669
    .line 670
    iget-object p0, p0, Leps;->b:Lepa;

    .line 671
    .line 672
    invoke-interface {p0}, Lepa;->d()Lycb;

    .line 673
    .line 674
    .line 675
    move-result-object p0

    .line 676
    goto :goto_0

    .line 677
    :pswitch_13
    check-cast p1, Ljava/lang/Boolean;

    .line 678
    .line 679
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 680
    .line 681
    .line 682
    move-result p1

    .line 683
    if-nez p1, :cond_6

    .line 684
    .line 685
    new-instance v0, Lepg;

    .line 686
    .line 687
    const/4 v4, 0x0

    .line 688
    const/4 v5, 0x0

    .line 689
    const/4 v1, 0x4

    .line 690
    const/16 v2, 0x1e

    .line 691
    .line 692
    const-string v3, "Request blocked due to background use."

    .line 693
    .line 694
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 695
    .line 696
    .line 697
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 698
    .line 699
    .line 700
    move-result-object p0

    .line 701
    goto :goto_0

    .line 702
    :cond_6
    iget-object p0, p0, Lepm;->a:Ljava/lang/Object;

    .line 703
    .line 704
    check-cast p0, Leps;

    .line 705
    .line 706
    invoke-virtual {p0}, Leps;->e()Lycb;

    .line 707
    .line 708
    .line 709
    move-result-object p0

    .line 710
    :goto_0
    return-object p0

    .line 711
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
