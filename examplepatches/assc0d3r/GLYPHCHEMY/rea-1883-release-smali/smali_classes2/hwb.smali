.class public final Lhwb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lhvx;

.field public final c:Lmrd;

.field public d:Ljava/util/concurrent/ScheduledFuture;

.field public e:Landroid/view/View$OnLayoutChangeListener;

.field public f:Landroid/view/View;

.field public g:Landroid/widget/FrameLayout;

.field public h:Landroid/view/View;

.field public i:Z

.field public j:Ljava/lang/Boolean;

.field public k:Lrmc;

.field public l:Landroid/widget/TextView;

.field public m:Landroid/view/View;

.field public n:Ljava/lang/Runnable;

.field public o:Z

.field public final p:Z

.field public final q:Lhzh;

.field private final r:Lrco;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhwb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lhvx;Lhzh;Lmrd;Lrco;Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lhwb;->o:Z

    .line 6
    .line 7
    iput-object p1, p0, Lhwb;->b:Lhvx;

    .line 8
    .line 9
    iput-object p2, p0, Lhwb;->q:Lhzh;

    .line 10
    .line 11
    iput-object p3, p0, Lhwb;->c:Lmrd;

    .line 12
    .line 13
    iput-object p4, p0, Lhwb;->r:Lrco;

    .line 14
    .line 15
    iput-boolean p5, p0, Lhwb;->p:Z

    .line 16
    .line 17
    return-void
.end method

.method public static a()I
    .locals 1

    .line 1
    sget-object v0, Loum;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lez v0, :cond_0

    .line 14
    .line 15
    const v0, 0x7f140558

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const v0, 0x7f14055c

    .line 20
    .line 21
    .line 22
    :goto_0
    return v0
.end method

.method public static b()I
    .locals 1

    .line 1
    sget-object v0, Loum;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lez v0, :cond_0

    .line 14
    .line 15
    const v0, 0x7f14055f

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const v0, 0x7f14055d

    .line 20
    .line 21
    .line 22
    :goto_0
    return v0
.end method

.method public static c()I
    .locals 1

    .line 1
    sget-object v0, Loum;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lez v0, :cond_0

    .line 14
    .line 15
    const v0, 0x7f140560

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const v0, 0x7f14055e

    .line 20
    .line 21
    .line 22
    :goto_0
    return v0
.end method

.method static bridge synthetic l(Lhwb;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhwb;->e:Landroid/view/View$OnLayoutChangeListener;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final d(Landroid/content/Context;Landroid/view/View;II)V
    .locals 44

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v6, p2

    .line 6
    .line 7
    sget-object v2, Lnqi;->a:Lnqi;

    .line 8
    .line 9
    new-instance v3, Lhyj;

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    invoke-direct {v3, v0, v6, v4}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    const-wide/16 v7, 0x2

    .line 16
    .line 17
    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 18
    .line 19
    invoke-interface {v2, v3, v7, v8, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iput-object v2, v0, Lhwb;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 24
    .line 25
    const v2, 0x7f0b01d6

    .line 26
    .line 27
    .line 28
    invoke-virtual {v6, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Landroid/widget/TextView;

    .line 33
    .line 34
    const v3, 0x7f0b01d4

    .line 35
    .line 36
    .line 37
    invoke-virtual {v6, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Landroid/widget/ImageView;

    .line 42
    .line 43
    const/16 v5, 0x1f4

    .line 44
    .line 45
    const/high16 v7, 0x3f800000    # 1.0f

    .line 46
    .line 47
    const-string v8, "google-sans-text-medium"

    .line 48
    .line 49
    if-eqz v2, :cond_1

    .line 50
    .line 51
    invoke-virtual {v2}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 52
    .line 53
    .line 54
    move-result v9

    .line 55
    invoke-virtual {v2}, Landroid/widget/TextView;->getTextSize()F

    .line 56
    .line 57
    .line 58
    move-result v10

    .line 59
    invoke-virtual {v2}, Landroid/widget/TextView;->getTextScaleX()F

    .line 60
    .line 61
    .line 62
    move-result v11

    .line 63
    invoke-virtual {v2}, Landroid/widget/TextView;->getLineSpacingExtra()F

    .line 64
    .line 65
    .line 66
    move-result v12

    .line 67
    invoke-virtual {v2}, Landroid/widget/TextView;->getLineSpacingMultiplier()F

    .line 68
    .line 69
    .line 70
    move-result v13

    .line 71
    invoke-virtual {v2}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    if-eqz v2, :cond_0

    .line 76
    .line 77
    invoke-static {v2}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)I

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    if-eqz v2, :cond_0

    .line 86
    .line 87
    move-object/from16 v24, v2

    .line 88
    .line 89
    move/from16 v38, v5

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    move/from16 v38, v5

    .line 93
    .line 94
    move-object/from16 v24, v8

    .line 95
    .line 96
    :goto_0
    move/from16 v23, v9

    .line 97
    .line 98
    move/from16 v25, v10

    .line 99
    .line 100
    move/from16 v26, v11

    .line 101
    .line 102
    move/from16 v36, v12

    .line 103
    .line 104
    move/from16 v37, v13

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_1
    const/4 v10, 0x0

    .line 108
    const/4 v9, 0x0

    .line 109
    move/from16 v38, v5

    .line 110
    .line 111
    move/from16 v26, v7

    .line 112
    .line 113
    move/from16 v37, v26

    .line 114
    .line 115
    move-object/from16 v24, v8

    .line 116
    .line 117
    move/from16 v23, v9

    .line 118
    .line 119
    move/from16 v25, v10

    .line 120
    .line 121
    move/from16 v36, v25

    .line 122
    .line 123
    :goto_1
    const/4 v8, 0x0

    .line 124
    if-eqz v3, :cond_2

    .line 125
    .line 126
    invoke-virtual {v3}, Landroid/widget/ImageView;->getScaleX()F

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    invoke-virtual {v3}, Landroid/widget/ImageView;->getScaleY()F

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    invoke-virtual {v3}, Landroid/widget/ImageView;->getImageTintList()Landroid/content/res/ColorStateList;

    .line 135
    .line 136
    .line 137
    move-result-object v3

    .line 138
    move/from16 v20, v2

    .line 139
    .line 140
    move/from16 v19, v7

    .line 141
    .line 142
    goto :goto_2

    .line 143
    :cond_2
    move/from16 v19, v7

    .line 144
    .line 145
    move/from16 v20, v19

    .line 146
    .line 147
    move-object v3, v8

    .line 148
    :goto_2
    const v2, 0x7f0804a5

    .line 149
    .line 150
    .line 151
    if-eqz v3, :cond_3

    .line 152
    .line 153
    invoke-static {v1, v2}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    invoke-virtual {v2, v3}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    goto :goto_3

    .line 162
    :cond_3
    invoke-static {v1, v2}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    :goto_3
    move-object/from16 v16, v2

    .line 167
    .line 168
    const/high16 v2, -0x1000000

    .line 169
    .line 170
    invoke-static {v2}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    invoke-virtual {v2, v4}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    const v3, 0x7f080346

    .line 179
    .line 180
    .line 181
    invoke-static {v1, v3}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 182
    .line 183
    .line 184
    move-result-object v3

    .line 185
    invoke-virtual {v3, v2}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/graphics/BlendMode;

    .line 190
    .line 191
    .line 192
    move-result-object v3

    .line 193
    invoke-static {v2, v3}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/Icon;Landroid/graphics/BlendMode;)Landroid/graphics/drawable/Icon;

    .line 194
    .line 195
    .line 196
    move-result-object v21

    .line 197
    invoke-static {}, Lhwb;->a()I

    .line 198
    .line 199
    .line 200
    move-result v2

    .line 201
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v22

    .line 205
    sget-object v2, Loum;->c:Lomh;

    .line 206
    .line 207
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v2

    .line 211
    check-cast v2, Ljava/lang/Long;

    .line 212
    .line 213
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 214
    .line 215
    .line 216
    move-result v39

    .line 217
    const-string v2, ".item-ripple.no-background"

    .line 218
    .line 219
    invoke-static {v1, v2}, Lpjh;->bR(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    invoke-virtual {v2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 224
    .line 225
    .line 226
    move-result v35

    .line 227
    iget-object v2, v0, Lhwb;->q:Lhzh;

    .line 228
    .line 229
    iget-object v2, v2, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 230
    .line 231
    if-eqz v2, :cond_4

    .line 232
    .line 233
    iget-object v2, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 234
    .line 235
    move-object/from16 v42, v2

    .line 236
    .line 237
    goto :goto_4

    .line 238
    :cond_4
    move-object/from16 v42, v8

    .line 239
    .line 240
    :goto_4
    iget-object v5, v0, Lhwb;->b:Lhvx;

    .line 241
    .line 242
    new-instance v9, Landroid/util/Size;

    .line 243
    .line 244
    move/from16 v2, p3

    .line 245
    .line 246
    move/from16 v3, p4

    .line 247
    .line 248
    invoke-direct {v9, v2, v3}, Landroid/util/Size;-><init>(II)V

    .line 249
    .line 250
    .line 251
    new-instance v7, Lkmx;

    .line 252
    .line 253
    invoke-direct {v7, v0, v4}, Lkmx;-><init>(Ljava/lang/Object;I)V

    .line 254
    .line 255
    .line 256
    new-instance v3, Lhvy;

    .line 257
    .line 258
    invoke-direct {v3, v0}, Lhvy;-><init>(Lhwb;)V

    .line 259
    .line 260
    .line 261
    new-instance v4, Ldlu;

    .line 262
    .line 263
    const/16 v2, 0xe

    .line 264
    .line 265
    invoke-direct {v4, v0, v2}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 266
    .line 267
    .line 268
    const-string v0, "keyboardContext"

    .line 269
    .line 270
    invoke-static {v1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    const-string v0, "hostView"

    .line 274
    .line 275
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    invoke-static {v6}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/AttachedSurfaceControl;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    if-eqz v0, :cond_5

    .line 283
    .line 284
    invoke-static {v0}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/AttachedSurfaceControl;)Landroid/window/InputTransferToken;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    goto :goto_5

    .line 289
    :cond_5
    move-object v0, v8

    .line 290
    :goto_5
    if-nez v0, :cond_6

    .line 291
    .line 292
    sget-object v0, Lhvx;->a:Lxhg;

    .line 293
    .line 294
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    const/16 v1, 0x47

    .line 299
    .line 300
    const-string v2, "ConsentToggleRenderer.kt"

    .line 301
    .line 302
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/consent/ConsentToggleRenderer"

    .line 303
    .line 304
    const-string v4, "requestConsentToggleRemoteView"

    .line 305
    .line 306
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    check-cast v0, Lxhd;

    .line 311
    .line 312
    const-string v1, "rootSurfaceControl or inputTransferToken is null"

    .line 313
    .line 314
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    goto :goto_6

    .line 318
    :cond_6
    new-instance v15, Lhvw;

    .line 319
    .line 320
    move-object v2, v15

    .line 321
    invoke-direct/range {v2 .. v7}, Lhvw;-><init>(Lacxs;Lacxh;Lhvx;Landroid/view/View;Lacxw;)V

    .line 322
    .line 323
    .line 324
    new-instance v3, Lpjr;

    .line 325
    .line 326
    invoke-direct {v3}, Lpjq;-><init>()V

    .line 327
    .line 328
    .line 329
    :try_start_0
    invoke-virtual {v3}, Lpjq;->b()Landroid/os/IBinder;

    .line 330
    .line 331
    .line 332
    move-result-object v27
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 333
    invoke-static {v3, v8}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 334
    .line 335
    .line 336
    move-object v3, v9

    .line 337
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 338
    .line 339
    .line 340
    move-result v9

    .line 341
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 342
    .line 343
    .line 344
    move-result v10

    .line 345
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 346
    .line 347
    .line 348
    move-result v11

    .line 349
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 350
    .line 351
    .line 352
    move-result v12

    .line 353
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 354
    .line 355
    .line 356
    move-result v13

    .line 357
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 358
    .line 359
    .line 360
    move-result v14

    .line 361
    iget v3, v5, Lhvx;->c:I

    .line 362
    .line 363
    new-instance v8, Lrmg;

    .line 364
    .line 365
    const/16 v40, -0x1

    .line 366
    .line 367
    const/16 v41, -0x1

    .line 368
    .line 369
    const/4 v15, 0x3

    .line 370
    const/16 v17, 0x0

    .line 371
    .line 372
    const/16 v18, 0x0

    .line 373
    .line 374
    const/16 v28, 0x0

    .line 375
    .line 376
    const-string v29, "\u200b"

    .line 377
    .line 378
    const/16 v30, 0x0

    .line 379
    .line 380
    const/16 v31, 0x0

    .line 381
    .line 382
    const/16 v32, 0x0

    .line 383
    .line 384
    const/high16 v33, 0x3f800000    # 1.0f

    .line 385
    .line 386
    const/high16 v34, 0x3f800000    # 1.0f

    .line 387
    .line 388
    move/from16 v43, v3

    .line 389
    .line 390
    invoke-direct/range {v8 .. v43}, Lrmg;-><init>(IIIIIIILandroid/graphics/drawable/Icon;IIFFLandroid/graphics/drawable/Icon;Ljava/lang/String;ILjava/lang/String;FFLandroid/os/IBinder;Ljava/lang/String;Ljava/lang/CharSequence;Landroid/graphics/drawable/Icon;IIFFIFFIIIILjava/lang/String;I)V

    .line 391
    .line 392
    .line 393
    move-object v12, v8

    .line 394
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Landroid/view/Display;

    .line 395
    .line 396
    .line 397
    move-result-object v3

    .line 398
    invoke-virtual {v3}, Landroid/view/Display;->getDisplayId()I

    .line 399
    .line 400
    .line 401
    move-result v13

    .line 402
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 407
    .line 408
    .line 409
    move-result-object v14

    .line 410
    const-string v1, "getConfiguration(...)"

    .line 411
    .line 412
    invoke-static {v14, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 413
    .line 414
    .line 415
    const-string v1, "configuration"

    .line 416
    .line 417
    invoke-static {v14, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 421
    .line 422
    .line 423
    move-result-object v1

    .line 424
    new-instance v10, Lrly;

    .line 425
    .line 426
    move-object v11, v0

    .line 427
    move-object v15, v2

    .line 428
    invoke-direct/range {v10 .. v15}, Lrly;-><init>(Landroid/window/InputTransferToken;Lrmg;ILandroid/content/res/Configuration;Lrmf;)V

    .line 429
    .line 430
    .line 431
    const-string v0, "RenderConsentToggleNotification$Companion.notifyRenderConsentToggle->NotificationCenter.notify"

    .line 432
    .line 433
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    :try_start_1
    invoke-virtual {v1, v10}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 437
    .line 438
    .line 439
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 440
    .line 441
    .line 442
    :goto_6
    return-void

    .line 443
    :catchall_0
    move-exception v0

    .line 444
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 445
    .line 446
    .line 447
    throw v0

    .line 448
    :catchall_1
    move-exception v0

    .line 449
    move-object v1, v0

    .line 450
    :try_start_2
    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 451
    :catchall_2
    move-exception v0

    .line 452
    invoke-static {v3, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 453
    .line 454
    .line 455
    throw v0
.end method

.method public final e(Landroid/content/Context;Landroid/view/View;Landroid/widget/FrameLayout;)V
    .locals 2

    .line 1
    iput-object p2, p0, Lhwb;->f:Landroid/view/View;

    .line 2
    .line 3
    iput-object p3, p0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 4
    .line 5
    invoke-virtual {p3}, Landroid/widget/FrameLayout;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p3}, Landroid/widget/FrameLayout;->getHeight()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p3}, Landroid/widget/FrameLayout;->getWidth()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-virtual {p3}, Landroid/widget/FrameLayout;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result p3

    .line 25
    invoke-virtual {p0, p1, p2, v0, p3}, Lhwb;->d(Landroid/content/Context;Landroid/view/View;II)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    new-instance v0, Lhwa;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-direct {v0, p0, p1, p2, v1}, Lhwa;-><init>(Lhwb;Landroid/content/Context;Landroid/view/View;I)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lhwb;->e:Landroid/view/View$OnLayoutChangeListener;

    .line 36
    .line 37
    invoke-virtual {p3, v0}, Landroid/widget/FrameLayout;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 38
    .line 39
    .line 40
    :goto_0
    return-void
.end method

.method public final f(I)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lhwb;->m:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getVisibility()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    iget-object v1, p0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 21
    .line 22
    invoke-virtual {v1, p1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 23
    .line 24
    .line 25
    if-eq v0, p1, :cond_1

    .line 26
    .line 27
    iget-object p0, p0, Lhwb;->n:Ljava/lang/Runnable;

    .line 28
    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 32
    .line 33
    .line 34
    :cond_1
    return-void
.end method

.method public final g(ZI)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lhwb;->f(I)V

    .line 3
    .line 4
    .line 5
    iget-boolean v1, p0, Lhwb;->p:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    const v1, 0x7f14055b

    .line 10
    .line 11
    .line 12
    if-ne p2, v1, :cond_0

    .line 13
    .line 14
    move p1, v0

    .line 15
    move p2, v1

    .line 16
    :cond_0
    iget-object v1, p0, Lhwb;->m:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    if-eq v2, p1, :cond_1

    .line 22
    .line 23
    const/16 v0, 0x8

    .line 24
    .line 25
    :cond_1
    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 26
    .line 27
    .line 28
    :cond_2
    iget-object p0, p0, Lhwb;->l:Landroid/widget/TextView;

    .line 29
    .line 30
    if-eqz p0, :cond_3

    .line 31
    .line 32
    if-eqz p2, :cond_3

    .line 33
    .line 34
    invoke-virtual {p0, p2}, Landroid/widget/TextView;->setText(I)V

    .line 35
    .line 36
    .line 37
    :cond_3
    return-void
.end method

.method public final h()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lhwb;->q:Lhzh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhzh;->c()Lrco;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lrco;->u(Lrco;)Lrmc;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v1, v0, Lrmc;->a:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object v1, p0, Lhwb;->r:Lrco;

    .line 22
    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    invoke-static {v1}, Lrco;->u(Lrco;)Lrmc;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_1
    if-eqz v0, :cond_2

    .line 30
    .line 31
    iget-object v0, v0, Lrmc;->a:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    :cond_2
    invoke-virtual {p0}, Lhwb;->i()Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-nez p0, :cond_3

    .line 44
    .line 45
    const/4 p0, 0x0

    .line 46
    goto :goto_0

    .line 47
    :cond_3
    const/4 p0, 0x1

    .line 48
    :goto_0
    return p0
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhwb;->q:Lhzh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhzh;->c()Lrco;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lrco;->h:Lwyx;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final j()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhwb;->q:Lhzh;

    .line 2
    .line 3
    iget-object p0, p0, Lhzh;->l:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, ""

    .line 11
    .line 12
    :goto_0
    invoke-static {p0}, Lrme;->a(Ljava/lang/String;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final k(Landroid/content/Context;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhwb;->j:Ljava/lang/Boolean;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lrme;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method
