.class public final synthetic Lihc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

.field public final synthetic b:Landroid/os/Bundle;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lihc;->a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 5
    .line 6
    iput-object p2, p0, Lihc;->b:Landroid/os/Bundle;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lwyx;

    .line 6
    .line 7
    new-instance v2, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 14
    .line 15
    .line 16
    invoke-static {}, Lphn;->a()Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    new-instance v4, Lhyt;

    .line 21
    .line 22
    const/16 v5, 0xe

    .line 23
    .line 24
    invoke-direct {v4, v5}, Lhyt;-><init>(I)V

    .line 25
    .line 26
    .line 27
    new-instance v6, Lwwi;

    .line 28
    .line 29
    invoke-direct {v6, v3, v4}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 30
    .line 31
    .line 32
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    :goto_0
    iget-object v3, v0, Lihc;->a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 37
    .line 38
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    const/4 v7, 0x0

    .line 43
    if-eqz v4, :cond_4

    .line 44
    .line 45
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    check-cast v4, Lpho;

    .line 50
    .line 51
    invoke-static {v4}, Lpix;->a(Lpho;)Lpix;

    .line 52
    .line 53
    .line 54
    move-result-object v8

    .line 55
    invoke-interface {v6, v8}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v8

    .line 59
    iget-boolean v9, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->an:Z

    .line 60
    .line 61
    if-nez v9, :cond_0

    .line 62
    .line 63
    if-nez v8, :cond_1

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_0
    if-nez v8, :cond_3

    .line 67
    .line 68
    :goto_1
    iget-object v8, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 69
    .line 70
    invoke-interface {v8, v4}, Lphq;->r(Lpho;)Z

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    if-eqz v8, :cond_3

    .line 75
    .line 76
    :cond_1
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 77
    .line 78
    .line 79
    move-result v8

    .line 80
    if-nez v8, :cond_2

    .line 81
    .line 82
    iget-object v8, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 83
    .line 84
    iget-object v3, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 85
    .line 86
    invoke-interface {v8, v3, v4}, Lphq;->q(Lskw;Lpho;)Z

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    if-eqz v3, :cond_2

    .line 91
    .line 92
    invoke-interface {v2, v7, v4}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    goto :goto_2

    .line 96
    :cond_2
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    :cond_3
    :goto_2
    goto :goto_0

    .line 100
    :cond_4
    iget-object v1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->as:Ljava/util/List;

    .line 101
    .line 102
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 103
    .line 104
    .line 105
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    const-string v6, "initializeInputMethodEntryAndVariant"

    .line 110
    .line 111
    const-string v8, "com/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment"

    .line 112
    .line 113
    const-string v9, "LanguageSpecificSettingFragment.java"

    .line 114
    .line 115
    if-eqz v4, :cond_5

    .line 116
    .line 117
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ak:Lxhg;

    .line 118
    .line 119
    sget-object v1, Lood;->a:Lood;

    .line 120
    .line 121
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    const/16 v1, 0x211

    .line 126
    .line 127
    invoke-interface {v0, v8, v6, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    check-cast v0, Lxhd;

    .line 132
    .line 133
    iget-object v1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 134
    .line 135
    const-string v2, "Couldn\'t get InputMethodEntries from LanguageTag %s"

    .line 136
    .line 137
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    goto/16 :goto_c

    .line 141
    .line 142
    :cond_5
    iget-object v0, v0, Lihc;->b:Landroid/os/Bundle;

    .line 143
    .line 144
    if-eqz v0, :cond_6

    .line 145
    .line 146
    const-string v10, "SELECTED_VARIANT_LIST"

    .line 147
    .line 148
    invoke-virtual {v0, v10}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 149
    .line 150
    .line 151
    move-result-object v10

    .line 152
    goto :goto_3

    .line 153
    :cond_6
    const/4 v10, 0x0

    .line 154
    :goto_3
    invoke-static {}, Lphn;->a()Lwyx;

    .line 155
    .line 156
    .line 157
    move-result-object v11

    .line 158
    new-instance v12, Lhyt;

    .line 159
    .line 160
    invoke-direct {v12, v5}, Lhyt;-><init>(I)V

    .line 161
    .line 162
    .line 163
    new-instance v5, Lwwi;

    .line 164
    .line 165
    invoke-direct {v5, v11, v12}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 166
    .line 167
    .line 168
    move v11, v7

    .line 169
    move v12, v11

    .line 170
    :goto_4
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 171
    .line 172
    .line 173
    move-result v13

    .line 174
    if-ge v11, v13, :cond_a

    .line 175
    .line 176
    invoke-interface {v2, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v13

    .line 180
    check-cast v13, Lpho;

    .line 181
    .line 182
    invoke-static {v13}, Lpix;->a(Lpho;)Lpix;

    .line 183
    .line 184
    .line 185
    move-result-object v15

    .line 186
    invoke-interface {v5, v15}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result v15

    .line 190
    if-eqz v10, :cond_7

    .line 191
    .line 192
    invoke-interface {v13}, Lpho;->q()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v4

    .line 196
    invoke-virtual {v10, v4}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v4

    .line 200
    goto :goto_6

    .line 201
    :cond_7
    if-nez v15, :cond_9

    .line 202
    .line 203
    iget-boolean v4, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->an:Z

    .line 204
    .line 205
    if-eqz v4, :cond_8

    .line 206
    .line 207
    if-nez v11, :cond_8

    .line 208
    .line 209
    move v11, v7

    .line 210
    goto :goto_5

    .line 211
    :cond_8
    move v4, v7

    .line 212
    goto :goto_6

    .line 213
    :cond_9
    :goto_5
    const/4 v4, 0x1

    .line 214
    :goto_6
    or-int/2addr v12, v4

    .line 215
    const/16 p1, 0x1

    .line 216
    .line 217
    new-instance v14, Ligq;

    .line 218
    .line 219
    invoke-direct {v14, v13, v15}, Ligq;-><init>(Lpho;Z)V

    .line 220
    .line 221
    .line 222
    iput-boolean v4, v14, Ligq;->c:Z

    .line 223
    .line 224
    invoke-interface {v1, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 225
    .line 226
    .line 227
    add-int/lit8 v11, v11, 0x1

    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_a
    const/16 p1, 0x1

    .line 231
    .line 232
    if-nez v10, :cond_b

    .line 233
    .line 234
    iget-boolean v4, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->an:Z

    .line 235
    .line 236
    if-eqz v4, :cond_b

    .line 237
    .line 238
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    check-cast v2, Lpho;

    .line 243
    .line 244
    invoke-interface {v2}, Lpho;->q()Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    iput-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->al:Ljava/lang/String;

    .line 249
    .line 250
    :cond_b
    if-nez v0, :cond_c

    .line 251
    .line 252
    if-nez v12, :cond_c

    .line 253
    .line 254
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ak:Lxhg;

    .line 255
    .line 256
    sget-object v1, Lood;->a:Lood;

    .line 257
    .line 258
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    const/16 v1, 0x235

    .line 263
    .line 264
    invoke-interface {v0, v8, v6, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    check-cast v0, Lxhd;

    .line 269
    .line 270
    iget-object v1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 271
    .line 272
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->al:Ljava/lang/String;

    .line 273
    .line 274
    const-string v3, "No enabled entries from LanguageTag %s and Variant %s"

    .line 275
    .line 276
    invoke-interface {v0, v3, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 277
    .line 278
    .line 279
    goto/16 :goto_c

    .line 280
    .line 281
    :cond_c
    move v2, v7

    .line 282
    :goto_7
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 283
    .line 284
    .line 285
    move-result v4

    .line 286
    if-ge v2, v4, :cond_d

    .line 287
    .line 288
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v4

    .line 292
    check-cast v4, Ligq;

    .line 293
    .line 294
    iget-object v4, v4, Ligq;->a:Lpho;

    .line 295
    .line 296
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v4

    .line 300
    iget-object v5, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->al:Ljava/lang/String;

    .line 301
    .line 302
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-nez v4, :cond_e

    .line 307
    .line 308
    add-int/lit8 v2, v2, 0x1

    .line 309
    .line 310
    goto :goto_7

    .line 311
    :cond_d
    const/4 v2, -0x1

    .line 312
    :cond_e
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->bd()V

    .line 313
    .line 314
    .line 315
    const v4, 0x7f140c04

    .line 316
    .line 317
    .line 318
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aY(I)Landroidx/preference/Preference;

    .line 319
    .line 320
    .line 321
    move-result-object v4

    .line 322
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 323
    .line 324
    iput-object v4, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aq:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 325
    .line 326
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aq:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 327
    .line 328
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aL()Ljava/util/Collection;

    .line 329
    .line 330
    .line 331
    move-result-object v5

    .line 332
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aM()Ljava/util/Collection;

    .line 333
    .line 334
    .line 335
    move-result-object v6

    .line 336
    iput v2, v4, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;->c:I

    .line 337
    .line 338
    invoke-virtual {v4, v5, v6}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;->k(Ljava/util/Collection;Ljava/util/Collection;)V

    .line 339
    .line 340
    .line 341
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aq:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 342
    .line 343
    new-instance v4, Lfco;

    .line 344
    .line 345
    const/4 v5, 0x3

    .line 346
    invoke-direct {v4, v3, v5}, Lfco;-><init>(Ljava/lang/Object;I)V

    .line 347
    .line 348
    .line 349
    iput-object v4, v2, Landroidx/preference/Preference;->n:Lcgi;

    .line 350
    .line 351
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    :goto_8
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 356
    .line 357
    .line 358
    move-result v2

    .line 359
    if-eqz v2, :cond_10

    .line 360
    .line 361
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v2

    .line 365
    check-cast v2, Ligq;

    .line 366
    .line 367
    iget-object v2, v2, Ligq;->a:Lpho;

    .line 368
    .line 369
    invoke-interface {v2}, Lpho;->w()Z

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    if-eqz v2, :cond_f

    .line 374
    .line 375
    move/from16 v1, p1

    .line 376
    .line 377
    goto :goto_9

    .line 378
    :cond_f
    goto :goto_8

    .line 379
    :cond_10
    move v1, v7

    .line 380
    :goto_9
    const v2, 0x7f1406ad

    .line 381
    .line 382
    .line 383
    invoke-virtual {v3, v2}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aY(I)Landroidx/preference/Preference;

    .line 384
    .line 385
    .line 386
    move-result-object v2

    .line 387
    check-cast v2, Landroidx/preference/PreferenceGroup;

    .line 388
    .line 389
    iput-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ar:Landroidx/preference/PreferenceGroup;

    .line 390
    .line 391
    if-eqz v1, :cond_14

    .line 392
    .line 393
    new-instance v1, Lihf;

    .line 394
    .line 395
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ar:Landroidx/preference/PreferenceGroup;

    .line 396
    .line 397
    invoke-direct {v1, v2}, Lihf;-><init>(Landroidx/preference/PreferenceGroup;)V

    .line 398
    .line 399
    .line 400
    iput-object v1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ap:Lihf;

    .line 401
    .line 402
    if-eqz v0, :cond_14

    .line 403
    .line 404
    iget-object v1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ap:Lihf;

    .line 405
    .line 406
    const-string v2, "MULTILINGUAL_SETTINGS"

    .line 407
    .line 408
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 409
    .line 410
    .line 411
    move-result-object v0

    .line 412
    if-eqz v0, :cond_14

    .line 413
    .line 414
    check-cast v0, Landroid/os/Bundle;

    .line 415
    .line 416
    const-string v2, "switch_preference_checked"

    .line 417
    .line 418
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 419
    .line 420
    .line 421
    move-result v4

    .line 422
    if-eqz v4, :cond_11

    .line 423
    .line 424
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 425
    .line 426
    .line 427
    move-result v2

    .line 428
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 429
    .line 430
    .line 431
    move-result-object v4

    .line 432
    goto :goto_a

    .line 433
    :cond_11
    const/4 v4, 0x0

    .line 434
    :goto_a
    iput-object v4, v1, Lihf;->j:Ljava/lang/Boolean;

    .line 435
    .line 436
    iget-object v2, v1, Lihf;->j:Ljava/lang/Boolean;

    .line 437
    .line 438
    if-eqz v2, :cond_12

    .line 439
    .line 440
    move/from16 v2, p1

    .line 441
    .line 442
    goto :goto_b

    .line 443
    :cond_12
    move v2, v7

    .line 444
    :goto_b
    iput-boolean v2, v1, Lihf;->g:Z

    .line 445
    .line 446
    const-string v2, "user_selected_multilingual"

    .line 447
    .line 448
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getParcelableArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    iput-object v0, v1, Lihf;->k:Ljava/util/ArrayList;

    .line 453
    .line 454
    iget-object v0, v1, Lihf;->k:Ljava/util/ArrayList;

    .line 455
    .line 456
    if-eqz v0, :cond_13

    .line 457
    .line 458
    move/from16 v7, p1

    .line 459
    .line 460
    :cond_13
    iput-boolean v7, v1, Lihf;->f:Z

    .line 461
    .line 462
    :cond_14
    invoke-virtual {v3}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    invoke-virtual {v0}, Landroidx/preference/PreferenceGroup;->k()I

    .line 467
    .line 468
    .line 469
    move-result v0

    .line 470
    iput v0, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->at:I

    .line 471
    .line 472
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aV()V

    .line 473
    .line 474
    .line 475
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aU()V

    .line 476
    .line 477
    .line 478
    move/from16 v7, p1

    .line 479
    .line 480
    :goto_c
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 481
    .line 482
    .line 483
    move-result-object v0

    .line 484
    return-object v0
.end method
