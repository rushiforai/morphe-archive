.class public Landroid/support/v7/widget/RecyclerView;
.super Landroid/view/ViewGroup;
.source "PG"

# interfaces
.implements Lbnr;


# static fields
.field public static final a:Z

.field public static final synthetic aa:I

.field private static final ab:[I

.field private static final ac:F

.field private static final ad:[Ljava/lang/Class;

.field static final b:Z

.field public static final c:Landroid/view/animation/Interpolator;

.field static final d:Lks;


# instance fields
.field public A:Landroid/widget/EdgeEffect;

.field public B:Lka;

.field public C:I

.field public D:I

.field public E:Lkg;

.field public final F:I

.field public G:F

.field public H:F

.field public final I:Lkt;

.field public J:Liz;

.field public K:Liy;

.field public final L:Lkr;

.field public M:Z

.field public N:Z

.field public O:Z

.field public P:Lkw;

.field public final Q:[I

.field final R:Ljava/util/List;

.field S:Z

.field T:Lbnj;

.field public U:Laeh;

.field public final V:Lapc;

.field W:Lcdy;

.field private final aA:I

.field private aB:Z

.field private aC:Z

.field private aD:Ljava/util/List;

.field private final aE:[I

.field private aF:Lbns;

.field private final aG:[I

.field private final aH:[I

.field private aI:Ljava/lang/Runnable;

.field private aJ:Z

.field private aK:I

.field private aL:I

.field private final aM:Lbnk;

.field private aN:Ljz;

.field private aO:Lacjv;

.field private final aP:Lacjv;

.field private final ae:F

.field private af:Z

.field private final ag:Lkl;

.field private final ah:Landroid/graphics/Rect;

.field private ai:Landroid/graphics/Rect;

.field private final aj:Ljava/util/ArrayList;

.field private ak:Lkh;

.field private final al:Ljava/lang/Runnable;

.field private am:Z

.field private an:Z

.field private ao:I

.field private ap:Z

.field private aq:I

.field private final ar:Landroid/view/accessibility/AccessibilityManager;

.field private as:I

.field private at:I

.field private au:I

.field private av:Landroid/view/VelocityTracker;

.field private aw:I

.field private ax:I

.field private ay:I

.field private az:I

.field public final e:Lkj;

.field f:Lkm;

.field public g:Lid;

.field public h:Z

.field public final i:Landroid/graphics/Rect;

.field public final j:Landroid/graphics/RectF;

.field public k:Ljx;

.field public l:Lkd;

.field public final m:Ljava/util/List;

.field public final n:Ljava/util/ArrayList;

.field public o:Z

.field p:Z

.field public q:Z

.field r:Z

.field s:Z

.field public t:Z

.field public u:Ljava/util/List;

.field public v:Z

.field w:Z

.field public x:Landroid/widget/EdgeEffect;

.field public y:Landroid/widget/EdgeEffect;

.field public z:Landroid/widget/EdgeEffect;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const v0, 0x1010436

    .line 2
    .line 3
    .line 4
    filled-new-array {v0}, [I

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Landroid/support/v7/widget/RecyclerView;->ab:[I

    .line 9
    .line 10
    const v0, 0x4016ecc7

    .line 11
    .line 12
    .line 13
    sput v0, Landroid/support/v7/widget/RecyclerView;->ac:F

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    sput-boolean v0, Landroid/support/v7/widget/RecyclerView;->a:Z

    .line 17
    .line 18
    sput-boolean v0, Landroid/support/v7/widget/RecyclerView;->b:Z

    .line 19
    .line 20
    const/4 v1, 0x4

    .line 21
    new-array v1, v1, [Ljava/lang/Class;

    .line 22
    .line 23
    const-class v2, Landroid/content/Context;

    .line 24
    .line 25
    const/4 v3, 0x0

    .line 26
    aput-object v2, v1, v3

    .line 27
    .line 28
    const-class v2, Landroid/util/AttributeSet;

    .line 29
    .line 30
    aput-object v2, v1, v0

    .line 31
    .line 32
    sget-object v2, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 33
    .line 34
    const/4 v3, 0x2

    .line 35
    aput-object v2, v1, v3

    .line 36
    .line 37
    const/4 v3, 0x3

    .line 38
    aput-object v2, v1, v3

    .line 39
    .line 40
    sput-object v1, Landroid/support/v7/widget/RecyclerView;->ad:[Ljava/lang/Class;

    .line 41
    .line 42
    new-instance v1, Lbsb;

    .line 43
    .line 44
    invoke-direct {v1, v0}, Lbsb;-><init>(I)V

    .line 45
    .line 46
    .line 47
    sput-object v1, Landroid/support/v7/widget/RecyclerView;->c:Landroid/view/animation/Interpolator;

    .line 48
    .line 49
    new-instance v0, Lks;

    .line 50
    .line 51
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 52
    .line 53
    .line 54
    sput-object v0, Landroid/support/v7/widget/RecyclerView;->d:Lks;

    .line 55
    .line 56
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 562
    invoke-direct {p0, p1, v0}, Landroid/support/v7/widget/RecyclerView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const v0, 0x7f0408e1

    .line 561
    invoke-direct {p0, p1, p2, v0}, Landroid/support/v7/widget/RecyclerView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    move/from16 v5, p3

    .line 8
    .line 9
    invoke-direct/range {p0 .. p3}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 10
    .line 11
    .line 12
    const/4 v9, 0x0

    .line 13
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->af:Z

    .line 14
    .line 15
    new-instance v2, Lkl;

    .line 16
    .line 17
    invoke-direct {v2, v0}, Lkl;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    .line 18
    .line 19
    .line 20
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->ag:Lkl;

    .line 21
    .line 22
    new-instance v2, Lkj;

    .line 23
    .line 24
    invoke-direct {v2, v0}, Lkj;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    .line 25
    .line 26
    .line 27
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 28
    .line 29
    new-instance v2, Lapc;

    .line 30
    .line 31
    const/4 v4, 0x0

    .line 32
    invoke-direct {v2, v4, v4}, Lapc;-><init>([B[B)V

    .line 33
    .line 34
    .line 35
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 36
    .line 37
    new-instance v2, Landroid/graphics/Rect;

    .line 38
    .line 39
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->i:Landroid/graphics/Rect;

    .line 43
    .line 44
    new-instance v2, Landroid/graphics/Rect;

    .line 45
    .line 46
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->ah:Landroid/graphics/Rect;

    .line 50
    .line 51
    new-instance v2, Landroid/graphics/RectF;

    .line 52
    .line 53
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->j:Landroid/graphics/RectF;

    .line 57
    .line 58
    new-instance v2, Ljava/util/ArrayList;

    .line 59
    .line 60
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 61
    .line 62
    .line 63
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->m:Ljava/util/List;

    .line 64
    .line 65
    new-instance v2, Ljava/util/ArrayList;

    .line 66
    .line 67
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 68
    .line 69
    .line 70
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 71
    .line 72
    new-instance v2, Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 75
    .line 76
    .line 77
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 78
    .line 79
    new-instance v2, Lan;

    .line 80
    .line 81
    const/16 v6, 0xe

    .line 82
    .line 83
    invoke-direct {v2, v0, v6}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->al:Ljava/lang/Runnable;

    .line 87
    .line 88
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 89
    .line 90
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 91
    .line 92
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->w:Z

    .line 93
    .line 94
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 95
    .line 96
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 97
    .line 98
    sget-object v2, Landroid/support/v7/widget/RecyclerView;->d:Lks;

    .line 99
    .line 100
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aN:Ljz;

    .line 101
    .line 102
    new-instance v2, Lla;

    .line 103
    .line 104
    invoke-direct {v2}, Lla;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 108
    .line 109
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 110
    .line 111
    const/4 v7, -0x1

    .line 112
    iput v7, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 113
    .line 114
    const/4 v2, 0x1

    .line 115
    iput v2, v0, Landroid/support/v7/widget/RecyclerView;->G:F

    .line 116
    .line 117
    iput v2, v0, Landroid/support/v7/widget/RecyclerView;->H:F

    .line 118
    .line 119
    const/4 v10, 0x1

    .line 120
    iput-boolean v10, v0, Landroid/support/v7/widget/RecyclerView;->aB:Z

    .line 121
    .line 122
    iput-boolean v10, v0, Landroid/support/v7/widget/RecyclerView;->aC:Z

    .line 123
    .line 124
    new-instance v2, Lkt;

    .line 125
    .line 126
    invoke-direct {v2, v0}, Lkt;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    .line 127
    .line 128
    .line 129
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 130
    .line 131
    new-instance v2, Liy;

    .line 132
    .line 133
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 134
    .line 135
    .line 136
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 137
    .line 138
    new-instance v2, Lkr;

    .line 139
    .line 140
    invoke-direct {v2}, Lkr;-><init>()V

    .line 141
    .line 142
    .line 143
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 144
    .line 145
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->M:Z

    .line 146
    .line 147
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->N:Z

    .line 148
    .line 149
    new-instance v2, Lacjv;

    .line 150
    .line 151
    invoke-direct {v2, v0, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 152
    .line 153
    .line 154
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aO:Lacjv;

    .line 155
    .line 156
    iput-boolean v9, v0, Landroid/support/v7/widget/RecyclerView;->O:Z

    .line 157
    .line 158
    const/4 v8, 0x2

    .line 159
    new-array v2, v8, [I

    .line 160
    .line 161
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aE:[I

    .line 162
    .line 163
    new-array v2, v8, [I

    .line 164
    .line 165
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aG:[I

    .line 166
    .line 167
    new-array v2, v8, [I

    .line 168
    .line 169
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aH:[I

    .line 170
    .line 171
    new-array v2, v8, [I

    .line 172
    .line 173
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->Q:[I

    .line 174
    .line 175
    new-instance v2, Ljava/util/ArrayList;

    .line 176
    .line 177
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 178
    .line 179
    .line 180
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->R:Ljava/util/List;

    .line 181
    .line 182
    new-instance v2, Lan;

    .line 183
    .line 184
    const/16 v6, 0xf

    .line 185
    .line 186
    invoke-direct {v2, v0, v6, v4}, Lan;-><init>(Ljava/lang/Object;I[B)V

    .line 187
    .line 188
    .line 189
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aI:Ljava/lang/Runnable;

    .line 190
    .line 191
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->aK:I

    .line 192
    .line 193
    iput v9, v0, Landroid/support/v7/widget/RecyclerView;->aL:I

    .line 194
    .line 195
    new-instance v2, Lacjv;

    .line 196
    .line 197
    invoke-direct {v2, v0, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 198
    .line 199
    .line 200
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aP:Lacjv;

    .line 201
    .line 202
    new-instance v2, Lbrs;

    .line 203
    .line 204
    invoke-direct {v2, v0, v10}, Lbrs;-><init>(Landroid/view/ViewGroup;I)V

    .line 205
    .line 206
    .line 207
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aM:Lbnk;

    .line 208
    .line 209
    new-instance v6, Lbnj;

    .line 210
    .line 211
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 212
    .line 213
    .line 214
    move-result-object v11

    .line 215
    invoke-direct {v6, v11, v2}, Lbnj;-><init>(Landroid/content/Context;Lbnk;)V

    .line 216
    .line 217
    .line 218
    iput-object v6, v0, Landroid/support/v7/widget/RecyclerView;->T:Lbnj;

    .line 219
    .line 220
    invoke-virtual {v0, v10}, Landroid/support/v7/widget/RecyclerView;->setScrollContainer(Z)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v0, v10}, Landroid/support/v7/widget/RecyclerView;->setFocusableInTouchMode(Z)V

    .line 224
    .line 225
    .line 226
    invoke-static {v1}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    invoke-virtual {v2}, Landroid/view/ViewConfiguration;->getScaledTouchSlop()I

    .line 231
    .line 232
    .line 233
    move-result v6

    .line 234
    iput v6, v0, Landroid/support/v7/widget/RecyclerView;->D:I

    .line 235
    .line 236
    invoke-static {v2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/ViewConfiguration;)F

    .line 237
    .line 238
    .line 239
    move-result v6

    .line 240
    iput v6, v0, Landroid/support/v7/widget/RecyclerView;->G:F

    .line 241
    .line 242
    invoke-static {v2}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/ViewConfiguration;)F

    .line 243
    .line 244
    .line 245
    move-result v6

    .line 246
    iput v6, v0, Landroid/support/v7/widget/RecyclerView;->H:F

    .line 247
    .line 248
    invoke-virtual {v2}, Landroid/view/ViewConfiguration;->getScaledMinimumFlingVelocity()I

    .line 249
    .line 250
    .line 251
    move-result v6

    .line 252
    iput v6, v0, Landroid/support/v7/widget/RecyclerView;->F:I

    .line 253
    .line 254
    invoke-virtual {v2}, Landroid/view/ViewConfiguration;->getScaledMaximumFlingVelocity()I

    .line 255
    .line 256
    .line 257
    move-result v2

    .line 258
    iput v2, v0, Landroid/support/v7/widget/RecyclerView;->aA:I

    .line 259
    .line 260
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 265
    .line 266
    .line 267
    move-result-object v2

    .line 268
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 269
    .line 270
    const/high16 v6, 0x43200000    # 160.0f

    .line 271
    .line 272
    mul-float/2addr v2, v6

    .line 273
    const v6, 0x43c10b3d

    .line 274
    .line 275
    .line 276
    mul-float/2addr v2, v6

    .line 277
    const v6, 0x3f570a3d    # 0.84f

    .line 278
    .line 279
    .line 280
    mul-float/2addr v2, v6

    .line 281
    iput v2, v0, Landroid/support/v7/widget/RecyclerView;->ae:F

    .line 282
    .line 283
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getOverScrollMode()I

    .line 284
    .line 285
    .line 286
    move-result v2

    .line 287
    if-ne v2, v8, :cond_0

    .line 288
    .line 289
    move v2, v10

    .line 290
    goto :goto_0

    .line 291
    :cond_0
    move v2, v9

    .line 292
    :goto_0
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->setWillNotDraw(Z)V

    .line 293
    .line 294
    .line 295
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 296
    .line 297
    iget-object v6, v0, Landroid/support/v7/widget/RecyclerView;->aO:Lacjv;

    .line 298
    .line 299
    iput-object v6, v2, Lka;->a:Lacjv;

    .line 300
    .line 301
    new-instance v2, Laeh;

    .line 302
    .line 303
    new-instance v6, Lacjv;

    .line 304
    .line 305
    invoke-direct {v6, v0, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 306
    .line 307
    .line 308
    invoke-direct {v2, v6}, Laeh;-><init>(Lacjv;)V

    .line 309
    .line 310
    .line 311
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 312
    .line 313
    new-instance v2, Lid;

    .line 314
    .line 315
    new-instance v6, Lacjv;

    .line 316
    .line 317
    invoke-direct {v6, v0, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 318
    .line 319
    .line 320
    invoke-direct {v2, v6}, Lid;-><init>(Lacjv;)V

    .line 321
    .line 322
    .line 323
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 324
    .line 325
    sget-object v2, Lboz;->a:[I

    .line 326
    .line 327
    invoke-static {v0}, Lbos;->a(Landroid/view/View;)I

    .line 328
    .line 329
    .line 330
    move-result v2

    .line 331
    const/16 v11, 0x8

    .line 332
    .line 333
    if-nez v2, :cond_1

    .line 334
    .line 335
    invoke-static {v0, v11}, Lbos;->b(Landroid/view/View;I)V

    .line 336
    .line 337
    .line 338
    :cond_1
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getImportantForAccessibility()I

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    if-nez v2, :cond_2

    .line 343
    .line 344
    invoke-virtual {v0, v10}, Landroid/support/v7/widget/RecyclerView;->setImportantForAccessibility(I)V

    .line 345
    .line 346
    .line 347
    :cond_2
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 348
    .line 349
    .line 350
    move-result-object v2

    .line 351
    const-string v4, "accessibility"

    .line 352
    .line 353
    invoke-virtual {v2, v4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    check-cast v2, Landroid/view/accessibility/AccessibilityManager;

    .line 358
    .line 359
    iput-object v2, v0, Landroid/support/v7/widget/RecyclerView;->ar:Landroid/view/accessibility/AccessibilityManager;

    .line 360
    .line 361
    new-instance v2, Lkw;

    .line 362
    .line 363
    invoke-direct {v2, v0}, Lkw;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 367
    .line 368
    .line 369
    sget-object v2, Ldq;->a:[I

    .line 370
    .line 371
    invoke-virtual {v1, v3, v2, v5, v9}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 372
    .line 373
    .line 374
    move-result-object v4

    .line 375
    const/4 v6, 0x0

    .line 376
    invoke-static/range {v0 .. v6}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 377
    .line 378
    .line 379
    move-object v12, v1

    .line 380
    move-object v13, v3

    .line 381
    move-object v15, v4

    .line 382
    move v14, v5

    .line 383
    const/16 v1, 0x9

    .line 384
    .line 385
    invoke-virtual {v15, v1}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    invoke-virtual {v15, v8, v7}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 390
    .line 391
    .line 392
    move-result v2

    .line 393
    if-ne v2, v7, :cond_3

    .line 394
    .line 395
    const/high16 v2, 0x40000

    .line 396
    .line 397
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->setDescendantFocusability(I)V

    .line 398
    .line 399
    .line 400
    :cond_3
    invoke-virtual {v15, v10, v10}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 401
    .line 402
    .line 403
    move-result v2

    .line 404
    iput-boolean v2, v0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 405
    .line 406
    invoke-virtual {v15, v11, v10}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 407
    .line 408
    .line 409
    move-result v2

    .line 410
    iput-boolean v2, v0, Landroid/support/v7/widget/RecyclerView;->aC:Z

    .line 411
    .line 412
    const/4 v2, 0x3

    .line 413
    invoke-virtual {v15, v2, v9}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 414
    .line 415
    .line 416
    move-result v2

    .line 417
    if-eqz v2, :cond_5

    .line 418
    .line 419
    const/4 v2, 0x6

    .line 420
    invoke-virtual {v15, v2}, Landroid/content/res/TypedArray;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 421
    .line 422
    .line 423
    move-result-object v2

    .line 424
    check-cast v2, Landroid/graphics/drawable/StateListDrawable;

    .line 425
    .line 426
    const/4 v3, 0x7

    .line 427
    invoke-virtual {v15, v3}, Landroid/content/res/TypedArray;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 428
    .line 429
    .line 430
    move-result-object v3

    .line 431
    const/4 v4, 0x4

    .line 432
    invoke-virtual {v15, v4}, Landroid/content/res/TypedArray;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 433
    .line 434
    .line 435
    move-result-object v4

    .line 436
    check-cast v4, Landroid/graphics/drawable/StateListDrawable;

    .line 437
    .line 438
    const/4 v5, 0x5

    .line 439
    invoke-virtual {v15, v5}, Landroid/content/res/TypedArray;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 440
    .line 441
    .line 442
    move-result-object v5

    .line 443
    if-eqz v2, :cond_4

    .line 444
    .line 445
    if-eqz v3, :cond_4

    .line 446
    .line 447
    if-eqz v4, :cond_4

    .line 448
    .line 449
    if-eqz v5, :cond_4

    .line 450
    .line 451
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 452
    .line 453
    .line 454
    move-result-object v6

    .line 455
    invoke-virtual {v6}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 456
    .line 457
    .line 458
    move-result-object v6

    .line 459
    new-instance v0, Liv;

    .line 460
    .line 461
    const v7, 0x7f07018e

    .line 462
    .line 463
    .line 464
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 465
    .line 466
    .line 467
    move-result v7

    .line 468
    const v8, 0x7f070190

    .line 469
    .line 470
    .line 471
    invoke-virtual {v6, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 472
    .line 473
    .line 474
    move-result v8

    .line 475
    const v11, 0x7f07018f

    .line 476
    .line 477
    .line 478
    invoke-virtual {v6, v11}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 479
    .line 480
    .line 481
    move-result v6

    .line 482
    move v11, v8

    .line 483
    move v8, v6

    .line 484
    move v6, v7

    .line 485
    move v7, v11

    .line 486
    move-object v11, v1

    .line 487
    move-object/from16 v1, p0

    .line 488
    .line 489
    invoke-direct/range {v0 .. v8}, Liv;-><init>(Landroid/support/v7/widget/RecyclerView;Landroid/graphics/drawable/StateListDrawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/StateListDrawable;Landroid/graphics/drawable/Drawable;III)V

    .line 490
    .line 491
    .line 492
    move-object v0, v1

    .line 493
    goto :goto_1

    .line 494
    :cond_4
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 495
    .line 496
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    const-string v2, "Trying to set fast scroller without both required drawables."

    .line 501
    .line 502
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    throw v1

    .line 510
    :cond_5
    move-object v11, v1

    .line 511
    :goto_1
    invoke-virtual {v15}, Landroid/content/res/TypedArray;->recycle()V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v12}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 515
    .line 516
    .line 517
    move-result-object v1

    .line 518
    const-string v2, "android.hardware.rotaryencoder.lowres"

    .line 519
    .line 520
    invoke-virtual {v1, v2}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 521
    .line 522
    .line 523
    move-result v1

    .line 524
    iput-boolean v1, v0, Landroid/support/v7/widget/RecyclerView;->S:Z

    .line 525
    .line 526
    invoke-direct {v0, v12, v11, v13, v14}, Landroid/support/v7/widget/RecyclerView;->bb(Landroid/content/Context;Ljava/lang/String;Landroid/util/AttributeSet;I)V

    .line 527
    .line 528
    .line 529
    sget-object v2, Landroid/support/v7/widget/RecyclerView;->ab:[I

    .line 530
    .line 531
    invoke-virtual {v12, v13, v2, v14, v9}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 532
    .line 533
    .line 534
    move-result-object v4

    .line 535
    const/4 v6, 0x0

    .line 536
    move-object v1, v12

    .line 537
    move-object v3, v13

    .line 538
    move v5, v14

    .line 539
    invoke-static/range {v0 .. v6}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 540
    .line 541
    .line 542
    invoke-virtual {v4, v9, v10}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 543
    .line 544
    .line 545
    move-result v1

    .line 546
    invoke-virtual {v4}, Landroid/content/res/TypedArray;->recycle()V

    .line 547
    .line 548
    .line 549
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->setNestedScrollingEnabled(Z)V

    .line 550
    .line 551
    .line 552
    const v1, 0x7f0b0403

    .line 553
    .line 554
    .line 555
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 556
    .line 557
    invoke-virtual {v0, v1, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 558
    .line 559
    .line 560
    return-void
.end method

.method public static N(Landroid/view/View;Landroid/graphics/Rect;)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lke;

    .line 6
    .line 7
    iget-object v1, v0, Lke;->d:Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/View;->getLeft()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    iget v3, v1, Landroid/graphics/Rect;->left:I

    .line 14
    .line 15
    sub-int/2addr v2, v3

    .line 16
    iget v3, v0, Lke;->leftMargin:I

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    invoke-virtual {p0}, Landroid/view/View;->getTop()I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    iget v4, v1, Landroid/graphics/Rect;->top:I

    .line 24
    .line 25
    sub-int/2addr v3, v4

    .line 26
    iget v4, v0, Lke;->topMargin:I

    .line 27
    .line 28
    sub-int/2addr v3, v4

    .line 29
    invoke-virtual {p0}, Landroid/view/View;->getRight()I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    iget v5, v1, Landroid/graphics/Rect;->right:I

    .line 34
    .line 35
    add-int/2addr v4, v5

    .line 36
    iget v5, v0, Lke;->rightMargin:I

    .line 37
    .line 38
    add-int/2addr v4, v5

    .line 39
    invoke-virtual {p0}, Landroid/view/View;->getBottom()I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    iget v1, v1, Landroid/graphics/Rect;->bottom:I

    .line 44
    .line 45
    add-int/2addr p0, v1

    .line 46
    iget v0, v0, Lke;->bottomMargin:I

    .line 47
    .line 48
    add-int/2addr p0, v0

    .line 49
    invoke-virtual {p1, v2, v3, v4, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method private final a(IF)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    int-to-float v1, v1

    .line 11
    int-to-float p1, p1

    .line 12
    div-float/2addr p1, v1

    .line 13
    div-float/2addr p2, v0

    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-static {v0}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    cmpl-float v0, v0, v1

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    const/4 v0, -0x1

    .line 28
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->canScrollHorizontally(I)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-virtual {v2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    neg-float p1, p1

    .line 41
    const/high16 v0, 0x3f800000    # 1.0f

    .line 42
    .line 43
    sub-float/2addr v0, p2

    .line 44
    invoke-static {v2, p1, v0}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    neg-float p1, p1

    .line 49
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 50
    .line 51
    invoke-static {p2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    cmpl-float p2, p2, v1

    .line 56
    .line 57
    if-nez p2, :cond_1

    .line 58
    .line 59
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 60
    .line 61
    invoke-virtual {p2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 62
    .line 63
    .line 64
    :cond_1
    move v1, p1

    .line 65
    :goto_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 66
    .line 67
    .line 68
    goto :goto_2

    .line 69
    :cond_2
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 70
    .line 71
    if-eqz v0, :cond_5

    .line 72
    .line 73
    invoke-static {v0}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    cmpl-float v0, v0, v1

    .line 78
    .line 79
    if-eqz v0, :cond_5

    .line 80
    .line 81
    const/4 v0, 0x1

    .line 82
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->canScrollHorizontally(I)Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 87
    .line 88
    if-eqz v0, :cond_3

    .line 89
    .line 90
    invoke-virtual {v2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 91
    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_3
    invoke-static {v2, p1, p2}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 99
    .line 100
    invoke-static {p2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    cmpl-float p2, p2, v1

    .line 105
    .line 106
    if-nez p2, :cond_4

    .line 107
    .line 108
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 109
    .line 110
    invoke-virtual {p2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 111
    .line 112
    .line 113
    :cond_4
    move v1, p1

    .line 114
    :goto_1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 115
    .line 116
    .line 117
    :cond_5
    :goto_2
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    int-to-float p0, p0

    .line 122
    mul-float/2addr v1, p0

    .line 123
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    return p0
.end method

.method private final aK(IF)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    int-to-float v0, v0

    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    int-to-float v1, v1

    .line 11
    int-to-float p1, p1

    .line 12
    div-float/2addr p1, v1

    .line 13
    div-float/2addr p2, v0

    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-static {v0}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    cmpl-float v0, v0, v1

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    const/4 v0, -0x1

    .line 28
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->canScrollVertically(I)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-virtual {v2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    neg-float p1, p1

    .line 41
    invoke-static {v2, p1, p2}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    neg-float p1, p1

    .line 46
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 47
    .line 48
    invoke-static {p2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    cmpl-float p2, p2, v1

    .line 53
    .line 54
    if-nez p2, :cond_1

    .line 55
    .line 56
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 57
    .line 58
    invoke-virtual {p2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 59
    .line 60
    .line 61
    :cond_1
    move v1, p1

    .line 62
    :goto_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 63
    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_2
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 67
    .line 68
    if-eqz v0, :cond_5

    .line 69
    .line 70
    invoke-static {v0}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    cmpl-float v0, v0, v1

    .line 75
    .line 76
    if-eqz v0, :cond_5

    .line 77
    .line 78
    const/4 v0, 0x1

    .line 79
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->canScrollVertically(I)Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 84
    .line 85
    if-eqz v0, :cond_3

    .line 86
    .line 87
    invoke-virtual {v2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_3
    const/high16 v0, 0x3f800000    # 1.0f

    .line 92
    .line 93
    sub-float/2addr v0, p2

    .line 94
    invoke-static {v2, p1, v0}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 99
    .line 100
    invoke-static {p2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    cmpl-float p2, p2, v1

    .line 105
    .line 106
    if-nez p2, :cond_4

    .line 107
    .line 108
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 109
    .line 110
    invoke-virtual {p2}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 111
    .line 112
    .line 113
    :cond_4
    move v1, p1

    .line 114
    :goto_1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 115
    .line 116
    .line 117
    :cond_5
    :goto_2
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    int-to-float p0, p0

    .line 122
    mul-float/2addr v1, p0

    .line 123
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    return p0
.end method

.method private final aL()Lbns;
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aF:Lbns;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lbns;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lbns;-><init>(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aF:Lbns;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method private final aM()V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aV()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method private final aN()V
    .locals 10

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Lkr;->b(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->M(Lkr;)V

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    iput-boolean v2, v0, Lkr;->i:Z

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 14
    .line 15
    .line 16
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 17
    .line 18
    invoke-virtual {v3}, Lapc;->h()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aR()V

    .line 25
    .line 26
    .line 27
    iget-boolean v4, p0, Landroid/support/v7/widget/RecyclerView;->aB:Z

    .line 28
    .line 29
    const/4 v5, 0x0

    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hasFocus()Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-eqz v4, :cond_0

    .line 37
    .line 38
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 39
    .line 40
    if-eqz v4, :cond_0

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getFocusedChild()Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    goto :goto_0

    .line 47
    :cond_0
    move-object v4, v5

    .line 48
    :goto_0
    if-eqz v4, :cond_1

    .line 49
    .line 50
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/RecyclerView;->il(Landroid/view/View;)Lku;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    :cond_1
    const/4 v4, -0x1

    .line 55
    if-nez v5, :cond_2

    .line 56
    .line 57
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aU()V

    .line 58
    .line 59
    .line 60
    goto :goto_4

    .line 61
    :cond_2
    iget-object v6, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 62
    .line 63
    iget-boolean v6, v6, Ljx;->b:Z

    .line 64
    .line 65
    if-eqz v6, :cond_3

    .line 66
    .line 67
    iget-wide v6, v5, Lku;->e:J

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_3
    const-wide/16 v6, -0x1

    .line 71
    .line 72
    :goto_1
    iput-wide v6, v0, Lkr;->m:J

    .line 73
    .line 74
    iget-boolean v6, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 75
    .line 76
    if-eqz v6, :cond_4

    .line 77
    .line 78
    move v6, v4

    .line 79
    goto :goto_2

    .line 80
    :cond_4
    invoke-virtual {v5}, Lku;->v()Z

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    if-eqz v6, :cond_5

    .line 85
    .line 86
    iget v6, v5, Lku;->d:I

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_5
    invoke-virtual {v5}, Lku;->a()I

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    :goto_2
    iput v6, v0, Lkr;->l:I

    .line 94
    .line 95
    iget-object v5, v5, Lku;->a:Landroid/view/View;

    .line 96
    .line 97
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 98
    .line 99
    .line 100
    move-result v6

    .line 101
    :goto_3
    invoke-virtual {v5}, Landroid/view/View;->isFocused()Z

    .line 102
    .line 103
    .line 104
    move-result v7

    .line 105
    if-nez v7, :cond_7

    .line 106
    .line 107
    instance-of v7, v5, Landroid/view/ViewGroup;

    .line 108
    .line 109
    if-eqz v7, :cond_7

    .line 110
    .line 111
    invoke-virtual {v5}, Landroid/view/View;->hasFocus()Z

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    if-eqz v7, :cond_7

    .line 116
    .line 117
    check-cast v5, Landroid/view/ViewGroup;

    .line 118
    .line 119
    invoke-virtual {v5}, Landroid/view/ViewGroup;->getFocusedChild()Landroid/view/View;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 124
    .line 125
    .line 126
    move-result v7

    .line 127
    if-eq v7, v4, :cond_6

    .line 128
    .line 129
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 130
    .line 131
    .line 132
    move-result v6

    .line 133
    :cond_6
    goto :goto_3

    .line 134
    :cond_7
    iput v6, v0, Lkr;->n:I

    .line 135
    .line 136
    :goto_4
    iget-boolean v5, v0, Lkr;->j:Z

    .line 137
    .line 138
    if-eqz v5, :cond_8

    .line 139
    .line 140
    iget-boolean v5, p0, Landroid/support/v7/widget/RecyclerView;->N:Z

    .line 141
    .line 142
    if-eqz v5, :cond_8

    .line 143
    .line 144
    move v5, v1

    .line 145
    goto :goto_5

    .line 146
    :cond_8
    move v5, v2

    .line 147
    :goto_5
    iput-boolean v5, v0, Lkr;->h:Z

    .line 148
    .line 149
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->N:Z

    .line 150
    .line 151
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->M:Z

    .line 152
    .line 153
    iget-boolean v5, v0, Lkr;->k:Z

    .line 154
    .line 155
    iput-boolean v5, v0, Lkr;->g:Z

    .line 156
    .line 157
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 158
    .line 159
    invoke-virtual {v5}, Ljx;->gJ()I

    .line 160
    .line 161
    .line 162
    move-result v5

    .line 163
    iput v5, v0, Lkr;->e:I

    .line 164
    .line 165
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->aE:[I

    .line 166
    .line 167
    invoke-direct {p0, v5}, Landroid/support/v7/widget/RecyclerView;->aP([I)V

    .line 168
    .line 169
    .line 170
    iget-boolean v5, v0, Lkr;->j:Z

    .line 171
    .line 172
    if-eqz v5, :cond_b

    .line 173
    .line 174
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 175
    .line 176
    invoke-virtual {v5}, Lid;->a()I

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    move v6, v2

    .line 181
    :goto_6
    if-ge v6, v5, :cond_b

    .line 182
    .line 183
    iget-object v7, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 184
    .line 185
    invoke-virtual {v7, v6}, Lid;->d(I)Landroid/view/View;

    .line 186
    .line 187
    .line 188
    move-result-object v7

    .line 189
    invoke-static {v7}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 190
    .line 191
    .line 192
    move-result-object v7

    .line 193
    invoke-virtual {v7}, Lku;->A()Z

    .line 194
    .line 195
    .line 196
    move-result v8

    .line 197
    if-nez v8, :cond_a

    .line 198
    .line 199
    invoke-virtual {v7}, Lku;->t()Z

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    if-eqz v8, :cond_9

    .line 204
    .line 205
    iget-object v8, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 206
    .line 207
    iget-boolean v8, v8, Ljx;->b:Z

    .line 208
    .line 209
    if-eqz v8, :cond_a

    .line 210
    .line 211
    :cond_9
    invoke-static {v7}, Lka;->i(Lku;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v7}, Lku;->d()Ljava/util/List;

    .line 215
    .line 216
    .line 217
    invoke-static {v7}, Lka;->o(Lku;)Lcsb;

    .line 218
    .line 219
    .line 220
    move-result-object v8

    .line 221
    invoke-virtual {v3, v7, v8}, Lapc;->u(Lku;Lcsb;)V

    .line 222
    .line 223
    .line 224
    iget-boolean v8, v0, Lkr;->h:Z

    .line 225
    .line 226
    if-eqz v8, :cond_a

    .line 227
    .line 228
    invoke-virtual {v7}, Lku;->y()Z

    .line 229
    .line 230
    .line 231
    move-result v8

    .line 232
    if-eqz v8, :cond_a

    .line 233
    .line 234
    invoke-virtual {v7}, Lku;->v()Z

    .line 235
    .line 236
    .line 237
    move-result v8

    .line 238
    if-nez v8, :cond_a

    .line 239
    .line 240
    invoke-virtual {v7}, Lku;->A()Z

    .line 241
    .line 242
    .line 243
    move-result v8

    .line 244
    if-nez v8, :cond_a

    .line 245
    .line 246
    invoke-virtual {v7}, Lku;->t()Z

    .line 247
    .line 248
    .line 249
    move-result v8

    .line 250
    if-nez v8, :cond_a

    .line 251
    .line 252
    invoke-virtual {p0, v7}, Landroid/support/v7/widget/RecyclerView;->ij(Lku;)J

    .line 253
    .line 254
    .line 255
    move-result-wide v8

    .line 256
    invoke-virtual {v3, v8, v9, v7}, Lapc;->g(JLku;)V

    .line 257
    .line 258
    .line 259
    :cond_a
    add-int/lit8 v6, v6, 0x1

    .line 260
    .line 261
    goto :goto_6

    .line 262
    :cond_b
    iget-boolean v5, v0, Lkr;->k:Z

    .line 263
    .line 264
    const/4 v6, 0x2

    .line 265
    if-eqz v5, :cond_13

    .line 266
    .line 267
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 268
    .line 269
    invoke-virtual {v5}, Lid;->b()I

    .line 270
    .line 271
    .line 272
    move-result v5

    .line 273
    move v7, v2

    .line 274
    :goto_7
    if-ge v7, v5, :cond_d

    .line 275
    .line 276
    iget-object v8, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 277
    .line 278
    invoke-virtual {v8, v7}, Lid;->e(I)Landroid/view/View;

    .line 279
    .line 280
    .line 281
    move-result-object v8

    .line 282
    invoke-static {v8}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 283
    .line 284
    .line 285
    move-result-object v8

    .line 286
    invoke-virtual {v8}, Lku;->A()Z

    .line 287
    .line 288
    .line 289
    move-result v9

    .line 290
    if-nez v9, :cond_c

    .line 291
    .line 292
    iget v9, v8, Lku;->d:I

    .line 293
    .line 294
    if-ne v9, v4, :cond_c

    .line 295
    .line 296
    iget v9, v8, Lku;->c:I

    .line 297
    .line 298
    iput v9, v8, Lku;->d:I

    .line 299
    .line 300
    :cond_c
    add-int/lit8 v7, v7, 0x1

    .line 301
    .line 302
    goto :goto_7

    .line 303
    :cond_d
    iget-boolean v4, v0, Lkr;->f:Z

    .line 304
    .line 305
    iput-boolean v2, v0, Lkr;->f:Z

    .line 306
    .line 307
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 308
    .line 309
    iget-object v7, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 310
    .line 311
    invoke-virtual {v5, v7, v0}, Lkd;->x(Lkj;Lkr;)V

    .line 312
    .line 313
    .line 314
    iput-boolean v4, v0, Lkr;->f:Z

    .line 315
    .line 316
    move v4, v2

    .line 317
    :goto_8
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 318
    .line 319
    invoke-virtual {v5}, Lid;->a()I

    .line 320
    .line 321
    .line 322
    move-result v5

    .line 323
    if-ge v4, v5, :cond_12

    .line 324
    .line 325
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 326
    .line 327
    invoke-virtual {v5, v4}, Lid;->d(I)Landroid/view/View;

    .line 328
    .line 329
    .line 330
    move-result-object v5

    .line 331
    invoke-static {v5}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 332
    .line 333
    .line 334
    move-result-object v5

    .line 335
    invoke-virtual {v5}, Lku;->A()Z

    .line 336
    .line 337
    .line 338
    move-result v7

    .line 339
    if-nez v7, :cond_11

    .line 340
    .line 341
    iget-object v7, v3, Lapc;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v7, Lbar;

    .line 344
    .line 345
    invoke-virtual {v7, v5}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v8

    .line 349
    check-cast v8, Llx;

    .line 350
    .line 351
    if-eqz v8, :cond_e

    .line 352
    .line 353
    iget v8, v8, Llx;->b:I

    .line 354
    .line 355
    and-int/lit8 v8, v8, 0x4

    .line 356
    .line 357
    if-nez v8, :cond_11

    .line 358
    .line 359
    :cond_e
    invoke-static {v5}, Lka;->i(Lku;)V

    .line 360
    .line 361
    .line 362
    const/16 v8, 0x2000

    .line 363
    .line 364
    invoke-virtual {v5, v8}, Lku;->q(I)Z

    .line 365
    .line 366
    .line 367
    move-result v8

    .line 368
    invoke-virtual {v5}, Lku;->d()Ljava/util/List;

    .line 369
    .line 370
    .line 371
    invoke-static {v5}, Lka;->o(Lku;)Lcsb;

    .line 372
    .line 373
    .line 374
    move-result-object v9

    .line 375
    if-eqz v8, :cond_f

    .line 376
    .line 377
    invoke-virtual {p0, v5, v9}, Landroid/support/v7/widget/RecyclerView;->aJ(Lku;Lcsb;)V

    .line 378
    .line 379
    .line 380
    goto :goto_9

    .line 381
    :cond_f
    invoke-virtual {v7, v5}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v8

    .line 385
    check-cast v8, Llx;

    .line 386
    .line 387
    if-nez v8, :cond_10

    .line 388
    .line 389
    invoke-static {}, Llx;->a()Llx;

    .line 390
    .line 391
    .line 392
    move-result-object v8

    .line 393
    invoke-virtual {v7, v5, v8}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    :cond_10
    iget v5, v8, Llx;->b:I

    .line 397
    .line 398
    or-int/2addr v5, v6

    .line 399
    iput v5, v8, Llx;->b:I

    .line 400
    .line 401
    iput-object v9, v8, Llx;->c:Lcsb;

    .line 402
    .line 403
    :cond_11
    :goto_9
    add-int/lit8 v4, v4, 0x1

    .line 404
    .line 405
    goto :goto_8

    .line 406
    :cond_12
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->y()V

    .line 407
    .line 408
    .line 409
    goto :goto_a

    .line 410
    :cond_13
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->y()V

    .line 411
    .line 412
    .line 413
    :goto_a
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 417
    .line 418
    .line 419
    iput v6, v0, Lkr;->d:I

    .line 420
    .line 421
    return-void
.end method

.method private final aO()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 8
    .line 9
    const/4 v1, 0x6

    .line 10
    invoke-virtual {v0, v1}, Lkr;->b(I)V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 14
    .line 15
    invoke-virtual {v1}, Laeh;->f()V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 19
    .line 20
    invoke-virtual {v1}, Ljx;->gJ()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    iput v1, v0, Lkr;->e:I

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    iput v1, v0, Lkr;->c:I

    .line 28
    .line 29
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->f:Lkm;

    .line 30
    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 34
    .line 35
    iget v3, v3, Ljx;->c:I

    .line 36
    .line 37
    iget-object v2, v2, Lkm;->a:Landroid/os/Parcelable;

    .line 38
    .line 39
    if-eqz v2, :cond_0

    .line 40
    .line 41
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 42
    .line 43
    invoke-virtual {v3, v2}, Lkd;->ah(Landroid/os/Parcelable;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    const/4 v2, 0x0

    .line 47
    iput-object v2, p0, Landroid/support/v7/widget/RecyclerView;->f:Lkm;

    .line 48
    .line 49
    :cond_1
    iput-boolean v1, v0, Lkr;->g:Z

    .line 50
    .line 51
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 52
    .line 53
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 54
    .line 55
    invoke-virtual {v2, v3, v0}, Lkd;->x(Lkj;Lkr;)V

    .line 56
    .line 57
    .line 58
    iput-boolean v1, v0, Lkr;->f:Z

    .line 59
    .line 60
    iget-boolean v2, v0, Lkr;->j:Z

    .line 61
    .line 62
    const/4 v3, 0x1

    .line 63
    if-eqz v2, :cond_2

    .line 64
    .line 65
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 66
    .line 67
    if-eqz v2, :cond_2

    .line 68
    .line 69
    move v2, v3

    .line 70
    goto :goto_0

    .line 71
    :cond_2
    move v2, v1

    .line 72
    :goto_0
    iput-boolean v2, v0, Lkr;->j:Z

    .line 73
    .line 74
    const/4 v2, 0x4

    .line 75
    iput v2, v0, Lkr;->d:I

    .line 76
    .line 77
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 81
    .line 82
    .line 83
    return-void
.end method

.method private final aP([I)V
    .locals 8

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lid;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    const/high16 v3, -0x80000000

    .line 12
    .line 13
    const v4, 0x7fffffff

    .line 14
    .line 15
    .line 16
    move v5, v2

    .line 17
    :goto_0
    if-ge v5, v0, :cond_2

    .line 18
    .line 19
    iget-object v6, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 20
    .line 21
    invoke-virtual {v6, v5}, Lid;->d(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    invoke-static {v6}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    invoke-virtual {v6}, Lku;->A()Z

    .line 30
    .line 31
    .line 32
    move-result v7

    .line 33
    if-nez v7, :cond_1

    .line 34
    .line 35
    invoke-virtual {v6}, Lku;->c()I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    if-ge v6, v4, :cond_0

    .line 40
    .line 41
    move v4, v6

    .line 42
    :cond_0
    if-le v6, v3, :cond_1

    .line 43
    .line 44
    move v3, v6

    .line 45
    :cond_1
    add-int/lit8 v5, v5, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    aput v4, p1, v2

    .line 49
    .line 50
    aput v3, p1, v1

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_3
    const/4 p0, -0x1

    .line 54
    aput p0, p1, v2

    .line 55
    .line 56
    aput p0, p1, v1

    .line 57
    .line 58
    :goto_1
    return-void
.end method

.method private final aQ(Landroid/view/MotionEvent;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget v2, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 10
    .line 11
    if-ne v1, v2, :cond_1

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    :goto_0
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    iput v1, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 23
    .line 24
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    const/high16 v2, 0x3f000000    # 0.5f

    .line 29
    .line 30
    add-float/2addr v1, v2

    .line 31
    float-to-int v1, v1

    .line 32
    iput v1, p0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 33
    .line 34
    iput v1, p0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 35
    .line 36
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    add-float/2addr p1, v2

    .line 41
    float-to-int p1, p1

    .line 42
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 43
    .line 44
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 45
    .line 46
    :cond_1
    return-void
.end method

.method private final aR()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 6
    .line 7
    invoke-virtual {v0}, Laeh;->k()V

    .line 8
    .line 9
    .line 10
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->w:Z

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 15
    .line 16
    invoke-virtual {v0, p0}, Lkd;->cl(Landroid/support/v7/widget/RecyclerView;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aZ()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {v1}, Laeh;->h()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    invoke-virtual {v1}, Laeh;->f()V

    .line 32
    .line 33
    .line 34
    :goto_0
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->M:Z

    .line 35
    .line 36
    const/4 v1, 0x1

    .line 37
    const/4 v2, 0x0

    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->N:Z

    .line 41
    .line 42
    if-nez v0, :cond_2

    .line 43
    .line 44
    move v0, v2

    .line 45
    goto :goto_1

    .line 46
    :cond_2
    move v0, v1

    .line 47
    :goto_1
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 48
    .line 49
    iget-boolean v4, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 50
    .line 51
    if-eqz v4, :cond_5

    .line 52
    .line 53
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 54
    .line 55
    if-eqz v4, :cond_5

    .line 56
    .line 57
    iget-boolean v4, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 58
    .line 59
    if-nez v4, :cond_3

    .line 60
    .line 61
    if-nez v0, :cond_3

    .line 62
    .line 63
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 64
    .line 65
    iget-boolean v5, v5, Lkd;->w:Z

    .line 66
    .line 67
    if-eqz v5, :cond_5

    .line 68
    .line 69
    :cond_3
    if-eqz v4, :cond_4

    .line 70
    .line 71
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 72
    .line 73
    iget-boolean v4, v4, Ljx;->b:Z

    .line 74
    .line 75
    if-eqz v4, :cond_5

    .line 76
    .line 77
    :cond_4
    move v4, v1

    .line 78
    goto :goto_2

    .line 79
    :cond_5
    move v4, v2

    .line 80
    :goto_2
    iput-boolean v4, v3, Lkr;->j:Z

    .line 81
    .line 82
    if-eqz v4, :cond_6

    .line 83
    .line 84
    if-eqz v0, :cond_6

    .line 85
    .line 86
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 87
    .line 88
    if-nez v0, :cond_6

    .line 89
    .line 90
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aZ()Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-nez p0, :cond_7

    .line 95
    .line 96
    :cond_6
    move v1, v2

    .line 97
    :cond_7
    iput-boolean v1, v3, Lkr;->k:Z

    .line 98
    .line 99
    return-void
.end method

.method private final aS()V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 21
    .line 22
    .line 23
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 24
    .line 25
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    or-int/2addr v0, v1

    .line 30
    :cond_1
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 31
    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 35
    .line 36
    .line 37
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 38
    .line 39
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    or-int/2addr v0, v1

    .line 44
    :cond_2
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 45
    .line 46
    if-eqz v1, :cond_3

    .line 47
    .line 48
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 49
    .line 50
    .line 51
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 52
    .line 53
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    or-int/2addr v0, v1

    .line 58
    :cond_3
    if-eqz v0, :cond_4

    .line 59
    .line 60
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->postInvalidateOnAnimation()V

    .line 61
    .line 62
    .line 63
    :cond_4
    return-void
.end method

.method private final aT(Landroid/view/View;Landroid/view/View;)V
    .locals 7

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    move-object v0, p2

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    move-object v0, p1

    .line 6
    :goto_0
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->i:Landroid/graphics/Rect;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-virtual {v4, v3, v3, v1, v2}, Landroid/graphics/Rect;->set(IIII)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    instance-of v1, v0, Lke;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    check-cast v0, Lke;

    .line 29
    .line 30
    iget-boolean v1, v0, Lke;->e:Z

    .line 31
    .line 32
    if-nez v1, :cond_1

    .line 33
    .line 34
    iget-object v0, v0, Lke;->d:Landroid/graphics/Rect;

    .line 35
    .line 36
    iget v1, v4, Landroid/graphics/Rect;->left:I

    .line 37
    .line 38
    iget v2, v0, Landroid/graphics/Rect;->left:I

    .line 39
    .line 40
    sub-int/2addr v1, v2

    .line 41
    iput v1, v4, Landroid/graphics/Rect;->left:I

    .line 42
    .line 43
    iget v1, v4, Landroid/graphics/Rect;->right:I

    .line 44
    .line 45
    iget v2, v0, Landroid/graphics/Rect;->right:I

    .line 46
    .line 47
    add-int/2addr v1, v2

    .line 48
    iput v1, v4, Landroid/graphics/Rect;->right:I

    .line 49
    .line 50
    iget v1, v4, Landroid/graphics/Rect;->top:I

    .line 51
    .line 52
    iget v2, v0, Landroid/graphics/Rect;->top:I

    .line 53
    .line 54
    sub-int/2addr v1, v2

    .line 55
    iput v1, v4, Landroid/graphics/Rect;->top:I

    .line 56
    .line 57
    iget v1, v4, Landroid/graphics/Rect;->bottom:I

    .line 58
    .line 59
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 60
    .line 61
    add-int/2addr v1, v0

    .line 62
    iput v1, v4, Landroid/graphics/Rect;->bottom:I

    .line 63
    .line 64
    :cond_1
    if-eqz p2, :cond_2

    .line 65
    .line 66
    invoke-virtual {p0, p2, v4}, Landroid/support/v7/widget/RecyclerView;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, p1, v4}, Landroid/support/v7/widget/RecyclerView;->offsetRectIntoDescendantCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_2
    const/4 p2, 0x0

    .line 74
    :goto_1
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 75
    .line 76
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 77
    .line 78
    const/4 v2, 0x1

    .line 79
    xor-int/lit8 v5, v0, 0x1

    .line 80
    .line 81
    if-nez p2, :cond_3

    .line 82
    .line 83
    move v6, v2

    .line 84
    move-object v3, p1

    .line 85
    move-object v2, p0

    .line 86
    goto :goto_2

    .line 87
    :cond_3
    move v6, v3

    .line 88
    move-object v2, p0

    .line 89
    move-object v3, p1

    .line 90
    :goto_2
    invoke-virtual/range {v1 .. v6}, Lkd;->bt(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;Landroid/graphics/Rect;ZZ)Z

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method private final aU()V
    .locals 2

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 2
    .line 3
    const-wide/16 v0, -0x1

    .line 4
    .line 5
    iput-wide v0, p0, Lkr;->m:J

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lkr;->l:I

    .line 9
    .line 10
    iput v0, p0, Lkr;->n:I

    .line 11
    .line 12
    return-void
.end method

.method private final aV()V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/VelocityTracker;->clear()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->an(I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aS()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final aW(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkd;->an()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 8
    .line 9
    invoke-virtual {v1}, Lkd;->ao()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    or-int/lit8 v0, v0, 0x2

    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0, v0, p1}, Landroid/support/v7/widget/RecyclerView;->aA(II)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method private final aX()V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkt;->d()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lkd;->v:Lkq;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lkq;->g()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method private final aY(Landroid/view/MotionEvent;)Z
    .locals 7

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x0

    .line 12
    move v4, v3

    .line 13
    :goto_0
    if-ge v4, v2, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    check-cast v5, Lkh;

    .line 20
    .line 21
    invoke-interface {v5, p1}, Lkh;->k(Landroid/view/MotionEvent;)Z

    .line 22
    .line 23
    .line 24
    move-result v6

    .line 25
    if-eqz v6, :cond_0

    .line 26
    .line 27
    const/4 v6, 0x3

    .line 28
    if-eq v1, v6, :cond_0

    .line 29
    .line 30
    iput-object v5, p0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 31
    .line 32
    const/4 v3, 0x1

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    :goto_1
    return v3
.end method

.method private final aZ()Z
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 6
    .line 7
    invoke-virtual {p0}, Lkd;->E()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public static synthetic ap(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->awakenScrollBars()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public static final aw(ILandroid/widget/EdgeEffect;Landroid/widget/EdgeEffect;I)I
    .locals 4

    .line 1
    const/high16 v0, 0x3f000000    # 0.5f

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/high16 v2, 0x40800000    # 4.0f

    .line 5
    .line 6
    if-lez p0, :cond_1

    .line 7
    .line 8
    if-eqz p1, :cond_1

    .line 9
    .line 10
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    cmpl-float v3, v3, v1

    .line 15
    .line 16
    if-eqz v3, :cond_1

    .line 17
    .line 18
    int-to-float p2, p3

    .line 19
    neg-int v1, p0

    .line 20
    int-to-float v1, v1

    .line 21
    mul-float/2addr v1, v2

    .line 22
    neg-int p3, p3

    .line 23
    int-to-float p3, p3

    .line 24
    div-float/2addr p3, v2

    .line 25
    div-float/2addr v1, p2

    .line 26
    invoke-static {p1, v1, v0}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 27
    .line 28
    .line 29
    move-result p2

    .line 30
    mul-float/2addr p3, p2

    .line 31
    invoke-static {p3}, Ljava/lang/Math;->round(F)I

    .line 32
    .line 33
    .line 34
    move-result p2

    .line 35
    if-eq p2, p0, :cond_0

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->finish()V

    .line 38
    .line 39
    .line 40
    :cond_0
    sub-int/2addr p0, p2

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    if-gez p0, :cond_3

    .line 43
    .line 44
    if-eqz p2, :cond_3

    .line 45
    .line 46
    invoke-static {p2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    cmpl-float p1, p1, v1

    .line 51
    .line 52
    if-eqz p1, :cond_3

    .line 53
    .line 54
    int-to-float p1, p3

    .line 55
    int-to-float p3, p0

    .line 56
    mul-float/2addr p3, v2

    .line 57
    div-float v1, p1, v2

    .line 58
    .line 59
    div-float/2addr p3, p1

    .line 60
    invoke-static {p2, p3, v0}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    mul-float/2addr v1, p1

    .line 65
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eq p1, p0, :cond_2

    .line 70
    .line 71
    invoke-virtual {p2}, Landroid/widget/EdgeEffect;->finish()V

    .line 72
    .line 73
    .line 74
    :cond_2
    sub-int/2addr p0, p1

    .line 75
    :cond_3
    :goto_0
    return p0
.end method

.method private final ba(Landroid/widget/EdgeEffect;II)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-gtz p2, :cond_0

    .line 3
    .line 4
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    int-to-float p3, p3

    .line 9
    mul-float/2addr p1, p3

    .line 10
    neg-int p2, p2

    .line 11
    invoke-static {p2}, Ljava/lang/Math;->abs(I)I

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    int-to-float p2, p2

    .line 16
    iget p0, p0, Landroid/support/v7/widget/RecyclerView;->ae:F

    .line 17
    .line 18
    const p3, 0x3eb33333    # 0.35f

    .line 19
    .line 20
    .line 21
    mul-float/2addr p2, p3

    .line 22
    const p3, 0x3c75c28f    # 0.015f

    .line 23
    .line 24
    .line 25
    mul-float/2addr p0, p3

    .line 26
    div-float/2addr p2, p0

    .line 27
    float-to-double p2, p2

    .line 28
    invoke-static {p2, p3}, Ljava/lang/Math;->log(D)D

    .line 29
    .line 30
    .line 31
    move-result-wide p2

    .line 32
    sget v1, Landroid/support/v7/widget/RecyclerView;->ac:F

    .line 33
    .line 34
    float-to-double v1, v1

    .line 35
    const-wide/high16 v3, -0x4010000000000000L    # -1.0

    .line 36
    .line 37
    add-double/2addr v3, v1

    .line 38
    div-double/2addr v1, v3

    .line 39
    mul-double/2addr v1, p2

    .line 40
    float-to-double p2, p0

    .line 41
    invoke-static {v1, v2}, Ljava/lang/Math;->exp(D)D

    .line 42
    .line 43
    .line 44
    move-result-wide v1

    .line 45
    mul-double/2addr p2, v1

    .line 46
    double-to-float p0, p2

    .line 47
    cmpg-float p0, p0, p1

    .line 48
    .line 49
    if-ltz p0, :cond_0

    .line 50
    .line 51
    const/4 v0, 0x0

    .line 52
    :cond_0
    return v0
.end method

.method private final bb(Landroid/content/Context;Ljava/lang/String;Landroid/util/AttributeSet;I)V
    .locals 6

    .line 1
    const-string v0, ": Could not instantiate the LayoutManager: "

    .line 2
    .line 3
    if-eqz p2, :cond_3

    .line 4
    .line 5
    invoke-virtual {p2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_3

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {p2, v1}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const/16 v3, 0x2e

    .line 21
    .line 22
    if-ne v2, v3, :cond_0

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    invoke-virtual {v2, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const-string v2, "."

    .line 42
    .line 43
    invoke-virtual {p2, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-nez v2, :cond_1

    .line 48
    .line 49
    new-instance v2, Ljava/lang/StringBuilder;

    .line 50
    .line 51
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 52
    .line 53
    .line 54
    const-class v4, Landroid/support/v7/widget/RecyclerView;

    .line 55
    .line 56
    invoke-virtual {v4}, Ljava/lang/Class;->getPackage()Ljava/lang/Package;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    invoke-virtual {v4}, Ljava/lang/Package;->getName()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    :cond_1
    :goto_0
    :try_start_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->isInEditMode()Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-eqz v2, :cond_2

    .line 82
    .line 83
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-virtual {v2}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    goto :goto_1

    .line 92
    :cond_2
    invoke-virtual {p1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    :goto_1
    invoke-static {p2, v1, v2}, Ljava/lang/Class;->forName(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    const-class v3, Lkd;

    .line 101
    .line 102
    invoke-virtual {v2, v3}, Ljava/lang/Class;->asSubclass(Ljava/lang/Class;)Ljava/lang/Class;

    .line 103
    .line 104
    .line 105
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_2

    .line 106
    const/4 v3, 0x1

    .line 107
    :try_start_1
    sget-object v4, Landroid/support/v7/widget/RecyclerView;->ad:[Ljava/lang/Class;

    .line 108
    .line 109
    invoke-virtual {v2, v4}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    const/4 v5, 0x4

    .line 114
    new-array v5, v5, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object p1, v5, v1

    .line 117
    .line 118
    aput-object p3, v5, v3

    .line 119
    .line 120
    invoke-static {p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    const/4 p4, 0x2

    .line 125
    aput-object p1, v5, p4

    .line 126
    .line 127
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    const/4 p4, 0x3

    .line 132
    aput-object p1, v5, p4
    :try_end_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1 .. :try_end_1} :catch_6
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_5
    .catch Ljava/lang/InstantiationException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/ClassCastException; {:try_start_1 .. :try_end_1} :catch_2

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :catch_0
    move-exception p1

    .line 136
    const/4 v5, 0x0

    .line 137
    :try_start_2
    invoke-virtual {v2, v5}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 138
    .line 139
    .line 140
    move-result-object v4
    :try_end_2
    .catch Ljava/lang/NoSuchMethodException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_2 .. :try_end_2} :catch_6
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/InstantiationException; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/ClassCastException; {:try_start_2 .. :try_end_2} :catch_2

    .line 141
    :goto_2
    :try_start_3
    invoke-virtual {v4, v3}, Ljava/lang/reflect/Constructor;->setAccessible(Z)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v4, v5}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    check-cast p1, Lkd;

    .line 149
    .line 150
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 151
    .line 152
    .line 153
    goto :goto_3

    .line 154
    :catch_1
    move-exception p0

    .line 155
    invoke-virtual {p0, p1}, Ljava/lang/NoSuchMethodException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 156
    .line 157
    .line 158
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 159
    .line 160
    const-string p4, ": Error creating LayoutManager "

    .line 161
    .line 162
    invoke-static {p2, p3, p4}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object p4

    .line 166
    invoke-direct {p1, p4, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 167
    .line 168
    .line 169
    throw p1
    :try_end_3
    .catch Ljava/lang/ClassNotFoundException; {:try_start_3 .. :try_end_3} :catch_6
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/lang/InstantiationException; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/ClassCastException; {:try_start_3 .. :try_end_3} :catch_2

    .line 170
    :catch_2
    move-exception p0

    .line 171
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 172
    .line 173
    const-string p4, ": Class is not a LayoutManager "

    .line 174
    .line 175
    invoke-static {p2, p3, p4}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p2

    .line 179
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 180
    .line 181
    .line 182
    throw p1

    .line 183
    :catch_3
    move-exception p0

    .line 184
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 185
    .line 186
    const-string p4, ": Cannot access non-public constructor "

    .line 187
    .line 188
    invoke-static {p2, p3, p4}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object p2

    .line 192
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 193
    .line 194
    .line 195
    throw p1

    .line 196
    :catch_4
    move-exception p0

    .line 197
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 198
    .line 199
    invoke-static {p2, p3, v0}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object p2

    .line 203
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 204
    .line 205
    .line 206
    throw p1

    .line 207
    :catch_5
    move-exception p0

    .line 208
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 209
    .line 210
    invoke-static {p2, p3, v0}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object p2

    .line 214
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 215
    .line 216
    .line 217
    throw p1

    .line 218
    :catch_6
    move-exception p0

    .line 219
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 220
    .line 221
    const-string p4, ": Unable to find LayoutManager "

    .line 222
    .line 223
    invoke-static {p2, p3, p4}, La;->ch(Ljava/lang/String;Landroid/util/AttributeSet;Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object p2

    .line 227
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    throw p1

    .line 231
    :cond_3
    :goto_3
    return-void
.end method

.method private final bc(Ljx;Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->ag:Lkl;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljx;->ha(La;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 11
    .line 12
    invoke-virtual {v0, p0}, Ljx;->r(Landroid/support/v7/widget/RecyclerView;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->Y()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 19
    .line 20
    invoke-virtual {v0}, Laeh;->k()V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 24
    .line 25
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->ag:Lkl;

    .line 30
    .line 31
    invoke-virtual {p1, v1}, Ljx;->gZ(La;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, p0}, Ljx;->o(Landroid/support/v7/widget/RecyclerView;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 38
    .line 39
    if-eqz p1, :cond_2

    .line 40
    .line 41
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 42
    .line 43
    invoke-virtual {p1, v0, v1}, Lkd;->aZ(Ljx;Ljx;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 47
    .line 48
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 49
    .line 50
    invoke-virtual {p1}, Lkj;->c()V

    .line 51
    .line 52
    .line 53
    const/4 v2, 0x1

    .line 54
    invoke-virtual {p1, v0, v2}, Lkj;->e(Ljx;Z)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1}, Lkj;->p()Lywd;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    invoke-virtual {v3}, Lywd;->m()V

    .line 64
    .line 65
    .line 66
    :cond_3
    if-nez p2, :cond_4

    .line 67
    .line 68
    iget p2, v3, Lywd;->b:I

    .line 69
    .line 70
    if-nez p2, :cond_4

    .line 71
    .line 72
    invoke-virtual {v3}, Lywd;->l()V

    .line 73
    .line 74
    .line 75
    :cond_4
    if-eqz v1, :cond_5

    .line 76
    .line 77
    invoke-virtual {v3}, Lywd;->k()V

    .line 78
    .line 79
    .line 80
    :cond_5
    invoke-virtual {p1}, Lkj;->d()V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 84
    .line 85
    iput-boolean v2, p0, Lkr;->f:Z

    .line 86
    .line 87
    return-void
.end method

.method private final bd()Lcdy;
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->W:Lcdy;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lcdy;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, v1}, Lcdy;-><init>(Landroid/view/View;[B)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->W:Lcdy;

    .line 12
    .line 13
    :cond_0
    return-object v0
.end method

.method public static synthetic hc(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Landroid/support/v7/widget/RecyclerView;->attachViewToParent(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static synthetic hd(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->detachViewFromParent(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static io(Landroid/view/View;)Lku;
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lke;

    .line 10
    .line 11
    iget-object p0, p0, Lke;->c:Lku;

    .line 12
    .line 13
    :goto_0
    return-object p0
.end method

.method public static ip(Landroid/view/View;)Landroid/support/v7/widget/RecyclerView;
    .locals 3

    .line 1
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    instance-of v0, p0, Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 10
    .line 11
    goto :goto_1

    .line 12
    :cond_0
    check-cast p0, Landroid/view/ViewGroup;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    :goto_0
    if-ge v1, v0, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-static {v2}, Landroid/support/v7/widget/RecyclerView;->ip(Landroid/view/View;)Landroid/support/v7/widget/RecyclerView;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    move-object p0, v2

    .line 32
    goto :goto_1

    .line 33
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const/4 p0, 0x0

    .line 37
    :goto_1
    return-object p0
.end method

.method public static synthetic ir(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->setMeasuredDimension(II)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static iu(Lku;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lku;->b:Ljava/lang/ref/WeakReference;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Landroid/view/View;

    .line 10
    .line 11
    :goto_0
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget-object v2, p0, Lku;->a:Landroid/view/View;

    .line 15
    .line 16
    if-eq v0, v2, :cond_2

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    instance-of v2, v0, Landroid/view/View;

    .line 23
    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    check-cast v0, Landroid/view/View;

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    move-object v0, v1

    .line 30
    :goto_1
    goto :goto_0

    .line 31
    :cond_1
    iput-object v1, p0, Lku;->b:Ljava/lang/ref/WeakReference;

    .line 32
    .line 33
    :cond_2
    return-void
.end method

.method public static synthetic p(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->detachViewFromParent(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static synthetic q(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Landroid/support/v7/widget/RecyclerView;->attachViewToParent(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public A()V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final B(II)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    if-lez p1, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    if-gez p1, :cond_1

    .line 36
    .line 37
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 43
    .line 44
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    or-int/2addr v1, p1

    .line 49
    :cond_1
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 50
    .line 51
    if-eqz p1, :cond_2

    .line 52
    .line 53
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    if-nez p1, :cond_2

    .line 58
    .line 59
    if-lez p2, :cond_2

    .line 60
    .line 61
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 64
    .line 65
    .line 66
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 67
    .line 68
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    or-int/2addr v1, p1

    .line 73
    :cond_2
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 74
    .line 75
    if-eqz p1, :cond_3

    .line 76
    .line 77
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 78
    .line 79
    .line 80
    move-result p1

    .line 81
    if-nez p1, :cond_3

    .line 82
    .line 83
    if-gez p2, :cond_3

    .line 84
    .line 85
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 86
    .line 87
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 88
    .line 89
    .line 90
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 91
    .line 92
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    or-int/2addr v1, p1

    .line 97
    :cond_3
    if-eqz v1, :cond_4

    .line 98
    .line 99
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->postInvalidateOnAnimation()V

    .line 100
    .line 101
    .line 102
    :cond_4
    return-void
.end method

.method public final C()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 2
    .line 3
    const-string v1, "RV FullInvalidate"

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 8
    .line 9
    if-nez v0, :cond_4

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 12
    .line 13
    invoke-virtual {v0}, Laeh;->m()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_5

    .line 18
    .line 19
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    invoke-virtual {v0, v2}, Laeh;->l(I)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 29
    .line 30
    const/16 v2, 0xb

    .line 31
    .line 32
    invoke-virtual {v0, v2}, Laeh;->l(I)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_3

    .line 37
    .line 38
    const-string v0, "RV PartialInvalidate"

    .line 39
    .line 40
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 50
    .line 51
    invoke-virtual {v0}, Laeh;->h()V

    .line 52
    .line 53
    .line 54
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 55
    .line 56
    if-nez v0, :cond_2

    .line 57
    .line 58
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 59
    .line 60
    invoke-virtual {v0}, Lid;->a()I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    const/4 v1, 0x0

    .line 65
    :goto_0
    if-ge v1, v0, :cond_1

    .line 66
    .line 67
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 68
    .line 69
    invoke-virtual {v2, v1}, Lid;->d(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-static {v2}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    if-eqz v2, :cond_0

    .line 78
    .line 79
    invoke-virtual {v2}, Lku;->A()Z

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-nez v3, :cond_0

    .line 84
    .line 85
    invoke-virtual {v2}, Lku;->y()Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-eqz v2, :cond_0

    .line 90
    .line 91
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->F()V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 99
    .line 100
    invoke-virtual {v0}, Laeh;->e()V

    .line 101
    .line 102
    .line 103
    :cond_2
    :goto_1
    const/4 v0, 0x1

    .line 104
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 108
    .line 109
    .line 110
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_3
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 115
    .line 116
    invoke-virtual {v0}, Laeh;->m()Z

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    if-eqz v0, :cond_5

    .line 121
    .line 122
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->F()V

    .line 126
    .line 127
    .line 128
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 129
    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_4
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->F()V

    .line 136
    .line 137
    .line 138
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 139
    .line 140
    .line 141
    :cond_5
    :goto_2
    return-void
.end method

.method public final D(II)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/2addr v0, v1

    .line 10
    sget-object v1, Lboz;->a:[I

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/view/View;->getMinimumWidth()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    invoke-static {p1, v0, v1}, Lkd;->az(III)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    add-int/2addr v0, v1

    .line 29
    invoke-virtual {p0}, Landroid/view/View;->getMinimumHeight()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    invoke-static {p2, v0, v1}, Lkd;->az(III)I

    .line 34
    .line 35
    .line 36
    move-result p2

    .line 37
    invoke-virtual {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->setMeasuredDimension(II)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final E(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1, v0}, Ljx;->t(Lku;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    add-int/lit8 v0, v0, -0x1

    .line 23
    .line 24
    :goto_0
    if-ltz v0, :cond_1

    .line 25
    .line 26
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 27
    .line 28
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lkf;

    .line 33
    .line 34
    invoke-interface {v1, p1}, Lkf;->d(Landroid/view/View;)V

    .line 35
    .line 36
    .line 37
    add-int/lit8 v0, v0, -0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    return-void
.end method

.method final F()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 4
    .line 5
    const-string v2, "RecyclerView"

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    const-string v0, "No adapter attached; skipping layout"

    .line 10
    .line 11
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 16
    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    const-string v0, "No layout manager attached; skipping layout"

    .line 20
    .line 21
    invoke-static {v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :cond_1
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    iput-boolean v3, v1, Lkr;->i:Z

    .line 29
    .line 30
    iget-boolean v4, v0, Landroid/support/v7/widget/RecyclerView;->aJ:Z

    .line 31
    .line 32
    const/4 v5, 0x1

    .line 33
    if-eqz v4, :cond_3

    .line 34
    .line 35
    iget v4, v0, Landroid/support/v7/widget/RecyclerView;->aK:I

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    if-ne v4, v6, :cond_2

    .line 42
    .line 43
    iget v4, v0, Landroid/support/v7/widget/RecyclerView;->aL:I

    .line 44
    .line 45
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    if-eq v4, v6, :cond_3

    .line 50
    .line 51
    :cond_2
    move v4, v5

    .line 52
    goto :goto_0

    .line 53
    :cond_3
    move v4, v3

    .line 54
    :goto_0
    iput v3, v0, Landroid/support/v7/widget/RecyclerView;->aK:I

    .line 55
    .line 56
    iput v3, v0, Landroid/support/v7/widget/RecyclerView;->aL:I

    .line 57
    .line 58
    iput-boolean v3, v0, Landroid/support/v7/widget/RecyclerView;->aJ:Z

    .line 59
    .line 60
    iget v6, v1, Lkr;->d:I

    .line 61
    .line 62
    if-ne v6, v5, :cond_4

    .line 63
    .line 64
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aN()V

    .line 65
    .line 66
    .line 67
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 68
    .line 69
    invoke-virtual {v4, v0}, Lkd;->bm(Landroid/support/v7/widget/RecyclerView;)V

    .line 70
    .line 71
    .line 72
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aO()V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_4
    iget-object v6, v0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 77
    .line 78
    iget-object v7, v6, Laeh;->f:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v7, Ljava/util/ArrayList;

    .line 81
    .line 82
    invoke-virtual {v7}, Ljava/util/ArrayList;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v7

    .line 86
    if-nez v7, :cond_5

    .line 87
    .line 88
    iget-object v6, v6, Laeh;->e:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast v6, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-virtual {v6}, Ljava/util/ArrayList;->isEmpty()Z

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    if-eqz v6, :cond_6

    .line 97
    .line 98
    :cond_5
    if-nez v4, :cond_6

    .line 99
    .line 100
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 101
    .line 102
    iget v4, v4, Lkd;->E:I

    .line 103
    .line 104
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    if-ne v4, v6, :cond_6

    .line 109
    .line 110
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 111
    .line 112
    invoke-virtual {v4}, Lkd;->aC()I

    .line 113
    .line 114
    .line 115
    move-result v4

    .line 116
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 117
    .line 118
    .line 119
    move-result v6

    .line 120
    if-ne v4, v6, :cond_6

    .line 121
    .line 122
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 123
    .line 124
    invoke-virtual {v4, v0}, Lkd;->bm(Landroid/support/v7/widget/RecyclerView;)V

    .line 125
    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_6
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 129
    .line 130
    invoke-virtual {v4, v0}, Lkd;->bm(Landroid/support/v7/widget/RecyclerView;)V

    .line 131
    .line 132
    .line 133
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aO()V

    .line 134
    .line 135
    .line 136
    :goto_1
    const/4 v4, 0x4

    .line 137
    invoke-virtual {v1, v4}, Lkr;->b(I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 144
    .line 145
    .line 146
    iput v5, v1, Lkr;->d:I

    .line 147
    .line 148
    iget-boolean v6, v1, Lkr;->j:Z

    .line 149
    .line 150
    const/4 v7, -0x1

    .line 151
    const/4 v8, 0x0

    .line 152
    if-eqz v6, :cond_1b

    .line 153
    .line 154
    iget-object v6, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 155
    .line 156
    invoke-virtual {v6}, Lid;->a()I

    .line 157
    .line 158
    .line 159
    move-result v6

    .line 160
    add-int/2addr v6, v7

    .line 161
    :goto_2
    if-ltz v6, :cond_12

    .line 162
    .line 163
    iget-object v9, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 164
    .line 165
    invoke-virtual {v9, v6}, Lid;->d(I)Landroid/view/View;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    invoke-static {v9}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    invoke-virtual {v9}, Lku;->A()Z

    .line 174
    .line 175
    .line 176
    move-result v10

    .line 177
    if-nez v10, :cond_7

    .line 178
    .line 179
    invoke-virtual {v0, v9}, Landroid/support/v7/widget/RecyclerView;->ij(Lku;)J

    .line 180
    .line 181
    .line 182
    move-result-wide v10

    .line 183
    new-instance v12, Lcsb;

    .line 184
    .line 185
    invoke-direct {v12, v8}, Lcsb;-><init>([C)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v12, v9}, Lcsb;->g(Lku;)V

    .line 189
    .line 190
    .line 191
    iget-object v13, v0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 192
    .line 193
    iget-object v14, v13, Lapc;->b:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast v14, Lbah;

    .line 196
    .line 197
    invoke-virtual {v14, v10, v11}, Lbah;->d(J)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v14

    .line 201
    check-cast v14, Lku;

    .line 202
    .line 203
    if-eqz v14, :cond_10

    .line 204
    .line 205
    invoke-virtual {v14}, Lku;->A()Z

    .line 206
    .line 207
    .line 208
    move-result v15

    .line 209
    if-nez v15, :cond_10

    .line 210
    .line 211
    invoke-virtual {v13, v14}, Lapc;->k(Lku;)Z

    .line 212
    .line 213
    .line 214
    move-result v15

    .line 215
    invoke-virtual {v13, v9}, Lapc;->k(Lku;)Z

    .line 216
    .line 217
    .line 218
    move-result v16

    .line 219
    if-eqz v15, :cond_8

    .line 220
    .line 221
    if-ne v14, v9, :cond_8

    .line 222
    .line 223
    invoke-virtual {v13, v9, v12}, Lapc;->t(Lku;Lcsb;)V

    .line 224
    .line 225
    .line 226
    :cond_7
    move/from16 v17, v7

    .line 227
    .line 228
    goto/16 :goto_4

    .line 229
    .line 230
    :cond_8
    move/from16 v17, v7

    .line 231
    .line 232
    invoke-virtual {v13, v14, v4}, Lapc;->s(Lku;I)Lcsb;

    .line 233
    .line 234
    .line 235
    move-result-object v7

    .line 236
    invoke-virtual {v13, v9, v12}, Lapc;->t(Lku;Lcsb;)V

    .line 237
    .line 238
    .line 239
    const/16 v12, 0x8

    .line 240
    .line 241
    invoke-virtual {v13, v9, v12}, Lapc;->s(Lku;I)Lcsb;

    .line 242
    .line 243
    .line 244
    move-result-object v12

    .line 245
    if-nez v7, :cond_c

    .line 246
    .line 247
    iget-object v7, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 248
    .line 249
    invoke-virtual {v7}, Lid;->a()I

    .line 250
    .line 251
    .line 252
    move-result v7

    .line 253
    move v12, v3

    .line 254
    :goto_3
    if-ge v12, v7, :cond_b

    .line 255
    .line 256
    iget-object v13, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 257
    .line 258
    invoke-virtual {v13, v12}, Lid;->d(I)Landroid/view/View;

    .line 259
    .line 260
    .line 261
    move-result-object v13

    .line 262
    invoke-static {v13}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 263
    .line 264
    .line 265
    move-result-object v13

    .line 266
    if-eq v13, v9, :cond_a

    .line 267
    .line 268
    invoke-virtual {v0, v13}, Landroid/support/v7/widget/RecyclerView;->ij(Lku;)J

    .line 269
    .line 270
    .line 271
    move-result-wide v15

    .line 272
    cmp-long v15, v15, v10

    .line 273
    .line 274
    if-nez v15, :cond_a

    .line 275
    .line 276
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 277
    .line 278
    const-string v2, " \n View Holder 2:"

    .line 279
    .line 280
    if-eqz v1, :cond_9

    .line 281
    .line 282
    iget-boolean v1, v1, Ljx;->b:Z

    .line 283
    .line 284
    if-eqz v1, :cond_9

    .line 285
    .line 286
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 287
    .line 288
    new-instance v3, Ljava/lang/StringBuilder;

    .line 289
    .line 290
    const-string v4, "Two different ViewHolders have the same stable ID. Stable IDs in your adapter MUST BE unique and SHOULD NOT change.\n ViewHolder 1:"

    .line 291
    .line 292
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v3, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 296
    .line 297
    .line 298
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 299
    .line 300
    .line 301
    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 302
    .line 303
    .line 304
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 309
    .line 310
    .line 311
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    throw v1

    .line 319
    :cond_9
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 320
    .line 321
    new-instance v3, Ljava/lang/StringBuilder;

    .line 322
    .line 323
    const-string v4, "Two different ViewHolders have the same change ID. This might happen due to inconsistent Adapter update events or if the LayoutManager lays out the same View multiple times.\n ViewHolder 1:"

    .line 324
    .line 325
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {v3, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 335
    .line 336
    .line 337
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 342
    .line 343
    .line 344
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    throw v1

    .line 352
    :cond_a
    add-int/lit8 v12, v12, 0x1

    .line 353
    .line 354
    goto :goto_3

    .line 355
    :cond_b
    new-instance v7, Ljava/lang/StringBuilder;

    .line 356
    .line 357
    const-string v10, "Problem while matching changed view holders with the newones. The pre-layout information for the change holder "

    .line 358
    .line 359
    invoke-direct {v7, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v7, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 363
    .line 364
    .line 365
    const-string v10, " cannot be found but it is necessary for "

    .line 366
    .line 367
    invoke-virtual {v7, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 368
    .line 369
    .line 370
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 371
    .line 372
    .line 373
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v9

    .line 377
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 378
    .line 379
    .line 380
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 381
    .line 382
    .line 383
    move-result-object v7

    .line 384
    invoke-static {v2, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 385
    .line 386
    .line 387
    goto :goto_4

    .line 388
    :cond_c
    invoke-virtual {v14, v3}, Lku;->n(Z)V

    .line 389
    .line 390
    .line 391
    if-eqz v15, :cond_d

    .line 392
    .line 393
    invoke-virtual {v0, v14}, Landroid/support/v7/widget/RecyclerView;->he(Lku;)V

    .line 394
    .line 395
    .line 396
    :cond_d
    if-eq v14, v9, :cond_f

    .line 397
    .line 398
    if-eqz v16, :cond_e

    .line 399
    .line 400
    invoke-virtual {v0, v9}, Landroid/support/v7/widget/RecyclerView;->he(Lku;)V

    .line 401
    .line 402
    .line 403
    :cond_e
    iput-object v9, v14, Lku;->h:Lku;

    .line 404
    .line 405
    invoke-virtual {v0, v14}, Landroid/support/v7/widget/RecyclerView;->he(Lku;)V

    .line 406
    .line 407
    .line 408
    iget-object v10, v0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 409
    .line 410
    invoke-virtual {v10, v14}, Lkj;->l(Lku;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {v9, v3}, Lku;->n(Z)V

    .line 414
    .line 415
    .line 416
    iput-object v14, v9, Lku;->i:Lku;

    .line 417
    .line 418
    :cond_f
    iget-object v10, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 419
    .line 420
    invoke-virtual {v10, v14, v9, v7, v12}, Lka;->l(Lku;Lku;Lcsb;Lcsb;)Z

    .line 421
    .line 422
    .line 423
    move-result v7

    .line 424
    if-eqz v7, :cond_11

    .line 425
    .line 426
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->W()V

    .line 427
    .line 428
    .line 429
    goto :goto_4

    .line 430
    :cond_10
    move/from16 v17, v7

    .line 431
    .line 432
    invoke-virtual {v13, v9, v12}, Lapc;->t(Lku;Lcsb;)V

    .line 433
    .line 434
    .line 435
    :cond_11
    :goto_4
    add-int/lit8 v6, v6, -0x1

    .line 436
    .line 437
    move/from16 v7, v17

    .line 438
    .line 439
    goto/16 :goto_2

    .line 440
    .line 441
    :cond_12
    move/from16 v17, v7

    .line 442
    .line 443
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 444
    .line 445
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->aP:Lacjv;

    .line 446
    .line 447
    iget-object v2, v2, Lapc;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast v2, Lbar;

    .line 450
    .line 451
    iget v6, v2, Lbar;->d:I

    .line 452
    .line 453
    add-int/lit8 v6, v6, -0x1

    .line 454
    .line 455
    :goto_5
    if-ltz v6, :cond_1c

    .line 456
    .line 457
    invoke-virtual {v2, v6}, Lbar;->d(I)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    move-result-object v7

    .line 461
    check-cast v7, Lku;

    .line 462
    .line 463
    invoke-virtual {v2, v6}, Lbar;->e(I)Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    move-result-object v9

    .line 467
    check-cast v9, Llx;

    .line 468
    .line 469
    iget v10, v9, Llx;->b:I

    .line 470
    .line 471
    and-int/lit8 v11, v10, 0x3

    .line 472
    .line 473
    const/4 v12, 0x3

    .line 474
    if-ne v11, v12, :cond_13

    .line 475
    .line 476
    invoke-virtual {v4, v7}, Lacjv;->aD(Lku;)V

    .line 477
    .line 478
    .line 479
    goto :goto_6

    .line 480
    :cond_13
    and-int/lit8 v11, v10, 0x1

    .line 481
    .line 482
    if-eqz v11, :cond_15

    .line 483
    .line 484
    iget-object v10, v9, Llx;->c:Lcsb;

    .line 485
    .line 486
    if-nez v10, :cond_14

    .line 487
    .line 488
    invoke-virtual {v4, v7}, Lacjv;->aD(Lku;)V

    .line 489
    .line 490
    .line 491
    goto :goto_6

    .line 492
    :cond_14
    iget-object v11, v9, Llx;->d:Lcsb;

    .line 493
    .line 494
    invoke-virtual {v4, v7, v10, v11}, Lacjv;->aF(Lku;Lcsb;Lcsb;)V

    .line 495
    .line 496
    .line 497
    goto :goto_6

    .line 498
    :cond_15
    and-int/lit8 v11, v10, 0xe

    .line 499
    .line 500
    const/16 v12, 0xe

    .line 501
    .line 502
    if-ne v11, v12, :cond_16

    .line 503
    .line 504
    iget-object v10, v9, Llx;->c:Lcsb;

    .line 505
    .line 506
    iget-object v11, v9, Llx;->d:Lcsb;

    .line 507
    .line 508
    invoke-virtual {v4, v7, v10, v11}, Lacjv;->aE(Lku;Lcsb;Lcsb;)V

    .line 509
    .line 510
    .line 511
    goto :goto_6

    .line 512
    :cond_16
    and-int/lit8 v11, v10, 0xc

    .line 513
    .line 514
    const/16 v12, 0xc

    .line 515
    .line 516
    if-ne v11, v12, :cond_18

    .line 517
    .line 518
    iget-object v10, v9, Llx;->c:Lcsb;

    .line 519
    .line 520
    iget-object v11, v9, Llx;->d:Lcsb;

    .line 521
    .line 522
    invoke-virtual {v7, v3}, Lku;->n(Z)V

    .line 523
    .line 524
    .line 525
    iget-object v12, v4, Lacjv;->a:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast v12, Landroid/support/v7/widget/RecyclerView;

    .line 528
    .line 529
    iget-boolean v13, v12, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 530
    .line 531
    if-eqz v13, :cond_17

    .line 532
    .line 533
    iget-object v13, v12, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 534
    .line 535
    invoke-virtual {v13, v7, v7, v10, v11}, Lka;->l(Lku;Lku;Lcsb;Lcsb;)Z

    .line 536
    .line 537
    .line 538
    move-result v7

    .line 539
    if-eqz v7, :cond_1a

    .line 540
    .line 541
    invoke-virtual {v12}, Landroid/support/v7/widget/RecyclerView;->W()V

    .line 542
    .line 543
    .line 544
    goto :goto_6

    .line 545
    :cond_17
    iget-object v13, v12, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 546
    .line 547
    invoke-virtual {v13, v7, v10, v11}, Lka;->n(Lku;Lcsb;Lcsb;)Z

    .line 548
    .line 549
    .line 550
    move-result v7

    .line 551
    if-eqz v7, :cond_1a

    .line 552
    .line 553
    invoke-virtual {v12}, Landroid/support/v7/widget/RecyclerView;->W()V

    .line 554
    .line 555
    .line 556
    goto :goto_6

    .line 557
    :cond_18
    and-int/lit8 v11, v10, 0x4

    .line 558
    .line 559
    if-eqz v11, :cond_19

    .line 560
    .line 561
    iget-object v10, v9, Llx;->c:Lcsb;

    .line 562
    .line 563
    invoke-virtual {v4, v7, v10, v8}, Lacjv;->aF(Lku;Lcsb;Lcsb;)V

    .line 564
    .line 565
    .line 566
    goto :goto_6

    .line 567
    :cond_19
    and-int/lit8 v10, v10, 0x8

    .line 568
    .line 569
    if-eqz v10, :cond_1a

    .line 570
    .line 571
    iget-object v10, v9, Llx;->c:Lcsb;

    .line 572
    .line 573
    iget-object v11, v9, Llx;->d:Lcsb;

    .line 574
    .line 575
    invoke-virtual {v4, v7, v10, v11}, Lacjv;->aE(Lku;Lcsb;Lcsb;)V

    .line 576
    .line 577
    .line 578
    :cond_1a
    :goto_6
    invoke-static {v9}, Llx;->b(Llx;)V

    .line 579
    .line 580
    .line 581
    add-int/lit8 v6, v6, -0x1

    .line 582
    .line 583
    goto :goto_5

    .line 584
    :cond_1b
    move/from16 v17, v7

    .line 585
    .line 586
    :cond_1c
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 587
    .line 588
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 589
    .line 590
    invoke-virtual {v2, v4}, Lkd;->bg(Lkj;)V

    .line 591
    .line 592
    .line 593
    iget v2, v1, Lkr;->e:I

    .line 594
    .line 595
    iput v2, v1, Lkr;->b:I

    .line 596
    .line 597
    iput-boolean v3, v0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 598
    .line 599
    iput-boolean v3, v0, Landroid/support/v7/widget/RecyclerView;->w:Z

    .line 600
    .line 601
    iput-boolean v3, v1, Lkr;->j:Z

    .line 602
    .line 603
    iput-boolean v3, v1, Lkr;->k:Z

    .line 604
    .line 605
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 606
    .line 607
    iput-boolean v3, v2, Lkd;->w:Z

    .line 608
    .line 609
    iget-object v2, v4, Lkj;->b:Ljava/util/ArrayList;

    .line 610
    .line 611
    if-eqz v2, :cond_1d

    .line 612
    .line 613
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 614
    .line 615
    .line 616
    :cond_1d
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 617
    .line 618
    iget-boolean v6, v2, Lkd;->B:Z

    .line 619
    .line 620
    if-eqz v6, :cond_1e

    .line 621
    .line 622
    iput v3, v2, Lkd;->A:I

    .line 623
    .line 624
    iput-boolean v3, v2, Lkd;->B:Z

    .line 625
    .line 626
    invoke-virtual {v4}, Lkj;->m()V

    .line 627
    .line 628
    .line 629
    :cond_1e
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 630
    .line 631
    invoke-virtual {v2, v1}, Lkd;->y(Lkr;)V

    .line 632
    .line 633
    .line 634
    invoke-virtual {v0, v5}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 635
    .line 636
    .line 637
    invoke-virtual {v0, v3}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 638
    .line 639
    .line 640
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 641
    .line 642
    invoke-virtual {v2}, Lapc;->h()V

    .line 643
    .line 644
    .line 645
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->aE:[I

    .line 646
    .line 647
    aget v4, v2, v3

    .line 648
    .line 649
    aget v6, v2, v5

    .line 650
    .line 651
    invoke-direct {v0, v2}, Landroid/support/v7/widget/RecyclerView;->aP([I)V

    .line 652
    .line 653
    .line 654
    aget v7, v2, v3

    .line 655
    .line 656
    if-ne v7, v4, :cond_1f

    .line 657
    .line 658
    aget v2, v2, v5

    .line 659
    .line 660
    if-eq v2, v6, :cond_20

    .line 661
    .line 662
    :cond_1f
    invoke-virtual {v0, v3, v3}, Landroid/support/v7/widget/RecyclerView;->H(II)V

    .line 663
    .line 664
    .line 665
    :cond_20
    iget-boolean v2, v0, Landroid/support/v7/widget/RecyclerView;->aB:Z

    .line 666
    .line 667
    if-eqz v2, :cond_2e

    .line 668
    .line 669
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 670
    .line 671
    if-eqz v2, :cond_2e

    .line 672
    .line 673
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hasFocus()Z

    .line 674
    .line 675
    .line 676
    move-result v2

    .line 677
    if-eqz v2, :cond_2e

    .line 678
    .line 679
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getDescendantFocusability()I

    .line 680
    .line 681
    .line 682
    move-result v2

    .line 683
    const/high16 v4, 0x60000

    .line 684
    .line 685
    if-eq v2, v4, :cond_2e

    .line 686
    .line 687
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getDescendantFocusability()I

    .line 688
    .line 689
    .line 690
    move-result v2

    .line 691
    const/high16 v4, 0x20000

    .line 692
    .line 693
    if-ne v2, v4, :cond_21

    .line 694
    .line 695
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->isFocused()Z

    .line 696
    .line 697
    .line 698
    move-result v2

    .line 699
    if-nez v2, :cond_2e

    .line 700
    .line 701
    :cond_21
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->isFocused()Z

    .line 702
    .line 703
    .line 704
    move-result v2

    .line 705
    if-nez v2, :cond_22

    .line 706
    .line 707
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getFocusedChild()Landroid/view/View;

    .line 708
    .line 709
    .line 710
    move-result-object v2

    .line 711
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 712
    .line 713
    invoke-virtual {v4, v2}, Lid;->k(Landroid/view/View;)Z

    .line 714
    .line 715
    .line 716
    move-result v2

    .line 717
    if-eqz v2, :cond_2e

    .line 718
    .line 719
    :cond_22
    iget-wide v4, v1, Lkr;->m:J

    .line 720
    .line 721
    const-wide/16 v6, -0x1

    .line 722
    .line 723
    cmp-long v2, v4, v6

    .line 724
    .line 725
    if-eqz v2, :cond_25

    .line 726
    .line 727
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 728
    .line 729
    iget-boolean v9, v2, Ljx;->b:Z

    .line 730
    .line 731
    if-eqz v9, :cond_25

    .line 732
    .line 733
    if-eqz v2, :cond_25

    .line 734
    .line 735
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 736
    .line 737
    invoke-virtual {v2}, Lid;->b()I

    .line 738
    .line 739
    .line 740
    move-result v2

    .line 741
    move v9, v3

    .line 742
    move-object v10, v8

    .line 743
    :goto_7
    if-ge v9, v2, :cond_26

    .line 744
    .line 745
    iget-object v11, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 746
    .line 747
    invoke-virtual {v11, v9}, Lid;->e(I)Landroid/view/View;

    .line 748
    .line 749
    .line 750
    move-result-object v11

    .line 751
    invoke-static {v11}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 752
    .line 753
    .line 754
    move-result-object v11

    .line 755
    if-eqz v11, :cond_24

    .line 756
    .line 757
    invoke-virtual {v11}, Lku;->v()Z

    .line 758
    .line 759
    .line 760
    move-result v12

    .line 761
    if-nez v12, :cond_24

    .line 762
    .line 763
    iget-wide v12, v11, Lku;->e:J

    .line 764
    .line 765
    cmp-long v12, v12, v4

    .line 766
    .line 767
    if-nez v12, :cond_24

    .line 768
    .line 769
    iget-object v10, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 770
    .line 771
    iget-object v12, v11, Lku;->a:Landroid/view/View;

    .line 772
    .line 773
    invoke-virtual {v10, v12}, Lid;->k(Landroid/view/View;)Z

    .line 774
    .line 775
    .line 776
    move-result v10

    .line 777
    if-eqz v10, :cond_23

    .line 778
    .line 779
    move-object v10, v11

    .line 780
    goto :goto_8

    .line 781
    :cond_23
    move-object v10, v11

    .line 782
    goto :goto_9

    .line 783
    :cond_24
    :goto_8
    add-int/lit8 v9, v9, 0x1

    .line 784
    .line 785
    goto :goto_7

    .line 786
    :cond_25
    move-object v10, v8

    .line 787
    :cond_26
    :goto_9
    if-eqz v10, :cond_27

    .line 788
    .line 789
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 790
    .line 791
    iget-object v4, v10, Lku;->a:Landroid/view/View;

    .line 792
    .line 793
    invoke-virtual {v2, v4}, Lid;->k(Landroid/view/View;)Z

    .line 794
    .line 795
    .line 796
    move-result v2

    .line 797
    if-nez v2, :cond_27

    .line 798
    .line 799
    invoke-virtual {v4}, Landroid/view/View;->hasFocusable()Z

    .line 800
    .line 801
    .line 802
    move-result v2

    .line 803
    if-eqz v2, :cond_27

    .line 804
    .line 805
    move-object v8, v4

    .line 806
    goto :goto_c

    .line 807
    :cond_27
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 808
    .line 809
    invoke-virtual {v2}, Lid;->a()I

    .line 810
    .line 811
    .line 812
    move-result v2

    .line 813
    if-lez v2, :cond_2c

    .line 814
    .line 815
    iget v2, v1, Lkr;->l:I

    .line 816
    .line 817
    move/from16 v4, v17

    .line 818
    .line 819
    if-eq v2, v4, :cond_28

    .line 820
    .line 821
    move v3, v2

    .line 822
    :cond_28
    invoke-virtual {v1}, Lkr;->a()I

    .line 823
    .line 824
    .line 825
    move-result v2

    .line 826
    move v4, v3

    .line 827
    :goto_a
    if-ge v4, v2, :cond_2a

    .line 828
    .line 829
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 830
    .line 831
    .line 832
    move-result-object v5

    .line 833
    if-eqz v5, :cond_2a

    .line 834
    .line 835
    iget-object v5, v5, Lku;->a:Landroid/view/View;

    .line 836
    .line 837
    invoke-virtual {v5}, Landroid/view/View;->hasFocusable()Z

    .line 838
    .line 839
    .line 840
    move-result v9

    .line 841
    if-eqz v9, :cond_29

    .line 842
    .line 843
    move-object v8, v5

    .line 844
    goto :goto_c

    .line 845
    :cond_29
    add-int/lit8 v4, v4, 0x1

    .line 846
    .line 847
    goto :goto_a

    .line 848
    :cond_2a
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 849
    .line 850
    .line 851
    move-result v2

    .line 852
    const/16 v17, -0x1

    .line 853
    .line 854
    add-int/lit8 v2, v2, -0x1

    .line 855
    .line 856
    :goto_b
    if-ltz v2, :cond_2c

    .line 857
    .line 858
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 859
    .line 860
    .line 861
    move-result-object v3

    .line 862
    if-eqz v3, :cond_2c

    .line 863
    .line 864
    iget-object v3, v3, Lku;->a:Landroid/view/View;

    .line 865
    .line 866
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 867
    .line 868
    .line 869
    move-result v4

    .line 870
    if-eqz v4, :cond_2b

    .line 871
    .line 872
    move-object v8, v3

    .line 873
    goto :goto_c

    .line 874
    :cond_2b
    add-int/lit8 v2, v2, -0x1

    .line 875
    .line 876
    goto :goto_b

    .line 877
    :cond_2c
    :goto_c
    if-eqz v8, :cond_2e

    .line 878
    .line 879
    iget v1, v1, Lkr;->n:I

    .line 880
    .line 881
    int-to-long v2, v1

    .line 882
    cmp-long v2, v2, v6

    .line 883
    .line 884
    if-eqz v2, :cond_2d

    .line 885
    .line 886
    invoke-virtual {v8, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 887
    .line 888
    .line 889
    move-result-object v1

    .line 890
    if-eqz v1, :cond_2d

    .line 891
    .line 892
    invoke-virtual {v1}, Landroid/view/View;->isFocusable()Z

    .line 893
    .line 894
    .line 895
    move-result v2

    .line 896
    if-eqz v2, :cond_2d

    .line 897
    .line 898
    move-object v8, v1

    .line 899
    :cond_2d
    invoke-virtual {v8}, Landroid/view/View;->requestFocus()Z

    .line 900
    .line 901
    .line 902
    :cond_2e
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aU()V

    .line 903
    .line 904
    .line 905
    return-void
.end method

.method public final G(IIII[II[I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual/range {p0 .. p7}, Lbns;->f(IIII[II[I)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final H(II)V
    .locals 4

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getScrollX()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    sub-int v1, v0, p1

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getScrollY()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    sub-int v3, v2, p2

    .line 18
    .line 19
    invoke-virtual {p0, v0, v2, v1, v3}, Landroid/support/v7/widget/RecyclerView;->onScrollChanged(IIII)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    add-int/lit8 v0, v0, -0x1

    .line 31
    .line 32
    :goto_0
    if-ltz v0, :cond_0

    .line 33
    .line 34
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 35
    .line 36
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Ljz;

    .line 41
    .line 42
    invoke-virtual {v1, p0, p1, p2}, Ljz;->aj(Landroid/support/v7/widget/RecyclerView;II)V

    .line 43
    .line 44
    .line 45
    add-int/lit8 v0, v0, -0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 49
    .line 50
    add-int/lit8 p1, p1, -0x1

    .line 51
    .line 52
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 53
    .line 54
    return-void
.end method

.method public final I()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aN:Ljz;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljz;->n(Landroid/support/v7/widget/RecyclerView;)Landroid/widget/EdgeEffect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 12
    .line 13
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    sub-int/2addr v1, v2

    .line 26
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    sub-int/2addr v1, v2

    .line 31
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    sub-int/2addr v2, v3

    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    sub-int/2addr v2, p0

    .line 45
    invoke-virtual {v0, v1, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {v0, v1, p0}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method public final J()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aN:Ljz;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljz;->n(Landroid/support/v7/widget/RecyclerView;)Landroid/widget/EdgeEffect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 12
    .line 13
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    sub-int/2addr v1, v2

    .line 26
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    sub-int/2addr v1, v2

    .line 31
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    sub-int/2addr v2, v3

    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    sub-int/2addr v2, p0

    .line 45
    invoke-virtual {v0, v1, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {v0, v1, p0}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method public final K()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aN:Ljz;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljz;->n(Landroid/support/v7/widget/RecyclerView;)Landroid/widget/EdgeEffect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 12
    .line 13
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    sub-int/2addr v1, v2

    .line 26
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    sub-int/2addr v1, v2

    .line 31
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    sub-int/2addr v2, v3

    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    sub-int/2addr v2, p0

    .line 45
    invoke-virtual {v0, v1, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {v0, v1, p0}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method public final L()V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aN:Ljz;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljz;->n(Landroid/support/v7/widget/RecyclerView;)Landroid/widget/EdgeEffect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 12
    .line 13
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    sub-int/2addr v1, v2

    .line 26
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    sub-int/2addr v1, v2

    .line 31
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    sub-int/2addr v2, v3

    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    sub-int/2addr v2, p0

    .line 45
    invoke-virtual {v0, v1, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {v0, v1, p0}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method final M(Lkr;)V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 7
    .line 8
    iget-object p0, p0, Lkt;->a:Landroid/widget/OverScroller;

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/widget/OverScroller;->getFinalX()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    invoke-virtual {p0}, Landroid/widget/OverScroller;->getCurrX()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    sub-int/2addr v0, v1

    .line 19
    iput v0, p1, Lkr;->o:I

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/widget/OverScroller;->getFinalY()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    invoke-virtual {p0}, Landroid/widget/OverScroller;->getCurrY()I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    sub-int/2addr v0, p0

    .line 30
    iput v0, p1, Lkr;->p:I

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 p0, 0x0

    .line 34
    iput p0, p1, Lkr;->o:I

    .line 35
    .line 36
    iput p0, p1, Lkr;->p:I

    .line 37
    .line 38
    :goto_0
    return-void
.end method

.method final O()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 3
    .line 4
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 5
    .line 6
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 7
    .line 8
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 9
    .line 10
    return-void
.end method

.method public final P()V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const-string v1, "Cannot invalidate item decorations during a scroll or layout"

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lkd;->ab(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->R()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final Q(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lkd;->aj(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->awakenScrollBars()Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final R()V
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lid;->b()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    const/4 v3, 0x1

    .line 10
    if-ge v2, v0, :cond_0

    .line 11
    .line 12
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 13
    .line 14
    invoke-virtual {v4, v2}, Lid;->e(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    check-cast v4, Lke;

    .line 23
    .line 24
    iput-boolean v3, v4, Lke;->e:Z

    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 30
    .line 31
    iget-object p0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    :goto_1
    if-ge v1, v0, :cond_2

    .line 38
    .line 39
    invoke-virtual {p0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lku;

    .line 44
    .line 45
    iget-object v2, v2, Lku;->a:Landroid/view/View;

    .line 46
    .line 47
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lke;

    .line 52
    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    iput-boolean v3, v2, Lke;->e:Z

    .line 56
    .line 57
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    return-void
.end method

.method public final S(IIZ)V
    .locals 7

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lid;->b()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    add-int v2, p1, p2

    .line 9
    .line 10
    const/16 v3, 0x8

    .line 11
    .line 12
    if-ge v1, v0, :cond_2

    .line 13
    .line 14
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 15
    .line 16
    invoke-virtual {v4, v1}, Lid;->e(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    invoke-static {v4}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    if-eqz v4, :cond_1

    .line 25
    .line 26
    invoke-virtual {v4}, Lku;->A()Z

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    if-nez v5, :cond_1

    .line 31
    .line 32
    iget v5, v4, Lku;->c:I

    .line 33
    .line 34
    const/4 v6, 0x1

    .line 35
    if-lt v5, v2, :cond_0

    .line 36
    .line 37
    neg-int v2, p2

    .line 38
    invoke-virtual {v4, v2, p3}, Lku;->k(IZ)V

    .line 39
    .line 40
    .line 41
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 42
    .line 43
    iput-boolean v6, v2, Lkr;->f:Z

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_0
    if-lt v5, p1, :cond_1

    .line 47
    .line 48
    neg-int v2, p2

    .line 49
    add-int/lit8 v5, p1, -0x1

    .line 50
    .line 51
    invoke-virtual {v4, v3}, Lku;->f(I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v4, v2, p3}, Lku;->k(IZ)V

    .line 55
    .line 56
    .line 57
    iput v5, v4, Lku;->c:I

    .line 58
    .line 59
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 60
    .line 61
    iput-boolean v6, v2, Lkr;->f:Z

    .line 62
    .line 63
    :cond_1
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 67
    .line 68
    iget-object v1, v0, Lkj;->c:Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    add-int/lit8 v4, v4, -0x1

    .line 75
    .line 76
    :goto_2
    if-ltz v4, :cond_5

    .line 77
    .line 78
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    check-cast v5, Lku;

    .line 83
    .line 84
    if-eqz v5, :cond_4

    .line 85
    .line 86
    iget v6, v5, Lku;->c:I

    .line 87
    .line 88
    if-lt v6, v2, :cond_3

    .line 89
    .line 90
    neg-int v6, p2

    .line 91
    invoke-virtual {v5, v6, p3}, Lku;->k(IZ)V

    .line 92
    .line 93
    .line 94
    goto :goto_3

    .line 95
    :cond_3
    if-lt v6, p1, :cond_4

    .line 96
    .line 97
    invoke-virtual {v5, v3}, Lku;->f(I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0, v4}, Lkj;->h(I)V

    .line 101
    .line 102
    .line 103
    :cond_4
    :goto_3
    add-int/lit8 v4, v4, -0x1

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 107
    .line 108
    .line 109
    return-void
.end method

.method public final T()V
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 6
    .line 7
    return-void
.end method

.method public final U(Z)V
    .locals 5

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    add-int/2addr v0, v1

    .line 5
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 6
    .line 7
    if-gtz v0, :cond_3

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 11
    .line 12
    if-eqz p1, :cond_3

    .line 13
    .line 14
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->aq:I

    .line 15
    .line 16
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->aq:I

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->at()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-static {}, Landroid/view/accessibility/AccessibilityEvent;->obtain()Landroid/view/accessibility/AccessibilityEvent;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    const/16 v2, 0x800

    .line 31
    .line 32
    invoke-virtual {v0, v2}, Landroid/view/accessibility/AccessibilityEvent;->setEventType(I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, p1}, Landroid/view/accessibility/AccessibilityEvent;->setContentChangeTypes(I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->sendAccessibilityEventUnchecked(Landroid/view/accessibility/AccessibilityEvent;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->R:Ljava/util/List;

    .line 42
    .line 43
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    add-int/2addr v0, v1

    .line 48
    :goto_0
    if-ltz v0, :cond_2

    .line 49
    .line 50
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    check-cast v2, Lku;

    .line 55
    .line 56
    iget-object v3, v2, Lku;->a:Landroid/view/View;

    .line 57
    .line 58
    invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    if-ne v4, p0, :cond_1

    .line 63
    .line 64
    invoke-virtual {v2}, Lku;->A()Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    if-nez v4, :cond_1

    .line 69
    .line 70
    iget v4, v2, Lku;->p:I

    .line 71
    .line 72
    if-eq v4, v1, :cond_1

    .line 73
    .line 74
    invoke-virtual {v3, v4}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 75
    .line 76
    .line 77
    iput v1, v2, Lku;->p:I

    .line 78
    .line 79
    :cond_1
    add-int/lit8 v0, v0, -0x1

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 83
    .line 84
    .line 85
    :cond_3
    return-void
.end method

.method public V(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final W()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->O:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aI:Ljava/lang/Runnable;

    .line 10
    .line 11
    sget-object v1, Lboz;->a:[I

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->O:Z

    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final X(Z)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->w:Z

    .line 2
    .line 3
    or-int/2addr v0, p1

    .line 4
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->w:Z

    .line 5
    .line 6
    const/4 p1, 0x1

    .line 7
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 8
    .line 9
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 10
    .line 11
    invoke-virtual {p1}, Lid;->b()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/4 v0, 0x0

    .line 16
    move v1, v0

    .line 17
    :goto_0
    const/4 v2, 0x6

    .line 18
    if-ge v1, p1, :cond_1

    .line 19
    .line 20
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 21
    .line 22
    invoke-virtual {v3, v1}, Lid;->e(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-static {v3}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    invoke-virtual {v3}, Lku;->A()Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-nez v4, :cond_0

    .line 37
    .line 38
    invoke-virtual {v3, v2}, Lku;->f(I)V

    .line 39
    .line 40
    .line 41
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->R()V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 48
    .line 49
    iget-object p1, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    :goto_1
    if-ge v0, v1, :cond_3

    .line 56
    .line 57
    invoke-virtual {p1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    check-cast v3, Lku;

    .line 62
    .line 63
    if-eqz v3, :cond_2

    .line 64
    .line 65
    invoke-virtual {v3, v2}, Lku;->f(I)V

    .line 66
    .line 67
    .line 68
    const/4 v4, 0x0

    .line 69
    invoke-virtual {v3, v4}, Lku;->e(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_3
    iget-object p1, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 76
    .line 77
    iget-object p1, p1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 78
    .line 79
    if-eqz p1, :cond_4

    .line 80
    .line 81
    iget-boolean p1, p1, Ljx;->b:Z

    .line 82
    .line 83
    if-nez p1, :cond_5

    .line 84
    .line 85
    :cond_4
    invoke-virtual {p0}, Lkj;->g()V

    .line 86
    .line 87
    .line 88
    :cond_5
    return-void
.end method

.method public final Y()V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lka;->d()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Lkd;->bf(Lkj;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lkd;->bg(Lkj;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 23
    .line 24
    invoke-virtual {p0}, Lkj;->c()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final Z(I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->aE(I)Ljz;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->aF(Ljz;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 16
    .line 17
    new-instance v1, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string p1, " is an invalid index for size "

    .line 26
    .line 27
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0
.end method

.method public final aA(II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1, p2}, Lbns;->h(II)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final aB(Ljx;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->suppressLayout(Z)V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-direct {p0, p1, v0}, Landroid/support/v7/widget/RecyclerView;->bc(Ljx;Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->X(Z)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public aC(Ljz;)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public aD(Ljz;)V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final aE(I)Ljz;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljz;

    .line 14
    .line 15
    return-object p0

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 17
    .line 18
    new-instance v1, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    const-string p1, " is an invalid index for size "

    .line 27
    .line 28
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    throw p0
.end method

.method public final aF(Ljz;)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string v1, "Cannot remove item decoration during a scroll  or layout"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lkd;->ab(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getOverScrollMode()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    const/4 v0, 0x2

    .line 26
    if-ne p1, v0, :cond_1

    .line 27
    .line 28
    const/4 p1, 0x1

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const/4 p1, 0x0

    .line 31
    :goto_0
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->setWillNotDraw(Z)V

    .line 32
    .line 33
    .line 34
    :cond_2
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->R()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final aG(Ljz;)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string v1, "Cannot add item decoration during a scroll  or layout"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lkd;->ab(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->setWillNotDraw(Z)V

    .line 20
    .line 21
    .line 22
    :cond_1
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->R()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final aH()Lywd;
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkj;->p()Lywd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final aI(Lywd;)V
    .locals 3

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 2
    .line 3
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-virtual {p0, v1, v2}, Lkj;->e(Ljx;Z)V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lkj;->h:Lywd;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v1}, Lywd;->m()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput-object p1, p0, Lkj;->h:Lywd;

    .line 19
    .line 20
    iget-object p1, p0, Lkj;->h:Lywd;

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    invoke-virtual {p1}, Lywd;->k()V

    .line 29
    .line 30
    .line 31
    :cond_1
    invoke-virtual {p0}, Lkj;->d()V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final aJ(Lku;Lcsb;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    const/16 v1, 0x2000

    .line 3
    .line 4
    invoke-virtual {p1, v0, v1}, Lku;->m(II)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 8
    .line 9
    iget-boolean v0, v0, Lkr;->h:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Lku;->y()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1}, Lku;->v()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Lku;->A()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ij(Lku;)J

    .line 32
    .line 33
    .line 34
    move-result-wide v0

    .line 35
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 36
    .line 37
    invoke-virtual {v2, v0, v1, p1}, Lapc;->g(JLku;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 41
    .line 42
    invoke-virtual {p0, p1, p2}, Lapc;->u(Lku;Lcsb;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final aa(Lkf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final ab(Lkh;)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 7
    .line 8
    if-ne v0, p1, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final ac(II[I)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 5
    .line 6
    .line 7
    const-string v0, "RV Scroll"

    .line 8
    .line 9
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->M(Lkr;)V

    .line 15
    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 21
    .line 22
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 23
    .line 24
    invoke-virtual {v2, p1, v3, v0}, Lkd;->h(ILkj;Lkr;)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move p1, v1

    .line 30
    :goto_0
    if-eqz p2, :cond_1

    .line 31
    .line 32
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 33
    .line 34
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 35
    .line 36
    invoke-virtual {v2, p2, v3, v0}, Lkd;->i(ILkj;Lkr;)I

    .line 37
    .line 38
    .line 39
    move-result p2

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    move p2, v1

    .line 42
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 46
    .line 47
    invoke-virtual {v0}, Lid;->a()I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    move v2, v1

    .line 52
    :goto_2
    if-ge v2, v0, :cond_4

    .line 53
    .line 54
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 55
    .line 56
    invoke-virtual {v3, v2}, Lid;->d(I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    if-eqz v4, :cond_3

    .line 65
    .line 66
    iget-object v4, v4, Lku;->i:Lku;

    .line 67
    .line 68
    if-eqz v4, :cond_3

    .line 69
    .line 70
    invoke-virtual {v3}, Landroid/view/View;->getLeft()I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    invoke-virtual {v3}, Landroid/view/View;->getTop()I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    iget-object v4, v4, Lku;->a:Landroid/view/View;

    .line 79
    .line 80
    invoke-virtual {v4}, Landroid/view/View;->getLeft()I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    if-ne v5, v6, :cond_2

    .line 85
    .line 86
    invoke-virtual {v4}, Landroid/view/View;->getTop()I

    .line 87
    .line 88
    .line 89
    move-result v6

    .line 90
    if-eq v3, v6, :cond_3

    .line 91
    .line 92
    :cond_2
    invoke-virtual {v4}, Landroid/view/View;->getWidth()I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    add-int/2addr v6, v5

    .line 97
    invoke-virtual {v4}, Landroid/view/View;->getHeight()I

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    add-int/2addr v7, v3

    .line 102
    invoke-virtual {v4, v5, v3, v6, v7}, Landroid/view/View;->layout(IIII)V

    .line 103
    .line 104
    .line 105
    :cond_3
    add-int/lit8 v2, v2, 0x1

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_4
    const/4 v0, 0x1

    .line 109
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 113
    .line 114
    .line 115
    if-eqz p3, :cond_5

    .line 116
    .line 117
    aput p1, p3, v1

    .line 118
    .line 119
    aput p2, p3, v0

    .line 120
    .line 121
    :cond_5
    return-void
.end method

.method public final ad(I)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    const-string p0, "RecyclerView"

    .line 13
    .line 14
    const-string p1, "Cannot scroll to position a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 15
    .line 16
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {v0, p1}, Lkd;->aj(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->awakenScrollBars()Z

    .line 24
    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method

.method public final addFocusables(Ljava/util/ArrayList;II)V
    .locals 2

    .line 1
    sget-boolean v0, Landroid/support/v7/widget/RecyclerView;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->isFocusable()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_4

    .line 10
    .line 11
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->an:Z

    .line 12
    .line 13
    if-nez v0, :cond_4

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hasFocus()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->am:Z

    .line 22
    .line 23
    if-eqz v0, :cond_4

    .line 24
    .line 25
    :cond_0
    const/4 v0, 0x2

    .line 26
    const/4 v1, 0x1

    .line 27
    if-eq p2, v0, :cond_1

    .line 28
    .line 29
    if-ne p2, v1, :cond_4

    .line 30
    .line 31
    move p2, v1

    .line 32
    :cond_1
    if-ne p2, v0, :cond_2

    .line 33
    .line 34
    invoke-virtual {p1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    :cond_2
    invoke-super {p0, p1, p2, p3}, Landroid/view/ViewGroup;->addFocusables(Ljava/util/ArrayList;II)V

    .line 38
    .line 39
    .line 40
    if-ne p2, v1, :cond_3

    .line 41
    .line 42
    invoke-virtual {p1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    :cond_3
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->al:Ljava/lang/Runnable;

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 48
    .line 49
    .line 50
    iput-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 51
    .line 52
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_4
    invoke-super {p0, p1, p2, p3}, Landroid/view/ViewGroup;->addFocusables(Ljava/util/ArrayList;II)V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void
.end method

.method public final ae(Lkw;)V
    .locals 0

    .line 1
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->P:Lkw;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public af(Ljx;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->suppressLayout(Z)V

    .line 3
    .line 4
    .line 5
    invoke-direct {p0, p1, v0}, Landroid/support/v7/widget/RecyclerView;->bc(Ljx;Z)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->X(Z)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final ag(Lka;)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lka;->d()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    iput-object v1, v0, Lka;->a:Lacjv;

    .line 12
    .line 13
    :cond_0
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->aO:Lacjv;

    .line 18
    .line 19
    iput-object p0, p1, Lka;->a:Lacjv;

    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final ah(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 2
    .line 3
    iput p1, p0, Lkj;->e:I

    .line 4
    .line 5
    invoke-virtual {p0}, Lkj;->m()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public ai(Lkd;)V
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eq p1, v0, :cond_7

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 9
    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lka;->d()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 20
    .line 21
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lkd;->bf(Lkj;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lkd;->bg(Lkj;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1}, Lkj;->c()V

    .line 32
    .line 33
    .line 34
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 35
    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 39
    .line 40
    invoke-virtual {v0, p0, v1}, Lkd;->aW(Landroid/support/v7/widget/RecyclerView;Lkj;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 44
    .line 45
    const/4 v1, 0x0

    .line 46
    invoke-virtual {v0, v1}, Lkd;->bq(Landroid/support/v7/widget/RecyclerView;)V

    .line 47
    .line 48
    .line 49
    iput-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 53
    .line 54
    invoke-virtual {v0}, Lkj;->c()V

    .line 55
    .line 56
    .line 57
    :goto_0
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 58
    .line 59
    iget-object v1, v0, Lid;->a:Lic;

    .line 60
    .line 61
    invoke-virtual {v1}, Lic;->d()V

    .line 62
    .line 63
    .line 64
    iget-object v1, v0, Lid;->b:Ljava/util/List;

    .line 65
    .line 66
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    add-int/lit8 v2, v2, -0x1

    .line 71
    .line 72
    :goto_1
    if-ltz v2, :cond_3

    .line 73
    .line 74
    iget-object v3, v0, Lid;->e:Lacjv;

    .line 75
    .line 76
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    check-cast v4, Landroid/view/View;

    .line 81
    .line 82
    invoke-virtual {v3, v4}, Lacjv;->aB(Landroid/view/View;)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v1, v2}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    add-int/lit8 v2, v2, -0x1

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_3
    iget-object v0, v0, Lid;->e:Lacjv;

    .line 92
    .line 93
    invoke-virtual {v0}, Lacjv;->ay()I

    .line 94
    .line 95
    .line 96
    move-result v1

    .line 97
    const/4 v2, 0x0

    .line 98
    :goto_2
    if-ge v2, v1, :cond_4

    .line 99
    .line 100
    invoke-virtual {v0, v2}, Lacjv;->aA(I)Landroid/view/View;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    iget-object v4, v0, Lacjv;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v4, Landroid/support/v7/widget/RecyclerView;

    .line 107
    .line 108
    invoke-virtual {v4, v3}, Landroid/support/v7/widget/RecyclerView;->E(Landroid/view/View;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v3}, Landroid/view/View;->clearAnimation()V

    .line 112
    .line 113
    .line 114
    add-int/lit8 v2, v2, 0x1

    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_4
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 120
    .line 121
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->removeAllViews()V

    .line 122
    .line 123
    .line 124
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 125
    .line 126
    if-eqz p1, :cond_6

    .line 127
    .line 128
    iget-object v0, p1, Lkd;->u:Landroid/support/v7/widget/RecyclerView;

    .line 129
    .line 130
    if-nez v0, :cond_5

    .line 131
    .line 132
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 133
    .line 134
    invoke-virtual {p1, p0}, Lkd;->bq(Landroid/support/v7/widget/RecyclerView;)V

    .line 135
    .line 136
    .line 137
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 138
    .line 139
    if-eqz p1, :cond_6

    .line 140
    .line 141
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 142
    .line 143
    invoke-virtual {p1, p0}, Lkd;->aV(Landroid/support/v7/widget/RecyclerView;)V

    .line 144
    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 148
    .line 149
    new-instance v0, Ljava/lang/StringBuilder;

    .line 150
    .line 151
    const-string v1, "LayoutManager "

    .line 152
    .line 153
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    const-string v1, " is already attached to a RecyclerView:"

    .line 160
    .line 161
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    iget-object p1, p1, Lkd;->u:Landroid/support/v7/widget/RecyclerView;

    .line 165
    .line 166
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    throw p0

    .line 181
    :cond_6
    :goto_3
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 182
    .line 183
    invoke-virtual {p1}, Lkj;->m()V

    .line 184
    .line 185
    .line 186
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 187
    .line 188
    .line 189
    :cond_7
    return-void
.end method

.method public final aj(I)V
    .locals 3

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 2
    .line 3
    if-eq p1, v0, :cond_5

    .line 4
    .line 5
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->af:Z

    .line 6
    .line 7
    const-string v1, "RecyclerView#drag"

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-ne p1, v2, :cond_1

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    invoke-static {v1, p1}, Lblw;->a(Ljava/lang/String;I)V

    .line 19
    .line 20
    .line 21
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->af:Z

    .line 22
    .line 23
    :cond_0
    move p1, v2

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    if-eqz v0, :cond_2

    .line 26
    .line 27
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-static {v1, v0}, Lblw;->b(Ljava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->af:Z

    .line 36
    .line 37
    :cond_2
    :goto_0
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 38
    .line 39
    const/4 v0, 0x2

    .line 40
    if-eq p1, v0, :cond_3

    .line 41
    .line 42
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aX()V

    .line 43
    .line 44
    .line 45
    :cond_3
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 46
    .line 47
    if-eqz v0, :cond_4

    .line 48
    .line 49
    invoke-virtual {v0, p1}, Lkd;->bd(I)V

    .line 50
    .line 51
    .line 52
    :cond_4
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->V(I)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 56
    .line 57
    if-eqz v0, :cond_5

    .line 58
    .line 59
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    add-int/lit8 v0, v0, -0x1

    .line 64
    .line 65
    :goto_1
    if-ltz v0, :cond_5

    .line 66
    .line 67
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->aD:Ljava/util/List;

    .line 68
    .line 69
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Ljz;

    .line 74
    .line 75
    invoke-virtual {v1, p0, p1}, Ljz;->o(Landroid/support/v7/widget/RecyclerView;I)V

    .line 76
    .line 77
    .line 78
    add-int/lit8 v0, v0, -0x1

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_5
    return-void
.end method

.method public final ak(I)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const-string p0, "RecyclerView"

    .line 10
    .line 11
    const-string p1, "Cannot smooth scroll without a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 12
    .line 13
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {v0, p0, p1}, Lkd;->ay(Landroid/support/v7/widget/RecyclerView;I)V

    .line 18
    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method

.method public final al()V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    add-int/2addr v0, v1

    .line 5
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final am(Z)V
    .locals 4

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-gtz v0, :cond_0

    .line 5
    .line 6
    iput v1, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 7
    .line 8
    move v0, v1

    .line 9
    :cond_0
    const/4 v2, 0x0

    .line 10
    if-nez p1, :cond_1

    .line 11
    .line 12
    iget-boolean v3, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 13
    .line 14
    if-nez v3, :cond_1

    .line 15
    .line 16
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 17
    .line 18
    :cond_1
    if-ne v0, v1, :cond_3

    .line 19
    .line 20
    if-eqz p1, :cond_2

    .line 21
    .line 22
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 23
    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 27
    .line 28
    if-nez p1, :cond_2

    .line 29
    .line 30
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 31
    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 35
    .line 36
    if-eqz p1, :cond_2

    .line 37
    .line 38
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->F()V

    .line 39
    .line 40
    .line 41
    :cond_2
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 42
    .line 43
    if-nez p1, :cond_3

    .line 44
    .line 45
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 46
    .line 47
    :cond_3
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 48
    .line 49
    add-int/lit8 p1, p1, -0x1

    .line 50
    .line 51
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 52
    .line 53
    return-void
.end method

.method public final an(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Lbns;->b(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final ao()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 3
    .line 4
    .line 5
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aX()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public aq(II[I[II)Z
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual/range {p0 .. p5}, Lbns;->e(II[I[II)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final ar(IIII)Z
    .locals 6

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const-string p0, "RecyclerView"

    .line 7
    .line 8
    const-string p1, "Cannot fling without a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 9
    .line 10
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 11
    .line 12
    .line 13
    return v1

    .line 14
    :cond_0
    iget-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 15
    .line 16
    if-nez v2, :cond_14

    .line 17
    .line 18
    invoke-virtual {v0}, Lkd;->an()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 23
    .line 24
    invoke-virtual {v2}, Lkd;->ao()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-ge v3, p3, :cond_2

    .line 35
    .line 36
    :cond_1
    move p1, v1

    .line 37
    :cond_2
    if-eqz v2, :cond_3

    .line 38
    .line 39
    invoke-static {p2}, Ljava/lang/Math;->abs(I)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-ge v3, p3, :cond_4

    .line 44
    .line 45
    :cond_3
    move p2, v1

    .line 46
    :cond_4
    if-nez p1, :cond_5

    .line 47
    .line 48
    if-eqz p2, :cond_14

    .line 49
    .line 50
    move p1, v1

    .line 51
    :cond_5
    const/4 p3, 0x0

    .line 52
    if-eqz p1, :cond_8

    .line 53
    .line 54
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 55
    .line 56
    if-eqz v3, :cond_6

    .line 57
    .line 58
    invoke-static {v3}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    cmpl-float v3, v3, p3

    .line 63
    .line 64
    if-eqz v3, :cond_6

    .line 65
    .line 66
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 67
    .line 68
    neg-int v4, p1

    .line 69
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    invoke-direct {p0, v3, v4, v5}, Landroid/support/v7/widget/RecyclerView;->ba(Landroid/widget/EdgeEffect;II)Z

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    if-eqz v3, :cond_7

    .line 78
    .line 79
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 80
    .line 81
    invoke-virtual {p1, v4}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_6
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 86
    .line 87
    if-eqz v3, :cond_8

    .line 88
    .line 89
    invoke-static {v3}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    cmpl-float v3, v3, p3

    .line 94
    .line 95
    if-eqz v3, :cond_8

    .line 96
    .line 97
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 98
    .line 99
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    invoke-direct {p0, v3, p1, v4}, Landroid/support/v7/widget/RecyclerView;->ba(Landroid/widget/EdgeEffect;II)Z

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    if-eqz v3, :cond_7

    .line 108
    .line 109
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 110
    .line 111
    invoke-virtual {v3, p1}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 112
    .line 113
    .line 114
    :goto_0
    move p1, v1

    .line 115
    :cond_7
    move v3, p1

    .line 116
    move p1, v1

    .line 117
    goto :goto_1

    .line 118
    :cond_8
    move v3, v1

    .line 119
    :goto_1
    if-eqz p2, :cond_b

    .line 120
    .line 121
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 122
    .line 123
    if-eqz v4, :cond_9

    .line 124
    .line 125
    invoke-static {v4}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    cmpl-float v4, v4, p3

    .line 130
    .line 131
    if-eqz v4, :cond_9

    .line 132
    .line 133
    iget-object p3, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 134
    .line 135
    neg-int v4, p2

    .line 136
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 137
    .line 138
    .line 139
    move-result v5

    .line 140
    invoke-direct {p0, p3, v4, v5}, Landroid/support/v7/widget/RecyclerView;->ba(Landroid/widget/EdgeEffect;II)Z

    .line 141
    .line 142
    .line 143
    move-result p3

    .line 144
    if-eqz p3, :cond_a

    .line 145
    .line 146
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 147
    .line 148
    invoke-virtual {p2, v4}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 149
    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_9
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 153
    .line 154
    if-eqz v4, :cond_b

    .line 155
    .line 156
    invoke-static {v4}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    cmpl-float p3, v4, p3

    .line 161
    .line 162
    if-eqz p3, :cond_b

    .line 163
    .line 164
    iget-object p3, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 165
    .line 166
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    invoke-direct {p0, p3, p2, v4}, Landroid/support/v7/widget/RecyclerView;->ba(Landroid/widget/EdgeEffect;II)Z

    .line 171
    .line 172
    .line 173
    move-result p3

    .line 174
    if-eqz p3, :cond_a

    .line 175
    .line 176
    iget-object p3, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 177
    .line 178
    invoke-virtual {p3, p2}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 179
    .line 180
    .line 181
    :goto_2
    move p2, v1

    .line 182
    :cond_a
    move p3, v1

    .line 183
    goto :goto_3

    .line 184
    :cond_b
    move p3, p2

    .line 185
    move p2, v1

    .line 186
    :goto_3
    const/4 v4, 0x1

    .line 187
    if-nez v3, :cond_d

    .line 188
    .line 189
    if-eqz p2, :cond_c

    .line 190
    .line 191
    move v3, v1

    .line 192
    goto :goto_4

    .line 193
    :cond_c
    move p2, v1

    .line 194
    move v3, p2

    .line 195
    goto :goto_5

    .line 196
    :cond_d
    :goto_4
    neg-int v5, p4

    .line 197
    invoke-static {v3, p4}, Ljava/lang/Math;->min(II)I

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    invoke-static {v5, v3}, Ljava/lang/Math;->max(II)I

    .line 202
    .line 203
    .line 204
    move-result v3

    .line 205
    invoke-static {p2, p4}, Ljava/lang/Math;->min(II)I

    .line 206
    .line 207
    .line 208
    move-result p2

    .line 209
    invoke-static {v5, p2}, Ljava/lang/Math;->max(II)I

    .line 210
    .line 211
    .line 212
    move-result p2

    .line 213
    invoke-direct {p0, v4}, Landroid/support/v7/widget/RecyclerView;->aW(I)V

    .line 214
    .line 215
    .line 216
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 217
    .line 218
    invoke-virtual {v5, v3, p2}, Lkt;->a(II)V

    .line 219
    .line 220
    .line 221
    :goto_5
    if-nez p1, :cond_f

    .line 222
    .line 223
    if-nez p3, :cond_e

    .line 224
    .line 225
    if-nez v3, :cond_13

    .line 226
    .line 227
    if-eqz p2, :cond_14

    .line 228
    .line 229
    goto :goto_7

    .line 230
    :cond_e
    move p1, v1

    .line 231
    :cond_f
    int-to-float p2, p1

    .line 232
    int-to-float v3, p3

    .line 233
    invoke-virtual {p0, p2, v3}, Landroid/support/v7/widget/RecyclerView;->dispatchNestedPreFling(FF)Z

    .line 234
    .line 235
    .line 236
    move-result v5

    .line 237
    if-nez v5, :cond_14

    .line 238
    .line 239
    if-nez v0, :cond_10

    .line 240
    .line 241
    if-nez v2, :cond_10

    .line 242
    .line 243
    move v0, v1

    .line 244
    goto :goto_6

    .line 245
    :cond_10
    move v0, v4

    .line 246
    :goto_6
    invoke-virtual {p0, p2, v3, v0}, Landroid/support/v7/widget/RecyclerView;->dispatchNestedFling(FFZ)Z

    .line 247
    .line 248
    .line 249
    iget-object p2, p0, Landroid/support/v7/widget/RecyclerView;->E:Lkg;

    .line 250
    .line 251
    if-eqz p2, :cond_12

    .line 252
    .line 253
    iget-object v2, p2, Lkg;->a:Landroid/support/v7/widget/RecyclerView;

    .line 254
    .line 255
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 256
    .line 257
    if-eqz v3, :cond_12

    .line 258
    .line 259
    iget-object v5, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 260
    .line 261
    if-eqz v5, :cond_12

    .line 262
    .line 263
    iget v2, v2, Landroid/support/v7/widget/RecyclerView;->F:I

    .line 264
    .line 265
    invoke-static {p3}, Ljava/lang/Math;->abs(I)I

    .line 266
    .line 267
    .line 268
    move-result v5

    .line 269
    if-gt v5, v2, :cond_11

    .line 270
    .line 271
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 272
    .line 273
    .line 274
    move-result v5

    .line 275
    if-le v5, v2, :cond_12

    .line 276
    .line 277
    :cond_11
    instance-of v2, v3, Lkp;

    .line 278
    .line 279
    if-eqz v2, :cond_12

    .line 280
    .line 281
    invoke-virtual {p2, v3}, Lkg;->b(Lkd;)Lkq;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    if-eqz v2, :cond_12

    .line 286
    .line 287
    invoke-virtual {p2, v3, p1, p3}, Lkg;->a(Lkd;II)I

    .line 288
    .line 289
    .line 290
    move-result p2

    .line 291
    const/4 v5, -0x1

    .line 292
    if-eq p2, v5, :cond_12

    .line 293
    .line 294
    iput p2, v2, Lkq;->b:I

    .line 295
    .line 296
    invoke-virtual {v3, v2}, Lkd;->br(Lkq;)V

    .line 297
    .line 298
    .line 299
    goto :goto_7

    .line 300
    :cond_12
    if-eqz v0, :cond_14

    .line 301
    .line 302
    neg-int p2, p4

    .line 303
    invoke-direct {p0, v4}, Landroid/support/v7/widget/RecyclerView;->aW(I)V

    .line 304
    .line 305
    .line 306
    invoke-static {p1, p4}, Ljava/lang/Math;->min(II)I

    .line 307
    .line 308
    .line 309
    move-result p1

    .line 310
    invoke-static {p2, p1}, Ljava/lang/Math;->max(II)I

    .line 311
    .line 312
    .line 313
    move-result p1

    .line 314
    invoke-static {p3, p4}, Ljava/lang/Math;->min(II)I

    .line 315
    .line 316
    .line 317
    move-result p3

    .line 318
    invoke-static {p2, p3}, Ljava/lang/Math;->max(II)I

    .line 319
    .line 320
    .line 321
    move-result p2

    .line 322
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 323
    .line 324
    invoke-virtual {p0, p1, p2}, Lkt;->a(II)V

    .line 325
    .line 326
    .line 327
    :cond_13
    :goto_7
    move v1, v4

    .line 328
    :cond_14
    return v1
.end method

.method public final as()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 10
    .line 11
    invoke-virtual {p0}, Laeh;->m()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :goto_0
    return p0
.end method

.method public final at()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->ar:Landroid/view/accessibility/AccessibilityManager;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityManager;->isEnabled()Z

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

.method public final au()Z
    .locals 0

    .line 1
    iget p0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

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

.method final av(IIIILandroid/view/MotionEvent;I)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v8, p1

    .line 4
    .line 5
    move/from16 v9, p2

    .line 6
    .line 7
    move/from16 v10, p3

    .line 8
    .line 9
    move/from16 v11, p4

    .line 10
    .line 11
    move-object/from16 v12, p5

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->C()V

    .line 14
    .line 15
    .line 16
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 17
    .line 18
    const/4 v13, 0x1

    .line 19
    const/4 v14, 0x0

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->Q:[I

    .line 23
    .line 24
    aput v14, v1, v14

    .line 25
    .line 26
    aput v14, v1, v13

    .line 27
    .line 28
    invoke-virtual {v0, v8, v9, v1}, Landroid/support/v7/widget/RecyclerView;->ac(II[I)V

    .line 29
    .line 30
    .line 31
    aget v2, v1, v14

    .line 32
    .line 33
    aget v1, v1, v13

    .line 34
    .line 35
    sub-int v3, v8, v2

    .line 36
    .line 37
    sub-int v4, v9, v1

    .line 38
    .line 39
    move/from16 v19, v2

    .line 40
    .line 41
    move v2, v1

    .line 42
    move/from16 v1, v19

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v1, v14

    .line 46
    move v2, v1

    .line 47
    move v3, v2

    .line 48
    move v4, v3

    .line 49
    :goto_0
    iget-object v5, v0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {v5}, Ljava/util/ArrayList;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-nez v5, :cond_1

    .line 56
    .line 57
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 58
    .line 59
    .line 60
    :cond_1
    iget-object v7, v0, Landroid/support/v7/widget/RecyclerView;->Q:[I

    .line 61
    .line 62
    aput v14, v7, v14

    .line 63
    .line 64
    aput v14, v7, v13

    .line 65
    .line 66
    iget-object v5, v0, Landroid/support/v7/widget/RecyclerView;->aG:[I

    .line 67
    .line 68
    move/from16 v6, p6

    .line 69
    .line 70
    invoke-virtual/range {v0 .. v7}, Landroid/support/v7/widget/RecyclerView;->G(IIII[II[I)V

    .line 71
    .line 72
    .line 73
    aget v6, v7, v14

    .line 74
    .line 75
    sub-int/2addr v3, v6

    .line 76
    aget v7, v7, v13

    .line 77
    .line 78
    sub-int/2addr v4, v7

    .line 79
    if-nez v6, :cond_2

    .line 80
    .line 81
    if-nez v7, :cond_2

    .line 82
    .line 83
    move v6, v14

    .line 84
    goto :goto_1

    .line 85
    :cond_2
    move v6, v13

    .line 86
    :goto_1
    iget v7, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 87
    .line 88
    aget v15, v5, v14

    .line 89
    .line 90
    sub-int/2addr v7, v15

    .line 91
    iput v7, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 92
    .line 93
    iget v7, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 94
    .line 95
    aget v5, v5, v13

    .line 96
    .line 97
    sub-int/2addr v7, v5

    .line 98
    iput v7, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 99
    .line 100
    iget-object v7, v0, Landroid/support/v7/widget/RecyclerView;->aH:[I

    .line 101
    .line 102
    aget v16, v7, v14

    .line 103
    .line 104
    add-int v16, v16, v15

    .line 105
    .line 106
    aput v16, v7, v14

    .line 107
    .line 108
    aget v15, v7, v13

    .line 109
    .line 110
    add-int/2addr v15, v5

    .line 111
    aput v15, v7, v13

    .line 112
    .line 113
    if-eqz v12, :cond_4

    .line 114
    .line 115
    if-eqz v1, :cond_3

    .line 116
    .line 117
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 126
    .line 127
    .line 128
    move-result v15

    .line 129
    invoke-virtual {v5, v7, v15, v10, v1}, Lcdy;->q(IIII)V

    .line 130
    .line 131
    .line 132
    :cond_3
    if-eqz v2, :cond_4

    .line 133
    .line 134
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 143
    .line 144
    .line 145
    move-result v15

    .line 146
    invoke-virtual {v5, v7, v15, v11, v2}, Lcdy;->q(IIII)V

    .line 147
    .line 148
    .line 149
    :cond_4
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getOverScrollMode()I

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    const/4 v7, 0x2

    .line 154
    if-eq v5, v7, :cond_d

    .line 155
    .line 156
    if-eqz v12, :cond_b

    .line 157
    .line 158
    const/16 v5, 0x2002

    .line 159
    .line 160
    invoke-static {v12, v5}, Lbon;->m(Landroid/view/MotionEvent;I)Z

    .line 161
    .line 162
    .line 163
    move-result v5

    .line 164
    if-nez v5, :cond_b

    .line 165
    .line 166
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getX()F

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    int-to-float v3, v3

    .line 171
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getY()F

    .line 172
    .line 173
    .line 174
    move-result v7

    .line 175
    int-to-float v4, v4

    .line 176
    const/4 v15, 0x0

    .line 177
    cmpg-float v16, v3, v15

    .line 178
    .line 179
    const/high16 v17, 0x3f800000    # 1.0f

    .line 180
    .line 181
    if-gez v16, :cond_5

    .line 182
    .line 183
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->J()V

    .line 184
    .line 185
    .line 186
    move/from16 p6, v15

    .line 187
    .line 188
    iget-object v15, v0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 189
    .line 190
    neg-float v14, v3

    .line 191
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 192
    .line 193
    .line 194
    move-result v13

    .line 195
    int-to-float v13, v13

    .line 196
    move/from16 v18, v1

    .line 197
    .line 198
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 199
    .line 200
    .line 201
    move-result v1

    .line 202
    int-to-float v1, v1

    .line 203
    div-float/2addr v7, v1

    .line 204
    sub-float v1, v17, v7

    .line 205
    .line 206
    div-float/2addr v14, v13

    .line 207
    invoke-static {v15, v14, v1}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 208
    .line 209
    .line 210
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 215
    .line 216
    .line 217
    move-result v7

    .line 218
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 219
    .line 220
    .line 221
    move-result v13

    .line 222
    const/4 v14, 0x1

    .line 223
    invoke-virtual {v1, v7, v13, v10, v14}, Lcdy;->p(IIIZ)V

    .line 224
    .line 225
    .line 226
    goto :goto_2

    .line 227
    :cond_5
    move/from16 v18, v1

    .line 228
    .line 229
    move/from16 p6, v15

    .line 230
    .line 231
    cmpl-float v1, v3, p6

    .line 232
    .line 233
    if-lez v1, :cond_6

    .line 234
    .line 235
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->K()V

    .line 236
    .line 237
    .line 238
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 239
    .line 240
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 241
    .line 242
    .line 243
    move-result v13

    .line 244
    int-to-float v13, v13

    .line 245
    div-float v13, v3, v13

    .line 246
    .line 247
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 248
    .line 249
    .line 250
    move-result v14

    .line 251
    int-to-float v14, v14

    .line 252
    div-float/2addr v7, v14

    .line 253
    invoke-static {v1, v13, v7}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 254
    .line 255
    .line 256
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 261
    .line 262
    .line 263
    move-result v7

    .line 264
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 265
    .line 266
    .line 267
    move-result v13

    .line 268
    const/4 v14, 0x0

    .line 269
    invoke-virtual {v1, v7, v13, v10, v14}, Lcdy;->p(IIIZ)V

    .line 270
    .line 271
    .line 272
    :goto_2
    const/4 v14, 0x1

    .line 273
    goto :goto_3

    .line 274
    :cond_6
    const/4 v14, 0x0

    .line 275
    :goto_3
    cmpg-float v1, v4, p6

    .line 276
    .line 277
    if-gez v1, :cond_7

    .line 278
    .line 279
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->L()V

    .line 280
    .line 281
    .line 282
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 283
    .line 284
    neg-float v3, v4

    .line 285
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 286
    .line 287
    .line 288
    move-result v4

    .line 289
    int-to-float v4, v4

    .line 290
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 291
    .line 292
    .line 293
    move-result v7

    .line 294
    int-to-float v7, v7

    .line 295
    div-float/2addr v5, v7

    .line 296
    div-float/2addr v3, v4

    .line 297
    invoke-static {v1, v3, v5}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 298
    .line 299
    .line 300
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 305
    .line 306
    .line 307
    move-result v3

    .line 308
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 309
    .line 310
    .line 311
    move-result v4

    .line 312
    const/4 v7, 0x1

    .line 313
    invoke-virtual {v1, v3, v4, v11, v7}, Lcdy;->p(IIIZ)V

    .line 314
    .line 315
    .line 316
    const/4 v5, 0x0

    .line 317
    goto :goto_4

    .line 318
    :cond_7
    const/4 v7, 0x1

    .line 319
    cmpl-float v1, v4, p6

    .line 320
    .line 321
    if-lez v1, :cond_8

    .line 322
    .line 323
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->I()V

    .line 324
    .line 325
    .line 326
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 327
    .line 328
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    int-to-float v3, v3

    .line 333
    div-float/2addr v4, v3

    .line 334
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 335
    .line 336
    .line 337
    move-result v3

    .line 338
    int-to-float v3, v3

    .line 339
    div-float/2addr v5, v3

    .line 340
    sub-float v3, v17, v5

    .line 341
    .line 342
    invoke-static {v1, v4, v3}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 343
    .line 344
    .line 345
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->bd()Lcdy;

    .line 346
    .line 347
    .line 348
    move-result-object v1

    .line 349
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 350
    .line 351
    .line 352
    move-result v3

    .line 353
    invoke-virtual {v12}, Landroid/view/MotionEvent;->getSource()I

    .line 354
    .line 355
    .line 356
    move-result v4

    .line 357
    const/4 v5, 0x0

    .line 358
    invoke-virtual {v1, v3, v4, v11, v5}, Lcdy;->p(IIIZ)V

    .line 359
    .line 360
    .line 361
    goto :goto_4

    .line 362
    :cond_8
    const/4 v5, 0x0

    .line 363
    if-nez v14, :cond_9

    .line 364
    .line 365
    cmpl-float v3, v3, p6

    .line 366
    .line 367
    if-nez v3, :cond_9

    .line 368
    .line 369
    if-eqz v1, :cond_a

    .line 370
    .line 371
    :cond_9
    :goto_4
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->postInvalidateOnAnimation()V

    .line 372
    .line 373
    .line 374
    :cond_a
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 375
    .line 376
    const/16 v3, 0x1f

    .line 377
    .line 378
    if-lt v1, v3, :cond_c

    .line 379
    .line 380
    const/high16 v1, 0x400000

    .line 381
    .line 382
    invoke-static {v12, v1}, Lbon;->m(Landroid/view/MotionEvent;I)Z

    .line 383
    .line 384
    .line 385
    move-result v1

    .line 386
    if-eqz v1, :cond_c

    .line 387
    .line 388
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aS()V

    .line 389
    .line 390
    .line 391
    goto :goto_5

    .line 392
    :cond_b
    move/from16 v18, v1

    .line 393
    .line 394
    move v7, v13

    .line 395
    move v5, v14

    .line 396
    :cond_c
    :goto_5
    invoke-virtual/range {p0 .. p2}, Landroid/support/v7/widget/RecyclerView;->B(II)V

    .line 397
    .line 398
    .line 399
    goto :goto_6

    .line 400
    :cond_d
    move/from16 v18, v1

    .line 401
    .line 402
    move v7, v13

    .line 403
    move v5, v14

    .line 404
    :goto_6
    if-nez v18, :cond_f

    .line 405
    .line 406
    if-eqz v2, :cond_e

    .line 407
    .line 408
    move v1, v5

    .line 409
    goto :goto_7

    .line 410
    :cond_e
    move v14, v5

    .line 411
    goto :goto_8

    .line 412
    :cond_f
    move/from16 v1, v18

    .line 413
    .line 414
    :goto_7
    invoke-virtual {v0, v1, v2}, Landroid/support/v7/widget/RecyclerView;->H(II)V

    .line 415
    .line 416
    .line 417
    move v14, v1

    .line 418
    :goto_8
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->awakenScrollBars()Z

    .line 419
    .line 420
    .line 421
    move-result v1

    .line 422
    if-nez v1, :cond_10

    .line 423
    .line 424
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 425
    .line 426
    .line 427
    :cond_10
    if-nez v6, :cond_11

    .line 428
    .line 429
    if-nez v14, :cond_11

    .line 430
    .line 431
    if-nez v2, :cond_11

    .line 432
    .line 433
    move v13, v5

    .line 434
    goto :goto_9

    .line 435
    :cond_11
    move v13, v7

    .line 436
    :goto_9
    return v13
.end method

.method public final ax(IIIILandroid/view/MotionEvent;)V
    .locals 12

    .line 1
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-nez v3, :cond_0

    .line 4
    .line 5
    const-string v0, "RecyclerView"

    .line 6
    .line 7
    const-string v1, "Cannot scroll without a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 8
    .line 9
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    return-void

    .line 13
    :cond_0
    iget-boolean v4, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 14
    .line 15
    if-nez v4, :cond_a

    .line 16
    .line 17
    move-object v4, v3

    .line 18
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->Q:[I

    .line 19
    .line 20
    const/4 v7, 0x0

    .line 21
    aput v7, v3, v7

    .line 22
    .line 23
    const/4 v8, 0x1

    .line 24
    aput v7, v3, v8

    .line 25
    .line 26
    invoke-virtual {v4}, Lkd;->an()Z

    .line 27
    .line 28
    .line 29
    move-result v6

    .line 30
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 31
    .line 32
    invoke-virtual {v4}, Lkd;->ao()Z

    .line 33
    .line 34
    .line 35
    move-result v9

    .line 36
    if-eqz v9, :cond_1

    .line 37
    .line 38
    or-int/lit8 v4, v6, 0x2

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move v4, v6

    .line 42
    :goto_0
    if-nez p5, :cond_2

    .line 43
    .line 44
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    int-to-float v5, v5

    .line 49
    const/high16 v10, 0x40000000    # 2.0f

    .line 50
    .line 51
    div-float/2addr v5, v10

    .line 52
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 53
    .line 54
    .line 55
    move-result v11

    .line 56
    int-to-float v11, v11

    .line 57
    div-float/2addr v11, v10

    .line 58
    goto :goto_1

    .line 59
    :cond_2
    invoke-virtual/range {p5 .. p5}, Landroid/view/MotionEvent;->getY()F

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    invoke-virtual/range {p5 .. p5}, Landroid/view/MotionEvent;->getX()F

    .line 64
    .line 65
    .line 66
    move-result v11

    .line 67
    :goto_1
    invoke-direct {p0, p1, v5}, Landroid/support/v7/widget/RecyclerView;->a(IF)I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    sub-int v10, p1, v5

    .line 72
    .line 73
    invoke-direct {p0, p2, v11}, Landroid/support/v7/widget/RecyclerView;->aK(IF)I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    sub-int v11, p2, v1

    .line 78
    .line 79
    invoke-virtual {p0, v4, v8}, Landroid/support/v7/widget/RecyclerView;->aA(II)V

    .line 80
    .line 81
    .line 82
    if-eq v8, v6, :cond_3

    .line 83
    .line 84
    move v1, v7

    .line 85
    goto :goto_2

    .line 86
    :cond_3
    move v1, v10

    .line 87
    :goto_2
    if-eq v8, v9, :cond_4

    .line 88
    .line 89
    move v2, v7

    .line 90
    goto :goto_3

    .line 91
    :cond_4
    move v2, v11

    .line 92
    :goto_3
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->aG:[I

    .line 93
    .line 94
    const/4 v5, 0x1

    .line 95
    move-object v0, p0

    .line 96
    invoke-virtual/range {v0 .. v5}, Landroid/support/v7/widget/RecyclerView;->aq(II[I[II)Z

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    if-eqz v1, :cond_5

    .line 101
    .line 102
    aget v0, v3, v7

    .line 103
    .line 104
    sub-int/2addr v10, v0

    .line 105
    aget v0, v3, v8

    .line 106
    .line 107
    sub-int/2addr v11, v0

    .line 108
    :cond_5
    if-eq v8, v6, :cond_6

    .line 109
    .line 110
    move v1, v7

    .line 111
    goto :goto_4

    .line 112
    :cond_6
    move v1, v10

    .line 113
    :goto_4
    if-eq v8, v9, :cond_7

    .line 114
    .line 115
    move v2, v7

    .line 116
    goto :goto_5

    .line 117
    :cond_7
    move v2, v11

    .line 118
    :goto_5
    const/4 v6, 0x1

    .line 119
    move-object v0, p0

    .line 120
    move v3, p3

    .line 121
    move/from16 v4, p4

    .line 122
    .line 123
    move-object/from16 v5, p5

    .line 124
    .line 125
    invoke-virtual/range {v0 .. v6}, Landroid/support/v7/widget/RecyclerView;->av(IIIILandroid/view/MotionEvent;I)Z

    .line 126
    .line 127
    .line 128
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 129
    .line 130
    if-eqz v1, :cond_9

    .line 131
    .line 132
    if-nez v10, :cond_8

    .line 133
    .line 134
    if-eqz v11, :cond_9

    .line 135
    .line 136
    goto :goto_6

    .line 137
    :cond_8
    move v7, v10

    .line 138
    :goto_6
    invoke-virtual {v1, p0, v7, v11}, Liz;->a(Landroid/support/v7/widget/RecyclerView;II)V

    .line 139
    .line 140
    .line 141
    :cond_9
    invoke-virtual {p0, v8}, Landroid/support/v7/widget/RecyclerView;->an(I)V

    .line 142
    .line 143
    .line 144
    :cond_a
    return-void
.end method

.method public final ay(Lku;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p2, p1, Lku;->p:I

    .line 8
    .line 9
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->R:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object p0, p1, Lku;->a:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {p0, p2}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public final az(IIIZ)V
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string p0, "RecyclerView"

    .line 6
    .line 7
    const-string p1, "Cannot smooth scroll without a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 8
    .line 9
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 14
    .line 15
    if-nez v1, :cond_8

    .line 16
    .line 17
    invoke-virtual {v0}, Lkd;->an()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x0

    .line 22
    const/4 v2, 0x1

    .line 23
    if-eq v2, v0, :cond_1

    .line 24
    .line 25
    move p1, v1

    .line 26
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 27
    .line 28
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eq v2, v0, :cond_2

    .line 33
    .line 34
    move p2, v1

    .line 35
    :cond_2
    if-nez p1, :cond_3

    .line 36
    .line 37
    if-eqz p2, :cond_8

    .line 38
    .line 39
    move p1, v1

    .line 40
    :cond_3
    const/high16 v0, -0x80000000

    .line 41
    .line 42
    if-eq p3, v0, :cond_4

    .line 43
    .line 44
    if-gtz p3, :cond_4

    .line 45
    .line 46
    invoke-virtual {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_4
    if-eqz p4, :cond_7

    .line 51
    .line 52
    if-eqz p1, :cond_5

    .line 53
    .line 54
    move v1, v2

    .line 55
    :cond_5
    if-eqz p2, :cond_6

    .line 56
    .line 57
    or-int/lit8 v1, v1, 0x2

    .line 58
    .line 59
    :cond_6
    invoke-virtual {p0, v1, v2}, Landroid/support/v7/widget/RecyclerView;->aA(II)V

    .line 60
    .line 61
    .line 62
    :cond_7
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 63
    .line 64
    const/4 p4, 0x0

    .line 65
    invoke-virtual {p0, p1, p2, p3, p4}, Lkt;->c(IIILandroid/view/animation/Interpolator;)V

    .line 66
    .line 67
    .line 68
    :cond_8
    :goto_0
    return-void
.end method

.method public final b(Lku;)I
    .locals 6

    .line 1
    const/16 v0, 0x20c

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lku;->q(I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, -0x1

    .line 8
    if-nez v0, :cond_6

    .line 9
    .line 10
    invoke-virtual {p1}, Lku;->s()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_6

    .line 15
    .line 16
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 17
    .line 18
    iget p1, p1, Lku;->c:I

    .line 19
    .line 20
    iget-object p0, p0, Laeh;->e:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    const/4 v2, 0x0

    .line 29
    :goto_0
    if-ge v2, v0, :cond_5

    .line 30
    .line 31
    invoke-virtual {p0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Lgo;

    .line 36
    .line 37
    iget v4, v3, Lgo;->a:I

    .line 38
    .line 39
    const/4 v5, 0x1

    .line 40
    if-eq v4, v5, :cond_3

    .line 41
    .line 42
    const/4 v5, 0x2

    .line 43
    if-eq v4, v5, :cond_2

    .line 44
    .line 45
    const/16 v5, 0x8

    .line 46
    .line 47
    if-ne v4, v5, :cond_4

    .line 48
    .line 49
    iget v4, v3, Lgo;->b:I

    .line 50
    .line 51
    if-ne v4, p1, :cond_0

    .line 52
    .line 53
    iget p1, v3, Lgo;->d:I

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_0
    if-ge v4, p1, :cond_1

    .line 57
    .line 58
    add-int/lit8 p1, p1, -0x1

    .line 59
    .line 60
    :cond_1
    iget v3, v3, Lgo;->d:I

    .line 61
    .line 62
    if-gt v3, p1, :cond_4

    .line 63
    .line 64
    add-int/lit8 p1, p1, 0x1

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_2
    iget v4, v3, Lgo;->b:I

    .line 68
    .line 69
    if-gt v4, p1, :cond_4

    .line 70
    .line 71
    iget v3, v3, Lgo;->d:I

    .line 72
    .line 73
    add-int/2addr v4, v3

    .line 74
    if-gt v4, p1, :cond_6

    .line 75
    .line 76
    sub-int/2addr p1, v3

    .line 77
    goto :goto_1

    .line 78
    :cond_3
    iget v4, v3, Lgo;->b:I

    .line 79
    .line 80
    if-gt v4, p1, :cond_4

    .line 81
    .line 82
    iget v3, v3, Lgo;->d:I

    .line 83
    .line 84
    add-int/2addr p1, v3

    .line 85
    :cond_4
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_5
    move v1, p1

    .line 89
    :cond_6
    return v1
.end method

.method public final checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lke;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 6
    .line 7
    check-cast p1, Lke;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lkd;->C(Lke;)Z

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

.method public final computeHorizontalScrollExtent()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->an()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->I(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final computeHorizontalScrollOffset()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->an()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->a(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final computeHorizontalScrollRange()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->an()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->b(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final computeVerticalScrollExtent()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->L(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final computeVerticalScrollOffset()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->c(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final computeVerticalScrollRange()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkd;->d(Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final d(Landroid/view/View;)I
    .locals 0

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lku;->c()I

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

.method public final dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 9

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_c

    .line 7
    .line 8
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v0, :cond_b

    .line 12
    .line 13
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/16 v4, 0x7b

    .line 18
    .line 19
    const/16 v5, 0x5c

    .line 20
    .line 21
    const/high16 v6, -0x80000000

    .line 22
    .line 23
    const/16 v7, 0x7a

    .line 24
    .line 25
    const/16 v8, 0x5d

    .line 26
    .line 27
    if-eqz v3, :cond_5

    .line 28
    .line 29
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-eq p1, v5, :cond_3

    .line 34
    .line 35
    if-eq p1, v8, :cond_3

    .line 36
    .line 37
    if-eq p1, v7, :cond_0

    .line 38
    .line 39
    if-ne p1, v4, :cond_b

    .line 40
    .line 41
    :cond_0
    invoke-virtual {v0}, Lkd;->ar()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-ne p1, v7, :cond_1

    .line 46
    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljx;->gJ()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    if-nez v0, :cond_2

    .line 57
    .line 58
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 59
    .line 60
    invoke-virtual {p1}, Ljx;->gJ()I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    :cond_2
    :goto_0
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 65
    .line 66
    .line 67
    goto :goto_2

    .line 68
    :cond_3
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-ne p1, v8, :cond_4

    .line 73
    .line 74
    invoke-virtual {p0, v2, v0, v6, v2}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 75
    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_4
    neg-int p1, v0

    .line 79
    invoke-virtual {p0, v2, p1, v6, v2}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 80
    .line 81
    .line 82
    goto :goto_2

    .line 83
    :cond_5
    invoke-virtual {v0}, Lkd;->an()Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_b

    .line 88
    .line 89
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 90
    .line 91
    .line 92
    move-result p1

    .line 93
    if-eq p1, v5, :cond_9

    .line 94
    .line 95
    if-eq p1, v8, :cond_9

    .line 96
    .line 97
    if-eq p1, v7, :cond_6

    .line 98
    .line 99
    if-ne p1, v4, :cond_b

    .line 100
    .line 101
    :cond_6
    invoke-virtual {v0}, Lkd;->ar()Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-ne p1, v7, :cond_7

    .line 106
    .line 107
    if-eqz v0, :cond_8

    .line 108
    .line 109
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 110
    .line 111
    invoke-virtual {p1}, Ljx;->gJ()I

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    goto :goto_1

    .line 116
    :cond_7
    if-nez v0, :cond_8

    .line 117
    .line 118
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 119
    .line 120
    invoke-virtual {p1}, Ljx;->gJ()I

    .line 121
    .line 122
    .line 123
    move-result v2

    .line 124
    :cond_8
    :goto_1
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 125
    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_9
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    if-ne p1, v8, :cond_a

    .line 133
    .line 134
    invoke-virtual {p0, v0, v2, v6, v2}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 135
    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_a
    neg-int p1, v0

    .line 139
    invoke-virtual {p0, p1, v2, v6, v2}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 140
    .line 141
    .line 142
    goto :goto_2

    .line 143
    :cond_b
    move v1, v2

    .line 144
    :cond_c
    :goto_2
    return v1
.end method

.method public final dispatchNestedFling(FFZ)Z
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1, p2, p3}, Lbns;->c(FFZ)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final dispatchNestedPreFling(FF)Z
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1, p2}, Lbns;->d(FF)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final dispatchNestedPreScroll(II[I[I)Z
    .locals 6

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v5, 0x0

    .line 6
    move v1, p1

    .line 7
    move v2, p2

    .line 8
    move-object v3, p3

    .line 9
    move-object v4, p4

    .line 10
    invoke-virtual/range {v0 .. v5}, Lbns;->e(II[I[II)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public final dispatchNestedScroll(IIII[I)Z
    .locals 8

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v6, 0x0

    .line 6
    const/4 v7, 0x0

    .line 7
    move v1, p1

    .line 8
    move v2, p2

    .line 9
    move v3, p3

    .line 10
    move v4, p4

    .line 11
    move-object v5, p5

    .line 12
    invoke-virtual/range {v0 .. v7}, Lbns;->f(IIII[II[I)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final dispatchPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->onPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method

.method protected final dispatchRestoreInstanceState(Landroid/util/SparseArray;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->dispatchThawSelfOnly(Landroid/util/SparseArray;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method protected final dispatchSaveInstanceState(Landroid/util/SparseArray;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->dispatchFreezeSelfOnly(Landroid/util/SparseArray;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 8

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->draw(Landroid/graphics/Canvas;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    if-ge v3, v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    check-cast v4, Ljz;

    .line 19
    .line 20
    invoke-virtual {v4, p1, p0}, Ljz;->j(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V

    .line 21
    .line 22
    .line 23
    add-int/lit8 v3, v3, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 27
    .line 28
    const/4 v3, 0x1

    .line 29
    if-eqz v1, :cond_3

    .line 30
    .line 31
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_3

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    iget-boolean v4, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 42
    .line 43
    if-eqz v4, :cond_1

    .line 44
    .line 45
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    move v4, v2

    .line 51
    :goto_1
    const/high16 v5, 0x43870000    # 270.0f

    .line 52
    .line 53
    invoke-virtual {p1, v5}, Landroid/graphics/Canvas;->rotate(F)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    neg-int v5, v5

    .line 61
    add-int/2addr v5, v4

    .line 62
    int-to-float v4, v5

    .line 63
    const/4 v5, 0x0

    .line 64
    invoke-virtual {p1, v4, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 65
    .line 66
    .line 67
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 68
    .line 69
    if-eqz v4, :cond_2

    .line 70
    .line 71
    invoke-virtual {v4, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_2

    .line 76
    .line 77
    move v4, v3

    .line 78
    goto :goto_2

    .line 79
    :cond_2
    move v4, v2

    .line 80
    :goto_2
    invoke-virtual {p1, v1}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 81
    .line 82
    .line 83
    goto :goto_3

    .line 84
    :cond_3
    move v4, v2

    .line 85
    :goto_3
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 86
    .line 87
    if-eqz v1, :cond_6

    .line 88
    .line 89
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-nez v1, :cond_6

    .line 94
    .line 95
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    iget-boolean v5, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 100
    .line 101
    if-eqz v5, :cond_4

    .line 102
    .line 103
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    int-to-float v5, v5

    .line 108
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 109
    .line 110
    .line 111
    move-result v6

    .line 112
    int-to-float v6, v6

    .line 113
    invoke-virtual {p1, v5, v6}, Landroid/graphics/Canvas;->translate(FF)V

    .line 114
    .line 115
    .line 116
    :cond_4
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 117
    .line 118
    if-eqz v5, :cond_5

    .line 119
    .line 120
    invoke-virtual {v5, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    if-eqz v5, :cond_5

    .line 125
    .line 126
    move v5, v3

    .line 127
    goto :goto_4

    .line 128
    :cond_5
    move v5, v2

    .line 129
    :goto_4
    or-int/2addr v4, v5

    .line 130
    invoke-virtual {p1, v1}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 131
    .line 132
    .line 133
    :cond_6
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 134
    .line 135
    if-eqz v1, :cond_9

    .line 136
    .line 137
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-nez v1, :cond_9

    .line 142
    .line 143
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 148
    .line 149
    .line 150
    move-result v5

    .line 151
    iget-boolean v6, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 152
    .line 153
    if-eqz v6, :cond_7

    .line 154
    .line 155
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 156
    .line 157
    .line 158
    move-result v6

    .line 159
    goto :goto_5

    .line 160
    :cond_7
    move v6, v2

    .line 161
    :goto_5
    const/high16 v7, 0x42b40000    # 90.0f

    .line 162
    .line 163
    invoke-virtual {p1, v7}, Landroid/graphics/Canvas;->rotate(F)V

    .line 164
    .line 165
    .line 166
    neg-int v5, v5

    .line 167
    int-to-float v6, v6

    .line 168
    int-to-float v5, v5

    .line 169
    invoke-virtual {p1, v6, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 170
    .line 171
    .line 172
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 173
    .line 174
    if-eqz v5, :cond_8

    .line 175
    .line 176
    invoke-virtual {v5, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    if-eqz v5, :cond_8

    .line 181
    .line 182
    move v5, v3

    .line 183
    goto :goto_6

    .line 184
    :cond_8
    move v5, v2

    .line 185
    :goto_6
    or-int/2addr v4, v5

    .line 186
    invoke-virtual {p1, v1}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 187
    .line 188
    .line 189
    :cond_9
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 190
    .line 191
    if-eqz v1, :cond_c

    .line 192
    .line 193
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 194
    .line 195
    .line 196
    move-result v1

    .line 197
    if-nez v1, :cond_c

    .line 198
    .line 199
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    const/high16 v5, 0x43340000    # 180.0f

    .line 204
    .line 205
    invoke-virtual {p1, v5}, Landroid/graphics/Canvas;->rotate(F)V

    .line 206
    .line 207
    .line 208
    iget-boolean v5, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 209
    .line 210
    if-eqz v5, :cond_a

    .line 211
    .line 212
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    neg-int v5, v5

    .line 217
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 218
    .line 219
    .line 220
    move-result v6

    .line 221
    add-int/2addr v5, v6

    .line 222
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 223
    .line 224
    .line 225
    move-result v6

    .line 226
    neg-int v6, v6

    .line 227
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 228
    .line 229
    .line 230
    move-result v7

    .line 231
    add-int/2addr v6, v7

    .line 232
    int-to-float v5, v5

    .line 233
    int-to-float v6, v6

    .line 234
    invoke-virtual {p1, v5, v6}, Landroid/graphics/Canvas;->translate(FF)V

    .line 235
    .line 236
    .line 237
    goto :goto_7

    .line 238
    :cond_a
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 239
    .line 240
    .line 241
    move-result v5

    .line 242
    neg-int v5, v5

    .line 243
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 244
    .line 245
    .line 246
    move-result v6

    .line 247
    neg-int v6, v6

    .line 248
    int-to-float v5, v5

    .line 249
    int-to-float v6, v6

    .line 250
    invoke-virtual {p1, v5, v6}, Landroid/graphics/Canvas;->translate(FF)V

    .line 251
    .line 252
    .line 253
    :goto_7
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 254
    .line 255
    if-eqz v5, :cond_b

    .line 256
    .line 257
    invoke-virtual {v5, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 258
    .line 259
    .line 260
    move-result v5

    .line 261
    if-eqz v5, :cond_b

    .line 262
    .line 263
    move v2, v3

    .line 264
    :cond_b
    or-int/2addr v4, v2

    .line 265
    invoke-virtual {p1, v1}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 266
    .line 267
    .line 268
    :cond_c
    if-nez v4, :cond_d

    .line 269
    .line 270
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 271
    .line 272
    if-eqz p1, :cond_e

    .line 273
    .line 274
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 275
    .line 276
    .line 277
    move-result p1

    .line 278
    if-lez p1, :cond_e

    .line 279
    .line 280
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 281
    .line 282
    invoke-virtual {p1}, Lka;->h()Z

    .line 283
    .line 284
    .line 285
    move-result p1

    .line 286
    if-eqz p1, :cond_e

    .line 287
    .line 288
    :cond_d
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->postInvalidateOnAnimation()V

    .line 289
    .line 290
    .line 291
    :cond_e
    return-void
.end method

.method public final drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/view/ViewGroup;->drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final focusSearch(Landroid/view/View;I)Landroid/view/View;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 8
    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    iget-boolean v3, v1, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 24
    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    move v3, v4

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move v3, v5

    .line 30
    :goto_0
    invoke-static {}, Landroid/view/FocusFinder;->getInstance()Landroid/view/FocusFinder;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    const/16 v7, 0x11

    .line 35
    .line 36
    const/16 v8, 0x42

    .line 37
    .line 38
    const/16 v9, 0x82

    .line 39
    .line 40
    const/16 v10, 0x21

    .line 41
    .line 42
    const/4 v11, 0x0

    .line 43
    const/4 v12, 0x2

    .line 44
    if-eqz v3, :cond_9

    .line 45
    .line 46
    if-eq v2, v12, :cond_1

    .line 47
    .line 48
    if-ne v2, v4, :cond_9

    .line 49
    .line 50
    move v2, v4

    .line 51
    :cond_1
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 52
    .line 53
    invoke-virtual {v3}, Lkd;->ao()Z

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    if-eqz v3, :cond_3

    .line 58
    .line 59
    if-ne v2, v12, :cond_2

    .line 60
    .line 61
    move v3, v9

    .line 62
    goto :goto_1

    .line 63
    :cond_2
    move v3, v10

    .line 64
    :goto_1
    invoke-virtual {v6, v1, v0, v3}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    if-eqz v3, :cond_7

    .line 69
    .line 70
    :cond_3
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 71
    .line 72
    invoke-virtual {v3}, Lkd;->an()Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-eqz v3, :cond_8

    .line 77
    .line 78
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 79
    .line 80
    invoke-virtual {v3}, Lkd;->aE()I

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    if-ne v3, v4, :cond_4

    .line 85
    .line 86
    move v3, v4

    .line 87
    goto :goto_2

    .line 88
    :cond_4
    move v3, v5

    .line 89
    :goto_2
    if-ne v2, v12, :cond_5

    .line 90
    .line 91
    move v13, v4

    .line 92
    goto :goto_3

    .line 93
    :cond_5
    move v13, v5

    .line 94
    :goto_3
    xor-int/2addr v13, v3

    .line 95
    if-eq v4, v13, :cond_6

    .line 96
    .line 97
    move v3, v7

    .line 98
    goto :goto_4

    .line 99
    :cond_6
    move v3, v8

    .line 100
    :goto_4
    invoke-virtual {v6, v1, v0, v3}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    if-nez v3, :cond_8

    .line 105
    .line 106
    :cond_7
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->C()V

    .line 107
    .line 108
    .line 109
    invoke-virtual/range {p0 .. p1}, Landroid/support/v7/widget/RecyclerView;->iq(Landroid/view/View;)Landroid/view/View;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    if-eqz v3, :cond_a

    .line 114
    .line 115
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 116
    .line 117
    .line 118
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 119
    .line 120
    iget-object v13, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 121
    .line 122
    iget-object v14, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 123
    .line 124
    invoke-virtual {v3, v0, v2, v13, v14}, Lkd;->ci(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v1, v5}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 128
    .line 129
    .line 130
    :cond_8
    invoke-virtual {v6, v1, v0, v2}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    goto :goto_5

    .line 135
    :cond_9
    invoke-virtual {v6, v1, v0, v2}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    if-nez v6, :cond_c

    .line 140
    .line 141
    if-eqz v3, :cond_c

    .line 142
    .line 143
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->C()V

    .line 144
    .line 145
    .line 146
    invoke-virtual/range {p0 .. p1}, Landroid/support/v7/widget/RecyclerView;->iq(Landroid/view/View;)Landroid/view/View;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    if-nez v3, :cond_b

    .line 151
    .line 152
    :cond_a
    move-object v3, v11

    .line 153
    return-object v3

    .line 154
    :cond_b
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 155
    .line 156
    .line 157
    iget-object v3, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 158
    .line 159
    iget-object v6, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 160
    .line 161
    iget-object v13, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 162
    .line 163
    invoke-virtual {v3, v0, v2, v6, v13}, Lkd;->ci(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    invoke-virtual {v1, v5}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 168
    .line 169
    .line 170
    goto :goto_5

    .line 171
    :cond_c
    move-object v3, v6

    .line 172
    :goto_5
    if-eqz v3, :cond_1e

    .line 173
    .line 174
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 175
    .line 176
    .line 177
    move-result v6

    .line 178
    if-nez v6, :cond_e

    .line 179
    .line 180
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getFocusedChild()Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v4

    .line 184
    if-nez v4, :cond_d

    .line 185
    .line 186
    invoke-super {v1, v0, v2}, Landroid/view/ViewGroup;->focusSearch(Landroid/view/View;I)Landroid/view/View;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    goto/16 :goto_9

    .line 191
    .line 192
    :cond_d
    invoke-direct {v1, v3, v11}, Landroid/support/v7/widget/RecyclerView;->aT(Landroid/view/View;Landroid/view/View;)V

    .line 193
    .line 194
    .line 195
    goto/16 :goto_9

    .line 196
    .line 197
    :cond_e
    if-eq v3, v1, :cond_1e

    .line 198
    .line 199
    if-eq v3, v0, :cond_1e

    .line 200
    .line 201
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->iq(Landroid/view/View;)Landroid/view/View;

    .line 202
    .line 203
    .line 204
    move-result-object v6

    .line 205
    if-eqz v6, :cond_1e

    .line 206
    .line 207
    if-eqz v0, :cond_1f

    .line 208
    .line 209
    invoke-virtual/range {p0 .. p1}, Landroid/support/v7/widget/RecyclerView;->iq(Landroid/view/View;)Landroid/view/View;

    .line 210
    .line 211
    .line 212
    move-result-object v6

    .line 213
    if-eqz v6, :cond_1f

    .line 214
    .line 215
    iget-object v6, v1, Landroid/support/v7/widget/RecyclerView;->i:Landroid/graphics/Rect;

    .line 216
    .line 217
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 218
    .line 219
    .line 220
    move-result v11

    .line 221
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 222
    .line 223
    .line 224
    move-result v13

    .line 225
    invoke-virtual {v6, v5, v5, v11, v13}, Landroid/graphics/Rect;->set(IIII)V

    .line 226
    .line 227
    .line 228
    iget-object v11, v1, Landroid/support/v7/widget/RecyclerView;->ah:Landroid/graphics/Rect;

    .line 229
    .line 230
    invoke-virtual {v3}, Landroid/view/View;->getWidth()I

    .line 231
    .line 232
    .line 233
    move-result v13

    .line 234
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    .line 235
    .line 236
    .line 237
    move-result v14

    .line 238
    invoke-virtual {v11, v5, v5, v13, v14}, Landroid/graphics/Rect;->set(IIII)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v1, v0, v6}, Landroid/support/v7/widget/RecyclerView;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v1, v3, v11}, Landroid/support/v7/widget/RecyclerView;->offsetDescendantRectToMyCoords(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 245
    .line 246
    .line 247
    iget-object v13, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 248
    .line 249
    invoke-virtual {v13}, Lkd;->aE()I

    .line 250
    .line 251
    .line 252
    move-result v13

    .line 253
    if-ne v13, v4, :cond_f

    .line 254
    .line 255
    const/4 v13, -0x1

    .line 256
    goto :goto_6

    .line 257
    :cond_f
    move v13, v4

    .line 258
    :goto_6
    iget v15, v6, Landroid/graphics/Rect;->left:I

    .line 259
    .line 260
    iget v14, v11, Landroid/graphics/Rect;->left:I

    .line 261
    .line 262
    if-lt v15, v14, :cond_10

    .line 263
    .line 264
    iget v14, v6, Landroid/graphics/Rect;->right:I

    .line 265
    .line 266
    iget v15, v11, Landroid/graphics/Rect;->left:I

    .line 267
    .line 268
    if-gt v14, v15, :cond_11

    .line 269
    .line 270
    :cond_10
    iget v14, v6, Landroid/graphics/Rect;->right:I

    .line 271
    .line 272
    iget v15, v11, Landroid/graphics/Rect;->right:I

    .line 273
    .line 274
    if-ge v14, v15, :cond_11

    .line 275
    .line 276
    move v14, v4

    .line 277
    goto :goto_7

    .line 278
    :cond_11
    iget v14, v6, Landroid/graphics/Rect;->right:I

    .line 279
    .line 280
    iget v15, v11, Landroid/graphics/Rect;->right:I

    .line 281
    .line 282
    if-gt v14, v15, :cond_12

    .line 283
    .line 284
    iget v14, v6, Landroid/graphics/Rect;->left:I

    .line 285
    .line 286
    iget v15, v11, Landroid/graphics/Rect;->right:I

    .line 287
    .line 288
    if-lt v14, v15, :cond_13

    .line 289
    .line 290
    :cond_12
    iget v14, v6, Landroid/graphics/Rect;->left:I

    .line 291
    .line 292
    iget v15, v11, Landroid/graphics/Rect;->left:I

    .line 293
    .line 294
    if-le v14, v15, :cond_13

    .line 295
    .line 296
    const/4 v14, -0x1

    .line 297
    goto :goto_7

    .line 298
    :cond_13
    move v14, v5

    .line 299
    :goto_7
    iget v15, v6, Landroid/graphics/Rect;->top:I

    .line 300
    .line 301
    iget v5, v11, Landroid/graphics/Rect;->top:I

    .line 302
    .line 303
    if-lt v15, v5, :cond_14

    .line 304
    .line 305
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 306
    .line 307
    iget v15, v11, Landroid/graphics/Rect;->top:I

    .line 308
    .line 309
    if-gt v5, v15, :cond_15

    .line 310
    .line 311
    :cond_14
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 312
    .line 313
    iget v15, v11, Landroid/graphics/Rect;->bottom:I

    .line 314
    .line 315
    if-ge v5, v15, :cond_15

    .line 316
    .line 317
    move v5, v4

    .line 318
    goto :goto_8

    .line 319
    :cond_15
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 320
    .line 321
    iget v15, v11, Landroid/graphics/Rect;->bottom:I

    .line 322
    .line 323
    if-gt v5, v15, :cond_16

    .line 324
    .line 325
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 326
    .line 327
    iget v15, v11, Landroid/graphics/Rect;->bottom:I

    .line 328
    .line 329
    if-lt v5, v15, :cond_17

    .line 330
    .line 331
    :cond_16
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 332
    .line 333
    iget v6, v11, Landroid/graphics/Rect;->top:I

    .line 334
    .line 335
    if-le v5, v6, :cond_17

    .line 336
    .line 337
    const/4 v5, -0x1

    .line 338
    goto :goto_8

    .line 339
    :cond_17
    const/4 v5, 0x0

    .line 340
    :goto_8
    if-eq v2, v4, :cond_1d

    .line 341
    .line 342
    if-eq v2, v12, :cond_1c

    .line 343
    .line 344
    if-eq v2, v7, :cond_1b

    .line 345
    .line 346
    if-eq v2, v10, :cond_1a

    .line 347
    .line 348
    if-eq v2, v8, :cond_19

    .line 349
    .line 350
    if-ne v2, v9, :cond_18

    .line 351
    .line 352
    if-lez v5, :cond_1e

    .line 353
    .line 354
    goto :goto_a

    .line 355
    :cond_18
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 356
    .line 357
    new-instance v3, Ljava/lang/StringBuilder;

    .line 358
    .line 359
    const-string v4, "Invalid direction: "

    .line 360
    .line 361
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 372
    .line 373
    .line 374
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    throw v0

    .line 382
    :cond_19
    if-lez v14, :cond_1e

    .line 383
    .line 384
    goto :goto_a

    .line 385
    :cond_1a
    if-gez v5, :cond_1e

    .line 386
    .line 387
    goto :goto_a

    .line 388
    :cond_1b
    if-gez v14, :cond_1e

    .line 389
    .line 390
    goto :goto_a

    .line 391
    :cond_1c
    if-gtz v5, :cond_1f

    .line 392
    .line 393
    if-nez v5, :cond_1e

    .line 394
    .line 395
    mul-int/2addr v14, v13

    .line 396
    if-lez v14, :cond_1e

    .line 397
    .line 398
    goto :goto_a

    .line 399
    :cond_1d
    if-ltz v5, :cond_1f

    .line 400
    .line 401
    if-nez v5, :cond_1e

    .line 402
    .line 403
    mul-int/2addr v14, v13

    .line 404
    if-ltz v14, :cond_1f

    .line 405
    .line 406
    :cond_1e
    iput-boolean v4, v1, Landroid/support/v7/widget/RecyclerView;->am:Z

    .line 407
    .line 408
    :try_start_0
    invoke-super {v1, v0, v2}, Landroid/view/ViewGroup;->focusSearch(Landroid/view/View;I)Landroid/view/View;

    .line 409
    .line 410
    .line 411
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 412
    const/4 v2, 0x0

    .line 413
    iput-boolean v2, v1, Landroid/support/v7/widget/RecyclerView;->am:Z

    .line 414
    .line 415
    :goto_9
    move-object v3, v0

    .line 416
    :cond_1f
    :goto_a
    return-object v3

    .line 417
    :catchall_0
    move-exception v0

    .line 418
    const/4 v2, 0x0

    .line 419
    iput-boolean v2, v1, Landroid/support/v7/widget/RecyclerView;->am:Z

    .line 420
    .line 421
    throw v0
.end method

.method public final generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lkd;->j()Lke;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0

    .line 10
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v1, "RecyclerView has no LayoutManager"

    .line 17
    .line 18
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    throw v0
.end method

.method public final generateLayoutParams(Landroid/util/AttributeSet;)Landroid/view/ViewGroup$LayoutParams;
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0, p1}, Lkd;->l(Landroid/content/Context;Landroid/util/AttributeSet;)Lke;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0

    .line 14
    :cond_0
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const-string v0, "RecyclerView has no LayoutManager"

    .line 21
    .line 22
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p1
.end method

.method public final generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;
    .locals 1

    .line 30
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    if-eqz v0, :cond_0

    .line 31
    invoke-virtual {v0, p1}, Lkd;->cg(Landroid/view/ViewGroup$LayoutParams;)Lke;

    move-result-object p0

    return-object p0

    .line 32
    :cond_0
    new-instance p1, Ljava/lang/IllegalStateException;

    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    move-result-object p0

    const-string v0, "RecyclerView has no LayoutManager"

    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p1
.end method

.method public getAccessibilityClassName()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    const-string p0, "android.support.v7.widget.RecyclerView"

    .line 2
    .line 3
    return-object p0
.end method

.method public final getBaseline()I
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, -0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-super {p0}, Landroid/view/ViewGroup;->getBaseline()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final getClipToPadding()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 2
    .line 3
    return p0
.end method

.method public final hasNestedScrollingParent()Z
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Lbns;->g(I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final hb()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, " "

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-super {p0}, Landroid/view/ViewGroup;->toString()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const-string v1, ", adapter:"

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string v1, ", layout:"

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 31
    .line 32
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string v1, ", context:"

    .line 36
    .line 37
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method

.method public final he(Lku;)V
    .locals 4

    .line 1
    iget-object v0, p1, Lku;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 12
    .line 13
    invoke-virtual {v3, v2}, Lkj;->l(Lku;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Lku;->x()Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    const/4 v2, 0x1

    .line 21
    const/4 v3, -0x1

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    invoke-virtual {p0, v0, v3, p1, v2}, Lid;->g(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;Z)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 35
    .line 36
    if-eq v1, p0, :cond_1

    .line 37
    .line 38
    invoke-virtual {p1, v0, v3, v2}, Lid;->f(Landroid/view/View;IZ)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget-object p0, p1, Lid;->e:Lacjv;

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Lacjv;->az(Landroid/view/View;)I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-ltz p0, :cond_2

    .line 49
    .line 50
    iget-object v1, p1, Lid;->a:Lic;

    .line 51
    .line 52
    invoke-virtual {v1, p0}, Lic;->e(I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, v0}, Lid;->i(Landroid/view/View;)V

    .line 56
    .line 57
    .line 58
    :goto_0
    return-void

    .line 59
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 60
    .line 61
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    const-string v0, "view is not a child, cannot hide "

    .line 69
    .line 70
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw p0
.end method

.method public final hf(Lkf;)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final ih(Landroid/view/View;)I
    .locals 0

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lku;->a()I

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

.method public final ii()I
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method final ij(Lku;)J
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 2
    .line 3
    iget-boolean p0, p0, Ljx;->b:Z

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-wide p0, p1, Lku;->e:J

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p1, Lku;->c:I

    .line 11
    .line 12
    int-to-long p0, p0

    .line 13
    :goto_0
    return-wide p0
.end method

.method public final ik(Landroid/view/View;)Landroid/graphics/Rect;
    .locals 10

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lke;

    .line 6
    .line 7
    iget-boolean v1, v0, Lke;->e:Z

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object p0, v0, Lke;->d:Landroid/graphics/Rect;

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 15
    .line 16
    iget-boolean v2, v1, Lkr;->g:Z

    .line 17
    .line 18
    if-eqz v2, :cond_2

    .line 19
    .line 20
    invoke-virtual {v0}, Lke;->b()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0}, Lke;->d()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_2

    .line 31
    .line 32
    :cond_1
    iget-object p0, v0, Lke;->d:Landroid/graphics/Rect;

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_2
    iget-object v2, v0, Lke;->d:Landroid/graphics/Rect;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-virtual {v2, v3, v3, v3, v3}, Landroid/graphics/Rect;->set(IIII)V

    .line 39
    .line 40
    .line 41
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    move v6, v3

    .line 48
    :goto_0
    if-ge v6, v5, :cond_3

    .line 49
    .line 50
    iget-object v7, p0, Landroid/support/v7/widget/RecyclerView;->i:Landroid/graphics/Rect;

    .line 51
    .line 52
    invoke-virtual {v7, v3, v3, v3, v3}, Landroid/graphics/Rect;->set(IIII)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v8

    .line 59
    check-cast v8, Ljz;

    .line 60
    .line 61
    invoke-virtual {v8, v7, p1, p0, v1}, Ljz;->a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V

    .line 62
    .line 63
    .line 64
    iget v8, v2, Landroid/graphics/Rect;->left:I

    .line 65
    .line 66
    iget v9, v7, Landroid/graphics/Rect;->left:I

    .line 67
    .line 68
    add-int/2addr v8, v9

    .line 69
    iput v8, v2, Landroid/graphics/Rect;->left:I

    .line 70
    .line 71
    iget v8, v2, Landroid/graphics/Rect;->top:I

    .line 72
    .line 73
    iget v9, v7, Landroid/graphics/Rect;->top:I

    .line 74
    .line 75
    add-int/2addr v8, v9

    .line 76
    iput v8, v2, Landroid/graphics/Rect;->top:I

    .line 77
    .line 78
    iget v8, v2, Landroid/graphics/Rect;->right:I

    .line 79
    .line 80
    iget v9, v7, Landroid/graphics/Rect;->right:I

    .line 81
    .line 82
    add-int/2addr v8, v9

    .line 83
    iput v8, v2, Landroid/graphics/Rect;->right:I

    .line 84
    .line 85
    iget v8, v2, Landroid/graphics/Rect;->bottom:I

    .line 86
    .line 87
    iget v7, v7, Landroid/graphics/Rect;->bottom:I

    .line 88
    .line 89
    add-int/2addr v8, v7

    .line 90
    iput v8, v2, Landroid/graphics/Rect;->bottom:I

    .line 91
    .line 92
    add-int/lit8 v6, v6, 0x1

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_3
    iput-boolean v3, v0, Lke;->e:Z

    .line 96
    .line 97
    move-object p0, v2

    .line 98
    :goto_1
    return-object p0
.end method

.method public final il(Landroid/view/View;)Lku;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->iq(Landroid/view/View;)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final im(I)Lku;
    .locals 5

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->v:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_2

    .line 5
    .line 6
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 7
    .line 8
    invoke-virtual {v0}, Lid;->b()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v2, 0x0

    .line 13
    :goto_0
    if-ge v2, v0, :cond_2

    .line 14
    .line 15
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 16
    .line 17
    invoke-virtual {v3, v2}, Lid;->e(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-static {v3}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    if-eqz v3, :cond_1

    .line 26
    .line 27
    invoke-virtual {v3}, Lku;->v()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-nez v4, :cond_1

    .line 32
    .line 33
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->b(Lku;)I

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-ne v4, p1, :cond_1

    .line 38
    .line 39
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 40
    .line 41
    iget-object v4, v3, Lku;->a:Landroid/view/View;

    .line 42
    .line 43
    invoke-virtual {v1, v4}, Lid;->k(Landroid/view/View;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_0

    .line 48
    .line 49
    move-object v1, v3

    .line 50
    goto :goto_1

    .line 51
    :cond_0
    move-object v1, v3

    .line 52
    goto :goto_2

    .line 53
    :cond_1
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    :goto_2
    return-object v1
.end method

.method public final in(Landroid/view/View;)Lku;
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eq v0, p0, :cond_0

    .line 8
    .line 9
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 10
    .line 11
    const-string v1, "View "

    .line 12
    .line 13
    const-string v2, " is not a direct child of "

    .line 14
    .line 15
    invoke-static {p0, p1, v1, v2}, La;->cj(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw v0

    .line 23
    :cond_0
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final iq(Landroid/view/View;)Landroid/view/View;
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    :goto_0
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eq v0, p0, :cond_0

    .line 8
    .line 9
    instance-of v1, v0, Landroid/view/View;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    move-object p1, v0

    .line 14
    check-cast p1, Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    if-eq v0, p0, :cond_1

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    :cond_1
    return-object p1
.end method

.method public final is(Lkh;)V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final isAttachedToWindow()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 2
    .line 3
    return p0
.end method

.method public final isLayoutSuppressed()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 2
    .line 3
    return p0
.end method

.method public final isNestedScrollingEnabled()Z
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-boolean p0, p0, Lbns;->b:Z

    .line 6
    .line 7
    return p0
.end method

.method public final it(Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "Cannot call this method while RecyclerView is computing a layout or scrolling"

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p1

    .line 25
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 26
    .line 27
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_1
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->at:I

    .line 32
    .line 33
    if-lez p1, :cond_2

    .line 34
    .line 35
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 36
    .line 37
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const-string v0, ""

    .line 42
    .line 43
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    const-string p0, "RecyclerView"

    .line 51
    .line 52
    const-string v0, "Cannot call this method in a scroll callback. Scroll callbacks mightbe run during a measure & layout pass where you cannot change theRecyclerView data. Any method call that might change the structureof the RecyclerView or the adapter contents should be postponed tothe next frame."

    .line 53
    .line 54
    invoke-static {p0, v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 55
    .line 56
    .line 57
    :cond_2
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 4

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->as:I

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    iput-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 9
    .line 10
    iget-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 11
    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->isLayoutRequested()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    :cond_0
    move v1, v0

    .line 21
    :cond_1
    iput-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 22
    .line 23
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 24
    .line 25
    invoke-virtual {v1}, Lkj;->d()V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 29
    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    invoke-virtual {v1, p0}, Lkd;->aV(Landroid/support/v7/widget/RecyclerView;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->O:Z

    .line 36
    .line 37
    sget-object v0, Liz;->a:Ljava/lang/ThreadLocal;

    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Liz;

    .line 44
    .line 45
    iput-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 46
    .line 47
    if-nez v1, :cond_4

    .line 48
    .line 49
    new-instance v1, Liz;

    .line 50
    .line 51
    invoke-direct {v1}, Liz;-><init>()V

    .line 52
    .line 53
    .line 54
    iput-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 55
    .line 56
    sget-object v1, Lboz;->a:[I

    .line 57
    .line 58
    invoke-virtual {p0}, Landroid/view/View;->getDisplay()Landroid/view/Display;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->isInEditMode()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    const/high16 v3, 0x42700000    # 60.0f

    .line 67
    .line 68
    if-nez v2, :cond_3

    .line 69
    .line 70
    if-eqz v1, :cond_3

    .line 71
    .line 72
    invoke-virtual {v1}, Landroid/view/Display;->getRefreshRate()F

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    const/high16 v2, 0x41f00000    # 30.0f

    .line 77
    .line 78
    cmpl-float v2, v1, v2

    .line 79
    .line 80
    if-ltz v2, :cond_3

    .line 81
    .line 82
    move v3, v1

    .line 83
    :cond_3
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 84
    .line 85
    const v2, 0x4e6e6b28    # 1.0E9f

    .line 86
    .line 87
    .line 88
    div-float/2addr v2, v3

    .line 89
    float-to-long v2, v2

    .line 90
    iput-wide v2, v1, Liz;->e:J

    .line 91
    .line 92
    invoke-virtual {v0, v1}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    :cond_4
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 96
    .line 97
    iget-object v0, v0, Liz;->c:Ljava/util/ArrayList;

    .line 98
    .line 99
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    return-void
.end method

.method protected onDetachedFromWindow()V
    .locals 5

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Lka;->d()V

    .line 9
    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 16
    .line 17
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 18
    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 22
    .line 23
    invoke-virtual {v1, p0, v2}, Lkd;->aW(Landroid/support/v7/widget/RecyclerView;Lkj;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->R:Ljava/util/List;

    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->aI:Ljava/lang/Runnable;

    .line 32
    .line 33
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 34
    .line 35
    .line 36
    :goto_0
    sget-object v1, Llx;->a:Lbmv;

    .line 37
    .line 38
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    if-nez v1, :cond_5

    .line 43
    .line 44
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 45
    .line 46
    move v2, v0

    .line 47
    :goto_1
    iget-object v3, v1, Lkj;->c:Ljava/util/ArrayList;

    .line 48
    .line 49
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-ge v2, v4, :cond_2

    .line 54
    .line 55
    invoke-virtual {v3, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    check-cast v3, Lku;

    .line 60
    .line 61
    iget-object v3, v3, Lku;->a:Landroid/view/View;

    .line 62
    .line 63
    invoke-static {v3}, Lbop;->e(Landroid/view/View;)V

    .line 64
    .line 65
    .line 66
    add-int/lit8 v2, v2, 0x1

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_2
    iget-object v2, v1, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 70
    .line 71
    iget-object v2, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 72
    .line 73
    invoke-virtual {v1, v2, v0}, Lkj;->e(Ljx;Z)V

    .line 74
    .line 75
    .line 76
    invoke-static {p0}, Lbop;->d(Landroid/view/ViewGroup;)Ladah;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    invoke-interface {v1}, Ladah;->a()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    if-eqz v2, :cond_3

    .line 89
    .line 90
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    check-cast v2, Landroid/view/View;

    .line 95
    .line 96
    invoke-static {v2}, Lbop;->i(Landroid/view/View;)Lcdy;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    invoke-virtual {v2}, Lcdy;->e()V

    .line 101
    .line 102
    .line 103
    goto :goto_2

    .line 104
    :cond_3
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 105
    .line 106
    if-eqz v1, :cond_4

    .line 107
    .line 108
    iget-object v1, v1, Liz;->c:Ljava/util/ArrayList;

    .line 109
    .line 110
    invoke-virtual {v1, p0}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    const/4 v1, 0x0

    .line 114
    iput-object v1, p0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 115
    .line 116
    :cond_4
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->al:Ljava/lang/Runnable;

    .line 117
    .line 118
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 119
    .line 120
    .line 121
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 122
    .line 123
    return-void

    .line 124
    :cond_5
    goto :goto_0
.end method

.method public final onDraw(Landroid/graphics/Canvas;)V
    .locals 4

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onDraw(Landroid/graphics/Canvas;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->n:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    :goto_0
    if-ge v2, v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    check-cast v3, Ljz;

    .line 18
    .line 19
    invoke-virtual {v3, p1, p0}, Ljz;->b(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V

    .line 20
    .line 21
    .line 22
    add-int/lit8 v2, v2, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    return-void
.end method

.method public final onGenericMotionEvent(Landroid/view/MotionEvent;)Z
    .locals 10

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 7
    .line 8
    if-nez v0, :cond_7

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const/16 v2, 0x8

    .line 15
    .line 16
    if-ne v0, v2, :cond_7

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getSource()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    and-int/lit8 v0, v0, 0x2

    .line 23
    .line 24
    const/16 v2, 0x1a

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 30
    .line 31
    invoke-virtual {v0}, Lkd;->ao()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    const/16 v0, 0x9

    .line 38
    .line 39
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getAxisValue(I)F

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    neg-float v4, v4

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v0, v1

    .line 46
    move v4, v3

    .line 47
    :goto_0
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 48
    .line 49
    invoke-virtual {v5}, Lkd;->an()Z

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    if-eqz v5, :cond_1

    .line 54
    .line 55
    const/16 v3, 0xa

    .line 56
    .line 57
    invoke-virtual {p1, v3}, Landroid/view/MotionEvent;->getAxisValue(I)F

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    move v7, v0

    .line 62
    move v0, v1

    .line 63
    move v9, v0

    .line 64
    move v6, v3

    .line 65
    move v3, v4

    .line 66
    move v4, v5

    .line 67
    goto/16 :goto_2

    .line 68
    .line 69
    :cond_1
    move v6, v4

    .line 70
    move v4, v3

    .line 71
    move v3, v6

    .line 72
    move v7, v0

    .line 73
    move v0, v1

    .line 74
    move v6, v0

    .line 75
    move v9, v6

    .line 76
    goto :goto_2

    .line 77
    :cond_2
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getSource()I

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    const/high16 v4, 0x400000

    .line 82
    .line 83
    and-int/2addr v0, v4

    .line 84
    if-eqz v0, :cond_5

    .line 85
    .line 86
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->getAxisValue(I)F

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 91
    .line 92
    invoke-virtual {v4}, Lkd;->ao()Z

    .line 93
    .line 94
    .line 95
    move-result v4

    .line 96
    if-eqz v4, :cond_3

    .line 97
    .line 98
    neg-float v0, v0

    .line 99
    move v5, v0

    .line 100
    move v0, v2

    .line 101
    move v4, v3

    .line 102
    move v3, v1

    .line 103
    goto :goto_1

    .line 104
    :cond_3
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 105
    .line 106
    invoke-virtual {v4}, Lkd;->an()Z

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    if-eqz v4, :cond_4

    .line 111
    .line 112
    move v4, v0

    .line 113
    move v0, v1

    .line 114
    move v5, v3

    .line 115
    move v3, v2

    .line 116
    goto :goto_1

    .line 117
    :cond_4
    move v0, v1

    .line 118
    move v4, v3

    .line 119
    move v5, v4

    .line 120
    move v3, v0

    .line 121
    :goto_1
    iget-boolean v6, p0, Landroid/support/v7/widget/RecyclerView;->S:Z

    .line 122
    .line 123
    move v7, v0

    .line 124
    move v9, v2

    .line 125
    move v0, v6

    .line 126
    move v6, v3

    .line 127
    move v3, v5

    .line 128
    goto :goto_2

    .line 129
    :cond_5
    move v0, v1

    .line 130
    move v6, v0

    .line 131
    move v7, v6

    .line 132
    move v9, v7

    .line 133
    move v4, v3

    .line 134
    :goto_2
    iget v5, p0, Landroid/support/v7/widget/RecyclerView;->H:F

    .line 135
    .line 136
    mul-float/2addr v3, v5

    .line 137
    iget v5, p0, Landroid/support/v7/widget/RecyclerView;->G:F

    .line 138
    .line 139
    mul-float/2addr v4, v5

    .line 140
    float-to-int v4, v4

    .line 141
    float-to-int v5, v3

    .line 142
    if-eqz v0, :cond_6

    .line 143
    .line 144
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->I:Lkt;

    .line 145
    .line 146
    iget-object v3, v3, Lkt;->a:Landroid/widget/OverScroller;

    .line 147
    .line 148
    invoke-virtual {v3}, Landroid/widget/OverScroller;->getFinalY()I

    .line 149
    .line 150
    .line 151
    move-result v6

    .line 152
    invoke-virtual {v3}, Landroid/widget/OverScroller;->getCurrY()I

    .line 153
    .line 154
    .line 155
    move-result v7

    .line 156
    sub-int/2addr v6, v7

    .line 157
    add-int/2addr v5, v6

    .line 158
    invoke-virtual {v3}, Landroid/widget/OverScroller;->getFinalX()I

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    invoke-virtual {v3}, Landroid/widget/OverScroller;->getCurrX()I

    .line 163
    .line 164
    .line 165
    move-result v3

    .line 166
    sub-int/2addr v6, v3

    .line 167
    add-int/2addr v4, v6

    .line 168
    const/high16 v3, -0x80000000

    .line 169
    .line 170
    const/4 v6, 0x1

    .line 171
    invoke-virtual {p0, v4, v5, v3, v6}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 172
    .line 173
    .line 174
    move-object v3, p0

    .line 175
    move-object v8, p1

    .line 176
    goto :goto_3

    .line 177
    :cond_6
    move-object v3, p0

    .line 178
    move-object v8, p1

    .line 179
    invoke-virtual/range {v3 .. v8}, Landroid/support/v7/widget/RecyclerView;->ax(IIIILandroid/view/MotionEvent;)V

    .line 180
    .line 181
    .line 182
    :goto_3
    if-eqz v9, :cond_7

    .line 183
    .line 184
    if-nez v0, :cond_7

    .line 185
    .line 186
    iget-object p0, v3, Landroid/support/v7/widget/RecyclerView;->T:Lbnj;

    .line 187
    .line 188
    invoke-virtual {p0, v8, v2}, Lbnj;->a(Landroid/view/MotionEvent;I)V

    .line 189
    .line 190
    .line 191
    :cond_7
    return v1
.end method

.method public onInterceptTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_14

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 8
    .line 9
    invoke-direct {p0, p1}, Landroid/support/v7/widget/RecyclerView;->aY(Landroid/view/MotionEvent;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v2, 0x3

    .line 14
    const/4 v3, 0x1

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aM()V

    .line 18
    .line 19
    .line 20
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->setAction(I)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    :goto_0
    if-ge v1, v2, :cond_13

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lkh;

    .line 40
    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 44
    .line 45
    if-eq v4, v5, :cond_0

    .line 46
    .line 47
    invoke-interface {v4, p1}, Lkh;->k(Landroid/view/MotionEvent;)Z

    .line 48
    .line 49
    .line 50
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 54
    .line 55
    if-eqz v0, :cond_14

    .line 56
    .line 57
    invoke-virtual {v0}, Lkd;->an()Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 62
    .line 63
    invoke-virtual {v4}, Lkd;->ao()Z

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 68
    .line 69
    if-nez v5, :cond_2

    .line 70
    .line 71
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    iput-object v5, p0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 76
    .line 77
    :cond_2
    invoke-virtual {v5, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 85
    .line 86
    .line 87
    move-result v6

    .line 88
    const/4 v7, 0x2

    .line 89
    const/high16 v8, 0x3f000000    # 0.5f

    .line 90
    .line 91
    if-eqz v5, :cond_a

    .line 92
    .line 93
    if-eq v5, v3, :cond_9

    .line 94
    .line 95
    if-eq v5, v7, :cond_5

    .line 96
    .line 97
    if-eq v5, v2, :cond_4

    .line 98
    .line 99
    const/4 v0, 0x5

    .line 100
    if-eq v5, v0, :cond_3

    .line 101
    .line 102
    const/4 v0, 0x6

    .line 103
    if-ne v5, v0, :cond_12

    .line 104
    .line 105
    invoke-direct {p0, p1}, Landroid/support/v7/widget/RecyclerView;->aQ(Landroid/view/MotionEvent;)V

    .line 106
    .line 107
    .line 108
    goto/16 :goto_5

    .line 109
    .line 110
    :cond_3
    invoke-virtual {p1, v6}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 115
    .line 116
    invoke-virtual {p1, v6}, Landroid/view/MotionEvent;->getX(I)F

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    add-float/2addr v0, v8

    .line 121
    float-to-int v0, v0

    .line 122
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 123
    .line 124
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 125
    .line 126
    invoke-virtual {p1, v6}, Landroid/view/MotionEvent;->getY(I)F

    .line 127
    .line 128
    .line 129
    move-result p1

    .line 130
    add-float/2addr p1, v8

    .line 131
    float-to-int p1, p1

    .line 132
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 133
    .line 134
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 135
    .line 136
    goto/16 :goto_5

    .line 137
    .line 138
    :cond_4
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aM()V

    .line 139
    .line 140
    .line 141
    goto/16 :goto_5

    .line 142
    .line 143
    :cond_5
    iget v2, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 144
    .line 145
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    if-gez v2, :cond_6

    .line 150
    .line 151
    new-instance p1, Ljava/lang/StringBuilder;

    .line 152
    .line 153
    const-string v0, "Error processing scroll; pointer index for id "

    .line 154
    .line 155
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    iget p0, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 159
    .line 160
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    const-string p0, " not found. Did any MotionEvents get skipped?"

    .line 164
    .line 165
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    const-string p1, "RecyclerView"

    .line 173
    .line 174
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 175
    .line 176
    .line 177
    return v1

    .line 178
    :cond_6
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    add-float/2addr v5, v8

    .line 183
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    add-float/2addr p1, v8

    .line 188
    iget v2, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 189
    .line 190
    if-eq v2, v3, :cond_12

    .line 191
    .line 192
    float-to-int p1, p1

    .line 193
    float-to-int v2, v5

    .line 194
    iget v5, p0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 195
    .line 196
    sub-int v5, v2, v5

    .line 197
    .line 198
    iget v6, p0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 199
    .line 200
    sub-int v6, p1, v6

    .line 201
    .line 202
    if-eqz v0, :cond_7

    .line 203
    .line 204
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    iget v5, p0, Landroid/support/v7/widget/RecyclerView;->D:I

    .line 209
    .line 210
    if-le v0, v5, :cond_7

    .line 211
    .line 212
    iput v2, p0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 213
    .line 214
    move v0, v3

    .line 215
    goto :goto_1

    .line 216
    :cond_7
    move v0, v1

    .line 217
    :goto_1
    if-eqz v4, :cond_8

    .line 218
    .line 219
    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    .line 220
    .line 221
    .line 222
    move-result v2

    .line 223
    iget v4, p0, Landroid/support/v7/widget/RecyclerView;->D:I

    .line 224
    .line 225
    if-le v2, v4, :cond_8

    .line 226
    .line 227
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_8
    if-eqz v0, :cond_12

    .line 231
    .line 232
    :goto_2
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 233
    .line 234
    .line 235
    goto/16 :goto_5

    .line 236
    .line 237
    :cond_9
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 238
    .line 239
    invoke-virtual {p1}, Landroid/view/VelocityTracker;->clear()V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->an(I)V

    .line 243
    .line 244
    .line 245
    goto/16 :goto_5

    .line 246
    .line 247
    :cond_a
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->ap:Z

    .line 248
    .line 249
    if-eqz v0, :cond_b

    .line 250
    .line 251
    iput-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->ap:Z

    .line 252
    .line 253
    :cond_b
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 258
    .line 259
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    add-float/2addr v0, v8

    .line 264
    float-to-int v0, v0

    .line 265
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 266
    .line 267
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 268
    .line 269
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    add-float/2addr v0, v8

    .line 274
    float-to-int v0, v0

    .line 275
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 276
    .line 277
    iput v0, p0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 278
    .line 279
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 280
    .line 281
    const/high16 v2, 0x3f800000    # 1.0f

    .line 282
    .line 283
    const/4 v4, -0x1

    .line 284
    const/4 v5, 0x0

    .line 285
    if-eqz v0, :cond_c

    .line 286
    .line 287
    invoke-static {v0}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    cmpl-float v0, v0, v5

    .line 292
    .line 293
    if-eqz v0, :cond_c

    .line 294
    .line 295
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/RecyclerView;->canScrollHorizontally(I)Z

    .line 296
    .line 297
    .line 298
    move-result v0

    .line 299
    if-nez v0, :cond_c

    .line 300
    .line 301
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->x:Landroid/widget/EdgeEffect;

    .line 302
    .line 303
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 304
    .line 305
    .line 306
    move-result v6

    .line 307
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 308
    .line 309
    .line 310
    move-result v8

    .line 311
    int-to-float v8, v8

    .line 312
    div-float/2addr v6, v8

    .line 313
    sub-float v6, v2, v6

    .line 314
    .line 315
    invoke-static {v0, v5, v6}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 316
    .line 317
    .line 318
    move v0, v3

    .line 319
    goto :goto_3

    .line 320
    :cond_c
    move v0, v1

    .line 321
    :goto_3
    iget-object v6, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 322
    .line 323
    if-eqz v6, :cond_d

    .line 324
    .line 325
    invoke-static {v6}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 326
    .line 327
    .line 328
    move-result v6

    .line 329
    cmpl-float v6, v6, v5

    .line 330
    .line 331
    if-eqz v6, :cond_d

    .line 332
    .line 333
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->canScrollHorizontally(I)Z

    .line 334
    .line 335
    .line 336
    move-result v6

    .line 337
    if-nez v6, :cond_d

    .line 338
    .line 339
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->z:Landroid/widget/EdgeEffect;

    .line 340
    .line 341
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 346
    .line 347
    .line 348
    move-result v8

    .line 349
    int-to-float v8, v8

    .line 350
    div-float/2addr v6, v8

    .line 351
    invoke-static {v0, v5, v6}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 352
    .line 353
    .line 354
    move v0, v3

    .line 355
    :cond_d
    iget-object v6, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 356
    .line 357
    if-eqz v6, :cond_e

    .line 358
    .line 359
    invoke-static {v6}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 360
    .line 361
    .line 362
    move-result v6

    .line 363
    cmpl-float v6, v6, v5

    .line 364
    .line 365
    if-eqz v6, :cond_e

    .line 366
    .line 367
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/RecyclerView;->canScrollVertically(I)Z

    .line 368
    .line 369
    .line 370
    move-result v4

    .line 371
    if-nez v4, :cond_e

    .line 372
    .line 373
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->y:Landroid/widget/EdgeEffect;

    .line 374
    .line 375
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 376
    .line 377
    .line 378
    move-result v4

    .line 379
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 380
    .line 381
    .line 382
    move-result v6

    .line 383
    int-to-float v6, v6

    .line 384
    div-float/2addr v4, v6

    .line 385
    invoke-static {v0, v5, v4}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 386
    .line 387
    .line 388
    move v0, v3

    .line 389
    :cond_e
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 390
    .line 391
    if-eqz v4, :cond_f

    .line 392
    .line 393
    invoke-static {v4}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 394
    .line 395
    .line 396
    move-result v4

    .line 397
    cmpl-float v4, v4, v5

    .line 398
    .line 399
    if-eqz v4, :cond_f

    .line 400
    .line 401
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->canScrollVertically(I)Z

    .line 402
    .line 403
    .line 404
    move-result v4

    .line 405
    if-nez v4, :cond_f

    .line 406
    .line 407
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->A:Landroid/widget/EdgeEffect;

    .line 408
    .line 409
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 410
    .line 411
    .line 412
    move-result p1

    .line 413
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 414
    .line 415
    .line 416
    move-result v4

    .line 417
    int-to-float v4, v4

    .line 418
    div-float/2addr p1, v4

    .line 419
    sub-float/2addr v2, p1

    .line 420
    invoke-static {v0, v5, v2}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 421
    .line 422
    .line 423
    goto :goto_4

    .line 424
    :cond_f
    if-nez v0, :cond_10

    .line 425
    .line 426
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 427
    .line 428
    if-ne p1, v7, :cond_11

    .line 429
    .line 430
    :cond_10
    :goto_4
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 431
    .line 432
    .line 433
    move-result-object p1

    .line 434
    invoke-interface {p1, v3}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 438
    .line 439
    .line 440
    invoke-virtual {p0, v3}, Landroid/support/v7/widget/RecyclerView;->an(I)V

    .line 441
    .line 442
    .line 443
    :cond_11
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->aH:[I

    .line 444
    .line 445
    aput v1, p1, v3

    .line 446
    .line 447
    aput v1, p1, v1

    .line 448
    .line 449
    invoke-direct {p0, v1}, Landroid/support/v7/widget/RecyclerView;->aW(I)V

    .line 450
    .line 451
    .line 452
    :cond_12
    :goto_5
    iget p0, p0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 453
    .line 454
    if-ne p0, v3, :cond_14

    .line 455
    .line 456
    :cond_13
    move v1, v3

    .line 457
    :cond_14
    return v1
.end method

.method protected final onLayout(ZIIII)V
    .locals 0

    .line 1
    const-string p1, "RV OnLayout"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->F()V

    .line 7
    .line 8
    .line 9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 10
    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 14
    .line 15
    return-void
.end method

.method protected onMeasure(II)V
    .locals 6

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->D(II)V

    .line 6
    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    invoke-virtual {v0}, Lkd;->ap()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x1

    .line 14
    const/4 v2, 0x0

    .line 15
    if-eqz v0, :cond_4

    .line 16
    .line 17
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-static {p2}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    iget-object v4, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 26
    .line 27
    iget-object v5, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 28
    .line 29
    invoke-virtual {v4, p1, p2}, Lkd;->bG(II)V

    .line 30
    .line 31
    .line 32
    const/high16 v4, 0x40000000    # 2.0f

    .line 33
    .line 34
    if-ne v0, v4, :cond_1

    .line 35
    .line 36
    if-ne v3, v4, :cond_1

    .line 37
    .line 38
    move v2, v1

    .line 39
    :cond_1
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->aJ:Z

    .line 40
    .line 41
    if-nez v2, :cond_9

    .line 42
    .line 43
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 44
    .line 45
    if-eqz v0, :cond_9

    .line 46
    .line 47
    iget v0, v5, Lkr;->d:I

    .line 48
    .line 49
    if-ne v0, v1, :cond_2

    .line 50
    .line 51
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aN()V

    .line 52
    .line 53
    .line 54
    :cond_2
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 55
    .line 56
    invoke-virtual {v0, p1, p2}, Lkd;->bn(II)V

    .line 57
    .line 58
    .line 59
    iput-boolean v1, v5, Lkr;->i:Z

    .line 60
    .line 61
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aO()V

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 65
    .line 66
    invoke-virtual {v0, p1, p2}, Lkd;->bp(II)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 70
    .line 71
    invoke-virtual {v0}, Lkd;->at()Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-eqz v0, :cond_3

    .line 76
    .line 77
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 78
    .line 79
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    invoke-static {v2, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    invoke-static {v3, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    invoke-virtual {v0, v2, v3}, Lkd;->bn(II)V

    .line 96
    .line 97
    .line 98
    iput-boolean v1, v5, Lkr;->i:Z

    .line 99
    .line 100
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aO()V

    .line 101
    .line 102
    .line 103
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 104
    .line 105
    invoke-virtual {v0, p1, p2}, Lkd;->bp(II)V

    .line 106
    .line 107
    .line 108
    :cond_3
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->aK:I

    .line 113
    .line 114
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->aL:I

    .line 119
    .line 120
    goto :goto_3

    .line 121
    :cond_4
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->t:Z

    .line 122
    .line 123
    if-eqz v0, :cond_6

    .line 124
    .line 125
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->T()V

    .line 129
    .line 130
    .line 131
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aR()V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->U(Z)V

    .line 135
    .line 136
    .line 137
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 138
    .line 139
    iget-boolean v3, v0, Lkr;->k:Z

    .line 140
    .line 141
    if-eqz v3, :cond_5

    .line 142
    .line 143
    iput-boolean v1, v0, Lkr;->g:Z

    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_5
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 147
    .line 148
    invoke-virtual {v1}, Laeh;->f()V

    .line 149
    .line 150
    .line 151
    iput-boolean v2, v0, Lkr;->g:Z

    .line 152
    .line 153
    :goto_0
    iput-boolean v2, p0, Landroid/support/v7/widget/RecyclerView;->t:Z

    .line 154
    .line 155
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_6
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 160
    .line 161
    iget-boolean v0, v0, Lkr;->k:Z

    .line 162
    .line 163
    if-eqz v0, :cond_7

    .line 164
    .line 165
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getMeasuredHeight()I

    .line 170
    .line 171
    .line 172
    move-result p2

    .line 173
    invoke-virtual {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->setMeasuredDimension(II)V

    .line 174
    .line 175
    .line 176
    goto :goto_3

    .line 177
    :cond_7
    :goto_1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 178
    .line 179
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 180
    .line 181
    if-eqz v0, :cond_8

    .line 182
    .line 183
    invoke-virtual {v0}, Ljx;->gJ()I

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    iput v0, v1, Lkr;->e:I

    .line 188
    .line 189
    goto :goto_2

    .line 190
    :cond_8
    iput v2, v1, Lkr;->e:I

    .line 191
    .line 192
    :goto_2
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->al()V

    .line 193
    .line 194
    .line 195
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 196
    .line 197
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 198
    .line 199
    invoke-virtual {v0, p1, p2}, Lkd;->bG(II)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/RecyclerView;->am(Z)V

    .line 203
    .line 204
    .line 205
    iput-boolean v2, v1, Lkr;->g:Z

    .line 206
    .line 207
    :cond_9
    :goto_3
    return-void
.end method

.method protected final onRequestFocusInDescendants(ILandroid/graphics/Rect;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->al:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->onRequestFocusInDescendants(ILandroid/graphics/Rect;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    :cond_0
    return v0
.end method

.method protected final onRestoreInstanceState(Landroid/os/Parcelable;)V
    .locals 1

    .line 1
    instance-of v0, p1, Lkm;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    check-cast p1, Lkm;

    .line 10
    .line 11
    iput-object p1, p0, Landroid/support/v7/widget/RecyclerView;->f:Lkm;

    .line 12
    .line 13
    iget-object p1, p1, Lbry;->d:Landroid/os/Parcelable;

    .line 14
    .line 15
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 19
    .line 20
    .line 21
    :goto_0
    return-void
.end method

.method protected final onSaveInstanceState()Landroid/os/Parcelable;
    .locals 2

    .line 1
    new-instance v0, Lkm;

    .line 2
    .line 3
    invoke-super {p0}, Landroid/view/ViewGroup;->onSaveInstanceState()Landroid/os/Parcelable;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Lkm;-><init>(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->f:Lkm;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object p0, v1, Lkm;->a:Landroid/os/Parcelable;

    .line 15
    .line 16
    iput-object p0, v0, Lkm;->a:Landroid/os/Parcelable;

    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Lkd;->U()Landroid/os/Parcelable;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/4 p0, 0x0

    .line 29
    :goto_0
    iput-object p0, v0, Lkm;->a:Landroid/os/Parcelable;

    .line 30
    .line 31
    :goto_1
    return-object v0
.end method

.method public final onScrollToTop(I)Z
    .locals 1

    .line 1
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->aC:Z

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p1}, Lkd;->ao()Z

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    const/4 p1, -0x1

    .line 17
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->canScrollVertically(I)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    :cond_0
    return v0
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/view/ViewGroup;->onSizeChanged(IIII)V

    .line 2
    .line 3
    .line 4
    if-ne p1, p3, :cond_0

    .line 5
    .line 6
    if-eq p2, p4, :cond_1

    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->O()V

    .line 9
    .line 10
    .line 11
    :cond_1
    return-void
.end method

.method public onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    iget-boolean v1, v0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 6
    .line 7
    const/4 v7, 0x0

    .line 8
    if-nez v1, :cond_20

    .line 9
    .line 10
    iget-boolean v1, v0, Landroid/support/v7/widget/RecyclerView;->ap:Z

    .line 11
    .line 12
    if-nez v1, :cond_20

    .line 13
    .line 14
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 15
    .line 16
    const/4 v2, 0x3

    .line 17
    const/4 v8, 0x1

    .line 18
    if-nez v1, :cond_1d

    .line 19
    .line 20
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getAction()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-direct/range {p0 .. p1}, Landroid/support/v7/widget/RecyclerView;->aY(Landroid/view/MotionEvent;)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_1f

    .line 31
    .line 32
    :cond_0
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 33
    .line 34
    if-eqz v1, :cond_20

    .line 35
    .line 36
    invoke-virtual {v1}, Lkd;->an()Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    iget-object v3, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 41
    .line 42
    invoke-virtual {v3}, Lkd;->ao()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 47
    .line 48
    if-nez v4, :cond_1

    .line 49
    .line 50
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    iput-object v4, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 55
    .line 56
    :cond_1
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-nez v4, :cond_2

    .line 65
    .line 66
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->aH:[I

    .line 67
    .line 68
    aput v7, v4, v8

    .line 69
    .line 70
    aput v7, v4, v7

    .line 71
    .line 72
    move v4, v7

    .line 73
    :cond_2
    invoke-static {v6}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 74
    .line 75
    .line 76
    move-result-object v9

    .line 77
    iget-object v10, v0, Landroid/support/v7/widget/RecyclerView;->aH:[I

    .line 78
    .line 79
    aget v11, v10, v7

    .line 80
    .line 81
    int-to-float v11, v11

    .line 82
    aget v12, v10, v8

    .line 83
    .line 84
    int-to-float v12, v12

    .line 85
    invoke-virtual {v9, v11, v12}, Landroid/view/MotionEvent;->offsetLocation(FF)V

    .line 86
    .line 87
    .line 88
    const/high16 v11, 0x3f000000    # 0.5f

    .line 89
    .line 90
    if-eqz v4, :cond_1b

    .line 91
    .line 92
    if-eq v4, v8, :cond_15

    .line 93
    .line 94
    const/4 v12, 0x2

    .line 95
    if-eq v4, v12, :cond_5

    .line 96
    .line 97
    if-eq v4, v2, :cond_4

    .line 98
    .line 99
    const/4 v1, 0x5

    .line 100
    if-eq v4, v1, :cond_3

    .line 101
    .line 102
    const/4 v1, 0x6

    .line 103
    if-ne v4, v1, :cond_1c

    .line 104
    .line 105
    invoke-direct/range {p0 .. p1}, Landroid/support/v7/widget/RecyclerView;->aQ(Landroid/view/MotionEvent;)V

    .line 106
    .line 107
    .line 108
    goto/16 :goto_c

    .line 109
    .line 110
    :cond_3
    invoke-virtual {v6, v5}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 111
    .line 112
    .line 113
    move-result v1

    .line 114
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 115
    .line 116
    invoke-virtual {v6, v5}, Landroid/view/MotionEvent;->getX(I)F

    .line 117
    .line 118
    .line 119
    move-result v1

    .line 120
    add-float/2addr v1, v11

    .line 121
    float-to-int v1, v1

    .line 122
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 123
    .line 124
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 125
    .line 126
    invoke-virtual {v6, v5}, Landroid/view/MotionEvent;->getY(I)F

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    add-float/2addr v1, v11

    .line 131
    float-to-int v1, v1

    .line 132
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 133
    .line 134
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 135
    .line 136
    goto/16 :goto_c

    .line 137
    .line 138
    :cond_4
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aM()V

    .line 139
    .line 140
    .line 141
    goto/16 :goto_c

    .line 142
    .line 143
    :cond_5
    iget v2, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 144
    .line 145
    invoke-virtual {v6, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    if-gez v2, :cond_6

    .line 150
    .line 151
    new-instance v1, Ljava/lang/StringBuilder;

    .line 152
    .line 153
    const-string v2, "Error processing scroll; pointer index for id "

    .line 154
    .line 155
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    iget v0, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 159
    .line 160
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    const-string v0, " not found. Did any MotionEvents get skipped?"

    .line 164
    .line 165
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    const-string v1, "RecyclerView"

    .line 173
    .line 174
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 175
    .line 176
    .line 177
    return v7

    .line 178
    :cond_6
    invoke-virtual {v6, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 179
    .line 180
    .line 181
    move-result v4

    .line 182
    add-float/2addr v4, v11

    .line 183
    invoke-virtual {v6, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 184
    .line 185
    .line 186
    move-result v2

    .line 187
    add-float/2addr v2, v11

    .line 188
    iget v5, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 189
    .line 190
    float-to-int v11, v4

    .line 191
    sub-int/2addr v5, v11

    .line 192
    iget v4, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 193
    .line 194
    float-to-int v12, v2

    .line 195
    sub-int/2addr v4, v12

    .line 196
    iget v2, v0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 197
    .line 198
    if-eq v2, v8, :cond_d

    .line 199
    .line 200
    if-eqz v1, :cond_9

    .line 201
    .line 202
    iget v1, v0, Landroid/support/v7/widget/RecyclerView;->D:I

    .line 203
    .line 204
    if-lez v5, :cond_7

    .line 205
    .line 206
    sub-int/2addr v5, v1

    .line 207
    invoke-static {v7, v5}, Ljava/lang/Math;->max(II)I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    goto :goto_0

    .line 212
    :cond_7
    add-int/2addr v5, v1

    .line 213
    invoke-static {v7, v5}, Ljava/lang/Math;->min(II)I

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    :goto_0
    move v5, v1

    .line 218
    if-eqz v1, :cond_8

    .line 219
    .line 220
    move v1, v8

    .line 221
    goto :goto_1

    .line 222
    :cond_8
    move v2, v7

    .line 223
    move v1, v8

    .line 224
    goto :goto_2

    .line 225
    :cond_9
    move v1, v7

    .line 226
    :goto_1
    move v2, v1

    .line 227
    :goto_2
    if-eqz v3, :cond_c

    .line 228
    .line 229
    iget v3, v0, Landroid/support/v7/widget/RecyclerView;->D:I

    .line 230
    .line 231
    if-lez v4, :cond_a

    .line 232
    .line 233
    sub-int/2addr v4, v3

    .line 234
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    .line 235
    .line 236
    .line 237
    move-result v3

    .line 238
    goto :goto_3

    .line 239
    :cond_a
    add-int/2addr v4, v3

    .line 240
    invoke-static {v7, v4}, Ljava/lang/Math;->min(II)I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    :goto_3
    move v4, v3

    .line 245
    if-eqz v3, :cond_b

    .line 246
    .line 247
    move v2, v8

    .line 248
    move v3, v2

    .line 249
    goto :goto_4

    .line 250
    :cond_b
    move v3, v8

    .line 251
    goto :goto_4

    .line 252
    :cond_c
    move v3, v7

    .line 253
    :goto_4
    if-eqz v2, :cond_d

    .line 254
    .line 255
    invoke-virtual {v0, v8}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 256
    .line 257
    .line 258
    :cond_d
    move v13, v1

    .line 259
    move v14, v3

    .line 260
    iget v1, v0, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 261
    .line 262
    if-ne v1, v8, :cond_1c

    .line 263
    .line 264
    iget-object v3, v0, Landroid/support/v7/widget/RecyclerView;->Q:[I

    .line 265
    .line 266
    aput v7, v3, v7

    .line 267
    .line 268
    aput v7, v3, v8

    .line 269
    .line 270
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getY()F

    .line 271
    .line 272
    .line 273
    move-result v1

    .line 274
    invoke-direct {v0, v5, v1}, Landroid/support/v7/widget/RecyclerView;->a(IF)I

    .line 275
    .line 276
    .line 277
    move-result v1

    .line 278
    sub-int v15, v5, v1

    .line 279
    .line 280
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getX()F

    .line 281
    .line 282
    .line 283
    move-result v1

    .line 284
    invoke-direct {v0, v4, v1}, Landroid/support/v7/widget/RecyclerView;->aK(IF)I

    .line 285
    .line 286
    .line 287
    move-result v1

    .line 288
    sub-int v16, v4, v1

    .line 289
    .line 290
    if-eq v8, v13, :cond_e

    .line 291
    .line 292
    move v1, v7

    .line 293
    goto :goto_5

    .line 294
    :cond_e
    move v1, v15

    .line 295
    :goto_5
    if-eq v8, v14, :cond_f

    .line 296
    .line 297
    move v2, v7

    .line 298
    goto :goto_6

    .line 299
    :cond_f
    move/from16 v2, v16

    .line 300
    .line 301
    :goto_6
    iget-object v4, v0, Landroid/support/v7/widget/RecyclerView;->aG:[I

    .line 302
    .line 303
    const/4 v5, 0x0

    .line 304
    invoke-virtual/range {v0 .. v5}, Landroid/support/v7/widget/RecyclerView;->aq(II[I[II)Z

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    if-eqz v1, :cond_10

    .line 309
    .line 310
    aget v1, v3, v7

    .line 311
    .line 312
    sub-int/2addr v15, v1

    .line 313
    aget v1, v3, v8

    .line 314
    .line 315
    sub-int v16, v16, v1

    .line 316
    .line 317
    aget v1, v10, v7

    .line 318
    .line 319
    aget v2, v4, v7

    .line 320
    .line 321
    add-int/2addr v1, v2

    .line 322
    aput v1, v10, v7

    .line 323
    .line 324
    aget v1, v10, v8

    .line 325
    .line 326
    aget v2, v4, v8

    .line 327
    .line 328
    add-int/2addr v1, v2

    .line 329
    aput v1, v10, v8

    .line 330
    .line 331
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    invoke-interface {v1, v8}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 336
    .line 337
    .line 338
    :cond_10
    move/from16 v10, v16

    .line 339
    .line 340
    aget v1, v4, v7

    .line 341
    .line 342
    sub-int/2addr v11, v1

    .line 343
    iput v11, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 344
    .line 345
    aget v1, v4, v8

    .line 346
    .line 347
    sub-int/2addr v12, v1

    .line 348
    iput v12, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 349
    .line 350
    if-eq v8, v13, :cond_11

    .line 351
    .line 352
    move v1, v7

    .line 353
    goto :goto_7

    .line 354
    :cond_11
    move v1, v15

    .line 355
    :goto_7
    if-eq v8, v14, :cond_12

    .line 356
    .line 357
    move v2, v7

    .line 358
    goto :goto_8

    .line 359
    :cond_12
    move v2, v10

    .line 360
    :goto_8
    const/4 v4, 0x1

    .line 361
    const/4 v6, 0x0

    .line 362
    const/4 v3, 0x0

    .line 363
    move-object/from16 v5, p1

    .line 364
    .line 365
    invoke-virtual/range {v0 .. v6}, Landroid/support/v7/widget/RecyclerView;->av(IIIILandroid/view/MotionEvent;I)Z

    .line 366
    .line 367
    .line 368
    move-result v1

    .line 369
    if-eqz v1, :cond_13

    .line 370
    .line 371
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    invoke-interface {v1, v8}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 376
    .line 377
    .line 378
    :cond_13
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->J:Liz;

    .line 379
    .line 380
    if-eqz v1, :cond_1c

    .line 381
    .line 382
    if-nez v15, :cond_14

    .line 383
    .line 384
    if-eqz v10, :cond_1c

    .line 385
    .line 386
    goto :goto_9

    .line 387
    :cond_14
    move v7, v15

    .line 388
    :goto_9
    invoke-virtual {v1, v0, v7, v10}, Liz;->a(Landroid/support/v7/widget/RecyclerView;II)V

    .line 389
    .line 390
    .line 391
    goto :goto_c

    .line 392
    :cond_15
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 393
    .line 394
    invoke-virtual {v2, v9}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 395
    .line 396
    .line 397
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 398
    .line 399
    iget v4, v0, Landroid/support/v7/widget/RecyclerView;->aA:I

    .line 400
    .line 401
    const/16 v5, 0x3e8

    .line 402
    .line 403
    int-to-float v6, v4

    .line 404
    invoke-virtual {v2, v5, v6}, Landroid/view/VelocityTracker;->computeCurrentVelocity(IF)V

    .line 405
    .line 406
    .line 407
    const/4 v2, 0x0

    .line 408
    if-eqz v1, :cond_16

    .line 409
    .line 410
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 411
    .line 412
    iget v5, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 413
    .line 414
    invoke-virtual {v1, v5}, Landroid/view/VelocityTracker;->getXVelocity(I)F

    .line 415
    .line 416
    .line 417
    move-result v1

    .line 418
    neg-float v1, v1

    .line 419
    goto :goto_a

    .line 420
    :cond_16
    move v1, v2

    .line 421
    :goto_a
    if-eqz v3, :cond_17

    .line 422
    .line 423
    iget-object v3, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 424
    .line 425
    iget v5, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 426
    .line 427
    invoke-virtual {v3, v5}, Landroid/view/VelocityTracker;->getYVelocity(I)F

    .line 428
    .line 429
    .line 430
    move-result v3

    .line 431
    neg-float v3, v3

    .line 432
    goto :goto_b

    .line 433
    :cond_17
    move v3, v2

    .line 434
    :goto_b
    cmpl-float v5, v1, v2

    .line 435
    .line 436
    if-nez v5, :cond_18

    .line 437
    .line 438
    cmpl-float v2, v3, v2

    .line 439
    .line 440
    if-eqz v2, :cond_19

    .line 441
    .line 442
    :cond_18
    float-to-int v1, v1

    .line 443
    float-to-int v2, v3

    .line 444
    iget v3, v0, Landroid/support/v7/widget/RecyclerView;->F:I

    .line 445
    .line 446
    invoke-virtual {v0, v1, v2, v3, v4}, Landroid/support/v7/widget/RecyclerView;->ar(IIII)Z

    .line 447
    .line 448
    .line 449
    move-result v1

    .line 450
    if-nez v1, :cond_1a

    .line 451
    .line 452
    :cond_19
    invoke-virtual {v0, v7}, Landroid/support/v7/widget/RecyclerView;->aj(I)V

    .line 453
    .line 454
    .line 455
    :cond_1a
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aV()V

    .line 456
    .line 457
    .line 458
    goto :goto_d

    .line 459
    :cond_1b
    move-object v5, v6

    .line 460
    invoke-virtual {v5, v7}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 461
    .line 462
    .line 463
    move-result v1

    .line 464
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->au:I

    .line 465
    .line 466
    invoke-virtual {v5}, Landroid/view/MotionEvent;->getX()F

    .line 467
    .line 468
    .line 469
    move-result v1

    .line 470
    add-float/2addr v1, v11

    .line 471
    float-to-int v1, v1

    .line 472
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->ay:I

    .line 473
    .line 474
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->aw:I

    .line 475
    .line 476
    invoke-virtual {v5}, Landroid/view/MotionEvent;->getY()F

    .line 477
    .line 478
    .line 479
    move-result v1

    .line 480
    add-float/2addr v1, v11

    .line 481
    float-to-int v1, v1

    .line 482
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->az:I

    .line 483
    .line 484
    iput v1, v0, Landroid/support/v7/widget/RecyclerView;->ax:I

    .line 485
    .line 486
    invoke-direct {v0, v7}, Landroid/support/v7/widget/RecyclerView;->aW(I)V

    .line 487
    .line 488
    .line 489
    :cond_1c
    :goto_c
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->av:Landroid/view/VelocityTracker;

    .line 490
    .line 491
    invoke-virtual {v0, v9}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 492
    .line 493
    .line 494
    :goto_d
    invoke-virtual {v9}, Landroid/view/MotionEvent;->recycle()V

    .line 495
    .line 496
    .line 497
    goto :goto_e

    .line 498
    :cond_1d
    move-object v5, v6

    .line 499
    invoke-interface {v1, v5}, Lkh;->l(Landroid/view/MotionEvent;)V

    .line 500
    .line 501
    .line 502
    invoke-virtual {v5}, Landroid/view/MotionEvent;->getAction()I

    .line 503
    .line 504
    .line 505
    move-result v1

    .line 506
    if-eq v1, v2, :cond_1e

    .line 507
    .line 508
    if-ne v1, v8, :cond_1f

    .line 509
    .line 510
    :cond_1e
    const/4 v1, 0x0

    .line 511
    iput-object v1, v0, Landroid/support/v7/widget/RecyclerView;->ak:Lkh;

    .line 512
    .line 513
    :cond_1f
    invoke-direct {v0}, Landroid/support/v7/widget/RecyclerView;->aM()V

    .line 514
    .line 515
    .line 516
    :goto_e
    move v7, v8

    .line 517
    :cond_20
    return v7
.end method

.method public final removeDetachedView(Landroid/view/View;Z)V
    .locals 2

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {v0}, Lku;->x()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lku;->j()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {v0}, Lku;->A()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-nez v1, :cond_1

    .line 22
    .line 23
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 24
    .line 25
    new-instance p2, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    const-string v1, "Called removeDetachedView with a view which is not flagged as tmp detached."

    .line 28
    .line 29
    invoke-direct {p2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p1

    .line 50
    :cond_1
    :goto_0
    invoke-virtual {p1}, Landroid/view/View;->clearAnimation()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->E(Landroid/view/View;)V

    .line 54
    .line 55
    .line 56
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->removeDetachedView(Landroid/view/View;Z)V

    .line 57
    .line 58
    .line 59
    return-void
.end method

.method public final requestChildFocus(Landroid/view/View;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkd;->bs()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    invoke-direct {p0, p1, p2}, Landroid/support/v7/widget/RecyclerView;->aT(Landroid/view/View;Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->requestChildFocus(Landroid/view/View;Landroid/view/View;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final requestChildRectangleOnScreen(Landroid/view/View;Landroid/graphics/Rect;Z)Z
    .locals 6

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x24

    .line 4
    .line 5
    if-lt v0, v1, :cond_6

    .line 6
    .line 7
    invoke-static {}, Lkz;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const v1, 0x387521

    .line 12
    .line 13
    .line 14
    if-lt v0, v1, :cond_6

    .line 15
    .line 16
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->ai:Landroid/graphics/Rect;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    new-instance v0, Landroid/graphics/Rect;

    .line 21
    .line 22
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Landroid/support/v7/widget/RecyclerView;->ai:Landroid/graphics/Rect;

    .line 26
    .line 27
    :cond_0
    move-object v3, v0

    .line 28
    invoke-virtual {v3, p2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    instance-of v0, p2, Lke;

    .line 36
    .line 37
    if-eqz v0, :cond_5

    .line 38
    .line 39
    check-cast p2, Lke;

    .line 40
    .line 41
    iget-boolean v0, p2, Lke;->e:Z

    .line 42
    .line 43
    if-nez v0, :cond_5

    .line 44
    .line 45
    iget-object p2, p2, Lke;->d:Landroid/graphics/Rect;

    .line 46
    .line 47
    invoke-virtual {p1}, Landroid/view/View;->getScrollX()I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    neg-int v0, v0

    .line 52
    invoke-virtual {p1}, Landroid/view/View;->getScrollY()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    neg-int v1, v1

    .line 57
    invoke-virtual {v3, v0, v1}, Landroid/graphics/Rect;->offset(II)V

    .line 58
    .line 59
    .line 60
    iget v0, v3, Landroid/graphics/Rect;->left:I

    .line 61
    .line 62
    if-gtz v0, :cond_1

    .line 63
    .line 64
    iget v0, v3, Landroid/graphics/Rect;->left:I

    .line 65
    .line 66
    iget v1, p2, Landroid/graphics/Rect;->left:I

    .line 67
    .line 68
    sub-int/2addr v0, v1

    .line 69
    iput v0, v3, Landroid/graphics/Rect;->left:I

    .line 70
    .line 71
    :cond_1
    iget v0, v3, Landroid/graphics/Rect;->right:I

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-lt v0, v1, :cond_2

    .line 78
    .line 79
    iget v0, v3, Landroid/graphics/Rect;->right:I

    .line 80
    .line 81
    iget v1, p2, Landroid/graphics/Rect;->right:I

    .line 82
    .line 83
    add-int/2addr v0, v1

    .line 84
    iput v0, v3, Landroid/graphics/Rect;->right:I

    .line 85
    .line 86
    :cond_2
    iget v0, v3, Landroid/graphics/Rect;->top:I

    .line 87
    .line 88
    if-gtz v0, :cond_3

    .line 89
    .line 90
    iget v0, v3, Landroid/graphics/Rect;->top:I

    .line 91
    .line 92
    iget v1, p2, Landroid/graphics/Rect;->top:I

    .line 93
    .line 94
    sub-int/2addr v0, v1

    .line 95
    iput v0, v3, Landroid/graphics/Rect;->top:I

    .line 96
    .line 97
    :cond_3
    iget v0, v3, Landroid/graphics/Rect;->bottom:I

    .line 98
    .line 99
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    if-lt v0, v1, :cond_4

    .line 104
    .line 105
    iget v0, v3, Landroid/graphics/Rect;->bottom:I

    .line 106
    .line 107
    iget p2, p2, Landroid/graphics/Rect;->bottom:I

    .line 108
    .line 109
    add-int/2addr v0, p2

    .line 110
    iput v0, v3, Landroid/graphics/Rect;->bottom:I

    .line 111
    .line 112
    :cond_4
    invoke-virtual {p1}, Landroid/view/View;->getScrollX()I

    .line 113
    .line 114
    .line 115
    move-result p2

    .line 116
    invoke-virtual {p1}, Landroid/view/View;->getScrollY()I

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    invoke-virtual {v3, p2, v0}, Landroid/graphics/Rect;->offset(II)V

    .line 121
    .line 122
    .line 123
    :cond_5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 124
    .line 125
    const/4 v5, 0x0

    .line 126
    move-object v1, p0

    .line 127
    move-object v2, p1

    .line 128
    move v4, p3

    .line 129
    invoke-virtual/range {v0 .. v5}, Lkd;->bt(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;Landroid/graphics/Rect;ZZ)Z

    .line 130
    .line 131
    .line 132
    move-result p0

    .line 133
    goto :goto_0

    .line 134
    :cond_6
    move-object v1, p0

    .line 135
    move-object v2, p1

    .line 136
    move v4, p3

    .line 137
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 138
    .line 139
    const/4 v5, 0x0

    .line 140
    move-object v3, p2

    .line 141
    invoke-virtual/range {v0 .. v5}, Lkd;->bt(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;Landroid/graphics/Rect;ZZ)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    :goto_0
    return p0
.end method

.method public final requestDisallowInterceptTouchEvent(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->aj:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :goto_0
    if-ge v2, v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    check-cast v3, Lkh;

    .line 15
    .line 16
    invoke-interface {v3, p1}, Lkh;->d(Z)V

    .line 17
    .line 18
    .line 19
    add-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->requestDisallowInterceptTouchEvent(Z)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final requestFocus(ILandroid/graphics/Rect;)Z
    .locals 4

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->al:Ljava/lang/Runnable;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->q:Z

    .line 12
    .line 13
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 29
    .line 30
    if-nez v1, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->C()V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 36
    .line 37
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 38
    .line 39
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 40
    .line 41
    invoke-virtual {v1, p1, v2, v3}, Lkd;->ch(ILkj;Lkr;)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    :cond_0
    const/4 v1, 0x1

    .line 46
    if-eqz v2, :cond_1

    .line 47
    .line 48
    invoke-virtual {v2, p1, p2}, Landroid/view/View;->requestFocus(ILandroid/graphics/Rect;)Z

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    if-nez v2, :cond_4

    .line 53
    .line 54
    :cond_1
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->requestFocus(ILandroid/graphics/Rect;)Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-nez v2, :cond_4

    .line 59
    .line 60
    iput-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->an:Z

    .line 61
    .line 62
    :try_start_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getRootView()Landroid/view/View;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-virtual {v2}, Landroid/view/View;->findFocus()Landroid/view/View;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-super {p0, v2, p1}, Landroid/view/ViewGroup;->focusSearch(Landroid/view/View;I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    if-eqz v2, :cond_2

    .line 75
    .line 76
    invoke-virtual {v2, p1, p2}, Landroid/view/View;->requestFocus(ILandroid/graphics/Rect;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 77
    .line 78
    .line 79
    :cond_2
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->an:Z

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :catchall_0
    move-exception p1

    .line 83
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->an:Z

    .line 84
    .line 85
    throw p1

    .line 86
    :cond_3
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->requestFocus(ILandroid/graphics/Rect;)Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    :cond_4
    :goto_0
    return v1
.end method

.method public final requestLayout()V
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/RecyclerView;->ao:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-super {p0}, Landroid/view/ViewGroup;->requestLayout()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final scrollBy(II)V
    .locals 11

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string p0, "RecyclerView"

    .line 6
    .line 7
    const-string p1, "Cannot scroll without a LayoutManager set. Call setLayoutManager with a non-null argument."

    .line 8
    .line 9
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    goto :goto_2

    .line 13
    :cond_0
    iget-boolean v1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 14
    .line 15
    if-nez v1, :cond_4

    .line 16
    .line 17
    invoke-virtual {v0}, Lkd;->an()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 22
    .line 23
    invoke-virtual {v1}, Lkd;->ao()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    const/4 v2, 0x1

    .line 28
    if-nez v0, :cond_1

    .line 29
    .line 30
    if-eqz v1, :cond_4

    .line 31
    .line 32
    move v1, v2

    .line 33
    :cond_1
    const/4 v3, 0x0

    .line 34
    if-eq v2, v0, :cond_2

    .line 35
    .line 36
    move v5, v3

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    move v5, p1

    .line 39
    :goto_0
    if-eq v2, v1, :cond_3

    .line 40
    .line 41
    move v6, v3

    .line 42
    goto :goto_1

    .line 43
    :cond_3
    move v6, p2

    .line 44
    :goto_1
    const/4 v9, 0x0

    .line 45
    const/4 v10, 0x0

    .line 46
    const/4 v7, -0x1

    .line 47
    const/4 v8, -0x1

    .line 48
    move-object v4, p0

    .line 49
    invoke-virtual/range {v4 .. v10}, Landroid/support/v7/widget/RecyclerView;->av(IIIILandroid/view/MotionEvent;I)Z

    .line 50
    .line 51
    .line 52
    :cond_4
    :goto_2
    return-void
.end method

.method public final scrollTo(II)V
    .locals 0

    .line 1
    const-string p0, "RecyclerView"

    .line 2
    .line 3
    const-string p1, "RecyclerView does not support scrolling to an absolute position. Use scrollToPosition instead"

    .line 4
    .line 5
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final sendAccessibilityEventUnchecked(Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getContentChangeTypes()I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move p1, v0

    .line 16
    :goto_0
    if-eqz p1, :cond_1

    .line 17
    .line 18
    move v0, p1

    .line 19
    :cond_1
    iget p1, p0, Landroid/support/v7/widget/RecyclerView;->aq:I

    .line 20
    .line 21
    or-int/2addr p1, v0

    .line 22
    iput p1, p0, Landroid/support/v7/widget/RecyclerView;->aq:I

    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_2
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->sendAccessibilityEventUnchecked(Landroid/view/accessibility/AccessibilityEvent;)V

    .line 26
    .line 27
    .line 28
    :goto_1
    return-void
.end method

.method public final setClipToPadding(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->O()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 9
    .line 10
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 11
    .line 12
    .line 13
    iget-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->p:Z

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final setLayoutTransition(Landroid/animation/LayoutTransition;)V
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->setLayoutTransition(Landroid/animation/LayoutTransition;)V

    .line 5
    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    const-string p1, "Providing a LayoutTransition into RecyclerView is not supported. Please use setItemAnimator() instead for animating changes to the items in this RecyclerView"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public final setNestedScrollingEnabled(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Lbns;->a(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final startNestedScroll(I)Z
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, p1, v0}, Lbns;->h(II)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final stopNestedScroll()V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/RecyclerView;->aL()Lbns;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Lbns;->b(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final suppressLayout(Z)V
    .locals 8

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    const-string v0, "Do not suppressLayout in layout or scroll"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->it(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    if-nez p1, :cond_1

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 14
    .line 15
    iget-boolean v0, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 24
    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 28
    .line 29
    .line 30
    :cond_0
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->r:Z

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 34
    .line 35
    .line 36
    move-result-wide v0

    .line 37
    const/4 v6, 0x0

    .line 38
    const/4 v7, 0x0

    .line 39
    const/4 v4, 0x3

    .line 40
    const/4 v5, 0x0

    .line 41
    move-wide v2, v0

    .line 42
    invoke-static/range {v0 .. v7}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 47
    .line 48
    .line 49
    const/4 p1, 0x1

    .line 50
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->s:Z

    .line 51
    .line 52
    iput-boolean p1, p0, Landroid/support/v7/widget/RecyclerView;->ap:Z

    .line 53
    .line 54
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 55
    .line 56
    .line 57
    :cond_2
    :goto_0
    return-void
.end method

.method final y()V
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lid;->b()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    if-ge v2, v0, :cond_1

    .line 10
    .line 11
    iget-object v3, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 12
    .line 13
    invoke-virtual {v3, v2}, Lid;->e(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-static {v3}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-virtual {v3}, Lku;->A()Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-nez v4, :cond_0

    .line 26
    .line 27
    invoke-virtual {v3}, Lku;->g()V

    .line 28
    .line 29
    .line 30
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 34
    .line 35
    iget-object v0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    move v3, v1

    .line 42
    :goto_1
    if-ge v3, v2, :cond_2

    .line 43
    .line 44
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    check-cast v4, Lku;

    .line 49
    .line 50
    invoke-virtual {v4}, Lku;->g()V

    .line 51
    .line 52
    .line 53
    add-int/lit8 v3, v3, 0x1

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    iget-object v0, p0, Lkj;->a:Ljava/util/ArrayList;

    .line 57
    .line 58
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    move v3, v1

    .line 63
    :goto_2
    if-ge v3, v2, :cond_3

    .line 64
    .line 65
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    check-cast v4, Lku;

    .line 70
    .line 71
    invoke-virtual {v4}, Lku;->g()V

    .line 72
    .line 73
    .line 74
    add-int/lit8 v3, v3, 0x1

    .line 75
    .line 76
    goto :goto_2

    .line 77
    :cond_3
    iget-object v0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 78
    .line 79
    if-eqz v0, :cond_4

    .line 80
    .line 81
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    :goto_3
    if-ge v1, v0, :cond_4

    .line 86
    .line 87
    iget-object v2, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 88
    .line 89
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    check-cast v2, Lku;

    .line 94
    .line 95
    invoke-virtual {v2}, Lku;->g()V

    .line 96
    .line 97
    .line 98
    add-int/lit8 v1, v1, 0x1

    .line 99
    .line 100
    goto :goto_3

    .line 101
    :cond_4
    return-void
.end method

.method public final z()V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->u:Ljava/util/List;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
