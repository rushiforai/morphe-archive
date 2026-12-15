.class public final synthetic Lght;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lght;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lght;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lght;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lght;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lght;->a:Ljava/lang/Object;

    iput-object p2, p0, Lght;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 14

    .line 1
    iget v0, p0, Lght;->$cid:I

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    const/4 v2, 0x7

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x0

    .line 10
    move-object v7, p1

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    move-object p1, v7

    .line 15
    check-cast p1, Lwyx;

    .line 16
    .line 17
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;

    .line 22
    .line 23
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 24
    .line 25
    invoke-virtual {p0, v0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardTablet;->o(Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;Lwyx;)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_0
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Lwyx;

    .line 32
    .line 33
    move-object v1, v0

    .line 34
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;

    .line 35
    .line 36
    invoke-virtual {v1, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->k(Lwyx;)I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->f:Lgrm;

    .line 41
    .line 42
    if-eqz v2, :cond_1

    .line 43
    .line 44
    invoke-static {}, Lgru;->a()Lgrt;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    sget-object v7, Lgrv;->c:Lgrv;

    .line 49
    .line 50
    iput-object v7, v5, Lgrt;->a:Lgrv;

    .line 51
    .line 52
    invoke-virtual {v5, v6}, Lgrt;->c(Z)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v5}, Lgrt;->a()Lgru;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-virtual {v2, v5}, Lgrm;->h(Lgru;)V

    .line 60
    .line 61
    .line 62
    invoke-static {}, Lgrn;->a()Lrqd;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-static {}, Lgrj;->a()Laalq;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    sget-object v8, Lgrd;->c:Lgrd;

    .line 71
    .line 72
    iput-object v8, v7, Laalq;->c:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-static {}, Lgrf;->a()Lnvm;

    .line 75
    .line 76
    .line 77
    move-result-object v8

    .line 78
    const v9, 0x7f0804ca

    .line 79
    .line 80
    .line 81
    invoke-virtual {v8, v9}, Lnvm;->j(I)V

    .line 82
    .line 83
    .line 84
    const v9, 0x7f1404ff

    .line 85
    .line 86
    .line 87
    invoke-virtual {v8, v9}, Lnvm;->i(I)V

    .line 88
    .line 89
    .line 90
    sget-object v9, Lgrg;->a:Lgrg;

    .line 91
    .line 92
    iput-object v9, v8, Lnvm;->b:Ljava/lang/Object;

    .line 93
    .line 94
    invoke-virtual {v8}, Lnvm;->g()Lgrf;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    iput-object v8, v7, Laalq;->d:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-virtual {v1, v6}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->l(I)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    new-instance v9, Lgrc;

    .line 105
    .line 106
    const/16 v10, -0x2714

    .line 107
    .line 108
    invoke-direct {v9, v10, v8}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iput-object v9, v7, Laalq;->b:Ljava/lang/Object;

    .line 112
    .line 113
    invoke-virtual {v7}, Laalq;->v()Lgrj;

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    invoke-virtual {v5, v7}, Lrqd;->h(Lgrj;)V

    .line 118
    .line 119
    .line 120
    :goto_0
    sget-object v7, Ljis;->a:Lwyx;

    .line 121
    .line 122
    move-object v8, v7

    .line 123
    check-cast v8, Lxed;

    .line 124
    .line 125
    iget v8, v8, Lxed;->d:I

    .line 126
    .line 127
    if-ge v4, v8, :cond_0

    .line 128
    .line 129
    iget-object v8, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->y:Landroid/content/Context;

    .line 130
    .line 131
    invoke-virtual {v7, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v7

    .line 135
    check-cast v7, Ljava/lang/Integer;

    .line 136
    .line 137
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 138
    .line 139
    .line 140
    move-result v7

    .line 141
    invoke-virtual {v8, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v7

    .line 145
    iget-object v8, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->d:Ljava/util/Locale;

    .line 146
    .line 147
    invoke-virtual {v7, v8}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v7

    .line 151
    invoke-static {v7, v8}, Lslv;->n(Ljava/lang/String;Ljava/util/Locale;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v8

    .line 155
    invoke-static {}, Lgrj;->a()Laalq;

    .line 156
    .line 157
    .line 158
    move-result-object v9

    .line 159
    sget-object v11, Lgrd;->b:Lgrd;

    .line 160
    .line 161
    iput-object v11, v9, Laalq;->c:Ljava/lang/Object;

    .line 162
    .line 163
    invoke-static {}, Lgrh;->a()Lzye;

    .line 164
    .line 165
    .line 166
    move-result-object v11

    .line 167
    invoke-virtual {v11, v8}, Lzye;->m(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {v11, v7}, Lzye;->j(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v11}, Lzye;->i()Lgrh;

    .line 174
    .line 175
    .line 176
    move-result-object v7

    .line 177
    iput-object v7, v9, Laalq;->a:Ljava/lang/Object;

    .line 178
    .line 179
    invoke-virtual {v1, v4}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->l(I)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v7

    .line 183
    new-instance v8, Lgrc;

    .line 184
    .line 185
    invoke-direct {v8, v10, v7}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 186
    .line 187
    .line 188
    iput-object v8, v9, Laalq;->b:Ljava/lang/Object;

    .line 189
    .line 190
    invoke-virtual {v9}, Laalq;->v()Lgrj;

    .line 191
    .line 192
    .line 193
    move-result-object v7

    .line 194
    invoke-virtual {v5, v7}, Lrqd;->h(Lgrj;)V

    .line 195
    .line 196
    .line 197
    add-int/lit8 v4, v4, 0x1

    .line 198
    .line 199
    goto :goto_0

    .line 200
    :cond_0
    new-instance v4, Lgrp;

    .line 201
    .line 202
    sget-object v7, Lgro;->b:Lgro;

    .line 203
    .line 204
    invoke-direct {v4, v7, p1}, Lgrp;-><init>(Lgro;I)V

    .line 205
    .line 206
    .line 207
    iput-object v4, v5, Lrqd;->a:Ljava/lang/Object;

    .line 208
    .line 209
    invoke-virtual {v5}, Lrqd;->g()Lgrn;

    .line 210
    .line 211
    .line 212
    move-result-object v4

    .line 213
    invoke-virtual {v2, v4}, Lgrm;->k(Lgrn;)V

    .line 214
    .line 215
    .line 216
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->g:Lgsa;

    .line 217
    .line 218
    if-eqz v2, :cond_2

    .line 219
    .line 220
    iget-object v2, v2, Lgsa;->b:Lcom/google/android/apps/inputmethod/libs/expression/header/StartElementScrollBehavior;

    .line 221
    .line 222
    if-eqz v2, :cond_2

    .line 223
    .line 224
    iput p1, v2, Lcom/google/android/apps/inputmethod/libs/expression/header/StartElementScrollBehavior;->h:I

    .line 225
    .line 226
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/expression/header/StartElementScrollBehavior;->f:Landroid/support/v7/widget/RecyclerView;

    .line 227
    .line 228
    if-eqz v2, :cond_2

    .line 229
    .line 230
    invoke-virtual {v2, v6}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 231
    .line 232
    .line 233
    goto :goto_1

    .line 234
    :cond_1
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->a:Lxhg;

    .line 235
    .line 236
    sget-object v4, Lood;->a:Lood;

    .line 237
    .line 238
    invoke-virtual {v2, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    const/16 v4, 0x118

    .line 243
    .line 244
    const-string v5, "EmoticonKeyboardM2.java"

    .line 245
    .line 246
    const-string v6, "com/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2"

    .line 247
    .line 248
    const-string v7, "onActivate"

    .line 249
    .line 250
    invoke-interface {v2, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object v2

    .line 254
    check-cast v2, Lxhd;

    .line 255
    .line 256
    const-string v4, "Couldn\'t display header elements because controller was null."

    .line 257
    .line 258
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    :cond_2
    :goto_1
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->e:Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 262
    .line 263
    if-eqz v2, :cond_15

    .line 264
    .line 265
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 266
    .line 267
    if-eqz p0, :cond_15

    .line 268
    .line 269
    iget-object p0, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->c:Ljjm;

    .line 270
    .line 271
    new-instance v4, Ljht;

    .line 272
    .line 273
    invoke-direct {v4, v0, v3}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v2, p0, v4}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;->aK(Ljjm;Ljava/util/function/Consumer;)V

    .line 277
    .line 278
    .line 279
    iget-object p0, v1, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->e:Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 280
    .line 281
    invoke-virtual {v1, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->l(I)Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    invoke-virtual {v1, p0, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->E(Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v1, p1, v3}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->G(II)V

    .line 289
    .line 290
    .line 291
    return-void

    .line 292
    :pswitch_1
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->a:Lxhg;

    .line 293
    .line 294
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v6

    .line 298
    const/16 v11, 0x16e

    .line 299
    .line 300
    const-string v12, "EmojiKitchenBrowseKeyboard.java"

    .line 301
    .line 302
    const-string v8, "Failed to fetch results."

    .line 303
    .line 304
    const-string v9, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard"

    .line 305
    .line 306
    const-string v10, "onActivate"

    .line 307
    .line 308
    move-object v7, p1

    .line 309
    invoke-static/range {v6 .. v12}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 310
    .line 311
    .line 312
    iget-object p1, p0, Lght;->b:Ljava/lang/Object;

    .line 313
    .line 314
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 315
    .line 316
    sget-object v0, Lxej;->a:Lxej;

    .line 317
    .line 318
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 319
    .line 320
    check-cast p1, Lojw;

    .line 321
    .line 322
    invoke-virtual {p0, v0, v5, p1}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->E(Lxaf;Ljava/lang/String;Lojw;)V

    .line 323
    .line 324
    .line 325
    return-void

    .line 326
    :pswitch_2
    move-object p1, v7

    .line 327
    check-cast p1, Lpho;

    .line 328
    .line 329
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 330
    .line 331
    check-cast v0, Litv;

    .line 332
    .line 333
    iput-boolean v4, v0, Litv;->c:Z

    .line 334
    .line 335
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 336
    .line 337
    invoke-static {p0, p1}, Lppj;->h(Lphq;Lpho;)V

    .line 338
    .line 339
    .line 340
    return-void

    .line 341
    :pswitch_3
    move-object p1, v7

    .line 342
    check-cast p1, Ltwi;

    .line 343
    .line 344
    if-eqz p1, :cond_15

    .line 345
    .line 346
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 347
    .line 348
    if-eqz p1, :cond_15

    .line 349
    .line 350
    new-instance v0, Ljava/util/ArrayList;

    .line 351
    .line 352
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 353
    .line 354
    .line 355
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 356
    .line 357
    .line 358
    move-result-object p1

    .line 359
    :goto_2
    iget-object v1, p0, Lght;->a:Ljava/lang/Object;

    .line 360
    .line 361
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 362
    .line 363
    .line 364
    move-result v2

    .line 365
    if-eqz v2, :cond_4

    .line 366
    .line 367
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    check-cast v2, Ltwh;

    .line 372
    .line 373
    check-cast v1, Lilx;

    .line 374
    .line 375
    iget-object v1, v1, Lilx;->b:Lqbo;

    .line 376
    .line 377
    invoke-virtual {v1, v2}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    if-eqz v1, :cond_3

    .line 382
    .line 383
    invoke-interface {v0, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 384
    .line 385
    .line 386
    :cond_3
    goto :goto_2

    .line 387
    :cond_4
    invoke-static {v0}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    move-result-object p1

    .line 391
    check-cast p1, Ljava/io/File;

    .line 392
    .line 393
    if-eqz p1, :cond_15

    .line 394
    .line 395
    invoke-virtual {p1}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 396
    .line 397
    .line 398
    move-result-object p1

    .line 399
    if-eqz p1, :cond_15

    .line 400
    .line 401
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 402
    .line 403
    invoke-static {p0}, Ladcl;->l(Ladci;)Z

    .line 404
    .line 405
    .line 406
    move-result p0

    .line 407
    if-eqz p0, :cond_15

    .line 408
    .line 409
    check-cast v1, Lilx;

    .line 410
    .line 411
    invoke-virtual {v1, p1}, Lilx;->c(Ljava/io/File;)V

    .line 412
    .line 413
    .line 414
    return-void

    .line 415
    :pswitch_4
    move-object p1, v7

    .line 416
    check-cast p1, Ltwi;

    .line 417
    .line 418
    if-eqz p1, :cond_15

    .line 419
    .line 420
    iget-object v0, p1, Ltwi;->h:Laaxu;

    .line 421
    .line 422
    if-eqz v0, :cond_15

    .line 423
    .line 424
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 425
    .line 426
    .line 427
    move-result-object v0

    .line 428
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 429
    .line 430
    .line 431
    move-result v1

    .line 432
    if-eqz v1, :cond_6

    .line 433
    .line 434
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    move-result-object v1

    .line 438
    move-object v2, v1

    .line 439
    check-cast v2, Ltwh;

    .line 440
    .line 441
    sget-object v3, Lilw;->a:Ljava/util/regex/Pattern;

    .line 442
    .line 443
    iget-object v2, v2, Ltwh;->c:Ljava/lang/String;

    .line 444
    .line 445
    invoke-virtual {v3, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 446
    .line 447
    .line 448
    move-result-object v2

    .line 449
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->matches()Z

    .line 450
    .line 451
    .line 452
    move-result v2

    .line 453
    if-eqz v2, :cond_5

    .line 454
    .line 455
    move-object v5, v1

    .line 456
    goto :goto_4

    .line 457
    :cond_5
    goto :goto_3

    .line 458
    :cond_6
    :goto_4
    check-cast v5, Ltwh;

    .line 459
    .line 460
    if-eqz v5, :cond_15

    .line 461
    .line 462
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast v0, Lilw;

    .line 465
    .line 466
    iget-object v1, v0, Lilw;->c:Lqbo;

    .line 467
    .line 468
    invoke-virtual {v1, v5}, Lqbo;->k(Ltwh;)Ljava/io/File;

    .line 469
    .line 470
    .line 471
    move-result-object v1

    .line 472
    if-eqz v1, :cond_15

    .line 473
    .line 474
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 475
    .line 476
    invoke-static {p0}, Ladcl;->l(Ladci;)Z

    .line 477
    .line 478
    .line 479
    move-result p0

    .line 480
    if-eqz p0, :cond_15

    .line 481
    .line 482
    sget-object p0, Likh;->i:Lona;

    .line 483
    .line 484
    invoke-virtual {p0}, Lona;->a()I

    .line 485
    .line 486
    .line 487
    move-result v2

    .line 488
    iget p1, p1, Ltwi;->f:I

    .line 489
    .line 490
    iget-object v3, p0, Lona;->c:Laayi;

    .line 491
    .line 492
    check-cast v3, Ltwu;

    .line 493
    .line 494
    iget v3, v3, Ltwu;->e:I

    .line 495
    .line 496
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 497
    .line 498
    .line 499
    move-result-object p0

    .line 500
    check-cast p0, Ltwu;

    .line 501
    .line 502
    iget p0, p0, Ltwu;->e:I

    .line 503
    .line 504
    if-ne p1, v3, :cond_8

    .line 505
    .line 506
    if-nez v2, :cond_7

    .line 507
    .line 508
    if-ne p1, p0, :cond_8

    .line 509
    .line 510
    goto :goto_5

    .line 511
    :cond_7
    if-eqz v2, :cond_8

    .line 512
    .line 513
    if-eq p1, p0, :cond_8

    .line 514
    .line 515
    :goto_5
    iget-object p0, v0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 516
    .line 517
    new-instance p1, Liat;

    .line 518
    .line 519
    const/4 v2, 0x5

    .line 520
    invoke-direct {p1, v1, v2}, Liat;-><init>(Ljava/lang/Object;I)V

    .line 521
    .line 522
    .line 523
    invoke-static {p0, p1}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->getAndUpdate(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    check-cast p0, Lilu;

    .line 528
    .line 529
    goto :goto_6

    .line 530
    :cond_8
    iget-object p0, v0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 531
    .line 532
    new-instance p1, Liat;

    .line 533
    .line 534
    const/4 v2, 0x6

    .line 535
    invoke-direct {p1, v1, v2}, Liat;-><init>(Ljava/lang/Object;I)V

    .line 536
    .line 537
    .line 538
    invoke-static {p0, p1}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->getAndUpdate(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 539
    .line 540
    .line 541
    move-result-object p0

    .line 542
    check-cast p0, Lilu;

    .line 543
    .line 544
    :goto_6
    invoke-virtual {v0}, Lilw;->d()V

    .line 545
    .line 546
    .line 547
    return-void

    .line 548
    :pswitch_5
    move-object v13, v7

    .line 549
    check-cast v13, Ljava/lang/Throwable;

    .line 550
    .line 551
    iget-object p1, p0, Lght;->a:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast p1, Libl;

    .line 554
    .line 555
    iget-object v0, p1, Libl;->g:Lycb;

    .line 556
    .line 557
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 558
    .line 559
    if-ne v0, p0, :cond_15

    .line 560
    .line 561
    iput-object v5, p1, Libl;->g:Lycb;

    .line 562
    .line 563
    sget-object p0, Libl;->a:Lxhg;

    .line 564
    .line 565
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 566
    .line 567
    .line 568
    move-result-object v7

    .line 569
    const/16 v11, 0x5f

    .line 570
    .line 571
    const-string v12, "PersonalizationDebugController.java"

    .line 572
    .line 573
    const-string v8, "Failed to get history"

    .line 574
    .line 575
    const-string v9, "com/google/android/apps/inputmethod/libs/jarvis/prompt/PersonalizationDebugController"

    .line 576
    .line 577
    const-string v10, "onActivate"

    .line 578
    .line 579
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 580
    .line 581
    .line 582
    iput-object v1, p1, Libl;->f:Ljava/lang/String;

    .line 583
    .line 584
    iput-boolean v6, p1, Libl;->e:Z

    .line 585
    .line 586
    invoke-virtual {p1}, Libl;->c()V

    .line 587
    .line 588
    .line 589
    invoke-virtual {p1}, Libl;->b()V

    .line 590
    .line 591
    .line 592
    return-void

    .line 593
    :pswitch_6
    move-object p1, v7

    .line 594
    check-cast p1, Ljava/lang/String;

    .line 595
    .line 596
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 597
    .line 598
    check-cast v0, Libl;

    .line 599
    .line 600
    iget-object v1, v0, Libl;->g:Lycb;

    .line 601
    .line 602
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 603
    .line 604
    if-ne v1, p0, :cond_15

    .line 605
    .line 606
    iput-object v5, v0, Libl;->g:Lycb;

    .line 607
    .line 608
    iput-object p1, v0, Libl;->f:Ljava/lang/String;

    .line 609
    .line 610
    invoke-static {p1}, Lhqm;->e(Ljava/lang/String;)Z

    .line 611
    .line 612
    .line 613
    move-result p0

    .line 614
    iput-boolean p0, v0, Libl;->e:Z

    .line 615
    .line 616
    invoke-virtual {v0}, Libl;->c()V

    .line 617
    .line 618
    .line 619
    invoke-virtual {v0}, Libl;->b()V

    .line 620
    .line 621
    .line 622
    return-void

    .line 623
    :pswitch_7
    iget-object p1, p0, Lght;->a:Ljava/lang/Object;

    .line 624
    .line 625
    move-object v0, v7

    .line 626
    check-cast v0, Lrco;

    .line 627
    .line 628
    move-object v7, p1

    .line 629
    check-cast v7, Liaq;

    .line 630
    .line 631
    iget-object p1, v7, Liaq;->w:Libd;

    .line 632
    .line 633
    if-nez p1, :cond_9

    .line 634
    .line 635
    sget-object p1, Lxed;->a:Lwyx;

    .line 636
    .line 637
    goto :goto_8

    .line 638
    :cond_9
    new-instance v1, Lwys;

    .line 639
    .line 640
    const/4 v2, 0x4

    .line 641
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 642
    .line 643
    .line 644
    iget v2, p1, Libd;->k:I

    .line 645
    .line 646
    move v3, v6

    .line 647
    :goto_7
    if-ltz v2, :cond_a

    .line 648
    .line 649
    iget-object v4, p1, Libd;->j:Ljava/util/List;

    .line 650
    .line 651
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 652
    .line 653
    .line 654
    move-result-object v4

    .line 655
    check-cast v4, Liay;

    .line 656
    .line 657
    iget-object v8, v4, Liay;->b:Ljava/lang/CharSequence;

    .line 658
    .line 659
    invoke-interface {v8}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 660
    .line 661
    .line 662
    move-result-object v9

    .line 663
    invoke-interface {v8}, Ljava/lang/CharSequence;->length()I

    .line 664
    .line 665
    .line 666
    move-result v8

    .line 667
    invoke-virtual {v9, v6, v8}, Ljava/lang/String;->codePointCount(II)I

    .line 668
    .line 669
    .line 670
    move-result v8

    .line 671
    add-int/2addr v3, v8

    .line 672
    iget-wide v8, p1, Libd;->g:J

    .line 673
    .line 674
    int-to-long v10, v3

    .line 675
    cmp-long v8, v10, v8

    .line 676
    .line 677
    if-gtz v8, :cond_a

    .line 678
    .line 679
    invoke-virtual {v1, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 680
    .line 681
    .line 682
    iget-boolean v4, v4, Liay;->f:Z

    .line 683
    .line 684
    if-eqz v4, :cond_a

    .line 685
    .line 686
    add-int/lit8 v2, v2, -0x1

    .line 687
    .line 688
    goto :goto_7

    .line 689
    :cond_a
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 690
    .line 691
    .line 692
    move-result-object p1

    .line 693
    invoke-virtual {p1}, Lwyx;->a()Lwyx;

    .line 694
    .line 695
    .line 696
    move-result-object p1

    .line 697
    :goto_8
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 698
    .line 699
    invoke-static {v0}, Lhqm;->f(Lrco;)Z

    .line 700
    .line 701
    .line 702
    move-result v12

    .line 703
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 704
    .line 705
    .line 706
    move-result-object p1

    .line 707
    new-instance v1, Liaa;

    .line 708
    .line 709
    invoke-direct {v1, v12, v6}, Liaa;-><init>(ZI)V

    .line 710
    .line 711
    .line 712
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 713
    .line 714
    .line 715
    move-result-object p1

    .line 716
    new-instance v1, Liab;

    .line 717
    .line 718
    invoke-direct {v1, v6}, Liab;-><init>(I)V

    .line 719
    .line 720
    .line 721
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 722
    .line 723
    .line 724
    move-result-object p1

    .line 725
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 726
    .line 727
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 728
    .line 729
    .line 730
    move-result-object p1

    .line 731
    check-cast p1, Lwyx;

    .line 732
    .line 733
    invoke-virtual {p1}, Lwyx;->size()I

    .line 734
    .line 735
    .line 736
    iget-object v1, v7, Liaq;->ac:Lhzh;

    .line 737
    .line 738
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 739
    .line 740
    .line 741
    move-result-object v9

    .line 742
    invoke-virtual {v1, v0, p1, v5}, Lhzh;->i(Lrco;Lwyx;Lote;)Lycb;

    .line 743
    .line 744
    .line 745
    move-result-object v8

    .line 746
    move-object v10, p0

    .line 747
    check-cast v10, Ljava/lang/String;

    .line 748
    .line 749
    const/4 v11, 0x1

    .line 750
    invoke-virtual/range {v7 .. v12}, Liaq;->p(Lycb;Lj$/time/Instant;Ljava/lang/String;ZZ)V

    .line 751
    .line 752
    .line 753
    return-void

    .line 754
    :pswitch_8
    move-object v12, v7

    .line 755
    check-cast v12, Ljava/lang/Throwable;

    .line 756
    .line 757
    iget-object p1, p0, Lght;->a:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast p1, Liaq;

    .line 760
    .line 761
    iget-object v0, p1, Liaq;->W:Lycb;

    .line 762
    .line 763
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 764
    .line 765
    if-ne v0, p0, :cond_b

    .line 766
    .line 767
    iput-object v5, p1, Liaq;->W:Lycb;

    .line 768
    .line 769
    :cond_b
    sget-object p0, Liaq;->a:Lxhg;

    .line 770
    .line 771
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 772
    .line 773
    .line 774
    move-result-object v6

    .line 775
    const/16 v10, 0x7c5

    .line 776
    .line 777
    const-string v11, "JarvisPromptPanelController.java"

    .line 778
    .line 779
    const-string v7, "Failed to create trigger info"

    .line 780
    .line 781
    const-string v8, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 782
    .line 783
    const-string v9, "runWhenTriggerInfoReady"

    .line 784
    .line 785
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 786
    .line 787
    .line 788
    return-void

    .line 789
    :pswitch_9
    move-object p1, v7

    .line 790
    check-cast p1, Lhvq;

    .line 791
    .line 792
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 793
    .line 794
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 795
    .line 796
    check-cast p0, Lhpg;

    .line 797
    .line 798
    check-cast v0, Lrco;

    .line 799
    .line 800
    invoke-virtual {p0, p1, v0}, Lhpg;->b(Lhvq;Lrco;)V

    .line 801
    .line 802
    .line 803
    return-void

    .line 804
    :pswitch_a
    move-object p1, v7

    .line 805
    check-cast p1, Lojj;

    .line 806
    .line 807
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 808
    .line 809
    invoke-static {p1, v0}, Lpck;->f(Lojj;Ljava/lang/Object;)Lpck;

    .line 810
    .line 811
    .line 812
    move-result-object p1

    .line 813
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 814
    .line 815
    check-cast p0, Lpcj;

    .line 816
    .line 817
    invoke-virtual {p0, p1}, Lpcj;->a(Lpck;)Z

    .line 818
    .line 819
    .line 820
    return-void

    .line 821
    :pswitch_b
    move-object p1, v7

    .line 822
    check-cast p1, Lhlg;

    .line 823
    .line 824
    invoke-interface {p1}, Lhlg;->t()V

    .line 825
    .line 826
    .line 827
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 828
    .line 829
    check-cast v0, Ljava/lang/String;

    .line 830
    .line 831
    invoke-interface {p1, v0, v6}, Lhlg;->w(Ljava/lang/String;Z)V

    .line 832
    .line 833
    .line 834
    invoke-interface {p1}, Lhlg;->g()Ljava/util/List;

    .line 835
    .line 836
    .line 837
    move-result-object p1

    .line 838
    new-instance v0, Lhmm;

    .line 839
    .line 840
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 841
    .line 842
    invoke-direct {v0, p0, p1, v6}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 843
    .line 844
    .line 845
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 846
    .line 847
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->c:Ljava/util/concurrent/ExecutorService;

    .line 848
    .line 849
    invoke-interface {p0, v0}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 850
    .line 851
    .line 852
    return-void

    .line 853
    :pswitch_c
    move-object p1, v7

    .line 854
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 855
    .line 856
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 857
    .line 858
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 859
    .line 860
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 861
    .line 862
    .line 863
    move-result-object v0

    .line 864
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 865
    .line 866
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->z:Ljava/lang/String;

    .line 867
    .line 868
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->z:Ljava/lang/String;

    .line 869
    .line 870
    invoke-virtual {p1, v5, v5, p0, v4}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->b([Ljava/lang/String;[ILjava/lang/String;Z)Z

    .line 871
    .line 872
    .line 873
    return-void

    .line 874
    :pswitch_d
    move-object p1, v7

    .line 875
    check-cast p1, Lhmg;

    .line 876
    .line 877
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 878
    .line 879
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 880
    .line 881
    check-cast v0, Ljava/lang/String;

    .line 882
    .line 883
    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 884
    .line 885
    .line 886
    move-result-object v0

    .line 887
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 888
    .line 889
    check-cast p0, Lhkw;

    .line 890
    .line 891
    iget-object v1, p0, Lhkw;->f:Lhlm;

    .line 892
    .line 893
    iget-object v2, v1, Lhlm;->a:Lbar;

    .line 894
    .line 895
    invoke-virtual {v2, v0}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 896
    .line 897
    .line 898
    move-result-object v2

    .line 899
    check-cast v2, Ljava/io/File;

    .line 900
    .line 901
    if-eqz v2, :cond_c

    .line 902
    .line 903
    sget-object v3, Lskp;->b:Lskp;

    .line 904
    .line 905
    invoke-virtual {v3, v2, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 906
    .line 907
    .line 908
    :cond_c
    iget-object v2, v1, Lhlm;->b:Lbar;

    .line 909
    .line 910
    invoke-virtual {v2, v0}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 911
    .line 912
    .line 913
    iget-object v0, v1, Lhlm;->e:Ljava/io/File;

    .line 914
    .line 915
    invoke-virtual {v1, v6, v0}, Lhlm;->c(ZLjava/io/File;)V

    .line 916
    .line 917
    .line 918
    invoke-virtual {p0, p1}, Lhkw;->f(Lhmg;)V

    .line 919
    .line 920
    .line 921
    return-void

    .line 922
    :pswitch_e
    move-object p1, v7

    .line 923
    check-cast p1, Ljava/lang/Throwable;

    .line 924
    .line 925
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 926
    .line 927
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 928
    .line 929
    check-cast p0, Lhaj;

    .line 930
    .line 931
    invoke-virtual {p0, p1, v0}, Lhaj;->b(Ljava/lang/Throwable;Ldwj;)V

    .line 932
    .line 933
    .line 934
    return-void

    .line 935
    :pswitch_f
    move-object p1, v7

    .line 936
    check-cast p1, Ljava/lang/Throwable;

    .line 937
    .line 938
    iget-object v0, p0, Lght;->a:Ljava/lang/Object;

    .line 939
    .line 940
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 941
    .line 942
    check-cast p0, Lhaj;

    .line 943
    .line 944
    invoke-virtual {p0, p1, v0}, Lhaj;->b(Ljava/lang/Throwable;Ldwj;)V

    .line 945
    .line 946
    .line 947
    return-void

    .line 948
    :pswitch_10
    move-object p1, v7

    .line 949
    check-cast p1, Ljava/lang/Void;

    .line 950
    .line 951
    iget-object p1, p0, Lght;->a:Ljava/lang/Object;

    .line 952
    .line 953
    check-cast p1, Lgsj;

    .line 954
    .line 955
    iget-object p1, p1, Lgsj;->c:Lgtb;

    .line 956
    .line 957
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 958
    .line 959
    check-cast p0, Ljava/lang/String;

    .line 960
    .line 961
    invoke-virtual {p1, p0}, Lgtb;->b(Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    return-void

    .line 965
    :pswitch_11
    iget-object p1, p0, Lght;->b:Ljava/lang/Object;

    .line 966
    .line 967
    check-cast p1, Lgqk;

    .line 968
    .line 969
    iget-object v0, p1, Lgqk;->d:Landroid/content/Context;

    .line 970
    .line 971
    check-cast v7, Lgtl;

    .line 972
    .line 973
    iget-object v8, p1, Lgqk;->u:Loki;

    .line 974
    .line 975
    invoke-virtual {v8}, Loki;->dB()Lmrd;

    .line 976
    .line 977
    .line 978
    move-result-object v9

    .line 979
    invoke-virtual {v7, v0, v9}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 980
    .line 981
    .line 982
    iget-object v0, p1, Lgqk;->v:Lnyp;

    .line 983
    .line 984
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 985
    .line 986
    check-cast p0, Lgkc;

    .line 987
    .line 988
    invoke-virtual {p0}, Lgkc;->h()Lozf;

    .line 989
    .line 990
    .line 991
    move-result-object v9

    .line 992
    invoke-virtual {v0, v9}, Lnyp;->b(Lozf;)V

    .line 993
    .line 994
    .line 995
    invoke-virtual {v7}, Lgtl;->c()Z

    .line 996
    .line 997
    .line 998
    move-result v0

    .line 999
    if-eqz v0, :cond_e

    .line 1000
    .line 1001
    iget-object v0, v7, Lgtl;->c:Landroid/view/inputmethod/EditorInfo;

    .line 1002
    .line 1003
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 1004
    .line 1005
    iget-object v9, p1, Lgqk;->k:Lrfi;

    .line 1006
    .line 1007
    invoke-virtual {v9, v0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 1008
    .line 1009
    .line 1010
    move-result v0

    .line 1011
    if-nez v0, :cond_e

    .line 1012
    .line 1013
    invoke-virtual {v7}, Lgtl;->a()Lxrj;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v0

    .line 1017
    const-string v9, ","

    .line 1018
    .line 1019
    invoke-static {v9}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v9

    .line 1023
    sget-object v10, Lgjf;->x:Lomh;

    .line 1024
    .line 1025
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v10

    .line 1029
    check-cast v10, Ljava/lang/CharSequence;

    .line 1030
    .line 1031
    invoke-virtual {v9, v10}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v9

    .line 1035
    iget v0, v0, Lxrj;->h:I

    .line 1036
    .line 1037
    invoke-static {v0}, Lxri;->b(I)Lxri;

    .line 1038
    .line 1039
    .line 1040
    move-result-object v0

    .line 1041
    if-nez v0, :cond_d

    .line 1042
    .line 1043
    sget-object v0, Lxri;->a:Lxri;

    .line 1044
    .line 1045
    :cond_d
    invoke-virtual {v0}, Lxri;->name()Ljava/lang/String;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v0

    .line 1049
    invoke-interface {v9, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1050
    .line 1051
    .line 1052
    move-result v0

    .line 1053
    if-eqz v0, :cond_e

    .line 1054
    .line 1055
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 1056
    .line 1057
    .line 1058
    move-result-object v0

    .line 1059
    if-eqz v0, :cond_e

    .line 1060
    .line 1061
    new-instance v9, Lqey;

    .line 1062
    .line 1063
    new-instance v10, Lqgp;

    .line 1064
    .line 1065
    invoke-direct {v10}, Lqgp;-><init>()V

    .line 1066
    .line 1067
    .line 1068
    invoke-virtual {v0}, Lpfx;->e()I

    .line 1069
    .line 1070
    .line 1071
    move-result v11

    .line 1072
    invoke-virtual {v10, v11}, Lqgp;->c(I)V

    .line 1073
    .line 1074
    .line 1075
    invoke-virtual {v0}, Lpfx;->j()Ljava/lang/CharSequence;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v0

    .line 1079
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 1080
    .line 1081
    .line 1082
    move-result v0

    .line 1083
    invoke-virtual {v10, v0}, Lqgp;->b(I)V

    .line 1084
    .line 1085
    .line 1086
    invoke-virtual {v10, v1}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 1087
    .line 1088
    .line 1089
    invoke-virtual {v10}, Lqgp;->a()Lqgq;

    .line 1090
    .line 1091
    .line 1092
    move-result-object v0

    .line 1093
    const v1, 0x7fffffff

    .line 1094
    .line 1095
    .line 1096
    const/16 v10, -0x279d

    .line 1097
    .line 1098
    invoke-direct {v9, v10, v5, v0, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 1099
    .line 1100
    .line 1101
    invoke-static {v9}, Lojj;->d(Lqey;)Lojj;

    .line 1102
    .line 1103
    .line 1104
    move-result-object v0

    .line 1105
    invoke-virtual {v8, v0}, Loki;->O(Lojj;)V

    .line 1106
    .line 1107
    .line 1108
    :cond_e
    sget-object v0, Lxqp;->a:Lxqp;

    .line 1109
    .line 1110
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v0

    .line 1114
    invoke-virtual {v0}, Laawz;->O()V

    .line 1115
    .line 1116
    .line 1117
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1118
    .line 1119
    check-cast v1, Lxqp;

    .line 1120
    .line 1121
    iput v2, v1, Lxqp;->c:I

    .line 1122
    .line 1123
    iget v2, v1, Lxqp;->b:I

    .line 1124
    .line 1125
    or-int/2addr v2, v4

    .line 1126
    iput v2, v1, Lxqp;->b:I

    .line 1127
    .line 1128
    sget-object v1, Lxqo;->p:Lxqo;

    .line 1129
    .line 1130
    invoke-virtual {v0}, Laawz;->O()V

    .line 1131
    .line 1132
    .line 1133
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1134
    .line 1135
    check-cast v2, Lxqp;

    .line 1136
    .line 1137
    iget v1, v1, Lxqo;->w:I

    .line 1138
    .line 1139
    iput v1, v2, Lxqp;->d:I

    .line 1140
    .line 1141
    iget v1, v2, Lxqp;->b:I

    .line 1142
    .line 1143
    or-int/2addr v1, v3

    .line 1144
    iput v1, v2, Lxqp;->b:I

    .line 1145
    .line 1146
    invoke-virtual {p0}, Lgkc;->c()Lzeg;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v1

    .line 1150
    invoke-static {v1}, Lgyo;->c(Lzeg;)I

    .line 1151
    .line 1152
    .line 1153
    move-result v1

    .line 1154
    invoke-virtual {v0}, Laawz;->O()V

    .line 1155
    .line 1156
    .line 1157
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1158
    .line 1159
    check-cast v2, Lxqp;

    .line 1160
    .line 1161
    add-int/lit8 v1, v1, -0x1

    .line 1162
    .line 1163
    iput v1, v2, Lxqp;->n:I

    .line 1164
    .line 1165
    iget v1, v2, Lxqp;->b:I

    .line 1166
    .line 1167
    or-int/lit16 v1, v1, 0x1000

    .line 1168
    .line 1169
    iput v1, v2, Lxqp;->b:I

    .line 1170
    .line 1171
    invoke-virtual {v7}, Lgtl;->a()Lxrj;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v1

    .line 1175
    invoke-virtual {v0}, Laawz;->O()V

    .line 1176
    .line 1177
    .line 1178
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1179
    .line 1180
    check-cast v2, Lxqp;

    .line 1181
    .line 1182
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1183
    .line 1184
    .line 1185
    iput-object v1, v2, Lxqp;->i:Lxrj;

    .line 1186
    .line 1187
    iget v1, v2, Lxqp;->b:I

    .line 1188
    .line 1189
    or-int/lit16 v1, v1, 0x80

    .line 1190
    .line 1191
    iput v1, v2, Lxqp;->b:I

    .line 1192
    .line 1193
    invoke-virtual {p0}, Lgkc;->c()Lzeg;

    .line 1194
    .line 1195
    .line 1196
    move-result-object p0

    .line 1197
    iget p0, p0, Lzeg;->d:I

    .line 1198
    .line 1199
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 1200
    .line 1201
    .line 1202
    move-result-object p0

    .line 1203
    if-nez p0, :cond_f

    .line 1204
    .line 1205
    sget-object p0, Lzdq;->a:Lzdq;

    .line 1206
    .line 1207
    :cond_f
    sget-object v1, Lzdq;->z:Lzdq;

    .line 1208
    .line 1209
    if-ne p0, v1, :cond_10

    .line 1210
    .line 1211
    sget-object p0, Lxql;->a:Lxql;

    .line 1212
    .line 1213
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 1214
    .line 1215
    .line 1216
    move-result-object p0

    .line 1217
    sget-object v1, Lxqk;->r:Lxqk;

    .line 1218
    .line 1219
    invoke-virtual {p0}, Laawz;->O()V

    .line 1220
    .line 1221
    .line 1222
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 1223
    .line 1224
    check-cast v2, Lxql;

    .line 1225
    .line 1226
    iget v1, v1, Lxqk;->t:I

    .line 1227
    .line 1228
    iput v1, v2, Lxql;->f:I

    .line 1229
    .line 1230
    iget v1, v2, Lxql;->b:I

    .line 1231
    .line 1232
    or-int/lit8 v1, v1, 0x8

    .line 1233
    .line 1234
    iput v1, v2, Lxql;->b:I

    .line 1235
    .line 1236
    invoke-virtual {v0}, Laawz;->O()V

    .line 1237
    .line 1238
    .line 1239
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1240
    .line 1241
    check-cast v1, Lxqp;

    .line 1242
    .line 1243
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 1244
    .line 1245
    .line 1246
    move-result-object p0

    .line 1247
    check-cast p0, Lxql;

    .line 1248
    .line 1249
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1250
    .line 1251
    .line 1252
    iput-object p0, v1, Lxqp;->f:Lxql;

    .line 1253
    .line 1254
    iget p0, v1, Lxqp;->b:I

    .line 1255
    .line 1256
    or-int/lit8 p0, p0, 0x8

    .line 1257
    .line 1258
    iput p0, v1, Lxqp;->b:I

    .line 1259
    .line 1260
    :cond_10
    iget-object p0, p1, Lgqk;->c:Lqhw;

    .line 1261
    .line 1262
    sget-object p1, Lgyn;->y:Lgyn;

    .line 1263
    .line 1264
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v0

    .line 1268
    new-array v1, v3, [Ljava/lang/Object;

    .line 1269
    .line 1270
    aput-object v0, v1, v6

    .line 1271
    .line 1272
    aput-object v7, v1, v4

    .line 1273
    .line 1274
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1275
    .line 1276
    .line 1277
    return-void

    .line 1278
    :pswitch_12
    move-object p1, v7

    .line 1279
    check-cast p1, Ljava/lang/Boolean;

    .line 1280
    .line 1281
    iget-object v0, p0, Lght;->b:Ljava/lang/Object;

    .line 1282
    .line 1283
    move-object v1, v0

    .line 1284
    check-cast v1, Lfgp;

    .line 1285
    .line 1286
    iget-boolean v3, v1, Lfgp;->I:Z

    .line 1287
    .line 1288
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1289
    .line 1290
    .line 1291
    move-result v4

    .line 1292
    if-eq v3, v4, :cond_13

    .line 1293
    .line 1294
    iget-object p0, p0, Lght;->a:Ljava/lang/Object;

    .line 1295
    .line 1296
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1297
    .line 1298
    .line 1299
    move-result v3

    .line 1300
    iput-boolean v3, v1, Lfgp;->I:Z

    .line 1301
    .line 1302
    if-eqz v3, :cond_11

    .line 1303
    .line 1304
    iget-object v3, v1, Lfgp;->k:Lqhw;

    .line 1305
    .line 1306
    sget-object v4, Lfhh;->c:Lfhh;

    .line 1307
    .line 1308
    new-array v5, v6, [Ljava/lang/Object;

    .line 1309
    .line 1310
    invoke-interface {v3, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1311
    .line 1312
    .line 1313
    iget-object v3, v1, Lfgp;->E:Ljava/lang/Runnable;

    .line 1314
    .line 1315
    sget-object v4, Lfgp;->b:Lomh;

    .line 1316
    .line 1317
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v4

    .line 1321
    check-cast v4, Ljava/lang/Long;

    .line 1322
    .line 1323
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 1324
    .line 1325
    .line 1326
    move-result-wide v4

    .line 1327
    move-object v6, p0

    .line 1328
    check-cast v6, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 1329
    .line 1330
    invoke-virtual {v6, v3, v4, v5}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 1331
    .line 1332
    .line 1333
    if-eqz p0, :cond_12

    .line 1334
    .line 1335
    const/16 p0, 0x64

    .line 1336
    .line 1337
    invoke-virtual {v6, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d(I)V

    .line 1338
    .line 1339
    .line 1340
    goto :goto_9

    .line 1341
    :cond_11
    iget-object v3, v1, Lfgp;->k:Lqhw;

    .line 1342
    .line 1343
    sget-object v4, Lfhh;->d:Lfhh;

    .line 1344
    .line 1345
    new-array v5, v6, [Ljava/lang/Object;

    .line 1346
    .line 1347
    invoke-interface {v3, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1348
    .line 1349
    .line 1350
    iget-object v3, v1, Lfgp;->E:Ljava/lang/Runnable;

    .line 1351
    .line 1352
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 1353
    .line 1354
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 1355
    .line 1356
    .line 1357
    invoke-virtual {v1}, Lfgp;->f()V

    .line 1358
    .line 1359
    .line 1360
    invoke-virtual {v1}, Lfgp;->u()V

    .line 1361
    .line 1362
    .line 1363
    :cond_12
    :goto_9
    sget-object p0, Lnqi;->a:Lnqi;

    .line 1364
    .line 1365
    new-instance v3, Lffl;

    .line 1366
    .line 1367
    invoke-direct {v3, v0, v2}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 1368
    .line 1369
    .line 1370
    invoke-interface {p0, v3}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 1371
    .line 1372
    .line 1373
    :cond_13
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1374
    .line 1375
    .line 1376
    move-result p0

    .line 1377
    if-eqz p0, :cond_15

    .line 1378
    .line 1379
    invoke-virtual {v1}, Lfgp;->v()V

    .line 1380
    .line 1381
    .line 1382
    goto :goto_a

    .line 1383
    :pswitch_13
    move-object p1, v7

    .line 1384
    check-cast p1, Loyr;

    .line 1385
    .line 1386
    iget-object p1, p0, Lght;->a:Ljava/lang/Object;

    .line 1387
    .line 1388
    check-cast p1, Lghv;

    .line 1389
    .line 1390
    iget-object v0, p1, Lghv;->l:Lnrb;

    .line 1391
    .line 1392
    iget-object p0, p0, Lght;->b:Ljava/lang/Object;

    .line 1393
    .line 1394
    if-ne v0, p0, :cond_14

    .line 1395
    .line 1396
    check-cast p0, Lnrb;

    .line 1397
    .line 1398
    invoke-virtual {p0}, Lnrb;->b()V

    .line 1399
    .line 1400
    .line 1401
    iput-object v5, p1, Lghv;->l:Lnrb;

    .line 1402
    .line 1403
    :cond_14
    iput-boolean v6, p1, Lghv;->h:Z

    .line 1404
    .line 1405
    invoke-virtual {p1}, Lghv;->t()V

    .line 1406
    .line 1407
    .line 1408
    :cond_15
    :goto_a
    return-void

    .line 1409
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
    iget v0, p0, Lght;->$cid:I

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
