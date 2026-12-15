.class public final Lrkg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrlh;


# instance fields
.field public a:Lacxw;

.field final synthetic b:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

.field private final c:Landroid/view/View;

.field private final d:Lmqm;

.field private final e:F

.field private final f:Z


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;Landroid/view/View;Lmqm;FZ)V
    .locals 1

    .line 1
    const-string v0, "view"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrkg;->b:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lrkg;->c:Landroid/view/View;

    .line 12
    .line 13
    iput-object p3, p0, Lrkg;->d:Lmqm;

    .line 14
    .line 15
    iput p4, p0, Lrkg;->e:F

    .line 16
    .line 17
    iput-boolean p5, p0, Lrkg;->f:Z

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()Lacxw;
    .locals 0

    .line 1
    iget-object p0, p0, Lrkg;->a:Lacxw;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string p0, "transformation"

    .line 6
    .line 7
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    :cond_0
    return-object p0
.end method

.method public final b()V
    .locals 14

    .line 1
    iget-object v0, p0, Lrkg;->b:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 2
    .line 3
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a:Lmqo;

    .line 4
    .line 5
    const-string v2, "<this>"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1}, Lmqo;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    new-instance v3, Lmqm;

    .line 17
    .line 18
    const-wide/16 v6, 0x0

    .line 19
    .line 20
    const/4 v8, 0x0

    .line 21
    const/4 v4, 0x0

    .line 22
    const/4 v5, 0x0

    .line 23
    invoke-direct/range {v3 .. v8}, Lmqm;-><init>(FFJF)V

    .line 24
    .line 25
    .line 26
    goto :goto_2

    .line 27
    :cond_0
    invoke-virtual {v1}, Lmqo;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const-string v3, "iterator(...)"

    .line 32
    .line 33
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const/4 v4, 0x1

    .line 37
    const-wide/high16 v5, -0x8000000000000000L

    .line 38
    .line 39
    move v9, v4

    .line 40
    move-wide v7, v5

    .line 41
    move v5, v9

    .line 42
    move v6, v5

    .line 43
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_2

    .line 48
    .line 49
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Lmqn;

    .line 54
    .line 55
    invoke-virtual {v4}, Lmqn;->iterator()Ljava/util/Iterator;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v10

    .line 66
    if-eqz v10, :cond_1

    .line 67
    .line 68
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v10

    .line 72
    check-cast v10, Lmqm;

    .line 73
    .line 74
    iget v11, v10, Lmqm;->a:F

    .line 75
    .line 76
    invoke-static {v5, v11}, Ljava/lang/Math;->max(FF)F

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    iget v11, v10, Lmqm;->b:F

    .line 81
    .line 82
    invoke-static {v6, v11}, Ljava/lang/Math;->max(FF)F

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    iget-wide v11, v10, Lmqm;->c:J

    .line 87
    .line 88
    invoke-static {v7, v8, v11, v12}, Ljava/lang/Math;->max(JJ)J

    .line 89
    .line 90
    .line 91
    move-result-wide v7

    .line 92
    iget v10, v10, Lmqm;->d:F

    .line 93
    .line 94
    invoke-static {v9, v10}, Ljava/lang/Math;->max(FF)F

    .line 95
    .line 96
    .line 97
    move-result v9

    .line 98
    goto :goto_1

    .line 99
    :cond_1
    goto :goto_0

    .line 100
    :cond_2
    new-instance v4, Lmqm;

    .line 101
    .line 102
    invoke-direct/range {v4 .. v9}, Lmqm;-><init>(FFJF)V

    .line 103
    .line 104
    .line 105
    move-object v3, v4

    .line 106
    :goto_2
    iget v1, v3, Lmqm;->a:F

    .line 107
    .line 108
    const/4 v4, 0x0

    .line 109
    cmpl-float v5, v1, v4

    .line 110
    .line 111
    const-string v6, "Check failed."

    .line 112
    .line 113
    if-ltz v5, :cond_9

    .line 114
    .line 115
    iget v3, v3, Lmqm;->b:F

    .line 116
    .line 117
    cmpl-float v4, v3, v4

    .line 118
    .line 119
    if-ltz v4, :cond_8

    .line 120
    .line 121
    iget-object v6, p0, Lrkg;->c:Landroid/view/View;

    .line 122
    .line 123
    invoke-static {v0, v6}, Lkwf;->P(Landroid/view/ViewGroup;Landroid/view/View;)Landroid/graphics/Rect;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    const/high16 v7, 0x3f800000    # 1.0f

    .line 128
    .line 129
    if-lez v4, :cond_3

    .line 130
    .line 131
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 132
    .line 133
    .line 134
    move-result v4

    .line 135
    int-to-float v4, v4

    .line 136
    div-float/2addr v4, v3

    .line 137
    iget v3, p0, Lrkg;->e:F

    .line 138
    .line 139
    mul-float/2addr v4, v3

    .line 140
    goto :goto_3

    .line 141
    :cond_3
    move v4, v7

    .line 142
    :goto_3
    if-lez v5, :cond_6

    .line 143
    .line 144
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    invoke-static {v6, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v6}, Landroid/view/View;->getPaddingStart()I

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 156
    .line 157
    .line 158
    move-result-object v5

    .line 159
    instance-of v8, v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 160
    .line 161
    const/4 v9, 0x0

    .line 162
    if-eqz v8, :cond_4

    .line 163
    .line 164
    check-cast v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 165
    .line 166
    invoke-virtual {v5}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    goto :goto_4

    .line 171
    :cond_4
    move v5, v9

    .line 172
    :goto_4
    add-int/2addr v2, v5

    .line 173
    invoke-virtual {v6}, Landroid/view/View;->getPaddingEnd()I

    .line 174
    .line 175
    .line 176
    move-result v5

    .line 177
    add-int/2addr v2, v5

    .line 178
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    instance-of v8, v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 183
    .line 184
    if-eqz v8, :cond_5

    .line 185
    .line 186
    check-cast v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 187
    .line 188
    invoke-virtual {v5}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginEnd()I

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    :cond_5
    add-int/2addr v2, v9

    .line 193
    sub-int/2addr v3, v2

    .line 194
    int-to-float v2, v3

    .line 195
    div-float/2addr v2, v1

    .line 196
    goto :goto_5

    .line 197
    :cond_6
    move v2, v7

    .line 198
    :goto_5
    invoke-static {v2, v4}, Ljava/lang/Math;->min(FF)F

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    iget-boolean v3, p0, Lrkg;->f:Z

    .line 203
    .line 204
    if-eqz v3, :cond_7

    .line 205
    .line 206
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 207
    .line 208
    .line 209
    move-result-object v3

    .line 210
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    const v4, 0x7f0500d5

    .line 215
    .line 216
    .line 217
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 218
    .line 219
    .line 220
    move-result v3

    .line 221
    if-eqz v3, :cond_7

    .line 222
    .line 223
    iget v3, v0, Landroid/graphics/Rect;->right:I

    .line 224
    .line 225
    invoke-static {v6}, Lkwf;->O(Landroid/view/View;)I

    .line 226
    .line 227
    .line 228
    move-result v4

    .line 229
    sub-int/2addr v3, v4

    .line 230
    mul-float/2addr v1, v2

    .line 231
    int-to-float v3, v3

    .line 232
    sub-float/2addr v3, v1

    .line 233
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    goto :goto_6

    .line 238
    :cond_7
    iget v1, v0, Landroid/graphics/Rect;->left:I

    .line 239
    .line 240
    invoke-static {v6}, Lkwf;->O(Landroid/view/View;)I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    add-int/2addr v1, v3

    .line 245
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    :goto_6
    new-instance v8, Lmqm;

    .line 250
    .line 251
    invoke-virtual {v1}, Ljava/lang/Number;->floatValue()F

    .line 252
    .line 253
    .line 254
    move-result v9

    .line 255
    iget v1, v0, Landroid/graphics/Rect;->top:I

    .line 256
    .line 257
    int-to-float v1, v1

    .line 258
    iget v3, p0, Lrkg;->e:F

    .line 259
    .line 260
    sub-float/2addr v7, v3

    .line 261
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    const/high16 v3, 0x40000000    # 2.0f

    .line 266
    .line 267
    div-float/2addr v7, v3

    .line 268
    int-to-float v0, v0

    .line 269
    mul-float/2addr v7, v0

    .line 270
    add-float v10, v1, v7

    .line 271
    .line 272
    const-wide/16 v11, 0x0

    .line 273
    .line 274
    const/4 v13, 0x0

    .line 275
    invoke-direct/range {v8 .. v13}, Lmqm;-><init>(FFJF)V

    .line 276
    .line 277
    .line 278
    iget-object v0, p0, Lrkg;->d:Lmqm;

    .line 279
    .line 280
    invoke-static {v8, v0}, Lppj;->n(Lmqm;Lmqm;)Lmqm;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    new-instance v1, Lrkf;

    .line 285
    .line 286
    invoke-direct {v1, v2, v0}, Lrkf;-><init>(FLmqm;)V

    .line 287
    .line 288
    .line 289
    iput-object v1, p0, Lrkg;->a:Lacxw;

    .line 290
    .line 291
    return-void

    .line 292
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 293
    .line 294
    invoke-direct {p0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    throw p0

    .line 298
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 299
    .line 300
    invoke-direct {p0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    throw p0
.end method
