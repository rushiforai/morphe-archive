.class public final Loge;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final A:Loff;

.field private final B:Lyce;

.field private final C:Lwyx;

.field private final D:Loiq;

.field private final E:Landroid/view/View$OnClickListener;

.field private final F:Lacjv;

.field public final b:Landroid/content/Context;

.field public final c:Logd;

.field public final d:Logx;

.field public final e:I

.field public final f:Z

.field public final g:Z

.field public final h:Lwyx;

.field public final i:Ljava/util/concurrent/atomic/AtomicReference;

.field public final j:Lj$/util/Optional;

.field public final k:Lohc;

.field public final l:Loeo;

.field public final m:Loem;

.field public final n:Z

.field public final o:Lj$/util/Optional;

.field public final p:Lj$/util/Optional;

.field public final q:Lohs;

.field public r:Z

.field public s:Z

.field public final t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

.field public u:Lofw;

.field public v:Z

.field public w:F

.field public x:Landroid/view/View;

.field public final y:Logd;

.field public final z:Logv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loge;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;Logd;Logx;Logi;I)V
    .locals 1
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    move-object v0, p1

    .line 410
    new-instance p1, Loff;

    invoke-direct {p1, v0}, Loff;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    invoke-direct/range {p0 .. p6}, Loge;-><init>(Loff;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;Logd;Logx;Logi;I)V

    return-void
.end method

.method public constructor <init>(Loff;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;Logd;Logx;Logi;I)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    iput-boolean v1, p0, Loge;->v:Z

    .line 19
    .line 20
    const/high16 v1, 0x3f800000    # 1.0f

    .line 21
    .line 22
    iput v1, p0, Loge;->w:F

    .line 23
    .line 24
    new-instance v1, Lofz;

    .line 25
    .line 26
    invoke-direct {v1, p0}, Lofz;-><init>(Loge;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Loge;->y:Logd;

    .line 30
    .line 31
    new-instance v3, Lofo;

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    invoke-direct {v3, p0, v4}, Lofo;-><init>(Loge;I)V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Loge;->D:Loiq;

    .line 38
    .line 39
    new-instance v3, Lnwq;

    .line 40
    .line 41
    const/16 v4, 0x8

    .line 42
    .line 43
    invoke-direct {v3, p0, v4}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    iput-object v3, p0, Loge;->E:Landroid/view/View$OnClickListener;

    .line 47
    .line 48
    iget v3, p4, Logx;->b:F

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    cmpg-float v5, v3, v4

    .line 52
    .line 53
    if-gez v5, :cond_0

    .line 54
    .line 55
    iget v5, p4, Logx;->c:I

    .line 56
    .line 57
    if-nez v5, :cond_0

    .line 58
    .line 59
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 60
    .line 61
    const-string p1, "Must provide either row count or row height."

    .line 62
    .line 63
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_0
    iget v5, p4, Logx;->a:I

    .line 68
    .line 69
    cmpl-float v6, v3, v4

    .line 70
    .line 71
    if-lez v6, :cond_1

    .line 72
    .line 73
    iget v6, p4, Logx;->h:I

    .line 74
    .line 75
    if-nez v6, :cond_1

    .line 76
    .line 77
    float-to-double v6, v3

    .line 78
    invoke-static {v6, v7}, Ljava/lang/Math;->ceil(D)D

    .line 79
    .line 80
    .line 81
    move-result-wide v6

    .line 82
    double-to-int v3, v6

    .line 83
    mul-int/2addr v3, v5

    .line 84
    goto :goto_0

    .line 85
    :cond_1
    iget v3, p4, Logx;->h:I

    .line 86
    .line 87
    :goto_0
    if-lez v3, :cond_a

    .line 88
    .line 89
    if-gtz p6, :cond_2

    .line 90
    .line 91
    const p6, 0x7f150290

    .line 92
    .line 93
    .line 94
    :cond_2
    new-instance v3, Landroid/view/ContextThemeWrapper;

    .line 95
    .line 96
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->getContext()Landroid/content/Context;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    invoke-direct {v3, v5, p6}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 101
    .line 102
    .line 103
    iput-object v3, p0, Loge;->b:Landroid/content/Context;

    .line 104
    .line 105
    iput-object p3, p0, Loge;->c:Logd;

    .line 106
    .line 107
    iput-object p4, p0, Loge;->d:Logx;

    .line 108
    .line 109
    iput-object p1, p0, Loge;->A:Loff;

    .line 110
    .line 111
    iput-object p2, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 112
    .line 113
    invoke-static {v3}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-virtual {p1}, Llut;->p()Lycf;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    iput-object p1, p0, Loge;->B:Lyce;

    .line 122
    .line 123
    iget-object p1, p5, Logi;->g:Lj$/util/Optional;

    .line 124
    .line 125
    iput-object p1, p0, Loge;->o:Lj$/util/Optional;

    .line 126
    .line 127
    iget-object p1, p5, Logi;->h:Lj$/util/Optional;

    .line 128
    .line 129
    iput-object p1, p0, Loge;->p:Lj$/util/Optional;

    .line 130
    .line 131
    iget-boolean p1, p5, Logi;->f:Z

    .line 132
    .line 133
    iput-boolean p1, p0, Loge;->n:Z

    .line 134
    .line 135
    iget-object p1, p4, Logx;->u:Lacjv;

    .line 136
    .line 137
    iput-object p1, p0, Loge;->F:Lacjv;

    .line 138
    .line 139
    iget p1, p4, Logx;->b:F

    .line 140
    .line 141
    cmpl-float p3, p1, v4

    .line 142
    .line 143
    if-lez p3, :cond_3

    .line 144
    .line 145
    iget p3, p4, Logx;->g:I

    .line 146
    .line 147
    if-nez p3, :cond_3

    .line 148
    .line 149
    float-to-double v4, p1

    .line 150
    invoke-static {v4, v5}, Ljava/lang/Math;->floor(D)D

    .line 151
    .line 152
    .line 153
    move-result-wide v4

    .line 154
    double-to-int p1, v4

    .line 155
    iget p3, p4, Logx;->a:I

    .line 156
    .line 157
    mul-int/2addr p1, p3

    .line 158
    goto :goto_1

    .line 159
    :cond_3
    iget p1, p4, Logx;->g:I

    .line 160
    .line 161
    :goto_1
    iget-boolean p3, p4, Logx;->e:Z

    .line 162
    .line 163
    if-eqz p3, :cond_4

    .line 164
    .line 165
    iget-object p3, p4, Logx;->f:Ljava/util/function/Supplier;

    .line 166
    .line 167
    iget p6, p4, Logx;->a:I

    .line 168
    .line 169
    invoke-static {v3, p3, p6}, Lnrp;->o(Landroid/content/Context;Ljava/util/function/Supplier;I)I

    .line 170
    .line 171
    .line 172
    move-result p3

    .line 173
    int-to-float p1, p1

    .line 174
    int-to-float p3, p3

    .line 175
    iget p6, p4, Logx;->a:I

    .line 176
    .line 177
    int-to-float p6, p6

    .line 178
    mul-float/2addr p1, p3

    .line 179
    div-float/2addr p1, p6

    .line 180
    float-to-int p1, p1

    .line 181
    :cond_4
    iput p1, p0, Loge;->e:I

    .line 182
    .line 183
    iget-boolean p1, p4, Logx;->k:Z

    .line 184
    .line 185
    iput-boolean p1, p0, Loge;->f:Z

    .line 186
    .line 187
    iget-boolean p1, p5, Logi;->d:Z

    .line 188
    .line 189
    iput-boolean p1, p0, Loge;->g:Z

    .line 190
    .line 191
    iget-object p1, p5, Logi;->e:Loen;

    .line 192
    .line 193
    if-eqz p1, :cond_5

    .line 194
    .line 195
    iput-object p1, p0, Loge;->l:Loeo;

    .line 196
    .line 197
    check-cast p1, Lhac;

    .line 198
    .line 199
    invoke-virtual {p1}, Lhac;->d()Loee;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    iput-object p1, p0, Loge;->m:Loem;

    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_5
    new-instance p1, Lodu;

    .line 207
    .line 208
    invoke-direct {p1, v3}, Lodu;-><init>(Landroid/content/Context;)V

    .line 209
    .line 210
    .line 211
    iput-object p1, p0, Loge;->l:Loeo;

    .line 212
    .line 213
    iget-object p1, p1, Lodu;->a:Loee;

    .line 214
    .line 215
    iput-object p1, p0, Loge;->m:Loem;

    .line 216
    .line 217
    :goto_2
    iget-object p1, p4, Logx;->t:Logv;

    .line 218
    .line 219
    if-nez p1, :cond_6

    .line 220
    .line 221
    new-instance p1, Logv;

    .line 222
    .line 223
    invoke-direct {p1, v3}, Logv;-><init>(Landroid/content/Context;)V

    .line 224
    .line 225
    .line 226
    iput-object p1, p0, Loge;->z:Logv;

    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_6
    iput-object p1, p0, Loge;->z:Logv;

    .line 230
    .line 231
    :goto_3
    iget-boolean p3, p4, Logx;->e:Z

    .line 232
    .line 233
    iput-boolean p3, p1, Logv;->d:Z

    .line 234
    .line 235
    new-instance p3, Lnwq;

    .line 236
    .line 237
    const/16 p6, 0x9

    .line 238
    .line 239
    invoke-direct {p3, p0, p6}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 240
    .line 241
    .line 242
    iput-object p3, p1, Logv;->c:Landroid/view/View$OnClickListener;

    .line 243
    .line 244
    sget-object p1, Lohu;->instance:Lohu;

    .line 245
    .line 246
    iget-object p1, p1, Lohu;->i:Lohs;

    .line 247
    .line 248
    iput-object p1, p0, Loge;->q:Lohs;

    .line 249
    .line 250
    iget-object p1, p5, Logi;->b:Lwyx;

    .line 251
    .line 252
    if-eqz p1, :cond_7

    .line 253
    .line 254
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 255
    .line 256
    .line 257
    move-result p3

    .line 258
    if-eqz p3, :cond_8

    .line 259
    .line 260
    :cond_7
    new-instance p1, Lofg;

    .line 261
    .line 262
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    new-instance p3, Lacjv;

    .line 266
    .line 267
    invoke-direct {p3, p2}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    invoke-direct {p1, v3, p3}, Lofg;-><init>(Landroid/content/Context;Lacjv;)V

    .line 271
    .line 272
    .line 273
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 274
    .line 275
    .line 276
    move-result-object p1

    .line 277
    :cond_8
    iput-object p1, p0, Loge;->h:Lwyx;

    .line 278
    .line 279
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    check-cast p1, Loew;

    .line 284
    .line 285
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 286
    .line 287
    .line 288
    new-instance p1, Lwys;

    .line 289
    .line 290
    const/4 p3, 0x4

    .line 291
    invoke-direct {p1, p3}, Lwym;-><init>(I)V

    .line 292
    .line 293
    .line 294
    iget-object p3, p5, Logi;->c:Lj$/util/Optional;

    .line 295
    .line 296
    iput-object p3, p0, Loge;->j:Lj$/util/Optional;

    .line 297
    .line 298
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    invoke-virtual {p3}, Lj$/util/Optional;->isPresent()Z

    .line 302
    .line 303
    .line 304
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    iput-object p1, p0, Loge;->C:Lwyx;

    .line 309
    .line 310
    const/4 p1, 0x0

    .line 311
    iput-object p1, p0, Loge;->k:Lohc;

    .line 312
    .line 313
    iget-object p0, p5, Logi;->a:Loeu;

    .line 314
    .line 315
    new-instance p0, Lofj;

    .line 316
    .line 317
    iget-boolean p3, p4, Logx;->e:Z

    .line 318
    .line 319
    if-eqz p3, :cond_9

    .line 320
    .line 321
    iget-object p3, p4, Logx;->f:Ljava/util/function/Supplier;

    .line 322
    .line 323
    iget p5, p4, Logx;->a:I

    .line 324
    .line 325
    invoke-static {v3, p3, p5}, Lnrp;->o(Landroid/content/Context;Ljava/util/function/Supplier;I)I

    .line 326
    .line 327
    .line 328
    move-result p3

    .line 329
    goto :goto_4

    .line 330
    :cond_9
    iget p3, p4, Logx;->a:I

    .line 331
    .line 332
    :goto_4
    iget p5, p4, Logx;->a:I

    .line 333
    .line 334
    iget p4, p4, Logx;->h:I

    .line 335
    .line 336
    new-instance p6, Lywd;

    .line 337
    .line 338
    invoke-direct {p6}, Lywd;-><init>()V

    .line 339
    .line 340
    .line 341
    sget v0, Lofh;->a:I

    .line 342
    .line 343
    invoke-virtual {p6, v0, p5}, Lywd;->n(II)V

    .line 344
    .line 345
    .line 346
    sget p5, Logy;->a:I

    .line 347
    .line 348
    invoke-virtual {p6, p5, p4}, Lywd;->n(II)V

    .line 349
    .line 350
    .line 351
    invoke-direct {p0, p3, p6, v1}, Lofj;-><init>(ILywd;Logd;)V

    .line 352
    .line 353
    .line 354
    new-instance p3, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;

    .line 355
    .line 356
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->getContext()Landroid/content/Context;

    .line 357
    .line 358
    .line 359
    iget p4, p0, Lofj;->a:I

    .line 360
    .line 361
    invoke-direct {p3, p4}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;-><init>(I)V

    .line 362
    .line 363
    .line 364
    new-instance p4, Lofx;

    .line 365
    .line 366
    invoke-direct {p4, p2, p0}, Lofx;-><init>(Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;Lofj;)V

    .line 367
    .line 368
    .line 369
    iput-object p4, p3, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 370
    .line 371
    invoke-virtual {p2, p3}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {p2, p1}, Landroid/support/v7/widget/RecyclerView;->ag(Lka;)V

    .line 375
    .line 376
    .line 377
    iget-object p3, p0, Lofj;->c:Lywd;

    .line 378
    .line 379
    invoke-virtual {p2, p3}, Landroid/support/v7/widget/RecyclerView;->aI(Lywd;)V

    .line 380
    .line 381
    .line 382
    invoke-virtual {p2, v2}, Landroid/support/v7/widget/RecyclerView;->ah(I)V

    .line 383
    .line 384
    .line 385
    iput-object p1, p2, Landroid/support/v7/widget/RecyclerView;->E:Lkg;

    .line 386
    .line 387
    new-instance p1, Lofy;

    .line 388
    .line 389
    iget-object p0, p0, Lofj;->b:Logd;

    .line 390
    .line 391
    invoke-direct {p1, p0}, Lofy;-><init>(Logd;)V

    .line 392
    .line 393
    .line 394
    iput-object p1, p2, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ad:Ljz;

    .line 395
    .line 396
    iget-object p0, p2, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ad:Ljz;

    .line 397
    .line 398
    invoke-virtual {p2, p0}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 399
    .line 400
    .line 401
    return-void

    .line 402
    :cond_a
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 403
    .line 404
    const-string p1, "Invalid pool size."

    .line 405
    .line 406
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    throw p0
.end method

.method public static final r(I)I
    .locals 0

    .line 1
    if-gez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    :cond_0
    return p0
.end method

.method public static final s(I)Z
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const/4 p0, 0x0

    .line 6
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->a()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, -0x1

    .line 11
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 4

    .line 1
    invoke-virtual {p0}, Loge;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 13
    .line 14
    instance-of v1, p0, Landroid/support/v7/widget/GridLayoutManager;

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    sget-object p0, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ab:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const/16 v0, 0xd3

    .line 27
    .line 28
    const-string v1, "EmojiPickerBodyRecyclerView.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView"

    .line 31
    .line 32
    const-string v3, "findViewTopByPosition"

    .line 33
    .line 34
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string v0, "findViewTopByPosition() : Cannot find layout manager."

    .line 41
    .line 42
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    check-cast p0, Landroid/support/v7/widget/GridLayoutManager;

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Lkd;->Z(I)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    if-eqz p0, :cond_1

    .line 53
    .line 54
    invoke-virtual {p0}, Landroid/view/View;->getTop()I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    :goto_0
    const/4 p0, 0x0

    .line 60
    :goto_1
    return p0
.end method

.method public final c()Loew;
    .locals 5

    .line 1
    iget-object v0, p0, Loge;->h:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    move-object v1, v0

    .line 11
    check-cast v1, Lxed;

    .line 12
    .line 13
    iget v1, v1, Lxed;->d:I

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    if-eq v1, v3, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {v0, p0}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    add-int/2addr p0, v3

    .line 29
    rem-int/2addr p0, v1

    .line 30
    invoke-virtual {v0, p0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    move-object v2, p0

    .line 35
    check-cast v2, Loew;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object p0, Loge;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const/16 v0, 0x479

    .line 47
    .line 48
    const-string v1, "EmojiPickerController.java"

    .line 49
    .line 50
    const-string v3, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 51
    .line 52
    const-string v4, "findNextEmojiProvider"

    .line 53
    .line 54
    invoke-interface {p0, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const-string v0, "No recent emoji providers available. "

    .line 61
    .line 62
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    :cond_1
    :goto_0
    return-object v2
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Loge;->i()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(I)Lofk;
    .locals 2

    .line 1
    iget-object p0, p0, Loge;->A:Loff;

    .line 2
    .line 3
    iget-object p0, p0, Loff;->c:Logo;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    if-ltz p1, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Logo;->a:Lwyx;

    .line 11
    .line 12
    move-object v1, p0

    .line 13
    check-cast v1, Lxed;

    .line 14
    .line 15
    iget v1, v1, Lxed;->d:I

    .line 16
    .line 17
    if-ge p1, v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    move-object v0, p0

    .line 24
    check-cast v0, Lofk;

    .line 25
    .line 26
    :cond_0
    return-object v0
.end method

.method public final e(Ljava/lang/Object;)Lofw;
    .locals 14

    .line 1
    iget-object v0, p0, Loge;->u:Lofw;

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    sget-object v0, Loge;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x2e8

    .line 14
    .line 15
    const-string v2, "EmojiPickerController.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 18
    .line 19
    const-string v4, "getBodyAdapter"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const-string v1, "getBodyAdapter(), loading emojis. "

    .line 28
    .line 29
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Loge;->c:Logd;

    .line 33
    .line 34
    const/4 v1, 0x1

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    invoke-interface {v0, v1}, Logd;->o(I)V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object v3, p0, Loge;->b:Landroid/content/Context;

    .line 41
    .line 42
    iget-object v4, p0, Loge;->d:Logx;

    .line 43
    .line 44
    iget-object v0, p0, Loge;->C:Lwyx;

    .line 45
    .line 46
    new-instance v2, Lofw;

    .line 47
    .line 48
    new-instance v5, Lwys;

    .line 49
    .line 50
    const/4 v6, 0x4

    .line 51
    invoke-direct {v5, v6}, Lwym;-><init>(I)V

    .line 52
    .line 53
    .line 54
    iget-boolean v6, v4, Logx;->p:Z

    .line 55
    .line 56
    invoke-static {v6}, Lodt;->e(Z)[I

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    const/4 v7, 0x0

    .line 61
    move v8, v7

    .line 62
    :goto_0
    const/16 v9, 0xa

    .line 63
    .line 64
    if-ge v8, v9, :cond_1

    .line 65
    .line 66
    aget v9, v6, v8

    .line 67
    .line 68
    invoke-virtual {v3, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v9

    .line 72
    invoke-virtual {v5, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    add-int/lit8 v8, v8, 0x1

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    move-object v6, v0

    .line 79
    check-cast v6, Lxed;

    .line 80
    .line 81
    iget v6, v6, Lxed;->d:I

    .line 82
    .line 83
    :goto_1
    if-ge v7, v6, :cond_2

    .line 84
    .line 85
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v8

    .line 89
    check-cast v8, Lofd;

    .line 90
    .line 91
    invoke-interface {v8}, Lofd;->c()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v8

    .line 95
    invoke-virtual {v5, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    add-int/lit8 v7, v7, 0x1

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_2
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    iget-object v6, p0, Loge;->D:Loiq;

    .line 106
    .line 107
    iget-object v7, p0, Loge;->l:Loeo;

    .line 108
    .line 109
    iget-object v8, p0, Loge;->m:Loem;

    .line 110
    .line 111
    iget-object v0, p0, Loge;->j:Lj$/util/Optional;

    .line 112
    .line 113
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 114
    .line 115
    .line 116
    new-instance v9, Ljsg;

    .line 117
    .line 118
    const/16 v0, 0xf

    .line 119
    .line 120
    invoke-direct {v9, p0, v0}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 121
    .line 122
    .line 123
    new-instance v10, Ljsg;

    .line 124
    .line 125
    const/16 v11, 0x10

    .line 126
    .line 127
    invoke-direct {v10, p0, v11}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    new-instance v11, Lnme;

    .line 131
    .line 132
    invoke-direct {v11, p0, v0}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    new-instance v12, Lnme;

    .line 136
    .line 137
    const/16 v0, 0xe

    .line 138
    .line 139
    invoke-direct {v12, p0, v0}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    iget-object v13, p0, Loge;->E:Landroid/view/View$OnClickListener;

    .line 143
    .line 144
    invoke-direct/range {v2 .. v13}, Lofw;-><init>(Landroid/content/Context;Logx;Lwyx;Loiq;Loeo;Loem;Lwsj;Lwsj;Ljava/lang/Runnable;Ljava/lang/Runnable;Landroid/view/View$OnClickListener;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v2, v1}, Logg;->gY(Z)V

    .line 148
    .line 149
    .line 150
    iput-boolean v1, p0, Loge;->s:Z

    .line 151
    .line 152
    invoke-static {v3}, Lodt;->b(Landroid/content/Context;)Lodt;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    iget-object v1, p0, Loge;->B:Lyce;

    .line 157
    .line 158
    iget-object v10, p0, Loge;->q:Lohs;

    .line 159
    .line 160
    invoke-virtual {v0, v1, v10}, Lodt;->d(Lyce;Lohs;)Lycb;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    iget-object v1, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 165
    .line 166
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    move-object v9, v1

    .line 171
    check-cast v9, Loew;

    .line 172
    .line 173
    iget v11, p0, Loge;->e:I

    .line 174
    .line 175
    iget-boolean v12, p0, Loge;->f:Z

    .line 176
    .line 177
    iget-object v13, p0, Loge;->o:Lj$/util/Optional;

    .line 178
    .line 179
    invoke-static/range {v8 .. v13}, Lnrp;->r(Loem;Loew;Lohs;IZLj$/util/Optional;)Lycb;

    .line 180
    .line 181
    .line 182
    move-result-object v8

    .line 183
    iget-boolean v1, p0, Loge;->g:Z

    .line 184
    .line 185
    sget-object v4, Lybx;->a:Lycb;

    .line 186
    .line 187
    if-eqz v1, :cond_3

    .line 188
    .line 189
    invoke-interface {v7}, Loeo;->e()Lycb;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    :cond_3
    new-instance v1, Ljava/util/ArrayList;

    .line 194
    .line 195
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 196
    .line 197
    .line 198
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    invoke-interface {v1, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 202
    .line 203
    .line 204
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    invoke-static {v1}, Lxku;->aJ(Ljava/lang/Iterable;)Laccp;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    new-instance v4, Llai;

    .line 212
    .line 213
    const/4 v5, 0x5

    .line 214
    invoke-direct {v4, v5}, Llai;-><init>(I)V

    .line 215
    .line 216
    .line 217
    invoke-static {v3}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    invoke-virtual {v5}, Llut;->r()Lycf;

    .line 222
    .line 223
    .line 224
    move-result-object v5

    .line 225
    invoke-virtual {v1, v4, v5}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    new-instance v5, Logc;

    .line 230
    .line 231
    move-object v6, p0

    .line 232
    move-object v10, p1

    .line 233
    move-object v7, v0

    .line 234
    move-object v9, v2

    .line 235
    invoke-direct/range {v5 .. v10}, Logc;-><init>(Loge;Lycb;Lycb;Lofw;Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    invoke-static {v3}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-virtual {p0}, Llut;->r()Lycf;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    invoke-static {v1, v5, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 247
    .line 248
    .line 249
    iput-object v2, v6, Loge;->u:Lofw;

    .line 250
    .line 251
    move-object v0, v2

    .line 252
    :cond_4
    return-object v0
.end method

.method public final f(Lwrm;)Lwyx;
    .locals 10

    .line 1
    iget-object v0, p0, Loge;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const v2, 0x7f0400ed

    .line 8
    .line 9
    .line 10
    invoke-static {v0, v2}, Lslw;->k(Landroid/content/Context;I)I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    new-instance v2, Lwys;

    .line 19
    .line 20
    const/4 v3, 0x4

    .line 21
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 22
    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    move v5, v4

    .line 26
    :goto_0
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->length()I

    .line 27
    .line 28
    .line 29
    move-result v6

    .line 30
    if-ge v5, v6, :cond_1

    .line 31
    .line 32
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v6

    .line 36
    invoke-interface {p1, v6}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    if-eqz v6, :cond_0

    .line 41
    .line 42
    invoke-virtual {v1, v5, v4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    iget-object v5, p0, Loge;->C:Lwyx;

    .line 57
    .line 58
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 59
    .line 60
    .line 61
    move v1, v4

    .line 62
    :goto_1
    move-object v6, v5

    .line 63
    check-cast v6, Lxed;

    .line 64
    .line 65
    iget v6, v6, Lxed;->d:I

    .line 66
    .line 67
    if-ge v1, v6, :cond_2

    .line 68
    .line 69
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    check-cast v6, Lofd;

    .line 74
    .line 75
    invoke-interface {v6}, Lofd;->a()I

    .line 76
    .line 77
    .line 78
    move-result v6

    .line 79
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    add-int/lit8 v1, v1, 0x1

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_2
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    const v7, 0x7f030025

    .line 98
    .line 99
    .line 100
    invoke-virtual {v2, v7}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    new-instance v7, Lwys;

    .line 105
    .line 106
    invoke-direct {v7, v3}, Lwym;-><init>(I)V

    .line 107
    .line 108
    .line 109
    move v8, v4

    .line 110
    :goto_2
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->length()I

    .line 111
    .line 112
    .line 113
    move-result v9

    .line 114
    if-ge v8, v9, :cond_4

    .line 115
    .line 116
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v9

    .line 120
    invoke-interface {p1, v9}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    move-result v9

    .line 124
    if-eqz v9, :cond_3

    .line 125
    .line 126
    invoke-virtual {v2, v8, v4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    invoke-virtual {v0, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v9

    .line 134
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    :cond_3
    add-int/lit8 v8, v8, 0x1

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_4
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 141
    .line 142
    .line 143
    move v2, v4

    .line 144
    :goto_3
    if-ge v2, v6, :cond_5

    .line 145
    .line 146
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v8

    .line 150
    check-cast v8, Lofd;

    .line 151
    .line 152
    invoke-interface {v8}, Lofd;->b()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v8

    .line 156
    invoke-virtual {v7, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    add-int/lit8 v2, v2, 0x1

    .line 160
    .line 161
    goto :goto_3

    .line 162
    :cond_5
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    iget-object p0, p0, Loge;->d:Logx;

    .line 167
    .line 168
    new-instance v7, Lwys;

    .line 169
    .line 170
    invoke-direct {v7, v3}, Lwym;-><init>(I)V

    .line 171
    .line 172
    .line 173
    iget-boolean p0, p0, Logx;->p:Z

    .line 174
    .line 175
    invoke-static {p0}, Lodt;->e(Z)[I

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    move v8, v4

    .line 180
    :goto_4
    const/16 v9, 0xa

    .line 181
    .line 182
    if-ge v8, v9, :cond_7

    .line 183
    .line 184
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 185
    .line 186
    .line 187
    move-result-object v9

    .line 188
    invoke-interface {p1, v9}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    if-eqz v9, :cond_6

    .line 193
    .line 194
    aget v9, p0, v8

    .line 195
    .line 196
    invoke-virtual {v0, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v9

    .line 200
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    :cond_6
    add-int/lit8 v8, v8, 0x1

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_7
    move p0, v4

    .line 207
    :goto_5
    if-ge p0, v6, :cond_8

    .line 208
    .line 209
    invoke-interface {v5, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    check-cast p1, Lofd;

    .line 214
    .line 215
    invoke-interface {p1}, Lofd;->c()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    invoke-virtual {v7, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    add-int/lit8 p0, p0, 0x1

    .line 223
    .line 224
    goto :goto_5

    .line 225
    :cond_8
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    move-object p1, v1

    .line 230
    check-cast p1, Lxed;

    .line 231
    .line 232
    iget p1, p1, Lxed;->d:I

    .line 233
    .line 234
    move-object v0, v2

    .line 235
    check-cast v0, Lxed;

    .line 236
    .line 237
    iget v0, v0, Lxed;->d:I

    .line 238
    .line 239
    const/4 v5, 0x1

    .line 240
    if-ne p1, v0, :cond_9

    .line 241
    .line 242
    move-object v6, p0

    .line 243
    check-cast v6, Lxed;

    .line 244
    .line 245
    iget v6, v6, Lxed;->d:I

    .line 246
    .line 247
    if-ne p1, v6, :cond_9

    .line 248
    .line 249
    move v6, v5

    .line 250
    goto :goto_6

    .line 251
    :cond_9
    move v6, v4

    .line 252
    :goto_6
    move-object v7, p0

    .line 253
    check-cast v7, Lxed;

    .line 254
    .line 255
    iget v7, v7, Lxed;->d:I

    .line 256
    .line 257
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 258
    .line 259
    .line 260
    move-result-object v8

    .line 261
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    if-eqz v6, :cond_b

    .line 270
    .line 271
    new-instance v0, Lwys;

    .line 272
    .line 273
    invoke-direct {v0, v3}, Lwym;-><init>(I)V

    .line 274
    .line 275
    .line 276
    :goto_7
    if-ge v4, p1, :cond_a

    .line 277
    .line 278
    new-instance v3, Lofk;

    .line 279
    .line 280
    invoke-virtual {v1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v5

    .line 284
    check-cast v5, Ljava/lang/Integer;

    .line 285
    .line 286
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 287
    .line 288
    .line 289
    move-result v5

    .line 290
    invoke-virtual {v2, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v6

    .line 294
    check-cast v6, Ljava/lang/String;

    .line 295
    .line 296
    invoke-virtual {p0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v7

    .line 300
    check-cast v7, Ljava/lang/String;

    .line 301
    .line 302
    invoke-direct {v3, v5, v6, v7}, Lofk;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 306
    .line 307
    .line 308
    add-int/lit8 v4, v4, 0x1

    .line 309
    .line 310
    goto :goto_7

    .line 311
    :cond_a
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    return-object p0

    .line 316
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 317
    .line 318
    const/4 p1, 0x3

    .line 319
    new-array p1, p1, [Ljava/lang/Object;

    .line 320
    .line 321
    aput-object v8, p1, v4

    .line 322
    .line 323
    aput-object v0, p1, v5

    .line 324
    .line 325
    const/4 v0, 0x2

    .line 326
    aput-object v7, p1, v0

    .line 327
    .line 328
    const-string v0, "Category resources are out of sync: icons=%s, descs=%s, names=%s"

    .line 329
    .line 330
    invoke-static {v0, p1}, Lwcs;->bd(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object p1

    .line 334
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    throw p0
.end method

.method public final g(Ljava/lang/Object;)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Loge;->v:Z

    .line 3
    .line 4
    iget-object v1, p0, Loge;->F:Lacjv;

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 12
    .line 13
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->f:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    :cond_0
    move v0, v2

    .line 22
    :cond_1
    iput-boolean v0, p0, Loge;->r:Z

    .line 23
    .line 24
    iget-object v0, p0, Loge;->o:Lj$/util/Optional;

    .line 25
    .line 26
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    iget-object v3, p0, Loge;->A:Loff;

    .line 33
    .line 34
    iget-object v4, p0, Loge;->b:Landroid/content/Context;

    .line 35
    .line 36
    new-instance v0, Loej;

    .line 37
    .line 38
    const/4 v1, 0x2

    .line 39
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p0, v0}, Loge;->f(Lwrm;)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    iget-object v6, p0, Loge;->d:Logx;

    .line 47
    .line 48
    iget-object v7, p0, Loge;->z:Logv;

    .line 49
    .line 50
    new-instance v8, Logb;

    .line 51
    .line 52
    invoke-direct {v8, p0, v2}, Logb;-><init>(Loge;I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual/range {v3 .. v8}, Loff;->a(Landroid/content/Context;Lwyx;Logx;Logv;Logj;)V

    .line 56
    .line 57
    .line 58
    :cond_2
    iget-object v0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Loge;->e(Ljava/lang/Object;)Lofw;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 65
    .line 66
    .line 67
    iget-object p1, p0, Loge;->z:Logv;

    .line 68
    .line 69
    new-instance v1, Lofi;

    .line 70
    .line 71
    invoke-direct {v1, v0, p1}, Lofi;-><init>(Landroid/support/v7/widget/RecyclerView;Logv;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Loge;->j:Lj$/util/Optional;

    .line 78
    .line 79
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 80
    .line 81
    .line 82
    return-void
.end method

.method public final h(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Loge;->F:Lacjv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 8
    .line 9
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->f:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->H()V

    .line 18
    .line 19
    .line 20
    :cond_0
    const/4 v0, 0x3

    .line 21
    invoke-virtual {p0, p1, v0}, Loge;->q(II)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final i()V
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Loge;->v:Z

    .line 3
    .line 4
    iget-object v0, p0, Loge;->z:Logv;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Logv;->a()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Loge;->A:Loff;

    .line 12
    .line 13
    invoke-virtual {v0}, Loff;->e()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ad:Ljz;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->aH()Lywd;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2}, Lywd;->l()V

    .line 32
    .line 33
    .line 34
    invoke-static {v0}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Loge;->u:Lofw;

    .line 41
    .line 42
    :try_start_0
    iget-object v0, p0, Loge;->h:Lwyx;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-virtual {v0, v1}, Lwyx;->E(I)Lxfp;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-eqz v1, :cond_1

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Loew;

    .line 60
    .line 61
    invoke-static {v1}, Laakf;->m(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_1
    iget-object p0, p0, Loge;->j:Lj$/util/Optional;

    .line 66
    .line 67
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :catch_0
    move-exception v0

    .line 72
    move-object p0, v0

    .line 73
    move-object v6, p0

    .line 74
    sget-object p0, Loge;->a:Lxhg;

    .line 75
    .line 76
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    const/16 v4, 0x262

    .line 81
    .line 82
    const-string v5, "EmojiPickerController.java"

    .line 83
    .line 84
    const-string v1, "error when closing RecentItemProvider or ItemProvider"

    .line 85
    .line 86
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController"

    .line 87
    .line 88
    const-string v3, "onDeactivate"

    .line 89
    .line 90
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 91
    .line 92
    .line 93
    :goto_1
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    iget-object v0, p0, Loge;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const v2, 0x7f1401ae

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, v0, v2}, Lmrb;->e(Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->aK(Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Loge;->z:Logv;

    .line 2
    .line 3
    invoke-virtual {v0}, Logv;->b()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loge;->j()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final l(F)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpl-float v0, p1, v0

    .line 3
    .line 4
    if-lez v0, :cond_0

    .line 5
    .line 6
    iput p1, p0, Loge;->w:F

    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final m(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Loge;->A:Loff;

    .line 2
    .line 3
    iget-object v0, p0, Loff;->c:Logo;

    .line 4
    .line 5
    iget-object v1, p0, Loff;->d:Logx;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Loff;->e:Lohb;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    if-eq p1, v1, :cond_1

    .line 17
    .line 18
    iget v1, p0, Lohb;->a:I

    .line 19
    .line 20
    if-eq p1, v1, :cond_1

    .line 21
    .line 22
    if-ltz p1, :cond_0

    .line 23
    .line 24
    iput p1, p0, Lohb;->a:I

    .line 25
    .line 26
    :cond_0
    invoke-virtual {v0}, Ljx;->gO()V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final n(I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Loge;->e(Ljava/lang/Object;)Lofw;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    iput p1, v1, Lofw;->e:I

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Loge;->e(Ljava/lang/Object;)Lofw;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p1}, Logg;->gO()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Loge;->A:Loff;

    .line 16
    .line 17
    iget-object p1, p0, Loff;->c:Logo;

    .line 18
    .line 19
    iget-object p0, p0, Loff;->d:Logx;

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Ljx;->gO()V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final o()V
    .locals 6

    .line 1
    iget-object v0, p0, Loge;->u:Lofw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Loge;->m:Loem;

    .line 6
    .line 7
    iget-object v1, p0, Loge;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Loew;

    .line 14
    .line 15
    iget-object v2, p0, Loge;->q:Lohs;

    .line 16
    .line 17
    iget v3, p0, Loge;->e:I

    .line 18
    .line 19
    iget-boolean v4, p0, Loge;->f:Z

    .line 20
    .line 21
    iget-object v5, p0, Loge;->o:Lj$/util/Optional;

    .line 22
    .line 23
    invoke-static/range {v0 .. v5}, Lnrp;->r(Loem;Loew;Lohs;IZLj$/util/Optional;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v1, Ljap;

    .line 28
    .line 29
    const/16 v2, 0x12

    .line 30
    .line 31
    invoke-direct {v1, p0, v2}, Ljap;-><init>(Loge;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Loge;->b:Landroid/content/Context;

    .line 35
    .line 36
    invoke-static {p0}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-virtual {p0}, Llut;->r()Lycf;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    return-void
.end method

.method public final p(Lxaf;Ljava/lang/String;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Loge;->m:Loem;

    .line 2
    .line 3
    invoke-interface {p0, p2}, Loem;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p1, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final q(II)V
    .locals 7

    .line 1
    iget-object v0, p0, Loge;->t:Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const-string v1, "tryGoToCategory"

    .line 6
    .line 7
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView"

    .line 8
    .line 9
    const-string v3, "EmojiPickerBodyRecyclerView.java"

    .line 10
    .line 11
    if-gez p1, :cond_0

    .line 12
    .line 13
    sget-object v0, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ab:Lxhg;

    .line 14
    .line 15
    sget-object v4, Lood;->a:Lood;

    .line 16
    .line 17
    invoke-virtual {v0, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/16 v4, 0x8f

    .line 22
    .line 23
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "Invalid categoryIndex: %s"

    .line 30
    .line 31
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 36
    .line 37
    instance-of v5, v4, Lofw;

    .line 38
    .line 39
    iget-object v6, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 40
    .line 41
    if-eqz v5, :cond_2

    .line 42
    .line 43
    instance-of v5, v6, Landroid/support/v7/widget/GridLayoutManager;

    .line 44
    .line 45
    if-eqz v5, :cond_2

    .line 46
    .line 47
    check-cast v4, Lofw;

    .line 48
    .line 49
    invoke-virtual {v4}, Logg;->C()I

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    if-lt p1, v5, :cond_1

    .line 54
    .line 55
    sget-object v0, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ab:Lxhg;

    .line 56
    .line 57
    sget-object v5, Lood;->a:Lood;

    .line 58
    .line 59
    invoke-virtual {v0, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    const/16 v5, 0x98

    .line 64
    .line 65
    invoke-interface {v0, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lxhd;

    .line 70
    .line 71
    invoke-virtual {v4}, Logg;->C()I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    const-string v2, "Invalid categoryIndex: %s out of %s"

    .line 76
    .line 77
    invoke-interface {v0, v2, p1, v1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    invoke-virtual {v4, p1}, Logg;->A(I)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 86
    .line 87
    .line 88
    check-cast v6, Landroid/support/v7/widget/GridLayoutManager;

    .line 89
    .line 90
    const/4 v2, 0x0

    .line 91
    invoke-virtual {v6, v1, v2}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 92
    .line 93
    .line 94
    iput p1, v0, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerBodyRecyclerView;->ac:I

    .line 95
    .line 96
    :cond_2
    :goto_0
    iget-object p0, p0, Loge;->y:Logd;

    .line 97
    .line 98
    invoke-interface {p0, p1, p2}, Logd;->l(II)V

    .line 99
    .line 100
    .line 101
    return-void
.end method
