.class public final synthetic Lgtn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgtn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgtn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lgtn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Lzzx;

    .line 13
    .line 14
    check-cast p0, Lkzi;

    .line 15
    .line 16
    iget-object p0, p0, Lkzi;->b:Ljava/lang/String;

    .line 17
    .line 18
    sget-object v0, Lzjg;->a:Lzjg;

    .line 19
    .line 20
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/4 v1, 0x5

    .line 25
    invoke-virtual {p1, p0, v1, v4, v4}, Lzzx;->p(Ljava/lang/String;IZZ)Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    move-object p1, p0

    .line 30
    check-cast p1, Lxed;

    .line 31
    .line 32
    iget p1, p1, Lxed;->d:I

    .line 33
    .line 34
    goto/16 :goto_10

    .line 35
    .line 36
    :pswitch_0
    check-cast p1, Lzzx;

    .line 37
    .line 38
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Lkxt;

    .line 41
    .line 42
    iget-object p0, p0, Lkxt;->b:Ljava/lang/String;

    .line 43
    .line 44
    invoke-virtual {p1}, Lzzx;->q()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    iget-object v0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 51
    .line 52
    sget-object v1, Lzjg;->a:Lzjg;

    .line 53
    .line 54
    const-class v1, Lzjg;

    .line 55
    .line 56
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iget-object v2, p1, Lzzx;->b:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 63
    .line 64
    invoke-virtual {v2, p0}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionEmojiFromConcept(Ljava/lang/String;)[B

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast v0, Lrcp;

    .line 69
    .line 70
    invoke-virtual {v0, v1, p0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lzjg;

    .line 75
    .line 76
    if-eqz p0, :cond_2

    .line 77
    .line 78
    sget-object v0, Lzjg;->a:Lzjg;

    .line 79
    .line 80
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iget-object p0, p0, Lzjg;->b:Laaxu;

    .line 85
    .line 86
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    if-eqz v1, :cond_1

    .line 95
    .line 96
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    check-cast v1, Ljava/lang/String;

    .line 101
    .line 102
    iget-object v2, p1, Lzzx;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v2, Lhac;

    .line 105
    .line 106
    invoke-virtual {v2, v1}, Lhac;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    if-eqz v2, :cond_0

    .line 111
    .line 112
    move-object v1, v2

    .line 113
    :cond_0
    invoke-virtual {v0, v1}, Laawz;->cj(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    move-object v1, p0

    .line 122
    check-cast v1, Lzjg;

    .line 123
    .line 124
    return-object v1

    .line 125
    :cond_2
    sget-object v1, Lzjg;->a:Lzjg;

    .line 126
    .line 127
    return-object v1

    .line 128
    :pswitch_1
    check-cast p1, Lzzx;

    .line 129
    .line 130
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Lkzd;

    .line 133
    .line 134
    iget-object p0, p0, Lkzd;->b:Ljava/lang/String;

    .line 135
    .line 136
    invoke-virtual {p1}, Lzzx;->q()Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    if-eqz v0, :cond_6

    .line 141
    .line 142
    iget-object v0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 143
    .line 144
    sget-object v1, Lzji;->a:Lzji;

    .line 145
    .line 146
    const-class v1, Lzji;

    .line 147
    .line 148
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    iget-object v3, p1, Lzzx;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v3, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 155
    .line 156
    invoke-virtual {v3, p0}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionRankedEmojiPrediction(Ljava/lang/String;)[B

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    check-cast v0, Lrcp;

    .line 161
    .line 162
    invoke-virtual {v0, v1, p0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    check-cast p0, Lzji;

    .line 167
    .line 168
    if-eqz p0, :cond_6

    .line 169
    .line 170
    sget-object v0, Lzji;->a:Lzji;

    .line 171
    .line 172
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    iget-object p0, p0, Lzji;->b:Laaxu;

    .line 177
    .line 178
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 183
    .line 184
    .line 185
    move-result v1

    .line 186
    if-eqz v1, :cond_5

    .line 187
    .line 188
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v1

    .line 192
    check-cast v1, Lzjh;

    .line 193
    .line 194
    sget-object v3, Lzjh;->a:Lzjh;

    .line 195
    .line 196
    invoke-virtual {v3, v1}, Laaxe;->o(Laaxe;)Laawz;

    .line 197
    .line 198
    .line 199
    move-result-object v3

    .line 200
    iget v4, v1, Lzjh;->b:I

    .line 201
    .line 202
    and-int/2addr v4, v2

    .line 203
    if-eqz v4, :cond_3

    .line 204
    .line 205
    iget-object v4, p1, Lzzx;->a:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object v1, v1, Lzjh;->d:Ljava/lang/String;

    .line 208
    .line 209
    check-cast v4, Lhac;

    .line 210
    .line 211
    invoke-virtual {v4, v1}, Lhac;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    if-eqz v1, :cond_3

    .line 216
    .line 217
    invoke-virtual {v3}, Laawz;->O()V

    .line 218
    .line 219
    .line 220
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 221
    .line 222
    check-cast v4, Lzjh;

    .line 223
    .line 224
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    iget v5, v4, Lzjh;->b:I

    .line 228
    .line 229
    or-int/2addr v5, v2

    .line 230
    iput v5, v4, Lzjh;->b:I

    .line 231
    .line 232
    iput-object v1, v4, Lzjh;->d:Ljava/lang/String;

    .line 233
    .line 234
    :cond_3
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    check-cast v1, Lzjh;

    .line 239
    .line 240
    invoke-virtual {v0}, Laawz;->O()V

    .line 241
    .line 242
    .line 243
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 244
    .line 245
    check-cast v3, Lzji;

    .line 246
    .line 247
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    iget-object v4, v3, Lzji;->b:Laaxu;

    .line 251
    .line 252
    invoke-interface {v4}, Laaxu;->c()Z

    .line 253
    .line 254
    .line 255
    move-result v5

    .line 256
    if-nez v5, :cond_4

    .line 257
    .line 258
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    iput-object v4, v3, Lzji;->b:Laaxu;

    .line 263
    .line 264
    :cond_4
    iget-object v3, v3, Lzji;->b:Laaxu;

    .line 265
    .line 266
    invoke-interface {v3, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    goto :goto_1

    .line 270
    :cond_5
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    move-object v1, p0

    .line 275
    check-cast v1, Lzji;

    .line 276
    .line 277
    return-object v1

    .line 278
    :cond_6
    sget-object v1, Lzji;->a:Lzji;

    .line 279
    .line 280
    return-object v1

    .line 281
    :pswitch_2
    sget-object v0, Liow;->a:Lxhg;

    .line 282
    .line 283
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    const-string v2, "LLM phone replacement failed [news3]"

    .line 288
    .line 289
    const-string v3, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneP13nSkill"

    .line 290
    .line 291
    const-string v4, "apply"

    .line 292
    .line 293
    const/16 v5, 0x85

    .line 294
    .line 295
    const-string v6, "ContactPhoneP13nSkill.java"

    .line 296
    .line 297
    move-object v1, p1

    .line 298
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 299
    .line 300
    .line 301
    iget-object v1, p0, Lgtn;->a:Ljava/lang/Object;

    .line 302
    .line 303
    return-object v1

    .line 304
    :pswitch_3
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 305
    .line 306
    check-cast p0, Liny;

    .line 307
    .line 308
    iget-object v0, p0, Liny;->g:Liom;

    .line 309
    .line 310
    check-cast p1, Lpgo;

    .line 311
    .line 312
    iget-boolean v0, v0, Liom;->c:Z

    .line 313
    .line 314
    invoke-virtual {p0, p1, v0}, Liny;->c(Lpgo;Z)Labjf;

    .line 315
    .line 316
    .line 317
    move-result-object p1

    .line 318
    if-eqz p1, :cond_8

    .line 319
    .line 320
    iget-object v0, p0, Liny;->n:Lacsc;

    .line 321
    .line 322
    if-eqz v0, :cond_7

    .line 323
    .line 324
    invoke-interface {v0, p1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    :cond_7
    iget-object v0, p0, Liny;->o:Lacsc;

    .line 328
    .line 329
    if-eqz v0, :cond_8

    .line 330
    .line 331
    invoke-interface {v0, p1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 332
    .line 333
    .line 334
    :cond_8
    invoke-virtual {p0}, Liny;->k()V

    .line 335
    .line 336
    .line 337
    return-object v1

    .line 338
    :pswitch_4
    check-cast p1, Ljava/util/Set;

    .line 339
    .line 340
    new-instance v0, Ljava/util/ArrayList;

    .line 341
    .line 342
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 343
    .line 344
    .line 345
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    :goto_2
    iget-object v1, p0, Lgtn;->a:Ljava/lang/Object;

    .line 350
    .line 351
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 352
    .line 353
    .line 354
    move-result v2

    .line 355
    if-eqz v2, :cond_9

    .line 356
    .line 357
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    check-cast v2, Lskw;

    .line 362
    .line 363
    move-object v3, v1

    .line 364
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 365
    .line 366
    iget-object v3, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->au:Lphq;

    .line 367
    .line 368
    check-cast v1, Lcgs;

    .line 369
    .line 370
    invoke-static {v1, v3, v2}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->aJ(Lcgs;Lphq;Lskw;)Landroidx/preference/Preference;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 375
    .line 376
    .line 377
    goto :goto_2

    .line 378
    :cond_9
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;

    .line 379
    .line 380
    iget-object p0, v1, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/AddLanguagePreferenceFragment;->al:Ligt;

    .line 381
    .line 382
    invoke-static {v0, p0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 383
    .line 384
    .line 385
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    return-object v1

    .line 390
    :pswitch_5
    check-cast p1, Lskw;

    .line 391
    .line 392
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast p0, Landroid/content/Context;

    .line 395
    .line 396
    invoke-static {p0}, Lpjh;->aQ(Landroid/content/Context;)Ljava/util/Locale;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    invoke-virtual {p1, p0, v0}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 401
    .line 402
    .line 403
    move-result-object v1

    .line 404
    return-object v1

    .line 405
    :pswitch_6
    sget-object v0, Liax;->a:Lxhg;

    .line 406
    .line 407
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 408
    .line 409
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v1

    .line 413
    return-object v1

    .line 414
    :pswitch_7
    sget-object v0, Liax;->a:Lxhg;

    .line 415
    .line 416
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 417
    .line 418
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 419
    .line 420
    .line 421
    move-result-object v1

    .line 422
    return-object v1

    .line 423
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 424
    .line 425
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 426
    .line 427
    .line 428
    move-result p1

    .line 429
    if-nez p1, :cond_a

    .line 430
    .line 431
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 432
    .line 433
    return-object v1

    .line 434
    :cond_a
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 435
    .line 436
    invoke-static {}, Lnrp;->I()Loyq;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    const-string v0, "jarvis_prompt_notice_banner_tooltip_id"

    .line 441
    .line 442
    invoke-virtual {p1, v0}, Loyq;->s(Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    const v0, 0x7f0e01a5

    .line 446
    .line 447
    .line 448
    invoke-virtual {p1, v0}, Loyq;->A(I)V

    .line 449
    .line 450
    .line 451
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 452
    .line 453
    invoke-virtual {p1, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 454
    .line 455
    .line 456
    move-object v0, p0

    .line 457
    check-cast v0, Lhzu;

    .line 458
    .line 459
    iget-object v0, v0, Lhzu;->b:Landroid/content/Context;

    .line 460
    .line 461
    const v1, 0x7f140555

    .line 462
    .line 463
    .line 464
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object v0

    .line 468
    invoke-virtual {p1, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 469
    .line 470
    .line 471
    new-instance v0, Lffj;

    .line 472
    .line 473
    const/16 v1, 0xe

    .line 474
    .line 475
    invoke-direct {v0, p0, v1}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 476
    .line 477
    .line 478
    iput-object v0, p1, Loyq;->b:Loyy;

    .line 479
    .line 480
    new-instance v0, Lhzy;

    .line 481
    .line 482
    invoke-direct {v0, p0, v4}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 483
    .line 484
    .line 485
    iput-object v0, p1, Loyq;->k:Ljava/lang/Runnable;

    .line 486
    .line 487
    new-instance v0, Lhiz;

    .line 488
    .line 489
    const/16 v1, 0xd

    .line 490
    .line 491
    invoke-direct {v0, p0, v1}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 492
    .line 493
    .line 494
    iput-object v0, p1, Loyq;->j:Ljava/util/function/Consumer;

    .line 495
    .line 496
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 497
    .line 498
    .line 499
    move-result-object p0

    .line 500
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 501
    .line 502
    .line 503
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 504
    .line 505
    return-object v1

    .line 506
    :pswitch_9
    move-object v1, p1

    .line 507
    check-cast v1, Louo;

    .line 508
    .line 509
    sget-object p1, Louo;->a:Louo;

    .line 510
    .line 511
    invoke-static {v1, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 512
    .line 513
    .line 514
    move-result p1

    .line 515
    if-nez p1, :cond_21

    .line 516
    .line 517
    if-eqz v1, :cond_b

    .line 518
    .line 519
    iget-object p1, v1, Louo;->c:Ljava/lang/String;

    .line 520
    .line 521
    goto :goto_3

    .line 522
    :cond_b
    const-string p1, ""

    .line 523
    .line 524
    :goto_3
    if-eqz v1, :cond_e

    .line 525
    .line 526
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 527
    .line 528
    .line 529
    move-result v0

    .line 530
    if-nez v0, :cond_e

    .line 531
    .line 532
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 533
    .line 534
    iget-object v0, v1, Louo;->c:Ljava/lang/String;

    .line 535
    .line 536
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 537
    .line 538
    .line 539
    move-result v0

    .line 540
    if-nez v0, :cond_d

    .line 541
    .line 542
    check-cast p0, Lhzh;

    .line 543
    .line 544
    iget-object p1, p0, Lhzh;->c:Loug;

    .line 545
    .line 546
    new-instance v0, Lzzx;

    .line 547
    .line 548
    invoke-direct {v0, v1}, Lzzx;-><init>(Louo;)V

    .line 549
    .line 550
    .line 551
    check-cast p1, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;

    .line 552
    .line 553
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->k:Ljava/util/Map;

    .line 554
    .line 555
    iget-object v2, v1, Louo;->c:Ljava/lang/String;

    .line 556
    .line 557
    invoke-interface {p1, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 558
    .line 559
    .line 560
    iget p1, v1, Louo;->b:I

    .line 561
    .line 562
    and-int/lit16 p1, p1, 0x400

    .line 563
    .line 564
    if-eqz p1, :cond_c

    .line 565
    .line 566
    iget p1, v1, Louo;->l:I

    .line 567
    .line 568
    goto :goto_4

    .line 569
    :cond_c
    const/4 p1, -0x1

    .line 570
    :goto_4
    iput p1, p0, Lhzh;->n:I

    .line 571
    .line 572
    return-object v1

    .line 573
    :cond_d
    sget-object p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 574
    .line 575
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object p0

    .line 579
    check-cast p0, Lxhd;

    .line 580
    .line 581
    const-string v0, "com/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl"

    .line 582
    .line 583
    const-string v1, "loadFromSessionState"

    .line 584
    .line 585
    const/16 v2, 0x24d

    .line 586
    .line 587
    const-string v3, "ConversationalRewritePrompterImpl.java"

    .line 588
    .line 589
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 590
    .line 591
    .line 592
    move-result-object p0

    .line 593
    check-cast p0, Lxhd;

    .line 594
    .line 595
    const-string v0, "Session ID is empty. Skipping loading from session state."

    .line 596
    .line 597
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 598
    .line 599
    .line 600
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 601
    .line 602
    .line 603
    move-result-object p0

    .line 604
    const-string p1, "Failed to load Jarvis Prompt session state: "

    .line 605
    .line 606
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 607
    .line 608
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object p0

    .line 612
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 613
    .line 614
    .line 615
    throw v0

    .line 616
    :cond_e
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 617
    .line 618
    const-string p1, "Failed to load Jarvis Prompt session state: session state is null or session ID is empty"

    .line 619
    .line 620
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 621
    .line 622
    .line 623
    throw p0

    .line 624
    :pswitch_a
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 625
    .line 626
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    return-object v1

    .line 630
    :pswitch_b
    move-object v1, p1

    .line 631
    check-cast v1, Lrco;

    .line 632
    .line 633
    invoke-static {v1}, Lhqm;->f(Lrco;)Z

    .line 634
    .line 635
    .line 636
    move-result p1

    .line 637
    sget-object v0, Lovu;->a:Lovu;

    .line 638
    .line 639
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 640
    .line 641
    check-cast p0, Lovu;

    .line 642
    .line 643
    invoke-virtual {p0}, Lovu;->ordinal()I

    .line 644
    .line 645
    .line 646
    move-result p0

    .line 647
    if-eq p0, v4, :cond_12

    .line 648
    .line 649
    if-eq p0, v2, :cond_11

    .line 650
    .line 651
    const/4 v0, 0x3

    .line 652
    if-eq p0, v0, :cond_f

    .line 653
    .line 654
    const-string p0, ""

    .line 655
    .line 656
    goto :goto_5

    .line 657
    :cond_f
    if-eqz p1, :cond_10

    .line 658
    .line 659
    sget-object p0, Lhwk;->L:Lomh;

    .line 660
    .line 661
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 662
    .line 663
    .line 664
    move-result-object p0

    .line 665
    check-cast p0, Ljava/lang/String;

    .line 666
    .line 667
    goto :goto_5

    .line 668
    :cond_10
    sget-object p0, Lhwk;->J:Lomh;

    .line 669
    .line 670
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object p0

    .line 674
    check-cast p0, Ljava/lang/String;

    .line 675
    .line 676
    goto :goto_5

    .line 677
    :cond_11
    sget-object p0, Lhwk;->K:Lomh;

    .line 678
    .line 679
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 680
    .line 681
    .line 682
    move-result-object p0

    .line 683
    check-cast p0, Ljava/lang/String;

    .line 684
    .line 685
    goto :goto_5

    .line 686
    :cond_12
    sget-object p0, Lhwk;->J:Lomh;

    .line 687
    .line 688
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    move-result-object p0

    .line 692
    check-cast p0, Ljava/lang/String;

    .line 693
    .line 694
    :goto_5
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 695
    .line 696
    .line 697
    move-result p1

    .line 698
    if-nez p1, :cond_21

    .line 699
    .line 700
    invoke-static {v1}, Lrco;->r(Lrco;)Lrcm;

    .line 701
    .line 702
    .line 703
    move-result-object p1

    .line 704
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 705
    .line 706
    .line 707
    move-result-object p0

    .line 708
    invoke-virtual {p1, p0}, Lrcm;->i(Lj$/util/Optional;)V

    .line 709
    .line 710
    .line 711
    invoke-virtual {p1}, Lrcm;->a()Lrco;

    .line 712
    .line 713
    .line 714
    move-result-object v1

    .line 715
    return-object v1

    .line 716
    :pswitch_c
    check-cast p1, Ljava/lang/String;

    .line 717
    .line 718
    invoke-static {p1}, Lhqm;->e(Ljava/lang/String;)Z

    .line 719
    .line 720
    .line 721
    move-result v0

    .line 722
    iget-object v1, p0, Lgtn;->a:Ljava/lang/Object;

    .line 723
    .line 724
    if-nez v0, :cond_13

    .line 725
    .line 726
    sget-object p0, Lhqm;->a:Lxhg;

    .line 727
    .line 728
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 729
    .line 730
    .line 731
    move-result-object p0

    .line 732
    check-cast p0, Lxhd;

    .line 733
    .line 734
    const-string p1, "com/google/android/apps/inputmethod/libs/jarvis/PersonalizationUtils"

    .line 735
    .line 736
    const-string v0, "populateHistoryAsync"

    .line 737
    .line 738
    const/16 v2, 0x93

    .line 739
    .line 740
    const-string v3, "PersonalizationUtils.java"

    .line 741
    .line 742
    invoke-interface {p0, p1, v0, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 743
    .line 744
    .line 745
    move-result-object p0

    .line 746
    check-cast p0, Lxhd;

    .line 747
    .line 748
    const-string p1, "No enough history"

    .line 749
    .line 750
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 751
    .line 752
    .line 753
    return-object v1

    .line 754
    :cond_13
    check-cast v1, Lrco;

    .line 755
    .line 756
    invoke-static {v1}, Lrco;->r(Lrco;)Lrcm;

    .line 757
    .line 758
    .line 759
    move-result-object p0

    .line 760
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 761
    .line 762
    .line 763
    move-result-object p1

    .line 764
    invoke-virtual {p0, p1}, Lrcm;->d(Lj$/util/Optional;)V

    .line 765
    .line 766
    .line 767
    invoke-virtual {p0}, Lrcm;->a()Lrco;

    .line 768
    .line 769
    .line 770
    move-result-object v1

    .line 771
    return-object v1

    .line 772
    :pswitch_d
    check-cast p1, Ljava/util/List;

    .line 773
    .line 774
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 775
    .line 776
    .line 777
    move-result-object v0

    .line 778
    if-nez v0, :cond_14

    .line 779
    .line 780
    sget-object v0, Losd;->a:Losd;

    .line 781
    .line 782
    goto :goto_6

    .line 783
    :cond_14
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 784
    .line 785
    .line 786
    move-result-object v0

    .line 787
    check-cast v0, Losd;

    .line 788
    .line 789
    :goto_6
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast p0, Lhnh;

    .line 792
    .line 793
    iput-object v0, p0, Lhnh;->h:Losd;

    .line 794
    .line 795
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    move-result-object v0

    .line 799
    if-nez v0, :cond_15

    .line 800
    .line 801
    sget-object p1, Losd;->a:Losd;

    .line 802
    .line 803
    goto :goto_7

    .line 804
    :cond_15
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 805
    .line 806
    .line 807
    move-result-object p1

    .line 808
    check-cast p1, Losd;

    .line 809
    .line 810
    :goto_7
    iput-object p1, p0, Lhnh;->i:Losd;

    .line 811
    .line 812
    iget-object p1, p0, Lhnh;->h:Losd;

    .line 813
    .line 814
    invoke-virtual {p1}, Losd;->a()Z

    .line 815
    .line 816
    .line 817
    move-result p1

    .line 818
    if-nez p1, :cond_16

    .line 819
    .line 820
    iget-object p1, p0, Lhnh;->i:Losd;

    .line 821
    .line 822
    invoke-virtual {p1}, Losd;->a()Z

    .line 823
    .line 824
    .line 825
    move-result p1

    .line 826
    if-nez p1, :cond_16

    .line 827
    .line 828
    iget-object v1, p0, Lhnh;->h:Losd;

    .line 829
    .line 830
    return-object v1

    .line 831
    :cond_16
    iget-object p1, p0, Lhnh;->h:Losd;

    .line 832
    .line 833
    invoke-virtual {p1}, Losd;->b()Z

    .line 834
    .line 835
    .line 836
    move-result p1

    .line 837
    if-nez p1, :cond_18

    .line 838
    .line 839
    iget-object p1, p0, Lhnh;->i:Losd;

    .line 840
    .line 841
    invoke-virtual {p1}, Losd;->b()Z

    .line 842
    .line 843
    .line 844
    move-result p1

    .line 845
    if-nez p1, :cond_18

    .line 846
    .line 847
    iget-object p1, p0, Lhnh;->h:Losd;

    .line 848
    .line 849
    invoke-virtual {p1}, Losd;->a()Z

    .line 850
    .line 851
    .line 852
    move-result p1

    .line 853
    if-eqz p1, :cond_17

    .line 854
    .line 855
    iget-object v1, p0, Lhnh;->h:Losd;

    .line 856
    .line 857
    return-object v1

    .line 858
    :cond_17
    iget-object v1, p0, Lhnh;->i:Losd;

    .line 859
    .line 860
    return-object v1

    .line 861
    :cond_18
    sget-object v1, Losd;->b:Losd;

    .line 862
    .line 863
    return-object v1

    .line 864
    :pswitch_e
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 865
    .line 866
    move-object v0, p0

    .line 867
    check-cast v0, Lhix;

    .line 868
    .line 869
    iget-object v1, v0, Lhix;->n:Ljava/lang/Object;

    .line 870
    .line 871
    check-cast p1, Lfyv;

    .line 872
    .line 873
    const-string v2, "HandwritingSuperpacks.java"

    .line 874
    .line 875
    monitor-enter v1

    .line 876
    :try_start_0
    new-instance v3, Lxnu;

    .line 877
    .line 878
    invoke-direct {v3}, Lxnu;-><init>()V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v3, p1}, Lxnu;->c(Ljava/io/Closeable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 882
    .line 883
    .line 884
    const/16 v4, 0xf7

    .line 885
    .line 886
    :try_start_1
    invoke-virtual {p1}, Lfyv;->h()Ljava/util/Set;

    .line 887
    .line 888
    .line 889
    move-result-object v0

    .line 890
    invoke-static {v0}, Lhjc;->d(Ljava/util/Set;)Ljava/lang/String;

    .line 891
    .line 892
    .line 893
    move-result-object v0

    .line 894
    if-nez v0, :cond_19

    .line 895
    .line 896
    sget-object p1, Lhix;->g:Lxhg;

    .line 897
    .line 898
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 899
    .line 900
    .line 901
    move-result-object p1

    .line 902
    check-cast p1, Lxhd;

    .line 903
    .line 904
    const-string v0, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSuperpacks"

    .line 905
    .line 906
    const-string v5, "reloadCache"

    .line 907
    .line 908
    const/16 v6, 0xe1

    .line 909
    .line 910
    invoke-interface {p1, v0, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 911
    .line 912
    .line 913
    move-result-object p1

    .line 914
    check-cast p1, Lxhd;

    .line 915
    .line 916
    const-string v0, "updatePackMappingsCache(): pack mapping pack unavailable [%s]"

    .line 917
    .line 918
    move-object v5, p0

    .line 919
    check-cast v5, Lhix;

    .line 920
    .line 921
    invoke-virtual {v5}, Lhix;->b()Lhiv;

    .line 922
    .line 923
    .line 924
    move-result-object v5

    .line 925
    invoke-interface {p1, v0, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 926
    .line 927
    .line 928
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 929
    .line 930
    :try_start_2
    invoke-virtual {v3}, Lxnu;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 931
    .line 932
    .line 933
    goto/16 :goto_b

    .line 934
    .line 935
    :catch_0
    move-exception v0

    .line 936
    :try_start_3
    sget-object v3, Lhix;->g:Lxhg;

    .line 937
    .line 938
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 939
    .line 940
    .line 941
    move-result-object v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 942
    goto :goto_a

    .line 943
    :cond_19
    :try_start_4
    invoke-virtual {p1, v0}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 944
    .line 945
    .line 946
    move-result-object p1

    .line 947
    invoke-virtual {v3, p1}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 948
    .line 949
    .line 950
    sget-object v0, Lskp;->b:Lskp;

    .line 951
    .line 952
    invoke-virtual {p1}, Lfyw;->b()Ljava/io/File;

    .line 953
    .line 954
    .line 955
    move-result-object v5

    .line 956
    sget-object v6, Lhji;->a:Lhji;

    .line 957
    .line 958
    const-class v6, Lhji;

    .line 959
    .line 960
    invoke-static {v6}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 961
    .line 962
    .line 963
    move-result-object v6

    .line 964
    invoke-virtual {v0, v5, v6}, Lskp;->a(Ljava/io/File;Laayo;)Laayi;

    .line 965
    .line 966
    .line 967
    move-result-object v0

    .line 968
    check-cast v0, Lhji;

    .line 969
    .line 970
    if-nez v0, :cond_1a

    .line 971
    .line 972
    sget-object v0, Lhix;->g:Lxhg;

    .line 973
    .line 974
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 975
    .line 976
    .line 977
    move-result-object v0

    .line 978
    check-cast v0, Lxhd;

    .line 979
    .line 980
    const-string v5, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSuperpacks"

    .line 981
    .line 982
    const-string v6, "reloadCache"

    .line 983
    .line 984
    const/16 v7, 0xe9

    .line 985
    .line 986
    invoke-interface {v0, v5, v6, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 987
    .line 988
    .line 989
    move-result-object v0

    .line 990
    check-cast v0, Lxhd;

    .line 991
    .line 992
    const-string v5, "updatePackMappingsCache(): unable to parse %s [%s]"

    .line 993
    .line 994
    move-object v6, p0

    .line 995
    check-cast v6, Lhix;

    .line 996
    .line 997
    invoke-virtual {v6}, Lhix;->b()Lhiv;

    .line 998
    .line 999
    .line 1000
    move-result-object v6

    .line 1001
    invoke-interface {v0, v5, p1, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1002
    .line 1003
    .line 1004
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1005
    .line 1006
    goto :goto_9

    .line 1007
    :cond_1a
    new-instance p1, Ljava/util/HashMap;

    .line 1008
    .line 1009
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 1010
    .line 1011
    .line 1012
    iget-object v0, v0, Lhji;->b:Laaxu;

    .line 1013
    .line 1014
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v0

    .line 1018
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1019
    .line 1020
    .line 1021
    move-result v5

    .line 1022
    if-eqz v5, :cond_1b

    .line 1023
    .line 1024
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v5

    .line 1028
    check-cast v5, Lhjh;

    .line 1029
    .line 1030
    iget-object v6, v5, Lhjh;->b:Ljava/lang/String;

    .line 1031
    .line 1032
    invoke-static {v6}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v6

    .line 1036
    invoke-interface {p1, v6, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1037
    .line 1038
    .line 1039
    goto :goto_8

    .line 1040
    :cond_1b
    move-object v0, p0

    .line 1041
    check-cast v0, Lhix;

    .line 1042
    .line 1043
    iput-object p1, v0, Lhix;->o:Ljava/util/Map;

    .line 1044
    .line 1045
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 1046
    .line 1047
    :goto_9
    :try_start_5
    invoke-virtual {v3}, Lxnu;->close()V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 1048
    .line 1049
    .line 1050
    goto :goto_b

    .line 1051
    :catch_1
    move-exception v0

    .line 1052
    :try_start_6
    sget-object v3, Lhix;->g:Lxhg;

    .line 1053
    .line 1054
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v3

    .line 1058
    :goto_a
    check-cast v3, Lxhd;

    .line 1059
    .line 1060
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1061
    .line 1062
    .line 1063
    move-result-object v0

    .line 1064
    check-cast v0, Lxhd;

    .line 1065
    .line 1066
    const-string v3, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSuperpacks"

    .line 1067
    .line 1068
    const-string v5, "reloadCache"

    .line 1069
    .line 1070
    invoke-interface {v0, v3, v5, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v0

    .line 1074
    check-cast v0, Lxhd;

    .line 1075
    .line 1076
    const-string v2, "updatePackMappingsCache() [%s]"

    .line 1077
    .line 1078
    check-cast p0, Lhix;

    .line 1079
    .line 1080
    invoke-virtual {p0}, Lhix;->b()Lhiv;

    .line 1081
    .line 1082
    .line 1083
    move-result-object p0

    .line 1084
    invoke-interface {v0, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1085
    .line 1086
    .line 1087
    :goto_b
    monitor-exit v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 1088
    move-object v1, p1

    .line 1089
    return-object v1

    .line 1090
    :catchall_0
    move-exception v0

    .line 1091
    move-object p1, v0

    .line 1092
    :try_start_7
    invoke-virtual {v3}, Lxnu;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 1093
    .line 1094
    .line 1095
    goto :goto_c

    .line 1096
    :catch_2
    move-exception v0

    .line 1097
    :try_start_8
    sget-object v3, Lhix;->g:Lxhg;

    .line 1098
    .line 1099
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v3

    .line 1103
    check-cast v3, Lxhd;

    .line 1104
    .line 1105
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v0

    .line 1109
    check-cast v0, Lxhd;

    .line 1110
    .line 1111
    const-string v3, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSuperpacks"

    .line 1112
    .line 1113
    const-string v5, "reloadCache"

    .line 1114
    .line 1115
    invoke-interface {v0, v3, v5, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1116
    .line 1117
    .line 1118
    move-result-object v0

    .line 1119
    check-cast v0, Lxhd;

    .line 1120
    .line 1121
    const-string v2, "updatePackMappingsCache() [%s]"

    .line 1122
    .line 1123
    check-cast p0, Lhix;

    .line 1124
    .line 1125
    invoke-virtual {p0}, Lhix;->b()Lhiv;

    .line 1126
    .line 1127
    .line 1128
    move-result-object p0

    .line 1129
    invoke-interface {v0, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1130
    .line 1131
    .line 1132
    :goto_c
    throw p1

    .line 1133
    :goto_d
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 1134
    throw p0

    .line 1135
    :catchall_1
    move-exception v0

    .line 1136
    move-object p0, v0

    .line 1137
    goto :goto_d

    .line 1138
    :pswitch_f
    check-cast p1, Lhgb;

    .line 1139
    .line 1140
    iget-object p1, p1, Lhgb;->c:Laaxu;

    .line 1141
    .line 1142
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1143
    .line 1144
    .line 1145
    move-result-object p1

    .line 1146
    :goto_e
    iget-object v0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 1147
    .line 1148
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 1149
    .line 1150
    .line 1151
    move-result v1

    .line 1152
    if-eqz v1, :cond_1d

    .line 1153
    .line 1154
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1155
    .line 1156
    .line 1157
    move-result-object v1

    .line 1158
    check-cast v1, Lhgd;

    .line 1159
    .line 1160
    iget v2, v1, Lhgd;->c:I

    .line 1161
    .line 1162
    invoke-static {v2}, Lkxr;->b(I)Lkxr;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v2

    .line 1166
    if-nez v2, :cond_1c

    .line 1167
    .line 1168
    sget-object v2, Lkxr;->I:Lkxr;

    .line 1169
    .line 1170
    :cond_1c
    invoke-virtual {v2, v0}, Lkxr;->equals(Ljava/lang/Object;)Z

    .line 1171
    .line 1172
    .line 1173
    move-result v0

    .line 1174
    if-nez v0, :cond_21

    .line 1175
    .line 1176
    goto :goto_e

    .line 1177
    :cond_1d
    sget-object p0, Lhgd;->a:Lhgd;

    .line 1178
    .line 1179
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 1180
    .line 1181
    .line 1182
    move-result-object p0

    .line 1183
    invoke-virtual {p0}, Laawz;->O()V

    .line 1184
    .line 1185
    .line 1186
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 1187
    .line 1188
    check-cast p1, Lhgd;

    .line 1189
    .line 1190
    check-cast v0, Lkxr;

    .line 1191
    .line 1192
    invoke-virtual {v0}, Lkxr;->a()I

    .line 1193
    .line 1194
    .line 1195
    move-result v0

    .line 1196
    iput v0, p1, Lhgd;->c:I

    .line 1197
    .line 1198
    iget v0, p1, Lhgd;->b:I

    .line 1199
    .line 1200
    or-int/2addr v0, v4

    .line 1201
    iput v0, p1, Lhgd;->b:I

    .line 1202
    .line 1203
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 1204
    .line 1205
    .line 1206
    move-result-object p0

    .line 1207
    move-object v1, p0

    .line 1208
    check-cast v1, Lhgd;

    .line 1209
    .line 1210
    return-object v1

    .line 1211
    :pswitch_10
    check-cast p1, Lhgb;

    .line 1212
    .line 1213
    iget-object p1, p1, Lhgb;->b:Laaxu;

    .line 1214
    .line 1215
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1216
    .line 1217
    .line 1218
    move-result-object p1

    .line 1219
    :goto_f
    iget-object v0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 1220
    .line 1221
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 1222
    .line 1223
    .line 1224
    move-result v1

    .line 1225
    if-eqz v1, :cond_1f

    .line 1226
    .line 1227
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1228
    .line 1229
    .line 1230
    move-result-object v1

    .line 1231
    check-cast v1, Lhga;

    .line 1232
    .line 1233
    iget v2, v1, Lhga;->c:I

    .line 1234
    .line 1235
    invoke-static {v2}, Lhfz;->b(I)Lhfz;

    .line 1236
    .line 1237
    .line 1238
    move-result-object v2

    .line 1239
    if-nez v2, :cond_1e

    .line 1240
    .line 1241
    sget-object v2, Lhfz;->a:Lhfz;

    .line 1242
    .line 1243
    :cond_1e
    invoke-virtual {v2, v0}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 1244
    .line 1245
    .line 1246
    move-result v0

    .line 1247
    if-nez v0, :cond_21

    .line 1248
    .line 1249
    goto :goto_f

    .line 1250
    :cond_1f
    sget-object p0, Lhga;->a:Lhga;

    .line 1251
    .line 1252
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 1253
    .line 1254
    .line 1255
    move-result-object p0

    .line 1256
    invoke-virtual {p0}, Laawz;->O()V

    .line 1257
    .line 1258
    .line 1259
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 1260
    .line 1261
    check-cast p1, Lhga;

    .line 1262
    .line 1263
    check-cast v0, Lhfz;

    .line 1264
    .line 1265
    iget v0, v0, Lhfz;->m:I

    .line 1266
    .line 1267
    iput v0, p1, Lhga;->c:I

    .line 1268
    .line 1269
    iget v0, p1, Lhga;->b:I

    .line 1270
    .line 1271
    or-int/2addr v0, v4

    .line 1272
    iput v0, p1, Lhga;->b:I

    .line 1273
    .line 1274
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 1275
    .line 1276
    .line 1277
    move-result-object p0

    .line 1278
    move-object v1, p0

    .line 1279
    check-cast v1, Lhga;

    .line 1280
    .line 1281
    goto :goto_11

    .line 1282
    :pswitch_11
    move-object v1, p1

    .line 1283
    check-cast v1, Lhbc;

    .line 1284
    .line 1285
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 1286
    .line 1287
    check-cast p0, Lhba;

    .line 1288
    .line 1289
    iput-object v1, p0, Lhba;->e:Lhbc;

    .line 1290
    .line 1291
    goto :goto_11

    .line 1292
    :pswitch_12
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 1293
    .line 1294
    check-cast p0, Lgsj;

    .line 1295
    .line 1296
    iget-object p0, p0, Lgsj;->c:Lgtb;

    .line 1297
    .line 1298
    move-object v1, p1

    .line 1299
    check-cast v1, Lwyx;

    .line 1300
    .line 1301
    const-wide/16 v2, 0x64

    .line 1302
    .line 1303
    invoke-virtual {p0, v1, v2, v3}, Lgtb;->c(Lwyx;J)V

    .line 1304
    .line 1305
    .line 1306
    goto :goto_11

    .line 1307
    :pswitch_13
    sget-object v0, Lgto;->a:Lxhg;

    .line 1308
    .line 1309
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v2

    .line 1313
    const-string v4, "Sharing failed"

    .line 1314
    .line 1315
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/image/ImageShareWorker"

    .line 1316
    .line 1317
    const-string v6, "shareInternal"

    .line 1318
    .line 1319
    const/16 v7, 0xb8

    .line 1320
    .line 1321
    const-string v8, "ImageShareWorker.java"

    .line 1322
    .line 1323
    move-object v3, p1

    .line 1324
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 1325
    .line 1326
    .line 1327
    iget-object p0, p0, Lgtn;->a:Ljava/lang/Object;

    .line 1328
    .line 1329
    invoke-static {}, Lgtl;->e()Loyj;

    .line 1330
    .line 1331
    .line 1332
    move-result-object p1

    .line 1333
    check-cast p0, Lgtk;

    .line 1334
    .line 1335
    invoke-virtual {p1, p0}, Loyj;->m(Lgtk;)V

    .line 1336
    .line 1337
    .line 1338
    sget-object p0, Lxsj;->i:Lxsj;

    .line 1339
    .line 1340
    iput-object p0, p1, Loyj;->g:Ljava/lang/Object;

    .line 1341
    .line 1342
    invoke-virtual {p1}, Loyj;->g()Lgtl;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v1

    .line 1346
    goto :goto_11

    .line 1347
    :goto_10
    if-ge v3, p1, :cond_20

    .line 1348
    .line 1349
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1350
    .line 1351
    .line 1352
    move-result-object v1

    .line 1353
    check-cast v1, Ljava/lang/String;

    .line 1354
    .line 1355
    invoke-virtual {v0, v1}, Laawz;->cj(Ljava/lang/String;)V

    .line 1356
    .line 1357
    .line 1358
    add-int/lit8 v3, v3, 0x1

    .line 1359
    .line 1360
    goto :goto_10

    .line 1361
    :cond_20
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1362
    .line 1363
    .line 1364
    move-result-object p0

    .line 1365
    move-object v1, p0

    .line 1366
    check-cast v1, Lzjg;

    .line 1367
    .line 1368
    :cond_21
    :goto_11
    return-object v1

    .line 1369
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
