.class public final Lpun;
.super Lpux;
.source "PG"

# interfaces
.implements Lpsw;


# static fields
.field private static final r:Lxhg;


# instance fields
.field n:Z

.field public o:Lpvm;

.field public p:I

.field q:Laavh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/OneHandedModeController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpun;->r:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lptv;Loam;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lpux;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput p1, p0, Lpun;->p:I

    .line 6
    .line 7
    sget-object p1, Lpvm;->a:Lpvm;

    .line 8
    .line 9
    iput-object p1, p0, Lpun;->o:Lpvm;

    .line 10
    .line 11
    return-void
.end method

.method private final L()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpun;->q:Laavh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Laavh;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Landroid/view/View;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-static {v1, v2}, Laavh;->r(Landroid/view/View;Z)V

    .line 11
    .line 12
    .line 13
    iget-object v0, v0, Laavh;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Landroid/view/View;

    .line 16
    .line 17
    invoke-static {v0, v2}, Laavh;->r(Landroid/view/View;Z)V

    .line 18
    .line 19
    .line 20
    const/16 v0, 0x8

    .line 21
    .line 22
    invoke-direct {p0, v0}, Lpun;->X(I)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method private final M()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpun;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpun;->H()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpun;->f:Lpuc;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lpuc;->l()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final X(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpun;->q:Laavh;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Laavh;->b:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast v0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->b(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object p0, p0, Laavh;->c:Ljava/lang/Object;

    .line 15
    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    check-cast p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->b(I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method


# virtual methods
.method public final G()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpun;->o:Lpvm;

    .line 2
    .line 3
    sget-object v1, Lpvm;->b:Lpvm;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lpvm;->c:Lpvm;

    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Lpun;->o:Lpvm;

    .line 10
    .line 11
    iget-object v0, p0, Lpun;->l:Lptv;

    .line 12
    .line 13
    iget-object v1, p0, Lpun;->o:Lpvm;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lptv;->V(Lpvm;)V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0}, Lpun;->M()V

    .line 19
    .line 20
    .line 21
    sget-boolean v0, Lmqs;->a:Z

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Lpqz;->iT()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-object v0, p0, Lpun;->d:Lmrd;

    .line 30
    .line 31
    invoke-virtual {p0}, Lpun;->b()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    const/4 v1, 0x0

    .line 36
    new-array v1, v1, [Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {v0, p0, v1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-void
.end method

.method final H()V
    .locals 8

    .line 1
    iget-object v0, p0, Lpun;->q:Laavh;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lpun;->x:Lptl;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v2, p0, Lpun;->l:Lptv;

    .line 10
    .line 11
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget v3, p0, Lpun;->p:I

    .line 16
    .line 17
    iget-object v4, p0, Lpun;->e:Landroid/graphics/Rect;

    .line 18
    .line 19
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    invoke-virtual {v1}, Lptl;->h()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    sub-int/2addr v5, v6

    .line 28
    invoke-virtual {v1}, Lptl;->m()I

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    invoke-virtual {v1}, Lptl;->h()I

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    sub-int/2addr v4, v6

    .line 45
    invoke-virtual {v1}, Lptl;->s()I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    invoke-static {v4, v1}, Ljava/lang/Math;->min(II)I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    sget-object v4, Lqgi;->a:Lqgi;

    .line 54
    .line 55
    invoke-virtual {p0, v4}, Lpqz;->iR(Lqgi;)I

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    sget-object v6, Lqgi;->b:Lqgi;

    .line 60
    .line 61
    invoke-virtual {p0, v6}, Lpqz;->iR(Lqgi;)I

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    iget-object p0, p0, Lpun;->o:Lpvm;

    .line 66
    .line 67
    sget-object v7, Lpvm;->b:Lpvm;

    .line 68
    .line 69
    if-ne p0, v7, :cond_0

    .line 70
    .line 71
    const/4 p0, 0x1

    .line 72
    goto :goto_0

    .line 73
    :cond_0
    const/4 p0, 0x0

    .line 74
    :goto_0
    iget-object v7, v0, Laavh;->b:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v7, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 77
    .line 78
    invoke-static {v2, v7, v3}, Laavh;->u(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;I)V

    .line 79
    .line 80
    .line 81
    iget-object v7, v0, Laavh;->c:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v7, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 84
    .line 85
    invoke-static {v2, v7, v3}, Laavh;->u(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;I)V

    .line 86
    .line 87
    .line 88
    xor-int/lit8 v3, p0, 0x1

    .line 89
    .line 90
    iget-object v7, v0, Laavh;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v7, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 93
    .line 94
    invoke-static {v2, v7, v5, v3}, Laavh;->s(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;IZ)V

    .line 95
    .line 96
    .line 97
    iget-object v5, v0, Laavh;->c:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v5, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 100
    .line 101
    invoke-static {v2, v5, v1, p0}, Laavh;->s(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;IZ)V

    .line 102
    .line 103
    .line 104
    iget-object v1, v0, Laavh;->b:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v1, Landroid/view/View;

    .line 107
    .line 108
    invoke-static {v2, v1, v4, v6}, Laavh;->q(Landroid/content/Context;Landroid/view/View;II)V

    .line 109
    .line 110
    .line 111
    iget-object v1, v0, Laavh;->c:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast v1, Landroid/view/View;

    .line 114
    .line 115
    invoke-static {v2, v1, v4, v6}, Laavh;->q(Landroid/content/Context;Landroid/view/View;II)V

    .line 116
    .line 117
    .line 118
    iget-object v1, v0, Laavh;->b:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v1, Landroid/view/View;

    .line 121
    .line 122
    invoke-static {v1, v3}, Laavh;->r(Landroid/view/View;Z)V

    .line 123
    .line 124
    .line 125
    iget-object v0, v0, Laavh;->c:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast v0, Landroid/view/View;

    .line 128
    .line 129
    invoke-static {v0, p0}, Laavh;->r(Landroid/view/View;Z)V

    .line 130
    .line 131
    .line 132
    :cond_1
    return-void
.end method

.method public final bridge synthetic I(Z)Lpta;
    .locals 10

    .line 1
    iget-object p1, p0, Lpun;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Lpun;->x:Lptl;

    .line 7
    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/Rect;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lpun;->k()Lpsu;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    iget-object v3, p0, Lpun;->e:Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-interface {v2, v3}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v0, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 26
    .line 27
    .line 28
    iget-object v2, p0, Lpun;->l:Lptv;

    .line 29
    .line 30
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    const v4, 0x7f040266

    .line 35
    .line 36
    .line 37
    const v5, 0x3f99999a    # 1.2f

    .line 38
    .line 39
    .line 40
    invoke-static {v3, v4, v5}, Lslw;->d(Landroid/content/Context;IF)F

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    const v5, 0x7f040267

    .line 45
    .line 46
    .line 47
    const v6, 0x3f4ccccd    # 0.8f

    .line 48
    .line 49
    .line 50
    invoke-static {v3, v5, v6}, Lslw;->d(Landroid/content/Context;IF)F

    .line 51
    .line 52
    .line 53
    move-result v5

    .line 54
    invoke-virtual {v2}, Lptv;->K()Lpnt;

    .line 55
    .line 56
    .line 57
    move-result-object v6

    .line 58
    sget-object v7, Lqgi;->a:Lqgi;

    .line 59
    .line 60
    sget-object v8, Lqgi;->b:Lqgi;

    .line 61
    .line 62
    invoke-static {v7, v8}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    const/4 v8, 0x0

    .line 67
    invoke-interface {v6, v7, v8}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 68
    .line 69
    .line 70
    move-result v6

    .line 71
    int-to-float v6, v6

    .line 72
    mul-float/2addr v5, v6

    .line 73
    mul-float/2addr v6, v4

    .line 74
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 91
    .line 92
    .line 93
    move-result v6

    .line 94
    int-to-float v6, v6

    .line 95
    const v7, 0x3f6147ae    # 0.88f

    .line 96
    .line 97
    .line 98
    mul-float/2addr v6, v7

    .line 99
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    int-to-float v7, v7

    .line 108
    const/high16 v8, 0x3f400000    # 0.75f

    .line 109
    .line 110
    mul-float/2addr v7, v8

    .line 111
    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    invoke-static {}, Loaq;->c()Z

    .line 116
    .line 117
    .line 118
    move-result v8

    .line 119
    if-eqz v8, :cond_0

    .line 120
    .line 121
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 122
    .line 123
    .line 124
    move-result-object v6

    .line 125
    const v7, 0x7f0701d2

    .line 126
    .line 127
    .line 128
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 133
    .line 134
    .line 135
    move-result-object v7

    .line 136
    const v8, 0x7f0701d4

    .line 137
    .line 138
    .line 139
    invoke-virtual {v7, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 140
    .line 141
    .line 142
    move-result v7

    .line 143
    :cond_0
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 144
    .line 145
    .line 146
    move-result v8

    .line 147
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    const v9, 0x7f070840

    .line 152
    .line 153
    .line 154
    invoke-virtual {v3, v9}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    sub-int/2addr v8, v3

    .line 159
    invoke-static {v6, v8}, Ljava/lang/Math;->min(II)I

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    iget v6, v0, Landroid/graphics/Rect;->top:I

    .line 164
    .line 165
    iget v8, v0, Landroid/graphics/Rect;->bottom:I

    .line 166
    .line 167
    sub-int/2addr v8, v5

    .line 168
    invoke-static {v6, v8}, Ljava/lang/Math;->max(II)I

    .line 169
    .line 170
    .line 171
    move-result v6

    .line 172
    iput v6, v0, Landroid/graphics/Rect;->top:I

    .line 173
    .line 174
    iget v6, v0, Landroid/graphics/Rect;->top:I

    .line 175
    .line 176
    iget v8, v0, Landroid/graphics/Rect;->bottom:I

    .line 177
    .line 178
    invoke-virtual {v1}, Lptl;->i()I

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    sub-int/2addr v8, v1

    .line 183
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    sub-int/2addr v8, v1

    .line 188
    invoke-static {v6, v8}, Ljava/lang/Math;->min(II)I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    iput v1, v0, Landroid/graphics/Rect;->top:I

    .line 193
    .line 194
    new-instance v1, Lpsz;

    .line 195
    .line 196
    invoke-direct {v1}, Lpsz;-><init>()V

    .line 197
    .line 198
    .line 199
    const/4 v6, 0x1

    .line 200
    iput-boolean v6, v1, Lpsz;->a:Z

    .line 201
    .line 202
    iget-object v8, p0, Lpun;->a:Lqhw;

    .line 203
    .line 204
    iput-object v8, v1, Lpsz;->q:Lqhw;

    .line 205
    .line 206
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 207
    .line 208
    .line 209
    move-result-object v8

    .line 210
    iput-object v8, v1, Lpsz;->p:Landroid/content/Context;

    .line 211
    .line 212
    iput-object p0, v1, Lpsz;->r:Lptd;

    .line 213
    .line 214
    iput-object p1, v1, Lpsz;->m:Landroid/view/View;

    .line 215
    .line 216
    invoke-static {}, Lpsx;->a()Laavh;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    invoke-virtual {p1}, Laavh;->v()Lpsx;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    iput-object p1, v1, Lpsz;->n:Lpsx;

    .line 225
    .line 226
    invoke-virtual {v2}, Lptv;->K()Lpnt;

    .line 227
    .line 228
    .line 229
    move-result-object p1

    .line 230
    iput-object p1, v1, Lpsz;->l:Lpnt;

    .line 231
    .line 232
    iput-object v0, v1, Lpsz;->k:Landroid/graphics/Rect;

    .line 233
    .line 234
    invoke-virtual {v2}, Lptv;->N()Lqxf;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    iput-object p1, v1, Lpsz;->o:Lqxf;

    .line 239
    .line 240
    iput v5, v1, Lpsz;->d:I

    .line 241
    .line 242
    iput v4, v1, Lpsz;->e:I

    .line 243
    .line 244
    iput v3, v1, Lpsz;->b:I

    .line 245
    .line 246
    iput v7, v1, Lpsz;->c:I

    .line 247
    .line 248
    iget-boolean p1, p0, Lpun;->n:Z

    .line 249
    .line 250
    iput-boolean p1, v1, Lpsz;->g:Z

    .line 251
    .line 252
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 253
    .line 254
    .line 255
    move-result-object p1

    .line 256
    invoke-virtual {p1}, Lptl;->l()I

    .line 257
    .line 258
    .line 259
    move-result p1

    .line 260
    int-to-float p1, p1

    .line 261
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    invoke-virtual {p0}, Lptl;->c()F

    .line 266
    .line 267
    .line 268
    move-result p0

    .line 269
    div-float/2addr p1, p0

    .line 270
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 271
    .line 272
    .line 273
    move-result p0

    .line 274
    iput p0, v1, Lpsz;->f:I

    .line 275
    .line 276
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    new-instance p0, Lpui;

    .line 280
    .line 281
    const/16 p1, 0xa

    .line 282
    .line 283
    invoke-direct {p0, v2, p1}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 284
    .line 285
    .line 286
    iput-object p0, v1, Lpsz;->s:Lwsj;

    .line 287
    .line 288
    iput-boolean v6, v1, Lpsz;->t:Z

    .line 289
    .line 290
    new-instance v0, Lpum;

    .line 291
    .line 292
    invoke-direct {v0, v1}, Lpta;-><init>(Lpsz;)V

    .line 293
    .line 294
    .line 295
    :cond_1
    return-object v0
.end method

.method public final J(Landroid/content/Context;Landroid/graphics/Rect;)Lptk;
    .locals 8

    .line 1
    iget-object v0, p0, Lpun;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p2, v0}, Lpvr;->j(Landroid/graphics/Rect;Landroid/content/Context;)Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    const v0, 0x7f04025c

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {p1, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    iget-object v3, p0, Lpun;->i:Loam;

    .line 20
    .line 21
    invoke-static {v3}, Loaq;->d(Loam;)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    const v4, 0x7f0701d4

    .line 32
    .line 33
    .line 34
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    const v5, 0x7f0701d2

    .line 43
    .line 44
    .line 45
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    int-to-float v3, v2

    .line 51
    const/high16 v4, 0x3f400000    # 0.75f

    .line 52
    .line 53
    mul-float/2addr v4, v3

    .line 54
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    const v5, 0x3f6147ae    # 0.88f

    .line 59
    .line 60
    .line 61
    mul-float/2addr v3, v5

    .line 62
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    move v7, v4

    .line 67
    move v4, v3

    .line 68
    move v3, v7

    .line 69
    :goto_0
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    const v6, 0x7f070840

    .line 74
    .line 75
    .line 76
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    sub-int v5, v2, v5

    .line 81
    .line 82
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    :try_start_0
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    sget-object v6, Lput;->a:[I

    .line 91
    .line 92
    invoke-virtual {v5, v6}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 93
    .line 94
    .line 95
    move-result-object v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 96
    :try_start_1
    iget-object p0, p0, Lpun;->i:Loam;

    .line 97
    .line 98
    invoke-static {p0}, Loaq;->d(Loam;)Z

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    const/high16 v6, 0x3f800000    # 1.0f

    .line 103
    .line 104
    if-eqz p0, :cond_1

    .line 105
    .line 106
    const p0, 0x7f040152

    .line 107
    .line 108
    .line 109
    invoke-static {p1, p0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 110
    .line 111
    .line 112
    move-result p0

    .line 113
    goto :goto_1

    .line 114
    :cond_1
    const/16 p0, 0x8

    .line 115
    .line 116
    invoke-virtual {v5, p0, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 117
    .line 118
    .line 119
    move-result v6

    .line 120
    int-to-float p0, v2

    .line 121
    mul-float/2addr p0, v6

    .line 122
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    const/4 p1, 0x5

    .line 127
    invoke-virtual {v5, p1, v1}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 128
    .line 129
    .line 130
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 131
    :goto_1
    if-eqz v5, :cond_2

    .line 132
    .line 133
    invoke-virtual {v5}, Landroid/content/res/TypedArray;->recycle()V

    .line 134
    .line 135
    .line 136
    :cond_2
    invoke-static {}, Lptk;->a()Lpqw;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    iput-object p2, p1, Lpqw;->a:Landroid/graphics/Rect;

    .line 141
    .line 142
    invoke-virtual {p1, p0}, Lpqw;->l(I)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p1, v3}, Lpqw;->i(I)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {p1, v4}, Lpqw;->e(I)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p1, v1}, Lpqw;->j(I)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {p1, v6}, Lpqw;->b(F)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p1, v0}, Lpqw;->d(I)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {p1}, Lpqw;->a()Lptk;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    return-object p0

    .line 165
    :catchall_0
    move-exception p0

    .line 166
    goto :goto_2

    .line 167
    :catchall_1
    move-exception p0

    .line 168
    const/4 v5, 0x0

    .line 169
    :goto_2
    if-eqz v5, :cond_3

    .line 170
    .line 171
    invoke-virtual {v5}, Landroid/content/res/TypedArray;->recycle()V

    .line 172
    .line 173
    .line 174
    :cond_3
    throw p0
.end method

.method public final R()V
    .locals 1

    .line 1
    invoke-super {p0}, Lpux;->R()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-direct {p0, v0}, Lpun;->X(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final S()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpux;->N()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpun;->q:Laavh;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lpun;->l:Lptv;

    .line 9
    .line 10
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {v0, p0}, Laavh;->p(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final V()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpun;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lptl;->z()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpun;->o:Lpvm;

    .line 9
    .line 10
    sget-object v1, Lpvm;->c:Lpvm;

    .line 11
    .line 12
    if-ne v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lpun;->x:Lptl;

    .line 15
    .line 16
    invoke-virtual {v0}, Lptl;->s()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    invoke-virtual {v0, v1}, Lptl;->A(I)V

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-virtual {p0}, Lpux;->al()V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    invoke-virtual {p0, v0}, Lpux;->aa(Z)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0}, Lpun;->H()V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final Y(Z)V
    .locals 0

    .line 1
    iget-object p1, p0, Lpun;->x:Lptl;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpvr;->p()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-boolean p1, p0, Lpun;->A:Z

    .line 10
    .line 11
    if-nez p1, :cond_1

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    invoke-super {p0, p1}, Lpux;->Y(Z)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Lpun;->x:Lptl;

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    const/16 p1, 0x8

    .line 22
    .line 23
    invoke-direct {p0, p1}, Lpun;->X(I)V

    .line 24
    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method

.method public final Z(IFFII)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lpux;->Z(IFFII)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lpun;->x:Lptl;

    .line 5
    .line 6
    if-eqz p1, :cond_2

    .line 7
    .line 8
    invoke-virtual {p1}, Lptl;->m()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iget-object p2, p0, Lpun;->x:Lptl;

    .line 13
    .line 14
    invoke-virtual {p2}, Lptl;->s()I

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    iget-object p3, p0, Lpun;->o:Lpvm;

    .line 19
    .line 20
    if-gt p1, p2, :cond_0

    .line 21
    .line 22
    sget-object p1, Lpvm;->c:Lpvm;

    .line 23
    .line 24
    if-eq p3, p1, :cond_1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p1, Lpvm;->b:Lpvm;

    .line 28
    .line 29
    if-ne p3, p1, :cond_2

    .line 30
    .line 31
    :cond_1
    invoke-virtual {p0}, Lpun;->G()V

    .line 32
    .line 33
    .line 34
    :cond_2
    :goto_0
    return-void
.end method

.method public final aa(Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpux;->aa(Z)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpun;->H()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final ac(Z)Z
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lpux;->ac(Z)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    iget p1, p0, Lpun;->p:I

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    const/4 v1, 0x1

    .line 11
    if-ne p1, v1, :cond_0

    .line 12
    .line 13
    iget-boolean p1, p0, Lpun;->A:Z

    .line 14
    .line 15
    if-eqz p1, :cond_2

    .line 16
    .line 17
    iput v0, p0, Lpun;->p:I

    .line 18
    .line 19
    invoke-virtual {p0}, Lpun;->H()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-ne p1, v0, :cond_2

    .line 24
    .line 25
    iget-boolean p1, p0, Lpun;->A:Z

    .line 26
    .line 27
    if-nez p1, :cond_2

    .line 28
    .line 29
    iput v1, p0, Lpun;->p:I

    .line 30
    .line 31
    invoke-virtual {p0}, Lpun;->H()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 v1, 0x0

    .line 36
    :cond_2
    :goto_0
    return v1
.end method

.method public final activate(Lpsq;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpun;->l:Lptv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Lpnt;->b()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-lez v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    sget-object v4, Lqgi;->a:Lqgi;

    .line 19
    .line 20
    sget-object v5, Lqgi;->b:Lqgi;

    .line 21
    .line 22
    invoke-static {v4, v5}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    const/4 v5, 0x1

    .line 27
    invoke-interface {v3, v4, v5}, Lpnt;->e(Ljava/lang/Iterable;Z)I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-le v1, v3, :cond_1

    .line 32
    .line 33
    :cond_0
    move v5, v2

    .line 34
    :cond_1
    iput-boolean v5, p0, Lpun;->n:Z

    .line 35
    .line 36
    invoke-super {p0, p1}, Lpux;->activate(Lpsq;)V

    .line 37
    .line 38
    .line 39
    iget-object p1, p1, Lpsq;->e:Ljava/lang/Object;

    .line 40
    .line 41
    instance-of v1, p1, Lpvm;

    .line 42
    .line 43
    if-eqz v1, :cond_2

    .line 44
    .line 45
    check-cast p1, Lpvm;

    .line 46
    .line 47
    iput-object p1, p0, Lpun;->o:Lpvm;

    .line 48
    .line 49
    invoke-static {p1}, Lpjh;->s(Lpvm;)Z

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    if-nez p1, :cond_2

    .line 54
    .line 55
    sget-object p1, Lpun;->r:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Lxhd;

    .line 62
    .line 63
    sget-object v1, Lxii;->a:Lxii;

    .line 64
    .line 65
    invoke-interface {p1, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast p1, Lxhd;

    .line 70
    .line 71
    const/16 v1, 0xb9

    .line 72
    .line 73
    const-string v3, "OneHandedModeController.java"

    .line 74
    .line 75
    const-string v4, "com/google/android/libraries/inputmethod/keyboardmode/OneHandedModeController"

    .line 76
    .line 77
    const-string v5, "activate"

    .line 78
    .line 79
    invoke-interface {p1, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Lxhd;

    .line 84
    .line 85
    const-string v1, "One handed mode is not set correctly before activating one handed mode controller!"

    .line 86
    .line 87
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    sget-object p1, Lpvm;->c:Lpvm;

    .line 91
    .line 92
    iput-object p1, p0, Lpun;->o:Lpvm;

    .line 93
    .line 94
    :cond_2
    new-instance p1, Laavh;

    .line 95
    .line 96
    const/4 v1, 0x0

    .line 97
    invoke-direct {p1, v1}, Laavh;-><init>([B)V

    .line 98
    .line 99
    .line 100
    iput-object p1, p0, Lpun;->q:Laavh;

    .line 101
    .line 102
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    iget-object v3, p0, Lpun;->m:Lpmq;

    .line 107
    .line 108
    if-eqz v3, :cond_3

    .line 109
    .line 110
    iget-object v1, v3, Lpmq;->d:Landroid/view/View;

    .line 111
    .line 112
    :cond_3
    invoke-virtual {p1, v0, v1, p0}, Laavh;->t(Landroid/content/Context;Landroid/view/View;Lpun;)V

    .line 113
    .line 114
    .line 115
    invoke-direct {p0, v2}, Lpun;->X(I)V

    .line 116
    .line 117
    .line 118
    invoke-direct {p0}, Lpun;->M()V

    .line 119
    .line 120
    .line 121
    sget-boolean p1, Lmqs;->a:Z

    .line 122
    .line 123
    if-eqz p1, :cond_4

    .line 124
    .line 125
    invoke-virtual {p0}, Lpqz;->iT()V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_4
    iget-object p1, p0, Lpun;->d:Lmrd;

    .line 130
    .line 131
    invoke-virtual {p0}, Lpun;->b()I

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    new-array v0, v2, [Ljava/lang/Object;

    .line 136
    .line 137
    invoke-interface {p1, p0, v0}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    :goto_0
    return-void
.end method

.method public final ai()Lpjh;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final b()I
    .locals 5

    .line 1
    iget-object p0, p0, Lpun;->o:Lpvm;

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->s(Lpvm;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x7f140d10

    .line 8
    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lpun;->r:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0x66

    .line 21
    .line 22
    const-string v2, "OneHandedModeController.java"

    .line 23
    .line 24
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/OneHandedModeController"

    .line 25
    .line 26
    const-string v4, "getActivateDescription"

    .line 27
    .line 28
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v0, "Invalid one handed mode!"

    .line 35
    .line 36
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    sget-object v0, Lpvm;->b:Lpvm;

    .line 41
    .line 42
    if-ne p0, v0, :cond_1

    .line 43
    .line 44
    const v1, 0x7f140d0f

    .line 45
    .line 46
    .line 47
    :cond_1
    :goto_0
    return v1
.end method

.method public final d()I
    .locals 0

    .line 1
    const p0, 0x7f140393

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Lpux;->dump(Landroid/util/Printer;Z)V

    .line 2
    .line 3
    .line 4
    iget-object p2, p0, Lpun;->o:Lpvm;

    .line 5
    .line 6
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    const-string v0, "oneHandedMode="

    .line 15
    .line 16
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-boolean p0, p0, Lpun;->n:Z

    .line 24
    .line 25
    new-instance p2, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    const-string v0, "isHeightLimited="

    .line 28
    .line 29
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final i()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method

.method public final iD(Lpvm;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpun;->o:Lpvm;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lpun;->o:Lpvm;

    .line 6
    .line 7
    invoke-direct {p0}, Lpun;->M()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final iE()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpun;->A:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v1, v0, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x3

    .line 7
    :cond_0
    iput v1, p0, Lpun;->p:I

    .line 8
    .line 9
    invoke-super {p0}, Lpux;->iE()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final iL(Lpmq;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lpux;->iL(Lpmq;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpun;->q:Laavh;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p1, p1, Lpmq;->d:Landroid/view/View;

    .line 9
    .line 10
    iget-object v1, p0, Lpun;->l:Lptv;

    .line 11
    .line 12
    invoke-virtual {v1}, Lptv;->I()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v0, v1, p1, p0}, Laavh;->t(Landroid/content/Context;Landroid/view/View;Lpun;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final iM()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpun;->z:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-boolean v0, p0, Lpun;->A:Z

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const/4 v0, 0x1

    .line 14
    :goto_0
    iput v0, p0, Lpun;->p:I

    .line 15
    .line 16
    invoke-virtual {p0}, Lpun;->H()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final iN(Landroid/graphics/Rect;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lpux;->iN(Landroid/graphics/Rect;I)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x2

    .line 5
    iput p1, p0, Lpun;->p:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lpun;->H()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final j()I
    .locals 5

    .line 1
    iget-object p0, p0, Lpun;->o:Lpvm;

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->s(Lpvm;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x7f140afa

    .line 8
    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lpun;->r:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0x77

    .line 21
    .line 22
    const-string v2, "OneHandedModeController.java"

    .line 23
    .line 24
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/OneHandedModeController"

    .line 25
    .line 26
    const-string v4, "getKeyboardModeDescription"

    .line 27
    .line 28
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v0, "Invalid one handed mode!"

    .line 35
    .line 36
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    sget-object v0, Lpvm;->b:Lpvm;

    .line 41
    .line 42
    if-ne p0, v0, :cond_1

    .line 43
    .line 44
    const v1, 0x7f140717

    .line 45
    .line 46
    .line 47
    :cond_1
    :goto_0
    return v1
.end method

.method public final k()Lpsu;
    .locals 1

    .line 1
    iget-object p0, p0, Lpun;->l:Lptv;

    .line 2
    .line 3
    new-instance v0, Lpra;

    .line 4
    .line 5
    invoke-virtual {p0}, Lptv;->K()Lpnt;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lpra;-><init>(Lpnt;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final l()Lpte;
    .locals 3

    .line 1
    iget-object v0, p0, Lpun;->x:Lptl;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpvr;->p()V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lptf;->a()Lpte;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-super {p0}, Lpux;->l()Lpte;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    new-instance v1, Lpui;

    .line 18
    .line 19
    const/4 v2, 0x2

    .line 20
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iput-object v1, v0, Lpte;->b:Lwsj;

    .line 24
    .line 25
    new-instance v1, Lpui;

    .line 26
    .line 27
    const/4 v2, 0x3

    .line 28
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iput-object v1, v0, Lpte;->c:Lwsj;

    .line 32
    .line 33
    new-instance v1, Lpui;

    .line 34
    .line 35
    const/4 v2, 0x4

    .line 36
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    iput-object v1, v0, Lpte;->d:Lwsj;

    .line 40
    .line 41
    new-instance v1, Lpui;

    .line 42
    .line 43
    const/4 v2, 0x5

    .line 44
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iput-object v1, v0, Lpte;->l:Lwsj;

    .line 48
    .line 49
    new-instance v1, Lpui;

    .line 50
    .line 51
    const/4 v2, 0x6

    .line 52
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    iput-object v1, v0, Lpte;->h:Lwsj;

    .line 56
    .line 57
    new-instance v1, Lpui;

    .line 58
    .line 59
    const/4 v2, 0x7

    .line 60
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    iput-object v1, v0, Lpte;->m:Lwsj;

    .line 64
    .line 65
    new-instance v1, Lpui;

    .line 66
    .line 67
    const/16 v2, 0x8

    .line 68
    .line 69
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    iput-object v1, v0, Lpte;->n:Lwsj;

    .line 73
    .line 74
    new-instance v1, Lpui;

    .line 75
    .line 76
    const/16 v2, 0x9

    .line 77
    .line 78
    invoke-direct {v1, p0, v2}, Lpui;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iput-object v1, v0, Lpte;->o:Lwsj;

    .line 82
    .line 83
    move-object p0, v0

    .line 84
    :goto_0
    return-object p0
.end method

.method public final r()V
    .locals 1

    .line 1
    invoke-super {p0}, Lpux;->r()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpvm;->a:Lpvm;

    .line 5
    .line 6
    iput-object v0, p0, Lpun;->o:Lpvm;

    .line 7
    .line 8
    invoke-direct {p0}, Lpun;->L()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lpun;->q:Laavh;

    .line 13
    .line 14
    return-void
.end method

.method public final u()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lpun;->L()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lpun;->q:Laavh;

    .line 6
    .line 7
    invoke-super {p0}, Lpux;->u()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    invoke-super {p0}, Lpux;->w()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-direct {p0, v0}, Lpun;->X(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final x(Landroid/graphics/Rect;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lpux;->x(Landroid/graphics/Rect;I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpun;->H()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final y()V
    .locals 0

    .line 1
    invoke-super {p0}, Lpux;->y()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpun;->H()V

    .line 5
    .line 6
    .line 7
    return-void
.end method
