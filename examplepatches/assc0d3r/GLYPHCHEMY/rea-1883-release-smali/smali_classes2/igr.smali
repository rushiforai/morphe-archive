.class public final synthetic Ligr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ligr;->a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    check-cast p1, Ljava/util/List;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lwyx;

    .line 9
    .line 10
    iget-object p0, p0, Ligr;->a:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 11
    .line 12
    const-string v2, "AddLanguagePreferenceFragment.java"

    .line 13
    .line 14
    const-string v3, "com/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment"

    .line 15
    .line 16
    if-eqz v1, :cond_2

    .line 17
    .line 18
    new-instance v4, Lwys;

    .line 19
    .line 20
    const/4 v5, 0x4

    .line 21
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    move v6, v0

    .line 29
    :goto_0
    if-ge v6, v5, :cond_1

    .line 30
    .line 31
    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    check-cast v7, Lskw;

    .line 36
    .line 37
    iget-object v8, v7, Lskw;->g:Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    if-nez v8, :cond_0

    .line 44
    .line 45
    iget-object v8, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->au:Lphq;

    .line 46
    .line 47
    invoke-static {p0, v8, v7}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aJ(Lcgs;Lphq;Lskw;)Landroidx/preference/Preference;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-virtual {v4, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aq:Lwyx;

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_2
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->ak:Lxhg;

    .line 65
    .line 66
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Lxhd;

    .line 71
    .line 72
    const-string v4, "onGetSuggestedLanguages"

    .line 73
    .line 74
    const/16 v5, 0xef

    .line 75
    .line 76
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    check-cast v1, Lxhd;

    .line 81
    .line 82
    const-string v4, "fail to get suggested languages"

    .line 83
    .line 84
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    :goto_1
    const/4 v1, 0x1

    .line 88
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    check-cast p1, Lwyx;

    .line 93
    .line 94
    const/4 v4, 0x0

    .line 95
    if-eqz p1, :cond_b

    .line 96
    .line 97
    new-instance v2, Lazo;

    .line 98
    .line 99
    invoke-direct {v2}, Lazo;-><init>()V

    .line 100
    .line 101
    .line 102
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result v5

    .line 110
    if-eqz v5, :cond_5

    .line 111
    .line 112
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    check-cast v5, Lskw;

    .line 117
    .line 118
    invoke-static {v5}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aK(Lskw;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 123
    .line 124
    .line 125
    move-result v7

    .line 126
    if-nez v7, :cond_4

    .line 127
    .line 128
    invoke-interface {v2, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    check-cast v7, Ljava/util/ArrayList;

    .line 133
    .line 134
    if-nez v7, :cond_3

    .line 135
    .line 136
    new-instance v7, Ljava/util/ArrayList;

    .line 137
    .line 138
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 139
    .line 140
    .line 141
    invoke-interface {v2, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    :cond_3
    invoke-virtual {v7, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    :cond_4
    goto :goto_2

    .line 148
    :cond_5
    new-instance v3, Lazq;

    .line 149
    .line 150
    invoke-direct {v3, v0}, Lazq;-><init>(I)V

    .line 151
    .line 152
    .line 153
    new-instance v5, Ljava/util/ArrayList;

    .line 154
    .line 155
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 156
    .line 157
    .line 158
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 163
    .line 164
    .line 165
    move-result v6

    .line 166
    if-eqz v6, :cond_a

    .line 167
    .line 168
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    check-cast v6, Lskw;

    .line 173
    .line 174
    invoke-static {v6}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aK(Lskw;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 179
    .line 180
    .line 181
    move-result v7

    .line 182
    if-nez v7, :cond_9

    .line 183
    .line 184
    invoke-interface {v3, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    move-result v7

    .line 188
    if-eqz v7, :cond_9

    .line 189
    .line 190
    invoke-interface {v2, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v7

    .line 194
    check-cast v7, Ljava/util/ArrayList;

    .line 195
    .line 196
    if-eqz v7, :cond_9

    .line 197
    .line 198
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 199
    .line 200
    .line 201
    move-result v8

    .line 202
    if-ne v8, v1, :cond_6

    .line 203
    .line 204
    iget-object v6, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->au:Lphq;

    .line 205
    .line 206
    invoke-virtual {v7, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v7

    .line 210
    check-cast v7, Lskw;

    .line 211
    .line 212
    invoke-static {p0, v6, v7}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aJ(Lcgs;Lphq;Lskw;)Landroidx/preference/Preference;

    .line 213
    .line 214
    .line 215
    move-result-object v6

    .line 216
    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    goto :goto_5

    .line 220
    :cond_6
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 221
    .line 222
    .line 223
    move-result-object v8

    .line 224
    new-instance v9, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomContentDescriptionPreference;

    .line 225
    .line 226
    invoke-direct {v9, v8, v4}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomContentDescriptionPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 227
    .line 228
    .line 229
    invoke-static {v6}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 230
    .line 231
    .line 232
    move-result-object v10

    .line 233
    iget-object v11, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->au:Lphq;

    .line 234
    .line 235
    invoke-static {v8, v11, v10}, Lppj;->g(Landroid/content/Context;Lphq;Lskw;)Ljava/lang/CharSequence;

    .line 236
    .line 237
    .line 238
    move-result-object v11

    .line 239
    invoke-virtual {v9, v0}, Landroidx/preference/Preference;->O(Z)V

    .line 240
    .line 241
    .line 242
    const v12, 0x7f0e065a

    .line 243
    .line 244
    .line 245
    iput v12, v9, Landroidx/preference/Preference;->F:I

    .line 246
    .line 247
    invoke-virtual {v9, v11}, Landroidx/preference/Preference;->V(Ljava/lang/CharSequence;)V

    .line 248
    .line 249
    .line 250
    const/4 v12, 0x2

    .line 251
    new-array v12, v12, [Ljava/lang/Object;

    .line 252
    .line 253
    aput-object v11, v12, v0

    .line 254
    .line 255
    invoke-virtual {v9, v6}, Landroidx/preference/Preference;->P(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    const-class v11, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment$SubmenuFragment;

    .line 259
    .line 260
    invoke-virtual {v11}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object v11

    .line 264
    iput-object v11, v9, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 265
    .line 266
    iget-object v11, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->au:Lphq;

    .line 267
    .line 268
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 269
    .line 270
    .line 271
    move-result v13

    .line 272
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 273
    .line 274
    .line 275
    move-result-object v13

    .line 276
    aput-object v13, v12, v1

    .line 277
    .line 278
    invoke-virtual {v10}, Lskw;->t()Ljava/util/Locale;

    .line 279
    .line 280
    .line 281
    move-result-object v13

    .line 282
    if-eqz v11, :cond_7

    .line 283
    .line 284
    invoke-interface {v11, v10}, Lphq;->n(Lskw;)Z

    .line 285
    .line 286
    .line 287
    move-result v10

    .line 288
    if-eqz v10, :cond_7

    .line 289
    .line 290
    invoke-static {v8, v13}, Lslj;->g(Landroid/content/Context;Ljava/util/Locale;)Landroid/content/res/Resources;

    .line 291
    .line 292
    .line 293
    move-result-object v8

    .line 294
    goto :goto_4

    .line 295
    :cond_7
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 296
    .line 297
    .line 298
    move-result-object v8

    .line 299
    :goto_4
    const v10, 0x7f140044

    .line 300
    .line 301
    .line 302
    invoke-virtual {v8, v10, v12}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v8

    .line 306
    invoke-static {v13, v8}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 307
    .line 308
    .line 309
    move-result-object v8

    .line 310
    iput-object v8, v9, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomContentDescriptionPreference;->a:Ljava/lang/CharSequence;

    .line 311
    .line 312
    invoke-virtual {v9}, Landroidx/preference/Preference;->s()Landroid/os/Bundle;

    .line 313
    .line 314
    .line 315
    move-result-object v8

    .line 316
    iget-object v10, p0, Lac;->n:Landroid/os/Bundle;

    .line 317
    .line 318
    if-eqz v10, :cond_8

    .line 319
    .line 320
    invoke-virtual {v8, v10}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 321
    .line 322
    .line 323
    :cond_8
    const-string v10, "sub_menu_language"

    .line 324
    .line 325
    invoke-virtual {v8, v10, v6}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    const-string v6, "sub_menu_language_list_key"

    .line 329
    .line 330
    invoke-virtual {v8, v6, v7}, Landroid/os/Bundle;->putParcelableArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 331
    .line 332
    .line 333
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    :cond_9
    :goto_5
    goto/16 :goto_3

    .line 337
    .line 338
    :cond_a
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->al:Ligt;

    .line 339
    .line 340
    invoke-static {v5, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 341
    .line 342
    .line 343
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 344
    .line 345
    .line 346
    move-result-object p1

    .line 347
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->ap:Lwyx;

    .line 348
    .line 349
    goto :goto_6

    .line 350
    :cond_b
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->ak:Lxhg;

    .line 351
    .line 352
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object p1

    .line 356
    check-cast p1, Lxhd;

    .line 357
    .line 358
    const-string v1, "onGetAvailableLanguages"

    .line 359
    .line 360
    const/16 v5, 0xf9

    .line 361
    .line 362
    invoke-interface {p1, v3, v1, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 363
    .line 364
    .line 365
    move-result-object p1

    .line 366
    check-cast p1, Lxhd;

    .line 367
    .line 368
    const-string v1, "fail to get available languages"

    .line 369
    .line 370
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    :goto_6
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageTagListPreferenceFragment;->aN()Lrad;

    .line 374
    .line 375
    .line 376
    move-result-object p1

    .line 377
    invoke-virtual {p1, v0}, Lnex;->H(Z)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aM()V

    .line 381
    .line 382
    .line 383
    return-object v4
.end method
