.class public Lcom/google/android/material/textfield/TextInputLayout;
.super Landroid/widget/LinearLayout;
.source "PG"

# interfaces
.implements Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;


# static fields
.field public static final synthetic s:I

.field private static final t:[[I


# instance fields
.field private A:I

.field private B:I

.field private C:I

.field private D:Landroid/content/res/ColorStateList;

.field private E:I

.field private F:Lcnw;

.field private G:Lcnw;

.field private H:Landroid/content/res/ColorStateList;

.field private I:Landroid/content/res/ColorStateList;

.field private J:Landroid/content/res/ColorStateList;

.field private K:Landroid/content/res/ColorStateList;

.field private L:Z

.field private M:Ljava/lang/CharSequence;

.field private N:Lwcw;

.field private O:Lwcw;

.field private P:Landroid/graphics/drawable/StateListDrawable;

.field private Q:Z

.field private R:Lwcw;

.field private S:Lwcw;

.field private T:Lwdf;

.field private U:Z

.field private final V:I

.field private W:I

.field public final a:Lwfx;

.field private aA:Landroid/animation/ValueAnimator;

.field private aB:Z

.field private aC:Z

.field private aa:I

.field private ab:I

.field private ac:I

.field private ad:I

.field private ae:I

.field private final af:Landroid/graphics/Rect;

.field private final ag:Landroid/graphics/Rect;

.field private final ah:Landroid/graphics/RectF;

.field private ai:Landroid/graphics/drawable/Drawable;

.field private aj:I

.field private ak:Landroid/graphics/drawable/Drawable;

.field private al:I

.field private am:Landroid/graphics/drawable/Drawable;

.field private an:Landroid/content/res/ColorStateList;

.field private ao:Landroid/content/res/ColorStateList;

.field private ap:I

.field private aq:I

.field private ar:I

.field private as:Landroid/content/res/ColorStateList;

.field private at:I

.field private au:I

.field private av:I

.field private aw:I

.field private ax:I

.field private ay:Z

.field private az:Z

.field public final b:Lwfn;

.field public c:Landroid/widget/EditText;

.field public final d:Lwfq;

.field public e:Z

.field public f:I

.field public g:Z

.field public h:Landroid/widget/TextView;

.field public i:Ljava/lang/CharSequence;

.field public j:Z

.field public k:Landroid/widget/TextView;

.field public l:Z

.field public m:I

.field public final n:Ljava/util/LinkedHashSet;

.field public o:I

.field public p:Z

.field public final q:Lvzi;

.field public r:Z

.field private final u:Landroid/widget/FrameLayout;

.field private final v:I

.field private w:Ljava/lang/CharSequence;

.field private x:I

.field private y:I

.field private z:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v1, v0, [I

    .line 3
    .line 4
    const/4 v2, 0x2

    .line 5
    new-array v2, v2, [[I

    .line 6
    .line 7
    const v3, 0x10100a7

    .line 8
    .line 9
    .line 10
    filled-new-array {v3}, [I

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    aput-object v3, v2, v0

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    aput-object v1, v2, v0

    .line 18
    .line 19
    sput-object v2, Lcom/google/android/material/textfield/TextInputLayout;->t:[[I

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 1237
    invoke-direct {p0, p1, v0}, Lcom/google/android/material/textfield/TextInputLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const v0, 0x7f040a22

    .line 1236
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/material/textfield/TextInputLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    move/from16 v4, p3

    .line 6
    .line 7
    const v7, 0x7f150d83

    .line 8
    .line 9
    .line 10
    move-object/from16 v1, p1

    .line 11
    .line 12
    invoke-static {v1, v2, v4, v7}, Lwge;->a(Landroid/content/Context;Landroid/util/AttributeSet;II)Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-direct {v0, v1, v2, v4}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 17
    .line 18
    .line 19
    const/4 v8, -0x1

    .line 20
    iput v8, v0, Lcom/google/android/material/textfield/TextInputLayout;->x:I

    .line 21
    .line 22
    iput v8, v0, Lcom/google/android/material/textfield/TextInputLayout;->y:I

    .line 23
    .line 24
    iput v8, v0, Lcom/google/android/material/textfield/TextInputLayout;->z:I

    .line 25
    .line 26
    iput v8, v0, Lcom/google/android/material/textfield/TextInputLayout;->A:I

    .line 27
    .line 28
    new-instance v9, Lwfq;

    .line 29
    .line 30
    invoke-direct {v9, v0}, Lwfq;-><init>(Lcom/google/android/material/textfield/TextInputLayout;)V

    .line 31
    .line 32
    .line 33
    iput-object v9, v0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 34
    .line 35
    new-instance v1, Landroid/graphics/Rect;

    .line 36
    .line 37
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->af:Landroid/graphics/Rect;

    .line 41
    .line 42
    new-instance v1, Landroid/graphics/Rect;

    .line 43
    .line 44
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 45
    .line 46
    .line 47
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->ag:Landroid/graphics/Rect;

    .line 48
    .line 49
    new-instance v1, Landroid/graphics/RectF;

    .line 50
    .line 51
    invoke-direct {v1}, Landroid/graphics/RectF;-><init>()V

    .line 52
    .line 53
    .line 54
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->ah:Landroid/graphics/RectF;

    .line 55
    .line 56
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 57
    .line 58
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 59
    .line 60
    .line 61
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->n:Ljava/util/LinkedHashSet;

    .line 62
    .line 63
    new-instance v10, Lvzi;

    .line 64
    .line 65
    invoke-direct {v10, v0}, Lvzi;-><init>(Landroid/view/View;)V

    .line 66
    .line 67
    .line 68
    iput-object v10, v0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 69
    .line 70
    const/4 v11, 0x0

    .line 71
    iput-boolean v11, v0, Lcom/google/android/material/textfield/TextInputLayout;->aC:Z

    .line 72
    .line 73
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    const/4 v12, 0x1

    .line 78
    invoke-virtual {v0, v12}, Lcom/google/android/material/textfield/TextInputLayout;->setOrientation(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0, v11}, Lcom/google/android/material/textfield/TextInputLayout;->setWillNotDraw(Z)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0, v12}, Lcom/google/android/material/textfield/TextInputLayout;->setAddStatesFromChildren(Z)V

    .line 85
    .line 86
    .line 87
    new-instance v13, Landroid/widget/FrameLayout;

    .line 88
    .line 89
    invoke-direct {v13, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 90
    .line 91
    .line 92
    iput-object v13, v0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 93
    .line 94
    invoke-virtual {v13, v12}, Landroid/widget/FrameLayout;->setAddStatesFromChildren(Z)V

    .line 95
    .line 96
    .line 97
    sget-object v3, Lvtz;->a:Landroid/animation/TimeInterpolator;

    .line 98
    .line 99
    invoke-virtual {v10, v3}, Lvzi;->D(Landroid/animation/TimeInterpolator;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v10, v3}, Lvzi;->B(Landroid/animation/TimeInterpolator;)V

    .line 103
    .line 104
    .line 105
    const v3, 0x800033

    .line 106
    .line 107
    .line 108
    invoke-virtual {v10, v3}, Lvzi;->s(I)V

    .line 109
    .line 110
    .line 111
    sget-object v3, Lwfw;->c:[I

    .line 112
    .line 113
    const/16 v14, 0x16

    .line 114
    .line 115
    const/16 v15, 0x14

    .line 116
    .line 117
    const/16 v5, 0x28

    .line 118
    .line 119
    const/16 v6, 0x2d

    .line 120
    .line 121
    const/16 v11, 0x32

    .line 122
    .line 123
    move v7, v6

    .line 124
    filled-new-array {v14, v15, v5, v7, v11}, [I

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    const v5, 0x7f150d83

    .line 129
    .line 130
    .line 131
    invoke-static/range {v1 .. v6}, Lvzu;->c(Landroid/content/Context;Landroid/util/AttributeSet;[III[I)Lyay;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    new-instance v5, Lwfx;

    .line 136
    .line 137
    invoke-direct {v5, v0, v3}, Lwfx;-><init>(Lcom/google/android/material/textfield/TextInputLayout;Lyay;)V

    .line 138
    .line 139
    .line 140
    iput-object v5, v0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 141
    .line 142
    const/16 v6, 0x30

    .line 143
    .line 144
    invoke-virtual {v3, v6, v12}, Lyay;->n(IZ)Z

    .line 145
    .line 146
    .line 147
    move-result v6

    .line 148
    iput-boolean v6, v0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 149
    .line 150
    const/4 v6, 0x4

    .line 151
    invoke-virtual {v3, v6}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 152
    .line 153
    .line 154
    move-result-object v6

    .line 155
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->m(Ljava/lang/CharSequence;)V

    .line 156
    .line 157
    .line 158
    const/16 v6, 0x2f

    .line 159
    .line 160
    invoke-virtual {v3, v6, v12}, Lyay;->n(IZ)Z

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    iput-boolean v6, v0, Lcom/google/android/material/textfield/TextInputLayout;->az:Z

    .line 165
    .line 166
    const/16 v6, 0x2a

    .line 167
    .line 168
    invoke-virtual {v3, v6, v12}, Lyay;->n(IZ)Z

    .line 169
    .line 170
    .line 171
    move-result v6

    .line 172
    iput-boolean v6, v0, Lcom/google/android/material/textfield/TextInputLayout;->ay:Z

    .line 173
    .line 174
    const/4 v6, 0x6

    .line 175
    invoke-virtual {v3, v6}, Lyay;->o(I)Z

    .line 176
    .line 177
    .line 178
    move-result v17

    .line 179
    if-eqz v17, :cond_0

    .line 180
    .line 181
    invoke-virtual {v3, v6, v8}, Lyay;->d(II)I

    .line 182
    .line 183
    .line 184
    move-result v6

    .line 185
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->p(I)V

    .line 186
    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_0
    const/4 v6, 0x3

    .line 190
    invoke-virtual {v3, v6}, Lyay;->o(I)Z

    .line 191
    .line 192
    .line 193
    move-result v17

    .line 194
    if-eqz v17, :cond_1

    .line 195
    .line 196
    invoke-virtual {v3, v6, v8}, Lyay;->c(II)I

    .line 197
    .line 198
    .line 199
    move-result v6

    .line 200
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->q(I)V

    .line 201
    .line 202
    .line 203
    :cond_1
    :goto_0
    const/4 v6, 0x5

    .line 204
    invoke-virtual {v3, v6}, Lyay;->o(I)Z

    .line 205
    .line 206
    .line 207
    move-result v17

    .line 208
    const/4 v14, 0x2

    .line 209
    if-eqz v17, :cond_2

    .line 210
    .line 211
    invoke-virtual {v3, v6, v8}, Lyay;->d(II)I

    .line 212
    .line 213
    .line 214
    move-result v6

    .line 215
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->n(I)V

    .line 216
    .line 217
    .line 218
    goto :goto_1

    .line 219
    :cond_2
    invoke-virtual {v3, v14}, Lyay;->o(I)Z

    .line 220
    .line 221
    .line 222
    move-result v6

    .line 223
    if-eqz v6, :cond_3

    .line 224
    .line 225
    invoke-virtual {v3, v14, v8}, Lyay;->c(II)I

    .line 226
    .line 227
    .line 228
    move-result v6

    .line 229
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->o(I)V

    .line 230
    .line 231
    .line 232
    :cond_3
    :goto_1
    const v6, 0x7f150d83

    .line 233
    .line 234
    .line 235
    invoke-static {v1, v2, v4, v6}, Lwdf;->l(Landroid/content/Context;Landroid/util/AttributeSet;II)Lwde;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    new-instance v4, Lwdf;

    .line 240
    .line 241
    invoke-direct {v4, v2}, Lwdf;-><init>(Lwde;)V

    .line 242
    .line 243
    .line 244
    iput-object v4, v0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 245
    .line 246
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 247
    .line 248
    .line 249
    move-result-object v2

    .line 250
    const v4, 0x7f070808

    .line 251
    .line 252
    .line 253
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 254
    .line 255
    .line 256
    move-result v2

    .line 257
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->V:I

    .line 258
    .line 259
    const/16 v2, 0x9

    .line 260
    .line 261
    const/4 v4, 0x0

    .line 262
    invoke-virtual {v3, v2, v4}, Lyay;->b(II)I

    .line 263
    .line 264
    .line 265
    move-result v2

    .line 266
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->W:I

    .line 267
    .line 268
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 269
    .line 270
    .line 271
    move-result-object v2

    .line 272
    const v4, 0x7f07062a

    .line 273
    .line 274
    .line 275
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->v:I

    .line 280
    .line 281
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    const v4, 0x7f070809

    .line 286
    .line 287
    .line 288
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 289
    .line 290
    .line 291
    move-result v2

    .line 292
    const/16 v4, 0x10

    .line 293
    .line 294
    invoke-virtual {v3, v4, v2}, Lyay;->c(II)I

    .line 295
    .line 296
    .line 297
    move-result v2

    .line 298
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ab:I

    .line 299
    .line 300
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    const v4, 0x7f07080a

    .line 305
    .line 306
    .line 307
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 308
    .line 309
    .line 310
    move-result v2

    .line 311
    const/16 v4, 0x11

    .line 312
    .line 313
    invoke-virtual {v3, v4, v2}, Lyay;->c(II)I

    .line 314
    .line 315
    .line 316
    move-result v2

    .line 317
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ac:I

    .line 318
    .line 319
    iget v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ab:I

    .line 320
    .line 321
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 322
    .line 323
    const/16 v2, 0xd

    .line 324
    .line 325
    invoke-virtual {v3, v2}, Lyay;->q(I)F

    .line 326
    .line 327
    .line 328
    move-result v2

    .line 329
    const/16 v4, 0xc

    .line 330
    .line 331
    invoke-virtual {v3, v4}, Lyay;->q(I)F

    .line 332
    .line 333
    .line 334
    move-result v4

    .line 335
    const/16 v6, 0xa

    .line 336
    .line 337
    invoke-virtual {v3, v6}, Lyay;->q(I)F

    .line 338
    .line 339
    .line 340
    move-result v6

    .line 341
    const/16 v14, 0xb

    .line 342
    .line 343
    invoke-virtual {v3, v14}, Lyay;->q(I)F

    .line 344
    .line 345
    .line 346
    move-result v14

    .line 347
    iget-object v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 348
    .line 349
    new-instance v7, Lwde;

    .line 350
    .line 351
    invoke-direct {v7, v15}, Lwde;-><init>(Lwdf;)V

    .line 352
    .line 353
    .line 354
    const/4 v15, 0x0

    .line 355
    cmpl-float v18, v2, v15

    .line 356
    .line 357
    if-ltz v18, :cond_4

    .line 358
    .line 359
    invoke-virtual {v7, v2}, Lwde;->c(F)V

    .line 360
    .line 361
    .line 362
    :cond_4
    cmpl-float v2, v4, v15

    .line 363
    .line 364
    if-ltz v2, :cond_5

    .line 365
    .line 366
    invoke-virtual {v7, v4}, Lwde;->d(F)V

    .line 367
    .line 368
    .line 369
    :cond_5
    cmpl-float v2, v6, v15

    .line 370
    .line 371
    if-ltz v2, :cond_6

    .line 372
    .line 373
    invoke-virtual {v7, v6}, Lwde;->b(F)V

    .line 374
    .line 375
    .line 376
    :cond_6
    cmpl-float v2, v14, v15

    .line 377
    .line 378
    if-ltz v2, :cond_7

    .line 379
    .line 380
    invoke-virtual {v7, v14}, Lwde;->a(F)V

    .line 381
    .line 382
    .line 383
    :cond_7
    new-instance v2, Lwdf;

    .line 384
    .line 385
    invoke-direct {v2, v7}, Lwdf;-><init>(Lwde;)V

    .line 386
    .line 387
    .line 388
    iput-object v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 389
    .line 390
    const/4 v2, 0x7

    .line 391
    invoke-static {v1, v3, v2}, Lwcs;->R(Landroid/content/Context;Lyay;I)Landroid/content/res/ColorStateList;

    .line 392
    .line 393
    .line 394
    move-result-object v2

    .line 395
    const v4, 0x101009c

    .line 396
    .line 397
    .line 398
    const v6, 0x1010367

    .line 399
    .line 400
    .line 401
    const v7, -0x101009e

    .line 402
    .line 403
    .line 404
    const v14, 0x101009e

    .line 405
    .line 406
    .line 407
    if-eqz v2, :cond_9

    .line 408
    .line 409
    invoke-virtual {v2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 410
    .line 411
    .line 412
    move-result v15

    .line 413
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->at:I

    .line 414
    .line 415
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 416
    .line 417
    invoke-virtual {v2}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 418
    .line 419
    .line 420
    move-result v15

    .line 421
    if-eqz v15, :cond_8

    .line 422
    .line 423
    filled-new-array {v7}, [I

    .line 424
    .line 425
    .line 426
    move-result-object v15

    .line 427
    invoke-virtual {v2, v15, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 428
    .line 429
    .line 430
    move-result v15

    .line 431
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->au:I

    .line 432
    .line 433
    filled-new-array {v4, v14}, [I

    .line 434
    .line 435
    .line 436
    move-result-object v15

    .line 437
    invoke-virtual {v2, v15, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 438
    .line 439
    .line 440
    move-result v15

    .line 441
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->av:I

    .line 442
    .line 443
    filled-new-array {v6, v14}, [I

    .line 444
    .line 445
    .line 446
    move-result-object v15

    .line 447
    invoke-virtual {v2, v15, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 448
    .line 449
    .line 450
    move-result v2

    .line 451
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->aw:I

    .line 452
    .line 453
    goto :goto_3

    .line 454
    :cond_8
    iget v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->at:I

    .line 455
    .line 456
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->av:I

    .line 457
    .line 458
    const v2, 0x7f060939

    .line 459
    .line 460
    .line 461
    invoke-static {v1, v2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 462
    .line 463
    .line 464
    move-result-object v2

    .line 465
    filled-new-array {v7}, [I

    .line 466
    .line 467
    .line 468
    move-result-object v15

    .line 469
    invoke-virtual {v2, v15, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 470
    .line 471
    .line 472
    move-result v15

    .line 473
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->au:I

    .line 474
    .line 475
    filled-new-array {v6}, [I

    .line 476
    .line 477
    .line 478
    move-result-object v15

    .line 479
    invoke-virtual {v2, v15, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 480
    .line 481
    .line 482
    move-result v2

    .line 483
    goto :goto_2

    .line 484
    :cond_9
    const/4 v2, 0x0

    .line 485
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 486
    .line 487
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->at:I

    .line 488
    .line 489
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->au:I

    .line 490
    .line 491
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->av:I

    .line 492
    .line 493
    :goto_2
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->aw:I

    .line 494
    .line 495
    :goto_3
    invoke-virtual {v3, v12}, Lyay;->o(I)Z

    .line 496
    .line 497
    .line 498
    move-result v2

    .line 499
    if-eqz v2, :cond_a

    .line 500
    .line 501
    invoke-virtual {v3, v12}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 502
    .line 503
    .line 504
    move-result-object v2

    .line 505
    iput-object v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ao:Landroid/content/res/ColorStateList;

    .line 506
    .line 507
    iput-object v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 508
    .line 509
    :cond_a
    const/16 v2, 0xe

    .line 510
    .line 511
    invoke-static {v1, v3, v2}, Lwcs;->R(Landroid/content/Context;Lyay;I)Landroid/content/res/ColorStateList;

    .line 512
    .line 513
    .line 514
    move-result-object v15

    .line 515
    invoke-virtual {v3, v2}, Lyay;->p(I)I

    .line 516
    .line 517
    .line 518
    move-result v2

    .line 519
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ar:I

    .line 520
    .line 521
    const v2, 0x7f060954

    .line 522
    .line 523
    .line 524
    invoke-virtual {v1, v2}, Landroid/content/Context;->getColor(I)I

    .line 525
    .line 526
    .line 527
    move-result v2

    .line 528
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ap:I

    .line 529
    .line 530
    const v2, 0x7f060955

    .line 531
    .line 532
    .line 533
    invoke-virtual {v1, v2}, Landroid/content/Context;->getColor(I)I

    .line 534
    .line 535
    .line 536
    move-result v2

    .line 537
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ax:I

    .line 538
    .line 539
    const v2, 0x7f060958

    .line 540
    .line 541
    .line 542
    invoke-virtual {v1, v2}, Landroid/content/Context;->getColor(I)I

    .line 543
    .line 544
    .line 545
    move-result v2

    .line 546
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->aq:I

    .line 547
    .line 548
    if-eqz v15, :cond_d

    .line 549
    .line 550
    invoke-virtual {v15}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 551
    .line 552
    .line 553
    move-result v2

    .line 554
    if-eqz v2, :cond_b

    .line 555
    .line 556
    invoke-virtual {v15}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 557
    .line 558
    .line 559
    move-result v2

    .line 560
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ap:I

    .line 561
    .line 562
    filled-new-array {v7}, [I

    .line 563
    .line 564
    .line 565
    move-result-object v2

    .line 566
    invoke-virtual {v15, v2, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 567
    .line 568
    .line 569
    move-result v2

    .line 570
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ax:I

    .line 571
    .line 572
    filled-new-array {v6, v14}, [I

    .line 573
    .line 574
    .line 575
    move-result-object v2

    .line 576
    invoke-virtual {v15, v2, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 577
    .line 578
    .line 579
    move-result v2

    .line 580
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->aq:I

    .line 581
    .line 582
    filled-new-array {v4, v14}, [I

    .line 583
    .line 584
    .line 585
    move-result-object v2

    .line 586
    invoke-virtual {v15, v2, v8}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 587
    .line 588
    .line 589
    move-result v2

    .line 590
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ar:I

    .line 591
    .line 592
    goto :goto_4

    .line 593
    :cond_b
    iget v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ar:I

    .line 594
    .line 595
    invoke-virtual {v15}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 596
    .line 597
    .line 598
    move-result v4

    .line 599
    if-eq v2, v4, :cond_c

    .line 600
    .line 601
    invoke-virtual {v15}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 602
    .line 603
    .line 604
    move-result v2

    .line 605
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->ar:I

    .line 606
    .line 607
    :cond_c
    :goto_4
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 608
    .line 609
    .line 610
    :cond_d
    const/16 v2, 0xf

    .line 611
    .line 612
    invoke-virtual {v3, v2}, Lyay;->o(I)Z

    .line 613
    .line 614
    .line 615
    move-result v4

    .line 616
    if-eqz v4, :cond_e

    .line 617
    .line 618
    invoke-static {v1, v3, v2}, Lwcs;->R(Landroid/content/Context;Lyay;I)Landroid/content/res/ColorStateList;

    .line 619
    .line 620
    .line 621
    move-result-object v1

    .line 622
    iget-object v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 623
    .line 624
    if-eq v2, v1, :cond_e

    .line 625
    .line 626
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 627
    .line 628
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 629
    .line 630
    .line 631
    :cond_e
    invoke-virtual {v3, v11, v8}, Lyay;->g(II)I

    .line 632
    .line 633
    .line 634
    move-result v1

    .line 635
    const/4 v2, 0x0

    .line 636
    if-eq v1, v8, :cond_f

    .line 637
    .line 638
    invoke-virtual {v3, v11, v2}, Lyay;->g(II)I

    .line 639
    .line 640
    .line 641
    move-result v1

    .line 642
    invoke-virtual {v10, v1}, Lvzi;->q(I)V

    .line 643
    .line 644
    .line 645
    iget-object v1, v10, Lvzi;->h:Landroid/content/res/ColorStateList;

    .line 646
    .line 647
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->ao:Landroid/content/res/ColorStateList;

    .line 648
    .line 649
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 650
    .line 651
    if-eqz v1, :cond_f

    .line 652
    .line 653
    invoke-virtual {v0, v2, v2}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 654
    .line 655
    .line 656
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->V()V

    .line 657
    .line 658
    .line 659
    :cond_f
    const/16 v1, 0x18

    .line 660
    .line 661
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 662
    .line 663
    .line 664
    move-result-object v1

    .line 665
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->J:Landroid/content/res/ColorStateList;

    .line 666
    .line 667
    const/16 v1, 0x19

    .line 668
    .line 669
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 670
    .line 671
    .line 672
    move-result-object v1

    .line 673
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->K:Landroid/content/res/ColorStateList;

    .line 674
    .line 675
    const/16 v7, 0x28

    .line 676
    .line 677
    invoke-virtual {v3, v7, v2}, Lyay;->g(II)I

    .line 678
    .line 679
    .line 680
    move-result v1

    .line 681
    const/16 v4, 0x23

    .line 682
    .line 683
    invoke-virtual {v3, v4}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 684
    .line 685
    .line 686
    move-result-object v4

    .line 687
    const/16 v6, 0x22

    .line 688
    .line 689
    invoke-virtual {v3, v6, v12}, Lyay;->d(II)I

    .line 690
    .line 691
    .line 692
    move-result v6

    .line 693
    const/16 v7, 0x24

    .line 694
    .line 695
    invoke-virtual {v3, v7, v2}, Lyay;->n(IZ)Z

    .line 696
    .line 697
    .line 698
    move-result v7

    .line 699
    const/16 v15, 0x2d

    .line 700
    .line 701
    invoke-virtual {v3, v15, v2}, Lyay;->g(II)I

    .line 702
    .line 703
    .line 704
    move-result v11

    .line 705
    const/16 v14, 0x2c

    .line 706
    .line 707
    invoke-virtual {v3, v14, v2}, Lyay;->n(IZ)Z

    .line 708
    .line 709
    .line 710
    move-result v14

    .line 711
    const/16 v15, 0x2b

    .line 712
    .line 713
    invoke-virtual {v3, v15}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 714
    .line 715
    .line 716
    move-result-object v15

    .line 717
    const/16 v12, 0x3a

    .line 718
    .line 719
    invoke-virtual {v3, v12, v2}, Lyay;->g(II)I

    .line 720
    .line 721
    .line 722
    move-result v12

    .line 723
    const/16 v8, 0x39

    .line 724
    .line 725
    invoke-virtual {v3, v8}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 726
    .line 727
    .line 728
    move-result-object v8

    .line 729
    move-object/from16 p2, v15

    .line 730
    .line 731
    const/16 v15, 0x12

    .line 732
    .line 733
    invoke-virtual {v3, v15, v2}, Lyay;->n(IZ)Z

    .line 734
    .line 735
    .line 736
    move-result v15

    .line 737
    const/16 v2, 0x13

    .line 738
    .line 739
    move/from16 p3, v15

    .line 740
    .line 741
    const/4 v15, -0x1

    .line 742
    invoke-virtual {v3, v2, v15}, Lyay;->d(II)I

    .line 743
    .line 744
    .line 745
    move-result v2

    .line 746
    iget v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 747
    .line 748
    if-eq v15, v2, :cond_11

    .line 749
    .line 750
    if-lez v2, :cond_10

    .line 751
    .line 752
    iput v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 753
    .line 754
    goto :goto_5

    .line 755
    :cond_10
    const/4 v15, -0x1

    .line 756
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 757
    .line 758
    :goto_5
    iget-boolean v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->e:Z

    .line 759
    .line 760
    if-eqz v2, :cond_11

    .line 761
    .line 762
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->S()V

    .line 763
    .line 764
    .line 765
    :cond_11
    const/4 v2, 0x0

    .line 766
    const/16 v15, 0x16

    .line 767
    .line 768
    invoke-virtual {v3, v15, v2}, Lyay;->g(II)I

    .line 769
    .line 770
    .line 771
    move-result v15

    .line 772
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->C:I

    .line 773
    .line 774
    const/16 v15, 0x14

    .line 775
    .line 776
    invoke-virtual {v3, v15, v2}, Lyay;->g(II)I

    .line 777
    .line 778
    .line 779
    move-result v15

    .line 780
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->B:I

    .line 781
    .line 782
    const/16 v15, 0x8

    .line 783
    .line 784
    invoke-virtual {v3, v15, v2}, Lyay;->d(II)I

    .line 785
    .line 786
    .line 787
    move-result v15

    .line 788
    iget v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 789
    .line 790
    if-eq v15, v2, :cond_12

    .line 791
    .line 792
    iput v15, v0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 793
    .line 794
    iget-object v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 795
    .line 796
    if-eqz v2, :cond_12

    .line 797
    .line 798
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->O()V

    .line 799
    .line 800
    .line 801
    :cond_12
    invoke-virtual {v9, v4}, Lwfq;->g(Ljava/lang/CharSequence;)V

    .line 802
    .line 803
    .line 804
    invoke-virtual {v9, v6}, Lwfq;->f(I)V

    .line 805
    .line 806
    .line 807
    invoke-virtual {v9, v11}, Lwfq;->j(I)V

    .line 808
    .line 809
    .line 810
    invoke-virtual {v9, v1}, Lwfq;->h(I)V

    .line 811
    .line 812
    .line 813
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 814
    .line 815
    if-nez v1, :cond_13

    .line 816
    .line 817
    new-instance v1, Lhy;

    .line 818
    .line 819
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 820
    .line 821
    .line 822
    move-result-object v2

    .line 823
    invoke-direct {v1, v2}, Lhy;-><init>(Landroid/content/Context;)V

    .line 824
    .line 825
    .line 826
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 827
    .line 828
    const v2, 0x7f0b2998

    .line 829
    .line 830
    .line 831
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setId(I)V

    .line 832
    .line 833
    .line 834
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 835
    .line 836
    const/4 v2, 0x1

    .line 837
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setImportantForAccessibility(I)V

    .line 838
    .line 839
    .line 840
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 841
    .line 842
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setAccessibilityLiveRegion(I)V

    .line 843
    .line 844
    .line 845
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->I()Lcnw;

    .line 846
    .line 847
    .line 848
    move-result-object v1

    .line 849
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->F:Lcnw;

    .line 850
    .line 851
    move v2, v7

    .line 852
    const-wide/16 v6, 0x43

    .line 853
    .line 854
    iput-wide v6, v1, Lcoe;->a:J

    .line 855
    .line 856
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->I()Lcnw;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->G:Lcnw;

    .line 861
    .line 862
    iget v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->E:I

    .line 863
    .line 864
    invoke-virtual {v0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->r(I)V

    .line 865
    .line 866
    .line 867
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->D:Landroid/content/res/ColorStateList;

    .line 868
    .line 869
    invoke-virtual {v0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->s(Landroid/content/res/ColorStateList;)V

    .line 870
    .line 871
    .line 872
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 873
    .line 874
    new-instance v4, Lwfz;

    .line 875
    .line 876
    invoke-direct {v4, v0}, Lwfz;-><init>(Lcom/google/android/material/textfield/TextInputLayout;)V

    .line 877
    .line 878
    .line 879
    invoke-static {v1, v4}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 880
    .line 881
    .line 882
    goto :goto_6

    .line 883
    :cond_13
    move v2, v7

    .line 884
    :goto_6
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 885
    .line 886
    .line 887
    move-result v1

    .line 888
    if-eqz v1, :cond_14

    .line 889
    .line 890
    const/4 v4, 0x0

    .line 891
    invoke-direct {v0, v4}, Lcom/google/android/material/textfield/TextInputLayout;->R(Z)V

    .line 892
    .line 893
    .line 894
    goto :goto_7

    .line 895
    :cond_14
    iget-boolean v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->j:Z

    .line 896
    .line 897
    if-nez v1, :cond_15

    .line 898
    .line 899
    const/4 v1, 0x1

    .line 900
    invoke-direct {v0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->R(Z)V

    .line 901
    .line 902
    .line 903
    :cond_15
    iput-object v8, v0, Lcom/google/android/material/textfield/TextInputLayout;->i:Ljava/lang/CharSequence;

    .line 904
    .line 905
    :goto_7
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->W()V

    .line 906
    .line 907
    .line 908
    invoke-virtual {v0, v12}, Lcom/google/android/material/textfield/TextInputLayout;->r(I)V

    .line 909
    .line 910
    .line 911
    const/16 v1, 0x29

    .line 912
    .line 913
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 914
    .line 915
    .line 916
    move-result v4

    .line 917
    if-eqz v4, :cond_16

    .line 918
    .line 919
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 920
    .line 921
    .line 922
    move-result-object v1

    .line 923
    invoke-virtual {v9, v1}, Lwfq;->i(Landroid/content/res/ColorStateList;)V

    .line 924
    .line 925
    .line 926
    :cond_16
    const/16 v1, 0x2e

    .line 927
    .line 928
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 929
    .line 930
    .line 931
    move-result v4

    .line 932
    if-eqz v4, :cond_17

    .line 933
    .line 934
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 935
    .line 936
    .line 937
    move-result-object v1

    .line 938
    invoke-virtual {v9, v1}, Lwfq;->k(Landroid/content/res/ColorStateList;)V

    .line 939
    .line 940
    .line 941
    :cond_17
    const/16 v1, 0x33

    .line 942
    .line 943
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 944
    .line 945
    .line 946
    move-result v1

    .line 947
    if-eqz v1, :cond_19

    .line 948
    .line 949
    const/16 v1, 0x33

    .line 950
    .line 951
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 952
    .line 953
    .line 954
    move-result-object v1

    .line 955
    iget-object v4, v0, Lcom/google/android/material/textfield/TextInputLayout;->ao:Landroid/content/res/ColorStateList;

    .line 956
    .line 957
    if-eq v4, v1, :cond_19

    .line 958
    .line 959
    iget-object v4, v0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 960
    .line 961
    if-nez v4, :cond_18

    .line 962
    .line 963
    invoke-virtual {v10, v1}, Lvzi;->r(Landroid/content/res/ColorStateList;)V

    .line 964
    .line 965
    .line 966
    :cond_18
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->ao:Landroid/content/res/ColorStateList;

    .line 967
    .line 968
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 969
    .line 970
    if-eqz v1, :cond_19

    .line 971
    .line 972
    const/4 v4, 0x0

    .line 973
    invoke-virtual {v0, v4, v4}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 974
    .line 975
    .line 976
    :cond_19
    const/16 v1, 0x17

    .line 977
    .line 978
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 979
    .line 980
    .line 981
    move-result v1

    .line 982
    if-eqz v1, :cond_1a

    .line 983
    .line 984
    const/16 v1, 0x17

    .line 985
    .line 986
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 987
    .line 988
    .line 989
    move-result-object v1

    .line 990
    iget-object v4, v0, Lcom/google/android/material/textfield/TextInputLayout;->H:Landroid/content/res/ColorStateList;

    .line 991
    .line 992
    if-eq v4, v1, :cond_1a

    .line 993
    .line 994
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->H:Landroid/content/res/ColorStateList;

    .line 995
    .line 996
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->T()V

    .line 997
    .line 998
    .line 999
    :cond_1a
    const/16 v1, 0x15

    .line 1000
    .line 1001
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 1002
    .line 1003
    .line 1004
    move-result v1

    .line 1005
    if-eqz v1, :cond_1b

    .line 1006
    .line 1007
    const/16 v1, 0x15

    .line 1008
    .line 1009
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 1010
    .line 1011
    .line 1012
    move-result-object v1

    .line 1013
    iget-object v4, v0, Lcom/google/android/material/textfield/TextInputLayout;->I:Landroid/content/res/ColorStateList;

    .line 1014
    .line 1015
    if-eq v4, v1, :cond_1b

    .line 1016
    .line 1017
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->I:Landroid/content/res/ColorStateList;

    .line 1018
    .line 1019
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->T()V

    .line 1020
    .line 1021
    .line 1022
    :cond_1b
    const/16 v1, 0x3b

    .line 1023
    .line 1024
    invoke-virtual {v3, v1}, Lyay;->o(I)Z

    .line 1025
    .line 1026
    .line 1027
    move-result v1

    .line 1028
    if-eqz v1, :cond_1c

    .line 1029
    .line 1030
    const/16 v1, 0x3b

    .line 1031
    .line 1032
    invoke-virtual {v3, v1}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v1

    .line 1036
    invoke-virtual {v0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->s(Landroid/content/res/ColorStateList;)V

    .line 1037
    .line 1038
    .line 1039
    :cond_1c
    new-instance v1, Lwfn;

    .line 1040
    .line 1041
    invoke-direct {v1, v0, v3}, Lwfn;-><init>(Lcom/google/android/material/textfield/TextInputLayout;Lyay;)V

    .line 1042
    .line 1043
    .line 1044
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 1045
    .line 1046
    const/4 v4, 0x0

    .line 1047
    const/4 v6, 0x1

    .line 1048
    invoke-virtual {v3, v4, v6}, Lyay;->n(IZ)Z

    .line 1049
    .line 1050
    .line 1051
    move-result v7

    .line 1052
    const/16 v8, 0x31

    .line 1053
    .line 1054
    invoke-virtual {v3, v8, v6}, Lyay;->d(II)I

    .line 1055
    .line 1056
    .line 1057
    move-result v8

    .line 1058
    iget v11, v10, Lvzi;->r:I

    .line 1059
    .line 1060
    if-eq v8, v11, :cond_1d

    .line 1061
    .line 1062
    iput v8, v10, Lvzi;->r:I

    .line 1063
    .line 1064
    invoke-virtual {v10, v4}, Lvzi;->l(Z)V

    .line 1065
    .line 1066
    .line 1067
    :cond_1d
    invoke-virtual {v10, v8}, Lvzi;->u(I)V

    .line 1068
    .line 1069
    .line 1070
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->requestLayout()V

    .line 1071
    .line 1072
    .line 1073
    invoke-virtual {v3}, Lyay;->m()V

    .line 1074
    .line 1075
    .line 1076
    const/4 v3, 0x2

    .line 1077
    invoke-virtual {v0, v3}, Lcom/google/android/material/textfield/TextInputLayout;->setImportantForAccessibility(I)V

    .line 1078
    .line 1079
    .line 1080
    invoke-static {v0, v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Lcom/google/android/material/textfield/TextInputLayout;I)V

    .line 1081
    .line 1082
    .line 1083
    invoke-virtual {v13, v5}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 1084
    .line 1085
    .line 1086
    invoke-virtual {v13, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 1087
    .line 1088
    .line 1089
    invoke-virtual {v0, v13}, Lcom/google/android/material/textfield/TextInputLayout;->addView(Landroid/view/View;)V

    .line 1090
    .line 1091
    .line 1092
    invoke-virtual {v0, v7}, Lcom/google/android/material/textfield/TextInputLayout;->setEnabled(Z)V

    .line 1093
    .line 1094
    .line 1095
    invoke-virtual {v0, v14}, Lcom/google/android/material/textfield/TextInputLayout;->l(Z)V

    .line 1096
    .line 1097
    .line 1098
    invoke-virtual {v0, v2}, Lcom/google/android/material/textfield/TextInputLayout;->k(Z)V

    .line 1099
    .line 1100
    .line 1101
    iget-boolean v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->e:Z

    .line 1102
    .line 1103
    move/from16 v2, p3

    .line 1104
    .line 1105
    if-eq v1, v2, :cond_1f

    .line 1106
    .line 1107
    if-eqz v2, :cond_1e

    .line 1108
    .line 1109
    new-instance v1, Lhy;

    .line 1110
    .line 1111
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v3

    .line 1115
    invoke-direct {v1, v3}, Lhy;-><init>(Landroid/content/Context;)V

    .line 1116
    .line 1117
    .line 1118
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1119
    .line 1120
    const v3, 0x7f0b2995

    .line 1121
    .line 1122
    .line 1123
    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setId(I)V

    .line 1124
    .line 1125
    .line 1126
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1127
    .line 1128
    const/4 v6, 0x1

    .line 1129
    invoke-virtual {v1, v6}, Landroid/widget/TextView;->setMaxLines(I)V

    .line 1130
    .line 1131
    .line 1132
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1133
    .line 1134
    const/4 v3, 0x2

    .line 1135
    invoke-virtual {v9, v1, v3}, Lwfq;->a(Landroid/widget/TextView;I)V

    .line 1136
    .line 1137
    .line 1138
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1139
    .line 1140
    invoke-virtual {v1}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v1

    .line 1144
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 1145
    .line 1146
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v3

    .line 1150
    const v4, 0x7f07080b

    .line 1151
    .line 1152
    .line 1153
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 1154
    .line 1155
    .line 1156
    move-result v3

    .line 1157
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 1158
    .line 1159
    .line 1160
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->T()V

    .line 1161
    .line 1162
    .line 1163
    invoke-direct {v0}, Lcom/google/android/material/textfield/TextInputLayout;->S()V

    .line 1164
    .line 1165
    .line 1166
    goto :goto_8

    .line 1167
    :cond_1e
    iget-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1168
    .line 1169
    const/4 v3, 0x2

    .line 1170
    invoke-virtual {v9, v1, v3}, Lwfq;->e(Landroid/widget/TextView;I)V

    .line 1171
    .line 1172
    .line 1173
    const/4 v1, 0x0

    .line 1174
    iput-object v1, v0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 1175
    .line 1176
    :goto_8
    iput-boolean v2, v0, Lcom/google/android/material/textfield/TextInputLayout;->e:Z

    .line 1177
    .line 1178
    :cond_1f
    invoke-static/range {p2 .. p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1179
    .line 1180
    .line 1181
    move-result v1

    .line 1182
    if-eqz v1, :cond_20

    .line 1183
    .line 1184
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->A()Z

    .line 1185
    .line 1186
    .line 1187
    move-result v1

    .line 1188
    if-eqz v1, :cond_23

    .line 1189
    .line 1190
    const/4 v4, 0x0

    .line 1191
    invoke-virtual {v0, v4}, Lcom/google/android/material/textfield/TextInputLayout;->l(Z)V

    .line 1192
    .line 1193
    .line 1194
    goto :goto_9

    .line 1195
    :cond_20
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->A()Z

    .line 1196
    .line 1197
    .line 1198
    move-result v1

    .line 1199
    if-nez v1, :cond_21

    .line 1200
    .line 1201
    const/4 v6, 0x1

    .line 1202
    invoke-virtual {v0, v6}, Lcom/google/android/material/textfield/TextInputLayout;->l(Z)V

    .line 1203
    .line 1204
    .line 1205
    :cond_21
    invoke-virtual {v9}, Lwfq;->c()V

    .line 1206
    .line 1207
    .line 1208
    move-object/from16 v0, p2

    .line 1209
    .line 1210
    iput-object v0, v9, Lwfq;->m:Ljava/lang/CharSequence;

    .line 1211
    .line 1212
    iget-object v1, v9, Lwfq;->o:Landroid/widget/TextView;

    .line 1213
    .line 1214
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 1215
    .line 1216
    .line 1217
    iget v1, v9, Lwfq;->d:I

    .line 1218
    .line 1219
    const/4 v3, 0x2

    .line 1220
    if-eq v1, v3, :cond_22

    .line 1221
    .line 1222
    iput v3, v9, Lwfq;->e:I

    .line 1223
    .line 1224
    :cond_22
    iget v2, v9, Lwfq;->e:I

    .line 1225
    .line 1226
    iget-object v3, v9, Lwfq;->o:Landroid/widget/TextView;

    .line 1227
    .line 1228
    invoke-virtual {v9, v3, v0}, Lwfq;->m(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z

    .line 1229
    .line 1230
    .line 1231
    move-result v0

    .line 1232
    invoke-virtual {v9, v1, v2, v0}, Lwfq;->l(IIZ)V

    .line 1233
    .line 1234
    .line 1235
    :cond_23
    :goto_9
    return-void
.end method

.method private final D()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 7
    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-ne v0, v2, :cond_2

    .line 12
    .line 13
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->aa()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 18
    .line 19
    const/high16 v2, 0x40000000    # 2.0f

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Lvzi;->c()F

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    div-float/2addr p0, v2

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {p0}, Lvzi;->c()F

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-virtual {p0}, Lvzi;->b()F

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    div-float/2addr p0, v2

    .line 38
    sub-float/2addr v0, p0

    .line 39
    float-to-int p0, v0

    .line 40
    invoke-static {v1, p0}, Ljava/lang/Math;->max(II)I

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    goto :goto_1

    .line 45
    :cond_1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 46
    .line 47
    invoke-virtual {p0}, Lvzi;->c()F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    :goto_0
    float-to-int v1, p0

    .line 52
    :cond_2
    :goto_1
    return v1
.end method

.method private final E(IZ)I
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->g()Ljava/lang/CharSequence;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    if-eqz p2, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwfx;->a()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->h()Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    if-eqz p2, :cond_1

    .line 21
    .line 22
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 23
    .line 24
    invoke-virtual {p0}, Lwfn;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 30
    .line 31
    invoke-virtual {p0}, Landroid/widget/EditText;->getCompoundPaddingLeft()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    :goto_0
    add-int/2addr p1, p0

    .line 36
    return p1
.end method

.method private final F(IZ)I
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->h()Ljava/lang/CharSequence;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    if-eqz p2, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwfn;->a()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->g()Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    if-eqz p2, :cond_1

    .line 21
    .line 22
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 23
    .line 24
    invoke-virtual {p0}, Lwfx;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 30
    .line 31
    invoke-virtual {p0}, Landroid/widget/EditText;->getCompoundPaddingRight()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    :goto_0
    sub-int/2addr p1, p0

    .line 36
    return p1
.end method

.method private final G(Landroid/graphics/Rect;)Landroid/graphics/Rect;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ag:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-static {p0}, Lvxw;->i(Landroid/view/View;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    iget v2, p1, Landroid/graphics/Rect;->bottom:I

    .line 12
    .line 13
    iput v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 14
    .line 15
    iget v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 16
    .line 17
    const/4 v3, 0x1

    .line 18
    if-eq v2, v3, :cond_1

    .line 19
    .line 20
    const/4 v3, 0x2

    .line 21
    if-eq v2, v3, :cond_0

    .line 22
    .line 23
    iget v2, p1, Landroid/graphics/Rect;->left:I

    .line 24
    .line 25
    invoke-direct {p0, v2, v1}, Lcom/google/android/material/textfield/TextInputLayout;->E(IZ)I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    iput v2, v0, Landroid/graphics/Rect;->left:I

    .line 30
    .line 31
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getPaddingTop()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    iput v2, v0, Landroid/graphics/Rect;->top:I

    .line 36
    .line 37
    iget p1, p1, Landroid/graphics/Rect;->right:I

    .line 38
    .line 39
    invoke-direct {p0, p1, v1}, Lcom/google/android/material/textfield/TextInputLayout;->F(IZ)I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    iput p0, v0, Landroid/graphics/Rect;->right:I

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    iget v1, p1, Landroid/graphics/Rect;->left:I

    .line 47
    .line 48
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 49
    .line 50
    invoke-virtual {v2}, Landroid/widget/EditText;->getPaddingLeft()I

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    add-int/2addr v1, v2

    .line 55
    iput v1, v0, Landroid/graphics/Rect;->left:I

    .line 56
    .line 57
    iget v1, p1, Landroid/graphics/Rect;->top:I

    .line 58
    .line 59
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->D()I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    sub-int/2addr v1, v2

    .line 64
    iput v1, v0, Landroid/graphics/Rect;->top:I

    .line 65
    .line 66
    iget p1, p1, Landroid/graphics/Rect;->right:I

    .line 67
    .line 68
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 69
    .line 70
    invoke-virtual {p0}, Landroid/widget/EditText;->getPaddingRight()I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    sub-int/2addr p1, p0

    .line 75
    iput p1, v0, Landroid/graphics/Rect;->right:I

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    iget v2, p1, Landroid/graphics/Rect;->left:I

    .line 79
    .line 80
    invoke-direct {p0, v2, v1}, Lcom/google/android/material/textfield/TextInputLayout;->E(IZ)I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    iput v2, v0, Landroid/graphics/Rect;->left:I

    .line 85
    .line 86
    iget v2, p1, Landroid/graphics/Rect;->top:I

    .line 87
    .line 88
    iget v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->W:I

    .line 89
    .line 90
    add-int/2addr v2, v3

    .line 91
    iput v2, v0, Landroid/graphics/Rect;->top:I

    .line 92
    .line 93
    iget p1, p1, Landroid/graphics/Rect;->right:I

    .line 94
    .line 95
    invoke-direct {p0, p1, v1}, Lcom/google/android/material/textfield/TextInputLayout;->F(IZ)I

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    iput p0, v0, Landroid/graphics/Rect;->right:I

    .line 100
    .line 101
    :goto_0
    return-object v0

    .line 102
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 103
    .line 104
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 105
    .line 106
    .line 107
    throw p0
.end method

.method private final H()Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->O:Lwcw;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-direct {p0, v0}, Lcom/google/android/material/textfield/TextInputLayout;->J(Z)Lwcw;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->O:Lwcw;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method private final I()Lcnw;
    .locals 4

    .line 1
    new-instance v0, Lcnw;

    .line 2
    .line 3
    invoke-direct {v0}, Lcpa;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const v2, 0x7f040838

    .line 11
    .line 12
    .line 13
    const/16 v3, 0x57

    .line 14
    .line 15
    invoke-static {v1, v2, v3}, Lwcs;->o(Landroid/content/Context;II)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    int-to-long v1, v1

    .line 20
    iput-wide v1, v0, Lcoe;->b:J

    .line 21
    .line 22
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const v1, 0x7f040842

    .line 27
    .line 28
    .line 29
    sget-object v2, Lvtz;->a:Landroid/animation/TimeInterpolator;

    .line 30
    .line 31
    invoke-static {p0, v1, v2}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    iput-object p0, v0, Lcoe;->c:Landroid/animation/TimeInterpolator;

    .line 36
    .line 37
    return-object v0
.end method

.method private final J(Z)Lwcw;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f0707ee

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    int-to-float v0, v0

    .line 13
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 14
    .line 15
    instance-of v2, v1, Lwft;

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    check-cast v1, Lwft;

    .line 20
    .line 21
    iget v1, v1, Lwft;->c:F

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    const v2, 0x7f070555

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    int-to-float v1, v1

    .line 36
    :goto_0
    const/4 v2, 0x1

    .line 37
    if-eq v2, p1, :cond_1

    .line 38
    .line 39
    const/4 p1, 0x0

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    move p1, v0

    .line 42
    :goto_1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    const v3, 0x7f070794

    .line 47
    .line 48
    .line 49
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    new-instance v3, Lwde;

    .line 54
    .line 55
    invoke-direct {v3}, Lwde;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3, p1}, Lwde;->c(F)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v3, p1}, Lwde;->d(F)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v3, v0}, Lwde;->a(F)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v3, v0}, Lwde;->b(F)V

    .line 68
    .line 69
    .line 70
    new-instance p1, Lwdf;

    .line 71
    .line 72
    invoke-direct {p1, v3}, Lwdf;-><init>(Lwde;)V

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 76
    .line 77
    instance-of v3, v0, Lwft;

    .line 78
    .line 79
    if-eqz v3, :cond_2

    .line 80
    .line 81
    check-cast v0, Lwft;

    .line 82
    .line 83
    iget-object v0, v0, Lwft;->d:Landroid/content/res/ColorStateList;

    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_2
    const/4 v0, 0x0

    .line 87
    :goto_2
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    sget v3, Lwcw;->B:I

    .line 92
    .line 93
    if-nez v0, :cond_3

    .line 94
    .line 95
    const-class v0, Lwcw;

    .line 96
    .line 97
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const v3, 0x7f0404e4

    .line 102
    .line 103
    .line 104
    invoke-static {p0, v3, v0}, Lvxv;->g(Landroid/content/Context;ILjava/lang/String;)I

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    :cond_3
    new-instance v3, Lwcw;

    .line 113
    .line 114
    invoke-direct {v3}, Lwcw;-><init>()V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v3, p0}, Lwcw;->H(Landroid/content/Context;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v3, v0}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v3, v1}, Lwcw;->J(F)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v3, p1}, Lwcw;->w(Lwdf;)V

    .line 127
    .line 128
    .line 129
    iget-object p0, v3, Lwcw;->p:Lwcu;

    .line 130
    .line 131
    iget-object p1, p0, Lwcu;->i:Landroid/graphics/Rect;

    .line 132
    .line 133
    if-nez p1, :cond_4

    .line 134
    .line 135
    new-instance p1, Landroid/graphics/Rect;

    .line 136
    .line 137
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 138
    .line 139
    .line 140
    iput-object p1, p0, Lwcu;->i:Landroid/graphics/Rect;

    .line 141
    .line 142
    :cond_4
    iget-object p0, v3, Lwcw;->p:Lwcu;

    .line 143
    .line 144
    iget-object p0, p0, Lwcu;->i:Landroid/graphics/Rect;

    .line 145
    .line 146
    const/4 p1, 0x0

    .line 147
    invoke-virtual {p0, p1, v2, p1, v2}, Landroid/graphics/Rect;->set(IIII)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v3}, Lwcw;->invalidateSelf()V

    .line 151
    .line 152
    .line 153
    return-object v3
.end method

.method private final K()V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-ne v0, v1, :cond_2

    .line 9
    .line 10
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->aa()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const v1, 0x7f0706e8

    .line 15
    .line 16
    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/widget/EditText;->getPaddingStart()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 26
    .line 27
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->v:I

    .line 28
    .line 29
    invoke-virtual {v3}, Lvzi;->c()F

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    int-to-float v4, v4

    .line 34
    add-float/2addr v3, v4

    .line 35
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 36
    .line 37
    invoke-virtual {v4}, Landroid/widget/EditText;->getPaddingEnd()I

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    float-to-int v1, v3

    .line 50
    invoke-virtual {v0, v2, v1, v4, p0}, Landroid/widget/EditText;->setPaddingRelative(IIII)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-static {v0}, Lwcs;->l(Landroid/content/Context;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_1

    .line 63
    .line 64
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 65
    .line 66
    invoke-virtual {v0}, Landroid/widget/EditText;->getPaddingStart()I

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    const v3, 0x7f0706eb

    .line 75
    .line 76
    .line 77
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 82
    .line 83
    invoke-virtual {v3}, Landroid/widget/EditText;->getPaddingEnd()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    const v4, 0x7f0706ea

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    invoke-virtual {v0, v1, v2, v3, p0}, Landroid/widget/EditText;->setPaddingRelative(IIII)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-static {v0}, Lwcs;->k(Landroid/content/Context;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-eqz v0, :cond_2

    .line 111
    .line 112
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 113
    .line 114
    invoke-virtual {v0}, Landroid/widget/EditText;->getPaddingStart()I

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 119
    .line 120
    .line 121
    move-result-object v3

    .line 122
    const v4, 0x7f0706e9

    .line 123
    .line 124
    .line 125
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 130
    .line 131
    invoke-virtual {v4}, Landroid/widget/EditText;->getPaddingEnd()I

    .line 132
    .line 133
    .line 134
    move-result v4

    .line 135
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    invoke-virtual {v0, v2, v3, v4, p0}, Landroid/widget/EditText;->setPaddingRelative(IIII)V

    .line 144
    .line 145
    .line 146
    :cond_2
    :goto_0
    return-void
.end method

.method private final L()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    invoke-virtual {v0}, Lwcw;->D()Lwdf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lwcw;->w(Lwdf;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 19
    .line 20
    const/4 v1, 0x2

    .line 21
    if-ne v0, v1, :cond_1

    .line 22
    .line 23
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Y()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 30
    .line 31
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 32
    .line 33
    int-to-float v1, v1

    .line 34
    iget v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 35
    .line 36
    invoke-virtual {v0, v1, v2}, Lwcw;->N(FI)V

    .line 37
    .line 38
    .line 39
    :cond_1
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 40
    .line 41
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    if-ne v1, v2, :cond_2

    .line 45
    .line 46
    const v0, 0x7f0404e4

    .line 47
    .line 48
    .line 49
    const/4 v1, 0x0

    .line 50
    invoke-static {p0, v0, v1}, Lvxv;->h(Landroid/view/View;II)I

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 55
    .line 56
    invoke-static {v1, v0}, Lbky;->c(II)I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    :cond_2
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 61
    .line 62
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 63
    .line 64
    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {v1, v0}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 69
    .line 70
    .line 71
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 72
    .line 73
    if-eqz v0, :cond_5

    .line 74
    .line 75
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 76
    .line 77
    if-eqz v1, :cond_5

    .line 78
    .line 79
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Y()Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-eqz v1, :cond_4

    .line 84
    .line 85
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 86
    .line 87
    invoke-virtual {v1}, Landroid/widget/EditText;->isFocused()Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-eqz v1, :cond_3

    .line 92
    .line 93
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ap:I

    .line 94
    .line 95
    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    goto :goto_0

    .line 100
    :cond_3
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 101
    .line 102
    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    :goto_0
    invoke-virtual {v0, v1}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 107
    .line 108
    .line 109
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 110
    .line 111
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 112
    .line 113
    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    invoke-virtual {v0, v1}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 118
    .line 119
    .line 120
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->invalidate()V

    .line 121
    .line 122
    .line 123
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->w()V

    .line 124
    .line 125
    .line 126
    :cond_6
    return-void
.end method

.method private final M()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 8
    .line 9
    check-cast p0, Lwff;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0, v0, v0, v0}, Lwff;->a(FFFF)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final N()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->j:Z

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 14
    .line 15
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->G:Lcnw;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lcoi;->b(Landroid/view/ViewGroup;Lcoe;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 21
    .line 22
    const/4 v0, 0x4

    .line 23
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method private final O()V
    .locals 6

    .line 1
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    if-eq v0, v2, :cond_3

    .line 9
    .line 10
    if-ne v0, v1, :cond_2

    .line 11
    .line 12
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 17
    .line 18
    instance-of v0, v0, Lwff;

    .line 19
    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 23
    .line 24
    sget v4, Lwff;->b:I

    .line 25
    .line 26
    new-instance v4, Lwfd;

    .line 27
    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    new-instance v0, Lwdf;

    .line 31
    .line 32
    invoke-direct {v0}, Lwdf;-><init>()V

    .line 33
    .line 34
    .line 35
    :cond_0
    new-instance v5, Landroid/graphics/RectF;

    .line 36
    .line 37
    invoke-direct {v5}, Landroid/graphics/RectF;-><init>()V

    .line 38
    .line 39
    .line 40
    invoke-direct {v4, v0, v5}, Lwfd;-><init>(Lwdf;Landroid/graphics/RectF;)V

    .line 41
    .line 42
    .line 43
    new-instance v0, Lwfe;

    .line 44
    .line 45
    invoke-direct {v0, v4}, Lwff;-><init>(Lwfd;)V

    .line 46
    .line 47
    .line 48
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    new-instance v0, Lwcw;

    .line 52
    .line 53
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 54
    .line 55
    invoke-direct {v0, v4}, Lwcw;-><init>(Lwdf;)V

    .line 56
    .line 57
    .line 58
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 59
    .line 60
    :goto_0
    iput-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 61
    .line 62
    iput-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 66
    .line 67
    new-instance v1, Ljava/lang/StringBuilder;

    .line 68
    .line 69
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    const-string v0, " is illegal; only @BoxBackgroundMode constants are supported."

    .line 76
    .line 77
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :cond_3
    new-instance v0, Lwcw;

    .line 89
    .line 90
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 91
    .line 92
    invoke-direct {v0, v3}, Lwcw;-><init>(Lwdf;)V

    .line 93
    .line 94
    .line 95
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 96
    .line 97
    new-instance v0, Lwcw;

    .line 98
    .line 99
    invoke-direct {v0}, Lwcw;-><init>()V

    .line 100
    .line 101
    .line 102
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 103
    .line 104
    new-instance v0, Lwcw;

    .line 105
    .line 106
    invoke-direct {v0}, Lwcw;-><init>()V

    .line 107
    .line 108
    .line 109
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_4
    iput-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 113
    .line 114
    iput-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 115
    .line 116
    iput-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 117
    .line 118
    :goto_1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->w()V

    .line 119
    .line 120
    .line 121
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 122
    .line 123
    .line 124
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 125
    .line 126
    if-ne v0, v2, :cond_6

    .line 127
    .line 128
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-static {v0}, Lwcs;->l(Landroid/content/Context;)Z

    .line 133
    .line 134
    .line 135
    move-result v0

    .line 136
    if-eqz v0, :cond_5

    .line 137
    .line 138
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    const v3, 0x7f0706ed

    .line 143
    .line 144
    .line 145
    invoke-virtual {v0, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 146
    .line 147
    .line 148
    move-result v0

    .line 149
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->W:I

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    invoke-static {v0}, Lwcs;->k(Landroid/content/Context;)Z

    .line 157
    .line 158
    .line 159
    move-result v0

    .line 160
    if-eqz v0, :cond_6

    .line 161
    .line 162
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getResources()Landroid/content/res/Resources;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    const v3, 0x7f0706ec

    .line 167
    .line 168
    .line 169
    invoke-virtual {v0, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->W:I

    .line 174
    .line 175
    :cond_6
    :goto_2
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->K()V

    .line 176
    .line 177
    .line 178
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 179
    .line 180
    if-eqz v0, :cond_7

    .line 181
    .line 182
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->V()V

    .line 183
    .line 184
    .line 185
    :cond_7
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 186
    .line 187
    instance-of v3, v0, Landroid/widget/AutoCompleteTextView;

    .line 188
    .line 189
    if-eqz v3, :cond_a

    .line 190
    .line 191
    check-cast v0, Landroid/widget/AutoCompleteTextView;

    .line 192
    .line 193
    invoke-virtual {v0}, Landroid/widget/AutoCompleteTextView;->getDropDownBackground()Landroid/graphics/drawable/Drawable;

    .line 194
    .line 195
    .line 196
    move-result-object v3

    .line 197
    if-nez v3, :cond_a

    .line 198
    .line 199
    iget v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 200
    .line 201
    if-ne v3, v1, :cond_8

    .line 202
    .line 203
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->H()Landroid/graphics/drawable/Drawable;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    invoke-virtual {v0, p0}, Landroid/widget/AutoCompleteTextView;->setDropDownBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 208
    .line 209
    .line 210
    goto :goto_3

    .line 211
    :cond_8
    if-ne v3, v2, :cond_a

    .line 212
    .line 213
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->P:Landroid/graphics/drawable/StateListDrawable;

    .line 214
    .line 215
    if-nez v1, :cond_9

    .line 216
    .line 217
    new-instance v1, Landroid/graphics/drawable/StateListDrawable;

    .line 218
    .line 219
    invoke-direct {v1}, Landroid/graphics/drawable/StateListDrawable;-><init>()V

    .line 220
    .line 221
    .line 222
    iput-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->P:Landroid/graphics/drawable/StateListDrawable;

    .line 223
    .line 224
    const v2, 0x10100aa

    .line 225
    .line 226
    .line 227
    filled-new-array {v2}, [I

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->H()Landroid/graphics/drawable/Drawable;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    invoke-virtual {v1, v2, v3}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V

    .line 236
    .line 237
    .line 238
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->P:Landroid/graphics/drawable/StateListDrawable;

    .line 239
    .line 240
    const/4 v2, 0x0

    .line 241
    new-array v3, v2, [I

    .line 242
    .line 243
    invoke-direct {p0, v2}, Lcom/google/android/material/textfield/TextInputLayout;->J(Z)Lwcw;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    invoke-virtual {v1, v3, v2}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V

    .line 248
    .line 249
    .line 250
    :cond_9
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->P:Landroid/graphics/drawable/StateListDrawable;

    .line 251
    .line 252
    invoke-virtual {v0, p0}, Landroid/widget/AutoCompleteTextView;->setDropDownBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 253
    .line 254
    .line 255
    :cond_a
    :goto_3
    return-void
.end method

.method private final P()V
    .locals 12

    .line 1
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_a

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ah:Landroid/graphics/RectF;

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 10
    .line 11
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 12
    .line 13
    invoke-virtual {v2}, Landroid/widget/EditText;->getWidth()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 18
    .line 19
    invoke-virtual {v3}, Landroid/widget/EditText;->getGravity()I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    iget-object v4, v1, Lvzi;->k:Ljava/lang/CharSequence;

    .line 24
    .line 25
    invoke-virtual {v1, v4}, Lvzi;->E(Ljava/lang/CharSequence;)Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    iput-boolean v4, v1, Lvzi;->l:Z

    .line 30
    .line 31
    const/4 v5, 0x1

    .line 32
    const/16 v6, 0x11

    .line 33
    .line 34
    const/4 v7, 0x5

    .line 35
    const v8, 0x800005

    .line 36
    .line 37
    .line 38
    const/high16 v9, 0x40000000    # 2.0f

    .line 39
    .line 40
    if-eq v3, v6, :cond_3

    .line 41
    .line 42
    and-int/lit8 v10, v3, 0x7

    .line 43
    .line 44
    if-eq v10, v5, :cond_3

    .line 45
    .line 46
    and-int v10, v3, v8

    .line 47
    .line 48
    if-eq v10, v8, :cond_1

    .line 49
    .line 50
    and-int/lit8 v10, v3, 0x5

    .line 51
    .line 52
    if-eq v10, v7, :cond_1

    .line 53
    .line 54
    if-eqz v4, :cond_0

    .line 55
    .line 56
    iget-object v4, v1, Lvzi;->e:Landroid/graphics/Rect;

    .line 57
    .line 58
    iget v4, v4, Landroid/graphics/Rect;->right:I

    .line 59
    .line 60
    int-to-float v4, v4

    .line 61
    iget v10, v1, Lvzi;->p:F

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    iget-object v4, v1, Lvzi;->e:Landroid/graphics/Rect;

    .line 65
    .line 66
    iget v4, v4, Landroid/graphics/Rect;->left:I

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    if-eqz v4, :cond_2

    .line 70
    .line 71
    iget-object v4, v1, Lvzi;->e:Landroid/graphics/Rect;

    .line 72
    .line 73
    iget v4, v4, Landroid/graphics/Rect;->left:I

    .line 74
    .line 75
    :goto_0
    int-to-float v4, v4

    .line 76
    goto :goto_2

    .line 77
    :cond_2
    iget-object v4, v1, Lvzi;->e:Landroid/graphics/Rect;

    .line 78
    .line 79
    iget v4, v4, Landroid/graphics/Rect;->right:I

    .line 80
    .line 81
    int-to-float v4, v4

    .line 82
    iget v10, v1, Lvzi;->p:F

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_3
    int-to-float v4, v2

    .line 86
    div-float/2addr v4, v9

    .line 87
    iget v10, v1, Lvzi;->p:F

    .line 88
    .line 89
    div-float/2addr v10, v9

    .line 90
    :goto_1
    sub-float/2addr v4, v10

    .line 91
    :goto_2
    iget-object v10, v1, Lvzi;->e:Landroid/graphics/Rect;

    .line 92
    .line 93
    iget v11, v10, Landroid/graphics/Rect;->left:I

    .line 94
    .line 95
    int-to-float v11, v11

    .line 96
    invoke-static {v4, v11}, Ljava/lang/Math;->max(FF)F

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    iput v4, v0, Landroid/graphics/RectF;->left:F

    .line 101
    .line 102
    iget v4, v10, Landroid/graphics/Rect;->top:I

    .line 103
    .line 104
    int-to-float v4, v4

    .line 105
    iput v4, v0, Landroid/graphics/RectF;->top:F

    .line 106
    .line 107
    if-eq v3, v6, :cond_7

    .line 108
    .line 109
    and-int/lit8 v4, v3, 0x7

    .line 110
    .line 111
    if-eq v4, v5, :cond_7

    .line 112
    .line 113
    and-int v2, v3, v8

    .line 114
    .line 115
    if-eq v2, v8, :cond_5

    .line 116
    .line 117
    and-int/2addr v3, v7

    .line 118
    if-eq v3, v7, :cond_5

    .line 119
    .line 120
    iget-boolean v2, v1, Lvzi;->l:Z

    .line 121
    .line 122
    if-eqz v2, :cond_4

    .line 123
    .line 124
    iget v2, v10, Landroid/graphics/Rect;->right:I

    .line 125
    .line 126
    goto :goto_3

    .line 127
    :cond_4
    iget v2, v0, Landroid/graphics/RectF;->left:F

    .line 128
    .line 129
    iget v3, v1, Lvzi;->p:F

    .line 130
    .line 131
    goto :goto_4

    .line 132
    :cond_5
    iget-boolean v2, v1, Lvzi;->l:Z

    .line 133
    .line 134
    if-eqz v2, :cond_6

    .line 135
    .line 136
    iget v2, v0, Landroid/graphics/RectF;->left:F

    .line 137
    .line 138
    iget v3, v1, Lvzi;->p:F

    .line 139
    .line 140
    goto :goto_4

    .line 141
    :cond_6
    iget v2, v10, Landroid/graphics/Rect;->right:I

    .line 142
    .line 143
    :goto_3
    int-to-float v2, v2

    .line 144
    goto :goto_5

    .line 145
    :cond_7
    int-to-float v2, v2

    .line 146
    div-float/2addr v2, v9

    .line 147
    iget v3, v1, Lvzi;->p:F

    .line 148
    .line 149
    div-float/2addr v3, v9

    .line 150
    :goto_4
    add-float/2addr v2, v3

    .line 151
    :goto_5
    iget v3, v10, Landroid/graphics/Rect;->right:I

    .line 152
    .line 153
    int-to-float v3, v3

    .line 154
    invoke-static {v2, v3}, Ljava/lang/Math;->min(FF)F

    .line 155
    .line 156
    .line 157
    move-result v2

    .line 158
    iput v2, v0, Landroid/graphics/RectF;->right:F

    .line 159
    .line 160
    iget v2, v10, Landroid/graphics/Rect;->top:I

    .line 161
    .line 162
    int-to-float v2, v2

    .line 163
    invoke-virtual {v1}, Lvzi;->c()F

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    add-float/2addr v2, v3

    .line 168
    iput v2, v0, Landroid/graphics/RectF;->bottom:F

    .line 169
    .line 170
    iget-object v2, v1, Lvzi;->o:Landroid/text/StaticLayout;

    .line 171
    .line 172
    if-eqz v2, :cond_9

    .line 173
    .line 174
    invoke-virtual {v1}, Lvzi;->I()Z

    .line 175
    .line 176
    .line 177
    move-result v2

    .line 178
    if-nez v2, :cond_9

    .line 179
    .line 180
    iget-object v2, v1, Lvzi;->o:Landroid/text/StaticLayout;

    .line 181
    .line 182
    invoke-virtual {v2}, Landroid/text/StaticLayout;->getLineCount()I

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    add-int/lit8 v3, v3, -0x1

    .line 187
    .line 188
    invoke-virtual {v2, v3}, Landroid/text/StaticLayout;->getLineWidth(I)F

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    iget v3, v1, Lvzi;->g:F

    .line 193
    .line 194
    iget v4, v1, Lvzi;->f:F

    .line 195
    .line 196
    div-float/2addr v3, v4

    .line 197
    mul-float/2addr v2, v3

    .line 198
    iget-boolean v1, v1, Lvzi;->l:Z

    .line 199
    .line 200
    if-eqz v1, :cond_8

    .line 201
    .line 202
    iget v1, v0, Landroid/graphics/RectF;->right:F

    .line 203
    .line 204
    sub-float/2addr v1, v2

    .line 205
    iput v1, v0, Landroid/graphics/RectF;->left:F

    .line 206
    .line 207
    goto :goto_6

    .line 208
    :cond_8
    iget v1, v0, Landroid/graphics/RectF;->left:F

    .line 209
    .line 210
    add-float/2addr v1, v2

    .line 211
    iput v1, v0, Landroid/graphics/RectF;->right:F

    .line 212
    .line 213
    :cond_9
    :goto_6
    invoke-virtual {v0}, Landroid/graphics/RectF;->width()F

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    const/4 v2, 0x0

    .line 218
    cmpg-float v1, v1, v2

    .line 219
    .line 220
    if-lez v1, :cond_a

    .line 221
    .line 222
    invoke-virtual {v0}, Landroid/graphics/RectF;->height()F

    .line 223
    .line 224
    .line 225
    move-result v1

    .line 226
    cmpg-float v1, v1, v2

    .line 227
    .line 228
    if-lez v1, :cond_a

    .line 229
    .line 230
    iget v1, v0, Landroid/graphics/RectF;->left:F

    .line 231
    .line 232
    iget v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->V:I

    .line 233
    .line 234
    int-to-float v3, v3

    .line 235
    sub-float/2addr v1, v3

    .line 236
    iput v1, v0, Landroid/graphics/RectF;->left:F

    .line 237
    .line 238
    iget v1, v0, Landroid/graphics/RectF;->right:F

    .line 239
    .line 240
    add-float/2addr v1, v3

    .line 241
    iput v1, v0, Landroid/graphics/RectF;->right:F

    .line 242
    .line 243
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getPaddingLeft()I

    .line 244
    .line 245
    .line 246
    move-result v1

    .line 247
    neg-int v1, v1

    .line 248
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getPaddingTop()I

    .line 249
    .line 250
    .line 251
    move-result v3

    .line 252
    neg-int v3, v3

    .line 253
    invoke-virtual {v0}, Landroid/graphics/RectF;->height()F

    .line 254
    .line 255
    .line 256
    move-result v4

    .line 257
    div-float/2addr v4, v9

    .line 258
    iget v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 259
    .line 260
    int-to-float v5, v5

    .line 261
    int-to-float v3, v3

    .line 262
    sub-float/2addr v3, v4

    .line 263
    int-to-float v1, v1

    .line 264
    add-float/2addr v3, v5

    .line 265
    invoke-virtual {v0, v1, v3}, Landroid/graphics/RectF;->offset(FF)V

    .line 266
    .line 267
    .line 268
    iput v2, v0, Landroid/graphics/RectF;->top:F

    .line 269
    .line 270
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 271
    .line 272
    check-cast p0, Lwff;

    .line 273
    .line 274
    iget v1, v0, Landroid/graphics/RectF;->left:F

    .line 275
    .line 276
    iget v2, v0, Landroid/graphics/RectF;->top:F

    .line 277
    .line 278
    iget v3, v0, Landroid/graphics/RectF;->right:F

    .line 279
    .line 280
    iget v0, v0, Landroid/graphics/RectF;->bottom:F

    .line 281
    .line 282
    invoke-virtual {p0, v1, v2, v3, v0}, Lwff;->a(FFFF)V

    .line 283
    .line 284
    .line 285
    :cond_a
    return-void
.end method

.method private static Q(Landroid/view/ViewGroup;Z)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    if-ge v1, v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    invoke-virtual {v2, p1}, Landroid/view/View;->setEnabled(Z)V

    .line 13
    .line 14
    .line 15
    instance-of v3, v2, Landroid/view/ViewGroup;

    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    check-cast v2, Landroid/view/ViewGroup;

    .line 20
    .line 21
    invoke-static {v2, p1}, Lcom/google/android/material/textfield/TextInputLayout;->Q(Landroid/view/ViewGroup;Z)V

    .line 22
    .line 23
    .line 24
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    return-void
.end method

.method private final R(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->j:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-eqz v0, :cond_1

    .line 24
    .line 25
    const/16 v1, 0x8

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 28
    .line 29
    .line 30
    :cond_1
    const/4 v0, 0x0

    .line 31
    iput-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 32
    .line 33
    :cond_2
    :goto_0
    iput-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->j:Z

    .line 34
    .line 35
    :cond_3
    return-void
.end method

.method private final S()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {v0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :goto_0
    invoke-virtual {p0, v0}, Lcom/google/android/material/textfield/TextInputLayout;->u(Landroid/text/Editable;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method private final T()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->B:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->C:I

    .line 13
    .line 14
    :goto_0
    invoke-virtual {p0, v0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->t(Landroid/widget/TextView;I)V

    .line 15
    .line 16
    .line 17
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 18
    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->H:Landroid/content/res/ColorStateList;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 26
    .line 27
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 28
    .line 29
    .line 30
    :cond_1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->I:Landroid/content/res/ColorStateList;

    .line 35
    .line 36
    if-eqz v0, :cond_2

    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 39
    .line 40
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 41
    .line 42
    .line 43
    :cond_2
    return-void
.end method

.method private final U()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->J:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const v1, 0x7f040496

    .line 10
    .line 11
    .line 12
    invoke-static {v0, v1}, Lvxv;->j(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    :cond_0
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 17
    .line 18
    if-eqz v1, :cond_3

    .line 19
    .line 20
    invoke-static {v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/EditText;)Landroid/graphics/drawable/Drawable;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v1, :cond_3

    .line 25
    .line 26
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 27
    .line 28
    invoke-static {v1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/EditText;)Landroid/graphics/drawable/Drawable;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-virtual {v1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-nez v2, :cond_1

    .line 41
    .line 42
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 43
    .line 44
    if-eqz v2, :cond_2

    .line 45
    .line 46
    iget-boolean v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 47
    .line 48
    if-eqz v2, :cond_2

    .line 49
    .line 50
    :cond_1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->K:Landroid/content/res/ColorStateList;

    .line 51
    .line 52
    if-eqz p0, :cond_2

    .line 53
    .line 54
    move-object v0, p0

    .line 55
    :cond_2
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 56
    .line 57
    .line 58
    :cond_3
    return-void
.end method

.method private final V()V
    .locals 3

    .line 1
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Landroid/widget/LinearLayout$LayoutParams;

    .line 13
    .line 14
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->D()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    iget v2, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 19
    .line 20
    if-eq p0, v2, :cond_0

    .line 21
    .line 22
    iput p0, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 23
    .line 24
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->requestLayout()V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method private final W()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {v0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-virtual {p0, v0}, Lcom/google/android/material/textfield/TextInputLayout;->y(Landroid/text/Editable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final X(ZZ)V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 8
    .line 9
    const v2, 0x1010367

    .line 10
    .line 11
    .line 12
    const v3, 0x101009e

    .line 13
    .line 14
    .line 15
    filled-new-array {v2, v3}, [I

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v1, v2, v0}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 24
    .line 25
    const v4, 0x10102fe

    .line 26
    .line 27
    .line 28
    filled-new-array {v4, v3}, [I

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-virtual {v2, v3, v0}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz p1, :cond_0

    .line 37
    .line 38
    move v0, v2

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    if-eqz p2, :cond_1

    .line 41
    .line 42
    move v0, v1

    .line 43
    :cond_1
    :goto_0
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 44
    .line 45
    return-void
.end method

.method private final Y()Z
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 2
    .line 3
    if-ltz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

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

.method private final Z()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->M:Ljava/lang/CharSequence;

    .line 6
    .line 7
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 14
    .line 15
    instance-of p0, p0, Lwff;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method private final aa()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 2
    .line 3
    iget p0, p0, Lvzi;->q:I

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :cond_0
    return v0
.end method

.method private final ab()Z
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/widget/EditText;->getMinLines()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-le p0, v1, :cond_1

    .line 13
    .line 14
    :cond_0
    const/4 v1, 0x0

    .line 15
    :cond_1
    return v1
.end method

.method static synthetic c(Landroid/text/Editable;)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/text/Editable;->length()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget-boolean p0, p0, Lwfq;->n:Z

    .line 4
    .line 5
    return p0
.end method

.method public final B()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget v0, p0, Lwfq;->e:I

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lwfq;->f:Ljava/lang/CharSequence;

    .line 13
    .line 14
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    :cond_0
    const/4 v1, 0x0

    .line 21
    :cond_1
    return v1
.end method

.method public final C()Z
    .locals 10

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_f

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 7
    .line 8
    iget-object v2, v0, Lwfx;->c:Lcom/google/android/material/internal/CheckableImageButton;

    .line 9
    .line 10
    invoke-virtual {v2}, Lcom/google/android/material/internal/CheckableImageButton;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const/4 v3, 0x2

    .line 15
    const/4 v4, 0x3

    .line 16
    const/4 v5, 0x0

    .line 17
    const/4 v6, 0x1

    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->g()Ljava/lang/CharSequence;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    if-eqz v2, :cond_3

    .line 25
    .line 26
    iget-object v2, v0, Lwfx;->a:Landroid/widget/TextView;

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/widget/TextView;->getVisibility()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-nez v2, :cond_3

    .line 33
    .line 34
    :cond_0
    invoke-virtual {v0}, Lwfx;->getMeasuredWidth()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-lez v2, :cond_3

    .line 39
    .line 40
    invoke-virtual {v0}, Lwfx;->getMeasuredWidth()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 45
    .line 46
    invoke-virtual {v2}, Landroid/widget/EditText;->getPaddingLeft()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    sub-int/2addr v0, v2

    .line 51
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->ai:Landroid/graphics/drawable/Drawable;

    .line 56
    .line 57
    if-eqz v2, :cond_1

    .line 58
    .line 59
    iget v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aj:I

    .line 60
    .line 61
    if-eq v2, v0, :cond_2

    .line 62
    .line 63
    :cond_1
    new-instance v2, Landroid/graphics/drawable/ColorDrawable;

    .line 64
    .line 65
    invoke-direct {v2}, Landroid/graphics/drawable/ColorDrawable;-><init>()V

    .line 66
    .line 67
    .line 68
    iput-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->ai:Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aj:I

    .line 71
    .line 72
    invoke-virtual {v2, v1, v1, v0, v6}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 73
    .line 74
    .line 75
    :cond_2
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 76
    .line 77
    invoke-virtual {v0}, Landroid/widget/EditText;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    aget-object v2, v0, v1

    .line 82
    .line 83
    iget-object v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->ai:Landroid/graphics/drawable/Drawable;

    .line 84
    .line 85
    if-eq v2, v7, :cond_4

    .line 86
    .line 87
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 88
    .line 89
    aget-object v8, v0, v6

    .line 90
    .line 91
    aget-object v9, v0, v3

    .line 92
    .line 93
    aget-object v0, v0, v4

    .line 94
    .line 95
    invoke-virtual {v2, v7, v8, v9, v0}, Landroid/widget/EditText;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_3
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ai:Landroid/graphics/drawable/Drawable;

    .line 100
    .line 101
    if-eqz v0, :cond_4

    .line 102
    .line 103
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 104
    .line 105
    invoke-virtual {v0}, Landroid/widget/EditText;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 110
    .line 111
    aget-object v7, v0, v6

    .line 112
    .line 113
    aget-object v8, v0, v3

    .line 114
    .line 115
    aget-object v0, v0, v4

    .line 116
    .line 117
    invoke-virtual {v2, v5, v7, v8, v0}, Landroid/widget/EditText;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 118
    .line 119
    .line 120
    iput-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->ai:Landroid/graphics/drawable/Drawable;

    .line 121
    .line 122
    :goto_0
    move v0, v6

    .line 123
    goto :goto_1

    .line 124
    :cond_4
    move v0, v1

    .line 125
    :goto_1
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 126
    .line 127
    invoke-virtual {v2}, Lwfn;->t()Z

    .line 128
    .line 129
    .line 130
    move-result v7

    .line 131
    if-nez v7, :cond_6

    .line 132
    .line 133
    invoke-virtual {v2}, Lwfn;->r()Z

    .line 134
    .line 135
    .line 136
    move-result v7

    .line 137
    if-eqz v7, :cond_5

    .line 138
    .line 139
    invoke-virtual {v2}, Lwfn;->s()Z

    .line 140
    .line 141
    .line 142
    move-result v7

    .line 143
    if-nez v7, :cond_6

    .line 144
    .line 145
    :cond_5
    iget-object v7, v2, Lwfn;->h:Ljava/lang/CharSequence;

    .line 146
    .line 147
    if-eqz v7, :cond_c

    .line 148
    .line 149
    :cond_6
    invoke-virtual {v2}, Lwfn;->getMeasuredWidth()I

    .line 150
    .line 151
    .line 152
    move-result v7

    .line 153
    if-lez v7, :cond_c

    .line 154
    .line 155
    iget-object v7, v2, Lwfn;->i:Landroid/widget/TextView;

    .line 156
    .line 157
    invoke-virtual {v7}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 158
    .line 159
    .line 160
    move-result v7

    .line 161
    iget-object v8, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 162
    .line 163
    invoke-virtual {v8}, Landroid/widget/EditText;->getPaddingRight()I

    .line 164
    .line 165
    .line 166
    move-result v8

    .line 167
    sub-int/2addr v7, v8

    .line 168
    invoke-virtual {v2}, Lwfn;->t()Z

    .line 169
    .line 170
    .line 171
    move-result v8

    .line 172
    if-eqz v8, :cond_7

    .line 173
    .line 174
    iget-object v5, v2, Lwfn;->b:Lcom/google/android/material/internal/CheckableImageButton;

    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_7
    invoke-virtual {v2}, Lwfn;->r()Z

    .line 178
    .line 179
    .line 180
    move-result v8

    .line 181
    if-eqz v8, :cond_8

    .line 182
    .line 183
    invoke-virtual {v2}, Lwfn;->s()Z

    .line 184
    .line 185
    .line 186
    move-result v8

    .line 187
    if-eqz v8, :cond_8

    .line 188
    .line 189
    iget-object v5, v2, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 190
    .line 191
    :cond_8
    :goto_2
    if-eqz v5, :cond_9

    .line 192
    .line 193
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredWidth()I

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    add-int/2addr v7, v2

    .line 198
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 203
    .line 204
    invoke-virtual {v2}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    .line 205
    .line 206
    .line 207
    move-result v2

    .line 208
    add-int/2addr v7, v2

    .line 209
    :cond_9
    invoke-static {v1, v7}, Ljava/lang/Math;->max(II)I

    .line 210
    .line 211
    .line 212
    move-result v2

    .line 213
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 214
    .line 215
    invoke-virtual {v5}, Landroid/widget/EditText;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 216
    .line 217
    .line 218
    move-result-object v5

    .line 219
    iget-object v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 220
    .line 221
    if-eqz v7, :cond_a

    .line 222
    .line 223
    iget v8, p0, Lcom/google/android/material/textfield/TextInputLayout;->al:I

    .line 224
    .line 225
    if-eq v8, v2, :cond_b

    .line 226
    .line 227
    iput v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->al:I

    .line 228
    .line 229
    invoke-virtual {v7, v1, v1, v2, v6}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 230
    .line 231
    .line 232
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 233
    .line 234
    aget-object v1, v5, v1

    .line 235
    .line 236
    aget-object v2, v5, v6

    .line 237
    .line 238
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 239
    .line 240
    aget-object v3, v5, v4

    .line 241
    .line 242
    invoke-virtual {v0, v1, v2, p0, v3}, Landroid/widget/EditText;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 243
    .line 244
    .line 245
    goto :goto_3

    .line 246
    :cond_a
    new-instance v7, Landroid/graphics/drawable/ColorDrawable;

    .line 247
    .line 248
    invoke-direct {v7}, Landroid/graphics/drawable/ColorDrawable;-><init>()V

    .line 249
    .line 250
    .line 251
    iput-object v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 252
    .line 253
    iput v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->al:I

    .line 254
    .line 255
    invoke-virtual {v7, v1, v1, v2, v6}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 256
    .line 257
    .line 258
    :cond_b
    aget-object v2, v5, v3

    .line 259
    .line 260
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 261
    .line 262
    if-eq v2, v3, :cond_e

    .line 263
    .line 264
    iput-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->am:Landroid/graphics/drawable/Drawable;

    .line 265
    .line 266
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 267
    .line 268
    aget-object v0, v5, v1

    .line 269
    .line 270
    aget-object v1, v5, v6

    .line 271
    .line 272
    aget-object v2, v5, v4

    .line 273
    .line 274
    invoke-virtual {p0, v0, v1, v3, v2}, Landroid/widget/EditText;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 275
    .line 276
    .line 277
    :goto_3
    move v1, v6

    .line 278
    goto :goto_5

    .line 279
    :cond_c
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 280
    .line 281
    if-eqz v2, :cond_e

    .line 282
    .line 283
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 284
    .line 285
    invoke-virtual {v2}, Landroid/widget/EditText;->getCompoundDrawablesRelative()[Landroid/graphics/drawable/Drawable;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    aget-object v3, v2, v3

    .line 290
    .line 291
    iget-object v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 292
    .line 293
    if-ne v3, v7, :cond_d

    .line 294
    .line 295
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 296
    .line 297
    aget-object v1, v2, v1

    .line 298
    .line 299
    aget-object v3, v2, v6

    .line 300
    .line 301
    iget-object v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->am:Landroid/graphics/drawable/Drawable;

    .line 302
    .line 303
    aget-object v2, v2, v4

    .line 304
    .line 305
    invoke-virtual {v0, v1, v3, v7, v2}, Landroid/widget/EditText;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 306
    .line 307
    .line 308
    move v1, v6

    .line 309
    goto :goto_4

    .line 310
    :cond_d
    move v1, v0

    .line 311
    :goto_4
    iput-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->ak:Landroid/graphics/drawable/Drawable;

    .line 312
    .line 313
    goto :goto_5

    .line 314
    :cond_e
    move v1, v0

    .line 315
    :cond_f
    :goto_5
    return v1
.end method

.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 2
    .line 3
    iget p0, p0, Lwfn;->e:I

    .line 4
    .line 5
    return p0
.end method

.method public final addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V
    .locals 3

    .line 1
    instance-of v0, p1, Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_f

    .line 4
    .line 5
    new-instance p2, Landroid/widget/FrameLayout$LayoutParams;

    .line 6
    .line 7
    invoke-direct {p2, p3}, Landroid/widget/FrameLayout$LayoutParams;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 8
    .line 9
    .line 10
    iget v0, p2, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 11
    .line 12
    and-int/lit8 v0, v0, -0x71

    .line 13
    .line 14
    or-int/lit8 v0, v0, 0x10

    .line 15
    .line 16
    iput v0, p2, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 17
    .line 18
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 19
    .line 20
    invoke-virtual {v0, p1, p2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, p3}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->V()V

    .line 27
    .line 28
    .line 29
    check-cast p1, Landroid/widget/EditText;

    .line 30
    .line 31
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 32
    .line 33
    if-nez p2, :cond_e

    .line 34
    .line 35
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->a()I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    const/4 p3, 0x3

    .line 40
    if-eq p2, p3, :cond_0

    .line 41
    .line 42
    instance-of p2, p1, Lcom/google/android/material/textfield/TextInputEditText;

    .line 43
    .line 44
    if-nez p2, :cond_0

    .line 45
    .line 46
    const-string p2, "TextInputLayout"

    .line 47
    .line 48
    const-string p3, "EditText added is not a TextInputEditText. Please switch to using that class instead."

    .line 49
    .line 50
    invoke-static {p2, p3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 51
    .line 52
    .line 53
    :cond_0
    iput-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 54
    .line 55
    iget p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->x:I

    .line 56
    .line 57
    const/4 p3, -0x1

    .line 58
    if-eq p2, p3, :cond_1

    .line 59
    .line 60
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->p(I)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->z:I

    .line 65
    .line 66
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->q(I)V

    .line 67
    .line 68
    .line 69
    :goto_0
    iget p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->y:I

    .line 70
    .line 71
    if-eq p2, p3, :cond_2

    .line 72
    .line 73
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->n(I)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    iget p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->A:I

    .line 78
    .line 79
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->o(I)V

    .line 80
    .line 81
    .line 82
    :goto_1
    const/4 p2, 0x0

    .line 83
    iput-boolean p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->Q:Z

    .line 84
    .line 85
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->O()V

    .line 86
    .line 87
    .line 88
    new-instance p3, Lwga;

    .line 89
    .line 90
    invoke-direct {p3, p0}, Lwga;-><init>(Lcom/google/android/material/textfield/TextInputLayout;)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 94
    .line 95
    if-eqz v0, :cond_3

    .line 96
    .line 97
    invoke-static {v0, p3}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 98
    .line 99
    .line 100
    :cond_3
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 101
    .line 102
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 103
    .line 104
    invoke-virtual {v0}, Landroid/widget/EditText;->getTypeface()Landroid/graphics/Typeface;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-virtual {p3, v0}, Lvzi;->F(Landroid/graphics/Typeface;)Z

    .line 109
    .line 110
    .line 111
    move-result v1

    .line 112
    invoke-virtual {p3, v0}, Lvzi;->G(Landroid/graphics/Typeface;)Z

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-nez v1, :cond_4

    .line 117
    .line 118
    if-eqz v0, :cond_5

    .line 119
    .line 120
    :cond_4
    invoke-virtual {p3, p2}, Lvzi;->l(Z)V

    .line 121
    .line 122
    .line 123
    :cond_5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 124
    .line 125
    invoke-virtual {v0}, Landroid/widget/EditText;->getTextSize()F

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    invoke-virtual {p3, v0}, Lvzi;->y(F)V

    .line 130
    .line 131
    .line 132
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 133
    .line 134
    invoke-virtual {v0}, Landroid/widget/EditText;->getLetterSpacing()F

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    iget v1, p3, Lvzi;->n:F

    .line 139
    .line 140
    cmpl-float v1, v1, v0

    .line 141
    .line 142
    if-eqz v1, :cond_6

    .line 143
    .line 144
    iput v0, p3, Lvzi;->n:F

    .line 145
    .line 146
    invoke-virtual {p3, p2}, Lvzi;->l(Z)V

    .line 147
    .line 148
    .line 149
    :cond_6
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 150
    .line 151
    invoke-virtual {v0}, Landroid/widget/EditText;->getGravity()I

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    and-int/lit8 v1, v0, -0x71

    .line 156
    .line 157
    or-int/lit8 v1, v1, 0x30

    .line 158
    .line 159
    invoke-virtual {p3, v1}, Lvzi;->s(I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p3, v0}, Lvzi;->x(I)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p1}, Landroid/widget/EditText;->getMinimumHeight()I

    .line 166
    .line 167
    .line 168
    move-result p3

    .line 169
    iput p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->o:I

    .line 170
    .line 171
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 172
    .line 173
    new-instance v0, Lwfy;

    .line 174
    .line 175
    invoke-direct {v0, p0, p1}, Lwfy;-><init>(Lcom/google/android/material/textfield/TextInputLayout;Landroid/widget/EditText;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p3, v0}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 179
    .line 180
    .line 181
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 182
    .line 183
    if-nez p3, :cond_7

    .line 184
    .line 185
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 186
    .line 187
    invoke-virtual {p3}, Landroid/widget/EditText;->getHintTextColors()Landroid/content/res/ColorStateList;

    .line 188
    .line 189
    .line 190
    move-result-object p3

    .line 191
    iput-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 192
    .line 193
    :cond_7
    iget-boolean p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 194
    .line 195
    const/4 v0, 0x1

    .line 196
    if-eqz p3, :cond_9

    .line 197
    .line 198
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->M:Ljava/lang/CharSequence;

    .line 199
    .line 200
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 201
    .line 202
    .line 203
    move-result p3

    .line 204
    if-eqz p3, :cond_8

    .line 205
    .line 206
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 207
    .line 208
    invoke-virtual {p3}, Landroid/widget/EditText;->getHint()Ljava/lang/CharSequence;

    .line 209
    .line 210
    .line 211
    move-result-object p3

    .line 212
    iput-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->w:Ljava/lang/CharSequence;

    .line 213
    .line 214
    invoke-virtual {p0, p3}, Lcom/google/android/material/textfield/TextInputLayout;->m(Ljava/lang/CharSequence;)V

    .line 215
    .line 216
    .line 217
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 218
    .line 219
    const/4 v1, 0x0

    .line 220
    invoke-virtual {p3, v1}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 221
    .line 222
    .line 223
    :cond_8
    iput-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->l:Z

    .line 224
    .line 225
    :cond_9
    sget p3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 226
    .line 227
    const/16 v1, 0x1d

    .line 228
    .line 229
    if-lt p3, v1, :cond_a

    .line 230
    .line 231
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->U()V

    .line 232
    .line 233
    .line 234
    :cond_a
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 235
    .line 236
    if-eqz p3, :cond_b

    .line 237
    .line 238
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 239
    .line 240
    invoke-virtual {p3}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 241
    .line 242
    .line 243
    move-result-object p3

    .line 244
    invoke-virtual {p0, p3}, Lcom/google/android/material/textfield/TextInputLayout;->u(Landroid/text/Editable;)V

    .line 245
    .line 246
    .line 247
    :cond_b
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 248
    .line 249
    .line 250
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 251
    .line 252
    invoke-virtual {p3}, Lwfq;->b()V

    .line 253
    .line 254
    .line 255
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 256
    .line 257
    invoke-virtual {p3}, Lwfx;->bringToFront()V

    .line 258
    .line 259
    .line 260
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 261
    .line 262
    invoke-virtual {p3}, Lwfn;->bringToFront()V

    .line 263
    .line 264
    .line 265
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->n:Ljava/util/LinkedHashSet;

    .line 266
    .line 267
    invoke-virtual {v1}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 268
    .line 269
    .line 270
    move-result-object v1

    .line 271
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 272
    .line 273
    .line 274
    move-result v2

    .line 275
    if-eqz v2, :cond_c

    .line 276
    .line 277
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    check-cast v2, Lacjv;

    .line 282
    .line 283
    invoke-virtual {v2, p0}, Lacjv;->c(Lcom/google/android/material/textfield/TextInputLayout;)V

    .line 284
    .line 285
    .line 286
    goto :goto_2

    .line 287
    :cond_c
    invoke-virtual {p3}, Lwfn;->q()V

    .line 288
    .line 289
    .line 290
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 291
    .line 292
    .line 293
    move-result p3

    .line 294
    if-nez p3, :cond_d

    .line 295
    .line 296
    invoke-virtual {p1, p2}, Landroid/widget/EditText;->setEnabled(Z)V

    .line 297
    .line 298
    .line 299
    :cond_d
    invoke-virtual {p0, p2, v0}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 300
    .line 301
    .line 302
    goto :goto_3

    .line 303
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 304
    .line 305
    const-string p1, "We already have an EditText, can only have one"

    .line 306
    .line 307
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    throw p0

    .line 311
    :cond_f
    invoke-super {p0, p1, p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 312
    .line 313
    .line 314
    :goto_3
    return-void
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, -0x1

    .line 13
    :goto_0
    return p0
.end method

.method public final d()Lcom/google/android/material/internal/CheckableImageButton;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 2
    .line 3
    iget-object p0, p0, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 4
    .line 5
    return-object p0
.end method

.method public final dispatchProvideAutofillStructure(Landroid/view/ViewStructure;I)V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1, p2}, Landroid/widget/LinearLayout;->dispatchProvideAutofillStructure(Landroid/view/ViewStructure;I)V

    .line 6
    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->w:Ljava/lang/CharSequence;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_1

    .line 13
    .line 14
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->l:Z

    .line 15
    .line 16
    iput-boolean v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->l:Z

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/widget/EditText;->getHint()Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 23
    .line 24
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->w:Ljava/lang/CharSequence;

    .line 25
    .line 26
    invoke-virtual {v2, v3}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 27
    .line 28
    .line 29
    :try_start_0
    invoke-super {p0, p1, p2}, Landroid/widget/LinearLayout;->dispatchProvideAutofillStructure(Landroid/view/ViewStructure;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 35
    .line 36
    .line 37
    iput-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->l:Z

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :catchall_0
    move-exception p1

    .line 41
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 42
    .line 43
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    .line 44
    .line 45
    .line 46
    iput-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->l:Z

    .line 47
    .line 48
    throw p1

    .line 49
    :cond_1
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Lcom/google/android/material/textfield/TextInputLayout;)Landroid/view/autofill/AutofillId;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-static {p1, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/ViewStructure;Landroid/view/autofill/AutofillId;)V

    .line 54
    .line 55
    .line 56
    invoke-static {p0, p1, p2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Lcom/google/android/material/textfield/TextInputLayout;Landroid/view/ViewStructure;I)V

    .line 57
    .line 58
    .line 59
    invoke-static {p0, p1, p2}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Lcom/google/android/material/textfield/TextInputLayout;Landroid/view/ViewStructure;I)V

    .line 60
    .line 61
    .line 62
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 63
    .line 64
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getChildCount()I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    invoke-virtual {p1, v1}, Landroid/view/ViewStructure;->setChildCount(I)V

    .line 69
    .line 70
    .line 71
    :goto_0
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getChildCount()I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-ge v2, v1, :cond_3

    .line 76
    .line 77
    invoke-virtual {v0, v2}, Landroid/widget/FrameLayout;->getChildAt(I)Landroid/view/View;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {p1, v2}, Landroid/view/ViewStructure;->newChild(I)Landroid/view/ViewStructure;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-static {v1, v3, p2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Landroid/view/ViewStructure;I)V

    .line 86
    .line 87
    .line 88
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 89
    .line 90
    if-ne v1, v4, :cond_2

    .line 91
    .line 92
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->f()Ljava/lang/CharSequence;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    invoke-virtual {v3, v1}, Landroid/view/ViewStructure;->setHint(Ljava/lang/CharSequence;)V

    .line 97
    .line 98
    .line 99
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_3
    :goto_1
    return-void
.end method

.method protected final dispatchRestoreInstanceState(Landroid/util/SparseArray;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->r:Z

    .line 3
    .line 4
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->dispatchRestoreInstanceState(Landroid/util/SparseArray;)V

    .line 5
    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->r:Z

    .line 9
    .line 10
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 5

    .line 1
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->draw(Landroid/graphics/Canvas;)V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Lvzi;->h(Landroid/graphics/Canvas;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {v0, p1}, Lwcw;->draw(Landroid/graphics/Canvas;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/widget/EditText;->isFocused()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 33
    .line 34
    invoke-virtual {v0}, Lwcw;->getBounds()Landroid/graphics/Rect;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 39
    .line 40
    invoke-virtual {v1}, Lwcw;->getBounds()Landroid/graphics/Rect;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 45
    .line 46
    iget v2, v2, Lvzi;->a:F

    .line 47
    .line 48
    invoke-virtual {v1}, Landroid/graphics/Rect;->centerX()I

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    iget v4, v1, Landroid/graphics/Rect;->left:I

    .line 53
    .line 54
    invoke-static {v3, v4, v2}, Lvtz;->b(IIF)I

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    iput v4, v0, Landroid/graphics/Rect;->left:I

    .line 59
    .line 60
    iget v1, v1, Landroid/graphics/Rect;->right:I

    .line 61
    .line 62
    invoke-static {v3, v1, v2}, Lvtz;->b(IIF)I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    iput v1, v0, Landroid/graphics/Rect;->right:I

    .line 67
    .line 68
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 69
    .line 70
    invoke-virtual {p0, p1}, Lwcw;->draw(Landroid/graphics/Canvas;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    return-void
.end method

.method protected final drawableStateChanged()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aB:Z

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aB:Z

    .line 7
    .line 8
    invoke-super {p0}, Landroid/widget/LinearLayout;->drawableStateChanged()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getDrawableState()[I

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    invoke-virtual {v2, v1}, Lvzi;->H([I)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move v1, v3

    .line 26
    :goto_0
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 27
    .line 28
    if-eqz v2, :cond_3

    .line 29
    .line 30
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isLaidOut()Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-eqz v2, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-nez v2, :cond_2

    .line 41
    .line 42
    :cond_1
    move v0, v3

    .line 43
    :cond_2
    invoke-virtual {p0, v0, v3}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 44
    .line 45
    .line 46
    :cond_3
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 50
    .line 51
    .line 52
    if-eqz v1, :cond_4

    .line 53
    .line 54
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->invalidate()V

    .line 55
    .line 56
    .line 57
    :cond_4
    iput-boolean v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->aB:Z

    .line 58
    .line 59
    :cond_5
    return-void
.end method

.method public final e()Ljava/lang/CharSequence;
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget-boolean v0, p0, Lwfq;->g:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lwfq;->f:Ljava/lang/CharSequence;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final f()Ljava/lang/CharSequence;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->M:Ljava/lang/CharSequence;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public final g()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 2
    .line 3
    iget-object p0, p0, Lwfx;->b:Ljava/lang/CharSequence;

    .line 4
    .line 5
    return-object p0
.end method

.method public final getBaseline()I
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/widget/EditText;->getBaseline()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getPaddingTop()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    add-int/2addr v0, v1

    .line 14
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->D()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    add-int/2addr v0, p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-super {p0}, Landroid/widget/LinearLayout;->getBaseline()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    :goto_0
    return v0
.end method

.method public final h()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 2
    .line 3
    iget-object p0, p0, Lwfn;->h:Ljava/lang/CharSequence;

    .line 4
    .line 5
    return-object p0
.end method

.method final i(F)V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 2
    .line 3
    iget v1, v0, Lvzi;->a:F

    .line 4
    .line 5
    cmpl-float v1, v1, p1

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Landroid/animation/ValueAnimator;

    .line 14
    .line 15
    invoke-direct {v1}, Landroid/animation/ValueAnimator;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 19
    .line 20
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const v3, 0x7f040840

    .line 25
    .line 26
    .line 27
    sget-object v4, Lvtz;->b:Landroid/animation/TimeInterpolator;

    .line 28
    .line 29
    invoke-static {v2, v3, v4}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 34
    .line 35
    .line 36
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 37
    .line 38
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    const v3, 0x7f040836

    .line 43
    .line 44
    .line 45
    const/16 v4, 0xa7

    .line 46
    .line 47
    invoke-static {v2, v3, v4}, Lwcs;->o(Landroid/content/Context;II)I

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    int-to-long v2, v2

    .line 52
    invoke-virtual {v1, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 53
    .line 54
    .line 55
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 56
    .line 57
    new-instance v2, Lvvj;

    .line 58
    .line 59
    const/4 v3, 0x6

    .line 60
    invoke-direct {v2, p0, v3}, Lvvj;-><init>(Lcom/google/android/material/textfield/TextInputLayout;I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 64
    .line 65
    .line 66
    :cond_0
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 67
    .line 68
    iget v0, v0, Lvzi;->a:F

    .line 69
    .line 70
    const/4 v2, 0x2

    .line 71
    new-array v2, v2, [F

    .line 72
    .line 73
    const/4 v3, 0x0

    .line 74
    aput v0, v2, v3

    .line 75
    .line 76
    const/4 v0, 0x1

    .line 77
    aput p1, v2, v0

    .line 78
    .line 79
    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 83
    .line 84
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 85
    .line 86
    .line 87
    :cond_1
    return-void
.end method

.method public final j(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwfn;->m(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget-boolean v0, p0, Lwfq;->g:Z

    .line 4
    .line 5
    if-eq v0, p1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lwfq;->c()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lwfq;->a:Landroid/content/Context;

    .line 14
    .line 15
    new-instance v2, Lhy;

    .line 16
    .line 17
    invoke-direct {v2, v1}, Lhy;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    iput-object v2, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 21
    .line 22
    iget-object v1, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 23
    .line 24
    const v2, 0x7f0b2996

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setId(I)V

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 31
    .line 32
    const/4 v2, 0x5

    .line 33
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setTextAlignment(I)V

    .line 34
    .line 35
    .line 36
    iget v1, p0, Lwfq;->k:I

    .line 37
    .line 38
    invoke-virtual {p0, v1}, Lwfq;->h(I)V

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Lwfq;->l:Landroid/content/res/ColorStateList;

    .line 42
    .line 43
    invoke-virtual {p0, v1}, Lwfq;->i(Landroid/content/res/ColorStateList;)V

    .line 44
    .line 45
    .line 46
    iget-object v1, p0, Lwfq;->i:Ljava/lang/CharSequence;

    .line 47
    .line 48
    invoke-virtual {p0, v1}, Lwfq;->g(Ljava/lang/CharSequence;)V

    .line 49
    .line 50
    .line 51
    iget v1, p0, Lwfq;->j:I

    .line 52
    .line 53
    invoke-virtual {p0, v1}, Lwfq;->f(I)V

    .line 54
    .line 55
    .line 56
    iget-object v1, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 57
    .line 58
    const/4 v2, 0x4

    .line 59
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 60
    .line 61
    .line 62
    iget-object v1, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 63
    .line 64
    invoke-virtual {p0, v1, v0}, Lwfq;->a(Landroid/widget/TextView;I)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    invoke-virtual {p0}, Lwfq;->d()V

    .line 69
    .line 70
    .line 71
    iget-object v1, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 72
    .line 73
    invoke-virtual {p0, v1, v0}, Lwfq;->e(Landroid/widget/TextView;I)V

    .line 74
    .line 75
    .line 76
    const/4 v0, 0x0

    .line 77
    iput-object v0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 78
    .line 79
    iget-object v0, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 80
    .line 81
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 85
    .line 86
    .line 87
    :goto_0
    iput-boolean p1, p0, Lwfq;->g:Z

    .line 88
    .line 89
    :cond_1
    return-void
.end method

.method public final l(Z)V
    .locals 5

    .line 1
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 2
    .line 3
    iget-boolean v0, p0, Lwfq;->n:Z

    .line 4
    .line 5
    if-eq v0, p1, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Lwfq;->c()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    const/4 v1, 0x2

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-object v2, p0, Lwfq;->a:Landroid/content/Context;

    .line 15
    .line 16
    new-instance v3, Lhy;

    .line 17
    .line 18
    invoke-direct {v3, v2}, Lhy;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    iput-object v3, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 22
    .line 23
    iget-object v2, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 24
    .line 25
    const v3, 0x7f0b2997

    .line 26
    .line 27
    .line 28
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setId(I)V

    .line 29
    .line 30
    .line 31
    iget-object v2, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 32
    .line 33
    const/4 v3, 0x5

    .line 34
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setTextAlignment(I)V

    .line 35
    .line 36
    .line 37
    iget-object v2, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 38
    .line 39
    const/4 v3, 0x4

    .line 40
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 41
    .line 42
    .line 43
    iget-object v2, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 44
    .line 45
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setImportantForAccessibility(I)V

    .line 46
    .line 47
    .line 48
    iget v1, p0, Lwfq;->p:I

    .line 49
    .line 50
    invoke-virtual {p0, v1}, Lwfq;->j(I)V

    .line 51
    .line 52
    .line 53
    iget-object v1, p0, Lwfq;->q:Landroid/content/res/ColorStateList;

    .line 54
    .line 55
    invoke-virtual {p0, v1}, Lwfq;->k(Landroid/content/res/ColorStateList;)V

    .line 56
    .line 57
    .line 58
    iget-object v1, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 59
    .line 60
    invoke-virtual {p0, v1, v0}, Lwfq;->a(Landroid/widget/TextView;I)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    invoke-virtual {p0}, Lwfq;->c()V

    .line 65
    .line 66
    .line 67
    iget v2, p0, Lwfq;->d:I

    .line 68
    .line 69
    if-ne v2, v1, :cond_1

    .line 70
    .line 71
    const/4 v1, 0x0

    .line 72
    iput v1, p0, Lwfq;->e:I

    .line 73
    .line 74
    :cond_1
    iget v1, p0, Lwfq;->e:I

    .line 75
    .line 76
    iget-object v3, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 77
    .line 78
    const-string v4, ""

    .line 79
    .line 80
    invoke-virtual {p0, v3, v4}, Lwfq;->m(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    invoke-virtual {p0, v2, v1, v3}, Lwfq;->l(IIZ)V

    .line 85
    .line 86
    .line 87
    iget-object v1, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 88
    .line 89
    invoke-virtual {p0, v1, v0}, Lwfq;->e(Landroid/widget/TextView;I)V

    .line 90
    .line 91
    .line 92
    const/4 v0, 0x0

    .line 93
    iput-object v0, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 94
    .line 95
    iget-object v0, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 96
    .line 97
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 101
    .line 102
    .line 103
    :goto_0
    iput-boolean p1, p0, Lwfq;->n:Z

    .line 104
    .line 105
    :cond_2
    return-void
.end method

.method public final m(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->M:Ljava/lang/CharSequence;

    .line 6
    .line 7
    invoke-static {p1, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iput-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->M:Ljava/lang/CharSequence;

    .line 14
    .line 15
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Lvzi;->C(Ljava/lang/CharSequence;)V

    .line 18
    .line 19
    .line 20
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 21
    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->P()V

    .line 25
    .line 26
    .line 27
    :cond_0
    const/16 p1, 0x800

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lcom/google/android/material/textfield/TextInputLayout;->sendAccessibilityEvent(I)V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method public final n(I)V
    .locals 1

    .line 1
    iput p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->y:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setMaxEms(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final o(I)V
    .locals 1

    .line 1
    iput p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->A:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setMaxWidth(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method protected final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lvzi;->k(Landroid/content/res/Configuration;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final onGlobalLayout()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwfn;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1, p0}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    iput-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aC:Z

    .line 12
    .line 13
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 18
    .line 19
    invoke-virtual {v0}, Lwfn;->getMeasuredHeight()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    invoke-virtual {v2}, Lwfx;->getMeasuredHeight()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    invoke-static {v0, v2}, Ljava/lang/Math;->max(II)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 32
    .line 33
    invoke-virtual {v2}, Landroid/widget/EditText;->getMeasuredHeight()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-ge v2, v0, :cond_0

    .line 38
    .line 39
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 40
    .line 41
    invoke-virtual {v1, v0}, Landroid/widget/EditText;->setMinimumHeight(I)V

    .line 42
    .line 43
    .line 44
    const/4 v1, 0x1

    .line 45
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->C()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v1, :cond_1

    .line 50
    .line 51
    if-eqz v0, :cond_2

    .line 52
    .line 53
    :cond_1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 54
    .line 55
    new-instance v1, Lweo;

    .line 56
    .line 57
    const/4 v2, 0x5

    .line 58
    invoke-direct {v1, p0, v2}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, v1}, Landroid/widget/EditText;->post(Ljava/lang/Runnable;)Z

    .line 62
    .line 63
    .line 64
    :cond_2
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 7

    .line 1
    invoke-super/range {p0 .. p5}, Landroid/widget/LinearLayout;->onLayout(ZIIII)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 5
    .line 6
    if-eqz p1, :cond_7

    .line 7
    .line 8
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->af:Landroid/graphics/Rect;

    .line 9
    .line 10
    invoke-static {p0, p1, p2}, Lvzj;->a(Landroid/view/ViewGroup;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget p1, p2, Landroid/graphics/Rect;->bottom:I

    .line 18
    .line 19
    iget p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->ab:I

    .line 20
    .line 21
    sub-int/2addr p1, p3

    .line 22
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->R:Lwcw;

    .line 23
    .line 24
    iget p4, p2, Landroid/graphics/Rect;->left:I

    .line 25
    .line 26
    iget p5, p2, Landroid/graphics/Rect;->right:I

    .line 27
    .line 28
    iget v0, p2, Landroid/graphics/Rect;->bottom:I

    .line 29
    .line 30
    invoke-virtual {p3, p4, p1, p5, v0}, Lwcw;->setBounds(IIII)V

    .line 31
    .line 32
    .line 33
    :cond_0
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 34
    .line 35
    if-eqz p1, :cond_1

    .line 36
    .line 37
    iget p1, p2, Landroid/graphics/Rect;->bottom:I

    .line 38
    .line 39
    iget p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->ac:I

    .line 40
    .line 41
    sub-int/2addr p1, p3

    .line 42
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->S:Lwcw;

    .line 43
    .line 44
    iget p4, p2, Landroid/graphics/Rect;->left:I

    .line 45
    .line 46
    iget p5, p2, Landroid/graphics/Rect;->right:I

    .line 47
    .line 48
    iget v0, p2, Landroid/graphics/Rect;->bottom:I

    .line 49
    .line 50
    invoke-virtual {p3, p4, p1, p5, v0}, Lwcw;->setBounds(IIII)V

    .line 51
    .line 52
    .line 53
    :cond_1
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->L:Z

    .line 54
    .line 55
    if-eqz p1, :cond_7

    .line 56
    .line 57
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 58
    .line 59
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/widget/EditText;->getTextSize()F

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    invoke-virtual {v0, p1}, Lvzi;->y(F)V

    .line 66
    .line 67
    .line 68
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 69
    .line 70
    invoke-virtual {p1}, Landroid/widget/EditText;->getGravity()I

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    and-int/lit8 p3, p1, -0x71

    .line 75
    .line 76
    or-int/lit8 p3, p3, 0x30

    .line 77
    .line 78
    invoke-virtual {v0, p3}, Lvzi;->s(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0, p1}, Lvzi;->x(I)V

    .line 82
    .line 83
    .line 84
    invoke-direct {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->G(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-virtual {v0, p1}, Lvzi;->n(Landroid/graphics/Rect;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 92
    .line 93
    if-eqz p1, :cond_6

    .line 94
    .line 95
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ag:Landroid/graphics/Rect;

    .line 96
    .line 97
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->aa()Z

    .line 98
    .line 99
    .line 100
    move-result p3

    .line 101
    if-eqz p3, :cond_2

    .line 102
    .line 103
    invoke-virtual {v0}, Lvzi;->e()F

    .line 104
    .line 105
    .line 106
    move-result p3

    .line 107
    goto :goto_0

    .line 108
    :cond_2
    invoke-virtual {v0}, Lvzi;->d()F

    .line 109
    .line 110
    .line 111
    move-result p3

    .line 112
    iget p4, v0, Lvzi;->i:I

    .line 113
    .line 114
    int-to-float p4, p4

    .line 115
    mul-float/2addr p3, p4

    .line 116
    :goto_0
    iget p4, p2, Landroid/graphics/Rect;->left:I

    .line 117
    .line 118
    iget-object p5, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 119
    .line 120
    invoke-virtual {p5}, Landroid/widget/EditText;->getCompoundPaddingLeft()I

    .line 121
    .line 122
    .line 123
    move-result p5

    .line 124
    add-int/2addr p4, p5

    .line 125
    iput p4, p1, Landroid/graphics/Rect;->left:I

    .line 126
    .line 127
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->ab()Z

    .line 128
    .line 129
    .line 130
    move-result p4

    .line 131
    const/high16 p5, 0x40000000    # 2.0f

    .line 132
    .line 133
    const/4 v6, 0x0

    .line 134
    if-eqz p4, :cond_3

    .line 135
    .line 136
    invoke-virtual {p2}, Landroid/graphics/Rect;->centerY()I

    .line 137
    .line 138
    .line 139
    move-result p4

    .line 140
    int-to-float p4, p4

    .line 141
    div-float p5, p3, p5

    .line 142
    .line 143
    sub-float/2addr p4, p5

    .line 144
    float-to-int p4, p4

    .line 145
    goto :goto_2

    .line 146
    :cond_3
    iget p4, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 147
    .line 148
    if-nez p4, :cond_4

    .line 149
    .line 150
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->aa()Z

    .line 151
    .line 152
    .line 153
    move-result p4

    .line 154
    if-nez p4, :cond_4

    .line 155
    .line 156
    invoke-virtual {v0}, Lvzi;->e()F

    .line 157
    .line 158
    .line 159
    move-result p4

    .line 160
    div-float/2addr p4, p5

    .line 161
    float-to-int p4, p4

    .line 162
    goto :goto_1

    .line 163
    :cond_4
    move p4, v6

    .line 164
    :goto_1
    iget p5, p2, Landroid/graphics/Rect;->top:I

    .line 165
    .line 166
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 167
    .line 168
    invoke-virtual {v1}, Landroid/widget/EditText;->getCompoundPaddingTop()I

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    add-int/2addr p5, v1

    .line 173
    sub-int p4, p5, p4

    .line 174
    .line 175
    :goto_2
    iput p4, p1, Landroid/graphics/Rect;->top:I

    .line 176
    .line 177
    iget p4, p2, Landroid/graphics/Rect;->right:I

    .line 178
    .line 179
    iget-object p5, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 180
    .line 181
    invoke-virtual {p5}, Landroid/widget/EditText;->getCompoundPaddingRight()I

    .line 182
    .line 183
    .line 184
    move-result p5

    .line 185
    sub-int/2addr p4, p5

    .line 186
    iput p4, p1, Landroid/graphics/Rect;->right:I

    .line 187
    .line 188
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->ab()Z

    .line 189
    .line 190
    .line 191
    move-result p4

    .line 192
    if-eqz p4, :cond_5

    .line 193
    .line 194
    iget p2, p1, Landroid/graphics/Rect;->top:I

    .line 195
    .line 196
    int-to-float p2, p2

    .line 197
    add-float/2addr p2, p3

    .line 198
    float-to-int p2, p2

    .line 199
    goto :goto_3

    .line 200
    :cond_5
    iget p2, p2, Landroid/graphics/Rect;->bottom:I

    .line 201
    .line 202
    iget-object p3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 203
    .line 204
    invoke-virtual {p3}, Landroid/widget/EditText;->getCompoundPaddingBottom()I

    .line 205
    .line 206
    .line 207
    move-result p3

    .line 208
    sub-int/2addr p2, p3

    .line 209
    :goto_3
    iput p2, p1, Landroid/graphics/Rect;->bottom:I

    .line 210
    .line 211
    iget v1, p1, Landroid/graphics/Rect;->left:I

    .line 212
    .line 213
    iget v2, p1, Landroid/graphics/Rect;->top:I

    .line 214
    .line 215
    iget v3, p1, Landroid/graphics/Rect;->right:I

    .line 216
    .line 217
    iget v4, p1, Landroid/graphics/Rect;->bottom:I

    .line 218
    .line 219
    const/4 v5, 0x1

    .line 220
    invoke-virtual/range {v0 .. v5}, Lvzi;->t(IIIIZ)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v0, v6}, Lvzi;->l(Z)V

    .line 224
    .line 225
    .line 226
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 227
    .line 228
    .line 229
    move-result p1

    .line 230
    if-eqz p1, :cond_7

    .line 231
    .line 232
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 233
    .line 234
    if-nez p1, :cond_7

    .line 235
    .line 236
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->P()V

    .line 237
    .line 238
    .line 239
    goto :goto_4

    .line 240
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 241
    .line 242
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 243
    .line 244
    .line 245
    throw p0

    .line 246
    :cond_7
    :goto_4
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 7

    .line 1
    invoke-super {p0, p1, p2}, Landroid/widget/LinearLayout;->onMeasure(II)V

    .line 2
    .line 3
    .line 4
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->aC:Z

    .line 5
    .line 6
    const/4 p2, 0x1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 10
    .line 11
    invoke-virtual {p1}, Lwfn;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p1, p0}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 16
    .line 17
    .line 18
    iput-boolean p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aC:Z

    .line 19
    .line 20
    :cond_0
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 25
    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/widget/EditText;->getGravity()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setGravity(I)V

    .line 35
    .line 36
    .line 37
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 38
    .line 39
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/widget/EditText;->getCompoundPaddingLeft()I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 46
    .line 47
    invoke-virtual {v1}, Landroid/widget/EditText;->getCompoundPaddingTop()I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 52
    .line 53
    invoke-virtual {v2}, Landroid/widget/EditText;->getCompoundPaddingRight()I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 58
    .line 59
    invoke-virtual {v3}, Landroid/widget/EditText;->getCompoundPaddingBottom()I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    invoke-virtual {p1, v0, v1, v2, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 64
    .line 65
    .line 66
    :cond_1
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 67
    .line 68
    invoke-virtual {p1}, Lwfn;->q()V

    .line 69
    .line 70
    .line 71
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->aa()Z

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    if-nez p1, :cond_6

    .line 76
    .line 77
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 78
    .line 79
    invoke-virtual {p1}, Landroid/widget/EditText;->getMeasuredWidth()I

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 84
    .line 85
    invoke-virtual {v0}, Landroid/widget/EditText;->getCompoundPaddingLeft()I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    sub-int/2addr p1, v0

    .line 90
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 91
    .line 92
    invoke-virtual {v0}, Landroid/widget/EditText;->getCompoundPaddingRight()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    sub-int/2addr p1, v0

    .line 97
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 98
    .line 99
    iget-object v2, v0, Lvzi;->m:Landroid/text/TextPaint;

    .line 100
    .line 101
    invoke-virtual {v0, v2}, Lvzi;->i(Landroid/text/TextPaint;)V

    .line 102
    .line 103
    .line 104
    iget v1, v0, Lvzi;->r:I

    .line 105
    .line 106
    iget-object v3, v0, Lvzi;->k:Ljava/lang/CharSequence;

    .line 107
    .line 108
    iget v4, v0, Lvzi;->g:F

    .line 109
    .line 110
    iget v5, v0, Lvzi;->f:F

    .line 111
    .line 112
    div-float/2addr v4, v5

    .line 113
    int-to-float v6, p1

    .line 114
    mul-float/2addr v4, v6

    .line 115
    iget-boolean v5, v0, Lvzi;->l:Z

    .line 116
    .line 117
    invoke-virtual/range {v0 .. v5}, Lvzi;->g(ILandroid/text/TextPaint;Ljava/lang/CharSequence;FZ)Landroid/text/StaticLayout;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    invoke-virtual {v1}, Landroid/text/StaticLayout;->getHeight()I

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    iput v1, v0, Lvzi;->s:I

    .line 126
    .line 127
    invoke-virtual {v0, v2}, Lvzi;->j(Landroid/text/TextPaint;)V

    .line 128
    .line 129
    .line 130
    iget v1, v0, Lvzi;->q:I

    .line 131
    .line 132
    iget-object v3, v0, Lvzi;->k:Ljava/lang/CharSequence;

    .line 133
    .line 134
    iget-boolean v5, v0, Lvzi;->l:Z

    .line 135
    .line 136
    move v4, v6

    .line 137
    invoke-virtual/range {v0 .. v5}, Lvzi;->g(ILandroid/text/TextPaint;Ljava/lang/CharSequence;FZ)Landroid/text/StaticLayout;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-virtual {v1}, Landroid/text/StaticLayout;->getHeight()I

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    iput v1, v0, Lvzi;->t:I

    .line 146
    .line 147
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->af:Landroid/graphics/Rect;

    .line 148
    .line 149
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 150
    .line 151
    invoke-static {p0, v2, v1}, Lvzj;->a(Landroid/view/ViewGroup;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 152
    .line 153
    .line 154
    invoke-direct {p0, v1}, Lcom/google/android/material/textfield/TextInputLayout;->G(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    invoke-virtual {v0, v1}, Lvzi;->n(Landroid/graphics/Rect;)V

    .line 159
    .line 160
    .line 161
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->V()V

    .line 162
    .line 163
    .line 164
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->K()V

    .line 165
    .line 166
    .line 167
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 168
    .line 169
    if-eqz v1, :cond_6

    .line 170
    .line 171
    iget v1, v0, Lvzi;->t:I

    .line 172
    .line 173
    const/4 v2, -0x1

    .line 174
    if-eq v1, v2, :cond_2

    .line 175
    .line 176
    int-to-float v1, v1

    .line 177
    goto :goto_0

    .line 178
    :cond_2
    invoke-virtual {v0}, Lvzi;->e()F

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    :goto_0
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->i:Ljava/lang/CharSequence;

    .line 183
    .line 184
    const/4 v3, 0x0

    .line 185
    if-eqz v2, :cond_5

    .line 186
    .line 187
    new-instance v2, Landroid/text/TextPaint;

    .line 188
    .line 189
    const/16 v4, 0x81

    .line 190
    .line 191
    invoke-direct {v2, v4}, Landroid/text/TextPaint;-><init>(I)V

    .line 192
    .line 193
    .line 194
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 195
    .line 196
    invoke-virtual {v4}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 197
    .line 198
    .line 199
    move-result-object v4

    .line 200
    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->set(Landroid/text/TextPaint;)V

    .line 201
    .line 202
    .line 203
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 204
    .line 205
    invoke-virtual {v4}, Landroid/widget/TextView;->getTextSize()F

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 210
    .line 211
    .line 212
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 213
    .line 214
    invoke-virtual {v4}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 215
    .line 216
    .line 217
    move-result-object v4

    .line 218
    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 219
    .line 220
    .line 221
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 222
    .line 223
    invoke-virtual {v4}, Landroid/widget/TextView;->getLetterSpacing()F

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    invoke-virtual {v2, v4}, Landroid/text/TextPaint;->setLetterSpacing(F)V

    .line 228
    .line 229
    .line 230
    :try_start_0
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->i:Ljava/lang/CharSequence;

    .line 231
    .line 232
    new-instance v5, Lvzp;

    .line 233
    .line 234
    invoke-direct {v5, v4, v2, p1}, Lvzp;-><init>(Ljava/lang/CharSequence;Landroid/text/TextPaint;I)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getLayoutDirection()I

    .line 238
    .line 239
    .line 240
    move-result p1

    .line 241
    if-ne p1, p2, :cond_3

    .line 242
    .line 243
    move p1, p2

    .line 244
    goto :goto_1

    .line 245
    :cond_3
    const/4 p1, 0x0

    .line 246
    :goto_1
    iput-boolean p1, v5, Lvzp;->e:Z

    .line 247
    .line 248
    iput-boolean p2, v5, Lvzp;->d:Z

    .line 249
    .line 250
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 251
    .line 252
    invoke-virtual {p1}, Landroid/widget/TextView;->getLineSpacingExtra()F

    .line 253
    .line 254
    .line 255
    move-result p1

    .line 256
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 257
    .line 258
    invoke-virtual {v2}, Landroid/widget/TextView;->getLineSpacingMultiplier()F

    .line 259
    .line 260
    .line 261
    move-result v2

    .line 262
    invoke-virtual {v5, p1, v2}, Lvzp;->b(FF)V

    .line 263
    .line 264
    .line 265
    new-instance p1, Lacjv;

    .line 266
    .line 267
    invoke-direct {p1, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    iput-object p1, v5, Lvzp;->g:Lacjv;

    .line 271
    .line 272
    invoke-virtual {v5}, Lvzp;->a()Landroid/text/StaticLayout;

    .line 273
    .line 274
    .line 275
    move-result-object p1

    .line 276
    iget v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 277
    .line 278
    if-ne v2, p2, :cond_4

    .line 279
    .line 280
    invoke-virtual {v0}, Lvzi;->c()F

    .line 281
    .line 282
    .line 283
    move-result p2

    .line 284
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->W:I

    .line 285
    .line 286
    int-to-float v0, v0

    .line 287
    add-float/2addr p2, v0

    .line 288
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->v:I

    .line 289
    .line 290
    int-to-float v0, v0

    .line 291
    add-float/2addr p2, v0

    .line 292
    goto :goto_2

    .line 293
    :cond_4
    move p2, v3

    .line 294
    :goto_2
    invoke-virtual {p1}, Landroid/text/StaticLayout;->getHeight()I

    .line 295
    .line 296
    .line 297
    move-result p1
    :try_end_0
    .catch Lvzo; {:try_start_0 .. :try_end_0} :catch_0

    .line 298
    int-to-float p1, p1

    .line 299
    add-float v3, p1, p2

    .line 300
    .line 301
    goto :goto_3

    .line 302
    :catch_0
    move-exception v0

    .line 303
    move-object p1, v0

    .line 304
    invoke-virtual {p1}, Lvzo;->getCause()Ljava/lang/Throwable;

    .line 305
    .line 306
    .line 307
    move-result-object p2

    .line 308
    invoke-virtual {p2}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object p2

    .line 312
    const-string v0, "TextInputLayout"

    .line 313
    .line 314
    invoke-static {v0, p2, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 315
    .line 316
    .line 317
    :cond_5
    :goto_3
    invoke-static {v1, v3}, Ljava/lang/Math;->max(FF)F

    .line 318
    .line 319
    .line 320
    move-result p1

    .line 321
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 322
    .line 323
    invoke-virtual {p2}, Landroid/widget/EditText;->getMeasuredHeight()I

    .line 324
    .line 325
    .line 326
    move-result p2

    .line 327
    int-to-float p2, p2

    .line 328
    cmpg-float p2, p2, p1

    .line 329
    .line 330
    if-gez p2, :cond_6

    .line 331
    .line 332
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 333
    .line 334
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 335
    .line 336
    .line 337
    move-result p1

    .line 338
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setMinimumHeight(I)V

    .line 339
    .line 340
    .line 341
    :cond_6
    return-void
.end method

.method protected final onRestoreInstanceState(Landroid/os/Parcelable;)V
    .locals 5

    .line 1
    instance-of v0, p1, Lwgc;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 6
    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    check-cast p1, Lwgc;

    .line 10
    .line 11
    iget-object v0, p1, Lbry;->d:Landroid/os/Parcelable;

    .line 12
    .line 13
    invoke-super {p0, v0}, Landroid/widget/LinearLayout;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p1, Lwgc;->a:Ljava/lang/CharSequence;

    .line 17
    .line 18
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 19
    .line 20
    iget-boolean v2, v1, Lwfq;->g:Z

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    if-nez v2, :cond_1

    .line 24
    .line 25
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-nez v2, :cond_4

    .line 30
    .line 31
    invoke-virtual {p0, v3}, Lcom/google/android/material/textfield/TextInputLayout;->k(Z)V

    .line 32
    .line 33
    .line 34
    :cond_1
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-nez v2, :cond_3

    .line 39
    .line 40
    invoke-virtual {v1}, Lwfq;->c()V

    .line 41
    .line 42
    .line 43
    iput-object v0, v1, Lwfq;->f:Ljava/lang/CharSequence;

    .line 44
    .line 45
    iget-object v2, v1, Lwfq;->h:Landroid/widget/TextView;

    .line 46
    .line 47
    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 48
    .line 49
    .line 50
    iget v2, v1, Lwfq;->d:I

    .line 51
    .line 52
    if-eq v2, v3, :cond_2

    .line 53
    .line 54
    iput v3, v1, Lwfq;->e:I

    .line 55
    .line 56
    :cond_2
    iget v3, v1, Lwfq;->e:I

    .line 57
    .line 58
    iget-object v4, v1, Lwfq;->h:Landroid/widget/TextView;

    .line 59
    .line 60
    invoke-virtual {v1, v4, v0}, Lwfq;->m(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    invoke-virtual {v1, v2, v3, v0}, Lwfq;->l(IIZ)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_3
    invoke-virtual {v1}, Lwfq;->d()V

    .line 69
    .line 70
    .line 71
    :cond_4
    :goto_0
    iget-boolean p1, p1, Lwgc;->b:Z

    .line 72
    .line 73
    if-eqz p1, :cond_5

    .line 74
    .line 75
    new-instance p1, Lweo;

    .line 76
    .line 77
    const/4 v0, 0x6

    .line 78
    const/4 v1, 0x0

    .line 79
    invoke-direct {p1, p0, v0, v1}, Lweo;-><init>(Lcom/google/android/material/textfield/TextInputLayout;I[B)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p0, p1}, Lcom/google/android/material/textfield/TextInputLayout;->post(Ljava/lang/Runnable;)Z

    .line 83
    .line 84
    .line 85
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->requestLayout()V

    .line 86
    .line 87
    .line 88
    :goto_1
    return-void
.end method

.method public final onRtlPropertiesChanged(I)V
    .locals 9

    .line 1
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->onRtlPropertiesChanged(I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :cond_0
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->U:Z

    .line 9
    .line 10
    if-eq v0, p1, :cond_1

    .line 11
    .line 12
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 13
    .line 14
    iget-object p1, p1, Lwdf;->b:Lwcq;

    .line 15
    .line 16
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->ah:Landroid/graphics/RectF;

    .line 17
    .line 18
    invoke-interface {p1, v1}, Lwcq;->a(Landroid/graphics/RectF;)F

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    iget-object v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 23
    .line 24
    iget-object v2, v2, Lwdf;->c:Lwcq;

    .line 25
    .line 26
    invoke-interface {v2, v1}, Lwcq;->a(Landroid/graphics/RectF;)F

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 31
    .line 32
    iget-object v3, v3, Lwdf;->e:Lwcq;

    .line 33
    .line 34
    invoke-interface {v3, v1}, Lwcq;->a(Landroid/graphics/RectF;)F

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 39
    .line 40
    iget-object v4, v4, Lwdf;->d:Lwcq;

    .line 41
    .line 42
    invoke-interface {v4, v1}, Lwcq;->a(Landroid/graphics/RectF;)F

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 47
    .line 48
    iget-object v5, v4, Lwdf;->j:Lwcs;

    .line 49
    .line 50
    iget-object v6, v4, Lwdf;->k:Lwcs;

    .line 51
    .line 52
    iget-object v7, v4, Lwdf;->m:Lwcs;

    .line 53
    .line 54
    iget-object v4, v4, Lwdf;->l:Lwcs;

    .line 55
    .line 56
    new-instance v8, Lwde;

    .line 57
    .line 58
    invoke-direct {v8}, Lwde;-><init>()V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v8, v6}, Lwde;->i(Lwcs;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v8, v5}, Lwde;->j(Lwcs;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v8, v4}, Lwde;->g(Lwcs;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v8, v7}, Lwde;->h(Lwcs;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v8, v2}, Lwde;->c(F)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v8, p1}, Lwde;->d(F)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v8, v1}, Lwde;->a(F)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v8, v3}, Lwde;->b(F)V

    .line 83
    .line 84
    .line 85
    new-instance p1, Lwdf;

    .line 86
    .line 87
    invoke-direct {p1, v8}, Lwdf;-><init>(Lwde;)V

    .line 88
    .line 89
    .line 90
    iput-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->U:Z

    .line 91
    .line 92
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 93
    .line 94
    if-eqz v0, :cond_1

    .line 95
    .line 96
    invoke-virtual {v0}, Lwcw;->D()Lwdf;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    if-eq v0, p1, :cond_1

    .line 101
    .line 102
    iput-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->T:Lwdf;

    .line 103
    .line 104
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->L()V

    .line 105
    .line 106
    .line 107
    :cond_1
    return-void
.end method

.method public final onSaveInstanceState()Landroid/os/Parcelable;
    .locals 3

    .line 1
    invoke-super {p0}, Landroid/widget/LinearLayout;->onSaveInstanceState()Landroid/os/Parcelable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwgc;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Lwgc;-><init>(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->e()Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, v1, Lwgc;->a:Ljava/lang/CharSequence;

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 23
    .line 24
    invoke-virtual {p0}, Lwfn;->r()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    const/4 v2, 0x0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 32
    .line 33
    iget-boolean p0, p0, Lcom/google/android/material/internal/CheckableImageButton;->a:Z

    .line 34
    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    :cond_1
    iput-boolean v2, v1, Lwgc;->b:Z

    .line 39
    .line 40
    return-object v1
.end method

.method public final p(I)V
    .locals 1

    .line 1
    iput p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->x:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setMinEms(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final q(I)V
    .locals 1

    .line 1
    iput p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->z:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setMinWidth(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final r(I)V
    .locals 0

    .line 1
    iput p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->E:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextAppearance(I)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final s(Landroid/content/res/ColorStateList;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->D:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->D:Landroid/content/res/ColorStateList;

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final setEnabled(Z)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lcom/google/android/material/textfield/TextInputLayout;->Q(Landroid/view/ViewGroup;Z)V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->setEnabled(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final t(Landroid/widget/TextView;I)V
    .locals 1

    .line 1
    :try_start_0
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setTextAppearance(I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    invoke-virtual {p2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 9
    .line 10
    .line 11
    move-result p2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    const v0, -0xff01

    .line 13
    .line 14
    .line 15
    if-ne p2, v0, :cond_0

    .line 16
    .line 17
    :catch_0
    const p2, 0x7f1507e5

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setTextAppearance(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const p2, 0x7f0600dd

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p2}, Landroid/content/Context;->getColor(I)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setTextColor(I)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method public final u(Landroid/text/Editable;)V
    .locals 11

    .line 1
    invoke-static {p1}, Lcom/google/android/material/textfield/TextInputLayout;->c(Landroid/text/Editable;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 6
    .line 7
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x0

    .line 11
    const/4 v4, -0x1

    .line 12
    if-ne v1, v4, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 15
    .line 16
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {v1, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 24
    .line 25
    invoke-virtual {p1, v2}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 26
    .line 27
    .line 28
    iput-boolean v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 29
    .line 30
    goto/16 :goto_a

    .line 31
    .line 32
    :cond_0
    const/4 v5, 0x1

    .line 33
    if-le p1, v1, :cond_1

    .line 34
    .line 35
    move v1, v5

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    move v1, v3

    .line 38
    :goto_0
    iput-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 39
    .line 40
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    iget-object v6, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 45
    .line 46
    iget v7, p0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 47
    .line 48
    iget-boolean v8, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 49
    .line 50
    if-eq v5, v8, :cond_2

    .line 51
    .line 52
    const v8, 0x7f14016d

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    const v8, 0x7f14016e

    .line 57
    .line 58
    .line 59
    :goto_1
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 64
    .line 65
    .line 66
    move-result-object v7

    .line 67
    const/4 v9, 0x2

    .line 68
    new-array v10, v9, [Ljava/lang/Object;

    .line 69
    .line 70
    aput-object p1, v10, v3

    .line 71
    .line 72
    aput-object v7, v10, v5

    .line 73
    .line 74
    invoke-virtual {v1, v8, v10}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    invoke-virtual {v6, v1}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 79
    .line 80
    .line 81
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 82
    .line 83
    if-eq v0, v1, :cond_3

    .line 84
    .line 85
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->T()V

    .line 86
    .line 87
    .line 88
    :cond_3
    invoke-static {}, Lbml;->c()Lbml;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    iget-object v6, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 93
    .line 94
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 95
    .line 96
    .line 97
    move-result-object v7

    .line 98
    iget v8, p0, Lcom/google/android/material/textfield/TextInputLayout;->f:I

    .line 99
    .line 100
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 101
    .line 102
    .line 103
    move-result-object v8

    .line 104
    new-array v9, v9, [Ljava/lang/Object;

    .line 105
    .line 106
    aput-object p1, v9, v3

    .line 107
    .line 108
    aput-object v8, v9, v5

    .line 109
    .line 110
    const p1, 0x7f14016f

    .line 111
    .line 112
    .line 113
    invoke-virtual {v7, p1, v9}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    iget-object v7, v1, Lbml;->h:Lmoc;

    .line 118
    .line 119
    if-eqz p1, :cond_10

    .line 120
    .line 121
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    invoke-virtual {v7, p1, v2}, Lmoc;->a(Ljava/lang/CharSequence;I)Z

    .line 126
    .line 127
    .line 128
    move-result v2

    .line 129
    new-instance v7, Landroid/text/SpannableStringBuilder;

    .line 130
    .line 131
    invoke-direct {v7}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 132
    .line 133
    .line 134
    iget v8, v1, Lbml;->f:I

    .line 135
    .line 136
    if-eqz v2, :cond_4

    .line 137
    .line 138
    sget-object v8, Lbmo;->b:Lmoc;

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_4
    sget-object v8, Lbmo;->a:Lmoc;

    .line 142
    .line 143
    :goto_2
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 144
    .line 145
    .line 146
    move-result v9

    .line 147
    invoke-virtual {v8, p1, v9}, Lmoc;->a(Ljava/lang/CharSequence;I)Z

    .line 148
    .line 149
    .line 150
    move-result v8

    .line 151
    iget-boolean v1, v1, Lbml;->e:Z

    .line 152
    .line 153
    const-string v9, ""

    .line 154
    .line 155
    if-nez v1, :cond_6

    .line 156
    .line 157
    if-nez v8, :cond_5

    .line 158
    .line 159
    invoke-static {p1}, Lbml;->a(Ljava/lang/CharSequence;)I

    .line 160
    .line 161
    .line 162
    move-result v8

    .line 163
    if-eq v8, v5, :cond_5

    .line 164
    .line 165
    move v8, v3

    .line 166
    goto :goto_3

    .line 167
    :cond_5
    sget-object v8, Lbml;->a:Ljava/lang/String;

    .line 168
    .line 169
    goto :goto_4

    .line 170
    :cond_6
    :goto_3
    if-eqz v1, :cond_8

    .line 171
    .line 172
    if-eqz v8, :cond_7

    .line 173
    .line 174
    invoke-static {p1}, Lbml;->a(Ljava/lang/CharSequence;)I

    .line 175
    .line 176
    .line 177
    move-result v8

    .line 178
    if-ne v8, v4, :cond_8

    .line 179
    .line 180
    :cond_7
    sget-object v8, Lbml;->b:Ljava/lang/String;

    .line 181
    .line 182
    goto :goto_4

    .line 183
    :cond_8
    move-object v8, v9

    .line 184
    :goto_4
    invoke-virtual {v7, v8}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 185
    .line 186
    .line 187
    if-eq v2, v1, :cond_a

    .line 188
    .line 189
    if-eq v5, v2, :cond_9

    .line 190
    .line 191
    const/16 v8, 0x202a

    .line 192
    .line 193
    goto :goto_5

    .line 194
    :cond_9
    const/16 v8, 0x202b

    .line 195
    .line 196
    :goto_5
    invoke-virtual {v7, v8}, Landroid/text/SpannableStringBuilder;->append(C)Landroid/text/SpannableStringBuilder;

    .line 197
    .line 198
    .line 199
    invoke-virtual {v7, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 200
    .line 201
    .line 202
    const/16 v8, 0x202c

    .line 203
    .line 204
    invoke-virtual {v7, v8}, Landroid/text/SpannableStringBuilder;->append(C)Landroid/text/SpannableStringBuilder;

    .line 205
    .line 206
    .line 207
    goto :goto_6

    .line 208
    :cond_a
    invoke-virtual {v7, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 209
    .line 210
    .line 211
    :goto_6
    if-eqz v2, :cond_b

    .line 212
    .line 213
    sget-object v2, Lbmo;->b:Lmoc;

    .line 214
    .line 215
    goto :goto_7

    .line 216
    :cond_b
    sget-object v2, Lbmo;->a:Lmoc;

    .line 217
    .line 218
    :goto_7
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 219
    .line 220
    .line 221
    move-result v8

    .line 222
    invoke-virtual {v2, p1, v8}, Lmoc;->a(Ljava/lang/CharSequence;I)Z

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    if-nez v1, :cond_d

    .line 227
    .line 228
    if-nez v2, :cond_c

    .line 229
    .line 230
    invoke-static {p1}, Lbml;->b(Ljava/lang/CharSequence;)I

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-eq v2, v5, :cond_c

    .line 235
    .line 236
    move v2, v3

    .line 237
    goto :goto_8

    .line 238
    :cond_c
    sget-object v9, Lbml;->a:Ljava/lang/String;

    .line 239
    .line 240
    goto :goto_9

    .line 241
    :cond_d
    :goto_8
    if-eqz v1, :cond_f

    .line 242
    .line 243
    if-eqz v2, :cond_e

    .line 244
    .line 245
    invoke-static {p1}, Lbml;->b(Ljava/lang/CharSequence;)I

    .line 246
    .line 247
    .line 248
    move-result p1

    .line 249
    if-ne p1, v4, :cond_f

    .line 250
    .line 251
    :cond_e
    sget-object v9, Lbml;->b:Ljava/lang/String;

    .line 252
    .line 253
    :cond_f
    :goto_9
    invoke-virtual {v7, v9}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 254
    .line 255
    .line 256
    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    :cond_10
    invoke-virtual {v6, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 261
    .line 262
    .line 263
    :goto_a
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 264
    .line 265
    if-eqz p1, :cond_11

    .line 266
    .line 267
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 268
    .line 269
    if-eq v0, p1, :cond_11

    .line 270
    .line 271
    invoke-virtual {p0, v3, v3}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 275
    .line 276
    .line 277
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 278
    .line 279
    .line 280
    :cond_11
    return-void
.end method

.method public final v()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 6
    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/widget/EditText;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    sget-object v1, Lio;->a:Landroid/graphics/Rect;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->b()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    sget-object v1, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 32
    .line 33
    invoke-static {p0, v1}, Lgv;->b(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 42
    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 46
    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    invoke-virtual {v1}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    sget-object v1, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 54
    .line 55
    invoke-static {p0, v1}, Lgv;->b(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuffColorFilter;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->clearColorFilter()V

    .line 64
    .line 65
    .line 66
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 67
    .line 68
    invoke-virtual {p0}, Landroid/widget/EditText;->refreshDrawableState()V

    .line 69
    .line 70
    .line 71
    :cond_2
    :goto_0
    return-void
.end method

.method public final w()V
    .locals 10

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 6
    .line 7
    if-eqz v1, :cond_4

    .line 8
    .line 9
    iget-boolean v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->Q:Z

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/widget/EditText;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-nez v0, :cond_4

    .line 18
    .line 19
    :cond_0
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 20
    .line 21
    if-eqz v0, :cond_4

    .line 22
    .line 23
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 24
    .line 25
    instance-of v1, v0, Landroid/widget/AutoCompleteTextView;

    .line 26
    .line 27
    const/4 v2, 0x1

    .line 28
    if-eqz v1, :cond_3

    .line 29
    .line 30
    invoke-static {v0}, Lvxw;->t(Landroid/widget/EditText;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_3

    .line 35
    .line 36
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 37
    .line 38
    const v1, 0x7f040497

    .line 39
    .line 40
    .line 41
    invoke-static {v0, v1}, Lvxv;->e(Landroid/view/View;I)I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    iget v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 46
    .line 47
    const v3, 0x3dcccccd    # 0.1f

    .line 48
    .line 49
    .line 50
    const/4 v4, 0x2

    .line 51
    if-ne v1, v4, :cond_1

    .line 52
    .line 53
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 58
    .line 59
    sget-object v6, Lcom/google/android/material/textfield/TextInputLayout;->t:[[I

    .line 60
    .line 61
    const v7, 0x7f0404e4

    .line 62
    .line 63
    .line 64
    const-string v8, "TextInputLayout"

    .line 65
    .line 66
    invoke-static {v1, v7, v8}, Lvxv;->g(Landroid/content/Context;ILjava/lang/String;)I

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    new-instance v7, Lwcw;

    .line 71
    .line 72
    invoke-virtual {v5}, Lwcw;->D()Lwdf;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    invoke-direct {v7, v8}, Lwcw;-><init>(Lwdf;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v0, v1, v3}, Lvxv;->i(IIF)I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    const/4 v3, 0x0

    .line 84
    filled-new-array {v0, v3}, [I

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    new-instance v9, Landroid/content/res/ColorStateList;

    .line 89
    .line 90
    invoke-direct {v9, v6, v8}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v7, v9}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v7, v1}, Lwcw;->setTint(I)V

    .line 97
    .line 98
    .line 99
    filled-new-array {v0, v1}, [I

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    new-instance v1, Landroid/content/res/ColorStateList;

    .line 104
    .line 105
    invoke-direct {v1, v6, v0}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    .line 106
    .line 107
    .line 108
    new-instance v0, Lwcw;

    .line 109
    .line 110
    invoke-virtual {v5}, Lwcw;->D()Lwdf;

    .line 111
    .line 112
    .line 113
    move-result-object v6

    .line 114
    invoke-direct {v0, v6}, Lwcw;-><init>(Lwdf;)V

    .line 115
    .line 116
    .line 117
    const/4 v6, -0x1

    .line 118
    invoke-virtual {v0, v6}, Lwcw;->setTint(I)V

    .line 119
    .line 120
    .line 121
    new-instance v6, Landroid/graphics/drawable/RippleDrawable;

    .line 122
    .line 123
    invoke-direct {v6, v1, v7, v0}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 124
    .line 125
    .line 126
    new-array v0, v4, [Landroid/graphics/drawable/Drawable;

    .line 127
    .line 128
    aput-object v6, v0, v3

    .line 129
    .line 130
    aput-object v5, v0, v2

    .line 131
    .line 132
    new-instance v1, Landroid/graphics/drawable/LayerDrawable;

    .line 133
    .line 134
    invoke-direct {v1, v0}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_1
    if-ne v1, v2, :cond_2

    .line 139
    .line 140
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 141
    .line 142
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 143
    .line 144
    sget-object v5, Lcom/google/android/material/textfield/TextInputLayout;->t:[[I

    .line 145
    .line 146
    invoke-static {v0, v4, v3}, Lvxv;->i(IIF)I

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    filled-new-array {v0, v4}, [I

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    new-instance v3, Landroid/content/res/ColorStateList;

    .line 155
    .line 156
    invoke-direct {v3, v5, v0}, Landroid/content/res/ColorStateList;-><init>([[I[I)V

    .line 157
    .line 158
    .line 159
    new-instance v0, Landroid/graphics/drawable/RippleDrawable;

    .line 160
    .line 161
    invoke-direct {v0, v3, v1, v1}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 162
    .line 163
    .line 164
    move-object v1, v0

    .line 165
    goto :goto_0

    .line 166
    :cond_2
    const/4 v1, 0x0

    .line 167
    goto :goto_0

    .line 168
    :cond_3
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 169
    .line 170
    :goto_0
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 171
    .line 172
    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 173
    .line 174
    .line 175
    iput-boolean v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->Q:Z

    .line 176
    .line 177
    :cond_4
    return-void
.end method

.method public final x(ZZ)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    move v1, v2

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move v1, v3

    .line 24
    :goto_0
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 25
    .line 26
    if-eqz v4, :cond_1

    .line 27
    .line 28
    invoke-virtual {v4}, Landroid/widget/EditText;->hasFocus()Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-eqz v4, :cond_1

    .line 33
    .line 34
    move v4, v2

    .line 35
    goto :goto_1

    .line 36
    :cond_1
    move v4, v3

    .line 37
    :goto_1
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 38
    .line 39
    if-eqz v5, :cond_2

    .line 40
    .line 41
    iget-object v6, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 42
    .line 43
    invoke-virtual {v6, v5}, Lvzi;->m(Landroid/content/res/ColorStateList;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    if-nez v0, :cond_4

    .line 47
    .line 48
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->an:Landroid/content/res/ColorStateList;

    .line 49
    .line 50
    iget v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->ax:I

    .line 51
    .line 52
    if-eqz v0, :cond_3

    .line 53
    .line 54
    const v6, -0x101009e

    .line 55
    .line 56
    .line 57
    filled-new-array {v6}, [I

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    invoke-virtual {v0, v6, v5}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    :cond_3
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 66
    .line 67
    invoke-static {v5}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    invoke-virtual {v0, v5}, Lvzi;->m(Landroid/content/res/ColorStateList;)V

    .line 72
    .line 73
    .line 74
    goto :goto_3

    .line 75
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_6

    .line 80
    .line 81
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 82
    .line 83
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->d:Lwfq;

    .line 84
    .line 85
    iget-object v5, v5, Lwfq;->h:Landroid/widget/TextView;

    .line 86
    .line 87
    if-eqz v5, :cond_5

    .line 88
    .line 89
    invoke-virtual {v5}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    goto :goto_2

    .line 94
    :cond_5
    const/4 v5, 0x0

    .line 95
    :goto_2
    invoke-virtual {v0, v5}, Lvzi;->m(Landroid/content/res/ColorStateList;)V

    .line 96
    .line 97
    .line 98
    goto :goto_3

    .line 99
    :cond_6
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 100
    .line 101
    if-eqz v0, :cond_7

    .line 102
    .line 103
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 104
    .line 105
    if-eqz v0, :cond_7

    .line 106
    .line 107
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 108
    .line 109
    invoke-virtual {v0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-virtual {v5, v0}, Lvzi;->m(Landroid/content/res/ColorStateList;)V

    .line 114
    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_7
    if-eqz v4, :cond_8

    .line 118
    .line 119
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ao:Landroid/content/res/ColorStateList;

    .line 120
    .line 121
    if-eqz v0, :cond_8

    .line 122
    .line 123
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 124
    .line 125
    invoke-virtual {v5, v0}, Lvzi;->r(Landroid/content/res/ColorStateList;)V

    .line 126
    .line 127
    .line 128
    :cond_8
    :goto_3
    if-nez v1, :cond_e

    .line 129
    .line 130
    iget-boolean v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ay:Z

    .line 131
    .line 132
    if-eqz v0, :cond_e

    .line 133
    .line 134
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    if-eqz v0, :cond_9

    .line 139
    .line 140
    if-nez v4, :cond_e

    .line 141
    .line 142
    :cond_9
    if-nez p2, :cond_a

    .line 143
    .line 144
    iget-boolean p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 145
    .line 146
    if-nez p2, :cond_13

    .line 147
    .line 148
    :cond_a
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 149
    .line 150
    if-eqz p2, :cond_b

    .line 151
    .line 152
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->isRunning()Z

    .line 153
    .line 154
    .line 155
    move-result p2

    .line 156
    if-eqz p2, :cond_b

    .line 157
    .line 158
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 159
    .line 160
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 161
    .line 162
    .line 163
    :cond_b
    const/4 p2, 0x0

    .line 164
    if-eqz p1, :cond_c

    .line 165
    .line 166
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->az:Z

    .line 167
    .line 168
    if-eqz p1, :cond_c

    .line 169
    .line 170
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->i(F)V

    .line 171
    .line 172
    .line 173
    goto :goto_4

    .line 174
    :cond_c
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 175
    .line 176
    invoke-virtual {p1, p2}, Lvzi;->z(F)V

    .line 177
    .line 178
    .line 179
    :goto_4
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-eqz p1, :cond_d

    .line 184
    .line 185
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 186
    .line 187
    check-cast p1, Lwff;

    .line 188
    .line 189
    iget-object p1, p1, Lwff;->a:Lwfd;

    .line 190
    .line 191
    iget-object p1, p1, Lwfd;->w:Landroid/graphics/RectF;

    .line 192
    .line 193
    invoke-virtual {p1}, Landroid/graphics/RectF;->isEmpty()Z

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    if-nez p1, :cond_d

    .line 198
    .line 199
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->M()V

    .line 200
    .line 201
    .line 202
    :cond_d
    iput-boolean v2, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 203
    .line 204
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->N()V

    .line 205
    .line 206
    .line 207
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 208
    .line 209
    invoke-virtual {p1, v2}, Lwfx;->c(Z)V

    .line 210
    .line 211
    .line 212
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 213
    .line 214
    invoke-virtual {p0, v2}, Lwfn;->f(Z)V

    .line 215
    .line 216
    .line 217
    goto :goto_6

    .line 218
    :cond_e
    if-nez p2, :cond_f

    .line 219
    .line 220
    iget-boolean p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 221
    .line 222
    if-eqz p2, :cond_13

    .line 223
    .line 224
    :cond_f
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 225
    .line 226
    if-eqz p2, :cond_10

    .line 227
    .line 228
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->isRunning()Z

    .line 229
    .line 230
    .line 231
    move-result p2

    .line 232
    if-eqz p2, :cond_10

    .line 233
    .line 234
    iget-object p2, p0, Lcom/google/android/material/textfield/TextInputLayout;->aA:Landroid/animation/ValueAnimator;

    .line 235
    .line 236
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 237
    .line 238
    .line 239
    :cond_10
    const/high16 p2, 0x3f800000    # 1.0f

    .line 240
    .line 241
    if-eqz p1, :cond_11

    .line 242
    .line 243
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->az:Z

    .line 244
    .line 245
    if-eqz p1, :cond_11

    .line 246
    .line 247
    invoke-virtual {p0, p2}, Lcom/google/android/material/textfield/TextInputLayout;->i(F)V

    .line 248
    .line 249
    .line 250
    goto :goto_5

    .line 251
    :cond_11
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->q:Lvzi;

    .line 252
    .line 253
    invoke-virtual {p1, p2}, Lvzi;->z(F)V

    .line 254
    .line 255
    .line 256
    :goto_5
    iput-boolean v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 257
    .line 258
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 259
    .line 260
    .line 261
    move-result p1

    .line 262
    if-eqz p1, :cond_12

    .line 263
    .line 264
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->P()V

    .line 265
    .line 266
    .line 267
    :cond_12
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->W()V

    .line 268
    .line 269
    .line 270
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 271
    .line 272
    invoke-virtual {p1, v3}, Lwfx;->c(Z)V

    .line 273
    .line 274
    .line 275
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 276
    .line 277
    invoke-virtual {p0, v3}, Lwfn;->f(Z)V

    .line 278
    .line 279
    .line 280
    :cond_13
    :goto_6
    return-void
.end method

.method public final y(Landroid/text/Editable;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lcom/google/android/material/textfield/TextInputLayout;->c(Landroid/text/Editable;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 12
    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    iget-boolean p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->j:Z

    .line 16
    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->i:Ljava/lang/CharSequence;

    .line 20
    .line 21
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-nez p1, :cond_1

    .line 26
    .line 27
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 28
    .line 29
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->i:Ljava/lang/CharSequence;

    .line 30
    .line 31
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->u:Landroid/widget/FrameLayout;

    .line 35
    .line 36
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->F:Lcnw;

    .line 37
    .line 38
    invoke-static {p1, v0}, Lcoi;->b(Landroid/view/ViewGroup;Lcoe;)V

    .line 39
    .line 40
    .line 41
    iget-object p1, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->k:Landroid/widget/TextView;

    .line 48
    .line 49
    invoke-virtual {p0}, Landroid/widget/TextView;->bringToFront()V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->N()V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method public final z()V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->N:Lwcw;

    .line 2
    .line 3
    if-eqz v0, :cond_15

    .line 4
    .line 5
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 6
    .line 7
    if-eqz v0, :cond_15

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isFocused()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    const/4 v2, 0x1

    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/widget/EditText;->hasFocus()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    :cond_0
    move v0, v1

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    move v0, v2

    .line 30
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isHovered()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-nez v3, :cond_3

    .line 35
    .line 36
    iget-object v3, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 37
    .line 38
    if-eqz v3, :cond_2

    .line 39
    .line 40
    invoke-virtual {v3}, Landroid/widget/EditText;->isHovered()Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-nez v3, :cond_3

    .line 45
    .line 46
    :cond_2
    move v3, v1

    .line 47
    goto :goto_1

    .line 48
    :cond_3
    move v3, v2

    .line 49
    :goto_1
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-nez v4, :cond_4

    .line 54
    .line 55
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ax:I

    .line 56
    .line 57
    iput v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 58
    .line 59
    goto :goto_3

    .line 60
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    if-eqz v4, :cond_6

    .line 65
    .line 66
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 67
    .line 68
    if-eqz v4, :cond_5

    .line 69
    .line 70
    invoke-direct {p0, v0, v3}, Lcom/google/android/material/textfield/TextInputLayout;->X(ZZ)V

    .line 71
    .line 72
    .line 73
    goto :goto_3

    .line 74
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->b()I

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    iput v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 79
    .line 80
    goto :goto_3

    .line 81
    :cond_6
    iget-boolean v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->g:Z

    .line 82
    .line 83
    if-eqz v4, :cond_8

    .line 84
    .line 85
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->h:Landroid/widget/TextView;

    .line 86
    .line 87
    if-eqz v4, :cond_8

    .line 88
    .line 89
    iget-object v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->as:Landroid/content/res/ColorStateList;

    .line 90
    .line 91
    if-eqz v5, :cond_7

    .line 92
    .line 93
    invoke-direct {p0, v0, v3}, Lcom/google/android/material/textfield/TextInputLayout;->X(ZZ)V

    .line 94
    .line 95
    .line 96
    goto :goto_3

    .line 97
    :cond_7
    invoke-virtual {v4}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    goto :goto_2

    .line 102
    :cond_8
    if-eqz v0, :cond_9

    .line 103
    .line 104
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ar:I

    .line 105
    .line 106
    goto :goto_2

    .line 107
    :cond_9
    if-eqz v3, :cond_a

    .line 108
    .line 109
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->aq:I

    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_a
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ap:I

    .line 113
    .line 114
    :goto_2
    iput v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->ad:I

    .line 115
    .line 116
    :goto_3
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 117
    .line 118
    const/16 v5, 0x1d

    .line 119
    .line 120
    if-lt v4, v5, :cond_b

    .line 121
    .line 122
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->U()V

    .line 123
    .line 124
    .line 125
    :cond_b
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 126
    .line 127
    invoke-virtual {v4}, Lwfn;->p()V

    .line 128
    .line 129
    .line 130
    iget-object v5, v4, Lwfn;->a:Lcom/google/android/material/textfield/TextInputLayout;

    .line 131
    .line 132
    iget-object v6, v4, Lwfn;->b:Lcom/google/android/material/internal/CheckableImageButton;

    .line 133
    .line 134
    iget-object v7, v4, Lwfn;->c:Landroid/content/res/ColorStateList;

    .line 135
    .line 136
    invoke-static {v5, v6, v7}, Lvxw;->o(Lcom/google/android/material/textfield/TextInputLayout;Lcom/google/android/material/internal/CheckableImageButton;Landroid/content/res/ColorStateList;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v4}, Lwfn;->g()V

    .line 140
    .line 141
    .line 142
    invoke-virtual {v4}, Lwfn;->c()Lwfo;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    invoke-virtual {v6}, Lwfo;->u()Z

    .line 147
    .line 148
    .line 149
    move-result v6

    .line 150
    if-eqz v6, :cond_d

    .line 151
    .line 152
    invoke-virtual {v5}, Lcom/google/android/material/textfield/TextInputLayout;->B()Z

    .line 153
    .line 154
    .line 155
    move-result v6

    .line 156
    if-eqz v6, :cond_c

    .line 157
    .line 158
    invoke-virtual {v4}, Lwfn;->b()Landroid/graphics/drawable/Drawable;

    .line 159
    .line 160
    .line 161
    move-result-object v6

    .line 162
    if-eqz v6, :cond_c

    .line 163
    .line 164
    invoke-virtual {v4}, Lwfn;->b()Landroid/graphics/drawable/Drawable;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    invoke-virtual {v6}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    invoke-virtual {v5}, Lcom/google/android/material/textfield/TextInputLayout;->b()I

    .line 173
    .line 174
    .line 175
    move-result v5

    .line 176
    invoke-virtual {v6, v5}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    .line 177
    .line 178
    .line 179
    iget-object v4, v4, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 180
    .line 181
    invoke-virtual {v4, v6}, Lgy;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 182
    .line 183
    .line 184
    goto :goto_4

    .line 185
    :cond_c
    iget-object v6, v4, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 186
    .line 187
    iget-object v7, v4, Lwfn;->f:Landroid/content/res/ColorStateList;

    .line 188
    .line 189
    iget-object v4, v4, Lwfn;->g:Landroid/graphics/PorterDuff$Mode;

    .line 190
    .line 191
    invoke-static {v5, v6, v7, v4}, Lvxw;->n(Lcom/google/android/material/textfield/TextInputLayout;Lcom/google/android/material/internal/CheckableImageButton;Landroid/content/res/ColorStateList;Landroid/graphics/PorterDuff$Mode;)V

    .line 192
    .line 193
    .line 194
    :cond_d
    :goto_4
    iget-object v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->a:Lwfx;

    .line 195
    .line 196
    invoke-virtual {v4}, Lwfx;->d()V

    .line 197
    .line 198
    .line 199
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 200
    .line 201
    const/4 v5, 0x2

    .line 202
    if-ne v4, v5, :cond_f

    .line 203
    .line 204
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 205
    .line 206
    if-eqz v0, :cond_e

    .line 207
    .line 208
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    if-eqz v5, :cond_e

    .line 213
    .line 214
    iget v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->ac:I

    .line 215
    .line 216
    iput v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 217
    .line 218
    goto :goto_5

    .line 219
    :cond_e
    iget v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->ab:I

    .line 220
    .line 221
    iput v5, p0, Lcom/google/android/material/textfield/TextInputLayout;->aa:I

    .line 222
    .line 223
    :goto_5
    if-eq v5, v4, :cond_f

    .line 224
    .line 225
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->Z()Z

    .line 226
    .line 227
    .line 228
    move-result v4

    .line 229
    if-eqz v4, :cond_f

    .line 230
    .line 231
    iget-boolean v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->p:Z

    .line 232
    .line 233
    if-nez v4, :cond_f

    .line 234
    .line 235
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->M()V

    .line 236
    .line 237
    .line 238
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->P()V

    .line 239
    .line 240
    .line 241
    :cond_f
    iget v4, p0, Lcom/google/android/material/textfield/TextInputLayout;->m:I

    .line 242
    .line 243
    if-ne v4, v2, :cond_13

    .line 244
    .line 245
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 246
    .line 247
    .line 248
    move-result v4

    .line 249
    if-nez v4, :cond_10

    .line 250
    .line 251
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->au:I

    .line 252
    .line 253
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 254
    .line 255
    goto :goto_7

    .line 256
    :cond_10
    if-eqz v3, :cond_11

    .line 257
    .line 258
    if-nez v0, :cond_11

    .line 259
    .line 260
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->aw:I

    .line 261
    .line 262
    goto :goto_6

    .line 263
    :cond_11
    if-eqz v0, :cond_12

    .line 264
    .line 265
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->av:I

    .line 266
    .line 267
    goto :goto_6

    .line 268
    :cond_12
    iget v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->at:I

    .line 269
    .line 270
    :goto_6
    iput v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->ae:I

    .line 271
    .line 272
    :cond_13
    :goto_7
    invoke-direct {p0}, Lcom/google/android/material/textfield/TextInputLayout;->L()V

    .line 273
    .line 274
    .line 275
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->a()I

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    const/4 v3, 0x3

    .line 280
    if-ne v0, v3, :cond_15

    .line 281
    .line 282
    iget-object v0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 283
    .line 284
    instance-of v3, v0, Landroid/widget/AutoCompleteTextView;

    .line 285
    .line 286
    if-eqz v3, :cond_14

    .line 287
    .line 288
    invoke-static {v0}, Lvxw;->t(Landroid/widget/EditText;)Z

    .line 289
    .line 290
    .line 291
    move-result v0

    .line 292
    if-nez v0, :cond_14

    .line 293
    .line 294
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->d()Lcom/google/android/material/internal/CheckableImageButton;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    invoke-virtual {v0, v1}, Lcom/google/android/material/internal/CheckableImageButton;->setFocusable(Z)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->d()Lcom/google/android/material/internal/CheckableImageButton;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    invoke-virtual {p0, v1}, Lcom/google/android/material/internal/CheckableImageButton;->setClickable(Z)V

    .line 306
    .line 307
    .line 308
    goto :goto_8

    .line 309
    :cond_14
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->d()Lcom/google/android/material/internal/CheckableImageButton;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    invoke-virtual {v0, v2}, Lcom/google/android/material/internal/CheckableImageButton;->setFocusable(Z)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->d()Lcom/google/android/material/internal/CheckableImageButton;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    invoke-virtual {p0, v2}, Lcom/google/android/material/internal/CheckableImageButton;->setClickable(Z)V

    .line 321
    .line 322
    .line 323
    :cond_15
    :goto_8
    return-void
.end method
