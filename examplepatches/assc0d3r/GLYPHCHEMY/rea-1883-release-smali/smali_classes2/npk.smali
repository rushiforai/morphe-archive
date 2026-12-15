.class public final Lnpk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Landroid/view/View;

.field private final c:Lnpj;

.field private final d:Landroid/widget/TextView;

.field private e:Landroid/view/View;

.field private f:Ljava/lang/CharSequence;

.field private final g:Lqxf;

.field private final h:I

.field private final i:Landroid/graphics/Outline;

.field private final j:Landroid/graphics/Rect;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/composingtext/widget/ComposingView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnpk;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Outline;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Outline;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnpk;->i:Landroid/graphics/Outline;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lnpk;->j:Landroid/graphics/Rect;

    .line 17
    .line 18
    iput-object p2, p0, Lnpk;->g:Lqxf;

    .line 19
    .line 20
    const v0, 0x7f04009c

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-static {p1, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    iput v0, p0, Lnpk;->h:I

    .line 29
    .line 30
    const v0, 0x7f0e0076

    .line 31
    .line 32
    .line 33
    invoke-interface {p2, p1, v0}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    iput-object p2, p0, Lnpk;->a:Landroid/view/View;

    .line 38
    .line 39
    const v0, 0x7f0b01cd

    .line 40
    .line 41
    .line 42
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    check-cast p2, Landroid/widget/TextView;

    .line 47
    .line 48
    iput-object p2, p0, Lnpk;->d:Landroid/widget/TextView;

    .line 49
    .line 50
    new-instance p2, Lnpj;

    .line 51
    .line 52
    invoke-direct {p2, p0, p1}, Lnpj;-><init>(Lnpk;Landroid/content/Context;)V

    .line 53
    .line 54
    .line 55
    iput-object p2, p0, Lnpk;->c:Lnpj;

    .line 56
    .line 57
    const p0, 0x7f0b01cc

    .line 58
    .line 59
    .line 60
    invoke-virtual {p2, p0}, Lnpj;->setId(I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p2, v1}, Lnpj;->setEnabled(Z)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p2, v1}, Lnpj;->setClickable(Z)V

    .line 67
    .line 68
    .line 69
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lnpk;->b()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnpk;->g:Lqxf;

    .line 5
    .line 6
    iget-object p0, p0, Lnpk;->c:Lnpj;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-interface {v0, p0, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnpk;->c:Lnpj;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-virtual {v0, v1}, Lnpj;->setVisibility(I)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lnpk;->f:Ljava/lang/CharSequence;

    .line 9
    .line 10
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lnpk;->g:Lqxf;

    .line 2
    .line 3
    iget-object v1, p0, Lnpk;->c:Lnpj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    const/4 v3, 0x1

    .line 13
    invoke-interface {v0, v1, v2, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lnpk;->b:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const/16 v1, 0x7e

    .line 25
    .line 26
    const-string v2, "ComposingView.java"

    .line 27
    .line 28
    const-string v3, "com/google/android/libraries/inputmethod/composingtext/widget/ComposingView"

    .line 29
    .line 30
    const-string v4, "maybeReshow"

    .line 31
    .line 32
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lxhd;

    .line 37
    .line 38
    const-string v1, "Reshow composing view."

    .line 39
    .line 40
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lnpk;->f:Ljava/lang/CharSequence;

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Lnpk;->e(Ljava/lang/CharSequence;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnpk;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lnpk;->e:Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {p0}, Lnpk;->c()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final e(Ljava/lang/CharSequence;)V
    .locals 11

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lnpk;->b()V

    .line 8
    .line 9
    .line 10
    return-void

    .line 11
    :cond_0
    iput-object p1, p0, Lnpk;->f:Ljava/lang/CharSequence;

    .line 12
    .line 13
    iget-object v0, p0, Lnpk;->d:Landroid/widget/TextView;

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    instance-of v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    if-eqz v2, :cond_4

    .line 23
    .line 24
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 25
    .line 26
    iget v2, p0, Lnpk;->h:I

    .line 27
    .line 28
    iget-object v4, p0, Lnpk;->e:Landroid/view/View;

    .line 29
    .line 30
    iget-object v5, p0, Lnpk;->i:Landroid/graphics/Outline;

    .line 31
    .line 32
    iget-object v6, p0, Lnpk;->j:Landroid/graphics/Rect;

    .line 33
    .line 34
    if-gtz v2, :cond_3

    .line 35
    .line 36
    if-eqz v4, :cond_2

    .line 37
    .line 38
    move v7, v3

    .line 39
    move v8, v7

    .line 40
    move-object v2, v4

    .line 41
    :goto_0
    invoke-virtual {v2}, Landroid/view/View;->getClipToOutline()Z

    .line 42
    .line 43
    .line 44
    move-result v9

    .line 45
    if-eqz v9, :cond_1

    .line 46
    .line 47
    invoke-virtual {v2}, Landroid/view/View;->getOutlineProvider()Landroid/view/ViewOutlineProvider;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    if-eqz v9, :cond_1

    .line 52
    .line 53
    invoke-virtual {v5}, Landroid/graphics/Outline;->setEmpty()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v9, v2, v5}, Landroid/view/ViewOutlineProvider;->getOutline(Landroid/view/View;Landroid/graphics/Outline;)V

    .line 57
    .line 58
    .line 59
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/Outline;)F

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    const/4 v10, 0x0

    .line 64
    cmpl-float v10, v9, v10

    .line 65
    .line 66
    if-lez v10, :cond_1

    .line 67
    .line 68
    invoke-static {v5, v6}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Outline;Landroid/graphics/Rect;)Z

    .line 69
    .line 70
    .line 71
    move-result v10

    .line 72
    if-eqz v10, :cond_1

    .line 73
    .line 74
    iget v10, v6, Landroid/graphics/Rect;->top:I

    .line 75
    .line 76
    if-ne v7, v10, :cond_1

    .line 77
    .line 78
    invoke-virtual {v4}, Landroid/view/View;->getPaddingLeft()I

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    add-int/2addr v8, v2

    .line 83
    iget v2, v6, Landroid/graphics/Rect;->left:I

    .line 84
    .line 85
    int-to-float v2, v2

    .line 86
    add-float/2addr v2, v9

    .line 87
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    sub-int/2addr v2, v8

    .line 92
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 93
    .line 94
    .line 95
    move-result v2

    .line 96
    goto :goto_1

    .line 97
    :cond_1
    invoke-virtual {v2}, Landroid/view/View;->getLeft()I

    .line 98
    .line 99
    .line 100
    move-result v9

    .line 101
    add-int/2addr v8, v9

    .line 102
    invoke-virtual {v2}, Landroid/view/View;->getTop()I

    .line 103
    .line 104
    .line 105
    move-result v9

    .line 106
    add-int/2addr v7, v9

    .line 107
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    instance-of v9, v2, Landroid/view/View;

    .line 112
    .line 113
    if-eqz v9, :cond_2

    .line 114
    .line 115
    check-cast v2, Landroid/view/View;

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_2
    move v2, v3

    .line 119
    :cond_3
    :goto_1
    sget-object v4, Lnpe;->a:Lomh;

    .line 120
    .line 121
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    check-cast v4, Ljava/lang/Long;

    .line 126
    .line 127
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    iget v4, v1, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 136
    .line 137
    if-eq v4, v2, :cond_4

    .line 138
    .line 139
    iput v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 140
    .line 141
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 142
    .line 143
    .line 144
    :cond_4
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 145
    .line 146
    .line 147
    iget-object p1, p0, Lnpk;->a:Landroid/view/View;

    .line 148
    .line 149
    invoke-virtual {p1, v3, v3}, Landroid/view/View;->measure(II)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 153
    .line 154
    .line 155
    move-result v0

    .line 156
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    invoke-virtual {p1, v3, v3, v0, v1}, Landroid/view/View;->layout(IIII)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {p1}, Landroid/view/View;->invalidate()V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Lnpk;->c:Lnpj;

    .line 167
    .line 168
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    const v2, 0x7f0b01ce

    .line 177
    .line 178
    .line 179
    invoke-virtual {v0, v2, v1}, Lnpj;->setTag(ILjava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v0, v3}, Lnpj;->setVisibility(I)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0}, Lnpj;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    if-eqz v1, :cond_5

    .line 190
    .line 191
    invoke-virtual {v0}, Lnpj;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 196
    .line 197
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 198
    .line 199
    .line 200
    move-result v2

    .line 201
    if-ne v1, v2, :cond_5

    .line 202
    .line 203
    iget-object v1, p0, Lnpk;->e:Landroid/view/View;

    .line 204
    .line 205
    if-eqz v1, :cond_8

    .line 206
    .line 207
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    invoke-virtual {v0}, Lnpj;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    iget v2, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 216
    .line 217
    if-eq v1, v2, :cond_8

    .line 218
    .line 219
    :cond_5
    iget-object v1, p0, Lnpk;->e:Landroid/view/View;

    .line 220
    .line 221
    if-eqz v1, :cond_6

    .line 222
    .line 223
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 224
    .line 225
    .line 226
    move-result v3

    .line 227
    :cond_6
    if-nez v3, :cond_7

    .line 228
    .line 229
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 230
    .line 231
    .line 232
    move-result v3

    .line 233
    :cond_7
    new-instance v1, Landroid/widget/FrameLayout$LayoutParams;

    .line 234
    .line 235
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 236
    .line 237
    .line 238
    move-result p1

    .line 239
    invoke-direct {v1, v3, p1}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v0, v1}, Lnpj;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 243
    .line 244
    .line 245
    const/4 p1, 0x2

    .line 246
    invoke-virtual {v0, p1}, Lnpj;->setImportantForAccessibility(I)V

    .line 247
    .line 248
    .line 249
    :cond_8
    invoke-virtual {v0}, Lnpj;->invalidate()V

    .line 250
    .line 251
    .line 252
    iget-object p1, p0, Lnpk;->e:Landroid/view/View;

    .line 253
    .line 254
    if-eqz p1, :cond_a

    .line 255
    .line 256
    iget-object p1, p0, Lnpk;->g:Lqxf;

    .line 257
    .line 258
    invoke-static {}, Lqyi;->v()Lqye;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    invoke-virtual {v1, v0}, Lqye;->F(Landroid/view/View;)V

    .line 263
    .line 264
    .line 265
    iget-object p0, p0, Lnpk;->e:Landroid/view/View;

    .line 266
    .line 267
    invoke-virtual {v1, p0}, Lqye;->e(Landroid/view/View;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v1}, Lqye;->a()Lqye;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    const/4 v0, 0x1

    .line 275
    invoke-virtual {p0, v0}, Lqye;->j(Z)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {p0}, Lqye;->M()V

    .line 279
    .line 280
    .line 281
    invoke-virtual {p0, v0}, Lqye;->B(Z)V

    .line 282
    .line 283
    .line 284
    sget-object v0, Lobc;->c:Lomh;

    .line 285
    .line 286
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    check-cast v0, Ljava/lang/Boolean;

    .line 291
    .line 292
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 293
    .line 294
    .line 295
    move-result v0

    .line 296
    if-eqz v0, :cond_9

    .line 297
    .line 298
    sget-object v0, Lqyd;->a:Lqyd;

    .line 299
    .line 300
    goto :goto_2

    .line 301
    :cond_9
    sget-object v0, Lqyd;->c:Lqyd;

    .line 302
    .line 303
    :goto_2
    iput-object v0, p0, Lqye;->k:Lqyd;

    .line 304
    .line 305
    sget-object v0, Lqyf;->a:Lqyf;

    .line 306
    .line 307
    iput-object v0, p0, Lqye;->i:Lqyf;

    .line 308
    .line 309
    iput-object v0, p0, Lqye;->j:Lqyf;

    .line 310
    .line 311
    invoke-virtual {p0}, Lqye;->c()Lqyi;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-interface {p1, p0}, Lqxf;->v(Lqyi;)V

    .line 316
    .line 317
    .line 318
    :cond_a
    return-void
.end method
