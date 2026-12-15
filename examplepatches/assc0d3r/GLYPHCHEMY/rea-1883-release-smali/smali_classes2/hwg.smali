.class public final synthetic Lhwg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhwg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhwg;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lndy;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Lhwg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhwg;->a:Ljava/lang/Object;

    iput-object p2, p0, Lhwg;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 10

    .line 1
    iget v0, p0, Lhwg;->$cid:I

    .line 2
    .line 3
    const-string v1, "onPrepare"

    .line 4
    .line 5
    const v2, 0x7f1409b0

    .line 6
    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    sget-object p1, Lqsh;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lxhd;

    .line 20
    .line 21
    const/16 p2, 0x50

    .line 22
    .line 23
    const-string v0, "OneHandedDialogModule.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/onehandeddialog/OneHandedDialogModule$1"

    .line 26
    .line 27
    invoke-interface {p1, v2, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Lxhd;

    .line 32
    .line 33
    const-string p2, "yes button pressed"

    .line 34
    .line 35
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p1, Lqsg;

    .line 41
    .line 42
    iget-object p1, p1, Lqsg;->c:Lqsh;

    .line 43
    .line 44
    invoke-virtual {p1}, Lojv;->ah()Z

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    if-nez p2, :cond_6

    .line 49
    .line 50
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-virtual {p1}, Lojv;->aj()Loki;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    check-cast p0, Lojj;

    .line 57
    .line 58
    invoke-static {p0}, Lojj;->c(Lojj;)Lojj;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    iput-object p1, p0, Lojj;->l:Ljava/lang/Object;

    .line 63
    .line 64
    invoke-virtual {p2, p0}, Loki;->O(Lojj;)V

    .line 65
    .line 66
    .line 67
    goto/16 :goto_1

    .line 68
    .line 69
    :pswitch_0
    iget-object v0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 70
    .line 71
    move-object v5, v0

    .line 72
    check-cast v5, Lpxz;

    .line 73
    .line 74
    iget-object v0, v5, Lpxz;->a:Ljava/util/concurrent/Future;

    .line 75
    .line 76
    if-eqz v0, :cond_0

    .line 77
    .line 78
    invoke-interface {v0, v3}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 79
    .line 80
    .line 81
    :cond_0
    iget-object p0, p0, Lhwg;->b:Ljava/lang/Object;

    .line 82
    .line 83
    sget-object v0, Lnqi;->b:Lnqi;

    .line 84
    .line 85
    new-instance v4, Ldt;

    .line 86
    .line 87
    move-object v8, p0

    .line 88
    check-cast v8, Lpyc;

    .line 89
    .line 90
    const/16 v9, 0x9

    .line 91
    .line 92
    move-object v6, p1

    .line 93
    move v7, p2

    .line 94
    invoke-direct/range {v4 .. v9}, Ldt;-><init>(Lpxz;Landroid/content/DialogInterface;ILpyc;I)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v0, v4}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    iput-object p0, v5, Lpxz;->a:Ljava/util/concurrent/Future;

    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_1
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p1, Lkqz;

    .line 107
    .line 108
    iget-object p2, p1, Lkqz;->a:Landroid/app/Dialog;

    .line 109
    .line 110
    invoke-static {p2}, Lkra;->c(Landroid/app/Dialog;)V

    .line 111
    .line 112
    .line 113
    sget-object p2, Lsmt;->B:Lsmt;

    .line 114
    .line 115
    iget-object p1, p1, Lkqz;->b:Lkra;

    .line 116
    .line 117
    invoke-virtual {p1, p2}, Lkra;->b(Lqic;)V

    .line 118
    .line 119
    .line 120
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Landroid/content/Context;

    .line 123
    .line 124
    invoke-static {p0, v4}, Lkqd;->a(Landroid/content/Context;Z)Lycb;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    new-instance p2, Ljap;

    .line 129
    .line 130
    const/16 v0, 0xb

    .line 131
    .line 132
    invoke-direct {p2, p1, v0}, Ljap;-><init>(Lkra;I)V

    .line 133
    .line 134
    .line 135
    sget-object p1, Lnqi;->b:Lnqi;

    .line 136
    .line 137
    invoke-static {p0, p2, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 138
    .line 139
    .line 140
    return-void

    .line 141
    :pswitch_2
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast p1, Lkqy;

    .line 144
    .line 145
    iget-object p2, p1, Lkqy;->a:Landroid/app/Dialog;

    .line 146
    .line 147
    invoke-static {p2}, Lkra;->c(Landroid/app/Dialog;)V

    .line 148
    .line 149
    .line 150
    sget-object p2, Lsmt;->A:Lsmt;

    .line 151
    .line 152
    iget-object p1, p1, Lkqy;->b:Lkra;

    .line 153
    .line 154
    invoke-virtual {p1, p2}, Lkra;->b(Lqic;)V

    .line 155
    .line 156
    .line 157
    const/4 p2, 0x0

    .line 158
    iput-object p2, p1, Lkra;->g:Landroid/app/Dialog;

    .line 159
    .line 160
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 161
    .line 162
    sget-object p2, Lnds;->a:Lndt;

    .line 163
    .line 164
    const-string v0, "ConsentDialog"

    .line 165
    .line 166
    invoke-virtual {p1, v0}, Lkra;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    check-cast p0, Landroid/content/Context;

    .line 171
    .line 172
    invoke-interface {p2, p0, p1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :pswitch_3
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast p1, Ljnm;

    .line 179
    .line 180
    iput-boolean v4, p1, Ljnm;->a:Z

    .line 181
    .line 182
    sget-object p2, Ljnn;->a:Lxhg;

    .line 183
    .line 184
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object p2

    .line 188
    check-cast p2, Lxhd;

    .line 189
    .line 190
    const/16 v0, 0x79

    .line 191
    .line 192
    const-string v2, "CameraPermissionsManager.java"

    .line 193
    .line 194
    const-string v5, "com/google/android/apps/inputmethod/libs/search/ocr/CameraPermissionsManager$1"

    .line 195
    .line 196
    invoke-interface {p2, v5, v1, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object p2

    .line 200
    check-cast p2, Lxhd;

    .line 201
    .line 202
    const-string v0, "Grant Permission button clicked and system dialog shown"

    .line 203
    .line 204
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    iget-object p1, p1, Ljnm;->c:Ljnn;

    .line 208
    .line 209
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 212
    .line 213
    invoke-virtual {p1, p0}, Ljnn;->a(Landroid/view/inputmethod/EditorInfo;)Z

    .line 214
    .line 215
    .line 216
    sget-object p0, Ljow;->o:Ljow;

    .line 217
    .line 218
    new-array p2, v4, [Ljava/lang/Object;

    .line 219
    .line 220
    sget-object v0, Ljox;->b:Ljox;

    .line 221
    .line 222
    aput-object v0, p2, v3

    .line 223
    .line 224
    iget-object p1, p1, Ljnn;->e:Lqhw;

    .line 225
    .line 226
    invoke-interface {p1, p0, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :pswitch_4
    iget-object p1, p0, Lhwg;->a:Ljava/lang/Object;

    .line 231
    .line 232
    sget-object p2, Lgyn;->p:Lgyn;

    .line 233
    .line 234
    check-cast p1, Ljnl;

    .line 235
    .line 236
    iget-object p1, p1, Ljnl;->b:Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;

    .line 237
    .line 238
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->H()I

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    new-array v1, v4, [Ljava/lang/Object;

    .line 247
    .line 248
    aput-object v0, v1, v3

    .line 249
    .line 250
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->b:Lqhw;

    .line 251
    .line 252
    invoke-interface {p1, p2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    iget-object p0, p0, Lhwg;->b:Ljava/lang/Object;

    .line 256
    .line 257
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    check-cast p0, Lozm;

    .line 262
    .line 263
    iget-object p0, p0, Lozm;->a:Ljava/lang/CharSequence;

    .line 264
    .line 265
    if-nez p0, :cond_1

    .line 266
    .line 267
    sget-object p0, Ljwv;->a:Lxhg;

    .line 268
    .line 269
    sget-object p1, Lood;->a:Lood;

    .line 270
    .line 271
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    const/16 p1, 0x19

    .line 276
    .line 277
    const-string p2, "RecentSearchDeletionNotification.java"

    .line 278
    .line 279
    const-string v0, "com/google/android/apps/inputmethod/libs/search/utils/RecentSearchDeletionNotification"

    .line 280
    .line 281
    const-string v1, "notify"

    .line 282
    .line 283
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    check-cast p0, Lxhd;

    .line 288
    .line 289
    const-string p1, "Cannot request deletion of candidate without text."

    .line 290
    .line 291
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    return-void

    .line 295
    :cond_1
    new-instance p2, Ljwv;

    .line 296
    .line 297
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object p0

    .line 301
    invoke-direct {p2, p0}, Ljwv;-><init>(Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    const-string p0, "RecentSearchDeletionNotification.notify->NotificationCenter.notify"

    .line 305
    .line 306
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 307
    .line 308
    .line 309
    :try_start_0
    invoke-virtual {p1, p2}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 310
    .line 311
    .line 312
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 313
    .line 314
    .line 315
    return-void

    .line 316
    :catchall_0
    move-exception v0

    .line 317
    move-object p0, v0

    .line 318
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 319
    .line 320
    .line 321
    throw p0

    .line 322
    :pswitch_5
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast p1, Lcgm;

    .line 325
    .line 326
    invoke-virtual {p1, v2, v3}, Lcgm;->q(IZ)V

    .line 327
    .line 328
    .line 329
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 330
    .line 331
    sget-object p1, Lxts;->d:Lxts;

    .line 332
    .line 333
    check-cast p0, Lhwp;

    .line 334
    .line 335
    invoke-virtual {p0, p1, v3}, Lhwp;->d(Lxts;Z)V

    .line 336
    .line 337
    .line 338
    return-void

    .line 339
    :pswitch_6
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 340
    .line 341
    check-cast p1, Lcgm;

    .line 342
    .line 343
    invoke-virtual {p1, v2, v4}, Lcgm;->q(IZ)V

    .line 344
    .line 345
    .line 346
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 347
    .line 348
    sget-object p1, Lxts;->c:Lxts;

    .line 349
    .line 350
    check-cast p0, Lhwp;

    .line 351
    .line 352
    invoke-virtual {p0, p1, v4}, Lhwp;->d(Lxts;Z)V

    .line 353
    .line 354
    .line 355
    return-void

    .line 356
    :pswitch_7
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 357
    .line 358
    check-cast p1, Lcgm;

    .line 359
    .line 360
    invoke-virtual {p1, v2, v3}, Lcgm;->q(IZ)V

    .line 361
    .line 362
    .line 363
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 364
    .line 365
    sget-object p1, Lxts;->d:Lxts;

    .line 366
    .line 367
    check-cast p0, Lhwh;

    .line 368
    .line 369
    invoke-virtual {p0, p1, v3}, Lhwh;->d(Lxts;Z)V

    .line 370
    .line 371
    .line 372
    return-void

    .line 373
    :pswitch_8
    iget-object p1, p0, Lhwg;->a:Ljava/lang/Object;

    .line 374
    .line 375
    check-cast p1, Lgx;

    .line 376
    .line 377
    invoke-virtual {p1}, Lgx;->getText()Landroid/text/Editable;

    .line 378
    .line 379
    .line 380
    move-result-object p1

    .line 381
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object p1

    .line 385
    iget-object p0, p0, Lhwg;->b:Ljava/lang/Object;

    .line 386
    .line 387
    move-object p2, p0

    .line 388
    check-cast p2, Lac;

    .line 389
    .line 390
    invoke-virtual {p2}, Lac;->w()Landroid/content/Context;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    if-eqz v0, :cond_7

    .line 395
    .line 396
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 397
    .line 398
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 399
    .line 400
    .line 401
    sget-object v2, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->al:Lwsg;

    .line 402
    .line 403
    invoke-virtual {v2, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 404
    .line 405
    .line 406
    move-result-object p1

    .line 407
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 408
    .line 409
    .line 410
    move-result-object p1

    .line 411
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 412
    .line 413
    .line 414
    move-result v2

    .line 415
    if-eqz v2, :cond_3

    .line 416
    .line 417
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v2

    .line 421
    check-cast v2, Ljava/lang/String;

    .line 422
    .line 423
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 424
    .line 425
    .line 426
    move-result v5

    .line 427
    const/16 v6, 0x40

    .line 428
    .line 429
    if-gt v5, v6, :cond_2

    .line 430
    .line 431
    move-object v5, p0

    .line 432
    check-cast v5, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 433
    .line 434
    iget-object v5, v5, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 435
    .line 436
    invoke-interface {v5, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 437
    .line 438
    .line 439
    move-result v5

    .line 440
    if-nez v5, :cond_2

    .line 441
    .line 442
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 443
    .line 444
    .line 445
    :cond_2
    goto :goto_0

    .line 446
    :cond_3
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 447
    .line 448
    .line 449
    move-result p1

    .line 450
    if-eqz p1, :cond_4

    .line 451
    .line 452
    const p0, 0x7f140c63

    .line 453
    .line 454
    .line 455
    invoke-virtual {p2, p0}, Lac;->S(I)Ljava/lang/String;

    .line 456
    .line 457
    .line 458
    move-result-object p0

    .line 459
    invoke-static {v0, p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aL(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 460
    .line 461
    .line 462
    goto :goto_2

    .line 463
    :cond_4
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 464
    .line 465
    .line 466
    move-result-object p1

    .line 467
    const-class p2, Lsjz;

    .line 468
    .line 469
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 470
    .line 471
    .line 472
    move-result-object p1

    .line 473
    check-cast p1, Lsjz;

    .line 474
    .line 475
    if-eqz p1, :cond_5

    .line 476
    .line 477
    sget-object p2, Lsji;->u:Lsji;

    .line 478
    .line 479
    new-instance v2, Lfdi;

    .line 480
    .line 481
    invoke-direct {v2, v1, v4}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 482
    .line 483
    .line 484
    const-class v5, Lsic;

    .line 485
    .line 486
    invoke-interface {p1, p2, v5, v2}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 487
    .line 488
    .line 489
    :cond_5
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 490
    .line 491
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 492
    .line 493
    invoke-interface {p1, v1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 494
    .line 495
    .line 496
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->an:Ljava/util/Set;

    .line 497
    .line 498
    invoke-interface {p1, v1}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 499
    .line 500
    .line 501
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aK()V

    .line 502
    .line 503
    .line 504
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 505
    .line 506
    .line 507
    move-result-object p0

    .line 508
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 509
    .line 510
    .line 511
    move-result p1

    .line 512
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 513
    .line 514
    .line 515
    move-result p2

    .line 516
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 517
    .line 518
    .line 519
    move-result-object p2

    .line 520
    new-array v1, v4, [Ljava/lang/Object;

    .line 521
    .line 522
    aput-object p2, v1, v3

    .line 523
    .line 524
    const p2, 0x7f120008

    .line 525
    .line 526
    .line 527
    invoke-virtual {p0, p2, p1, v1}, Landroid/content/res/Resources;->getQuantityString(II[Ljava/lang/Object;)Ljava/lang/String;

    .line 528
    .line 529
    .line 530
    move-result-object p0

    .line 531
    invoke-static {v0, p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aL(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 532
    .line 533
    .line 534
    goto :goto_2

    .line 535
    :pswitch_9
    iget-object p1, p0, Lhwg;->b:Ljava/lang/Object;

    .line 536
    .line 537
    check-cast p1, Lcgm;

    .line 538
    .line 539
    invoke-virtual {p1, v2, v4}, Lcgm;->q(IZ)V

    .line 540
    .line 541
    .line 542
    iget-object p0, p0, Lhwg;->a:Ljava/lang/Object;

    .line 543
    .line 544
    sget-object p1, Lxts;->c:Lxts;

    .line 545
    .line 546
    check-cast p0, Lhwh;

    .line 547
    .line 548
    invoke-virtual {p0, p1, v4}, Lhwh;->d(Lxts;Z)V

    .line 549
    .line 550
    .line 551
    goto :goto_2

    .line 552
    :cond_6
    :goto_1
    iget-object p0, p1, Lqsh;->c:Lqhw;

    .line 553
    .line 554
    sget-object p1, Lqsi;->c:Lqsi;

    .line 555
    .line 556
    new-array p2, v3, [Ljava/lang/Object;

    .line 557
    .line 558
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 559
    .line 560
    .line 561
    :cond_7
    :goto_2
    return-void

    .line 562
    nop

    .line 563
    :pswitch_data_0
    .packed-switch 0x0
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
