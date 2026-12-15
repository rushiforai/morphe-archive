.class public final Lpou;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final i:Lxhg;


# instance fields
.field public final a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

.field public final b:Lpot;

.field public final c:J

.field public final d:Lppe;

.field public e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public f:J

.field public final g:Lpps;

.field public h:Lsqe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpou;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpot;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lppe;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Lpou;->f:J

    .line 7
    .line 8
    iput-object p1, p0, Lpou;->b:Lpot;

    .line 9
    .line 10
    iput-object p2, p0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 11
    .line 12
    iput-object p3, p0, Lpou;->d:Lppe;

    .line 13
    .line 14
    iget-object p1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 15
    .line 16
    iget-wide v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->d:J

    .line 17
    .line 18
    iput-wide v0, p0, Lpou;->c:J

    .line 19
    .line 20
    new-instance p1, Lpps;

    .line 21
    .line 22
    invoke-direct {p1, p2}, Lpps;-><init>(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lpou;->g:Lpps;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 2
    .line 3
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->a:I

    .line 4
    .line 5
    return p0
.end method

.method public final b()Lqgi;
    .locals 0

    .line 1
    iget-object p0, p0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 4
    .line 5
    return-object p0
.end method

.method public final c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 4
    .line 5
    const-string v2, "SoftKeyboardView.java"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/inputmethod/widgets/SoftKeyboardView"

    .line 8
    .line 9
    if-nez v1, :cond_11

    .line 10
    .line 11
    iget-object v1, v0, Lpou;->b:Lpot;

    .line 12
    .line 13
    iget-object v4, v0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 14
    .line 15
    iget v5, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 16
    .line 17
    move-object/from16 v6, p1

    .line 18
    .line 19
    invoke-interface {v1, v0, v5, v6}, Lpot;->o(Lpou;ILandroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    iput-object v5, v0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    iget-object v6, v0, Lpou;->d:Lppe;

    .line 26
    .line 27
    iput-object v6, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B:Ltpf;

    .line 28
    .line 29
    invoke-virtual {v6, v5}, Lppe;->n(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 30
    .line 31
    .line 32
    iget-boolean v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->f:Z

    .line 33
    .line 34
    const-string v6, "getView"

    .line 35
    .line 36
    const-string v7, "com/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHelper"

    .line 37
    .line 38
    const-string v9, "KeyboardViewHelper.java"

    .line 39
    .line 40
    if-eqz v4, :cond_4

    .line 41
    .line 42
    invoke-interface {v1}, Lpot;->a()F

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    invoke-interface {v1}, Lpot;->q()V

    .line 47
    .line 48
    .line 49
    const/4 v1, 0x0

    .line 50
    cmpg-float v1, v4, v1

    .line 51
    .line 52
    const/high16 v10, 0x3f800000    # 1.0f

    .line 53
    .line 54
    if-lez v1, :cond_2

    .line 55
    .line 56
    iget v1, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->Q:F

    .line 57
    .line 58
    cmpl-float v1, v1, v4

    .line 59
    .line 60
    if-nez v1, :cond_0

    .line 61
    .line 62
    iget v1, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->R:F

    .line 63
    .line 64
    cmpl-float v1, v1, v10

    .line 65
    .line 66
    if-eqz v1, :cond_3

    .line 67
    .line 68
    :cond_0
    iput v4, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->Q:F

    .line 69
    .line 70
    iput v10, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->R:F

    .line 71
    .line 72
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->F()V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->G()V

    .line 76
    .line 77
    .line 78
    iget-object v1, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->E:Landroid/util/SparseArray;

    .line 79
    .line 80
    invoke-virtual {v1}, Landroid/util/SparseArray;->size()I

    .line 81
    .line 82
    .line 83
    move-result v11

    .line 84
    iget-boolean v12, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->N:Z

    .line 85
    .line 86
    if-nez v12, :cond_1

    .line 87
    .line 88
    iget v10, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->Q:F

    .line 89
    .line 90
    :cond_1
    const/4 v12, 0x0

    .line 91
    :goto_0
    if-ge v12, v11, :cond_3

    .line 92
    .line 93
    invoke-virtual {v1, v12}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v13

    .line 97
    check-cast v13, Ltpe;

    .line 98
    .line 99
    iget v14, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->R:F

    .line 100
    .line 101
    invoke-interface {v13, v10, v14}, Ltpe;->t(FF)V

    .line 102
    .line 103
    .line 104
    add-int/lit8 v12, v12, 0x1

    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_2
    sget-object v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->z:Lxhg;

    .line 108
    .line 109
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    check-cast v1, Lxhd;

    .line 114
    .line 115
    const-string v11, "setRatio"

    .line 116
    .line 117
    const/16 v12, 0x432

    .line 118
    .line 119
    invoke-interface {v1, v3, v11, v12, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    check-cast v1, Lxhd;

    .line 124
    .line 125
    const-string v11, "Should not set negative height ratio to keyboard! Attempting to set keyboardHeightRatio=%f, keyTextSizeRatio=%f"

    .line 126
    .line 127
    invoke-interface {v1, v11, v4, v10}, Lxhd;->x(Ljava/lang/String;FF)V

    .line 128
    .line 129
    .line 130
    :cond_3
    sget-object v1, Lpou;->i:Lxhg;

    .line 131
    .line 132
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    check-cast v1, Lxhd;

    .line 137
    .line 138
    const/16 v10, 0xb8

    .line 139
    .line 140
    invoke-interface {v1, v7, v6, v10, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    check-cast v1, Lxhd;

    .line 145
    .line 146
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    const-string v10, "Get view with height ratio:%f"

    .line 151
    .line 152
    invoke-interface {v1, v10, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    :cond_4
    const-string v1, "KeyboardViewHelper.initSoftKeyViews"

    .line 156
    .line 157
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :try_start_0
    iget-object v1, v0, Lpou;->g:Lpps;

    .line 161
    .line 162
    iget-object v4, v0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 163
    .line 164
    const-string v10, "SoftKeyViewsMapper.initSoftKeyViews"

    .line 165
    .line 166
    invoke-static {v10}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 167
    .line 168
    .line 169
    :try_start_1
    iput-object v4, v1, Lpps;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 170
    .line 171
    iget-boolean v10, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J:Z

    .line 172
    .line 173
    if-eqz v10, :cond_5

    .line 174
    .line 175
    iget-object v10, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->F:Landroid/util/SparseArray;

    .line 176
    .line 177
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 178
    .line 179
    .line 180
    move-result v10

    .line 181
    new-array v10, v10, [Z

    .line 182
    .line 183
    iput-object v10, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->K:[Z

    .line 184
    .line 185
    iget-object v10, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->E:Landroid/util/SparseArray;

    .line 186
    .line 187
    invoke-virtual {v10}, Landroid/util/SparseArray;->size()I

    .line 188
    .line 189
    .line 190
    move-result v10

    .line 191
    new-array v10, v10, [Z

    .line 192
    .line 193
    iput-object v10, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->L:[Z

    .line 194
    .line 195
    :cond_5
    const-wide/16 v10, 0x0

    .line 196
    .line 197
    invoke-virtual {v1, v10, v11}, Lpps;->f(J)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, v10, v11}, Lpps;->e(J)V

    .line 201
    .line 202
    .line 203
    iget-boolean v1, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J:Z

    .line 204
    .line 205
    const/4 v12, 0x1

    .line 206
    if-nez v1, :cond_6

    .line 207
    .line 208
    iput-boolean v12, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J:Z

    .line 209
    .line 210
    goto :goto_3

    .line 211
    :cond_6
    iget-object v1, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->K:[Z

    .line 212
    .line 213
    const/4 v13, 0x0

    .line 214
    if-eqz v1, :cond_9

    .line 215
    .line 216
    iget-object v14, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->F:Landroid/util/SparseArray;

    .line 217
    .line 218
    invoke-virtual {v14}, Landroid/util/SparseArray;->size()I

    .line 219
    .line 220
    .line 221
    move-result v15

    .line 222
    const/4 v8, 0x0

    .line 223
    :goto_1
    if-ge v8, v15, :cond_8

    .line 224
    .line 225
    aget-boolean v16, v1, v8

    .line 226
    .line 227
    if-nez v16, :cond_7

    .line 228
    .line 229
    invoke-virtual {v14, v8}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v16

    .line 233
    move-object/from16 v12, v16

    .line 234
    .line 235
    check-cast v12, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 236
    .line 237
    invoke-virtual {v12, v13}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 238
    .line 239
    .line 240
    :cond_7
    add-int/lit8 v8, v8, 0x1

    .line 241
    .line 242
    goto :goto_1

    .line 243
    :cond_8
    iput-object v13, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->K:[Z

    .line 244
    .line 245
    :cond_9
    iget-object v1, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->L:[Z

    .line 246
    .line 247
    if-eqz v1, :cond_c

    .line 248
    .line 249
    iget-object v8, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->E:Landroid/util/SparseArray;

    .line 250
    .line 251
    invoke-virtual {v8}, Landroid/util/SparseArray;->size()I

    .line 252
    .line 253
    .line 254
    move-result v8

    .line 255
    const/4 v12, 0x0

    .line 256
    :goto_2
    if-ge v12, v8, :cond_b

    .line 257
    .line 258
    aget-boolean v14, v1, v12

    .line 259
    .line 260
    if-nez v14, :cond_a

    .line 261
    .line 262
    invoke-virtual {v4, v12}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->D(I)Ltpd;

    .line 263
    .line 264
    .line 265
    move-result-object v14

    .line 266
    if-eqz v14, :cond_a

    .line 267
    .line 268
    invoke-interface {v14, v13, v10, v11}, Ltpd;->b([Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;J)V

    .line 269
    .line 270
    .line 271
    :cond_a
    add-int/lit8 v12, v12, 0x1

    .line 272
    .line 273
    goto :goto_2

    .line 274
    :cond_b
    iput-object v13, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->L:[Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 275
    .line 276
    :cond_c
    :goto_3
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 277
    .line 278
    .line 279
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 280
    .line 281
    .line 282
    iget-object v1, v0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 283
    .line 284
    iget-object v4, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->g:Lqgh;

    .line 285
    .line 286
    if-eqz v4, :cond_10

    .line 287
    .line 288
    invoke-virtual {v4}, Lqgh;->ordinal()I

    .line 289
    .line 290
    .line 291
    move-result v4

    .line 292
    if-eqz v4, :cond_f

    .line 293
    .line 294
    const/4 v8, 0x1

    .line 295
    if-eq v4, v8, :cond_e

    .line 296
    .line 297
    const/4 v8, 0x3

    .line 298
    if-eq v4, v8, :cond_d

    .line 299
    .line 300
    sget-object v4, Lpou;->i:Lxhg;

    .line 301
    .line 302
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v4

    .line 306
    check-cast v4, Lxhd;

    .line 307
    .line 308
    const/16 v8, 0xc1

    .line 309
    .line 310
    invoke-interface {v4, v7, v6, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    check-cast v4, Lxhd;

    .line 315
    .line 316
    const-string v6, "Unsupported direction specified"

    .line 317
    .line 318
    invoke-interface {v4, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    goto :goto_4

    .line 322
    :cond_d
    iget-object v4, v0, Lpou;->b:Lpot;

    .line 323
    .line 324
    invoke-interface {v4}, Lpot;->b()I

    .line 325
    .line 326
    .line 327
    move-result v4

    .line 328
    invoke-virtual {v5, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->setLayoutDirection(I)V

    .line 329
    .line 330
    .line 331
    goto :goto_4

    .line 332
    :cond_e
    invoke-virtual {v5, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->setLayoutDirection(I)V

    .line 333
    .line 334
    .line 335
    goto :goto_4

    .line 336
    :cond_f
    const/4 v4, 0x0

    .line 337
    invoke-virtual {v5, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->setLayoutDirection(I)V

    .line 338
    .line 339
    .line 340
    :cond_10
    :goto_4
    iput-object v0, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->aa:Lpou;

    .line 341
    .line 342
    iget-object v4, v0, Lpou;->b:Lpot;

    .line 343
    .line 344
    invoke-interface {v4, v5, v1}, Lpot;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 345
    .line 346
    .line 347
    move-object v1, v5

    .line 348
    :cond_11
    invoke-virtual {v0}, Lpou;->b()Lqgi;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    sget-object v5, Lqgi;->b:Lqgi;

    .line 353
    .line 354
    if-ne v4, v5, :cond_12

    .line 355
    .line 356
    iget-object v0, v0, Lpou;->b:Lpot;

    .line 357
    .line 358
    invoke-interface {v0}, Lpot;->c()Lpnt;

    .line 359
    .line 360
    .line 361
    move-result-object v4

    .line 362
    if-eqz v4, :cond_12

    .line 363
    .line 364
    invoke-interface {v0}, Lpot;->n()Z

    .line 365
    .line 366
    .line 367
    move-result v0

    .line 368
    invoke-interface {v4, v0}, Lpnt;->a(Z)I

    .line 369
    .line 370
    .line 371
    move-result v0

    .line 372
    iget v4, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->C:I

    .line 373
    .line 374
    if-eq v4, v0, :cond_12

    .line 375
    .line 376
    sget-object v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->z:Lxhg;

    .line 377
    .line 378
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object v4

    .line 382
    check-cast v4, Lxhd;

    .line 383
    .line 384
    const-string v5, "setMaxHeight"

    .line 385
    .line 386
    const/16 v6, 0x46e

    .line 387
    .line 388
    invoke-interface {v4, v3, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object v2

    .line 392
    check-cast v2, Lxhd;

    .line 393
    .line 394
    const-string v3, "Set max keyboard height:%d."

    .line 395
    .line 396
    invoke-interface {v2, v3, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 397
    .line 398
    .line 399
    iput v0, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->C:I

    .line 400
    .line 401
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->O()Z

    .line 402
    .line 403
    .line 404
    :cond_12
    iget v0, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->D:I

    .line 405
    .line 406
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->setVisibility(I)V

    .line 407
    .line 408
    .line 409
    return-object v1

    .line 410
    :catchall_0
    move-exception v0

    .line 411
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 412
    .line 413
    .line 414
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 415
    :catchall_1
    move-exception v0

    .line 416
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 417
    .line 418
    .line 419
    throw v0
.end method

.method public final close()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpou;->j()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpou;->d:Lppe;

    .line 5
    .line 6
    invoke-virtual {v0}, Lppe;->close()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lpou;->g:Lpps;

    .line 10
    .line 11
    invoke-virtual {p0}, Lpps;->close()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d()V
    .locals 7

    .line 1
    const-string v0, "MotionEventHandlerManager.activate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpou;->d:Lppe;

    .line 7
    .line 8
    :try_start_0
    iget-object v0, p0, Lppe;->a:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v1, p0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 15
    .line 16
    array-length v2, v1

    .line 17
    const/4 v3, 0x0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-ge v4, v2, :cond_1

    .line 20
    .line 21
    aget-object v5, v1, v4

    .line 22
    .line 23
    iget-object v5, v5, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->b:Ljava/lang/String;

    .line 24
    .line 25
    if-eqz v5, :cond_0

    .line 26
    .line 27
    iget-object v6, p0, Lppe;->i:Lqzl;

    .line 28
    .line 29
    invoke-virtual {v0, v6, v5}, Lqzm;->aa(Lqzl;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    move v1, v3

    .line 36
    :goto_1
    iget-object v2, p0, Lppe;->g:[Lqmk;

    .line 37
    .line 38
    array-length v2, v2

    .line 39
    const/4 v4, 0x1

    .line 40
    if-ge v1, v2, :cond_3

    .line 41
    .line 42
    invoke-virtual {p0, v0, v1, v3}, Lppe;->l(Lqzm;IZ)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v1}, Lppe;->i(I)Lqmk;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    if-eqz v2, :cond_2

    .line 50
    .line 51
    iget-object v5, p0, Lppe;->f:Landroid/view/inputmethod/EditorInfo;

    .line 52
    .line 53
    invoke-interface {v2, v5}, Lqmk;->gE(Landroid/view/inputmethod/EditorInfo;)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v2}, Lqmk;->d()V

    .line 57
    .line 58
    .line 59
    iget-object v5, p0, Lppe;->k:Lqmk;

    .line 60
    .line 61
    if-nez v5, :cond_2

    .line 62
    .line 63
    iget-object v5, p0, Lppe;->n:Landroid/view/MotionEvent;

    .line 64
    .line 65
    if-eqz v5, :cond_2

    .line 66
    .line 67
    invoke-interface {v2, v5}, Lqmk;->gG(Landroid/view/MotionEvent;)Z

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    if-eqz v5, :cond_2

    .line 72
    .line 73
    iput-boolean v4, p0, Lppe;->l:Z

    .line 74
    .line 75
    iput-object v2, p0, Lppe;->k:Lqmk;

    .line 76
    .line 77
    iget-object v4, p0, Lppe;->n:Landroid/view/MotionEvent;

    .line 78
    .line 79
    invoke-interface {v2, v4}, Lqmk;->gF(Landroid/view/MotionEvent;)V

    .line 80
    .line 81
    .line 82
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_3
    invoke-virtual {p0}, Lppe;->j()V

    .line 86
    .line 87
    .line 88
    iput-boolean v4, p0, Lppe;->m:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    .line 90
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :catchall_0
    move-exception p0

    .line 95
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 96
    .line 97
    .line 98
    throw p0
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpou;->d:Lppe;

    .line 2
    .line 3
    invoke-virtual {p0}, Lppe;->k()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-object p1, p0, Lpou;->h:Lsqe;

    .line 9
    .line 10
    iput-object p1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->aa:Lpou;

    .line 11
    .line 12
    iput-object p1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B:Ltpf;

    .line 13
    .line 14
    iput-object p1, p0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 15
    .line 16
    iget-object v0, p0, Lpou;->g:Lpps;

    .line 17
    .line 18
    iput-object p1, v0, Lpps;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 19
    .line 20
    iget-object v0, p0, Lpou;->d:Lppe;

    .line 21
    .line 22
    invoke-virtual {v0, p1}, Lppe;->n(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 23
    .line 24
    .line 25
    iget-object p1, p0, Lpou;->b:Lpot;

    .line 26
    .line 27
    iget-object p0, p0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 28
    .line 29
    invoke-interface {p1, p0}, Lpot;->h(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final g(Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;)V
    .locals 8

    .line 1
    iget-object p0, p0, Lpou;->g:Lpps;

    .line 2
    .line 3
    iget-object v0, p0, Lpps;->d:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 4
    .line 5
    if-eq v0, p1, :cond_2

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lpps;->b:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 10
    .line 11
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x0

    .line 18
    :goto_0
    if-ge v3, v2, :cond_1

    .line 19
    .line 20
    iget-object v4, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 21
    .line 22
    invoke-virtual {v0, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 27
    .line 28
    invoke-virtual {v4, v5}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    check-cast v4, Lqhc;

    .line 33
    .line 34
    if-nez v4, :cond_0

    .line 35
    .line 36
    const/4 v4, 0x0

    .line 37
    goto :goto_1

    .line 38
    :cond_0
    iget-wide v6, p0, Lpps;->f:J

    .line 39
    .line 40
    invoke-virtual {v4, v6, v7}, Lqhc;->a(J)Lqhb;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    :goto_1
    iget-object v6, p0, Lpps;->e:Landroid/util/SparseArray;

    .line 45
    .line 46
    invoke-virtual {v6, v5, v4}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    add-int/lit8 v3, v3, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    iput-object p1, p0, Lpps;->d:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 53
    .line 54
    invoke-virtual {p0}, Lpps;->c()V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0}, Lpps;->d()V

    .line 58
    .line 59
    .line 60
    :cond_2
    return-void
.end method

.method public final h(Ljava/util/List;)V
    .locals 4

    .line 1
    iget-object p0, p0, Lpou;->g:Lpps;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpps;->b()V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 13
    .line 14
    new-instance v1, Lkfv;

    .line 15
    .line 16
    const/16 v2, 0xe

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-direct {v1, p0, p1, v2, v3}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v0, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Lpps;->h:Lycb;

    .line 27
    .line 28
    new-instance v0, Liwe;

    .line 29
    .line 30
    const/16 v1, 0xf

    .line 31
    .line 32
    invoke-direct {v0, p0, p1, v1}, Liwe;-><init>(Lpps;Lycb;I)V

    .line 33
    .line 34
    .line 35
    sget-object p0, Lnqi;->a:Lnqi;

    .line 36
    .line 37
    new-instance v1, Lybp;

    .line 38
    .line 39
    invoke-direct {v1, p1, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 40
    .line 41
    .line 42
    invoke-interface {p1, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    const-wide/16 v0, 0x0

    .line 47
    .line 48
    invoke-virtual {p0, v0, v1}, Lpps;->f(J)V

    .line 49
    .line 50
    .line 51
    :goto_0
    return-void
.end method

.method public final i(J)V
    .locals 8

    .line 1
    iget-wide v0, p0, Lpou;->f:J

    .line 2
    .line 3
    xor-long v2, v0, p1

    .line 4
    .line 5
    iget-wide v4, p0, Lpou;->c:J

    .line 6
    .line 7
    and-long/2addr v2, v4

    .line 8
    const-wide/16 v6, 0x0

    .line 9
    .line 10
    cmp-long v6, v2, v6

    .line 11
    .line 12
    if-eqz v6, :cond_1

    .line 13
    .line 14
    and-long/2addr p1, v4

    .line 15
    iput-wide p1, p0, Lpou;->f:J

    .line 16
    .line 17
    iget-object v4, p0, Lpou;->g:Lpps;

    .line 18
    .line 19
    invoke-virtual {v4, p1, p2, v2, v3}, Lpps;->a(JJ)V

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Lpou;->d:Lppe;

    .line 23
    .line 24
    iget-wide v2, p0, Lpou;->f:J

    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    :goto_0
    iget-object p2, p1, Lppe;->g:[Lqmk;

    .line 28
    .line 29
    array-length p2, p2

    .line 30
    if-ge p0, p2, :cond_1

    .line 31
    .line 32
    invoke-virtual {p1, p0}, Lppe;->i(I)Lqmk;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    if-eqz p2, :cond_0

    .line 37
    .line 38
    invoke-interface {p2, v0, v1, v2, v3}, Lqmk;->gD(JJ)V

    .line 39
    .line 40
    .line 41
    :cond_0
    add-int/lit8 p0, p0, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    return-void
.end method

.method public final j()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpou;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    iget-object v1, p0, Lpou;->h:Lsqe;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    iput-object v2, p0, Lpou;->h:Lsqe;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lpou;->f(Landroid/view/View;)V

    .line 11
    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v1, v1, Lsqe;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Lppu;

    .line 18
    .line 19
    iget-object v1, v1, Lppu;->b:Ljava/util/Map;

    .line 20
    .line 21
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    if-ne v3, p0, :cond_0

    .line 26
    .line 27
    invoke-interface {v1, v0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lpou;->h:Lsqe;

    .line 31
    .line 32
    :cond_0
    return-void
.end method
