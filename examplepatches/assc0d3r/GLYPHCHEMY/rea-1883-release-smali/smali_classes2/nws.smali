.class public final Lnws;
.super Lqxi;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lozf;

.field public final c:Lnss;

.field public final d:Lcdh;

.field public final e:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public f:Lorm;

.field public final g:Ljhu;

.field private final h:I

.field private final i:I

.field private final j:F

.field private final k:Lwrk;

.field private l:Lcom/google/android/material/button/MaterialButton;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/ui/EmojiKitchenShareConfirmationPopupView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnws;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Lnwr;Lnst;Ljhu;Lmrd;Lcdh;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p6}, Lqxi;-><init>(Landroid/content/Context;Lqxf;Lmrd;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lnws;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    iget-object p1, p4, Lnst;->a:Lozf;

    .line 13
    .line 14
    iput-object p1, p0, Lnws;->b:Lozf;

    .line 15
    .line 16
    iget-object p1, p4, Lnst;->b:Lnss;

    .line 17
    .line 18
    iput-object p1, p0, Lnws;->c:Lnss;

    .line 19
    .line 20
    iget p1, p3, Lnwr;->a:I

    .line 21
    .line 22
    iput p1, p0, Lnws;->h:I

    .line 23
    .line 24
    iget p1, p3, Lnwr;->b:I

    .line 25
    .line 26
    iput p1, p0, Lnws;->i:I

    .line 27
    .line 28
    iget p1, p3, Lnwr;->c:F

    .line 29
    .line 30
    iput p1, p0, Lnws;->j:F

    .line 31
    .line 32
    iget-object p1, p3, Lnwr;->d:Lwrk;

    .line 33
    .line 34
    iput-object p1, p0, Lnws;->k:Lwrk;

    .line 35
    .line 36
    iput-object p5, p0, Lnws;->g:Ljhu;

    .line 37
    .line 38
    iput-object p7, p0, Lnws;->d:Lcdh;

    .line 39
    .line 40
    return-void
.end method

.method public static c(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, p0, v1}, Lpxm;->d(Landroid/view/View;I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const p0, 0x7f140310

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final b(Landroid/view/View;)Landroid/view/View;
    .locals 14

    .line 1
    iget-object v0, p0, Lnws;->r:Lqxf;

    .line 2
    .line 3
    iget-object v1, p0, Lnws;->p:Landroid/content/Context;

    .line 4
    .line 5
    const v2, 0x7f0e00d4

    .line 6
    .line 7
    .line 8
    invoke-interface {v0, v1, v2}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget v2, p0, Lnws;->h:I

    .line 13
    .line 14
    iget v3, p0, Lnws;->i:I

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    invoke-virtual {v0, v2, v4, v3, v4}, Landroid/view/View;->setPadding(IIII)V

    .line 18
    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    invoke-virtual {v0, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 25
    .line 26
    .line 27
    new-instance v3, Lnwq;

    .line 28
    .line 29
    invoke-direct {v3, p0, v4}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 33
    .line 34
    .line 35
    const/4 v3, 0x2

    .line 36
    invoke-virtual {v0, v3}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 37
    .line 38
    .line 39
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 40
    .line 41
    const v6, 0x7f0b0699

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v6, v5}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    new-instance v7, Lfmp;

    .line 48
    .line 49
    const/4 v8, 0x7

    .line 50
    invoke-direct {v7, p0, v8}, Lfmp;-><init>(Lnws;I)V

    .line 51
    .line 52
    .line 53
    iput-object v7, p0, Lqxi;->v:Lqxg;

    .line 54
    .line 55
    const v7, 0x7f0b0272

    .line 56
    .line 57
    .line 58
    invoke-static {v0, v7}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v7

    .line 62
    check-cast v7, Landroid/widget/LinearLayout;

    .line 63
    .line 64
    new-instance v8, Lngg;

    .line 65
    .line 66
    invoke-direct {v8, v3}, Lngg;-><init>(I)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v7, v8}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v7, v3}, Landroid/widget/LinearLayout;->setImportantForAccessibility(I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v7, v6, v5}, Landroid/widget/LinearLayout;->setTag(ILjava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    const v5, 0x7f0b026d

    .line 79
    .line 80
    .line 81
    invoke-static {v0, v5}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    check-cast v5, Landroid/widget/LinearLayout;

    .line 86
    .line 87
    iget-object v6, p0, Lnws;->b:Lozf;

    .line 88
    .line 89
    iget-object v7, v6, Lozf;->x:Lwyx;

    .line 90
    .line 91
    invoke-virtual {v7}, Lwyx;->size()I

    .line 92
    .line 93
    .line 94
    move-result v8

    .line 95
    if-ge v8, v3, :cond_0

    .line 96
    .line 97
    iget-object v7, v6, Lozf;->j:Landroid/net/Uri;

    .line 98
    .line 99
    invoke-static {v7}, Lnsx;->g(Landroid/net/Uri;)Lwyx;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    :cond_0
    const v8, 0x7f0b026c

    .line 104
    .line 105
    .line 106
    invoke-static {v0, v8}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 107
    .line 108
    .line 109
    move-result-object v8

    .line 110
    check-cast v8, Lcom/google/android/material/button/MaterialButton;

    .line 111
    .line 112
    iput-object v8, p0, Lnws;->l:Lcom/google/android/material/button/MaterialButton;

    .line 113
    .line 114
    const/16 v9, 0x8

    .line 115
    .line 116
    invoke-virtual {v8, v9}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 117
    .line 118
    .line 119
    iget-object v10, p0, Lnws;->k:Lwrk;

    .line 120
    .line 121
    new-instance v11, Lorv;

    .line 122
    .line 123
    invoke-direct {v11}, Lorv;-><init>()V

    .line 124
    .line 125
    .line 126
    new-instance v12, Lnwe;

    .line 127
    .line 128
    const/4 v13, 0x0

    .line 129
    invoke-direct {v12, p0, v8, v9, v13}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v11, v12}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 133
    .line 134
    .line 135
    new-instance v8, Lmta;

    .line 136
    .line 137
    const/4 v12, 0x4

    .line 138
    invoke-direct {v8, v12}, Lmta;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v11, v8}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 142
    .line 143
    .line 144
    iget-object v8, p0, Lnws;->d:Lcdh;

    .line 145
    .line 146
    iput-object v8, v11, Lorv;->b:Lcdh;

    .line 147
    .line 148
    sget-object v8, Lnqi;->b:Lnqi;

    .line 149
    .line 150
    iput-object v8, v11, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 151
    .line 152
    invoke-virtual {v11}, Lorv;->a()Lorh;

    .line 153
    .line 154
    .line 155
    move-result-object v8

    .line 156
    check-cast v10, Lwrt;

    .line 157
    .line 158
    iget-object v10, v10, Lwrt;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast v10, Lorm;

    .line 161
    .line 162
    invoke-virtual {v10, v8}, Lorm;->E(Lorh;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v7}, Lwyx;->size()I

    .line 166
    .line 167
    .line 168
    move-result v8

    .line 169
    if-lt v8, v3, :cond_1

    .line 170
    .line 171
    invoke-virtual {v5, v4}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 172
    .line 173
    .line 174
    const v5, 0x7f0b035e

    .line 175
    .line 176
    .line 177
    invoke-static {v0, v5}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 178
    .line 179
    .line 180
    move-result-object v5

    .line 181
    check-cast v5, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 182
    .line 183
    const v8, 0x7f0b035f

    .line 184
    .line 185
    .line 186
    invoke-static {v0, v8}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 187
    .line 188
    .line 189
    move-result-object v8

    .line 190
    check-cast v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 191
    .line 192
    invoke-virtual {v7, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v4

    .line 196
    check-cast v4, Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {v7, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v7

    .line 202
    check-cast v7, Ljava/lang/String;

    .line 203
    .line 204
    invoke-static {}, Loip;->a()Loio;

    .line 205
    .line 206
    .line 207
    move-result-object v9

    .line 208
    invoke-virtual {v9, v4}, Loio;->d(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v9}, Loio;->a()Loip;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    invoke-virtual {v5, v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 216
    .line 217
    .line 218
    invoke-static {}, Loip;->a()Loio;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    invoke-virtual {v4, v7}, Loio;->d(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v4}, Loio;->a()Loip;

    .line 226
    .line 227
    .line 228
    move-result-object v4

    .line 229
    invoke-virtual {v8, v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 230
    .line 231
    .line 232
    new-instance v4, Ljxq;

    .line 233
    .line 234
    const/16 v7, 0x12

    .line 235
    .line 236
    invoke-direct {v4, p0, v5, v7, v13}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v5, v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v5, v2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setFocusable(Z)V

    .line 243
    .line 244
    .line 245
    new-instance v4, Ljxq;

    .line 246
    .line 247
    const/16 v5, 0x13

    .line 248
    .line 249
    invoke-direct {v4, p0, v8, v5, v13}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v8, v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v8, v2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setFocusable(Z)V

    .line 256
    .line 257
    .line 258
    goto :goto_0

    .line 259
    :cond_1
    invoke-virtual {v5, v9}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 260
    .line 261
    .line 262
    :goto_0
    const v2, 0x7f0b026e

    .line 263
    .line 264
    .line 265
    invoke-static {v0, v2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    check-cast v2, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 270
    .line 271
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 272
    .line 273
    .line 274
    move-result v4

    .line 275
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 276
    .line 277
    .line 278
    move-result p1

    .line 279
    invoke-static {v4, p1}, Ljava/lang/Math;->min(II)I

    .line 280
    .line 281
    .line 282
    move-result p1

    .line 283
    int-to-float p1, p1

    .line 284
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    const v4, 0x7f07014b

    .line 289
    .line 290
    .line 291
    invoke-virtual {v1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 296
    .line 297
    .line 298
    move-result-object v4

    .line 299
    if-eqz v4, :cond_2

    .line 300
    .line 301
    const v5, 0x3e99999a    # 0.3f

    .line 302
    .line 303
    .line 304
    mul-float/2addr p1, v5

    .line 305
    float-to-int p1, p1

    .line 306
    if-lez p1, :cond_2

    .line 307
    .line 308
    if-ge p1, v1, :cond_2

    .line 309
    .line 310
    iput p1, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 311
    .line 312
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 313
    .line 314
    .line 315
    :cond_2
    new-instance p1, Lhri;

    .line 316
    .line 317
    invoke-direct {p1, p0, v3}, Lhri;-><init>(Lnws;I)V

    .line 318
    .line 319
    .line 320
    invoke-static {v2, v6, p1}, Lppj;->s(Lnem;Lozf;Lnel;)V

    .line 321
    .line 322
    .line 323
    const p1, 0x7f0b0271

    .line 324
    .line 325
    .line 326
    invoke-static {v0, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 327
    .line 328
    .line 329
    move-result-object p1

    .line 330
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 331
    .line 332
    new-instance v1, Lnwq;

    .line 333
    .line 334
    invoke-direct {v1, p0, v3}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 335
    .line 336
    .line 337
    invoke-virtual {p1, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 338
    .line 339
    .line 340
    const p1, 0x7f0b0269

    .line 341
    .line 342
    .line 343
    invoke-static {v0, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 344
    .line 345
    .line 346
    move-result-object p1

    .line 347
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 348
    .line 349
    new-instance v1, Lnwq;

    .line 350
    .line 351
    const/4 v2, 0x3

    .line 352
    invoke-direct {v1, p0, v2}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {p1, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 356
    .line 357
    .line 358
    return-object v0
.end method

.method public final d(Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lnws;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnws;->l:Lcom/google/android/material/button/MaterialButton;

    .line 7
    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    const v1, 0x7f080458

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const v1, 0x7f080459

    .line 17
    .line 18
    .line 19
    :goto_0
    const/4 v2, 0x1

    .line 20
    if-eq v2, p1, :cond_1

    .line 21
    .line 22
    const p1, 0x7f140305

    .line 23
    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_1
    const p1, 0x7f140306

    .line 27
    .line 28
    .line 29
    :goto_1
    iget-object v2, p0, Lnws;->p:Landroid/content/Context;

    .line 30
    .line 31
    invoke-virtual {v2, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->o(Landroid/graphics/drawable/Drawable;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lnws;->l:Lcom/google/android/material/button/MaterialButton;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setText(I)V

    .line 41
    .line 42
    .line 43
    :cond_2
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lqxi;->e(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lnws;->u:Landroid/view/View;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    sget-object v0, Ljhx;->b:Ljhw;

    .line 9
    .line 10
    invoke-static {p1, v0}, Ljhx;->c(Landroid/view/View;Ljhw;)V

    .line 11
    .line 12
    .line 13
    iget-object p1, p0, Lnws;->s:Lmrd;

    .line 14
    .line 15
    iget-object v0, p0, Lnws;->u:Landroid/view/View;

    .line 16
    .line 17
    invoke-interface {p1, v0}, Lmrd;->l(Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p1, p0, Lnws;->k:Lwrk;

    .line 21
    .line 22
    check-cast p1, Lwrt;

    .line 23
    .line 24
    iget-object p1, p1, Lwrt;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p1, Lybk;

    .line 27
    .line 28
    invoke-virtual {p1}, Lybk;->isDone()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-virtual {p1, v0}, Lybk;->cancel(Z)Z

    .line 36
    .line 37
    .line 38
    :cond_1
    iget-object p1, p0, Lnws;->f:Lorm;

    .line 39
    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    invoke-static {p1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 43
    .line 44
    .line 45
    const/4 p1, 0x0

    .line 46
    iput-object p1, p0, Lnws;->f:Lorm;

    .line 47
    .line 48
    :cond_2
    return-void
.end method

.method protected final g(Landroid/view/View;Landroid/view/View;)V
    .locals 2

    .line 1
    iget v0, p0, Lnws;->j:F

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Landroid/view/View;->setScaleX(F)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/view/View;->setScaleY(F)V

    .line 7
    .line 8
    .line 9
    invoke-static {}, Lqyi;->v()Lqye;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, p2}, Lqye;->e(Landroid/view/View;)V

    .line 17
    .line 18
    .line 19
    const/16 v1, 0x266

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lqye;->w(I)V

    .line 22
    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {v0, v1}, Lqye;->K(I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lqye;->L(I)V

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-virtual {v0, v1}, Lqye;->p(Z)V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Lnws;->v:Lqxg;

    .line 36
    .line 37
    iput-object v1, v0, Lqye;->h:Lqxg;

    .line 38
    .line 39
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iget-object v1, p0, Lnws;->r:Lqxf;

    .line 44
    .line 45
    invoke-interface {v1, v0}, Lqxf;->v(Lqyi;)V

    .line 46
    .line 47
    .line 48
    iput-object p2, p0, Lnws;->u:Landroid/view/View;

    .line 49
    .line 50
    sget-object v0, Ljhx;->a:Ljhw;

    .line 51
    .line 52
    invoke-static {p2, v0}, Ljhx;->c(Landroid/view/View;Ljhw;)V

    .line 53
    .line 54
    .line 55
    new-instance p2, Lnle;

    .line 56
    .line 57
    const/16 v0, 0x13

    .line 58
    .line 59
    invoke-direct {p2, p0, p1, v0}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1, p2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 63
    .line 64
    .line 65
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    sget-boolean p0, Lmqs;->a:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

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
