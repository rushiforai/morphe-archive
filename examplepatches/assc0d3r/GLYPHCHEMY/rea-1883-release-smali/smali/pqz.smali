.class public abstract Lpqz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field private static final n:Lxhg;


# instance fields
.field final a:Lqhw;

.field final b:Landroid/content/Context;

.field final c:Lqzm;

.field public final d:Lmrd;

.field public final e:Landroid/graphics/Rect;

.field f:Lpuc;

.field g:Lptf;

.field public h:Landroid/view/View;

.field i:Loam;

.field j:Lpsu;

.field k:I

.field public final l:Lptv;

.field m:Lpmq;

.field private o:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/BaseKeyboardModeController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpqz;->n:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lptv;Loam;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lybx;->a:Lycb;

    .line 5
    .line 6
    iput-object v0, p0, Lpqz;->o:Lycb;

    .line 7
    .line 8
    new-instance v0, Landroid/graphics/Rect;

    .line 9
    .line 10
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lpqz;->e:Landroid/graphics/Rect;

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lpqz;->b:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p3, p0, Lpqz;->i:Loam;

    .line 22
    .line 23
    iput-object p2, p0, Lpqz;->l:Lptv;

    .line 24
    .line 25
    invoke-virtual {p2}, Lptv;->J()Lmrd;

    .line 26
    .line 27
    .line 28
    move-result-object p3

    .line 29
    iput-object p3, p0, Lpqz;->d:Lmrd;

    .line 30
    .line 31
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iput-object p1, p0, Lpqz;->c:Lqzm;

    .line 36
    .line 37
    iget-object p1, p2, Lptv;->u:Lqhw;

    .line 38
    .line 39
    iput-object p1, p0, Lpqz;->a:Lqhw;

    .line 40
    .line 41
    return-void
.end method

.method private final a()V
    .locals 2

    .line 1
    sget-boolean v0, Lmqs;->a:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-class v1, Lmtq;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lmtq;

    .line 16
    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :goto_0
    if-nez v0, :cond_2

    .line 26
    .line 27
    invoke-virtual {p0}, Lpqz;->b()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    iget-object v1, p0, Lpqz;->d:Lmrd;

    .line 34
    .line 35
    invoke-interface {v1, v0}, Lmrd;->a(I)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iput-object v0, p0, Lpqz;->o:Lycb;

    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    invoke-virtual {p0}, Lpqz;->iT()V

    .line 43
    .line 44
    .line 45
    :cond_2
    :goto_1
    return-void
.end method


# virtual methods
.method public activate(Lpsq;)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lpqz;->e:Landroid/graphics/Rect;

    .line 6
    .line 7
    iget-object v3, v1, Lpsq;->b:Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-virtual {v2, v3}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 10
    .line 11
    .line 12
    iget v2, v1, Lpsq;->c:I

    .line 13
    .line 14
    iput v2, v0, Lpqz;->k:I

    .line 15
    .line 16
    iget-object v2, v1, Lpsq;->d:Loam;

    .line 17
    .line 18
    iput-object v2, v0, Lpqz;->i:Loam;

    .line 19
    .line 20
    invoke-virtual {v0}, Lpqz;->z()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    iget-object v1, v1, Lpsq;->g:Lpmq;

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lpqz;->iL(Lpmq;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-virtual {v0}, Lpqz;->q()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Lpqz;->k()Lpsu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iput-object v1, v0, Lpqz;->j:Lpsu;

    .line 41
    .line 42
    invoke-virtual {v0}, Lpqz;->l()Lpte;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    iget-object v3, v1, Lpte;->a:Lwsj;

    .line 47
    .line 48
    if-eqz v3, :cond_3

    .line 49
    .line 50
    iget-object v4, v1, Lpte;->b:Lwsj;

    .line 51
    .line 52
    if-eqz v4, :cond_3

    .line 53
    .line 54
    iget-object v5, v1, Lpte;->c:Lwsj;

    .line 55
    .line 56
    if-eqz v5, :cond_3

    .line 57
    .line 58
    iget-object v6, v1, Lpte;->d:Lwsj;

    .line 59
    .line 60
    if-eqz v6, :cond_3

    .line 61
    .line 62
    iget-object v7, v1, Lpte;->e:Lwsj;

    .line 63
    .line 64
    if-eqz v7, :cond_3

    .line 65
    .line 66
    iget-object v8, v1, Lpte;->f:Lwsj;

    .line 67
    .line 68
    if-eqz v8, :cond_3

    .line 69
    .line 70
    iget-object v9, v1, Lpte;->g:Lwsj;

    .line 71
    .line 72
    if-eqz v9, :cond_3

    .line 73
    .line 74
    iget-object v10, v1, Lpte;->h:Lwsj;

    .line 75
    .line 76
    if-eqz v10, :cond_3

    .line 77
    .line 78
    iget-object v11, v1, Lpte;->i:Lwsj;

    .line 79
    .line 80
    if-eqz v11, :cond_3

    .line 81
    .line 82
    iget-object v12, v1, Lpte;->j:Lwsj;

    .line 83
    .line 84
    if-eqz v12, :cond_3

    .line 85
    .line 86
    iget-object v13, v1, Lpte;->k:Lwsj;

    .line 87
    .line 88
    if-eqz v13, :cond_3

    .line 89
    .line 90
    iget-object v14, v1, Lpte;->l:Lwsj;

    .line 91
    .line 92
    if-eqz v14, :cond_3

    .line 93
    .line 94
    iget-object v15, v1, Lpte;->m:Lwsj;

    .line 95
    .line 96
    if-eqz v15, :cond_3

    .line 97
    .line 98
    iget-object v2, v1, Lpte;->n:Lwsj;

    .line 99
    .line 100
    if-eqz v2, :cond_3

    .line 101
    .line 102
    move-object/from16 v16, v2

    .line 103
    .line 104
    iget-object v2, v1, Lpte;->o:Lwsj;

    .line 105
    .line 106
    if-eqz v2, :cond_3

    .line 107
    .line 108
    move-object/from16 v17, v2

    .line 109
    .line 110
    iget-object v2, v1, Lpte;->p:Lwsj;

    .line 111
    .line 112
    if-eqz v2, :cond_3

    .line 113
    .line 114
    move-object/from16 v18, v2

    .line 115
    .line 116
    iget-object v2, v1, Lpte;->q:Lwsj;

    .line 117
    .line 118
    if-eqz v2, :cond_3

    .line 119
    .line 120
    move-object/from16 v19, v2

    .line 121
    .line 122
    iget-object v2, v1, Lpte;->r:Lwsj;

    .line 123
    .line 124
    if-eqz v2, :cond_3

    .line 125
    .line 126
    move-object/from16 v20, v2

    .line 127
    .line 128
    iget-object v2, v1, Lpte;->s:Lwsj;

    .line 129
    .line 130
    if-eqz v2, :cond_3

    .line 131
    .line 132
    move-object/from16 v21, v2

    .line 133
    .line 134
    iget-object v2, v1, Lpte;->t:Lwsj;

    .line 135
    .line 136
    if-eqz v2, :cond_3

    .line 137
    .line 138
    move-object/from16 v22, v2

    .line 139
    .line 140
    iget-object v2, v1, Lpte;->u:Lwsj;

    .line 141
    .line 142
    if-eqz v2, :cond_3

    .line 143
    .line 144
    move-object/from16 v23, v2

    .line 145
    .line 146
    new-instance v2, Lptf;

    .line 147
    .line 148
    invoke-direct/range {v2 .. v23}, Lptf;-><init>(Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;Lwsj;)V

    .line 149
    .line 150
    .line 151
    iput-object v2, v0, Lpqz;->g:Lptf;

    .line 152
    .line 153
    iget-object v1, v0, Lpqz;->f:Lpuc;

    .line 154
    .line 155
    if-eqz v1, :cond_1

    .line 156
    .line 157
    sget-object v1, Lpqz;->n:Lxhg;

    .line 158
    .line 159
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    check-cast v1, Lxhd;

    .line 164
    .line 165
    const/16 v2, 0x89

    .line 166
    .line 167
    const-string v3, "BaseKeyboardModeController.java"

    .line 168
    .line 169
    const-string v4, "com/google/android/libraries/inputmethod/keyboardmode/BaseKeyboardModeController"

    .line 170
    .line 171
    const-string v5, "activate"

    .line 172
    .line 173
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    check-cast v1, Lxhd;

    .line 178
    .line 179
    const-string v2, "KeyboardViewManager is not cleared before activating!"

    .line 180
    .line 181
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    iget-object v1, v0, Lpqz;->f:Lpuc;

    .line 185
    .line 186
    invoke-virtual {v1}, Lpuc;->c()V

    .line 187
    .line 188
    .line 189
    :cond_1
    invoke-virtual {v0}, Lpqz;->n()Lpuc;

    .line 190
    .line 191
    .line 192
    move-result-object v1

    .line 193
    iput-object v1, v0, Lpqz;->f:Lpuc;

    .line 194
    .line 195
    iget-object v2, v0, Lpqz;->m:Lpmq;

    .line 196
    .line 197
    if-eqz v2, :cond_2

    .line 198
    .line 199
    invoke-virtual {v1, v2}, Lpuc;->r(Lpmq;)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v0}, Lpqz;->y()V

    .line 203
    .line 204
    .line 205
    :cond_2
    invoke-direct {v0}, Lpqz;->a()V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :cond_3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 210
    .line 211
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 212
    .line 213
    .line 214
    iget-object v2, v1, Lpte;->a:Lwsj;

    .line 215
    .line 216
    if-nez v2, :cond_4

    .line 217
    .line 218
    const-string v2, " maxAvailableArea"

    .line 219
    .line 220
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    :cond_4
    iget-object v2, v1, Lpte;->b:Lwsj;

    .line 224
    .line 225
    if-nez v2, :cond_5

    .line 226
    .line 227
    const-string v2, " keyboardHolderLeftMargin"

    .line 228
    .line 229
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 230
    .line 231
    .line 232
    :cond_5
    iget-object v2, v1, Lpte;->c:Lwsj;

    .line 233
    .line 234
    if-nez v2, :cond_6

    .line 235
    .line 236
    const-string v2, " keyboardAreaPaddingBottom"

    .line 237
    .line 238
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    :cond_6
    iget-object v2, v1, Lpte;->d:Lwsj;

    .line 242
    .line 243
    if-nez v2, :cond_7

    .line 244
    .line 245
    const-string v2, " keyboardBodyHolderViewScale"

    .line 246
    .line 247
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 248
    .line 249
    .line 250
    :cond_7
    iget-object v2, v1, Lpte;->e:Lwsj;

    .line 251
    .line 252
    if-nez v2, :cond_8

    .line 253
    .line 254
    const-string v2, " keyboardHeaderHeightRatio"

    .line 255
    .line 256
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 257
    .line 258
    .line 259
    :cond_8
    iget-object v2, v1, Lpte;->f:Lwsj;

    .line 260
    .line 261
    if-nez v2, :cond_9

    .line 262
    .line 263
    const-string v2, " keyboardBodyHeightRatio"

    .line 264
    .line 265
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 266
    .line 267
    .line 268
    :cond_9
    iget-object v2, v1, Lpte;->g:Lwsj;

    .line 269
    .line 270
    if-nez v2, :cond_a

    .line 271
    .line 272
    const-string v2, " keyboardCustomizedInputAreaWidth"

    .line 273
    .line 274
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    :cond_a
    iget-object v2, v1, Lpte;->h:Lwsj;

    .line 278
    .line 279
    if-nez v2, :cond_b

    .line 280
    .line 281
    const-string v2, " keyboardHolderFinalWidth"

    .line 282
    .line 283
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    :cond_b
    iget-object v2, v1, Lpte;->i:Lwsj;

    .line 287
    .line 288
    if-nez v2, :cond_c

    .line 289
    .line 290
    const-string v2, " scaledKeyboardWidthWithoutPadding"

    .line 291
    .line 292
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 293
    .line 294
    .line 295
    :cond_c
    iget-object v2, v1, Lpte;->j:Lwsj;

    .line 296
    .line 297
    if-nez v2, :cond_d

    .line 298
    .line 299
    const-string v2, " keyboardAreaOutlineProvider"

    .line 300
    .line 301
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 302
    .line 303
    .line 304
    :cond_d
    iget-object v2, v1, Lpte;->k:Lwsj;

    .line 305
    .line 306
    if-nez v2, :cond_e

    .line 307
    .line 308
    const-string v2, " forceFixKeyboardHeight"

    .line 309
    .line 310
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 311
    .line 312
    .line 313
    :cond_e
    iget-object v2, v1, Lpte;->l:Lwsj;

    .line 314
    .line 315
    if-nez v2, :cond_f

    .line 316
    .line 317
    const-string v2, " keyboardHeaderHolderScale"

    .line 318
    .line 319
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 320
    .line 321
    .line 322
    :cond_f
    iget-object v2, v1, Lpte;->m:Lwsj;

    .line 323
    .line 324
    if-nez v2, :cond_10

    .line 325
    .line 326
    const-string v2, " keyboardExtensionAdditionalPadding"

    .line 327
    .line 328
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    :cond_10
    iget-object v2, v1, Lpte;->n:Lwsj;

    .line 332
    .line 333
    if-nez v2, :cond_11

    .line 334
    .line 335
    const-string v2, " keyboardHeaderAdditionalPadding"

    .line 336
    .line 337
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 338
    .line 339
    .line 340
    :cond_11
    iget-object v2, v1, Lpte;->o:Lwsj;

    .line 341
    .line 342
    if-nez v2, :cond_12

    .line 343
    .line 344
    const-string v2, " keyboardBodyAdditionalPadding"

    .line 345
    .line 346
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 347
    .line 348
    .line 349
    :cond_12
    iget-object v2, v1, Lpte;->p:Lwsj;

    .line 350
    .line 351
    if-nez v2, :cond_13

    .line 352
    .line 353
    const-string v2, " keyboardBottomFrameHeight"

    .line 354
    .line 355
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    :cond_13
    iget-object v2, v1, Lpte;->q:Lwsj;

    .line 359
    .line 360
    if-nez v2, :cond_14

    .line 361
    .line 362
    const-string v2, " keyboardTitleFrameHeight"

    .line 363
    .line 364
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    :cond_14
    iget-object v2, v1, Lpte;->r:Lwsj;

    .line 368
    .line 369
    if-nez v2, :cond_15

    .line 370
    .line 371
    const-string v2, " allowOverflowScreen"

    .line 372
    .line 373
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    :cond_15
    iget-object v2, v1, Lpte;->s:Lwsj;

    .line 377
    .line 378
    if-nez v2, :cond_16

    .line 379
    .line 380
    const-string v2, " preferOverflowBottom"

    .line 381
    .line 382
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 383
    .line 384
    .line 385
    :cond_16
    iget-object v2, v1, Lpte;->t:Lwsj;

    .line 386
    .line 387
    if-nez v2, :cond_17

    .line 388
    .line 389
    const-string v2, " keyboardHolderHeight"

    .line 390
    .line 391
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 392
    .line 393
    .line 394
    :cond_17
    iget-object v1, v1, Lpte;->u:Lwsj;

    .line 395
    .line 396
    if-nez v1, :cond_18

    .line 397
    .line 398
    const-string v1, " keyboardPaddingEnabled"

    .line 399
    .line 400
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 401
    .line 402
    .line 403
    :cond_18
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 404
    .line 405
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    const-string v2, "Missing required properties:"

    .line 410
    .line 411
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    throw v1
.end method

.method public abstract b()I
.end method

.method public abstract d()I
.end method

.method public dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    new-instance p2, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v0, "keyboardMode="

    .line 4
    .line 5
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lpqz;->i()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-object p2, p0, Lpqz;->i:Loam;

    .line 23
    .line 24
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    const-string v0, "deviceMode="

    .line 33
    .line 34
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-object p2, p0, Lpqz;->e:Landroid/graphics/Rect;

    .line 42
    .line 43
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    const-string v1, "currentWindowBounds="

    .line 48
    .line 49
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget v0, p0, Lpqz;->k:I

    .line 57
    .line 58
    new-instance v1, Ljava/lang/StringBuilder;

    .line 59
    .line 60
    const-string v2, "keyboardAreaBottomGapFromScreen="

    .line 61
    .line 62
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0}, Lpqz;->k()Lpsu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-interface {p0, p2}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    const-string p2, "maxAvailableArea="

    .line 88
    .line 89
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 97
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public abstract i()I
.end method

.method public iL(Lpmq;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lpqz;->m:Lpmq;

    .line 2
    .line 3
    iget-object v0, p1, Lpmq;->e:Landroid/view/View;

    .line 4
    .line 5
    iput-object v0, p0, Lpqz;->h:Landroid/view/View;

    .line 6
    .line 7
    iget-object p0, p0, Lpqz;->f:Lpuc;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lpuc;->r(Lpmq;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final iO(I)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpqz;->k()Lpsu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lpqz;->e:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-interface {v0, v1}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    sget-object v1, Lqgi;->b:Lqgi;

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Lpqz;->iR(Lqgi;)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    sub-int/2addr v0, v1

    .line 22
    sget-object v1, Lqgi;->a:Lqgi;

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Lpqz;->iR(Lqgi;)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    sub-int/2addr v0, p0

    .line 29
    const/4 p0, 0x0

    .line 30
    invoke-static {p1, p0, v0}, Lslw;->e(III)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    return p0
.end method

.method public final iP()I
    .locals 3

    .line 1
    iget-object v0, p0, Lpqz;->g:Lptf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/high16 v0, 0x3f800000    # 1.0f

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v0, v0, Lptf;->d:Lwsj;

    .line 9
    .line 10
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/Float;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    iget-object v1, p0, Lpqz;->g:Lptf;

    .line 21
    .line 22
    iget-object v1, v1, Lptf;->f:Lwsj;

    .line 23
    .line 24
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Ljava/lang/Float;

    .line 29
    .line 30
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    mul-float/2addr v0, v1

    .line 35
    :goto_0
    sget-object v1, Lqgi;->b:Lqgi;

    .line 36
    .line 37
    invoke-virtual {p0, v1}, Lpqz;->iQ(Lqgi;)I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    int-to-float v1, v1

    .line 42
    iget-object p0, p0, Lpqz;->l:Lptv;

    .line 43
    .line 44
    invoke-virtual {p0}, Lptv;->K()Lpnt;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    move-object v2, p0

    .line 49
    check-cast v2, Leuy;

    .line 50
    .line 51
    iget-object v2, v2, Leuy;->a:Leva;

    .line 52
    .line 53
    invoke-virtual {v2}, Leva;->L()Z

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    if-eqz v2, :cond_1

    .line 58
    .line 59
    const/4 p0, -0x1

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    check-cast p0, Lpjy;

    .line 62
    .line 63
    const/4 v2, 0x0

    .line 64
    invoke-virtual {p0, v2}, Lpjy;->a(Z)I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    :goto_1
    mul-float/2addr v1, v0

    .line 69
    float-to-int v0, v1

    .line 70
    if-lez p0, :cond_2

    .line 71
    .line 72
    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    :cond_2
    return v0
.end method

.method final iQ(Lqgi;)I
    .locals 3

    .line 1
    iget-object p0, p0, Lpqz;->l:Lptv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptv;->K()Lpnt;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x1

    .line 8
    new-array v1, v0, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    invoke-static {v1, v0}, Lxku;->y([Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    new-instance p1, Lxed;

    .line 17
    .line 18
    invoke-direct {p1, v1, v0}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p0, p1, v2}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    return p0
.end method

.method final iR(Lqgi;)I
    .locals 4

    .line 1
    sget-object v0, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpqz;->iP()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lqgi;->a:Lqgi;

    .line 11
    .line 12
    if-ne p1, v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Lpqz;->iS()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    sget-object p0, Lpqz;->n:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 v0, 0x115

    .line 28
    .line 29
    const-string v1, "BaseKeyboardModeController.java"

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/keyboardmode/BaseKeyboardModeController"

    .line 32
    .line 33
    const-string v3, "getKeyboardFinalHeight"

    .line 34
    .line 35
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string v0, "Keyboard view type %s unsupported"

    .line 42
    .line 43
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    const/4 p0, 0x0

    .line 47
    :goto_0
    return p0
.end method

.method public final iS()I
    .locals 2

    .line 1
    iget-object v0, p0, Lpqz;->g:Lptf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/high16 v0, 0x3f800000    # 1.0f

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v0, v0, Lptf;->e:Lwsj;

    .line 9
    .line 10
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/Float;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    iget-object v1, p0, Lpqz;->g:Lptf;

    .line 21
    .line 22
    iget-object v1, v1, Lptf;->l:Lwsj;

    .line 23
    .line 24
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Ljava/lang/Float;

    .line 29
    .line 30
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    mul-float/2addr v0, v1

    .line 35
    :goto_0
    sget-object v1, Lqgi;->a:Lqgi;

    .line 36
    .line 37
    invoke-virtual {p0, v1}, Lpqz;->iQ(Lqgi;)I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    int-to-float p0, p0

    .line 42
    mul-float/2addr p0, v0

    .line 43
    float-to-int p0, p0

    .line 44
    return p0
.end method

.method protected final iT()V
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1c

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpqz;->j()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget-object v1, p0, Lpqz;->h:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Lpqz;->d:Lmrd;

    .line 18
    .line 19
    iget-object p0, p0, Lpqz;->b:Landroid/content/Context;

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {v2, p0}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {v1, p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final iU()V
    .locals 1

    .line 1
    iget-object p0, p0, Lpqz;->o:Lycb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    :cond_0
    return-void
.end method

.method public final iV(Lpmq;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpqz;->m:Lpmq;

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpqz;->v()V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lpqz;->z()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lpqz;->iL(Lpmq;)V

    .line 18
    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method

.method public abstract iy()V
.end method

.method public iz()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpqz;->f:Lpuc;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpuc;->c()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public abstract j()I
.end method

.method public abstract k()Lpsu;
.end method

.method public abstract l()Lpte;
.end method

.method public m()Lpub;
    .locals 1

    .line 1
    new-instance v0, Lpqy;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lpqy;-><init>(Lpqz;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public n()Lpuc;
    .locals 2

    .line 1
    new-instance v0, Lpua;

    .line 2
    .line 3
    invoke-direct {v0}, Lpua;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lpqz;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object v1, v0, Lpua;->a:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v1, p0, Lpqz;->a:Lqhw;

    .line 11
    .line 12
    iput-object v1, v0, Lpua;->b:Lqhw;

    .line 13
    .line 14
    invoke-virtual {p0}, Lpqz;->m()Lpub;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    iput-object p0, v0, Lpua;->c:Lpub;

    .line 19
    .line 20
    new-instance p0, Lpuc;

    .line 21
    .line 22
    invoke-direct {p0, v0}, Lpuc;-><init>(Lpua;)V

    .line 23
    .line 24
    .line 25
    return-object p0
.end method

.method public abstract q()V
.end method

.method public r()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpqz;->d()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-boolean v1, Lmqs;->a:Z

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lpqz;->d:Lmrd;

    .line 12
    .line 13
    invoke-interface {v1, v0}, Lmrd;->f(I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object v0, p0, Lpqz;->f:Lpuc;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {v0}, Lpuc;->c()V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lpqz;->f:Lpuc;

    .line 25
    .line 26
    :cond_1
    iput-object v1, p0, Lpqz;->m:Lpmq;

    .line 27
    .line 28
    iput-object v1, p0, Lpqz;->h:Landroid/view/View;

    .line 29
    .line 30
    iput-object v1, p0, Lpqz;->g:Lptf;

    .line 31
    .line 32
    invoke-virtual {p0}, Lpqz;->iy()V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public u()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpqz;->f:Lpuc;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpuc;->c()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lpqz;->f:Lpuc;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0}, Lpqz;->iy()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public v()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lpqz;->m:Lpmq;

    .line 3
    .line 4
    iput-object v0, p0, Lpqz;->h:Landroid/view/View;

    .line 5
    .line 6
    iget-object p0, p0, Lpqz;->f:Lpuc;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lpuc;->c()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public w()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpqz;->a()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpqz;->y()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public x(Landroid/graphics/Rect;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpqz;->k:I

    .line 2
    .line 3
    iget-object p0, p0, Lpqz;->e:Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public y()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpqz;->f:Lpuc;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpuc;->c:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Lpuc;->b()Lptf;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v0, v0, Lptf;->i:Lwsj;

    .line 14
    .line 15
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object v0, v0, Ltsh;->b:Landroid/graphics/Rect;

    .line 23
    .line 24
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 25
    .line 26
    .line 27
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v0, v0, Ltsh;->b:Landroid/graphics/Rect;

    .line 32
    .line 33
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lpuc;->b()Lptf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iget-object v0, v0, Lptf;->j:Lwsj;

    .line 41
    .line 42
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Landroid/view/ViewOutlineProvider;

    .line 47
    .line 48
    iget-object v1, p0, Lpuc;->c:Landroid/view/View;

    .line 49
    .line 50
    if-eqz v1, :cond_0

    .line 51
    .line 52
    if-eqz v0, :cond_0

    .line 53
    .line 54
    invoke-virtual {v1, v0}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Lpuc;->c:Landroid/view/View;

    .line 58
    .line 59
    const/4 v1, 0x1

    .line 60
    invoke-virtual {v0, v1}, Landroid/view/View;->setClipToOutline(Z)V

    .line 61
    .line 62
    .line 63
    :cond_0
    invoke-virtual {p0}, Lpuc;->g()V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0}, Lpuc;->o()V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0}, Lpuc;->l()V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p0}, Lpuc;->k()V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0}, Lpuc;->f()V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0}, Lpuc;->m()V

    .line 79
    .line 80
    .line 81
    :cond_1
    return-void
.end method

.method public z()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
