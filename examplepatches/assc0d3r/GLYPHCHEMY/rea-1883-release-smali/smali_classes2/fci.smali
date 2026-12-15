.class public final synthetic Lfci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcgd;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfci;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lfci;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 9
    iput p2, p0, Lfci;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfci;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 7

    .line 1
    iget v0, p0, Lfci;->$cid:I

    .line 2
    .line 3
    const-string v1, "onPrepare"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, -0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v6

    .line 13
    packed-switch v0, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    sget-object p1, Lqsh;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Lxhd;

    .line 23
    .line 24
    const/16 p2, 0x5b

    .line 25
    .line 26
    const-string v0, "OneHandedDialogModule.java"

    .line 27
    .line 28
    const-string v2, "com/google/android/libraries/inputmethod/onehandeddialog/OneHandedDialogModule$1"

    .line 29
    .line 30
    invoke-interface {p1, v2, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lxhd;

    .line 35
    .line 36
    const-string p2, "no button pressed"

    .line 37
    .line 38
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 42
    .line 43
    sget-object p1, Lqsi;->d:Lqsi;

    .line 44
    .line 45
    new-array p2, v4, [Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lqsg;

    .line 48
    .line 49
    iget-object p0, p0, Lqsg;->c:Lqsh;

    .line 50
    .line 51
    iget-object p0, p0, Lqsh;->c:Lqhw;

    .line 52
    .line 53
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_0
    new-instance p1, Landroid/content/Intent;

    .line 58
    .line 59
    const-string p2, "android.intent.action.VIEW"

    .line 60
    .line 61
    const-string v0, "https://support.google.com/work/android/?hl=en#topic=6151012"

    .line 62
    .line 63
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-direct {p1, p2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 68
    .line 69
    .line 70
    const/high16 p2, 0x10000000

    .line 71
    .line 72
    invoke-virtual {p1, p2}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 73
    .line 74
    .line 75
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Landroid/content/Context;

    .line 78
    .line 79
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :pswitch_1
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p0, Lkqz;

    .line 86
    .line 87
    iget-object p1, p0, Lkqz;->a:Landroid/app/Dialog;

    .line 88
    .line 89
    invoke-static {p1}, Lkra;->c(Landroid/app/Dialog;)V

    .line 90
    .line 91
    .line 92
    sget-object p1, Lsmt;->C:Lsmt;

    .line 93
    .line 94
    iget-object p0, p0, Lkqz;->b:Lkra;

    .line 95
    .line 96
    invoke-virtual {p0, p1}, Lkra;->b(Lqic;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :pswitch_2
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast p0, Lkqy;

    .line 103
    .line 104
    iget-object p1, p0, Lkqy;->a:Landroid/app/Dialog;

    .line 105
    .line 106
    invoke-static {p1}, Lkra;->c(Landroid/app/Dialog;)V

    .line 107
    .line 108
    .line 109
    sget-object p1, Lsmt;->z:Lsmt;

    .line 110
    .line 111
    iget-object p0, p0, Lkqy;->b:Lkra;

    .line 112
    .line 113
    invoke-virtual {p0, p1}, Lkra;->b(Lqic;)V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :pswitch_3
    if-ne p2, v3, :cond_9

    .line 118
    .line 119
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p1, Landroid/app/Dialog;

    .line 122
    .line 123
    invoke-virtual {p1}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    invoke-static {p1, v5}, Lljj;->e(Landroid/content/Context;Z)V

    .line 128
    .line 129
    .line 130
    check-cast p0, Lkqi;

    .line 131
    .line 132
    iget-object p0, p0, Lkqi;->a:Lljj;

    .line 133
    .line 134
    iget-object p1, p0, Lljj;->a:Ljava/lang/Object;

    .line 135
    .line 136
    if-eqz p1, :cond_0

    .line 137
    .line 138
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 139
    .line 140
    .line 141
    :cond_0
    iput-object v2, p0, Lljj;->a:Ljava/lang/Object;

    .line 142
    .line 143
    return-void

    .line 144
    :pswitch_4
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 145
    .line 146
    sget-object p1, Lkrl;->b:Lqey;

    .line 147
    .line 148
    check-cast p0, Lkqe;

    .line 149
    .line 150
    iget-object p0, p0, Lkqe;->a:Lkqf;

    .line 151
    .line 152
    iget-object p2, p0, Lkqf;->d:Lkqg;

    .line 153
    .line 154
    invoke-virtual {p2, p1}, Lkqg;->a(Lqey;)V

    .line 155
    .line 156
    .line 157
    sget-object p1, Lsmt;->h:Lsmt;

    .line 158
    .line 159
    const/4 p2, 0x3

    .line 160
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 161
    .line 162
    .line 163
    move-result-object p2

    .line 164
    new-array v0, v5, [Ljava/lang/Object;

    .line 165
    .line 166
    aput-object p2, v0, v4

    .line 167
    .line 168
    iget-object p0, p0, Lkqf;->c:Lqhw;

    .line 169
    .line 170
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    return-void

    .line 174
    :pswitch_5
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 175
    .line 176
    sget-object p1, Lkrl;->b:Lqey;

    .line 177
    .line 178
    check-cast p0, Lkqe;

    .line 179
    .line 180
    iget-object p0, p0, Lkqe;->a:Lkqf;

    .line 181
    .line 182
    iget-object p2, p0, Lkqf;->d:Lkqg;

    .line 183
    .line 184
    invoke-virtual {p2, p1}, Lkqg;->a(Lqey;)V

    .line 185
    .line 186
    .line 187
    sget-object p1, Lsmt;->h:Lsmt;

    .line 188
    .line 189
    const/4 p2, 0x2

    .line 190
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 191
    .line 192
    .line 193
    move-result-object p2

    .line 194
    new-array v0, v5, [Ljava/lang/Object;

    .line 195
    .line 196
    aput-object p2, v0, v4

    .line 197
    .line 198
    iget-object p0, p0, Lkqf;->c:Lqhw;

    .line 199
    .line 200
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_6
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 205
    .line 206
    sget-object p1, Lkrl;->b:Lqey;

    .line 207
    .line 208
    check-cast p0, Lkqe;

    .line 209
    .line 210
    iget-object p0, p0, Lkqe;->a:Lkqf;

    .line 211
    .line 212
    iget-object p2, p0, Lkqf;->d:Lkqg;

    .line 213
    .line 214
    invoke-virtual {p2, p1}, Lkqg;->c(Lqey;)V

    .line 215
    .line 216
    .line 217
    sget-object p1, Lkqf;->a:Lxhg;

    .line 218
    .line 219
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    check-cast p1, Lxhd;

    .line 224
    .line 225
    const/16 p2, 0x4c

    .line 226
    .line 227
    const-string v0, "ContactPermissionRationaleHelper.java"

    .line 228
    .line 229
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/ContactPermissionRationaleHelper$1"

    .line 230
    .line 231
    invoke-interface {p1, v2, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    check-cast p1, Lxhd;

    .line 236
    .line 237
    const-string p2, "Grant Permission button clicked and system dialog shown"

    .line 238
    .line 239
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    sget-object p1, Lsmt;->h:Lsmt;

    .line 243
    .line 244
    new-array p2, v5, [Ljava/lang/Object;

    .line 245
    .line 246
    aput-object v6, p2, v4

    .line 247
    .line 248
    iget-object p0, p0, Lkqf;->c:Lqhw;

    .line 249
    .line 250
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    return-void

    .line 254
    :pswitch_7
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 255
    .line 256
    if-eq p2, v3, :cond_1

    .line 257
    .line 258
    check-cast p0, Lkkv;

    .line 259
    .line 260
    iget-object p0, p0, Lkkv;->a:Lqhw;

    .line 261
    .line 262
    sget-object p1, Lklr;->a:Lklr;

    .line 263
    .line 264
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 265
    .line 266
    .line 267
    move-result-object p2

    .line 268
    new-array v0, v5, [Ljava/lang/Object;

    .line 269
    .line 270
    aput-object p2, v0, v4

    .line 271
    .line 272
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :cond_1
    check-cast p1, Landroid/app/Dialog;

    .line 277
    .line 278
    invoke-virtual {p1}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 279
    .line 280
    .line 281
    move-result-object p1

    .line 282
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 283
    .line 284
    .line 285
    move-result-object p1

    .line 286
    const p2, 0x7f140aa0

    .line 287
    .line 288
    .line 289
    invoke-virtual {p1, p2, v5}, Lcgm;->q(IZ)V

    .line 290
    .line 291
    .line 292
    check-cast p0, Lkkv;

    .line 293
    .line 294
    iget-object p0, p0, Lkkv;->b:Lmhr;

    .line 295
    .line 296
    iget-object p1, p0, Lmhr;->a:Ljava/lang/Object;

    .line 297
    .line 298
    if-eqz p1, :cond_2

    .line 299
    .line 300
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 301
    .line 302
    .line 303
    :cond_2
    iput-object v2, p0, Lmhr;->a:Ljava/lang/Object;

    .line 304
    .line 305
    return-void

    .line 306
    :pswitch_8
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lkhc;

    .line 309
    .line 310
    iget-object p0, p0, Lkhc;->a:Lkhe;

    .line 311
    .line 312
    iget-object p1, p0, Lkhe;->d:Lqhw;

    .line 313
    .line 314
    sget-object p2, Lrvs;->g:Lrvs;

    .line 315
    .line 316
    new-array v0, v4, [Ljava/lang/Object;

    .line 317
    .line 318
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 319
    .line 320
    .line 321
    iget-object p1, p0, Lkhe;->h:Lkih;

    .line 322
    .line 323
    invoke-virtual {p1}, Lkih;->l()Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    if-eqz p1, :cond_5

    .line 328
    .line 329
    invoke-static {p1}, Lrsp;->h(Ljava/lang/String;)Z

    .line 330
    .line 331
    .line 332
    move-result p2

    .line 333
    if-eqz p2, :cond_5

    .line 334
    .line 335
    const-string p2, "files:downloaded_theme_"

    .line 336
    .line 337
    invoke-virtual {p1, p2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 338
    .line 339
    .line 340
    move-result p2

    .line 341
    if-nez p2, :cond_5

    .line 342
    .line 343
    iget-object p2, p0, Lkhe;->b:Landroid/content/Context;

    .line 344
    .line 345
    invoke-static {p2, p1}, Lrsp;->d(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    invoke-virtual {p1}, Ljava/io/File;->delete()Z

    .line 350
    .line 351
    .line 352
    move-result p2

    .line 353
    if-eqz p2, :cond_4

    .line 354
    .line 355
    iget-object p2, p0, Lkhe;->m:Lkhk;

    .line 356
    .line 357
    invoke-virtual {p1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 358
    .line 359
    .line 360
    move-result-object p1

    .line 361
    iget-object v0, p2, Lkhk;->n:Ljava/io/File;

    .line 362
    .line 363
    if-eqz v0, :cond_3

    .line 364
    .line 365
    invoke-virtual {v0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 370
    .line 371
    .line 372
    move-result v0

    .line 373
    if-eqz v0, :cond_3

    .line 374
    .line 375
    iput-object v2, p2, Lkhk;->n:Ljava/io/File;

    .line 376
    .line 377
    :cond_3
    invoke-static {}, Lttq;->e()Z

    .line 378
    .line 379
    .line 380
    move-result v0

    .line 381
    if-eqz v0, :cond_5

    .line 382
    .line 383
    invoke-static {p1}, Lrsp;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 384
    .line 385
    .line 386
    move-result-object p1

    .line 387
    iget-object v0, p2, Lkhk;->b:Landroid/content/Context;

    .line 388
    .line 389
    invoke-static {v0, p1}, Lrsp;->f(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object p1

    .line 393
    invoke-virtual {p2, p1}, Lkhk;->l(Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    goto :goto_0

    .line 397
    :cond_4
    sget-object p2, Lkhe;->a:Lxhg;

    .line 398
    .line 399
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object p2

    .line 403
    check-cast p2, Lxhd;

    .line 404
    .line 405
    const/16 v0, 0x1ce

    .line 406
    .line 407
    const-string v1, "ThemeDetailsFragmentPeer.java"

    .line 408
    .line 409
    const-string v2, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeDetailsFragmentPeer"

    .line 410
    .line 411
    const-string v3, "onDeleteThemeConfirmed"

    .line 412
    .line 413
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 414
    .line 415
    .line 416
    move-result-object p2

    .line 417
    check-cast p2, Lxhd;

    .line 418
    .line 419
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object p1

    .line 423
    const-string v0, "Could not delete file: %s"

    .line 424
    .line 425
    invoke-interface {p2, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 426
    .line 427
    .line 428
    :cond_5
    :goto_0
    iget-object p1, p0, Lkhe;->b:Landroid/content/Context;

    .line 429
    .line 430
    iget-object p2, p0, Lkhe;->h:Lkih;

    .line 431
    .line 432
    invoke-static {p1, p2}, Lkhe;->b(Landroid/content/Context;Lkih;)Z

    .line 433
    .line 434
    .line 435
    move-result p2

    .line 436
    if-eqz p2, :cond_6

    .line 437
    .line 438
    iget-object p2, p0, Lkhe;->c:Lqzm;

    .line 439
    .line 440
    const v0, 0x7f1409ff

    .line 441
    .line 442
    .line 443
    invoke-virtual {p2, v0}, Lcgm;->v(I)V

    .line 444
    .line 445
    .line 446
    :cond_6
    iget-object p2, p0, Lkhe;->h:Lkih;

    .line 447
    .line 448
    new-instance v0, Ljava/util/ArrayList;

    .line 449
    .line 450
    invoke-static {p1, v5}, Lkib;->a(Landroid/content/Context;Z)Ljava/util/List;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 455
    .line 456
    .line 457
    invoke-interface {v0, p2}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 458
    .line 459
    .line 460
    move-result p2

    .line 461
    if-eqz p2, :cond_7

    .line 462
    .line 463
    invoke-static {p1, v0}, Lkib;->c(Landroid/content/Context;Ljava/util/List;)V

    .line 464
    .line 465
    .line 466
    :cond_7
    iget-object p1, p0, Lkhe;->m:Lkhk;

    .line 467
    .line 468
    invoke-virtual {p1}, Lkhk;->n()V

    .line 469
    .line 470
    .line 471
    iget-object p0, p0, Lkhe;->n:Lnyp;

    .line 472
    .line 473
    invoke-virtual {p0}, Lnyp;->w()V

    .line 474
    .line 475
    .line 476
    return-void

    .line 477
    :pswitch_9
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 478
    .line 479
    check-cast p0, Ljxx;

    .line 480
    .line 481
    iget-object p1, p0, Ljxx;->a:Landroid/app/Dialog;

    .line 482
    .line 483
    invoke-static {p1}, Ljxy;->c(Landroid/app/Dialog;)V

    .line 484
    .line 485
    .line 486
    iget-object p0, p0, Ljxx;->b:Ljxy;

    .line 487
    .line 488
    invoke-virtual {p0}, Ljxy;->a()V

    .line 489
    .line 490
    .line 491
    return-void

    .line 492
    :pswitch_a
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 493
    .line 494
    check-cast p0, Ljxx;

    .line 495
    .line 496
    iget-object p1, p0, Ljxx;->a:Landroid/app/Dialog;

    .line 497
    .line 498
    invoke-static {p1}, Ljxy;->c(Landroid/app/Dialog;)V

    .line 499
    .line 500
    .line 501
    iget-object p0, p0, Ljxx;->b:Ljxy;

    .line 502
    .line 503
    invoke-virtual {p0}, Ljxy;->b()V

    .line 504
    .line 505
    .line 506
    return-void

    .line 507
    :pswitch_b
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 508
    .line 509
    sget-object p1, Lxvb;->d:Lxvb;

    .line 510
    .line 511
    check-cast p0, Ljxt;

    .line 512
    .line 513
    iget-object p0, p0, Ljxt;->a:Ljxu;

    .line 514
    .line 515
    invoke-virtual {p0, p1}, Ljxu;->a(Lxvb;)V

    .line 516
    .line 517
    .line 518
    return-void

    .line 519
    :pswitch_c
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast p0, Ljxt;

    .line 522
    .line 523
    iget-object p0, p0, Ljxt;->a:Ljxu;

    .line 524
    .line 525
    iget-object p1, p0, Ljxu;->b:Ljxm;

    .line 526
    .line 527
    if-eqz p1, :cond_9

    .line 528
    .line 529
    iget-object p0, p0, Ljxu;->a:Ljxi;

    .line 530
    .line 531
    sget-object p2, Lxvc;->d:Lxvc;

    .line 532
    .line 533
    invoke-virtual {p0, p1, p2}, Ljxi;->c(Ljxm;Lxvc;)V

    .line 534
    .line 535
    .line 536
    return-void

    .line 537
    :pswitch_d
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 538
    .line 539
    sget-object p1, Lgyn;->q:Lgyn;

    .line 540
    .line 541
    check-cast p0, Ljnl;

    .line 542
    .line 543
    iget-object p0, p0, Ljnl;->b:Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;

    .line 544
    .line 545
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->H()I

    .line 546
    .line 547
    .line 548
    move-result p2

    .line 549
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 550
    .line 551
    .line 552
    move-result-object p2

    .line 553
    new-array v0, v5, [Ljava/lang/Object;

    .line 554
    .line 555
    aput-object p2, v0, v4

    .line 556
    .line 557
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->b:Lqhw;

    .line 558
    .line 559
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 560
    .line 561
    .line 562
    return-void

    .line 563
    :pswitch_e
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 564
    .line 565
    sget-object p1, Lxts;->d:Lxts;

    .line 566
    .line 567
    check-cast p0, Lhwj;

    .line 568
    .line 569
    invoke-virtual {p0, p1, v4}, Lhwj;->d(Lxts;Z)V

    .line 570
    .line 571
    .line 572
    return-void

    .line 573
    :pswitch_f
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 574
    .line 575
    sget-object p1, Lxts;->c:Lxts;

    .line 576
    .line 577
    check-cast p0, Lhwj;

    .line 578
    .line 579
    invoke-virtual {p0, p1, v5}, Lhwj;->d(Lxts;Z)V

    .line 580
    .line 581
    .line 582
    return-void

    .line 583
    :pswitch_10
    sget-object p1, Lhjq;->c:Lhjq;

    .line 584
    .line 585
    new-array p2, v5, [Ljava/lang/Object;

    .line 586
    .line 587
    aput-object v6, p2, v4

    .line 588
    .line 589
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 590
    .line 591
    check-cast p0, Lhjn;

    .line 592
    .line 593
    iget-object p0, p0, Lhjn;->a:Lhjo;

    .line 594
    .line 595
    iget-object p0, p0, Lhjo;->c:Lqhw;

    .line 596
    .line 597
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    return-void

    .line 601
    :pswitch_11
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 602
    .line 603
    check-cast p0, Lfdj;

    .line 604
    .line 605
    iget-object p0, p0, Lfdj;->a:Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 606
    .line 607
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 608
    .line 609
    .line 610
    move-result-object p1

    .line 611
    if-eqz p1, :cond_9

    .line 612
    .line 613
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ap:Ljava/util/Set;

    .line 614
    .line 615
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 616
    .line 617
    .line 618
    move-result v0

    .line 619
    if-nez v0, :cond_9

    .line 620
    .line 621
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 622
    .line 623
    invoke-direct {v0, p2}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 624
    .line 625
    .line 626
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 627
    .line 628
    .line 629
    move-result-object p1

    .line 630
    const-class v1, Lsjz;

    .line 631
    .line 632
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 633
    .line 634
    .line 635
    move-result-object p1

    .line 636
    check-cast p1, Lsjz;

    .line 637
    .line 638
    if-eqz p1, :cond_8

    .line 639
    .line 640
    sget-object v1, Lsji;->u:Lsji;

    .line 641
    .line 642
    new-instance v2, Lfdi;

    .line 643
    .line 644
    invoke-direct {v2, v0, v4}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 645
    .line 646
    .line 647
    const-class v3, Lsic;

    .line 648
    .line 649
    invoke-interface {p1, v1, v3, v2}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 650
    .line 651
    .line 652
    :cond_8
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 653
    .line 654
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 655
    .line 656
    .line 657
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->an:Ljava/util/Set;

    .line 658
    .line 659
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 660
    .line 661
    .line 662
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aq:Ljava/util/Set;

    .line 663
    .line 664
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 665
    .line 666
    .line 667
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 668
    .line 669
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 670
    .line 671
    .line 672
    invoke-interface {p2}, Ljava/util/Set;->clear()V

    .line 673
    .line 674
    .line 675
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aK()V

    .line 676
    .line 677
    .line 678
    goto :goto_1

    .line 679
    :pswitch_12
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 680
    .line 681
    move-object v0, p0

    .line 682
    check-cast v0, Lcgd;

    .line 683
    .line 684
    iput p2, v0, Lcgd;->ai:I

    .line 685
    .line 686
    check-cast p0, Lcgn;

    .line 687
    .line 688
    iput v3, p0, Lcgn;->am:I

    .line 689
    .line 690
    invoke-interface {p1}, Landroid/content/DialogInterface;->dismiss()V

    .line 691
    .line 692
    .line 693
    goto :goto_1

    .line 694
    :pswitch_13
    iget-object p0, p0, Lfci;->a:Ljava/lang/Object;

    .line 695
    .line 696
    check-cast p0, Lfcj;

    .line 697
    .line 698
    iget-object p0, p0, Lfcj;->a:Lcom/google/android/apps/inputmethod/latin/preference/JetsonVoiceSettingsFragment;

    .line 699
    .line 700
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 701
    .line 702
    .line 703
    move-result-object p0

    .line 704
    if-eqz p0, :cond_9

    .line 705
    .line 706
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 707
    .line 708
    .line 709
    move-result-object p0

    .line 710
    const-class p1, Lsjz;

    .line 711
    .line 712
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 713
    .line 714
    .line 715
    move-result-object p0

    .line 716
    check-cast p0, Lsjz;

    .line 717
    .line 718
    if-eqz p0, :cond_9

    .line 719
    .line 720
    sget-object p1, Lsji;->u:Lsji;

    .line 721
    .line 722
    new-instance p2, Lfch;

    .line 723
    .line 724
    invoke-direct {p2, v4}, Lfch;-><init>(I)V

    .line 725
    .line 726
    .line 727
    const-class v0, Lsic;

    .line 728
    .line 729
    invoke-interface {p0, p1, v0, p2}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 730
    .line 731
    .line 732
    :cond_9
    :goto_1
    return-void

    .line 733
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
