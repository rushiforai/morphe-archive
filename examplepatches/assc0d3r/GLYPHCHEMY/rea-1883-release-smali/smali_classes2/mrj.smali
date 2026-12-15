.class public final Lmrj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpjl;


# instance fields
.field public final a:Z

.field public final b:Lpvf;

.field private d:Z

.field private e:Landroid/graphics/Rect;

.field private final f:Z

.field private g:Z

.field private h:Z

.field private i:Z

.field private final j:Landroid/content/Context;

.field private final k:I

.field private final l:Lmrr;


# direct methods
.method public constructor <init>(Lmrr;Landroid/content/Context;ZLpvf;Lmsa;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmrj;->l:Lmrr;

    .line 5
    .line 6
    iput-boolean p3, p0, Lmrj;->f:Z

    .line 7
    .line 8
    iput-object p4, p0, Lmrj;->b:Lpvf;

    .line 9
    .line 10
    iput-object p2, p0, Lmrj;->j:Landroid/content/Context;

    .line 11
    .line 12
    invoke-static {p5}, Lmtq;->z(Lmsa;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    xor-int/lit8 p1, p1, 0x1

    .line 17
    .line 18
    iput-boolean p1, p0, Lmrj;->a:Z

    .line 19
    .line 20
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const p2, 0x7f0703e6

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimension(I)F

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    float-to-int p1, p1

    .line 32
    iput p1, p0, Lmrj;->k:I

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a()F
    .locals 0

    .line 1
    invoke-static {}, Loaq;->f()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const p0, 0x3f4ccccd    # 0.8f

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 12
    .line 13
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-object p0, p0, Lmrj;->l:Lmrr;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const v0, 0x7f0701bf

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    invoke-static {}, Ltsh;->w()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    add-int/lit8 v0, v0, -0x30

    .line 31
    .line 32
    invoke-static {p0, v0}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    :goto_0
    return p0
.end method

.method public final c(Lpjk;)Landroid/graphics/Point;
    .locals 11

    .line 1
    iget-boolean v0, p0, Lmrj;->d:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_e

    .line 5
    .line 6
    iget-object v0, p0, Lmrj;->l:Lmrr;

    .line 7
    .line 8
    iget-object v2, p0, Lmrj;->j:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v0, v0, Lmrr;->i:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 11
    .line 12
    invoke-static {v2, v0}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    if-nez v3, :cond_0

    .line 17
    .line 18
    iput-object v1, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 19
    .line 20
    iget-object p0, p1, Lpjk;->a:Landroid/graphics/Rect;

    .line 21
    .line 22
    iget v0, p1, Lpjk;->g:I

    .line 23
    .line 24
    invoke-virtual {p0}, Landroid/graphics/Rect;->centerX()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    div-int/lit8 v0, v0, 0x2

    .line 29
    .line 30
    sub-int/2addr v1, v0

    .line 31
    iget p1, p1, Lpjk;->h:I

    .line 32
    .line 33
    invoke-virtual {p0}, Landroid/graphics/Rect;->centerY()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    div-int/lit8 p1, p1, 0x2

    .line 38
    .line 39
    add-int/2addr p0, p1

    .line 40
    new-instance p1, Landroid/graphics/Point;

    .line 41
    .line 42
    invoke-direct {p1, v1, p0}, Landroid/graphics/Point;-><init>(II)V

    .line 43
    .line 44
    .line 45
    move-object v1, p1

    .line 46
    return-object v1

    .line 47
    :cond_0
    iget v1, p0, Lmrj;->k:I

    .line 48
    .line 49
    const v3, 0x7f04014c

    .line 50
    .line 51
    .line 52
    invoke-static {v2, v3, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    const/4 v4, 0x3

    .line 57
    invoke-static {v0, v4}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    iget-object v4, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 62
    .line 63
    if-eqz v4, :cond_1

    .line 64
    .line 65
    iget v4, v0, Landroid/graphics/Rect;->top:I

    .line 66
    .line 67
    iget-object v5, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 68
    .line 69
    iget v5, v5, Landroid/graphics/Rect;->top:I

    .line 70
    .line 71
    if-eq v4, v5, :cond_2

    .line 72
    .line 73
    :cond_1
    iput-object v0, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 74
    .line 75
    :cond_2
    iget-object v0, p1, Lpjk;->b:Landroid/graphics/Rect;

    .line 76
    .line 77
    iget v4, p1, Lpjk;->i:I

    .line 78
    .line 79
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 80
    .line 81
    sub-int/2addr v0, v4

    .line 82
    iget-object v4, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 83
    .line 84
    if-nez v4, :cond_3

    .line 85
    .line 86
    iget p0, p1, Lpjk;->e:I

    .line 87
    .line 88
    new-instance v1, Landroid/graphics/Point;

    .line 89
    .line 90
    invoke-direct {v1, p0, v0}, Landroid/graphics/Point;-><init>(II)V

    .line 91
    .line 92
    .line 93
    return-object v1

    .line 94
    :cond_3
    iget v0, p1, Lpjk;->h:I

    .line 95
    .line 96
    iget v5, v4, Landroid/graphics/Rect;->bottom:I

    .line 97
    .line 98
    add-int/2addr v5, v0

    .line 99
    add-int/2addr v5, v3

    .line 100
    iget-object p1, p1, Lpjk;->a:Landroid/graphics/Rect;

    .line 101
    .line 102
    new-instance v6, Landroid/graphics/Rect;

    .line 103
    .line 104
    iget v7, p1, Landroid/graphics/Rect;->left:I

    .line 105
    .line 106
    iget v8, p1, Landroid/graphics/Rect;->top:I

    .line 107
    .line 108
    const/4 v9, 0x0

    .line 109
    invoke-static {v9, v8}, Ljava/lang/Math;->max(II)I

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    iget v10, p1, Landroid/graphics/Rect;->right:I

    .line 114
    .line 115
    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    .line 116
    .line 117
    invoke-direct {v6, v7, v8, v10, p1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 118
    .line 119
    .line 120
    iget p1, v6, Landroid/graphics/Rect;->bottom:I

    .line 121
    .line 122
    const/4 v7, 0x1

    .line 123
    if-gt v5, p1, :cond_5

    .line 124
    .line 125
    iget-boolean p1, p0, Lmrj;->g:Z

    .line 126
    .line 127
    if-eqz p1, :cond_4

    .line 128
    .line 129
    iget-boolean p1, p0, Lmrj;->i:Z

    .line 130
    .line 131
    if-eqz p1, :cond_5

    .line 132
    .line 133
    :cond_4
    move v0, v7

    .line 134
    move p1, v9

    .line 135
    goto :goto_1

    .line 136
    :cond_5
    iget p1, v4, Landroid/graphics/Rect;->top:I

    .line 137
    .line 138
    sub-int/2addr p1, v0

    .line 139
    sub-int/2addr p1, v3

    .line 140
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 141
    .line 142
    if-lt p1, v5, :cond_6

    .line 143
    .line 144
    iget p1, v4, Landroid/graphics/Rect;->top:I

    .line 145
    .line 146
    sub-int v5, p1, v3

    .line 147
    .line 148
    move p1, v9

    .line 149
    goto :goto_0

    .line 150
    :cond_6
    iget p1, v6, Landroid/graphics/Rect;->top:I

    .line 151
    .line 152
    add-int v5, p1, v0

    .line 153
    .line 154
    move p1, v7

    .line 155
    :goto_0
    move v0, p1

    .line 156
    :goto_1
    if-eq v7, p1, :cond_7

    .line 157
    .line 158
    move v1, v9

    .line 159
    :cond_7
    const p1, 0x7f04014b

    .line 160
    .line 161
    .line 162
    invoke-static {v2, p1, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 163
    .line 164
    .line 165
    move-result p1

    .line 166
    iget v1, v4, Landroid/graphics/Rect;->right:I

    .line 167
    .line 168
    add-int/2addr v1, p1

    .line 169
    invoke-virtual {p0}, Lmrj;->b()I

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    add-int/2addr v2, v1

    .line 174
    iget v3, v6, Landroid/graphics/Rect;->right:I

    .line 175
    .line 176
    if-gt v2, v3, :cond_8

    .line 177
    .line 178
    iget-boolean v2, p0, Lmrj;->g:Z

    .line 179
    .line 180
    if-eqz v2, :cond_a

    .line 181
    .line 182
    iget-boolean v2, p0, Lmrj;->h:Z

    .line 183
    .line 184
    if-eqz v2, :cond_a

    .line 185
    .line 186
    :cond_8
    iget v1, v4, Landroid/graphics/Rect;->left:I

    .line 187
    .line 188
    invoke-virtual {p0}, Lmrj;->b()I

    .line 189
    .line 190
    .line 191
    move-result v2

    .line 192
    sub-int/2addr v1, v2

    .line 193
    sub-int/2addr v1, p1

    .line 194
    iget v2, v6, Landroid/graphics/Rect;->left:I

    .line 195
    .line 196
    if-lt v1, v2, :cond_9

    .line 197
    .line 198
    iget v1, v4, Landroid/graphics/Rect;->left:I

    .line 199
    .line 200
    invoke-virtual {p0}, Lmrj;->b()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    sub-int/2addr v1, v2

    .line 205
    sub-int/2addr v1, p1

    .line 206
    goto :goto_2

    .line 207
    :cond_9
    iget v1, v6, Landroid/graphics/Rect;->left:I

    .line 208
    .line 209
    :cond_a
    :goto_2
    invoke-virtual {p0}, Lmrj;->b()I

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    add-int/2addr p1, v1

    .line 214
    iget v2, v6, Landroid/graphics/Rect;->right:I

    .line 215
    .line 216
    if-le p1, v2, :cond_b

    .line 217
    .line 218
    iget p1, v6, Landroid/graphics/Rect;->right:I

    .line 219
    .line 220
    invoke-virtual {p0}, Lmrj;->b()I

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    sub-int v1, p1, v1

    .line 225
    .line 226
    :cond_b
    iget-object p1, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 227
    .line 228
    if-eqz p1, :cond_d

    .line 229
    .line 230
    iget p1, p1, Landroid/graphics/Rect;->left:I

    .line 231
    .line 232
    if-ge v1, p1, :cond_c

    .line 233
    .line 234
    move v9, v7

    .line 235
    :cond_c
    iput-boolean v9, p0, Lmrj;->h:Z

    .line 236
    .line 237
    iput-boolean v0, p0, Lmrj;->i:Z

    .line 238
    .line 239
    iput-boolean v7, p0, Lmrj;->g:Z

    .line 240
    .line 241
    :cond_d
    new-instance p0, Landroid/graphics/Point;

    .line 242
    .line 243
    invoke-direct {p0, v1, v5}, Landroid/graphics/Point;-><init>(II)V

    .line 244
    .line 245
    .line 246
    move-object v1, p0

    .line 247
    :cond_e
    return-object v1
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmrj;->e:Landroid/graphics/Rect;

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lmrj;->g:Z

    .line 6
    .line 7
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    const-string p2, "atCursorCustomization"

    .line 2
    .line 3
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p2, Ljava/lang/StringBuilder;

    .line 7
    .line 8
    const-string v0, "useFloatingPanelKeyboardMode="

    .line 9
    .line 10
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-boolean p0, p0, Lmrj;->a:Z

    .line 14
    .line 15
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 26
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lmrj;->d:Z

    .line 2
    .line 3
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lmrj;->d:Z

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

.method public final g()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lmrj;->f:Z

    .line 2
    .line 3
    return p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
