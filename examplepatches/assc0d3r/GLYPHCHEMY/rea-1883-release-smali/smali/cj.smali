.class public final Lcj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnj;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lmr;


# direct methods
.method public constructor <init>(Lck;I)V
    .locals 0

    .line 13
    iput p2, p0, Lcj;->$cid:I

    iput-object p1, p0, Lcj;->a:Lmr;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfcg;I)V
    .locals 0

    .line 1
    iput p2, p0, Lcj;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lcj;->a:Lmr;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Lmr;I)V
    .locals 0

    .line 12
    iput p2, p0, Lcj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcj;->a:Lmr;

    return-void
.end method


# virtual methods
.method public final a()V
    .locals 7

    .line 1
    iget v0, p0, Lcj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    iget-object p0, p0, Lcj;->a:Lmr;

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_0

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Lfcg;

    .line 15
    .line 16
    iget-boolean v2, v0, Lfcg;->o:Z

    .line 17
    .line 18
    if-nez v2, :cond_6

    .line 19
    .line 20
    iput-boolean v1, v0, Lfcg;->o:Z

    .line 21
    .line 22
    invoke-virtual {v0}, Lfcg;->t()Labsy;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v0}, Labsy;->d()Leuo;

    .line 27
    .line 28
    .line 29
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;

    .line 30
    .line 31
    const/16 v0, 0x18

    .line 32
    .line 33
    invoke-static {v0}, Lwze;->g(I)Lwza;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const-string v2, "settings_header_about"

    .line 38
    .line 39
    sget-object v3, Lfbk;->a:Lsk;

    .line 40
    .line 41
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const-string v2, "settings_header_add_language"

    .line 45
    .line 46
    sget-object v3, Ligu;->a:Lfqk;

    .line 47
    .line 48
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    const-string v2, "pref_key_auto_correction"

    .line 52
    .line 53
    sget-object v3, Lfbt;->a:Lfbw;

    .line 54
    .line 55
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    const-string v2, "settings_header_translate"

    .line 59
    .line 60
    sget-object v3, Lfoz;->a:Lfbw;

    .line 61
    .line 62
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    const-string v2, "settings_header_clipboard"

    .line 66
    .line 67
    sget-object v3, Lfbv;->a:Lfbw;

    .line 68
    .line 69
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    const-string v2, "settings_header_correction"

    .line 73
    .line 74
    sget-object v3, Lfbx;->a:Lfbw;

    .line 75
    .line 76
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    const-string v2, "settings_header_developer_options"

    .line 80
    .line 81
    sget-object v3, Lfbz;->a:Lfbw;

    .line 82
    .line 83
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    const-string v2, "settings_header_expression"

    .line 87
    .line 88
    sget-object v3, Lfcb;->a:Lfbw;

    .line 89
    .line 90
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    const-string v2, "settings_header_flag_editor"

    .line 94
    .line 95
    sget-object v3, Lonk;->a:Lixz;

    .line 96
    .line 97
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    const-string v2, "settings_header_gesture"

    .line 101
    .line 102
    sget-object v3, Lfcc;->a:Lfbw;

    .line 103
    .line 104
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    const-string v2, "settings_header_jetson_voice"

    .line 108
    .line 109
    sget-object v3, Lfck;->a:Lfbw;

    .line 110
    .line 111
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    const-string v2, "settings_header_language"

    .line 115
    .line 116
    sget-object v3, Lihb;->a:Lfqk;

    .line 117
    .line 118
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    const-string v2, "settings_header_language_specific"

    .line 122
    .line 123
    sget-object v3, Lihe;->a:Lfqk;

    .line 124
    .line 125
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    const-string v2, "settings_header_dictionary"

    .line 129
    .line 130
    sget-object v3, Lfdw;->a:Lfbw;

    .line 131
    .line 132
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    const-string v2, "settings_header_personal_dictionary"

    .line 136
    .line 137
    sget-object v3, Lquk;->a:Lixz;

    .line 138
    .line 139
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    const-string v2, "settings_header_physical_keyboard"

    .line 143
    .line 144
    sget-object v3, Lfcs;->a:Lfbw;

    .line 145
    .line 146
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    const-string v2, "settings_header_preferences"

    .line 150
    .line 151
    sget-object v3, Lfct;->a:Lfbw;

    .line 152
    .line 153
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    const-string v2, "settings_header_privacy"

    .line 157
    .line 158
    sget-object v3, Lfcu;->a:Lfbw;

    .line 159
    .line 160
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    const-string v2, "settings_header_stylus"

    .line 164
    .line 165
    sget-object v3, Lfhj;->a:Lfbw;

    .line 166
    .line 167
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    const-string v2, "settings_header_theme"

    .line 171
    .line 172
    sget-object v3, Lkhl;->a:Lixz;

    .line 173
    .line 174
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    const-string v2, "settings_header_traditional_voice"

    .line 178
    .line 179
    sget-object v3, Lfdd;->a:Lfbw;

    .line 180
    .line 181
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    const-string v2, "rambler_dictionary"

    .line 185
    .line 186
    sget-object v3, Lfdl;->a:Lfbw;

    .line 187
    .line 188
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    const-string v2, "settings_header_unified_ime"

    .line 192
    .line 193
    sget-object v3, Lfdo;->a:Lfbw;

    .line 194
    .line 195
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 196
    .line 197
    .line 198
    const-string v2, "setting_writing_tools_pi_override"

    .line 199
    .line 200
    sget-object v3, Lfdp;->a:Lfbw;

    .line 201
    .line 202
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    new-instance v1, Lrga;

    .line 210
    .line 211
    invoke-direct {v1, v0}, Lrga;-><init>(Ljava/util/Map;)V

    .line 212
    .line 213
    .line 214
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;->p:Lrga;

    .line 215
    .line 216
    return-void

    .line 217
    :cond_0
    invoke-virtual {p0}, Lmr;->R()Lckq;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    const-string v1, "android:support:activity-result"

    .line 222
    .line 223
    invoke-virtual {v0, v1}, Lckq;->a(Ljava/lang/String;)Landroid/os/Bundle;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    if-eqz v0, :cond_6

    .line 228
    .line 229
    iget-object p0, p0, Lmr;->g:Lnr;

    .line 230
    .line 231
    const-string v1, "KEY_COMPONENT_ACTIVITY_REGISTERED_RCS"

    .line 232
    .line 233
    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getIntegerArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    const-string v2, "KEY_COMPONENT_ACTIVITY_REGISTERED_KEYS"

    .line 238
    .line 239
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 240
    .line 241
    .line 242
    move-result-object v2

    .line 243
    if-eqz v2, :cond_6

    .line 244
    .line 245
    if-eqz v1, :cond_6

    .line 246
    .line 247
    const-string v3, "KEY_COMPONENT_ACTIVITY_LAUNCHED_KEYS"

    .line 248
    .line 249
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 250
    .line 251
    .line 252
    move-result-object v3

    .line 253
    if-eqz v3, :cond_1

    .line 254
    .line 255
    iget-object v4, p0, Lnr;->d:Ljava/util/List;

    .line 256
    .line 257
    invoke-interface {v4, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 258
    .line 259
    .line 260
    :cond_1
    const-string v3, "KEY_COMPONENT_ACTIVITY_PENDING_RESULT"

    .line 261
    .line 262
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    if-eqz v0, :cond_2

    .line 267
    .line 268
    iget-object v3, p0, Lnr;->g:Landroid/os/Bundle;

    .line 269
    .line 270
    invoke-virtual {v3, v0}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 271
    .line 272
    .line 273
    :cond_2
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    .line 274
    .line 275
    .line 276
    move-result v0

    .line 277
    const/4 v3, 0x0

    .line 278
    :goto_0
    if-ge v3, v0, :cond_6

    .line 279
    .line 280
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    check-cast v4, Ljava/lang/String;

    .line 285
    .line 286
    iget-object v5, p0, Lnr;->c:Ljava/util/Map;

    .line 287
    .line 288
    invoke-interface {v5, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 289
    .line 290
    .line 291
    move-result v6

    .line 292
    if-eqz v6, :cond_3

    .line 293
    .line 294
    invoke-interface {v5, v4}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v5

    .line 298
    check-cast v5, Ljava/lang/Integer;

    .line 299
    .line 300
    iget-object v6, p0, Lnr;->g:Landroid/os/Bundle;

    .line 301
    .line 302
    invoke-virtual {v6, v4}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-nez v4, :cond_3

    .line 307
    .line 308
    iget-object v4, p0, Lnr;->b:Ljava/util/Map;

    .line 309
    .line 310
    invoke-interface {v4, v5}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    :cond_3
    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v4

    .line 317
    const-string v5, "get(...)"

    .line 318
    .line 319
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    check-cast v4, Ljava/lang/Number;

    .line 323
    .line 324
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 325
    .line 326
    .line 327
    move-result v4

    .line 328
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v6

    .line 332
    invoke-static {v6, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    check-cast v6, Ljava/lang/String;

    .line 336
    .line 337
    invoke-virtual {p0, v4, v6}, Lnr;->e(ILjava/lang/String;)V

    .line 338
    .line 339
    .line 340
    add-int/lit8 v3, v3, 0x1

    .line 341
    .line 342
    goto :goto_0

    .line 343
    :cond_4
    iget-object p0, p0, Lcj;->a:Lmr;

    .line 344
    .line 345
    check-cast p0, Laf;

    .line 346
    .line 347
    iget-object p0, p0, Laf;->e:Llhc;

    .line 348
    .line 349
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 350
    .line 351
    move-object v0, p0

    .line 352
    check-cast v0, Lak;

    .line 353
    .line 354
    iget-object v1, v0, Lak;->e:Laz;

    .line 355
    .line 356
    check-cast p0, Lah;

    .line 357
    .line 358
    const/4 v2, 0x0

    .line 359
    invoke-virtual {v1, v0, p0, v2}, Laz;->n(Lak;Lah;Lac;)V

    .line 360
    .line 361
    .line 362
    goto :goto_1

    .line 363
    :cond_5
    iget-object p0, p0, Lcj;->a:Lmr;

    .line 364
    .line 365
    move-object v0, p0

    .line 366
    check-cast v0, Lck;

    .line 367
    .line 368
    invoke-virtual {v0}, Lck;->i()Lcm;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    invoke-virtual {v0}, Lcm;->e()V

    .line 373
    .line 374
    .line 375
    invoke-virtual {p0}, Lmr;->R()Lckq;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    const-string v1, "androidx:appcompat"

    .line 380
    .line 381
    invoke-virtual {p0, v1}, Lckq;->a(Ljava/lang/String;)Landroid/os/Bundle;

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Lcm;->o()V

    .line 385
    .line 386
    .line 387
    :cond_6
    :goto_1
    return-void
.end method
