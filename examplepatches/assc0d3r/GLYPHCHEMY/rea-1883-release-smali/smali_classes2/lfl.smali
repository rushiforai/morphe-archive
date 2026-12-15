.class public final synthetic Llfl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lllv;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Llfl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llfl;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Llfl;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lljl;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Llfl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llfl;->a:Ljava/lang/Object;

    iput-object p2, p0, Llfl;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 11

    .line 1
    iget v0, p0, Llfl;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Lmff;

    .line 10
    .line 11
    new-instance v5, Lmfd;

    .line 12
    .line 13
    check-cast p2, Llhc;

    .line 14
    .line 15
    invoke-direct {v5, p2}, Lmfd;-><init>(Llhc;)V

    .line 16
    .line 17
    .line 18
    iget-object p2, p0, Llfl;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p2, Lljl;

    .line 21
    .line 22
    iget-object p2, p2, Lljl;->b:Landroid/content/Context;

    .line 23
    .line 24
    invoke-virtual {p2}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    new-instance v1, Lywd;

    .line 29
    .line 30
    invoke-direct {v1, v0}, Lywd;-><init>(Landroid/content/pm/PackageManager;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Llfl;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-virtual {p2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    goto/16 :goto_2

    .line 40
    .line 41
    :pswitch_0
    check-cast p1, Lmff;

    .line 42
    .line 43
    sget v0, Lmfb;->a:I

    .line 44
    .line 45
    new-instance v0, Lmfd;

    .line 46
    .line 47
    check-cast p2, Llhc;

    .line 48
    .line 49
    invoke-direct {v0, p2}, Lmfd;-><init>(Llhc;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lmfe;

    .line 57
    .line 58
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    invoke-static {p2, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Llfl;->b:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v0, Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Llfl;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, [B

    .line 75
    .line 76
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 77
    .line 78
    .line 79
    const/16 p0, 0x14

    .line 80
    .line 81
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :pswitch_1
    check-cast p1, Lltp;

    .line 86
    .line 87
    iget-object v0, p1, Lltp;->t:Llsz;

    .line 88
    .line 89
    iget-object v4, p0, Llfl;->a:Ljava/lang/Object;

    .line 90
    .line 91
    new-instance v5, Ljava/lang/ref/WeakReference;

    .line 92
    .line 93
    check-cast v4, Llto;

    .line 94
    .line 95
    iget-object v4, v4, Llto;->l:Landroid/app/Activity;

    .line 96
    .line 97
    invoke-direct {v5, v4}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object p0, p0, Llfl;->b:Ljava/lang/Object;

    .line 101
    .line 102
    move-object v4, p0

    .line 103
    check-cast v4, Landroid/content/Intent;

    .line 104
    .line 105
    const-string v6, "EXTRA_GOOGLE_HELP"

    .line 106
    .line 107
    invoke-virtual {v4, v6}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    check-cast v4, Lcom/google/android/gms/googlehelp/GoogleHelp;

    .line 112
    .line 113
    iget v6, v4, Lcom/google/android/gms/googlehelp/GoogleHelp;->M:I

    .line 114
    .line 115
    if-eqz v6, :cond_0

    .line 116
    .line 117
    if-ne v6, v1, :cond_1

    .line 118
    .line 119
    :cond_0
    sget-object v1, Lltt;->a:Lwxm;

    .line 120
    .line 121
    monitor-enter v1

    .line 122
    :try_start_0
    new-instance v6, Ljava/util/ArrayList;

    .line 123
    .line 124
    invoke-direct {v6, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 125
    .line 126
    .line 127
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 128
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-nez v1, :cond_1

    .line 133
    .line 134
    iput-object v6, v4, Lcom/google/android/gms/googlehelp/GoogleHelp;->N:Ljava/util/List;

    .line 135
    .line 136
    :cond_1
    iget-object v1, v4, Lcom/google/android/gms/googlehelp/GoogleHelp;->R:Lppj;

    .line 137
    .line 138
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    :try_start_1
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    check-cast p1, Lltr;

    .line 146
    .line 147
    new-instance v6, Lltk;

    .line 148
    .line 149
    check-cast p0, Landroid/content/Intent;

    .line 150
    .line 151
    check-cast v0, Lltn;

    .line 152
    .line 153
    invoke-direct {v6, v0, p0, v5, v1}, Lltk;-><init>(Lltn;Landroid/content/Intent;Ljava/lang/ref/WeakReference;Lppj;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-static {p0, v4}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 161
    .line 162
    .line 163
    invoke-static {p0, v3}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 164
    .line 165
    .line 166
    invoke-static {p0, v6}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {p1, v2, p0}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 170
    .line 171
    .line 172
    goto :goto_0

    .line 173
    :catch_0
    move-exception v0

    .line 174
    move-object p0, v0

    .line 175
    const-string p1, "gH_GoogleHelpApiImpl"

    .line 176
    .line 177
    const-string v0, "Starting help failed!"

    .line 178
    .line 179
    invoke-static {p1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 180
    .line 181
    .line 182
    :goto_0
    check-cast p2, Llhc;

    .line 183
    .line 184
    invoke-virtual {p2, v3}, Llhc;->l(Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    return-void

    .line 188
    :goto_1
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 189
    throw p0

    .line 190
    :catchall_0
    move-exception v0

    .line 191
    move-object p0, v0

    .line 192
    goto :goto_1

    .line 193
    :pswitch_2
    check-cast p1, Llpr;

    .line 194
    .line 195
    iget-object v0, p0, Llfl;->a:Ljava/lang/Object;

    .line 196
    .line 197
    new-instance v1, Llpn;

    .line 198
    .line 199
    check-cast v0, Llpq;

    .line 200
    .line 201
    check-cast p2, Llhc;

    .line 202
    .line 203
    invoke-direct {v1, v0, p2}, Llpn;-><init>(Llpq;Llhc;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    check-cast p1, Llph;

    .line 211
    .line 212
    iget-object p0, p0, Llfl;->b:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast p0, Llpf;

    .line 215
    .line 216
    invoke-virtual {p1, v1, p0, v3}, Llph;->e(Llpg;Llpf;Llyr;)V

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_3
    check-cast p1, Llpr;

    .line 221
    .line 222
    iget-object v0, p0, Llfl;->a:Ljava/lang/Object;

    .line 223
    .line 224
    new-instance v1, Llpp;

    .line 225
    .line 226
    check-cast v0, Llpq;

    .line 227
    .line 228
    check-cast p2, Llhc;

    .line 229
    .line 230
    invoke-direct {v1, v0, p2}, Llpp;-><init>(Llpq;Llhc;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    check-cast p1, Llph;

    .line 238
    .line 239
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 240
    .line 241
    .line 242
    move-result-object p2

    .line 243
    invoke-static {p2, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 244
    .line 245
    .line 246
    iget-object p0, p0, Llfl;->b:Ljava/lang/Object;

    .line 247
    .line 248
    invoke-static {p2, p0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 249
    .line 250
    .line 251
    const/4 p0, 0x6

    .line 252
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :pswitch_4
    check-cast p1, Llfi;

    .line 257
    .line 258
    iget-object v0, p0, Llfl;->b:Ljava/lang/Object;

    .line 259
    .line 260
    iget-object p0, p0, Llfl;->a:Ljava/lang/Object;

    .line 261
    .line 262
    new-instance v1, Llfo;

    .line 263
    .line 264
    check-cast p0, Llfq;

    .line 265
    .line 266
    move-object v3, v0

    .line 267
    check-cast v3, Llfa;

    .line 268
    .line 269
    check-cast p2, Llhc;

    .line 270
    .line 271
    invoke-direct {v1, p0, v3, p2}, Llfo;-><init>(Llfq;Llfa;Llhc;)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    check-cast p0, Llfk;

    .line 279
    .line 280
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 281
    .line 282
    .line 283
    move-result-object p1

    .line 284
    invoke-static {p1, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 285
    .line 286
    .line 287
    invoke-static {p1, v0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {p0, v2, p1}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 291
    .line 292
    .line 293
    return-void

    .line 294
    :pswitch_5
    check-cast p1, Llej;

    .line 295
    .line 296
    iget-object v0, p0, Llfl;->b:Ljava/lang/Object;

    .line 297
    .line 298
    new-instance v2, Lleg;

    .line 299
    .line 300
    check-cast v0, Lleh;

    .line 301
    .line 302
    check-cast p2, Llhc;

    .line 303
    .line 304
    invoke-direct {v2, v0, p2}, Lleg;-><init>(Lleh;Llhc;)V

    .line 305
    .line 306
    .line 307
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 308
    .line 309
    .line 310
    move-result-object p2

    .line 311
    check-cast p2, Llek;

    .line 312
    .line 313
    iget-object p1, p1, Llmj;->a:Landroid/content/Context;

    .line 314
    .line 315
    invoke-static {p1}, Lqua;->q(Landroid/content/Context;)Lljg;

    .line 316
    .line 317
    .line 318
    move-result-object p1

    .line 319
    invoke-virtual {p2}, Lemk;->a()Landroid/os/Parcel;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    iget-object p0, p0, Llfl;->a:Ljava/lang/Object;

    .line 324
    .line 325
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 326
    .line 327
    .line 328
    invoke-static {v0, v2}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 329
    .line 330
    .line 331
    invoke-static {v0, p1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {p2, v1, v0}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 335
    .line 336
    .line 337
    return-void

    .line 338
    :pswitch_6
    check-cast p1, Llfi;

    .line 339
    .line 340
    iget-object v0, p0, Llfl;->a:Ljava/lang/Object;

    .line 341
    .line 342
    new-instance v1, Llfp;

    .line 343
    .line 344
    check-cast v0, Llfq;

    .line 345
    .line 346
    check-cast p2, Llhc;

    .line 347
    .line 348
    invoke-direct {v1, v0, p2}, Llfp;-><init>(Llfq;Llhc;)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 352
    .line 353
    .line 354
    move-result-object p1

    .line 355
    check-cast p1, Llfk;

    .line 356
    .line 357
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 358
    .line 359
    .line 360
    move-result-object p2

    .line 361
    invoke-static {p2, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 362
    .line 363
    .line 364
    iget-object p0, p0, Llfl;->b:Ljava/lang/Object;

    .line 365
    .line 366
    invoke-static {p2, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 367
    .line 368
    .line 369
    const/4 p0, 0x4

    .line 370
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 371
    .line 372
    .line 373
    return-void

    .line 374
    :goto_2
    :try_start_3
    iget-object v0, v1, Lywd;->c:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-interface {v0, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v4

    .line 380
    check-cast v4, Lvgc;

    .line 381
    .line 382
    if-nez v4, :cond_2

    .line 383
    .line 384
    new-instance v4, Lvgc;

    .line 385
    .line 386
    new-instance v6, Lhnm;

    .line 387
    .line 388
    const/16 v7, 0xe

    .line 389
    .line 390
    invoke-direct {v6, v1, p2, v7, v3}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 391
    .line 392
    .line 393
    new-instance v7, Lvfz;

    .line 394
    .line 395
    invoke-direct {v7, v6}, Lvfz;-><init>(Lwsj;)V

    .line 396
    .line 397
    .line 398
    invoke-direct {v4, v1, p2, v7}, Lvgc;-><init>(Lywd;Ljava/lang/String;Lwsj;)V

    .line 399
    .line 400
    .line 401
    invoke-interface {v0, p2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    :cond_2
    iget-object v0, v4, Lvgc;->b:Lwsj;

    .line 405
    .line 406
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    check-cast v0, Lwze;

    .line 411
    .line 412
    move-object v1, p0

    .line 413
    check-cast v1, Ljava/lang/String;

    .line 414
    .line 415
    invoke-static {v1}, Lywd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 416
    .line 417
    .line 418
    move-result-object v1

    .line 419
    invoke-virtual {v0, v1, v3}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    check-cast v0, Lvgb;

    .line 424
    .line 425
    if-eqz v0, :cond_3

    .line 426
    .line 427
    iget-object v0, v0, Lvgb;->b:Ljava/lang/Object;

    .line 428
    .line 429
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    check-cast v0, Lyqe;
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 434
    .line 435
    goto :goto_3

    .line 436
    :catch_1
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object p2

    .line 440
    const-string v0, "Error reading phenotype registration from "

    .line 441
    .line 442
    const-string v1, "PhenotypeResourceReader"

    .line 443
    .line 444
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object p2

    .line 448
    invoke-static {v1, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 449
    .line 450
    .line 451
    :cond_3
    move-object v0, v3

    .line 452
    :goto_3
    if-nez v0, :cond_4

    .line 453
    .line 454
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 455
    .line 456
    const/16 p1, 0x733f

    .line 457
    .line 458
    invoke-direct {p0, p1, v3, v3, v3}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 459
    .line 460
    .line 461
    invoke-virtual {v5, p0, v3}, Lmfd;->b(Lcom/google/android/gms/common/api/Status;Lmeh;)V

    .line 462
    .line 463
    .line 464
    goto :goto_5

    .line 465
    :cond_4
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 466
    .line 467
    .line 468
    move-result-object p1

    .line 469
    move-object v4, p1

    .line 470
    check-cast v4, Lmfe;

    .line 471
    .line 472
    iget p1, v0, Lyqe;->c:I

    .line 473
    .line 474
    const/4 p2, 0x0

    .line 475
    if-ne p1, v2, :cond_5

    .line 476
    .line 477
    iget-object p1, v0, Lyqe;->d:Ljava/lang/Object;

    .line 478
    .line 479
    check-cast p1, Ljava/lang/Integer;

    .line 480
    .line 481
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 482
    .line 483
    .line 484
    move-result p1

    .line 485
    move v7, p1

    .line 486
    goto :goto_4

    .line 487
    :cond_5
    move v7, p2

    .line 488
    :goto_4
    iget-object p1, v0, Lyqe;->i:Laaxu;

    .line 489
    .line 490
    new-array p2, p2, [Ljava/lang/String;

    .line 491
    .line 492
    invoke-interface {p1, p2}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object p1

    .line 496
    move-object v8, p1

    .line 497
    check-cast v8, [Ljava/lang/String;

    .line 498
    .line 499
    iget-object p1, v0, Lyqe;->j:Laawg;

    .line 500
    .line 501
    invoke-virtual {p1}, Laawg;->A()[B

    .line 502
    .line 503
    .line 504
    move-result-object v9

    .line 505
    move-object v6, p0

    .line 506
    check-cast v6, Ljava/lang/String;

    .line 507
    .line 508
    const/4 v10, 0x0

    .line 509
    invoke-virtual/range {v4 .. v10}, Lmfe;->e(Lmfd;Ljava/lang/String;I[Ljava/lang/String;[BLjava/lang/String;)V

    .line 510
    .line 511
    .line 512
    :goto_5
    return-void

    .line 513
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
