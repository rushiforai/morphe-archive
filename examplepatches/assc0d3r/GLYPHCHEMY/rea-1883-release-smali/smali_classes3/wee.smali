.class public Lwee;
.super Landroid/view/View;
.source "PG"


# static fields
.field public static final a:Ljava/lang/String; = "wee"

.field static final b:I = 0x7f15112e

.field private static final q:I = 0x7f040836

.field private static final r:I = 0x7f040839

.field private static final s:I = 0x7f040840

.field private static final t:I = 0x7f04083e


# instance fields
.field private final A:Landroid/graphics/Paint;

.field private final B:Landroid/view/accessibility/AccessibilityManager;

.field private C:Lwea;

.field private D:I

.field private E:Z

.field private F:Landroid/animation/ValueAnimator;

.field private G:Landroid/animation/ValueAnimator;

.field private final H:I

.field private final I:I

.field private J:I

.field private K:I

.field private L:I

.field private M:I

.field private N:I

.field private O:I

.field private P:I

.field private Q:I

.field private R:I

.field private S:I

.field private T:I

.field private U:I

.field private V:I

.field private W:I

.field private aA:Landroid/view/MotionEvent;

.field private final aB:Landroid/graphics/Rect;

.field private aC:Ljava/util/List;

.field private aD:Z

.field private aE:Ljava/util/ArrayList;

.field private aF:I

.field private aG:I

.field private aH:[F

.field private aI:I

.field private aJ:I

.field private aK:I

.field private aL:I

.field private aM:Z

.field private aN:Z

.field private aO:Landroid/content/res/ColorStateList;

.field private aP:Landroid/content/res/ColorStateList;

.field private aQ:Landroid/content/res/ColorStateList;

.field private final aR:Landroid/graphics/Path;

.field private final aS:Landroid/graphics/RectF;

.field private final aT:Landroid/graphics/RectF;

.field private final aU:Landroid/graphics/RectF;

.field private final aV:Landroid/graphics/RectF;

.field private final aW:Landroid/graphics/Rect;

.field private final aX:Landroid/graphics/RectF;

.field private final aY:Landroid/graphics/Rect;

.field private final aZ:Landroid/graphics/Matrix;

.field private aa:I

.field private ab:I

.field private ac:I

.field private ad:I

.field private ae:I

.field private af:I

.field private ag:I

.field private ah:I

.field private ai:I

.field private aj:I

.field private ak:Z

.field private al:Landroid/graphics/drawable/Drawable;

.field private am:Z

.field private an:Landroid/graphics/drawable/Drawable;

.field private ao:Z

.field private ap:Landroid/content/res/ColorStateList;

.field private aq:Landroid/graphics/drawable/Drawable;

.field private ar:Z

.field private as:Landroid/graphics/drawable/Drawable;

.field private at:Z

.field private au:Landroid/content/res/ColorStateList;

.field private av:I

.field private aw:I

.field private ax:I

.field private ay:F

.field private az:F

.field private final ba:Ljava/util/List;

.field private bb:Ljava/util/List;

.field private bc:F

.field private bd:F

.field private be:Landroid/content/res/ColorStateList;

.field private bf:Landroid/content/res/ColorStateList;

.field private bg:F

.field private final bh:Landroid/view/ViewTreeObserver$OnScrollChangedListener;

.field private final bi:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

.field private bj:Z

.field public final c:Lweb;

.field public final d:Ljava/util/List;

.field public final e:Ljava/util/List;

.field public final f:Ljava/util/List;

.field g:Ljava/util/List;

.field public h:Lwef;

.field public i:F

.field public j:F

.field public k:I

.field public l:F

.field public m:Landroid/content/res/ColorStateList;

.field public n:Landroid/content/res/ColorStateList;

.field public final o:I

.field public final p:Ljava/lang/Runnable;

.field private final u:Landroid/graphics/Paint;

.field private final v:Landroid/graphics/Paint;

.field private final w:Landroid/graphics/Paint;

.field private final x:Landroid/graphics/Paint;

.field private final y:Landroid/graphics/Paint;

.field private final z:Landroid/graphics/Paint;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 1224
    invoke-direct {p0, p1, v0}, Lwee;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const v0, 0x7f040949

    .line 1223
    invoke-direct {p0, p1, p2, v0}, Lwee;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 12

    .line 1
    sget v4, Lwee;->b:I

    .line 2
    .line 3
    invoke-static {p1, p2, p3, v4}, Lwge;->a(Landroid/content/Context;Landroid/util/AttributeSet;II)Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {p0, p1, p2, p3}, Landroid/view/View;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 8
    .line 9
    .line 10
    new-instance p1, Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lwee;->d:Ljava/util/List;

    .line 16
    .line 17
    new-instance p1, Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Lwee;->e:Ljava/util/List;

    .line 23
    .line 24
    new-instance p1, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lwee;->f:Ljava/util/List;

    .line 30
    .line 31
    const/4 p1, 0x0

    .line 32
    iput-boolean p1, p0, Lwee;->E:Z

    .line 33
    .line 34
    const/4 v6, -0x1

    .line 35
    iput v6, p0, Lwee;->ae:I

    .line 36
    .line 37
    iput v6, p0, Lwee;->af:I

    .line 38
    .line 39
    iput v6, p0, Lwee;->ag:I

    .line 40
    .line 41
    iput-boolean p1, p0, Lwee;->ak:Z

    .line 42
    .line 43
    iput-boolean p1, p0, Lwee;->am:Z

    .line 44
    .line 45
    iput-boolean p1, p0, Lwee;->ao:Z

    .line 46
    .line 47
    iput-boolean p1, p0, Lwee;->ar:Z

    .line 48
    .line 49
    iput-boolean p1, p0, Lwee;->at:Z

    .line 50
    .line 51
    new-instance v0, Landroid/graphics/Rect;

    .line 52
    .line 53
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lwee;->aB:Landroid/graphics/Rect;

    .line 57
    .line 58
    new-instance v0, Ljava/util/ArrayList;

    .line 59
    .line 60
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 61
    .line 62
    .line 63
    iput-object v0, p0, Lwee;->g:Ljava/util/List;

    .line 64
    .line 65
    new-instance v0, Ljava/util/ArrayList;

    .line 66
    .line 67
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 68
    .line 69
    .line 70
    iput-object v0, p0, Lwee;->aC:Ljava/util/List;

    .line 71
    .line 72
    iput-boolean p1, p0, Lwee;->aD:Z

    .line 73
    .line 74
    new-instance v0, Ljava/util/ArrayList;

    .line 75
    .line 76
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 77
    .line 78
    .line 79
    iput-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 80
    .line 81
    iput v6, p0, Lwee;->k:I

    .line 82
    .line 83
    iput v6, p0, Lwee;->aF:I

    .line 84
    .line 85
    const/4 v7, 0x0

    .line 86
    iput v7, p0, Lwee;->l:F

    .line 87
    .line 88
    iput p1, p0, Lwee;->aG:I

    .line 89
    .line 90
    iput-boolean p1, p0, Lwee;->aM:Z

    .line 91
    .line 92
    new-instance v0, Landroid/graphics/Path;

    .line 93
    .line 94
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 95
    .line 96
    .line 97
    iput-object v0, p0, Lwee;->aR:Landroid/graphics/Path;

    .line 98
    .line 99
    new-instance v0, Landroid/graphics/RectF;

    .line 100
    .line 101
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 102
    .line 103
    .line 104
    iput-object v0, p0, Lwee;->aS:Landroid/graphics/RectF;

    .line 105
    .line 106
    new-instance v0, Landroid/graphics/RectF;

    .line 107
    .line 108
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 109
    .line 110
    .line 111
    iput-object v0, p0, Lwee;->aT:Landroid/graphics/RectF;

    .line 112
    .line 113
    new-instance v0, Landroid/graphics/RectF;

    .line 114
    .line 115
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 116
    .line 117
    .line 118
    iput-object v0, p0, Lwee;->aU:Landroid/graphics/RectF;

    .line 119
    .line 120
    new-instance v0, Landroid/graphics/RectF;

    .line 121
    .line 122
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 123
    .line 124
    .line 125
    iput-object v0, p0, Lwee;->aV:Landroid/graphics/RectF;

    .line 126
    .line 127
    new-instance v0, Landroid/graphics/Rect;

    .line 128
    .line 129
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 130
    .line 131
    .line 132
    iput-object v0, p0, Lwee;->aW:Landroid/graphics/Rect;

    .line 133
    .line 134
    new-instance v0, Landroid/graphics/RectF;

    .line 135
    .line 136
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 137
    .line 138
    .line 139
    iput-object v0, p0, Lwee;->aX:Landroid/graphics/RectF;

    .line 140
    .line 141
    new-instance v0, Landroid/graphics/Rect;

    .line 142
    .line 143
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 144
    .line 145
    .line 146
    iput-object v0, p0, Lwee;->aY:Landroid/graphics/Rect;

    .line 147
    .line 148
    new-instance v0, Landroid/graphics/Matrix;

    .line 149
    .line 150
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 151
    .line 152
    .line 153
    iput-object v0, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 154
    .line 155
    new-instance v0, Ljava/util/ArrayList;

    .line 156
    .line 157
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 158
    .line 159
    .line 160
    iput-object v0, p0, Lwee;->ba:Ljava/util/List;

    .line 161
    .line 162
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 163
    .line 164
    iput-object v0, p0, Lwee;->bb:Ljava/util/List;

    .line 165
    .line 166
    new-instance v0, Lwdy;

    .line 167
    .line 168
    invoke-direct {v0, p0, p1}, Lwdy;-><init>(Landroid/view/View;I)V

    .line 169
    .line 170
    .line 171
    iput-object v0, p0, Lwee;->bh:Landroid/view/ViewTreeObserver$OnScrollChangedListener;

    .line 172
    .line 173
    new-instance v0, Lfu;

    .line 174
    .line 175
    const/4 v1, 0x0

    .line 176
    const/4 v8, 0x7

    .line 177
    invoke-direct {v0, p0, v8, v1}, Lfu;-><init>(Ljava/lang/Object;I[B)V

    .line 178
    .line 179
    .line 180
    iput-object v0, p0, Lwee;->bi:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 181
    .line 182
    new-instance v0, Lviy;

    .line 183
    .line 184
    const/16 v9, 0x14

    .line 185
    .line 186
    invoke-direct {v0, p0, v9}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 187
    .line 188
    .line 189
    iput-object v0, p0, Lwee;->p:Ljava/lang/Runnable;

    .line 190
    .line 191
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    invoke-virtual {p0}, Lwee;->isShown()Z

    .line 196
    .line 197
    .line 198
    move-result v1

    .line 199
    iput-boolean v1, p0, Lwee;->bj:Z

    .line 200
    .line 201
    new-instance v10, Landroid/graphics/Paint;

    .line 202
    .line 203
    invoke-direct {v10}, Landroid/graphics/Paint;-><init>()V

    .line 204
    .line 205
    .line 206
    iput-object v10, p0, Lwee;->u:Landroid/graphics/Paint;

    .line 207
    .line 208
    new-instance v1, Landroid/graphics/Paint;

    .line 209
    .line 210
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 211
    .line 212
    .line 213
    iput-object v1, p0, Lwee;->v:Landroid/graphics/Paint;

    .line 214
    .line 215
    new-instance v1, Landroid/graphics/Paint;

    .line 216
    .line 217
    const/4 v11, 0x1

    .line 218
    invoke-direct {v1, v11}, Landroid/graphics/Paint;-><init>(I)V

    .line 219
    .line 220
    .line 221
    iput-object v1, p0, Lwee;->w:Landroid/graphics/Paint;

    .line 222
    .line 223
    sget-object v2, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 224
    .line 225
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 226
    .line 227
    .line 228
    new-instance v2, Landroid/graphics/PorterDuffXfermode;

    .line 229
    .line 230
    sget-object v3, Landroid/graphics/PorterDuff$Mode;->CLEAR:Landroid/graphics/PorterDuff$Mode;

    .line 231
    .line 232
    invoke-direct {v2, v3}, Landroid/graphics/PorterDuffXfermode;-><init>(Landroid/graphics/PorterDuff$Mode;)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setXfermode(Landroid/graphics/Xfermode;)Landroid/graphics/Xfermode;

    .line 236
    .line 237
    .line 238
    new-instance v1, Landroid/graphics/Paint;

    .line 239
    .line 240
    invoke-direct {v1, v11}, Landroid/graphics/Paint;-><init>(I)V

    .line 241
    .line 242
    .line 243
    iput-object v1, p0, Lwee;->x:Landroid/graphics/Paint;

    .line 244
    .line 245
    sget-object v2, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 246
    .line 247
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 248
    .line 249
    .line 250
    new-instance v1, Landroid/graphics/Paint;

    .line 251
    .line 252
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 253
    .line 254
    .line 255
    iput-object v1, p0, Lwee;->y:Landroid/graphics/Paint;

    .line 256
    .line 257
    sget-object v2, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 258
    .line 259
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 260
    .line 261
    .line 262
    sget-object v2, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 263
    .line 264
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 265
    .line 266
    .line 267
    new-instance v1, Landroid/graphics/Paint;

    .line 268
    .line 269
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 270
    .line 271
    .line 272
    iput-object v1, p0, Lwee;->z:Landroid/graphics/Paint;

    .line 273
    .line 274
    sget-object v2, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 275
    .line 276
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 277
    .line 278
    .line 279
    sget-object v2, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 280
    .line 281
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 282
    .line 283
    .line 284
    new-instance v1, Landroid/graphics/Paint;

    .line 285
    .line 286
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 287
    .line 288
    .line 289
    iput-object v1, p0, Lwee;->A:Landroid/graphics/Paint;

    .line 290
    .line 291
    sget-object v2, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 292
    .line 293
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 294
    .line 295
    .line 296
    sget-object v2, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 297
    .line 298
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 299
    .line 300
    .line 301
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 302
    .line 303
    .line 304
    move-result-object v1

    .line 305
    const v2, 0x7f07066b

    .line 306
    .line 307
    .line 308
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 309
    .line 310
    .line 311
    move-result v1

    .line 312
    iput v1, p0, Lwee;->I:I

    .line 313
    .line 314
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 315
    .line 316
    .line 317
    move-result-object v1

    .line 318
    const v2, 0x7f0707f9

    .line 319
    .line 320
    .line 321
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 322
    .line 323
    .line 324
    move-result v2

    .line 325
    iput v2, p0, Lwee;->S:I

    .line 326
    .line 327
    const v2, 0x7f0707f8

    .line 328
    .line 329
    .line 330
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 331
    .line 332
    .line 333
    move-result v2

    .line 334
    iput v2, p0, Lwee;->J:I

    .line 335
    .line 336
    iput v2, p0, Lwee;->W:I

    .line 337
    .line 338
    const v2, 0x7f0707f4

    .line 339
    .line 340
    .line 341
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 342
    .line 343
    .line 344
    move-result v2

    .line 345
    iput v2, p0, Lwee;->K:I

    .line 346
    .line 347
    const v2, 0x7f0707f7

    .line 348
    .line 349
    .line 350
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 351
    .line 352
    .line 353
    move-result v2

    .line 354
    iput v2, p0, Lwee;->L:I

    .line 355
    .line 356
    const v2, 0x7f0707f6

    .line 357
    .line 358
    .line 359
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 360
    .line 361
    .line 362
    move-result v3

    .line 363
    iput v3, p0, Lwee;->M:I

    .line 364
    .line 365
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 366
    .line 367
    .line 368
    move-result v2

    .line 369
    iput v2, p0, Lwee;->N:I

    .line 370
    .line 371
    const v2, 0x7f0707f5

    .line 372
    .line 373
    .line 374
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    iput v2, p0, Lwee;->O:I

    .line 379
    .line 380
    const v2, 0x7f0707f0

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 384
    .line 385
    .line 386
    move-result v2

    .line 387
    iput v2, p0, Lwee;->ax:I

    .line 388
    .line 389
    const v2, 0x7f07066d

    .line 390
    .line 391
    .line 392
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 393
    .line 394
    .line 395
    move-result v2

    .line 396
    iput v2, p0, Lwee;->aw:I

    .line 397
    .line 398
    const v2, 0x7f0707cb

    .line 399
    .line 400
    .line 401
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 402
    .line 403
    .line 404
    move-result v1

    .line 405
    iput v1, p0, Lwee;->Q:I

    .line 406
    .line 407
    sget-object v2, Lweg;->a:[I

    .line 408
    .line 409
    new-array v5, p1, [I

    .line 410
    .line 411
    move-object v1, p2

    .line 412
    move v3, p3

    .line 413
    invoke-static/range {v0 .. v5}, Lvzu;->a(Landroid/content/Context;Landroid/util/AttributeSet;[III[I)Landroid/content/res/TypedArray;

    .line 414
    .line 415
    .line 416
    move-result-object p2

    .line 417
    const/4 p3, 0x2

    .line 418
    invoke-virtual {p2, p3, p1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 419
    .line 420
    .line 421
    move-result v1

    .line 422
    iget v2, p0, Lwee;->R:I

    .line 423
    .line 424
    if-eq v2, v1, :cond_0

    .line 425
    .line 426
    iput v1, p0, Lwee;->R:I

    .line 427
    .line 428
    invoke-direct {p0, v11}, Lwee;->ap(Z)V

    .line 429
    .line 430
    .line 431
    :cond_0
    const/16 v1, 0xb

    .line 432
    .line 433
    const v2, 0x7f151150

    .line 434
    .line 435
    .line 436
    invoke-virtual {p2, v1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 437
    .line 438
    .line 439
    move-result v1

    .line 440
    iput v1, p0, Lwee;->D:I

    .line 441
    .line 442
    const/4 v1, 0x4

    .line 443
    invoke-virtual {p2, v1, v7}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 444
    .line 445
    .line 446
    move-result v1

    .line 447
    iput v1, p0, Lwee;->i:F

    .line 448
    .line 449
    const/4 v1, 0x5

    .line 450
    const/high16 v2, 0x3f800000    # 1.0f

    .line 451
    .line 452
    invoke-virtual {p2, v1, v2}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 453
    .line 454
    .line 455
    move-result v1

    .line 456
    iput v1, p0, Lwee;->j:F

    .line 457
    .line 458
    const/4 v1, 0x6

    .line 459
    invoke-virtual {p2, v1, p1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 460
    .line 461
    .line 462
    move-result v2

    .line 463
    iget-boolean v3, p0, Lwee;->ak:Z

    .line 464
    .line 465
    if-eq v3, v2, :cond_2

    .line 466
    .line 467
    iput-boolean v2, p0, Lwee;->ak:Z

    .line 468
    .line 469
    iget v3, p0, Lwee;->i:F

    .line 470
    .line 471
    if-eqz v2, :cond_1

    .line 472
    .line 473
    iget v2, p0, Lwee;->j:F

    .line 474
    .line 475
    add-float/2addr v3, v2

    .line 476
    const/high16 v2, 0x40000000    # 2.0f

    .line 477
    .line 478
    div-float/2addr v3, v2

    .line 479
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 480
    .line 481
    .line 482
    move-result-object v2

    .line 483
    new-array v3, v11, [Ljava/lang/Float;

    .line 484
    .line 485
    aput-object v2, v3, p1

    .line 486
    .line 487
    invoke-virtual {p0, v3}, Lwee;->x([Ljava/lang/Float;)V

    .line 488
    .line 489
    .line 490
    goto :goto_0

    .line 491
    :cond_1
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 492
    .line 493
    .line 494
    move-result-object v2

    .line 495
    new-array v3, v11, [Ljava/lang/Float;

    .line 496
    .line 497
    aput-object v2, v3, p1

    .line 498
    .line 499
    invoke-virtual {p0, v3}, Lwee;->x([Ljava/lang/Float;)V

    .line 500
    .line 501
    .line 502
    :goto_0
    invoke-direct {p0, v11}, Lwee;->ap(Z)V

    .line 503
    .line 504
    .line 505
    :cond_2
    const/4 v2, 0x3

    .line 506
    invoke-virtual {p2, v2, v7}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 507
    .line 508
    .line 509
    move-result v2

    .line 510
    iput v2, p0, Lwee;->l:F

    .line 511
    .line 512
    invoke-virtual {p2, v8, p1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 513
    .line 514
    .line 515
    move-result v2

    .line 516
    iput v2, p0, Lwee;->aG:I

    .line 517
    .line 518
    invoke-static {v0}, Lwcs;->v(Landroid/content/Context;)I

    .line 519
    .line 520
    .line 521
    move-result v2

    .line 522
    int-to-float v2, v2

    .line 523
    const/16 v3, 0xc

    .line 524
    .line 525
    invoke-virtual {p2, v3, v2}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 526
    .line 527
    .line 528
    move-result v2

    .line 529
    float-to-double v2, v2

    .line 530
    invoke-static {v2, v3}, Ljava/lang/Math;->ceil(D)D

    .line 531
    .line 532
    .line 533
    move-result-wide v2

    .line 534
    double-to-int v2, v2

    .line 535
    iput v2, p0, Lwee;->P:I

    .line 536
    .line 537
    const/16 v2, 0x1c

    .line 538
    .line 539
    invoke-virtual {p2, v2}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 540
    .line 541
    .line 542
    move-result v3

    .line 543
    if-eqz v3, :cond_3

    .line 544
    .line 545
    move v4, v2

    .line 546
    goto :goto_1

    .line 547
    :cond_3
    const/16 v4, 0x1e

    .line 548
    .line 549
    :goto_1
    const/16 v5, 0x1d

    .line 550
    .line 551
    if-eq v11, v3, :cond_4

    .line 552
    .line 553
    move v2, v5

    .line 554
    :cond_4
    invoke-static {v0, p2, v4}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 555
    .line 556
    .line 557
    move-result-object v3

    .line 558
    if-nez v3, :cond_5

    .line 559
    .line 560
    const v3, 0x7f060919

    .line 561
    .line 562
    .line 563
    invoke-static {v0, v3}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 564
    .line 565
    .line 566
    move-result-object v3

    .line 567
    :cond_5
    iget-object v4, p0, Lwee;->n:Landroid/content/res/ColorStateList;

    .line 568
    .line 569
    invoke-virtual {v3, v4}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 570
    .line 571
    .line 572
    move-result v4

    .line 573
    if-nez v4, :cond_6

    .line 574
    .line 575
    iput-object v3, p0, Lwee;->n:Landroid/content/res/ColorStateList;

    .line 576
    .line 577
    invoke-direct {p0, v3}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 578
    .line 579
    .line 580
    move-result v3

    .line 581
    invoke-virtual {v10, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 582
    .line 583
    .line 584
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 585
    .line 586
    .line 587
    :cond_6
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 588
    .line 589
    .line 590
    move-result-object v2

    .line 591
    if-nez v2, :cond_7

    .line 592
    .line 593
    const v2, 0x7f060916

    .line 594
    .line 595
    .line 596
    invoke-static {v0, v2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 597
    .line 598
    .line 599
    move-result-object v2

    .line 600
    :cond_7
    invoke-virtual {p0, v2}, Lwee;->r(Landroid/content/res/ColorStateList;)V

    .line 601
    .line 602
    .line 603
    const/16 v2, 0xd

    .line 604
    .line 605
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 606
    .line 607
    .line 608
    move-result-object v2

    .line 609
    if-nez v2, :cond_8

    .line 610
    .line 611
    const v2, 0x7f06091a

    .line 612
    .line 613
    .line 614
    invoke-static {v0, v2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 615
    .line 616
    .line 617
    move-result-object v2

    .line 618
    :cond_8
    iget-object v3, p0, Lwee;->bf:Landroid/content/res/ColorStateList;

    .line 619
    .line 620
    invoke-virtual {v2, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 621
    .line 622
    .line 623
    move-result v3

    .line 624
    if-nez v3, :cond_a

    .line 625
    .line 626
    iput-object v2, p0, Lwee;->bf:Landroid/content/res/ColorStateList;

    .line 627
    .line 628
    move v2, p1

    .line 629
    :goto_2
    iget-object v3, p0, Lwee;->ba:Ljava/util/List;

    .line 630
    .line 631
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 632
    .line 633
    .line 634
    move-result v4

    .line 635
    if-ge v2, v4, :cond_9

    .line 636
    .line 637
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 638
    .line 639
    .line 640
    move-result-object v3

    .line 641
    check-cast v3, Lwcw;

    .line 642
    .line 643
    iget-object v4, p0, Lwee;->bf:Landroid/content/res/ColorStateList;

    .line 644
    .line 645
    invoke-virtual {v3, v4}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 646
    .line 647
    .line 648
    add-int/lit8 v2, v2, 0x1

    .line 649
    .line 650
    goto :goto_2

    .line 651
    :cond_9
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 652
    .line 653
    .line 654
    :cond_a
    const/16 v2, 0x11

    .line 655
    .line 656
    invoke-virtual {p2, v2}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 657
    .line 658
    .line 659
    move-result v3

    .line 660
    if-eqz v3, :cond_c

    .line 661
    .line 662
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 663
    .line 664
    .line 665
    move-result-object v2

    .line 666
    iget-object v3, p0, Lwee;->be:Landroid/content/res/ColorStateList;

    .line 667
    .line 668
    if-eq v2, v3, :cond_c

    .line 669
    .line 670
    iput-object v2, p0, Lwee;->be:Landroid/content/res/ColorStateList;

    .line 671
    .line 672
    move v3, p1

    .line 673
    :goto_3
    iget-object v4, p0, Lwee;->ba:Ljava/util/List;

    .line 674
    .line 675
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 676
    .line 677
    .line 678
    move-result v8

    .line 679
    if-ge v3, v8, :cond_b

    .line 680
    .line 681
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 682
    .line 683
    .line 684
    move-result-object v4

    .line 685
    check-cast v4, Lwcw;

    .line 686
    .line 687
    invoke-virtual {v4, v2}, Lwcw;->P(Landroid/content/res/ColorStateList;)V

    .line 688
    .line 689
    .line 690
    add-int/lit8 v3, v3, 0x1

    .line 691
    .line 692
    goto :goto_3

    .line 693
    :cond_b
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 694
    .line 695
    .line 696
    :cond_c
    const/16 v2, 0x12

    .line 697
    .line 698
    invoke-virtual {p2, v2, v7}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 699
    .line 700
    .line 701
    move-result v2

    .line 702
    invoke-virtual {p0, v2}, Lwee;->k(F)V

    .line 703
    .line 704
    .line 705
    const/16 v2, 0x8

    .line 706
    .line 707
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 708
    .line 709
    .line 710
    move-result-object v2

    .line 711
    if-nez v2, :cond_d

    .line 712
    .line 713
    const v2, 0x7f060917

    .line 714
    .line 715
    .line 716
    invoke-static {v0, v2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 717
    .line 718
    .line 719
    move-result-object v2

    .line 720
    :cond_d
    iget-object v3, p0, Lwee;->aO:Landroid/content/res/ColorStateList;

    .line 721
    .line 722
    invoke-virtual {v2, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 723
    .line 724
    .line 725
    move-result v3

    .line 726
    if-nez v3, :cond_f

    .line 727
    .line 728
    iput-object v2, p0, Lwee;->aO:Landroid/content/res/ColorStateList;

    .line 729
    .line 730
    invoke-direct {p0}, Lwee;->P()Landroid/graphics/drawable/RippleDrawable;

    .line 731
    .line 732
    .line 733
    move-result-object v3

    .line 734
    invoke-direct {p0}, Lwee;->ax()Z

    .line 735
    .line 736
    .line 737
    move-result v4

    .line 738
    if-nez v4, :cond_e

    .line 739
    .line 740
    if-eqz v3, :cond_e

    .line 741
    .line 742
    invoke-virtual {v3, v2}, Landroid/graphics/drawable/RippleDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 743
    .line 744
    .line 745
    goto :goto_4

    .line 746
    :cond_e
    iget-object v3, p0, Lwee;->x:Landroid/graphics/Paint;

    .line 747
    .line 748
    invoke-direct {p0, v2}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 749
    .line 750
    .line 751
    move-result v2

    .line 752
    invoke-virtual {v3, v2}, Landroid/graphics/Paint;->setColor(I)V

    .line 753
    .line 754
    .line 755
    const/16 v2, 0x3f

    .line 756
    .line 757
    invoke-virtual {v3, v2}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 758
    .line 759
    .line 760
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 761
    .line 762
    .line 763
    :cond_f
    :goto_4
    const/16 v2, 0x1a

    .line 764
    .line 765
    invoke-virtual {p2, v2}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 766
    .line 767
    .line 768
    move-result v3

    .line 769
    if-eqz v3, :cond_10

    .line 770
    .line 771
    invoke-virtual {p2, v2, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 772
    .line 773
    .line 774
    move-result v2

    .line 775
    goto :goto_5

    .line 776
    :cond_10
    const/16 v2, 0x1b

    .line 777
    .line 778
    invoke-virtual {p2, v2, v11}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 779
    .line 780
    .line 781
    move-result v2

    .line 782
    invoke-static {v2}, Lwee;->aD(Z)I

    .line 783
    .line 784
    .line 785
    move-result v2

    .line 786
    :goto_5
    iput v2, p0, Lwee;->aI:I

    .line 787
    .line 788
    const/16 v2, 0x15

    .line 789
    .line 790
    invoke-virtual {p2, v2}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 791
    .line 792
    .line 793
    move-result v3

    .line 794
    if-eqz v3, :cond_11

    .line 795
    .line 796
    move v4, v2

    .line 797
    goto :goto_6

    .line 798
    :cond_11
    const/16 v4, 0x17

    .line 799
    .line 800
    :goto_6
    if-eq v11, v3, :cond_12

    .line 801
    .line 802
    const/16 v2, 0x16

    .line 803
    .line 804
    :cond_12
    invoke-static {v0, p2, v4}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 805
    .line 806
    .line 807
    move-result-object v3

    .line 808
    if-nez v3, :cond_13

    .line 809
    .line 810
    const v3, 0x7f060918

    .line 811
    .line 812
    .line 813
    invoke-static {v0, v3}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 814
    .line 815
    .line 816
    move-result-object v3

    .line 817
    :cond_13
    iget-object v4, p0, Lwee;->aQ:Landroid/content/res/ColorStateList;

    .line 818
    .line 819
    invoke-virtual {v3, v4}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 820
    .line 821
    .line 822
    move-result v4

    .line 823
    if-nez v4, :cond_14

    .line 824
    .line 825
    iput-object v3, p0, Lwee;->aQ:Landroid/content/res/ColorStateList;

    .line 826
    .line 827
    iget-object v4, p0, Lwee;->y:Landroid/graphics/Paint;

    .line 828
    .line 829
    invoke-direct {p0, v3}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 830
    .line 831
    .line 832
    move-result v3

    .line 833
    invoke-virtual {v4, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 834
    .line 835
    .line 836
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 837
    .line 838
    .line 839
    :cond_14
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 840
    .line 841
    .line 842
    move-result-object v2

    .line 843
    if-nez v2, :cond_15

    .line 844
    .line 845
    const v2, 0x7f060915

    .line 846
    .line 847
    .line 848
    invoke-static {v0, v2}, Lbkj;->d(Landroid/content/Context;I)Landroid/content/res/ColorStateList;

    .line 849
    .line 850
    .line 851
    move-result-object v2

    .line 852
    :cond_15
    invoke-virtual {p0, v2}, Lwee;->o(Landroid/content/res/ColorStateList;)V

    .line 853
    .line 854
    .line 855
    const/16 v2, 0x13

    .line 856
    .line 857
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 858
    .line 859
    .line 860
    move-result v2

    .line 861
    invoke-virtual {p0, v2}, Lwee;->l(I)V

    .line 862
    .line 863
    .line 864
    const/16 v2, 0x29

    .line 865
    .line 866
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 867
    .line 868
    .line 869
    move-result v2

    .line 870
    invoke-virtual {p0, v2}, Lwee;->u(I)V

    .line 871
    .line 872
    .line 873
    const/16 v2, 0x1f

    .line 874
    .line 875
    invoke-virtual {p2, v2, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 876
    .line 877
    .line 878
    move-result v2

    .line 879
    iget v3, p0, Lwee;->ai:I

    .line 880
    .line 881
    if-eq v3, v2, :cond_16

    .line 882
    .line 883
    iput v2, p0, Lwee;->ai:I

    .line 884
    .line 885
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 886
    .line 887
    .line 888
    :cond_16
    const/16 v2, 0x28

    .line 889
    .line 890
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 891
    .line 892
    .line 893
    move-result v2

    .line 894
    invoke-virtual {p0, v2}, Lwee;->t(I)V

    .line 895
    .line 896
    .line 897
    const/16 v2, 0x23

    .line 898
    .line 899
    invoke-static {v0, p2, v2}, Lwcs;->j(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/graphics/drawable/Drawable;

    .line 900
    .line 901
    .line 902
    move-result-object v2

    .line 903
    iget-object v3, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 904
    .line 905
    if-eq v2, v3, :cond_17

    .line 906
    .line 907
    iput-object v2, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 908
    .line 909
    iput-boolean p1, p0, Lwee;->am:Z

    .line 910
    .line 911
    invoke-direct {p0}, Lwee;->al()V

    .line 912
    .line 913
    .line 914
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 915
    .line 916
    .line 917
    :cond_17
    const/16 v2, 0x22

    .line 918
    .line 919
    invoke-static {v0, p2, v2}, Lwcs;->j(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/graphics/drawable/Drawable;

    .line 920
    .line 921
    .line 922
    move-result-object v2

    .line 923
    iget-object v3, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 924
    .line 925
    if-eq v2, v3, :cond_18

    .line 926
    .line 927
    iput-object v2, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 928
    .line 929
    iput-boolean p1, p0, Lwee;->ao:Z

    .line 930
    .line 931
    invoke-direct {p0}, Lwee;->ak()V

    .line 932
    .line 933
    .line 934
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 935
    .line 936
    .line 937
    :cond_18
    const/16 v2, 0x21

    .line 938
    .line 939
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 940
    .line 941
    .line 942
    move-result-object v2

    .line 943
    iget-object v3, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 944
    .line 945
    if-eq v2, v3, :cond_19

    .line 946
    .line 947
    iput-object v2, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 948
    .line 949
    invoke-direct {p0}, Lwee;->al()V

    .line 950
    .line 951
    .line 952
    invoke-direct {p0}, Lwee;->ak()V

    .line 953
    .line 954
    .line 955
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 956
    .line 957
    .line 958
    :cond_19
    const/16 v2, 0x26

    .line 959
    .line 960
    invoke-static {v0, p2, v2}, Lwcs;->j(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/graphics/drawable/Drawable;

    .line 961
    .line 962
    .line 963
    move-result-object v2

    .line 964
    iget-object v3, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 965
    .line 966
    if-eq v2, v3, :cond_1a

    .line 967
    .line 968
    iput-object v2, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 969
    .line 970
    iput-boolean p1, p0, Lwee;->ar:Z

    .line 971
    .line 972
    invoke-direct {p0}, Lwee;->an()V

    .line 973
    .line 974
    .line 975
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 976
    .line 977
    .line 978
    :cond_1a
    const/16 v2, 0x25

    .line 979
    .line 980
    invoke-static {v0, p2, v2}, Lwcs;->j(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/graphics/drawable/Drawable;

    .line 981
    .line 982
    .line 983
    move-result-object v2

    .line 984
    iget-object v3, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 985
    .line 986
    if-eq v2, v3, :cond_1b

    .line 987
    .line 988
    iput-object v2, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 989
    .line 990
    iput-boolean p1, p0, Lwee;->at:Z

    .line 991
    .line 992
    invoke-direct {p0}, Lwee;->am()V

    .line 993
    .line 994
    .line 995
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 996
    .line 997
    .line 998
    :cond_1b
    const/16 v2, 0x24

    .line 999
    .line 1000
    invoke-static {v0, p2, v2}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 1001
    .line 1002
    .line 1003
    move-result-object v2

    .line 1004
    iget-object v3, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 1005
    .line 1006
    if-eq v2, v3, :cond_1c

    .line 1007
    .line 1008
    iput-object v2, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 1009
    .line 1010
    invoke-direct {p0}, Lwee;->an()V

    .line 1011
    .line 1012
    .line 1013
    invoke-direct {p0}, Lwee;->am()V

    .line 1014
    .line 1015
    .line 1016
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 1017
    .line 1018
    .line 1019
    :cond_1c
    const/16 v2, 0x27

    .line 1020
    .line 1021
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1022
    .line 1023
    .line 1024
    move-result v2

    .line 1025
    iget v3, p0, Lwee;->av:I

    .line 1026
    .line 1027
    if-eq v3, v2, :cond_1d

    .line 1028
    .line 1029
    iput v2, p0, Lwee;->av:I

    .line 1030
    .line 1031
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 1032
    .line 1033
    .line 1034
    :cond_1d
    const/16 v2, 0x10

    .line 1035
    .line 1036
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1037
    .line 1038
    .line 1039
    move-result v2

    .line 1040
    shl-int/2addr v2, v11

    .line 1041
    invoke-virtual {p2, v9, v2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1042
    .line 1043
    .line 1044
    move-result v3

    .line 1045
    const/16 v4, 0xf

    .line 1046
    .line 1047
    invoke-virtual {p2, v4, v2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1048
    .line 1049
    .line 1050
    move-result v2

    .line 1051
    invoke-virtual {p0, v3}, Lwee;->m(I)V

    .line 1052
    .line 1053
    .line 1054
    invoke-virtual {p0, v2}, Lwee;->j(I)V

    .line 1055
    .line 1056
    .line 1057
    const/16 v2, 0x9

    .line 1058
    .line 1059
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1060
    .line 1061
    .line 1062
    move-result v2

    .line 1063
    iget v3, p0, Lwee;->ac:I

    .line 1064
    .line 1065
    if-eq v2, v3, :cond_1f

    .line 1066
    .line 1067
    iput v2, p0, Lwee;->ac:I

    .line 1068
    .line 1069
    invoke-direct {p0}, Lwee;->P()Landroid/graphics/drawable/RippleDrawable;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v2

    .line 1073
    invoke-direct {p0}, Lwee;->ax()Z

    .line 1074
    .line 1075
    .line 1076
    move-result v3

    .line 1077
    if-nez v3, :cond_1e

    .line 1078
    .line 1079
    if-eqz v2, :cond_1e

    .line 1080
    .line 1081
    iget v3, p0, Lwee;->ac:I

    .line 1082
    .line 1083
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/RippleDrawable;->setRadius(I)V

    .line 1084
    .line 1085
    .line 1086
    goto :goto_7

    .line 1087
    :cond_1e
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 1088
    .line 1089
    .line 1090
    :cond_1f
    :goto_7
    const/16 v2, 0xe

    .line 1091
    .line 1092
    invoke-virtual {p2, v2, v7}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 1093
    .line 1094
    .line 1095
    move-result v2

    .line 1096
    invoke-virtual {p0, v2}, Lwee;->i(F)V

    .line 1097
    .line 1098
    .line 1099
    const/16 v2, 0x20

    .line 1100
    .line 1101
    invoke-virtual {p2, v2, p1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1102
    .line 1103
    .line 1104
    move-result v2

    .line 1105
    invoke-virtual {p0, v2}, Lwee;->s(I)V

    .line 1106
    .line 1107
    .line 1108
    iget v2, p0, Lwee;->ah:I

    .line 1109
    .line 1110
    div-int/2addr v2, p3

    .line 1111
    const/16 v3, 0x18

    .line 1112
    .line 1113
    invoke-virtual {p2, v3, v2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1114
    .line 1115
    .line 1116
    move-result v2

    .line 1117
    invoke-virtual {p0, v2}, Lwee;->n(I)V

    .line 1118
    .line 1119
    .line 1120
    iget v2, p0, Lwee;->ah:I

    .line 1121
    .line 1122
    div-int/2addr v2, p3

    .line 1123
    const/16 p3, 0x19

    .line 1124
    .line 1125
    invoke-virtual {p2, p3, v2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 1126
    .line 1127
    .line 1128
    move-result p3

    .line 1129
    invoke-virtual {p0, p3}, Lwee;->p(I)V

    .line 1130
    .line 1131
    .line 1132
    const/16 p3, 0xa

    .line 1133
    .line 1134
    invoke-virtual {p2, p3, p1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 1135
    .line 1136
    .line 1137
    move-result p3

    .line 1138
    invoke-virtual {p0, p3}, Lwee;->g(I)V

    .line 1139
    .line 1140
    .line 1141
    invoke-virtual {p2, p1, v11}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 1142
    .line 1143
    .line 1144
    move-result p3

    .line 1145
    if-nez p3, :cond_20

    .line 1146
    .line 1147
    invoke-virtual {p0, p1}, Lwee;->setEnabled(Z)V

    .line 1148
    .line 1149
    .line 1150
    :cond_20
    iget p3, p0, Lwee;->i:F

    .line 1151
    .line 1152
    invoke-static {p3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1153
    .line 1154
    .line 1155
    move-result-object p3

    .line 1156
    new-array v2, v11, [Ljava/lang/Float;

    .line 1157
    .line 1158
    aput-object p3, v2, p1

    .line 1159
    .line 1160
    invoke-virtual {p0, v2}, Lwee;->x([Ljava/lang/Float;)V

    .line 1161
    .line 1162
    .line 1163
    invoke-virtual {p2}, Landroid/content/res/TypedArray;->recycle()V

    .line 1164
    .line 1165
    .line 1166
    invoke-virtual {p0, v11}, Lwee;->setFocusable(Z)V

    .line 1167
    .line 1168
    .line 1169
    invoke-virtual {p0, v11}, Lwee;->setClickable(Z)V

    .line 1170
    .line 1171
    .line 1172
    invoke-static {v0}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 1173
    .line 1174
    .line 1175
    move-result-object p1

    .line 1176
    invoke-virtual {p1}, Landroid/view/ViewConfiguration;->getScaledTouchSlop()I

    .line 1177
    .line 1178
    .line 1179
    move-result p1

    .line 1180
    iput p1, p0, Lwee;->H:I

    .line 1181
    .line 1182
    new-instance p1, Lweb;

    .line 1183
    .line 1184
    invoke-direct {p1, p0}, Lweb;-><init>(Lwee;)V

    .line 1185
    .line 1186
    .line 1187
    iput-object p1, p0, Lwee;->c:Lweb;

    .line 1188
    .line 1189
    invoke-static {p0, p1}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 1190
    .line 1191
    .line 1192
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 1193
    .line 1194
    .line 1195
    move-result-object p1

    .line 1196
    const-string p2, "accessibility"

    .line 1197
    .line 1198
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 1199
    .line 1200
    .line 1201
    move-result-object p1

    .line 1202
    check-cast p1, Landroid/view/accessibility/AccessibilityManager;

    .line 1203
    .line 1204
    iput-object p1, p0, Lwee;->B:Landroid/view/accessibility/AccessibilityManager;

    .line 1205
    .line 1206
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1207
    .line 1208
    if-lt p2, v5, :cond_21

    .line 1209
    .line 1210
    const/16 p2, 0x2710

    .line 1211
    .line 1212
    invoke-static {p1, p2, v1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/accessibility/AccessibilityManager;II)I

    .line 1213
    .line 1214
    .line 1215
    move-result p1

    .line 1216
    goto :goto_8

    .line 1217
    :cond_21
    const p1, 0x1d4c0

    .line 1218
    .line 1219
    .line 1220
    :goto_8
    iput p1, p0, Lwee;->o:I

    .line 1221
    .line 1222
    return-void
.end method

.method private final G()F
    .locals 1

    .line 1
    iget p0, p0, Lwee;->l:F

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    cmpl-float v0, p0, v0

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    const/high16 p0, 0x3f800000    # 1.0f

    .line 9
    .line 10
    :cond_0
    return p0
.end method

.method private final H(F)F
    .locals 2

    .line 1
    iget v0, p0, Lwee;->i:F

    .line 2
    .line 3
    sub-float/2addr p1, v0

    .line 4
    iget v1, p0, Lwee;->j:F

    .line 5
    .line 6
    sub-float/2addr v1, v0

    .line 7
    div-float/2addr p1, v1

    .line 8
    invoke-virtual {p0}, Lwee;->B()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lwee;->C()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 21
    .line 22
    sub-float p1, p0, p1

    .line 23
    .line 24
    :cond_1
    return p1
.end method

.method private final I(F)F
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lwee;->H(F)F

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget v0, p0, Lwee;->aL:I

    .line 6
    .line 7
    int-to-float v0, v0

    .line 8
    mul-float/2addr p1, v0

    .line 9
    iget p0, p0, Lwee;->W:I

    .line 10
    .line 11
    int-to-float p0, p0

    .line 12
    add-float/2addr p1, p0

    .line 13
    return p1
.end method

.method private final J(I)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lwee;->aD:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Lwee;->k:I

    .line 6
    .line 7
    if-ne p1, v0, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lwee;->bb:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget p1, p0, Lwee;->aa:I

    .line 18
    .line 19
    int-to-float p1, p1

    .line 20
    const/high16 v0, 0x3f000000    # 0.5f

    .line 21
    .line 22
    mul-float/2addr p1, v0

    .line 23
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    iget v0, p0, Lwee;->aa:I

    .line 28
    .line 29
    sub-int/2addr v0, p1

    .line 30
    iget p0, p0, Lwee;->ad:I

    .line 31
    .line 32
    div-int/lit8 v0, v0, 0x2

    .line 33
    .line 34
    sub-int/2addr p0, v0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget p0, p0, Lwee;->ad:I

    .line 37
    .line 38
    :goto_0
    return p0
.end method

.method private final K()I
    .locals 4

    .line 1
    iget v0, p0, Lwee;->T:I

    .line 2
    .line 3
    div-int/lit8 v0, v0, 0x2

    .line 4
    .line 5
    iget v1, p0, Lwee;->U:I

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lwee;->aw()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Lwee;->d:Ljava/util/List;

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lwgg;

    .line 30
    .line 31
    invoke-virtual {p0}, Lwgg;->getIntrinsicHeight()I

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    :cond_1
    add-int/2addr v0, v3

    .line 36
    return v0
.end method

.method private final L(Landroid/content/res/ColorStateList;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwee;->getDrawableState()[I

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-virtual {p1, p0, v0}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method private final M()I
    .locals 2

    .line 1
    iget v0, p0, Lwee;->j:F

    .line 2
    .line 3
    iget v1, p0, Lwee;->i:F

    .line 4
    .line 5
    sub-float/2addr v0, v1

    .line 6
    iget p0, p0, Lwee;->l:F

    .line 7
    .line 8
    div-float/2addr v0, p0

    .line 9
    const/high16 p0, 0x3f800000    # 1.0f

    .line 10
    .line 11
    add-float/2addr v0, p0

    .line 12
    float-to-int p0, v0

    .line 13
    return p0
.end method

.method private final N()I
    .locals 1

    .line 1
    iget v0, p0, Lwee;->aL:I

    .line 2
    .line 3
    iget p0, p0, Lwee;->O:I

    .line 4
    .line 5
    div-int/2addr v0, p0

    .line 6
    add-int/lit8 v0, v0, 0x1

    .line 7
    .line 8
    return v0
.end method

.method private final O(Z)Landroid/animation/ValueAnimator;
    .locals 6

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lwee;->G:Landroid/animation/ValueAnimator;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget-object v0, p0, Lwee;->F:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    :goto_0
    const/high16 v1, 0x3f800000    # 1.0f

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    const/4 v3, 0x1

    .line 12
    if-eq v3, p1, :cond_1

    .line 13
    .line 14
    move v4, v1

    .line 15
    goto :goto_1

    .line 16
    :cond_1
    move v4, v2

    .line 17
    :goto_1
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->isRunning()Z

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    if-eqz v5, :cond_2

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    check-cast v4, Ljava/lang/Float;

    .line 30
    .line 31
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 36
    .line 37
    .line 38
    :cond_2
    if-eq v3, p1, :cond_3

    .line 39
    .line 40
    move v1, v2

    .line 41
    :cond_3
    const/4 v0, 0x2

    .line 42
    new-array v0, v0, [F

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    aput v4, v0, v2

    .line 46
    .line 47
    aput v1, v0, v3

    .line 48
    .line 49
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    if-eqz p1, :cond_4

    .line 54
    .line 55
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    sget v1, Lwee;->q:I

    .line 60
    .line 61
    const/16 v2, 0x53

    .line 62
    .line 63
    invoke-static {p1, v1, v2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    sget v2, Lwee;->s:I

    .line 72
    .line 73
    sget-object v3, Lvtz;->e:Landroid/animation/TimeInterpolator;

    .line 74
    .line 75
    invoke-static {v1, v2, v3}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    goto :goto_2

    .line 80
    :cond_4
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    sget v1, Lwee;->r:I

    .line 85
    .line 86
    const/16 v2, 0x75

    .line 87
    .line 88
    invoke-static {p1, v1, v2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    sget v2, Lwee;->t:I

    .line 97
    .line 98
    sget-object v3, Lvtz;->c:Landroid/animation/TimeInterpolator;

    .line 99
    .line 100
    invoke-static {v1, v2, v3}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    :goto_2
    int-to-long v2, p1

    .line 105
    invoke-virtual {v0, v2, v3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 106
    .line 107
    .line 108
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 109
    .line 110
    .line 111
    new-instance p1, Lnxf;

    .line 112
    .line 113
    const/16 v1, 0x13

    .line 114
    .line 115
    invoke-direct {p1, p0, v1}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v0, p1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 119
    .line 120
    .line 121
    return-object v0
.end method

.method private final P()Landroid/graphics/drawable/RippleDrawable;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwee;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of v0, p0, Landroid/graphics/drawable/DrawableWrapper;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast p0, Landroid/graphics/drawable/DrawableWrapper;

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :cond_0
    instance-of v0, p0, Landroid/graphics/drawable/RippleDrawable;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method private final Q()Lcom/google/android/material/focus/FocusRingDrawable;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwee;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method private final R(ILandroid/graphics/drawable/Drawable;)V
    .locals 4

    .line 1
    invoke-virtual {p2}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p2}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, -0x1

    .line 11
    if-ne v0, v3, :cond_1

    .line 12
    .line 13
    if-eq v1, v3, :cond_0

    .line 14
    .line 15
    move v0, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget p0, p0, Lwee;->ab:I

    .line 18
    .line 19
    invoke-virtual {p2, v2, v2, p1, p0}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    :goto_0
    iget p0, p0, Lwee;->ab:I

    .line 24
    .line 25
    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    int-to-float p0, p0

    .line 30
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    int-to-float p1, p1

    .line 35
    int-to-float v1, v1

    .line 36
    int-to-float v0, v0

    .line 37
    div-float/2addr p0, p1

    .line 38
    mul-float/2addr v1, p0

    .line 39
    mul-float/2addr v0, p0

    .line 40
    float-to-int p0, v0

    .line 41
    float-to-int p1, v1

    .line 42
    invoke-virtual {p2, v2, v2, p0, p1}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 43
    .line 44
    .line 45
    :goto_1
    return-void
.end method

.method private final S(Lwgg;)V
    .locals 0

    .line 1
    invoke-static {p0}, Lvxw;->h(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Lwgg;->c(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object p1, p1, Lwgg;->c:Landroid/view/View$OnLayoutChangeListener;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final T(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/drawable/Drawable;Z)V
    .locals 5

    .line 1
    if-eqz p3, :cond_4

    .line 2
    .line 3
    iget-object v0, p0, Lwee;->aX:Landroid/graphics/RectF;

    .line 4
    .line 5
    iget v1, p0, Lwee;->av:I

    .line 6
    .line 7
    iget v2, p0, Lwee;->aw:I

    .line 8
    .line 9
    iget v3, p2, Landroid/graphics/RectF;->right:F

    .line 10
    .line 11
    iget v4, p2, Landroid/graphics/RectF;->left:F

    .line 12
    .line 13
    sub-float/2addr v3, v4

    .line 14
    shl-int/lit8 v4, v2, 0x1

    .line 15
    .line 16
    add-int/2addr v4, v1

    .line 17
    int-to-float v4, v4

    .line 18
    cmpl-float v3, v3, v4

    .line 19
    .line 20
    if-ltz v3, :cond_2

    .line 21
    .line 22
    int-to-float v1, v1

    .line 23
    int-to-float v2, v2

    .line 24
    invoke-virtual {p0}, Lwee;->B()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    const/4 v4, 0x1

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Lwee;->C()Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-nez v3, :cond_0

    .line 36
    .line 37
    const/4 v4, 0x0

    .line 38
    :cond_0
    xor-int/2addr p4, v4

    .line 39
    if-eqz p4, :cond_1

    .line 40
    .line 41
    iget p2, p2, Landroid/graphics/RectF;->left:F

    .line 42
    .line 43
    add-float/2addr p2, v2

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    iget p2, p2, Landroid/graphics/RectF;->right:F

    .line 46
    .line 47
    sub-float/2addr p2, v2

    .line 48
    sub-float/2addr p2, v1

    .line 49
    :goto_0
    invoke-direct {p0}, Lwee;->K()I

    .line 50
    .line 51
    .line 52
    move-result p4

    .line 53
    int-to-float p4, p4

    .line 54
    const/high16 v2, 0x40000000    # 2.0f

    .line 55
    .line 56
    div-float v2, v1, v2

    .line 57
    .line 58
    sub-float/2addr p4, v2

    .line 59
    add-float v2, p4, v1

    .line 60
    .line 61
    add-float/2addr v1, p2

    .line 62
    invoke-virtual {v0, p2, p4, v1, v2}, Landroid/graphics/RectF;->set(FFFF)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    invoke-virtual {v0}, Landroid/graphics/RectF;->setEmpty()V

    .line 67
    .line 68
    .line 69
    :goto_1
    invoke-virtual {v0}, Landroid/graphics/RectF;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result p2

    .line 73
    if-nez p2, :cond_4

    .line 74
    .line 75
    invoke-virtual {p0}, Lwee;->C()Z

    .line 76
    .line 77
    .line 78
    move-result p2

    .line 79
    if-eqz p2, :cond_3

    .line 80
    .line 81
    iget-object p2, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 82
    .line 83
    invoke-virtual {p2, v0}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 84
    .line 85
    .line 86
    :cond_3
    iget-object p0, p0, Lwee;->aY:Landroid/graphics/Rect;

    .line 87
    .line 88
    invoke-virtual {v0, p0}, Landroid/graphics/RectF;->round(Landroid/graphics/Rect;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p3, p0}, Landroid/graphics/drawable/Drawable;->setBounds(Landroid/graphics/Rect;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p3, p1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 95
    .line 96
    .line 97
    :cond_4
    return-void
.end method

.method private final U(Lwgg;)V
    .locals 1

    .line 1
    invoke-static {p0}, Lvxw;->h(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/view/View;->getOverlay()Landroid/view/ViewOverlay;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0, p1}, Landroid/view/ViewOverlay;->remove(Landroid/graphics/drawable/Drawable;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p1, Lwgg;->c:Landroid/view/View$OnLayoutChangeListener;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method private final V(Landroid/graphics/Canvas;FF)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 3
    .line 4
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-ge v0, v1, :cond_1

    .line 9
    .line 10
    iget-object v1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Ljava/lang/Float;

    .line 17
    .line 18
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    invoke-direct {p0, v1}, Lwee;->I(F)F

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-direct {p0, v0}, Lwee;->J(I)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    int-to-float v2, v2

    .line 31
    iget v3, p0, Lwee;->aa:I

    .line 32
    .line 33
    int-to-float v3, v3

    .line 34
    const/high16 v4, 0x40000000    # 2.0f

    .line 35
    .line 36
    div-float/2addr v3, v4

    .line 37
    add-float/2addr v2, v3

    .line 38
    sub-float v3, v1, v2

    .line 39
    .line 40
    cmpl-float v3, p2, v3

    .line 41
    .line 42
    if-ltz v3, :cond_0

    .line 43
    .line 44
    add-float/2addr v1, v2

    .line 45
    cmpg-float v1, p2, v1

    .line 46
    .line 47
    if-lez v1, :cond_3

    .line 48
    .line 49
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-virtual {p0}, Lwee;->C()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    iget-object p0, p0, Lwee;->A:Landroid/graphics/Paint;

    .line 57
    .line 58
    if-eqz v0, :cond_2

    .line 59
    .line 60
    invoke-virtual {p1, p3, p2, p0}, Landroid/graphics/Canvas;->drawPoint(FFLandroid/graphics/Paint;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_2
    invoke-virtual {p1, p2, p3, p0}, Landroid/graphics/Canvas;->drawPoint(FFLandroid/graphics/Paint;)V

    .line 65
    .line 66
    .line 67
    :cond_3
    :goto_1
    return-void
.end method

.method private final W(Landroid/graphics/Canvas;IIFLandroid/graphics/drawable/Drawable;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lwee;->C()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->concat(Landroid/graphics/Matrix;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget v0, p0, Lwee;->W:I

    .line 16
    .line 17
    invoke-direct {p0, p4}, Lwee;->H(F)F

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    int-to-float p2, p2

    .line 22
    mul-float/2addr p0, p2

    .line 23
    float-to-int p0, p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    invoke-virtual {p5}, Landroid/graphics/drawable/Drawable;->getBounds()Landroid/graphics/Rect;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    int-to-float p0, p0

    .line 34
    int-to-float p2, p3

    .line 35
    invoke-virtual {p5}, Landroid/graphics/drawable/Drawable;->getBounds()Landroid/graphics/Rect;

    .line 36
    .line 37
    .line 38
    move-result-object p3

    .line 39
    invoke-virtual {p3}, Landroid/graphics/Rect;->height()I

    .line 40
    .line 41
    .line 42
    move-result p3

    .line 43
    int-to-float p3, p3

    .line 44
    int-to-float p4, v0

    .line 45
    const/high16 v0, 0x40000000    # 2.0f

    .line 46
    .line 47
    div-float/2addr p0, v0

    .line 48
    sub-float/2addr p4, p0

    .line 49
    div-float/2addr p3, v0

    .line 50
    sub-float/2addr p2, p3

    .line 51
    invoke-virtual {p1, p4, p2}, Landroid/graphics/Canvas;->translate(FF)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p5, p1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    .line 58
    .line 59
    .line 60
    return-void
.end method

.method private final X(IILandroid/graphics/Canvas;Landroid/graphics/Paint;)V
    .locals 6

    .line 1
    :goto_0
    if-ge p1, p2, :cond_5

    .line 2
    .line 3
    invoke-virtual {p0}, Lwee;->C()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lwee;->aH:[F

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    add-int/lit8 v0, p1, 0x1

    .line 12
    .line 13
    aget v0, v1, v0

    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    aget v0, v1, p1

    .line 17
    .line 18
    :goto_1
    const/4 v1, 0x0

    .line 19
    :goto_2
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/high16 v3, 0x40000000    # 2.0f

    .line 26
    .line 27
    if-ge v1, v2, :cond_2

    .line 28
    .line 29
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Ljava/lang/Float;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    invoke-direct {p0, v2}, Lwee;->I(F)F

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-direct {p0, v1}, Lwee;->J(I)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    int-to-float v4, v4

    .line 50
    iget v5, p0, Lwee;->aa:I

    .line 51
    .line 52
    int-to-float v5, v5

    .line 53
    div-float/2addr v5, v3

    .line 54
    add-float/2addr v4, v5

    .line 55
    sub-float v3, v2, v4

    .line 56
    .line 57
    cmpl-float v3, v0, v3

    .line 58
    .line 59
    if-ltz v3, :cond_1

    .line 60
    .line 61
    add-float/2addr v2, v4

    .line 62
    cmpg-float v2, v0, v2

    .line 63
    .line 64
    if-lez v2, :cond_4

    .line 65
    .line 66
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 67
    .line 68
    goto :goto_2

    .line 69
    :cond_2
    iget-boolean v1, p0, Lwee;->ak:Z

    .line 70
    .line 71
    if-eqz v1, :cond_3

    .line 72
    .line 73
    iget v1, p0, Lwee;->aL:I

    .line 74
    .line 75
    iget v2, p0, Lwee;->W:I

    .line 76
    .line 77
    shl-int/lit8 v2, v2, 0x1

    .line 78
    .line 79
    add-int/2addr v1, v2

    .line 80
    iget v2, p0, Lwee;->ad:I

    .line 81
    .line 82
    int-to-float v2, v2

    .line 83
    int-to-float v1, v1

    .line 84
    div-float/2addr v1, v3

    .line 85
    sub-float v3, v1, v2

    .line 86
    .line 87
    cmpl-float v3, v0, v3

    .line 88
    .line 89
    if-ltz v3, :cond_3

    .line 90
    .line 91
    add-float/2addr v1, v2

    .line 92
    cmpg-float v0, v0, v1

    .line 93
    .line 94
    if-lez v0, :cond_4

    .line 95
    .line 96
    :cond_3
    add-int/lit8 v0, p1, 0x1

    .line 97
    .line 98
    iget-object v1, p0, Lwee;->aH:[F

    .line 99
    .line 100
    aget v2, v1, p1

    .line 101
    .line 102
    aget v0, v1, v0

    .line 103
    .line 104
    invoke-virtual {p3, v2, v0, p4}, Landroid/graphics/Canvas;->drawPoint(FFLandroid/graphics/Paint;)V

    .line 105
    .line 106
    .line 107
    :cond_4
    add-int/lit8 p1, p1, 0x2

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_5
    return-void
.end method

.method private final Y(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/RectF;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/4 v1, 0x1

    .line 24
    if-le v0, v1, :cond_1

    .line 25
    .line 26
    sget-object v0, Lwee;->a:Ljava/lang/String;

    .line 27
    .line 28
    const-string v2, "Track icons can only be used when only 1 thumb is present."

    .line 29
    .line 30
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 31
    .line 32
    .line 33
    :cond_1
    iget-object v0, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 34
    .line 35
    invoke-direct {p0, p1, p2, v0, v1}, Lwee;->T(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/drawable/Drawable;Z)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 39
    .line 40
    invoke-direct {p0, p1, p3, v0, v1}, Lwee;->T(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/drawable/Drawable;Z)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 44
    .line 45
    const/4 v1, 0x0

    .line 46
    invoke-direct {p0, p1, p2, v0, v1}, Lwee;->T(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/drawable/Drawable;Z)V

    .line 47
    .line 48
    .line 49
    iget-object p2, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 50
    .line 51
    invoke-direct {p0, p1, p3, p2, v1}, Lwee;->T(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/drawable/Drawable;Z)V

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method private final Z(Z)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lwee;->E:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iput-boolean v1, p0, Lwee;->E:Z

    .line 7
    .line 8
    invoke-direct {p0, v1}, Lwee;->O(Z)Landroid/animation/ValueAnimator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lwee;->F:Landroid/animation/ValueAnimator;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    iput-object v2, p0, Lwee;->G:Landroid/animation/ValueAnimator;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    const/4 v3, 0x0

    .line 27
    if-eqz p1, :cond_2

    .line 28
    .line 29
    move p1, v3

    .line 30
    :goto_0
    iget-object v4, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-ge p1, v4, :cond_2

    .line 37
    .line 38
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-eqz v4, :cond_2

    .line 43
    .line 44
    iget v4, p0, Lwee;->aF:I

    .line 45
    .line 46
    if-eq p1, v4, :cond_1

    .line 47
    .line 48
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    check-cast v4, Lwgg;

    .line 53
    .line 54
    iget-object v5, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-virtual {v5, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    check-cast v5, Ljava/lang/Float;

    .line 61
    .line 62
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    invoke-direct {p0, v4, v5}, Lwee;->af(Lwgg;F)V

    .line 67
    .line 68
    .line 69
    :cond_1
    add-int/lit8 p1, p1, 0x1

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-eqz p1, :cond_3

    .line 77
    .line 78
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lwgg;

    .line 83
    .line 84
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 85
    .line 86
    iget v1, p0, Lwee;->aF:I

    .line 87
    .line 88
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Ljava/lang/Float;

    .line 93
    .line 94
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    invoke-direct {p0, p1, v0}, Lwee;->af(Lwgg;F)V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :cond_3
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 103
    .line 104
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    const/4 v2, 0x2

    .line 113
    new-array v2, v2, [Ljava/lang/Object;

    .line 114
    .line 115
    aput-object v0, v2, v3

    .line 116
    .line 117
    iget-object p0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 118
    .line 119
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 120
    .line 121
    .line 122
    move-result p0

    .line 123
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    aput-object p0, v2, v1

    .line 128
    .line 129
    const-string p0, "Not enough labels(%d) to display all the values(%d)"

    .line 130
    .line 131
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    throw p1
.end method

.method private final aA()[F
    .locals 6

    .line 1
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Ljava/lang/Float;

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    add-int/lit8 v3, v3, -0x1

    .line 21
    .line 22
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Ljava/lang/Float;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    iget-object v3, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 33
    .line 34
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    const/4 v4, 0x1

    .line 39
    if-ne v3, v4, :cond_0

    .line 40
    .line 41
    iget v0, p0, Lwee;->i:F

    .line 42
    .line 43
    :cond_0
    invoke-direct {p0, v0}, Lwee;->H(F)F

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    invoke-direct {p0, v2}, Lwee;->H(F)F

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    iget-boolean v3, p0, Lwee;->ak:Z

    .line 52
    .line 53
    if-eqz v3, :cond_1

    .line 54
    .line 55
    const/high16 v0, 0x3f000000    # 0.5f

    .line 56
    .line 57
    invoke-static {v0, v2}, Ljava/lang/Math;->min(FF)F

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    invoke-static {v0, v2}, Ljava/lang/Math;->max(FF)F

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    move v0, v3

    .line 66
    :cond_1
    iget-boolean v3, p0, Lwee;->ak:Z

    .line 67
    .line 68
    const/4 v5, 0x2

    .line 69
    if-nez v3, :cond_3

    .line 70
    .line 71
    invoke-virtual {p0}, Lwee;->B()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-nez v3, :cond_2

    .line 76
    .line 77
    invoke-virtual {p0}, Lwee;->C()Z

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    if-eqz p0, :cond_3

    .line 82
    .line 83
    :cond_2
    new-array p0, v5, [F

    .line 84
    .line 85
    aput v2, p0, v1

    .line 86
    .line 87
    aput v0, p0, v4

    .line 88
    .line 89
    return-object p0

    .line 90
    :cond_3
    new-array p0, v5, [F

    .line 91
    .line 92
    aput v0, p0, v1

    .line 93
    .line 94
    aput v2, p0, v4

    .line 95
    .line 96
    return-object p0
.end method

.method private final aB(FFFFLandroid/graphics/Canvas;Landroid/graphics/RectF;II)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwee;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sub-int/2addr v0, p8

    .line 6
    sub-float p8, p2, p1

    .line 7
    .line 8
    int-to-float v0, v0

    .line 9
    cmpl-float p8, p8, v0

    .line 10
    .line 11
    if-lez p8, :cond_0

    .line 12
    .line 13
    invoke-virtual {p6, p1, p3, p2, p4}, Landroid/graphics/RectF;->set(FFFF)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p6}, Landroid/graphics/RectF;->setEmpty()V

    .line 18
    .line 19
    .line 20
    :goto_0
    iget-object p2, p0, Lwee;->u:Landroid/graphics/Paint;

    .line 21
    .line 22
    invoke-virtual {p0}, Lwee;->a()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    int-to-float p4, p1

    .line 27
    move-object p1, p5

    .line 28
    move-object p3, p6

    .line 29
    move p5, p7

    .line 30
    invoke-direct/range {p0 .. p5}, Lwee;->aC(Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/RectF;FI)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method private final aC(Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/RectF;FI)V
    .locals 10

    .line 1
    invoke-virtual {p3}, Landroid/graphics/RectF;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_d

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    invoke-direct {p0}, Lwee;->ar()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0}, Lwee;->B()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Lwee;->C()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_0

    .line 33
    .line 34
    move v0, v1

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    add-int/lit8 v0, v0, -0x1

    .line 43
    .line 44
    :goto_0
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 45
    .line 46
    invoke-virtual {v2, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Ljava/lang/Float;

    .line 51
    .line 52
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    invoke-direct {p0, v0}, Lwee;->I(F)F

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget v2, p0, Lwee;->W:I

    .line 61
    .line 62
    int-to-float v2, v2

    .line 63
    sub-float/2addr v0, v2

    .line 64
    cmpg-float v2, v0, p4

    .line 65
    .line 66
    if-gez v2, :cond_1

    .line 67
    .line 68
    iget v2, p0, Lwee;->aj:I

    .line 69
    .line 70
    int-to-float v2, v2

    .line 71
    invoke-static {v0, v2}, Ljava/lang/Math;->max(FF)F

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    goto :goto_1

    .line 76
    :cond_1
    move v0, p4

    .line 77
    :goto_1
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 78
    .line 79
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-nez v2, :cond_3

    .line 84
    .line 85
    invoke-direct {p0}, Lwee;->ar()Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-eqz v2, :cond_3

    .line 90
    .line 91
    invoke-virtual {p0}, Lwee;->B()Z

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    if-nez v2, :cond_2

    .line 96
    .line 97
    invoke-virtual {p0}, Lwee;->C()Z

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    if-nez v2, :cond_2

    .line 102
    .line 103
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 104
    .line 105
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    add-int/lit8 v2, v2, -0x1

    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_2
    move v2, v1

    .line 113
    :goto_2
    iget-object v3, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 114
    .line 115
    invoke-virtual {v3, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    check-cast v2, Ljava/lang/Float;

    .line 120
    .line 121
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    invoke-direct {p0, v2}, Lwee;->I(F)F

    .line 126
    .line 127
    .line 128
    move-result v2

    .line 129
    iget v3, p0, Lwee;->W:I

    .line 130
    .line 131
    int-to-float v3, v3

    .line 132
    sub-float/2addr v2, v3

    .line 133
    iget v3, p0, Lwee;->aL:I

    .line 134
    .line 135
    int-to-float v3, v3

    .line 136
    sub-float v4, v3, p4

    .line 137
    .line 138
    cmpl-float v4, v2, v4

    .line 139
    .line 140
    if-lez v4, :cond_3

    .line 141
    .line 142
    sub-float/2addr v3, v2

    .line 143
    iget p4, p0, Lwee;->aj:I

    .line 144
    .line 145
    int-to-float p4, p4

    .line 146
    invoke-static {v3, p4}, Ljava/lang/Math;->max(FF)F

    .line 147
    .line 148
    .line 149
    move-result p4

    .line 150
    :cond_3
    add-int/lit8 p5, p5, -0x1

    .line 151
    .line 152
    const/4 v2, 0x2

    .line 153
    const/4 v3, 0x1

    .line 154
    if-eq p5, v3, :cond_4

    .line 155
    .line 156
    iget v0, p0, Lwee;->aj:I

    .line 157
    .line 158
    int-to-float v0, v0

    .line 159
    if-eq p5, v2, :cond_5

    .line 160
    .line 161
    move p4, v0

    .line 162
    goto :goto_3

    .line 163
    :cond_4
    iget p4, p0, Lwee;->aj:I

    .line 164
    .line 165
    int-to-float p4, p4

    .line 166
    :cond_5
    :goto_3
    sget-object v4, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 167
    .line 168
    invoke-virtual {p2, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 169
    .line 170
    .line 171
    sget-object v4, Landroid/graphics/Paint$Cap;->BUTT:Landroid/graphics/Paint$Cap;

    .line 172
    .line 173
    invoke-virtual {p2, v4}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 174
    .line 175
    .line 176
    invoke-direct {p0}, Lwee;->ar()Z

    .line 177
    .line 178
    .line 179
    move-result v4

    .line 180
    if-eqz v4, :cond_6

    .line 181
    .line 182
    invoke-virtual {p2, v3}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 183
    .line 184
    .line 185
    :cond_6
    new-instance v4, Landroid/graphics/RectF;

    .line 186
    .line 187
    invoke-direct {v4, p3}, Landroid/graphics/RectF;-><init>(Landroid/graphics/RectF;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {p0}, Lwee;->C()Z

    .line 191
    .line 192
    .line 193
    move-result v5

    .line 194
    if-eqz v5, :cond_7

    .line 195
    .line 196
    iget-object v5, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 197
    .line 198
    invoke-virtual {v5, v4}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 199
    .line 200
    .line 201
    :cond_7
    iget-object v5, p0, Lwee;->aR:Landroid/graphics/Path;

    .line 202
    .line 203
    invoke-virtual {v5}, Landroid/graphics/Path;->reset()V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p3}, Landroid/graphics/RectF;->width()F

    .line 207
    .line 208
    .line 209
    move-result v6

    .line 210
    add-float v7, v0, p4

    .line 211
    .line 212
    cmpl-float v6, v6, v7

    .line 213
    .line 214
    if-ltz v6, :cond_9

    .line 215
    .line 216
    invoke-virtual {p0}, Lwee;->C()Z

    .line 217
    .line 218
    .line 219
    move-result p0

    .line 220
    const/4 p3, 0x7

    .line 221
    const/4 p5, 0x6

    .line 222
    const/4 v6, 0x5

    .line 223
    const/4 v7, 0x4

    .line 224
    const/4 v8, 0x3

    .line 225
    const/16 v9, 0x8

    .line 226
    .line 227
    if-eqz p0, :cond_8

    .line 228
    .line 229
    new-array p0, v9, [F

    .line 230
    .line 231
    aput v0, p0, v1

    .line 232
    .line 233
    aput v0, p0, v3

    .line 234
    .line 235
    aput v0, p0, v2

    .line 236
    .line 237
    aput v0, p0, v8

    .line 238
    .line 239
    aput p4, p0, v7

    .line 240
    .line 241
    aput p4, p0, v6

    .line 242
    .line 243
    aput p4, p0, p5

    .line 244
    .line 245
    aput p4, p0, p3

    .line 246
    .line 247
    goto :goto_4

    .line 248
    :cond_8
    new-array p0, v9, [F

    .line 249
    .line 250
    aput v0, p0, v1

    .line 251
    .line 252
    aput v0, p0, v3

    .line 253
    .line 254
    aput p4, p0, v2

    .line 255
    .line 256
    aput p4, p0, v8

    .line 257
    .line 258
    aput p4, p0, v7

    .line 259
    .line 260
    aput p4, p0, v6

    .line 261
    .line 262
    aput v0, p0, p5

    .line 263
    .line 264
    aput v0, p0, p3

    .line 265
    .line 266
    :goto_4
    sget-object p3, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 267
    .line 268
    invoke-virtual {v5, v4, p0, p3}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;[FLandroid/graphics/Path$Direction;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {p1, v5, p2}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 272
    .line 273
    .line 274
    goto :goto_6

    .line 275
    :cond_9
    invoke-static {v0, p4}, Ljava/lang/Math;->min(FF)F

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    invoke-static {v0, p4}, Ljava/lang/Math;->max(FF)F

    .line 280
    .line 281
    .line 282
    move-result p4

    .line 283
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 284
    .line 285
    .line 286
    sget-object v0, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 287
    .line 288
    invoke-virtual {v5, v4, v1, v1, v0}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Path$Direction;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {p1, v5}, Landroid/graphics/Canvas;->clipPath(Landroid/graphics/Path;)Z

    .line 292
    .line 293
    .line 294
    if-eq p5, v3, :cond_b

    .line 295
    .line 296
    iget-object v0, p0, Lwee;->aV:Landroid/graphics/RectF;

    .line 297
    .line 298
    if-eq p5, v2, :cond_a

    .line 299
    .line 300
    invoke-virtual {p3}, Landroid/graphics/RectF;->centerX()F

    .line 301
    .line 302
    .line 303
    move-result p5

    .line 304
    sub-float/2addr p5, p4

    .line 305
    iget v1, p3, Landroid/graphics/RectF;->top:F

    .line 306
    .line 307
    invoke-virtual {p3}, Landroid/graphics/RectF;->centerX()F

    .line 308
    .line 309
    .line 310
    move-result v2

    .line 311
    add-float/2addr v2, p4

    .line 312
    iget p3, p3, Landroid/graphics/RectF;->bottom:F

    .line 313
    .line 314
    invoke-virtual {v0, p5, v1, v2, p3}, Landroid/graphics/RectF;->set(FFFF)V

    .line 315
    .line 316
    .line 317
    goto :goto_5

    .line 318
    :cond_a
    add-float p5, p4, p4

    .line 319
    .line 320
    iget v1, p3, Landroid/graphics/RectF;->right:F

    .line 321
    .line 322
    sub-float/2addr v1, p5

    .line 323
    iget p5, p3, Landroid/graphics/RectF;->top:F

    .line 324
    .line 325
    iget v2, p3, Landroid/graphics/RectF;->right:F

    .line 326
    .line 327
    iget p3, p3, Landroid/graphics/RectF;->bottom:F

    .line 328
    .line 329
    invoke-virtual {v0, v1, p5, v2, p3}, Landroid/graphics/RectF;->set(FFFF)V

    .line 330
    .line 331
    .line 332
    goto :goto_5

    .line 333
    :cond_b
    add-float p5, p4, p4

    .line 334
    .line 335
    iget-object v0, p0, Lwee;->aV:Landroid/graphics/RectF;

    .line 336
    .line 337
    iget v1, p3, Landroid/graphics/RectF;->left:F

    .line 338
    .line 339
    iget v2, p3, Landroid/graphics/RectF;->top:F

    .line 340
    .line 341
    iget v3, p3, Landroid/graphics/RectF;->left:F

    .line 342
    .line 343
    add-float/2addr v3, p5

    .line 344
    iget p3, p3, Landroid/graphics/RectF;->bottom:F

    .line 345
    .line 346
    invoke-virtual {v0, v1, v2, v3, p3}, Landroid/graphics/RectF;->set(FFFF)V

    .line 347
    .line 348
    .line 349
    :goto_5
    invoke-virtual {p0}, Lwee;->C()Z

    .line 350
    .line 351
    .line 352
    move-result p3

    .line 353
    if-eqz p3, :cond_c

    .line 354
    .line 355
    iget-object p3, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 356
    .line 357
    iget-object p5, p0, Lwee;->aV:Landroid/graphics/RectF;

    .line 358
    .line 359
    invoke-virtual {p3, p5}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 360
    .line 361
    .line 362
    :cond_c
    iget-object p0, p0, Lwee;->aV:Landroid/graphics/RectF;

    .line 363
    .line 364
    invoke-virtual {p1, p0, p4, p4, p2}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 365
    .line 366
    .line 367
    invoke-virtual {p1}, Landroid/graphics/Canvas;->restore()V

    .line 368
    .line 369
    .line 370
    :cond_d
    :goto_6
    return-void
.end method

.method private static final aD(Z)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const/4 p0, 0x2

    .line 6
    :goto_0
    return p0
.end method

.method private final aE(I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwee;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->C()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    :cond_0
    const/high16 v0, -0x80000000

    .line 14
    .line 15
    if-ne p1, v0, :cond_1

    .line 16
    .line 17
    const p1, 0x7fffffff

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    neg-int p1, p1

    .line 22
    :cond_2
    :goto_0
    invoke-direct {p0, p1}, Lwee;->av(I)Z

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method private final aF()V
    .locals 6

    .line 1
    iget v0, p0, Lwee;->bg:F

    .line 2
    .line 3
    iget v1, p0, Lwee;->l:F

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    cmpl-float v2, v1, v2

    .line 7
    .line 8
    if-lez v2, :cond_0

    .line 9
    .line 10
    iget v2, p0, Lwee;->j:F

    .line 11
    .line 12
    iget v3, p0, Lwee;->i:F

    .line 13
    .line 14
    sub-float/2addr v2, v3

    .line 15
    div-float/2addr v2, v1

    .line 16
    float-to-int v1, v2

    .line 17
    int-to-float v2, v1

    .line 18
    mul-float/2addr v0, v2

    .line 19
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    int-to-double v2, v0

    .line 24
    int-to-double v0, v1

    .line 25
    div-double/2addr v2, v0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    float-to-double v2, v0

    .line 28
    :goto_0
    invoke-virtual {p0}, Lwee;->B()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0}, Lwee;->C()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    :cond_1
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 41
    .line 42
    sub-double v2, v0, v2

    .line 43
    .line 44
    :cond_2
    iget v0, p0, Lwee;->j:F

    .line 45
    .line 46
    iget v1, p0, Lwee;->i:F

    .line 47
    .line 48
    sub-float/2addr v0, v1

    .line 49
    float-to-double v4, v1

    .line 50
    float-to-double v0, v0

    .line 51
    mul-double/2addr v2, v0

    .line 52
    add-double/2addr v2, v4

    .line 53
    double-to-float v0, v2

    .line 54
    invoke-direct {p0, v0}, Lwee;->ay(F)Z

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method private final aa()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lwee;->E:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lwee;->E:Z

    .line 7
    .line 8
    invoke-direct {p0, v0}, Lwee;->O(Z)Landroid/animation/ValueAnimator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lwee;->G:Landroid/animation/ValueAnimator;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    iput-object v1, p0, Lwee;->F:Landroid/animation/ValueAnimator;

    .line 16
    .line 17
    new-instance v1, Lwdz;

    .line 18
    .line 19
    invoke-direct {v1, p0}, Lwdz;-><init>(Lwee;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lwee;->G:Landroid/animation/ValueAnimator;

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->start()V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method private final ab()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->f:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lwdx;

    .line 18
    .line 19
    invoke-interface {v1, p0}, Lwdx;->a(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-void
.end method

.method private final ac()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->f:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lwdx;

    .line 18
    .line 19
    invoke-interface {v1, p0}, Lwdx;->b(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-void
.end method

.method private final ad()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lwee;->ar()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lwee;->ae:I

    .line 8
    .line 9
    const/4 v1, -0x1

    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    iget v2, p0, Lwee;->af:I

    .line 13
    .line 14
    if-eq v2, v1, :cond_0

    .line 15
    .line 16
    iget v1, p0, Lwee;->ag:I

    .line 17
    .line 18
    iget v2, p0, Lwee;->k:I

    .line 19
    .line 20
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-direct {p0, v0, v1, v2}, Lwee;->ae(IILjava/lang/Integer;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method private final ae(IILjava/lang/Integer;)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lwee;->ba:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v3

    .line 9
    if-ge v1, v3, :cond_3

    .line 10
    .line 11
    if-eqz p3, :cond_0

    .line 12
    .line 13
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-ne v1, v3, :cond_2

    .line 18
    .line 19
    :cond_0
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Lwcw;

    .line 24
    .line 25
    new-instance v4, Lwde;

    .line 26
    .line 27
    invoke-direct {v4}, Lwde;-><init>()V

    .line 28
    .line 29
    .line 30
    int-to-float v5, p1

    .line 31
    const/high16 v6, 0x40000000    # 2.0f

    .line 32
    .line 33
    div-float/2addr v5, v6

    .line 34
    invoke-virtual {v4, v5}, Lwde;->f(F)V

    .line 35
    .line 36
    .line 37
    new-instance v5, Lwdf;

    .line 38
    .line 39
    invoke-direct {v5, v4}, Lwdf;-><init>(Lwde;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v3, v5}, Lwcw;->w(Lwdf;)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lwcw;

    .line 50
    .line 51
    if-ltz p2, :cond_1

    .line 52
    .line 53
    move v3, p2

    .line 54
    goto :goto_1

    .line 55
    :cond_1
    iget v3, p0, Lwee;->ab:I

    .line 56
    .line 57
    :goto_1
    invoke-virtual {v2, v0, v0, p1, v3}, Lwcw;->setBounds(IIII)V

    .line 58
    .line 59
    .line 60
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_3
    invoke-direct {p0, v0}, Lwee;->ap(Z)V

    .line 64
    .line 65
    .line 66
    return-void
.end method

.method private final af(Lwgg;F)V
    .locals 4

    .line 1
    invoke-virtual {p0, p2}, Lwee;->c(F)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p1, v0}, Lwgg;->b(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lwee;->C()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iget v1, p0, Lwee;->W:I

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-direct {p0, p2}, Lwee;->H(F)F

    .line 17
    .line 18
    .line 19
    move-result p2

    .line 20
    iget v0, p0, Lwee;->aL:I

    .line 21
    .line 22
    int-to-float v0, v0

    .line 23
    mul-float/2addr p2, v0

    .line 24
    float-to-int p2, p2

    .line 25
    add-int/2addr v1, p2

    .line 26
    invoke-virtual {p1}, Lwgg;->getIntrinsicHeight()I

    .line 27
    .line 28
    .line 29
    move-result p2

    .line 30
    div-int/lit8 p2, p2, 0x2

    .line 31
    .line 32
    invoke-virtual {p1}, Lwgg;->getIntrinsicHeight()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    sub-int/2addr v1, p2

    .line 37
    add-int/2addr v0, v1

    .line 38
    invoke-virtual {p0}, Lwee;->B()Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-eqz p2, :cond_0

    .line 43
    .line 44
    invoke-direct {p0}, Lwee;->K()I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    iget v2, p0, Lwee;->ax:I

    .line 49
    .line 50
    iget v3, p0, Lwee;->ab:I

    .line 51
    .line 52
    div-int/lit8 v3, v3, 0x2

    .line 53
    .line 54
    add-int/2addr v2, v3

    .line 55
    sub-int/2addr p2, v2

    .line 56
    invoke-virtual {p1}, Lwgg;->getIntrinsicWidth()I

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    goto :goto_0

    .line 61
    :cond_0
    invoke-direct {p0}, Lwee;->K()I

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    iget v2, p0, Lwee;->ax:I

    .line 66
    .line 67
    iget v3, p0, Lwee;->ab:I

    .line 68
    .line 69
    div-int/lit8 v3, v3, 0x2

    .line 70
    .line 71
    add-int/2addr v2, v3

    .line 72
    add-int/2addr v2, p2

    .line 73
    invoke-virtual {p1}, Lwgg;->getIntrinsicWidth()I

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    add-int/2addr p2, v2

    .line 78
    goto :goto_1

    .line 79
    :cond_1
    invoke-direct {p0, p2}, Lwee;->H(F)F

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    iget v0, p0, Lwee;->aL:I

    .line 84
    .line 85
    int-to-float v0, v0

    .line 86
    mul-float/2addr p2, v0

    .line 87
    float-to-int p2, p2

    .line 88
    add-int/2addr v1, p2

    .line 89
    invoke-virtual {p1}, Lwgg;->getIntrinsicWidth()I

    .line 90
    .line 91
    .line 92
    move-result p2

    .line 93
    div-int/lit8 p2, p2, 0x2

    .line 94
    .line 95
    invoke-virtual {p1}, Lwgg;->getIntrinsicWidth()I

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    sub-int/2addr v1, p2

    .line 100
    add-int/2addr v0, v1

    .line 101
    invoke-direct {p0}, Lwee;->K()I

    .line 102
    .line 103
    .line 104
    move-result p2

    .line 105
    iget v2, p0, Lwee;->ax:I

    .line 106
    .line 107
    iget v3, p0, Lwee;->ab:I

    .line 108
    .line 109
    div-int/lit8 v3, v3, 0x2

    .line 110
    .line 111
    add-int/2addr v2, v3

    .line 112
    sub-int/2addr p2, v2

    .line 113
    invoke-virtual {p1}, Lwgg;->getIntrinsicHeight()I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    :goto_0
    sub-int v2, p2, v2

    .line 118
    .line 119
    :goto_1
    iget-object v3, p0, Lwee;->aW:Landroid/graphics/Rect;

    .line 120
    .line 121
    invoke-virtual {v3, v1, v2, v0, p2}, Landroid/graphics/Rect;->set(IIII)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p0}, Lwee;->C()Z

    .line 125
    .line 126
    .line 127
    move-result p2

    .line 128
    if-eqz p2, :cond_2

    .line 129
    .line 130
    new-instance p2, Landroid/graphics/RectF;

    .line 131
    .line 132
    invoke-direct {p2, v3}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 133
    .line 134
    .line 135
    iget-object v0, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 136
    .line 137
    invoke-virtual {v0, p2}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 138
    .line 139
    .line 140
    invoke-virtual {p2, v3}, Landroid/graphics/RectF;->round(Landroid/graphics/Rect;)V

    .line 141
    .line 142
    .line 143
    :cond_2
    invoke-static {p0}, Lvxw;->h(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 144
    .line 145
    .line 146
    move-result-object p2

    .line 147
    invoke-static {p2, p0, v3}, Lvzj;->b(Landroid/view/ViewGroup;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p1, v3}, Lwgg;->setBounds(Landroid/graphics/Rect;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p0}, Lwee;->b()Landroid/view/ViewOverlay;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    if-eqz p0, :cond_3

    .line 158
    .line 159
    invoke-virtual {p0, p1}, Landroid/view/ViewOverlay;->add(Landroid/graphics/drawable/Drawable;)V

    .line 160
    .line 161
    .line 162
    :cond_3
    return-void
.end method

.method private final ag(Ljava/util/ArrayList;)V
    .locals 10

    .line 1
    invoke-virtual {p1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_e

    .line 6
    .line 7
    invoke-static {p1}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-ne v0, v1, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_d

    .line 29
    .line 30
    :cond_0
    iput-object p1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 31
    .line 32
    const/4 p1, 0x1

    .line 33
    iput-boolean p1, p0, Lwee;->aN:Z

    .line 34
    .line 35
    iget-object v0, p0, Lwee;->ba:Ljava/util/List;

    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    const/4 v3, 0x0

    .line 48
    if-eq v1, v2, :cond_1

    .line 49
    .line 50
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 51
    .line 52
    .line 53
    move v1, v3

    .line 54
    :goto_0
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-ge v1, v2, :cond_1

    .line 61
    .line 62
    new-instance v2, Lwcw;

    .line 63
    .line 64
    invoke-direct {v2}, Lwcw;-><init>()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Lwcw;->V()V

    .line 68
    .line 69
    .line 70
    iget-object v4, p0, Lwee;->bf:Landroid/content/res/ColorStateList;

    .line 71
    .line 72
    invoke-virtual {v2, v4}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 73
    .line 74
    .line 75
    new-instance v4, Lwde;

    .line 76
    .line 77
    invoke-direct {v4}, Lwde;-><init>()V

    .line 78
    .line 79
    .line 80
    iget v5, p0, Lwee;->aa:I

    .line 81
    .line 82
    int-to-float v5, v5

    .line 83
    const/high16 v6, 0x40000000    # 2.0f

    .line 84
    .line 85
    div-float/2addr v5, v6

    .line 86
    invoke-virtual {v4, v5}, Lwde;->f(F)V

    .line 87
    .line 88
    .line 89
    new-instance v5, Lwdf;

    .line 90
    .line 91
    invoke-direct {v5, v4}, Lwdf;-><init>(Lwde;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v2, v5}, Lwcw;->w(Lwdf;)V

    .line 95
    .line 96
    .line 97
    iget v4, p0, Lwee;->aa:I

    .line 98
    .line 99
    iget v5, p0, Lwee;->ab:I

    .line 100
    .line 101
    invoke-virtual {v2, v3, v3, v4, v5}, Lwcw;->setBounds(IIII)V

    .line 102
    .line 103
    .line 104
    iget v4, p0, Lwee;->bc:F

    .line 105
    .line 106
    invoke-virtual {v2, v4}, Lwcw;->J(F)V

    .line 107
    .line 108
    .line 109
    iget v4, p0, Lwee;->bd:F

    .line 110
    .line 111
    invoke-virtual {v2, v4}, Lwcw;->R(F)V

    .line 112
    .line 113
    .line 114
    iget-object v4, p0, Lwee;->be:Landroid/content/res/ColorStateList;

    .line 115
    .line 116
    invoke-virtual {v2, v4}, Lwcw;->Q(Landroid/content/res/ColorStateList;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p0}, Lwee;->getDrawableState()[I

    .line 120
    .line 121
    .line 122
    move-result-object v4

    .line 123
    invoke-virtual {v2, v4}, Lwcw;->setState([I)Z

    .line 124
    .line 125
    .line 126
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    add-int/lit8 v1, v1, 0x1

    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_1
    iput v3, p0, Lwee;->aF:I

    .line 133
    .line 134
    invoke-virtual {p0}, Lwee;->z()V

    .line 135
    .line 136
    .line 137
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 138
    .line 139
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 140
    .line 141
    .line 142
    move-result v1

    .line 143
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 144
    .line 145
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    if-le v1, v2, :cond_4

    .line 150
    .line 151
    iget-object v1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 152
    .line 153
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 154
    .line 155
    .line 156
    move-result v1

    .line 157
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    invoke-interface {v0, v1, v2}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v4

    .line 173
    if-eqz v4, :cond_3

    .line 174
    .line 175
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v4

    .line 179
    check-cast v4, Lwgg;

    .line 180
    .line 181
    invoke-virtual {p0}, Lwee;->isAttachedToWindow()Z

    .line 182
    .line 183
    .line 184
    move-result v5

    .line 185
    if-eqz v5, :cond_2

    .line 186
    .line 187
    invoke-direct {p0, v4}, Lwee;->U(Lwgg;)V

    .line 188
    .line 189
    .line 190
    :cond_2
    goto :goto_1

    .line 191
    :cond_3
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 192
    .line 193
    .line 194
    :cond_4
    :goto_2
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 195
    .line 196
    .line 197
    move-result v1

    .line 198
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 199
    .line 200
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-ge v1, v2, :cond_8

    .line 205
    .line 206
    invoke-virtual {p0}, Lwee;->getContext()Landroid/content/Context;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    iget v8, p0, Lwee;->D:I

    .line 211
    .line 212
    new-instance v2, Lwgg;

    .line 213
    .line 214
    invoke-direct {v2, v1, v8}, Lwgg;-><init>(Landroid/content/Context;I)V

    .line 215
    .line 216
    .line 217
    iget-object v4, v2, Lwgg;->a:Landroid/content/Context;

    .line 218
    .line 219
    sget-object v6, Lwgf;->a:[I

    .line 220
    .line 221
    const/4 v7, 0x0

    .line 222
    new-array v9, v3, [I

    .line 223
    .line 224
    const/4 v5, 0x0

    .line 225
    invoke-static/range {v4 .. v9}, Lvzu;->a(Landroid/content/Context;Landroid/util/AttributeSet;[III[I)Landroid/content/res/TypedArray;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 230
    .line 231
    .line 232
    move-result-object v5

    .line 233
    const v6, 0x7f070810

    .line 234
    .line 235
    .line 236
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 237
    .line 238
    .line 239
    move-result v5

    .line 240
    iput v5, v2, Lwgg;->i:I

    .line 241
    .line 242
    const/16 v5, 0x8

    .line 243
    .line 244
    invoke-virtual {v1, v5, p1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 245
    .line 246
    .line 247
    move-result v5

    .line 248
    iput-boolean v5, v2, Lwgg;->h:Z

    .line 249
    .line 250
    if-eqz v5, :cond_5

    .line 251
    .line 252
    invoke-virtual {v2}, Lwcw;->D()Lwdf;

    .line 253
    .line 254
    .line 255
    move-result-object v5

    .line 256
    new-instance v6, Lwde;

    .line 257
    .line 258
    invoke-direct {v6, v5}, Lwde;-><init>(Lwdf;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v2}, Lwgg;->a()Lwcs;

    .line 262
    .line 263
    .line 264
    move-result-object v5

    .line 265
    iput-object v5, v6, Lwde;->g:Lwcs;

    .line 266
    .line 267
    new-instance v5, Lwdf;

    .line 268
    .line 269
    invoke-direct {v5, v6}, Lwdf;-><init>(Lwde;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v2, v5}, Lwcw;->w(Lwdf;)V

    .line 273
    .line 274
    .line 275
    goto :goto_3

    .line 276
    :cond_5
    iput v3, v2, Lwgg;->i:I

    .line 277
    .line 278
    :goto_3
    const/4 v5, 0x6

    .line 279
    invoke-virtual {v1, v5}, Landroid/content/res/TypedArray;->getText(I)Ljava/lang/CharSequence;

    .line 280
    .line 281
    .line 282
    move-result-object v5

    .line 283
    invoke-virtual {v2, v5}, Lwgg;->b(Ljava/lang/CharSequence;)V

    .line 284
    .line 285
    .line 286
    invoke-static {v4, v1}, Lwcs;->m(Landroid/content/Context;Landroid/content/res/TypedArray;)Lwci;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    if-eqz v5, :cond_6

    .line 291
    .line 292
    invoke-virtual {v1, p1}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 293
    .line 294
    .line 295
    move-result v6

    .line 296
    if-eqz v6, :cond_6

    .line 297
    .line 298
    invoke-static {v4, v1, p1}, Lwcs;->i(Landroid/content/Context;Landroid/content/res/TypedArray;I)Landroid/content/res/ColorStateList;

    .line 299
    .line 300
    .line 301
    move-result-object v6

    .line 302
    iput-object v6, v5, Lwci;->k:Landroid/content/res/ColorStateList;

    .line 303
    .line 304
    :cond_6
    iget-object v6, v2, Lwgg;->b:Lvzs;

    .line 305
    .line 306
    invoke-virtual {v6, v5, v4}, Lvzs;->b(Lwci;Landroid/content/Context;)V

    .line 307
    .line 308
    .line 309
    const-class v5, Lwgg;

    .line 310
    .line 311
    invoke-virtual {v5}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v6

    .line 315
    const v7, 0x7f04049e

    .line 316
    .line 317
    .line 318
    invoke-static {v4, v7, v6}, Lvxv;->g(Landroid/content/Context;ILjava/lang/String;)I

    .line 319
    .line 320
    .line 321
    move-result v6

    .line 322
    const v7, 0x1010031

    .line 323
    .line 324
    .line 325
    invoke-virtual {v5}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v8

    .line 329
    invoke-static {v4, v7, v8}, Lvxv;->g(Landroid/content/Context;ILjava/lang/String;)I

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    const/16 v8, 0xe5

    .line 334
    .line 335
    invoke-static {v7, v8}, Lbky;->d(II)I

    .line 336
    .line 337
    .line 338
    move-result v7

    .line 339
    const/16 v8, 0x99

    .line 340
    .line 341
    invoke-static {v6, v8}, Lbky;->d(II)I

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    invoke-static {v6, v7}, Lbky;->c(II)I

    .line 346
    .line 347
    .line 348
    move-result v6

    .line 349
    const/4 v7, 0x7

    .line 350
    invoke-virtual {v1, v7, v6}, Landroid/content/res/TypedArray;->getColor(II)I

    .line 351
    .line 352
    .line 353
    move-result v6

    .line 354
    invoke-static {v6}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 355
    .line 356
    .line 357
    move-result-object v6

    .line 358
    invoke-virtual {v2, v6}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 359
    .line 360
    .line 361
    const v6, 0x7f0404e4

    .line 362
    .line 363
    .line 364
    invoke-virtual {v5}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object v5

    .line 368
    invoke-static {v4, v6, v5}, Lvxv;->g(Landroid/content/Context;ILjava/lang/String;)I

    .line 369
    .line 370
    .line 371
    move-result v4

    .line 372
    invoke-static {v4}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 373
    .line 374
    .line 375
    move-result-object v4

    .line 376
    invoke-virtual {v2, v4}, Lwcw;->P(Landroid/content/res/ColorStateList;)V

    .line 377
    .line 378
    .line 379
    const/4 v4, 0x2

    .line 380
    invoke-virtual {v1, v4, v3}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 381
    .line 382
    .line 383
    move-result v4

    .line 384
    iput v4, v2, Lwgg;->d:I

    .line 385
    .line 386
    const/4 v4, 0x4

    .line 387
    invoke-virtual {v1, v4, v3}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 388
    .line 389
    .line 390
    move-result v4

    .line 391
    iput v4, v2, Lwgg;->e:I

    .line 392
    .line 393
    const/4 v4, 0x5

    .line 394
    invoke-virtual {v1, v4, v3}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 395
    .line 396
    .line 397
    move-result v4

    .line 398
    iput v4, v2, Lwgg;->f:I

    .line 399
    .line 400
    const/4 v4, 0x3

    .line 401
    invoke-virtual {v1, v4, v3}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 402
    .line 403
    .line 404
    move-result v4

    .line 405
    iput v4, v2, Lwgg;->g:I

    .line 406
    .line 407
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 408
    .line 409
    .line 410
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 411
    .line 412
    .line 413
    invoke-virtual {p0}, Lwee;->isAttachedToWindow()Z

    .line 414
    .line 415
    .line 416
    move-result v1

    .line 417
    if-eqz v1, :cond_7

    .line 418
    .line 419
    invoke-direct {p0, v2}, Lwee;->S(Lwgg;)V

    .line 420
    .line 421
    .line 422
    :cond_7
    goto/16 :goto_2

    .line 423
    .line 424
    :cond_8
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 425
    .line 426
    .line 427
    move-result v1

    .line 428
    if-ne v1, p1, :cond_9

    .line 429
    .line 430
    move p1, v3

    .line 431
    :cond_9
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 436
    .line 437
    .line 438
    move-result v1

    .line 439
    if-eqz v1, :cond_a

    .line 440
    .line 441
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    check-cast v1, Lwgg;

    .line 446
    .line 447
    int-to-float v2, p1

    .line 448
    invoke-virtual {v1, v2}, Lwcw;->R(F)V

    .line 449
    .line 450
    .line 451
    goto :goto_4

    .line 452
    :cond_a
    iget-object p1, p0, Lwee;->e:Ljava/util/List;

    .line 453
    .line 454
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 455
    .line 456
    .line 457
    move-result-object p1

    .line 458
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 459
    .line 460
    .line 461
    move-result v0

    .line 462
    if-eqz v0, :cond_c

    .line 463
    .line 464
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    move-result-object v0

    .line 468
    check-cast v0, Lwdw;

    .line 469
    .line 470
    iget-object v1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 471
    .line 472
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 473
    .line 474
    .line 475
    move-result v2

    .line 476
    move v4, v3

    .line 477
    :goto_6
    if-ge v4, v2, :cond_b

    .line 478
    .line 479
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    move-result-object v5

    .line 483
    check-cast v5, Ljava/lang/Float;

    .line 484
    .line 485
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 486
    .line 487
    .line 488
    move-result v5

    .line 489
    invoke-interface {v0, p0, v5, v3}, Lwdw;->b(Ljava/lang/Object;FZ)V

    .line 490
    .line 491
    .line 492
    add-int/lit8 v4, v4, 0x1

    .line 493
    .line 494
    goto :goto_6

    .line 495
    :cond_b
    goto :goto_5

    .line 496
    :cond_c
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 497
    .line 498
    .line 499
    :cond_d
    return-void

    .line 500
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 501
    .line 502
    const-string p1, "At least one value must be set"

    .line 503
    .line 504
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    throw p0
.end method

.method private final ah()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lwee;->ar()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->bb:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget v0, p0, Lwee;->aa:I

    .line 16
    .line 17
    iput v0, p0, Lwee;->ae:I

    .line 18
    .line 19
    iget v1, p0, Lwee;->ab:I

    .line 20
    .line 21
    iput v1, p0, Lwee;->ag:I

    .line 22
    .line 23
    iget v1, p0, Lwee;->ad:I

    .line 24
    .line 25
    iput v1, p0, Lwee;->af:I

    .line 26
    .line 27
    int-to-float v0, v0

    .line 28
    const/high16 v1, 0x3f000000    # 0.5f

    .line 29
    .line 30
    mul-float/2addr v0, v1

    .line 31
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    invoke-direct {p0}, Lwee;->Q()Lcom/google/android/material/focus/FocusRingDrawable;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    const/4 v2, -0x1

    .line 40
    if-eqz v1, :cond_0

    .line 41
    .line 42
    invoke-virtual {v1}, Lcom/google/android/material/focus/FocusRingDrawable;->g()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget v1, p0, Lwee;->ab:I

    .line 49
    .line 50
    iget v2, p0, Lwee;->I:I

    .line 51
    .line 52
    sub-int v2, v1, v2

    .line 53
    .line 54
    :cond_0
    iget v1, p0, Lwee;->k:I

    .line 55
    .line 56
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-direct {p0, v0, v2, v1}, Lwee;->ae(IILjava/lang/Integer;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    return-void
.end method

.method private final ai()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lwee;->aq()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lwee;->l:F

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    cmpg-float v0, v0, v1

    .line 8
    .line 9
    if-gtz v0, :cond_0

    .line 10
    .line 11
    iget v0, p0, Lwee;->aG:I

    .line 12
    .line 13
    invoke-direct {p0, v0}, Lwee;->aj(I)V

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    iget v0, p0, Lwee;->aI:I

    .line 18
    .line 19
    if-eqz v0, :cond_2

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    const/4 v2, 0x0

    .line 23
    if-eq v0, v1, :cond_1

    .line 24
    .line 25
    const/4 v1, 0x2

    .line 26
    if-eq v0, v1, :cond_3

    .line 27
    .line 28
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 29
    .line 30
    const-string v1, "Unexpected tickVisibilityMode: "

    .line 31
    .line 32
    invoke-static {v0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :cond_1
    invoke-direct {p0}, Lwee;->M()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    invoke-direct {p0}, Lwee;->N()I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-gt v0, v1, :cond_3

    .line 49
    .line 50
    move v2, v0

    .line 51
    goto :goto_0

    .line 52
    :cond_2
    invoke-direct {p0}, Lwee;->M()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    invoke-direct {p0}, Lwee;->N()I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    :cond_3
    :goto_0
    invoke-direct {p0, v2}, Lwee;->aj(I)V

    .line 65
    .line 66
    .line 67
    :goto_1
    return-void
.end method

.method private final aj(I)V
    .locals 9

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-object p1, p0, Lwee;->aH:[F

    .line 5
    .line 6
    goto :goto_1

    .line 7
    :cond_0
    iget-object v0, p0, Lwee;->aH:[F

    .line 8
    .line 9
    shl-int/lit8 v1, p1, 0x1

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    array-length v0, v0

    .line 14
    if-eq v0, v1, :cond_2

    .line 15
    .line 16
    :cond_1
    new-array v0, v1, [F

    .line 17
    .line 18
    iput-object v0, p0, Lwee;->aH:[F

    .line 19
    .line 20
    :cond_2
    iget v0, p0, Lwee;->aL:I

    .line 21
    .line 22
    int-to-float v0, v0

    .line 23
    add-int/lit8 p1, p1, -0x1

    .line 24
    .line 25
    invoke-direct {p0}, Lwee;->K()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    int-to-float v2, v2

    .line 30
    const/4 v3, 0x0

    .line 31
    :goto_0
    if-ge v3, v1, :cond_3

    .line 32
    .line 33
    int-to-float v4, p1

    .line 34
    div-float v4, v0, v4

    .line 35
    .line 36
    iget-object v5, p0, Lwee;->aH:[F

    .line 37
    .line 38
    iget v6, p0, Lwee;->W:I

    .line 39
    .line 40
    int-to-float v6, v6

    .line 41
    int-to-float v7, v3

    .line 42
    const/high16 v8, 0x40000000    # 2.0f

    .line 43
    .line 44
    div-float/2addr v7, v8

    .line 45
    mul-float/2addr v7, v4

    .line 46
    add-float/2addr v6, v7

    .line 47
    aput v6, v5, v3

    .line 48
    .line 49
    add-int/lit8 v4, v3, 0x1

    .line 50
    .line 51
    aput v2, v5, v4

    .line 52
    .line 53
    add-int/lit8 v3, v3, 0x2

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_3
    invoke-virtual {p0}, Lwee;->C()Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_4

    .line 61
    .line 62
    iget-object p1, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 63
    .line 64
    iget-object p0, p0, Lwee;->aH:[F

    .line 65
    .line 66
    invoke-virtual {p1, p0}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 67
    .line 68
    .line 69
    :cond_4
    :goto_1
    return-void
.end method

.method private final ak()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lwee;->ao:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lwee;->an:Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    iput-boolean v1, p0, Lwee;->ao:Z

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method private final al()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lwee;->am:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lwee;->al:Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    iput-boolean v1, p0, Lwee;->am:Z

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lwee;->ap:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method private final am()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lwee;->at:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lwee;->as:Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    iput-boolean v1, p0, Lwee;->at:Z

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method private final an()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lwee;->ar:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lwee;->aq:Landroid/graphics/drawable/Drawable;

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    iput-boolean v1, p0, Lwee;->ar:Z

    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lwee;->au:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method private final ao(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->W:I

    .line 2
    .line 3
    shl-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    sub-int/2addr p1, v0

    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iput p1, p0, Lwee;->aL:I

    .line 12
    .line 13
    invoke-direct {p0}, Lwee;->ai()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method private final ap(Z)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lwee;->C()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->getPaddingLeft()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0}, Lwee;->getPaddingRight()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p0}, Lwee;->getPaddingTop()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    invoke-virtual {p0}, Lwee;->getPaddingBottom()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    :goto_0
    add-int/2addr v0, v1

    .line 25
    iget v1, p0, Lwee;->V:I

    .line 26
    .line 27
    add-int/2addr v1, v0

    .line 28
    iget v2, p0, Lwee;->ab:I

    .line 29
    .line 30
    add-int/2addr v2, v0

    .line 31
    iget v0, p0, Lwee;->S:I

    .line 32
    .line 33
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    iget v1, p0, Lwee;->T:I

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    const/4 v3, 0x0

    .line 45
    if-ne v0, v1, :cond_1

    .line 46
    .line 47
    move v0, v3

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    iput v0, p0, Lwee;->T:I

    .line 50
    .line 51
    move v0, v2

    .line 52
    :goto_1
    iget v1, p0, Lwee;->aa:I

    .line 53
    .line 54
    div-int/lit8 v1, v1, 0x2

    .line 55
    .line 56
    iget v4, p0, Lwee;->K:I

    .line 57
    .line 58
    sub-int/2addr v1, v4

    .line 59
    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    iget v4, p0, Lwee;->V:I

    .line 64
    .line 65
    iget v5, p0, Lwee;->L:I

    .line 66
    .line 67
    sub-int/2addr v4, v5

    .line 68
    div-int/lit8 v4, v4, 0x2

    .line 69
    .line 70
    invoke-static {v4, v3}, Ljava/lang/Math;->max(II)I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    iget v5, p0, Lwee;->aJ:I

    .line 75
    .line 76
    iget v6, p0, Lwee;->M:I

    .line 77
    .line 78
    sub-int/2addr v5, v6

    .line 79
    invoke-static {v5, v3}, Ljava/lang/Math;->max(II)I

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    iget v6, p0, Lwee;->aK:I

    .line 84
    .line 85
    iget v7, p0, Lwee;->N:I

    .line 86
    .line 87
    sub-int/2addr v6, v7

    .line 88
    invoke-static {v6, v3}, Ljava/lang/Math;->max(II)I

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    iget v7, p0, Lwee;->J:I

    .line 93
    .line 94
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    add-int/2addr v7, v1

    .line 107
    iget v1, p0, Lwee;->W:I

    .line 108
    .line 109
    if-ne v1, v7, :cond_2

    .line 110
    .line 111
    move v2, v3

    .line 112
    goto :goto_3

    .line 113
    :cond_2
    iput v7, p0, Lwee;->W:I

    .line 114
    .line 115
    invoke-virtual {p0}, Lwee;->isLaidOut()Z

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    if-eqz v1, :cond_4

    .line 120
    .line 121
    invoke-virtual {p0}, Lwee;->C()Z

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    if-eqz v1, :cond_3

    .line 126
    .line 127
    invoke-virtual {p0}, Lwee;->getHeight()I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    goto :goto_2

    .line 132
    :cond_3
    invoke-virtual {p0}, Lwee;->getWidth()I

    .line 133
    .line 134
    .line 135
    move-result v1

    .line 136
    :goto_2
    invoke-direct {p0, v1}, Lwee;->ao(I)V

    .line 137
    .line 138
    .line 139
    :cond_4
    :goto_3
    invoke-virtual {p0}, Lwee;->C()Z

    .line 140
    .line 141
    .line 142
    move-result v1

    .line 143
    if-eqz v1, :cond_5

    .line 144
    .line 145
    invoke-direct {p0}, Lwee;->K()I

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    int-to-float v1, v1

    .line 150
    iget-object v3, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 151
    .line 152
    invoke-virtual {v3}, Landroid/graphics/Matrix;->reset()V

    .line 153
    .line 154
    .line 155
    const/high16 v4, 0x42b40000    # 90.0f

    .line 156
    .line 157
    invoke-virtual {v3, v4, v1, v1}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 158
    .line 159
    .line 160
    :cond_5
    if-nez v0, :cond_6

    .line 161
    .line 162
    if-nez p1, :cond_6

    .line 163
    .line 164
    if-eqz v2, :cond_7

    .line 165
    .line 166
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 167
    .line 168
    .line 169
    goto :goto_4

    .line 170
    :cond_6
    invoke-virtual {p0}, Lwee;->requestLayout()V

    .line 171
    .line 172
    .line 173
    :cond_7
    :goto_4
    return-void
.end method

.method private final aq()V
    .locals 11

    .line 1
    iget-boolean v0, p0, Lwee;->aN:Z

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    iget v0, p0, Lwee;->i:F

    .line 6
    .line 7
    iget v1, p0, Lwee;->j:F

    .line 8
    .line 9
    cmpl-float v1, v0, v1

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    const/4 v3, 0x1

    .line 13
    const/4 v4, 0x0

    .line 14
    if-gez v1, :cond_7

    .line 15
    .line 16
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    move v5, v4

    .line 23
    :goto_0
    const/4 v6, 0x3

    .line 24
    const/4 v7, 0x0

    .line 25
    if-ge v5, v1, :cond_2

    .line 26
    .line 27
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    check-cast v8, Ljava/lang/Float;

    .line 32
    .line 33
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 34
    .line 35
    .line 36
    move-result v9

    .line 37
    iget v10, p0, Lwee;->i:F

    .line 38
    .line 39
    cmpg-float v9, v9, v10

    .line 40
    .line 41
    if-ltz v9, :cond_1

    .line 42
    .line 43
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 44
    .line 45
    .line 46
    move-result v9

    .line 47
    iget v10, p0, Lwee;->j:F

    .line 48
    .line 49
    cmpl-float v9, v9, v10

    .line 50
    .line 51
    if-gtz v9, :cond_1

    .line 52
    .line 53
    iget v9, p0, Lwee;->l:F

    .line 54
    .line 55
    cmpl-float v7, v9, v7

    .line 56
    .line 57
    if-lez v7, :cond_0

    .line 58
    .line 59
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 60
    .line 61
    .line 62
    move-result v7

    .line 63
    invoke-direct {p0, v7}, Lwee;->az(F)Z

    .line 64
    .line 65
    .line 66
    move-result v7

    .line 67
    if-nez v7, :cond_0

    .line 68
    .line 69
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 70
    .line 71
    iget v1, p0, Lwee;->i:F

    .line 72
    .line 73
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    const/4 v5, 0x4

    .line 78
    new-array v5, v5, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object v1, v5, v3

    .line 81
    .line 82
    iget v1, p0, Lwee;->l:F

    .line 83
    .line 84
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    aput-object v1, v5, v2

    .line 89
    .line 90
    iget p0, p0, Lwee;->l:F

    .line 91
    .line 92
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    aput-object v8, v5, v4

    .line 97
    .line 98
    aput-object p0, v5, v6

    .line 99
    .line 100
    const-string p0, "Value(%s) must be equal to valueFrom(%s) plus a multiple of stepSize(%s) when using stepSize(%s)"

    .line 101
    .line 102
    invoke-static {p0, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw v0

    .line 110
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 114
    .line 115
    iget v1, p0, Lwee;->i:F

    .line 116
    .line 117
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    new-array v5, v6, [Ljava/lang/Object;

    .line 122
    .line 123
    aput-object v1, v5, v3

    .line 124
    .line 125
    iget p0, p0, Lwee;->j:F

    .line 126
    .line 127
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    aput-object v8, v5, v4

    .line 132
    .line 133
    aput-object p0, v5, v2

    .line 134
    .line 135
    const-string p0, "Slider value(%s) must be greater or equal to valueFrom(%s), and lower or equal to valueTo(%s)"

    .line 136
    .line 137
    invoke-static {p0, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw v0

    .line 145
    :cond_2
    iget v0, p0, Lwee;->l:F

    .line 146
    .line 147
    cmpl-float v0, v0, v7

    .line 148
    .line 149
    if-lez v0, :cond_3

    .line 150
    .line 151
    iget v0, p0, Lwee;->j:F

    .line 152
    .line 153
    invoke-direct {p0, v0}, Lwee;->az(F)Z

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    if-nez v0, :cond_3

    .line 158
    .line 159
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 160
    .line 161
    iget v1, p0, Lwee;->l:F

    .line 162
    .line 163
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    new-array v5, v6, [Ljava/lang/Object;

    .line 168
    .line 169
    aput-object v1, v5, v4

    .line 170
    .line 171
    iget v1, p0, Lwee;->i:F

    .line 172
    .line 173
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    aput-object v1, v5, v3

    .line 178
    .line 179
    iget p0, p0, Lwee;->j:F

    .line 180
    .line 181
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    aput-object p0, v5, v2

    .line 186
    .line 187
    const-string p0, "The stepSize(%s) must be 0, or a factor of the valueFrom(%s)-valueTo(%s) range"

    .line 188
    .line 189
    invoke-static {p0, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw v0

    .line 197
    :cond_3
    iget v0, p0, Lwee;->l:F

    .line 198
    .line 199
    cmpl-float v1, v0, v7

    .line 200
    .line 201
    if-eqz v1, :cond_6

    .line 202
    .line 203
    float-to-int v1, v0

    .line 204
    int-to-float v1, v1

    .line 205
    cmpl-float v1, v1, v0

    .line 206
    .line 207
    const-string v5, "Floating point value used for %s(%s). Using floats can have rounding errors which may result in incorrect values. Instead, consider using integers with a custom LabelFormatter to display the value correctly."

    .line 208
    .line 209
    if-eqz v1, :cond_4

    .line 210
    .line 211
    sget-object v1, Lwee;->a:Ljava/lang/String;

    .line 212
    .line 213
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    new-array v6, v2, [Ljava/lang/Object;

    .line 218
    .line 219
    const-string v7, "stepSize"

    .line 220
    .line 221
    aput-object v7, v6, v4

    .line 222
    .line 223
    aput-object v0, v6, v3

    .line 224
    .line 225
    invoke-static {v5, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 230
    .line 231
    .line 232
    :cond_4
    iget v0, p0, Lwee;->i:F

    .line 233
    .line 234
    float-to-int v1, v0

    .line 235
    int-to-float v1, v1

    .line 236
    cmpl-float v1, v1, v0

    .line 237
    .line 238
    if-eqz v1, :cond_5

    .line 239
    .line 240
    sget-object v1, Lwee;->a:Ljava/lang/String;

    .line 241
    .line 242
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    new-array v6, v2, [Ljava/lang/Object;

    .line 247
    .line 248
    const-string v7, "valueFrom"

    .line 249
    .line 250
    aput-object v7, v6, v4

    .line 251
    .line 252
    aput-object v0, v6, v3

    .line 253
    .line 254
    invoke-static {v5, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 259
    .line 260
    .line 261
    :cond_5
    iget v0, p0, Lwee;->j:F

    .line 262
    .line 263
    float-to-int v1, v0

    .line 264
    int-to-float v1, v1

    .line 265
    cmpl-float v1, v1, v0

    .line 266
    .line 267
    if-eqz v1, :cond_6

    .line 268
    .line 269
    sget-object v1, Lwee;->a:Ljava/lang/String;

    .line 270
    .line 271
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    new-array v2, v2, [Ljava/lang/Object;

    .line 276
    .line 277
    const-string v6, "valueTo"

    .line 278
    .line 279
    aput-object v6, v2, v4

    .line 280
    .line 281
    aput-object v0, v2, v3

    .line 282
    .line 283
    invoke-static {v5, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 288
    .line 289
    .line 290
    :cond_6
    iput-boolean v4, p0, Lwee;->aN:Z

    .line 291
    .line 292
    goto :goto_1

    .line 293
    :cond_7
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 294
    .line 295
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    new-array v2, v2, [Ljava/lang/Object;

    .line 300
    .line 301
    aput-object v0, v2, v4

    .line 302
    .line 303
    iget p0, p0, Lwee;->j:F

    .line 304
    .line 305
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    aput-object p0, v2, v3

    .line 310
    .line 311
    const-string p0, "valueFrom(%s) must be smaller than valueTo(%s)"

    .line 312
    .line 313
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    invoke-direct {v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    throw v1

    .line 321
    :cond_8
    :goto_1
    return-void
.end method

.method private final ar()Z
    .locals 0

    .line 1
    iget p0, p0, Lwee;->ad:I

    .line 2
    .line 3
    if-lez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method private static as(Landroid/view/MotionEvent;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/view/MotionEvent;->getToolType(I)I

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    const/4 v1, 0x3

    .line 7
    if-ne p0, v1, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    :cond_0
    return v0
.end method

.method private final at(Landroid/view/MotionEvent;)Z
    .locals 2

    .line 1
    invoke-static {p1}, Lwee;->as(Landroid/view/MotionEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->getParent()Landroid/view/ViewParent;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    instance-of p1, p0, Landroid/view/ViewGroup;

    .line 12
    .line 13
    if-eqz p1, :cond_2

    .line 14
    .line 15
    move-object p1, p0

    .line 16
    check-cast p1, Landroid/view/ViewGroup;

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    const/4 v1, -0x1

    .line 26
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    :cond_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->shouldDelayChildPressedState()Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-nez p1, :cond_3

    .line 37
    .line 38
    :cond_1
    invoke-interface {p0}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    const/4 v0, 0x0

    .line 44
    :cond_3
    return v0
.end method

.method private final au(Landroid/view/MotionEvent;)Z
    .locals 2

    .line 1
    invoke-static {p1}, Lwee;->as(Landroid/view/MotionEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->getParent()Landroid/view/ViewParent;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    instance-of p1, p0, Landroid/view/ViewGroup;

    .line 12
    .line 13
    if-eqz p1, :cond_2

    .line 14
    .line 15
    move-object p1, p0

    .line 16
    check-cast p1, Landroid/view/ViewGroup;

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    const/4 v1, -0x1

    .line 26
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    :cond_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->shouldDelayChildPressedState()Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-nez p1, :cond_3

    .line 37
    .line 38
    :cond_1
    invoke-interface {p0}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    const/4 v0, 0x0

    .line 44
    :cond_3
    return v0
.end method

.method private final av(I)Z
    .locals 6

    .line 1
    iget v0, p0, Lwee;->aF:I

    .line 2
    .line 3
    int-to-long v1, v0

    .line 4
    iget-object v3, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v3

    .line 10
    add-int/lit8 v3, v3, -0x1

    .line 11
    .line 12
    int-to-long v4, p1

    .line 13
    add-long/2addr v1, v4

    .line 14
    const-wide/16 v4, 0x0

    .line 15
    .line 16
    cmp-long p1, v1, v4

    .line 17
    .line 18
    if-gez p1, :cond_0

    .line 19
    .line 20
    move-wide v1, v4

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    int-to-long v3, v3

    .line 23
    cmp-long p1, v1, v3

    .line 24
    .line 25
    if-lez p1, :cond_1

    .line 26
    .line 27
    move-wide v1, v3

    .line 28
    :cond_1
    :goto_0
    long-to-int p1, v1

    .line 29
    iput p1, p0, Lwee;->aF:I

    .line 30
    .line 31
    if-ne p1, v0, :cond_2

    .line 32
    .line 33
    const/4 p0, 0x0

    .line 34
    goto :goto_1

    .line 35
    :cond_2
    iput p1, p0, Lwee;->k:I

    .line 36
    .line 37
    invoke-direct {p0}, Lwee;->ah()V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Lwee;->z()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 44
    .line 45
    .line 46
    const/4 p0, 0x1

    .line 47
    :goto_1
    return p0
.end method

.method private final aw()Z
    .locals 1

    .line 1
    iget p0, p0, Lwee;->U:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method private final ax()Z
    .locals 0

    .line 1
    invoke-direct {p0}, Lwee;->P()Landroid/graphics/drawable/RippleDrawable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method private final ay(F)Z
    .locals 1

    .line 1
    iget v0, p0, Lwee;->k:I

    .line 2
    .line 3
    invoke-virtual {p0, v0, p1}, Lwee;->D(IF)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private final az(F)Z
    .locals 2

    .line 1
    new-instance v0, Ljava/math/BigDecimal;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Float;->toString(F)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {v0, p1}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    new-instance p1, Ljava/math/BigDecimal;

    .line 11
    .line 12
    iget v1, p0, Lwee;->i:F

    .line 13
    .line 14
    invoke-static {v1}, Ljava/lang/Float;->toString(F)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-direct {p1, v1}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    sget-object v1, Ljava/math/MathContext;->DECIMAL64:Ljava/math/MathContext;

    .line 22
    .line 23
    invoke-virtual {v0, p1, v1}, Ljava/math/BigDecimal;->subtract(Ljava/math/BigDecimal;Ljava/math/MathContext;)Ljava/math/BigDecimal;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {p1}, Ljava/math/BigDecimal;->doubleValue()D

    .line 28
    .line 29
    .line 30
    move-result-wide v0

    .line 31
    new-instance p1, Ljava/math/BigDecimal;

    .line 32
    .line 33
    invoke-static {v0, v1}, Ljava/lang/Double;->toString(D)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-direct {p1, v0}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    new-instance v0, Ljava/math/BigDecimal;

    .line 41
    .line 42
    iget p0, p0, Lwee;->l:F

    .line 43
    .line 44
    invoke-static {p0}, Ljava/lang/Float;->toString(F)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-direct {v0, p0}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    sget-object p0, Ljava/math/MathContext;->DECIMAL64:Ljava/math/MathContext;

    .line 52
    .line 53
    invoke-virtual {p1, v0, p0}, Ljava/math/BigDecimal;->divide(Ljava/math/BigDecimal;Ljava/math/MathContext;)Ljava/math/BigDecimal;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {p0}, Ljava/math/BigDecimal;->doubleValue()D

    .line 58
    .line 59
    .line 60
    move-result-wide p0

    .line 61
    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    .line 62
    .line 63
    .line 64
    move-result-wide v0

    .line 65
    long-to-double v0, v0

    .line 66
    sub-double/2addr v0, p0

    .line 67
    invoke-static {v0, v1}, Ljava/lang/Math;->abs(D)D

    .line 68
    .line 69
    .line 70
    move-result-wide p0

    .line 71
    const-wide v0, 0x3f1a36e2eb1c432dL    # 1.0E-4

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    cmpg-double p0, p0, v0

    .line 77
    .line 78
    if-gez p0, :cond_0

    .line 79
    .line 80
    const/4 p0, 0x1

    .line 81
    goto :goto_0

    .line 82
    :cond_0
    const/4 p0, 0x0

    .line 83
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lwee;->C()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lwee;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const v2, 0x3f99999a    # 1.2f

    .line 10
    .line 11
    .line 12
    const/high16 v3, 0x3f000000    # 0.5f

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    const v2, -0x41b33333    # -0.2f

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v4, v3

    .line 23
    move v3, v2

    .line 24
    move v2, v4

    .line 25
    :cond_1
    :goto_0
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_2

    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lwgg;

    .line 42
    .line 43
    iput v2, v1, Lwgg;->l:F

    .line 44
    .line 45
    iput v3, v1, Lwgg;->m:F

    .line 46
    .line 47
    invoke-virtual {v1}, Lwcw;->invalidateSelf()V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    iget v0, p0, Lwee;->U:I

    .line 52
    .line 53
    if-eqz v0, :cond_6

    .line 54
    .line 55
    const/4 v1, 0x1

    .line 56
    if-eq v0, v1, :cond_6

    .line 57
    .line 58
    const/4 v2, 0x2

    .line 59
    if-eq v0, v2, :cond_5

    .line 60
    .line 61
    const/4 v2, 0x3

    .line 62
    if-ne v0, v2, :cond_4

    .line 63
    .line 64
    invoke-virtual {p0}, Lwee;->isEnabled()Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_3

    .line 69
    .line 70
    new-instance v0, Landroid/graphics/Rect;

    .line 71
    .line 72
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 73
    .line 74
    .line 75
    invoke-static {p0}, Lvxw;->h(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    invoke-virtual {v2, v0}, Landroid/view/ViewGroup;->getHitRect(Landroid/graphics/Rect;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p0, v0}, Lwee;->getLocalVisibleRect(Landroid/graphics/Rect;)Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-eqz v0, :cond_3

    .line 87
    .line 88
    iget-boolean v0, p0, Lwee;->bj:Z

    .line 89
    .line 90
    if-eqz v0, :cond_3

    .line 91
    .line 92
    invoke-direct {p0, v1}, Lwee;->Z(Z)V

    .line 93
    .line 94
    .line 95
    goto :goto_2

    .line 96
    :cond_3
    invoke-direct {p0}, Lwee;->aa()V

    .line 97
    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 101
    .line 102
    const-string v1, "Unexpected labelBehavior: "

    .line 103
    .line 104
    invoke-static {v0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0

    .line 112
    :cond_5
    invoke-direct {p0}, Lwee;->aa()V

    .line 113
    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_6
    iget v0, p0, Lwee;->k:I

    .line 117
    .line 118
    const/4 v1, -0x1

    .line 119
    if-eq v0, v1, :cond_7

    .line 120
    .line 121
    invoke-virtual {p0}, Lwee;->isEnabled()Z

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    if-eqz v0, :cond_7

    .line 126
    .line 127
    const/4 v0, 0x0

    .line 128
    invoke-direct {p0, v0}, Lwee;->Z(Z)V

    .line 129
    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_7
    invoke-direct {p0}, Lwee;->aa()V

    .line 133
    .line 134
    .line 135
    :goto_2
    return-void
.end method

.method final B()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwee;->getLayoutDirection()I

    .line 2
    .line 3
    .line 4
    move-result p0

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

.method public final C()Z
    .locals 1

    .line 1
    iget p0, p0, Lwee;->R:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    return v0
.end method

.method public final D(IF)Z
    .locals 5

    .line 1
    iput p1, p0, Lwee;->aF:I

    .line 2
    .line 3
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Float;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    sub-float v0, p2, v0

    .line 16
    .line 17
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    float-to-double v0, v0

    .line 22
    const-wide v2, 0x3f1a36e2eb1c432dL    # 1.0E-4

    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    cmpg-double v0, v0, v2

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    if-ltz v0, :cond_5

    .line 31
    .line 32
    invoke-virtual {p0}, Lwee;->B()Z

    .line 33
    .line 34
    .line 35
    add-int/lit8 v0, p1, 0x1

    .line 36
    .line 37
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    const/4 v3, 0x0

    .line 44
    if-lt v0, v2, :cond_0

    .line 45
    .line 46
    iget v0, p0, Lwee;->j:F

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {v2, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Ljava/lang/Float;

    .line 56
    .line 57
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    add-float/2addr v0, v3

    .line 62
    :goto_0
    add-int/lit8 v2, p1, -0x1

    .line 63
    .line 64
    if-gez v2, :cond_1

    .line 65
    .line 66
    iget v2, p0, Lwee;->i:F

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    iget-object v4, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-virtual {v4, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    check-cast v2, Ljava/lang/Float;

    .line 76
    .line 77
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    add-float/2addr v2, v3

    .line 82
    :goto_1
    invoke-static {p2, v2, v0}, Lbou;->q(FFF)F

    .line 83
    .line 84
    .line 85
    move-result p2

    .line 86
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 87
    .line 88
    invoke-static {p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    invoke-virtual {v0, p1, p2}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    iget-object p2, p0, Lwee;->e:Ljava/util/List;

    .line 96
    .line 97
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    const/4 v2, 0x1

    .line 106
    if-eqz v0, :cond_2

    .line 107
    .line 108
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Lwdw;

    .line 113
    .line 114
    iget-object v3, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 115
    .line 116
    invoke-virtual {v3, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    check-cast v3, Ljava/lang/Float;

    .line 121
    .line 122
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 123
    .line 124
    .line 125
    move-result v3

    .line 126
    invoke-interface {v0, p0, v3, v2}, Lwdw;->b(Ljava/lang/Object;FZ)V

    .line 127
    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_2
    iget-object p2, p0, Lwee;->B:Landroid/view/accessibility/AccessibilityManager;

    .line 131
    .line 132
    if-eqz p2, :cond_4

    .line 133
    .line 134
    invoke-virtual {p2}, Landroid/view/accessibility/AccessibilityManager;->isEnabled()Z

    .line 135
    .line 136
    .line 137
    move-result p2

    .line 138
    if-eqz p2, :cond_4

    .line 139
    .line 140
    iget-object p2, p0, Lwee;->C:Lwea;

    .line 141
    .line 142
    if-nez p2, :cond_3

    .line 143
    .line 144
    new-instance p2, Lwea;

    .line 145
    .line 146
    invoke-direct {p2, p0}, Lwea;-><init>(Lwee;)V

    .line 147
    .line 148
    .line 149
    iput-object p2, p0, Lwee;->C:Lwea;

    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_3
    invoke-virtual {p0, p2}, Lwee;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 153
    .line 154
    .line 155
    :goto_3
    iget-object p2, p0, Lwee;->C:Lwea;

    .line 156
    .line 157
    iput p1, p2, Lwea;->a:I

    .line 158
    .line 159
    const-wide/16 v3, 0xc8

    .line 160
    .line 161
    invoke-virtual {p0, p2, v3, v4}, Lwee;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 162
    .line 163
    .line 164
    iget-object p0, p0, Lwee;->c:Lweb;

    .line 165
    .line 166
    invoke-virtual {p0, p1, v1}, Lbsa;->n(II)V

    .line 167
    .line 168
    .line 169
    :cond_4
    move v1, v2

    .line 170
    :cond_5
    return v1
.end method

.method public final E()F
    .locals 3

    .line 1
    invoke-direct {p0}, Lwee;->G()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Lwee;->j:F

    .line 6
    .line 7
    iget p0, p0, Lwee;->i:F

    .line 8
    .line 9
    sub-float/2addr v1, p0

    .line 10
    div-float/2addr v1, v0

    .line 11
    const/high16 p0, 0x41a00000    # 20.0f

    .line 12
    .line 13
    cmpg-float v2, v1, p0

    .line 14
    .line 15
    if-lez v2, :cond_0

    .line 16
    .line 17
    div-float/2addr v1, p0

    .line 18
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    int-to-float p0, p0

    .line 23
    mul-float/2addr v0, p0

    .line 24
    :cond_0
    return v0
.end method

.method protected F()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final a()I
    .locals 2

    .line 1
    iget v0, p0, Lwee;->ai:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget p0, p0, Lwee;->V:I

    .line 7
    .line 8
    div-int/lit8 v0, p0, 0x2

    .line 9
    .line 10
    :cond_0
    return v0
.end method

.method public final b()Landroid/view/ViewOverlay;
    .locals 0

    .line 1
    invoke-static {p0}, Lvxw;->h(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getOverlay()Landroid/view/ViewOverlay;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final c(F)Ljava/lang/String;
    .locals 3

    .line 1
    iget-object p0, p0, Lwee;->h:Lwef;

    .line 2
    .line 3
    if-nez p0, :cond_1

    .line 4
    .line 5
    float-to-int p0, p1

    .line 6
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const/4 v1, 0x1

    .line 11
    new-array v1, v1, [Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    int-to-float p0, p0

    .line 17
    cmpl-float p0, p0, p1

    .line 18
    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const-string p0, "%.0f"

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const-string p0, "%.2f"

    .line 25
    .line 26
    :goto_0
    invoke-static {p0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_1

    .line 31
    :cond_1
    invoke-interface {p0, p1}, Lwef;->a(F)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_1
    return-object p0
.end method

.method public final d()Ljava/util/List;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object p0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final dispatchHoverEvent(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lwee;->c:Lweb;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbsa;->v(Landroid/view/MotionEvent;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p1}, Landroid/view/View;->dispatchHoverEvent(Landroid/view/MotionEvent;)Z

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

.method protected final drawableStateChanged()V
    .locals 3

    .line 1
    invoke-super {p0}, Landroid/view/View;->drawableStateChanged()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lwee;->n:Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    invoke-direct {p0, v0}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    iget-object v1, p0, Lwee;->u:Landroid/graphics/Paint;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lwee;->m:Landroid/content/res/ColorStateList;

    .line 16
    .line 17
    invoke-direct {p0, v0}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    iget-object v1, p0, Lwee;->v:Landroid/graphics/Paint;

    .line 22
    .line 23
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lwee;->aQ:Landroid/content/res/ColorStateList;

    .line 27
    .line 28
    invoke-direct {p0, v0}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iget-object v1, p0, Lwee;->y:Landroid/graphics/Paint;

    .line 33
    .line 34
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lwee;->aP:Landroid/content/res/ColorStateList;

    .line 38
    .line 39
    invoke-direct {p0, v0}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iget-object v1, p0, Lwee;->z:Landroid/graphics/Paint;

    .line 44
    .line 45
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Lwee;->aQ:Landroid/content/res/ColorStateList;

    .line 49
    .line 50
    invoke-direct {p0, v0}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    iget-object v1, p0, Lwee;->A:Landroid/graphics/Paint;

    .line 55
    .line 56
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 57
    .line 58
    .line 59
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 60
    .line 61
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-eqz v1, :cond_1

    .line 70
    .line 71
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lwgg;

    .line 76
    .line 77
    invoke-virtual {v1}, Lwcw;->isStateful()Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-eqz v2, :cond_0

    .line 82
    .line 83
    invoke-virtual {p0}, Lwee;->getDrawableState()[I

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-virtual {v1, v2}, Lwgg;->setState([I)Z

    .line 88
    .line 89
    .line 90
    :cond_0
    goto :goto_0

    .line 91
    :cond_1
    const/4 v0, 0x0

    .line 92
    :goto_1
    iget-object v1, p0, Lwee;->ba:Ljava/util/List;

    .line 93
    .line 94
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-ge v0, v2, :cond_3

    .line 99
    .line 100
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    check-cast v2, Lwcw;

    .line 105
    .line 106
    invoke-virtual {v2}, Lwcw;->isStateful()Z

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    if-eqz v2, :cond_2

    .line 111
    .line 112
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    check-cast v1, Lwcw;

    .line 117
    .line 118
    invoke-virtual {p0}, Lwee;->getDrawableState()[I

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    invoke-virtual {v1, v2}, Lwcw;->setState([I)Z

    .line 123
    .line 124
    .line 125
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_3
    iget-object v0, p0, Lwee;->x:Landroid/graphics/Paint;

    .line 129
    .line 130
    iget-object v1, p0, Lwee;->aO:Landroid/content/res/ColorStateList;

    .line 131
    .line 132
    invoke-direct {p0, v1}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    invoke-virtual {v0, p0}, Landroid/graphics/Paint;->setColor(I)V

    .line 137
    .line 138
    .line 139
    const/16 p0, 0x3f

    .line 140
    .line 141
    invoke-virtual {v0, p0}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 142
    .line 143
    .line 144
    return-void
.end method

.method public final e(Lwdw;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lwee;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Lwdx;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lwee;->f:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->U:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->U:I

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1}, Lwee;->ap(Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final getAccessibilityClassName()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    const-class p0, Landroid/widget/SeekBar;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h(F)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v0, p1, v0

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-ltz v0, :cond_1

    .line 6
    .line 7
    iget v0, p0, Lwee;->l:F

    .line 8
    .line 9
    cmpl-float v0, v0, p1

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iput p1, p0, Lwee;->l:F

    .line 14
    .line 15
    iput-boolean v1, p0, Lwee;->aN:Z

    .line 16
    .line 17
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void

    .line 21
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    const/4 v2, 0x3

    .line 28
    new-array v2, v2, [Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    aput-object p1, v2, v3

    .line 32
    .line 33
    iget p1, p0, Lwee;->i:F

    .line 34
    .line 35
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    aput-object p1, v2, v1

    .line 40
    .line 41
    iget p0, p0, Lwee;->j:F

    .line 42
    .line 43
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    const/4 p1, 0x2

    .line 48
    aput-object p0, v2, p1

    .line 49
    .line 50
    const-string p0, "The stepSize(%s) must be 0, or a factor of the valueFrom(%s)-valueTo(%s) range"

    .line 51
    .line 52
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0
.end method

.method public final i(F)V
    .locals 2

    .line 1
    iget v0, p0, Lwee;->bc:F

    .line 2
    .line 3
    cmpl-float v0, p1, v0

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Lwee;->bc:F

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    :goto_0
    iget-object v0, p0, Lwee;->ba:Ljava/util/List;

    .line 11
    .line 12
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-ge p1, v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lwcw;

    .line 23
    .line 24
    iget v1, p0, Lwee;->bc:F

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lwcw;->J(F)V

    .line 27
    .line 28
    .line 29
    add-int/lit8 p1, p1, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    return-void
.end method

.method public final j(I)V
    .locals 4

    .line 1
    iget v0, p0, Lwee;->ab:I

    .line 2
    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    iput p1, p0, Lwee;->ab:I

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    move v0, p1

    .line 9
    :goto_0
    iget-object v1, p0, Lwee;->ba:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-ge v0, v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lwcw;

    .line 22
    .line 23
    iget v2, p0, Lwee;->aa:I

    .line 24
    .line 25
    iget v3, p0, Lwee;->ab:I

    .line 26
    .line 27
    invoke-virtual {v1, p1, p1, v2, v3}, Lwcw;->setBounds(IIII)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v0, v0, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Lwee;->bb:Ljava/util/List;

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Landroid/graphics/drawable/Drawable;

    .line 50
    .line 51
    iget v2, p0, Lwee;->aa:I

    .line 52
    .line 53
    invoke-direct {p0, v2, v1}, Lwee;->R(ILandroid/graphics/drawable/Drawable;)V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_1
    invoke-direct {p0, p1}, Lwee;->ap(Z)V

    .line 58
    .line 59
    .line 60
    :cond_2
    return-void
.end method

.method public final k(F)V
    .locals 3

    .line 1
    iget v0, p0, Lwee;->bd:F

    .line 2
    .line 3
    cmpl-float v0, p1, v0

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iput p1, p0, Lwee;->bd:F

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    :goto_0
    iget-object v1, p0, Lwee;->ba:Ljava/util/List;

    .line 11
    .line 12
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-ge v0, v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lwcw;

    .line 23
    .line 24
    invoke-virtual {v1, p1}, Lwcw;->R(F)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v0, v0, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final l(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->ad:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->ad:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final m(I)V
    .locals 2

    .line 1
    iget v0, p0, Lwee;->aa:I

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    iput p1, p0, Lwee;->aa:I

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :goto_0
    iget-object v1, p0, Lwee;->bb:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-ge v0, v1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Lwee;->bb:Ljava/util/List;

    .line 17
    .line 18
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Landroid/graphics/drawable/Drawable;

    .line 23
    .line 24
    invoke-direct {p0, p1, v1}, Lwee;->R(ILandroid/graphics/drawable/Drawable;)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v0, v0, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v0, -0x1

    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-direct {p0, p1, v0, v1}, Lwee;->ae(IILjava/lang/Integer;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final n(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->aJ:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->aJ:I

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->z:Landroid/graphics/Paint;

    .line 8
    .line 9
    shl-int/lit8 p1, p1, 0x1

    .line 10
    .line 11
    int-to-float p1, p1

    .line 12
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 13
    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    invoke-direct {p0, p1}, Lwee;->ap(Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final o(Landroid/content/res/ColorStateList;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwee;->aP:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lwee;->aP:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    iget-object v0, p0, Lwee;->z:Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-direct {p0, p1}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 2

    .line 1
    invoke-super {p0}, Landroid/view/View;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lwee;->isShown()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    iput-boolean v0, p0, Lwee;->bj:Z

    .line 9
    .line 10
    invoke-virtual {p0}, Lwee;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Lwee;->bh:Landroid/view/ViewTreeObserver$OnScrollChangedListener;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->addOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Lwee;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v1, p0, Lwee;->bi:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lwgg;

    .line 45
    .line 46
    invoke-direct {p0, v1}, Lwee;->S(Lwgg;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 2

    .line 1
    iget-object v0, p0, Lwee;->C:Lwea;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lwee;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lwee;->E:Z

    .line 10
    .line 11
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lwgg;

    .line 28
    .line 29
    invoke-direct {p0, v1}, Lwee;->U(Lwgg;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-virtual {p0}, Lwee;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v1, p0, Lwee;->bh:Landroid/view/ViewTreeObserver$OnScrollChangedListener;

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p0}, Lwee;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object v1, p0, Lwee;->bi:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 49
    .line 50
    .line 51
    invoke-super {p0}, Landroid/view/View;->onDetachedFromWindow()V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method protected final onDraw(Landroid/graphics/Canvas;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lwee;->aN:Z

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-direct {v0}, Lwee;->aq()V

    .line 8
    .line 9
    .line 10
    invoke-direct {v0}, Lwee;->ai()V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-super/range {p0 .. p1}, Landroid/view/View;->onDraw(Landroid/graphics/Canvas;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {v0}, Lwee;->K()I

    .line 17
    .line 18
    .line 19
    move-result v9

    .line 20
    iget v10, v0, Lwee;->aL:I

    .line 21
    .line 22
    invoke-direct {v0}, Lwee;->aA()[F

    .line 23
    .line 24
    .line 25
    move-result-object v11

    .line 26
    int-to-float v12, v9

    .line 27
    iget v1, v0, Lwee;->V:I

    .line 28
    .line 29
    int-to-float v1, v1

    .line 30
    iget-boolean v2, v0, Lwee;->ak:Z

    .line 31
    .line 32
    const/high16 v13, 0x3f000000    # 0.5f

    .line 33
    .line 34
    const/4 v14, 0x0

    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    aget v2, v11, v14

    .line 38
    .line 39
    cmpl-float v2, v2, v13

    .line 40
    .line 41
    if-nez v2, :cond_1

    .line 42
    .line 43
    iget v2, v0, Lwee;->ad:I

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    invoke-virtual {v0}, Lwee;->B()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-nez v2, :cond_2

    .line 51
    .line 52
    invoke-virtual {v0}, Lwee;->C()Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-nez v2, :cond_2

    .line 57
    .line 58
    move v2, v14

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 61
    .line 62
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    add-int/lit8 v2, v2, -0x1

    .line 67
    .line 68
    :goto_0
    invoke-direct {v0, v2}, Lwee;->J(I)I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    :goto_1
    move v8, v2

    .line 73
    const/high16 v15, 0x40000000    # 2.0f

    .line 74
    .line 75
    div-float/2addr v1, v15

    .line 76
    add-float v4, v12, v1

    .line 77
    .line 78
    sub-float v3, v12, v1

    .line 79
    .line 80
    iget v1, v0, Lwee;->W:I

    .line 81
    .line 82
    invoke-virtual {v0}, Lwee;->a()I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    sub-int v2, v1, v2

    .line 87
    .line 88
    int-to-float v1, v1

    .line 89
    aget v5, v11, v14

    .line 90
    .line 91
    int-to-float v6, v10

    .line 92
    mul-float/2addr v5, v6

    .line 93
    move v7, v6

    .line 94
    iget-object v6, v0, Lwee;->aT:Landroid/graphics/RectF;

    .line 95
    .line 96
    add-float/2addr v1, v5

    .line 97
    int-to-float v5, v8

    .line 98
    int-to-float v2, v2

    .line 99
    sub-float/2addr v1, v5

    .line 100
    move v5, v7

    .line 101
    const/4 v7, 0x2

    .line 102
    move/from16 v16, v2

    .line 103
    .line 104
    move v2, v1

    .line 105
    move/from16 v1, v16

    .line 106
    .line 107
    move/from16 v16, v5

    .line 108
    .line 109
    move-object/from16 v5, p1

    .line 110
    .line 111
    invoke-direct/range {v0 .. v8}, Lwee;->aB(FFFFLandroid/graphics/Canvas;Landroid/graphics/RectF;II)V

    .line 112
    .line 113
    .line 114
    iget-boolean v1, v0, Lwee;->ak:Z

    .line 115
    .line 116
    const/4 v2, 0x1

    .line 117
    if-eqz v1, :cond_3

    .line 118
    .line 119
    aget v1, v11, v2

    .line 120
    .line 121
    cmpl-float v1, v1, v13

    .line 122
    .line 123
    if-nez v1, :cond_3

    .line 124
    .line 125
    iget v1, v0, Lwee;->ad:I

    .line 126
    .line 127
    goto :goto_3

    .line 128
    :cond_3
    invoke-virtual {v0}, Lwee;->B()Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-nez v1, :cond_4

    .line 133
    .line 134
    invoke-virtual {v0}, Lwee;->C()Z

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-nez v1, :cond_4

    .line 139
    .line 140
    iget-object v1, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 141
    .line 142
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 143
    .line 144
    .line 145
    move-result v1

    .line 146
    add-int/lit8 v1, v1, -0x1

    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_4
    move v1, v14

    .line 150
    :goto_2
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    :goto_3
    move v8, v1

    .line 155
    iget v1, v0, Lwee;->W:I

    .line 156
    .line 157
    int-to-float v5, v1

    .line 158
    aget v7, v11, v2

    .line 159
    .line 160
    mul-float v7, v7, v16

    .line 161
    .line 162
    add-int/2addr v1, v10

    .line 163
    invoke-virtual {v0}, Lwee;->a()I

    .line 164
    .line 165
    .line 166
    move-result v10

    .line 167
    add-int/2addr v1, v10

    .line 168
    move-object v10, v6

    .line 169
    iget-object v6, v0, Lwee;->aU:Landroid/graphics/RectF;

    .line 170
    .line 171
    add-float/2addr v5, v7

    .line 172
    int-to-float v7, v8

    .line 173
    add-float/2addr v5, v7

    .line 174
    int-to-float v1, v1

    .line 175
    const/4 v7, 0x3

    .line 176
    move v11, v2

    .line 177
    move v2, v1

    .line 178
    move v1, v5

    .line 179
    move-object/from16 v5, p1

    .line 180
    .line 181
    invoke-direct/range {v0 .. v8}, Lwee;->aB(FFFFLandroid/graphics/Canvas;Landroid/graphics/RectF;II)V

    .line 182
    .line 183
    .line 184
    iget v1, v0, Lwee;->aL:I

    .line 185
    .line 186
    invoke-direct {v0}, Lwee;->aA()[F

    .line 187
    .line 188
    .line 189
    move-result-object v7

    .line 190
    iget v2, v0, Lwee;->W:I

    .line 191
    .line 192
    int-to-float v2, v2

    .line 193
    aget v3, v7, v11

    .line 194
    .line 195
    int-to-float v1, v1

    .line 196
    mul-float/2addr v3, v1

    .line 197
    aget v4, v7, v14

    .line 198
    .line 199
    mul-float/2addr v4, v1

    .line 200
    add-float/2addr v4, v2

    .line 201
    add-float/2addr v2, v3

    .line 202
    cmpl-float v1, v4, v2

    .line 203
    .line 204
    const/4 v8, 0x2

    .line 205
    if-ltz v1, :cond_5

    .line 206
    .line 207
    iget-object v1, v0, Lwee;->aS:Landroid/graphics/RectF;

    .line 208
    .line 209
    invoke-virtual {v1}, Landroid/graphics/RectF;->setEmpty()V

    .line 210
    .line 211
    .line 212
    goto/16 :goto_d

    .line 213
    .line 214
    :cond_5
    iget-object v1, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 215
    .line 216
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 217
    .line 218
    .line 219
    move-result v1

    .line 220
    const/4 v3, 0x4

    .line 221
    if-ne v1, v11, :cond_6

    .line 222
    .line 223
    iget-boolean v1, v0, Lwee;->ak:Z

    .line 224
    .line 225
    if-nez v1, :cond_6

    .line 226
    .line 227
    invoke-virtual {v0}, Lwee;->B()Z

    .line 228
    .line 229
    .line 230
    move-result v1

    .line 231
    const/4 v3, 0x3

    .line 232
    if-nez v1, :cond_6

    .line 233
    .line 234
    invoke-virtual {v0}, Lwee;->C()Z

    .line 235
    .line 236
    .line 237
    move-result v1

    .line 238
    if-nez v1, :cond_6

    .line 239
    .line 240
    move v5, v8

    .line 241
    goto :goto_4

    .line 242
    :cond_6
    move v5, v3

    .line 243
    :goto_4
    move v1, v14

    .line 244
    :goto_5
    iget-object v3, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 245
    .line 246
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 247
    .line 248
    .line 249
    move-result v3

    .line 250
    if-ge v1, v3, :cond_10

    .line 251
    .line 252
    iget-object v3, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 253
    .line 254
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 255
    .line 256
    .line 257
    move-result v3

    .line 258
    if-le v3, v11, :cond_9

    .line 259
    .line 260
    if-lez v1, :cond_7

    .line 261
    .line 262
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 263
    .line 264
    add-int/lit8 v3, v1, -0x1

    .line 265
    .line 266
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v2

    .line 270
    check-cast v2, Ljava/lang/Float;

    .line 271
    .line 272
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 273
    .line 274
    .line 275
    move-result v2

    .line 276
    invoke-direct {v0, v2}, Lwee;->I(F)F

    .line 277
    .line 278
    .line 279
    move-result v2

    .line 280
    goto :goto_6

    .line 281
    :cond_7
    move v2, v4

    .line 282
    :goto_6
    iget-object v3, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 283
    .line 284
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    check-cast v3, Ljava/lang/Float;

    .line 289
    .line 290
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    invoke-direct {v0, v3}, Lwee;->I(F)F

    .line 295
    .line 296
    .line 297
    move-result v3

    .line 298
    invoke-virtual {v0}, Lwee;->B()Z

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    if-nez v4, :cond_8

    .line 303
    .line 304
    invoke-virtual {v0}, Lwee;->C()Z

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    if-nez v4, :cond_8

    .line 309
    .line 310
    move v4, v2

    .line 311
    move v2, v3

    .line 312
    goto :goto_7

    .line 313
    :cond_8
    move v4, v3

    .line 314
    :cond_9
    :goto_7
    invoke-virtual {v0}, Lwee;->a()I

    .line 315
    .line 316
    .line 317
    move-result v3

    .line 318
    move/from16 v16, v13

    .line 319
    .line 320
    add-int/lit8 v13, v5, -0x1

    .line 321
    .line 322
    if-eq v13, v11, :cond_e

    .line 323
    .line 324
    if-eq v13, v8, :cond_d

    .line 325
    .line 326
    if-lez v1, :cond_a

    .line 327
    .line 328
    add-int/lit8 v13, v1, -0x1

    .line 329
    .line 330
    invoke-direct {v0, v13}, Lwee;->J(I)I

    .line 331
    .line 332
    .line 333
    move-result v13

    .line 334
    int-to-float v13, v13

    .line 335
    add-float/2addr v4, v13

    .line 336
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 337
    .line 338
    .line 339
    move-result v13

    .line 340
    goto :goto_8

    .line 341
    :cond_a
    aget v13, v7, v11

    .line 342
    .line 343
    cmpl-float v13, v13, v16

    .line 344
    .line 345
    if-nez v13, :cond_b

    .line 346
    .line 347
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 348
    .line 349
    .line 350
    move-result v13

    .line 351
    int-to-float v13, v13

    .line 352
    add-float/2addr v4, v13

    .line 353
    goto :goto_9

    .line 354
    :cond_b
    aget v13, v7, v14

    .line 355
    .line 356
    cmpl-float v13, v13, v16

    .line 357
    .line 358
    if-nez v13, :cond_c

    .line 359
    .line 360
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 361
    .line 362
    .line 363
    move-result v13

    .line 364
    :goto_8
    int-to-float v13, v13

    .line 365
    sub-float/2addr v2, v13

    .line 366
    :cond_c
    :goto_9
    move v13, v2

    .line 367
    move/from16 v17, v15

    .line 368
    .line 369
    goto :goto_b

    .line 370
    :cond_d
    int-to-float v13, v3

    .line 371
    move/from16 v17, v15

    .line 372
    .line 373
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 374
    .line 375
    .line 376
    move-result v15

    .line 377
    int-to-float v15, v15

    .line 378
    add-float/2addr v4, v15

    .line 379
    add-float/2addr v2, v13

    .line 380
    goto :goto_a

    .line 381
    :cond_e
    move/from16 v17, v15

    .line 382
    .line 383
    int-to-float v13, v3

    .line 384
    sub-float/2addr v4, v13

    .line 385
    invoke-direct {v0, v1}, Lwee;->J(I)I

    .line 386
    .line 387
    .line 388
    move-result v13

    .line 389
    int-to-float v13, v13

    .line 390
    sub-float/2addr v2, v13

    .line 391
    :goto_a
    move v13, v2

    .line 392
    :goto_b
    move v15, v4

    .line 393
    cmpl-float v2, v15, v13

    .line 394
    .line 395
    iget-object v4, v0, Lwee;->aS:Landroid/graphics/RectF;

    .line 396
    .line 397
    if-ltz v2, :cond_f

    .line 398
    .line 399
    invoke-virtual {v4}, Landroid/graphics/RectF;->setEmpty()V

    .line 400
    .line 401
    .line 402
    move v8, v1

    .line 403
    goto :goto_c

    .line 404
    :cond_f
    int-to-float v2, v3

    .line 405
    iget v3, v0, Lwee;->V:I

    .line 406
    .line 407
    int-to-float v3, v3

    .line 408
    div-float v3, v3, v17

    .line 409
    .line 410
    add-float v8, v12, v3

    .line 411
    .line 412
    sub-float v3, v12, v3

    .line 413
    .line 414
    invoke-virtual {v4, v15, v3, v13, v8}, Landroid/graphics/RectF;->set(FFFF)V

    .line 415
    .line 416
    .line 417
    move-object v3, v4

    .line 418
    move v4, v2

    .line 419
    iget-object v2, v0, Lwee;->v:Landroid/graphics/Paint;

    .line 420
    .line 421
    move v8, v1

    .line 422
    move-object/from16 v1, p1

    .line 423
    .line 424
    invoke-direct/range {v0 .. v5}, Lwee;->aC(Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/RectF;FI)V

    .line 425
    .line 426
    .line 427
    :goto_c
    add-int/lit8 v2, v8, 0x1

    .line 428
    .line 429
    move v1, v2

    .line 430
    move v2, v13

    .line 431
    move v4, v15

    .line 432
    move/from16 v13, v16

    .line 433
    .line 434
    move/from16 v15, v17

    .line 435
    .line 436
    const/4 v8, 0x2

    .line 437
    goto/16 :goto_5

    .line 438
    .line 439
    :cond_10
    :goto_d
    move-object/from16 v1, p1

    .line 440
    .line 441
    move/from16 v17, v15

    .line 442
    .line 443
    invoke-virtual {v0}, Lwee;->B()Z

    .line 444
    .line 445
    .line 446
    move-result v2

    .line 447
    if-nez v2, :cond_11

    .line 448
    .line 449
    invoke-virtual {v0}, Lwee;->C()Z

    .line 450
    .line 451
    .line 452
    move-result v2

    .line 453
    if-nez v2, :cond_11

    .line 454
    .line 455
    iget-object v2, v0, Lwee;->aS:Landroid/graphics/RectF;

    .line 456
    .line 457
    invoke-direct {v0, v1, v2, v6}, Lwee;->Y(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/RectF;)V

    .line 458
    .line 459
    .line 460
    goto :goto_e

    .line 461
    :cond_11
    iget-object v2, v0, Lwee;->aS:Landroid/graphics/RectF;

    .line 462
    .line 463
    invoke-direct {v0, v1, v2, v10}, Lwee;->Y(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/RectF;)V

    .line 464
    .line 465
    .line 466
    :goto_e
    iget-object v2, v0, Lwee;->aH:[F

    .line 467
    .line 468
    if-eqz v2, :cond_14

    .line 469
    .line 470
    array-length v2, v2

    .line 471
    if-eqz v2, :cond_14

    .line 472
    .line 473
    invoke-direct {v0}, Lwee;->aA()[F

    .line 474
    .line 475
    .line 476
    move-result-object v2

    .line 477
    aget v3, v2, v14

    .line 478
    .line 479
    iget-object v4, v0, Lwee;->aH:[F

    .line 480
    .line 481
    array-length v4, v4

    .line 482
    int-to-float v4, v4

    .line 483
    div-float v4, v4, v17

    .line 484
    .line 485
    const/high16 v5, -0x40800000    # -1.0f

    .line 486
    .line 487
    add-float/2addr v4, v5

    .line 488
    mul-float/2addr v3, v4

    .line 489
    float-to-double v3, v3

    .line 490
    invoke-static {v3, v4}, Ljava/lang/Math;->ceil(D)D

    .line 491
    .line 492
    .line 493
    move-result-wide v3

    .line 494
    double-to-int v3, v3

    .line 495
    aget v2, v2, v11

    .line 496
    .line 497
    iget-object v4, v0, Lwee;->aH:[F

    .line 498
    .line 499
    array-length v4, v4

    .line 500
    int-to-float v4, v4

    .line 501
    div-float v4, v4, v17

    .line 502
    .line 503
    add-float/2addr v4, v5

    .line 504
    mul-float/2addr v2, v4

    .line 505
    float-to-double v4, v2

    .line 506
    invoke-static {v4, v5}, Ljava/lang/Math;->floor(D)D

    .line 507
    .line 508
    .line 509
    move-result-wide v4

    .line 510
    double-to-int v2, v4

    .line 511
    if-lez v3, :cond_12

    .line 512
    .line 513
    iget-object v4, v0, Lwee;->y:Landroid/graphics/Paint;

    .line 514
    .line 515
    shl-int/lit8 v5, v3, 0x1

    .line 516
    .line 517
    invoke-direct {v0, v14, v5, v1, v4}, Lwee;->X(IILandroid/graphics/Canvas;Landroid/graphics/Paint;)V

    .line 518
    .line 519
    .line 520
    :cond_12
    if-gt v3, v2, :cond_13

    .line 521
    .line 522
    add-int/lit8 v4, v2, 0x1

    .line 523
    .line 524
    iget-object v5, v0, Lwee;->z:Landroid/graphics/Paint;

    .line 525
    .line 526
    shl-int/2addr v3, v11

    .line 527
    shl-int/2addr v4, v11

    .line 528
    invoke-direct {v0, v3, v4, v1, v5}, Lwee;->X(IILandroid/graphics/Canvas;Landroid/graphics/Paint;)V

    .line 529
    .line 530
    .line 531
    :cond_13
    add-int/2addr v2, v11

    .line 532
    iget-object v3, v0, Lwee;->aH:[F

    .line 533
    .line 534
    array-length v3, v3

    .line 535
    shl-int/2addr v2, v11

    .line 536
    if-ge v2, v3, :cond_14

    .line 537
    .line 538
    iget-object v4, v0, Lwee;->y:Landroid/graphics/Paint;

    .line 539
    .line 540
    invoke-direct {v0, v2, v3, v1, v4}, Lwee;->X(IILandroid/graphics/Canvas;Landroid/graphics/Paint;)V

    .line 541
    .line 542
    .line 543
    :cond_14
    iget v2, v0, Lwee;->ah:I

    .line 544
    .line 545
    if-lez v2, :cond_17

    .line 546
    .line 547
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 548
    .line 549
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 550
    .line 551
    .line 552
    move-result v2

    .line 553
    if-nez v2, :cond_17

    .line 554
    .line 555
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 556
    .line 557
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 558
    .line 559
    .line 560
    move-result v3

    .line 561
    add-int/lit8 v3, v3, -0x1

    .line 562
    .line 563
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    move-result-object v2

    .line 567
    check-cast v2, Ljava/lang/Float;

    .line 568
    .line 569
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 570
    .line 571
    .line 572
    move-result v2

    .line 573
    iget v3, v0, Lwee;->j:F

    .line 574
    .line 575
    cmpg-float v2, v2, v3

    .line 576
    .line 577
    if-gez v2, :cond_15

    .line 578
    .line 579
    invoke-direct {v0, v3}, Lwee;->I(F)F

    .line 580
    .line 581
    .line 582
    move-result v2

    .line 583
    invoke-direct {v0, v1, v2, v12}, Lwee;->V(Landroid/graphics/Canvas;FF)V

    .line 584
    .line 585
    .line 586
    :cond_15
    iget-boolean v2, v0, Lwee;->ak:Z

    .line 587
    .line 588
    if-nez v2, :cond_16

    .line 589
    .line 590
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 591
    .line 592
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 593
    .line 594
    .line 595
    move-result v2

    .line 596
    if-le v2, v11, :cond_17

    .line 597
    .line 598
    iget-object v2, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 599
    .line 600
    invoke-virtual {v2, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v2

    .line 604
    check-cast v2, Ljava/lang/Float;

    .line 605
    .line 606
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 607
    .line 608
    .line 609
    move-result v2

    .line 610
    iget v3, v0, Lwee;->i:F

    .line 611
    .line 612
    cmpl-float v2, v2, v3

    .line 613
    .line 614
    if-lez v2, :cond_17

    .line 615
    .line 616
    :cond_16
    iget v2, v0, Lwee;->i:F

    .line 617
    .line 618
    invoke-direct {v0, v2}, Lwee;->I(F)F

    .line 619
    .line 620
    .line 621
    move-result v2

    .line 622
    invoke-direct {v0, v1, v2, v12}, Lwee;->V(Landroid/graphics/Canvas;FF)V

    .line 623
    .line 624
    .line 625
    :cond_17
    iget-boolean v2, v0, Lwee;->aD:Z

    .line 626
    .line 627
    if-nez v2, :cond_18

    .line 628
    .line 629
    invoke-virtual {v0}, Lwee;->isFocused()Z

    .line 630
    .line 631
    .line 632
    move-result v2

    .line 633
    if-eqz v2, :cond_1b

    .line 634
    .line 635
    :cond_18
    invoke-virtual {v0}, Lwee;->isEnabled()Z

    .line 636
    .line 637
    .line 638
    move-result v2

    .line 639
    if-eqz v2, :cond_1b

    .line 640
    .line 641
    iget v2, v0, Lwee;->aL:I

    .line 642
    .line 643
    invoke-direct {v0}, Lwee;->ax()Z

    .line 644
    .line 645
    .line 646
    move-result v3

    .line 647
    if-eqz v3, :cond_1b

    .line 648
    .line 649
    iget v3, v0, Lwee;->W:I

    .line 650
    .line 651
    int-to-float v3, v3

    .line 652
    iget-object v4, v0, Lwee;->aE:Ljava/util/ArrayList;

    .line 653
    .line 654
    iget v5, v0, Lwee;->aF:I

    .line 655
    .line 656
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 657
    .line 658
    .line 659
    move-result-object v4

    .line 660
    check-cast v4, Ljava/lang/Float;

    .line 661
    .line 662
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 663
    .line 664
    .line 665
    move-result v4

    .line 666
    invoke-direct {v0, v4}, Lwee;->H(F)F

    .line 667
    .line 668
    .line 669
    move-result v4

    .line 670
    int-to-float v2, v2

    .line 671
    mul-float/2addr v4, v2

    .line 672
    add-float/2addr v3, v4

    .line 673
    const/4 v2, 0x2

    .line 674
    new-array v6, v2, [F

    .line 675
    .line 676
    aput v3, v6, v14

    .line 677
    .line 678
    aput v12, v6, v11

    .line 679
    .line 680
    invoke-virtual {v0}, Lwee;->C()Z

    .line 681
    .line 682
    .line 683
    move-result v2

    .line 684
    if-eqz v2, :cond_19

    .line 685
    .line 686
    iget-object v2, v0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 687
    .line 688
    invoke-virtual {v2, v6}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 689
    .line 690
    .line 691
    :cond_19
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 692
    .line 693
    const/16 v3, 0x1c

    .line 694
    .line 695
    if-ge v2, v3, :cond_1a

    .line 696
    .line 697
    aget v2, v6, v14

    .line 698
    .line 699
    iget v3, v0, Lwee;->ac:I

    .line 700
    .line 701
    int-to-float v3, v3

    .line 702
    sub-float v1, v2, v3

    .line 703
    .line 704
    aget v4, v6, v11

    .line 705
    .line 706
    move v5, v2

    .line 707
    sub-float v2, v4, v3

    .line 708
    .line 709
    add-float/2addr v5, v3

    .line 710
    add-float/2addr v4, v3

    .line 711
    move v3, v5

    .line 712
    sget-object v5, Landroid/graphics/Region$Op;->UNION:Landroid/graphics/Region$Op;

    .line 713
    .line 714
    move-object v7, v0

    .line 715
    move-object/from16 v0, p1

    .line 716
    .line 717
    invoke-virtual/range {v0 .. v5}, Landroid/graphics/Canvas;->clipRect(FFFFLandroid/graphics/Region$Op;)Z

    .line 718
    .line 719
    .line 720
    move-object v1, v0

    .line 721
    goto :goto_f

    .line 722
    :cond_1a
    move-object v7, v0

    .line 723
    :goto_f
    aget v0, v6, v14

    .line 724
    .line 725
    aget v2, v6, v11

    .line 726
    .line 727
    iget v3, v7, Lwee;->ac:I

    .line 728
    .line 729
    int-to-float v3, v3

    .line 730
    iget-object v4, v7, Lwee;->x:Landroid/graphics/Paint;

    .line 731
    .line 732
    invoke-virtual {v1, v0, v2, v3, v4}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 733
    .line 734
    .line 735
    goto :goto_10

    .line 736
    :cond_1b
    move-object v7, v0

    .line 737
    :goto_10
    invoke-virtual {v7}, Lwee;->A()V

    .line 738
    .line 739
    .line 740
    iget v2, v7, Lwee;->aL:I

    .line 741
    .line 742
    :goto_11
    iget-object v0, v7, Lwee;->aE:Ljava/util/ArrayList;

    .line 743
    .line 744
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 745
    .line 746
    .line 747
    move-result v0

    .line 748
    if-ge v14, v0, :cond_1e

    .line 749
    .line 750
    iget-object v0, v7, Lwee;->aE:Ljava/util/ArrayList;

    .line 751
    .line 752
    invoke-virtual {v0, v14}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 753
    .line 754
    .line 755
    move-result-object v0

    .line 756
    check-cast v0, Ljava/lang/Float;

    .line 757
    .line 758
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 759
    .line 760
    .line 761
    move-result v4

    .line 762
    iget-object v0, v7, Lwee;->bb:Ljava/util/List;

    .line 763
    .line 764
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 765
    .line 766
    .line 767
    move-result v0

    .line 768
    if-ge v14, v0, :cond_1c

    .line 769
    .line 770
    iget-object v0, v7, Lwee;->bb:Ljava/util/List;

    .line 771
    .line 772
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    move-object v5, v0

    .line 777
    check-cast v5, Landroid/graphics/drawable/Drawable;

    .line 778
    .line 779
    move-object v0, v7

    .line 780
    move v3, v9

    .line 781
    invoke-direct/range {v0 .. v5}, Lwee;->W(Landroid/graphics/Canvas;IIFLandroid/graphics/drawable/Drawable;)V

    .line 782
    .line 783
    .line 784
    goto :goto_12

    .line 785
    :cond_1c
    move-object v0, v7

    .line 786
    move v3, v9

    .line 787
    invoke-virtual {v0}, Lwee;->isEnabled()Z

    .line 788
    .line 789
    .line 790
    move-result v5

    .line 791
    if-nez v5, :cond_1d

    .line 792
    .line 793
    iget v5, v0, Lwee;->W:I

    .line 794
    .line 795
    int-to-float v5, v5

    .line 796
    invoke-direct {v0, v4}, Lwee;->H(F)F

    .line 797
    .line 798
    .line 799
    move-result v6

    .line 800
    int-to-float v7, v2

    .line 801
    mul-float/2addr v6, v7

    .line 802
    iget v7, v0, Lwee;->aa:I

    .line 803
    .line 804
    const/16 v18, 0x2

    .line 805
    .line 806
    div-int/lit8 v7, v7, 0x2

    .line 807
    .line 808
    iget-object v8, v0, Lwee;->w:Landroid/graphics/Paint;

    .line 809
    .line 810
    int-to-float v7, v7

    .line 811
    add-float/2addr v5, v6

    .line 812
    invoke-virtual {v1, v5, v12, v7, v8}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 813
    .line 814
    .line 815
    :cond_1d
    iget-object v5, v0, Lwee;->ba:Ljava/util/List;

    .line 816
    .line 817
    invoke-interface {v5, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 818
    .line 819
    .line 820
    move-result-object v5

    .line 821
    check-cast v5, Landroid/graphics/drawable/Drawable;

    .line 822
    .line 823
    invoke-direct/range {v0 .. v5}, Lwee;->W(Landroid/graphics/Canvas;IIFLandroid/graphics/drawable/Drawable;)V

    .line 824
    .line 825
    .line 826
    :goto_12
    add-int/lit8 v14, v14, 0x1

    .line 827
    .line 828
    move-object/from16 v7, p0

    .line 829
    .line 830
    move-object/from16 v1, p1

    .line 831
    .line 832
    move v9, v3

    .line 833
    goto :goto_11

    .line 834
    :cond_1e
    return-void
.end method

.method protected final onFocusChanged(ZILandroid/graphics/Rect;)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2, p3}, Landroid/view/View;->onFocusChanged(ZILandroid/graphics/Rect;)V

    .line 2
    .line 3
    .line 4
    const/4 p3, -0x1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Lwee;->ad()V

    .line 8
    .line 9
    .line 10
    iput p3, p0, Lwee;->k:I

    .line 11
    .line 12
    iget-object p1, p0, Lwee;->c:Lweb;

    .line 13
    .line 14
    iget p0, p0, Lwee;->aF:I

    .line 15
    .line 16
    invoke-virtual {p1, p0}, Lbsa;->u(I)Z

    .line 17
    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    iget p1, p0, Lwee;->k:I

    .line 21
    .line 22
    if-ne p1, p3, :cond_5

    .line 23
    .line 24
    const/4 p1, 0x1

    .line 25
    const p3, 0x7fffffff

    .line 26
    .line 27
    .line 28
    if-eq p2, p1, :cond_3

    .line 29
    .line 30
    const/4 p1, 0x2

    .line 31
    const/high16 v0, -0x80000000

    .line 32
    .line 33
    if-eq p2, p1, :cond_2

    .line 34
    .line 35
    const/16 p1, 0x11

    .line 36
    .line 37
    if-eq p2, p1, :cond_1

    .line 38
    .line 39
    const/16 p1, 0x42

    .line 40
    .line 41
    if-ne p2, p1, :cond_4

    .line 42
    .line 43
    invoke-direct {p0, v0}, Lwee;->aE(I)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    invoke-direct {p0, p3}, Lwee;->aE(I)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    invoke-direct {p0, v0}, Lwee;->av(I)Z

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_3
    invoke-direct {p0, p3}, Lwee;->av(I)Z

    .line 56
    .line 57
    .line 58
    :cond_4
    :goto_0
    iget p1, p0, Lwee;->aF:I

    .line 59
    .line 60
    iput p1, p0, Lwee;->k:I

    .line 61
    .line 62
    :cond_5
    invoke-direct {p0}, Lwee;->ad()V

    .line 63
    .line 64
    .line 65
    invoke-direct {p0}, Lwee;->ah()V

    .line 66
    .line 67
    .line 68
    iget-object p1, p0, Lwee;->c:Lweb;

    .line 69
    .line 70
    iget p0, p0, Lwee;->aF:I

    .line 71
    .line 72
    invoke-virtual {p1, p0}, Lbsa;->x(I)Z

    .line 73
    .line 74
    .line 75
    :goto_1
    return-void
.end method

.method public final onInitializeAccessibilityNodeInfo(Landroid/view/accessibility/AccessibilityNodeInfo;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/View;->onInitializeAccessibilityNodeInfo(Landroid/view/accessibility/AccessibilityNodeInfo;)V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    invoke-virtual {p1, p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->setVisibleToUser(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final onKeyDown(ILandroid/view/KeyEvent;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lwee;->isEnabled()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-super {p0, p1, p2}, Landroid/view/View;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0

    .line 12
    :cond_0
    iget v0, p0, Lwee;->aF:I

    .line 13
    .line 14
    iput v0, p0, Lwee;->k:I

    .line 15
    .line 16
    iget-boolean v0, p0, Lwee;->aM:Z

    .line 17
    .line 18
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isLongPress()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    or-int/2addr v0, v1

    .line 23
    iput-boolean v0, p0, Lwee;->aM:Z

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Lwee;->E()F

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-direct {p0}, Lwee;->G()F

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    :goto_0
    const/16 v1, 0x15

    .line 37
    .line 38
    if-eq p1, v1, :cond_6

    .line 39
    .line 40
    const/16 v1, 0x16

    .line 41
    .line 42
    if-eq p1, v1, :cond_4

    .line 43
    .line 44
    const/16 v1, 0x45

    .line 45
    .line 46
    if-eq p1, v1, :cond_3

    .line 47
    .line 48
    const/16 v1, 0x46

    .line 49
    .line 50
    if-eq p1, v1, :cond_2

    .line 51
    .line 52
    const/16 v1, 0x51

    .line 53
    .line 54
    if-eq p1, v1, :cond_2

    .line 55
    .line 56
    const/4 v0, 0x0

    .line 57
    goto :goto_1

    .line 58
    :cond_2
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    goto :goto_1

    .line 63
    :cond_3
    neg-float v0, v0

    .line 64
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    goto :goto_1

    .line 69
    :cond_4
    invoke-virtual {p0}, Lwee;->B()Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-eqz v1, :cond_5

    .line 74
    .line 75
    neg-float v0, v0

    .line 76
    :cond_5
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    goto :goto_1

    .line 81
    :cond_6
    invoke-virtual {p0}, Lwee;->B()Z

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-nez v1, :cond_7

    .line 86
    .line 87
    neg-float v0, v0

    .line 88
    :cond_7
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    :goto_1
    const/4 v1, 0x1

    .line 93
    if-eqz v0, :cond_9

    .line 94
    .line 95
    iget-object p1, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 96
    .line 97
    iget p2, p0, Lwee;->k:I

    .line 98
    .line 99
    invoke-virtual {p1, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Ljava/lang/Float;

    .line 104
    .line 105
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 110
    .line 111
    .line 112
    move-result p2

    .line 113
    add-float/2addr p1, p2

    .line 114
    invoke-direct {p0, p1}, Lwee;->ay(F)Z

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    if-eqz p1, :cond_8

    .line 119
    .line 120
    invoke-virtual {p0}, Lwee;->z()V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 124
    .line 125
    .line 126
    :cond_8
    move p0, v1

    .line 127
    goto :goto_2

    .line 128
    :cond_9
    const/16 v0, 0x3d

    .line 129
    .line 130
    if-ne p1, v0, :cond_c

    .line 131
    .line 132
    invoke-direct {p0}, Lwee;->ad()V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p2}, Landroid/view/KeyEvent;->hasNoModifiers()Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    if-eqz p1, :cond_a

    .line 140
    .line 141
    invoke-direct {p0, v1}, Lwee;->av(I)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    goto :goto_2

    .line 146
    :cond_a
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    if-eqz p1, :cond_b

    .line 151
    .line 152
    const/4 p1, -0x1

    .line 153
    invoke-direct {p0, p1}, Lwee;->av(I)Z

    .line 154
    .line 155
    .line 156
    move-result p0

    .line 157
    goto :goto_2

    .line 158
    :cond_b
    const/4 p0, 0x0

    .line 159
    goto :goto_2

    .line 160
    :cond_c
    invoke-super {p0, p1, p2}, Landroid/view/View;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    :goto_2
    return p0
.end method

.method public final onKeyUp(ILandroid/view/KeyEvent;)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lwee;->aM:Z

    .line 3
    .line 4
    invoke-super {p0, p1, p2}, Landroid/view/View;->onKeyUp(ILandroid/view/KeyEvent;)Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    return p0
.end method

.method protected final onLayout(ZIIII)V
    .locals 1

    .line 1
    invoke-super/range {p0 .. p5}, Landroid/view/View;->onLayout(ZIIII)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lwee;->aB:Landroid/graphics/Rect;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p1, Landroid/graphics/Rect;->left:I

    .line 8
    .line 9
    iput v0, p1, Landroid/graphics/Rect;->top:I

    .line 10
    .line 11
    sub-int/2addr p4, p2

    .line 12
    iput p4, p1, Landroid/graphics/Rect;->right:I

    .line 13
    .line 14
    sub-int/2addr p5, p3

    .line 15
    iput p5, p1, Landroid/graphics/Rect;->bottom:I

    .line 16
    .line 17
    iget-object p2, p0, Lwee;->g:Ljava/util/List;

    .line 18
    .line 19
    invoke-interface {p2, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    if-nez p2, :cond_0

    .line 24
    .line 25
    iget-object p2, p0, Lwee;->g:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object p1, p0, Lwee;->g:Ljava/util/List;

    .line 31
    .line 32
    sget-object p2, Lboz;->a:[I

    .line 33
    .line 34
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 35
    .line 36
    const/16 p3, 0x1d

    .line 37
    .line 38
    if-lt p2, p3, :cond_1

    .line 39
    .line 40
    invoke-static {p0, p1}, Lbou;->f(Landroid/view/View;Ljava/util/List;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 3

    .line 1
    iget v0, p0, Lwee;->U:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Lwee;->aw()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lwgg;

    .line 20
    .line 21
    invoke-virtual {v0}, Lwgg;->getIntrinsicHeight()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    :cond_1
    iget v0, p0, Lwee;->T:I

    .line 26
    .line 27
    add-int/2addr v0, v2

    .line 28
    const/high16 v1, 0x40000000    # 2.0f

    .line 29
    .line 30
    invoke-static {v0, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    invoke-virtual {p0}, Lwee;->C()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_2

    .line 39
    .line 40
    invoke-super {p0, v0, p2}, Landroid/view/View;->onMeasure(II)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    invoke-super {p0, p1, v0}, Landroid/view/View;->onMeasure(II)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method protected final onRestoreInstanceState(Landroid/os/Parcelable;)V
    .locals 1

    .line 1
    check-cast p1, Lwed;

    .line 2
    .line 3
    invoke-virtual {p1}, Lwed;->getSuperState()Landroid/os/Parcelable;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-super {p0, v0}, Landroid/view/View;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    iget v0, p1, Lwed;->a:F

    .line 11
    .line 12
    iput v0, p0, Lwee;->i:F

    .line 13
    .line 14
    iget v0, p1, Lwed;->b:F

    .line 15
    .line 16
    iput v0, p0, Lwee;->j:F

    .line 17
    .line 18
    iget-object v0, p1, Lwed;->c:Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {p0, v0}, Lwee;->ag(Ljava/util/ArrayList;)V

    .line 21
    .line 22
    .line 23
    iget v0, p1, Lwed;->d:F

    .line 24
    .line 25
    iput v0, p0, Lwee;->l:F

    .line 26
    .line 27
    iget-boolean p1, p1, Lwed;->e:Z

    .line 28
    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Lwee;->requestFocus()Z

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method protected final onSaveInstanceState()Landroid/os/Parcelable;
    .locals 3

    .line 1
    invoke-super {p0}, Landroid/view/View;->onSaveInstanceState()Landroid/os/Parcelable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwed;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Landroid/view/View$BaseSavedState;-><init>(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    iget v0, p0, Lwee;->i:F

    .line 11
    .line 12
    iput v0, v1, Lwed;->a:F

    .line 13
    .line 14
    iget v0, p0, Lwee;->j:F

    .line 15
    .line 16
    iput v0, v1, Lwed;->b:F

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    iget-object v2, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, v1, Lwed;->c:Ljava/util/ArrayList;

    .line 26
    .line 27
    iget v0, p0, Lwee;->l:F

    .line 28
    .line 29
    iput v0, v1, Lwed;->d:F

    .line 30
    .line 31
    invoke-virtual {p0}, Lwee;->hasFocus()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    iput-boolean p0, v1, Lwed;->e:Z

    .line 36
    .line 37
    return-object v1
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    const/4 p3, 0x1

    .line 2
    invoke-virtual {p0}, Lwee;->C()Z

    .line 3
    .line 4
    .line 5
    move-result p4

    .line 6
    if-ne p3, p4, :cond_0

    .line 7
    .line 8
    move p1, p2

    .line 9
    :cond_0
    invoke-direct {p0, p1}, Lwee;->ao(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lwee;->z()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lwee;->isEnabled()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_f

    .line 7
    .line 8
    invoke-virtual {p0}, Lwee;->C()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    :goto_0
    invoke-virtual {p0}, Lwee;->C()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_1

    .line 28
    .line 29
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    :goto_1
    iget v3, p0, Lwee;->W:I

    .line 39
    .line 40
    int-to-float v3, v3

    .line 41
    sub-float v3, v0, v3

    .line 42
    .line 43
    iget v4, p0, Lwee;->aL:I

    .line 44
    .line 45
    int-to-float v4, v4

    .line 46
    div-float/2addr v3, v4

    .line 47
    iput v3, p0, Lwee;->bg:F

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    invoke-static {v4, v3}, Ljava/lang/Math;->max(FF)F

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    iput v3, p0, Lwee;->bg:F

    .line 55
    .line 56
    const/high16 v4, 0x3f800000    # 1.0f

    .line 57
    .line 58
    invoke-static {v4, v3}, Ljava/lang/Math;->min(FF)F

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    iput v3, p0, Lwee;->bg:F

    .line 63
    .line 64
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    const/4 v4, 0x1

    .line 69
    if-eqz v3, :cond_b

    .line 70
    .line 71
    const/4 v5, -0x1

    .line 72
    if-eq v3, v4, :cond_8

    .line 73
    .line 74
    const/4 v6, 0x2

    .line 75
    if-eq v3, v6, :cond_4

    .line 76
    .line 77
    const/4 v0, 0x3

    .line 78
    if-ne v3, v0, :cond_e

    .line 79
    .line 80
    iput-boolean v1, p0, Lwee;->aD:Z

    .line 81
    .line 82
    iget v0, p0, Lwee;->k:I

    .line 83
    .line 84
    if-eq v0, v5, :cond_3

    .line 85
    .line 86
    iget-object v0, p0, Lwee;->aC:Ljava/util/List;

    .line 87
    .line 88
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_3

    .line 93
    .line 94
    :goto_2
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 95
    .line 96
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    if-ge v1, v0, :cond_3

    .line 101
    .line 102
    iget v0, p0, Lwee;->k:I

    .line 103
    .line 104
    if-ne v1, v0, :cond_2

    .line 105
    .line 106
    iget-object v0, p0, Lwee;->aC:Ljava/util/List;

    .line 107
    .line 108
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Ljava/lang/Float;

    .line 113
    .line 114
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    invoke-virtual {p0, v1, v0}, Lwee;->D(IF)Z

    .line 119
    .line 120
    .line 121
    goto :goto_3

    .line 122
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_3
    :goto_3
    invoke-virtual {p0}, Lwee;->z()V

    .line 126
    .line 127
    .line 128
    invoke-direct {p0}, Lwee;->ad()V

    .line 129
    .line 130
    .line 131
    iput v5, p0, Lwee;->k:I

    .line 132
    .line 133
    invoke-direct {p0}, Lwee;->ac()V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 137
    .line 138
    .line 139
    goto/16 :goto_4

    .line 140
    .line 141
    :cond_4
    iget-boolean v3, p0, Lwee;->aD:Z

    .line 142
    .line 143
    if-nez v3, :cond_7

    .line 144
    .line 145
    invoke-virtual {p0}, Lwee;->C()Z

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-nez v3, :cond_5

    .line 150
    .line 151
    invoke-direct {p0, p1}, Lwee;->au(Landroid/view/MotionEvent;)Z

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    if-eqz v3, :cond_5

    .line 156
    .line 157
    iget v3, p0, Lwee;->ay:F

    .line 158
    .line 159
    sub-float/2addr v0, v3

    .line 160
    iget v3, p0, Lwee;->H:I

    .line 161
    .line 162
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    int-to-float v3, v3

    .line 167
    cmpg-float v0, v0, v3

    .line 168
    .line 169
    if-ltz v0, :cond_f

    .line 170
    .line 171
    :cond_5
    invoke-virtual {p0}, Lwee;->C()Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-eqz v0, :cond_6

    .line 176
    .line 177
    invoke-direct {p0, p1}, Lwee;->at(Landroid/view/MotionEvent;)Z

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    if-eqz v0, :cond_6

    .line 182
    .line 183
    iget v0, p0, Lwee;->az:F

    .line 184
    .line 185
    sub-float/2addr v2, v0

    .line 186
    iget v0, p0, Lwee;->H:I

    .line 187
    .line 188
    int-to-float v0, v0

    .line 189
    invoke-static {v2}, Ljava/lang/Math;->abs(F)F

    .line 190
    .line 191
    .line 192
    move-result v2

    .line 193
    const v3, 0x3f4ccccd    # 0.8f

    .line 194
    .line 195
    .line 196
    mul-float/2addr v0, v3

    .line 197
    cmpg-float v0, v2, v0

    .line 198
    .line 199
    if-ltz v0, :cond_f

    .line 200
    .line 201
    :cond_6
    invoke-virtual {p0}, Lwee;->getParent()Landroid/view/ViewParent;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    invoke-interface {v0, v4}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {p0}, Lwee;->F()V

    .line 209
    .line 210
    .line 211
    iput-boolean v4, p0, Lwee;->aD:Z

    .line 212
    .line 213
    invoke-direct {p0}, Lwee;->ah()V

    .line 214
    .line 215
    .line 216
    invoke-direct {p0}, Lwee;->ab()V

    .line 217
    .line 218
    .line 219
    :cond_7
    invoke-direct {p0}, Lwee;->aF()V

    .line 220
    .line 221
    .line 222
    invoke-virtual {p0}, Lwee;->z()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 226
    .line 227
    .line 228
    goto/16 :goto_4

    .line 229
    .line 230
    :cond_8
    iput-boolean v1, p0, Lwee;->aD:Z

    .line 231
    .line 232
    iget-object v0, p0, Lwee;->aA:Landroid/view/MotionEvent;

    .line 233
    .line 234
    if-eqz v0, :cond_9

    .line 235
    .line 236
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    if-nez v0, :cond_9

    .line 241
    .line 242
    iget-object v0, p0, Lwee;->aA:Landroid/view/MotionEvent;

    .line 243
    .line 244
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getX()F

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 249
    .line 250
    .line 251
    move-result v1

    .line 252
    sub-float/2addr v0, v1

    .line 253
    iget v1, p0, Lwee;->H:I

    .line 254
    .line 255
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 256
    .line 257
    .line 258
    move-result v0

    .line 259
    int-to-float v1, v1

    .line 260
    cmpg-float v0, v0, v1

    .line 261
    .line 262
    if-gtz v0, :cond_9

    .line 263
    .line 264
    iget-object v0, p0, Lwee;->aA:Landroid/view/MotionEvent;

    .line 265
    .line 266
    invoke-virtual {v0}, Landroid/view/MotionEvent;->getY()F

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 271
    .line 272
    .line 273
    move-result v2

    .line 274
    sub-float/2addr v0, v2

    .line 275
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    cmpg-float v0, v0, v1

    .line 280
    .line 281
    if-gtz v0, :cond_9

    .line 282
    .line 283
    invoke-virtual {p0}, Lwee;->F()V

    .line 284
    .line 285
    .line 286
    invoke-direct {p0}, Lwee;->ab()V

    .line 287
    .line 288
    .line 289
    :cond_9
    iget v0, p0, Lwee;->k:I

    .line 290
    .line 291
    if-eq v0, v5, :cond_a

    .line 292
    .line 293
    invoke-direct {p0}, Lwee;->aF()V

    .line 294
    .line 295
    .line 296
    invoke-virtual {p0}, Lwee;->z()V

    .line 297
    .line 298
    .line 299
    invoke-direct {p0}, Lwee;->ad()V

    .line 300
    .line 301
    .line 302
    iput v5, p0, Lwee;->k:I

    .line 303
    .line 304
    invoke-direct {p0}, Lwee;->ac()V

    .line 305
    .line 306
    .line 307
    :cond_a
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 308
    .line 309
    .line 310
    goto :goto_4

    .line 311
    :cond_b
    iput v0, p0, Lwee;->ay:F

    .line 312
    .line 313
    iput v2, p0, Lwee;->az:F

    .line 314
    .line 315
    iget-object v0, p0, Lwee;->aC:Ljava/util/List;

    .line 316
    .line 317
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 318
    .line 319
    .line 320
    invoke-virtual {p0}, Lwee;->d()Ljava/util/List;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    iput-object v0, p0, Lwee;->aC:Ljava/util/List;

    .line 325
    .line 326
    invoke-virtual {p0}, Lwee;->C()Z

    .line 327
    .line 328
    .line 329
    move-result v0

    .line 330
    if-nez v0, :cond_c

    .line 331
    .line 332
    invoke-direct {p0, p1}, Lwee;->au(Landroid/view/MotionEvent;)Z

    .line 333
    .line 334
    .line 335
    move-result v0

    .line 336
    if-nez v0, :cond_e

    .line 337
    .line 338
    :cond_c
    invoke-virtual {p0}, Lwee;->C()Z

    .line 339
    .line 340
    .line 341
    move-result v0

    .line 342
    if-eqz v0, :cond_d

    .line 343
    .line 344
    invoke-direct {p0, p1}, Lwee;->at(Landroid/view/MotionEvent;)Z

    .line 345
    .line 346
    .line 347
    move-result v0

    .line 348
    if-nez v0, :cond_e

    .line 349
    .line 350
    :cond_d
    invoke-virtual {p0}, Lwee;->getParent()Landroid/view/ViewParent;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    invoke-interface {v0, v4}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {p0}, Lwee;->F()V

    .line 358
    .line 359
    .line 360
    invoke-virtual {p0}, Lwee;->requestFocus()Z

    .line 361
    .line 362
    .line 363
    iput-boolean v4, p0, Lwee;->aD:Z

    .line 364
    .line 365
    invoke-direct {p0}, Lwee;->ah()V

    .line 366
    .line 367
    .line 368
    invoke-direct {p0}, Lwee;->ab()V

    .line 369
    .line 370
    .line 371
    invoke-direct {p0}, Lwee;->aF()V

    .line 372
    .line 373
    .line 374
    invoke-virtual {p0}, Lwee;->z()V

    .line 375
    .line 376
    .line 377
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 378
    .line 379
    .line 380
    :cond_e
    :goto_4
    iget-boolean v0, p0, Lwee;->aD:Z

    .line 381
    .line 382
    invoke-virtual {p0, v0}, Lwee;->setPressed(Z)V

    .line 383
    .line 384
    .line 385
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 386
    .line 387
    .line 388
    move-result-object p1

    .line 389
    iput-object p1, p0, Lwee;->aA:Landroid/view/MotionEvent;

    .line 390
    .line 391
    move v1, v4

    .line 392
    :cond_f
    return v1
.end method

.method public final onVisibilityAggregated(Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/View;->onVisibilityAggregated(Z)V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lwee;->bj:Z

    .line 5
    .line 6
    return-void
.end method

.method protected final onVisibilityChanged(Landroid/view/View;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Landroid/view/View;->onVisibilityChanged(Landroid/view/View;I)V

    .line 2
    .line 3
    .line 4
    if-eqz p2, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lwee;->b()Landroid/view/ViewOverlay;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lwee;->d:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    check-cast p2, Lwgg;

    .line 29
    .line 30
    invoke-virtual {p1, p2}, Landroid/view/ViewOverlay;->remove(Landroid/graphics/drawable/Drawable;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    return-void
.end method

.method public final p(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->aK:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->aK:I

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->y:Landroid/graphics/Paint;

    .line 8
    .line 9
    shl-int/lit8 p1, p1, 0x1

    .line 10
    .line 11
    int-to-float p1, p1

    .line 12
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 13
    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    invoke-direct {p0, p1}, Lwee;->ap(Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final q(Z)V
    .locals 1
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget v0, p0, Lwee;->aI:I

    .line 2
    .line 3
    invoke-static {p1}, Lwee;->aD(Z)I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eq v0, p1, :cond_0

    .line 8
    .line 9
    iput p1, p0, Lwee;->aI:I

    .line 10
    .line 11
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final r(Landroid/content/res/ColorStateList;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwee;->m:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lwee;->m:Landroid/content/res/ColorStateList;

    .line 10
    .line 11
    iget-object v0, p0, Lwee;->v:Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-direct {p0, p1}, Lwee;->L(Landroid/content/res/ColorStateList;)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setColor(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final s(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->V:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->V:I

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->u:Landroid/graphics/Paint;

    .line 8
    .line 9
    int-to-float p1, p1

    .line 10
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lwee;->v:Landroid/graphics/Paint;

    .line 14
    .line 15
    iget v0, p0, Lwee;->V:I

    .line 16
    .line 17
    int-to-float v0, v0

    .line 18
    invoke-virtual {p1, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 19
    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    invoke-direct {p0, p1}, Lwee;->ap(Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final setEnabled(Z)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Landroid/view/View;->setEnabled(Z)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    if-eq v0, p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p1, 0x0

    .line 10
    :goto_0
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, p1, v0}, Lwee;->setLayerType(ILandroid/graphics/Paint;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final t(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->aj:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->aj:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final u(I)V
    .locals 1

    .line 1
    iget v0, p0, Lwee;->ah:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lwee;->ah:I

    .line 6
    .line 7
    iget-object v0, p0, Lwee;->A:Landroid/graphics/Paint;

    .line 8
    .line 9
    int-to-float p1, p1

    .line 10
    invoke-virtual {v0, p1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final v(F)V
    .locals 0

    .line 1
    iput p1, p0, Lwee;->i:F

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-boolean p1, p0, Lwee;->aN:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final w(F)V
    .locals 0

    .line 1
    iput p1, p0, Lwee;->j:F

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-boolean p1, p0, Lwee;->aN:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lwee;->postInvalidate()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final varargs x([Ljava/lang/Float;)V
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {v0, p1}, Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    invoke-direct {p0, v0}, Lwee;->ag(Ljava/util/ArrayList;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method final y(ILandroid/graphics/Rect;)V
    .locals 5

    .line 1
    iget v0, p0, Lwee;->W:I

    .line 2
    .line 3
    invoke-virtual {p0}, Lwee;->d()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Ljava/lang/Float;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-direct {p0, p1}, Lwee;->H(F)F

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iget v1, p0, Lwee;->aL:I

    .line 22
    .line 23
    int-to-float v1, v1

    .line 24
    mul-float/2addr p1, v1

    .line 25
    float-to-int p1, p1

    .line 26
    add-int/2addr v0, p1

    .line 27
    invoke-direct {p0}, Lwee;->K()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    iget v1, p0, Lwee;->P:I

    .line 32
    .line 33
    iget v2, p0, Lwee;->Q:I

    .line 34
    .line 35
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    iget v2, p0, Lwee;->aa:I

    .line 40
    .line 41
    div-int/lit8 v2, v2, 0x2

    .line 42
    .line 43
    div-int/lit8 v1, v1, 0x2

    .line 44
    .line 45
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    iget v3, p0, Lwee;->ab:I

    .line 50
    .line 51
    div-int/lit8 v3, v3, 0x2

    .line 52
    .line 53
    sub-int v4, v0, v2

    .line 54
    .line 55
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    sub-int v3, p1, v1

    .line 60
    .line 61
    add-int/2addr v0, v2

    .line 62
    add-int/2addr p1, v1

    .line 63
    new-instance v1, Landroid/graphics/RectF;

    .line 64
    .line 65
    int-to-float v2, v4

    .line 66
    int-to-float v3, v3

    .line 67
    int-to-float v0, v0

    .line 68
    int-to-float p1, p1

    .line 69
    invoke-direct {v1, v2, v3, v0, p1}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p0}, Lwee;->C()Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-eqz p1, :cond_0

    .line 77
    .line 78
    iget-object p0, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 79
    .line 80
    invoke-virtual {p0, v1}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 81
    .line 82
    .line 83
    :cond_0
    iget p0, v1, Landroid/graphics/RectF;->left:F

    .line 84
    .line 85
    float-to-int p0, p0

    .line 86
    iget p1, v1, Landroid/graphics/RectF;->top:F

    .line 87
    .line 88
    float-to-int p1, p1

    .line 89
    iget v0, v1, Landroid/graphics/RectF;->right:F

    .line 90
    .line 91
    float-to-int v0, v0

    .line 92
    iget v1, v1, Landroid/graphics/RectF;->bottom:F

    .line 93
    .line 94
    float-to-int v1, v1

    .line 95
    invoke-virtual {p2, p0, p1, v0, v1}, Landroid/graphics/Rect;->set(IIII)V

    .line 96
    .line 97
    .line 98
    return-void
.end method

.method public final z()V
    .locals 10

    .line 1
    iget-object v0, p0, Lwee;->aE:Ljava/util/ArrayList;

    .line 2
    .line 3
    iget v1, p0, Lwee;->aF:I

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Float;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-direct {p0, v0}, Lwee;->H(F)F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iget v1, p0, Lwee;->aL:I

    .line 20
    .line 21
    int-to-float v1, v1

    .line 22
    mul-float/2addr v0, v1

    .line 23
    iget v1, p0, Lwee;->W:I

    .line 24
    .line 25
    int-to-float v1, v1

    .line 26
    add-float/2addr v0, v1

    .line 27
    invoke-direct {p0}, Lwee;->K()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    invoke-direct {p0}, Lwee;->ax()Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    const/4 v3, 0x1

    .line 36
    if-nez v2, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0}, Lwee;->getMeasuredWidth()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-lez v2, :cond_1

    .line 43
    .line 44
    invoke-direct {p0}, Lwee;->P()Landroid/graphics/drawable/RippleDrawable;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    if-eqz v2, :cond_1

    .line 49
    .line 50
    iget v4, p0, Lwee;->ac:I

    .line 51
    .line 52
    int-to-float v5, v4

    .line 53
    sub-float v6, v0, v5

    .line 54
    .line 55
    sub-int v7, v1, v4

    .line 56
    .line 57
    int-to-float v7, v7

    .line 58
    add-float/2addr v5, v0

    .line 59
    add-int/2addr v4, v1

    .line 60
    int-to-float v4, v4

    .line 61
    const/4 v8, 0x4

    .line 62
    new-array v8, v8, [F

    .line 63
    .line 64
    const/4 v9, 0x0

    .line 65
    aput v6, v8, v9

    .line 66
    .line 67
    aput v7, v8, v3

    .line 68
    .line 69
    const/4 v6, 0x2

    .line 70
    aput v5, v8, v6

    .line 71
    .line 72
    const/4 v5, 0x3

    .line 73
    aput v4, v8, v5

    .line 74
    .line 75
    invoke-virtual {p0}, Lwee;->C()Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    if-eqz v4, :cond_0

    .line 80
    .line 81
    iget-object v4, p0, Lwee;->aZ:Landroid/graphics/Matrix;

    .line 82
    .line 83
    invoke-virtual {v4, v8}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 84
    .line 85
    .line 86
    :cond_0
    aget v4, v8, v9

    .line 87
    .line 88
    float-to-int v4, v4

    .line 89
    aget v7, v8, v3

    .line 90
    .line 91
    float-to-int v7, v7

    .line 92
    aget v6, v8, v6

    .line 93
    .line 94
    float-to-int v6, v6

    .line 95
    aget v5, v8, v5

    .line 96
    .line 97
    float-to-int v5, v5

    .line 98
    invoke-virtual {v2, v4, v7, v6, v5}, Landroid/graphics/drawable/RippleDrawable;->setHotspotBounds(IIII)V

    .line 99
    .line 100
    .line 101
    :cond_1
    int-to-float v1, v1

    .line 102
    invoke-direct {p0}, Lwee;->Q()Lcom/google/android/material/focus/FocusRingDrawable;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    if-eqz v2, :cond_7

    .line 107
    .line 108
    invoke-virtual {p0}, Lwee;->getResources()Landroid/content/res/Resources;

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    const v5, 0x7f07066a

    .line 113
    .line 114
    .line 115
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 116
    .line 117
    .line 118
    move-result v4

    .line 119
    iget v5, p0, Lwee;->aa:I

    .line 120
    .line 121
    int-to-float v5, v5

    .line 122
    int-to-float v4, v4

    .line 123
    iget v6, p0, Lwee;->ab:I

    .line 124
    .line 125
    int-to-float v6, v6

    .line 126
    invoke-virtual {p0}, Lwee;->C()Z

    .line 127
    .line 128
    .line 129
    move-result p0

    .line 130
    const/high16 v7, 0x40000000    # 2.0f

    .line 131
    .line 132
    div-float/2addr v6, v7

    .line 133
    add-float/2addr v6, v4

    .line 134
    add-float v8, v1, v6

    .line 135
    .line 136
    sub-float/2addr v1, v6

    .line 137
    div-float/2addr v5, v7

    .line 138
    add-float/2addr v4, v4

    .line 139
    add-float/2addr v5, v4

    .line 140
    add-float v4, v0, v5

    .line 141
    .line 142
    sub-float/2addr v0, v5

    .line 143
    if-eq v3, p0, :cond_2

    .line 144
    .line 145
    move v5, v8

    .line 146
    goto :goto_0

    .line 147
    :cond_2
    move v5, v4

    .line 148
    :goto_0
    if-eq v3, p0, :cond_3

    .line 149
    .line 150
    move v6, v1

    .line 151
    goto :goto_1

    .line 152
    :cond_3
    move v6, v0

    .line 153
    :goto_1
    if-eq v3, p0, :cond_4

    .line 154
    .line 155
    move v8, v4

    .line 156
    :cond_4
    if-eq v3, p0, :cond_5

    .line 157
    .line 158
    move v1, v0

    .line 159
    :cond_5
    invoke-virtual {v2}, Lcom/google/android/material/focus/FocusRingDrawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 160
    .line 161
    .line 162
    iget-object p0, v2, Lcom/google/android/material/focus/FocusRingDrawable;->c:Lvzb;

    .line 163
    .line 164
    iget-object v0, p0, Lvzb;->w:Landroid/graphics/Rect;

    .line 165
    .line 166
    if-nez v0, :cond_6

    .line 167
    .line 168
    new-instance v0, Landroid/graphics/Rect;

    .line 169
    .line 170
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 171
    .line 172
    .line 173
    iput-object v0, p0, Lvzb;->w:Landroid/graphics/Rect;

    .line 174
    .line 175
    :cond_6
    float-to-int p0, v5

    .line 176
    float-to-int v0, v8

    .line 177
    float-to-int v3, v6

    .line 178
    float-to-int v1, v1

    .line 179
    iget-object v2, v2, Lcom/google/android/material/focus/FocusRingDrawable;->c:Lvzb;

    .line 180
    .line 181
    iget-object v2, v2, Lvzb;->w:Landroid/graphics/Rect;

    .line 182
    .line 183
    invoke-virtual {v2, v1, v3, v0, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 184
    .line 185
    .line 186
    :cond_7
    return-void
.end method
