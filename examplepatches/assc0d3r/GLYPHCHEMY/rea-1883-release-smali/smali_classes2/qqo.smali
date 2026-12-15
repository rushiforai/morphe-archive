.class public final synthetic Lqqo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lqqo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqqo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqqo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lqqo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqqo;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqqo;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Lqqo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Lvgj;

    .line 11
    .line 12
    iget v2, v0, Lvgj;->b:I

    .line 13
    .line 14
    if-ne v2, v1, :cond_1

    .line 15
    .line 16
    iget-object v0, v0, Lvgj;->c:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v0, Lvgi;

    .line 19
    .line 20
    goto/16 :goto_2

    .line 21
    .line 22
    :pswitch_0
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lspy;

    .line 27
    .line 28
    check-cast v0, Ltfk;

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Lspy;->c(Ltfk;)V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :pswitch_1
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v0, Lrwg;

    .line 41
    .line 42
    iput-object v1, v0, Lrwg;->f:Lj$/time/Instant;

    .line 43
    .line 44
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 45
    .line 46
    sget-object v0, Lrwj;->a:Lrwj;

    .line 47
    .line 48
    new-array v1, v2, [Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_2
    sget-object v0, Lrob;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 55
    .line 56
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Landroid/content/Context;

    .line 59
    .line 60
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    sget-object v1, Lxej;->a:Lxej;

    .line 65
    .line 66
    const-string v2, "survey_onboarding_banner_shown_trigger_ids"

    .line 67
    .line 68
    invoke-virtual {v0, v2, v1}, Lcgm;->e(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    new-instance v3, Lxad;

    .line 73
    .line 74
    invoke-direct {v3}, Lxad;-><init>()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v3, v1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 78
    .line 79
    .line 80
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 81
    .line 82
    invoke-virtual {v3, p0}, Lxad;->h(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v3}, Lxad;->g()Lxaf;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-virtual {v0, v2, p0}, Lcgm;->j(Ljava/lang/String;Ljava/util/Set;)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_3
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 94
    .line 95
    new-instance v1, Lrlu;

    .line 96
    .line 97
    check-cast v0, Landroid/view/inputmethod/InputMethodSubtype;

    .line 98
    .line 99
    invoke-virtual {v0}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 104
    .line 105
    .line 106
    move-result-wide v2

    .line 107
    invoke-direct {v1, v0, v2, v3}, Lrlu;-><init>(IJ)V

    .line 108
    .line 109
    .line 110
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lrlv;

    .line 113
    .line 114
    iget-object p0, p0, Lrlv;->f:Ljava/util/ArrayDeque;

    .line 115
    .line 116
    invoke-virtual {p0, v1}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :pswitch_4
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 121
    .line 122
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast p0, Lrlv;

    .line 125
    .line 126
    check-cast v0, Landroid/view/inputmethod/InputMethodSubtype;

    .line 127
    .line 128
    invoke-virtual {p0, v0}, Lrlv;->e(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_5
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v0, Lacyx;

    .line 135
    .line 136
    iget-object v0, v0, Lacyx;->a:Ljava/lang/Object;

    .line 137
    .line 138
    const-string v1, "element"

    .line 139
    .line 140
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    check-cast v0, Landroid/view/View;

    .line 144
    .line 145
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Lrkj;

    .line 148
    .line 149
    invoke-virtual {p0, v0}, Lrkj;->a(Landroid/view/View;)V

    .line 150
    .line 151
    .line 152
    return-void

    .line 153
    :pswitch_6
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast v0, Lrkj;

    .line 156
    .line 157
    iget-object v0, v0, Lrkj;->c:Lrkr;

    .line 158
    .line 159
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 160
    .line 161
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    if-eqz v0, :cond_3

    .line 166
    .line 167
    check-cast p0, Lrkr;

    .line 168
    .line 169
    invoke-virtual {p0}, Lrkr;->k()V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_7
    sget-object v0, Lrhb;->a:Lomh;

    .line 174
    .line 175
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 176
    .line 177
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast p0, Landroid/content/Context;

    .line 180
    .line 181
    check-cast v0, Landroid/content/Intent;

    .line 182
    .line 183
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 184
    .line 185
    .line 186
    return-void

    .line 187
    :pswitch_8
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 188
    .line 189
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p0, Landroid/content/Context;

    .line 192
    .line 193
    check-cast v0, Landroid/content/Intent;

    .line 194
    .line 195
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 196
    .line 197
    .line 198
    return-void

    .line 199
    :pswitch_9
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 200
    .line 201
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast v0, Lrfs;

    .line 204
    .line 205
    invoke-virtual {v0, p0}, Lrfs;->f(Lrfr;)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_a
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast v0, Lrag;

    .line 212
    .line 213
    const/4 v2, -0x1

    .line 214
    iput v2, v0, Lrag;->e:I

    .line 215
    .line 216
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast p0, Landroid/view/View;

    .line 219
    .line 220
    invoke-virtual {v0, p0, v1}, Lrag;->e(Landroid/view/View;Z)V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_b
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 225
    .line 226
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast p0, Lrac;

    .line 229
    .line 230
    iget-object p0, p0, Lrac;->a:Lrad;

    .line 231
    .line 232
    check-cast v0, Ljava/lang/String;

    .line 233
    .line 234
    invoke-virtual {p0, v0}, Lnex;->E(Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    return-void

    .line 238
    :pswitch_c
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 245
    .line 246
    .line 247
    move-result v1

    .line 248
    if-eqz v1, :cond_3

    .line 249
    .line 250
    iget-object v1, p0, Lqqo;->a:Ljava/lang/Object;

    .line 251
    .line 252
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    check-cast v2, Ljava/lang/String;

    .line 257
    .line 258
    check-cast v1, Lqzm;

    .line 259
    .line 260
    invoke-virtual {v1, v2}, Lqzm;->R(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    goto :goto_0

    .line 264
    :pswitch_d
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 265
    .line 266
    move-object v1, v0

    .line 267
    check-cast v1, Lqya;

    .line 268
    .line 269
    iget-object v2, v1, Lqya;->a:Lqyi;

    .line 270
    .line 271
    iget-object v2, v2, Lqyi;->b:Landroid/view/View;

    .line 272
    .line 273
    iget-object v3, v1, Lqya;->b:Lqyc;

    .line 274
    .line 275
    iget-object v4, v3, Lqyc;->i:Lbar;

    .line 276
    .line 277
    invoke-virtual {v4, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    check-cast v2, Lqya;

    .line 282
    .line 283
    if-ne v2, v0, :cond_3

    .line 284
    .line 285
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 286
    .line 287
    iget-object v2, v2, Lqya;->a:Lqyi;

    .line 288
    .line 289
    iget-object v2, v2, Lqyi;->c:Landroid/view/View;

    .line 290
    .line 291
    if-ne v2, p0, :cond_3

    .line 292
    .line 293
    iget-object p0, v1, Lqya;->a:Lqyi;

    .line 294
    .line 295
    iget-object p0, p0, Lqyi;->c:Landroid/view/View;

    .line 296
    .line 297
    invoke-virtual {p0, v0}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 298
    .line 299
    .line 300
    iget-object p0, v1, Lqya;->a:Lqyi;

    .line 301
    .line 302
    iget-object p0, p0, Lqyi;->b:Landroid/view/View;

    .line 303
    .line 304
    invoke-virtual {v4, p0}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    iget-object p0, v1, Lqya;->a:Lqyi;

    .line 308
    .line 309
    invoke-virtual {v3, p0}, Lqyc;->G(Lqyi;)Lqxf;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    invoke-virtual {v3, p0, v0}, Lqyc;->J(Lqyi;Lqxf;)V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :pswitch_e
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast v0, Lqxo;

    .line 320
    .line 321
    iget-object v1, v0, Lqxo;->g:Lqxn;

    .line 322
    .line 323
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Landroid/view/View;

    .line 326
    .line 327
    invoke-virtual {v1, p0}, Lqxn;->removeView(Landroid/view/View;)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v0}, Lqxo;->Y()V

    .line 331
    .line 332
    .line 333
    return-void

    .line 334
    :pswitch_f
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast v0, Lwcx;

    .line 337
    .line 338
    invoke-virtual {v0}, Lwcx;->h()Lmrd;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p0, Landroid/view/View;

    .line 345
    .line 346
    invoke-interface {v0, p0}, Lmrd;->m(Landroid/view/View;)V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_10
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast v0, Lwcx;

    .line 353
    .line 354
    invoke-virtual {v0}, Lwcx;->h()Lmrd;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast p0, Landroid/view/View;

    .line 361
    .line 362
    invoke-interface {v0, p0}, Lmrd;->l(Landroid/view/View;)V

    .line 363
    .line 364
    .line 365
    return-void

    .line 366
    :pswitch_11
    move v0, v2

    .line 367
    :goto_1
    iget-object v1, p0, Lqqo;->b:Ljava/lang/Object;

    .line 368
    .line 369
    move-object v3, v1

    .line 370
    check-cast v3, Lxed;

    .line 371
    .line 372
    iget v3, v3, Lxed;->d:I

    .line 373
    .line 374
    if-ge v0, v3, :cond_3

    .line 375
    .line 376
    iget-object v3, p0, Lqqo;->a:Ljava/lang/Object;

    .line 377
    .line 378
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    check-cast v1, Lqty;

    .line 383
    .line 384
    iget-object v4, v1, Lqty;->a:Ljava/lang/CharSequence;

    .line 385
    .line 386
    iget-object v1, v1, Lqty;->b:Lskw;

    .line 387
    .line 388
    move-object v5, v3

    .line 389
    check-cast v5, Lac;

    .line 390
    .line 391
    iget-object v6, v5, Lac;->R:Landroid/view/View;

    .line 392
    .line 393
    if-eqz v6, :cond_0

    .line 394
    .line 395
    invoke-virtual {v5}, Lac;->aq()Z

    .line 396
    .line 397
    .line 398
    move-result v6

    .line 399
    if-eqz v6, :cond_0

    .line 400
    .line 401
    invoke-virtual {v5}, Lac;->D()Laf;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    if-eqz v5, :cond_0

    .line 406
    .line 407
    new-instance v6, Landroidx/preference/Preference;

    .line 408
    .line 409
    invoke-direct {v6, v5}, Landroidx/preference/Preference;-><init>(Landroid/content/Context;)V

    .line 410
    .line 411
    .line 412
    invoke-virtual {v6, v4}, Landroidx/preference/Preference;->V(Ljava/lang/CharSequence;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v6, v2}, Landroidx/preference/Preference;->O(Z)V

    .line 416
    .line 417
    .line 418
    const-class v4, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;

    .line 419
    .line 420
    invoke-virtual {v4}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 421
    .line 422
    .line 423
    move-result-object v4

    .line 424
    iput-object v4, v6, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 425
    .line 426
    invoke-virtual {v6}, Landroidx/preference/Preference;->s()Landroid/os/Bundle;

    .line 427
    .line 428
    .line 429
    move-result-object v4

    .line 430
    const-string v5, "ARG_KEY_LANGUAGE_TAG"

    .line 431
    .line 432
    invoke-virtual {v4, v5, v1}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 433
    .line 434
    .line 435
    check-cast v3, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 436
    .line 437
    invoke-static {v3}, Lkwf;->V(Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;)Landroidx/preference/PreferenceScreen;

    .line 438
    .line 439
    .line 440
    move-result-object v1

    .line 441
    invoke-virtual {v1, v6}, Landroidx/preference/PreferenceGroup;->an(Landroidx/preference/Preference;)V

    .line 442
    .line 443
    .line 444
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 445
    .line 446
    goto :goto_1

    .line 447
    :pswitch_12
    sget v0, Lqpm;->d:I

    .line 448
    .line 449
    iget-object v0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 450
    .line 451
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    check-cast v0, Lnrb;

    .line 456
    .line 457
    iget-object v1, v0, Lnrb;->b:Ljava/lang/Object;

    .line 458
    .line 459
    iget-object v0, v0, Lnrb;->a:Ljava/lang/Object;

    .line 460
    .line 461
    check-cast v1, Lndw;

    .line 462
    .line 463
    iget-object v2, v1, Lndw;->b:Ljava/lang/String;

    .line 464
    .line 465
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 466
    .line 467
    check-cast p0, Lndy;

    .line 468
    .line 469
    invoke-virtual {p0, v2}, Lndy;->i(Ljava/lang/String;)Z

    .line 470
    .line 471
    .line 472
    move-result p0

    .line 473
    if-eqz p0, :cond_3

    .line 474
    .line 475
    invoke-virtual {v1}, Lndw;->f()Z

    .line 476
    .line 477
    .line 478
    move-result p0

    .line 479
    if-eqz p0, :cond_3

    .line 480
    .line 481
    invoke-interface {v0}, Lndv;->hM()V

    .line 482
    .line 483
    .line 484
    return-void

    .line 485
    :pswitch_13
    iget-object v0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast v0, Landroid/view/View;

    .line 488
    .line 489
    invoke-virtual {v0, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 490
    .line 491
    .line 492
    new-instance v3, Lqey;

    .line 493
    .line 494
    const/4 v4, 0x0

    .line 495
    const v5, 0x7fffffff

    .line 496
    .line 497
    .line 498
    const/16 v6, -0x2752

    .line 499
    .line 500
    const-string v7, ""

    .line 501
    .line 502
    invoke-direct {v3, v6, v4, v7, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 503
    .line 504
    .line 505
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 506
    .line 507
    .line 508
    move-result-object v3

    .line 509
    iget-object p0, p0, Lqqo;->b:Ljava/lang/Object;

    .line 510
    .line 511
    check-cast p0, Lqqs;

    .line 512
    .line 513
    iget-object v4, p0, Lqqs;->b:Ljava/util/function/Consumer;

    .line 514
    .line 515
    invoke-static {v4, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    const-string v3, "voice_toolbar_onboarding"

    .line 527
    .line 528
    const/4 v4, 0x3

    .line 529
    invoke-virtual {v0, v3, v4}, Lcgm;->g(Ljava/lang/String;I)V

    .line 530
    .line 531
    .line 532
    new-instance v3, Lrhg;

    .line 533
    .line 534
    const/4 v9, 0x0

    .line 535
    new-array v10, v2, [I

    .line 536
    .line 537
    const/4 v4, 0x2

    .line 538
    const/4 v5, 0x0

    .line 539
    const/4 v6, 0x0

    .line 540
    const/4 v7, 0x0

    .line 541
    const/4 v8, 0x0

    .line 542
    invoke-direct/range {v3 .. v10}, Lrhg;-><init>(ILpjh;ILjava/util/concurrent/Callable;II[I)V

    .line 543
    .line 544
    .line 545
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    const-string v2, "HardKeyShortcutNotification.disableShortcuts->NotificationCenter.notify"

    .line 550
    .line 551
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    :try_start_0
    invoke-virtual {v0, v3}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 555
    .line 556
    .line 557
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 558
    .line 559
    .line 560
    iput-boolean v1, p0, Lqqs;->d:Z

    .line 561
    .line 562
    goto :goto_3

    .line 563
    :catchall_0
    move-exception v0

    .line 564
    move-object p0, v0

    .line 565
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 566
    .line 567
    .line 568
    throw p0

    .line 569
    :cond_1
    sget-object v0, Lvgi;->a:Lvgi;

    .line 570
    .line 571
    :goto_2
    iget-object p0, p0, Lqqo;->a:Ljava/lang/Object;

    .line 572
    .line 573
    const-string v1, "getAudio(...)"

    .line 574
    .line 575
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    sget-object v1, Lsnk;->ac:Lomh;

    .line 579
    .line 580
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    move-result-object v1

    .line 584
    check-cast v1, Ljava/lang/Boolean;

    .line 585
    .line 586
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 587
    .line 588
    .line 589
    move-result v1

    .line 590
    if-eqz v1, :cond_2

    .line 591
    .line 592
    move-object v1, p0

    .line 593
    check-cast v1, Lspy;

    .line 594
    .line 595
    iget-object v1, v1, Lspy;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 596
    .line 597
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 598
    .line 599
    .line 600
    move-result v1

    .line 601
    if-nez v1, :cond_3

    .line 602
    .line 603
    :cond_2
    check-cast p0, Lspy;

    .line 604
    .line 605
    iget-object v1, p0, Lspy;->h:Ljava/util/Queue;

    .line 606
    .line 607
    invoke-interface {v1, v0}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 608
    .line 609
    .line 610
    iget-object v0, p0, Lspy;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 611
    .line 612
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    check-cast v0, Ltfk;

    .line 617
    .line 618
    if-eqz v0, :cond_3

    .line 619
    .line 620
    invoke-virtual {p0, v0}, Lspy;->c(Ltfk;)V

    .line 621
    .line 622
    .line 623
    :cond_3
    :goto_3
    return-void

    .line 624
    nop

    .line 625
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
