.class public final synthetic Lhrb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhrb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhrb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhrb;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lhrb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhrb;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhrb;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lhrb;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0xe

    .line 6
    .line 7
    const-string v3, "android.intent.action.VIEW"

    .line 8
    .line 9
    const-string v4, "JarvisPromptMoreMenuPopupView.java"

    .line 10
    .line 11
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptMoreMenuPopupView"

    .line 12
    .line 13
    const v6, 0x7f140ab4

    .line 14
    .line 15
    .line 16
    const v7, 0x7f140a65

    .line 17
    .line 18
    .line 19
    const/4 v8, 0x2

    .line 20
    const/4 v9, -0x1

    .line 21
    const/4 v10, 0x0

    .line 22
    const/4 v11, 0x1

    .line 23
    const/4 v12, 0x0

    .line 24
    packed-switch v1, :pswitch_data_0

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Lwes;

    .line 30
    .line 31
    iget-object v1, v1, Lwes;->i:Landroid/content/Context;

    .line 32
    .line 33
    const-string v2, "getContext(...)"

    .line 34
    .line 35
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const-string v2, "<this>"

    .line 39
    .line 40
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    new-instance v4, Landroid/content/Intent;

    .line 44
    .line 45
    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v4, v3}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 49
    .line 50
    .line 51
    new-instance v3, Landroid/content/ComponentName;

    .line 52
    .line 53
    sget-object v5, Ljbr;->a:Ljbr;

    .line 54
    .line 55
    sget-object v5, Ljbr;->c:Ljava/lang/String;

    .line 56
    .line 57
    const-string v6, "com.google.android.apps.pixel.creativeassistant"

    .line 58
    .line 59
    invoke-direct {v3, v6, v5}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v4, v3}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 63
    .line 64
    .line 65
    invoke-static {v1, v4}, Lpna;->c(Landroid/content/Context;Landroid/content/Intent;)Z

    .line 66
    .line 67
    .line 68
    move-result v3

    .line 69
    if-nez v3, :cond_a

    .line 70
    .line 71
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-virtual {v2, v6}, Landroid/content/pm/PackageManager;->getLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    if-nez v2, :cond_9

    .line 83
    .line 84
    goto/16 :goto_4

    .line 85
    .line 86
    :pswitch_0
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v1, Liuc;

    .line 89
    .line 90
    iget-object v1, v1, Liuc;->f:Liqf;

    .line 91
    .line 92
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast v0, Lest;

    .line 95
    .line 96
    invoke-virtual {v1, v0}, Liqf;->f(Lest;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :pswitch_1
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v1, Litw;

    .line 103
    .line 104
    iget-object v1, v1, Litw;->c:Liqf;

    .line 105
    .line 106
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v0, Lest;

    .line 109
    .line 110
    invoke-virtual {v1, v0}, Liqf;->f(Lest;)V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_2
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v1, Liqx;

    .line 117
    .line 118
    iput-object v10, v1, Liqx;->s:Ljava/lang/String;

    .line 119
    .line 120
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v0, Lrco;

    .line 123
    .line 124
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    sget-object v2, Lxtw;->o:Lxtw;

    .line 129
    .line 130
    iput-object v2, v0, Lrcm;->a:Lxtw;

    .line 131
    .line 132
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-virtual {v1, v0, v11}, Liqx;->v(Lrco;Z)V

    .line 137
    .line 138
    .line 139
    return-void

    .line 140
    :pswitch_3
    sget-object v1, Lijm;->a:[Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual/range {p1 .. p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    iget-object v6, v0, Lhrb;->a:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-interface {v6}, Lkbf;->d()Lpfg;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    new-instance v3, Lfqu;

    .line 153
    .line 154
    const/16 v4, 0x13

    .line 155
    .line 156
    invoke-direct {v3, v2, v1, v4}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    invoke-interface {v2}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast v0, Lijk;

    .line 166
    .line 167
    iget-object v4, v0, Lijk;->b:Ljava/lang/String;

    .line 168
    .line 169
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    if-ne v11, v5, :cond_0

    .line 174
    .line 175
    const-string v4, "Image from Gboard"

    .line 176
    .line 177
    :cond_0
    move-object v5, v4

    .line 178
    iget-object v4, v0, Lijk;->c:Ljava/lang/String;

    .line 179
    .line 180
    iget-object v0, v0, Lijk;->a:Landroid/net/Uri;

    .line 181
    .line 182
    move-object/from16 v17, v3

    .line 183
    .line 184
    move-object v3, v0

    .line 185
    move-object/from16 v0, v17

    .line 186
    .line 187
    invoke-static/range {v0 .. v5}, Lrfl;->a(Ljava/util/function/Function;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)I

    .line 188
    .line 189
    .line 190
    invoke-interface {v6, v12}, Lkbf;->g(Z)V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :pswitch_4
    iget-object v6, v0, Lhrb;->b:Ljava/lang/Object;

    .line 195
    .line 196
    move-object v7, v6

    .line 197
    check-cast v7, Ligk;

    .line 198
    .line 199
    invoke-virtual {v7}, Ligk;->gJ()I

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    if-le v1, v11, :cond_b

    .line 204
    .line 205
    iget-object v8, v0, Lhrb;->a:Ljava/lang/Object;

    .line 206
    .line 207
    move-object v0, v8

    .line 208
    check-cast v0, Lku;

    .line 209
    .line 210
    invoke-virtual {v0}, Lku;->b()I

    .line 211
    .line 212
    .line 213
    move-result v10

    .line 214
    if-eq v10, v9, :cond_b

    .line 215
    .line 216
    if-ltz v10, :cond_b

    .line 217
    .line 218
    iget-object v0, v7, Ligk;->j:Ljava/util/List;

    .line 219
    .line 220
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 221
    .line 222
    .line 223
    move-result v0

    .line 224
    if-ge v10, v0, :cond_b

    .line 225
    .line 226
    new-instance v0, Ljw;

    .line 227
    .line 228
    invoke-virtual/range {p1 .. p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 229
    .line 230
    .line 231
    move-result-object v1

    .line 232
    const v4, 0x7f0408b8

    .line 233
    .line 234
    .line 235
    const/4 v5, 0x0

    .line 236
    const v3, 0x800005

    .line 237
    .line 238
    .line 239
    move-object/from16 v2, p1

    .line 240
    .line 241
    invoke-direct/range {v0 .. v5}, Ljw;-><init>(Landroid/content/Context;Landroid/view/View;III)V

    .line 242
    .line 243
    .line 244
    iget-object v1, v0, Ljw;->a:Landroid/content/Context;

    .line 245
    .line 246
    new-instance v3, Len;

    .line 247
    .line 248
    invoke-direct {v3, v1}, Len;-><init>(Landroid/content/Context;)V

    .line 249
    .line 250
    .line 251
    iget-object v1, v0, Ljw;->b:Lfe;

    .line 252
    .line 253
    const v4, 0x7f100001

    .line 254
    .line 255
    .line 256
    invoke-virtual {v3, v4, v1}, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v0}, Ljw;->b()V

    .line 260
    .line 261
    .line 262
    const v3, 0x7f0b0663

    .line 263
    .line 264
    .line 265
    invoke-interface {v1, v3}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;

    .line 266
    .line 267
    .line 268
    move-result-object v3

    .line 269
    const v4, 0x7f0b0664

    .line 270
    .line 271
    .line 272
    invoke-interface {v1, v4}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;

    .line 273
    .line 274
    .line 275
    move-result-object v4

    .line 276
    const v5, 0x7f0b0661

    .line 277
    .line 278
    .line 279
    invoke-interface {v1, v5}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;

    .line 280
    .line 281
    .line 282
    move-result-object v5

    .line 283
    const v13, 0x7f0b075b

    .line 284
    .line 285
    .line 286
    invoke-interface {v1, v13}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    iget-object v13, v7, Ligk;->j:Ljava/util/List;

    .line 291
    .line 292
    invoke-interface {v13, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v13

    .line 296
    check-cast v13, Ligm;

    .line 297
    .line 298
    iget-object v13, v13, Ligm;->a:Lpho;

    .line 299
    .line 300
    invoke-interface {v13, v12}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 301
    .line 302
    .line 303
    move-result-object v13

    .line 304
    if-eqz v3, :cond_2

    .line 305
    .line 306
    if-le v10, v11, :cond_1

    .line 307
    .line 308
    move v14, v11

    .line 309
    goto :goto_0

    .line 310
    :cond_1
    move v14, v12

    .line 311
    :goto_0
    invoke-interface {v3, v14}, Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;

    .line 312
    .line 313
    .line 314
    iget-object v14, v7, Ligk;->a:Landroid/content/Context;

    .line 315
    .line 316
    new-array v15, v11, [Ljava/lang/Object;

    .line 317
    .line 318
    aput-object v13, v15, v12

    .line 319
    .line 320
    move/from16 v16, v9

    .line 321
    .line 322
    const v9, 0x7f14002b

    .line 323
    .line 324
    .line 325
    invoke-virtual {v14, v9, v15}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v9

    .line 329
    invoke-static {v3, v9}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/MenuItem;Ljava/lang/CharSequence;)Landroid/view/MenuItem;

    .line 330
    .line 331
    .line 332
    goto :goto_1

    .line 333
    :cond_2
    move/from16 v16, v9

    .line 334
    .line 335
    :goto_1
    if-eqz v4, :cond_4

    .line 336
    .line 337
    if-lez v10, :cond_3

    .line 338
    .line 339
    move v3, v11

    .line 340
    goto :goto_2

    .line 341
    :cond_3
    move v3, v12

    .line 342
    :goto_2
    invoke-interface {v4, v3}, Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;

    .line 343
    .line 344
    .line 345
    iget-object v3, v7, Ligk;->a:Landroid/content/Context;

    .line 346
    .line 347
    new-array v9, v11, [Ljava/lang/Object;

    .line 348
    .line 349
    aput-object v13, v9, v12

    .line 350
    .line 351
    const v14, 0x7f14002d

    .line 352
    .line 353
    .line 354
    invoke-virtual {v3, v14, v9}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    invoke-static {v4, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/MenuItem;Ljava/lang/CharSequence;)Landroid/view/MenuItem;

    .line 359
    .line 360
    .line 361
    :cond_4
    if-eqz v5, :cond_6

    .line 362
    .line 363
    invoke-virtual {v7}, Ligk;->gJ()I

    .line 364
    .line 365
    .line 366
    move-result v3

    .line 367
    add-int/lit8 v3, v3, -0x1

    .line 368
    .line 369
    if-ge v10, v3, :cond_5

    .line 370
    .line 371
    move v3, v11

    .line 372
    goto :goto_3

    .line 373
    :cond_5
    move v3, v12

    .line 374
    :goto_3
    invoke-interface {v5, v3}, Landroid/view/MenuItem;->setVisible(Z)Landroid/view/MenuItem;

    .line 375
    .line 376
    .line 377
    iget-object v3, v7, Ligk;->a:Landroid/content/Context;

    .line 378
    .line 379
    new-array v4, v11, [Ljava/lang/Object;

    .line 380
    .line 381
    aput-object v13, v4, v12

    .line 382
    .line 383
    const v9, 0x7f140029

    .line 384
    .line 385
    .line 386
    invoke-virtual {v3, v9, v4}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v3

    .line 390
    invoke-static {v5, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/MenuItem;Ljava/lang/CharSequence;)Landroid/view/MenuItem;

    .line 391
    .line 392
    .line 393
    :cond_6
    if-eqz v1, :cond_7

    .line 394
    .line 395
    iget-object v3, v7, Ligk;->a:Landroid/content/Context;

    .line 396
    .line 397
    new-array v4, v11, [Ljava/lang/Object;

    .line 398
    .line 399
    aput-object v13, v4, v12

    .line 400
    .line 401
    const v5, 0x7f140c06

    .line 402
    .line 403
    .line 404
    invoke-virtual {v3, v5, v4}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    move-result-object v3

    .line 408
    invoke-static {v1, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/MenuItem;Ljava/lang/CharSequence;)Landroid/view/MenuItem;

    .line 409
    .line 410
    .line 411
    :cond_7
    new-instance v1, Lvqp;

    .line 412
    .line 413
    invoke-direct {v1, v6, v8, v2}, Lvqp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 414
    .line 415
    .line 416
    iput-object v1, v0, Ljw;->d:Lvqp;

    .line 417
    .line 418
    invoke-virtual {v0}, Ljw;->a()V

    .line 419
    .line 420
    .line 421
    return-void

    .line 422
    :pswitch_5
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 423
    .line 424
    check-cast v1, Lify;

    .line 425
    .line 426
    invoke-virtual {v1, v11}, Lify;->a(Z)V

    .line 427
    .line 428
    .line 429
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 430
    .line 431
    check-cast v0, Landroid/content/Context;

    .line 432
    .line 433
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;->aM(Landroid/content/Context;)V

    .line 434
    .line 435
    .line 436
    return-void

    .line 437
    :pswitch_6
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 438
    .line 439
    check-cast v1, Lifo;

    .line 440
    .line 441
    iput v12, v1, Lifo;->f:I

    .line 442
    .line 443
    invoke-virtual {v1}, Lifo;->t()V

    .line 444
    .line 445
    .line 446
    iget-object v1, v1, Lifo;->c:Lqzm;

    .line 447
    .line 448
    const-string v2, "pref_key_language_promo_selected"

    .line 449
    .line 450
    invoke-virtual {v1, v2, v11}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 451
    .line 452
    .line 453
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast v0, Landroid/content/Context;

    .line 456
    .line 457
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;->aM(Landroid/content/Context;)V

    .line 458
    .line 459
    .line 460
    return-void

    .line 461
    :pswitch_7
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 462
    .line 463
    invoke-interface {v1, v12}, Lkbf;->g(Z)V

    .line 464
    .line 465
    .line 466
    sget-object v3, Lojw;->j:Lojw;

    .line 467
    .line 468
    sget-object v4, Lovu;->f:Lovu;

    .line 469
    .line 470
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 471
    .line 472
    .line 473
    new-instance v5, Lhiz;

    .line 474
    .line 475
    invoke-direct {v5, v1, v2}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 476
    .line 477
    .line 478
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 479
    .line 480
    check-cast v0, Lrco;

    .line 481
    .line 482
    invoke-static {v3, v0, v12, v4, v5}, Lfhf;->bF(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V

    .line 483
    .line 484
    .line 485
    return-void

    .line 486
    :pswitch_8
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 487
    .line 488
    invoke-interface {v1, v12}, Lkbf;->g(Z)V

    .line 489
    .line 490
    .line 491
    sget-object v3, Lojw;->j:Lojw;

    .line 492
    .line 493
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    new-instance v4, Lhiz;

    .line 497
    .line 498
    invoke-direct {v4, v1, v2}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 499
    .line 500
    .line 501
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 502
    .line 503
    check-cast v0, Lrco;

    .line 504
    .line 505
    invoke-static {v3, v0, v12, v10, v4}, Lfhf;->bF(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V

    .line 506
    .line 507
    .line 508
    return-void

    .line 509
    :pswitch_9
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 510
    .line 511
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast v0, Lqxi;

    .line 514
    .line 515
    check-cast v1, Landroid/view/View;

    .line 516
    .line 517
    invoke-virtual {v0, v1}, Lqxi;->e(Landroid/view/View;)V

    .line 518
    .line 519
    .line 520
    return-void

    .line 521
    :pswitch_a
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 522
    .line 523
    sget-object v2, Lhzs;->a:Lxhg;

    .line 524
    .line 525
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v2

    .line 529
    check-cast v2, Lxhd;

    .line 530
    .line 531
    const-string v3, "setupSettingsButton"

    .line 532
    .line 533
    const/16 v8, 0x115

    .line 534
    .line 535
    invoke-interface {v2, v5, v3, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    check-cast v2, Lxhd;

    .line 540
    .line 541
    const-string v3, "Settings button clicked"

    .line 542
    .line 543
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 547
    .line 548
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 549
    .line 550
    .line 551
    new-instance v0, Lrfu;

    .line 552
    .line 553
    const/16 v2, 0x24

    .line 554
    .line 555
    invoke-direct {v0, v2}, Lrfu;-><init>(I)V

    .line 556
    .line 557
    .line 558
    filled-new-array {v7, v6}, [I

    .line 559
    .line 560
    .line 561
    move-result-object v2

    .line 562
    check-cast v1, Landroid/content/Context;

    .line 563
    .line 564
    invoke-virtual {v0, v1, v2}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 565
    .line 566
    .line 567
    invoke-static {v1, v0}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 568
    .line 569
    .line 570
    return-void

    .line 571
    :pswitch_b
    sget-object v1, Lhzs;->a:Lxhg;

    .line 572
    .line 573
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 574
    .line 575
    .line 576
    move-result-object v1

    .line 577
    check-cast v1, Lxhd;

    .line 578
    .line 579
    const-string v2, "setupHelpButton"

    .line 580
    .line 581
    const/16 v6, 0x12a

    .line 582
    .line 583
    invoke-interface {v1, v5, v2, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 584
    .line 585
    .line 586
    move-result-object v1

    .line 587
    check-cast v1, Lxhd;

    .line 588
    .line 589
    const-string v2, "Help button clicked"

    .line 590
    .line 591
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 592
    .line 593
    .line 594
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 595
    .line 596
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 597
    .line 598
    .line 599
    new-instance v1, Landroid/content/Intent;

    .line 600
    .line 601
    sget-object v2, Loum;->i:Lomh;

    .line 602
    .line 603
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 604
    .line 605
    .line 606
    move-result-object v2

    .line 607
    check-cast v2, Ljava/lang/String;

    .line 608
    .line 609
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 610
    .line 611
    .line 612
    move-result-object v2

    .line 613
    invoke-direct {v1, v3, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 614
    .line 615
    .line 616
    const/high16 v2, 0x10000000

    .line 617
    .line 618
    invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 619
    .line 620
    .line 621
    new-instance v2, Lhyj;

    .line 622
    .line 623
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 624
    .line 625
    const/4 v3, 0x4

    .line 626
    invoke-direct {v2, v0, v1, v3, v10}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 627
    .line 628
    .line 629
    check-cast v0, Landroid/content/Context;

    .line 630
    .line 631
    invoke-static {v0, v1, v2}, Lpna;->e(Landroid/content/Context;Landroid/content/Intent;Ljava/lang/Runnable;)Z

    .line 632
    .line 633
    .line 634
    return-void

    .line 635
    :pswitch_c
    move/from16 v16, v9

    .line 636
    .line 637
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 638
    .line 639
    move-object v2, v1

    .line 640
    check-cast v2, Lku;

    .line 641
    .line 642
    invoke-virtual {v2}, Lku;->b()I

    .line 643
    .line 644
    .line 645
    move-result v2

    .line 646
    move/from16 v3, v16

    .line 647
    .line 648
    if-eq v2, v3, :cond_b

    .line 649
    .line 650
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 651
    .line 652
    check-cast v1, Lhyp;

    .line 653
    .line 654
    iget-object v1, v1, Lhyp;->s:Ljava/util/function/BiConsumer;

    .line 655
    .line 656
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 657
    .line 658
    .line 659
    move-result-object v2

    .line 660
    invoke-static {v1, v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 661
    .line 662
    .line 663
    return-void

    .line 664
    :pswitch_d
    iget-object v1, v0, Lhrb;->b:Ljava/lang/Object;

    .line 665
    .line 666
    sget-object v2, Lhup;->a:Lj$/time/Duration;

    .line 667
    .line 668
    const-string v2, "JARVIS_ACCESS_POINT_COOPERATIVE_MODE_TOOLTIP"

    .line 669
    .line 670
    invoke-static {v2, v11, v11}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 671
    .line 672
    .line 673
    iget-object v0, v0, Lhrb;->a:Ljava/lang/Object;

    .line 674
    .line 675
    sget-object v2, Lhxj;->s:Lhxj;

    .line 676
    .line 677
    new-array v3, v12, [Ljava/lang/Object;

    .line 678
    .line 679
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 680
    .line 681
    .line 682
    new-instance v0, Lrfu;

    .line 683
    .line 684
    const/16 v2, 0x1d

    .line 685
    .line 686
    invoke-direct {v0, v2}, Lrfu;-><init>(I)V

    .line 687
    .line 688
    .line 689
    filled-new-array {v7, v6}, [I

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    check-cast v1, Landroid/content/Context;

    .line 694
    .line 695
    invoke-virtual {v0, v1, v2}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 696
    .line 697
    .line 698
    invoke-static {v1, v0}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 699
    .line 700
    .line 701
    return-void

    .line 702
    :pswitch_e
    move-object/from16 v2, p1

    .line 703
    .line 704
    move-object v1, v2

    .line 705
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 706
    .line 707
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 708
    .line 709
    .line 710
    iget-object v2, v0, Lhrb;->a:Ljava/lang/Object;

    .line 711
    .line 712
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 713
    .line 714
    iget-boolean v3, v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 715
    .line 716
    if-eqz v3, :cond_8

    .line 717
    .line 718
    invoke-virtual {v2, v12}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 719
    .line 720
    .line 721
    :cond_8
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 722
    .line 723
    if-eqz v1, :cond_b

    .line 724
    .line 725
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 726
    .line 727
    check-cast v0, Lhsn;

    .line 728
    .line 729
    invoke-virtual {v0, v8}, Lhsn;->M(I)V

    .line 730
    .line 731
    .line 732
    iget-object v0, v0, Lhsn;->b:Landroid/content/Context;

    .line 733
    .line 734
    const-string v1, "thumb_up_toast"

    .line 735
    .line 736
    const v2, 0x7f1411df

    .line 737
    .line 738
    .line 739
    const/4 v3, -0x1

    .line 740
    invoke-static {v0, v1, v2, v3, v10}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 741
    .line 742
    .line 743
    return-void

    .line 744
    :pswitch_f
    move-object/from16 v2, p1

    .line 745
    .line 746
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 747
    .line 748
    sget-object v3, Lhrz;->e:Lhrz;

    .line 749
    .line 750
    check-cast v1, Lhsa;

    .line 751
    .line 752
    iput-object v3, v1, Lhsa;->n:Lhrz;

    .line 753
    .line 754
    invoke-virtual {v1}, Lhsa;->n()V

    .line 755
    .line 756
    .line 757
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast v0, Landroid/view/View;

    .line 760
    .line 761
    const/16 v3, 0x8

    .line 762
    .line 763
    invoke-static {v0, v3}, Lhpo;->d(Landroid/view/View;I)V

    .line 764
    .line 765
    .line 766
    iget-object v0, v1, Lhsa;->g:Lhry;

    .line 767
    .line 768
    invoke-virtual {v0, v3}, Lhry;->f(I)V

    .line 769
    .line 770
    .line 771
    invoke-virtual {v1, v12}, Lhsa;->i(Z)V

    .line 772
    .line 773
    .line 774
    invoke-static {v2}, Lfhf;->bD(Landroid/view/View;)V

    .line 775
    .line 776
    .line 777
    const v1, 0x7f140541

    .line 778
    .line 779
    .line 780
    invoke-virtual {v0, v1}, Lhry;->d(I)V

    .line 781
    .line 782
    .line 783
    invoke-virtual {v0, v12}, Lhry;->c(I)V

    .line 784
    .line 785
    .line 786
    return-void

    .line 787
    :pswitch_10
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 788
    .line 789
    move-object v2, v1

    .line 790
    check-cast v2, Lhre;

    .line 791
    .line 792
    iget-object v3, v2, Lhre;->E:Lhrf;

    .line 793
    .line 794
    iget-object v3, v3, Lhrf;->u:Lhsa;

    .line 795
    .line 796
    invoke-virtual {v3, v11}, Lhsa;->v(I)V

    .line 797
    .line 798
    .line 799
    iget-object v4, v2, Lhre;->C:Landroid/content/Context;

    .line 800
    .line 801
    const-string v5, "com.google.android.inputmethod.latin.WRITING_HELPER"

    .line 802
    .line 803
    invoke-static {v4, v12, v5}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 804
    .line 805
    .line 806
    move-result-object v5

    .line 807
    const-string v6, "writing_helper_thumb_down"

    .line 808
    .line 809
    iput-object v6, v5, Llsl;->d:Ljava/lang/String;

    .line 810
    .line 811
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 812
    .line 813
    new-instance v6, Lhrd;

    .line 814
    .line 815
    check-cast v0, Lhpq;

    .line 816
    .line 817
    invoke-direct {v6, v2, v0}, Lhrd;-><init>(Lhre;Lhpq;)V

    .line 818
    .line 819
    .line 820
    invoke-virtual {v5, v6}, Llsl;->b(Lppj;)V

    .line 821
    .line 822
    .line 823
    new-instance v0, Lhmm;

    .line 824
    .line 825
    const/16 v2, 0xb

    .line 826
    .line 827
    invoke-direct {v0, v1, v5, v2}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 828
    .line 829
    .line 830
    iget-object v1, v3, Lhsa;->J:Lpqu;

    .line 831
    .line 832
    invoke-virtual {v1, v4, v0}, Lpqu;->x(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 833
    .line 834
    .line 835
    goto :goto_5

    .line 836
    :pswitch_11
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 837
    .line 838
    check-cast v1, Lhre;

    .line 839
    .line 840
    iget-object v2, v1, Lhre;->E:Lhrf;

    .line 841
    .line 842
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 843
    .line 844
    check-cast v0, Lhpq;

    .line 845
    .line 846
    invoke-virtual {v2, v1, v0}, Lhrf;->D(Lhre;Lhpq;)V

    .line 847
    .line 848
    .line 849
    iget-object v0, v2, Lhrf;->u:Lhsa;

    .line 850
    .line 851
    invoke-virtual {v0, v8}, Lhsa;->u(I)V

    .line 852
    .line 853
    .line 854
    goto :goto_5

    .line 855
    :pswitch_12
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 856
    .line 857
    check-cast v1, Lhre;

    .line 858
    .line 859
    iget-object v2, v1, Lhre;->E:Lhrf;

    .line 860
    .line 861
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 862
    .line 863
    check-cast v0, Lhpq;

    .line 864
    .line 865
    invoke-virtual {v2, v1, v0}, Lhrf;->D(Lhre;Lhpq;)V

    .line 866
    .line 867
    .line 868
    iget-object v0, v2, Lhrf;->u:Lhsa;

    .line 869
    .line 870
    invoke-virtual {v0, v8}, Lhsa;->u(I)V

    .line 871
    .line 872
    .line 873
    goto :goto_5

    .line 874
    :pswitch_13
    move-object/from16 v2, p1

    .line 875
    .line 876
    invoke-static {v2}, Lfhf;->bD(Landroid/view/View;)V

    .line 877
    .line 878
    .line 879
    iget-object v1, v0, Lhrb;->a:Ljava/lang/Object;

    .line 880
    .line 881
    check-cast v1, Lhre;

    .line 882
    .line 883
    iget-object v2, v1, Lhre;->E:Lhrf;

    .line 884
    .line 885
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 886
    .line 887
    check-cast v0, Lhpq;

    .line 888
    .line 889
    invoke-virtual {v2, v1, v0}, Lhrf;->D(Lhre;Lhpq;)V

    .line 890
    .line 891
    .line 892
    iget-object v0, v2, Lhrf;->u:Lhsa;

    .line 893
    .line 894
    invoke-virtual {v0, v11}, Lhsa;->u(I)V

    .line 895
    .line 896
    .line 897
    goto :goto_5

    .line 898
    :cond_9
    invoke-static {v1, v2, v10}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 899
    .line 900
    .line 901
    move-result v12

    .line 902
    goto :goto_4

    .line 903
    :cond_a
    invoke-static {v1, v4, v10}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 904
    .line 905
    .line 906
    move-result v12

    .line 907
    :goto_4
    if-nez v12, :cond_b

    .line 908
    .line 909
    iget-object v0, v0, Lhrb;->b:Ljava/lang/Object;

    .line 910
    .line 911
    check-cast v0, Ljcu;

    .line 912
    .line 913
    iget-object v1, v0, Ljcu;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 914
    .line 915
    invoke-virtual {v0}, Ljcu;->a()Landroid/content/Context;

    .line 916
    .line 917
    .line 918
    move-result-object v0

    .line 919
    const v2, 0x7f140507

    .line 920
    .line 921
    .line 922
    const/16 v3, 0x1c

    .line 923
    .line 924
    invoke-static {v0, v1, v2, v10, v3}, Lkvl;->aw(Landroid/content/Context;Landroid/view/View;ILacxs;I)V

    .line 925
    .line 926
    .line 927
    :cond_b
    :goto_5
    return-void

    .line 928
    nop

    .line 929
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
