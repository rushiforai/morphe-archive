.class public final Ljrx;
.super Ljz;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lgru;

.field public static final c:Lgru;

.field public static final d:Lgru;


# instance fields
.field private final A:I

.field public final e:Lgrm;

.field public final f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public final g:Landroid/view/View;

.field public final h:Landroid/view/View;

.field public final i:Lreh;

.field public final j:Landroid/widget/ViewSwitcher;

.field public final k:Landroid/view/View;

.field public final l:Landroid/widget/ViewAnimator;

.field public final m:Landroid/view/View;

.field public final n:Lgsa;

.field public o:Ljava/lang/Runnable;

.field public p:I

.field public final q:Ljava/util/List;

.field public final r:Ljava/util/List;

.field public final s:Lpnq;

.field public t:Z

.field public final u:I

.field public v:Lnev;

.field public final w:Ljz;

.field public final x:Lmbk;

.field public final y:La;

.field private final z:Ljrt;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/HeaderController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljrx;->a:Lxhg;

    .line 8
    .line 9
    invoke-static {}, Lgru;->a()Lgrt;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lgrv;->e:Lgrv;

    .line 14
    .line 15
    iput-object v1, v0, Lgrt;->a:Lgrv;

    .line 16
    .line 17
    invoke-virtual {v0}, Lgrt;->a()Lgru;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Ljrx;->b:Lgru;

    .line 22
    .line 23
    invoke-static {}, Lgru;->a()Lgrt;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v1, Lgrv;->d:Lgrv;

    .line 28
    .line 29
    iput-object v1, v0, Lgrt;->a:Lgrv;

    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-virtual {v0, v1}, Lgrt;->e(Z)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0}, Lgrt;->a()Lgru;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Ljrx;->c:Lgru;

    .line 40
    .line 41
    invoke-static {}, Lgru;->a()Lgrt;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sget-object v1, Lgrv;->b:Lgrv;

    .line 46
    .line 47
    iput-object v1, v0, Lgrt;->a:Lgrv;

    .line 48
    .line 49
    invoke-virtual {v0}, Lgrt;->a()Lgru;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Ljrx;->d:Lgru;

    .line 54
    .line 55
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgxq;Ljrt;)V
    .locals 11

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ljte;->b:Ljava/lang/Runnable;

    .line 5
    .line 6
    iput-object v0, p0, Ljrx;->o:Ljava/lang/Runnable;

    .line 7
    .line 8
    const/4 v0, -0x1

    .line 9
    iput v0, p0, Ljrx;->p:I

    .line 10
    .line 11
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ljrx;->q:Ljava/util/List;

    .line 17
    .line 18
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Ljrx;->r:Ljava/util/List;

    .line 24
    .line 25
    sget-object v0, Lnev;->a:Lnev;

    .line 26
    .line 27
    iput-object v0, p0, Ljrx;->v:Lnev;

    .line 28
    .line 29
    new-instance v0, Ljrv;

    .line 30
    .line 31
    invoke-direct {v0, p0}, Ljrv;-><init>(Ljrx;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Ljrx;->y:La;

    .line 35
    .line 36
    new-instance v0, Ljrw;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Ljrw;-><init>(Ljrx;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Ljrx;->w:Ljz;

    .line 42
    .line 43
    invoke-virtual {p3}, Lgxq;->r()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    new-instance v0, Lgrm;

    .line 48
    .line 49
    const v1, 0x7f0b05d0

    .line 50
    .line 51
    .line 52
    const/4 v2, 0x0

    .line 53
    invoke-direct {v0, p3, v1, v2}, Lgrm;-><init>(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;ILgrl;)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Ljrx;->e:Lgrm;

    .line 57
    .line 58
    const v0, 0x7f0b06d5

    .line 59
    .line 60
    .line 61
    invoke-static {p3, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 66
    .line 67
    iput-object v0, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 68
    .line 69
    invoke-virtual {p3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getLayoutDirection()I

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    const v3, 0x7f0b02ba

    .line 74
    .line 75
    .line 76
    const v4, 0x7f0b02bb

    .line 77
    .line 78
    .line 79
    const/4 v5, 0x1

    .line 80
    if-ne v1, v5, :cond_0

    .line 81
    .line 82
    invoke-virtual {p3, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    goto :goto_0

    .line 87
    :cond_0
    invoke-virtual {p3, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    :goto_0
    iput-object v1, p0, Ljrx;->g:Landroid/view/View;

    .line 92
    .line 93
    invoke-virtual {p3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getLayoutDirection()I

    .line 94
    .line 95
    .line 96
    move-result v1

    .line 97
    if-ne v1, v5, :cond_1

    .line 98
    .line 99
    invoke-virtual {p3, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    goto :goto_1

    .line 104
    :cond_1
    invoke-virtual {p3, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    :goto_1
    iput-object v1, p0, Ljrx;->h:Landroid/view/View;

    .line 109
    .line 110
    const v1, 0x7f0b03b4

    .line 111
    .line 112
    .line 113
    invoke-static {p3, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Landroid/widget/ViewSwitcher;

    .line 118
    .line 119
    iput-object v1, p0, Ljrx;->j:Landroid/widget/ViewSwitcher;

    .line 120
    .line 121
    iput-object p4, p0, Ljrx;->z:Ljrt;

    .line 122
    .line 123
    iput-object p2, p0, Ljrx;->s:Lpnq;

    .line 124
    .line 125
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 126
    .line 127
    .line 128
    move-result-object p4

    .line 129
    const v1, 0x7f070726

    .line 130
    .line 131
    .line 132
    invoke-virtual {p4, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 133
    .line 134
    .line 135
    move-result p4

    .line 136
    iput p4, p0, Ljrx;->A:I

    .line 137
    .line 138
    invoke-interface {p2}, Lpnq;->ay()Z

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    const/4 v3, 0x0

    .line 143
    if-nez v1, :cond_2

    .line 144
    .line 145
    move p4, v3

    .line 146
    :cond_2
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingTop()I

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingEnd()I

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingBottom()I

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    invoke-virtual {v0, p4, v1, v4, v6}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setPaddingRelative(IIII)V

    .line 159
    .line 160
    .line 161
    const p4, 0x7f0b05e5

    .line 162
    .line 163
    .line 164
    invoke-virtual {p3, p4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 165
    .line 166
    .line 167
    move-result-object p4

    .line 168
    const v1, 0x7f0b05e6

    .line 169
    .line 170
    .line 171
    invoke-static {p3, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    check-cast v1, Landroid/support/v7/widget/RecyclerView;

    .line 176
    .line 177
    new-instance v4, Landroid/support/v7/widget/LinearLayoutManager;

    .line 178
    .line 179
    invoke-direct {v4, v3}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v1, v4}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 183
    .line 184
    .line 185
    new-instance v4, Lgsa;

    .line 186
    .line 187
    invoke-direct {v4, p1, p3, v5, v1}, Lgsa;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;ILandroid/support/v7/widget/RecyclerView;)V

    .line 188
    .line 189
    .line 190
    iput-object v4, p0, Ljrx;->n:Lgsa;

    .line 191
    .line 192
    const v1, 0x7f14043d

    .line 193
    .line 194
    .line 195
    const v5, 0x7f140d9b

    .line 196
    .line 197
    .line 198
    invoke-virtual {v4, v1, v5, p2, p4}, Lgsa;->c(IILpnq;Landroid/view/View;)V

    .line 199
    .line 200
    .line 201
    new-instance v4, Lgsa;

    .line 202
    .line 203
    const/4 p4, 0x3

    .line 204
    invoke-direct {v4, p1, p3, p4}, Lgsa;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;I)V

    .line 205
    .line 206
    .line 207
    iget-object v1, v4, Lgsa;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 208
    .line 209
    const v10, 0x7f0b01d7

    .line 210
    .line 211
    .line 212
    invoke-virtual {v1, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 213
    .line 214
    .line 215
    move-result-object v8

    .line 216
    sget-object v9, Lwpr;->a:Lwpr;

    .line 217
    .line 218
    const v5, 0x7f14043d

    .line 219
    .line 220
    .line 221
    const v6, 0x7f140d9b

    .line 222
    .line 223
    .line 224
    move-object v7, p2

    .line 225
    invoke-virtual/range {v4 .. v9}, Lgsa;->g(IILpnq;Landroid/view/View;Lwrk;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {p3, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 229
    .line 230
    .line 231
    move-result-object p2

    .line 232
    iput-object p2, p0, Ljrx;->k:Landroid/view/View;

    .line 233
    .line 234
    const p2, 0x7f0b03b3

    .line 235
    .line 236
    .line 237
    invoke-static {p3, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 238
    .line 239
    .line 240
    move-result-object p2

    .line 241
    check-cast p2, Landroid/widget/ViewAnimator;

    .line 242
    .line 243
    iput-object p2, p0, Ljrx;->l:Landroid/widget/ViewAnimator;

    .line 244
    .line 245
    const v1, 0x7f0b28fb

    .line 246
    .line 247
    .line 248
    invoke-virtual {p2, v1}, Landroid/widget/ViewAnimator;->findViewById(I)Landroid/view/View;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    iput-object v1, p0, Ljrx;->m:Landroid/view/View;

    .line 253
    .line 254
    new-instance v1, Lmbk;

    .line 255
    .line 256
    invoke-interface {v7}, Lpnq;->E()Lqxf;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    invoke-interface {v7}, Lpnq;->dB()Lmrd;

    .line 261
    .line 262
    .line 263
    move-result-object v5

    .line 264
    const v6, 0x7f0b075f

    .line 265
    .line 266
    .line 267
    invoke-static {p3, v6}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 268
    .line 269
    .line 270
    move-result-object p3

    .line 271
    invoke-direct {v1, v4, v5, p3}, Lmbk;-><init>(Lqxf;Lmrd;Landroid/view/View;)V

    .line 272
    .line 273
    .line 274
    iput-object v1, p0, Ljrx;->x:Lmbk;

    .line 275
    .line 276
    sget-object p3, Lgxe;->a:Lgxe;

    .line 277
    .line 278
    invoke-static {p3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 279
    .line 280
    .line 281
    move-result-object p3

    .line 282
    new-instance v4, Ljma;

    .line 283
    .line 284
    invoke-direct {v4, p0, p4}, Ljma;-><init>(Ljava/lang/Object;I)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v1, p3, v4}, Lmbk;->o(Ljava/util/List;Lgxh;)V

    .line 288
    .line 289
    .line 290
    const p3, 0x7f0b0760

    .line 291
    .line 292
    .line 293
    invoke-static {p2, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 294
    .line 295
    .line 296
    move-result-object p2

    .line 297
    new-instance p3, Ljoe;

    .line 298
    .line 299
    const/4 p4, 0x6

    .line 300
    invoke-direct {p3, p0, p4}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {p2, p3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 304
    .line 305
    .line 306
    new-instance p2, Landroid/support/v7/widget/LinearLayoutManager;

    .line 307
    .line 308
    invoke-direct {p2, v3}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v0, p2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 312
    .line 313
    .line 314
    new-instance p2, Lwza;

    .line 315
    .line 316
    const/4 p3, 0x4

    .line 317
    invoke-direct {p2, p3}, Lwza;-><init>(I)V

    .line 318
    .line 319
    .line 320
    new-instance p3, Ljqg;

    .line 321
    .line 322
    const/4 p4, 0x2

    .line 323
    invoke-direct {p3, p0, p4}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 324
    .line 325
    .line 326
    new-instance p4, Ljul;

    .line 327
    .line 328
    invoke-direct {p4, p1, p3}, Ljul;-><init>(Landroid/content/Context;Ljava/util/function/BiConsumer;)V

    .line 329
    .line 330
    .line 331
    new-instance v0, Lpqu;

    .line 332
    .line 333
    invoke-direct {v0}, Lpqu;-><init>()V

    .line 334
    .line 335
    .line 336
    new-instance v1, Ljtz;

    .line 337
    .line 338
    const/4 v3, 0x5

    .line 339
    invoke-direct {v1, v3}, Ljtz;-><init>(I)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v0, v1}, Lpqu;->g(Lwqz;)V

    .line 343
    .line 344
    .line 345
    sget-object v1, Ljvc;->a:Ljvc;

    .line 346
    .line 347
    const v3, 0x7f0e0170

    .line 348
    .line 349
    .line 350
    invoke-virtual {v0, v1, v3, p4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 351
    .line 352
    .line 353
    sget-object v1, Ljvc;->b:Ljvc;

    .line 354
    .line 355
    const v3, 0x7f0e016f

    .line 356
    .line 357
    .line 358
    invoke-virtual {v0, v1, v3, p4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 359
    .line 360
    .line 361
    sget-object v1, Ljvc;->c:Ljvc;

    .line 362
    .line 363
    sget v3, Lrez;->t:I

    .line 364
    .line 365
    new-instance v3, Lrey;

    .line 366
    .line 367
    invoke-direct {v3, p3}, Lrey;-><init>(Ljava/util/function/BiConsumer;)V

    .line 368
    .line 369
    .line 370
    const p3, 0x7f0e0171

    .line 371
    .line 372
    .line 373
    invoke-virtual {v0, v1, p3, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 374
    .line 375
    .line 376
    sget-object p3, Ljvc;->d:Ljvc;

    .line 377
    .line 378
    const v1, 0x7f0e016e

    .line 379
    .line 380
    .line 381
    invoke-virtual {v0, p3, v1, p4}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Lpqu;->b()Lrfc;

    .line 385
    .line 386
    .line 387
    move-result-object p3

    .line 388
    const-class p4, Ljrz;

    .line 389
    .line 390
    invoke-virtual {p2, p4, p3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 391
    .line 392
    .line 393
    invoke-static {p2, p1, v2}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 394
    .line 395
    .line 396
    move-result-object p2

    .line 397
    iput-object p2, p0, Ljrx;->i:Lreh;

    .line 398
    .line 399
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    const p2, 0x7f070170

    .line 404
    .line 405
    .line 406
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 407
    .line 408
    .line 409
    move-result p1

    .line 410
    iput p1, p0, Ljrx;->u:I

    .line 411
    .line 412
    return-void
.end method

.method private final ah()I
    .locals 0

    .line 1
    iget-object p0, p0, Ljrx;->i:Lreh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lreh;->gJ()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    add-int/lit8 p0, p0, -0x1

    .line 8
    .line 9
    return p0
.end method

.method static d(Lqzm;Lhbm;Z)I
    .locals 5

    .line 1
    iget-object v0, p1, Lhbm;->d:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x1

    .line 8
    if-nez v1, :cond_3

    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    const-string v3, "pref_key_last_sticker_pack_key"

    .line 13
    .line 14
    invoke-virtual {p0, v3, v1}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const-string v4, "BROWSE"

    .line 19
    .line 20
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    if-nez v4, :cond_3

    .line 25
    .line 26
    if-eqz p2, :cond_0

    .line 27
    .line 28
    const-string p2, "RECENTS"

    .line 29
    .line 30
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    if-eqz p2, :cond_0

    .line 35
    .line 36
    const/4 v2, 0x2

    .line 37
    goto :goto_1

    .line 38
    :cond_0
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    const/4 v2, 0x3

    .line 43
    if-nez p2, :cond_3

    .line 44
    .line 45
    iget-object p1, p1, Lhbm;->f:Lwrk;

    .line 46
    .line 47
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    const/4 p2, 0x0

    .line 52
    :goto_0
    invoke-virtual {v0}, Lwyx;->size()I

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-ge p2, v4, :cond_2

    .line 57
    .line 58
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Lhbk;

    .line 63
    .line 64
    iget-object v4, v4, Lhbk;->b:Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v4

    .line 70
    if-eqz v4, :cond_1

    .line 71
    .line 72
    add-int/2addr p2, v2

    .line 73
    add-int v2, p2, p1

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    add-int/lit8 p2, p2, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_2
    invoke-virtual {p0, v3}, Lqzm;->w(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    :cond_3
    :goto_1
    return v2
.end method

.method public static g()Lgrn;
    .locals 5

    .line 1
    invoke-static {}, Lgrn;->a()Lrqd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {}, Lgrj;->a()Laalq;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    sget-object v2, Lgrd;->e:Lgrd;

    .line 10
    .line 11
    iput-object v2, v1, Laalq;->c:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v2, Lgrc;

    .line 14
    .line 15
    const/16 v3, -0x2711

    .line 16
    .line 17
    const-string v4, ""

    .line 18
    .line 19
    invoke-direct {v2, v3, v4}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iput-object v2, v1, Laalq;->b:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance v2, Lgri;

    .line 25
    .line 26
    const v3, 0x7f140502

    .line 27
    .line 28
    .line 29
    invoke-direct {v2, v3}, Lgri;-><init>(I)V

    .line 30
    .line 31
    .line 32
    iput-object v2, v1, Laalq;->e:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-static {}, Lgrf;->a()Lnvm;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    const v3, 0x7f0804ce

    .line 39
    .line 40
    .line 41
    invoke-virtual {v2, v3}, Lnvm;->j(I)V

    .line 42
    .line 43
    .line 44
    const v3, 0x7f14043f

    .line 45
    .line 46
    .line 47
    invoke-virtual {v2, v3}, Lnvm;->i(I)V

    .line 48
    .line 49
    .line 50
    sget-object v3, Lgrg;->b:Lgrg;

    .line 51
    .line 52
    iput-object v3, v2, Lnvm;->b:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-virtual {v2}, Lnvm;->g()Lgrf;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    iput-object v2, v1, Laalq;->d:Ljava/lang/Object;

    .line 59
    .line 60
    invoke-virtual {v1}, Laalq;->v()Lgrj;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    iput-object v1, v0, Lrqd;->f:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-virtual {v0}, Lrqd;->g()Lgrn;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    return-object v0
.end method


# virtual methods
.method public final ab(I)V
    .locals 5

    .line 1
    iget v0, p0, Ljrx;->p:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_2

    .line 4
    .line 5
    const/4 v1, -0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v2, p0, Ljrx;->i:Lreh;

    .line 9
    .line 10
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v2, v0, v3}, Lreh;->M(ILjava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    if-eq p1, v1, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Ljrx;->i:Lreh;

    .line 18
    .line 19
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 20
    .line 21
    invoke-virtual {v0, p1, v1}, Lreh;->M(ILjava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, p1}, Ljrx;->h(I)Ljrz;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1}, Ljrz;->a()Ljry;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    sget-object v3, Ljry;->f:Ljry;

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-virtual {v1}, Ljrz;->b()Lhbk;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iget-object v1, v1, Lhbk;->b:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v2, p0, Ljrx;->z:Ljrt;

    .line 43
    .line 44
    iget-object v2, v2, Ljrt;->b:Lqzm;

    .line 45
    .line 46
    const-string v3, ""

    .line 47
    .line 48
    const-string v4, "pref_key_last_seen_feature_pack_id_key"

    .line 49
    .line 50
    invoke-virtual {v2, v4, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-nez v3, :cond_1

    .line 59
    .line 60
    sget-object v3, Ljvi;->c:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-virtual {v0, p1, v3}, Lreh;->L(ILjava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v2, v4, v1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    :cond_1
    iput p1, p0, Ljrx;->p:I

    .line 69
    .line 70
    :cond_2
    return-void
.end method

.method public final ac(Lhbm;I)V
    .locals 3

    .line 1
    const/4 v0, -0x1

    .line 2
    invoke-virtual {p0, v0}, Ljrx;->ab(I)V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Ljrx;->ad(I)V

    .line 7
    .line 8
    .line 9
    sget-object v0, Ljte;->b:Ljava/lang/Runnable;

    .line 10
    .line 11
    iput-object v0, p0, Ljrx;->o:Ljava/lang/Runnable;

    .line 12
    .line 13
    iget-object v0, p0, Ljrx;->e:Lgrm;

    .line 14
    .line 15
    iget-object v1, v0, Lgrm;->b:Lgru;

    .line 16
    .line 17
    sget-object v2, Ljrx;->b:Lgru;

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Lgru;->r(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    invoke-virtual {v0, v2}, Lgrm;->h(Lgru;)V

    .line 26
    .line 27
    .line 28
    invoke-static {}, Ljrx;->g()Lgrn;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-virtual {v0, v1}, Lgrm;->k(Lgrn;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    new-instance v0, Lwys;

    .line 36
    .line 37
    const/4 v1, 0x4

    .line 38
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 39
    .line 40
    .line 41
    sget-object v1, Ljrg;->a:Ljrg;

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    sget-object v1, Ljrd;->a:Ljrd;

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    sget-object v1, Ljrf;->a:Ljrf;

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object v1, p1, Lhbm;->f:Lwrk;

    .line 57
    .line 58
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_1

    .line 63
    .line 64
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Lhbk;

    .line 69
    .line 70
    invoke-static {v1}, Lkvl;->Y(Lhbk;)Ljrz;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    :cond_1
    iget-object p1, p1, Lhbm;->d:Lwyx;

    .line 78
    .line 79
    new-instance v1, Ljnc;

    .line 80
    .line 81
    const/16 v2, 0x8

    .line 82
    .line 83
    invoke-direct {v1, v2}, Ljnc;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {p1, v1}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    invoke-virtual {v0, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 91
    .line 92
    .line 93
    sget-object p1, Ljrh;->a:Ljrh;

    .line 94
    .line 95
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    iget-object p1, p0, Ljrx;->i:Lreh;

    .line 99
    .line 100
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    const-class v1, Ljrz;

    .line 105
    .line 106
    invoke-virtual {p1, v1, v0}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, p2}, Ljrx;->ab(I)V

    .line 110
    .line 111
    .line 112
    iget-object p1, p0, Ljrx;->s:Lpnq;

    .line 113
    .line 114
    invoke-interface {p1}, Lpnq;->ay()Z

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    if-eqz p1, :cond_2

    .line 119
    .line 120
    iget-object p1, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 121
    .line 122
    new-instance p2, Ljnk;

    .line 123
    .line 124
    const/4 v0, 0x3

    .line 125
    invoke-direct {p2, p0, v0}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 129
    .line 130
    .line 131
    :cond_2
    return-void
.end method

.method public final ad(I)V
    .locals 2

    .line 1
    sget-object v0, Lnev;->a:Lnev;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljrx;->l(Lnev;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljrx;->j:Landroid/widget/ViewSwitcher;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/widget/ViewSwitcher;->getDisplayedChild()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eq v1, p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Landroid/widget/ViewSwitcher;->setDisplayedChild(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0}, Ljrx;->i()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final ae(I)V
    .locals 1

    .line 1
    sget-object v0, Lnev;->a:Lnev;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljrx;->l(Lnev;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ljrx;->l:Landroid/widget/ViewAnimator;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/widget/ViewAnimator;->getDisplayedChild()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eq v0, p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Landroid/widget/ViewAnimator;->setDisplayedChild(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final af(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final ag()V
    .locals 9

    .line 1
    iget-object v0, p0, Ljrx;->s:Lpnq;

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    invoke-interface {v0}, Lpnq;->ay()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_7

    .line 10
    .line 11
    iget-object v0, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 12
    .line 13
    if-eqz v0, :cond_7

    .line 14
    .line 15
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 16
    .line 17
    instance-of v2, v1, Landroid/support/v7/widget/LinearLayoutManager;

    .line 18
    .line 19
    if-eqz v2, :cond_7

    .line 20
    .line 21
    invoke-virtual {v1}, Lkd;->aD()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-lez v1, :cond_7

    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->canScrollHorizontally(I)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    const/4 v3, -0x1

    .line 33
    const/4 v4, 0x0

    .line 34
    if-nez v2, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->canScrollHorizontally(I)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-nez v2, :cond_0

    .line 41
    .line 42
    move v2, v4

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move v2, v1

    .line 45
    :goto_0
    iget-object v5, p0, Ljrx;->g:Landroid/view/View;

    .line 46
    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-nez v6, :cond_1

    .line 54
    .line 55
    move v6, v1

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    move v6, v4

    .line 58
    :goto_1
    const/16 v7, 0x8

    .line 59
    .line 60
    if-eqz v5, :cond_3

    .line 61
    .line 62
    if-eq v1, v2, :cond_2

    .line 63
    .line 64
    move v8, v7

    .line 65
    goto :goto_2

    .line 66
    :cond_2
    move v8, v4

    .line 67
    :goto_2
    invoke-virtual {v5, v8}, Landroid/view/View;->setVisibility(I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->canScrollHorizontally(I)Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    invoke-virtual {v5, v3}, Landroid/view/View;->setActivated(Z)V

    .line 75
    .line 76
    .line 77
    :cond_3
    iget-object v3, p0, Ljrx;->h:Landroid/view/View;

    .line 78
    .line 79
    if-eqz v3, :cond_5

    .line 80
    .line 81
    if-ne v1, v2, :cond_4

    .line 82
    .line 83
    move v7, v4

    .line 84
    :cond_4
    invoke-virtual {v3, v7}, Landroid/view/View;->setVisibility(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->canScrollHorizontally(I)Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    invoke-virtual {v3, v1}, Landroid/view/View;->setActivated(Z)V

    .line 92
    .line 93
    .line 94
    :cond_5
    if-eq v2, v6, :cond_7

    .line 95
    .line 96
    if-nez v2, :cond_6

    .line 97
    .line 98
    iget v4, p0, Ljrx;->A:I

    .line 99
    .line 100
    :cond_6
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingTop()I

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingEnd()I

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getPaddingBottom()I

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    invoke-virtual {v0, v4, p0, v1, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setPaddingRelative(IIII)V

    .line 113
    .line 114
    .line 115
    :cond_7
    return-void
.end method

.method public final e()I
    .locals 1

    .line 1
    iget-object p0, p0, Ljrx;->i:Lreh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lreh;->gJ()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    add-int/lit8 p0, p0, -0x2

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public final f()I
    .locals 4

    .line 1
    iget-object v0, p0, Ljrx;->i:Lreh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lreh;->X()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    iget v1, p0, Ljrx;->p:I

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-lt v1, v2, :cond_2

    .line 13
    .line 14
    invoke-direct {p0}, Ljrx;->ah()I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-ge v1, v3, :cond_2

    .line 19
    .line 20
    iget v1, p0, Ljrx;->p:I

    .line 21
    .line 22
    const/4 v3, -0x1

    .line 23
    invoke-virtual {p0, v3}, Ljrx;->ab(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lreh;->O(I)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0}, Ljrx;->ah()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-ne v1, v0, :cond_0

    .line 34
    .line 35
    add-int/lit8 v1, v1, -0x1

    .line 36
    .line 37
    :cond_0
    invoke-virtual {p0, v1}, Ljrx;->ab(I)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Ljrx;->s:Lpnq;

    .line 41
    .line 42
    invoke-interface {v0}, Lpnq;->ay()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    iget-object v0, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 49
    .line 50
    new-instance v3, Ljnk;

    .line 51
    .line 52
    invoke-direct {v3, p0, v2}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 56
    .line 57
    .line 58
    :cond_1
    return v1

    .line 59
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    const-string v0, "current pack is not removable"

    .line 62
    .line 63
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0
.end method

.method public final h(I)Ljrz;
    .locals 1

    .line 1
    iget-object p0, p0, Ljrx;->i:Lreh;

    .line 2
    .line 3
    const-class v0, Ljrz;

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljrz;

    .line 10
    .line 11
    return-object p0
.end method

.method public final i()V
    .locals 3

    .line 1
    iget-object v0, p0, Ljrx;->s:Lpnq;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnq;->ay()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Ljrx;->ag()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 13
    .line 14
    iget-object v1, p0, Ljrx;->w:Ljz;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Ljrx;->g:Landroid/view/View;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    new-instance v1, Ljoe;

    .line 27
    .line 28
    const/16 v2, 0x9

    .line 29
    .line 30
    invoke-direct {v1, p0, v2}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    iget-object v0, p0, Ljrx;->h:Landroid/view/View;

    .line 37
    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    new-instance v1, Ljoe;

    .line 41
    .line 42
    const/16 v2, 0xa

    .line 43
    .line 44
    invoke-direct {v1, p0, v2}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    return-void
.end method

.method public final k(Ljrz;I)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ljrx;->t:Z

    .line 3
    .line 4
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sget-object v1, Ljry;->e:Ljry;

    .line 9
    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, p2}, Ljrx;->ab(I)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Ljrx;->n:Lgsa;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-virtual {v0, p2, v1}, Lgsa;->e(IZ)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ljrx;->q:Ljava/util/List;

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Ljava/util/function/BiConsumer;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {v0, p1, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    return-void
.end method

.method public final l(Lnev;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljrx;->v:Lnev;

    .line 2
    .line 3
    if-eq v0, p1, :cond_1

    .line 4
    .line 5
    iput-object p1, p0, Ljrx;->v:Lnev;

    .line 6
    .line 7
    sget-object v0, Lnev;->b:Lnev;

    .line 8
    .line 9
    iget-object v1, p0, Ljrx;->l:Landroid/widget/ViewAnimator;

    .line 10
    .line 11
    if-ne p1, v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    invoke-virtual {v1, v0}, Landroid/widget/ViewAnimator;->setDisplayedChild(I)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x1

    .line 19
    invoke-virtual {v1, v0}, Landroid/widget/ViewAnimator;->setDisplayedChild(I)V

    .line 20
    .line 21
    .line 22
    :goto_0
    iget-object p0, p0, Ljrx;->r:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Consumer;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    return-void
.end method
