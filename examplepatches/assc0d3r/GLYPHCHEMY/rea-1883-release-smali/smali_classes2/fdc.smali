.class public final Lfdc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# instance fields
.field public final a:Lqzm;

.field private b:Lqpd;

.field private c:Lqzl;

.field private d:Lqzl;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lfdc;->a:Lqzm;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lrfs;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lfdc;->b:Lqpd;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p1}, Lqpd;->g()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfdc;->b:Lqpd;

    .line 10
    .line 11
    :cond_0
    iget-object p1, p0, Lfdc;->d:Lqzl;

    .line 12
    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    iget-object v1, p0, Lfdc;->a:Lqzm;

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {v1, p1}, Lqzm;->ag(Lqzl;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lfdc;->d:Lqzl;

    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 8

    .line 1
    :try_start_0
    const-class v0, Landroid/view/textservice/TextServicesManager;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/view/textservice/TextServicesManager;
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :catch_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    move-object v3, v0

    .line 12
    const v6, 0x7f140948

    .line 13
    .line 14
    .line 15
    const/4 v7, 0x0

    .line 16
    if-eqz v3, :cond_1

    .line 17
    .line 18
    new-array v4, v7, [Ljava/lang/Object;

    .line 19
    .line 20
    new-array v5, v7, [Ljava/lang/Class;

    .line 21
    .line 22
    const-string v1, "isSpellCheckerEnabled"

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    const-class v0, Landroid/view/textservice/TextServicesManager;

    .line 26
    .line 27
    invoke-static/range {v0 .. v5}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 32
    .line 33
    invoke-virtual {v2, v1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_1

    .line 38
    .line 39
    new-array v4, v7, [Ljava/lang/Object;

    .line 40
    .line 41
    new-array v5, v7, [Ljava/lang/Class;

    .line 42
    .line 43
    const-string v1, "getCurrentSpellCheckerInfo"

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    invoke-static/range {v0 .. v5}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    if-nez v1, :cond_0

    .line 51
    .line 52
    new-array v4, v7, [Ljava/lang/Object;

    .line 53
    .line 54
    new-array v5, v7, [Ljava/lang/Class;

    .line 55
    .line 56
    const-string v1, "getCurrentSpellChecker"

    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    invoke-static/range {v0 .. v5}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    :cond_0
    if-eqz v1, :cond_1

    .line 64
    .line 65
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast v1, Landroid/view/textservice/SpellCheckerInfo;

    .line 70
    .line 71
    invoke-virtual {v1}, Landroid/view/textservice/SpellCheckerInfo;->getPackageName()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-static {p1, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-eqz p1, :cond_1

    .line 80
    .line 81
    const p1, 0x7f140a8a

    .line 82
    .line 83
    .line 84
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    invoke-virtual {p2, v6, v7}, Lrfs;->i(IZ)V

    .line 89
    .line 90
    .line 91
    const p1, 0x7f14095b

    .line 92
    .line 93
    .line 94
    invoke-virtual {p2, p1, v7}, Lrfs;->i(IZ)V

    .line 95
    .line 96
    .line 97
    :goto_1
    sget-object p1, Ljyu;->a:Lomh;

    .line 98
    .line 99
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Ljava/lang/Boolean;

    .line 104
    .line 105
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    const v0, 0x7f140ca3

    .line 110
    .line 111
    .line 112
    if-eqz p1, :cond_2

    .line 113
    .line 114
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 115
    .line 116
    const/16 v1, 0x1f

    .line 117
    .line 118
    if-lt p1, v1, :cond_2

    .line 119
    .line 120
    const p1, 0x7f140ca4

    .line 121
    .line 122
    .line 123
    invoke-virtual {p2, v0, p1}, Lrfs;->e(II)V

    .line 124
    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_2
    invoke-virtual {p2, v6}, Lrfs;->g(I)V

    .line 128
    .line 129
    .line 130
    const p1, 0x7f140ca5

    .line 131
    .line 132
    .line 133
    invoke-virtual {p2, v0, p1}, Lrfs;->e(II)V

    .line 134
    .line 135
    .line 136
    :goto_2
    const p1, 0x7f1409b2

    .line 137
    .line 138
    .line 139
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    if-eqz v0, :cond_b

    .line 144
    .line 145
    const v0, 0x7f140ab4

    .line 146
    .line 147
    .line 148
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    if-eqz v1, :cond_b

    .line 153
    .line 154
    sget-object v1, Lhwk;->a:Lomh;

    .line 155
    .line 156
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    check-cast v1, Ljava/lang/Boolean;

    .line 161
    .line 162
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    const v2, 0x7f140cc9

    .line 167
    .line 168
    .line 169
    if-eqz v1, :cond_a

    .line 170
    .line 171
    sget-object v1, Lhwk;->c:Lomh;

    .line 172
    .line 173
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    check-cast v3, Ljava/lang/Boolean;

    .line 178
    .line 179
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 180
    .line 181
    .line 182
    move-result v3

    .line 183
    if-nez v3, :cond_3

    .line 184
    .line 185
    invoke-interface {v1}, Lomh;->a()I

    .line 186
    .line 187
    .line 188
    move-result v3

    .line 189
    const/4 v4, 0x3

    .line 190
    if-eq v3, v4, :cond_a

    .line 191
    .line 192
    :cond_3
    sget-object v3, Lhwk;->t:Lomh;

    .line 193
    .line 194
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    check-cast v3, Ljava/lang/Boolean;

    .line 199
    .line 200
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 201
    .line 202
    .line 203
    move-result v3

    .line 204
    sget-object v4, Lrbw;->c:Lomh;

    .line 205
    .line 206
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v4

    .line 210
    check-cast v4, Ljava/lang/Boolean;

    .line 211
    .line 212
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 213
    .line 214
    .line 215
    move-result v4

    .line 216
    if-nez v3, :cond_4

    .line 217
    .line 218
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 219
    .line 220
    .line 221
    const v3, 0x7f140d80

    .line 222
    .line 223
    .line 224
    invoke-virtual {p2, v2, v3}, Lrfs;->e(II)V

    .line 225
    .line 226
    .line 227
    move v7, p1

    .line 228
    goto :goto_3

    .line 229
    :cond_4
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 230
    .line 231
    .line 232
    if-eqz v4, :cond_5

    .line 233
    .line 234
    invoke-virtual {p0, p2}, Lfdc;->d(Lrfs;)V

    .line 235
    .line 236
    .line 237
    :cond_5
    :goto_3
    if-nez v7, :cond_6

    .line 238
    .line 239
    if-nez v4, :cond_6

    .line 240
    .line 241
    invoke-virtual {p2, v2}, Lrfs;->g(I)V

    .line 242
    .line 243
    .line 244
    goto :goto_4

    .line 245
    :cond_6
    sget-object v2, Lnbr;->b:Lqpc;

    .line 246
    .line 247
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 248
    .line 249
    .line 250
    move-result v3

    .line 251
    if-nez v3, :cond_8

    .line 252
    .line 253
    if-eqz v7, :cond_7

    .line 254
    .line 255
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 256
    .line 257
    .line 258
    :cond_7
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 259
    .line 260
    .line 261
    :cond_8
    invoke-static {}, La;->ak()Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    if-eqz v0, :cond_9

    .line 266
    .line 267
    new-instance v0, Lfdb;

    .line 268
    .line 269
    invoke-direct {v0, p0, v7, p2, v4}, Lfdb;-><init>(Lfdc;ILrfs;Z)V

    .line 270
    .line 271
    .line 272
    new-instance v3, Lagi;

    .line 273
    .line 274
    const/4 v4, 0x4

    .line 275
    invoke-direct {v3, v7, p2, v4}, Lagi;-><init>(ILjava/lang/Object;I)V

    .line 276
    .line 277
    .line 278
    invoke-static {v0, v3, v2}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    iput-object v0, p0, Lfdc;->b:Lqpd;

    .line 283
    .line 284
    sget-object v2, Lnqi;->b:Lnqi;

    .line 285
    .line 286
    invoke-virtual {v0, v2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 287
    .line 288
    .line 289
    :cond_9
    if-eqz v7, :cond_b

    .line 290
    .line 291
    invoke-static {p2, p1, v1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 292
    .line 293
    .line 294
    goto :goto_4

    .line 295
    :cond_a
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {p2, v2}, Lrfs;->g(I)V

    .line 302
    .line 303
    .line 304
    :cond_b
    :goto_4
    const p1, 0x7f140a1c

    .line 305
    .line 306
    .line 307
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomTwoTargetSwitchPreference;

    .line 312
    .line 313
    if-eqz v1, :cond_c

    .line 314
    .line 315
    move-object v1, v0

    .line 316
    check-cast v1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomTwoTargetSwitchPreference;

    .line 317
    .line 318
    const v1, 0x7f140b46

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, v1}, Landroidx/preference/Preference;->S(I)V

    .line 322
    .line 323
    .line 324
    :cond_c
    const v0, 0x7f1408f8

    .line 325
    .line 326
    .line 327
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    const v2, 0x7f1408f9

    .line 332
    .line 333
    .line 334
    invoke-virtual {p2, v2}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    if-eqz v1, :cond_d

    .line 339
    .line 340
    if-eqz v3, :cond_d

    .line 341
    .line 342
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {p2, v2}, Lrfs;->g(I)V

    .line 346
    .line 347
    .line 348
    :cond_d
    sget-object v0, Liwl;->a:Lomh;

    .line 349
    .line 350
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    check-cast v0, Ljava/lang/Boolean;

    .line 355
    .line 356
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 357
    .line 358
    .line 359
    move-result v0

    .line 360
    const v1, 0x7f140959

    .line 361
    .line 362
    .line 363
    if-eqz v0, :cond_e

    .line 364
    .line 365
    sget-object v0, Liwl;->j:Lomh;

    .line 366
    .line 367
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v0

    .line 371
    check-cast v0, Ljava/lang/Boolean;

    .line 372
    .line 373
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 374
    .line 375
    .line 376
    move-result v0

    .line 377
    if-eqz v0, :cond_e

    .line 378
    .line 379
    invoke-virtual {p2, v1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 380
    .line 381
    .line 382
    move-result-object p2

    .line 383
    if-eqz p2, :cond_f

    .line 384
    .line 385
    new-instance v0, Lfio;

    .line 386
    .line 387
    const/4 v1, 0x1

    .line 388
    invoke-direct {v0, p2, v1}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    iput-object v0, p0, Lfdc;->d:Lqzl;

    .line 392
    .line 393
    iget-object p2, p0, Lfdc;->a:Lqzm;

    .line 394
    .line 395
    const-string v1, ""

    .line 396
    .line 397
    invoke-interface {v0, p2, v1}, Lqzl;->gp(Lqzm;Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    iget-object v0, p0, Lfdc;->d:Lqzl;

    .line 401
    .line 402
    invoke-virtual {p2, v0, p1}, Lqzm;->Z(Lqzl;I)V

    .line 403
    .line 404
    .line 405
    iget-object p0, p0, Lfdc;->d:Lqzl;

    .line 406
    .line 407
    const p1, 0x7f140a1d

    .line 408
    .line 409
    .line 410
    invoke-virtual {p2, p0, p1}, Lqzm;->Z(Lqzl;I)V

    .line 411
    .line 412
    .line 413
    goto :goto_5

    .line 414
    :cond_e
    const p0, 0x7f140b96

    .line 415
    .line 416
    .line 417
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 418
    .line 419
    .line 420
    invoke-virtual {p2, v1}, Lrfs;->g(I)V

    .line 421
    .line 422
    .line 423
    :cond_f
    :goto_5
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Lrfs;)V
    .locals 4

    .line 1
    const v0, 0x7f140ab4

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Lrfs;->j(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {}, Lhwn;->a()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-virtual {p1, v0, v1}, Lrfs;->i(IZ)V

    .line 12
    .line 13
    .line 14
    sget-object v1, Lhwk;->c:Lomh;

    .line 15
    .line 16
    invoke-static {p1, v0, v1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 17
    .line 18
    .line 19
    iget-object v1, p0, Lfdc;->a:Lqzm;

    .line 20
    .line 21
    const-string v2, "has_user_updated_jarvis_access_point_cooperative_mode_preference"

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    invoke-virtual {v1, v2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    if-eqz p1, :cond_0

    .line 35
    .line 36
    new-instance v0, Lfca;

    .line 37
    .line 38
    const/4 v1, 0x7

    .line 39
    invoke-direct {v0, p0, v1}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p1, Landroidx/preference/Preference;->o:Lcgj;

    .line 43
    .line 44
    :cond_0
    return-void
.end method
