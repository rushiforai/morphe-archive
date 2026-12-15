.class public Landroid/support/v7/widget/Toolbar;
.super Landroid/view/ViewGroup;
.source "PG"

# interfaces
.implements Lbnq;


# instance fields
.field public A:Lfc;

.field public B:Z

.field public final C:Lluk;

.field private D:Landroid/widget/ImageButton;

.field private E:I

.field private F:I

.field private G:I

.field private H:I

.field private I:Landroid/content/res/ColorStateList;

.field private J:Landroid/content/res/ColorStateList;

.field private K:Z

.field private L:Z

.field private final M:Ljava/util/ArrayList;

.field private final N:[I

.field private O:Llu;

.field private P:Landroid/window/OnBackInvokedCallback;

.field private Q:Landroid/window/OnBackInvokedDispatcher;

.field private final R:Ljava/lang/Runnable;

.field private final S:Lacjv;

.field public a:Landroid/support/v7/widget/ActionMenuView;

.field public b:Landroid/widget/TextView;

.field public c:Landroid/widget/TextView;

.field public d:Landroid/widget/ImageView;

.field public e:Landroid/graphics/drawable/Drawable;

.field public f:Ljava/lang/CharSequence;

.field public g:Landroid/widget/ImageButton;

.field public h:Landroid/view/View;

.field public i:Landroid/content/Context;

.field public j:I

.field public k:I

.field public l:I

.field public m:I

.field public n:I

.field public o:I

.field public p:I

.field public q:I

.field public r:Lky;

.field public s:Ljava/lang/CharSequence;

.field public t:Ljava/lang/CharSequence;

.field public final u:Ljava/util/ArrayList;

.field public v:Ljava/util/ArrayList;

.field public w:Llp;

.field public x:Lgj;

.field public y:Lln;

.field public z:Lfo;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 452
    invoke-direct {p0, p1, v0}, Landroid/support/v7/widget/Toolbar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const v0, 0x7f040a68

    .line 451
    invoke-direct {p0, p1, p2, v0}, Landroid/support/v7/widget/Toolbar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 12

    .line 1
    invoke-direct {p0, p1, p2, p3}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 2
    .line 3
    .line 4
    const v0, 0x800013

    .line 5
    .line 6
    .line 7
    iput v0, p0, Landroid/support/v7/widget/Toolbar;->H:I

    .line 8
    .line 9
    new-instance v0, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->M:Ljava/util/ArrayList;

    .line 15
    .line 16
    new-instance v0, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 22
    .line 23
    const/4 v0, 0x2

    .line 24
    new-array v1, v0, [I

    .line 25
    .line 26
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->N:[I

    .line 27
    .line 28
    new-instance v1, Lluk;

    .line 29
    .line 30
    new-instance v2, Lan;

    .line 31
    .line 32
    const/16 v3, 0x12

    .line 33
    .line 34
    invoke-direct {v2, p0, v3}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-direct {v1, v2}, Lluk;-><init>(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->C:Lluk;

    .line 41
    .line 42
    new-instance v1, Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 45
    .line 46
    .line 47
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->v:Ljava/util/ArrayList;

    .line 48
    .line 49
    new-instance v1, Lacjv;

    .line 50
    .line 51
    const/4 v2, 0x0

    .line 52
    invoke-direct {v1, p0, v2}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->S:Lacjv;

    .line 56
    .line 57
    new-instance v1, Lan;

    .line 58
    .line 59
    const/16 v4, 0x13

    .line 60
    .line 61
    invoke-direct {v1, p0, v4, v2}, Lan;-><init>(Ljava/lang/Object;I[B)V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->R:Ljava/lang/Runnable;

    .line 65
    .line 66
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    sget-object v7, Ldo;->x:[I

    .line 71
    .line 72
    const/4 v2, 0x0

    .line 73
    invoke-static {v1, p2, v7, p3, v2}, Lyay;->B(Landroid/content/Context;Landroid/util/AttributeSet;[III)Lyay;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    iget-object v5, v1, Lyay;->a:Ljava/lang/Object;

    .line 78
    .line 79
    move-object v9, v5

    .line 80
    check-cast v9, Landroid/content/res/TypedArray;

    .line 81
    .line 82
    const/4 v11, 0x0

    .line 83
    move-object v5, p0

    .line 84
    move-object v6, p1

    .line 85
    move-object v8, p2

    .line 86
    move v10, p3

    .line 87
    invoke-static/range {v5 .. v11}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 88
    .line 89
    .line 90
    const/16 p0, 0x1c

    .line 91
    .line 92
    invoke-virtual {v1, p0, v2}, Lyay;->g(II)I

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->k:I

    .line 97
    .line 98
    invoke-virtual {v1, v4, v2}, Lyay;->g(II)I

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->l:I

    .line 103
    .line 104
    iget p0, v5, Landroid/support/v7/widget/Toolbar;->H:I

    .line 105
    .line 106
    invoke-virtual {v1, v2, p0}, Lyay;->e(II)I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->H:I

    .line 111
    .line 112
    const/16 p0, 0x30

    .line 113
    .line 114
    invoke-virtual {v1, v0, p0}, Lyay;->e(II)I

    .line 115
    .line 116
    .line 117
    move-result p0

    .line 118
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->m:I

    .line 119
    .line 120
    const/16 p0, 0x16

    .line 121
    .line 122
    invoke-virtual {v1, p0, v2}, Lyay;->b(II)I

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    const/16 p1, 0x1b

    .line 127
    .line 128
    invoke-virtual {v1, p1}, Lyay;->o(I)Z

    .line 129
    .line 130
    .line 131
    move-result p2

    .line 132
    if-eqz p2, :cond_0

    .line 133
    .line 134
    invoke-virtual {v1, p1, p0}, Lyay;->b(II)I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    :cond_0
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->q:I

    .line 139
    .line 140
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->p:I

    .line 141
    .line 142
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->o:I

    .line 143
    .line 144
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->n:I

    .line 145
    .line 146
    const/16 p0, 0x19

    .line 147
    .line 148
    const/4 p1, -0x1

    .line 149
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 150
    .line 151
    .line 152
    move-result p0

    .line 153
    if-ltz p0, :cond_1

    .line 154
    .line 155
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->n:I

    .line 156
    .line 157
    :cond_1
    const/16 p0, 0x18

    .line 158
    .line 159
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    if-ltz p0, :cond_2

    .line 164
    .line 165
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->o:I

    .line 166
    .line 167
    :cond_2
    const/16 p0, 0x1a

    .line 168
    .line 169
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    if-ltz p0, :cond_3

    .line 174
    .line 175
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->p:I

    .line 176
    .line 177
    :cond_3
    const/16 p0, 0x17

    .line 178
    .line 179
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 180
    .line 181
    .line 182
    move-result p0

    .line 183
    if-ltz p0, :cond_4

    .line 184
    .line 185
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->q:I

    .line 186
    .line 187
    :cond_4
    const/16 p0, 0xd

    .line 188
    .line 189
    invoke-virtual {v1, p0, p1}, Lyay;->c(II)I

    .line 190
    .line 191
    .line 192
    move-result p0

    .line 193
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->E:I

    .line 194
    .line 195
    const/16 p0, 0x9

    .line 196
    .line 197
    const/high16 p1, -0x80000000

    .line 198
    .line 199
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 200
    .line 201
    .line 202
    move-result p0

    .line 203
    const/4 p2, 0x5

    .line 204
    invoke-virtual {v1, p2, p1}, Lyay;->b(II)I

    .line 205
    .line 206
    .line 207
    move-result p2

    .line 208
    const/4 p3, 0x7

    .line 209
    invoke-virtual {v1, p3, v2}, Lyay;->c(II)I

    .line 210
    .line 211
    .line 212
    move-result p3

    .line 213
    const/16 v0, 0x8

    .line 214
    .line 215
    invoke-virtual {v1, v0, v2}, Lyay;->c(II)I

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    invoke-virtual {v5}, Landroid/support/v7/widget/Toolbar;->k()V

    .line 220
    .line 221
    .line 222
    iget-object v4, v5, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 223
    .line 224
    iput-boolean v2, v4, Lky;->h:Z

    .line 225
    .line 226
    if-eq p3, p1, :cond_5

    .line 227
    .line 228
    iput p3, v4, Lky;->e:I

    .line 229
    .line 230
    iput p3, v4, Lky;->a:I

    .line 231
    .line 232
    :cond_5
    if-eq v0, p1, :cond_6

    .line 233
    .line 234
    iput v0, v4, Lky;->f:I

    .line 235
    .line 236
    iput v0, v4, Lky;->b:I

    .line 237
    .line 238
    :cond_6
    if-ne p0, p1, :cond_7

    .line 239
    .line 240
    if-eq p2, p1, :cond_8

    .line 241
    .line 242
    :cond_7
    invoke-virtual {v4, p0, p2}, Lky;->a(II)V

    .line 243
    .line 244
    .line 245
    :cond_8
    const/16 p0, 0xa

    .line 246
    .line 247
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 248
    .line 249
    .line 250
    move-result p0

    .line 251
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->F:I

    .line 252
    .line 253
    const/4 p0, 0x6

    .line 254
    invoke-virtual {v1, p0, p1}, Lyay;->b(II)I

    .line 255
    .line 256
    .line 257
    move-result p0

    .line 258
    iput p0, v5, Landroid/support/v7/widget/Toolbar;->G:I

    .line 259
    .line 260
    const/4 p0, 0x4

    .line 261
    invoke-virtual {v1, p0}, Lyay;->i(I)Landroid/graphics/drawable/Drawable;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    iput-object p0, v5, Landroid/support/v7/widget/Toolbar;->e:Landroid/graphics/drawable/Drawable;

    .line 266
    .line 267
    const/4 p0, 0x3

    .line 268
    invoke-virtual {v1, p0}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    iput-object p0, v5, Landroid/support/v7/widget/Toolbar;->f:Ljava/lang/CharSequence;

    .line 273
    .line 274
    const/16 p0, 0x15

    .line 275
    .line 276
    invoke-virtual {v1, p0}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 281
    .line 282
    .line 283
    move-result p1

    .line 284
    if-nez p1, :cond_9

    .line 285
    .line 286
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->t(Ljava/lang/CharSequence;)V

    .line 287
    .line 288
    .line 289
    :cond_9
    invoke-virtual {v1, v3}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 294
    .line 295
    .line 296
    move-result p1

    .line 297
    if-nez p1, :cond_a

    .line 298
    .line 299
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->s(Ljava/lang/CharSequence;)V

    .line 300
    .line 301
    .line 302
    :cond_a
    invoke-virtual {v5}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    iput-object p0, v5, Landroid/support/v7/widget/Toolbar;->i:Landroid/content/Context;

    .line 307
    .line 308
    const/16 p0, 0x11

    .line 309
    .line 310
    invoke-virtual {v1, p0, v2}, Lyay;->g(II)I

    .line 311
    .line 312
    .line 313
    move-result p0

    .line 314
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->r(I)V

    .line 315
    .line 316
    .line 317
    const/16 p0, 0x10

    .line 318
    .line 319
    invoke-virtual {v1, p0}, Lyay;->i(I)Landroid/graphics/drawable/Drawable;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    if-eqz p0, :cond_b

    .line 324
    .line 325
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->p(Landroid/graphics/drawable/Drawable;)V

    .line 326
    .line 327
    .line 328
    :cond_b
    const/16 p0, 0xf

    .line 329
    .line 330
    invoke-virtual {v1, p0}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 335
    .line 336
    .line 337
    move-result p1

    .line 338
    if-nez p1, :cond_c

    .line 339
    .line 340
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->o(Ljava/lang/CharSequence;)V

    .line 341
    .line 342
    .line 343
    :cond_c
    const/16 p0, 0xb

    .line 344
    .line 345
    invoke-virtual {v1, p0}, Lyay;->i(I)Landroid/graphics/drawable/Drawable;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    if-eqz p0, :cond_d

    .line 350
    .line 351
    invoke-virtual {v5, p0}, Landroid/support/v7/widget/Toolbar;->m(Landroid/graphics/drawable/Drawable;)V

    .line 352
    .line 353
    .line 354
    :cond_d
    const/16 p0, 0xc

    .line 355
    .line 356
    invoke-virtual {v1, p0}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 361
    .line 362
    .line 363
    move-result p1

    .line 364
    if-nez p1, :cond_f

    .line 365
    .line 366
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 367
    .line 368
    .line 369
    move-result p1

    .line 370
    if-nez p1, :cond_e

    .line 371
    .line 372
    invoke-direct {v5}, Landroid/support/v7/widget/Toolbar;->I()V

    .line 373
    .line 374
    .line 375
    :cond_e
    iget-object p1, v5, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 376
    .line 377
    if-eqz p1, :cond_f

    .line 378
    .line 379
    invoke-virtual {p1, p0}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 380
    .line 381
    .line 382
    :cond_f
    const/16 p0, 0x1d

    .line 383
    .line 384
    invoke-virtual {v1, p0}, Lyay;->o(I)Z

    .line 385
    .line 386
    .line 387
    move-result p1

    .line 388
    if-eqz p1, :cond_10

    .line 389
    .line 390
    invoke-virtual {v1, p0}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    iput-object p0, v5, Landroid/support/v7/widget/Toolbar;->I:Landroid/content/res/ColorStateList;

    .line 395
    .line 396
    iget-object p1, v5, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 397
    .line 398
    if-eqz p1, :cond_10

    .line 399
    .line 400
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 401
    .line 402
    .line 403
    :cond_10
    const/16 p0, 0x14

    .line 404
    .line 405
    invoke-virtual {v1, p0}, Lyay;->o(I)Z

    .line 406
    .line 407
    .line 408
    move-result p1

    .line 409
    if-eqz p1, :cond_11

    .line 410
    .line 411
    invoke-virtual {v1, p0}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    iput-object p0, v5, Landroid/support/v7/widget/Toolbar;->J:Landroid/content/res/ColorStateList;

    .line 416
    .line 417
    iget-object p1, v5, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 418
    .line 419
    if-eqz p1, :cond_11

    .line 420
    .line 421
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 422
    .line 423
    .line 424
    :cond_11
    const/16 p0, 0xe

    .line 425
    .line 426
    invoke-virtual {v1, p0}, Lyay;->o(I)Z

    .line 427
    .line 428
    .line 429
    move-result p1

    .line 430
    if-eqz p1, :cond_12

    .line 431
    .line 432
    invoke-virtual {v1, p0, v2}, Lyay;->g(II)I

    .line 433
    .line 434
    .line 435
    move-result p0

    .line 436
    invoke-virtual {v5}, Landroid/support/v7/widget/Toolbar;->g()Landroid/view/MenuInflater;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    invoke-virtual {v5}, Landroid/support/v7/widget/Toolbar;->f()Landroid/view/Menu;

    .line 441
    .line 442
    .line 443
    move-result-object p2

    .line 444
    invoke-virtual {p1, p0, p2}, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V

    .line 445
    .line 446
    .line 447
    :cond_12
    invoke-virtual {v1}, Lyay;->m()V

    .line 448
    .line 449
    .line 450
    return-void
.end method

.method private final B(I)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p1, p0}, Landroid/view/Gravity;->getAbsoluteGravity(II)I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    and-int/lit8 p1, p1, 0x7

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    if-eq p1, v0, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x3

    .line 15
    if-eq p1, v1, :cond_1

    .line 16
    .line 17
    const/4 v2, 0x5

    .line 18
    if-eq p1, v2, :cond_1

    .line 19
    .line 20
    if-ne p0, v0, :cond_0

    .line 21
    .line 22
    move p1, v2

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move p1, v1

    .line 25
    :cond_1
    :goto_0
    return p1
.end method

.method private final C(Landroid/view/View;I)I
    .locals 6

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Llo;

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/4 v1, 0x0

    .line 12
    if-lez p2, :cond_0

    .line 13
    .line 14
    sub-int p2, p1, p2

    .line 15
    .line 16
    div-int/lit8 p2, p2, 0x2

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move p2, v1

    .line 20
    :goto_0
    iget v2, v0, Llo;->a:I

    .line 21
    .line 22
    and-int/lit8 v2, v2, 0x70

    .line 23
    .line 24
    const/16 v3, 0x10

    .line 25
    .line 26
    const/16 v4, 0x50

    .line 27
    .line 28
    const/16 v5, 0x30

    .line 29
    .line 30
    if-eq v2, v3, :cond_1

    .line 31
    .line 32
    if-eq v2, v5, :cond_1

    .line 33
    .line 34
    if-eq v2, v4, :cond_1

    .line 35
    .line 36
    iget v2, p0, Landroid/support/v7/widget/Toolbar;->H:I

    .line 37
    .line 38
    and-int/lit8 v2, v2, 0x70

    .line 39
    .line 40
    :cond_1
    if-eq v2, v5, :cond_5

    .line 41
    .line 42
    if-eq v2, v4, :cond_4

    .line 43
    .line 44
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getHeight()I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    sub-int v3, p0, p2

    .line 57
    .line 58
    sub-int/2addr v3, v2

    .line 59
    sub-int/2addr v3, p1

    .line 60
    div-int/lit8 v3, v3, 0x2

    .line 61
    .line 62
    iget v4, v0, Llo;->topMargin:I

    .line 63
    .line 64
    if-ge v3, v4, :cond_2

    .line 65
    .line 66
    iget v3, v0, Llo;->topMargin:I

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    sub-int/2addr p0, v2

    .line 70
    sub-int/2addr p0, p1

    .line 71
    sub-int/2addr p0, v3

    .line 72
    sub-int/2addr p0, p2

    .line 73
    iget p1, v0, Llo;->bottomMargin:I

    .line 74
    .line 75
    if-ge p0, p1, :cond_3

    .line 76
    .line 77
    iget p1, v0, Llo;->bottomMargin:I

    .line 78
    .line 79
    sub-int/2addr p1, p0

    .line 80
    sub-int/2addr v3, p1

    .line 81
    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    :cond_3
    :goto_1
    add-int/2addr p2, v3

    .line 86
    goto :goto_2

    .line 87
    :cond_4
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getHeight()I

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    sub-int/2addr v1, p0

    .line 96
    sub-int/2addr v1, p1

    .line 97
    iget p0, v0, Llo;->bottomMargin:I

    .line 98
    .line 99
    sub-int/2addr v1, p0

    .line 100
    sub-int p2, v1, p2

    .line 101
    .line 102
    goto :goto_2

    .line 103
    :cond_5
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 104
    .line 105
    .line 106
    move-result p0

    .line 107
    sub-int p2, p0, p2

    .line 108
    .line 109
    :goto_2
    return p2
.end method

.method private final D(Landroid/view/View;I[II)I
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Llo;

    .line 6
    .line 7
    iget v1, v0, Llo;->leftMargin:I

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    aget v3, p3, v2

    .line 11
    .line 12
    sub-int/2addr v1, v3

    .line 13
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    add-int/2addr p2, v3

    .line 18
    neg-int v1, v1

    .line 19
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    aput v1, p3, v2

    .line 24
    .line 25
    invoke-direct {p0, p1, p4}, Landroid/support/v7/widget/Toolbar;->C(Landroid/view/View;I)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 30
    .line 31
    .line 32
    move-result p3

    .line 33
    add-int p4, p2, p3

    .line 34
    .line 35
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    add-int/2addr v1, p0

    .line 40
    invoke-virtual {p1, p2, p0, p4, v1}, Landroid/view/View;->layout(IIII)V

    .line 41
    .line 42
    .line 43
    iget p0, v0, Llo;->rightMargin:I

    .line 44
    .line 45
    add-int/2addr p3, p0

    .line 46
    add-int/2addr p2, p3

    .line 47
    return p2
.end method

.method private final E(Landroid/view/View;I[II)I
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Llo;

    .line 6
    .line 7
    iget v1, v0, Llo;->rightMargin:I

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    aget v3, p3, v2

    .line 11
    .line 12
    sub-int/2addr v1, v3

    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    sub-int/2addr p2, v4

    .line 19
    neg-int v1, v1

    .line 20
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    aput v1, p3, v2

    .line 25
    .line 26
    invoke-direct {p0, p1, p4}, Landroid/support/v7/widget/Toolbar;->C(Landroid/view/View;I)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 31
    .line 32
    .line 33
    move-result p3

    .line 34
    sub-int p4, p2, p3

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    add-int/2addr v1, p0

    .line 41
    invoke-virtual {p1, p4, p0, p2, v1}, Landroid/view/View;->layout(IIII)V

    .line 42
    .line 43
    .line 44
    iget p0, v0, Llo;->leftMargin:I

    .line 45
    .line 46
    add-int/2addr p3, p0

    .line 47
    sub-int/2addr p2, p3

    .line 48
    return p2
.end method

.method private final F(Landroid/view/View;IIII[I)I
    .locals 7

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 6
    .line 7
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    aget v3, p6, v2

    .line 11
    .line 12
    sub-int/2addr v1, v3

    .line 13
    iget v3, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    aget v5, p6, v4

    .line 17
    .line 18
    sub-int/2addr v3, v5

    .line 19
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    add-int/2addr v5, v6

    .line 28
    neg-int v1, v1

    .line 29
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    aput v1, p6, v2

    .line 34
    .line 35
    neg-int v1, v3

    .line 36
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    aput v1, p6, v4

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingLeft()I

    .line 43
    .line 44
    .line 45
    move-result p6

    .line 46
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingRight()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    add-int/2addr p6, v1

    .line 51
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 52
    .line 53
    add-int/2addr p6, v5

    .line 54
    add-int/2addr p6, p3

    .line 55
    invoke-static {p2, p6, v1}, Landroid/support/v7/widget/Toolbar;->getChildMeasureSpec(III)I

    .line 56
    .line 57
    .line 58
    move-result p2

    .line 59
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 60
    .line 61
    .line 62
    move-result p3

    .line 63
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    add-int/2addr p3, p0

    .line 68
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 69
    .line 70
    add-int/2addr p3, p0

    .line 71
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 72
    .line 73
    add-int/2addr p3, p0

    .line 74
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->height:I

    .line 75
    .line 76
    add-int/2addr p3, p5

    .line 77
    invoke-static {p4, p3, p0}, Landroid/support/v7/widget/Toolbar;->getChildMeasureSpec(III)I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    invoke-virtual {p1, p2, p0}, Landroid/view/View;->measure(II)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    add-int/2addr p0, v5

    .line 89
    return p0
.end method

.method private final G(Ljava/util/List;I)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-static {p2, v2}, Landroid/view/Gravity;->getAbsoluteGravity(II)I

    .line 14
    .line 15
    .line 16
    move-result p2

    .line 17
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 18
    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    if-ne v0, v2, :cond_1

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :goto_0
    if-ltz v1, :cond_3

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/Toolbar;->getChildAt(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Llo;

    .line 35
    .line 36
    iget v3, v2, Llo;->b:I

    .line 37
    .line 38
    if-nez v3, :cond_0

    .line 39
    .line 40
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    iget v2, v2, Llo;->a:I

    .line 47
    .line 48
    invoke-direct {p0, v2}, Landroid/support/v7/widget/Toolbar;->B(I)I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    if-ne v2, p2, :cond_0

    .line 53
    .line 54
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    :cond_0
    :goto_1
    add-int/lit8 v1, v1, -0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    const/4 v0, 0x0

    .line 61
    :goto_2
    if-ge v0, v1, :cond_3

    .line 62
    .line 63
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->getChildAt(I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    check-cast v3, Llo;

    .line 72
    .line 73
    iget v4, v3, Llo;->b:I

    .line 74
    .line 75
    if-nez v4, :cond_2

    .line 76
    .line 77
    invoke-direct {p0, v2}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_2

    .line 82
    .line 83
    iget v3, v3, Llo;->a:I

    .line 84
    .line 85
    invoke-direct {p0, v3}, Landroid/support/v7/widget/Toolbar;->B(I)I

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    if-ne v3, p2, :cond_2

    .line 90
    .line 91
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :cond_3
    return-void
.end method

.method private final H(Landroid/view/View;Z)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Llo;

    .line 8
    .line 9
    invoke-direct {v0}, Llo;-><init>()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    invoke-static {v0}, Landroid/support/v7/widget/Toolbar;->z(Landroid/view/ViewGroup$LayoutParams;)Llo;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    check-cast v0, Llo;

    .line 25
    .line 26
    :goto_0
    const/4 v1, 0x1

    .line 27
    iput v1, v0, Llo;->b:I

    .line 28
    .line 29
    if-eqz p2, :cond_2

    .line 30
    .line 31
    iget-object p2, p0, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 32
    .line 33
    if-eqz p2, :cond_2

    .line 34
    .line 35
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_2
    invoke-virtual {p0, p1, v0}, Landroid/support/v7/widget/Toolbar;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 45
    .line 46
    .line 47
    :goto_1
    return-void
.end method

.method private final I()V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lgz;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Lgz;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method private final J()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lgy;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const/4 v2, 0x0

    .line 12
    const v3, 0x7f040a67

    .line 13
    .line 14
    .line 15
    invoke-direct {v0, v1, v2, v3}, Lgy;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 19
    .line 20
    new-instance v0, Llo;

    .line 21
    .line 22
    invoke-direct {v0}, Llo;-><init>()V

    .line 23
    .line 24
    .line 25
    iget v1, p0, Landroid/support/v7/widget/Toolbar;->m:I

    .line 26
    .line 27
    and-int/lit8 v1, v1, 0x70

    .line 28
    .line 29
    const v2, 0x800003

    .line 30
    .line 31
    .line 32
    or-int/2addr v1, v2

    .line 33
    iput v1, v0, Llo;->a:I

    .line 34
    .line 35
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Landroid/widget/ImageButton;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void
.end method

.method private final K(Landroid/view/View;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eq v0, p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method private final L(Landroid/view/View;)Z
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-ne v0, p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/16 p1, 0x8

    .line 14
    .line 15
    if-eq p0, p1, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method private static final M(Landroid/view/View;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginEnd()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    add-int/2addr v0, p0

    .line 16
    return v0
.end method

.method private static final N(Landroid/view/View;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 6
    .line 7
    iget v0, p0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 8
    .line 9
    iget p0, p0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 10
    .line 11
    add-int/2addr v0, p0

    .line 12
    return v0
.end method

.method private final O(Landroid/view/View;IIII)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingLeft()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingRight()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    add-int/2addr v1, v2

    .line 16
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 17
    .line 18
    add-int/2addr v1, v2

    .line 19
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 20
    .line 21
    add-int/2addr v1, v2

    .line 22
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 23
    .line 24
    add-int/2addr v1, p3

    .line 25
    invoke-static {p2, v1, v2}, Landroid/support/v7/widget/Toolbar;->getChildMeasureSpec(III)I

    .line 26
    .line 27
    .line 28
    move-result p2

    .line 29
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 30
    .line 31
    .line 32
    move-result p3

    .line 33
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    add-int/2addr p3, p0

    .line 38
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 39
    .line 40
    add-int/2addr p3, p0

    .line 41
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 42
    .line 43
    add-int/2addr p3, p0

    .line 44
    iget p0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->height:I

    .line 45
    .line 46
    invoke-static {p4, p3, p0}, Landroid/support/v7/widget/Toolbar;->getChildMeasureSpec(III)I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 51
    .line 52
    .line 53
    move-result p3

    .line 54
    const/high16 p4, 0x40000000    # 2.0f

    .line 55
    .line 56
    if-eq p3, p4, :cond_1

    .line 57
    .line 58
    if-ltz p5, :cond_1

    .line 59
    .line 60
    if-eqz p3, :cond_0

    .line 61
    .line 62
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    invoke-static {p0, p5}, Ljava/lang/Math;->min(II)I

    .line 67
    .line 68
    .line 69
    move-result p5

    .line 70
    :cond_0
    invoke-static {p5, p4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    :cond_1
    invoke-virtual {p1, p2, p0}, Landroid/view/View;->measure(II)V

    .line 75
    .line 76
    .line 77
    return-void
.end method

.method protected static final z(Landroid/view/ViewGroup$LayoutParams;)Llo;
    .locals 1

    .line 1
    instance-of v0, p0, Llo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Llo;

    .line 6
    .line 7
    check-cast p0, Llo;

    .line 8
    .line 9
    invoke-direct {v0, p0}, Llo;-><init>(Llo;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    instance-of v0, p0, Lbx;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    new-instance v0, Llo;

    .line 18
    .line 19
    check-cast p0, Lbx;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Llo;-><init>(Lbx;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    instance-of v0, p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 26
    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    new-instance v0, Llo;

    .line 30
    .line 31
    check-cast p0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 32
    .line 33
    invoke-direct {v0, p0}, Llo;-><init>(Landroid/view/ViewGroup$MarginLayoutParams;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    new-instance v0, Llo;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Llo;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 40
    .line 41
    .line 42
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final A()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f08042b

    .line 6
    .line 7
    .line 8
    invoke-static {v0, v1}, La;->bv(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->p(Landroid/graphics/drawable/Drawable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final a()I
    .locals 1

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lky;->g:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lky;->a:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget p0, p0, Lky;->b:I

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lky;->g:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lky;->b:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget p0, p0, Lky;->a:I

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final c()I
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lfe;->hasVisibleItems()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->a()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iget p0, p0, Landroid/support/v7/widget/Toolbar;->G:I

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->a()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    :goto_0
    return p0
.end method

.method protected final checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    instance-of p0, p1, Llo;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->e()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->b()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget p0, p0, Landroid/support/v7/widget/Toolbar;->F:I

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->b()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    :goto_0
    return p0
.end method

.method public final e()Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/widget/ImageButton;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final f()Landroid/view/Menu;
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->l()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 5
    .line 6
    iget-object v1, v0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 7
    .line 8
    if-nez v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->g()Landroid/view/Menu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    new-instance v1, Lln;

    .line 19
    .line 20
    invoke-direct {v1, p0}, Lln;-><init>(Landroid/support/v7/widget/Toolbar;)V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 24
    .line 25
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 26
    .line 27
    iget-object v1, v1, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 28
    .line 29
    invoke-virtual {v1}, Lgj;->o()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 33
    .line 34
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->i:Landroid/content/Context;

    .line 35
    .line 36
    check-cast v0, Lfe;

    .line 37
    .line 38
    invoke-virtual {v0, v1, v2}, Lfe;->h(Lfp;Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->u()V

    .line 42
    .line 43
    .line 44
    :cond_1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 45
    .line 46
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->g()Landroid/view/Menu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public final g()Landroid/view/MenuInflater;
    .locals 1

    .line 1
    new-instance v0, Len;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Len;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method protected final synthetic generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    new-instance p0, Llo;

    .line 2
    .line 3
    invoke-direct {p0}, Llo;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final bridge synthetic generateLayoutParams(Landroid/util/AttributeSet;)Landroid/view/ViewGroup$LayoutParams;
    .locals 1

    .line 1
    new-instance v0, Llo;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0, p1}, Llo;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method protected final bridge synthetic generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 11
    invoke-static {p1}, Landroid/support/v7/widget/Toolbar;->z(Landroid/view/ViewGroup$LayoutParams;)Llo;

    move-result-object p0

    return-object p0
.end method

.method public final h()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/widget/ImageButton;->getContentDescription()Ljava/lang/CharSequence;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final i()Ljava/util/ArrayList;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->f()Landroid/view/Menu;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const/4 v1, 0x0

    .line 11
    :goto_0
    invoke-interface {p0}, Landroid/view/Menu;->size()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-ge v1, v2, :cond_0

    .line 16
    .line 17
    invoke-interface {p0, v1}, Landroid/view/Menu;->getItem(I)Landroid/view/MenuItem;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-object v0
.end method

.method public final j()V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lln;->b:Lfg;

    .line 8
    .line 9
    :goto_0
    if-eqz p0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Lfg;->collapseActionView()Z

    .line 12
    .line 13
    .line 14
    :cond_1
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lky;

    .line 6
    .line 7
    invoke-direct {v0}, Lky;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/support/v7/widget/ActionMenuView;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Landroid/support/v7/widget/ActionMenuView;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 15
    .line 16
    iget v1, p0, Landroid/support/v7/widget/Toolbar;->j:I

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/ActionMenuView;->j(I)V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 22
    .line 23
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->S:Lacjv;

    .line 24
    .line 25
    iput-object v1, v0, Landroid/support/v7/widget/ActionMenuView;->e:Lacjv;

    .line 26
    .line 27
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->z:Lfo;

    .line 28
    .line 29
    new-instance v2, Lgn;

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    invoke-direct {v2, p0, v3}, Lgn;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Landroid/support/v7/widget/ActionMenuView;->i(Lfo;Lfc;)V

    .line 36
    .line 37
    .line 38
    new-instance v0, Llo;

    .line 39
    .line 40
    invoke-direct {v0}, Llo;-><init>()V

    .line 41
    .line 42
    .line 43
    iget v1, p0, Landroid/support/v7/widget/Toolbar;->m:I

    .line 44
    .line 45
    and-int/lit8 v1, v1, 0x70

    .line 46
    .line 47
    const v2, 0x800005

    .line 48
    .line 49
    .line 50
    or-int/2addr v1, v2

    .line 51
    iput v1, v0, Llo;->a:I

    .line 52
    .line 53
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 54
    .line 55
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/ActionMenuView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 59
    .line 60
    const/4 v1, 0x0

    .line 61
    invoke-direct {p0, v0, v1}, Landroid/support/v7/widget/Toolbar;->H(Landroid/view/View;Z)V

    .line 62
    .line 63
    .line 64
    :cond_0
    return-void
.end method

.method public final m(Landroid/graphics/drawable/Drawable;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/support/v7/widget/Toolbar;->I()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    invoke-direct {p0, v0, v1}, Landroid/support/v7/widget/Toolbar;->H(Landroid/view/View;Z)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->removeView(Landroid/view/View;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 37
    .line 38
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_0
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 44
    .line 45
    if-eqz p0, :cond_2

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 48
    .line 49
    .line 50
    :cond_2
    return-void
.end method

.method public final n(I)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p1}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p1, 0x0

    .line 13
    :goto_0
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/Toolbar;->o(Ljava/lang/CharSequence;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final o(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Landroid/support/v7/widget/Toolbar;->J()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Landroid/widget/ImageButton;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 18
    .line 19
    invoke-static {p0, p1}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method protected onAttachedToWindow()V
    .locals 0

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->u()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->R:Ljava/lang/Runnable;

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->u()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onHoverEvent(Landroid/view/MotionEvent;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/16 v2, 0x9

    .line 7
    .line 8
    if-ne v0, v2, :cond_0

    .line 9
    .line 10
    iput-boolean v1, p0, Landroid/support/v7/widget/Toolbar;->L:Z

    .line 11
    .line 12
    move v0, v2

    .line 13
    :cond_0
    iget-boolean v3, p0, Landroid/support/v7/widget/Toolbar;->L:Z

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    if-nez v3, :cond_1

    .line 17
    .line 18
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onHoverEvent(Landroid/view/MotionEvent;)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-ne v0, v2, :cond_1

    .line 23
    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    iput-boolean v4, p0, Landroid/support/v7/widget/Toolbar;->L:Z

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    move v2, v0

    .line 30
    :cond_2
    :goto_0
    const/16 p1, 0xa

    .line 31
    .line 32
    if-eq v2, p1, :cond_3

    .line 33
    .line 34
    const/4 p1, 0x3

    .line 35
    if-ne v2, p1, :cond_4

    .line 36
    .line 37
    :cond_3
    iput-boolean v1, p0, Landroid/support/v7/widget/Toolbar;->L:Z

    .line 38
    .line 39
    :cond_4
    return v4
.end method

.method protected onLayout(ZIIII)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getHeight()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getPaddingLeft()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getPaddingRight()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    sub-int v6, v2, v5

    .line 24
    .line 25
    iget-object v7, v0, Landroid/support/v7/widget/Toolbar;->N:[I

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 28
    .line 29
    .line 30
    move-result v8

    .line 31
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 32
    .line 33
    .line 34
    move-result v9

    .line 35
    const/4 v10, 0x1

    .line 36
    const/4 v11, 0x0

    .line 37
    aput v11, v7, v10

    .line 38
    .line 39
    aput v11, v7, v11

    .line 40
    .line 41
    sget-object v12, Lboz;->a:[I

    .line 42
    .line 43
    invoke-virtual {v0}, Landroid/view/View;->getMinimumHeight()I

    .line 44
    .line 45
    .line 46
    move-result v12

    .line 47
    if-ltz v12, :cond_0

    .line 48
    .line 49
    sub-int v13, p5, p3

    .line 50
    .line 51
    invoke-static {v12, v13}, Ljava/lang/Math;->min(II)I

    .line 52
    .line 53
    .line 54
    move-result v12

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    move v12, v11

    .line 57
    :goto_0
    if-ne v1, v10, :cond_1

    .line 58
    .line 59
    move v1, v10

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    move v1, v11

    .line 62
    :goto_1
    iget-object v13, v0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 63
    .line 64
    invoke-direct {v0, v13}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 65
    .line 66
    .line 67
    move-result v13

    .line 68
    if-eqz v13, :cond_3

    .line 69
    .line 70
    iget-object v13, v0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 71
    .line 72
    if-eqz v1, :cond_2

    .line 73
    .line 74
    invoke-direct {v0, v13, v6, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 75
    .line 76
    .line 77
    move-result v13

    .line 78
    move v14, v13

    .line 79
    move v13, v4

    .line 80
    goto :goto_3

    .line 81
    :cond_2
    invoke-direct {v0, v13, v4, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 82
    .line 83
    .line 84
    move-result v13

    .line 85
    goto :goto_2

    .line 86
    :cond_3
    move v13, v4

    .line 87
    :goto_2
    move v14, v6

    .line 88
    :goto_3
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 89
    .line 90
    invoke-direct {v0, v15}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 91
    .line 92
    .line 93
    move-result v15

    .line 94
    if-eqz v15, :cond_5

    .line 95
    .line 96
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 97
    .line 98
    if-eqz v1, :cond_4

    .line 99
    .line 100
    invoke-direct {v0, v15, v14, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 101
    .line 102
    .line 103
    move-result v14

    .line 104
    goto :goto_4

    .line 105
    :cond_4
    invoke-direct {v0, v15, v13, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 106
    .line 107
    .line 108
    move-result v13

    .line 109
    :cond_5
    :goto_4
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 110
    .line 111
    invoke-direct {v0, v15}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 112
    .line 113
    .line 114
    move-result v15

    .line 115
    if-eqz v15, :cond_7

    .line 116
    .line 117
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 118
    .line 119
    if-eqz v1, :cond_6

    .line 120
    .line 121
    invoke-direct {v0, v15, v13, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 122
    .line 123
    .line 124
    move-result v13

    .line 125
    goto :goto_5

    .line 126
    :cond_6
    invoke-direct {v0, v15, v14, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 127
    .line 128
    .line 129
    move-result v14

    .line 130
    :cond_7
    :goto_5
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 131
    .line 132
    .line 133
    move-result v15

    .line 134
    if-ne v15, v10, :cond_8

    .line 135
    .line 136
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->c()I

    .line 137
    .line 138
    .line 139
    move-result v15

    .line 140
    goto :goto_6

    .line 141
    :cond_8
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->d()I

    .line 142
    .line 143
    .line 144
    move-result v15

    .line 145
    :goto_6
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getLayoutDirection()I

    .line 146
    .line 147
    .line 148
    move-result v11

    .line 149
    if-ne v11, v10, :cond_9

    .line 150
    .line 151
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->d()I

    .line 152
    .line 153
    .line 154
    move-result v11

    .line 155
    goto :goto_7

    .line 156
    :cond_9
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->c()I

    .line 157
    .line 158
    .line 159
    move-result v11

    .line 160
    :goto_7
    move/from16 p2, v10

    .line 161
    .line 162
    sub-int v10, v15, v13

    .line 163
    .line 164
    move/from16 p3, v1

    .line 165
    .line 166
    const/4 v1, 0x0

    .line 167
    invoke-static {v1, v10}, Ljava/lang/Math;->max(II)I

    .line 168
    .line 169
    .line 170
    move-result v10

    .line 171
    aput v10, v7, v1

    .line 172
    .line 173
    sub-int v10, v6, v14

    .line 174
    .line 175
    sub-int v10, v11, v10

    .line 176
    .line 177
    invoke-static {v1, v10}, Ljava/lang/Math;->max(II)I

    .line 178
    .line 179
    .line 180
    move-result v10

    .line 181
    aput v10, v7, p2

    .line 182
    .line 183
    invoke-static {v13, v15}, Ljava/lang/Math;->max(II)I

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    sub-int/2addr v6, v11

    .line 188
    invoke-static {v14, v6}, Ljava/lang/Math;->min(II)I

    .line 189
    .line 190
    .line 191
    move-result v6

    .line 192
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 193
    .line 194
    invoke-direct {v0, v10}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    if-eqz v10, :cond_b

    .line 199
    .line 200
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 201
    .line 202
    if-eqz p3, :cond_a

    .line 203
    .line 204
    invoke-direct {v0, v10, v6, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 205
    .line 206
    .line 207
    move-result v6

    .line 208
    goto :goto_8

    .line 209
    :cond_a
    invoke-direct {v0, v10, v1, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 210
    .line 211
    .line 212
    move-result v1

    .line 213
    :cond_b
    :goto_8
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 214
    .line 215
    invoke-direct {v0, v10}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 216
    .line 217
    .line 218
    move-result v10

    .line 219
    if-eqz v10, :cond_d

    .line 220
    .line 221
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 222
    .line 223
    if-eqz p3, :cond_c

    .line 224
    .line 225
    invoke-direct {v0, v10, v6, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 226
    .line 227
    .line 228
    move-result v6

    .line 229
    goto :goto_9

    .line 230
    :cond_c
    invoke-direct {v0, v10, v1, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 231
    .line 232
    .line 233
    move-result v1

    .line 234
    :cond_d
    :goto_9
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 235
    .line 236
    invoke-direct {v0, v10}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 237
    .line 238
    .line 239
    move-result v10

    .line 240
    iget-object v11, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 241
    .line 242
    invoke-direct {v0, v11}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 243
    .line 244
    .line 245
    move-result v11

    .line 246
    if-eqz v10, :cond_e

    .line 247
    .line 248
    iget-object v13, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 249
    .line 250
    invoke-virtual {v13}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 251
    .line 252
    .line 253
    move-result-object v13

    .line 254
    check-cast v13, Llo;

    .line 255
    .line 256
    iget v14, v13, Llo;->topMargin:I

    .line 257
    .line 258
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 259
    .line 260
    invoke-virtual {v15}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 261
    .line 262
    .line 263
    move-result v15

    .line 264
    add-int/2addr v14, v15

    .line 265
    iget v13, v13, Llo;->bottomMargin:I

    .line 266
    .line 267
    add-int/2addr v13, v14

    .line 268
    goto :goto_a

    .line 269
    :cond_e
    const/4 v13, 0x0

    .line 270
    :goto_a
    if-eqz v11, :cond_f

    .line 271
    .line 272
    iget-object v14, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 273
    .line 274
    invoke-virtual {v14}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 275
    .line 276
    .line 277
    move-result-object v14

    .line 278
    check-cast v14, Llo;

    .line 279
    .line 280
    iget v15, v14, Llo;->topMargin:I

    .line 281
    .line 282
    move/from16 p4, v1

    .line 283
    .line 284
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 285
    .line 286
    invoke-virtual {v1}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 287
    .line 288
    .line 289
    move-result v1

    .line 290
    add-int/2addr v15, v1

    .line 291
    iget v1, v14, Llo;->bottomMargin:I

    .line 292
    .line 293
    add-int/2addr v15, v1

    .line 294
    add-int/2addr v13, v15

    .line 295
    goto :goto_b

    .line 296
    :cond_f
    move/from16 p4, v1

    .line 297
    .line 298
    :goto_b
    if-nez v10, :cond_11

    .line 299
    .line 300
    if-eqz v11, :cond_10

    .line 301
    .line 302
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 303
    .line 304
    goto :goto_c

    .line 305
    :cond_10
    move/from16 v1, p4

    .line 306
    .line 307
    move/from16 v16, v2

    .line 308
    .line 309
    goto/16 :goto_17

    .line 310
    .line 311
    :cond_11
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 312
    .line 313
    :goto_c
    if-eqz v11, :cond_12

    .line 314
    .line 315
    iget-object v14, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 316
    .line 317
    goto :goto_d

    .line 318
    :cond_12
    iget-object v14, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 319
    .line 320
    :goto_d
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    check-cast v1, Llo;

    .line 325
    .line 326
    invoke-virtual {v14}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 327
    .line 328
    .line 329
    move-result-object v14

    .line 330
    check-cast v14, Llo;

    .line 331
    .line 332
    if-eqz v10, :cond_13

    .line 333
    .line 334
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 335
    .line 336
    invoke-virtual {v15}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 337
    .line 338
    .line 339
    move-result v15

    .line 340
    if-gtz v15, :cond_14

    .line 341
    .line 342
    :cond_13
    if-eqz v11, :cond_15

    .line 343
    .line 344
    iget-object v15, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 345
    .line 346
    invoke-virtual {v15}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 347
    .line 348
    .line 349
    move-result v15

    .line 350
    if-lez v15, :cond_15

    .line 351
    .line 352
    :cond_14
    move/from16 v15, p2

    .line 353
    .line 354
    move/from16 v16, v2

    .line 355
    .line 356
    goto :goto_e

    .line 357
    :cond_15
    move/from16 v16, v2

    .line 358
    .line 359
    const/4 v15, 0x0

    .line 360
    :goto_e
    iget v2, v0, Landroid/support/v7/widget/Toolbar;->H:I

    .line 361
    .line 362
    and-int/lit8 v2, v2, 0x70

    .line 363
    .line 364
    move/from16 v17, v3

    .line 365
    .line 366
    const/16 v3, 0x30

    .line 367
    .line 368
    if-eq v2, v3, :cond_19

    .line 369
    .line 370
    const/16 v3, 0x50

    .line 371
    .line 372
    if-eq v2, v3, :cond_18

    .line 373
    .line 374
    sub-int v3, v17, v8

    .line 375
    .line 376
    sub-int/2addr v3, v9

    .line 377
    sub-int/2addr v3, v13

    .line 378
    div-int/lit8 v3, v3, 0x2

    .line 379
    .line 380
    iget v2, v1, Llo;->topMargin:I

    .line 381
    .line 382
    move/from16 p5, v2

    .line 383
    .line 384
    iget v2, v0, Landroid/support/v7/widget/Toolbar;->p:I

    .line 385
    .line 386
    add-int v2, p5, v2

    .line 387
    .line 388
    if-ge v3, v2, :cond_16

    .line 389
    .line 390
    iget v1, v1, Llo;->topMargin:I

    .line 391
    .line 392
    iget v2, v0, Landroid/support/v7/widget/Toolbar;->p:I

    .line 393
    .line 394
    add-int v3, v1, v2

    .line 395
    .line 396
    goto :goto_f

    .line 397
    :cond_16
    sub-int v2, v17, v9

    .line 398
    .line 399
    sub-int/2addr v2, v13

    .line 400
    sub-int/2addr v2, v3

    .line 401
    sub-int/2addr v2, v8

    .line 402
    iget v1, v1, Llo;->bottomMargin:I

    .line 403
    .line 404
    iget v9, v0, Landroid/support/v7/widget/Toolbar;->q:I

    .line 405
    .line 406
    add-int/2addr v1, v9

    .line 407
    if-ge v2, v1, :cond_17

    .line 408
    .line 409
    iget v1, v14, Llo;->bottomMargin:I

    .line 410
    .line 411
    iget v9, v0, Landroid/support/v7/widget/Toolbar;->q:I

    .line 412
    .line 413
    add-int/2addr v1, v9

    .line 414
    sub-int/2addr v1, v2

    .line 415
    sub-int/2addr v3, v1

    .line 416
    const/4 v1, 0x0

    .line 417
    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    .line 418
    .line 419
    .line 420
    move-result v3

    .line 421
    :cond_17
    :goto_f
    add-int/2addr v8, v3

    .line 422
    goto :goto_10

    .line 423
    :cond_18
    sub-int v3, v17, v9

    .line 424
    .line 425
    iget v1, v14, Llo;->bottomMargin:I

    .line 426
    .line 427
    sub-int/2addr v3, v1

    .line 428
    iget v1, v0, Landroid/support/v7/widget/Toolbar;->q:I

    .line 429
    .line 430
    sub-int/2addr v3, v1

    .line 431
    sub-int v8, v3, v13

    .line 432
    .line 433
    goto :goto_10

    .line 434
    :cond_19
    invoke-virtual {v0}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 435
    .line 436
    .line 437
    move-result v2

    .line 438
    iget v1, v1, Llo;->topMargin:I

    .line 439
    .line 440
    add-int/2addr v2, v1

    .line 441
    iget v1, v0, Landroid/support/v7/widget/Toolbar;->p:I

    .line 442
    .line 443
    add-int v8, v2, v1

    .line 444
    .line 445
    :goto_10
    if-eqz p3, :cond_1e

    .line 446
    .line 447
    if-eqz v15, :cond_1a

    .line 448
    .line 449
    iget v1, v0, Landroid/support/v7/widget/Toolbar;->n:I

    .line 450
    .line 451
    move/from16 v2, p2

    .line 452
    .line 453
    goto :goto_11

    .line 454
    :cond_1a
    const/4 v1, 0x0

    .line 455
    const/4 v2, 0x0

    .line 456
    :goto_11
    aget v3, v7, p2

    .line 457
    .line 458
    sub-int/2addr v1, v3

    .line 459
    const/4 v3, 0x0

    .line 460
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 461
    .line 462
    .line 463
    move-result v9

    .line 464
    sub-int/2addr v6, v9

    .line 465
    neg-int v1, v1

    .line 466
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 467
    .line 468
    .line 469
    move-result v1

    .line 470
    aput v1, v7, p2

    .line 471
    .line 472
    if-eqz v10, :cond_1b

    .line 473
    .line 474
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 475
    .line 476
    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 477
    .line 478
    .line 479
    move-result-object v1

    .line 480
    check-cast v1, Llo;

    .line 481
    .line 482
    iget-object v3, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 483
    .line 484
    invoke-virtual {v3}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 485
    .line 486
    .line 487
    move-result v3

    .line 488
    sub-int v3, v6, v3

    .line 489
    .line 490
    iget-object v9, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 491
    .line 492
    invoke-virtual {v9}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 493
    .line 494
    .line 495
    move-result v9

    .line 496
    add-int/2addr v9, v8

    .line 497
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 498
    .line 499
    invoke-virtual {v10, v3, v8, v6, v9}, Landroid/widget/TextView;->layout(IIII)V

    .line 500
    .line 501
    .line 502
    iget v8, v0, Landroid/support/v7/widget/Toolbar;->o:I

    .line 503
    .line 504
    sub-int/2addr v3, v8

    .line 505
    iget v1, v1, Llo;->bottomMargin:I

    .line 506
    .line 507
    add-int v8, v9, v1

    .line 508
    .line 509
    goto :goto_12

    .line 510
    :cond_1b
    move v3, v6

    .line 511
    :goto_12
    if-eqz v11, :cond_1c

    .line 512
    .line 513
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 514
    .line 515
    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 516
    .line 517
    .line 518
    move-result-object v1

    .line 519
    check-cast v1, Llo;

    .line 520
    .line 521
    iget v9, v1, Llo;->topMargin:I

    .line 522
    .line 523
    add-int/2addr v8, v9

    .line 524
    iget-object v9, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 525
    .line 526
    invoke-virtual {v9}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 527
    .line 528
    .line 529
    move-result v9

    .line 530
    sub-int v9, v6, v9

    .line 531
    .line 532
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 533
    .line 534
    invoke-virtual {v10}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 535
    .line 536
    .line 537
    move-result v10

    .line 538
    add-int/2addr v10, v8

    .line 539
    iget-object v11, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 540
    .line 541
    invoke-virtual {v11, v9, v8, v6, v10}, Landroid/widget/TextView;->layout(IIII)V

    .line 542
    .line 543
    .line 544
    iget v8, v0, Landroid/support/v7/widget/Toolbar;->o:I

    .line 545
    .line 546
    sub-int v8, v6, v8

    .line 547
    .line 548
    iget v1, v1, Llo;->bottomMargin:I

    .line 549
    .line 550
    goto :goto_13

    .line 551
    :cond_1c
    move v8, v6

    .line 552
    :goto_13
    if-eqz v2, :cond_1d

    .line 553
    .line 554
    invoke-static {v3, v8}, Ljava/lang/Math;->min(II)I

    .line 555
    .line 556
    .line 557
    move-result v1

    .line 558
    move v6, v1

    .line 559
    :cond_1d
    move/from16 v1, p4

    .line 560
    .line 561
    goto/16 :goto_17

    .line 562
    .line 563
    :cond_1e
    if-eqz v15, :cond_1f

    .line 564
    .line 565
    iget v1, v0, Landroid/support/v7/widget/Toolbar;->n:I

    .line 566
    .line 567
    move/from16 v2, p2

    .line 568
    .line 569
    goto :goto_14

    .line 570
    :cond_1f
    const/4 v1, 0x0

    .line 571
    const/4 v2, 0x0

    .line 572
    :goto_14
    const/4 v3, 0x0

    .line 573
    aget v9, v7, v3

    .line 574
    .line 575
    sub-int/2addr v1, v9

    .line 576
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 577
    .line 578
    .line 579
    move-result v9

    .line 580
    add-int v9, p4, v9

    .line 581
    .line 582
    neg-int v1, v1

    .line 583
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 584
    .line 585
    .line 586
    move-result v1

    .line 587
    aput v1, v7, v3

    .line 588
    .line 589
    if-eqz v10, :cond_20

    .line 590
    .line 591
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 592
    .line 593
    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 594
    .line 595
    .line 596
    move-result-object v1

    .line 597
    check-cast v1, Llo;

    .line 598
    .line 599
    iget-object v3, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 600
    .line 601
    invoke-virtual {v3}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 602
    .line 603
    .line 604
    move-result v3

    .line 605
    add-int/2addr v3, v9

    .line 606
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 607
    .line 608
    invoke-virtual {v10}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 609
    .line 610
    .line 611
    move-result v10

    .line 612
    add-int/2addr v10, v8

    .line 613
    iget-object v13, v0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 614
    .line 615
    invoke-virtual {v13, v9, v8, v3, v10}, Landroid/widget/TextView;->layout(IIII)V

    .line 616
    .line 617
    .line 618
    iget v8, v0, Landroid/support/v7/widget/Toolbar;->o:I

    .line 619
    .line 620
    add-int/2addr v3, v8

    .line 621
    iget v1, v1, Llo;->bottomMargin:I

    .line 622
    .line 623
    add-int v8, v10, v1

    .line 624
    .line 625
    goto :goto_15

    .line 626
    :cond_20
    move v3, v9

    .line 627
    :goto_15
    if-eqz v11, :cond_21

    .line 628
    .line 629
    iget-object v1, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 630
    .line 631
    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 632
    .line 633
    .line 634
    move-result-object v1

    .line 635
    check-cast v1, Llo;

    .line 636
    .line 637
    iget v10, v1, Llo;->topMargin:I

    .line 638
    .line 639
    add-int/2addr v8, v10

    .line 640
    iget-object v10, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 641
    .line 642
    invoke-virtual {v10}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 643
    .line 644
    .line 645
    move-result v10

    .line 646
    add-int/2addr v10, v9

    .line 647
    iget-object v11, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 648
    .line 649
    invoke-virtual {v11}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 650
    .line 651
    .line 652
    move-result v11

    .line 653
    add-int/2addr v11, v8

    .line 654
    iget-object v13, v0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 655
    .line 656
    invoke-virtual {v13, v9, v8, v10, v11}, Landroid/widget/TextView;->layout(IIII)V

    .line 657
    .line 658
    .line 659
    iget v8, v0, Landroid/support/v7/widget/Toolbar;->o:I

    .line 660
    .line 661
    add-int/2addr v10, v8

    .line 662
    iget v1, v1, Llo;->bottomMargin:I

    .line 663
    .line 664
    goto :goto_16

    .line 665
    :cond_21
    move v10, v9

    .line 666
    :goto_16
    if-eqz v2, :cond_22

    .line 667
    .line 668
    invoke-static {v3, v10}, Ljava/lang/Math;->max(II)I

    .line 669
    .line 670
    .line 671
    move-result v1

    .line 672
    goto :goto_17

    .line 673
    :cond_22
    move v1, v9

    .line 674
    :goto_17
    iget-object v2, v0, Landroid/support/v7/widget/Toolbar;->M:Ljava/util/ArrayList;

    .line 675
    .line 676
    const/4 v3, 0x3

    .line 677
    invoke-direct {v0, v2, v3}, Landroid/support/v7/widget/Toolbar;->G(Ljava/util/List;I)V

    .line 678
    .line 679
    .line 680
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 681
    .line 682
    .line 683
    move-result v3

    .line 684
    move v8, v1

    .line 685
    const/4 v1, 0x0

    .line 686
    :goto_18
    if-ge v1, v3, :cond_23

    .line 687
    .line 688
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    move-result-object v9

    .line 692
    check-cast v9, Landroid/view/View;

    .line 693
    .line 694
    invoke-direct {v0, v9, v8, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 695
    .line 696
    .line 697
    move-result v8

    .line 698
    add-int/lit8 v1, v1, 0x1

    .line 699
    .line 700
    goto :goto_18

    .line 701
    :cond_23
    const/4 v1, 0x5

    .line 702
    invoke-direct {v0, v2, v1}, Landroid/support/v7/widget/Toolbar;->G(Ljava/util/List;I)V

    .line 703
    .line 704
    .line 705
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 706
    .line 707
    .line 708
    move-result v1

    .line 709
    const/4 v3, 0x0

    .line 710
    :goto_19
    if-ge v3, v1, :cond_24

    .line 711
    .line 712
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    move-result-object v9

    .line 716
    check-cast v9, Landroid/view/View;

    .line 717
    .line 718
    invoke-direct {v0, v9, v6, v7, v12}, Landroid/support/v7/widget/Toolbar;->E(Landroid/view/View;I[II)I

    .line 719
    .line 720
    .line 721
    move-result v6

    .line 722
    add-int/lit8 v3, v3, 0x1

    .line 723
    .line 724
    goto :goto_19

    .line 725
    :cond_24
    move/from16 v3, p2

    .line 726
    .line 727
    invoke-direct {v0, v2, v3}, Landroid/support/v7/widget/Toolbar;->G(Ljava/util/List;I)V

    .line 728
    .line 729
    .line 730
    const/4 v1, 0x0

    .line 731
    aget v9, v7, v1

    .line 732
    .line 733
    aget v1, v7, v3

    .line 734
    .line 735
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 736
    .line 737
    .line 738
    move-result v3

    .line 739
    move v10, v1

    .line 740
    move v11, v9

    .line 741
    const/4 v1, 0x0

    .line 742
    const/4 v9, 0x0

    .line 743
    :goto_1a
    if-ge v1, v3, :cond_25

    .line 744
    .line 745
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    move-result-object v13

    .line 749
    check-cast v13, Landroid/view/View;

    .line 750
    .line 751
    invoke-virtual {v13}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 752
    .line 753
    .line 754
    move-result-object v14

    .line 755
    check-cast v14, Llo;

    .line 756
    .line 757
    iget v15, v14, Llo;->leftMargin:I

    .line 758
    .line 759
    sub-int/2addr v15, v11

    .line 760
    iget v11, v14, Llo;->rightMargin:I

    .line 761
    .line 762
    sub-int/2addr v11, v10

    .line 763
    const/4 v10, 0x0

    .line 764
    invoke-static {v10, v15}, Ljava/lang/Math;->max(II)I

    .line 765
    .line 766
    .line 767
    move-result v14

    .line 768
    invoke-static {v10, v11}, Ljava/lang/Math;->max(II)I

    .line 769
    .line 770
    .line 771
    move-result v17

    .line 772
    neg-int v15, v15

    .line 773
    invoke-static {v10, v15}, Ljava/lang/Math;->max(II)I

    .line 774
    .line 775
    .line 776
    move-result v15

    .line 777
    neg-int v11, v11

    .line 778
    invoke-static {v10, v11}, Ljava/lang/Math;->max(II)I

    .line 779
    .line 780
    .line 781
    move-result v11

    .line 782
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 783
    .line 784
    .line 785
    move-result v13

    .line 786
    add-int/2addr v14, v13

    .line 787
    add-int v14, v14, v17

    .line 788
    .line 789
    add-int/2addr v9, v14

    .line 790
    add-int/lit8 v1, v1, 0x1

    .line 791
    .line 792
    move v10, v11

    .line 793
    move v11, v15

    .line 794
    goto :goto_1a

    .line 795
    :cond_25
    const/4 v10, 0x0

    .line 796
    sub-int v1, v16, v4

    .line 797
    .line 798
    sub-int/2addr v1, v5

    .line 799
    div-int/lit8 v1, v1, 0x2

    .line 800
    .line 801
    add-int/2addr v4, v1

    .line 802
    div-int/lit8 v1, v9, 0x2

    .line 803
    .line 804
    sub-int/2addr v4, v1

    .line 805
    add-int/2addr v9, v4

    .line 806
    if-lt v4, v8, :cond_27

    .line 807
    .line 808
    if-le v9, v6, :cond_26

    .line 809
    .line 810
    sub-int/2addr v9, v6

    .line 811
    sub-int v8, v4, v9

    .line 812
    .line 813
    goto :goto_1b

    .line 814
    :cond_26
    move v8, v4

    .line 815
    :cond_27
    :goto_1b
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 816
    .line 817
    .line 818
    move-result v1

    .line 819
    move v11, v10

    .line 820
    :goto_1c
    if-ge v11, v1, :cond_28

    .line 821
    .line 822
    invoke-virtual {v2, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 823
    .line 824
    .line 825
    move-result-object v3

    .line 826
    check-cast v3, Landroid/view/View;

    .line 827
    .line 828
    invoke-direct {v0, v3, v8, v7, v12}, Landroid/support/v7/widget/Toolbar;->D(Landroid/view/View;I[II)I

    .line 829
    .line 830
    .line 831
    move-result v8

    .line 832
    add-int/lit8 v11, v11, 0x1

    .line 833
    .line 834
    goto :goto_1c

    .line 835
    :cond_28
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 836
    .line 837
    .line 838
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 11

    .line 1
    invoke-static {p0}, Lly;->a(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    xor-int/lit8 v1, v0, 0x1

    .line 6
    .line 7
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 8
    .line 9
    invoke-direct {p0, v2}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x0

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v5, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 17
    .line 18
    const/4 v7, 0x0

    .line 19
    iget v9, p0, Landroid/support/v7/widget/Toolbar;->E:I

    .line 20
    .line 21
    move-object v4, p0

    .line 22
    move v6, p1

    .line 23
    move v8, p2

    .line 24
    invoke-direct/range {v4 .. v9}, Landroid/support/v7/widget/Toolbar;->O(Landroid/view/View;IIII)V

    .line 25
    .line 26
    .line 27
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/widget/ImageButton;->getMeasuredWidth()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    iget-object p1, v4, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 34
    .line 35
    invoke-static {p1}, Landroid/support/v7/widget/Toolbar;->M(Landroid/view/View;)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    add-int/2addr p0, p1

    .line 40
    iget-object p1, v4, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 41
    .line 42
    invoke-virtual {p1}, Landroid/widget/ImageButton;->getMeasuredHeight()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    iget-object p2, v4, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 47
    .line 48
    invoke-static {p2}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    add-int/2addr p1, p2

    .line 53
    invoke-static {v3, p1}, Ljava/lang/Math;->max(II)I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    iget-object p2, v4, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 58
    .line 59
    invoke-virtual {p2}, Landroid/widget/ImageButton;->getMeasuredState()I

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    invoke-static {v3, p2}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 64
    .line 65
    .line 66
    move-result p2

    .line 67
    goto :goto_0

    .line 68
    :cond_0
    move-object v4, p0

    .line 69
    move v6, p1

    .line 70
    move v8, p2

    .line 71
    move p0, v3

    .line 72
    move p1, p0

    .line 73
    move p2, p1

    .line 74
    :goto_0
    iget-object v2, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 75
    .line 76
    invoke-direct {v4, v2}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    if-eqz v2, :cond_1

    .line 81
    .line 82
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 83
    .line 84
    const/4 v7, 0x0

    .line 85
    iget v9, v4, Landroid/support/v7/widget/Toolbar;->E:I

    .line 86
    .line 87
    invoke-direct/range {v4 .. v9}, Landroid/support/v7/widget/Toolbar;->O(Landroid/view/View;IIII)V

    .line 88
    .line 89
    .line 90
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 91
    .line 92
    invoke-virtual {p0}, Landroid/widget/ImageButton;->getMeasuredWidth()I

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    iget-object v2, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 97
    .line 98
    invoke-static {v2}, Landroid/support/v7/widget/Toolbar;->M(Landroid/view/View;)I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    add-int/2addr p0, v2

    .line 103
    iget-object v2, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 104
    .line 105
    invoke-virtual {v2}, Landroid/widget/ImageButton;->getMeasuredHeight()I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 110
    .line 111
    invoke-static {v5}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 112
    .line 113
    .line 114
    move-result v5

    .line 115
    add-int/2addr v2, v5

    .line 116
    invoke-static {p1, v2}, Ljava/lang/Math;->max(II)I

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    iget-object v2, v4, Landroid/support/v7/widget/Toolbar;->g:Landroid/widget/ImageButton;

    .line 121
    .line 122
    invoke-virtual {v2}, Landroid/widget/ImageButton;->getMeasuredState()I

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    invoke-static {p2, v2}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    :cond_1
    iget-object v10, v4, Landroid/support/v7/widget/Toolbar;->N:[I

    .line 131
    .line 132
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->d()I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    invoke-static {v2, p0}, Ljava/lang/Math;->max(II)I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    sub-int/2addr v2, p0

    .line 141
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    aput p0, v10, v0

    .line 146
    .line 147
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 148
    .line 149
    invoke-direct {v4, p0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 150
    .line 151
    .line 152
    move-result p0

    .line 153
    if-eqz p0, :cond_2

    .line 154
    .line 155
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 156
    .line 157
    iget v9, v4, Landroid/support/v7/widget/Toolbar;->E:I

    .line 158
    .line 159
    invoke-direct/range {v4 .. v9}, Landroid/support/v7/widget/Toolbar;->O(Landroid/view/View;IIII)V

    .line 160
    .line 161
    .line 162
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 163
    .line 164
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getMeasuredWidth()I

    .line 165
    .line 166
    .line 167
    move-result p0

    .line 168
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 169
    .line 170
    invoke-static {v0}, Landroid/support/v7/widget/Toolbar;->M(Landroid/view/View;)I

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    add-int/2addr p0, v0

    .line 175
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 176
    .line 177
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getMeasuredHeight()I

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    iget-object v2, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 182
    .line 183
    invoke-static {v2}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 184
    .line 185
    .line 186
    move-result v2

    .line 187
    add-int/2addr v0, v2

    .line 188
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 189
    .line 190
    .line 191
    move-result p1

    .line 192
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 193
    .line 194
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getMeasuredState()I

    .line 195
    .line 196
    .line 197
    move-result v0

    .line 198
    invoke-static {p2, v0}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 199
    .line 200
    .line 201
    move-result p2

    .line 202
    goto :goto_1

    .line 203
    :cond_2
    move p0, v3

    .line 204
    :goto_1
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->c()I

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 209
    .line 210
    .line 211
    move-result v2

    .line 212
    add-int/2addr v7, v2

    .line 213
    sub-int/2addr v0, p0

    .line 214
    invoke-static {v3, v0}, Ljava/lang/Math;->max(II)I

    .line 215
    .line 216
    .line 217
    move-result p0

    .line 218
    aput p0, v10, v1

    .line 219
    .line 220
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 221
    .line 222
    invoke-direct {v4, p0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 223
    .line 224
    .line 225
    move-result p0

    .line 226
    if-eqz p0, :cond_3

    .line 227
    .line 228
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 229
    .line 230
    const/4 v9, 0x0

    .line 231
    invoke-direct/range {v4 .. v10}, Landroid/support/v7/widget/Toolbar;->F(Landroid/view/View;IIII[I)I

    .line 232
    .line 233
    .line 234
    move-result p0

    .line 235
    add-int/2addr v7, p0

    .line 236
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 237
    .line 238
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredHeight()I

    .line 239
    .line 240
    .line 241
    move-result p0

    .line 242
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 243
    .line 244
    invoke-static {v0}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    add-int/2addr p0, v0

    .line 249
    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    .line 250
    .line 251
    .line 252
    move-result p1

    .line 253
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->h:Landroid/view/View;

    .line 254
    .line 255
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredState()I

    .line 256
    .line 257
    .line 258
    move-result p0

    .line 259
    invoke-static {p2, p0}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 260
    .line 261
    .line 262
    move-result p2

    .line 263
    :cond_3
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 264
    .line 265
    invoke-direct {v4, p0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 266
    .line 267
    .line 268
    move-result p0

    .line 269
    if-eqz p0, :cond_4

    .line 270
    .line 271
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 272
    .line 273
    const/4 v9, 0x0

    .line 274
    invoke-direct/range {v4 .. v10}, Landroid/support/v7/widget/Toolbar;->F(Landroid/view/View;IIII[I)I

    .line 275
    .line 276
    .line 277
    move-result p0

    .line 278
    add-int/2addr v7, p0

    .line 279
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 280
    .line 281
    invoke-virtual {p0}, Landroid/widget/ImageView;->getMeasuredHeight()I

    .line 282
    .line 283
    .line 284
    move-result p0

    .line 285
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 286
    .line 287
    invoke-static {v0}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    add-int/2addr p0, v0

    .line 292
    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    .line 293
    .line 294
    .line 295
    move-result p1

    .line 296
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->d:Landroid/widget/ImageView;

    .line 297
    .line 298
    invoke-virtual {p0}, Landroid/widget/ImageView;->getMeasuredState()I

    .line 299
    .line 300
    .line 301
    move-result p0

    .line 302
    invoke-static {p2, p0}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 303
    .line 304
    .line 305
    move-result p2

    .line 306
    :cond_4
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getChildCount()I

    .line 307
    .line 308
    .line 309
    move-result p0

    .line 310
    move v0, v3

    .line 311
    :goto_2
    if-ge v0, p0, :cond_6

    .line 312
    .line 313
    invoke-virtual {v4, v0}, Landroid/support/v7/widget/Toolbar;->getChildAt(I)Landroid/view/View;

    .line 314
    .line 315
    .line 316
    move-result-object v5

    .line 317
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    check-cast v1, Llo;

    .line 322
    .line 323
    iget v1, v1, Llo;->b:I

    .line 324
    .line 325
    if-nez v1, :cond_5

    .line 326
    .line 327
    invoke-direct {v4, v5}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 328
    .line 329
    .line 330
    move-result v1

    .line 331
    if-eqz v1, :cond_5

    .line 332
    .line 333
    const/4 v9, 0x0

    .line 334
    invoke-direct/range {v4 .. v10}, Landroid/support/v7/widget/Toolbar;->F(Landroid/view/View;IIII[I)I

    .line 335
    .line 336
    .line 337
    move-result v1

    .line 338
    move v2, v7

    .line 339
    add-int v7, v2, v1

    .line 340
    .line 341
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredHeight()I

    .line 342
    .line 343
    .line 344
    move-result v1

    .line 345
    invoke-static {v5}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 346
    .line 347
    .line 348
    move-result v2

    .line 349
    add-int/2addr v1, v2

    .line 350
    invoke-static {p1, v1}, Ljava/lang/Math;->max(II)I

    .line 351
    .line 352
    .line 353
    move-result p1

    .line 354
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredState()I

    .line 355
    .line 356
    .line 357
    move-result v1

    .line 358
    invoke-static {p2, v1}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 359
    .line 360
    .line 361
    move-result p2

    .line 362
    goto :goto_3

    .line 363
    :cond_5
    move v2, v7

    .line 364
    move v7, v2

    .line 365
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 366
    .line 367
    goto :goto_2

    .line 368
    :cond_6
    move v2, v7

    .line 369
    iget p0, v4, Landroid/support/v7/widget/Toolbar;->p:I

    .line 370
    .line 371
    iget v0, v4, Landroid/support/v7/widget/Toolbar;->q:I

    .line 372
    .line 373
    add-int v9, p0, v0

    .line 374
    .line 375
    iget p0, v4, Landroid/support/v7/widget/Toolbar;->n:I

    .line 376
    .line 377
    iget v0, v4, Landroid/support/v7/widget/Toolbar;->o:I

    .line 378
    .line 379
    add-int/2addr p0, v0

    .line 380
    iget-object v0, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 381
    .line 382
    invoke-direct {v4, v0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 383
    .line 384
    .line 385
    move-result v0

    .line 386
    if-eqz v0, :cond_7

    .line 387
    .line 388
    add-int v7, v2, p0

    .line 389
    .line 390
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 391
    .line 392
    invoke-direct/range {v4 .. v10}, Landroid/support/v7/widget/Toolbar;->F(Landroid/view/View;IIII[I)I

    .line 393
    .line 394
    .line 395
    move v0, v9

    .line 396
    iget-object v1, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 397
    .line 398
    invoke-virtual {v1}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 399
    .line 400
    .line 401
    move-result v1

    .line 402
    iget-object v3, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 403
    .line 404
    invoke-static {v3}, Landroid/support/v7/widget/Toolbar;->M(Landroid/view/View;)I

    .line 405
    .line 406
    .line 407
    move-result v3

    .line 408
    add-int/2addr v3, v1

    .line 409
    iget-object v1, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 410
    .line 411
    invoke-virtual {v1}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 412
    .line 413
    .line 414
    move-result v1

    .line 415
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 416
    .line 417
    invoke-static {v5}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 418
    .line 419
    .line 420
    move-result v5

    .line 421
    add-int/2addr v1, v5

    .line 422
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 423
    .line 424
    invoke-virtual {v5}, Landroid/widget/TextView;->getMeasuredState()I

    .line 425
    .line 426
    .line 427
    move-result v5

    .line 428
    invoke-static {p2, v5}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 429
    .line 430
    .line 431
    move-result p2

    .line 432
    goto :goto_4

    .line 433
    :cond_7
    move v0, v9

    .line 434
    move v1, v3

    .line 435
    :goto_4
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 436
    .line 437
    invoke-direct {v4, v5}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 438
    .line 439
    .line 440
    move-result v5

    .line 441
    if-eqz v5, :cond_8

    .line 442
    .line 443
    add-int v7, v2, p0

    .line 444
    .line 445
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 446
    .line 447
    add-int v9, v1, v0

    .line 448
    .line 449
    invoke-direct/range {v4 .. v10}, Landroid/support/v7/widget/Toolbar;->F(Landroid/view/View;IIII[I)I

    .line 450
    .line 451
    .line 452
    move-result p0

    .line 453
    invoke-static {v3, p0}, Ljava/lang/Math;->max(II)I

    .line 454
    .line 455
    .line 456
    move-result v3

    .line 457
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 458
    .line 459
    invoke-virtual {p0}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 460
    .line 461
    .line 462
    move-result p0

    .line 463
    iget-object v5, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 464
    .line 465
    invoke-static {v5}, Landroid/support/v7/widget/Toolbar;->N(Landroid/view/View;)I

    .line 466
    .line 467
    .line 468
    move-result v5

    .line 469
    add-int/2addr p0, v5

    .line 470
    add-int/2addr v1, p0

    .line 471
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 472
    .line 473
    invoke-virtual {p0}, Landroid/widget/TextView;->getMeasuredState()I

    .line 474
    .line 475
    .line 476
    move-result p0

    .line 477
    invoke-static {p2, p0}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 478
    .line 479
    .line 480
    move-result p2

    .line 481
    :cond_8
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 482
    .line 483
    invoke-direct {v4, p0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 484
    .line 485
    .line 486
    move-result p0

    .line 487
    if-nez p0, :cond_9

    .line 488
    .line 489
    iget-object p0, v4, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 490
    .line 491
    invoke-direct {v4, p0}, Landroid/support/v7/widget/Toolbar;->L(Landroid/view/View;)Z

    .line 492
    .line 493
    .line 494
    move-result p0

    .line 495
    if-eqz p0, :cond_a

    .line 496
    .line 497
    :cond_9
    add-int/2addr v1, v0

    .line 498
    :cond_a
    add-int v7, v2, v3

    .line 499
    .line 500
    invoke-static {p1, v1}, Ljava/lang/Math;->max(II)I

    .line 501
    .line 502
    .line 503
    move-result p0

    .line 504
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getPaddingLeft()I

    .line 505
    .line 506
    .line 507
    move-result p1

    .line 508
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getPaddingRight()I

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    add-int/2addr p1, v0

    .line 513
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 514
    .line 515
    .line 516
    move-result v0

    .line 517
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 518
    .line 519
    .line 520
    move-result v1

    .line 521
    add-int/2addr v0, v1

    .line 522
    add-int/2addr p0, v0

    .line 523
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getSuggestedMinimumWidth()I

    .line 524
    .line 525
    .line 526
    move-result v0

    .line 527
    add-int/2addr v7, p1

    .line 528
    invoke-static {v7, v0}, Ljava/lang/Math;->max(II)I

    .line 529
    .line 530
    .line 531
    move-result p1

    .line 532
    const/high16 v0, -0x1000000

    .line 533
    .line 534
    and-int/2addr v0, p2

    .line 535
    invoke-static {p1, v6, v0}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 536
    .line 537
    .line 538
    move-result p1

    .line 539
    invoke-virtual {v4}, Landroid/support/v7/widget/Toolbar;->getSuggestedMinimumHeight()I

    .line 540
    .line 541
    .line 542
    move-result v0

    .line 543
    invoke-static {p0, v0}, Ljava/lang/Math;->max(II)I

    .line 544
    .line 545
    .line 546
    move-result p0

    .line 547
    shl-int/lit8 p2, p2, 0x10

    .line 548
    .line 549
    invoke-static {p0, v8, p2}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 550
    .line 551
    .line 552
    move-result p0

    .line 553
    invoke-virtual {v4, p1, p0}, Landroid/support/v7/widget/Toolbar;->setMeasuredDimension(II)V

    .line 554
    .line 555
    .line 556
    return-void
.end method

.method protected final onRestoreInstanceState(Landroid/os/Parcelable;)V
    .locals 3

    .line 1
    instance-of v0, p1, Llr;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 6
    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    check-cast p1, Llr;

    .line 10
    .line 11
    iget-object v0, p1, Lbry;->d:Landroid/os/Parcelable;

    .line 12
    .line 13
    invoke-super {p0, v0}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v0, v0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 v0, 0x0

    .line 24
    :goto_0
    iget v1, p1, Llr;->a:I

    .line 25
    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 29
    .line 30
    if-eqz v2, :cond_2

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    invoke-interface {v0, v1}, Landroid/view/Menu;->findItem(I)Landroid/view/MenuItem;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    invoke-interface {v0}, Landroid/view/MenuItem;->expandActionView()Z

    .line 41
    .line 42
    .line 43
    :cond_2
    iget-boolean p1, p1, Llr;->b:Z

    .line 44
    .line 45
    if-eqz p1, :cond_3

    .line 46
    .line 47
    iget-object p1, p0, Landroid/support/v7/widget/Toolbar;->R:Ljava/lang/Runnable;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/Toolbar;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/Toolbar;->post(Ljava/lang/Runnable;)Z

    .line 53
    .line 54
    .line 55
    :cond_3
    :goto_1
    return-void
.end method

.method public final onRtlPropertiesChanged(I)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onRtlPropertiesChanged(I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->k()V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->r:Lky;

    .line 8
    .line 9
    iget-boolean v0, p0, Lky;->g:Z

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq p1, v1, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    :cond_0
    if-eq v1, v0, :cond_6

    .line 16
    .line 17
    iput-boolean v1, p0, Lky;->g:Z

    .line 18
    .line 19
    iget-boolean p1, p0, Lky;->h:Z

    .line 20
    .line 21
    if-eqz p1, :cond_5

    .line 22
    .line 23
    const/high16 p1, -0x80000000

    .line 24
    .line 25
    if-eqz v1, :cond_2

    .line 26
    .line 27
    iget v0, p0, Lky;->d:I

    .line 28
    .line 29
    if-ne v0, p1, :cond_1

    .line 30
    .line 31
    iget v0, p0, Lky;->e:I

    .line 32
    .line 33
    :cond_1
    iput v0, p0, Lky;->a:I

    .line 34
    .line 35
    iget v0, p0, Lky;->c:I

    .line 36
    .line 37
    if-ne v0, p1, :cond_4

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    iget v0, p0, Lky;->c:I

    .line 41
    .line 42
    if-ne v0, p1, :cond_3

    .line 43
    .line 44
    iget v0, p0, Lky;->e:I

    .line 45
    .line 46
    :cond_3
    iput v0, p0, Lky;->a:I

    .line 47
    .line 48
    iget v0, p0, Lky;->d:I

    .line 49
    .line 50
    if-ne v0, p1, :cond_4

    .line 51
    .line 52
    :goto_0
    iget v0, p0, Lky;->f:I

    .line 53
    .line 54
    :cond_4
    iput v0, p0, Lky;->b:I

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_5
    iget p1, p0, Lky;->e:I

    .line 58
    .line 59
    iput p1, p0, Lky;->a:I

    .line 60
    .line 61
    iget p1, p0, Lky;->f:I

    .line 62
    .line 63
    iput p1, p0, Lky;->b:I

    .line 64
    .line 65
    :cond_6
    :goto_1
    return-void
.end method

.method protected final onSaveInstanceState()Landroid/os/Parcelable;
    .locals 2

    .line 1
    new-instance v0, Llr;

    .line 2
    .line 3
    invoke-super {p0}, Landroid/view/ViewGroup;->onSaveInstanceState()Landroid/os/Parcelable;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Llr;-><init>(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v1, v1, Lln;->b:Lfg;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget v1, v1, Lfg;->a:I

    .line 19
    .line 20
    iput v1, v0, Llr;->a:I

    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->w()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    iput-boolean p0, v0, Llr;->b:Z

    .line 27
    .line 28
    return-object v0
.end method

.method public final onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    iput-boolean v1, p0, Landroid/support/v7/widget/Toolbar;->K:Z

    .line 9
    .line 10
    move v0, v1

    .line 11
    :cond_0
    iget-boolean v2, p0, Landroid/support/v7/widget/Toolbar;->K:Z

    .line 12
    .line 13
    const/4 v3, 0x1

    .line 14
    if-nez v2, :cond_2

    .line 15
    .line 16
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-nez v0, :cond_2

    .line 21
    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    iput-boolean v3, p0, Landroid/support/v7/widget/Toolbar;->K:Z

    .line 25
    .line 26
    :cond_1
    move v0, v1

    .line 27
    :cond_2
    if-eq v0, v3, :cond_3

    .line 28
    .line 29
    const/4 p1, 0x3

    .line 30
    if-ne v0, p1, :cond_4

    .line 31
    .line 32
    :cond_3
    iput-boolean v1, p0, Landroid/support/v7/widget/Toolbar;->K:Z

    .line 33
    .line 34
    :cond_4
    return v3
.end method

.method public p(Landroid/graphics/drawable/Drawable;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/support/v7/widget/Toolbar;->J()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    invoke-direct {p0, v0, v1}, Landroid/support/v7/widget/Toolbar;->H(Landroid/view/View;Z)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->removeView(Landroid/view/View;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 37
    .line 38
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_0
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 44
    .line 45
    if-eqz p0, :cond_2

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 48
    .line 49
    .line 50
    :cond_2
    return-void
.end method

.method public final q(Landroid/view/View$OnClickListener;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/Toolbar;->J()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->D:Landroid/widget/ImageButton;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final r(I)V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/Toolbar;->j:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_1

    .line 4
    .line 5
    iput p1, p0, Landroid/support/v7/widget/Toolbar;->j:I

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iput-object p1, p0, Landroid/support/v7/widget/Toolbar;->i:Landroid/content/Context;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-direct {v0, v1, p1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->i:Landroid/content/Context;

    .line 26
    .line 27
    :cond_1
    :goto_0
    return-void
.end method

.method public final s(Ljava/lang/CharSequence;)V
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lhy;

    .line 16
    .line 17
    invoke-direct {v1, v0}, Lhy;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/widget/TextView;->setSingleLine()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 26
    .line 27
    sget-object v2, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 30
    .line 31
    .line 32
    iget v1, p0, Landroid/support/v7/widget/Toolbar;->l:I

    .line 33
    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 37
    .line 38
    invoke-virtual {v2, v0, v1}, Landroid/widget/TextView;->setTextAppearance(Landroid/content/Context;I)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->J:Landroid/content/res/ColorStateList;

    .line 42
    .line 43
    if-eqz v0, :cond_1

    .line 44
    .line 45
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 51
    .line 52
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_3

    .line 57
    .line 58
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    invoke-direct {p0, v0, v1}, Landroid/support/v7/widget/Toolbar;->H(Landroid/view/View;Z)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    if-eqz v1, :cond_3

    .line 66
    .line 67
    invoke-direct {p0, v1}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 74
    .line 75
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->removeView(Landroid/view/View;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 79
    .line 80
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    :cond_3
    :goto_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->c:Landroid/widget/TextView;

    .line 86
    .line 87
    if-eqz v0, :cond_4

    .line 88
    .line 89
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    :cond_4
    iput-object p1, p0, Landroid/support/v7/widget/Toolbar;->t:Ljava/lang/CharSequence;

    .line 93
    .line 94
    return-void
.end method

.method public final t(Ljava/lang/CharSequence;)V
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->getContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lhy;

    .line 16
    .line 17
    invoke-direct {v1, v0}, Lhy;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/widget/TextView;->setSingleLine()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 26
    .line 27
    sget-object v2, Landroid/text/TextUtils$TruncateAt;->END:Landroid/text/TextUtils$TruncateAt;

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 30
    .line 31
    .line 32
    iget v1, p0, Landroid/support/v7/widget/Toolbar;->k:I

    .line 33
    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 37
    .line 38
    invoke-virtual {v2, v0, v1}, Landroid/widget/TextView;->setTextAppearance(Landroid/content/Context;I)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->I:Landroid/content/res/ColorStateList;

    .line 42
    .line 43
    if-eqz v0, :cond_1

    .line 44
    .line 45
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 51
    .line 52
    invoke-direct {p0, v0}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_3

    .line 57
    .line 58
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    invoke-direct {p0, v0, v1}, Landroid/support/v7/widget/Toolbar;->H(Landroid/view/View;Z)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    if-eqz v1, :cond_3

    .line 66
    .line 67
    invoke-direct {p0, v1}, Landroid/support/v7/widget/Toolbar;->K(Landroid/view/View;)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 74
    .line 75
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/Toolbar;->removeView(Landroid/view/View;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->u:Ljava/util/ArrayList;

    .line 79
    .line 80
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    :cond_3
    :goto_0
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->b:Landroid/widget/TextView;

    .line 86
    .line 87
    if-eqz v0, :cond_4

    .line 88
    .line 89
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    :cond_4
    iput-object p1, p0, Landroid/support/v7/widget/Toolbar;->s:Ljava/lang/CharSequence;

    .line 93
    .line 94
    return-void
.end method

.method public final u()V
    .locals 4

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x21

    .line 4
    .line 5
    if-lt v0, v1, :cond_2

    .line 6
    .line 7
    invoke-static {p0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/window/OnBackInvokedDispatcher;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->v()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->isAttachedToWindow()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    iget-boolean v1, p0, Landroid/support/v7/widget/Toolbar;->B:Z

    .line 26
    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->Q:Landroid/window/OnBackInvokedDispatcher;

    .line 30
    .line 31
    if-nez v1, :cond_2

    .line 32
    .line 33
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->P:Landroid/window/OnBackInvokedCallback;

    .line 34
    .line 35
    if-nez v1, :cond_0

    .line 36
    .line 37
    new-instance v1, Lan;

    .line 38
    .line 39
    const/16 v2, 0x11

    .line 40
    .line 41
    invoke-direct {v1, p0, v2}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    new-instance v2, Llm;

    .line 48
    .line 49
    const/4 v3, 0x0

    .line 50
    invoke-direct {v2, v1, v3}, Llm;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iput-object v2, p0, Landroid/support/v7/widget/Toolbar;->P:Landroid/window/OnBackInvokedCallback;

    .line 54
    .line 55
    :cond_0
    const v1, 0xf4240

    .line 56
    .line 57
    .line 58
    iget-object v2, p0, Landroid/support/v7/widget/Toolbar;->P:Landroid/window/OnBackInvokedCallback;

    .line 59
    .line 60
    invoke-static {v0, v1, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/window/OnBackInvokedDispatcher;ILandroid/window/OnBackInvokedCallback;)V

    .line 61
    .line 62
    .line 63
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->Q:Landroid/window/OnBackInvokedDispatcher;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->Q:Landroid/window/OnBackInvokedDispatcher;

    .line 67
    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    iget-object v1, p0, Landroid/support/v7/widget/Toolbar;->P:Landroid/window/OnBackInvokedCallback;

    .line 71
    .line 72
    invoke-static {v0, v1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/window/OnBackInvokedDispatcher;Landroid/window/OnBackInvokedCallback;)V

    .line 73
    .line 74
    .line 75
    const/4 v0, 0x0

    .line 76
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->Q:Landroid/window/OnBackInvokedDispatcher;

    .line 77
    .line 78
    :cond_2
    :goto_0
    return-void
.end method

.method public final v()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->y:Lln;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lln;->b:Lfg;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final w()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->m()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final x()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lgj;->m()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final y()Llu;
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->O:Llu;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Llu;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, v1}, Llu;-><init>(Landroid/support/v7/widget/Toolbar;Z)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/Toolbar;->O:Llu;

    .line 12
    .line 13
    :cond_0
    return-object v0
.end method
