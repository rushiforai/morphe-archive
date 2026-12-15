.class public final Ljcu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lcdh;


# static fields
.field public static final a:Lxhg;

.field public static final n:Lkvl;


# instance fields
.field public final b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public final c:Lpnq;

.field public final d:Ljdn;

.field public final e:Lqhw;

.field public final f:Lqao;

.field public final g:Lcdc;

.field public final h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public final i:Lreh;

.field public final j:Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

.field public final k:Lcom/google/android/material/button/MaterialButton;

.field public l:Landroid/view/inputmethod/EditorInfo;

.field public m:Lojw;

.field private final o:Ladci;

.field private final p:Lacth;

.field private final q:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljcu;->n:Lkvl;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/search/customsticker/ui/CustomStickerTabBodyController"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ljcu;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lpnq;Ljdn;Lacwc;Lqhw;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    const-string v5, "keyboardView"

    .line 12
    .line 13
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v5, "keyboardDelegate"

    .line 17
    .line 18
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v5, "viewModel"

    .line 22
    .line 23
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string v5, "mainContext"

    .line 27
    .line 28
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v1, v0, Ljcu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 35
    .line 36
    iput-object v2, v0, Ljcu;->c:Lpnq;

    .line 37
    .line 38
    iput-object v3, v0, Ljcu;->d:Ljdn;

    .line 39
    .line 40
    move-object/from16 v5, p5

    .line 41
    .line 42
    iput-object v5, v0, Ljcu;->e:Lqhw;

    .line 43
    .line 44
    new-instance v5, Lqao;

    .line 45
    .line 46
    invoke-direct {v5}, Lqao;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v5, v0, Ljcu;->f:Lqao;

    .line 50
    .line 51
    iget-object v6, v5, Lqao;->a:Lcdc;

    .line 52
    .line 53
    iput-object v6, v0, Ljcu;->g:Lcdc;

    .line 54
    .line 55
    invoke-static {v4, v6}, Lrfl;->G(Lacwc;Lcdc;)Ladci;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    iput-object v4, v0, Ljcu;->o:Ladci;

    .line 60
    .line 61
    const v6, 0x7f0b0211

    .line 62
    .line 63
    .line 64
    invoke-static {v1, v6}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    const-string v7, "requireViewById(...)"

    .line 69
    .line 70
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    check-cast v6, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 74
    .line 75
    iput-object v6, v0, Ljcu;->h:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 76
    .line 77
    const v8, 0x7f0b02c7

    .line 78
    .line 79
    .line 80
    invoke-static {v1, v8}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object v8

    .line 84
    invoke-static {v8, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    check-cast v8, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 88
    .line 89
    iput-object v8, v0, Ljcu;->j:Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 90
    .line 91
    const v7, 0x7f0b0210

    .line 92
    .line 93
    .line 94
    invoke-static {v1, v7}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 95
    .line 96
    .line 97
    move-result-object v7

    .line 98
    move-object v8, v7

    .line 99
    check-cast v8, Lcom/google/android/material/button/MaterialButton;

    .line 100
    .line 101
    new-instance v9, Liuj;

    .line 102
    .line 103
    const/4 v10, 0x4

    .line 104
    invoke-direct {v9, v0, v10}, Liuj;-><init>(Ljava/lang/Object;I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v8, v9}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 108
    .line 109
    .line 110
    const-string v9, "apply(...)"

    .line 111
    .line 112
    invoke-static {v7, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    iput-object v8, v0, Ljcu;->k:Lcom/google/android/material/button/MaterialButton;

    .line 116
    .line 117
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    invoke-static {v7}, Lkwf;->B(Landroid/content/Context;)I

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    iput v7, v0, Ljcu;->q:I

    .line 126
    .line 127
    new-instance v8, Ldlu;

    .line 128
    .line 129
    const/16 v9, 0x14

    .line 130
    .line 131
    invoke-direct {v8, v0, v9}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    new-instance v9, Lacto;

    .line 135
    .line 136
    invoke-direct {v9, v8}, Lacto;-><init>(Lacxh;)V

    .line 137
    .line 138
    .line 139
    iput-object v9, v0, Ljcu;->p:Lacth;

    .line 140
    .line 141
    sget-object v8, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 142
    .line 143
    const-string v9, "DUMMY_EDITOR_INFO"

    .line 144
    .line 145
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    iput-object v8, v0, Ljcu;->l:Landroid/view/inputmethod/EditorInfo;

    .line 149
    .line 150
    sget-object v8, Lojw;->c:Lojw;

    .line 151
    .line 152
    iput-object v8, v0, Ljcu;->m:Lojw;

    .line 153
    .line 154
    const/4 v8, 0x3

    .line 155
    if-ne v7, v8, :cond_0

    .line 156
    .line 157
    sget-object v9, Ljcu;->a:Lxhg;

    .line 158
    .line 159
    invoke-virtual {v9}, Lxgw;->c()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v9

    .line 163
    const/16 v11, 0x54

    .line 164
    .line 165
    const-string v12, "CustomStickerTabBodyController.kt"

    .line 166
    .line 167
    const-string v13, "com/google/android/apps/inputmethod/libs/search/customsticker/ui/CustomStickerTabBodyController"

    .line 168
    .line 169
    const-string v14, "<init>"

    .line 170
    .line 171
    invoke-interface {v9, v13, v14, v11, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object v9

    .line 175
    check-cast v9, Lxhd;

    .line 176
    .line 177
    const-string v11, "Large layout is not supported yet!"

    .line 178
    .line 179
    invoke-interface {v9, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    :cond_0
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 183
    .line 184
    .line 185
    move-result-object v9

    .line 186
    const-string v11, "getContext(...)"

    .line 187
    .line 188
    invoke-static {v9, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    new-instance v11, Lhpt;

    .line 192
    .line 193
    const/16 v12, 0x8

    .line 194
    .line 195
    invoke-direct {v11, v0, v12}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    new-instance v13, Lwza;

    .line 199
    .line 200
    invoke-direct {v13, v10}, Lwza;-><init>(I)V

    .line 201
    .line 202
    .line 203
    new-instance v14, Lpqu;

    .line 204
    .line 205
    invoke-direct {v14}, Lpqu;-><init>()V

    .line 206
    .line 207
    .line 208
    const/4 v15, -0x1

    .line 209
    invoke-virtual {v14, v15}, Lpqu;->d(I)V

    .line 210
    .line 211
    .line 212
    sget v16, Lrez;->t:I

    .line 213
    .line 214
    new-instance v10, Lqbv;

    .line 215
    .line 216
    invoke-direct {v10, v12}, Lqbv;-><init>(I)V

    .line 217
    .line 218
    .line 219
    const v12, 0x7f0e008e

    .line 220
    .line 221
    .line 222
    invoke-virtual {v14, v12, v10}, Lpqu;->f(ILwqz;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v14}, Lpqu;->b()Lrfc;

    .line 226
    .line 227
    .line 228
    move-result-object v10

    .line 229
    const-class v12, Ljdd;

    .line 230
    .line 231
    invoke-virtual {v13, v12, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    new-instance v10, Lpqu;

    .line 235
    .line 236
    invoke-direct {v10}, Lpqu;-><init>()V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v10, v15}, Lpqu;->d(I)V

    .line 240
    .line 241
    .line 242
    new-instance v12, Lizo;

    .line 243
    .line 244
    const/4 v14, 0x7

    .line 245
    const/4 v15, 0x0

    .line 246
    invoke-direct {v12, v4, v3, v14, v15}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 247
    .line 248
    .line 249
    const v14, 0x7f0e008d

    .line 250
    .line 251
    .line 252
    invoke-virtual {v10, v14, v12}, Lpqu;->f(ILwqz;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v10}, Lpqu;->b()Lrfc;

    .line 256
    .line 257
    .line 258
    move-result-object v10

    .line 259
    const-class v12, Ljdc;

    .line 260
    .line 261
    invoke-virtual {v13, v12, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    new-instance v10, Lpqu;

    .line 265
    .line 266
    invoke-direct {v10}, Lpqu;-><init>()V

    .line 267
    .line 268
    .line 269
    new-instance v12, Ljct;

    .line 270
    .line 271
    invoke-direct {v12, v4, v3, v2, v11}, Ljct;-><init>(Ladci;Ljdn;Lpnq;Ljava/util/function/Supplier;)V

    .line 272
    .line 273
    .line 274
    const v2, 0x7f0e008c

    .line 275
    .line 276
    .line 277
    invoke-virtual {v10, v2, v12}, Lpqu;->f(ILwqz;)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v10}, Lpqu;->b()Lrfc;

    .line 281
    .line 282
    .line 283
    move-result-object v2

    .line 284
    const-class v3, Ljbw;

    .line 285
    .line 286
    invoke-virtual {v13, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    invoke-static {v13, v9, v15}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    iput-object v2, v0, Ljcu;->i:Lreh;

    .line 294
    .line 295
    new-instance v2, Landroid/support/v7/widget/GridLayoutManager;

    .line 296
    .line 297
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 298
    .line 299
    .line 300
    add-int/lit8 v1, v7, -0x1

    .line 301
    .line 302
    if-eqz v7, :cond_3

    .line 303
    .line 304
    if-eqz v1, :cond_2

    .line 305
    .line 306
    const/4 v3, 0x1

    .line 307
    if-eq v1, v3, :cond_1

    .line 308
    .line 309
    const/4 v3, 0x2

    .line 310
    if-eq v1, v3, :cond_1

    .line 311
    .line 312
    new-instance v0, Lacti;

    .line 313
    .line 314
    invoke-direct {v0}, Lacti;-><init>()V

    .line 315
    .line 316
    .line 317
    throw v0

    .line 318
    :cond_1
    const/4 v10, 0x6

    .line 319
    goto :goto_0

    .line 320
    :cond_2
    const/4 v10, 0x4

    .line 321
    :goto_0
    invoke-direct {v2, v10, v15}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 322
    .line 323
    .line 324
    invoke-virtual {v6, v2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 325
    .line 326
    .line 327
    new-instance v1, Ljcr;

    .line 328
    .line 329
    invoke-direct {v1, v0, v15, v8, v15}, Ljcr;-><init>(Ljcu;Lacvx;I[C)V

    .line 330
    .line 331
    .line 332
    const/4 v0, 0x0

    .line 333
    invoke-static {v4, v15, v0, v1, v8}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 334
    .line 335
    .line 336
    invoke-virtual {v5}, Lqao;->a()V

    .line 337
    .line 338
    .line 339
    return-void

    .line 340
    :cond_3
    throw v15
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 0

    .line 1
    iget-object p0, p0, Ljcu;->g:Lcdc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final a()Landroid/content/Context;
    .locals 0

    .line 1
    iget-object p0, p0, Ljcu;->p:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/content/Context;

    .line 8
    .line 9
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljcu;->f:Lqao;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqao;->c()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ljcu;->k:Lcom/google/android/material/button/MaterialButton;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
