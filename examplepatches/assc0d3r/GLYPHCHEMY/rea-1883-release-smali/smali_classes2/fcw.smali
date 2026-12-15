.class public final synthetic Lfcw;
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
    iput p2, p0, Lfcw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfcw;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lfcw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "SignboardExtension.java"

    .line 5
    .line 6
    const-string v3, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension"

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    const/4 v5, 0x0

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    sget-object v0, Lffr;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const-string v1, "onSuccessfulDownload"

    .line 22
    .line 23
    const/16 v4, 0x23c

    .line 24
    .line 25
    invoke-interface {v0, v3, v1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "signboard prewarm finished"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 37
    .line 38
    move-object v0, p0

    .line 39
    check-cast v0, Lffr;

    .line 40
    .line 41
    iget-object v1, v0, Lffr;->K:Lfeo;

    .line 42
    .line 43
    invoke-virtual {v1}, Lfeo;->a()V

    .line 44
    .line 45
    .line 46
    iget-boolean v1, v0, Lffr;->o:Z

    .line 47
    .line 48
    if-nez v1, :cond_4

    .line 49
    .line 50
    iget-boolean v1, v0, Lffr;->m:Z

    .line 51
    .line 52
    if-eqz v1, :cond_4

    .line 53
    .line 54
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    iget-object v2, v0, Lffr;->r:Lj$/time/Instant;

    .line 59
    .line 60
    const-wide/16 v3, 0x3e8

    .line 61
    .line 62
    invoke-virtual {v2, v3, v4}, Lj$/time/Instant;->plusMillis(J)Lj$/time/Instant;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-virtual {v1, v2}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_4

    .line 71
    .line 72
    invoke-virtual {v0}, Lffr;->C()V

    .line 73
    .line 74
    .line 75
    goto/16 :goto_0

    .line 76
    .line 77
    :pswitch_0
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast p0, Lffr;

    .line 80
    .line 81
    iget-object v0, p0, Lffr;->N:Lnrb;

    .line 82
    .line 83
    if-eqz v0, :cond_0

    .line 84
    .line 85
    invoke-virtual {v0, v4}, Lnrb;->d(Z)V

    .line 86
    .line 87
    .line 88
    :cond_0
    iput-boolean v4, p0, Lffr;->s:Z

    .line 89
    .line 90
    return-void

    .line 91
    :pswitch_1
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p0, Lffr;

    .line 94
    .line 95
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 96
    .line 97
    if-eqz v0, :cond_1

    .line 98
    .line 99
    invoke-virtual {v0}, Lfgp;->z()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_1

    .line 104
    .line 105
    iget-object p0, p0, Lffr;->f:Lfgp;

    .line 106
    .line 107
    if-eqz p0, :cond_6

    .line 108
    .line 109
    invoke-virtual {p0, v4}, Lfgp;->i(Z)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :cond_1
    invoke-virtual {p0}, Lffr;->C()V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :pswitch_2
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p0, Lffr;

    .line 120
    .line 121
    iput-boolean v5, p0, Lffr;->m:Z

    .line 122
    .line 123
    iget-object p0, p0, Lffr;->K:Lfeo;

    .line 124
    .line 125
    invoke-virtual {p0}, Lfeo;->a()V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_3
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast p0, Lffr;

    .line 132
    .line 133
    invoke-virtual {p0}, Lffr;->w()V

    .line 134
    .line 135
    .line 136
    return-void

    .line 137
    :pswitch_4
    sget-object v0, Lffr;->a:Lxhg;

    .line 138
    .line 139
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Lxhd;

    .line 144
    .line 145
    const-string v1, "maybeRequestInstallTpuFeature"

    .line 146
    .line 147
    const/16 v4, 0x208

    .line 148
    .line 149
    invoke-interface {v0, v3, v1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Lxhd;

    .line 154
    .line 155
    const-string v1, "feature %s download failed"

    .line 156
    .line 157
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 158
    .line 159
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_5
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Lffr;

    .line 166
    .line 167
    iput-boolean v4, p0, Lffr;->E:Z

    .line 168
    .line 169
    invoke-virtual {p0}, Lffr;->F()Z

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    if-eqz v0, :cond_6

    .line 174
    .line 175
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 176
    .line 177
    invoke-virtual {v0}, Lfgp;->z()Z

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    if-nez v0, :cond_6

    .line 182
    .line 183
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 184
    .line 185
    invoke-virtual {v0}, Lfgp;->g()V

    .line 186
    .line 187
    .line 188
    iput-object v1, p0, Lffr;->f:Lfgp;

    .line 189
    .line 190
    return-void

    .line 191
    :pswitch_6
    sget-object v0, Lnqi;->a:Lnqi;

    .line 192
    .line 193
    new-instance v1, Lfcw;

    .line 194
    .line 195
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 196
    .line 197
    const/16 v2, 0x14

    .line 198
    .line 199
    invoke-direct {v1, p0, v2}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 200
    .line 201
    .line 202
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 203
    .line 204
    .line 205
    return-void

    .line 206
    :pswitch_7
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 207
    .line 208
    :try_start_0
    const-string v0, "AES/CBC/PKCS5PADDING"

    .line 209
    .line 210
    invoke-static {v0}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    new-instance v2, Ljavax/crypto/spec/SecretKeySpec;

    .line 215
    .line 216
    const-string v3, "GboardSignboardK"

    .line 217
    .line 218
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 219
    .line 220
    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 221
    .line 222
    .line 223
    move-result-object v3

    .line 224
    const-string v4, "AES"

    .line 225
    .line 226
    invoke-direct {v2, v3, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 227
    .line 228
    .line 229
    new-instance v3, Ljavax/crypto/spec/IvParameterSpec;

    .line 230
    .line 231
    const-string v4, "GboardSignboardI"

    .line 232
    .line 233
    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 234
    .line 235
    invoke-virtual {v4, v6}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 236
    .line 237
    .line 238
    move-result-object v4

    .line 239
    invoke-direct {v3, v4}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

    .line 240
    .line 241
    .line 242
    const/4 v4, 0x2

    .line 243
    invoke-virtual {v0, v4, v2, v3}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 244
    .line 245
    .line 246
    const-string v2, "https://www.gstatic.com/android/keyboard/assets/00000000.json"

    .line 247
    .line 248
    invoke-static {v2}, Ljava/net/URI;->create(Ljava/lang/String;)Ljava/net/URI;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    invoke-virtual {v2}, Ljava/net/URI;->toURL()Ljava/net/URL;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v2}, Ljava/net/URL;->openStream()Ljava/io/InputStream;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    new-instance v3, Ljavax/crypto/CipherInputStream;

    .line 261
    .line 262
    invoke-direct {v3, v2, v0}, Ljavax/crypto/CipherInputStream;-><init>(Ljava/io/InputStream;Ljavax/crypto/Cipher;)V

    .line 263
    .line 264
    .line 265
    sget-object v0, Ldeg;->a:Ljava/util/Map;

    .line 266
    .line 267
    new-instance v0, Ldef;

    .line 268
    .line 269
    invoke-direct {v0, v3, v5}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 270
    .line 271
    .line 272
    new-instance v2, Lbzi;

    .line 273
    .line 274
    const/16 v4, 0xf

    .line 275
    .line 276
    invoke-direct {v2, v3, v4}, Lbzi;-><init>(Ljava/lang/Object;I)V

    .line 277
    .line 278
    .line 279
    invoke-static {v1, v0, v2}, Ldeg;->d(Ljava/lang/String;Ljava/util/concurrent/Callable;Ljava/lang/Runnable;)Ldev;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    new-instance v1, Lfes;

    .line 284
    .line 285
    check-cast p0, Lcom/airbnb/lottie/LottieAnimationView;

    .line 286
    .line 287
    invoke-direct {v1, p0}, Lfes;-><init>(Lcom/airbnb/lottie/LottieAnimationView;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v0, v1}, Ldev;->d(Ldep;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 291
    .line 292
    .line 293
    return-void

    .line 294
    :pswitch_8
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 295
    .line 296
    check-cast p0, Lfeo;

    .line 297
    .line 298
    invoke-virtual {p0}, Lfeo;->c()V

    .line 299
    .line 300
    .line 301
    return-void

    .line 302
    :pswitch_9
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 303
    .line 304
    check-cast p0, Lfem;

    .line 305
    .line 306
    iget-object v0, p0, Lfem;->j:Lffv;

    .line 307
    .line 308
    invoke-virtual {v0}, Lffv;->a()V

    .line 309
    .line 310
    .line 311
    iget-object p0, p0, Lfem;->c:Lmvx;

    .line 312
    .line 313
    invoke-virtual {p0}, Lmvx;->b()V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :pswitch_a
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast p0, Lffv;

    .line 320
    .line 321
    iget-object v0, p0, Lffv;->b:Landroid/app/Dialog;

    .line 322
    .line 323
    if-eqz v0, :cond_2

    .line 324
    .line 325
    invoke-virtual {v0}, Landroid/app/Dialog;->isShowing()Z

    .line 326
    .line 327
    .line 328
    move-result v0

    .line 329
    if-eqz v0, :cond_2

    .line 330
    .line 331
    invoke-virtual {p0}, Lffv;->a()V

    .line 332
    .line 333
    .line 334
    return-void

    .line 335
    :cond_2
    invoke-virtual {p0}, Lffv;->c()V

    .line 336
    .line 337
    .line 338
    return-void

    .line 339
    :pswitch_b
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 340
    .line 341
    check-cast p0, Lfem;

    .line 342
    .line 343
    iput-boolean v4, p0, Lfem;->l:Z

    .line 344
    .line 345
    iget-object v0, p0, Lfem;->h:Ljava/lang/Runnable;

    .line 346
    .line 347
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 348
    .line 349
    .line 350
    iget-boolean v0, p0, Lfem;->k:Z

    .line 351
    .line 352
    if-eqz v0, :cond_6

    .line 353
    .line 354
    iput-boolean v5, p0, Lfem;->l:Z

    .line 355
    .line 356
    return-void

    .line 357
    :pswitch_c
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Lfem;

    .line 360
    .line 361
    iget-object v0, p0, Lfem;->i:Ljava/lang/Runnable;

    .line 362
    .line 363
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 364
    .line 365
    .line 366
    iget-boolean v0, p0, Lfem;->l:Z

    .line 367
    .line 368
    if-eqz v0, :cond_6

    .line 369
    .line 370
    iput-boolean v5, p0, Lfem;->l:Z

    .line 371
    .line 372
    iget-boolean v0, p0, Lfem;->k:Z

    .line 373
    .line 374
    if-nez v0, :cond_6

    .line 375
    .line 376
    invoke-virtual {p0}, Lfem;->e()V

    .line 377
    .line 378
    .line 379
    return-void

    .line 380
    :pswitch_d
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Lfem;

    .line 383
    .line 384
    iget-object v0, p0, Lfem;->j:Lffv;

    .line 385
    .line 386
    invoke-virtual {v0}, Lffv;->c()V

    .line 387
    .line 388
    .line 389
    iget-object p0, p0, Lfem;->c:Lmvx;

    .line 390
    .line 391
    invoke-virtual {p0}, Lmvx;->c()V

    .line 392
    .line 393
    .line 394
    goto :goto_1

    .line 395
    :pswitch_e
    invoke-static {}, Lmtq;->n()V

    .line 396
    .line 397
    .line 398
    goto :goto_1

    .line 399
    :pswitch_f
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 400
    .line 401
    check-cast p0, Lfei;

    .line 402
    .line 403
    iget-object v0, p0, Lfei;->j:Ljava/lang/Runnable;

    .line 404
    .line 405
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 406
    .line 407
    .line 408
    iget-object p0, p0, Lfei;->i:Lfgp;

    .line 409
    .line 410
    iget-object p0, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 411
    .line 412
    if-eqz p0, :cond_6

    .line 413
    .line 414
    invoke-static {p0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 415
    .line 416
    .line 417
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 418
    .line 419
    .line 420
    goto :goto_1

    .line 421
    :pswitch_10
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast p0, Lojv;

    .line 424
    .line 425
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    invoke-static {p0}, Lmvo;->b(Loki;)V

    .line 430
    .line 431
    .line 432
    goto :goto_1

    .line 433
    :pswitch_11
    new-instance v0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;

    .line 434
    .line 435
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;-><init>()V

    .line 436
    .line 437
    .line 438
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 439
    .line 440
    check-cast p0, Lnex;

    .line 441
    .line 442
    const v1, 0x7f140a41

    .line 443
    .line 444
    .line 445
    invoke-virtual {p0, v1}, Lnex;->getString(I)Ljava/lang/String;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    iget-object v2, v0, Lac;->n:Landroid/os/Bundle;

    .line 450
    .line 451
    if-nez v2, :cond_3

    .line 452
    .line 453
    new-instance v2, Landroid/os/Bundle;

    .line 454
    .line 455
    invoke-direct {v2, v4}, Landroid/os/Bundle;-><init>(I)V

    .line 456
    .line 457
    .line 458
    invoke-virtual {v0, v2}, Lac;->ag(Landroid/os/Bundle;)V

    .line 459
    .line 460
    .line 461
    :cond_3
    const-string v3, "HIGHLIGHT_PREFERENCE"

    .line 462
    .line 463
    invoke-virtual {v2, v3, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 464
    .line 465
    .line 466
    invoke-virtual {p0, v0}, Lnex;->A(Lac;)Lbj;

    .line 467
    .line 468
    .line 469
    move-result-object p0

    .line 470
    check-cast p0, Lc;

    .line 471
    .line 472
    invoke-virtual {p0, v5, v4}, Lc;->h(ZZ)V

    .line 473
    .line 474
    .line 475
    goto :goto_1

    .line 476
    :pswitch_12
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;

    .line 479
    .line 480
    invoke-virtual {p0, v5}, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->aF(Z)V

    .line 481
    .line 482
    .line 483
    goto :goto_1

    .line 484
    :pswitch_13
    iget-object p0, p0, Lfcw;->a:Ljava/lang/Object;

    .line 485
    .line 486
    check-cast p0, Ljava/util/concurrent/CountDownLatch;

    .line 487
    .line 488
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 489
    .line 490
    .line 491
    goto :goto_1

    .line 492
    :cond_4
    check-cast p0, Lojv;

    .line 493
    .line 494
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 495
    .line 496
    .line 497
    move-result v1

    .line 498
    if-eqz v1, :cond_5

    .line 499
    .line 500
    iget-boolean v1, v0, Lffr;->m:Z

    .line 501
    .line 502
    if-eqz v1, :cond_5

    .line 503
    .line 504
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 505
    .line 506
    .line 507
    move-result-object p0

    .line 508
    const v1, 0x7f140d44

    .line 509
    .line 510
    .line 511
    new-array v2, v5, [Ljava/lang/Object;

    .line 512
    .line 513
    invoke-static {p0, v5, v1, v2}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 514
    .line 515
    .line 516
    :cond_5
    :goto_0
    iput-boolean v5, v0, Lffr;->m:Z

    .line 517
    .line 518
    :catch_0
    :cond_6
    :goto_1
    return-void

    .line 519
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
