.class public final synthetic Liuj;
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
    iput p2, p0, Liuj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liuj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Liuj;->$cid:I

    .line 4
    .line 5
    const-string v2, "initial_data"

    .line 6
    .line 7
    const-string v3, "activation_source"

    .line 8
    .line 9
    const/16 v4, -0x274c

    .line 10
    .line 11
    const/4 v5, 0x3

    .line 12
    const-string v6, "should_show_ja_setup_flow_again"

    .line 13
    .line 14
    const-string v7, "Check failed."

    .line 15
    .line 16
    const/4 v8, 0x4

    .line 17
    const v9, 0x7fffffff

    .line 18
    .line 19
    .line 20
    const/4 v10, 0x0

    .line 21
    const/4 v11, 0x0

    .line 22
    const/4 v12, 0x1

    .line 23
    packed-switch v1, :pswitch_data_0

    .line 24
    .line 25
    .line 26
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 29
    .line 30
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->V()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :pswitch_0
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 37
    .line 38
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->J()V

    .line 39
    .line 40
    .line 41
    new-instance v1, Lqey;

    .line 42
    .line 43
    const/16 v2, -0x7538

    .line 44
    .line 45
    invoke-direct {v1, v2, v10, v10, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 53
    .line 54
    .line 55
    move-result-wide v2

    .line 56
    iput-wide v2, v1, Lojj;->j:J

    .line 57
    .line 58
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->z:Lpnq;

    .line 59
    .line 60
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_1
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 67
    .line 68
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->N()V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_2
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 75
    .line 76
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->V()V

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :pswitch_3
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 81
    .line 82
    sget-object v1, Lnev;->a:Lnev;

    .line 83
    .line 84
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 85
    .line 86
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->J(Lnev;)V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    :pswitch_4
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 93
    .line 94
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->q:Lmbk;

    .line 95
    .line 96
    if-eqz v0, :cond_12

    .line 97
    .line 98
    invoke-virtual {v0}, Lmbk;->p()V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :pswitch_5
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 103
    .line 104
    sget-object v1, Lnev;->a:Lnev;

    .line 105
    .line 106
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 107
    .line 108
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->K(Lnev;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_6
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 113
    .line 114
    move-object v1, v0

    .line 115
    check-cast v1, Ljlh;

    .line 116
    .line 117
    iget-object v2, v1, Ljlh;->i:Ljlb;

    .line 118
    .line 119
    if-eqz v2, :cond_0

    .line 120
    .line 121
    new-instance v3, Ljhh;

    .line 122
    .line 123
    const/4 v4, 0x7

    .line 124
    invoke-direct {v3, v0, v4}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 125
    .line 126
    .line 127
    iput-object v3, v1, Ljlh;->j:Ljava/lang/Runnable;

    .line 128
    .line 129
    invoke-virtual {v2}, Ljlb;->close()V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :cond_0
    invoke-virtual {v1}, Ljlh;->i()V

    .line 134
    .line 135
    .line 136
    return-void

    .line 137
    :pswitch_7
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 138
    .line 139
    sget-object v1, Lxqm;->p:Lxqm;

    .line 140
    .line 141
    check-cast v0, Ljlb;

    .line 142
    .line 143
    iget-object v2, v0, Ljlb;->a:Ljla;

    .line 144
    .line 145
    check-cast v2, Ljlh;

    .line 146
    .line 147
    invoke-virtual {v2, v1}, Ljlh;->f(Lxqm;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0}, Ljlb;->a()V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :pswitch_8
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v0, Ljhq;

    .line 157
    .line 158
    invoke-virtual {v0}, Ljhq;->a()Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    if-nez v1, :cond_1

    .line 167
    .line 168
    iget-boolean v1, v0, Ljhq;->l:Z

    .line 169
    .line 170
    if-nez v1, :cond_1

    .line 171
    .line 172
    invoke-virtual {v0}, Ljhq;->b()V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :cond_1
    iget-object v1, v0, Ljhq;->f:Ljxf;

    .line 177
    .line 178
    if-eqz v1, :cond_2

    .line 179
    .line 180
    invoke-virtual {v1}, Ljxf;->d()V

    .line 181
    .line 182
    .line 183
    :cond_2
    new-instance v1, Lwza;

    .line 184
    .line 185
    invoke-direct {v1, v8}, Lwza;-><init>(I)V

    .line 186
    .line 187
    .line 188
    sget-object v4, Lojw;->b:Lojw;

    .line 189
    .line 190
    invoke-virtual {v1, v3, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    iget-object v3, v0, Ljhq;->i:Ljqw;

    .line 194
    .line 195
    if-eqz v3, :cond_3

    .line 196
    .line 197
    iget-boolean v4, v3, Ljqw;->c:Z

    .line 198
    .line 199
    if-eqz v4, :cond_3

    .line 200
    .line 201
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    :cond_3
    iget-object v0, v0, Ljhq;->e:Ljhp;

    .line 205
    .line 206
    invoke-virtual {v1, v12}, Lwza;->f(Z)Lwze;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    invoke-interface {v0, v1}, Ljhp;->K(Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    return-void

    .line 214
    :pswitch_9
    new-instance v1, Lqey;

    .line 215
    .line 216
    invoke-direct {v1, v4, v10, v10, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 217
    .line 218
    .line 219
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 226
    .line 227
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->z:Lpnq;

    .line 228
    .line 229
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :pswitch_a
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 234
    .line 235
    move-object v1, v0

    .line 236
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 237
    .line 238
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v4

    .line 242
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    if-nez v4, :cond_4

    .line 247
    .line 248
    move-object v4, v0

    .line 249
    check-cast v4, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 250
    .line 251
    iget-boolean v5, v4, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->k:Z

    .line 252
    .line 253
    if-nez v5, :cond_4

    .line 254
    .line 255
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->o()V

    .line 256
    .line 257
    .line 258
    return-void

    .line 259
    :cond_4
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 260
    .line 261
    iput-boolean v12, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->j:Z

    .line 262
    .line 263
    new-instance v4, Lwza;

    .line 264
    .line 265
    invoke-direct {v4, v8}, Lwza;-><init>(I)V

    .line 266
    .line 267
    .line 268
    sget-object v5, Lojw;->b:Lojw;

    .line 269
    .line 270
    invoke-virtual {v4, v3, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 271
    .line 272
    .line 273
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->g:Ljqw;

    .line 274
    .line 275
    if-eqz v3, :cond_5

    .line 276
    .line 277
    iget-boolean v5, v3, Ljqw;->c:Z

    .line 278
    .line 279
    if-eqz v5, :cond_5

    .line 280
    .line 281
    invoke-virtual {v4, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 282
    .line 283
    .line 284
    :cond_5
    iget-boolean v2, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->k:Z

    .line 285
    .line 286
    if-nez v2, :cond_6

    .line 287
    .line 288
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    const-string v2, "query"

    .line 293
    .line 294
    invoke-virtual {v4, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 295
    .line 296
    .line 297
    :cond_6
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->z:Lpnq;

    .line 298
    .line 299
    new-instance v1, Lqey;

    .line 300
    .line 301
    new-instance v2, Lqgf;

    .line 302
    .line 303
    sget-object v3, Lqge;->e:Lqge;

    .line 304
    .line 305
    invoke-virtual {v4, v12}, Lwza;->f(Z)Lwze;

    .line 306
    .line 307
    .line 308
    move-result-object v4

    .line 309
    invoke-direct {v2, v3, v4}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    const/16 v3, -0x2778

    .line 313
    .line 314
    invoke-direct {v1, v3, v10, v2, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 315
    .line 316
    .line 317
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 322
    .line 323
    .line 324
    return-void

    .line 325
    :pswitch_b
    new-instance v1, Lqey;

    .line 326
    .line 327
    invoke-direct {v1, v4, v10, v10, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 328
    .line 329
    .line 330
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 331
    .line 332
    .line 333
    move-result-object v1

    .line 334
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 337
    .line 338
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->z:Lpnq;

    .line 339
    .line 340
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 341
    .line 342
    .line 343
    return-void

    .line 344
    :goto_0
    :pswitch_c
    iget-object v1, v0, Liuj;->a:Ljava/lang/Object;

    .line 345
    .line 346
    check-cast v1, Ljcw;

    .line 347
    .line 348
    iget-object v1, v1, Ljcw;->c:Ljdn;

    .line 349
    .line 350
    check-cast v1, Ljdt;

    .line 351
    .line 352
    iget-object v2, v1, Ljdt;->i:Ladjd;

    .line 353
    .line 354
    invoke-virtual {v2}, Ladjd;->c()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    move-object v13, v3

    .line 359
    check-cast v13, Ljdf;

    .line 360
    .line 361
    iget-object v4, v13, Ljdf;->b:Ljde;

    .line 362
    .line 363
    sget-object v5, Ljde;->b:Ljde;

    .line 364
    .line 365
    if-ne v4, v5, :cond_8

    .line 366
    .line 367
    sget-object v15, Ljde;->a:Ljde;

    .line 368
    .line 369
    sget-object v17, Lacuq;->a:Lacuq;

    .line 370
    .line 371
    const/16 v18, 0x0

    .line 372
    .line 373
    const/16 v19, 0x15

    .line 374
    .line 375
    const/4 v14, 0x0

    .line 376
    const/16 v16, 0x0

    .line 377
    .line 378
    invoke-static/range {v13 .. v19}, Ljdf;->b(Ljdf;ZLjde;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;I)Ljdf;

    .line 379
    .line 380
    .line 381
    move-result-object v4

    .line 382
    invoke-virtual {v2, v3, v4}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    move-result v2

    .line 386
    if-eqz v2, :cond_7

    .line 387
    .line 388
    iget-object v0, v1, Ljdt;->e:Lqhw;

    .line 389
    .line 390
    sget-object v1, Lgyn;->D:Lgyn;

    .line 391
    .line 392
    sget-object v2, Lxqp;->a:Lxqp;

    .line 393
    .line 394
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 395
    .line 396
    .line 397
    move-result-object v2

    .line 398
    invoke-static {v2}, Lxlq;->g(Laawz;)Lwin;

    .line 399
    .line 400
    .line 401
    move-result-object v2

    .line 402
    invoke-virtual {v2}, Lwin;->g()V

    .line 403
    .line 404
    .line 405
    sget-object v3, Lxqo;->b:Lxqo;

    .line 406
    .line 407
    invoke-virtual {v2, v3}, Lwin;->e(Lxqo;)V

    .line 408
    .line 409
    .line 410
    sget-object v3, Lxqm;->B:Lxqm;

    .line 411
    .line 412
    invoke-virtual {v2, v3}, Lwin;->d(Lxqm;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v2}, Lwin;->c()Lxqp;

    .line 416
    .line 417
    .line 418
    move-result-object v2

    .line 419
    new-array v3, v12, [Ljava/lang/Object;

    .line 420
    .line 421
    aput-object v2, v3, v11

    .line 422
    .line 423
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    return-void

    .line 427
    :cond_7
    goto :goto_0

    .line 428
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 429
    .line 430
    invoke-direct {v0, v7}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    throw v0

    .line 434
    :pswitch_d
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 435
    .line 436
    check-cast v0, Ljcw;

    .line 437
    .line 438
    iget-object v0, v0, Ljcw;->c:Ljdn;

    .line 439
    .line 440
    check-cast v0, Ljdt;

    .line 441
    .line 442
    iget-object v1, v0, Ljdt;->i:Ladjd;

    .line 443
    .line 444
    invoke-virtual {v1}, Ladjd;->c()Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object v1

    .line 448
    check-cast v1, Ljdf;

    .line 449
    .line 450
    iget-object v2, v1, Ljdf;->b:Ljde;

    .line 451
    .line 452
    sget-object v3, Ljde;->b:Ljde;

    .line 453
    .line 454
    if-ne v2, v3, :cond_a

    .line 455
    .line 456
    iget-object v2, v1, Ljdf;->d:Ljava/util/Set;

    .line 457
    .line 458
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 459
    .line 460
    .line 461
    move-result v2

    .line 462
    if-nez v2, :cond_9

    .line 463
    .line 464
    iget-object v2, v0, Ljdt;->f:Ladci;

    .line 465
    .line 466
    new-instance v3, Lwi;

    .line 467
    .line 468
    const/16 v4, 0xd

    .line 469
    .line 470
    invoke-direct {v3, v0, v1, v10, v4}, Lwi;-><init>(Ljdt;Ljdf;Lacvx;I)V

    .line 471
    .line 472
    .line 473
    invoke-static {v2, v10, v11, v3, v5}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 474
    .line 475
    .line 476
    iget-object v0, v0, Ljdt;->e:Lqhw;

    .line 477
    .line 478
    sget-object v1, Lgyn;->D:Lgyn;

    .line 479
    .line 480
    sget-object v2, Lxqp;->a:Lxqp;

    .line 481
    .line 482
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    invoke-static {v2}, Lxlq;->g(Laawz;)Lwin;

    .line 487
    .line 488
    .line 489
    move-result-object v2

    .line 490
    invoke-virtual {v2}, Lwin;->g()V

    .line 491
    .line 492
    .line 493
    sget-object v3, Lxqo;->b:Lxqo;

    .line 494
    .line 495
    invoke-virtual {v2, v3}, Lwin;->e(Lxqo;)V

    .line 496
    .line 497
    .line 498
    sget-object v3, Lxqm;->C:Lxqm;

    .line 499
    .line 500
    invoke-virtual {v2, v3}, Lwin;->d(Lxqm;)V

    .line 501
    .line 502
    .line 503
    invoke-virtual {v2}, Lwin;->c()Lxqp;

    .line 504
    .line 505
    .line 506
    move-result-object v2

    .line 507
    new-array v3, v12, [Ljava/lang/Object;

    .line 508
    .line 509
    aput-object v2, v3, v11

    .line 510
    .line 511
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    return-void

    .line 515
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 516
    .line 517
    invoke-direct {v0, v7}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    throw v0

    .line 521
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 522
    .line 523
    invoke-direct {v0, v7}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    throw v0

    .line 527
    :pswitch_e
    new-instance v1, Lqey;

    .line 528
    .line 529
    const/16 v2, -0x27a0

    .line 530
    .line 531
    sget-object v3, Lqge;->b:Lqge;

    .line 532
    .line 533
    invoke-direct {v1, v2, v10, v3, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 534
    .line 535
    .line 536
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    invoke-static {v1}, Lojj;->c(Lojj;)Lojj;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 545
    .line 546
    check-cast v0, Ljcw;

    .line 547
    .line 548
    iget-object v0, v0, Ljcw;->b:Lpnq;

    .line 549
    .line 550
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 551
    .line 552
    .line 553
    return-void

    .line 554
    :pswitch_f
    const-string v1, "p0"

    .line 555
    .line 556
    move-object/from16 v2, p1

    .line 557
    .line 558
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 559
    .line 560
    .line 561
    sget-object v1, Ljcu;->a:Lxhg;

    .line 562
    .line 563
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    const/16 v2, 0xa3

    .line 568
    .line 569
    const-string v3, "CustomStickerTabBodyController.kt"

    .line 570
    .line 571
    const-string v4, "com/google/android/apps/inputmethod/libs/search/customsticker/ui/CustomStickerTabBodyController"

    .line 572
    .line 573
    const-string v5, "clickOpenGeminiButton"

    .line 574
    .line 575
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object v1

    .line 579
    check-cast v1, Lxhd;

    .line 580
    .line 581
    const-string v2, "click open Gemini"

    .line 582
    .line 583
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 584
    .line 585
    .line 586
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 587
    .line 588
    check-cast v0, Ljcu;

    .line 589
    .line 590
    iget-object v1, v0, Ljcu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 591
    .line 592
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 593
    .line 594
    .line 595
    move-result-object v1

    .line 596
    const-string v2, "getContext(...)"

    .line 597
    .line 598
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    const-string v2, "<this>"

    .line 602
    .line 603
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 604
    .line 605
    .line 606
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 607
    .line 608
    .line 609
    move-result-object v3

    .line 610
    const-string v4, "com.google.android.apps.bard"

    .line 611
    .line 612
    invoke-virtual {v3, v4}, Landroid/content/pm/PackageManager;->getLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 613
    .line 614
    .line 615
    move-result-object v3

    .line 616
    if-nez v3, :cond_b

    .line 617
    .line 618
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 619
    .line 620
    .line 621
    new-instance v2, Landroid/content/Intent;

    .line 622
    .line 623
    invoke-direct {v2}, Landroid/content/Intent;-><init>()V

    .line 624
    .line 625
    .line 626
    const-string v3, "android.intent.action.VIEW"

    .line 627
    .line 628
    invoke-virtual {v2, v3}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 629
    .line 630
    .line 631
    const-string v3, "com.android.vending"

    .line 632
    .line 633
    invoke-virtual {v2, v3}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 634
    .line 635
    .line 636
    sget-object v3, Ljbr;->a:Ljbr;

    .line 637
    .line 638
    sget-object v3, Ljbr;->e:Landroid/net/Uri;

    .line 639
    .line 640
    invoke-virtual {v2, v3}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 641
    .line 642
    .line 643
    invoke-static {v1, v2, v10}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 644
    .line 645
    .line 646
    move-result v1

    .line 647
    goto :goto_1

    .line 648
    :cond_b
    invoke-static {v1, v3, v10}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    .line 649
    .line 650
    .line 651
    move-result v1

    .line 652
    :goto_1
    if-nez v1, :cond_12

    .line 653
    .line 654
    invoke-virtual {v0}, Ljcu;->a()Landroid/content/Context;

    .line 655
    .line 656
    .line 657
    move-result-object v1

    .line 658
    iget-object v0, v0, Ljcu;->k:Lcom/google/android/material/button/MaterialButton;

    .line 659
    .line 660
    const v2, 0x7f140507

    .line 661
    .line 662
    .line 663
    const/16 v3, 0x1c

    .line 664
    .line 665
    invoke-static {v1, v0, v2, v10, v3}, Lkvl;->aw(Landroid/content/Context;Landroid/view/View;ILacxs;I)V

    .line 666
    .line 667
    .line 668
    return-void

    .line 669
    :pswitch_10
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 670
    .line 671
    move-object v1, v0

    .line 672
    check-cast v1, Liyx;

    .line 673
    .line 674
    iget-object v1, v1, Liyx;->d:Lacxs;

    .line 675
    .line 676
    invoke-interface {v1, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 677
    .line 678
    .line 679
    return-void

    .line 680
    :pswitch_11
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;

    .line 683
    .line 684
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;->callOnClick()Z

    .line 685
    .line 686
    .line 687
    return-void

    .line 688
    :pswitch_12
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 689
    .line 690
    check-cast v0, Lium;

    .line 691
    .line 692
    iget-object v1, v0, Lium;->q:Lqzm;

    .line 693
    .line 694
    invoke-virtual {v1, v6, v11}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 695
    .line 696
    .line 697
    sget-object v1, Lnqi;->b:Lnqi;

    .line 698
    .line 699
    iget-object v2, v0, Lium;->m:Lphe;

    .line 700
    .line 701
    invoke-virtual {v2, v1}, Lphe;->f(Ljava/util/concurrent/Executor;)V

    .line 702
    .line 703
    .line 704
    sget-object v1, Liun;->a:Liun;

    .line 705
    .line 706
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 707
    .line 708
    .line 709
    move-result-object v2

    .line 710
    new-array v3, v12, [Ljava/lang/Object;

    .line 711
    .line 712
    aput-object v2, v3, v11

    .line 713
    .line 714
    iget-object v2, v0, Lium;->n:Lqhw;

    .line 715
    .line 716
    invoke-interface {v2, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 717
    .line 718
    .line 719
    iget-object v1, v0, Lium;->e:Ljava/util/List;

    .line 720
    .line 721
    invoke-interface {v1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 722
    .line 723
    .line 724
    move-result-object v1

    .line 725
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;

    .line 726
    .line 727
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;->c:Ljava/lang/String;

    .line 728
    .line 729
    invoke-virtual {v0, v1}, Lium;->d(Ljava/lang/String;)V

    .line 730
    .line 731
    .line 732
    return-void

    .line 733
    :pswitch_13
    iget-object v0, v0, Liuj;->a:Ljava/lang/Object;

    .line 734
    .line 735
    check-cast v0, Lium;

    .line 736
    .line 737
    iget-object v1, v0, Lium;->e:Ljava/util/List;

    .line 738
    .line 739
    invoke-interface {v1, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    move-result-object v2

    .line 743
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;

    .line 744
    .line 745
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/onboardingflow/KeyboardPreviewItemView;->c:Ljava/lang/String;

    .line 746
    .line 747
    invoke-virtual {v0, v2}, Lium;->d(Ljava/lang/String;)V

    .line 748
    .line 749
    .line 750
    iget-object v2, v0, Lium;->q:Lqzm;

    .line 751
    .line 752
    invoke-virtual {v2, v6, v11}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 753
    .line 754
    .line 755
    sget-object v3, Liun;->a:Liun;

    .line 756
    .line 757
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 758
    .line 759
    .line 760
    move-result-object v4

    .line 761
    new-array v5, v12, [Ljava/lang/Object;

    .line 762
    .line 763
    aput-object v4, v5, v11

    .line 764
    .line 765
    iget-object v4, v0, Lium;->n:Lqhw;

    .line 766
    .line 767
    invoke-interface {v4, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 768
    .line 769
    .line 770
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 771
    .line 772
    .line 773
    move-result v5

    .line 774
    if-le v5, v12, :cond_e

    .line 775
    .line 776
    invoke-interface {v1, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 777
    .line 778
    .line 779
    move-result-object v5

    .line 780
    if-eqz v5, :cond_e

    .line 781
    .line 782
    iget-object v5, v0, Lium;->d:Ljava/util/List;

    .line 783
    .line 784
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 785
    .line 786
    .line 787
    move-result-object v5

    .line 788
    check-cast v5, Ljava/util/List;

    .line 789
    .line 790
    invoke-interface {v1, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 791
    .line 792
    .line 793
    move-result-object v1

    .line 794
    invoke-interface {v5, v1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 795
    .line 796
    .line 797
    move-result v1

    .line 798
    if-ne v1, v12, :cond_c

    .line 799
    .line 800
    move v5, v12

    .line 801
    goto :goto_2

    .line 802
    :cond_c
    move v5, v11

    .line 803
    :goto_2
    const v6, 0x7f1409a7

    .line 804
    .line 805
    .line 806
    invoke-virtual {v2, v6, v5}, Lcgm;->q(IZ)V

    .line 807
    .line 808
    .line 809
    if-ne v1, v12, :cond_d

    .line 810
    .line 811
    const/4 v1, 0x6

    .line 812
    goto :goto_3

    .line 813
    :cond_d
    const/4 v1, 0x5

    .line 814
    :goto_3
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 815
    .line 816
    .line 817
    move-result-object v1

    .line 818
    new-array v2, v12, [Ljava/lang/Object;

    .line 819
    .line 820
    aput-object v1, v2, v11

    .line 821
    .line 822
    invoke-interface {v4, v3, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 823
    .line 824
    .line 825
    if-eqz v5, :cond_e

    .line 826
    .line 827
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 828
    .line 829
    .line 830
    move-result-object v1

    .line 831
    invoke-static {v1}, Lodi;->E(Landroid/view/inputmethod/EditorInfo;)Z

    .line 832
    .line 833
    .line 834
    move-result v1

    .line 835
    if-eqz v1, :cond_e

    .line 836
    .line 837
    iget-object v1, v0, Lium;->o:Loki;

    .line 838
    .line 839
    new-instance v2, Lqey;

    .line 840
    .line 841
    const/16 v5, -0x2714

    .line 842
    .line 843
    sget-object v6, Lhof;->a:Lqge;

    .line 844
    .line 845
    invoke-direct {v2, v5, v10, v6, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 846
    .line 847
    .line 848
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 849
    .line 850
    .line 851
    move-result-object v2

    .line 852
    invoke-virtual {v1, v2}, Loki;->O(Lojj;)V

    .line 853
    .line 854
    .line 855
    move v1, v12

    .line 856
    goto :goto_4

    .line 857
    :cond_e
    move v1, v11

    .line 858
    :goto_4
    if-eq v12, v1, :cond_f

    .line 859
    .line 860
    move v2, v11

    .line 861
    goto :goto_5

    .line 862
    :cond_f
    const/16 v2, 0x12c

    .line 863
    .line 864
    :goto_5
    invoke-virtual {v0, v2}, Lium;->c(I)V

    .line 865
    .line 866
    .line 867
    sget-boolean v2, Lmqs;->a:Z

    .line 868
    .line 869
    if-nez v2, :cond_11

    .line 870
    .line 871
    iget-object v0, v0, Lium;->k:Lmrd;

    .line 872
    .line 873
    const v2, 0x7f14052a

    .line 874
    .line 875
    .line 876
    new-array v5, v11, [Ljava/lang/Object;

    .line 877
    .line 878
    invoke-interface {v0, v2, v5}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 879
    .line 880
    .line 881
    if-eq v12, v1, :cond_10

    .line 882
    .line 883
    const v1, 0x7f14052d

    .line 884
    .line 885
    .line 886
    goto :goto_6

    .line 887
    :cond_10
    const v1, 0x7f14052e

    .line 888
    .line 889
    .line 890
    :goto_6
    invoke-interface {v0, v1}, Lmrd;->a(I)Lycb;

    .line 891
    .line 892
    .line 893
    :cond_11
    const/4 v0, 0x2

    .line 894
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 895
    .line 896
    .line 897
    move-result-object v0

    .line 898
    new-array v1, v12, [Ljava/lang/Object;

    .line 899
    .line 900
    aput-object v0, v1, v11

    .line 901
    .line 902
    invoke-interface {v4, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 903
    .line 904
    .line 905
    :cond_12
    return-void

    .line 906
    nop

    .line 907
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
