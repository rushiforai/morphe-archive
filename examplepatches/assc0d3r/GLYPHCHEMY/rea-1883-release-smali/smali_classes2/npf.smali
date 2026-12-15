.class public final Lnpf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;I)V
    .locals 0

    .line 12
    iput p2, p0, Lnpf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnpf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ljzx;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnpf;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnpf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 15

    .line 1
    iget v1, p0, Lnpf;->$cid:I

    .line 2
    .line 3
    if-eqz v1, :cond_8

    .line 4
    .line 5
    iget-object v1, p0, Lnpf;->a:Ljava/lang/Object;

    .line 6
    .line 7
    move-object v2, v1

    .line 8
    check-cast v2, Lojv;

    .line 9
    .line 10
    invoke-virtual {v2}, Lojv;->ag()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    const-string v4, "SplitPromptModule.java"

    .line 15
    .line 16
    const-string v5, "com/google/android/apps/inputmethod/libs/splitprompt/SplitPromptModule"

    .line 17
    .line 18
    const/4 v6, 0x1

    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    sget-object v3, Ljzx;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lxhd;

    .line 28
    .line 29
    const-string v7, "getCrossTapperType"

    .line 30
    .line 31
    const/16 v8, 0xcc

    .line 32
    .line 33
    invoke-interface {v3, v5, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lxhd;

    .line 38
    .line 39
    const-string v7, "Cannot show tooltip due to null keyboardContext"

    .line 40
    .line 41
    invoke-interface {v3, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    const-class v7, Lsjz;

    .line 50
    .line 51
    invoke-virtual {v3, v7}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lsjz;

    .line 56
    .line 57
    if-eqz v3, :cond_2

    .line 58
    .line 59
    sget-object v7, Lsji;->b:Lsji;

    .line 60
    .line 61
    const-class v8, Lsiv;

    .line 62
    .line 63
    invoke-interface {v3, v7, v8}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    check-cast v3, Lsiv;

    .line 68
    .line 69
    if-eqz v3, :cond_2

    .line 70
    .line 71
    iget-object v3, v3, Lsiv;->b:Lsil;

    .line 72
    .line 73
    if-nez v3, :cond_1

    .line 74
    .line 75
    sget-object v3, Lsil;->a:Lsil;

    .line 76
    .line 77
    :cond_1
    iget v7, v3, Lsil;->b:I

    .line 78
    .line 79
    and-int/2addr v7, v6

    .line 80
    if-eqz v7, :cond_2

    .line 81
    .line 82
    iget v3, v3, Lsil;->c:I

    .line 83
    .line 84
    invoke-static {v3}, La;->at(I)I

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-nez v3, :cond_3

    .line 89
    .line 90
    :cond_2
    :goto_0
    move v3, v6

    .line 91
    :cond_3
    invoke-virtual {v2}, Lojv;->af()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    const/4 v8, 0x2

    .line 96
    if-eq v3, v8, :cond_7

    .line 97
    .line 98
    invoke-static {v7}, Ljzy;->a(Landroid/content/Context;)I

    .line 99
    .line 100
    .line 101
    move-result v9

    .line 102
    const/4 v10, 0x3

    .line 103
    if-lt v9, v10, :cond_4

    .line 104
    .line 105
    invoke-static {v7}, Ljzy;->c(Landroid/content/Context;)Z

    .line 106
    .line 107
    .line 108
    move-result v9

    .line 109
    if-eqz v9, :cond_7

    .line 110
    .line 111
    :cond_4
    invoke-virtual {v2}, Lojv;->af()Landroid/content/Context;

    .line 112
    .line 113
    .line 114
    move-result-object v7

    .line 115
    invoke-static {v7}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 116
    .line 117
    .line 118
    move-result-object v9

    .line 119
    const v11, 0x7f140a96

    .line 120
    .line 121
    .line 122
    const/4 v12, 0x0

    .line 123
    invoke-virtual {v9, v11, v12}, Lcgm;->x(IZ)Z

    .line 124
    .line 125
    .line 126
    move-result v9

    .line 127
    if-eqz v9, :cond_9

    .line 128
    .line 129
    if-ne v3, v10, :cond_9

    .line 130
    .line 131
    iget-object v3, v2, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 132
    .line 133
    if-nez v3, :cond_5

    .line 134
    .line 135
    sget-object v0, Ljzx;->a:Lxhg;

    .line 136
    .line 137
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    check-cast v0, Lxhd;

    .line 142
    .line 143
    const-string v1, "canShowTooltip"

    .line 144
    .line 145
    const/16 v2, 0xbe

    .line 146
    .line 147
    invoke-interface {v0, v5, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    check-cast v0, Lxhd;

    .line 152
    .line 153
    const-string v1, "Cannot show tooltip due to null editorInfo"

    .line 154
    .line 155
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    return-void

    .line 159
    :cond_5
    invoke-static {v3}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 160
    .line 161
    .line 162
    move-result v9

    .line 163
    if-nez v9, :cond_9

    .line 164
    .line 165
    invoke-static {v3}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 166
    .line 167
    .line 168
    move-result v9

    .line 169
    if-nez v9, :cond_9

    .line 170
    .line 171
    invoke-static {v3}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 172
    .line 173
    .line 174
    move-result v9

    .line 175
    if-nez v9, :cond_9

    .line 176
    .line 177
    invoke-static {v3}, Lodi;->S(Landroid/view/inputmethod/EditorInfo;)Z

    .line 178
    .line 179
    .line 180
    move-result v3

    .line 181
    if-nez v3, :cond_9

    .line 182
    .line 183
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 184
    .line 185
    .line 186
    move-result-object v3

    .line 187
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 188
    .line 189
    .line 190
    move-result-wide v13

    .line 191
    invoke-static {v7}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 192
    .line 193
    .line 194
    move-result-object v3

    .line 195
    const-string v9, "last_split_banner_display_timestamp"

    .line 196
    .line 197
    move-wide/from16 p2, v13

    .line 198
    .line 199
    const-wide/16 v12, 0x0

    .line 200
    .line 201
    invoke-virtual {v3, v9, v12, v13}, Lcgm;->c(Ljava/lang/String;J)J

    .line 202
    .line 203
    .line 204
    move-result-wide v11

    .line 205
    sub-long v13, p2, v11

    .line 206
    .line 207
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 208
    .line 209
    .line 210
    move-result-object v3

    .line 211
    sget-object v9, Ljzy;->a:Lj$/time/Duration;

    .line 212
    .line 213
    invoke-virtual {v3, v9}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 214
    .line 215
    .line 216
    move-result v3

    .line 217
    if-ltz v3, :cond_9

    .line 218
    .line 219
    invoke-static {v7}, Ljzy;->a(Landroid/content/Context;)I

    .line 220
    .line 221
    .line 222
    move-result v3

    .line 223
    if-ge v3, v10, :cond_9

    .line 224
    .line 225
    invoke-virtual {v2}, Lojv;->aj()Loki;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    invoke-virtual {v3}, Loki;->dB()Lmrd;

    .line 230
    .line 231
    .line 232
    move-result-object v3

    .line 233
    invoke-interface {v3}, Lmrd;->t()Z

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    if-nez v3, :cond_6

    .line 238
    .line 239
    invoke-virtual {v2}, Lojv;->ag()Landroid/content/Context;

    .line 240
    .line 241
    .line 242
    move-result-object v3

    .line 243
    new-instance v4, Ljzr;

    .line 244
    .line 245
    invoke-virtual {v2}, Lojv;->aj()Loki;

    .line 246
    .line 247
    .line 248
    move-result-object v5

    .line 249
    invoke-virtual {v5}, Loki;->k()Landroid/view/View;

    .line 250
    .line 251
    .line 252
    move-result-object v5

    .line 253
    invoke-direct {v4, v5}, Ljzr;-><init>(Landroid/view/View;)V

    .line 254
    .line 255
    .line 256
    iget-object v5, v4, Ljzr;->a:Ljava/util/List;

    .line 257
    .line 258
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 259
    .line 260
    .line 261
    move-result v5

    .line 262
    if-nez v5, :cond_9

    .line 263
    .line 264
    check-cast v1, Ljzx;

    .line 265
    .line 266
    iget-object v5, v1, Ljzx;->d:Lqhw;

    .line 267
    .line 268
    new-instance v7, Lkaa;

    .line 269
    .line 270
    invoke-direct {v7, v3, v4, v5}, Lkaa;-><init>(Landroid/content/Context;Ljzr;Lqhw;)V

    .line 271
    .line 272
    .line 273
    iput-object v7, v1, Ljzx;->c:Lkaa;

    .line 274
    .line 275
    new-instance v3, Lkai;

    .line 276
    .line 277
    invoke-direct {v3, p0, v6}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 278
    .line 279
    .line 280
    iput-object v3, v1, Ljzx;->b:Ljava/lang/Runnable;

    .line 281
    .line 282
    iget-object v0, v1, Ljzx;->c:Lkaa;

    .line 283
    .line 284
    invoke-virtual {v2}, Lojv;->aj()Loki;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    invoke-virtual {v1}, Loki;->E()Lqxf;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    new-instance v2, Lnyp;

    .line 293
    .line 294
    invoke-direct {v2, v1}, Lnyp;-><init>(Lqxf;)V

    .line 295
    .line 296
    .line 297
    invoke-static {}, Lnrp;->I()Loyq;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    const-string v3, "DUP_KEY_PREFERENCE_BANNER"

    .line 302
    .line 303
    invoke-virtual {v1, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    new-instance v3, Lffj;

    .line 307
    .line 308
    const/16 v4, 0x10

    .line 309
    .line 310
    invoke-direct {v3, v0, v4}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 311
    .line 312
    .line 313
    iput-object v3, v1, Loyq;->b:Loyy;

    .line 314
    .line 315
    sget-object v3, Lkaa;->a:Lj$/time/Duration;

    .line 316
    .line 317
    invoke-virtual {v1, v3}, Loyq;->p(Lj$/time/Duration;)V

    .line 318
    .line 319
    .line 320
    new-instance v3, Ljxh;

    .line 321
    .line 322
    const/4 v4, 0x0

    .line 323
    invoke-direct {v3, v0, v2, v8, v4}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 324
    .line 325
    .line 326
    iput-object v3, v1, Loyq;->k:Ljava/lang/Runnable;

    .line 327
    .line 328
    new-instance v3, Ljle;

    .line 329
    .line 330
    const/16 v5, 0xc

    .line 331
    .line 332
    invoke-direct {v3, v0, v2, v5, v4}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 333
    .line 334
    .line 335
    iput-object v3, v1, Loyq;->j:Ljava/util/function/Consumer;

    .line 336
    .line 337
    iget-object v0, v0, Lkaa;->b:Landroid/content/Context;

    .line 338
    .line 339
    const v2, 0x7f140d94

    .line 340
    .line 341
    .line 342
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    invoke-virtual {v1, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    invoke-static {v0}, Loyi;->a(Loyz;)V

    .line 354
    .line 355
    .line 356
    goto :goto_1

    .line 357
    :cond_6
    sget-object v0, Ljzx;->a:Lxhg;

    .line 358
    .line 359
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    check-cast v0, Lxhd;

    .line 364
    .line 365
    const-string v2, "isScreenReaderActive"

    .line 366
    .line 367
    const/16 v3, 0xe7

    .line 368
    .line 369
    invoke-interface {v0, v5, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    check-cast v0, Lxhd;

    .line 374
    .line 375
    const-string v2, "Cannot show tooltip because talkback is turned on."

    .line 376
    .line 377
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    check-cast v1, Ljzx;

    .line 381
    .line 382
    iget-object v0, v1, Ljzx;->d:Lqhw;

    .line 383
    .line 384
    sget-object v1, Ljzw;->c:Ljzw;

    .line 385
    .line 386
    const/4 v2, 0x0

    .line 387
    new-array v2, v2, [Ljava/lang/Object;

    .line 388
    .line 389
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    goto :goto_1

    .line 393
    :cond_7
    invoke-static {v7}, Ljzy;->b(Landroid/content/Context;)V

    .line 394
    .line 395
    .line 396
    goto :goto_1

    .line 397
    :cond_8
    sget-object v1, Lqgi;->a:Lqgi;

    .line 398
    .line 399
    move-object/from16 v2, p2

    .line 400
    .line 401
    if-ne v2, v1, :cond_9

    .line 402
    .line 403
    iget-object v0, p0, Lnpf;->a:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;

    .line 406
    .line 407
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 408
    .line 409
    if-eqz v0, :cond_9

    .line 410
    .line 411
    move-object/from16 v1, p3

    .line 412
    .line 413
    invoke-virtual {v0, v1}, Lnpk;->d(Landroid/view/View;)V

    .line 414
    .line 415
    .line 416
    :cond_9
    :goto_1
    return-void
.end method
