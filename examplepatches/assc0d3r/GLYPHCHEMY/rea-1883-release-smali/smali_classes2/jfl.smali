.class public final synthetic Ljfl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljfl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljfl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 14

    .line 1
    iget v0, p0, Ljfl;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const/16 v3, -0x2778

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    const-string v5, "initial_data"

    .line 11
    .line 12
    const-string v6, "activation_source"

    .line 13
    .line 14
    const/4 v7, 0x1

    .line 15
    packed-switch v0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/16 v5, 0x1a2

    .line 25
    .line 26
    const-string v6, "EmojiKitchenBrowseSearchKeyboard.java"

    .line 27
    .line 28
    const-string v2, "Failed to fetch recent emojis"

    .line 29
    .line 30
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard"

    .line 31
    .line 32
    const-string v4, "showRecentlyPickedEmojis"

    .line 33
    .line 34
    move-object v1, p1

    .line 35
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 39
    .line 40
    sget-object p1, Lxed;->a:Lwyx;

    .line 41
    .line 42
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->k(Lwyx;)V

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :pswitch_0
    check-cast p1, Lwyx;

    .line 49
    .line 50
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->k(Lwyx;)V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_1
    check-cast p1, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_6

    .line 65
    .line 66
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 69
    .line 70
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->f:Lnrc;

    .line 71
    .line 72
    if-eqz p0, :cond_6

    .line 73
    .line 74
    invoke-virtual {p0}, Lnrc;->e()V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :pswitch_2
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 81
    .line 82
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->b:Ljat;

    .line 83
    .line 84
    check-cast p1, Lnvn;

    .line 85
    .line 86
    invoke-virtual {v0}, Ljat;->d()V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p0, v7}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->N(Z)V

    .line 90
    .line 91
    .line 92
    invoke-static {}, Ljqw;->a()Llar;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {v0, p1}, Llar;->f(Lnvn;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Llar;->e()Ljqw;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    sget-object v0, Lojw;->b:Lojw;

    .line 104
    .line 105
    invoke-static {v6, v0, v5, p1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->g:Ljhq;

    .line 110
    .line 111
    if-eqz v0, :cond_0

    .line 112
    .line 113
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 114
    .line 115
    invoke-virtual {v0, v1, p1}, Ljhq;->f(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    :cond_0
    invoke-static {}, Lizu;->f()Z

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-eqz v0, :cond_3

    .line 123
    .line 124
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->k()V

    .line 125
    .line 126
    .line 127
    iget-object v8, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->y:Landroid/content/Context;

    .line 128
    .line 129
    invoke-static {v8}, Lkwf;->B(Landroid/content/Context;)I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 134
    .line 135
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->e:Landroidx/coordinatorlayout/widget/CoordinatorLayout;

    .line 136
    .line 137
    new-instance v3, Landroid/animation/AnimatorSet;

    .line 138
    .line 139
    invoke-direct {v3}, Landroid/animation/AnimatorSet;-><init>()V

    .line 140
    .line 141
    .line 142
    if-eqz v1, :cond_2

    .line 143
    .line 144
    if-eqz v2, :cond_2

    .line 145
    .line 146
    const v5, 0x7f0b0279

    .line 147
    .line 148
    .line 149
    invoke-virtual {v1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    const/4 v5, 0x3

    .line 154
    if-eq v0, v5, :cond_1

    .line 155
    .line 156
    const v0, 0x7f0b02c7

    .line 157
    .line 158
    .line 159
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    :cond_1
    move-object v11, v4

    .line 164
    const v0, 0x7f0b02c5

    .line 165
    .line 166
    .line 167
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 168
    .line 169
    .line 170
    move-result-object v12

    .line 171
    const/4 v13, 0x2

    .line 172
    move-object v10, v9

    .line 173
    invoke-static/range {v8 .. v13}, Lkvl;->ao(Landroid/content/Context;Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)Landroid/animation/AnimatorSet;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    const v1, 0x7f0b0268

    .line 178
    .line 179
    .line 180
    invoke-static {v2, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    invoke-static {v8, v1, v7}, Lkvl;->ap(Landroid/content/Context;Landroid/view/View;I)Landroid/animation/AnimatorSet;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    const v4, 0x7f0b0264

    .line 189
    .line 190
    .line 191
    invoke-static {v2, v4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    invoke-virtual {v3, v0}, Landroid/animation/AnimatorSet;->play(Landroid/animation/Animator;)Landroid/animation/AnimatorSet$Builder;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-virtual {v0, v1}, Landroid/animation/AnimatorSet$Builder;->with(Landroid/animation/Animator;)Landroid/animation/AnimatorSet$Builder;

    .line 200
    .line 201
    .line 202
    new-instance v0, Ljgv;

    .line 203
    .line 204
    invoke-direct {v0, v2, v9, v12}, Ljgv;-><init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v3, v0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 208
    .line 209
    .line 210
    :cond_2
    iput-object v3, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->h:Landroid/animation/AnimatorSet;

    .line 211
    .line 212
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->h:Landroid/animation/AnimatorSet;

    .line 213
    .line 214
    new-instance v1, Ljgz;

    .line 215
    .line 216
    invoke-direct {v1, p0, p1}, Ljgz;-><init>(Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;Lwze;)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {v0, v1}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 220
    .line 221
    .line 222
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->h:Landroid/animation/AnimatorSet;

    .line 223
    .line 224
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->start()V

    .line 225
    .line 226
    .line 227
    return-void

    .line 228
    :cond_3
    invoke-virtual {p0, v7}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->S(Z)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_3
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->a:Lxhg;

    .line 233
    .line 234
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    const/16 v5, 0x393

    .line 239
    .line 240
    const-string v6, "EmojiPickerTabletKeyboard.java"

    .line 241
    .line 242
    const-string v2, "Failed to search emojis"

    .line 243
    .line 244
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard"

    .line 245
    .line 246
    const-string v4, "requestEmojiSearchSuggestions"

    .line 247
    .line 248
    move-object v1, p1

    .line 249
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 250
    .line 251
    .line 252
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 253
    .line 254
    sget-object p1, Lxed;->a:Lwyx;

    .line 255
    .line 256
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 257
    .line 258
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->E(Lwyx;)V

    .line 259
    .line 260
    .line 261
    return-void

    .line 262
    :pswitch_4
    move-object v1, p1

    .line 263
    move-object p1, v1

    .line 264
    check-cast p1, Lwyx;

    .line 265
    .line 266
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 269
    .line 270
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->E(Lwyx;)V

    .line 271
    .line 272
    .line 273
    return-void

    .line 274
    :pswitch_5
    move-object v1, p1

    .line 275
    move-object p1, v1

    .line 276
    check-cast p1, Ljava/lang/Float;

    .line 277
    .line 278
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 279
    .line 280
    .line 281
    move-result p1

    .line 282
    int-to-float p1, p1

    .line 283
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast p0, Landroid/view/View;

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :pswitch_6
    move-object v1, p1

    .line 292
    move-object p1, v1

    .line 293
    check-cast p1, Ljava/lang/Float;

    .line 294
    .line 295
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 296
    .line 297
    .line 298
    move-result p1

    .line 299
    int-to-float p1, p1

    .line 300
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast p0, Landroid/view/View;

    .line 303
    .line 304
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 305
    .line 306
    .line 307
    return-void

    .line 308
    :pswitch_7
    move-object v1, p1

    .line 309
    move-object p1, v1

    .line 310
    check-cast p1, Ljava/lang/Float;

    .line 311
    .line 312
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 313
    .line 314
    .line 315
    move-result p1

    .line 316
    int-to-float p1, p1

    .line 317
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast p0, Landroid/view/View;

    .line 320
    .line 321
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 322
    .line 323
    .line 324
    return-void

    .line 325
    :pswitch_8
    move-object v1, p1

    .line 326
    move-object p1, v1

    .line 327
    check-cast p1, Ljava/lang/Float;

    .line 328
    .line 329
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 330
    .line 331
    .line 332
    move-result p1

    .line 333
    int-to-float p1, p1

    .line 334
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast p0, Landroid/view/View;

    .line 337
    .line 338
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 339
    .line 340
    .line 341
    return-void

    .line 342
    :pswitch_9
    move-object v1, p1

    .line 343
    move-object p1, v1

    .line 344
    check-cast p1, Ljava/lang/Float;

    .line 345
    .line 346
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 347
    .line 348
    .line 349
    move-result p1

    .line 350
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Landroid/view/View;

    .line 353
    .line 354
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 355
    .line 356
    .line 357
    return-void

    .line 358
    :pswitch_a
    move-object v1, p1

    .line 359
    move-object p1, v1

    .line 360
    check-cast p1, Lojj;

    .line 361
    .line 362
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 363
    .line 364
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 365
    .line 366
    .line 367
    return-void

    .line 368
    :pswitch_b
    move-object v1, p1

    .line 369
    move-object p1, v1

    .line 370
    check-cast p1, Lnvn;

    .line 371
    .line 372
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 373
    .line 374
    check-cast p0, Ljgo;

    .line 375
    .line 376
    iget-object v0, p0, Ljgo;->b:Ljat;

    .line 377
    .line 378
    invoke-virtual {v0}, Ljat;->d()V

    .line 379
    .line 380
    .line 381
    iget-object v0, p0, Ljgo;->c:Ljgn;

    .line 382
    .line 383
    invoke-interface {v0, v7}, Ljgn;->d(Z)V

    .line 384
    .line 385
    .line 386
    invoke-static {}, Ljqw;->a()Llar;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    invoke-virtual {v1, p1}, Llar;->f(Lnvn;)V

    .line 391
    .line 392
    .line 393
    invoke-interface {v0}, Ljgn;->a()I

    .line 394
    .line 395
    .line 396
    move-result p1

    .line 397
    invoke-interface {v0}, Ljgn;->b()I

    .line 398
    .line 399
    .line 400
    move-result v0

    .line 401
    new-instance v7, Lody;

    .line 402
    .line 403
    invoke-direct {v7, p1, v0}, Lody;-><init>(II)V

    .line 404
    .line 405
    .line 406
    invoke-static {v7}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 407
    .line 408
    .line 409
    move-result-object p1

    .line 410
    iput-object p1, v1, Llar;->a:Ljava/lang/Object;

    .line 411
    .line 412
    invoke-virtual {v1}, Llar;->e()Ljqw;

    .line 413
    .line 414
    .line 415
    move-result-object p1

    .line 416
    sget-object v0, Lojw;->b:Lojw;

    .line 417
    .line 418
    invoke-static {v6, v0, v5, p1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 419
    .line 420
    .line 421
    move-result-object p1

    .line 422
    new-instance v0, Lqey;

    .line 423
    .line 424
    new-instance v1, Lqgf;

    .line 425
    .line 426
    sget-object v5, Lhab;->f:Lqge;

    .line 427
    .line 428
    invoke-direct {v1, v5, p1}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    invoke-direct {v0, v3, v4, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 432
    .line 433
    .line 434
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 435
    .line 436
    .line 437
    move-result-object p1

    .line 438
    iget-object p0, p0, Ljgo;->a:Lpnq;

    .line 439
    .line 440
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 441
    .line 442
    .line 443
    return-void

    .line 444
    :pswitch_c
    move-object v1, p1

    .line 445
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->a:Lxhg;

    .line 446
    .line 447
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    const/16 v5, 0x18a

    .line 452
    .line 453
    const-string v6, "SearchKeyboardEmojiSpecializerM2.java"

    .line 454
    .line 455
    const-string v2, "Failed to fetch recent emojis"

    .line 456
    .line 457
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2"

    .line 458
    .line 459
    const-string v4, "showRecentlyPickedEmojis"

    .line 460
    .line 461
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 462
    .line 463
    .line 464
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 465
    .line 466
    sget-object p1, Lxed;->a:Lwyx;

    .line 467
    .line 468
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 469
    .line 470
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->k(Lwyx;)V

    .line 471
    .line 472
    .line 473
    return-void

    .line 474
    :pswitch_d
    check-cast p1, Lwyx;

    .line 475
    .line 476
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 479
    .line 480
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->k(Lwyx;)V

    .line 481
    .line 482
    .line 483
    return-void

    .line 484
    :pswitch_e
    move-object v6, p1

    .line 485
    check-cast v6, Ljava/lang/Throwable;

    .line 486
    .line 487
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->a:Lxhg;

    .line 488
    .line 489
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    const/16 v4, 0x2fb

    .line 494
    .line 495
    const-string v5, "EmojiSearchResultSimplifiedKeyboard.java"

    .line 496
    .line 497
    const-string v1, "Failed to search emojis"

    .line 498
    .line 499
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard"

    .line 500
    .line 501
    const-string v3, "requestEmojiSearchSuggestions"

    .line 502
    .line 503
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 504
    .line 505
    .line 506
    instance-of p1, v6, Ljey;

    .line 507
    .line 508
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 509
    .line 510
    if-eqz p1, :cond_4

    .line 511
    .line 512
    check-cast v6, Ljey;

    .line 513
    .line 514
    invoke-static {v6}, Lkvl;->as(Ljey;)Z

    .line 515
    .line 516
    .line 517
    move-result p1

    .line 518
    if-eqz p1, :cond_4

    .line 519
    .line 520
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 521
    .line 522
    invoke-virtual {p0, v6}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->l(Ljey;)V

    .line 523
    .line 524
    .line 525
    return-void

    .line 526
    :cond_4
    sget-object p1, Lxed;->a:Lwyx;

    .line 527
    .line 528
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 529
    .line 530
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->k(Lwyx;)V

    .line 531
    .line 532
    .line 533
    return-void

    .line 534
    :pswitch_f
    check-cast p1, Lwyx;

    .line 535
    .line 536
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 539
    .line 540
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->k(Lwyx;)V

    .line 541
    .line 542
    .line 543
    return-void

    .line 544
    :pswitch_10
    check-cast p1, Lnvn;

    .line 545
    .line 546
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 547
    .line 548
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 549
    .line 550
    iput-boolean v7, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->e:Z

    .line 551
    .line 552
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->c:Ljat;

    .line 553
    .line 554
    invoke-virtual {v0}, Ljat;->d()V

    .line 555
    .line 556
    .line 557
    invoke-static {}, Ljqw;->a()Llar;

    .line 558
    .line 559
    .line 560
    move-result-object v0

    .line 561
    invoke-virtual {v0, p1}, Llar;->f(Lnvn;)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {v0, v1}, Llar;->g(Z)V

    .line 565
    .line 566
    .line 567
    invoke-virtual {v0}, Llar;->e()Ljqw;

    .line 568
    .line 569
    .line 570
    move-result-object p1

    .line 571
    sget-object v0, Lojw;->b:Lojw;

    .line 572
    .line 573
    invoke-static {v6, v0, v5, p1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 574
    .line 575
    .line 576
    move-result-object p1

    .line 577
    new-instance v0, Lqey;

    .line 578
    .line 579
    new-instance v1, Lqgf;

    .line 580
    .line 581
    sget-object v5, Lhab;->f:Lqge;

    .line 582
    .line 583
    invoke-direct {v1, v5, p1}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 584
    .line 585
    .line 586
    invoke-direct {v0, v3, v4, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 587
    .line 588
    .line 589
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 590
    .line 591
    .line 592
    move-result-object p1

    .line 593
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->z:Lpnq;

    .line 594
    .line 595
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 596
    .line 597
    .line 598
    goto :goto_0

    .line 599
    :pswitch_11
    move-object v6, p1

    .line 600
    check-cast v6, Ljava/lang/Throwable;

    .line 601
    .line 602
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->a:Lxhg;

    .line 603
    .line 604
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    const/16 v4, 0x2e5

    .line 609
    .line 610
    const-string v5, "EmojiSearchResultKeyboard.java"

    .line 611
    .line 612
    const-string v1, "Failed to search emojis"

    .line 613
    .line 614
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard"

    .line 615
    .line 616
    const-string v3, "requestEmojiSearchSuggestions"

    .line 617
    .line 618
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 619
    .line 620
    .line 621
    instance-of p1, v6, Ljey;

    .line 622
    .line 623
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 624
    .line 625
    if-eqz p1, :cond_5

    .line 626
    .line 627
    check-cast v6, Ljey;

    .line 628
    .line 629
    invoke-static {v6}, Lkvl;->as(Ljey;)Z

    .line 630
    .line 631
    .line 632
    move-result p1

    .line 633
    if-eqz p1, :cond_5

    .line 634
    .line 635
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;

    .line 636
    .line 637
    invoke-virtual {p0, v6}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->l(Ljey;)V

    .line 638
    .line 639
    .line 640
    goto :goto_0

    .line 641
    :cond_5
    sget-object p1, Lxed;->a:Lwyx;

    .line 642
    .line 643
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;

    .line 644
    .line 645
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->k(Lwyx;)V

    .line 646
    .line 647
    .line 648
    goto :goto_0

    .line 649
    :pswitch_12
    check-cast p1, Lnvn;

    .line 650
    .line 651
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 652
    .line 653
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;

    .line 654
    .line 655
    iput-boolean v7, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->d:Z

    .line 656
    .line 657
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->b:Ljat;

    .line 658
    .line 659
    invoke-virtual {v0}, Ljat;->d()V

    .line 660
    .line 661
    .line 662
    invoke-static {}, Ljqw;->a()Llar;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    invoke-virtual {v0, p1}, Llar;->f(Lnvn;)V

    .line 667
    .line 668
    .line 669
    invoke-virtual {v0, v1}, Llar;->g(Z)V

    .line 670
    .line 671
    .line 672
    invoke-virtual {v0}, Llar;->e()Ljqw;

    .line 673
    .line 674
    .line 675
    move-result-object p1

    .line 676
    sget-object v0, Lojw;->b:Lojw;

    .line 677
    .line 678
    invoke-static {v6, v0, v5, p1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 679
    .line 680
    .line 681
    move-result-object p1

    .line 682
    new-instance v0, Lqey;

    .line 683
    .line 684
    new-instance v1, Lqgf;

    .line 685
    .line 686
    sget-object v5, Lhab;->f:Lqge;

    .line 687
    .line 688
    invoke-direct {v1, v5, p1}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 689
    .line 690
    .line 691
    invoke-direct {v0, v3, v4, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 692
    .line 693
    .line 694
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 695
    .line 696
    .line 697
    move-result-object p1

    .line 698
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->z:Lpnq;

    .line 699
    .line 700
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 701
    .line 702
    .line 703
    goto :goto_0

    .line 704
    :pswitch_13
    check-cast p1, Lwyx;

    .line 705
    .line 706
    iget-object p0, p0, Ljfl;->a:Ljava/lang/Object;

    .line 707
    .line 708
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;

    .line 709
    .line 710
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->k(Lwyx;)V

    .line 711
    .line 712
    .line 713
    :cond_6
    :goto_0
    return-void

    .line 714
    nop

    .line 715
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Ljfl;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
