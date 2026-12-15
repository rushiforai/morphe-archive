.class public final synthetic Lfca;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcgj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfca;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfca;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final b(Landroidx/preference/Preference;)Z
    .locals 50

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfca;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    packed-switch v1, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lac;

    .line 13
    .line 14
    invoke-virtual {v0}, Lac;->E()Laf;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const v4, 0x7f1403b6

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v4}, Lac;->S(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v1}, Lpna;->d(Landroid/content/Context;)Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    goto/16 :goto_0

    .line 32
    .line 33
    :pswitch_0
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Lfdc;

    .line 36
    .line 37
    iget-object v0, v0, Lfdc;->a:Lqzm;

    .line 38
    .line 39
    const-string v1, "has_user_updated_jarvis_access_point_cooperative_mode_preference"

    .line 40
    .line 41
    invoke-virtual {v0, v1, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 42
    .line 43
    .line 44
    invoke-static {}, Lqht;->b()Lqhw;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    sget-object v4, Lhxj;->t:Lhxj;

    .line 49
    .line 50
    const v5, 0x7f140ab4

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0, v5, v2}, Lcgm;->x(IZ)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    new-array v3, v3, [Ljava/lang/Object;

    .line 62
    .line 63
    aput-object v0, v3, v2

    .line 64
    .line 65
    invoke-interface {v1, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    return v2

    .line 69
    :pswitch_1
    new-instance v1, Landroid/content/Intent;

    .line 70
    .line 71
    const-string v2, "com.google.android.googlequicksearchbox.action.VOICE_IME_SETTINGS"

    .line 72
    .line 73
    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const/high16 v2, 0x14000000

    .line 77
    .line 78
    invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 79
    .line 80
    .line 81
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v0, Landroid/content/Context;

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 86
    .line 87
    .line 88
    goto/16 :goto_0

    .line 89
    .line 90
    :pswitch_2
    sget-object v1, Ltli;->a:Lxhg;

    .line 91
    .line 92
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 93
    .line 94
    const-string v1, "context"

    .line 95
    .line 96
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sget-object v1, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 100
    .line 101
    new-instance v2, Ltfh;

    .line 102
    .line 103
    const/16 v4, 0xf

    .line 104
    .line 105
    invoke-direct {v2, v0, v4}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_0

    .line 112
    .line 113
    :pswitch_3
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 118
    .line 119
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 120
    .line 121
    new-instance v4, Lfhx;

    .line 122
    .line 123
    check-cast v0, Landroid/content/Context;

    .line 124
    .line 125
    invoke-direct {v4, v0, v1}, Lfhx;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 126
    .line 127
    .line 128
    iget-object v1, v4, Lfhx;->c:Lluk;

    .line 129
    .line 130
    new-instance v5, Lfht;

    .line 131
    .line 132
    invoke-direct {v5, v2}, Lfht;-><init>(I)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v1, v5}, Lluk;->i(Lbms;)Lycb;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    new-instance v5, Lfch;

    .line 140
    .line 141
    const/4 v6, 0x4

    .line 142
    invoke-direct {v5, v6}, Lfch;-><init>(I)V

    .line 143
    .line 144
    .line 145
    iget-object v4, v4, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 146
    .line 147
    invoke-static {v1, v5, v4}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 148
    .line 149
    .line 150
    const-string v1, "Cleared promo banner history in ProtoStore"

    .line 151
    .line 152
    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 157
    .line 158
    .line 159
    goto/16 :goto_0

    .line 160
    .line 161
    :pswitch_4
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 166
    .line 167
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 168
    .line 169
    new-instance v4, Lfhx;

    .line 170
    .line 171
    check-cast v0, Landroid/content/Context;

    .line 172
    .line 173
    invoke-direct {v4, v0, v1}, Lfhx;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 174
    .line 175
    .line 176
    iget-object v1, v4, Lfhx;->c:Lluk;

    .line 177
    .line 178
    new-instance v5, Lfht;

    .line 179
    .line 180
    invoke-direct {v5, v3}, Lfht;-><init>(I)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v1, v5}, Lluk;->i(Lbms;)Lycb;

    .line 184
    .line 185
    .line 186
    move-result-object v1

    .line 187
    new-instance v5, Lfch;

    .line 188
    .line 189
    const/4 v6, 0x3

    .line 190
    invoke-direct {v5, v6}, Lfch;-><init>(I)V

    .line 191
    .line 192
    .line 193
    iget-object v4, v4, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 194
    .line 195
    invoke-static {v1, v5, v4}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 196
    .line 197
    .line 198
    const-string v1, "Cleared onboarding history in ProtoStore"

    .line 199
    .line 200
    invoke-static {v0, v1, v2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    .line 205
    .line 206
    .line 207
    goto/16 :goto_0

    .line 208
    .line 209
    :pswitch_5
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast v0, Landroid/content/Context;

    .line 212
    .line 213
    invoke-static {v0}, Lfbu;->f(Landroid/content/Context;)V

    .line 214
    .line 215
    .line 216
    goto/16 :goto_0

    .line 217
    .line 218
    :pswitch_6
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v0, Landroid/content/Context;

    .line 221
    .line 222
    invoke-static {v0}, Lfbu;->d(Landroid/content/Context;)V

    .line 223
    .line 224
    .line 225
    goto/16 :goto_0

    .line 226
    .line 227
    :pswitch_7
    iget-object v0, v0, Lfca;->a:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast v0, Landroid/content/Context;

    .line 230
    .line 231
    invoke-static {v0}, Lfbu;->e(Landroid/content/Context;)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_0

    .line 235
    .line 236
    :cond_0
    invoke-virtual {v1}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 237
    .line 238
    .line 239
    move-result-object v4

    .line 240
    invoke-static {v4, v2, v3}, Lkwf;->y(Landroid/content/Context;ZZ)Llsl;

    .line 241
    .line 242
    .line 243
    move-result-object v4

    .line 244
    invoke-virtual {v4}, Llsl;->a()Llsm;

    .line 245
    .line 246
    .line 247
    move-result-object v4

    .line 248
    new-instance v5, Lcom/google/android/gms/googlehelp/GoogleHelp;

    .line 249
    .line 250
    new-instance v15, Ljava/util/ArrayList;

    .line 251
    .line 252
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 253
    .line 254
    .line 255
    new-instance v23, Ljava/util/ArrayList;

    .line 256
    .line 257
    invoke-direct/range {v23 .. v23}, Ljava/util/ArrayList;-><init>()V

    .line 258
    .line 259
    .line 260
    new-instance v26, Ljava/util/ArrayList;

    .line 261
    .line 262
    invoke-direct/range {v26 .. v26}, Ljava/util/ArrayList;-><init>()V

    .line 263
    .line 264
    .line 265
    new-instance v28, Lcom/google/android/gms/feedback/ErrorReport;

    .line 266
    .line 267
    invoke-direct/range {v28 .. v28}, Lcom/google/android/gms/feedback/ErrorReport;-><init>()V

    .line 268
    .line 269
    .line 270
    new-instance v42, Ljava/util/ArrayList;

    .line 271
    .line 272
    invoke-direct/range {v42 .. v42}, Ljava/util/ArrayList;-><init>()V

    .line 273
    .line 274
    .line 275
    new-instance v46, Ljava/util/ArrayList;

    .line 276
    .line 277
    invoke-direct/range {v46 .. v46}, Ljava/util/ArrayList;-><init>()V

    .line 278
    .line 279
    .line 280
    new-instance v49, Ljava/util/ArrayList;

    .line 281
    .line 282
    invoke-direct/range {v49 .. v49}, Ljava/util/ArrayList;-><init>()V

    .line 283
    .line 284
    .line 285
    const/16 v47, 0x0

    .line 286
    .line 287
    const/16 v48, 0x0

    .line 288
    .line 289
    const/16 v6, 0x17

    .line 290
    .line 291
    const-string v7, "android_gboard"

    .line 292
    .line 293
    const/4 v8, 0x0

    .line 294
    const/4 v9, 0x0

    .line 295
    const/4 v10, 0x0

    .line 296
    const/4 v11, 0x0

    .line 297
    const/4 v12, 0x0

    .line 298
    const/4 v13, 0x1

    .line 299
    const/4 v14, 0x1

    .line 300
    const/16 v16, 0x0

    .line 301
    .line 302
    const/16 v17, 0x0

    .line 303
    .line 304
    const/16 v18, 0x0

    .line 305
    .line 306
    const/16 v19, 0x0

    .line 307
    .line 308
    const/16 v20, 0x0

    .line 309
    .line 310
    const/16 v21, 0x0

    .line 311
    .line 312
    const/16 v22, 0x0

    .line 313
    .line 314
    const/16 v24, 0x3

    .line 315
    .line 316
    const/16 v25, 0x0

    .line 317
    .line 318
    const/16 v27, 0x0

    .line 319
    .line 320
    const/16 v29, 0x0

    .line 321
    .line 322
    const/16 v30, 0x0

    .line 323
    .line 324
    const/16 v31, 0x0

    .line 325
    .line 326
    const/16 v32, -0x1

    .line 327
    .line 328
    const/16 v33, 0x0

    .line 329
    .line 330
    const/16 v34, 0x0

    .line 331
    .line 332
    const/16 v35, 0xc8

    .line 333
    .line 334
    const/16 v36, 0x0

    .line 335
    .line 336
    const/16 v37, 0x0

    .line 337
    .line 338
    const/16 v38, 0x0

    .line 339
    .line 340
    const/16 v39, 0x0

    .line 341
    .line 342
    const/16 v40, 0x0

    .line 343
    .line 344
    const/16 v41, 0x0

    .line 345
    .line 346
    const/16 v43, 0x0

    .line 347
    .line 348
    const/16 v44, 0x0

    .line 349
    .line 350
    const/16 v45, 0x0

    .line 351
    .line 352
    invoke-direct/range {v5 .. v49}, Lcom/google/android/gms/googlehelp/GoogleHelp;-><init>(ILjava/lang/String;Landroid/accounts/Account;Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Bitmap;ZZLjava/util/List;Landroid/os/Bundle;Landroid/graphics/Bitmap;[BIILjava/lang/String;Landroid/net/Uri;Ljava/util/List;ILlsu;Ljava/util/List;ZLcom/google/android/gms/feedback/ErrorReport;Lcom/google/android/gms/googlehelp/internal/common/TogglingData;ILandroid/app/PendingIntent;IZZILjava/lang/String;ZLjava/lang/String;ZLcom/google/android/gms/googlehelp/ND4CSettings;ZLjava/util/List;Ljava/lang/String;IILjava/util/List;Ljava/lang/String;Landroid/content/Intent;Ljava/util/List;)V

    .line 353
    .line 354
    .line 355
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    iput-object v0, v5, Lcom/google/android/gms/googlehelp/GoogleHelp;->q:Landroid/net/Uri;

    .line 360
    .line 361
    invoke-virtual {v1}, Landroid/app/Activity;->getCacheDir()Ljava/io/File;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    iget-object v6, v4, Llsm;->u:Lppj;

    .line 366
    .line 367
    iput-object v6, v5, Lcom/google/android/gms/googlehelp/GoogleHelp;->R:Lppj;

    .line 368
    .line 369
    new-instance v6, Lcom/google/android/gms/feedback/ErrorReport;

    .line 370
    .line 371
    invoke-direct {v6, v4, v0}, Lcom/google/android/gms/feedback/ErrorReport;-><init>(Llsm;Ljava/io/File;)V

    .line 372
    .line 373
    .line 374
    iput-object v6, v5, Lcom/google/android/gms/googlehelp/GoogleHelp;->v:Lcom/google/android/gms/feedback/ErrorReport;

    .line 375
    .line 376
    iget-object v0, v5, Lcom/google/android/gms/googlehelp/GoogleHelp;->v:Lcom/google/android/gms/feedback/ErrorReport;

    .line 377
    .line 378
    const-string v4, "GoogleHelp"

    .line 379
    .line 380
    iput-object v4, v0, Lcom/google/android/gms/feedback/ErrorReport;->X:Ljava/lang/String;

    .line 381
    .line 382
    new-instance v0, Landroid/content/Intent;

    .line 383
    .line 384
    const-string v4, "com.google.android.gms.googlehelp.HELP"

    .line 385
    .line 386
    invoke-direct {v0, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    const-string v6, "com.google.android.gms"

    .line 390
    .line 391
    invoke-virtual {v0, v6}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    const-string v6, "EXTRA_GOOGLE_HELP"

    .line 396
    .line 397
    invoke-virtual {v0, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    new-instance v5, Lnyp;

    .line 402
    .line 403
    invoke-direct {v5, v1}, Lnyp;-><init>(Landroid/app/Activity;)V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v0}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v1

    .line 410
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 411
    .line 412
    .line 413
    move-result v1

    .line 414
    if-eqz v1, :cond_5

    .line 415
    .line 416
    invoke-virtual {v0, v6}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 417
    .line 418
    .line 419
    move-result v1

    .line 420
    if-eqz v1, :cond_5

    .line 421
    .line 422
    iget-object v1, v5, Lnyp;->a:Ljava/lang/Object;

    .line 423
    .line 424
    move-object v4, v1

    .line 425
    check-cast v4, Landroid/content/Context;

    .line 426
    .line 427
    const v7, 0xb5f608

    .line 428
    .line 429
    .line 430
    invoke-static {v4, v7}, Lliu;->b(Landroid/content/Context;I)I

    .line 431
    .line 432
    .line 433
    move-result v7

    .line 434
    if-nez v7, :cond_1

    .line 435
    .line 436
    iget-object v1, v5, Lnyp;->b:Ljava/lang/Object;

    .line 437
    .line 438
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v1

    .line 442
    check-cast v1, Llto;

    .line 443
    .line 444
    invoke-virtual {v1, v0}, Llto;->a(Landroid/content/Intent;)V

    .line 445
    .line 446
    .line 447
    goto :goto_0

    .line 448
    :cond_1
    invoke-virtual {v0, v6}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    check-cast v0, Lcom/google/android/gms/googlehelp/GoogleHelp;

    .line 453
    .line 454
    new-instance v6, Landroid/content/Intent;

    .line 455
    .line 456
    const-string v8, "android.intent.action.VIEW"

    .line 457
    .line 458
    invoke-direct {v6, v8}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 459
    .line 460
    .line 461
    iget-object v0, v0, Lcom/google/android/gms/googlehelp/GoogleHelp;->q:Landroid/net/Uri;

    .line 462
    .line 463
    invoke-virtual {v6, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 464
    .line 465
    .line 466
    move-result-object v0

    .line 467
    const/4 v6, 0x0

    .line 468
    const/4 v8, 0x7

    .line 469
    if-eq v7, v8, :cond_2

    .line 470
    .line 471
    move-object v8, v1

    .line 472
    check-cast v8, Landroid/app/Activity;

    .line 473
    .line 474
    invoke-virtual {v8}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 475
    .line 476
    .line 477
    move-result-object v8

    .line 478
    invoke-virtual {v8, v0, v2}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;

    .line 479
    .line 480
    .line 481
    move-result-object v8

    .line 482
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 483
    .line 484
    .line 485
    move-result v8

    .line 486
    if-nez v8, :cond_3

    .line 487
    .line 488
    new-instance v1, Lmbs;

    .line 489
    .line 490
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 491
    .line 492
    .line 493
    move-result-object v2

    .line 494
    invoke-direct {v1, v2}, Lmbs;-><init>(Landroid/os/Looper;)V

    .line 495
    .line 496
    .line 497
    new-instance v2, Lkru;

    .line 498
    .line 499
    const/16 v4, 0x10

    .line 500
    .line 501
    invoke-direct {v2, v5, v0, v4, v6}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 502
    .line 503
    .line 504
    invoke-virtual {v1, v2}, Lmbs;->post(Ljava/lang/Runnable;)Z

    .line 505
    .line 506
    .line 507
    goto :goto_0

    .line 508
    :cond_2
    move v7, v8

    .line 509
    :cond_3
    if-ne v7, v3, :cond_4

    .line 510
    .line 511
    invoke-static {v4}, Lliu;->e(Landroid/content/Context;)Z

    .line 512
    .line 513
    .line 514
    move-result v0

    .line 515
    if-ne v3, v0, :cond_4

    .line 516
    .line 517
    const/16 v7, 0x12

    .line 518
    .line 519
    :cond_4
    sget-object v0, Llic;->a:Llic;

    .line 520
    .line 521
    check-cast v1, Landroid/app/Activity;

    .line 522
    .line 523
    invoke-virtual {v0, v1, v7, v2, v6}, Llic;->g(Landroid/app/Activity;IILandroid/content/DialogInterface$OnCancelListener;)V

    .line 524
    .line 525
    .line 526
    :goto_0
    move v2, v3

    .line 527
    return v2

    .line 528
    :cond_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 529
    .line 530
    const-string v1, "The intent you are trying to launch is not GoogleHelp intent! This class only supports GoogleHelp intents."

    .line 531
    .line 532
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    throw v0

    .line 536
    nop

    .line 537
    :pswitch_data_0
    .packed-switch 0x0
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
