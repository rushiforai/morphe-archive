.class public final Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;
.super Landroid/support/v7/widget/StaggeredGridLayoutManager;
.source "PG"


# instance fields
.field private I:I

.field private J:I

.field private K:[I

.field private L:Z

.field private M:I

.field private final N:Lacjv;

.field private l:I

.field private m:I

.field private n:I

.field private o:I

.field private p:Z

.field private q:Z

.field private r:I

.field private s:[I


# direct methods
.method public constructor <init>(ILacjv;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;-><init>(I)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    new-array v0, p1, [I

    .line 6
    .line 7
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->s:[I

    .line 8
    .line 9
    const/4 v0, -0x1

    .line 10
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 11
    .line 12
    const v0, 0x7fffffff

    .line 13
    .line 14
    .line 15
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 16
    .line 17
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->N:Lacjv;

    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    invoke-virtual {p0, p2}, Lkd;->ab(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 24
    .line 25
    if-eqz p2, :cond_0

    .line 26
    .line 27
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 28
    .line 29
    invoke-virtual {p0}, Lkd;->bk()V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public static Y([I)I
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    const v1, 0x7fffffff

    .line 3
    .line 4
    .line 5
    move v2, v1

    .line 6
    :goto_0
    array-length v3, p0

    .line 7
    if-ge v0, v3, :cond_1

    .line 8
    .line 9
    aget v3, p0, v0

    .line 10
    .line 11
    if-ltz v3, :cond_0

    .line 12
    .line 13
    if-ge v3, v2, :cond_0

    .line 14
    .line 15
    move v2, v3

    .line 16
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    if-ne v2, v1, :cond_2

    .line 20
    .line 21
    const/4 v2, -0x1

    .line 22
    :cond_2
    return v2
.end method

.method public static final ac(Landroid/view/View;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 10
    .line 11
    iget v0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :goto_0
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->bM(Landroid/view/View;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    sub-int/2addr p0, v0

    .line 20
    return p0
.end method

.method private final ad()V
    .locals 2

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->J:I

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 9
    .line 10
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 11
    .line 12
    const v0, 0x7fffffff

    .line 13
    .line 14
    .line 15
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 16
    .line 17
    return-void
.end method

.method private final ag()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lkd;->aD()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget v2, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 8
    .line 9
    iget v3, v0, Lkd;->E:I

    .line 10
    .line 11
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    sub-int/2addr v3, v4

    .line 16
    invoke-virtual {v0}, Lkd;->aK()I

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    sub-int/2addr v3, v4

    .line 21
    const/4 v4, 0x0

    .line 22
    if-lez v1, :cond_18

    .line 23
    .line 24
    if-lez v2, :cond_18

    .line 25
    .line 26
    if-lez v3, :cond_18

    .line 27
    .line 28
    invoke-virtual {v0}, Lkd;->aE()I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    const/4 v6, 0x0

    .line 33
    const/4 v7, 0x1

    .line 34
    if-ne v5, v7, :cond_0

    .line 35
    .line 36
    move v8, v7

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move v8, v6

    .line 39
    :goto_0
    iget v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->n:I

    .line 40
    .line 41
    if-ne v3, v9, :cond_1

    .line 42
    .line 43
    iget v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->o:I

    .line 44
    .line 45
    if-ne v2, v9, :cond_1

    .line 46
    .line 47
    iget-boolean v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->p:Z

    .line 48
    .line 49
    if-ne v8, v9, :cond_1

    .line 50
    .line 51
    iget v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 52
    .line 53
    invoke-static {v0, v9}, Lkz;->g(Landroid/support/v7/widget/StaggeredGridLayoutManager;I)Z

    .line 54
    .line 55
    .line 56
    move-result v10

    .line 57
    if-nez v10, :cond_2

    .line 58
    .line 59
    :cond_1
    iput v6, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 60
    .line 61
    move v9, v6

    .line 62
    :cond_2
    if-ge v9, v1, :cond_19

    .line 63
    .line 64
    iput v3, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->n:I

    .line 65
    .line 66
    iput v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->o:I

    .line 67
    .line 68
    iput-boolean v8, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->p:Z

    .line 69
    .line 70
    div-int/2addr v3, v2

    .line 71
    invoke-static {v7, v3}, Ljava/lang/Math;->max(II)I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    iget v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->l:I

    .line 76
    .line 77
    sub-int/2addr v3, v9

    .line 78
    invoke-static {v7, v3}, Ljava/lang/Math;->max(II)I

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    iget v9, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 83
    .line 84
    iget-object v10, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 85
    .line 86
    if-nez v10, :cond_3

    .line 87
    .line 88
    new-instance v10, Lnu;

    .line 89
    .line 90
    invoke-direct {v10, v4}, Lnu;-><init>([B)V

    .line 91
    .line 92
    .line 93
    iput-object v10, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    if-nez v9, :cond_4

    .line 97
    .line 98
    iget-object v10, v10, Lnu;->b:Ljava/lang/Object;

    .line 99
    .line 100
    if-eqz v10, :cond_4

    .line 101
    .line 102
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 103
    .line 104
    .line 105
    :cond_4
    :goto_1
    iget-object v10, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 106
    .line 107
    add-int/lit8 v11, v1, -0x1

    .line 108
    .line 109
    invoke-virtual {v10, v11}, Lnu;->d(I)V

    .line 110
    .line 111
    .line 112
    const/4 v10, -0x1

    .line 113
    if-nez v9, :cond_5

    .line 114
    .line 115
    iget-object v9, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 116
    .line 117
    iget-object v9, v9, Lnu;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v9, [I

    .line 120
    .line 121
    array-length v11, v9

    .line 122
    if-le v11, v1, :cond_5

    .line 123
    .line 124
    invoke-static {v9, v1, v11, v10}, Ljava/util/Arrays;->fill([IIII)V

    .line 125
    .line 126
    .line 127
    :cond_5
    iget-object v9, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 128
    .line 129
    if-eqz v9, :cond_7

    .line 130
    .line 131
    move v11, v6

    .line 132
    :goto_2
    array-length v12, v9

    .line 133
    if-ge v11, v12, :cond_7

    .line 134
    .line 135
    aget-object v12, v9, v11

    .line 136
    .line 137
    if-eqz v12, :cond_6

    .line 138
    .line 139
    invoke-virtual {v12}, Llg;->m()V

    .line 140
    .line 141
    .line 142
    :cond_6
    add-int/lit8 v11, v11, 0x1

    .line 143
    .line 144
    goto :goto_2

    .line 145
    :cond_7
    iget-object v9, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 146
    .line 147
    iget-object v9, v9, Lnu;->a:Ljava/lang/Object;

    .line 148
    .line 149
    iget v11, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 150
    .line 151
    if-nez v11, :cond_8

    .line 152
    .line 153
    new-array v12, v2, [I

    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_8
    iget-object v12, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->s:[I

    .line 157
    .line 158
    :goto_3
    if-ge v11, v1, :cond_17

    .line 159
    .line 160
    iget-object v13, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->N:Lacjv;

    .line 161
    .line 162
    iget-object v13, v13, Lacjv;->a:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast v13, Lreh;

    .line 165
    .line 166
    invoke-virtual {v13, v11}, Lreh;->y(I)I

    .line 167
    .line 168
    .line 169
    move-result v14

    .line 170
    if-ne v14, v10, :cond_d

    .line 171
    .line 172
    move-object v13, v9

    .line 173
    check-cast v13, [I

    .line 174
    .line 175
    aput v6, v13, v11

    .line 176
    .line 177
    invoke-static {v12}, Lxku;->aD([I)I

    .line 178
    .line 179
    .line 180
    move-result v13

    .line 181
    invoke-static {v12}, Lxku;->aC([I)I

    .line 182
    .line 183
    .line 184
    move-result v14

    .line 185
    if-le v14, v13, :cond_c

    .line 186
    .line 187
    new-array v13, v2, [I

    .line 188
    .line 189
    move v15, v6

    .line 190
    :goto_4
    if-ge v15, v2, :cond_9

    .line 191
    .line 192
    aget v16, v12, v15

    .line 193
    .line 194
    sub-int v16, v14, v16

    .line 195
    .line 196
    aput v16, v13, v15

    .line 197
    .line 198
    add-int/lit8 v15, v15, 0x1

    .line 199
    .line 200
    goto :goto_4

    .line 201
    :cond_9
    iget-object v14, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 202
    .line 203
    if-nez v14, :cond_a

    .line 204
    .line 205
    new-instance v14, Lnu;

    .line 206
    .line 207
    invoke-direct {v14, v4}, Lnu;-><init>([B)V

    .line 208
    .line 209
    .line 210
    iput-object v14, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 211
    .line 212
    :cond_a
    iget-object v14, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 213
    .line 214
    iget-object v15, v14, Lnu;->b:Ljava/lang/Object;

    .line 215
    .line 216
    if-nez v15, :cond_b

    .line 217
    .line 218
    new-instance v15, Ljava/util/ArrayList;

    .line 219
    .line 220
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 221
    .line 222
    .line 223
    iput-object v15, v14, Lnu;->b:Ljava/lang/Object;

    .line 224
    .line 225
    :cond_b
    new-instance v15, Lle;

    .line 226
    .line 227
    invoke-direct {v15}, Ljava/lang/Object;-><init>()V

    .line 228
    .line 229
    .line 230
    iput v11, v15, Lle;->a:I

    .line 231
    .line 232
    iput v10, v15, Lle;->b:I

    .line 233
    .line 234
    iput-object v13, v15, Lle;->c:[I

    .line 235
    .line 236
    iput-boolean v6, v15, Lle;->d:Z

    .line 237
    .line 238
    iget-object v13, v14, Lnu;->b:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-interface {v13, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    :cond_c
    invoke-static {v12, v6}, Ljava/util/Arrays;->fill([II)V

    .line 244
    .line 245
    .line 246
    goto/16 :goto_b

    .line 247
    .line 248
    :cond_d
    if-eqz v8, :cond_e

    .line 249
    .line 250
    add-int/lit8 v14, v2, -0x1

    .line 251
    .line 252
    goto :goto_5

    .line 253
    :cond_e
    move v14, v6

    .line 254
    :goto_5
    if-ne v5, v7, :cond_f

    .line 255
    .line 256
    move v15, v10

    .line 257
    goto :goto_6

    .line 258
    :cond_f
    move v15, v2

    .line 259
    :goto_6
    if-ne v5, v7, :cond_10

    .line 260
    .line 261
    move/from16 v16, v10

    .line 262
    .line 263
    goto :goto_7

    .line 264
    :cond_10
    move/from16 v16, v7

    .line 265
    .line 266
    :goto_7
    add-int v17, v14, v16

    .line 267
    .line 268
    move/from16 v6, v17

    .line 269
    .line 270
    :goto_8
    if-eq v6, v15, :cond_12

    .line 271
    .line 272
    aget v10, v12, v6

    .line 273
    .line 274
    aget v4, v12, v14

    .line 275
    .line 276
    if-ge v10, v4, :cond_11

    .line 277
    .line 278
    move v14, v6

    .line 279
    :cond_11
    add-int v6, v6, v16

    .line 280
    .line 281
    goto :goto_8

    .line 282
    :cond_12
    move-object v4, v9

    .line 283
    check-cast v4, [I

    .line 284
    .line 285
    aput v14, v4, v11

    .line 286
    .line 287
    iget v4, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 288
    .line 289
    if-ne v11, v4, :cond_14

    .line 290
    .line 291
    new-array v4, v2, [I

    .line 292
    .line 293
    aget v6, v12, v14

    .line 294
    .line 295
    const/4 v10, 0x0

    .line 296
    :goto_9
    if-ge v10, v2, :cond_13

    .line 297
    .line 298
    iget v15, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->J:I

    .line 299
    .line 300
    aget v16, v12, v10

    .line 301
    .line 302
    sub-int v16, v16, v6

    .line 303
    .line 304
    add-int v15, v15, v16

    .line 305
    .line 306
    aput v15, v4, v10

    .line 307
    .line 308
    add-int/lit8 v10, v10, 0x1

    .line 309
    .line 310
    goto :goto_9

    .line 311
    :cond_13
    iput-object v4, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 312
    .line 313
    :cond_14
    const-class v4, Lozf;

    .line 314
    .line 315
    invoke-virtual {v13, v4, v11}, Lreh;->E(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v4

    .line 319
    check-cast v4, Lozf;

    .line 320
    .line 321
    const/high16 v6, 0x3f800000    # 1.0f

    .line 322
    .line 323
    if-eqz v4, :cond_15

    .line 324
    .line 325
    iget v10, v4, Lozf;->f:I

    .line 326
    .line 327
    if-lez v10, :cond_15

    .line 328
    .line 329
    iget v4, v4, Lozf;->g:I

    .line 330
    .line 331
    if-lez v4, :cond_15

    .line 332
    .line 333
    int-to-float v4, v4

    .line 334
    int-to-float v10, v10

    .line 335
    div-float/2addr v10, v4

    .line 336
    goto :goto_a

    .line 337
    :cond_15
    move v10, v6

    .line 338
    :goto_a
    invoke-static {v10}, La;->ad(F)Z

    .line 339
    .line 340
    .line 341
    move-result v4

    .line 342
    if-eqz v4, :cond_16

    .line 343
    .line 344
    const/4 v4, 0x0

    .line 345
    cmpl-float v4, v10, v4

    .line 346
    .line 347
    if-lez v4, :cond_16

    .line 348
    .line 349
    move v6, v10

    .line 350
    :cond_16
    int-to-float v4, v3

    .line 351
    div-float/2addr v4, v6

    .line 352
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 353
    .line 354
    .line 355
    move-result v4

    .line 356
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    .line 357
    .line 358
    .line 359
    move-result v4

    .line 360
    aget v6, v12, v14

    .line 361
    .line 362
    iget v10, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->m:I

    .line 363
    .line 364
    add-int/2addr v4, v10

    .line 365
    add-int/2addr v6, v4

    .line 366
    aput v6, v12, v14

    .line 367
    .line 368
    :goto_b
    add-int/lit8 v11, v11, 0x1

    .line 369
    .line 370
    const/4 v4, 0x0

    .line 371
    const/4 v6, 0x0

    .line 372
    const/4 v10, -0x1

    .line 373
    goto/16 :goto_3

    .line 374
    .line 375
    :cond_17
    iput-object v12, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->s:[I

    .line 376
    .line 377
    iput v1, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 378
    .line 379
    goto :goto_c

    .line 380
    :cond_18
    move-object v1, v4

    .line 381
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 382
    .line 383
    :cond_19
    :goto_c
    return-void
.end method


# virtual methods
.method public final E()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final G(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/16 p1, 0x8

    .line 2
    .line 3
    invoke-super {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 8
    .line 9
    iget p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 10
    .line 11
    invoke-static {p2, p3}, Ljava/lang/Math;->min(II)I

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 20
    .line 21
    return-void
.end method

.method public final H()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->H()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 6
    .line 7
    return-void
.end method

.method public final M(I)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    invoke-super {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M(I)V

    .line 5
    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 9
    .line 10
    const-string p1, "StableStaggeredGridLayoutManager only supports VERTICAL orientation."

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public final X()I
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 2
    .line 3
    new-array v0, v0, [I

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->V([I)[I

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->Y([I)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final aS(Landroid/view/View;Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lkz;->h(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final aZ(Ljx;Ljx;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aZ(Ljx;Ljx;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final aa(II)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Llf;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 9
    .line 10
    iput p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 11
    .line 12
    invoke-virtual {p0}, Lkd;->bk()V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 17
    .line 18
    if-ltz p1, :cond_1

    .line 19
    .line 20
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 21
    .line 22
    iput p2, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->J:I

    .line 23
    .line 24
    const/4 p1, 0x0

    .line 25
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 26
    .line 27
    const/4 p1, 0x1

    .line 28
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 29
    .line 30
    const p1, 0x7fffffff

    .line 31
    .line 32
    .line 33
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void
.end method

.method public final aj(I)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aj(I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 8
    .line 9
    .line 10
    not-int p1, p1

    .line 11
    ushr-int/lit8 p1, p1, 0x1f

    .line 12
    .line 13
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 14
    .line 15
    return-void
.end method

.method public final bc(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, p2, p3, v0}, Lkd;->w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final cl(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->cl(Landroid/support/v7/widget/RecyclerView;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 6
    .line 7
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const p1, 0x7fffffff

    .line 16
    .line 17
    .line 18
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public final t(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/4 p1, 0x1

    .line 2
    invoke-super {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 3
    .line 4
    .line 5
    iget p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 6
    .line 7
    if-ge p2, p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    if-nez p1, :cond_1

    .line 14
    .line 15
    :goto_0
    iget p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 16
    .line 17
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final v(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/4 p1, 0x2

    .line 2
    invoke-super {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 3
    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 7
    .line 8
    iget p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 9
    .line 10
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 15
    .line 16
    return-void
.end method

.method public final w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V
    .locals 0

    .line 1
    if-nez p4, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x4

    .line 4
    invoke-super {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 5
    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 9
    .line 10
    iget p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 11
    .line 12
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iput p1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final x(Lkj;Lkr;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    iget-boolean v2, v1, Lkr;->g:Z

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    if-nez v2, :cond_9

    .line 9
    .line 10
    invoke-virtual {v0}, Lkd;->aD()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    iget-boolean v5, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 15
    .line 16
    const/4 v6, -0x1

    .line 17
    const v7, 0x7fffffff

    .line 18
    .line 19
    .line 20
    if-nez v5, :cond_6

    .line 21
    .line 22
    iget v5, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 23
    .line 24
    if-ne v5, v6, :cond_6

    .line 25
    .line 26
    iget v5, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 27
    .line 28
    if-eq v5, v7, :cond_6

    .line 29
    .line 30
    if-lez v2, :cond_6

    .line 31
    .line 32
    invoke-virtual {v0}, Lkd;->aA()I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    const/4 v8, 0x0

    .line 37
    move v9, v4

    .line 38
    move v12, v6

    .line 39
    move v13, v7

    .line 40
    move-object v10, v8

    .line 41
    move-object v11, v10

    .line 42
    :goto_0
    if-ge v9, v5, :cond_3

    .line 43
    .line 44
    invoke-virtual {v0, v9}, Lkd;->aP(I)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    move-result-object v14

    .line 48
    if-eqz v14, :cond_1

    .line 49
    .line 50
    invoke-virtual {v14}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 51
    .line 52
    .line 53
    move-result-object v15

    .line 54
    instance-of v3, v15, Lke;

    .line 55
    .line 56
    if-eqz v3, :cond_1

    .line 57
    .line 58
    check-cast v15, Lke;

    .line 59
    .line 60
    invoke-virtual {v15}, Lke;->d()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-nez v3, :cond_1

    .line 65
    .line 66
    invoke-static {v14}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    move/from16 v16, v6

    .line 71
    .line 72
    add-int/lit8 v6, v2, -0x1

    .line 73
    .line 74
    invoke-static {v3, v6}, Ljava/lang/Math;->min(II)I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    if-ltz v3, :cond_2

    .line 79
    .line 80
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->N:Lacjv;

    .line 81
    .line 82
    iget-object v6, v6, Lacjv;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v6, Lreh;

    .line 85
    .line 86
    invoke-virtual {v6}, Lreh;->gJ()I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    if-ge v3, v7, :cond_2

    .line 91
    .line 92
    invoke-virtual {v6, v3}, Lreh;->C(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    instance-of v6, v6, Ljmt;

    .line 97
    .line 98
    if-nez v6, :cond_2

    .line 99
    .line 100
    invoke-virtual {v15}, Lke;->c()Z

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    if-nez v6, :cond_0

    .line 105
    .line 106
    iget-object v6, v15, Lke;->c:Lku;

    .line 107
    .line 108
    invoke-virtual {v6}, Lku;->z()Z

    .line 109
    .line 110
    .line 111
    move-result v6

    .line 112
    if-nez v6, :cond_0

    .line 113
    .line 114
    if-ge v3, v13, :cond_2

    .line 115
    .line 116
    move v13, v3

    .line 117
    move-object v10, v14

    .line 118
    goto :goto_1

    .line 119
    :cond_0
    if-nez v11, :cond_2

    .line 120
    .line 121
    move v12, v3

    .line 122
    move-object v11, v14

    .line 123
    goto :goto_1

    .line 124
    :cond_1
    move/from16 v16, v6

    .line 125
    .line 126
    :cond_2
    :goto_1
    add-int/lit8 v9, v9, 0x1

    .line 127
    .line 128
    move/from16 v6, v16

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_3
    move/from16 v16, v6

    .line 132
    .line 133
    if-nez v10, :cond_4

    .line 134
    .line 135
    if-eqz v11, :cond_4

    .line 136
    .line 137
    move-object v10, v11

    .line 138
    goto :goto_2

    .line 139
    :cond_4
    move v12, v13

    .line 140
    :goto_2
    if-eqz v10, :cond_5

    .line 141
    .line 142
    iget v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 143
    .line 144
    if-gt v2, v12, :cond_5

    .line 145
    .line 146
    iput v12, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 147
    .line 148
    invoke-static {v10}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ac(Landroid/view/View;)I

    .line 149
    .line 150
    .line 151
    move-result v2

    .line 152
    iput v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->J:I

    .line 153
    .line 154
    iput-object v8, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 155
    .line 156
    iput-boolean v4, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->L:Z

    .line 157
    .line 158
    :cond_5
    const v2, 0x7fffffff

    .line 159
    .line 160
    .line 161
    iput v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 162
    .line 163
    goto :goto_3

    .line 164
    :cond_6
    move/from16 v16, v6

    .line 165
    .line 166
    move v2, v7

    .line 167
    iput v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->M:I

    .line 168
    .line 169
    :goto_3
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ag()V

    .line 170
    .line 171
    .line 172
    iget v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 173
    .line 174
    move/from16 v3, v16

    .line 175
    .line 176
    if-eq v2, v3, :cond_9

    .line 177
    .line 178
    invoke-virtual {v1}, Lkr;->a()I

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    iget v3, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->I:I

    .line 183
    .line 184
    if-ltz v3, :cond_8

    .line 185
    .line 186
    if-ge v3, v2, :cond_8

    .line 187
    .line 188
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->K:[I

    .line 189
    .line 190
    if-eqz v2, :cond_7

    .line 191
    .line 192
    invoke-static {v0, v3, v2}, Lkz;->f(Landroid/support/v7/widget/StaggeredGridLayoutManager;I[I)V

    .line 193
    .line 194
    .line 195
    move-object/from16 v2, p1

    .line 196
    .line 197
    const/4 v6, 0x1

    .line 198
    goto :goto_5

    .line 199
    :cond_7
    iget v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->J:I

    .line 200
    .line 201
    iget v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 202
    .line 203
    const/4 v6, 0x1

    .line 204
    invoke-static {v6, v5}, Ljava/lang/Math;->max(II)I

    .line 205
    .line 206
    .line 207
    move-result v5

    .line 208
    new-array v7, v5, [I

    .line 209
    .line 210
    invoke-static {v7, v4, v5, v2}, Ljava/util/Arrays;->fill([IIII)V

    .line 211
    .line 212
    .line 213
    invoke-static {v0, v3, v7}, Lkz;->f(Landroid/support/v7/widget/StaggeredGridLayoutManager;I[I)V

    .line 214
    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_8
    const/4 v6, 0x1

    .line 218
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 219
    .line 220
    .line 221
    goto :goto_4

    .line 222
    :cond_9
    const/4 v6, 0x1

    .line 223
    :goto_4
    move-object/from16 v2, p1

    .line 224
    .line 225
    :goto_5
    invoke-super {v0, v2, v1, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J(Lkj;Lkr;Z)V

    .line 226
    .line 227
    .line 228
    iget-boolean v2, v1, Lkr;->g:Z

    .line 229
    .line 230
    if-nez v2, :cond_f

    .line 231
    .line 232
    invoke-virtual {v1}, Lkr;->a()I

    .line 233
    .line 234
    .line 235
    move-result v1

    .line 236
    if-lez v1, :cond_f

    .line 237
    .line 238
    invoke-virtual {v0}, Lkd;->aE()I

    .line 239
    .line 240
    .line 241
    move-result v1

    .line 242
    if-ne v1, v6, :cond_a

    .line 243
    .line 244
    const/4 v6, 0x1

    .line 245
    goto :goto_6

    .line 246
    :cond_a
    move v6, v4

    .line 247
    :goto_6
    invoke-virtual {v0}, Lkd;->aA()I

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    move v2, v4

    .line 252
    :goto_7
    if-ge v2, v1, :cond_d

    .line 253
    .line 254
    invoke-virtual {v0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    if-eqz v3, :cond_c

    .line 259
    .line 260
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 261
    .line 262
    .line 263
    move-result-object v5

    .line 264
    instance-of v7, v5, Lld;

    .line 265
    .line 266
    if-eqz v7, :cond_c

    .line 267
    .line 268
    check-cast v5, Lld;

    .line 269
    .line 270
    iget-boolean v7, v5, Lld;->b:Z

    .line 271
    .line 272
    if-nez v7, :cond_c

    .line 273
    .line 274
    iget v1, v5, Lld;->leftMargin:I

    .line 275
    .line 276
    iget v2, v5, Lld;->rightMargin:I

    .line 277
    .line 278
    add-int/2addr v1, v2

    .line 279
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->by(Landroid/view/View;)I

    .line 280
    .line 281
    .line 282
    move-result v2

    .line 283
    add-int/2addr v1, v2

    .line 284
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->bA(Landroid/view/View;)I

    .line 285
    .line 286
    .line 287
    move-result v2

    .line 288
    add-int/2addr v1, v2

    .line 289
    invoke-static {v4, v1}, Ljava/lang/Math;->max(II)I

    .line 290
    .line 291
    .line 292
    move-result v1

    .line 293
    iget v2, v5, Lld;->topMargin:I

    .line 294
    .line 295
    iget v5, v5, Lld;->bottomMargin:I

    .line 296
    .line 297
    add-int/2addr v2, v5

    .line 298
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->bB(Landroid/view/View;)I

    .line 299
    .line 300
    .line 301
    move-result v5

    .line 302
    add-int/2addr v2, v5

    .line 303
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->bv(Landroid/view/View;)I

    .line 304
    .line 305
    .line 306
    move-result v3

    .line 307
    add-int/2addr v2, v3

    .line 308
    invoke-static {v4, v2}, Ljava/lang/Math;->max(II)I

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    iget v3, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->l:I

    .line 313
    .line 314
    if-ne v1, v3, :cond_b

    .line 315
    .line 316
    iget v3, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->m:I

    .line 317
    .line 318
    if-eq v2, v3, :cond_d

    .line 319
    .line 320
    :cond_b
    iput v1, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->l:I

    .line 321
    .line 322
    iput v2, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->m:I

    .line 323
    .line 324
    goto :goto_8

    .line 325
    :cond_c
    add-int/lit8 v2, v2, 0x1

    .line 326
    .line 327
    goto :goto_7

    .line 328
    :cond_d
    iget-boolean v1, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->q:Z

    .line 329
    .line 330
    if-ne v6, v1, :cond_e

    .line 331
    .line 332
    const/4 v1, 0x1

    .line 333
    invoke-static {v0, v1}, Lkz;->g(Landroid/support/v7/widget/StaggeredGridLayoutManager;I)Z

    .line 334
    .line 335
    .line 336
    move-result v1

    .line 337
    if-nez v1, :cond_f

    .line 338
    .line 339
    :cond_e
    :goto_8
    iput-boolean v6, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->q:Z

    .line 340
    .line 341
    iput v4, v0, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->r:I

    .line 342
    .line 343
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ag()V

    .line 344
    .line 345
    .line 346
    :cond_f
    return-void
.end method

.method public final y(Lkr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->y(Lkr;)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ad()V

    .line 5
    .line 6
    .line 7
    return-void
.end method
