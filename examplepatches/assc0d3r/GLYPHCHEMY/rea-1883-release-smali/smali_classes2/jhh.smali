.class public final synthetic Ljhh;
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
    iput p2, p0, Ljhh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljhh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget v0, p0, Ljhh;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f0b07aa

    .line 4
    .line 5
    .line 6
    const v2, 0x7fffffff

    .line 7
    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x0

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    new-instance v0, Lqey;

    .line 16
    .line 17
    const/16 v1, -0x7538

    .line 18
    .line 19
    invoke-direct {v0, v1, v5, v5, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 27
    .line 28
    .line 29
    move-result-wide v1

    .line 30
    iput-wide v1, v0, Lojj;->j:J

    .line 31
    .line 32
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->z:Lpnq;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_0
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Ljnd;

    .line 45
    .line 46
    iget-object p0, p0, Ljnd;->s:Landroid/view/View;

    .line 47
    .line 48
    const/16 v0, 0x8

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_1
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Ljmo;

    .line 57
    .line 58
    invoke-virtual {p0}, Ljmo;->i()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_2
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 63
    .line 64
    sget-object v0, Lnev;->a:Lnev;

    .line 65
    .line 66
    check-cast p0, Ljmo;

    .line 67
    .line 68
    invoke-virtual {p0, v0}, Ljmo;->u(Lnev;)V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lxqm;->M:Lxqm;

    .line 72
    .line 73
    invoke-virtual {p0, v0}, Ljmo;->l(Lxqm;)V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :pswitch_3
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast p0, Ljmo;

    .line 80
    .line 81
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_0

    .line 86
    .line 87
    iget-object v0, p0, Ljmo;->u:Ljava/lang/String;

    .line 88
    .line 89
    iget-object v1, p0, Ljmo;->t:Lgqs;

    .line 90
    .line 91
    invoke-virtual {p0, v0, v1, v4}, Ljmo;->y(Ljava/lang/String;Lgqs;Z)V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :cond_0
    iget-object v0, p0, Ljmo;->o:Lwyx;

    .line 96
    .line 97
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    if-eqz v0, :cond_1

    .line 102
    .line 103
    invoke-virtual {p0}, Ljmo;->k()V

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :cond_1
    invoke-virtual {p0}, Ljmo;->x()V

    .line 108
    .line 109
    .line 110
    return-void

    .line 111
    :pswitch_4
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Ljmo;

    .line 114
    .line 115
    invoke-virtual {p0, v4}, Ljmo;->z(Z)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0}, Ljmo;->i()V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_5
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 123
    .line 124
    move-object v0, p0

    .line 125
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 126
    .line 127
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->l()Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 132
    .line 133
    if-eqz v3, :cond_3

    .line 134
    .line 135
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 136
    .line 137
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-eqz p0, :cond_2

    .line 146
    .line 147
    iget v4, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->m:I

    .line 148
    .line 149
    :cond_2
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    invoke-virtual {v3, p0}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Landroid/view/ViewGroup;

    .line 158
    .line 159
    if-eqz p0, :cond_3

    .line 160
    .line 161
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    move-object v5, p0

    .line 166
    check-cast v5, Landroid/view/ViewGroup;

    .line 167
    .line 168
    :cond_3
    if-eqz v2, :cond_6

    .line 169
    .line 170
    if-eqz v5, :cond_6

    .line 171
    .line 172
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 173
    .line 174
    if-eqz p0, :cond_6

    .line 175
    .line 176
    invoke-virtual {p0}, Lcql;->a()I

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    invoke-virtual {v0, v2, v5, p0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->G(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;I)V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :pswitch_6
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 185
    .line 186
    move-object v0, p0

    .line 187
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 188
    .line 189
    iput-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->o:Z

    .line 190
    .line 191
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 192
    .line 193
    invoke-virtual {p0, v5}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->D(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->K()V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->k()I

    .line 200
    .line 201
    .line 202
    move-result p0

    .line 203
    const/4 v1, 0x2

    .line 204
    invoke-virtual {v0, p0, v1}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->O(II)V

    .line 205
    .line 206
    .line 207
    return-void

    .line 208
    :pswitch_7
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 211
    .line 212
    iput-boolean v3, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->o:Z

    .line 213
    .line 214
    const-class v0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;

    .line 215
    .line 216
    new-instance v1, Lqey;

    .line 217
    .line 218
    const/16 v3, -0x2776

    .line 219
    .line 220
    invoke-direct {v1, v3, v5, v0, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 221
    .line 222
    .line 223
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->z:Lpnq;

    .line 228
    .line 229
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :pswitch_8
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 236
    .line 237
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 238
    .line 239
    if-eqz p0, :cond_6

    .line 240
    .line 241
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->setEnabled(Z)V

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :pswitch_9
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 248
    .line 249
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 250
    .line 251
    if-eqz p0, :cond_6

    .line 252
    .line 253
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->setEnabled(Z)V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_a
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 258
    .line 259
    move-object v0, p0

    .line 260
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 261
    .line 262
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->o()Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 267
    .line 268
    if-eqz v3, :cond_5

    .line 269
    .line 270
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 271
    .line 272
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 277
    .line 278
    .line 279
    move-result p0

    .line 280
    if-eqz p0, :cond_4

    .line 281
    .line 282
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->k()I

    .line 283
    .line 284
    .line 285
    move-result v4

    .line 286
    :cond_4
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    invoke-virtual {v3, p0}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    check-cast p0, Landroid/view/ViewGroup;

    .line 295
    .line 296
    if-eqz p0, :cond_5

    .line 297
    .line 298
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    move-object v5, p0

    .line 303
    check-cast v5, Landroid/view/ViewGroup;

    .line 304
    .line 305
    :cond_5
    if-eqz v2, :cond_6

    .line 306
    .line 307
    if-eqz v5, :cond_6

    .line 308
    .line 309
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->e:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 310
    .line 311
    if-eqz p0, :cond_6

    .line 312
    .line 313
    invoke-virtual {p0}, Lcql;->a()I

    .line 314
    .line 315
    .line 316
    move-result p0

    .line 317
    invoke-virtual {v0, v2, v5, p0}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->I(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;I)V

    .line 318
    .line 319
    .line 320
    goto :goto_0

    .line 321
    :pswitch_b
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 324
    .line 325
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->P()V

    .line 326
    .line 327
    .line 328
    goto :goto_0

    .line 329
    :pswitch_c
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 330
    .line 331
    check-cast p0, Ljlh;

    .line 332
    .line 333
    invoke-virtual {p0}, Ljlh;->i()V

    .line 334
    .line 335
    .line 336
    goto :goto_0

    .line 337
    :pswitch_d
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Landroid/view/View;

    .line 340
    .line 341
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 342
    .line 343
    .line 344
    goto :goto_0

    .line 345
    :pswitch_e
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 346
    .line 347
    check-cast p0, Ljjz;

    .line 348
    .line 349
    invoke-virtual {p0}, Ljjz;->close()V

    .line 350
    .line 351
    .line 352
    goto :goto_0

    .line 353
    :pswitch_f
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 354
    .line 355
    sget-object v0, Lnsl;->l:Lnsl;

    .line 356
    .line 357
    new-array v1, v4, [Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Ljhq;

    .line 360
    .line 361
    iget-object v2, p0, Ljhq;->c:Lqhw;

    .line 362
    .line 363
    invoke-interface {v2, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {p0}, Ljhq;->b()V

    .line 367
    .line 368
    .line 369
    goto :goto_0

    .line 370
    :pswitch_10
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast p0, Ljhq;

    .line 373
    .line 374
    invoke-virtual {p0}, Ljhq;->g()V

    .line 375
    .line 376
    .line 377
    goto :goto_0

    .line 378
    :pswitch_11
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 379
    .line 380
    move-object v0, p0

    .line 381
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 382
    .line 383
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 384
    .line 385
    if-eqz v0, :cond_6

    .line 386
    .line 387
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 388
    .line 389
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->j:Lpqu;

    .line 390
    .line 391
    if-eqz v0, :cond_6

    .line 392
    .line 393
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->z:Lpnq;

    .line 394
    .line 395
    invoke-interface {p0}, Lpnq;->f()I

    .line 396
    .line 397
    .line 398
    move-result p0

    .line 399
    invoke-virtual {v0, p0}, Lpqu;->s(I)V

    .line 400
    .line 401
    .line 402
    goto :goto_0

    .line 403
    :pswitch_12
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 406
    .line 407
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->F()V

    .line 408
    .line 409
    .line 410
    goto :goto_0

    .line 411
    :pswitch_13
    iget-object p0, p0, Ljhh;->a:Ljava/lang/Object;

    .line 412
    .line 413
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 414
    .line 415
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->d:I

    .line 416
    .line 417
    const/4 v1, 0x3

    .line 418
    if-ne v0, v1, :cond_6

    .line 419
    .line 420
    const-string v0, ""

    .line 421
    .line 422
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->R(ILjava/lang/String;)V

    .line 423
    .line 424
    .line 425
    :cond_6
    :goto_0
    return-void

    .line 426
    nop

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
