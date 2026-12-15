.class public final synthetic Lrao;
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

    .line 12
    iput p2, p0, Lrao;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrao;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvvu;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrao;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrao;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 9

    .line 1
    iget v0, p0, Lrao;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 13
    .line 14
    move-object v0, p0

    .line 15
    check-cast v0, Lwfb;

    .line 16
    .line 17
    iget-object v1, v0, Lwfb;->a:Landroid/widget/EditText;

    .line 18
    .line 19
    if-nez v1, :cond_4

    .line 20
    .line 21
    return-void

    .line 22
    :pswitch_0
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lvwg;

    .line 25
    .line 26
    invoke-virtual {p0}, Lvwg;->d()V

    .line 27
    .line 28
    .line 29
    iget-object p0, p0, Lvwg;->d:Ljw;

    .line 30
    .line 31
    invoke-virtual {p0}, Ljw;->a()V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :pswitch_1
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lvvu;

    .line 38
    .line 39
    iget-boolean p1, p0, Lvvu;->c:Z

    .line 40
    .line 41
    if-eqz p1, :cond_7

    .line 42
    .line 43
    invoke-virtual {p0}, Lvvu;->isShowing()Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    if-eqz p1, :cond_7

    .line 48
    .line 49
    iget-boolean p1, p0, Lvvu;->e:Z

    .line 50
    .line 51
    if-nez p1, :cond_0

    .line 52
    .line 53
    invoke-virtual {p0}, Lvvu;->getContext()Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    const v0, 0x101035b

    .line 58
    .line 59
    .line 60
    filled-new-array {v0}, [I

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {p1, v0}, Landroid/content/Context;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    invoke-virtual {p1, v3, v4}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    iput-boolean v0, p0, Lvvu;->d:Z

    .line 73
    .line 74
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 75
    .line 76
    .line 77
    iput-boolean v4, p0, Lvvu;->e:Z

    .line 78
    .line 79
    :cond_0
    iget-boolean p1, p0, Lvvu;->d:Z

    .line 80
    .line 81
    if-eqz p1, :cond_7

    .line 82
    .line 83
    invoke-virtual {p0}, Lvvu;->cancel()V

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :pswitch_2
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lch;

    .line 90
    .line 91
    invoke-virtual {p0}, Lch;->cancel()V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :pswitch_3
    sget v0, Lvta;->b:I

    .line 96
    .line 97
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 98
    .line 99
    move-object v0, p0

    .line 100
    check-cast v0, Landroid/widget/EditText;

    .line 101
    .line 102
    invoke-virtual {v0}, Landroid/widget/EditText;->requestFocus()Z

    .line 103
    .line 104
    .line 105
    check-cast p0, Landroid/view/View;

    .line 106
    .line 107
    invoke-static {p0}, Lvrk;->i(Landroid/view/View;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {p1}, Landroid/view/View;->getBottom()I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    invoke-virtual {p1, v3, p0}, Landroid/view/View;->scrollTo(II)V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :pswitch_4
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast p0, Lvsi;

    .line 121
    .line 122
    iget-object p1, p0, Lvsi;->c:Lvqt;

    .line 123
    .line 124
    iput-boolean v3, p1, Lvqt;->e:Z

    .line 125
    .line 126
    invoke-virtual {p0}, Lvsi;->a()Lvqs;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    if-eqz p1, :cond_1

    .line 131
    .line 132
    sget-object v0, Lswj;->a:Lacjv;

    .line 133
    .line 134
    invoke-virtual {v0, p1}, Lacjv;->l(Lvqs;)V

    .line 135
    .line 136
    .line 137
    :cond_1
    iget-object p1, p0, Lvsi;->d:Landroid/content/Context;

    .line 138
    .line 139
    iget-object v0, p0, Lvsi;->k:Ljava/lang/String;

    .line 140
    .line 141
    iget-object v1, p0, Lvsi;->h:Labge;

    .line 142
    .line 143
    iget-object v2, p0, Lvsi;->f:Labfp;

    .line 144
    .line 145
    invoke-static {v2}, Lvrk;->l(Labfp;)Z

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    invoke-virtual {p0, p1, v0, v1, v2}, Lvsi;->j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 150
    .line 151
    .line 152
    iget-object p1, p0, Lvsi;->d:Landroid/content/Context;

    .line 153
    .line 154
    iget-object v0, p0, Lvsi;->k:Ljava/lang/String;

    .line 155
    .line 156
    iget-object v1, p0, Lvsi;->h:Labge;

    .line 157
    .line 158
    iget-object v2, p0, Lvsi;->f:Labfp;

    .line 159
    .line 160
    invoke-static {v2}, Lvrk;->l(Labfp;)Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    invoke-virtual {p0, p1, v0, v1, v2}, Lvsi;->i(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 165
    .line 166
    .line 167
    iget-object p0, p0, Lvsi;->b:Lvsh;

    .line 168
    .line 169
    invoke-interface {p0}, Lvsh;->dismissAllowingStateLoss()V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_5
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast p0, Lvsi;

    .line 176
    .line 177
    iget-object p1, p0, Lvsi;->c:Lvqt;

    .line 178
    .line 179
    iput-boolean v4, p1, Lvqt;->e:Z

    .line 180
    .line 181
    invoke-virtual {p0}, Lvsi;->a()Lvqs;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    if-eqz p1, :cond_2

    .line 186
    .line 187
    sget-object v0, Lswj;->a:Lacjv;

    .line 188
    .line 189
    invoke-virtual {v0, p1}, Lacjv;->l(Lvqs;)V

    .line 190
    .line 191
    .line 192
    :cond_2
    iget-object p1, p0, Lvsi;->d:Landroid/content/Context;

    .line 193
    .line 194
    iget-object v0, p0, Lvsi;->k:Ljava/lang/String;

    .line 195
    .line 196
    iget-object v1, p0, Lvsi;->h:Labge;

    .line 197
    .line 198
    iget-object v2, p0, Lvsi;->f:Labfp;

    .line 199
    .line 200
    invoke-static {v2}, Lvrk;->l(Labfp;)Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    invoke-virtual {p0, p1, v0, v1, v2}, Lvsi;->i(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {p0}, Lvsi;->h()V

    .line 208
    .line 209
    .line 210
    return-void

    .line 211
    :pswitch_6
    sget p1, Lcom/google/android/libraries/surveys/internal/view/PlatformSystemInfoDialogFragment;->a:I

    .line 212
    .line 213
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast p0, Lch;

    .line 216
    .line 217
    invoke-virtual {p0}, Lch;->cancel()V

    .line 218
    .line 219
    .line 220
    return-void

    .line 221
    :pswitch_7
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Landroid/widget/CheckBox;

    .line 224
    .line 225
    invoke-virtual {p0}, Landroid/widget/CheckBox;->performClick()Z

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_8
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast p0, Lrwg;

    .line 232
    .line 233
    invoke-virtual {p0}, Lrwg;->a()V

    .line 234
    .line 235
    .line 236
    sget-object p1, Lrwj;->b:Lrwj;

    .line 237
    .line 238
    new-array v0, v3, [Ljava/lang/Object;

    .line 239
    .line 240
    iget-object v1, p0, Lrwg;->e:Lqhw;

    .line 241
    .line 242
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {p0}, Lrwg;->b()V

    .line 246
    .line 247
    .line 248
    new-instance p1, Lrfu;

    .line 249
    .line 250
    const/16 v0, 0x1b

    .line 251
    .line 252
    invoke-direct {p1, v0}, Lrfu;-><init>(I)V

    .line 253
    .line 254
    .line 255
    const-string v0, "ENTER_PREF_HEADER"

    .line 256
    .line 257
    const v1, 0x7f140a76

    .line 258
    .line 259
    .line 260
    invoke-virtual {p1, v0, v1}, Lrfu;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 261
    .line 262
    .line 263
    const-string v0, "arg_show_theme_details"

    .line 264
    .line 265
    invoke-virtual {p1, v0, v4}, Lrfu;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    const-string v1, "ARGUMENT_EXIT_ON_APPLY"

    .line 270
    .line 271
    invoke-virtual {v0, v1, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 272
    .line 273
    .line 274
    iget-object p0, p0, Lrwg;->b:Landroid/content/Context;

    .line 275
    .line 276
    invoke-static {p0, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :pswitch_9
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Lrwg;

    .line 283
    .line 284
    invoke-virtual {p0}, Lrwg;->a()V

    .line 285
    .line 286
    .line 287
    invoke-virtual {p0}, Lrwg;->b()V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :pswitch_a
    sget-object p1, Lrob;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 292
    .line 293
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 294
    .line 295
    new-instance p1, Landroid/content/Intent;

    .line 296
    .line 297
    check-cast p0, Lyld;

    .line 298
    .line 299
    iget-object v0, p0, Lyld;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v0, Landroid/content/Context;

    .line 302
    .line 303
    const-class v1, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;

    .line 304
    .line 305
    invoke-direct {p1, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 306
    .line 307
    .line 308
    const-string v1, "key_survey_data"

    .line 309
    .line 310
    iget-object p0, p0, Lyld;->b:Ljava/lang/Object;

    .line 311
    .line 312
    invoke-virtual {p1, v1, p0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 313
    .line 314
    .line 315
    const p0, 0x10008000

    .line 316
    .line 317
    .line 318
    invoke-virtual {p1, p0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 322
    .line 323
    .line 324
    invoke-static {}, Lrob;->a()V

    .line 325
    .line 326
    .line 327
    return-void

    .line 328
    :pswitch_b
    new-instance p1, Lrki;

    .line 329
    .line 330
    invoke-direct {p1}, Lrki;-><init>()V

    .line 331
    .line 332
    .line 333
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p0, Laf;

    .line 336
    .line 337
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    invoke-virtual {p1, p0, v2}, Lq;->o(Laz;Ljava/lang/String;)V

    .line 342
    .line 343
    .line 344
    return-void

    .line 345
    :pswitch_c
    const-string v0, "p0"

    .line 346
    .line 347
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Lrkj;

    .line 353
    .line 354
    invoke-virtual {p0, p1}, Lrkj;->a(Landroid/view/View;)V

    .line 355
    .line 356
    .line 357
    return-void

    .line 358
    :pswitch_d
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast p0, Lrkj;

    .line 361
    .line 362
    iget-object p1, p0, Lrkj;->b:Landroid/view/View;

    .line 363
    .line 364
    iget-object v0, p0, Lrkj;->d:Landroid/view/ViewGroup;

    .line 365
    .line 366
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 367
    .line 368
    .line 369
    move-result p1

    .line 370
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 371
    .line 372
    .line 373
    move-result v1

    .line 374
    add-int/lit8 v1, v1, -0x1

    .line 375
    .line 376
    if-ge p1, v1, :cond_3

    .line 377
    .line 378
    add-int/2addr p1, v4

    .line 379
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 380
    .line 381
    .line 382
    move-result-object p1

    .line 383
    const-string v0, "getChildAt(...)"

    .line 384
    .line 385
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 386
    .line 387
    .line 388
    invoke-virtual {p0, p1}, Lrkj;->a(Landroid/view/View;)V

    .line 389
    .line 390
    .line 391
    return-void

    .line 392
    :cond_3
    iget-object p0, p0, Lrkj;->e:Landroid/widget/Button;

    .line 393
    .line 394
    invoke-virtual {p0}, Landroid/widget/Button;->performClick()Z

    .line 395
    .line 396
    .line 397
    return-void

    .line 398
    :pswitch_e
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 399
    .line 400
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    return-void

    .line 404
    :pswitch_f
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast p0, Lrkj;

    .line 407
    .line 408
    iget-object p0, p0, Lrkj;->c:Lrkr;

    .line 409
    .line 410
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {p0}, Lrkr;->i()V

    .line 414
    .line 415
    .line 416
    return-void

    .line 417
    :pswitch_10
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    invoke-interface {v0, p1, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 422
    .line 423
    .line 424
    sget-object p1, Lrhx;->a:Lxhg;

    .line 425
    .line 426
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 427
    .line 428
    .line 429
    move-result-object p1

    .line 430
    check-cast p1, Lxhd;

    .line 431
    .line 432
    const/16 v0, 0x290

    .line 433
    .line 434
    const-string v5, "SpellCheckerExtension.java"

    .line 435
    .line 436
    const-string v6, "com/google/android/libraries/inputmethod/spellchecker/SpellCheckerExtension"

    .line 437
    .line 438
    const-string v7, "showAddToDictionaryNotice"

    .line 439
    .line 440
    invoke-interface {p1, v6, v7, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object p1

    .line 444
    check-cast p1, Lxhd;

    .line 445
    .line 446
    const-string v0, "click undo the add to dictionary"

    .line 447
    .line 448
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 452
    .line 453
    move-object p1, p0

    .line 454
    check-cast p1, Lojv;

    .line 455
    .line 456
    invoke-virtual {p1}, Lojv;->aj()Loki;

    .line 457
    .line 458
    .line 459
    move-result-object p1

    .line 460
    new-instance v0, Lqey;

    .line 461
    .line 462
    const v5, -0x61a83

    .line 463
    .line 464
    .line 465
    invoke-direct {v0, v5, v2, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 466
    .line 467
    .line 468
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 469
    .line 470
    .line 471
    move-result-object v0

    .line 472
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 473
    .line 474
    .line 475
    sget-object p1, Lrht;->a:Lj$/time/Duration;

    .line 476
    .line 477
    const-string p1, "spell_check_add_to_dictionary"

    .line 478
    .line 479
    invoke-static {p1, v3, v4}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 480
    .line 481
    .line 482
    check-cast p0, Lrhx;

    .line 483
    .line 484
    invoke-virtual {p0}, Lrhx;->v()V

    .line 485
    .line 486
    .line 487
    goto :goto_0

    .line 488
    :pswitch_11
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    invoke-interface {v0, p1, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 493
    .line 494
    .line 495
    sget-object p1, Lxtw;->r:Lxtw;

    .line 496
    .line 497
    invoke-static {p1}, Lrco;->t(Lxtw;)Lrco;

    .line 498
    .line 499
    .line 500
    move-result-object v6

    .line 501
    sget-object v4, Lojw;->g:Lojw;

    .line 502
    .line 503
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 504
    .line 505
    const-string v5, "trigger_info"

    .line 506
    .line 507
    const-string v3, "activation_source"

    .line 508
    .line 509
    const-string v7, "from_more_fixes"

    .line 510
    .line 511
    invoke-static/range {v3 .. v8}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 512
    .line 513
    .line 514
    move-result-object p1

    .line 515
    new-instance v0, Lqey;

    .line 516
    .line 517
    const/16 v3, -0x27c8

    .line 518
    .line 519
    invoke-direct {v0, v3, v2, p1, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 520
    .line 521
    .line 522
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 523
    .line 524
    .line 525
    move-result-object p1

    .line 526
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 527
    .line 528
    check-cast p0, Loki;

    .line 529
    .line 530
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 531
    .line 532
    .line 533
    goto :goto_0

    .line 534
    :pswitch_12
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;

    .line 537
    .line 538
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;->au()V

    .line 539
    .line 540
    .line 541
    goto :goto_0

    .line 542
    :pswitch_13
    iget-object p0, p0, Lrao;->a:Ljava/lang/Object;

    .line 543
    .line 544
    move-object p1, p0

    .line 545
    check-cast p1, Landroidx/preference/Preference;

    .line 546
    .line 547
    invoke-virtual {p1}, Landroidx/preference/Preference;->u()Lcgm;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    iget-object v1, p1, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 552
    .line 553
    invoke-virtual {v0, v1}, Lcgm;->w(Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    move-object v0, p0

    .line 557
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;

    .line 558
    .line 559
    iput-boolean v4, v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->Q:Z

    .line 560
    .line 561
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->O:Lwyx;

    .line 562
    .line 563
    iget-object v2, p1, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 564
    .line 565
    invoke-static {v2, v1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->aw(Landroid/content/Context;Ljava/util/List;)I

    .line 566
    .line 567
    .line 568
    move-result v1

    .line 569
    check-cast p0, Lcom/android/settingslib/widget/SliderPreference;

    .line 570
    .line 571
    invoke-virtual {p0, v1}, Lcom/android/settingslib/widget/SliderPreference;->ao(I)V

    .line 572
    .line 573
    .line 574
    iput-boolean v3, v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->Q:Z

    .line 575
    .line 576
    invoke-virtual {p1}, Landroidx/preference/Preference;->d()V

    .line 577
    .line 578
    .line 579
    goto :goto_0

    .line 580
    :cond_4
    invoke-virtual {v1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 581
    .line 582
    .line 583
    move-result-object v1

    .line 584
    invoke-virtual {p1}, Landroid/view/View;->hasFocus()Z

    .line 585
    .line 586
    .line 587
    move-result p1

    .line 588
    if-eqz p1, :cond_5

    .line 589
    .line 590
    iget-object p1, v0, Lwfb;->a:Landroid/widget/EditText;

    .line 591
    .line 592
    invoke-virtual {p1}, Landroid/widget/EditText;->requestFocus()Z

    .line 593
    .line 594
    .line 595
    :cond_5
    if-eqz v1, :cond_6

    .line 596
    .line 597
    invoke-interface {v1}, Landroid/text/Editable;->clear()V

    .line 598
    .line 599
    .line 600
    :cond_6
    check-cast p0, Lwfo;

    .line 601
    .line 602
    invoke-virtual {p0}, Lwfo;->x()V

    .line 603
    .line 604
    .line 605
    :cond_7
    :goto_0
    return-void

    .line 606
    nop

    .line 607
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
