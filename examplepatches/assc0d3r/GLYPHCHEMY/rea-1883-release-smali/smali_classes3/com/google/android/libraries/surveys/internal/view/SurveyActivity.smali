.class public Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;
.super Lck;
.source "PG"

# interfaces
.implements Lvtf;


# instance fields
.field public o:Lvte;

.field private final p:Lnd;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lck;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lvtb;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lvtb;-><init>(Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->p:Lnd;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final aB(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lvte;->i(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final aE()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final aF()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvte;->m()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final aG()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lvte;->j(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final ay(ZLac;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    iget-boolean v0, p0, Lvte;->j:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p2}, Lvtm;->m(Lac;)I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 12
    .line 13
    invoke-virtual {v0}, Lcql;->a()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-ne p2, v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lvte;->i(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final m()Landroid/app/Activity;
    .locals 0

    .line 1
    return-object p0
.end method

.method public final n()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvte;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    const v0, 0x7f0b2930

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lvte;->b(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Landroid/widget/ImageButton;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    const/16 v0, 0x8

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method protected final onCreate(Landroid/os/Bundle;)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-super/range {p0 .. p1}, Lck;->onCreate(Landroid/os/Bundle;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lvte;

    .line 9
    .line 10
    invoke-virtual {v0}, Laf;->fw()Laz;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    invoke-direct {v2, v0, v3, v0}, Lvte;-><init>(Landroid/app/Activity;Laz;Lvtf;)V

    .line 15
    .line 16
    .line 17
    iput-object v2, v0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 18
    .line 19
    sget-object v3, Lvri;->b:Landroid/content/Context;

    .line 20
    .line 21
    iget-object v4, v2, Lvte;->u:Landroid/app/Activity;

    .line 22
    .line 23
    if-nez v3, :cond_0

    .line 24
    .line 25
    invoke-virtual {v4}, Landroid/app/Activity;->finish()V

    .line 26
    .line 27
    .line 28
    goto/16 :goto_13

    .line 29
    .line 30
    :cond_0
    invoke-virtual {v4}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    const-string v5, "IsDismissing"

    .line 35
    .line 36
    const/4 v11, 0x0

    .line 37
    invoke-virtual {v3, v5, v11}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    if-eqz v5, :cond_1

    .line 42
    .line 43
    invoke-virtual {v4}, Landroid/app/Activity;->finish()V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_13

    .line 47
    .line 48
    :cond_1
    const-string v5, ""

    .line 49
    .line 50
    invoke-virtual {v4, v5}, Landroid/app/Activity;->setTitle(Ljava/lang/CharSequence;)V

    .line 51
    .line 52
    .line 53
    const-string v5, "TriggerId"

    .line 54
    .line 55
    invoke-virtual {v3, v5}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    const/4 v12, 0x0

    .line 60
    iput-object v12, v2, Lvte;->c:Labge;

    .line 61
    .line 62
    iput-object v12, v2, Lvte;->b:Labfp;

    .line 63
    .line 64
    sget-object v6, Lvri;->c:Lswj;

    .line 65
    .line 66
    sget-object v6, Lvri;->b:Landroid/content/Context;

    .line 67
    .line 68
    invoke-static {v6}, Labyb;->a(Landroid/content/Context;)Z

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    invoke-static {v6}, Lvri;->b(Z)Z

    .line 73
    .line 74
    .line 75
    move-result v6

    .line 76
    const-string v7, "SurveySession"

    .line 77
    .line 78
    const-string v8, "SurveyPayload"

    .line 79
    .line 80
    if-eqz v6, :cond_3

    .line 81
    .line 82
    invoke-virtual {v3, v8}, Landroid/content/Intent;->getByteArrayExtra(Ljava/lang/String;)[B

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    if-eqz v6, :cond_2

    .line 87
    .line 88
    sget-object v8, Labfp;->a:Labfp;

    .line 89
    .line 90
    invoke-static {v8, v6}, Lvrk;->c(Laayi;[B)Laayi;

    .line 91
    .line 92
    .line 93
    move-result-object v6

    .line 94
    check-cast v6, Labfp;

    .line 95
    .line 96
    iput-object v6, v2, Lvte;->b:Labfp;

    .line 97
    .line 98
    :cond_2
    invoke-virtual {v3, v7}, Landroid/content/Intent;->getByteArrayExtra(Ljava/lang/String;)[B

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    if-eqz v6, :cond_4

    .line 103
    .line 104
    sget-object v7, Labge;->a:Labge;

    .line 105
    .line 106
    invoke-static {v7, v6}, Lvrk;->c(Laayi;[B)Laayi;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    check-cast v6, Labge;

    .line 111
    .line 112
    iput-object v6, v2, Lvte;->c:Labge;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_3
    sget-object v6, Labfp;->a:Labfp;

    .line 116
    .line 117
    invoke-virtual {v3, v8}, Landroid/content/Intent;->getByteArrayExtra(Ljava/lang/String;)[B

    .line 118
    .line 119
    .line 120
    move-result-object v8

    .line 121
    invoke-static {v6, v8}, Lvrk;->c(Laayi;[B)Laayi;

    .line 122
    .line 123
    .line 124
    move-result-object v6

    .line 125
    check-cast v6, Labfp;

    .line 126
    .line 127
    iput-object v6, v2, Lvte;->b:Labfp;

    .line 128
    .line 129
    sget-object v6, Labge;->a:Labge;

    .line 130
    .line 131
    invoke-virtual {v3, v7}, Landroid/content/Intent;->getByteArrayExtra(Ljava/lang/String;)[B

    .line 132
    .line 133
    .line 134
    move-result-object v7

    .line 135
    invoke-static {v6, v7}, Lvrk;->c(Laayi;[B)Laayi;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    check-cast v6, Labge;

    .line 140
    .line 141
    iput-object v6, v2, Lvte;->c:Labge;

    .line 142
    .line 143
    :cond_4
    :goto_0
    const-string v6, "IsSubmitting"

    .line 144
    .line 145
    const-string v7, "Answer"

    .line 146
    .line 147
    if-eqz v1, :cond_5

    .line 148
    .line 149
    invoke-virtual {v1, v7}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 150
    .line 151
    .line 152
    move-result-object v7

    .line 153
    check-cast v7, Lvqt;

    .line 154
    .line 155
    iput-object v7, v2, Lvte;->e:Lvqt;

    .line 156
    .line 157
    invoke-virtual {v1, v6}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 158
    .line 159
    .line 160
    move-result v6

    .line 161
    iput-boolean v6, v2, Lvte;->j:Z

    .line 162
    .line 163
    const-string v6, "SingleSelectOrdinalAnswerMappings"

    .line 164
    .line 165
    invoke-virtual {v1, v6}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 166
    .line 167
    .line 168
    move-result-object v6

    .line 169
    iput-object v6, v2, Lvte;->f:Landroid/os/Bundle;

    .line 170
    .line 171
    iget-object v6, v2, Lvte;->f:Landroid/os/Bundle;

    .line 172
    .line 173
    if-nez v6, :cond_6

    .line 174
    .line 175
    new-instance v6, Landroid/os/Bundle;

    .line 176
    .line 177
    invoke-direct {v6}, Landroid/os/Bundle;-><init>()V

    .line 178
    .line 179
    .line 180
    iput-object v6, v2, Lvte;->f:Landroid/os/Bundle;

    .line 181
    .line 182
    goto :goto_1

    .line 183
    :cond_5
    invoke-virtual {v3, v7}, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 184
    .line 185
    .line 186
    move-result-object v7

    .line 187
    check-cast v7, Lvqt;

    .line 188
    .line 189
    iput-object v7, v2, Lvte;->e:Lvqt;

    .line 190
    .line 191
    invoke-virtual {v3, v6, v11}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 192
    .line 193
    .line 194
    move-result v6

    .line 195
    iput-boolean v6, v2, Lvte;->j:Z

    .line 196
    .line 197
    :cond_6
    :goto_1
    const-string v6, "IgnoreFirstQuestion"

    .line 198
    .line 199
    invoke-virtual {v3, v6, v11}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 200
    .line 201
    .line 202
    move-result v6

    .line 203
    iput-boolean v6, v2, Lvte;->s:Z

    .line 204
    .line 205
    const-string v6, "keepNextButtonForLastQuestion"

    .line 206
    .line 207
    invoke-virtual {v3, v6, v11}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 208
    .line 209
    .line 210
    move-result v6

    .line 211
    iput-boolean v6, v2, Lvte;->m:Z

    .line 212
    .line 213
    const-string v6, "isCarDisplayFullyReachable"

    .line 214
    .line 215
    const/4 v13, 0x1

    .line 216
    invoke-virtual {v3, v6, v13}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 217
    .line 218
    .line 219
    move-result v6

    .line 220
    iput-boolean v6, v2, Lvte;->n:Z

    .line 221
    .line 222
    const-string v6, "isCarDisplayRightOfUser"

    .line 223
    .line 224
    invoke-virtual {v3, v6, v13}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 225
    .line 226
    .line 227
    move-result v6

    .line 228
    iput-boolean v6, v2, Lvte;->o:Z

    .line 229
    .line 230
    const-string v6, "LogoResId"

    .line 231
    .line 232
    invoke-virtual {v3, v6}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 233
    .line 234
    .line 235
    move-result v7

    .line 236
    if-eqz v7, :cond_7

    .line 237
    .line 238
    invoke-virtual {v3, v6, v11}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 239
    .line 240
    .line 241
    move-result v6

    .line 242
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    goto :goto_2

    .line 247
    :cond_7
    move-object v6, v12

    .line 248
    :goto_2
    iput-object v6, v2, Lvte;->r:Ljava/lang/Integer;

    .line 249
    .line 250
    if-eqz v5, :cond_2f

    .line 251
    .line 252
    iget-object v6, v2, Lvte;->b:Labfp;

    .line 253
    .line 254
    if-eqz v6, :cond_2f

    .line 255
    .line 256
    iget-object v6, v6, Labfp;->g:Laaxu;

    .line 257
    .line 258
    invoke-interface {v6}, Laaxu;->size()I

    .line 259
    .line 260
    .line 261
    move-result v6

    .line 262
    if-eqz v6, :cond_2f

    .line 263
    .line 264
    iget-object v6, v2, Lvte;->e:Lvqt;

    .line 265
    .line 266
    if-eqz v6, :cond_2f

    .line 267
    .line 268
    iget-object v6, v2, Lvte;->c:Labge;

    .line 269
    .line 270
    if-eqz v6, :cond_2f

    .line 271
    .line 272
    iget-object v6, v2, Lvte;->b:Labfp;

    .line 273
    .line 274
    iget-object v6, v6, Labfp;->c:Labfl;

    .line 275
    .line 276
    if-nez v6, :cond_8

    .line 277
    .line 278
    sget-object v6, Labfl;->a:Labfl;

    .line 279
    .line 280
    :cond_8
    iget-boolean v6, v6, Labfl;->b:Z

    .line 281
    .line 282
    if-nez v6, :cond_9

    .line 283
    .line 284
    iget-boolean v6, v2, Lvte;->s:Z

    .line 285
    .line 286
    if-nez v6, :cond_9

    .line 287
    .line 288
    move v6, v11

    .line 289
    goto :goto_3

    .line 290
    :cond_9
    move v6, v13

    .line 291
    :goto_3
    invoke-static {}, Lvri;->d()Z

    .line 292
    .line 293
    .line 294
    move-result v7

    .line 295
    if-eqz v7, :cond_b

    .line 296
    .line 297
    invoke-virtual {v2}, Lvte;->c()Lvqs;

    .line 298
    .line 299
    .line 300
    move-result-object v7

    .line 301
    if-eqz v7, :cond_e

    .line 302
    .line 303
    if-nez v1, :cond_a

    .line 304
    .line 305
    if-nez v6, :cond_c

    .line 306
    .line 307
    move v6, v11

    .line 308
    :cond_a
    sget-object v8, Lswj;->a:Lacjv;

    .line 309
    .line 310
    invoke-virtual {v8, v7}, Lacjv;->k(Lvqs;)V

    .line 311
    .line 312
    .line 313
    goto :goto_5

    .line 314
    :cond_b
    if-nez v1, :cond_d

    .line 315
    .line 316
    if-nez v6, :cond_c

    .line 317
    .line 318
    move v6, v11

    .line 319
    goto :goto_4

    .line 320
    :cond_c
    move v6, v13

    .line 321
    goto :goto_5

    .line 322
    :cond_d
    :goto_4
    sget-object v7, Lswj;->a:Lacjv;

    .line 323
    .line 324
    invoke-virtual {v7}, Lacjv;->j()V

    .line 325
    .line 326
    .line 327
    :cond_e
    :goto_5
    sget-wide v7, Lvrk;->a:J

    .line 328
    .line 329
    new-instance v7, Limy;

    .line 330
    .line 331
    iget-object v8, v2, Lvte;->c:Labge;

    .line 332
    .line 333
    invoke-direct {v7, v4, v5, v8}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 334
    .line 335
    .line 336
    iput-object v7, v2, Lvte;->x:Limy;

    .line 337
    .line 338
    invoke-virtual {v4}, Landroid/app/Activity;->getTheme()Landroid/content/res/Resources$Theme;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    const v7, 0x7f150cf9

    .line 343
    .line 344
    .line 345
    invoke-virtual {v5, v7, v11}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 346
    .line 347
    .line 348
    const v5, 0x7f0e07bf

    .line 349
    .line 350
    .line 351
    invoke-virtual {v4, v5}, Landroid/app/Activity;->setContentView(I)V

    .line 352
    .line 353
    .line 354
    const v5, 0x7f0b2937

    .line 355
    .line 356
    .line 357
    invoke-virtual {v2, v5}, Lvte;->b(I)Landroid/view/View;

    .line 358
    .line 359
    .line 360
    move-result-object v5

    .line 361
    check-cast v5, Landroid/widget/ScrollView;

    .line 362
    .line 363
    iput-object v5, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 364
    .line 365
    const v5, 0x7f0b2931

    .line 366
    .line 367
    .line 368
    invoke-virtual {v2, v5}, Lvte;->b(I)Landroid/view/View;

    .line 369
    .line 370
    .line 371
    move-result-object v5

    .line 372
    check-cast v5, Landroid/widget/LinearLayout;

    .line 373
    .line 374
    iput-object v5, v2, Lvte;->i:Landroid/widget/LinearLayout;

    .line 375
    .line 376
    const v5, 0x7f0b2941

    .line 377
    .line 378
    .line 379
    invoke-virtual {v2, v5}, Lvte;->b(I)Landroid/view/View;

    .line 380
    .line 381
    .line 382
    move-result-object v5

    .line 383
    check-cast v5, Lcom/google/android/material/card/MaterialCardView;

    .line 384
    .line 385
    iput-object v5, v2, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 386
    .line 387
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 388
    .line 389
    const/16 v7, 0x23

    .line 390
    .line 391
    if-lt v5, v7, :cond_12

    .line 392
    .line 393
    const v5, 0x7f0b033d

    .line 394
    .line 395
    .line 396
    invoke-virtual {v2, v5}, Lvte;->b(I)Landroid/view/View;

    .line 397
    .line 398
    .line 399
    move-result-object v5

    .line 400
    check-cast v5, Landroid/widget/FrameLayout;

    .line 401
    .line 402
    new-array v7, v13, [Lvrn;

    .line 403
    .line 404
    sget-object v8, Lvrn;->d:Lvrn;

    .line 405
    .line 406
    aput-object v8, v7, v11

    .line 407
    .line 408
    const-string v9, "view"

    .line 409
    .line 410
    invoke-static {v5, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    sget-object v10, Lvrn;->a:Lvrn;

    .line 414
    .line 415
    invoke-static {v7, v10}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    move-result v15

    .line 419
    sget-object v10, Lvrn;->c:Lvrn;

    .line 420
    .line 421
    invoke-static {v7, v10}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 422
    .line 423
    .line 424
    move-result v16

    .line 425
    sget-object v10, Lvrn;->b:Lvrn;

    .line 426
    .line 427
    invoke-static {v7, v10}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 428
    .line 429
    .line 430
    move-result v17

    .line 431
    invoke-static {v7, v8}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 432
    .line 433
    .line 434
    move-result v18

    .line 435
    invoke-static {v5, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    invoke-virtual {v5, v11}, Landroid/view/View;->setFitsSystemWindows(Z)V

    .line 439
    .line 440
    .line 441
    instance-of v7, v5, Landroid/view/ViewGroup;

    .line 442
    .line 443
    if-eq v13, v7, :cond_f

    .line 444
    .line 445
    move-object v7, v12

    .line 446
    goto :goto_6

    .line 447
    :cond_f
    move-object v7, v5

    .line 448
    :goto_6
    if-eqz v7, :cond_10

    .line 449
    .line 450
    invoke-virtual {v7, v11}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 451
    .line 452
    .line 453
    :cond_10
    invoke-virtual {v5}, Landroid/view/View;->getPaddingLeft()I

    .line 454
    .line 455
    .line 456
    move-result v7

    .line 457
    invoke-virtual {v5}, Landroid/view/View;->getPaddingTop()I

    .line 458
    .line 459
    .line 460
    move-result v8

    .line 461
    invoke-virtual {v5}, Landroid/view/View;->getPaddingRight()I

    .line 462
    .line 463
    .line 464
    move-result v9

    .line 465
    invoke-virtual {v5}, Landroid/view/View;->getPaddingBottom()I

    .line 466
    .line 467
    .line 468
    move-result v10

    .line 469
    invoke-static {v7, v8, v9, v10}, Lbkz;->e(IIII)Lbkz;

    .line 470
    .line 471
    .line 472
    move-result-object v19

    .line 473
    new-instance v14, Lvrm;

    .line 474
    .line 475
    move-object/from16 v20, v5

    .line 476
    .line 477
    invoke-direct/range {v14 .. v20}, Lvrm;-><init>(ZZZZLbkz;Landroid/view/View;)V

    .line 478
    .line 479
    .line 480
    sget-object v7, Lboz;->a:[I

    .line 481
    .line 482
    invoke-static {v5, v14}, Lbop;->c(Landroid/view/View;Lbnw;)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v5}, Landroid/view/View;->isAttachedToWindow()Z

    .line 486
    .line 487
    .line 488
    move-result v7

    .line 489
    if-eqz v7, :cond_11

    .line 490
    .line 491
    invoke-virtual {v5}, Landroid/view/View;->requestApplyInsets()V

    .line 492
    .line 493
    .line 494
    goto :goto_7

    .line 495
    :cond_11
    new-instance v7, Lvro;

    .line 496
    .line 497
    invoke-direct {v7, v11}, Lvro;-><init>(I)V

    .line 498
    .line 499
    .line 500
    invoke-virtual {v5, v7}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 501
    .line 502
    .line 503
    :cond_12
    :goto_7
    iget-object v5, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 504
    .line 505
    invoke-virtual {v5}, Landroid/widget/ScrollView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 506
    .line 507
    .line 508
    move-result-object v5

    .line 509
    check-cast v5, Landroid/widget/FrameLayout$LayoutParams;

    .line 510
    .line 511
    iget-object v7, v2, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 512
    .line 513
    invoke-virtual {v7}, Lcom/google/android/material/card/MaterialCardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 514
    .line 515
    .line 516
    move-result-object v7

    .line 517
    check-cast v7, Landroid/widget/FrameLayout$LayoutParams;

    .line 518
    .line 519
    iget-object v8, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 520
    .line 521
    invoke-virtual {v8}, Landroid/widget/ScrollView;->getContext()Landroid/content/Context;

    .line 522
    .line 523
    .line 524
    move-result-object v8

    .line 525
    invoke-static {v8}, Lvrc;->d(Landroid/content/Context;)Z

    .line 526
    .line 527
    .line 528
    move-result v8

    .line 529
    if-eqz v8, :cond_15

    .line 530
    .line 531
    iget-boolean v8, v2, Lvte;->n:Z

    .line 532
    .line 533
    if-nez v8, :cond_14

    .line 534
    .line 535
    iget-object v8, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 536
    .line 537
    invoke-virtual {v8}, Landroid/widget/ScrollView;->getContext()Landroid/content/Context;

    .line 538
    .line 539
    .line 540
    move-result-object v8

    .line 541
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 542
    .line 543
    .line 544
    move-result-object v8

    .line 545
    const v9, 0x7f07094c

    .line 546
    .line 547
    .line 548
    invoke-virtual {v8, v9}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 549
    .line 550
    .line 551
    move-result v8

    .line 552
    iput v8, v5, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 553
    .line 554
    iget-boolean v8, v2, Lvte;->o:Z

    .line 555
    .line 556
    if-eq v13, v8, :cond_13

    .line 557
    .line 558
    const/16 v8, 0x55

    .line 559
    .line 560
    goto :goto_8

    .line 561
    :cond_13
    const/16 v8, 0x53

    .line 562
    .line 563
    :goto_8
    iput v8, v5, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 564
    .line 565
    :cond_14
    const/4 v8, -0x2

    .line 566
    iput v8, v7, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 567
    .line 568
    goto :goto_9

    .line 569
    :cond_15
    iget-object v8, v2, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 570
    .line 571
    invoke-virtual {v8}, Lcom/google/android/material/card/MaterialCardView;->getContext()Landroid/content/Context;

    .line 572
    .line 573
    .line 574
    move-result-object v8

    .line 575
    invoke-static {v8}, Lvrc;->a(Landroid/content/Context;)I

    .line 576
    .line 577
    .line 578
    move-result v8

    .line 579
    iput v8, v7, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 580
    .line 581
    :goto_9
    iget-object v8, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 582
    .line 583
    invoke-virtual {v8, v5}, Landroid/widget/ScrollView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 584
    .line 585
    .line 586
    iget-object v5, v2, Lvte;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 587
    .line 588
    invoke-virtual {v5, v7}, Lcom/google/android/material/card/MaterialCardView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 589
    .line 590
    .line 591
    iget-object v5, v2, Lvte;->g:Landroid/widget/ScrollView;

    .line 592
    .line 593
    invoke-virtual {v5, v11}, Landroid/widget/ScrollView;->setFocusable(Z)V

    .line 594
    .line 595
    .line 596
    iget-object v5, v2, Lvte;->e:Lvqt;

    .line 597
    .line 598
    iget-object v5, v5, Lvqt;->b:Ljava/lang/String;

    .line 599
    .line 600
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 601
    .line 602
    .line 603
    move-result v5

    .line 604
    if-eqz v5, :cond_16

    .line 605
    .line 606
    move-object v5, v12

    .line 607
    goto :goto_a

    .line 608
    :cond_16
    iget-object v5, v2, Lvte;->e:Lvqt;

    .line 609
    .line 610
    iget-object v5, v5, Lvqt;->b:Ljava/lang/String;

    .line 611
    .line 612
    :goto_a
    const v14, 0x7f0b2930

    .line 613
    .line 614
    .line 615
    invoke-virtual {v2, v14}, Lvte;->b(I)Landroid/view/View;

    .line 616
    .line 617
    .line 618
    move-result-object v7

    .line 619
    check-cast v7, Landroid/widget/ImageButton;

    .line 620
    .line 621
    invoke-static {v4}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 622
    .line 623
    .line 624
    move-result-object v8

    .line 625
    invoke-virtual {v7, v8}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 626
    .line 627
    .line 628
    new-instance v8, Looy;

    .line 629
    .line 630
    const/16 v9, 0x14

    .line 631
    .line 632
    invoke-direct {v8, v2, v5, v9, v12}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 633
    .line 634
    .line 635
    invoke-virtual {v7, v8}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 636
    .line 637
    .line 638
    const-string v7, "StartingQuestionIndex"

    .line 639
    .line 640
    invoke-virtual {v3, v7, v13}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 641
    .line 642
    .line 643
    move-result v7

    .line 644
    iput v7, v2, Lvte;->l:I

    .line 645
    .line 646
    invoke-virtual {v2}, Lvte;->m()Z

    .line 647
    .line 648
    .line 649
    move-result v15

    .line 650
    invoke-virtual {v4}, Landroid/app/Activity;->getLayoutInflater()Landroid/view/LayoutInflater;

    .line 651
    .line 652
    .line 653
    move-result-object v7

    .line 654
    const v8, 0x7f0e07c0

    .line 655
    .line 656
    .line 657
    iget-object v9, v2, Lvte;->i:Landroid/widget/LinearLayout;

    .line 658
    .line 659
    invoke-virtual {v7, v8, v9}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 660
    .line 661
    .line 662
    sget-object v7, Lvri;->c:Lswj;

    .line 663
    .line 664
    sget-object v7, Lvri;->b:Landroid/content/Context;

    .line 665
    .line 666
    invoke-static {v7}, Labyd;->b(Landroid/content/Context;)Z

    .line 667
    .line 668
    .line 669
    move-result v7

    .line 670
    invoke-static {v7}, Lvri;->b(Z)Z

    .line 671
    .line 672
    .line 673
    move-result v7

    .line 674
    if-eqz v7, :cond_17

    .line 675
    .line 676
    invoke-virtual {v2, v15}, Lvte;->j(Z)V

    .line 677
    .line 678
    .line 679
    goto :goto_b

    .line 680
    :cond_17
    if-nez v15, :cond_18

    .line 681
    .line 682
    invoke-virtual {v2, v11}, Lvte;->j(Z)V

    .line 683
    .line 684
    .line 685
    :cond_18
    :goto_b
    const/4 v7, 0x2

    .line 686
    if-eqz v6, :cond_19

    .line 687
    .line 688
    invoke-virtual {v2}, Lvte;->p()V

    .line 689
    .line 690
    .line 691
    move-object v6, v5

    .line 692
    move v12, v7

    .line 693
    goto/16 :goto_11

    .line 694
    .line 695
    :cond_19
    new-instance v10, Lvtd;

    .line 696
    .line 697
    invoke-direct {v10, v2, v5, v11}, Lvtd;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 698
    .line 699
    .line 700
    iget-object v6, v2, Lvte;->b:Labfp;

    .line 701
    .line 702
    iget-object v6, v6, Labfp;->i:Labfm;

    .line 703
    .line 704
    if-nez v6, :cond_1a

    .line 705
    .line 706
    sget-object v6, Labfm;->a:Labfm;

    .line 707
    .line 708
    :cond_1a
    iget v6, v6, Labfm;->b:I

    .line 709
    .line 710
    and-int/2addr v6, v13

    .line 711
    if-eqz v6, :cond_1d

    .line 712
    .line 713
    iget-object v6, v2, Lvte;->b:Labfp;

    .line 714
    .line 715
    iget-object v6, v6, Labfp;->i:Labfm;

    .line 716
    .line 717
    if-nez v6, :cond_1b

    .line 718
    .line 719
    sget-object v6, Labfm;->a:Labfm;

    .line 720
    .line 721
    :cond_1b
    iget-object v6, v6, Labfm;->c:Ljava/lang/String;

    .line 722
    .line 723
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 724
    .line 725
    .line 726
    move-result v6

    .line 727
    if-lez v6, :cond_1d

    .line 728
    .line 729
    iget-object v6, v2, Lvte;->b:Labfp;

    .line 730
    .line 731
    iget-object v6, v6, Labfp;->i:Labfm;

    .line 732
    .line 733
    if-nez v6, :cond_1c

    .line 734
    .line 735
    sget-object v6, Labfm;->a:Labfm;

    .line 736
    .line 737
    :cond_1c
    iget-object v6, v6, Labfm;->c:Ljava/lang/String;

    .line 738
    .line 739
    goto :goto_c

    .line 740
    :cond_1d
    move-object v6, v12

    .line 741
    :goto_c
    iget-object v8, v2, Lvte;->b:Labfp;

    .line 742
    .line 743
    iget-object v8, v8, Labfp;->i:Labfm;

    .line 744
    .line 745
    if-nez v8, :cond_1e

    .line 746
    .line 747
    sget-object v9, Labfm;->a:Labfm;

    .line 748
    .line 749
    goto :goto_d

    .line 750
    :cond_1e
    move-object v9, v8

    .line 751
    :goto_d
    iget v9, v9, Labfm;->b:I

    .line 752
    .line 753
    and-int/2addr v9, v7

    .line 754
    if-eqz v9, :cond_21

    .line 755
    .line 756
    if-nez v8, :cond_1f

    .line 757
    .line 758
    sget-object v8, Labfm;->a:Labfm;

    .line 759
    .line 760
    :cond_1f
    iget-object v8, v8, Labfm;->d:Ljava/lang/String;

    .line 761
    .line 762
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 763
    .line 764
    .line 765
    move-result v8

    .line 766
    if-lez v8, :cond_21

    .line 767
    .line 768
    iget-object v8, v2, Lvte;->b:Labfp;

    .line 769
    .line 770
    iget-object v8, v8, Labfp;->i:Labfm;

    .line 771
    .line 772
    if-nez v8, :cond_20

    .line 773
    .line 774
    sget-object v8, Labfm;->a:Labfm;

    .line 775
    .line 776
    :cond_20
    iget-object v8, v8, Labfm;->d:Ljava/lang/String;

    .line 777
    .line 778
    goto :goto_e

    .line 779
    :cond_21
    move-object v8, v12

    .line 780
    :goto_e
    iget-object v9, v2, Lvte;->b:Labfp;

    .line 781
    .line 782
    iget-object v9, v9, Labfp;->i:Labfm;

    .line 783
    .line 784
    if-nez v9, :cond_22

    .line 785
    .line 786
    sget-object v16, Labfm;->a:Labfm;

    .line 787
    .line 788
    move-object/from16 v7, v16

    .line 789
    .line 790
    goto :goto_f

    .line 791
    :cond_22
    move-object v7, v9

    .line 792
    :goto_f
    iget v7, v7, Labfm;->b:I

    .line 793
    .line 794
    and-int/lit8 v7, v7, 0x4

    .line 795
    .line 796
    if-eqz v7, :cond_25

    .line 797
    .line 798
    if-nez v9, :cond_23

    .line 799
    .line 800
    sget-object v9, Labfm;->a:Labfm;

    .line 801
    .line 802
    :cond_23
    iget-object v7, v9, Labfm;->e:Ljava/lang/String;

    .line 803
    .line 804
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 805
    .line 806
    .line 807
    move-result v7

    .line 808
    if-lez v7, :cond_25

    .line 809
    .line 810
    iget-object v7, v2, Lvte;->b:Labfp;

    .line 811
    .line 812
    iget-object v7, v7, Labfp;->i:Labfm;

    .line 813
    .line 814
    if-nez v7, :cond_24

    .line 815
    .line 816
    sget-object v7, Labfm;->a:Labfm;

    .line 817
    .line 818
    :cond_24
    iget-object v7, v7, Labfm;->e:Ljava/lang/String;

    .line 819
    .line 820
    move-object v9, v7

    .line 821
    goto :goto_10

    .line 822
    :cond_25
    move-object v9, v12

    .line 823
    :goto_10
    const v7, 0x7f0b2934

    .line 824
    .line 825
    .line 826
    invoke-virtual {v2, v7}, Lvte;->b(I)Landroid/view/View;

    .line 827
    .line 828
    .line 829
    move-result-object v7

    .line 830
    check-cast v7, Landroid/widget/TextView;

    .line 831
    .line 832
    move-object v12, v6

    .line 833
    move-object v6, v5

    .line 834
    move-object v5, v7

    .line 835
    move-object v7, v12

    .line 836
    const/4 v12, 0x2

    .line 837
    invoke-static/range {v4 .. v10}, Lswj;->s(Landroid/app/Activity;Landroid/widget/TextView;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lvrg;)V

    .line 838
    .line 839
    .line 840
    :goto_11
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 841
    .line 842
    const-class v7, Lvqh;

    .line 843
    .line 844
    const/16 v8, 0x22

    .line 845
    .line 846
    const-string v9, "SurveyCompletionStyle"

    .line 847
    .line 848
    if-lt v5, v8, :cond_26

    .line 849
    .line 850
    invoke-static {v3, v9, v7}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;

    .line 851
    .line 852
    .line 853
    move-result-object v5

    .line 854
    goto :goto_12

    .line 855
    :cond_26
    invoke-virtual {v3, v9}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;)Ljava/io/Serializable;

    .line 856
    .line 857
    .line 858
    move-result-object v5

    .line 859
    invoke-virtual {v7, v5}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 860
    .line 861
    .line 862
    move-result v7

    .line 863
    if-nez v7, :cond_27

    .line 864
    .line 865
    const/4 v5, 0x0

    .line 866
    :cond_27
    :goto_12
    check-cast v5, Lvqh;

    .line 867
    .line 868
    iput-object v5, v2, Lvte;->t:Lvqh;

    .line 869
    .line 870
    iget-object v5, v2, Lvte;->t:Lvqh;

    .line 871
    .line 872
    new-instance v16, Lvtm;

    .line 873
    .line 874
    iget-object v7, v2, Lvte;->w:Laz;

    .line 875
    .line 876
    iget-object v8, v2, Lvte;->b:Labfp;

    .line 877
    .line 878
    iget-object v9, v2, Lvte;->r:Ljava/lang/Integer;

    .line 879
    .line 880
    iget-boolean v10, v2, Lvte;->s:Z

    .line 881
    .line 882
    iget-object v14, v2, Lvte;->e:Lvqt;

    .line 883
    .line 884
    invoke-static {v10, v8, v14}, Lvxv;->o(ZLabfp;Lvqt;)Z

    .line 885
    .line 886
    .line 887
    move-result v21

    .line 888
    iget v14, v2, Lvte;->l:I

    .line 889
    .line 890
    move-object/from16 v22, v5

    .line 891
    .line 892
    move-object/from16 v17, v7

    .line 893
    .line 894
    move-object/from16 v18, v8

    .line 895
    .line 896
    move-object/from16 v19, v9

    .line 897
    .line 898
    move/from16 v20, v10

    .line 899
    .line 900
    move/from16 v23, v14

    .line 901
    .line 902
    invoke-direct/range {v16 .. v23}, Lvtm;-><init>(Laz;Labfp;Ljava/lang/Integer;ZZLvqh;I)V

    .line 903
    .line 904
    .line 905
    move-object/from16 v5, v16

    .line 906
    .line 907
    const v7, 0x7f0b2962

    .line 908
    .line 909
    .line 910
    invoke-virtual {v2, v7}, Lvte;->b(I)Landroid/view/View;

    .line 911
    .line 912
    .line 913
    move-result-object v7

    .line 914
    check-cast v7, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 915
    .line 916
    iput-object v7, v2, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 917
    .line 918
    iget-object v7, v2, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 919
    .line 920
    iget-object v8, v2, Lvte;->v:Lvtf;

    .line 921
    .line 922
    iput-object v8, v7, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->h:Lvtf;

    .line 923
    .line 924
    invoke-virtual {v7, v5}, Lcql;->k(Lcqb;)V

    .line 925
    .line 926
    .line 927
    iget-object v5, v2, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 928
    .line 929
    invoke-virtual {v5, v12}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->setImportantForAccessibility(I)V

    .line 930
    .line 931
    .line 932
    if-eqz v1, :cond_28

    .line 933
    .line 934
    iget-object v5, v2, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 935
    .line 936
    const-string v7, "CurrentQuestionIndexForViewPager"

    .line 937
    .line 938
    invoke-virtual {v1, v7}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 939
    .line 940
    .line 941
    move-result v1

    .line 942
    invoke-virtual {v5, v1}, Lcql;->l(I)V

    .line 943
    .line 944
    .line 945
    :cond_28
    if-eqz v15, :cond_29

    .line 946
    .line 947
    invoke-virtual {v2}, Lvte;->k()V

    .line 948
    .line 949
    .line 950
    :cond_29
    iget-object v1, v2, Lvte;->i:Landroid/widget/LinearLayout;

    .line 951
    .line 952
    invoke-virtual {v1, v11}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 953
    .line 954
    .line 955
    iget-object v1, v2, Lvte;->i:Landroid/widget/LinearLayout;

    .line 956
    .line 957
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->forceLayout()V

    .line 958
    .line 959
    .line 960
    iget-boolean v1, v2, Lvte;->s:Z

    .line 961
    .line 962
    if-eqz v1, :cond_2a

    .line 963
    .line 964
    invoke-virtual {v2}, Lvte;->h()V

    .line 965
    .line 966
    .line 967
    invoke-virtual {v2}, Lvte;->l()V

    .line 968
    .line 969
    .line 970
    const/4 v1, 0x5

    .line 971
    invoke-virtual {v2, v1}, Lvte;->o(I)V

    .line 972
    .line 973
    .line 974
    :cond_2a
    const v1, 0x7f0b293b

    .line 975
    .line 976
    .line 977
    if-eqz v15, :cond_2b

    .line 978
    .line 979
    invoke-virtual {v2, v1}, Lvte;->b(I)Landroid/view/View;

    .line 980
    .line 981
    .line 982
    move-result-object v5

    .line 983
    check-cast v5, Lcom/google/android/material/button/MaterialButton;

    .line 984
    .line 985
    new-instance v7, Lvtk;

    .line 986
    .line 987
    invoke-direct {v7, v2, v6, v13}, Lvtk;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 988
    .line 989
    .line 990
    invoke-virtual {v5, v7}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 991
    .line 992
    .line 993
    :cond_2b
    invoke-virtual {v4}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    .line 994
    .line 995
    .line 996
    move-result-object v4

    .line 997
    invoke-virtual {v4, v12}, Landroid/view/Window;->addFlags(I)V

    .line 998
    .line 999
    .line 1000
    const/16 v5, 0x20

    .line 1001
    .line 1002
    invoke-virtual {v4, v5}, Landroid/view/Window;->clearFlags(I)V

    .line 1003
    .line 1004
    .line 1005
    const/high16 v5, 0x40000

    .line 1006
    .line 1007
    invoke-virtual {v4, v5}, Landroid/view/Window;->addFlags(I)V

    .line 1008
    .line 1009
    .line 1010
    const v5, 0x3ecccccd    # 0.4f

    .line 1011
    .line 1012
    .line 1013
    invoke-virtual {v4, v5}, Landroid/view/Window;->setDimAmount(F)V

    .line 1014
    .line 1015
    .line 1016
    const v4, 0x7f0b2930

    .line 1017
    .line 1018
    .line 1019
    invoke-virtual {v2, v4}, Lvte;->b(I)Landroid/view/View;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v4

    .line 1023
    invoke-virtual {v4, v11}, Landroid/view/View;->setVisibility(I)V

    .line 1024
    .line 1025
    .line 1026
    iget-object v4, v2, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 1027
    .line 1028
    if-eqz v4, :cond_2d

    .line 1029
    .line 1030
    invoke-virtual {v4}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->z()Z

    .line 1031
    .line 1032
    .line 1033
    move-result v4

    .line 1034
    if-eqz v4, :cond_2d

    .line 1035
    .line 1036
    iget-object v4, v2, Lvte;->b:Labfp;

    .line 1037
    .line 1038
    iget-object v4, v4, Labfp;->c:Labfl;

    .line 1039
    .line 1040
    if-nez v4, :cond_2c

    .line 1041
    .line 1042
    sget-object v4, Labfl;->a:Labfl;

    .line 1043
    .line 1044
    :cond_2c
    iget-boolean v4, v4, Labfl;->b:Z

    .line 1045
    .line 1046
    if-nez v4, :cond_2d

    .line 1047
    .line 1048
    invoke-virtual {v2, v12}, Lvte;->o(I)V

    .line 1049
    .line 1050
    .line 1051
    :cond_2d
    const-string v4, "IsPausing"

    .line 1052
    .line 1053
    invoke-virtual {v3, v4}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 1054
    .line 1055
    .line 1056
    move-result v5

    .line 1057
    if-eqz v5, :cond_30

    .line 1058
    .line 1059
    invoke-virtual {v2, v1}, Lvte;->b(I)Landroid/view/View;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v1

    .line 1063
    check-cast v1, Lcom/google/android/material/button/MaterialButton;

    .line 1064
    .line 1065
    if-eqz v1, :cond_2e

    .line 1066
    .line 1067
    invoke-virtual {v1}, Lcom/google/android/material/button/MaterialButton;->isEnabled()Z

    .line 1068
    .line 1069
    .line 1070
    move-result v1

    .line 1071
    iput-boolean v1, v2, Lvte;->k:Z

    .line 1072
    .line 1073
    :cond_2e
    invoke-virtual {v3, v4, v11}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 1074
    .line 1075
    .line 1076
    move-result v1

    .line 1077
    invoke-virtual {v2, v1}, Lvte;->g(Z)V

    .line 1078
    .line 1079
    .line 1080
    goto :goto_13

    .line 1081
    :cond_2f
    const-string v1, "SurveyActivityImpl"

    .line 1082
    .line 1083
    const-string v2, "Required EXTRAS not found in the intent, bailing out."

    .line 1084
    .line 1085
    invoke-static {v1, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1086
    .line 1087
    .line 1088
    invoke-virtual {v4}, Landroid/app/Activity;->finish()V

    .line 1089
    .line 1090
    .line 1091
    :cond_30
    :goto_13
    invoke-virtual {v0}, Lmr;->r()Lapc;

    .line 1092
    .line 1093
    .line 1094
    move-result-object v1

    .line 1095
    iget-object v2, v0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->p:Lnd;

    .line 1096
    .line 1097
    invoke-virtual {v1, v0, v2}, Lapc;->d(Lcdh;Lnd;)V

    .line 1098
    .line 1099
    .line 1100
    return-void
.end method

.method protected final onDestroy()V
    .locals 2

    .line 1
    invoke-super {p0}, Lck;->onDestroy()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 5
    .line 6
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 7
    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    invoke-static {}, Lvri;->d()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lvte;->c()Lvqs;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object v1, p0, Lvte;->u:Landroid/app/Activity;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/app/Activity;->isFinishing()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    sget-object v1, Lswj;->a:Lacjv;

    .line 31
    .line 32
    invoke-virtual {v1, v0}, Lacjv;->i(Lvqs;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v0, p0, Lvte;->u:Landroid/app/Activity;

    .line 37
    .line 38
    invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_1

    .line 43
    .line 44
    sget-object v0, Lswj;->a:Lacjv;

    .line 45
    .line 46
    invoke-virtual {v0}, Lacjv;->h()V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_0
    iget-object v0, p0, Lvte;->p:Landroid/os/Handler;

    .line 50
    .line 51
    iget-object p0, p0, Lvte;->q:Ljava/lang/Runnable;

    .line 52
    .line 53
    invoke-virtual {v0, p0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 54
    .line 55
    .line 56
    :cond_2
    return-void
.end method

.method protected final onNewIntent(Landroid/content/Intent;)V
    .locals 3

    .line 1
    invoke-super {p0, p1}, Lck;->onNewIntent(Landroid/content/Intent;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 5
    .line 6
    const-string v0, "IsDismissing"

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p1, v0, v1}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lvte;->u:Landroid/app/Activity;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/app/Activity;->finish()V

    .line 18
    .line 19
    .line 20
    :cond_0
    const-string v0, "IsPausing"

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p1, v0, v1}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    invoke-virtual {p0, p1}, Lvte;->g(Z)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method protected final onSaveInstanceState(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lck;->onSaveInstanceState(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 5
    .line 6
    sget-object v0, Lvri;->c:Lswj;

    .line 7
    .line 8
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const-string v1, "CurrentQuestionIndexForViewPager"

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p0, Lvte;->d:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0}, Lcql;->a()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v0, 0x0

    .line 32
    :goto_0
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    invoke-virtual {p0}, Lvte;->a()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 41
    .line 42
    .line 43
    :goto_1
    iget-boolean v0, p0, Lvte;->j:Z

    .line 44
    .line 45
    const-string v1, "IsSubmitting"

    .line 46
    .line 47
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lvte;->e:Lvqt;

    .line 51
    .line 52
    const-string v1, "Answer"

    .line 53
    .line 54
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Lvte;->f:Landroid/os/Bundle;

    .line 58
    .line 59
    const-string v0, "SingleSelectOrdinalAnswerMappings"

    .line 60
    .line 61
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 2

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    invoke-static {p0}, Labxv;->a(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lvte;->n(Landroid/view/MotionEvent;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {v1, p1}, Lvte;->n(Landroid/view/MotionEvent;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-super {p0, p1}, Lck;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    :goto_0
    return p0
.end method

.method public final p()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/SurveyActivity;->o:Lvte;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvte;->f()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
