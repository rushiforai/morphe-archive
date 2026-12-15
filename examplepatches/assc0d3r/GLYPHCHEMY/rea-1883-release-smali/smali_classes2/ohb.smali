.class final Lohb;
.super Ljz;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:I

.field private final c:I

.field private final d:Z

.field private final e:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/HorizontalSpacingItemDecoration"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lohb;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Logx;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lohb;->a:I

    .line 6
    .line 7
    iget v1, p1, Logx;->l:I

    .line 8
    .line 9
    if-eq v1, v0, :cond_0

    .line 10
    .line 11
    if-ltz v1, :cond_0

    .line 12
    .line 13
    move v0, v1

    .line 14
    :cond_0
    iput v0, p0, Lohb;->c:I

    .line 15
    .line 16
    iget-boolean v0, p1, Logx;->o:Z

    .line 17
    .line 18
    iput-boolean v0, p0, Lohb;->d:Z

    .line 19
    .line 20
    iget-boolean p1, p1, Logx;->m:Z

    .line 21
    .line 22
    iput-boolean p1, p0, Lohb;->e:Z

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 15

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    invoke-virtual/range {p4 .. p4}, Lkr;->a()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    const-string v3, "getItemOffsets"

    .line 8
    .line 9
    const-string v4, "com/google/android/libraries/inputmethod/emoji/picker/HorizontalSpacingItemDecoration"

    .line 10
    .line 11
    const-string v5, "HorizontalSpacingItemDecoration.java"

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    sget-object v0, Lohb;->b:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const/16 v2, 0x40

    .line 24
    .line 25
    invoke-interface {v0, v4, v3, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v2, "Item count is zero"

    .line 32
    .line 33
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1}, Landroid/graphics/Rect;->setEmpty()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :cond_0
    invoke-virtual/range {p2 .. p2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    check-cast v6, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 45
    .line 46
    iget v7, v6, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 47
    .line 48
    const/4 v8, -0x1

    .line 49
    if-eq v7, v8, :cond_e

    .line 50
    .line 51
    iget v7, v6, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 52
    .line 53
    const/4 v9, -0x2

    .line 54
    if-eq v7, v9, :cond_e

    .line 55
    .line 56
    move-object/from16 v7, p2

    .line 57
    .line 58
    move-object/from16 v9, p3

    .line 59
    .line 60
    invoke-virtual {v9, v7}, Landroid/support/v7/widget/RecyclerView;->ih(Landroid/view/View;)I

    .line 61
    .line 62
    .line 63
    move-result v10

    .line 64
    iget v11, p0, Lohb;->a:I

    .line 65
    .line 66
    if-ne v11, v8, :cond_1

    .line 67
    .line 68
    invoke-virtual {v9}, Landroid/view/View;->getWidth()I

    .line 69
    .line 70
    .line 71
    move-result v11

    .line 72
    invoke-virtual {v9}, Landroid/view/View;->getPaddingLeft()I

    .line 73
    .line 74
    .line 75
    move-result v12

    .line 76
    sub-int/2addr v11, v12

    .line 77
    invoke-virtual {v9}, Landroid/view/View;->getPaddingRight()I

    .line 78
    .line 79
    .line 80
    move-result v12

    .line 81
    sub-int/2addr v11, v12

    .line 82
    :cond_1
    iget v12, p0, Lohb;->c:I

    .line 83
    .line 84
    if-eq v12, v8, :cond_5

    .line 85
    .line 86
    mul-int v13, v12, v2

    .line 87
    .line 88
    if-le v13, v11, :cond_5

    .line 89
    .line 90
    iget-boolean v14, p0, Lohb;->e:Z

    .line 91
    .line 92
    if-nez v14, :cond_2

    .line 93
    .line 94
    move/from16 p4, v8

    .line 95
    .line 96
    move v11, v13

    .line 97
    goto :goto_1

    .line 98
    :cond_2
    if-lez v12, :cond_3

    .line 99
    .line 100
    if-lez v11, :cond_3

    .line 101
    .line 102
    int-to-double v13, v12

    .line 103
    move/from16 p4, v8

    .line 104
    .line 105
    int-to-double v8, v11

    .line 106
    div-double/2addr v8, v13

    .line 107
    const-wide/high16 v13, -0x4020000000000000L    # -0.5

    .line 108
    .line 109
    add-double/2addr v8, v13

    .line 110
    invoke-static {v8, v9}, Ljava/lang/Math;->floor(D)D

    .line 111
    .line 112
    .line 113
    move-result-wide v8

    .line 114
    double-to-int v8, v8

    .line 115
    if-lez v8, :cond_4

    .line 116
    .line 117
    int-to-float v9, v11

    .line 118
    int-to-float v8, v8

    .line 119
    const/high16 v11, 0x3f000000    # 0.5f

    .line 120
    .line 121
    add-float/2addr v8, v11

    .line 122
    div-float/2addr v9, v8

    .line 123
    invoke-static {v9}, Ljava/lang/Math;->round(F)I

    .line 124
    .line 125
    .line 126
    move-result v8

    .line 127
    invoke-static {v12, v8}, Ljava/lang/Math;->max(II)I

    .line 128
    .line 129
    .line 130
    move-result v12

    .line 131
    goto :goto_0

    .line 132
    :cond_3
    move/from16 p4, v8

    .line 133
    .line 134
    :cond_4
    :goto_0
    mul-int v11, v2, v12

    .line 135
    .line 136
    goto :goto_1

    .line 137
    :cond_5
    move/from16 p4, v8

    .line 138
    .line 139
    :goto_1
    iget v8, v6, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 140
    .line 141
    invoke-virtual {v7}, Landroid/view/View;->getPaddingLeft()I

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    add-int/2addr v8, v9

    .line 146
    invoke-virtual {v7}, Landroid/view/View;->getPaddingRight()I

    .line 147
    .line 148
    .line 149
    move-result v7

    .line 150
    add-int/2addr v8, v7

    .line 151
    iget v7, v6, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 152
    .line 153
    add-int/2addr v8, v7

    .line 154
    iget v6, v6, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 155
    .line 156
    add-int/2addr v8, v6

    .line 157
    mul-int/2addr v8, v2

    .line 158
    sub-int/2addr v11, v8

    .line 159
    const/4 v6, 0x0

    .line 160
    if-ltz v11, :cond_8

    .line 161
    .line 162
    div-int/2addr v11, v2

    .line 163
    div-int/lit8 v11, v11, 0x2

    .line 164
    .line 165
    if-nez v10, :cond_7

    .line 166
    .line 167
    iget-boolean v0, p0, Lohb;->d:Z

    .line 168
    .line 169
    if-nez v0, :cond_7

    .line 170
    .line 171
    invoke-virtual/range {p3 .. p3}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-nez v0, :cond_6

    .line 176
    .line 177
    move v0, v11

    .line 178
    move v11, v6

    .line 179
    goto :goto_2

    .line 180
    :cond_6
    move v0, v6

    .line 181
    goto :goto_2

    .line 182
    :cond_7
    move v0, v11

    .line 183
    :goto_2
    invoke-virtual {v1, v11, v6, v0, v6}, Landroid/graphics/Rect;->set(IIII)V

    .line 184
    .line 185
    .line 186
    goto :goto_5

    .line 187
    :cond_8
    sget-object v0, Lohb;->b:Lxhg;

    .line 188
    .line 189
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    check-cast v0, Lxhd;

    .line 194
    .line 195
    const/16 v7, 0x5f

    .line 196
    .line 197
    invoke-interface {v0, v4, v3, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    check-cast v0, Lxhd;

    .line 202
    .line 203
    const-string v3, "Child views will not fit in the view. Prepare the jankinator."

    .line 204
    .line 205
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    const/4 v0, 0x1

    .line 209
    if-gt v2, v0, :cond_9

    .line 210
    .line 211
    invoke-virtual {v1}, Landroid/graphics/Rect;->setEmpty()V

    .line 212
    .line 213
    .line 214
    goto :goto_5

    .line 215
    :cond_9
    add-int/lit8 v2, v2, -0x1

    .line 216
    .line 217
    int-to-double v3, v11

    .line 218
    int-to-double v7, v2

    .line 219
    div-double/2addr v3, v7

    .line 220
    const-wide/high16 v7, 0x4000000000000000L    # 2.0

    .line 221
    .line 222
    div-double/2addr v3, v7

    .line 223
    invoke-static {v3, v4}, Ljava/lang/Math;->floor(D)D

    .line 224
    .line 225
    .line 226
    move-result-wide v3

    .line 227
    double-to-int v0, v3

    .line 228
    if-nez v10, :cond_a

    .line 229
    .line 230
    invoke-virtual/range {p3 .. p3}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-nez v2, :cond_b

    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_a
    if-ne v10, v2, :cond_d

    .line 238
    .line 239
    invoke-virtual/range {p3 .. p3}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    if-nez v2, :cond_c

    .line 244
    .line 245
    :cond_b
    move v2, v6

    .line 246
    goto :goto_4

    .line 247
    :cond_c
    :goto_3
    move v2, v0

    .line 248
    move v0, v6

    .line 249
    goto :goto_4

    .line 250
    :cond_d
    move v2, v0

    .line 251
    :goto_4
    invoke-virtual {v1, v0, v6, v2, v6}, Landroid/graphics/Rect;->set(IIII)V

    .line 252
    .line 253
    .line 254
    goto :goto_5

    .line 255
    :cond_e
    sget-object v0, Lohb;->b:Lxhg;

    .line 256
    .line 257
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    check-cast v0, Lxhd;

    .line 262
    .line 263
    const/16 v2, 0x48

    .line 264
    .line 265
    invoke-interface {v0, v4, v3, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    check-cast v0, Lxhd;

    .line 270
    .line 271
    const-string v2, "Layout param width of child element cannot be MATCH_PARENT or WRAP_CONTENT"

    .line 272
    .line 273
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v1}, Landroid/graphics/Rect;->setEmpty()V

    .line 277
    .line 278
    .line 279
    :goto_5
    return-void
.end method
