.class public final synthetic Lgjd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lgje;Lzeg;II)V
    .locals 0

    .line 1
    iput p4, p0, Lgjd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgjd;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lgjd;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Lgjd;->a:I

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lgjd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgjd;->c:Ljava/lang/Object;

    iput p2, p0, Lgjd;->a:I

    iput-object p3, p0, Lgjd;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lgjd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lgjd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    check-cast p1, Ljava/util/Set;

    .line 9
    .line 10
    iget-object v0, p0, Lgjd;->b:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_6

    .line 14
    .line 15
    iget-object v2, p0, Lgjd;->c:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v2, Lmtg;

    .line 18
    .line 19
    iget-object v3, v2, Lmtg;->d:Landroid/graphics/Rect;

    .line 20
    .line 21
    iget-object v4, v2, Lmtg;->a:Landroid/view/ViewGroup;

    .line 22
    .line 23
    invoke-virtual {v4, v3}, Landroid/view/ViewGroup;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    if-eqz v5, :cond_6

    .line 28
    .line 29
    iget p0, p0, Lgjd;->a:I

    .line 30
    .line 31
    invoke-virtual {v2, v4, p1}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 32
    .line 33
    .line 34
    iget-object p1, v2, Lmtg;->c:Landroid/graphics/Rect;

    .line 35
    .line 36
    check-cast v0, Landroid/graphics/Rect;

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 39
    .line 40
    .line 41
    iget v5, v3, Landroid/graphics/Rect;->left:I

    .line 42
    .line 43
    neg-int v5, v5

    .line 44
    iget v3, v3, Landroid/graphics/Rect;->top:I

    .line 45
    .line 46
    neg-int v3, v3

    .line 47
    invoke-virtual {p1, v5, v3}, Landroid/graphics/Rect;->offset(II)V

    .line 48
    .line 49
    .line 50
    invoke-static {p1, p0}, Lmtg;->d(Landroid/graphics/Rect;I)V

    .line 51
    .line 52
    .line 53
    iget-object v3, v2, Lmtg;->b:Landroid/view/FocusFinder;

    .line 54
    .line 55
    invoke-virtual {v3, v4, p1, p0}, Landroid/view/FocusFinder;->findNextFocusFromRect(Landroid/view/ViewGroup;Landroid/graphics/Rect;I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    if-eqz p1, :cond_1

    .line 60
    .line 61
    const/16 v3, 0x11

    .line 62
    .line 63
    if-eq p0, v3, :cond_0

    .line 64
    .line 65
    const/16 v3, 0x42

    .line 66
    .line 67
    if-ne p0, v3, :cond_1

    .line 68
    .line 69
    :cond_0
    invoke-virtual {v2, p1, v0}, Lmtg;->C(Landroid/view/View;Landroid/graphics/Rect;)Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-eqz p0, :cond_2

    .line 74
    .line 75
    :cond_1
    move-object v1, p1

    .line 76
    :cond_2
    invoke-virtual {v2}, Lmtg;->t()V

    .line 77
    .line 78
    .line 79
    return-object v1

    .line 80
    :cond_3
    move-object v1, p1

    .line 81
    check-cast v1, Lgaf;

    .line 82
    .line 83
    sget-object p1, Lgai;->c:Lomh;

    .line 84
    .line 85
    invoke-virtual {v1}, Lgaf;->h()Lycb;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    iget-object v4, p0, Lgjd;->b:Ljava/lang/Object;

    .line 94
    .line 95
    iget v2, p0, Lgjd;->a:I

    .line 96
    .line 97
    iget-object v3, p0, Lgjd;->c:Ljava/lang/Object;

    .line 98
    .line 99
    new-instance v0, Lgac;

    .line 100
    .line 101
    const/4 v5, 0x3

    .line 102
    invoke-direct/range {v0 .. v5}, Lgac;-><init>(Lgaf;ILjava/util/List;Luhx;I)V

    .line 103
    .line 104
    .line 105
    iget-object p0, v1, Lgaf;->e:Lyce;

    .line 106
    .line 107
    invoke-virtual {p1, v0, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    return-object v1

    .line 112
    :cond_4
    check-cast p1, Lhca;

    .line 113
    .line 114
    invoke-virtual {p1}, Lhca;->r()Landroid/net/Uri;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    iget-object v2, p1, Lhca;->a:Ljava/lang/String;

    .line 119
    .line 120
    iget v3, p1, Lhca;->c:I

    .line 121
    .line 122
    invoke-static {}, Lozf;->a()Loze;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    sget-object v5, Lhbv;->c:Lwrg;

    .line 127
    .line 128
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    iget v7, p1, Lhca;->d:I

    .line 133
    .line 134
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 135
    .line 136
    .line 137
    move-result-object v8

    .line 138
    const/4 v9, 0x4

    .line 139
    new-array v9, v9, [Ljava/lang/Object;

    .line 140
    .line 141
    const/4 v10, 0x0

    .line 142
    aput-object v8, v9, v10

    .line 143
    .line 144
    iget-object v8, p1, Lhca;->b:Lwyx;

    .line 145
    .line 146
    invoke-virtual {v5, v8}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    aput-object v10, v9, v1

    .line 151
    .line 152
    iget v1, p1, Lhca;->f:F

    .line 153
    .line 154
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 155
    .line 156
    .line 157
    move-result-object v10

    .line 158
    const/4 v11, 0x2

    .line 159
    aput-object v10, v9, v11

    .line 160
    .line 161
    iget v10, p1, Lhca;->e:F

    .line 162
    .line 163
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 164
    .line 165
    .line 166
    move-result-object v11

    .line 167
    const/4 v12, 0x3

    .line 168
    aput-object v11, v9, v12

    .line 169
    .line 170
    invoke-virtual {v5, v2, v6, v9}, Lwrg;->g(Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v5

    .line 174
    const-string v6, "dynamic_art_"

    .line 175
    .line 176
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v5

    .line 180
    invoke-virtual {v4, v5}, Loze;->k(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v4, v7}, Loze;->j(I)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v4, v3}, Loze;->v(I)V

    .line 187
    .line 188
    .line 189
    sget-object v5, Lhbv;->b:Lwrg;

    .line 190
    .line 191
    invoke-virtual {v5, v8}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    iput-object v5, v4, Loze;->e:Ljava/lang/String;

    .line 196
    .line 197
    sget-object v5, Lqnz;->a:Lqnz;

    .line 198
    .line 199
    iput-object v5, v4, Loze;->f:Lqnz;

    .line 200
    .line 201
    sget-object v5, Lxri;->e:Lxri;

    .line 202
    .line 203
    invoke-virtual {v4, v5}, Loze;->g(Lxri;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p1}, Lhca;->r()Landroid/net/Uri;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    invoke-virtual {v4, v5}, Loze;->l(Landroid/net/Uri;)V

    .line 211
    .line 212
    .line 213
    new-instance v5, Landroid/net/Uri$Builder;

    .line 214
    .line 215
    invoke-direct {v5}, Landroid/net/Uri$Builder;-><init>()V

    .line 216
    .line 217
    .line 218
    const-string v6, "gboard"

    .line 219
    .line 220
    invoke-virtual {v5, v6}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 221
    .line 222
    .line 223
    move-result-object v5

    .line 224
    const-string v6, "dynamic_art_authority"

    .line 225
    .line 226
    invoke-virtual {v5, v6}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    const-string v6, "animation"

    .line 231
    .line 232
    invoke-virtual {v5, v6, v2}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    invoke-static {v3}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v5

    .line 240
    const-string v6, "width"

    .line 241
    .line 242
    invoke-virtual {v2, v6, v5}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 243
    .line 244
    .line 245
    move-result-object v2

    .line 246
    invoke-static {v7}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    const-string v6, "height"

    .line 251
    .line 252
    invoke-virtual {v2, v6, v5}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-static {v10}, Ljava/lang/Float;->toString(F)Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v5

    .line 260
    const-string v6, "start_percent"

    .line 261
    .line 262
    invoke-virtual {v2, v6, v5}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    invoke-static {v1}, Ljava/lang/Float;->toString(F)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    const-string v5, "stop_percent"

    .line 271
    .line 272
    invoke-virtual {v2, v5, v1}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    invoke-virtual {v1}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    invoke-virtual {v4, v1}, Loze;->o(Landroid/net/Uri;)V

    .line 281
    .line 282
    .line 283
    const-string v1, "sticker"

    .line 284
    .line 285
    invoke-virtual {v4, v1}, Loze;->s(Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v4}, Loze;->a()Lozf;

    .line 289
    .line 290
    .line 291
    move-result-object v1

    .line 292
    iget v2, p0, Lgjd;->a:I

    .line 293
    .line 294
    const/16 v4, 0xa

    .line 295
    .line 296
    if-lt v2, v4, :cond_5

    .line 297
    .line 298
    const/16 v4, 0x200

    .line 299
    .line 300
    if-gt v2, v4, :cond_5

    .line 301
    .line 302
    new-instance v3, Lhbz;

    .line 303
    .line 304
    invoke-direct {v3, p1}, Lhbz;-><init>(Lhca;)V

    .line 305
    .line 306
    .line 307
    invoke-virtual {v3, v2}, Lhbz;->g(I)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v3, v2}, Lhbz;->c(I)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v3}, Lhbz;->a()Lhca;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    invoke-virtual {p1}, Lhca;->r()Landroid/net/Uri;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    goto :goto_0

    .line 322
    :cond_5
    sget-object p1, Lgje;->a:Lxhg;

    .line 323
    .line 324
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    check-cast p1, Lxhd;

    .line 329
    .line 330
    const/16 v2, 0x173

    .line 331
    .line 332
    const-string v4, "DynamicArtSupplier.java"

    .line 333
    .line 334
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/candidatesupplier/DynamicArtSupplier"

    .line 335
    .line 336
    const-string v6, "newDynamicArtImageCandidateData"

    .line 337
    .line 338
    invoke-interface {p1, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object p1

    .line 342
    check-cast p1, Lxhd;

    .line 343
    .line 344
    const-string v2, "The calculate keyboard height is not in the range of 0 to 512. Setting it to height: %d, width: %d"

    .line 345
    .line 346
    invoke-interface {p1, v2, v7, v3}, Lxhd;->z(Ljava/lang/String;II)V

    .line 347
    .line 348
    .line 349
    move-object p1, v0

    .line 350
    :goto_0
    iget-object v2, p0, Lgjd;->b:Ljava/lang/Object;

    .line 351
    .line 352
    iget-object p0, p0, Lgjd;->c:Ljava/lang/Object;

    .line 353
    .line 354
    invoke-static {}, Lgkc;->q()Lgkb;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    check-cast p0, Lzeg;

    .line 359
    .line 360
    invoke-virtual {v3, p0}, Lgkb;->b(Lzeg;)V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v3, v1}, Lgkb;->e(Lozf;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {v3, v0}, Lgkb;->d(Ljava/lang/Object;)V

    .line 367
    .line 368
    .line 369
    check-cast v2, Lgje;

    .line 370
    .line 371
    iget-object p0, v2, Lgje;->b:Landroid/content/Context;

    .line 372
    .line 373
    invoke-static {p0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    invoke-virtual {p0, p1}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    sget-object p1, Lowm;->a:Legb;

    .line 382
    .line 383
    invoke-virtual {p0, p1}, Ldut;->a(Legb;)Ldut;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    iget-object p1, v2, Lgje;->c:Lgkj;

    .line 388
    .line 389
    invoke-virtual {p0, p1}, Ldut;->a(Legb;)Ldut;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    invoke-virtual {v3, p0}, Lgkb;->c(Ldut;)V

    .line 394
    .line 395
    .line 396
    sget-object p0, Lgkh;->h:Lgkh;

    .line 397
    .line 398
    iput-object p0, v3, Lgkb;->b:Lgkh;

    .line 399
    .line 400
    invoke-virtual {v3}, Lgkb;->a()Lgkc;

    .line 401
    .line 402
    .line 403
    move-result-object v1

    .line 404
    :cond_6
    return-object v1
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lgjd;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method
