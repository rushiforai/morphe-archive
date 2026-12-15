.class public final synthetic Lnwq;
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
    iput p2, p0, Lnwq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwq;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Logv;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnwq;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnwq;->a:Ljava/lang/Object;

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
    .locals 10

    .line 1
    iget v0, p0, Lnwq;->$cid:I

    .line 2
    .line 3
    const-string v1, "<init>"

    .line 4
    .line 5
    const-string v2, "Clicked view is not CustomImageView: %s"

    .line 6
    .line 7
    const-string v3, "EmojiListController.java"

    .line 8
    .line 9
    const-string v4, "com/google/android/libraries/inputmethod/emoji/picker/EmojiListController"

    .line 10
    .line 11
    const/4 v5, 0x3

    .line 12
    const-string v6, "Clicked view is not EmojiView: %s"

    .line 13
    .line 14
    const/4 v7, 0x1

    .line 15
    const/4 v8, 0x0

    .line 16
    const/4 v9, 0x0

    .line 17
    packed-switch v0, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 23
    .line 24
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->f:Lpun;

    .line 25
    .line 26
    if-eqz p0, :cond_9

    .line 27
    .line 28
    invoke-virtual {p0}, Lpun;->G()V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :pswitch_0
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->f:Lpun;

    .line 37
    .line 38
    if-eqz p0, :cond_9

    .line 39
    .line 40
    sget-object p1, Lpvm;->a:Lpvm;

    .line 41
    .line 42
    iput-object p1, p0, Lpun;->o:Lpvm;

    .line 43
    .line 44
    iget-object p0, p0, Lpun;->l:Lptv;

    .line 45
    .line 46
    invoke-virtual {p0}, Lptv;->Q()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_1
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 51
    .line 52
    sget-object p1, Lpda;->a:Lpda;

    .line 53
    .line 54
    check-cast p0, Lpdb;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Lpdb;->n(Lpda;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_2
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 61
    .line 62
    sget p1, Lopl;->a:I

    .line 63
    .line 64
    new-instance p1, Lrfu;

    .line 65
    .line 66
    invoke-direct {p1, v5}, Lrfu;-><init>(I)V

    .line 67
    .line 68
    .line 69
    const v0, 0x7f140a71

    .line 70
    .line 71
    .line 72
    const v1, 0x7f140943

    .line 73
    .line 74
    .line 75
    filled-new-array {v0, v1}, [I

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast p0, Landroid/content/Context;

    .line 80
    .line 81
    invoke-virtual {p1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 82
    .line 83
    .line 84
    invoke-static {p0, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 85
    .line 86
    .line 87
    const-string p0, "free_cursor_longpress_migration_promotion_banner"

    .line 88
    .line 89
    invoke-static {p0, v7, v7}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_3
    sget-object p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->a:Lqge;

    .line 94
    .line 95
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 98
    .line 99
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->J()V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :pswitch_4
    sget-object p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->a:Lqge;

    .line 104
    .line 105
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 108
    .line 109
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->z:Lpnq;

    .line 110
    .line 111
    const/16 p1, -0x2714

    .line 112
    .line 113
    sget-object v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->a:Lqge;

    .line 114
    .line 115
    invoke-static {p1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :pswitch_5
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 126
    .line 127
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->l:Z

    .line 128
    .line 129
    if-eqz p1, :cond_0

    .line 130
    .line 131
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->P()V

    .line 132
    .line 133
    .line 134
    return-void

    .line 135
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->O()V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :pswitch_6
    sget-object p1, Lonp;->f:Lonp;

    .line 140
    .line 141
    invoke-static {p1, v9, v8}, Lomk;->q(Lonp;ZLjava/lang/String;)Lomi;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    invoke-virtual {p1}, Lomi;->a()V

    .line 146
    .line 147
    .line 148
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;

    .line 151
    .line 152
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/flag/preference/FlagEditorFragment;->m()V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_7
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 157
    .line 158
    move-object p1, p0

    .line 159
    check-cast p1, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;

    .line 160
    .line 161
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/featuresplit/debugactivity/FeatureSplitDebugActivity;->x()Lokz;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    if-eqz p1, :cond_9

    .line 166
    .line 167
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 172
    .line 173
    new-instance v1, Logt;

    .line 174
    .line 175
    invoke-direct {v1, p1, p0, v5, v8}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 176
    .line 177
    .line 178
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 179
    .line 180
    .line 181
    return-void

    .line 182
    :pswitch_8
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 183
    .line 184
    if-eqz v0, :cond_1

    .line 185
    .line 186
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 189
    .line 190
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 191
    .line 192
    invoke-interface {p0, p1}, Loiw;->w(Loip;)V

    .line 193
    .line 194
    .line 195
    return-void

    .line 196
    :cond_1
    sget-object p0, Loiv;->a:Lxhg;

    .line 197
    .line 198
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    check-cast p0, Lxhd;

    .line 203
    .line 204
    const/16 v0, 0x8e

    .line 205
    .line 206
    const-string v2, "EmojiListHolderController.java"

    .line 207
    .line 208
    const-string v3, "com/google/android/libraries/inputmethod/emoji/widget/EmojiListHolderController"

    .line 209
    .line 210
    invoke-interface {p0, v3, v1, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    check-cast p0, Lxhd;

    .line 215
    .line 216
    invoke-interface {p0, v6, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_9
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 221
    .line 222
    if-eqz v0, :cond_3

    .line 223
    .line 224
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    invoke-interface {v0, p1, v9}, Lpxm;->d(Landroid/view/View;I)V

    .line 229
    .line 230
    .line 231
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Logv;

    .line 234
    .line 235
    iget-object v0, p0, Logv;->c:Landroid/view/View$OnClickListener;

    .line 236
    .line 237
    if-eqz v0, :cond_2

    .line 238
    .line 239
    invoke-interface {v0, p1}, Landroid/view/View$OnClickListener;->onClick(Landroid/view/View;)V

    .line 240
    .line 241
    .line 242
    :cond_2
    invoke-virtual {p0}, Logv;->b()V

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :cond_3
    sget-object p0, Logv;->a:Lxhg;

    .line 247
    .line 248
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    check-cast p0, Lxhd;

    .line 253
    .line 254
    const/16 v0, 0x53

    .line 255
    .line 256
    const-string v1, "EmojiPickerPopupViewController.java"

    .line 257
    .line 258
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerPopupViewController$1"

    .line 259
    .line 260
    const-string v3, "onClick"

    .line 261
    .line 262
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    check-cast p0, Lxhd;

    .line 267
    .line 268
    invoke-interface {p0, v6, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    return-void

    .line 272
    :pswitch_a
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 273
    .line 274
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 275
    .line 276
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Loge;

    .line 279
    .line 280
    iget-object p0, p0, Loge;->y:Logd;

    .line 281
    .line 282
    invoke-interface {p0, p1}, Logd;->G(Loip;)V

    .line 283
    .line 284
    .line 285
    return-void

    .line 286
    :pswitch_b
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    invoke-interface {v0, p1, v9}, Lpxm;->d(Landroid/view/View;I)V

    .line 291
    .line 292
    .line 293
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;

    .line 294
    .line 295
    if-eqz v0, :cond_4

    .line 296
    .line 297
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 298
    .line 299
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;

    .line 300
    .line 301
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;->a:Lois;

    .line 302
    .line 303
    check-cast p0, Loge;

    .line 304
    .line 305
    iget-object p0, p0, Loge;->y:Logd;

    .line 306
    .line 307
    invoke-interface {p0}, Logd;->J()V

    .line 308
    .line 309
    .line 310
    return-void

    .line 311
    :cond_4
    sget-object p0, Loge;->a:Lxhg;

    .line 312
    .line 313
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    check-cast p0, Lxhd;

    .line 318
    .line 319
    const/16 v0, 0x120

    .line 320
    .line 321
    const-string v3, "EmojiPickerController.java"

    .line 322
    .line 323
    const-string v4, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 324
    .line 325
    invoke-interface {p0, v4, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    check-cast p0, Lxhd;

    .line 330
    .line 331
    invoke-interface {p0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 332
    .line 333
    .line 334
    return-void

    .line 335
    :pswitch_c
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 336
    .line 337
    check-cast p0, Lofw;

    .line 338
    .line 339
    iget-object p0, p0, Lofw;->d:Ljava/lang/Runnable;

    .line 340
    .line 341
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 342
    .line 343
    .line 344
    return-void

    .line 345
    :pswitch_d
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    invoke-interface {p0, p1, v9}, Lpxm;->d(Landroid/view/View;I)V

    .line 350
    .line 351
    .line 352
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;

    .line 353
    .line 354
    if-nez p0, :cond_5

    .line 355
    .line 356
    sget-object p0, Lofs;->a:Lxhg;

    .line 357
    .line 358
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    check-cast p0, Lxhd;

    .line 363
    .line 364
    const-string v0, "createImageClickListener"

    .line 365
    .line 366
    const/16 v1, 0x3b

    .line 367
    .line 368
    invoke-interface {p0, v4, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 369
    .line 370
    .line 371
    move-result-object p0

    .line 372
    check-cast p0, Lxhd;

    .line 373
    .line 374
    invoke-interface {p0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 375
    .line 376
    .line 377
    return-void

    .line 378
    :cond_5
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;

    .line 379
    .line 380
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;->a:Lois;

    .line 381
    .line 382
    throw v8

    .line 383
    :pswitch_e
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 384
    .line 385
    if-eqz v0, :cond_6

    .line 386
    .line 387
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 388
    .line 389
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 390
    .line 391
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 392
    .line 393
    iget-object v0, v0, Loip;->b:Ljava/lang/String;

    .line 394
    .line 395
    check-cast p0, Lofs;

    .line 396
    .line 397
    iget-object v1, p0, Lofs;->c:Loen;

    .line 398
    .line 399
    invoke-interface {v1, v0}, Loen;->i(Ljava/lang/String;)Z

    .line 400
    .line 401
    .line 402
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 403
    .line 404
    iget-object v0, v0, Loip;->b:Ljava/lang/String;

    .line 405
    .line 406
    invoke-static {v0}, Lnrp;->m(Ljava/lang/String;)Loit;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    iget-object v1, p0, Lofs;->h:Loew;

    .line 411
    .line 412
    invoke-static {v1, v0}, Lrfl;->w(Loev;Loit;)V

    .line 413
    .line 414
    .line 415
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 416
    .line 417
    iget-object v1, p0, Lofs;->e:Lofq;

    .line 418
    .line 419
    invoke-interface {v1, v0}, Lofq;->G(Loip;)V

    .line 420
    .line 421
    .line 422
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 423
    .line 424
    iget p1, p1, Loip;->c:I

    .line 425
    .line 426
    iget-object p0, p0, Lofs;->f:Loft;

    .line 427
    .line 428
    invoke-virtual {p0, p1}, Loft;->gP(I)V

    .line 429
    .line 430
    .line 431
    return-void

    .line 432
    :cond_6
    sget-object p0, Lofs;->a:Lxhg;

    .line 433
    .line 434
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    check-cast p0, Lxhd;

    .line 439
    .line 440
    const-string v0, "createEmojiVariantClickListener"

    .line 441
    .line 442
    const/16 v1, 0x79

    .line 443
    .line 444
    invoke-interface {p0, v4, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    check-cast p0, Lxhd;

    .line 449
    .line 450
    invoke-interface {p0, v6, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 451
    .line 452
    .line 453
    return-void

    .line 454
    :pswitch_f
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast p0, Lcom/google/android/libraries/inputmethod/embeddedphotopicker/EmbeddedPhotoPickerBottomSheetContainer;

    .line 457
    .line 458
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/embeddedphotopicker/EmbeddedPhotoPickerBottomSheetContainer;->close()V

    .line 459
    .line 460
    .line 461
    return-void

    .line 462
    :pswitch_10
    invoke-static {p1}, Lnws;->c(Landroid/view/View;)V

    .line 463
    .line 464
    .line 465
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 466
    .line 467
    sget-boolean p1, Lmqs;->a:Z

    .line 468
    .line 469
    if-nez p1, :cond_7

    .line 470
    .line 471
    move-object p1, p0

    .line 472
    check-cast p1, Lnws;

    .line 473
    .line 474
    iget-object p1, p1, Lnws;->s:Lmrd;

    .line 475
    .line 476
    const v0, 0x7f14030f

    .line 477
    .line 478
    .line 479
    new-array v1, v9, [Ljava/lang/Object;

    .line 480
    .line 481
    invoke-interface {p1, v0, v1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 482
    .line 483
    .line 484
    :cond_7
    check-cast p0, Lqxi;

    .line 485
    .line 486
    invoke-virtual {p0}, Lqxi;->l()V

    .line 487
    .line 488
    .line 489
    goto :goto_0

    .line 490
    :pswitch_11
    invoke-static {p1}, Lnws;->c(Landroid/view/View;)V

    .line 491
    .line 492
    .line 493
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 494
    .line 495
    check-cast p0, Lnws;

    .line 496
    .line 497
    iget-object p0, p0, Lnws;->g:Ljhu;

    .line 498
    .line 499
    iget-object v0, p0, Ljhu;->g:Ljhv;

    .line 500
    .line 501
    iget-object v1, p0, Ljhu;->a:Lnst;

    .line 502
    .line 503
    iget v2, p0, Ljhu;->b:I

    .line 504
    .line 505
    iget-object v3, p0, Ljhu;->h:Lnyp;

    .line 506
    .line 507
    iget-object v4, p0, Ljhu;->c:Lwrk;

    .line 508
    .line 509
    iget-object v5, p0, Ljhu;->d:Landroid/view/inputmethod/EditorInfo;

    .line 510
    .line 511
    iget-object v6, p0, Ljhu;->e:Ljava/lang/String;

    .line 512
    .line 513
    iget-object v7, p0, Ljhu;->f:Lwyx;

    .line 514
    .line 515
    invoke-virtual/range {v0 .. v7}, Ljhv;->c(Lnst;ILnyp;Lwrk;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwyx;)V

    .line 516
    .line 517
    .line 518
    iget-object p0, v0, Ljhv;->f:Lnws;

    .line 519
    .line 520
    if-eqz p0, :cond_9

    .line 521
    .line 522
    invoke-virtual {p0}, Lqxi;->l()V

    .line 523
    .line 524
    .line 525
    goto :goto_0

    .line 526
    :pswitch_12
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 527
    .line 528
    check-cast p0, Lnws;

    .line 529
    .line 530
    iget-object p1, p0, Lnws;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 531
    .line 532
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 533
    .line 534
    .line 535
    move-result p1

    .line 536
    xor-int/2addr p1, v7

    .line 537
    iget-object v0, p0, Lnws;->f:Lorm;

    .line 538
    .line 539
    if-eqz v0, :cond_8

    .line 540
    .line 541
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 542
    .line 543
    .line 544
    iput-object v8, p0, Lnws;->f:Lorm;

    .line 545
    .line 546
    :cond_8
    iget-object v0, p0, Lnws;->g:Ljhu;

    .line 547
    .line 548
    iget-object v1, p0, Lnws;->b:Lozf;

    .line 549
    .line 550
    iget-object v2, p0, Lnws;->c:Lnss;

    .line 551
    .line 552
    iget-object v0, v0, Ljhu;->g:Ljhv;

    .line 553
    .line 554
    iget-object v0, v0, Ljhv;->d:Lnvv;

    .line 555
    .line 556
    invoke-interface {v0, v1, p1, v2}, Lnvv;->l(Lozf;ZLnss;)Lorm;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    new-instance v1, Lorv;

    .line 561
    .line 562
    invoke-direct {v1}, Lorv;-><init>()V

    .line 563
    .line 564
    .line 565
    new-instance v2, Lnwp;

    .line 566
    .line 567
    invoke-direct {v2, p0, p1, v9}, Lnwp;-><init>(Lnws;ZI)V

    .line 568
    .line 569
    .line 570
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 571
    .line 572
    .line 573
    new-instance p1, Lmta;

    .line 574
    .line 575
    const/4 v2, 0x5

    .line 576
    invoke-direct {p1, v2}, Lmta;-><init>(I)V

    .line 577
    .line 578
    .line 579
    invoke-virtual {v1, p1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 580
    .line 581
    .line 582
    iget-object p1, p0, Lnws;->d:Lcdh;

    .line 583
    .line 584
    iput-object p1, v1, Lorv;->b:Lcdh;

    .line 585
    .line 586
    sget-object p1, Lnqi;->b:Lnqi;

    .line 587
    .line 588
    iput-object p1, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 589
    .line 590
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 591
    .line 592
    .line 593
    move-result-object p1

    .line 594
    invoke-virtual {v0, p1}, Lorm;->E(Lorh;)V

    .line 595
    .line 596
    .line 597
    iput-object v0, p0, Lnws;->f:Lorm;

    .line 598
    .line 599
    goto :goto_0

    .line 600
    :pswitch_13
    iget-object p0, p0, Lnwq;->a:Ljava/lang/Object;

    .line 601
    .line 602
    check-cast p0, Lqxi;

    .line 603
    .line 604
    invoke-virtual {p0}, Lqxi;->l()V

    .line 605
    .line 606
    .line 607
    :cond_9
    :goto_0
    return-void

    .line 608
    nop

    .line 609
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
