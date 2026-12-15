.class public final synthetic Lkmv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkmv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkmv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 9

    .line 1
    const-string v1, "hades_moirai"

    .line 2
    .line 3
    const-string v2, "clearKeysetData"

    .line 4
    .line 5
    iget v0, p0, Lkmv;->$cid:I

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 13
    .line 14
    const/16 v0, 0xa

    .line 15
    .line 16
    const/4 v1, 0x6

    .line 17
    invoke-static {v0, v3, v4, v1}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    new-instance v1, Loos;

    .line 22
    .line 23
    check-cast p0, Ltdk;

    .line 24
    .line 25
    const/4 v2, 0x2

    .line 26
    invoke-direct {v1, p0, v4, v2}, Loos;-><init>(Ltdk;Lacvx;I)V

    .line 27
    .line 28
    .line 29
    iget-object p0, p0, Ltdk;->b:Ladci;

    .line 30
    .line 31
    const/4 v2, 0x3

    .line 32
    invoke-static {p0, v4, v3, v1, v2}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_0
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance v4, Ljava/io/File;

    .line 39
    .line 40
    check-cast p0, Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const-string v0, "protodatastore/shared/language_download_history.pb"

    .line 47
    .line 48
    invoke-direct {v4, p0, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    return-object v4

    .line 52
    :pswitch_1
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lszi;

    .line 55
    .line 56
    iget-object p0, p0, Lszi;->a:Lsl;

    .line 57
    .line 58
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Landroid/content/Context;

    .line 61
    .line 62
    invoke-static {p0}, Lpjw;->b(Landroid/content/Context;)Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    return-object v4

    .line 71
    :pswitch_2
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lspx;

    .line 78
    .line 79
    if-eqz p0, :cond_3

    .line 80
    .line 81
    new-instance v0, Lspx;

    .line 82
    .line 83
    iget-object v1, p0, Lspx;->f:Lsqv;

    .line 84
    .line 85
    iget-object v2, p0, Lspx;->a:Lkxw;

    .line 86
    .line 87
    invoke-virtual {v1, v2}, Lsqv;->a(Lkxw;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    iget-object v4, v1, Lsqv;->c:Ljava/lang/String;

    .line 92
    .line 93
    iget-object v5, p0, Lspx;->d:Ljava/lang/String;

    .line 94
    .line 95
    iget-boolean v6, p0, Lspx;->e:Z

    .line 96
    .line 97
    invoke-direct/range {v0 .. v6}, Lspx;-><init>(Lsqv;Lkxw;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 98
    .line 99
    .line 100
    :goto_0
    move-object v4, v0

    .line 101
    return-object v4

    .line 102
    :pswitch_3
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Lrom;

    .line 105
    .line 106
    const-string v0, "font_scale"

    .line 107
    .line 108
    invoke-virtual {p0, v0}, Lrom;->r(Ljava/lang/String;)Lomh;

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    return-object v4

    .line 113
    :pswitch_4
    sget-object v0, Lrnh;->a:Lxhg;

    .line 114
    .line 115
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Ljava/lang/ref/WeakReference;

    .line 118
    .line 119
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lrnh;

    .line 124
    .line 125
    if-eqz p0, :cond_0

    .line 126
    .line 127
    iget-object v4, p0, Lrnh;->g:Lkvx;

    .line 128
    .line 129
    :cond_0
    if-eqz v4, :cond_1

    .line 130
    .line 131
    const/4 v3, 0x1

    .line 132
    :cond_1
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    return-object v4

    .line 137
    :pswitch_5
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Lrkr;

    .line 140
    .line 141
    iget-object v4, p0, Lrkr;->c:Loxj;

    .line 142
    .line 143
    if-nez v4, :cond_3

    .line 144
    .line 145
    iget-object v0, p0, Lrkr;->b:Landroid/widget/EditText;

    .line 146
    .line 147
    invoke-virtual {v0}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    const-string v1, "getContext(...)"

    .line 152
    .line 153
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p0}, Lrkr;->d()I

    .line 157
    .line 158
    .line 159
    move-result p0

    .line 160
    invoke-static {v0, p0}, Lppj;->m(Landroid/content/Context;I)Loxj;

    .line 161
    .line 162
    .line 163
    move-result-object v4

    .line 164
    return-object v4

    .line 165
    :pswitch_6
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 166
    .line 167
    new-instance v4, Lqcy;

    .line 168
    .line 169
    check-cast p0, Lqcx;

    .line 170
    .line 171
    invoke-direct {v4, p0}, Lqcy;-><init>(Lqcx;)V

    .line 172
    .line 173
    .line 174
    return-object v4

    .line 175
    :pswitch_7
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p0, Lqaq;

    .line 178
    .line 179
    iget-object p0, p0, Lqaq;->a:Landroid/content/Context;

    .line 180
    .line 181
    const v0, 0x7f0300da

    .line 182
    .line 183
    .line 184
    invoke-static {p0, v0}, Lnrp;->w(Landroid/content/Context;I)Ljava/util/Map;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    return-object v4

    .line 189
    :pswitch_8
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p0, Lqaq;

    .line 192
    .line 193
    iget-object p0, p0, Lqaq;->a:Landroid/content/Context;

    .line 194
    .line 195
    const v0, 0x7f0300db

    .line 196
    .line 197
    .line 198
    invoke-static {p0, v0}, Lnrp;->w(Landroid/content/Context;I)Ljava/util/Map;

    .line 199
    .line 200
    .line 201
    move-result-object v4

    .line 202
    return-object v4

    .line 203
    :pswitch_9
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 204
    .line 205
    new-instance v4, Lopn;

    .line 206
    .line 207
    check-cast p0, Lopm;

    .line 208
    .line 209
    invoke-direct {v4, p0}, Lopn;-><init>(Lopm;)V

    .line 210
    .line 211
    .line 212
    return-object v4

    .line 213
    :pswitch_a
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 214
    .line 215
    new-instance v4, Lsl;

    .line 216
    .line 217
    check-cast p0, Lac;

    .line 218
    .line 219
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    invoke-direct {v4, p0}, Lsl;-><init>(Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    return-object v4

    .line 227
    :pswitch_b
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast p0, Lck;

    .line 230
    .line 231
    const v0, 0x7f0b0319

    .line 232
    .line 233
    .line 234
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    move-object v4, p0

    .line 239
    check-cast v4, Landroid/widget/Button;

    .line 240
    .line 241
    return-object v4

    .line 242
    :pswitch_c
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast p0, Lck;

    .line 245
    .line 246
    const v0, 0x7f0b0318

    .line 247
    .line 248
    .line 249
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    move-object v4, p0

    .line 254
    check-cast v4, Landroid/widget/TextView;

    .line 255
    .line 256
    return-object v4

    .line 257
    :pswitch_d
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Lck;

    .line 260
    .line 261
    const v0, 0x7f0b0316

    .line 262
    .line 263
    .line 264
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    move-object v4, p0

    .line 269
    check-cast v4, Landroid/widget/TextView;

    .line 270
    .line 271
    return-object v4

    .line 272
    :pswitch_e
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Lck;

    .line 275
    .line 276
    const v0, 0x7f0b0317

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0, v0}, Lck;->findViewById(I)Landroid/view/View;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    move-object v4, p0

    .line 284
    check-cast v4, Landroid/widget/TextView;

    .line 285
    .line 286
    return-object v4

    .line 287
    :pswitch_f
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast p0, Landroid/content/Context;

    .line 290
    .line 291
    invoke-static {p0}, Lwhw;->a(Landroid/content/Context;)Lwid;

    .line 292
    .line 293
    .line 294
    move-result-object v4

    .line 295
    return-object v4

    .line 296
    :pswitch_10
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 297
    .line 298
    :try_start_0
    move-object v0, p0

    .line 299
    check-cast v0, Lmmf;

    .line 300
    .line 301
    invoke-virtual {v0}, Lmmf;->b()Lyjs;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    invoke-virtual {v0}, Lyjs;->a()Lydo;

    .line 306
    .line 307
    .line 308
    move-result-object v4
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 309
    return-object v4

    .line 310
    :catch_0
    move-exception v0

    .line 311
    sget-object v5, Lmmf;->a:Lxhg;

    .line 312
    .line 313
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 314
    .line 315
    .line 316
    move-result-object v5

    .line 317
    check-cast v5, Lxhd;

    .line 318
    .line 319
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    const/16 v5, 0x20

    .line 324
    .line 325
    const-string v6, "com/google/android/libraries/abuse/hades/common/encryption/AndroidTinkEncryptionHelper"

    .line 326
    .line 327
    const-string v7, "handle$<anonymous>"

    .line 328
    .line 329
    const-string v8, "AndroidTinkEncryptionHelper.kt"

    .line 330
    .line 331
    invoke-interface {v0, v6, v7, v5, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    check-cast v0, Lxhd;

    .line 336
    .line 337
    const-string v5, "Failed to initialize AndroidKeysetManager; clearing state and retrying."

    .line 338
    .line 339
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    :try_start_1
    move-object v0, p0

    .line 343
    check-cast v0, Lmmf;

    .line 344
    .line 345
    iget-object v0, v0, Lmmf;->b:Landroid/content/Context;

    .line 346
    .line 347
    const-string v5, "moirai_pref"

    .line 348
    .line 349
    invoke-virtual {v0, v5, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 354
    .line 355
    .line 356
    move-result-object v0

    .line 357
    const-string v3, "moirai_keyset"

    .line 358
    .line 359
    invoke-interface {v0, v3}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->commit()Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 364
    .line 365
    .line 366
    goto :goto_1

    .line 367
    :catch_1
    move-exception v0

    .line 368
    sget-object v3, Lmmf;->a:Lxhg;

    .line 369
    .line 370
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object v3

    .line 374
    check-cast v3, Lxhd;

    .line 375
    .line 376
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    const/16 v3, 0x3e

    .line 381
    .line 382
    invoke-interface {v0, v6, v2, v3, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    check-cast v0, Lxhd;

    .line 387
    .line 388
    const-string v3, "Failed to clear keyset from shared preferences."

    .line 389
    .line 390
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    :goto_1
    :try_start_2
    const-string v0, "AndroidKeyStore"

    .line 394
    .line 395
    invoke-static {v0}, Ljava/security/KeyStore;->getInstance(Ljava/lang/String;)Ljava/security/KeyStore;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    const-string v3, "getInstance(...)"

    .line 400
    .line 401
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    invoke-virtual {v0, v4}, Ljava/security/KeyStore;->load(Ljava/security/KeyStore$LoadStoreParameter;)V

    .line 405
    .line 406
    .line 407
    invoke-virtual {v0, v1}, Ljava/security/KeyStore;->containsAlias(Ljava/lang/String;)Z

    .line 408
    .line 409
    .line 410
    move-result v3

    .line 411
    if-eqz v3, :cond_2

    .line 412
    .line 413
    invoke-virtual {v0, v1}, Ljava/security/KeyStore;->deleteEntry(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2

    .line 414
    .line 415
    .line 416
    goto :goto_2

    .line 417
    :catch_2
    move-exception v0

    .line 418
    sget-object v1, Lmmf;->a:Lxhg;

    .line 419
    .line 420
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 421
    .line 422
    .line 423
    move-result-object v1

    .line 424
    check-cast v1, Lxhd;

    .line 425
    .line 426
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    const/16 v1, 0x48

    .line 431
    .line 432
    invoke-interface {v0, v6, v2, v1, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    check-cast v0, Lxhd;

    .line 437
    .line 438
    const-string v1, "Failed to delete hades_moirai from AndroidKeyStore."

    .line 439
    .line 440
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    :cond_2
    :goto_2
    :try_start_3
    move-object v0, p0

    .line 444
    check-cast v0, Lmmf;

    .line 445
    .line 446
    invoke-virtual {v0}, Lmmf;->b()Lyjs;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    invoke-virtual {v0}, Lyjs;->a()Lydo;

    .line 451
    .line 452
    .line 453
    move-result-object p0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_3

    .line 454
    goto :goto_3

    .line 455
    :catch_3
    move-exception v0

    .line 456
    sget-object v1, Lmmf;->a:Lxhg;

    .line 457
    .line 458
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v1

    .line 462
    check-cast v1, Lxhd;

    .line 463
    .line 464
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 465
    .line 466
    .line 467
    move-result-object v0

    .line 468
    const/16 v1, 0x28

    .line 469
    .line 470
    invoke-interface {v0, v6, v7, v1, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    check-cast v0, Lxhd;

    .line 475
    .line 476
    const-string v1, "Failed to recover AndroidKeysetManager; falling back to ephemeral key."

    .line 477
    .line 478
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    check-cast p0, Lmmg;

    .line 482
    .line 483
    iget-object p0, p0, Lmmg;->c:Lwin;

    .line 484
    .line 485
    invoke-virtual {p0}, Lwin;->q()Lyds;

    .line 486
    .line 487
    .line 488
    move-result-object p0

    .line 489
    sget-object v0, Lyea;->b:Lydb;

    .line 490
    .line 491
    invoke-static {p0, v0}, Lydo;->g(Lyds;Lydb;)Lydo;

    .line 492
    .line 493
    .line 494
    move-result-object p0

    .line 495
    :goto_3
    move-object v4, p0

    .line 496
    goto :goto_4

    .line 497
    :pswitch_11
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 498
    .line 499
    check-cast p0, Landroid/view/View;

    .line 500
    .line 501
    invoke-static {p0}, Lkab;->c(Landroid/view/View;)V

    .line 502
    .line 503
    .line 504
    sget-object v4, Lactx;->a:Lactx;

    .line 505
    .line 506
    goto :goto_4

    .line 507
    :pswitch_12
    sget-object v0, Ljon;->a:Lxhg;

    .line 508
    .line 509
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    check-cast v0, Lxhd;

    .line 514
    .line 515
    const/16 v1, 0x93

    .line 516
    .line 517
    const-string v2, "OcrEntryPointExtensionImpl.java"

    .line 518
    .line 519
    const-string v4, "com/google/android/apps/inputmethod/libs/search/ocr/OcrEntryPointExtensionImpl"

    .line 520
    .line 521
    const-string v5, "onActivate"

    .line 522
    .line 523
    invoke-interface {v0, v4, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    check-cast v0, Lxhd;

    .line 528
    .line 529
    const-string v1, "Password chip shown"

    .line 530
    .line 531
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 535
    .line 536
    sget-object v0, Ljow;->k:Ljow;

    .line 537
    .line 538
    new-array v1, v3, [Ljava/lang/Object;

    .line 539
    .line 540
    check-cast p0, Ljon;

    .line 541
    .line 542
    iget-object p0, p0, Ljon;->b:Lqhw;

    .line 543
    .line 544
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 545
    .line 546
    .line 547
    sget-object v4, Lactx;->a:Lactx;

    .line 548
    .line 549
    goto :goto_4

    .line 550
    :pswitch_13
    iget-object p0, p0, Lkmv;->a:Ljava/lang/Object;

    .line 551
    .line 552
    check-cast p0, Lkng;

    .line 553
    .line 554
    invoke-virtual {p0}, Lkng;->t()V

    .line 555
    .line 556
    .line 557
    sget-object v4, Lactx;->a:Lactx;

    .line 558
    .line 559
    :cond_3
    :goto_4
    return-object v4

    .line 560
    nop

    .line 561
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
