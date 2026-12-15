.class public final synthetic Liwx;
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
    iput p3, p0, Liwx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liwx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Liwx;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Liwx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liwx;->b:Ljava/lang/Object;

    iput-object p2, p0, Liwx;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    .line 1
    iget v0, p0, Liwx;->$cid:I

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
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-static {p0, v0}, Ljxi;->e(Lycb;Lybn;)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :pswitch_0
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v0, Ljuf;

    .line 19
    .line 20
    iget-object v0, v0, Ljuf;->i:Lgzy;

    .line 21
    .line 22
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_1
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Ljuf;

    .line 33
    .line 34
    iput-boolean v1, v0, Ljuf;->D:Z

    .line 35
    .line 36
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 39
    .line 40
    .line 41
    sget-object p0, Lnev;->a:Lnev;

    .line 42
    .line 43
    invoke-virtual {v0, p0}, Ljuf;->o(Lnev;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_2
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 48
    .line 49
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Ljty;

    .line 52
    .line 53
    check-cast v0, Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Ljty;->c(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :pswitch_3
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 60
    .line 61
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p0, Ljty;

    .line 64
    .line 65
    check-cast v0, Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Ljty;->d(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_4
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p0, Ljtx;

    .line 76
    .line 77
    check-cast v0, Ljava/lang/String;

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Ljtx;->d(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :pswitch_5
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Ljte;

    .line 88
    .line 89
    check-cast v0, Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {p0, v0}, Ljte;->e(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :pswitch_6
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast v0, Ljso;

    .line 98
    .line 99
    iget-object v0, v0, Ljso;->j:Lgzy;

    .line 100
    .line 101
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 104
    .line 105
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_7
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v0, Ljnn;

    .line 112
    .line 113
    iget-object v1, v0, Ljnn;->f:Lndy;

    .line 114
    .line 115
    if-nez v1, :cond_3

    .line 116
    .line 117
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 118
    .line 119
    new-instance v1, Ljnm;

    .line 120
    .line 121
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 122
    .line 123
    invoke-direct {v1, v0, p0}, Ljnm;-><init>(Ljnn;Landroid/view/inputmethod/EditorInfo;)V

    .line 124
    .line 125
    .line 126
    iput-object v1, v0, Ljnn;->f:Lndy;

    .line 127
    .line 128
    iget-object p0, v0, Ljnn;->f:Lndy;

    .line 129
    .line 130
    invoke-virtual {p0}, Lndy;->g()V

    .line 131
    .line 132
    .line 133
    iget-object p0, v0, Ljnn;->d:Lndt;

    .line 134
    .line 135
    iget-object v0, v0, Ljnn;->b:Landroid/content/Context;

    .line 136
    .line 137
    const-string v1, "CameraPermissionRationale"

    .line 138
    .line 139
    invoke-interface {p0, v0, v1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    return-void

    .line 143
    :pswitch_8
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v0, Ljjv;

    .line 146
    .line 147
    iget-object v0, v0, Ljjv;->h:Ljava/util/Set;

    .line 148
    .line 149
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 150
    .line 151
    invoke-interface {v0, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :pswitch_9
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 156
    .line 157
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 160
    .line 161
    check-cast v0, Ljava/lang/String;

    .line 162
    .line 163
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->O(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    return-void

    .line 167
    :pswitch_a
    const-string v0, "EmojiExtensionHelper$1.prepareBodyView"

    .line 168
    .line 169
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 173
    .line 174
    :try_start_0
    sget v0, Ljgk;->i:I

    .line 175
    .line 176
    sget-object v0, Lqgi;->b:Lqgi;

    .line 177
    .line 178
    invoke-interface {p0, v0}, Lpnp;->eW(Lqgi;)Landroid/view/View;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 179
    .line 180
    .line 181
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :catchall_0
    move-exception p0

    .line 186
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 187
    .line 188
    .line 189
    throw p0

    .line 190
    :pswitch_b
    const-string v0, "EmojiExtensionHelper$1.prepareHeaderView"

    .line 191
    .line 192
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 196
    .line 197
    :try_start_1
    sget v0, Ljgk;->i:I

    .line 198
    .line 199
    sget-object v0, Lqgi;->a:Lqgi;

    .line 200
    .line 201
    invoke-interface {p0, v0}, Lpnp;->eW(Lqgi;)Landroid/view/View;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 202
    .line 203
    .line 204
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 205
    .line 206
    .line 207
    return-void

    .line 208
    :catchall_1
    move-exception p0

    .line 209
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 210
    .line 211
    .line 212
    throw p0

    .line 213
    :pswitch_c
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast v0, Ljgk;

    .line 216
    .line 217
    iget-object v0, v0, Ljgk;->h:Loki;

    .line 218
    .line 219
    if-eqz v0, :cond_3

    .line 220
    .line 221
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 222
    .line 223
    sget-object v1, Lqge;->e:Lqge;

    .line 224
    .line 225
    invoke-virtual {v0, v1, p0}, Loki;->ac(Lqge;Lpdx;)V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_d
    iget-object v0, p0, Liwx;->b:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast v0, Ljava/lang/String;

    .line 232
    .line 233
    filled-new-array {v0}, [Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    iget-object p0, p0, Liwx;->a:Ljava/lang/Object;

    .line 238
    .line 239
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 240
    .line 241
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->O([Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :pswitch_e
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 246
    .line 247
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 248
    .line 249
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 250
    .line 251
    .line 252
    move-result v1

    .line 253
    if-eqz v1, :cond_0

    .line 254
    .line 255
    move-object v0, p0

    .line 256
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 257
    .line 258
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->P()V

    .line 259
    .line 260
    .line 261
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->d:Lacjv;

    .line 262
    .line 263
    if-eqz v0, :cond_1

    .line 264
    .line 265
    invoke-virtual {v0}, Lacjv;->aa()V

    .line 266
    .line 267
    .line 268
    goto :goto_0

    .line 269
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    filled-new-array {v0}, [Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    move-object v1, p0

    .line 278
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 279
    .line 280
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->O([Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    :cond_1
    :goto_0
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 284
    .line 285
    const/4 v0, 0x0

    .line 286
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->b:Lycb;

    .line 287
    .line 288
    return-void

    .line 289
    :pswitch_f
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast v0, Landroid/view/ViewGroup;

    .line 292
    .line 293
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 294
    .line 295
    .line 296
    move-result v0

    .line 297
    if-eqz v0, :cond_3

    .line 298
    .line 299
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 302
    .line 303
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->g:Landroid/widget/HorizontalScrollView;

    .line 304
    .line 305
    if-eqz v0, :cond_3

    .line 306
    .line 307
    invoke-virtual {v0}, Landroid/widget/HorizontalScrollView;->getWidth()I

    .line 308
    .line 309
    .line 310
    move-result v0

    .line 311
    if-nez v0, :cond_3

    .line 312
    .line 313
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->g:Landroid/widget/HorizontalScrollView;

    .line 314
    .line 315
    if-eqz p0, :cond_3

    .line 316
    .line 317
    invoke-virtual {p0}, Landroid/widget/HorizontalScrollView;->requestLayout()V

    .line 318
    .line 319
    .line 320
    goto :goto_2

    .line 321
    :pswitch_10
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 324
    .line 325
    iput v2, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->r:I

    .line 326
    .line 327
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 328
    .line 329
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 334
    .line 335
    .line 336
    move-result v1

    .line 337
    if-eqz v1, :cond_2

    .line 338
    .line 339
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v1

    .line 343
    check-cast v1, Landroid/view/View;

    .line 344
    .line 345
    iget v2, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->r:I

    .line 346
    .line 347
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 348
    .line 349
    .line 350
    move-result v1

    .line 351
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 352
    .line 353
    .line 354
    move-result v1

    .line 355
    iput v1, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->r:I

    .line 356
    .line 357
    goto :goto_1

    .line 358
    :cond_2
    iget p0, v0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->r:I

    .line 359
    .line 360
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j(I)V

    .line 361
    .line 362
    .line 363
    goto :goto_2

    .line 364
    :pswitch_11
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 365
    .line 366
    check-cast v0, Lixd;

    .line 367
    .line 368
    iget-object v0, v0, Lixd;->a:Lkbf;

    .line 369
    .line 370
    invoke-interface {v0}, Lkbf;->d()Lpfg;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-interface {v1, p0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 377
    .line 378
    .line 379
    invoke-interface {v0, v2}, Lkbf;->g(Z)V

    .line 380
    .line 381
    .line 382
    goto :goto_2

    .line 383
    :pswitch_12
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 384
    .line 385
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 386
    .line 387
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 388
    .line 389
    .line 390
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 393
    .line 394
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    check-cast p0, Lybv;

    .line 399
    .line 400
    if-eqz p0, :cond_3

    .line 401
    .line 402
    invoke-virtual {p0, v2}, Lxzq;->cancel(Z)Z

    .line 403
    .line 404
    .line 405
    goto :goto_2

    .line 406
    :pswitch_13
    iget-object v0, p0, Liwx;->a:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast v0, Liwy;

    .line 409
    .line 410
    iget-object v0, v0, Liwy;->b:Liwz;

    .line 411
    .line 412
    iget-object v0, v0, Liwz;->a:Lkbf;

    .line 413
    .line 414
    invoke-interface {v0}, Lkbf;->d()Lpfg;

    .line 415
    .line 416
    .line 417
    move-result-object v1

    .line 418
    iget-object p0, p0, Liwx;->b:Ljava/lang/Object;

    .line 419
    .line 420
    invoke-interface {v1, p0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 421
    .line 422
    .line 423
    invoke-interface {v0, v2}, Lkbf;->g(Z)V

    .line 424
    .line 425
    .line 426
    :cond_3
    :goto_2
    return-void

    .line 427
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
