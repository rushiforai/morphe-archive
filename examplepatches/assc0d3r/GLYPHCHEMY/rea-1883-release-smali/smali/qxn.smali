.class public final Lqxn;
.super Landroid/widget/FrameLayout;
.source "PG"


# instance fields
.field final synthetic a:Lqxo;


# direct methods
.method public constructor <init>(Lqxo;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqxn;->a:Lqxo;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    invoke-virtual {p0, p1}, Lqxn;->setChildrenDrawingOrderEnabled(Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_3

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    new-instance v3, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object v4, p0, Lqxn;->a:Lqxo;

    .line 22
    .line 23
    iget-object v5, v4, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 24
    .line 25
    invoke-virtual {v5}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v6

    .line 33
    if-eqz v6, :cond_2

    .line 34
    .line 35
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    check-cast v6, Landroid/view/View;

    .line 40
    .line 41
    invoke-virtual {v4, v6}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    if-eqz v7, :cond_1

    .line 46
    .line 47
    iget-object v7, v7, Lqyi;->y:Lqxh;

    .line 48
    .line 49
    if-eqz v7, :cond_1

    .line 50
    .line 51
    new-instance v8, Landroid/graphics/Rect;

    .line 52
    .line 53
    invoke-direct {v8}, Landroid/graphics/Rect;-><init>()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v6, v8}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 57
    .line 58
    .line 59
    iget v6, v8, Landroid/graphics/Rect;->left:I

    .line 60
    .line 61
    int-to-float v6, v6

    .line 62
    cmpg-float v6, v0, v6

    .line 63
    .line 64
    if-ltz v6, :cond_0

    .line 65
    .line 66
    iget v6, v8, Landroid/graphics/Rect;->right:I

    .line 67
    .line 68
    int-to-float v6, v6

    .line 69
    cmpl-float v6, v0, v6

    .line 70
    .line 71
    if-gtz v6, :cond_0

    .line 72
    .line 73
    iget v6, v8, Landroid/graphics/Rect;->bottom:I

    .line 74
    .line 75
    int-to-float v6, v6

    .line 76
    cmpl-float v6, v2, v6

    .line 77
    .line 78
    if-gtz v6, :cond_0

    .line 79
    .line 80
    iget v6, v8, Landroid/graphics/Rect;->top:I

    .line 81
    .line 82
    int-to-float v6, v6

    .line 83
    cmpg-float v6, v2, v6

    .line 84
    .line 85
    if-gez v6, :cond_1

    .line 86
    .line 87
    :cond_0
    invoke-interface {v3, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    :cond_1
    goto :goto_0

    .line 91
    :cond_2
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    move v2, v1

    .line 96
    :goto_1
    if-ge v2, v0, :cond_3

    .line 97
    .line 98
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    check-cast v4, Lqxh;

    .line 103
    .line 104
    invoke-interface {v4}, Lqxh;->a()V

    .line 105
    .line 106
    .line 107
    add-int/lit8 v2, v2, 0x1

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_3
    iget-object v0, p0, Lqxn;->a:Lqxo;

    .line 111
    .line 112
    invoke-virtual {v0}, Lqxo;->Y()V

    .line 113
    .line 114
    .line 115
    iget-object v2, v0, Lqxo;->j:Ljava/util/ArrayList;

    .line 116
    .line 117
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    add-int/lit8 v3, v3, -0x1

    .line 122
    .line 123
    :goto_2
    const/4 v4, 0x0

    .line 124
    if-ltz v3, :cond_5

    .line 125
    .line 126
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    check-cast v5, Landroid/view/View;

    .line 131
    .line 132
    instance-of v6, v5, Landroid/view/ViewGroup;

    .line 133
    .line 134
    if-eqz v6, :cond_4

    .line 135
    .line 136
    check-cast v5, Landroid/view/ViewGroup;

    .line 137
    .line 138
    invoke-virtual {v5, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    if-eqz v5, :cond_4

    .line 143
    .line 144
    invoke-virtual {v0, v5}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 145
    .line 146
    .line 147
    move-result-object v6

    .line 148
    if-eqz v6, :cond_4

    .line 149
    .line 150
    iget-boolean v6, v6, Lqyi;->K:Z

    .line 151
    .line 152
    if-nez v6, :cond_6

    .line 153
    .line 154
    :cond_4
    add-int/lit8 v3, v3, -0x1

    .line 155
    .line 156
    goto :goto_2

    .line 157
    :cond_5
    move-object v5, v4

    .line 158
    :cond_6
    const/4 v2, 0x1

    .line 159
    if-eqz v5, :cond_a

    .line 160
    .line 161
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 166
    .line 167
    .line 168
    move-result v6

    .line 169
    new-instance v7, Landroid/graphics/Rect;

    .line 170
    .line 171
    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v5, v7}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 175
    .line 176
    .line 177
    iget v8, v7, Landroid/graphics/Rect;->left:I

    .line 178
    .line 179
    int-to-float v8, v8

    .line 180
    cmpg-float v8, v3, v8

    .line 181
    .line 182
    if-ltz v8, :cond_7

    .line 183
    .line 184
    iget v8, v7, Landroid/graphics/Rect;->right:I

    .line 185
    .line 186
    int-to-float v8, v8

    .line 187
    cmpl-float v3, v3, v8

    .line 188
    .line 189
    if-gtz v3, :cond_7

    .line 190
    .line 191
    iget v3, v7, Landroid/graphics/Rect;->bottom:I

    .line 192
    .line 193
    int-to-float v3, v3

    .line 194
    cmpl-float v3, v6, v3

    .line 195
    .line 196
    if-gtz v3, :cond_7

    .line 197
    .line 198
    iget v3, v7, Landroid/graphics/Rect;->top:I

    .line 199
    .line 200
    int-to-float v3, v3

    .line 201
    cmpg-float v3, v6, v3

    .line 202
    .line 203
    if-ltz v3, :cond_7

    .line 204
    .line 205
    move v3, v1

    .line 206
    goto :goto_3

    .line 207
    :cond_7
    move v3, v2

    .line 208
    :goto_3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 209
    .line 210
    .line 211
    move-result v6

    .line 212
    if-nez v6, :cond_8

    .line 213
    .line 214
    iput-boolean v3, v0, Lqxo;->k:Z

    .line 215
    .line 216
    :cond_8
    if-eqz v3, :cond_a

    .line 217
    .line 218
    iget-boolean v3, v0, Lqxo;->k:Z

    .line 219
    .line 220
    if-eqz v3, :cond_a

    .line 221
    .line 222
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 223
    .line 224
    .line 225
    move-result p0

    .line 226
    if-ne p0, v2, :cond_9

    .line 227
    .line 228
    invoke-virtual {v0, v5, v4, v2}, Lqxa;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 229
    .line 230
    .line 231
    iput-boolean v1, v0, Lqxo;->k:Z

    .line 232
    .line 233
    :cond_9
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 234
    .line 235
    .line 236
    move-result p0

    .line 237
    const/4 p1, 0x3

    .line 238
    if-ne p0, p1, :cond_c

    .line 239
    .line 240
    iput-boolean v1, v0, Lqxo;->k:Z

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_a
    iget-object v1, v0, Lqxo;->i:Ljava/util/List;

    .line 244
    .line 245
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 250
    .line 251
    .line 252
    move-result v3

    .line 253
    if-eqz v3, :cond_b

    .line 254
    .line 255
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v3

    .line 259
    check-cast v3, Lkar;

    .line 260
    .line 261
    iget-object v4, v0, Lqxo;->g:Lqxn;

    .line 262
    .line 263
    invoke-virtual {v3, v4, p1}, Lkar;->e(Landroid/view/View;Landroid/view/MotionEvent;)Z

    .line 264
    .line 265
    .line 266
    move-result v3

    .line 267
    if-nez v3, :cond_c

    .line 268
    .line 269
    goto :goto_4

    .line 270
    :cond_b
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    .line 271
    .line 272
    .line 273
    move-result v2

    .line 274
    :cond_c
    :goto_5
    return v2
.end method

.method protected final getChildDrawingOrder(II)I
    .locals 2

    .line 1
    iget-object v0, p0, Lqxn;->a:Lqxo;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqxo;->Y()V

    .line 4
    .line 5
    .line 6
    iget-object v0, v0, Lqxo;->j:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-ne p1, v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {v0, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Landroid/view/View;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lqxn;->indexOfChild(Landroid/view/View;)I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    :cond_0
    return p2
.end method

.method public final onResolvePointerIcon(Landroid/view/MotionEvent;I)Landroid/view/PointerIcon;
    .locals 2

    .line 1
    iget-object v0, p0, Lqxn;->a:Lqxo;

    .line 2
    .line 3
    iget-object v0, v0, Lqxo;->i:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lkar;

    .line 20
    .line 21
    invoke-virtual {v1, p0, p1}, Lkar;->a(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/PointerIcon;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onResolvePointerIcon(Landroid/view/MotionEvent;I)Landroid/view/PointerIcon;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    :cond_1
    return-object v1
.end method
