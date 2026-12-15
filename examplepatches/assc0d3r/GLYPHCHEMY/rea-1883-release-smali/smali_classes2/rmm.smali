.class public final synthetic Lrmm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Landroid/view/View;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lrhw;Landroid/view/View;Landroid/widget/TextView;I)V
    .locals 0

    .line 1
    iput p4, p0, Lrmm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrmm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lrmm;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lrmm;->a:Landroid/view/View;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lrmo;Landroid/view/View;Landroid/content/Context;I)V
    .locals 0

    .line 13
    iput p4, p0, Lrmm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrmm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrmm;->a:Landroid/view/View;

    iput-object p3, p0, Lrmm;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lrmm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "remoteSurfaceViewHolder"

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    check-cast p1, Ltqv;

    .line 10
    .line 11
    check-cast p2, Ljava/lang/Integer;

    .line 12
    .line 13
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iget-object p2, p0, Lrmm;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p2, Lrhw;

    .line 22
    .line 23
    iget-object v0, p2, Lrhw;->g:Lacjv;

    .line 24
    .line 25
    invoke-virtual {v0}, Lacjv;->M()Landroid/view/inputmethod/EditorInfo;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    iget-object v1, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 32
    .line 33
    :cond_0
    invoke-static {v1}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-nez v1, :cond_1

    .line 38
    .line 39
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v0, Lojv;

    .line 42
    .line 43
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lrmb;->b(Landroid/content/Context;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-nez v0, :cond_1

    .line 52
    .line 53
    invoke-virtual {p2}, Lrhw;->a()V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    iget-object p2, p0, Lrmm;->c:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p2, Landroid/view/View;

    .line 60
    .line 61
    const v0, 0x7f0b038d

    .line 62
    .line 63
    .line 64
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Landroid/widget/FrameLayout;

    .line 69
    .line 70
    const v1, 0x7f0b291b

    .line 71
    .line 72
    .line 73
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    check-cast v1, Landroid/widget/FrameLayout;

    .line 78
    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    iget-object p0, p0, Lrmm;->a:Landroid/view/View;

    .line 82
    .line 83
    if-eqz p0, :cond_3

    .line 84
    .line 85
    if-eqz v1, :cond_3

    .line 86
    .line 87
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    invoke-virtual {p2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    const-string v2, "com.google.android.as.oss"

    .line 96
    .line 97
    invoke-static {p2, v2}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 98
    .line 99
    .line 100
    move-result-wide v4

    .line 101
    sget-object p2, Lrme;->f:Lomh;

    .line 102
    .line 103
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p2

    .line 107
    check-cast p2, Ljava/lang/Number;

    .line 108
    .line 109
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 110
    .line 111
    .line 112
    move-result-wide v6

    .line 113
    cmp-long p2, v4, v6

    .line 114
    .line 115
    if-gez p2, :cond_2

    .line 116
    .line 117
    const/16 p2, 0x8

    .line 118
    .line 119
    invoke-virtual {v0, p2}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 120
    .line 121
    .line 122
    check-cast p0, Landroid/widget/TextView;

    .line 123
    .line 124
    invoke-virtual {p0, p2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 125
    .line 126
    .line 127
    :cond_2
    invoke-virtual {v1}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v1, v3}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v1, p1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p1, v3}, Ltqv;->setVisibility(I)V

    .line 137
    .line 138
    .line 139
    :cond_3
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 140
    .line 141
    return-object p0

    .line 142
    :cond_4
    check-cast p1, Ltqv;

    .line 143
    .line 144
    check-cast p2, Ljava/lang/Integer;

    .line 145
    .line 146
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 147
    .line 148
    .line 149
    move-result p2

    .line 150
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    iget-object v0, p0, Lrmm;->b:Ljava/lang/Object;

    .line 154
    .line 155
    move-object v2, v0

    .line 156
    check-cast v2, Lrmo;

    .line 157
    .line 158
    iget-object v4, v2, Lrmo;->b:Lrmn;

    .line 159
    .line 160
    invoke-interface {v4}, Lrmn;->k()Z

    .line 161
    .line 162
    .line 163
    move-result v5

    .line 164
    if-eqz v5, :cond_f

    .line 165
    .line 166
    invoke-interface {v4}, Lrmn;->m()I

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    const/4 v6, 0x2

    .line 171
    if-ne v5, v6, :cond_f

    .line 172
    .line 173
    iget-object v5, v2, Lrmo;->g:Landroid/view/View;

    .line 174
    .line 175
    if-eqz v5, :cond_f

    .line 176
    .line 177
    iget-object v7, p0, Lrmm;->a:Landroid/view/View;

    .line 178
    .line 179
    invoke-static {v5, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v5

    .line 183
    if-eqz v5, :cond_f

    .line 184
    .line 185
    const/4 v5, 0x5

    .line 186
    const/4 v7, 0x1

    .line 187
    if-eq p2, v7, :cond_5

    .line 188
    .line 189
    if-eq p2, v5, :cond_5

    .line 190
    .line 191
    if-eq p2, v6, :cond_10

    .line 192
    .line 193
    sget-object p0, Lrmo;->a:Lxhg;

    .line 194
    .line 195
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    const/16 p1, 0x27c

    .line 200
    .line 201
    const-string v0, "RemoteAccessPointHelper.kt"

    .line 202
    .line 203
    const-string v1, "com/google/android/libraries/inputmethod/supericon/impl/RemoteAccessPointHelper"

    .line 204
    .line 205
    const-string v2, "createRemoteSurfaceViewHolderConsumer$<anonymous>"

    .line 206
    .line 207
    invoke-interface {p0, v1, v2, p1, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    check-cast p0, Lxhd;

    .line 212
    .line 213
    const-string p1, "Unknown uiType: %d"

    .line 214
    .line 215
    invoke-interface {p0, p1, p2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 216
    .line 217
    .line 218
    goto/16 :goto_5

    .line 219
    .line 220
    :cond_5
    invoke-interface {v4}, Lrmn;->a()Landroid/view/inputmethod/EditorInfo;

    .line 221
    .line 222
    .line 223
    move-result-object p2

    .line 224
    if-eqz p2, :cond_6

    .line 225
    .line 226
    iget-object v1, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 227
    .line 228
    :cond_6
    invoke-static {v1}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 229
    .line 230
    .line 231
    move-result p2

    .line 232
    if-nez p2, :cond_7

    .line 233
    .line 234
    invoke-interface {v4}, Lrmn;->l()Z

    .line 235
    .line 236
    .line 237
    move-result p2

    .line 238
    if-nez p2, :cond_7

    .line 239
    .line 240
    invoke-virtual {v2}, Lrmo;->g()V

    .line 241
    .line 242
    .line 243
    goto/16 :goto_5

    .line 244
    .line 245
    :cond_7
    iget-object p0, p0, Lrmm;->c:Ljava/lang/Object;

    .line 246
    .line 247
    iget-object p2, v2, Lrmo;->d:Lacxs;

    .line 248
    .line 249
    iget-object v1, v2, Lrmo;->c:Lmvg;

    .line 250
    .line 251
    invoke-interface {p2, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    invoke-virtual {v1}, Lmvg;->ordinal()I

    .line 256
    .line 257
    .line 258
    move-result p2

    .line 259
    const v4, 0x7f0e07aa

    .line 260
    .line 261
    .line 262
    const v6, 0x7f0e07ab

    .line 263
    .line 264
    .line 265
    const v8, 0x7f0e07a9

    .line 266
    .line 267
    .line 268
    if-eqz p2, :cond_a

    .line 269
    .line 270
    if-eq p2, v7, :cond_9

    .line 271
    .line 272
    if-eq p2, v5, :cond_8

    .line 273
    .line 274
    sget-object p2, Lmvg;->c:Lmvg;

    .line 275
    .line 276
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 277
    .line 278
    .line 279
    move-result-object v9

    .line 280
    new-instance v10, Lactk;

    .line 281
    .line 282
    invoke-direct {v10, p2, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    invoke-static {v10}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 286
    .line 287
    .line 288
    move-result-object p2

    .line 289
    goto :goto_1

    .line 290
    :cond_8
    sget-object p2, Lmvg;->f:Lmvg;

    .line 291
    .line 292
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 293
    .line 294
    .line 295
    move-result-object v9

    .line 296
    new-instance v10, Lactk;

    .line 297
    .line 298
    invoke-direct {v10, p2, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    invoke-static {v10}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 302
    .line 303
    .line 304
    move-result-object p2

    .line 305
    goto :goto_1

    .line 306
    :cond_9
    sget-object p2, Lmvg;->b:Lmvg;

    .line 307
    .line 308
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 309
    .line 310
    .line 311
    move-result-object v9

    .line 312
    new-instance v10, Lactk;

    .line 313
    .line 314
    invoke-direct {v10, p2, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    invoke-static {v10}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 318
    .line 319
    .line 320
    move-result-object p2

    .line 321
    goto :goto_1

    .line 322
    :cond_a
    sget-object p2, Lmvg;->a:Lmvg;

    .line 323
    .line 324
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 325
    .line 326
    .line 327
    move-result-object v9

    .line 328
    new-instance v10, Lactk;

    .line 329
    .line 330
    invoke-direct {v10, p2, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 331
    .line 332
    .line 333
    invoke-static {v10}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 334
    .line 335
    .line 336
    move-result-object p2

    .line 337
    :goto_1
    check-cast p0, Lmuy;

    .line 338
    .line 339
    const-string v9, "holder_specific_layout"

    .line 340
    .line 341
    invoke-virtual {p0, v9, p2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    invoke-virtual {v1}, Lmvg;->ordinal()I

    .line 345
    .line 346
    .line 347
    move-result p2

    .line 348
    if-eqz p2, :cond_c

    .line 349
    .line 350
    if-eq p2, v7, :cond_b

    .line 351
    .line 352
    if-eq p2, v5, :cond_d

    .line 353
    .line 354
    goto :goto_2

    .line 355
    :cond_b
    move v4, v6

    .line 356
    goto :goto_3

    .line 357
    :cond_c
    :goto_2
    move v4, v8

    .line 358
    :cond_d
    :goto_3
    const-string p2, "layout"

    .line 359
    .line 360
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 361
    .line 362
    .line 363
    move-result-object v4

    .line 364
    invoke-virtual {p0, p2, v4}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 365
    .line 366
    .line 367
    new-instance p2, Lrmi;

    .line 368
    .line 369
    invoke-direct {p2, v2, p1}, Lrmi;-><init>(Lrmo;Ltqv;)V

    .line 370
    .line 371
    .line 372
    iput-object p2, p0, Lmuy;->g:Lmvb;

    .line 373
    .line 374
    new-instance p2, Lrmj;

    .line 375
    .line 376
    invoke-direct {p2, v2, p1}, Lrmj;-><init>(Lrmo;Ltqv;)V

    .line 377
    .line 378
    .line 379
    iput-object p2, p0, Lmuy;->h:Lmva;

    .line 380
    .line 381
    new-instance p1, Lhuq;

    .line 382
    .line 383
    const/4 p2, 0x6

    .line 384
    invoke-direct {p1, v0, p2}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 385
    .line 386
    .line 387
    iput-object p1, p0, Lmuy;->i:Lmvc;

    .line 388
    .line 389
    new-instance p1, Lhur;

    .line 390
    .line 391
    const/4 p2, 0x4

    .line 392
    invoke-direct {p1, v0, p2}, Lhur;-><init>(Ljava/lang/Object;I)V

    .line 393
    .line 394
    .line 395
    iput-object p1, p0, Lmuy;->j:Lmuz;

    .line 396
    .line 397
    invoke-virtual {p0}, Lmuy;->a()Lmvd;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    sget-object p1, Lmvg;->f:Lmvg;

    .line 402
    .line 403
    if-ne v1, p1, :cond_e

    .line 404
    .line 405
    const p1, 0x7f0b04fd

    .line 406
    .line 407
    .line 408
    invoke-static {p1, p0}, Lmvp;->d(ILmvd;)V

    .line 409
    .line 410
    .line 411
    goto :goto_4

    .line 412
    :cond_e
    invoke-static {v3, p0}, Lmvp;->a(ILmvd;)V

    .line 413
    .line 414
    .line 415
    :goto_4
    iput-boolean v7, v2, Lrmo;->f:Z

    .line 416
    .line 417
    goto :goto_5

    .line 418
    :cond_f
    invoke-virtual {v2}, Lrmo;->g()V

    .line 419
    .line 420
    .line 421
    :cond_10
    :goto_5
    sget-object p0, Lactx;->a:Lactx;

    .line 422
    .line 423
    return-object p0
.end method
