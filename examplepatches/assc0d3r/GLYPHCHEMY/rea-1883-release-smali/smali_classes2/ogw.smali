.class public final Logw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:F

.field public b:Ljava/util/function/Supplier;

.field public c:I

.field public d:Ljava/lang/CharSequence;

.field public e:I

.field public f:I

.field public g:I

.field public h:I

.field public i:Logv;

.field public j:Lacjv;

.field private k:I

.field private l:I

.field private m:F

.field private n:Z

.field private o:I

.field private p:I

.field private q:Z

.field private r:I

.field private s:Z

.field private t:Z

.field private u:Z

.field private v:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()Logx;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Logw;->e:I

    .line 4
    .line 5
    const v2, 0x1fffff

    .line 6
    .line 7
    .line 8
    if-ne v1, v2, :cond_0

    .line 9
    .line 10
    iget v1, v0, Logw;->f:I

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget v2, v0, Logw;->g:I

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iget v3, v0, Logw;->h:I

    .line 19
    .line 20
    if-eqz v3, :cond_0

    .line 21
    .line 22
    new-instance v4, Logx;

    .line 23
    .line 24
    move/from16 v19, v2

    .line 25
    .line 26
    iget v2, v0, Logw;->k:I

    .line 27
    .line 28
    move/from16 v20, v3

    .line 29
    .line 30
    iget v3, v0, Logw;->a:F

    .line 31
    .line 32
    move-object v5, v4

    .line 33
    iget v4, v0, Logw;->l:I

    .line 34
    .line 35
    move-object v6, v5

    .line 36
    iget v5, v0, Logw;->m:F

    .line 37
    .line 38
    move-object v7, v6

    .line 39
    iget-boolean v6, v0, Logw;->n:Z

    .line 40
    .line 41
    move-object v8, v7

    .line 42
    iget-object v7, v0, Logw;->b:Ljava/util/function/Supplier;

    .line 43
    .line 44
    move-object v9, v8

    .line 45
    iget v8, v0, Logw;->o:I

    .line 46
    .line 47
    move-object v10, v9

    .line 48
    iget v9, v0, Logw;->p:I

    .line 49
    .line 50
    move-object v11, v10

    .line 51
    iget v10, v0, Logw;->c:I

    .line 52
    .line 53
    move-object v12, v11

    .line 54
    iget-object v11, v0, Logw;->d:Ljava/lang/CharSequence;

    .line 55
    .line 56
    move-object v13, v12

    .line 57
    iget-boolean v12, v0, Logw;->q:Z

    .line 58
    .line 59
    move-object v14, v13

    .line 60
    iget-object v13, v0, Logw;->i:Logv;

    .line 61
    .line 62
    move-object v15, v14

    .line 63
    iget v14, v0, Logw;->r:I

    .line 64
    .line 65
    move-object/from16 v16, v15

    .line 66
    .line 67
    iget-boolean v15, v0, Logw;->s:Z

    .line 68
    .line 69
    move/from16 v17, v1

    .line 70
    .line 71
    iget-object v1, v0, Logw;->j:Lacjv;

    .line 72
    .line 73
    move-object/from16 v18, v1

    .line 74
    .line 75
    iget-boolean v1, v0, Logw;->t:Z

    .line 76
    .line 77
    move/from16 v21, v1

    .line 78
    .line 79
    iget-boolean v1, v0, Logw;->u:Z

    .line 80
    .line 81
    iget-boolean v0, v0, Logw;->v:Z

    .line 82
    .line 83
    move/from16 v22, v21

    .line 84
    .line 85
    move/from16 v21, v0

    .line 86
    .line 87
    move-object/from16 v0, v16

    .line 88
    .line 89
    move-object/from16 v16, v18

    .line 90
    .line 91
    move/from16 v18, v1

    .line 92
    .line 93
    move/from16 v1, v17

    .line 94
    .line 95
    move/from16 v17, v22

    .line 96
    .line 97
    invoke-direct/range {v0 .. v21}, Logx;-><init>(IIFIFZLjava/util/function/Supplier;IIILjava/lang/CharSequence;ZLogv;IZLacjv;ZZIIZ)V

    .line 98
    .line 99
    .line 100
    return-object v0

    .line 101
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 102
    .line 103
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 104
    .line 105
    .line 106
    iget v2, v0, Logw;->f:I

    .line 107
    .line 108
    if-nez v2, :cond_1

    .line 109
    .line 110
    const-string v2, " headerLayoutOrientation"

    .line 111
    .line 112
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    :cond_1
    iget v2, v0, Logw;->e:I

    .line 116
    .line 117
    and-int/lit8 v2, v2, 0x1

    .line 118
    .line 119
    if-nez v2, :cond_2

    .line 120
    .line 121
    const-string v2, " headerIconSelectedOverrideTint"

    .line 122
    .line 123
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    :cond_2
    iget v2, v0, Logw;->e:I

    .line 127
    .line 128
    and-int/lit8 v2, v2, 0x2

    .line 129
    .line 130
    if-nez v2, :cond_3

    .line 131
    .line 132
    const-string v2, " columns"

    .line 133
    .line 134
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    :cond_3
    iget v2, v0, Logw;->e:I

    .line 138
    .line 139
    and-int/lit8 v2, v2, 0x4

    .line 140
    .line 141
    if-nez v2, :cond_4

    .line 142
    .line 143
    const-string v2, " rows"

    .line 144
    .line 145
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    :cond_4
    iget v2, v0, Logw;->e:I

    .line 149
    .line 150
    and-int/lit8 v2, v2, 0x8

    .line 151
    .line 152
    if-nez v2, :cond_5

    .line 153
    .line 154
    const-string v2, " rowHeight"

    .line 155
    .line 156
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    :cond_5
    iget v2, v0, Logw;->e:I

    .line 160
    .line 161
    and-int/lit8 v2, v2, 0x10

    .line 162
    .line 163
    if-nez v2, :cond_6

    .line 164
    .line 165
    const-string v2, " defaultEmojiSize"

    .line 166
    .line 167
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    :cond_6
    iget v2, v0, Logw;->e:I

    .line 171
    .line 172
    and-int/lit8 v2, v2, 0x20

    .line 173
    .line 174
    if-nez v2, :cond_7

    .line 175
    .line 176
    const-string v2, " emojiScalingEnabled"

    .line 177
    .line 178
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 179
    .line 180
    .line 181
    :cond_7
    iget v2, v0, Logw;->e:I

    .line 182
    .line 183
    and-int/lit8 v2, v2, 0x40

    .line 184
    .line 185
    if-nez v2, :cond_8

    .line 186
    .line 187
    const-string v2, " maxRecentCount"

    .line 188
    .line 189
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    :cond_8
    iget v2, v0, Logw;->e:I

    .line 193
    .line 194
    and-int/lit16 v2, v2, 0x80

    .line 195
    .line 196
    if-nez v2, :cond_9

    .line 197
    .line 198
    const-string v2, " poolSize"

    .line 199
    .line 200
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    :cond_9
    iget v2, v0, Logw;->e:I

    .line 204
    .line 205
    and-int/lit16 v2, v2, 0x100

    .line 206
    .line 207
    if-nez v2, :cond_a

    .line 208
    .line 209
    const-string v2, " minRowsPerCategory"

    .line 210
    .line 211
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 212
    .line 213
    .line 214
    :cond_a
    iget v2, v0, Logw;->e:I

    .line 215
    .line 216
    and-int/lit16 v2, v2, 0x200

    .line 217
    .line 218
    if-nez v2, :cond_b

    .line 219
    .line 220
    const-string v2, " emojiIconBackground"

    .line 221
    .line 222
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    :cond_b
    iget v2, v0, Logw;->e:I

    .line 226
    .line 227
    and-int/lit16 v2, v2, 0x400

    .line 228
    .line 229
    if-nez v2, :cond_c

    .line 230
    .line 231
    const-string v2, " hideCategoryTitle"

    .line 232
    .line 233
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    :cond_c
    iget v2, v0, Logw;->e:I

    .line 237
    .line 238
    and-int/lit16 v2, v2, 0x800

    .line 239
    .line 240
    if-nez v2, :cond_d

    .line 241
    .line 242
    const-string v2, " displayEmojiVariants"

    .line 243
    .line 244
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    :cond_d
    iget v2, v0, Logw;->e:I

    .line 248
    .line 249
    and-int/lit16 v2, v2, 0x1000

    .line 250
    .line 251
    if-nez v2, :cond_e

    .line 252
    .line 253
    const-string v2, " emojiPlaceHolderDrawable"

    .line 254
    .line 255
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 256
    .line 257
    .line 258
    :cond_e
    iget v2, v0, Logw;->e:I

    .line 259
    .line 260
    and-int/lit16 v2, v2, 0x2000

    .line 261
    .line 262
    if-nez v2, :cond_f

    .line 263
    .line 264
    const-string v2, " customEmojiTypeface"

    .line 265
    .line 266
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    :cond_f
    iget v2, v0, Logw;->e:I

    .line 270
    .line 271
    and-int/lit16 v2, v2, 0x4000

    .line 272
    .line 273
    if-nez v2, :cond_10

    .line 274
    .line 275
    const-string v2, " popupWindowFocusable"

    .line 276
    .line 277
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 278
    .line 279
    .line 280
    :cond_10
    iget v2, v0, Logw;->e:I

    .line 281
    .line 282
    const v3, 0x8000

    .line 283
    .line 284
    .line 285
    and-int/2addr v2, v3

    .line 286
    if-nez v2, :cond_11

    .line 287
    .line 288
    const-string v2, " categoryIconMinWidth"

    .line 289
    .line 290
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    :cond_11
    iget v2, v0, Logw;->e:I

    .line 294
    .line 295
    const/high16 v3, 0x10000

    .line 296
    .line 297
    and-int/2addr v2, v3

    .line 298
    if-nez v2, :cond_12

    .line 299
    .line 300
    const-string v2, " headerIconsFillSpace"

    .line 301
    .line 302
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 303
    .line 304
    .line 305
    :cond_12
    iget v2, v0, Logw;->e:I

    .line 306
    .line 307
    const/high16 v3, 0x20000

    .line 308
    .line 309
    and-int/2addr v2, v3

    .line 310
    if-nez v2, :cond_13

    .line 311
    .line 312
    const-string v2, " enableHeaderIconPeek"

    .line 313
    .line 314
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    :cond_13
    iget v2, v0, Logw;->e:I

    .line 318
    .line 319
    const/high16 v3, 0x40000

    .line 320
    .line 321
    and-int/2addr v2, v3

    .line 322
    if-nez v2, :cond_14

    .line 323
    .line 324
    const-string v2, " scrollToHeaderPositionOnCategoryChange"

    .line 325
    .line 326
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 327
    .line 328
    .line 329
    :cond_14
    iget v2, v0, Logw;->e:I

    .line 330
    .line 331
    const/high16 v3, 0x80000

    .line 332
    .line 333
    and-int/2addr v2, v3

    .line 334
    if-nez v2, :cond_15

    .line 335
    .line 336
    const-string v2, " enableHorizontalCategoryStartMargin"

    .line 337
    .line 338
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 339
    .line 340
    .line 341
    :cond_15
    iget v2, v0, Logw;->g:I

    .line 342
    .line 343
    if-nez v2, :cond_16

    .line 344
    .line 345
    const-string v2, " highLightSelectedEmojiStatus"

    .line 346
    .line 347
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 348
    .line 349
    .line 350
    :cond_16
    iget v2, v0, Logw;->h:I

    .line 351
    .line 352
    if-nez v2, :cond_17

    .line 353
    .line 354
    const-string v2, " scrollToInitialEmojiOption"

    .line 355
    .line 356
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 357
    .line 358
    .line 359
    :cond_17
    iget v0, v0, Logw;->e:I

    .line 360
    .line 361
    const/high16 v2, 0x100000

    .line 362
    .line 363
    and-int/2addr v0, v2

    .line 364
    if-nez v0, :cond_18

    .line 365
    .line 366
    const-string v0, " useTitleCaseCategoryNames"

    .line 367
    .line 368
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 369
    .line 370
    .line 371
    :cond_18
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 372
    .line 373
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v1

    .line 377
    const-string v2, "Missing required properties:"

    .line 378
    .line 379
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    throw v0
.end method

.method public final b(I)V
    .locals 1

    .line 1
    iput p1, p0, Logw;->r:I

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    const v0, 0x8000

    .line 6
    .line 7
    .line 8
    or-int/2addr p1, v0

    .line 9
    iput p1, p0, Logw;->e:I

    .line 10
    .line 11
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Logw;->k:I

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final d(F)V
    .locals 0

    .line 1
    iput p1, p0, Logw;->m:F

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Logw;->q:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x800

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Logw;->n:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final g(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Logw;->s:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    const/high16 v0, 0x20000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Logw;->e:I

    .line 9
    .line 10
    return-void
.end method

.method public final h(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Logw;->u:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    const/high16 v0, 0x80000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Logw;->e:I

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Logw;->o:I

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final j(I)V
    .locals 0

    .line 1
    iput p1, p0, Logw;->p:I

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x80

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Logw;->l:I

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    iput p1, p0, Logw;->e:I

    .line 8
    .line 9
    return-void
.end method

.method public final l(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Logw;->t:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    const/high16 v0, 0x40000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Logw;->e:I

    .line 9
    .line 10
    return-void
.end method

.method public final m(Z)V
    .locals 1

    .line 1
    iput-boolean p1, p0, Logw;->v:Z

    .line 2
    .line 3
    iget p1, p0, Logw;->e:I

    .line 4
    .line 5
    const/high16 v0, 0x100000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Logw;->e:I

    .line 9
    .line 10
    return-void
.end method

.method public final n()V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    iput v0, p0, Logw;->g:I

    .line 3
    .line 4
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    iput v0, p0, Logw;->h:I

    .line 3
    .line 4
    return-void
.end method
