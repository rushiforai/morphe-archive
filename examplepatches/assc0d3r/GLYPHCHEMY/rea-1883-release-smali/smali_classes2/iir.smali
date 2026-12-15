.class public final synthetic Liir;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhgo;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;I)V
    .locals 0

    .line 1
    iput p2, p0, Liir;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liir;->a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(ILzjz;Lzjz;)Z
    .locals 6

    .line 1
    iget v0, p0, Liir;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_9

    .line 7
    .line 8
    if-eq v0, v2, :cond_8

    .line 9
    .line 10
    const/4 v4, 0x2

    .line 11
    if-eq v0, v4, :cond_7

    .line 12
    .line 13
    iget-object p0, p0, Liir;->a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    if-eq v0, v4, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;->t(I)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_e

    .line 23
    .line 24
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;

    .line 25
    .line 26
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;->j:Lhgu;

    .line 27
    .line 28
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;->d:Landroid/util/SparseArray;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 35
    .line 36
    invoke-virtual {v0, p0, p2, p3}, Lhgu;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lzjz;Lzjz;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_e

    .line 41
    .line 42
    goto/16 :goto_4

    .line 43
    .line 44
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;->t(I)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-nez v0, :cond_e

    .line 49
    .line 50
    iget v0, p3, Lzjz;->e:F

    .line 51
    .line 52
    iget v4, p2, Lzjz;->e:F

    .line 53
    .line 54
    sub-float/2addr v0, v4

    .line 55
    iget p3, p3, Lzjz;->f:F

    .line 56
    .line 57
    iget p2, p2, Lzjz;->f:F

    .line 58
    .line 59
    sub-float/2addr p3, p2

    .line 60
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    invoke-static {p3}, Ljava/lang/Math;->abs(F)F

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;

    .line 69
    .line 70
    iget v5, p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->l:F

    .line 71
    .line 72
    cmpl-float p2, p2, v5

    .line 73
    .line 74
    if-gtz p2, :cond_1

    .line 75
    .line 76
    iget p2, p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->j:F

    .line 77
    .line 78
    cmpl-float p2, v4, p2

    .line 79
    .line 80
    if-lez p2, :cond_d

    .line 81
    .line 82
    :cond_1
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->d:Landroid/util/SparseArray;

    .line 83
    .line 84
    invoke-virtual {p2, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 89
    .line 90
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->x(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Z

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    if-eqz p2, :cond_d

    .line 95
    .line 96
    iget-object p2, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 97
    .line 98
    if-eqz p2, :cond_e

    .line 99
    .line 100
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    invoke-static {p3}, Ljava/lang/Math;->abs(F)F

    .line 105
    .line 106
    .line 107
    move-result v4

    .line 108
    cmpl-float v5, p2, v4

    .line 109
    .line 110
    if-lez v5, :cond_5

    .line 111
    .line 112
    cmpl-float v0, v0, v1

    .line 113
    .line 114
    if-lez v0, :cond_2

    .line 115
    .line 116
    const/16 v0, 0x8

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_2
    const/4 v0, 0x4

    .line 120
    :goto_0
    invoke-static {p1, v0}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->y(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;I)Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-eqz v0, :cond_3

    .line 125
    .line 126
    iget p0, p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->k:F

    .line 127
    .line 128
    cmpg-float p0, p2, p0

    .line 129
    .line 130
    if-ltz p0, :cond_d

    .line 131
    .line 132
    :cond_3
    cmpg-float p0, p3, v1

    .line 133
    .line 134
    const v0, 0x3fa66666    # 1.3f

    .line 135
    .line 136
    .line 137
    if-gez p0, :cond_4

    .line 138
    .line 139
    const/16 p0, 0x10

    .line 140
    .line 141
    invoke-static {p1, p0}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->y(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;I)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-eqz p0, :cond_4

    .line 146
    .line 147
    div-float p0, p2, v4

    .line 148
    .line 149
    cmpg-float p0, p0, v0

    .line 150
    .line 151
    if-ltz p0, :cond_d

    .line 152
    .line 153
    :cond_4
    cmpl-float p0, p3, v1

    .line 154
    .line 155
    if-lez p0, :cond_e

    .line 156
    .line 157
    const/16 p0, 0x20

    .line 158
    .line 159
    invoke-static {p1, p0}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->y(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;I)Z

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    if-eqz p0, :cond_e

    .line 164
    .line 165
    div-float/2addr p2, v4

    .line 166
    cmpg-float p0, p2, v0

    .line 167
    .line 168
    if-gez p0, :cond_e

    .line 169
    .line 170
    goto/16 :goto_4

    .line 171
    .line 172
    :cond_5
    cmpg-float p3, p3, v1

    .line 173
    .line 174
    if-gez p3, :cond_6

    .line 175
    .line 176
    sget-object p3, Lqdz;->c:Lqdz;

    .line 177
    .line 178
    invoke-virtual {p0, p1, p2, v4, p3}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;FFLqdz;)Z

    .line 179
    .line 180
    .line 181
    move-result p0

    .line 182
    goto :goto_1

    .line 183
    :cond_6
    sget-object p3, Lqdz;->d:Lqdz;

    .line 184
    .line 185
    invoke-virtual {p0, p1, p2, v4, p3}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;->w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;FFLqdz;)Z

    .line 186
    .line 187
    .line 188
    move-result p0

    .line 189
    :goto_1
    if-eqz p0, :cond_e

    .line 190
    .line 191
    goto/16 :goto_4

    .line 192
    .line 193
    :cond_7
    iget-object p0, p0, Liir;->a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;

    .line 194
    .line 195
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;->t(I)Z

    .line 196
    .line 197
    .line 198
    move-result v0

    .line 199
    if-nez v0, :cond_e

    .line 200
    .line 201
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;

    .line 202
    .line 203
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;->j:Lhgu;

    .line 204
    .line 205
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;->d:Landroid/util/SparseArray;

    .line 206
    .line 207
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 212
    .line 213
    invoke-virtual {v0, p0, p2, p3}, Lhgu;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lzjz;Lzjz;)Z

    .line 214
    .line 215
    .line 216
    move-result p0

    .line 217
    if-eqz p0, :cond_e

    .line 218
    .line 219
    goto/16 :goto_4

    .line 220
    .line 221
    :cond_8
    iget-object p0, p0, Liir;->a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;

    .line 222
    .line 223
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;->t(I)Z

    .line 224
    .line 225
    .line 226
    move-result v0

    .line 227
    if-nez v0, :cond_e

    .line 228
    .line 229
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/korean/KoreanGestureMotionEventHandler;

    .line 230
    .line 231
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/korean/KoreanGestureMotionEventHandler;->j:Lhgu;

    .line 232
    .line 233
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/korean/KoreanGestureMotionEventHandler;->d:Landroid/util/SparseArray;

    .line 234
    .line 235
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 240
    .line 241
    invoke-virtual {v0, p0, p2, p3}, Lhgu;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lzjz;Lzjz;)Z

    .line 242
    .line 243
    .line 244
    move-result p0

    .line 245
    if-eqz p0, :cond_e

    .line 246
    .line 247
    goto/16 :goto_4

    .line 248
    .line 249
    :cond_9
    iget-object p0, p0, Liir;->a:Lcom/google/android/apps/inputmethod/libs/gestureui/AbstractGestureMotionEventHandler;

    .line 250
    .line 251
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;

    .line 252
    .line 253
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;->d:Landroid/util/SparseArray;

    .line 254
    .line 255
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p1

    .line 259
    check-cast p1, Landroid/view/View;

    .line 260
    .line 261
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 262
    .line 263
    if-eqz v0, :cond_d

    .line 264
    .line 265
    move-object v0, p1

    .line 266
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 267
    .line 268
    sget-object v4, Lqdz;->a:Lqdz;

    .line 269
    .line 270
    invoke-virtual {v0, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    if-eqz v0, :cond_d

    .line 275
    .line 276
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 277
    .line 278
    .line 279
    move-result-object v4

    .line 280
    if-eqz v4, :cond_d

    .line 281
    .line 282
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    iget v0, v0, Lqey;->c:I

    .line 287
    .line 288
    const/16 v4, 0x3e

    .line 289
    .line 290
    if-ne v0, v4, :cond_d

    .line 291
    .line 292
    new-instance v0, Landroid/graphics/Rect;

    .line 293
    .line 294
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 295
    .line 296
    .line 297
    iget-object v4, p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 298
    .line 299
    invoke-static {p1, v4, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 300
    .line 301
    .line 302
    iget p1, p3, Lzjz;->f:F

    .line 303
    .line 304
    iget v4, v0, Landroid/graphics/Rect;->top:I

    .line 305
    .line 306
    int-to-float v4, v4

    .line 307
    cmpg-float p1, p1, v4

    .line 308
    .line 309
    if-ltz p1, :cond_d

    .line 310
    .line 311
    iget p1, p3, Lzjz;->f:F

    .line 312
    .line 313
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 314
    .line 315
    int-to-float v0, v0

    .line 316
    cmpl-float p1, p1, v0

    .line 317
    .line 318
    if-gtz p1, :cond_d

    .line 319
    .line 320
    iget p1, p3, Lzjz;->e:F

    .line 321
    .line 322
    iget v0, p2, Lzjz;->e:F

    .line 323
    .line 324
    sub-float/2addr p1, v0

    .line 325
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    .line 326
    .line 327
    .line 328
    move-result p1

    .line 329
    iget p3, p3, Lzjz;->f:F

    .line 330
    .line 331
    iget p2, p2, Lzjz;->f:F

    .line 332
    .line 333
    sub-float/2addr p3, p2

    .line 334
    cmpl-float p2, p1, v1

    .line 335
    .line 336
    invoke-static {p3}, Ljava/lang/Math;->abs(F)F

    .line 337
    .line 338
    .line 339
    move-result p3

    .line 340
    if-nez p2, :cond_a

    .line 341
    .line 342
    cmpl-float p1, p3, v1

    .line 343
    .line 344
    if-nez p1, :cond_b

    .line 345
    .line 346
    goto :goto_2

    .line 347
    :cond_a
    div-float/2addr p3, p1

    .line 348
    const p1, 0x3ecccccd    # 0.4f

    .line 349
    .line 350
    .line 351
    cmpg-float p1, p3, p1

    .line 352
    .line 353
    if-gez p1, :cond_b

    .line 354
    .line 355
    :goto_2
    move p1, v2

    .line 356
    goto :goto_3

    .line 357
    :cond_b
    move p1, v3

    .line 358
    :goto_3
    if-eqz p1, :cond_c

    .line 359
    .line 360
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinGestureMotionEventHandler;->p:Lqml;

    .line 361
    .line 362
    invoke-interface {p0}, Lqml;->k()Lqhw;

    .line 363
    .line 364
    .line 365
    move-result-object p0

    .line 366
    sget-object p2, Lqit;->t:Lqit;

    .line 367
    .line 368
    new-array p3, v2, [Ljava/lang/Object;

    .line 369
    .line 370
    sget-object v0, Lxqy;->e:Lxqy;

    .line 371
    .line 372
    aput-object v0, p3, v3

    .line 373
    .line 374
    invoke-interface {p0, p2, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 375
    .line 376
    .line 377
    :cond_c
    move v2, p1

    .line 378
    goto :goto_5

    .line 379
    :cond_d
    :goto_4
    move v2, v3

    .line 380
    :cond_e
    :goto_5
    return v2
.end method
