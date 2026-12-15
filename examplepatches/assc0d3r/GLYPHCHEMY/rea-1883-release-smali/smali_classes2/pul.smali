.class final Lpul;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpud;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lpta;

.field private final b:[I

.field private final c:Landroid/graphics/Point;

.field private d:Landroid/graphics/Point;


# direct methods
.method public constructor <init>(Lpuh;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpul;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpul;->a:Lpta;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    new-array p1, p1, [I

    .line 13
    .line 14
    iput-object p1, p0, Lpul;->b:[I

    .line 15
    .line 16
    new-instance p1, Landroid/graphics/Point;

    .line 17
    .line 18
    invoke-direct {p1}, Landroid/graphics/Point;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Lpul;->c:Landroid/graphics/Point;

    .line 22
    .line 23
    new-instance p1, Landroid/graphics/Point;

    .line 24
    .line 25
    invoke-direct {p1}, Landroid/graphics/Point;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Lpum;I)V
    .locals 0

    .line 31
    iput p2, p0, Lpul;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpul;->a:Lpta;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, 0x2

    new-array p1, p1, [I

    iput-object p1, p0, Lpul;->b:[I

    new-instance p1, Landroid/graphics/Point;

    .line 32
    invoke-direct {p1}, Landroid/graphics/Point;-><init>()V

    iput-object p1, p0, Lpul;->c:Landroid/graphics/Point;

    new-instance p1, Landroid/graphics/Point;

    .line 33
    invoke-direct {p1}, Landroid/graphics/Point;-><init>()V

    iput-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 6

    .line 1
    iget v0, p0, Lpul;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Lpul;->a:Lpta;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast v1, Lpuh;

    .line 10
    .line 11
    iget-object v0, v1, Lpuh;->M:Landroid/view/View;

    .line 12
    .line 13
    iget-object v1, p0, Lpul;->b:[I

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpul;->c:Landroid/graphics/Point;

    .line 19
    .line 20
    aget v4, v1, v3

    .line 21
    .line 22
    aget v5, v1, v2

    .line 23
    .line 24
    invoke-virtual {v0, v4, v5}, Landroid/graphics/Point;->set(II)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lpul;->d:Landroid/graphics/Point;

    .line 28
    .line 29
    aget v0, v1, v3

    .line 30
    .line 31
    aget v1, v1, v2

    .line 32
    .line 33
    invoke-virtual {p0, v0, v1}, Landroid/graphics/Point;->set(II)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    check-cast v1, Lpum;

    .line 38
    .line 39
    iget-object v0, v1, Lpum;->M:Landroid/view/View;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget-object v1, p0, Lpul;->b:[I

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Lpul;->c:Landroid/graphics/Point;

    .line 49
    .line 50
    aget v4, v1, v3

    .line 51
    .line 52
    aget v5, v1, v2

    .line 53
    .line 54
    invoke-virtual {v0, v4, v5}, Landroid/graphics/Point;->set(II)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Lpul;->d:Landroid/graphics/Point;

    .line 58
    .line 59
    aget v0, v1, v3

    .line 60
    .line 61
    aget v1, v1, v2

    .line 62
    .line 63
    invoke-virtual {p0, v0, v1}, Landroid/graphics/Point;->set(II)V

    .line 64
    .line 65
    .line 66
    :cond_1
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 6

    .line 1
    iget v0, p0, Lpul;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lpul;->a:Lpta;

    .line 8
    .line 9
    move-object v3, v0

    .line 10
    check-cast v3, Lpuh;

    .line 11
    .line 12
    iget-object v4, v3, Lpuh;->P:Landroid/view/View;

    .line 13
    .line 14
    if-nez v4, :cond_0

    .line 15
    .line 16
    move v4, v2

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v4, p0, Lpul;->d:Landroid/graphics/Point;

    .line 19
    .line 20
    iget v4, v4, Landroid/graphics/Point;->x:I

    .line 21
    .line 22
    iget-object v5, p0, Lpul;->c:Landroid/graphics/Point;

    .line 23
    .line 24
    iget v5, v5, Landroid/graphics/Point;->x:I

    .line 25
    .line 26
    sub-int/2addr v4, v5

    .line 27
    :goto_0
    iget-object v5, p0, Lpul;->d:Landroid/graphics/Point;

    .line 28
    .line 29
    iget v5, v5, Landroid/graphics/Point;->y:I

    .line 30
    .line 31
    iget-object p0, p0, Lpul;->c:Landroid/graphics/Point;

    .line 32
    .line 33
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 34
    .line 35
    sub-int/2addr v5, p0

    .line 36
    iget-object p0, v3, Lpuh;->D:Lptd;

    .line 37
    .line 38
    invoke-interface {p0, v4, v5}, Lptd;->iw(II)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0, v1}, Lpta;->q(Z)V

    .line 42
    .line 43
    .line 44
    iget-object p0, v3, Lpuh;->W:Landroid/view/View;

    .line 45
    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0, v2}, Landroid/view/View;->setPressed(Z)V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object p0, v3, Lpuh;->z:Landroid/view/View;

    .line 52
    .line 53
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    new-instance v1, Lpog;

    .line 57
    .line 58
    const/16 v2, 0x13

    .line 59
    .line 60
    invoke-direct {v1, v0, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_2
    iget-object v0, p0, Lpul;->d:Landroid/graphics/Point;

    .line 68
    .line 69
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 70
    .line 71
    iget-object v3, p0, Lpul;->c:Landroid/graphics/Point;

    .line 72
    .line 73
    iget v4, v3, Landroid/graphics/Point;->x:I

    .line 74
    .line 75
    sub-int/2addr v0, v4

    .line 76
    iget-object v4, p0, Lpul;->d:Landroid/graphics/Point;

    .line 77
    .line 78
    iget v4, v4, Landroid/graphics/Point;->y:I

    .line 79
    .line 80
    iget v3, v3, Landroid/graphics/Point;->y:I

    .line 81
    .line 82
    sub-int/2addr v4, v3

    .line 83
    iget-object p0, p0, Lpul;->a:Lpta;

    .line 84
    .line 85
    move-object v3, p0

    .line 86
    check-cast v3, Lpum;

    .line 87
    .line 88
    iget-object v5, v3, Lpum;->D:Lptd;

    .line 89
    .line 90
    invoke-interface {v5, v0, v4}, Lptd;->iw(II)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0, v1}, Lpta;->q(Z)V

    .line 94
    .line 95
    .line 96
    iget-object p0, v3, Lpum;->W:Landroid/view/View;

    .line 97
    .line 98
    if-eqz p0, :cond_3

    .line 99
    .line 100
    invoke-virtual {p0, v2}, Landroid/view/View;->setPressed(Z)V

    .line 101
    .line 102
    .line 103
    :cond_3
    :goto_1
    return-void
.end method

.method public final d(II)V
    .locals 8

    .line 1
    iget v0, p0, Lpul;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Lpul;->a:Lpta;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v0, :cond_6

    .line 8
    .line 9
    move-object v0, v1

    .line 10
    check-cast v0, Lpuh;

    .line 11
    .line 12
    iget-object v4, v0, Lpuh;->M:Landroid/view/View;

    .line 13
    .line 14
    invoke-virtual {v4}, Landroid/view/View;->getWidth()I

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    iget-object v5, v0, Lpuh;->M:Landroid/view/View;

    .line 19
    .line 20
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 21
    .line 22
    .line 23
    move-result v5

    .line 24
    iget-object v6, v0, Lpuh;->M:Landroid/view/View;

    .line 25
    .line 26
    iget-object v7, p0, Lpul;->d:Landroid/graphics/Point;

    .line 27
    .line 28
    iget v7, v7, Landroid/graphics/Point;->x:I

    .line 29
    .line 30
    add-int/2addr v7, p1

    .line 31
    iget-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 32
    .line 33
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 34
    .line 35
    add-int/2addr p1, p2

    .line 36
    iget-object p2, v0, Lpuh;->v:Landroid/graphics/Rect;

    .line 37
    .line 38
    invoke-static {v6, v7, p1, p2, v3}, Lpvr;->i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iput-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 43
    .line 44
    iget p1, p1, Landroid/graphics/Point;->x:I

    .line 45
    .line 46
    invoke-virtual {v1, p1}, Lpta;->y(I)I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iget-object v6, p0, Lpul;->d:Landroid/graphics/Point;

    .line 51
    .line 52
    iget v6, v6, Landroid/graphics/Point;->y:I

    .line 53
    .line 54
    invoke-virtual {v1, v6}, Lpta;->z(I)I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    iget-object v6, v0, Lpuh;->P:Landroid/view/View;

    .line 59
    .line 60
    if-eqz v6, :cond_0

    .line 61
    .line 62
    int-to-float p1, p1

    .line 63
    iget-object v6, v0, Lpuh;->M:Landroid/view/View;

    .line 64
    .line 65
    invoke-virtual {v6, p1}, Landroid/view/View;->setX(F)V

    .line 66
    .line 67
    .line 68
    :cond_0
    int-to-float p1, v1

    .line 69
    iget-object v6, v0, Lpuh;->M:Landroid/view/View;

    .line 70
    .line 71
    invoke-virtual {v6, p1}, Landroid/view/View;->setY(F)V

    .line 72
    .line 73
    .line 74
    iget-object p1, v0, Lpuh;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 75
    .line 76
    if-eqz p1, :cond_1

    .line 77
    .line 78
    iget v6, v0, Lpuh;->L:I

    .line 79
    .line 80
    invoke-static {v1, v6}, Ljava/lang/Math;->min(II)I

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    int-to-float v1, v1

    .line 85
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 86
    .line 87
    .line 88
    :cond_1
    iget-object p1, v0, Lpuh;->N:Landroid/view/View;

    .line 89
    .line 90
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 91
    .line 92
    iget v1, v1, Landroid/graphics/Point;->x:I

    .line 93
    .line 94
    iget v6, p2, Landroid/graphics/Rect;->left:I

    .line 95
    .line 96
    if-le v1, v6, :cond_2

    .line 97
    .line 98
    move v1, v2

    .line 99
    goto :goto_0

    .line 100
    :cond_2
    move v1, v3

    .line 101
    :goto_0
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 102
    .line 103
    .line 104
    iget-object p1, v0, Lpuh;->P:Landroid/view/View;

    .line 105
    .line 106
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 107
    .line 108
    iget v1, v1, Landroid/graphics/Point;->x:I

    .line 109
    .line 110
    add-int/2addr v1, v4

    .line 111
    iget v4, p2, Landroid/graphics/Rect;->right:I

    .line 112
    .line 113
    if-ge v1, v4, :cond_3

    .line 114
    .line 115
    move v1, v2

    .line 116
    goto :goto_1

    .line 117
    :cond_3
    move v1, v3

    .line 118
    :goto_1
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 119
    .line 120
    .line 121
    iget-object p1, v0, Lpuh;->O:Landroid/view/View;

    .line 122
    .line 123
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 124
    .line 125
    iget v1, v1, Landroid/graphics/Point;->y:I

    .line 126
    .line 127
    iget v4, p2, Landroid/graphics/Rect;->top:I

    .line 128
    .line 129
    if-le v1, v4, :cond_4

    .line 130
    .line 131
    move v1, v2

    .line 132
    goto :goto_2

    .line 133
    :cond_4
    move v1, v3

    .line 134
    :goto_2
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 135
    .line 136
    .line 137
    iget-object p1, v0, Lpuh;->Q:Landroid/view/View;

    .line 138
    .line 139
    iget-object p0, p0, Lpul;->d:Landroid/graphics/Point;

    .line 140
    .line 141
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 142
    .line 143
    add-int/2addr p0, v5

    .line 144
    iget p2, p2, Landroid/graphics/Rect;->bottom:I

    .line 145
    .line 146
    if-lt p0, p2, :cond_5

    .line 147
    .line 148
    move v2, v3

    .line 149
    :cond_5
    invoke-static {p1, v2}, Lpta;->G(Landroid/view/View;Z)V

    .line 150
    .line 151
    .line 152
    return-void

    .line 153
    :cond_6
    move-object v0, v1

    .line 154
    check-cast v0, Lpum;

    .line 155
    .line 156
    iget-object v4, v0, Lpum;->M:Landroid/view/View;

    .line 157
    .line 158
    if-eqz v4, :cond_c

    .line 159
    .line 160
    invoke-virtual {v4}, Landroid/view/View;->getWidth()I

    .line 161
    .line 162
    .line 163
    move-result v4

    .line 164
    iget-object v5, v0, Lpum;->M:Landroid/view/View;

    .line 165
    .line 166
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    iget-object v6, v0, Lpum;->M:Landroid/view/View;

    .line 171
    .line 172
    iget-object v7, p0, Lpul;->d:Landroid/graphics/Point;

    .line 173
    .line 174
    iget v7, v7, Landroid/graphics/Point;->x:I

    .line 175
    .line 176
    add-int/2addr v7, p1

    .line 177
    iget-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 178
    .line 179
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 180
    .line 181
    add-int/2addr p1, p2

    .line 182
    iget-object p2, v0, Lpum;->v:Landroid/graphics/Rect;

    .line 183
    .line 184
    invoke-static {v6, v7, p1, p2, v3}, Lpvr;->i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    iput-object p1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 189
    .line 190
    iget p1, p1, Landroid/graphics/Point;->x:I

    .line 191
    .line 192
    invoke-virtual {v1, p1}, Lpta;->y(I)I

    .line 193
    .line 194
    .line 195
    move-result p1

    .line 196
    iget-object v6, p0, Lpul;->d:Landroid/graphics/Point;

    .line 197
    .line 198
    iget v6, v6, Landroid/graphics/Point;->y:I

    .line 199
    .line 200
    invoke-virtual {v1, v6}, Lpta;->z(I)I

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    int-to-float p1, p1

    .line 205
    iget-object v6, v0, Lpum;->M:Landroid/view/View;

    .line 206
    .line 207
    invoke-virtual {v6, p1}, Landroid/view/View;->setX(F)V

    .line 208
    .line 209
    .line 210
    int-to-float p1, v1

    .line 211
    iget-object v6, v0, Lpum;->M:Landroid/view/View;

    .line 212
    .line 213
    invoke-virtual {v6, p1}, Landroid/view/View;->setY(F)V

    .line 214
    .line 215
    .line 216
    iget-object p1, v0, Lpum;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 217
    .line 218
    if-eqz p1, :cond_7

    .line 219
    .line 220
    iget v6, v0, Lpum;->L:I

    .line 221
    .line 222
    invoke-static {v1, v6}, Ljava/lang/Math;->min(II)I

    .line 223
    .line 224
    .line 225
    move-result v1

    .line 226
    int-to-float v1, v1

    .line 227
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 228
    .line 229
    .line 230
    :cond_7
    iget-object p1, v0, Lpum;->N:Landroid/view/View;

    .line 231
    .line 232
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 233
    .line 234
    iget v1, v1, Landroid/graphics/Point;->x:I

    .line 235
    .line 236
    iget v6, p2, Landroid/graphics/Rect;->left:I

    .line 237
    .line 238
    if-le v1, v6, :cond_8

    .line 239
    .line 240
    move v1, v2

    .line 241
    goto :goto_3

    .line 242
    :cond_8
    move v1, v3

    .line 243
    :goto_3
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 244
    .line 245
    .line 246
    iget-object p1, v0, Lpum;->P:Landroid/view/View;

    .line 247
    .line 248
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 249
    .line 250
    iget v1, v1, Landroid/graphics/Point;->x:I

    .line 251
    .line 252
    add-int/2addr v1, v4

    .line 253
    iget v4, p2, Landroid/graphics/Rect;->right:I

    .line 254
    .line 255
    if-ge v1, v4, :cond_9

    .line 256
    .line 257
    move v1, v2

    .line 258
    goto :goto_4

    .line 259
    :cond_9
    move v1, v3

    .line 260
    :goto_4
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 261
    .line 262
    .line 263
    iget-object p1, v0, Lpum;->O:Landroid/view/View;

    .line 264
    .line 265
    iget-object v1, p0, Lpul;->d:Landroid/graphics/Point;

    .line 266
    .line 267
    iget v1, v1, Landroid/graphics/Point;->y:I

    .line 268
    .line 269
    iget v4, p2, Landroid/graphics/Rect;->top:I

    .line 270
    .line 271
    if-le v1, v4, :cond_a

    .line 272
    .line 273
    move v1, v2

    .line 274
    goto :goto_5

    .line 275
    :cond_a
    move v1, v3

    .line 276
    :goto_5
    invoke-static {p1, v1}, Lpta;->G(Landroid/view/View;Z)V

    .line 277
    .line 278
    .line 279
    iget-object p1, v0, Lpum;->Q:Landroid/view/View;

    .line 280
    .line 281
    iget-object p0, p0, Lpul;->d:Landroid/graphics/Point;

    .line 282
    .line 283
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 284
    .line 285
    add-int/2addr p0, v5

    .line 286
    iget p2, p2, Landroid/graphics/Rect;->bottom:I

    .line 287
    .line 288
    if-lt p0, p2, :cond_b

    .line 289
    .line 290
    move v2, v3

    .line 291
    :cond_b
    invoke-static {p1, v2}, Lpta;->G(Landroid/view/View;Z)V

    .line 292
    .line 293
    .line 294
    :cond_c
    return-void
.end method

.method public final synthetic e()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
