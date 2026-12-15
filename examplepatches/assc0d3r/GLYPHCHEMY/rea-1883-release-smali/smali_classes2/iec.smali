.class public final synthetic Liec;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Liec;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget p0, p0, Liec;->$cid:I

    .line 2
    .line 3
    const-string v0, "EmoticonKeyboardTablet.java"

    .line 4
    .line 5
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet"

    .line 6
    .line 7
    const-string v2, "onActivate"

    .line 8
    .line 9
    const-string v3, "EmoticonKeyboardM2.java"

    .line 10
    .line 11
    const-string v4, "setEmoticons"

    .line 12
    .line 13
    const-string v5, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2"

    .line 14
    .line 15
    const-string v6, "setEmoticons(): Recent emoticon can\'t be retrieved. "

    .line 16
    .line 17
    packed-switch p0, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    move-object v1, p1

    .line 21
    move-object p1, v1

    .line 22
    check-cast p1, Ljava/lang/Boolean;

    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    sget-object p0, Lkpv;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v5, 0xd4

    .line 32
    .line 33
    const-string v6, "SaftModelSuperpacksManager.java"

    .line 34
    .line 35
    const-string v2, "Failed to get packs."

    .line 36
    .line 37
    const-string v3, "com/google/android/apps/inputmethod/libs/userfeaturecache/SaftModelSuperpacksManager"

    .line 38
    .line 39
    const-string v4, "triggerSync"

    .line 40
    .line 41
    move-object v1, p1

    .line 42
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :pswitch_1
    move-object v1, p1

    .line 47
    move-object p1, v1

    .line 48
    check-cast p1, Landroid/content/Context;

    .line 49
    .line 50
    new-instance p0, Landroid/content/Intent;

    .line 51
    .line 52
    const-string v0, "android.intent.action.VIEW"

    .line 53
    .line 54
    invoke-direct {p0, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/high16 v0, 0x10000000

    .line 58
    .line 59
    invoke-virtual {p0, v0}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 60
    .line 61
    .line 62
    const-string v0, "https://support.google.com/gboard?p=voice_typing"

    .line 63
    .line 64
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p0, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 69
    .line 70
    .line 71
    invoke-virtual {p1, p0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_2
    move-object v1, p1

    .line 76
    move-object p1, v1

    .line 77
    check-cast p1, Landroid/content/Context;

    .line 78
    .line 79
    invoke-static {p1}, Lkpr;->a(Landroid/content/Context;)V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :pswitch_3
    move-object v1, p1

    .line 84
    move-object p1, v1

    .line 85
    check-cast p1, Landroid/content/Context;

    .line 86
    .line 87
    sget-object p0, Lndf;->a:Lomh;

    .line 88
    .line 89
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    check-cast p0, Ljava/lang/Boolean;

    .line 94
    .line 95
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    const/4 v0, 0x1

    .line 100
    if-eq v0, p0, :cond_0

    .line 101
    .line 102
    const p0, 0x7f140a79

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_0
    const p0, 0x7f140a77

    .line 107
    .line 108
    .line 109
    :goto_0
    new-instance v0, Lrfu;

    .line 110
    .line 111
    const/16 v1, 0x18

    .line 112
    .line 113
    invoke-direct {v0, v1}, Lrfu;-><init>(I)V

    .line 114
    .line 115
    .line 116
    const v1, 0x7f14093e

    .line 117
    .line 118
    .line 119
    filled-new-array {p0, v1}, [I

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    invoke-virtual {v0, p1, p0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 124
    .line 125
    .line 126
    invoke-static {p1, v0}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_4
    move-object v1, p1

    .line 131
    move-object p1, v1

    .line 132
    check-cast p1, Lkej;

    .line 133
    .line 134
    return-void

    .line 135
    :pswitch_5
    move-object v1, p1

    .line 136
    move-object p1, v1

    .line 137
    check-cast p1, Lkej;

    .line 138
    .line 139
    invoke-static {p1}, Lkek;->a(Lkej;)V

    .line 140
    .line 141
    .line 142
    return-void

    .line 143
    :pswitch_6
    move-object v1, p1

    .line 144
    move-object p1, v1

    .line 145
    check-cast p1, Lkbl;

    .line 146
    .line 147
    invoke-interface {p1}, Lkbl;->m()V

    .line 148
    .line 149
    .line 150
    return-void

    .line 151
    :pswitch_7
    move-object v1, p1

    .line 152
    move-object p1, v1

    .line 153
    check-cast p1, Ljava/lang/Throwable;

    .line 154
    .line 155
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 156
    .line 157
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    const/16 p1, 0x217

    .line 164
    .line 165
    const-string v0, "EmoticonSimplifiedKeyboard.java"

    .line 166
    .line 167
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard"

    .line 168
    .line 169
    const-string v2, "updateRecents"

    .line 170
    .line 171
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    check-cast p0, Lxhd;

    .line 176
    .line 177
    const-string p1, "updateRecents(): Recent emoticon can\'t be retrieved."

    .line 178
    .line 179
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_8
    move-object v1, p1

    .line 184
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard;->a:Lxhg;

    .line 185
    .line 186
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    const/16 v5, 0x134

    .line 191
    .line 192
    const-string v6, "EmoticonSimplifiedKeyboard.java"

    .line 193
    .line 194
    const-string v2, "setEmoticons(): Recent emoticon can\'t be retrieved. "

    .line 195
    .line 196
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonSimplifiedKeyboard"

    .line 197
    .line 198
    const-string v4, "onActivate"

    .line 199
    .line 200
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_9
    move-object p0, v1

    .line 205
    move-object v1, p1

    .line 206
    move-object p1, v1

    .line 207
    check-cast p1, Ljava/lang/Throwable;

    .line 208
    .line 209
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->a:Lxhg;

    .line 210
    .line 211
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    check-cast p1, Lxhd;

    .line 216
    .line 217
    const/16 v1, 0x145

    .line 218
    .line 219
    invoke-interface {p1, p0, v2, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    check-cast p0, Lxhd;

    .line 224
    .line 225
    invoke-interface {p0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_a
    move-object p0, v1

    .line 230
    move-object v1, p1

    .line 231
    move-object p1, v1

    .line 232
    check-cast p1, Ljava/lang/Throwable;

    .line 233
    .line 234
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->a:Lxhg;

    .line 235
    .line 236
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    check-cast p1, Lxhd;

    .line 241
    .line 242
    const/16 v1, 0x23b

    .line 243
    .line 244
    invoke-interface {p1, p0, v4, v1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    check-cast p0, Lxhd;

    .line 249
    .line 250
    invoke-interface {p0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    return-void

    .line 254
    :pswitch_b
    move-object v1, p1

    .line 255
    move-object p1, v1

    .line 256
    check-cast p1, Ljava/lang/Throwable;

    .line 257
    .line 258
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->a:Lxhg;

    .line 259
    .line 260
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    check-cast p0, Lxhd;

    .line 265
    .line 266
    const/16 p1, 0x126

    .line 267
    .line 268
    invoke-interface {p0, v5, v2, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lxhd;

    .line 273
    .line 274
    invoke-interface {p0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    return-void

    .line 278
    :pswitch_c
    move-object v1, p1

    .line 279
    move-object p1, v1

    .line 280
    check-cast p1, Ljava/lang/Throwable;

    .line 281
    .line 282
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->a:Lxhg;

    .line 283
    .line 284
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    check-cast p0, Lxhd;

    .line 289
    .line 290
    const/16 p1, 0x227

    .line 291
    .line 292
    invoke-interface {p0, v5, v4, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    check-cast p0, Lxhd;

    .line 297
    .line 298
    invoke-interface {p0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    goto :goto_1

    .line 302
    :pswitch_d
    move-object v1, p1

    .line 303
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni;->a:Lxhg;

    .line 304
    .line 305
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 306
    .line 307
    .line 308
    move-result-object v0

    .line 309
    const/16 v5, 0xb5

    .line 310
    .line 311
    const-string v6, "EmojiKitchenRankerJni.java"

    .line 312
    .line 313
    const-string v2, "Native engine failed to load"

    .line 314
    .line 315
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emojikitchenranker/EmojiKitchenRankerJni"

    .line 316
    .line 317
    const-string v4, "close"

    .line 318
    .line 319
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 320
    .line 321
    .line 322
    goto :goto_1

    .line 323
    :pswitch_e
    move-object v1, p1

    .line 324
    move-object p1, v1

    .line 325
    check-cast p1, Lnjw;

    .line 326
    .line 327
    invoke-virtual {p1}, Lnjw;->close()V

    .line 328
    .line 329
    .line 330
    goto :goto_1

    .line 331
    :pswitch_f
    move-object v1, p1

    .line 332
    sget-object p0, Ljhq;->a:Lxhg;

    .line 333
    .line 334
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    const/16 v5, 0x32e

    .line 339
    .line 340
    const-string v6, "EmojiKitchenBrowseKeyboardTabletController.java"

    .line 341
    .line 342
    const-string v2, "Failed to have database operation"

    .line 343
    .line 344
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/shared/EmojiKitchenBrowseKeyboardTabletController"

    .line 345
    .line 346
    const-string v4, "updateEmojiKitchenImageFavorite"

    .line 347
    .line 348
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 349
    .line 350
    .line 351
    goto :goto_1

    .line 352
    :pswitch_10
    move-object v1, p1

    .line 353
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->a:Lxhg;

    .line 354
    .line 355
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    const/16 v5, 0x379

    .line 360
    .line 361
    const-string v6, "EmojiKitchenBrowseKeyboard.java"

    .line 362
    .line 363
    const-string v2, "Failed to have database operation"

    .line 364
    .line 365
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard"

    .line 366
    .line 367
    const-string v4, "updateEmojiKitchenImageFavorite"

    .line 368
    .line 369
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 370
    .line 371
    .line 372
    goto :goto_1

    .line 373
    :pswitch_11
    move-object v1, p1

    .line 374
    sget-object p0, Lizj;->l:Lxhg;

    .line 375
    .line 376
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    const/16 v5, 0x173

    .line 381
    .line 382
    const-string v6, "AbstractSearchExtension.java"

    .line 383
    .line 384
    const-string v2, "failed to fetch suggestions"

    .line 385
    .line 386
    const-string v3, "com/google/android/apps/inputmethod/libs/search/AbstractSearchExtension"

    .line 387
    .line 388
    const-string v4, "updateAutoCompletion"

    .line 389
    .line 390
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 391
    .line 392
    .line 393
    goto :goto_1

    .line 394
    :pswitch_12
    move-object v1, p1

    .line 395
    move-object p1, v1

    .line 396
    check-cast p1, Landroid/view/View;

    .line 397
    .line 398
    const/16 p0, 0x8

    .line 399
    .line 400
    invoke-virtual {p1, p0}, Landroid/view/View;->setVisibility(I)V

    .line 401
    .line 402
    .line 403
    goto :goto_1

    .line 404
    :pswitch_13
    move-object v1, p1

    .line 405
    sget-object p0, Liee;->a:Lxhg;

    .line 406
    .line 407
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    const/16 v5, 0xb6

    .line 412
    .line 413
    const-string v6, "KeyCorrectionTfliteModelSuperpacksManager.java"

    .line 414
    .line 415
    const-string v2, "Failed to get packs."

    .line 416
    .line 417
    const-string v3, "com/google/android/apps/inputmethod/libs/keycorrection/KeyCorrectionTfliteModelSuperpacksManager"

    .line 418
    .line 419
    const-string v4, "triggerSync"

    .line 420
    .line 421
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 422
    .line 423
    .line 424
    :goto_1
    return-void

    .line 425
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
    iget v0, p0, Liec;->$cid:I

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
