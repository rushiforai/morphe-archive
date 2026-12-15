.class public final synthetic Liup;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liup;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liup;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Liup;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const-string v2, "onCreateInternal"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->H()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->c:Loge;

    .line 19
    .line 20
    if-eqz p0, :cond_6

    .line 21
    .line 22
    iget-object v0, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    move-object v5, v0

    .line 29
    check-cast v5, Loew;

    .line 30
    .line 31
    iget-object v4, p0, Loge;->m:Loem;

    .line 32
    .line 33
    iget-object v6, p0, Loge;->q:Lohs;

    .line 34
    .line 35
    iget v7, p0, Loge;->e:I

    .line 36
    .line 37
    iget-boolean v8, p0, Loge;->f:Z

    .line 38
    .line 39
    iget-object v9, p0, Loge;->o:Lj$/util/Optional;

    .line 40
    .line 41
    invoke-static/range {v4 .. v9}, Lnrp;->r(Loem;Loew;Lohs;IZLj$/util/Optional;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    new-instance v1, Loga;

    .line 50
    .line 51
    invoke-direct {v1, p0, v3}, Loga;-><init>(Loge;I)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Loge;->b:Landroid/content/Context;

    .line 55
    .line 56
    invoke-static {p0}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-virtual {p0}, Llut;->r()Lycf;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_0
    new-instance v0, Lqey;

    .line 69
    .line 70
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiSearchExtension;

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    const v2, 0x7fffffff

    .line 77
    .line 78
    .line 79
    const/16 v3, -0x2776

    .line 80
    .line 81
    invoke-direct {v0, v3, v4, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 91
    .line 92
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->z:Lpnq;

    .line 93
    .line 94
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_1
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 101
    .line 102
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->setImportantForAccessibility(I)V

    .line 103
    .line 104
    .line 105
    return-void

    .line 106
    :pswitch_2
    sget v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerKeyboard;->d:I

    .line 107
    .line 108
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 111
    .line 112
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->setImportantForAccessibility(I)V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_3
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {p0}, Ljgn;->c()V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_4
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 123
    .line 124
    move-object v0, p0

    .line 125
    check-cast v0, Ljgd;

    .line 126
    .line 127
    iget-object v1, v0, Ljgd;->c:Lj$/util/Optional;

    .line 128
    .line 129
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 130
    .line 131
    .line 132
    invoke-virtual {v1, v4}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    check-cast v1, Lyxa;

    .line 137
    .line 138
    const-string v3, "EmojiEmbeddingIndexModuleImpl"

    .line 139
    .line 140
    const-string v4, "com/google/android/apps/inputmethod/libs/search/emoji/search/embedding/impl/EmojiEmbeddingIndexModuleImpl"

    .line 141
    .line 142
    const-string v5, "EmojiEmbeddingIndexModuleImpl.java"

    .line 143
    .line 144
    if-eqz v1, :cond_0

    .line 145
    .line 146
    sget-object p0, Ljgd;->a:Lxhg;

    .line 147
    .line 148
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Lxhd;

    .line 153
    .line 154
    const/16 v6, 0xd8

    .line 155
    .line 156
    invoke-interface {p0, v4, v2, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    check-cast p0, Lxhd;

    .line 161
    .line 162
    const-string v2, "%s: Sideloaded data found, initializing."

    .line 163
    .line 164
    invoke-interface {p0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v0, v1}, Ljgd;->c(Lyxa;)V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :cond_0
    sget-object v1, Ljgd;->a:Lxhg;

    .line 172
    .line 173
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    check-cast v1, Lxhd;

    .line 178
    .line 179
    const/16 v6, 0xdb

    .line 180
    .line 181
    invoke-interface {v1, v4, v2, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    check-cast v1, Lxhd;

    .line 186
    .line 187
    const-string v2, "%s: Sideloaded data not found, triggering download."

    .line 188
    .line 189
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    iget-object v0, v0, Ljgd;->g:Ljfy;

    .line 193
    .line 194
    iget-object v0, v0, Ljfy;->b:Ljws;

    .line 195
    .line 196
    invoke-virtual {v0, p0}, Ljws;->b(Ljwt;)V

    .line 197
    .line 198
    .line 199
    return-void

    .line 200
    :pswitch_5
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 201
    .line 202
    move-object v0, p0

    .line 203
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 204
    .line 205
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 206
    .line 207
    if-eqz v0, :cond_6

    .line 208
    .line 209
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 210
    .line 211
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->j:Lpqu;

    .line 212
    .line 213
    if-eqz v0, :cond_6

    .line 214
    .line 215
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->z:Lpnq;

    .line 216
    .line 217
    invoke-interface {p0}, Lpnq;->f()I

    .line 218
    .line 219
    .line 220
    move-result p0

    .line 221
    invoke-virtual {v0, p0}, Lpqu;->s(I)V

    .line 222
    .line 223
    .line 224
    return-void

    .line 225
    :pswitch_6
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;

    .line 228
    .line 229
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->c:I

    .line 230
    .line 231
    const/4 v1, 0x3

    .line 232
    if-ne v0, v1, :cond_6

    .line 233
    .line 234
    const-string v0, ""

    .line 235
    .line 236
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/SearchKeyboardEmojiSpecializerM2;->S(ILjava/lang/String;)V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_7
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 243
    .line 244
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->E()V

    .line 245
    .line 246
    .line 247
    return-void

    .line 248
    :pswitch_8
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;

    .line 251
    .line 252
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultKeyboard;->E()V

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :pswitch_9
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 257
    .line 258
    move-object v0, p0

    .line 259
    check-cast v0, Ljbf;

    .line 260
    .line 261
    iget-object v1, v0, Ljbf;->c:Lj$/util/Optional;

    .line 262
    .line 263
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 264
    .line 265
    .line 266
    invoke-virtual {v1, v4}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    check-cast v1, Lqry;

    .line 271
    .line 272
    if-eqz v1, :cond_1

    .line 273
    .line 274
    sget-object p0, Ljbf;->a:Lxhg;

    .line 275
    .line 276
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    check-cast p0, Lxhd;

    .line 281
    .line 282
    const/16 v3, 0x11d

    .line 283
    .line 284
    const-string v4, "EmojiKitchenOnDeviceScamEngineImpl.java"

    .line 285
    .line 286
    const-string v5, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 287
    .line 288
    invoke-interface {p0, v5, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lxhd;

    .line 293
    .line 294
    const-string v2, "Sideloaded data is not null, start initializing"

    .line 295
    .line 296
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v0, v1}, Ljbf;->c(Lqry;)V

    .line 300
    .line 301
    .line 302
    return-void

    .line 303
    :cond_1
    iget-object v0, v0, Ljbf;->e:Ljbi;

    .line 304
    .line 305
    iget-object v0, v0, Ljbi;->b:Ljws;

    .line 306
    .line 307
    invoke-virtual {v0, p0}, Ljws;->b(Ljwt;)V

    .line 308
    .line 309
    .line 310
    return-void

    .line 311
    :pswitch_a
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 312
    .line 313
    invoke-interface {p0}, Lqib;->b()V

    .line 314
    .line 315
    .line 316
    return-void

    .line 317
    :pswitch_b
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 318
    .line 319
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    if-eqz v0, :cond_2

    .line 324
    .line 325
    invoke-virtual {v0}, Lpfx;->p()Z

    .line 326
    .line 327
    .line 328
    move-result v1

    .line 329
    if-eqz v1, :cond_2

    .line 330
    .line 331
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v1

    .line 339
    invoke-virtual {v0}, Lpfx;->m()Z

    .line 340
    .line 341
    .line 342
    move-result v0

    .line 343
    check-cast p0, Lnvl;

    .line 344
    .line 345
    invoke-virtual {p0, v1, v0}, Lnvl;->a(Ljava/lang/String;Z)V

    .line 346
    .line 347
    .line 348
    return-void

    .line 349
    :cond_2
    check-cast p0, Lnvl;

    .line 350
    .line 351
    invoke-virtual {p0, v4, v3}, Lnvl;->a(Ljava/lang/String;Z)V

    .line 352
    .line 353
    .line 354
    return-void

    .line 355
    :pswitch_c
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 358
    .line 359
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->q:Z

    .line 360
    .line 361
    if-eqz v0, :cond_6

    .line 362
    .line 363
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->d:Landroid/view/SurfaceView;

    .line 364
    .line 365
    if-eqz v0, :cond_6

    .line 366
    .line 367
    const/16 v1, 0x8

    .line 368
    .line 369
    invoke-virtual {v0, v1}, Landroid/view/SurfaceView;->setVisibility(I)V

    .line 370
    .line 371
    .line 372
    iput-boolean v3, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->q:Z

    .line 373
    .line 374
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->d:Landroid/view/SurfaceView;

    .line 375
    .line 376
    if-eqz v0, :cond_3

    .line 377
    .line 378
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->s:Landroid/view/View$OnLayoutChangeListener;

    .line 379
    .line 380
    invoke-virtual {v0, v1}, Landroid/view/SurfaceView;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 381
    .line 382
    .line 383
    :cond_3
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->g:Landroid/widget/HorizontalScrollView;

    .line 384
    .line 385
    if-eqz v0, :cond_6

    .line 386
    .line 387
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->t:Landroid/view/View$OnLayoutChangeListener;

    .line 388
    .line 389
    invoke-virtual {v0, p0}, Landroid/widget/HorizontalScrollView;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 390
    .line 391
    .line 392
    goto :goto_1

    .line 393
    :pswitch_d
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 394
    .line 395
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 396
    .line 397
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j:Z

    .line 398
    .line 399
    if-eqz v0, :cond_6

    .line 400
    .line 401
    iput-boolean v3, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j:Z

    .line 402
    .line 403
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->o()V

    .line 404
    .line 405
    .line 406
    goto :goto_1

    .line 407
    :pswitch_e
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 410
    .line 411
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->g:Landroid/widget/HorizontalScrollView;

    .line 412
    .line 413
    if-eqz p0, :cond_6

    .line 414
    .line 415
    const/16 v0, 0x42

    .line 416
    .line 417
    invoke-virtual {p0, v0}, Landroid/widget/HorizontalScrollView;->fullScroll(I)Z

    .line 418
    .line 419
    .line 420
    goto :goto_1

    .line 421
    :pswitch_f
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 422
    .line 423
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 424
    .line 425
    .line 426
    goto :goto_1

    .line 427
    :pswitch_10
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 428
    .line 429
    check-cast p0, Landroid/view/View;

    .line 430
    .line 431
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    :goto_0
    if-eqz p0, :cond_6

    .line 436
    .line 437
    instance-of v0, p0, Landroid/view/View;

    .line 438
    .line 439
    if-eqz v0, :cond_4

    .line 440
    .line 441
    move-object v0, p0

    .line 442
    check-cast v0, Landroid/view/View;

    .line 443
    .line 444
    invoke-virtual {v0}, Landroid/view/View;->hasOnClickListeners()Z

    .line 445
    .line 446
    .line 447
    move-result v1

    .line 448
    if-eqz v1, :cond_4

    .line 449
    .line 450
    invoke-virtual {v0}, Landroid/view/View;->callOnClick()Z

    .line 451
    .line 452
    .line 453
    goto :goto_1

    .line 454
    :cond_4
    invoke-interface {p0}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    goto :goto_0

    .line 459
    :pswitch_11
    sget-object v0, Liur;->a:Lxhg;

    .line 460
    .line 461
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 462
    .line 463
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 464
    .line 465
    .line 466
    goto :goto_1

    .line 467
    :pswitch_12
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p0, Liur;

    .line 470
    .line 471
    iget-object v0, p0, Liur;->e:Lycb;

    .line 472
    .line 473
    if-eqz v0, :cond_5

    .line 474
    .line 475
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    if-eqz v0, :cond_6

    .line 480
    .line 481
    :cond_5
    invoke-virtual {p0}, Liur;->p()V

    .line 482
    .line 483
    .line 484
    goto :goto_1

    .line 485
    :pswitch_13
    iget-object p0, p0, Liup;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast p0, Liur;

    .line 488
    .line 489
    invoke-virtual {p0}, Liur;->p()V

    .line 490
    .line 491
    .line 492
    :cond_6
    :goto_1
    return-void

    .line 493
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
