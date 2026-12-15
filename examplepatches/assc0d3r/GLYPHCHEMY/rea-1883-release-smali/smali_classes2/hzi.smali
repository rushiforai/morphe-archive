.class public final synthetic Lhzi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhzi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhzi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lhzi;->$cid:I

    .line 4
    .line 5
    const-string v3, "NewLanguageBanner.java"

    .line 6
    .line 7
    const-string v4, "updateBannerView"

    .line 8
    .line 9
    const-string v5, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 10
    .line 11
    const/4 v6, -0x1

    .line 12
    const/4 v7, 0x0

    .line 13
    const/4 v8, 0x1

    .line 14
    const/4 v9, 0x0

    .line 15
    packed-switch v1, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Lium;

    .line 21
    .line 22
    iget-object v1, v0, Lium;->h:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 23
    .line 24
    if-eqz v1, :cond_15

    .line 25
    .line 26
    invoke-virtual {v1, v9}, Lcql;->l(I)V

    .line 27
    .line 28
    .line 29
    sget-boolean v1, Lmqs;->a:Z

    .line 30
    .line 31
    if-eqz v1, :cond_14

    .line 32
    .line 33
    iget-object v1, v0, Lium;->i:Landroid/view/View;

    .line 34
    .line 35
    if-eqz v1, :cond_15

    .line 36
    .line 37
    iget-object v0, v0, Lium;->o:Loki;

    .line 38
    .line 39
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const v2, 0x7f140526

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v1, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_0
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Lium;

    .line 57
    .line 58
    iget-object v1, v0, Lium;->h:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 59
    .line 60
    if-eqz v1, :cond_15

    .line 61
    .line 62
    invoke-virtual {v1, v8}, Lcql;->l(I)V

    .line 63
    .line 64
    .line 65
    sget-boolean v1, Lmqs;->a:Z

    .line 66
    .line 67
    if-eqz v1, :cond_0

    .line 68
    .line 69
    iget-object v1, v0, Lium;->i:Landroid/view/View;

    .line 70
    .line 71
    if-eqz v1, :cond_15

    .line 72
    .line 73
    iget-object v0, v0, Lium;->o:Loki;

    .line 74
    .line 75
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    const v2, 0x7f140525

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-virtual {v1, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    :cond_0
    iget-object v0, v0, Lium;->k:Lmrd;

    .line 91
    .line 92
    const v1, 0x7f140529

    .line 93
    .line 94
    .line 95
    new-array v2, v9, [Ljava/lang/Object;

    .line 96
    .line 97
    invoke-interface {v0, v1, v2}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :pswitch_1
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 102
    .line 103
    move-object v1, v0

    .line 104
    check-cast v1, Lium;

    .line 105
    .line 106
    iget-object v2, v1, Lium;->q:Lqzm;

    .line 107
    .line 108
    const-string v3, "should_show_ja_setup_flow_again"

    .line 109
    .line 110
    invoke-virtual {v2, v3, v9}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 111
    .line 112
    .line 113
    check-cast v0, Lqxi;

    .line 114
    .line 115
    invoke-virtual {v0}, Lqxi;->l()V

    .line 116
    .line 117
    .line 118
    sget-boolean v0, Lmqs;->a:Z

    .line 119
    .line 120
    if-nez v0, :cond_1

    .line 121
    .line 122
    iget-object v0, v1, Lium;->k:Lmrd;

    .line 123
    .line 124
    const v2, 0x7f14052c

    .line 125
    .line 126
    .line 127
    new-array v3, v9, [Ljava/lang/Object;

    .line 128
    .line 129
    invoke-interface {v0, v2, v3}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    const v2, 0x7f14052d

    .line 133
    .line 134
    .line 135
    invoke-interface {v0, v2}, Lmrd;->a(I)Lycb;

    .line 136
    .line 137
    .line 138
    :cond_1
    iget-object v0, v1, Lium;->n:Lqhw;

    .line 139
    .line 140
    sget-object v1, Liun;->a:Liun;

    .line 141
    .line 142
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    new-array v3, v8, [Ljava/lang/Object;

    .line 147
    .line 148
    aput-object v2, v3, v9

    .line 149
    .line 150
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :pswitch_2
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v0, Ldc;

    .line 157
    .line 158
    invoke-virtual {v0}, Ldc;->dismiss()V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :pswitch_3
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 163
    .line 164
    move-object v1, v0

    .line 165
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;

    .line 166
    .line 167
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;->i:Ljava/util/Set;

    .line 168
    .line 169
    invoke-interface {v2}, Ljava/util/Set;->clear()V

    .line 170
    .line 171
    .line 172
    check-cast v0, Landroidx/preference/Preference;

    .line 173
    .line 174
    iget-object v0, v0, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 175
    .line 176
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;->i:Ljava/util/Set;

    .line 177
    .line 178
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;->g:Landroid/widget/ArrayAdapter;

    .line 179
    .line 180
    invoke-static {v3, v2, v0}, Ligj;->e(Landroid/widget/ArrayAdapter;Ljava/util/Set;Landroid/content/Context;)V

    .line 181
    .line 182
    .line 183
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;->h:Landroid/widget/Button;

    .line 184
    .line 185
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/MorseKeyComboPreference;->al()Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    invoke-virtual {v0, v1}, Landroid/widget/Button;->setEnabled(Z)V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :pswitch_4
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 196
    .line 197
    invoke-virtual {v0, v9}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aQ(I)V

    .line 198
    .line 199
    .line 200
    return-void

    .line 201
    :pswitch_5
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 202
    .line 203
    move-object v1, v0

    .line 204
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 205
    .line 206
    iget-boolean v3, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aw:Z

    .line 207
    .line 208
    if-eqz v3, :cond_15

    .line 209
    .line 210
    iget-boolean v3, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->an:Z

    .line 211
    .line 212
    if-eqz v3, :cond_2

    .line 213
    .line 214
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 215
    .line 216
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aM()Ljava/util/Collection;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    invoke-interface {v3, v5}, Lphq;->k(Ljava/util/Collection;)V

    .line 221
    .line 222
    .line 223
    const/16 p0, 0x7

    .line 224
    .line 225
    const/16 v18, 0x2

    .line 226
    .line 227
    goto/16 :goto_3

    .line 228
    .line 229
    :cond_2
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 230
    .line 231
    iget-object v5, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 232
    .line 233
    new-instance v10, Ljava/util/ArrayList;

    .line 234
    .line 235
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aM()Ljava/util/Collection;

    .line 236
    .line 237
    .line 238
    move-result-object v11

    .line 239
    invoke-direct {v10, v11}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 240
    .line 241
    .line 242
    check-cast v3, Lpiq;

    .line 243
    .line 244
    iget-boolean v11, v3, Lpiq;->u:Z

    .line 245
    .line 246
    if-eqz v11, :cond_e

    .line 247
    .line 248
    new-instance v11, Lazq;

    .line 249
    .line 250
    invoke-direct {v11, v9}, Lazq;-><init>(I)V

    .line 251
    .line 252
    .line 253
    new-instance v12, Ljava/util/ArrayList;

    .line 254
    .line 255
    invoke-static {}, Lphn;->a()Lwyx;

    .line 256
    .line 257
    .line 258
    move-result-object v13

    .line 259
    invoke-direct {v12, v13}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v12}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 263
    .line 264
    .line 265
    move-result-object v13

    .line 266
    invoke-static {}, Laakf;->l()Lpho;

    .line 267
    .line 268
    .line 269
    move-result-object v14

    .line 270
    move v15, v9

    .line 271
    move/from16 v16, v15

    .line 272
    .line 273
    :goto_0
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 274
    .line 275
    .line 276
    move-result v17

    .line 277
    if-eqz v17, :cond_5

    .line 278
    .line 279
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v17

    .line 283
    move-object/from16 v2, v17

    .line 284
    .line 285
    check-cast v2, Lpho;

    .line 286
    .line 287
    invoke-interface {v2}, Lpho;->i()Lskw;

    .line 288
    .line 289
    .line 290
    move-result-object v4

    .line 291
    invoke-virtual {v4, v5}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 292
    .line 293
    .line 294
    move-result v4

    .line 295
    if-eqz v4, :cond_4

    .line 296
    .line 297
    invoke-interface {v10, v2}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    move-result v4

    .line 301
    if-eqz v4, :cond_3

    .line 302
    .line 303
    invoke-interface {v2}, Lpho;->q()Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    invoke-virtual {v11, v2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 308
    .line 309
    .line 310
    goto :goto_1

    .line 311
    :cond_3
    invoke-virtual {v2, v14}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 312
    .line 313
    .line 314
    move-result v2

    .line 315
    or-int/2addr v15, v2

    .line 316
    invoke-interface {v13}, Ljava/util/Iterator;->remove()V

    .line 317
    .line 318
    .line 319
    move/from16 v16, v8

    .line 320
    .line 321
    :cond_4
    :goto_1
    goto :goto_0

    .line 322
    :cond_5
    const/16 p0, 0x7

    .line 323
    .line 324
    const/16 v18, 0x2

    .line 325
    .line 326
    invoke-interface {v10}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 331
    .line 332
    .line 333
    move-result v4

    .line 334
    if-eqz v4, :cond_7

    .line 335
    .line 336
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    check-cast v4, Lpho;

    .line 341
    .line 342
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v5

    .line 346
    invoke-virtual {v11, v5}, Lazq;->add(Ljava/lang/Object;)Z

    .line 347
    .line 348
    .line 349
    move-result v5

    .line 350
    if-eqz v5, :cond_6

    .line 351
    .line 352
    invoke-virtual {v12, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move/from16 v16, v8

    .line 356
    .line 357
    :cond_6
    goto :goto_2

    .line 358
    :cond_7
    if-eqz v16, :cond_8

    .line 359
    .line 360
    invoke-virtual {v3}, Lpiq;->ag()V

    .line 361
    .line 362
    .line 363
    invoke-static {v12}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 364
    .line 365
    .line 366
    move-result-object v2

    .line 367
    invoke-virtual {v3, v2, v8}, Lpiq;->R(Lwyx;Z)V

    .line 368
    .line 369
    .line 370
    :cond_8
    if-eqz v15, :cond_9

    .line 371
    .line 372
    invoke-virtual {v12, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v2

    .line 376
    check-cast v2, Lpho;

    .line 377
    .line 378
    sget-object v4, Lpib;->a:Lpib;

    .line 379
    .line 380
    invoke-virtual {v3, v2, v4, v7, v8}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 381
    .line 382
    .line 383
    :cond_9
    invoke-static/range {p0 .. p0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aR(I)V

    .line 384
    .line 385
    .line 386
    :goto_3
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->as:Ljava/util/List;

    .line 387
    .line 388
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 389
    .line 390
    .line 391
    move-result-object v2

    .line 392
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 393
    .line 394
    .line 395
    move-result v3

    .line 396
    if-eqz v3, :cond_c

    .line 397
    .line 398
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v3

    .line 402
    check-cast v3, Ligq;

    .line 403
    .line 404
    iget-boolean v4, v3, Ligq;->c:Z

    .line 405
    .line 406
    if-eqz v4, :cond_b

    .line 407
    .line 408
    move-object v4, v0

    .line 409
    check-cast v4, Lac;

    .line 410
    .line 411
    invoke-virtual {v4}, Lac;->x()Landroid/content/Context;

    .line 412
    .line 413
    .line 414
    move-result-object v5

    .line 415
    iget-object v3, v3, Ligq;->a:Lpho;

    .line 416
    .line 417
    invoke-virtual {v4}, Lac;->E()Laf;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    invoke-virtual {v4}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 422
    .line 423
    .line 424
    move-result-object v4

    .line 425
    const-string v7, "entry"

    .line 426
    .line 427
    invoke-virtual {v4, v7, v6}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 428
    .line 429
    .line 430
    move-result v4

    .line 431
    const/16 v7, 0x16

    .line 432
    .line 433
    if-eq v4, v7, :cond_a

    .line 434
    .line 435
    move/from16 v4, v18

    .line 436
    .line 437
    goto :goto_5

    .line 438
    :cond_a
    move/from16 v4, p0

    .line 439
    .line 440
    :goto_5
    invoke-static {v5, v3, v4}, Lpjh;->d(Landroid/content/Context;Lpho;I)V

    .line 441
    .line 442
    .line 443
    :cond_b
    goto :goto_4

    .line 444
    :cond_c
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aS()V

    .line 445
    .line 446
    .line 447
    sget-boolean v2, Lmqs;->a:Z

    .line 448
    .line 449
    if-nez v2, :cond_d

    .line 450
    .line 451
    check-cast v0, Lac;

    .line 452
    .line 453
    invoke-virtual {v0}, Lac;->x()Landroid/content/Context;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    invoke-static {v0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    const v2, 0x7f140c08

    .line 462
    .line 463
    .line 464
    new-array v3, v9, [Ljava/lang/Object;

    .line 465
    .line 466
    invoke-virtual {v0, v2, v3}, Lmrb;->g(I[Ljava/lang/Object;)V

    .line 467
    .line 468
    .line 469
    :cond_d
    invoke-virtual {v1, v6}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aQ(I)V

    .line 470
    .line 471
    .line 472
    return-void

    .line 473
    :cond_e
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 474
    .line 475
    const-string v1, "changeEnabledInputMethodEntries is called before initialized"

    .line 476
    .line 477
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    throw v0

    .line 481
    :pswitch_6
    const/16 v18, 0x2

    .line 482
    .line 483
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 484
    .line 485
    move-object v1, v0

    .line 486
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;

    .line 487
    .line 488
    iget-boolean v2, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;->al:Z

    .line 489
    .line 490
    if-nez v2, :cond_f

    .line 491
    .line 492
    iput-boolean v8, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;->al:Z

    .line 493
    .line 494
    move-object v1, v0

    .line 495
    check-cast v1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 496
    .line 497
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aZ()Lney;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    const-class v2, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 502
    .line 503
    invoke-virtual {v2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 504
    .line 505
    .line 506
    move-result-object v2

    .line 507
    check-cast v0, Lac;

    .line 508
    .line 509
    invoke-virtual {v0}, Lac;->E()Laf;

    .line 510
    .line 511
    .line 512
    move-result-object v3

    .line 513
    invoke-virtual {v3}, Laf;->getIntent()Landroid/content/Intent;

    .line 514
    .line 515
    .line 516
    move-result-object v3

    .line 517
    invoke-virtual {v3}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 518
    .line 519
    .line 520
    move-result-object v3

    .line 521
    invoke-interface {v1, v2, v3, v0}, Lney;->S(Ljava/lang/String;Landroid/os/Bundle;Lac;)V

    .line 522
    .line 523
    .line 524
    :cond_f
    invoke-static/range {v18 .. v18}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSettingFragment;->aJ(I)V

    .line 525
    .line 526
    .line 527
    return-void

    .line 528
    :pswitch_7
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 529
    .line 530
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 531
    .line 532
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aL()V

    .line 533
    .line 534
    .line 535
    return-void

    .line 536
    :pswitch_8
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast v0, Lify;

    .line 539
    .line 540
    invoke-virtual {v0, v8}, Lify;->a(Z)V

    .line 541
    .line 542
    .line 543
    sget-object v0, Lify;->a:Lxhg;

    .line 544
    .line 545
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    check-cast v0, Lxhd;

    .line 550
    .line 551
    const/16 v1, 0xca

    .line 552
    .line 553
    invoke-interface {v0, v5, v4, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Lxhd;

    .line 558
    .line 559
    const-string v1, "Close button clicked, dismiss and clear banner."

    .line 560
    .line 561
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    return-void

    .line 565
    :pswitch_9
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast v0, Lify;

    .line 568
    .line 569
    invoke-virtual {v0, v8}, Lify;->a(Z)V

    .line 570
    .line 571
    .line 572
    sget-object v0, Lify;->a:Lxhg;

    .line 573
    .line 574
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 575
    .line 576
    .line 577
    move-result-object v0

    .line 578
    check-cast v0, Lxhd;

    .line 579
    .line 580
    const/16 v1, 0xbf

    .line 581
    .line 582
    invoke-interface {v0, v5, v4, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    check-cast v0, Lxhd;

    .line 587
    .line 588
    const-string v1, "Ok button clicked, dismiss and clear banner."

    .line 589
    .line 590
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 591
    .line 592
    .line 593
    return-void

    .line 594
    :pswitch_a
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 595
    .line 596
    check-cast v0, Libl;

    .line 597
    .line 598
    iget-object v1, v0, Libl;->c:Landroid/widget/Switch;

    .line 599
    .line 600
    if-nez v1, :cond_10

    .line 601
    .line 602
    sget-object v0, Libl;->a:Lxhg;

    .line 603
    .line 604
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    check-cast v0, Lxhd;

    .line 609
    .line 610
    const/16 v1, 0x9b

    .line 611
    .line 612
    const-string v2, "PersonalizationDebugController.java"

    .line 613
    .line 614
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/PersonalizationDebugController"

    .line 615
    .line 616
    const-string v4, "onPersonalizationIconClicked"

    .line 617
    .line 618
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 619
    .line 620
    .line 621
    move-result-object v0

    .line 622
    check-cast v0, Lxhd;

    .line 623
    .line 624
    const-string v1, "personalizationToggle is null when PersonalizationIcon icon is clicked."

    .line 625
    .line 626
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 627
    .line 628
    .line 629
    return-void

    .line 630
    :cond_10
    iget-boolean v1, v0, Libl;->e:Z

    .line 631
    .line 632
    const-string v2, "p13n_button_toast_tag"

    .line 633
    .line 634
    if-nez v1, :cond_11

    .line 635
    .line 636
    iget-object v0, v0, Libl;->b:Landroid/content/Context;

    .line 637
    .line 638
    const v1, 0x7f140550

    .line 639
    .line 640
    .line 641
    invoke-static {v0, v2, v1, v6, v7}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 642
    .line 643
    .line 644
    return-void

    .line 645
    :cond_11
    iget-object v0, v0, Libl;->b:Landroid/content/Context;

    .line 646
    .line 647
    const v1, 0x7f140569

    .line 648
    .line 649
    .line 650
    invoke-static {v0, v2, v1, v6, v7}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 651
    .line 652
    .line 653
    return-void

    .line 654
    :pswitch_b
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 655
    .line 656
    check-cast v0, Liaq;

    .line 657
    .line 658
    invoke-virtual {v0, v8}, Liaq;->G(Z)V

    .line 659
    .line 660
    .line 661
    return-void

    .line 662
    :pswitch_c
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 663
    .line 664
    check-cast v0, Liaq;

    .line 665
    .line 666
    invoke-virtual {v0, v8}, Liaq;->t(Z)V

    .line 667
    .line 668
    .line 669
    return-void

    .line 670
    :pswitch_d
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 671
    .line 672
    check-cast v0, Liaq;

    .line 673
    .line 674
    const-string v1, ""

    .line 675
    .line 676
    invoke-virtual {v0, v1}, Liaq;->m(Ljava/lang/String;)V

    .line 677
    .line 678
    .line 679
    invoke-virtual {v0}, Liaq;->j()V

    .line 680
    .line 681
    .line 682
    invoke-static/range {p1 .. p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 683
    .line 684
    .line 685
    const/16 v1, -0x2714

    .line 686
    .line 687
    sget-object v2, Lqge;->b:Lqge;

    .line 688
    .line 689
    invoke-static {v1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 690
    .line 691
    .line 692
    move-result-object v1

    .line 693
    iget-object v0, v0, Liaq;->g:Lpnq;

    .line 694
    .line 695
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 696
    .line 697
    .line 698
    return-void

    .line 699
    :pswitch_e
    sget-object v1, Liaq;->a:Lxhg;

    .line 700
    .line 701
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 702
    .line 703
    .line 704
    move-result-object v1

    .line 705
    check-cast v1, Lxhd;

    .line 706
    .line 707
    const/16 v2, 0x1db

    .line 708
    .line 709
    const-string v3, "JarvisPromptPanelController.java"

    .line 710
    .line 711
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 712
    .line 713
    const-string v5, "onActivate"

    .line 714
    .line 715
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 716
    .line 717
    .line 718
    move-result-object v1

    .line 719
    check-cast v1, Lxhd;

    .line 720
    .line 721
    const-string v2, "More button clicked"

    .line 722
    .line 723
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 724
    .line 725
    .line 726
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 727
    .line 728
    check-cast v0, Liaq;

    .line 729
    .line 730
    invoke-virtual {v0}, Liaq;->A()V

    .line 731
    .line 732
    .line 733
    return-void

    .line 734
    :pswitch_f
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 735
    .line 736
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;

    .line 737
    .line 738
    iget v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->c:I

    .line 739
    .line 740
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->b:Lhyv;

    .line 741
    .line 742
    invoke-interface {v2, v1}, Lhyv;->c(I)V

    .line 743
    .line 744
    .line 745
    const/16 v1, 0x8

    .line 746
    .line 747
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->setVisibility(I)V

    .line 748
    .line 749
    .line 750
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->d:Ljava/lang/Runnable;

    .line 751
    .line 752
    if-eqz v1, :cond_15

    .line 753
    .line 754
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->post(Ljava/lang/Runnable;)Z

    .line 755
    .line 756
    .line 757
    return-void

    .line 758
    :pswitch_10
    sget-object v1, Lhzs;->a:Lxhg;

    .line 759
    .line 760
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 761
    .line 762
    .line 763
    move-result-object v1

    .line 764
    check-cast v1, Lxhd;

    .line 765
    .line 766
    const/16 v2, 0x1eb

    .line 767
    .line 768
    const-string v3, "JarvisPromptMoreMenuPopupView.java"

    .line 769
    .line 770
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptMoreMenuPopupView"

    .line 771
    .line 772
    const-string v5, "setReportEnabled"

    .line 773
    .line 774
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 775
    .line 776
    .line 777
    move-result-object v1

    .line 778
    check-cast v1, Lxhd;

    .line 779
    .line 780
    const-string v2, "Report button clicked"

    .line 781
    .line 782
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 783
    .line 784
    .line 785
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 786
    .line 787
    check-cast v0, Lhzs;

    .line 788
    .line 789
    invoke-virtual {v0, v8}, Lhzs;->a(Z)V

    .line 790
    .line 791
    .line 792
    iget-object v0, v0, Lhzs;->f:Ljava/lang/Runnable;

    .line 793
    .line 794
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 795
    .line 796
    .line 797
    goto :goto_6

    .line 798
    :pswitch_11
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 799
    .line 800
    check-cast v0, Lhzs;

    .line 801
    .line 802
    invoke-virtual {v0, v9}, Lhzs;->a(Z)V

    .line 803
    .line 804
    .line 805
    goto :goto_6

    .line 806
    :pswitch_12
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast v0, Lhsl;

    .line 809
    .line 810
    iget-object v0, v0, Lhsl;->e:Ljava/lang/Object;

    .line 811
    .line 812
    check-cast v0, Lhsn;

    .line 813
    .line 814
    iget v1, v0, Lhsn;->Z:I

    .line 815
    .line 816
    const/4 v2, 0x4

    .line 817
    if-ne v1, v2, :cond_13

    .line 818
    .line 819
    iget-object v1, v0, Lhsn;->k:Lhwf;

    .line 820
    .line 821
    invoke-virtual {v0}, Lhsn;->N()Lhzh;

    .line 822
    .line 823
    .line 824
    move-result-object v4

    .line 825
    if-eqz v1, :cond_15

    .line 826
    .line 827
    if-eqz v4, :cond_15

    .line 828
    .line 829
    iget-object v3, v0, Lhsn;->I:Lhtb;

    .line 830
    .line 831
    invoke-interface {v1}, Lhwf;->t()Landroid/content/Context;

    .line 832
    .line 833
    .line 834
    move-result-object v0

    .line 835
    const-string v1, "context"

    .line 836
    .line 837
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 838
    .line 839
    .line 840
    iget-object v5, v3, Lhtb;->e:Lhsv;

    .line 841
    .line 842
    if-eqz v5, :cond_12

    .line 843
    .line 844
    new-instance v2, Laeq;

    .line 845
    .line 846
    const/4 v6, 0x0

    .line 847
    const/4 v7, 0x5

    .line 848
    invoke-direct/range {v2 .. v7}, Laeq;-><init>(Lhtb;Lhzh;Lhsv;Lacvx;I)V

    .line 849
    .line 850
    .line 851
    invoke-virtual {v3, v2}, Lhtb;->a(Lacxw;)V

    .line 852
    .line 853
    .line 854
    goto :goto_6

    .line 855
    :cond_12
    iget-object v1, v3, Lhtb;->c:Lrco;

    .line 856
    .line 857
    invoke-virtual {v3, v4, v0, v1}, Lhtb;->i(Lhzh;Landroid/content/Context;Lrco;)V

    .line 858
    .line 859
    .line 860
    goto :goto_6

    .line 861
    :cond_13
    sget-object v1, Lhsm;->b:Lhsm;

    .line 862
    .line 863
    iput-object v1, v0, Lhsn;->l:Lhsm;

    .line 864
    .line 865
    invoke-virtual {v0}, Lhsn;->F()V

    .line 866
    .line 867
    .line 868
    invoke-virtual {v0}, Lhsn;->f()Lovu;

    .line 869
    .line 870
    .line 871
    move-result-object v1

    .line 872
    invoke-virtual {v0, v1}, Lhsn;->J(Lovu;)Z

    .line 873
    .line 874
    .line 875
    goto :goto_6

    .line 876
    :pswitch_13
    new-instance v1, Lqey;

    .line 877
    .line 878
    const/16 v2, -0x274c

    .line 879
    .line 880
    const v3, 0x7fffffff

    .line 881
    .line 882
    .line 883
    invoke-direct {v1, v2, v7, v7, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 884
    .line 885
    .line 886
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 887
    .line 888
    .line 889
    move-result-object v1

    .line 890
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 891
    .line 892
    .line 893
    move-result-wide v2

    .line 894
    iput-wide v2, v1, Lojj;->j:J

    .line 895
    .line 896
    iget-object v0, v0, Lhzi;->a:Ljava/lang/Object;

    .line 897
    .line 898
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 899
    .line 900
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->z:Lpnq;

    .line 901
    .line 902
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 903
    .line 904
    .line 905
    goto :goto_6

    .line 906
    :cond_14
    iget-object v0, v0, Lium;->k:Lmrd;

    .line 907
    .line 908
    const v1, 0x7f14052b

    .line 909
    .line 910
    .line 911
    new-array v2, v9, [Ljava/lang/Object;

    .line 912
    .line 913
    invoke-interface {v0, v1, v2}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 914
    .line 915
    .line 916
    :cond_15
    :goto_6
    return-void

    .line 917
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
