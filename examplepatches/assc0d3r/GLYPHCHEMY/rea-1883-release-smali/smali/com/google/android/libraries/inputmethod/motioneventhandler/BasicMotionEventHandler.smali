.class public Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;
.super Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;
.source "PG"

# interfaces
.implements Lqmb;
.implements Lqln;


# static fields
.field private static final a:Locc;

.field private static final b:Lxaf;

.field public static final d:Lomh;


# instance fields
.field private c:Z

.field protected e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public final f:Lqlo;

.field private g:Z

.field private final h:Lqmd;

.field private final i:Lbmv;

.field private j:Landroid/view/inputmethod/EditorInfo;

.field private final k:Lucg;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Locc;

    .line 2
    .line 3
    const-string v1, "BasicMotionEventHandler"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->a:Locc;

    .line 9
    .line 10
    const-string v0, "log_raw_tap_data"

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->d:Lomh;

    .line 18
    .line 19
    const-string v0, "com.google.android.inputmethod.keyboarddevutils"

    .line 20
    .line 21
    const-string v1, "com.google.android.apps.village.boond"

    .line 22
    .line 23
    const-string v2, "com.google.android.apps.inputmethod.datahound.app"

    .line 24
    .line 25
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b:Lxaf;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqml;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbmw;

    .line 5
    .line 6
    const/4 v1, 0x5

    .line 7
    invoke-direct {v0, v1}, Lbmw;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->i:Lbmv;

    .line 11
    .line 12
    new-instance v0, Lucg;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-direct {v0, v1}, Lucg;-><init>([B)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->k:Lucg;

    .line 19
    .line 20
    new-instance v0, Lqmd;

    .line 21
    .line 22
    invoke-direct {v0, p1, p0, p2}, Lqmd;-><init>(Landroid/content/Context;Lqmb;Lqml;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 26
    .line 27
    new-instance v1, Lqlo;

    .line 28
    .line 29
    invoke-direct {v1, p1, p0, p2, v0}, Lqlo;-><init>(Landroid/content/Context;Lqln;Lqml;Lqmd;)V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 33
    .line 34
    return-void
.end method

.method private final b()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 2
    .line 3
    invoke-interface {p0}, Lqml;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private final m(Landroid/view/MotionEvent;)V
    .locals 14

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sget-object v1, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->a:Locc;

    .line 6
    .line 7
    const-string v2, "BasicMotionEventHandler Handle Event: "

    .line 8
    .line 9
    invoke-static {v0, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v1, v2}, Locc;->e(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 17
    .line 18
    const/4 v3, 0x5

    .line 19
    if-nez v2, :cond_0

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    if-eq v0, v3, :cond_0

    .line 24
    .line 25
    const-string p0, "Event Discarded: "

    .line 26
    .line 27
    invoke-static {v0, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {v1, p0}, Locc;->e(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 36
    .line 37
    iget-boolean v2, v1, Lqlo;->h:Z

    .line 38
    .line 39
    const/4 v4, 0x6

    .line 40
    const/4 v5, 0x3

    .line 41
    const/4 v6, 0x2

    .line 42
    const/4 v7, 0x0

    .line 43
    const/4 v8, 0x1

    .line 44
    if-eqz v2, :cond_11

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-nez v2, :cond_1

    .line 51
    .line 52
    invoke-virtual {v1}, Lqlo;->d()V

    .line 53
    .line 54
    .line 55
    goto/16 :goto_2

    .line 56
    .line 57
    :cond_1
    iget-object v9, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 58
    .line 59
    const/4 v10, 0x0

    .line 60
    if-nez v9, :cond_6

    .line 61
    .line 62
    iget-object v9, v1, Lqlo;->n:Landroid/view/MotionEvent;

    .line 63
    .line 64
    if-nez v9, :cond_2

    .line 65
    .line 66
    iget-object v9, v1, Lqlo;->o:Landroid/view/MotionEvent;

    .line 67
    .line 68
    if-eqz v9, :cond_6

    .line 69
    .line 70
    :cond_2
    iget-object v9, v1, Lqlo;->o:Landroid/view/MotionEvent;

    .line 71
    .line 72
    if-nez v9, :cond_3

    .line 73
    .line 74
    invoke-virtual {v1}, Lqlo;->f()V

    .line 75
    .line 76
    .line 77
    :cond_3
    iget-object v9, v1, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 78
    .line 79
    if-eqz v9, :cond_4

    .line 80
    .line 81
    iget-object v11, v1, Lqlo;->o:Landroid/view/MotionEvent;

    .line 82
    .line 83
    if-eqz v11, :cond_4

    .line 84
    .line 85
    invoke-virtual {v11}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 86
    .line 87
    .line 88
    move-result v12

    .line 89
    invoke-virtual {v9, v11, v12}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 90
    .line 91
    .line 92
    move-result-object v9

    .line 93
    goto :goto_0

    .line 94
    :cond_4
    move-object v9, v10

    .line 95
    :goto_0
    instance-of v11, v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 96
    .line 97
    if-eqz v11, :cond_5

    .line 98
    .line 99
    check-cast v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 100
    .line 101
    iput-object v9, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 102
    .line 103
    iget-object v9, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 104
    .line 105
    invoke-virtual {v9, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 106
    .line 107
    .line 108
    iput-boolean v8, v1, Lqlo;->j:Z

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_5
    invoke-virtual {v1}, Lqlo;->d()V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_2

    .line 115
    .line 116
    :cond_6
    :goto_1
    if-ne v2, v3, :cond_7

    .line 117
    .line 118
    iput-boolean v8, v1, Lqlo;->m:Z

    .line 119
    .line 120
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 121
    .line 122
    invoke-virtual {p0, p1, v8}, Lqmd;->c(Landroid/view/MotionEvent;Z)Lqmf;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v1}, Lqlo;->b()V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :cond_7
    if-ne v2, v6, :cond_10

    .line 130
    .line 131
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    invoke-virtual {p1, p0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 136
    .line 137
    .line 138
    move-result p0

    .line 139
    iget v0, v1, Lqlo;->k:I

    .line 140
    .line 141
    if-ne p0, v0, :cond_f

    .line 142
    .line 143
    iget-boolean p0, v1, Lqlo;->l:Z

    .line 144
    .line 145
    if-eqz p0, :cond_8

    .line 146
    .line 147
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 148
    .line 149
    invoke-virtual {p0, p1}, Lqmd;->h(Landroid/view/MotionEvent;)V

    .line 150
    .line 151
    .line 152
    iget-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 153
    .line 154
    if-eqz p0, :cond_20

    .line 155
    .line 156
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->b(Landroid/view/MotionEvent;)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :cond_8
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    iget-object v0, v1, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 165
    .line 166
    if-eqz v0, :cond_9

    .line 167
    .line 168
    invoke-virtual {v0, p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 169
    .line 170
    .line 171
    move-result-object v10

    .line 172
    :cond_9
    if-eqz v10, :cond_20

    .line 173
    .line 174
    iget-object p0, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 175
    .line 176
    invoke-virtual {v10, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    if-nez p0, :cond_20

    .line 181
    .line 182
    iget-object p0, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 183
    .line 184
    if-eqz p0, :cond_a

    .line 185
    .line 186
    invoke-virtual {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 187
    .line 188
    .line 189
    :cond_a
    iput-boolean v8, v1, Lqlo;->l:Z

    .line 190
    .line 191
    iget-boolean p0, v1, Lqlo;->m:Z

    .line 192
    .line 193
    if-nez p0, :cond_e

    .line 194
    .line 195
    iget-object v8, v1, Lqlo;->e:Lqxf;

    .line 196
    .line 197
    iget-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 198
    .line 199
    invoke-interface {v8, p0}, Lqxf;->A(Landroid/view/View;)Z

    .line 200
    .line 201
    .line 202
    move-result p0

    .line 203
    if-nez p0, :cond_e

    .line 204
    .line 205
    if-eqz v8, :cond_c

    .line 206
    .line 207
    iget-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 208
    .line 209
    if-nez p0, :cond_b

    .line 210
    .line 211
    iget-object p0, v1, Lqlo;->a:Landroid/content/Context;

    .line 212
    .line 213
    const v0, 0x7f0e005d

    .line 214
    .line 215
    .line 216
    invoke-interface {v8, p0, v0}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 221
    .line 222
    iput-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 223
    .line 224
    iget-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 225
    .line 226
    invoke-virtual {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->setEnabled(Z)V

    .line 227
    .line 228
    .line 229
    iget-object p0, v1, Lqlo;->o:Landroid/view/MotionEvent;

    .line 230
    .line 231
    if-eqz p0, :cond_b

    .line 232
    .line 233
    iget-object v0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 234
    .line 235
    iget v2, v1, Lqlo;->k:I

    .line 236
    .line 237
    invoke-virtual {v0, p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->a(Landroid/view/MotionEvent;I)V

    .line 238
    .line 239
    .line 240
    :cond_b
    iget-object v10, v1, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 241
    .line 242
    iget-object v9, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 243
    .line 244
    if-eqz v10, :cond_c

    .line 245
    .line 246
    invoke-virtual {v10}, Landroid/view/View;->isAttachedToWindow()Z

    .line 247
    .line 248
    .line 249
    move-result p0

    .line 250
    if-eqz p0, :cond_c

    .line 251
    .line 252
    if-eqz v9, :cond_c

    .line 253
    .line 254
    invoke-virtual {v9, v7}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->setVisibility(I)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 258
    .line 259
    .line 260
    move-result p0

    .line 261
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    new-instance v2, Landroid/widget/FrameLayout$LayoutParams;

    .line 266
    .line 267
    invoke-direct {v2, v0, p0}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v9, v2}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 271
    .line 272
    .line 273
    const/4 v12, 0x0

    .line 274
    const/4 v13, 0x0

    .line 275
    const/16 v11, 0x2022

    .line 276
    .line 277
    invoke-interface/range {v8 .. v13}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 278
    .line 279
    .line 280
    :cond_c
    iget-object p0, v1, Lqlo;->q:Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;

    .line 281
    .line 282
    if-eqz p0, :cond_d

    .line 283
    .line 284
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/ChordTrackOverlayView;->b(Landroid/view/MotionEvent;)V

    .line 285
    .line 286
    .line 287
    :cond_d
    iget-object p0, v1, Lqlo;->c:Lqml;

    .line 288
    .line 289
    invoke-interface {p0}, Lqml;->n()V

    .line 290
    .line 291
    .line 292
    :cond_e
    iget-boolean p0, v1, Lqlo;->p:Z

    .line 293
    .line 294
    if-eqz p0, :cond_20

    .line 295
    .line 296
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 297
    .line 298
    .line 299
    move-result p0

    .line 300
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    invoke-virtual {p1, p0}, Landroid/view/MotionEvent;->getX(I)F

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    invoke-virtual {p1, p0}, Landroid/view/MotionEvent;->getY(I)F

    .line 309
    .line 310
    .line 311
    move-result p0

    .line 312
    invoke-virtual {v0, v2, p0}, Landroid/view/MotionEvent;->setLocation(FF)V

    .line 313
    .line 314
    .line 315
    invoke-virtual {v0, v3}, Landroid/view/MotionEvent;->setAction(I)V

    .line 316
    .line 317
    .line 318
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 319
    .line 320
    invoke-virtual {p0, v0, v7}, Lqmd;->c(Landroid/view/MotionEvent;Z)Lqmf;

    .line 321
    .line 322
    .line 323
    invoke-virtual {v0}, Landroid/view/MotionEvent;->recycle()V

    .line 324
    .line 325
    .line 326
    return-void

    .line 327
    :cond_f
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 328
    .line 329
    invoke-virtual {p0, p1}, Lqmd;->h(Landroid/view/MotionEvent;)V

    .line 330
    .line 331
    .line 332
    return-void

    .line 333
    :cond_10
    if-eq v2, v8, :cond_17

    .line 334
    .line 335
    if-eq v2, v4, :cond_17

    .line 336
    .line 337
    if-ne v2, v5, :cond_20

    .line 338
    .line 339
    invoke-virtual {v1}, Lqlo;->d()V

    .line 340
    .line 341
    .line 342
    :cond_11
    :goto_2
    if-eqz v0, :cond_15

    .line 343
    .line 344
    if-eq v0, v8, :cond_14

    .line 345
    .line 346
    if-eq v0, v6, :cond_13

    .line 347
    .line 348
    if-eq v0, v5, :cond_12

    .line 349
    .line 350
    if-eq v0, v3, :cond_15

    .line 351
    .line 352
    if-eq v0, v4, :cond_14

    .line 353
    .line 354
    return-void

    .line 355
    :cond_12
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 356
    .line 357
    invoke-virtual {p1}, Lqmd;->g()V

    .line 358
    .line 359
    .line 360
    iput-boolean v7, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 361
    .line 362
    return-void

    .line 363
    :cond_13
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 364
    .line 365
    invoke-virtual {p0, p1}, Lqmd;->h(Landroid/view/MotionEvent;)V

    .line 366
    .line 367
    .line 368
    return-void

    .line 369
    :cond_14
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 370
    .line 371
    invoke-virtual {v0, p1}, Lqmd;->i(Landroid/view/MotionEvent;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v0}, Lqmd;->p()Z

    .line 375
    .line 376
    .line 377
    move-result p1

    .line 378
    if-nez p1, :cond_20

    .line 379
    .line 380
    iput-boolean v7, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 381
    .line 382
    return-void

    .line 383
    :cond_15
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 384
    .line 385
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b()Lmrd;

    .line 386
    .line 387
    .line 388
    move-result-object v2

    .line 389
    invoke-interface {v2}, Lmrd;->w()Z

    .line 390
    .line 391
    .line 392
    move-result v2

    .line 393
    xor-int/2addr v2, v8

    .line 394
    invoke-virtual {v0, p1, v2}, Lqmd;->c(Landroid/view/MotionEvent;Z)Lqmf;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    if-eqz v0, :cond_20

    .line 399
    .line 400
    iput-boolean v8, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 401
    .line 402
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b()Lmrd;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    invoke-interface {p0}, Lmrd;->v()Z

    .line 407
    .line 408
    .line 409
    move-result p0

    .line 410
    if-nez p0, :cond_20

    .line 411
    .line 412
    iget-object p0, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 413
    .line 414
    if-eqz p0, :cond_20

    .line 415
    .line 416
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 417
    .line 418
    if-eqz v2, :cond_20

    .line 419
    .line 420
    sget-object v3, Lqdz;->h:Lqdz;

    .line 421
    .line 422
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    if-eqz v2, :cond_16

    .line 427
    .line 428
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    iget p0, p0, Lqey;->c:I

    .line 433
    .line 434
    const/16 v2, -0x2730

    .line 435
    .line 436
    if-ne p0, v2, :cond_20

    .line 437
    .line 438
    goto :goto_3

    .line 439
    :cond_16
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 440
    .line 441
    sget-object v2, Lqdz;->a:Lqdz;

    .line 442
    .line 443
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    if-eqz p0, :cond_20

    .line 448
    .line 449
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 450
    .line 451
    if-eqz v2, :cond_20

    .line 452
    .line 453
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 454
    .line 455
    .line 456
    move-result-object p0

    .line 457
    iget p0, p0, Lqey;->c:I

    .line 458
    .line 459
    const/16 v2, 0x73

    .line 460
    .line 461
    if-ne p0, v2, :cond_20

    .line 462
    .line 463
    :goto_3
    iget-object p0, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 464
    .line 465
    invoke-virtual {v1, p1, p0, v7}, Lqlo;->e(Landroid/view/MotionEvent;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 466
    .line 467
    .line 468
    return-void

    .line 469
    :cond_17
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 470
    .line 471
    .line 472
    move-result p0

    .line 473
    iget-boolean v0, v1, Lqlo;->m:Z

    .line 474
    .line 475
    if-eqz v0, :cond_1b

    .line 476
    .line 477
    iget-object v0, v1, Lqlo;->d:Lqmd;

    .line 478
    .line 479
    invoke-virtual {v0, p1}, Lqmd;->i(Landroid/view/MotionEvent;)V

    .line 480
    .line 481
    .line 482
    invoke-virtual {p1, p0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 483
    .line 484
    .line 485
    move-result p0

    .line 486
    iget p1, v1, Lqlo;->k:I

    .line 487
    .line 488
    if-ne p0, p1, :cond_19

    .line 489
    .line 490
    iget-object p0, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 491
    .line 492
    if-eqz p0, :cond_18

    .line 493
    .line 494
    invoke-virtual {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 495
    .line 496
    .line 497
    :cond_18
    const/4 p0, -0x1

    .line 498
    iput p0, v1, Lqlo;->k:I

    .line 499
    .line 500
    goto :goto_5

    .line 501
    :cond_19
    iget-object p0, v1, Lqlo;->f:Lqhw;

    .line 502
    .line 503
    sget-object p1, Lqls;->a:Lqls;

    .line 504
    .line 505
    iget-boolean v2, v1, Lqlo;->j:Z

    .line 506
    .line 507
    if-eq v8, v2, :cond_1a

    .line 508
    .line 509
    const/16 v2, 0x21

    .line 510
    .line 511
    goto :goto_4

    .line 512
    :cond_1a
    const/16 v2, 0x20

    .line 513
    .line 514
    :goto_4
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 515
    .line 516
    .line 517
    move-result-object v2

    .line 518
    new-array v3, v8, [Ljava/lang/Object;

    .line 519
    .line 520
    aput-object v2, v3, v7

    .line 521
    .line 522
    invoke-interface {p0, p1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    :goto_5
    iget-object p0, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 526
    .line 527
    if-eqz p0, :cond_20

    .line 528
    .line 529
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isPressed()Z

    .line 530
    .line 531
    .line 532
    move-result p0

    .line 533
    if-nez p0, :cond_20

    .line 534
    .line 535
    invoke-virtual {v0}, Lqmd;->p()Z

    .line 536
    .line 537
    .line 538
    move-result p0

    .line 539
    if-nez p0, :cond_20

    .line 540
    .line 541
    invoke-virtual {v1}, Lqlo;->a()V

    .line 542
    .line 543
    .line 544
    iget-object p0, v1, Lqlo;->b:Lqln;

    .line 545
    .line 546
    invoke-interface {p0}, Lqln;->n()V

    .line 547
    .line 548
    .line 549
    goto :goto_7

    .line 550
    :cond_1b
    iget-boolean v0, v1, Lqlo;->l:Z

    .line 551
    .line 552
    if-eqz v0, :cond_1f

    .line 553
    .line 554
    iget-object v0, v1, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 555
    .line 556
    if-eqz v0, :cond_1c

    .line 557
    .line 558
    invoke-virtual {v0, p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 559
    .line 560
    .line 561
    move-result-object v10

    .line 562
    :cond_1c
    if-eqz v10, :cond_1d

    .line 563
    .line 564
    iget-object p0, v1, Lqlo;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 565
    .line 566
    invoke-virtual {v10, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 567
    .line 568
    .line 569
    move-result p0

    .line 570
    if-eqz p0, :cond_1d

    .line 571
    .line 572
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 573
    .line 574
    invoke-virtual {p0, p1}, Lqmd;->i(Landroid/view/MotionEvent;)V

    .line 575
    .line 576
    .line 577
    iget-object p0, v1, Lqlo;->b:Lqln;

    .line 578
    .line 579
    invoke-interface {p0}, Lqln;->n()V

    .line 580
    .line 581
    .line 582
    goto :goto_7

    .line 583
    :cond_1d
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 584
    .line 585
    invoke-virtual {p0, p1}, Lqmd;->i(Landroid/view/MotionEvent;)V

    .line 586
    .line 587
    .line 588
    iget-object p0, v1, Lqlo;->f:Lqhw;

    .line 589
    .line 590
    sget-object p1, Lqls;->a:Lqls;

    .line 591
    .line 592
    iget-boolean v0, v1, Lqlo;->j:Z

    .line 593
    .line 594
    if-eq v8, v0, :cond_1e

    .line 595
    .line 596
    const/16 v0, 0x1f

    .line 597
    .line 598
    goto :goto_6

    .line 599
    :cond_1e
    const/16 v0, 0x1e

    .line 600
    .line 601
    :goto_6
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    new-array v2, v8, [Ljava/lang/Object;

    .line 606
    .line 607
    aput-object v0, v2, v7

    .line 608
    .line 609
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 610
    .line 611
    .line 612
    iget-boolean p0, v1, Lqlo;->h:Z

    .line 613
    .line 614
    if-eqz p0, :cond_20

    .line 615
    .line 616
    invoke-virtual {v1}, Lqlo;->a()V

    .line 617
    .line 618
    .line 619
    iget-object p0, v1, Lqlo;->b:Lqln;

    .line 620
    .line 621
    invoke-interface {p0}, Lqln;->n()V

    .line 622
    .line 623
    .line 624
    goto :goto_7

    .line 625
    :cond_1f
    iget-object p0, v1, Lqlo;->d:Lqmd;

    .line 626
    .line 627
    invoke-virtual {p0, p1}, Lqmd;->i(Landroid/view/MotionEvent;)V

    .line 628
    .line 629
    .line 630
    invoke-virtual {v1}, Lqlo;->d()V

    .line 631
    .line 632
    .line 633
    :cond_20
    :goto_7
    return-void
.end method

.method public static s(Lqdz;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object v0, Lqdz;->h:Lqdz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqdz;->i:Lqdz;

    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Lqdz;->j:Lqdz;

    .line 12
    .line 13
    if-eq p0, v0, :cond_0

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

.method private final u(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 2
    .line 3
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 4
    .line 5
    iput-boolean p1, p0, Lqmh;->c:Z

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqlo;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final B(Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->g(Landroid/view/MotionEvent;)V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method

.method public a(Landroid/view/MotionEvent;I)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lqml;->d(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Lqwg;
    .locals 9

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->i:Lbmv;

    .line 2
    .line 3
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqwg;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->o:Landroid/content/Context;

    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 14
    .line 15
    move-object v2, v0

    .line 16
    new-instance v0, Lqwg;

    .line 17
    .line 18
    move-object v3, v2

    .line 19
    invoke-interface {v3}, Lqml;->k()Lqhw;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-interface {v3}, Lqml;->i()Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    iget v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->f:I

    .line 28
    .line 29
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->k:Lucg;

    .line 30
    .line 31
    move-object v6, v3

    .line 32
    move v3, v4

    .line 33
    invoke-interface {v6}, Lqml;->l()Lqxf;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    move-object v7, v6

    .line 38
    invoke-interface {v7}, Lqml;->dB()Lmrd;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    invoke-interface {v7}, Lqml;->f()Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v7

    .line 46
    new-instance v8, Lqlk;

    .line 47
    .line 48
    invoke-direct {v8, p0}, Lqlk;-><init>(Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;)V

    .line 49
    .line 50
    .line 51
    invoke-direct/range {v0 .. v8}, Lqwg;-><init>(Landroid/content/Context;Lqhw;ILqxf;Lucg;Lmrd;Landroid/view/View;Lqxg;)V

    .line 52
    .line 53
    .line 54
    :cond_0
    return-object v0
.end method

.method public final close()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->g:Z

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 8
    .line 9
    invoke-virtual {p0}, Lqmd;->close()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public d()V
    .locals 4

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x1

    .line 14
    const/4 v2, 0x0

    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->j:Landroid/view/inputmethod/EditorInfo;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    sget-object v3, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b:Lxaf;

    .line 22
    .line 23
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v3, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    move v0, v1

    .line 34
    :goto_0
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->u(Z)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 38
    .line 39
    invoke-virtual {p0}, Lqmd;->m()V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lqmd;->c:Lqzm;

    .line 43
    .line 44
    const v3, 0x7f14096a

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v3, v2}, Lcgm;->x(IZ)Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-eqz v3, :cond_2

    .line 52
    .line 53
    sget-object v3, Lqlr;->a:Lomh;

    .line 54
    .line 55
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    check-cast v3, Ljava/lang/Boolean;

    .line 60
    .line 61
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    if-eqz v3, :cond_2

    .line 66
    .line 67
    move v3, v1

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    move v3, v2

    .line 70
    :goto_1
    iput-boolean v3, p0, Lqmd;->k:Z

    .line 71
    .line 72
    const v3, 0x7f140969

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0, v3, v2}, Lcgm;->x(IZ)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    sget-object v0, Lqlr;->a:Lomh;

    .line 82
    .line 83
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Ljava/lang/Boolean;

    .line 88
    .line 89
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    if-nez v0, :cond_4

    .line 94
    .line 95
    :cond_3
    move v1, v2

    .line 96
    :cond_4
    iput-boolean v1, p0, Lqmd;->l:Z

    .line 97
    .line 98
    return-void
.end method

.method public f()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->u(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public g(Landroid/view/MotionEvent;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "BasicMotionEventHandler.handle"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b()Lmrd;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-interface {v2}, Lmrd;->v()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_16

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_16

    .line 25
    .line 26
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b()Lmrd;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-interface {v2}, Lmrd;->w()Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    const/16 v3, 0xa

    .line 35
    .line 36
    const/16 v4, 0x9

    .line 37
    .line 38
    const/4 v5, 0x7

    .line 39
    const/4 v6, 0x0

    .line 40
    const/4 v7, 0x1

    .line 41
    if-eqz v2, :cond_11

    .line 42
    .line 43
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 44
    .line 45
    if-eqz v2, :cond_0

    .line 46
    .line 47
    iget-boolean v2, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->U:Z

    .line 48
    .line 49
    if-nez v2, :cond_16

    .line 50
    .line 51
    :cond_0
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    const/4 v8, 0x0

    .line 56
    if-eq v2, v5, :cond_c

    .line 57
    .line 58
    if-eq v2, v4, :cond_9

    .line 59
    .line 60
    if-ne v2, v3, :cond_16

    .line 61
    .line 62
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getX()F

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getY()F

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    iget-boolean v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->g:Z

    .line 71
    .line 72
    if-nez v4, :cond_2

    .line 73
    .line 74
    cmpl-float v4, v2, v6

    .line 75
    .line 76
    if-ltz v4, :cond_1

    .line 77
    .line 78
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 79
    .line 80
    if-eqz v4, :cond_1

    .line 81
    .line 82
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWidth()I

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    int-to-float v4, v4

    .line 87
    cmpg-float v2, v2, v4

    .line 88
    .line 89
    if-gez v2, :cond_1

    .line 90
    .line 91
    cmpl-float v2, v3, v6

    .line 92
    .line 93
    if-ltz v2, :cond_1

    .line 94
    .line 95
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 96
    .line 97
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getHeight()I

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    int-to-float v2, v2

    .line 102
    cmpg-float v2, v3, v2

    .line 103
    .line 104
    if-ltz v2, :cond_2

    .line 105
    .line 106
    :cond_1
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 107
    .line 108
    invoke-virtual {v1}, Lqmd;->g()V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_2

    .line 112
    .line 113
    :cond_2
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 114
    .line 115
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    invoke-virtual {v1, v3}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    iget-object v5, v2, Lqmd;->o:Lqmh;

    .line 124
    .line 125
    invoke-virtual {v5, v4}, Lqmh;->a(I)Lqmf;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    if-eqz v9, :cond_8

    .line 130
    .line 131
    invoke-virtual {v9, v1, v3}, Lqmf;->Q(Landroid/view/MotionEvent;I)Z

    .line 132
    .line 133
    .line 134
    move-result v4

    .line 135
    if-eqz v4, :cond_7

    .line 136
    .line 137
    const-string v4, "TouchActionBundle.handleHoverUp"

    .line 138
    .line 139
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 140
    .line 141
    .line 142
    :try_start_1
    invoke-virtual {v9, v1}, Lqmf;->x(Landroid/view/MotionEvent;)V

    .line 143
    .line 144
    .line 145
    iget v4, v9, Lqmf;->b:I

    .line 146
    .line 147
    invoke-virtual {v1, v4}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    if-ltz v4, :cond_6

    .line 152
    .line 153
    invoke-virtual {v1, v4}, Landroid/view/MotionEvent;->getX(I)F

    .line 154
    .line 155
    .line 156
    move-result v5

    .line 157
    iput v5, v9, Lqmf;->e:F

    .line 158
    .line 159
    invoke-virtual {v1, v4}, Landroid/view/MotionEvent;->getY(I)F

    .line 160
    .line 161
    .line 162
    move-result v5

    .line 163
    iput v5, v9, Lqmf;->f:F

    .line 164
    .line 165
    invoke-virtual {v1, v4}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 166
    .line 167
    .line 168
    move-result v5

    .line 169
    iput v5, v9, Lqmf;->g:F

    .line 170
    .line 171
    invoke-virtual {v9}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 172
    .line 173
    .line 174
    move-result-object v5

    .line 175
    if-eqz v5, :cond_6

    .line 176
    .line 177
    invoke-virtual {v9, v1, v5, v4, v3}, Lqmf;->I(Landroid/view/MotionEvent;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;II)Z

    .line 178
    .line 179
    .line 180
    move-result v5

    .line 181
    if-nez v5, :cond_6

    .line 182
    .line 183
    invoke-virtual {v9}, Lqmf;->j()Lqdz;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    if-ne v4, v3, :cond_3

    .line 188
    .line 189
    iget v3, v9, Lqmf;->e:F

    .line 190
    .line 191
    iget v4, v9, Lqmf;->f:F

    .line 192
    .line 193
    invoke-virtual {v9, v3, v4, v5}, Lqmf;->i(FFLqdz;)Lqdz;

    .line 194
    .line 195
    .line 196
    move-result-object v5

    .line 197
    :cond_3
    invoke-static {v5}, Lqmf;->M(Lqdz;)Z

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    if-eqz v3, :cond_5

    .line 202
    .line 203
    invoke-virtual {v9, v5}, Lqmf;->k(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 204
    .line 205
    .line 206
    move-result-object v10

    .line 207
    if-eqz v10, :cond_4

    .line 208
    .line 209
    iget-object v3, v10, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 210
    .line 211
    sget-object v4, Lqdz;->a:Lqdz;

    .line 212
    .line 213
    if-ne v3, v4, :cond_4

    .line 214
    .line 215
    iget-boolean v3, v9, Lqmf;->l:Z

    .line 216
    .line 217
    if-nez v3, :cond_4

    .line 218
    .line 219
    move v15, v8

    .line 220
    goto :goto_0

    .line 221
    :cond_4
    move v15, v7

    .line 222
    :goto_0
    invoke-virtual {v9}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 223
    .line 224
    .line 225
    move-result-object v11

    .line 226
    invoke-virtual {v9}, Lqmf;->g()J

    .line 227
    .line 228
    .line 229
    move-result-wide v12

    .line 230
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 231
    .line 232
    .line 233
    move-result-wide v16

    .line 234
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 235
    .line 236
    .line 237
    move-result v18

    .line 238
    const/4 v14, 0x0

    .line 239
    invoke-virtual/range {v9 .. v18}, Lqmf;->w(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZJI)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v9}, Lqmf;->h()Lmrd;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    invoke-interface {v3}, Lmrd;->w()Z

    .line 247
    .line 248
    .line 249
    move-result v3

    .line 250
    if-eqz v3, :cond_5

    .line 251
    .line 252
    iget-object v3, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 253
    .line 254
    if-eqz v3, :cond_5

    .line 255
    .line 256
    invoke-virtual {v3, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setClickable(Z)V

    .line 257
    .line 258
    .line 259
    iget-object v3, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 260
    .line 261
    invoke-virtual {v3, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLongClickable(Z)V

    .line 262
    .line 263
    .line 264
    :cond_5
    const/4 v3, 0x0

    .line 265
    iput-object v3, v9, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 266
    .line 267
    iput-boolean v8, v9, Lqmf;->p:Z

    .line 268
    .line 269
    iput-boolean v8, v9, Lqmf;->q:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 270
    .line 271
    :cond_6
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 272
    .line 273
    .line 274
    goto :goto_1

    .line 275
    :catchall_0
    move-exception v0

    .line 276
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 277
    .line 278
    .line 279
    throw v0

    .line 280
    :cond_7
    :goto_1
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 281
    .line 282
    .line 283
    move-result-wide v3

    .line 284
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 285
    .line 286
    .line 287
    move-result v1

    .line 288
    invoke-virtual {v9, v3, v4, v1}, Lqmf;->C(JI)V

    .line 289
    .line 290
    .line 291
    :cond_8
    iget-object v1, v2, Lqmd;->o:Lqmh;

    .line 292
    .line 293
    invoke-virtual {v1}, Lqmh;->d()V

    .line 294
    .line 295
    .line 296
    :goto_2
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 297
    .line 298
    invoke-virtual {v1}, Lqmd;->p()Z

    .line 299
    .line 300
    .line 301
    move-result v1

    .line 302
    if-nez v1, :cond_17

    .line 303
    .line 304
    iput-boolean v8, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 305
    .line 306
    goto/16 :goto_6

    .line 307
    .line 308
    :cond_9
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 309
    .line 310
    iget-object v0, v0, Lqmd;->o:Lqmh;

    .line 311
    .line 312
    invoke-virtual {v0}, Lqmh;->d()V

    .line 313
    .line 314
    .line 315
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 316
    .line 317
    .line 318
    move-result v2

    .line 319
    invoke-virtual {v0, v1, v2}, Lqmh;->b(Landroid/view/MotionEvent;I)Lqmf;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    const-string v3, "TouchActionBundle.handleHoverDown"

    .line 324
    .line 325
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 326
    .line 327
    .line 328
    :try_start_3
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    iput v3, v0, Lqmf;->e:F

    .line 333
    .line 334
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 335
    .line 336
    .line 337
    move-result v3

    .line 338
    iput v3, v0, Lqmf;->f:F

    .line 339
    .line 340
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 341
    .line 342
    .line 343
    move-result v3

    .line 344
    iput v3, v0, Lqmf;->g:F

    .line 345
    .line 346
    invoke-virtual {v0, v1, v2}, Lqmf;->H(Landroid/view/MotionEvent;I)V

    .line 347
    .line 348
    .line 349
    iget-object v1, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 350
    .line 351
    if-eqz v1, :cond_a

    .line 352
    .line 353
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->k()V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v0}, Lqmf;->h()Lmrd;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 361
    .line 362
    invoke-interface {v1, v2}, Lmrd;->l(Landroid/view/View;)V

    .line 363
    .line 364
    .line 365
    :cond_a
    invoke-virtual {v0}, Lqmf;->m()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 366
    .line 367
    .line 368
    move-result-object v1

    .line 369
    if-eqz v1, :cond_b

    .line 370
    .line 371
    invoke-static {v1}, Lqmf;->P(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    if-eqz v2, :cond_b

    .line 376
    .line 377
    iget-object v0, v0, Lqmf;->s:Lqmg;

    .line 378
    .line 379
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    invoke-interface {v0, v1}, Lqmg;->k(Lqey;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 384
    .line 385
    .line 386
    :cond_b
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 387
    .line 388
    .line 389
    goto/16 :goto_6

    .line 390
    .line 391
    :catchall_1
    move-exception v0

    .line 392
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 393
    .line 394
    .line 395
    throw v0

    .line 396
    :cond_c
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 397
    .line 398
    iget-object v0, v0, Lqmd;->o:Lqmh;

    .line 399
    .line 400
    iget-object v0, v0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 401
    .line 402
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 407
    .line 408
    .line 409
    move-result v2

    .line 410
    if-eqz v2, :cond_17

    .line 411
    .line 412
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v2

    .line 416
    move-object v9, v2

    .line 417
    check-cast v9, Lqmf;

    .line 418
    .line 419
    const-string v2, "TouchActionBundle.handleHoverMove"

    .line 420
    .line 421
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 422
    .line 423
    .line 424
    :try_start_5
    invoke-virtual {v9, v1}, Lqmf;->x(Landroid/view/MotionEvent;)V

    .line 425
    .line 426
    .line 427
    iget v2, v9, Lqmf;->b:I

    .line 428
    .line 429
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 430
    .line 431
    .line 432
    move-result v2

    .line 433
    if-ltz v2, :cond_10

    .line 434
    .line 435
    iget-object v3, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 436
    .line 437
    invoke-virtual {v9, v1, v2}, Lqmf;->v(Landroid/view/MotionEvent;I)V

    .line 438
    .line 439
    .line 440
    invoke-virtual {v9}, Lqmf;->O()Z

    .line 441
    .line 442
    .line 443
    move-result v4

    .line 444
    if-eqz v4, :cond_10

    .line 445
    .line 446
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 447
    .line 448
    .line 449
    move-result v4

    .line 450
    iput v4, v9, Lqmf;->e:F

    .line 451
    .line 452
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 453
    .line 454
    .line 455
    move-result v4

    .line 456
    iput v4, v9, Lqmf;->f:F

    .line 457
    .line 458
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getPressure(I)F

    .line 459
    .line 460
    .line 461
    move-result v4

    .line 462
    iput v4, v9, Lqmf;->g:F

    .line 463
    .line 464
    iget-object v4, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 465
    .line 466
    if-ne v4, v3, :cond_d

    .line 467
    .line 468
    iget-object v4, v9, Lqmf;->r:Lqwg;

    .line 469
    .line 470
    if-eqz v4, :cond_d

    .line 471
    .line 472
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 473
    .line 474
    .line 475
    move-result v5

    .line 476
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 477
    .line 478
    .line 479
    move-result v6

    .line 480
    invoke-virtual {v4, v5, v6, v8}, Lqwg;->c(FFZ)Z

    .line 481
    .line 482
    .line 483
    move-result v4

    .line 484
    if-nez v4, :cond_10

    .line 485
    .line 486
    :cond_d
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 487
    .line 488
    .line 489
    move-result v4

    .line 490
    float-to-int v4, v4

    .line 491
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 492
    .line 493
    .line 494
    move-result v2

    .line 495
    float-to-int v2, v2

    .line 496
    invoke-virtual {v9}, Lqmf;->j()Lqdz;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    int-to-float v2, v2

    .line 501
    int-to-float v4, v4

    .line 502
    invoke-virtual {v9, v4, v2, v5}, Lqmf;->i(FFLqdz;)Lqdz;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    invoke-virtual {v9, v2}, Lqmf;->k(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 507
    .line 508
    .line 509
    move-result-object v10

    .line 510
    invoke-static {v2}, Lqmf;->M(Lqdz;)Z

    .line 511
    .line 512
    .line 513
    move-result v2

    .line 514
    iget-object v4, v9, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 515
    .line 516
    invoke-static {v4}, Lqmf;->N(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 517
    .line 518
    .line 519
    move-result v4

    .line 520
    if-eq v2, v4, :cond_e

    .line 521
    .line 522
    iget-object v2, v9, Lqmf;->s:Lqmg;

    .line 523
    .line 524
    invoke-interface {v2}, Lqmg;->r()Z

    .line 525
    .line 526
    .line 527
    move-result v11

    .line 528
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 529
    .line 530
    .line 531
    move-result-wide v14

    .line 532
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 533
    .line 534
    .line 535
    move-result v16

    .line 536
    const/4 v12, 0x1

    .line 537
    const/4 v13, 0x0

    .line 538
    invoke-virtual/range {v9 .. v16}, Lqmf;->o(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;ZZZJI)V

    .line 539
    .line 540
    .line 541
    goto :goto_4

    .line 542
    :cond_e
    iget-object v2, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 543
    .line 544
    if-eqz v2, :cond_f

    .line 545
    .line 546
    if-eq v2, v3, :cond_f

    .line 547
    .line 548
    invoke-virtual {v9}, Lqmf;->h()Lmrd;

    .line 549
    .line 550
    .line 551
    move-result-object v2

    .line 552
    iget-object v3, v9, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 553
    .line 554
    invoke-interface {v2, v3}, Lmrd;->l(Landroid/view/View;)V

    .line 555
    .line 556
    .line 557
    :cond_f
    :goto_4
    iput-object v10, v9, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 558
    .line 559
    :cond_10
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 560
    .line 561
    .line 562
    goto/16 :goto_3

    .line 563
    .line 564
    :catchall_2
    move-exception v0

    .line 565
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 566
    .line 567
    .line 568
    throw v0

    .line 569
    :cond_11
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 570
    .line 571
    .line 572
    move-result v2

    .line 573
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getAction()I

    .line 574
    .line 575
    .line 576
    move-result v8

    .line 577
    if-eq v2, v5, :cond_15

    .line 578
    .line 579
    if-eq v2, v4, :cond_14

    .line 580
    .line 581
    if-ne v2, v3, :cond_16

    .line 582
    .line 583
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getX()F

    .line 584
    .line 585
    .line 586
    move-result v2

    .line 587
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getY()F

    .line 588
    .line 589
    .line 590
    move-result v3

    .line 591
    iget-boolean v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->g:Z

    .line 592
    .line 593
    if-nez v4, :cond_13

    .line 594
    .line 595
    cmpl-float v4, v2, v6

    .line 596
    .line 597
    if-ltz v4, :cond_12

    .line 598
    .line 599
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 600
    .line 601
    if-eqz v4, :cond_12

    .line 602
    .line 603
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWidth()I

    .line 604
    .line 605
    .line 606
    move-result v4

    .line 607
    int-to-float v4, v4

    .line 608
    cmpg-float v2, v2, v4

    .line 609
    .line 610
    if-gez v2, :cond_12

    .line 611
    .line 612
    cmpl-float v2, v3, v6

    .line 613
    .line 614
    if-ltz v2, :cond_12

    .line 615
    .line 616
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 617
    .line 618
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getHeight()I

    .line 619
    .line 620
    .line 621
    move-result v2

    .line 622
    int-to-float v2, v2

    .line 623
    cmpg-float v2, v3, v2

    .line 624
    .line 625
    if-ltz v2, :cond_13

    .line 626
    .line 627
    :cond_12
    and-int/lit8 v2, v8, -0xb

    .line 628
    .line 629
    or-int/lit8 v2, v2, 0x3

    .line 630
    .line 631
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->setAction(I)V

    .line 632
    .line 633
    .line 634
    goto :goto_5

    .line 635
    :cond_13
    and-int/lit8 v2, v8, -0xb

    .line 636
    .line 637
    or-int/2addr v2, v7

    .line 638
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->setAction(I)V

    .line 639
    .line 640
    .line 641
    :goto_5
    invoke-direct/range {p0 .. p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->m(Landroid/view/MotionEvent;)V

    .line 642
    .line 643
    .line 644
    invoke-virtual {v1, v8}, Landroid/view/MotionEvent;->setAction(I)V

    .line 645
    .line 646
    .line 647
    goto :goto_6

    .line 648
    :cond_14
    and-int/lit8 v2, v8, -0xa

    .line 649
    .line 650
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->setAction(I)V

    .line 651
    .line 652
    .line 653
    invoke-direct/range {p0 .. p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->m(Landroid/view/MotionEvent;)V

    .line 654
    .line 655
    .line 656
    invoke-virtual {v1, v8}, Landroid/view/MotionEvent;->setAction(I)V

    .line 657
    .line 658
    .line 659
    goto :goto_6

    .line 660
    :cond_15
    and-int/lit8 v2, v8, -0x8

    .line 661
    .line 662
    or-int/lit8 v2, v2, 0x2

    .line 663
    .line 664
    invoke-virtual {v1, v2}, Landroid/view/MotionEvent;->setAction(I)V

    .line 665
    .line 666
    .line 667
    invoke-direct/range {p0 .. p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->m(Landroid/view/MotionEvent;)V

    .line 668
    .line 669
    .line 670
    invoke-virtual {v1, v8}, Landroid/view/MotionEvent;->setAction(I)V

    .line 671
    .line 672
    .line 673
    goto :goto_6

    .line 674
    :cond_16
    invoke-direct/range {p0 .. p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->m(Landroid/view/MotionEvent;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 675
    .line 676
    .line 677
    :cond_17
    :goto_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 678
    .line 679
    .line 680
    return-void

    .line 681
    :catchall_3
    move-exception v0

    .line 682
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 683
    .line 684
    .line 685
    throw v0
.end method

.method public final gE(Landroid/view/inputmethod/EditorInfo;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->j:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    sget-object v0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->d:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x1

    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    sget-object v2, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b:Lxaf;

    .line 22
    .line 23
    iget-object p1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v2, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-nez p1, :cond_1

    .line 30
    .line 31
    :cond_0
    move v1, v0

    .line 32
    :cond_1
    invoke-direct {p0, v1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->u(Z)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final gF(Landroid/view/MotionEvent;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->b()Lmrd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Lmrd;->v()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    const/4 v1, 0x1

    .line 15
    invoke-virtual {p0, p1, v0, v1}, Lqlo;->e(Landroid/view/MotionEvent;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final gG(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    move p1, v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p1, 0x0

    .line 11
    :goto_0
    if-eqz p1, :cond_1

    .line 12
    .line 13
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 14
    .line 15
    :cond_1
    return p1
.end method

.method public h(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V
    .locals 0

    .line 1
    iget-object p8, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 2
    .line 3
    iget-boolean p10, p8, Lqlo;->l:Z

    .line 4
    .line 5
    if-eqz p10, :cond_0

    .line 6
    .line 7
    if-nez p7, :cond_3

    .line 8
    .line 9
    :cond_0
    invoke-static {p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->s(Lqdz;)Z

    .line 10
    .line 11
    .line 12
    move-result p7

    .line 13
    if-eqz p7, :cond_1

    .line 14
    .line 15
    iget-object p7, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 16
    .line 17
    invoke-interface {p7}, Lqml;->n()V

    .line 18
    .line 19
    .line 20
    :cond_1
    iget-object p7, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->p:Lqml;

    .line 21
    .line 22
    invoke-static {}, Lojj;->b()Lojj;

    .line 23
    .line 24
    .line 25
    move-result-object p10

    .line 26
    iput-wide p11, p10, Lojj;->j:J

    .line 27
    .line 28
    iput-object p2, p10, Lojj;->a:Lqdz;

    .line 29
    .line 30
    invoke-virtual {p10, p3}, Lojj;->o(Lqey;)V

    .line 31
    .line 32
    .line 33
    iput-object p4, p10, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 34
    .line 35
    iput-wide p5, p10, Lojj;->d:J

    .line 36
    .line 37
    invoke-virtual {p1}, Lqmf;->d()I

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    iput p2, p10, Lojj;->e:I

    .line 42
    .line 43
    invoke-virtual {p1}, Lqmf;->J()Z

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    iput-boolean p2, p10, Lojj;->f:Z

    .line 48
    .line 49
    iget p2, p1, Lqmf;->e:F

    .line 50
    .line 51
    iget p3, p1, Lqmf;->f:F

    .line 52
    .line 53
    invoke-virtual {p10, p2, p3}, Lojj;->q(FF)V

    .line 54
    .line 55
    .line 56
    iget p2, p1, Lqmf;->c:F

    .line 57
    .line 58
    iget p3, p1, Lqmf;->d:F

    .line 59
    .line 60
    invoke-virtual {p10, p2, p3}, Lojj;->n(FF)V

    .line 61
    .line 62
    .line 63
    iget p2, p1, Lqmf;->g:F

    .line 64
    .line 65
    iput p2, p10, Lojj;->q:F

    .line 66
    .line 67
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->z()I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    iput p0, p10, Lojj;->h:I

    .line 72
    .line 73
    iput p9, p10, Lojj;->k:I

    .line 74
    .line 75
    iget-object p0, p1, Lqmf;->w:Ljava/util/ArrayList;

    .line 76
    .line 77
    invoke-virtual {p10, p0}, Lojj;->p(Ljava/util/List;)V

    .line 78
    .line 79
    .line 80
    invoke-interface {p7}, Lqml;->j()Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 85
    .line 86
    iput-object p0, p10, Lojj;->s:Lqgi;

    .line 87
    .line 88
    const/4 p0, 0x1

    .line 89
    iget-boolean p1, p8, Lqlo;->h:Z

    .line 90
    .line 91
    if-eq p0, p1, :cond_2

    .line 92
    .line 93
    const/4 p0, 0x2

    .line 94
    goto :goto_0

    .line 95
    :cond_2
    const/4 p0, 0x3

    .line 96
    :goto_0
    iput p0, p10, Lojj;->w:I

    .line 97
    .line 98
    iput p13, p10, Lojj;->r:I

    .line 99
    .line 100
    invoke-interface {p7, p10}, Lqml;->o(Lojj;)V

    .line 101
    .line 102
    .line 103
    :cond_3
    return-void
.end method

.method public final i(Lqwg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->i:Lbmv;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lbmv;->b(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Lqwg;->close()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqlo;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public k(ZIIII)V
    .locals 0

    .line 1
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 2
    .line 3
    iget-object p2, p1, Lqmd;->o:Lqmh;

    .line 4
    .line 5
    iget-object p2, p2, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 6
    .line 7
    invoke-virtual {p2}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result p3

    .line 15
    if-eqz p3, :cond_0

    .line 16
    .line 17
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p3

    .line 21
    check-cast p3, Lqmf;

    .line 22
    .line 23
    invoke-virtual {p3}, Lqmf;->G()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p1, p1, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;->b()V

    .line 32
    .line 33
    .line 34
    :cond_1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 35
    .line 36
    invoke-virtual {p0}, Lqlo;->c()V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final l(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->g:Z

    .line 2
    .line 3
    return-void
.end method

.method public n()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->c:Z

    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 5
    .line 6
    invoke-virtual {v0}, Lqmd;->l()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 10
    .line 11
    invoke-virtual {p0}, Lqlo;->d()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->h:Lqmd;

    .line 8
    .line 9
    iget-object v1, v0, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 10
    .line 11
    if-eq p1, v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lqmd;->l()V

    .line 14
    .line 15
    .line 16
    iput-object p1, v0, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 17
    .line 18
    iget-object v0, v0, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;->a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    :goto_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->i:Lbmv;

    .line 26
    .line 27
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lqwg;

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0}, Lqwg;->close()V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 40
    .line 41
    iget-object v1, v0, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 42
    .line 43
    if-eq p1, v1, :cond_2

    .line 44
    .line 45
    invoke-virtual {v0}, Lqlo;->d()V

    .line 46
    .line 47
    .line 48
    iput-object p1, v0, Lqlo;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 49
    .line 50
    :cond_2
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 51
    .line 52
    .line 53
    :cond_3
    return-void
.end method

.method public final p()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;->f:Lqlo;

    .line 2
    .line 3
    iget-boolean p0, p0, Lqlo;->l:Z

    .line 4
    .line 5
    return p0
.end method
