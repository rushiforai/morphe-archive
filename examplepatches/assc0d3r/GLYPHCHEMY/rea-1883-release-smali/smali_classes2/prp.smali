.class public final Lprp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpud;


# instance fields
.field public a:Z

.field private final b:Lpro;

.field private final c:Lqhw;

.field private final d:Lpri;

.field private e:Landroid/graphics/Rect;

.field private f:Z

.field private g:Landroid/view/View;


# direct methods
.method public constructor <init>(Lpro;Lqhw;Lpri;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lprp;->e:Landroid/graphics/Rect;

    .line 10
    .line 11
    iput-object p1, p0, Lprp;->b:Lpro;

    .line 12
    .line 13
    iput-object p2, p0, Lprp;->c:Lqhw;

    .line 14
    .line 15
    iput-object p3, p0, Lprp;->d:Lpri;

    .line 16
    .line 17
    if-eqz p3, :cond_0

    .line 18
    .line 19
    iput-object p0, p3, Lpri;->f:Lprp;

    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method private final g()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lprp;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lprp;->g:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Lprp;->g:Landroid/view/View;

    .line 15
    .line 16
    invoke-static {v1, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 17
    .line 18
    .line 19
    iget v1, v0, Landroid/graphics/Rect;->left:I

    .line 20
    .line 21
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 22
    .line 23
    iget-object v2, p0, Lprp;->g:Landroid/view/View;

    .line 24
    .line 25
    iget-object v3, p0, Lprp;->e:Landroid/graphics/Rect;

    .line 26
    .line 27
    const/4 v4, 0x1

    .line 28
    invoke-static {v2, v1, v0, v3, v4}, Lpvr;->i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    iget-object p0, p0, Lprp;->b:Lpro;

    .line 33
    .line 34
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 35
    .line 36
    sub-int/2addr v3, v1

    .line 37
    iget v1, v2, Landroid/graphics/Point;->y:I

    .line 38
    .line 39
    sub-int/2addr v1, v0

    .line 40
    invoke-interface {p0, v3, v1, v4}, Lpro;->f(IIZ)V

    .line 41
    .line 42
    .line 43
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lprp;->g()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lprp;->b:Lpro;

    .line 5
    .line 6
    invoke-interface {v0}, Lpro;->h()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lprp;->d:Lpri;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lpri;->a()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lprp;->b:Lpro;

    .line 2
    .line 3
    invoke-interface {v0}, Lpro;->c()Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iput-object v1, p0, Lprp;->e:Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-interface {v0}, Lpro;->e()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iput-object v1, p0, Lprp;->g:Landroid/view/View;

    .line 14
    .line 15
    invoke-interface {v0}, Lpro;->A()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iput-boolean v0, p0, Lprp;->f:Z

    .line 20
    .line 21
    iget-object p0, p0, Lprp;->g:Landroid/view/View;

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    const/4 v0, 0x1

    .line 26
    invoke-static {p0, v0}, Ltrw;->z(Landroid/view/View;Z)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lprp;->g()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lprp;->a:Z

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iput-boolean v1, p0, Lprp;->a:Z

    .line 10
    .line 11
    iget-object v0, p0, Lprp;->d:Lpri;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Lpri;->a()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v0, p0, Lprp;->b:Lpro;

    .line 19
    .line 20
    invoke-interface {v0}, Lpro;->g()V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object v0, p0, Lprp;->d:Lpri;

    .line 25
    .line 26
    if-eqz v0, :cond_2

    .line 27
    .line 28
    new-instance v2, Lpog;

    .line 29
    .line 30
    const/16 v3, 0x8

    .line 31
    .line 32
    invoke-direct {v2, p0, v3}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v2}, Lpri;->b(Ljava/lang/Runnable;)V

    .line 36
    .line 37
    .line 38
    :cond_2
    iget-object v0, p0, Lprp;->b:Lpro;

    .line 39
    .line 40
    invoke-interface {v0}, Lpro;->o()V

    .line 41
    .line 42
    .line 43
    :goto_0
    iget-object p0, p0, Lprp;->g:Landroid/view/View;

    .line 44
    .line 45
    if-eqz p0, :cond_3

    .line 46
    .line 47
    invoke-static {p0, v1}, Ltrw;->z(Landroid/view/View;Z)V

    .line 48
    .line 49
    .line 50
    :cond_3
    return-void
.end method

.method public final d(II)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lprp;->g:Landroid/view/View;

    .line 8
    .line 9
    if-eqz v3, :cond_6

    .line 10
    .line 11
    new-instance v3, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-object v4, v0, Lprp;->g:Landroid/view/View;

    .line 17
    .line 18
    invoke-static {v4, v3}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 19
    .line 20
    .line 21
    iget v4, v3, Landroid/graphics/Rect;->left:I

    .line 22
    .line 23
    iget v5, v3, Landroid/graphics/Rect;->top:I

    .line 24
    .line 25
    iget-object v6, v0, Lprp;->g:Landroid/view/View;

    .line 26
    .line 27
    add-int v7, v4, v1

    .line 28
    .line 29
    add-int v8, v5, v2

    .line 30
    .line 31
    iget-object v9, v0, Lprp;->e:Landroid/graphics/Rect;

    .line 32
    .line 33
    const/4 v10, 0x0

    .line 34
    invoke-static {v6, v7, v8, v9, v10}, Lpvr;->i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    iget-boolean v7, v0, Lprp;->f:Z

    .line 43
    .line 44
    iget-object v9, v0, Lprp;->b:Lpro;

    .line 45
    .line 46
    const/4 v10, 0x1

    .line 47
    if-eqz v7, :cond_0

    .line 48
    .line 49
    invoke-interface {v9, v1, v2, v10}, Lpro;->f(IIZ)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget v1, v6, Landroid/graphics/Point;->x:I

    .line 54
    .line 55
    sub-int/2addr v1, v4

    .line 56
    iget v2, v6, Landroid/graphics/Point;->y:I

    .line 57
    .line 58
    sub-int/2addr v2, v5

    .line 59
    invoke-interface {v9, v1, v2, v10}, Lpro;->f(IIZ)V

    .line 60
    .line 61
    .line 62
    :goto_0
    iget v1, v6, Landroid/graphics/Point;->y:I

    .line 63
    .line 64
    add-int/2addr v1, v3

    .line 65
    iget-boolean v2, v0, Lprp;->f:Z

    .line 66
    .line 67
    if-eqz v2, :cond_1

    .line 68
    .line 69
    add-int v1, v8, v3

    .line 70
    .line 71
    :cond_1
    iget-object v2, v0, Lprp;->b:Lpro;

    .line 72
    .line 73
    invoke-interface {v2}, Lpro;->a()I

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    invoke-interface {v2}, Lpro;->B()Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_2

    .line 82
    .line 83
    invoke-static {}, Ltsh;->a()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    add-int/2addr v3, v4

    .line 88
    :cond_2
    iget-object v4, v0, Lprp;->e:Landroid/graphics/Rect;

    .line 89
    .line 90
    iget v4, v4, Landroid/graphics/Rect;->bottom:I

    .line 91
    .line 92
    sub-int/2addr v4, v1

    .line 93
    if-gt v4, v3, :cond_5

    .line 94
    .line 95
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    if-nez v3, :cond_5

    .line 100
    .line 101
    iget-object v3, v0, Lprp;->g:Landroid/view/View;

    .line 102
    .line 103
    if-eqz v3, :cond_5

    .line 104
    .line 105
    iget-object v4, v0, Lprp;->d:Lpri;

    .line 106
    .line 107
    if-eqz v4, :cond_5

    .line 108
    .line 109
    invoke-interface {v2}, Lpro;->B()Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    iget-object v1, v4, Lpri;->c:Landroid/view/View;

    .line 114
    .line 115
    if-nez v1, :cond_3

    .line 116
    .line 117
    iget-object v1, v4, Lpri;->b:Lqxf;

    .line 118
    .line 119
    const v2, 0x7f0e0135

    .line 120
    .line 121
    .line 122
    invoke-interface {v1, v2}, Lqxf;->c(I)Landroid/view/View;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    iput-object v1, v4, Lpri;->c:Landroid/view/View;

    .line 127
    .line 128
    iget-object v1, v4, Lpri;->c:Landroid/view/View;

    .line 129
    .line 130
    if-eqz v1, :cond_3

    .line 131
    .line 132
    iget-object v1, v4, Lpri;->d:Landroid/content/Context;

    .line 133
    .line 134
    const v2, 0x7f02001d

    .line 135
    .line 136
    .line 137
    invoke-static {v1, v2}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    iput-object v1, v4, Lpri;->e:Landroid/animation/Animator;

    .line 142
    .line 143
    iget-object v1, v4, Lpri;->e:Landroid/animation/Animator;

    .line 144
    .line 145
    iget-object v2, v4, Lpri;->c:Landroid/view/View;

    .line 146
    .line 147
    invoke-virtual {v1, v2}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    iget-object v1, v4, Lpri;->e:Landroid/animation/Animator;

    .line 151
    .line 152
    new-instance v2, Lprg;

    .line 153
    .line 154
    invoke-direct {v2, v4, v3}, Lprg;-><init>(Lpri;Landroid/view/View;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v1, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 158
    .line 159
    .line 160
    :cond_3
    iget-object v11, v4, Lpri;->b:Lqxf;

    .line 161
    .line 162
    iget-object v1, v4, Lpri;->c:Landroid/view/View;

    .line 163
    .line 164
    if-eqz v1, :cond_6

    .line 165
    .line 166
    invoke-interface {v11, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-nez v1, :cond_6

    .line 171
    .line 172
    if-eq v10, v0, :cond_4

    .line 173
    .line 174
    const/16 v0, 0x2046

    .line 175
    .line 176
    goto :goto_1

    .line 177
    :cond_4
    const v0, 0xa146

    .line 178
    .line 179
    .line 180
    :goto_1
    move v14, v0

    .line 181
    iget-object v12, v4, Lpri;->c:Landroid/view/View;

    .line 182
    .line 183
    invoke-interface {v11}, Lqxf;->a()Landroid/view/View;

    .line 184
    .line 185
    .line 186
    move-result-object v13

    .line 187
    const/16 v16, 0x0

    .line 188
    .line 189
    iget-object v0, v4, Lpri;->e:Landroid/animation/Animator;

    .line 190
    .line 191
    const/4 v15, 0x0

    .line 192
    move-object/from16 v17, v0

    .line 193
    .line 194
    invoke-static/range {v11 .. v17}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 195
    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_5
    iget-object v2, v0, Lprp;->e:Landroid/graphics/Rect;

    .line 199
    .line 200
    iget v2, v2, Landroid/graphics/Rect;->bottom:I

    .line 201
    .line 202
    sub-int/2addr v2, v1

    .line 203
    if-lez v2, :cond_6

    .line 204
    .line 205
    iget-object v1, v0, Lprp;->d:Lpri;

    .line 206
    .line 207
    if-eqz v1, :cond_6

    .line 208
    .line 209
    new-instance v2, Lpog;

    .line 210
    .line 211
    const/16 v3, 0x9

    .line 212
    .line 213
    invoke-direct {v2, v0, v3}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v1, v2}, Lpri;->b(Ljava/lang/Runnable;)V

    .line 217
    .line 218
    .line 219
    :cond_6
    :goto_2
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Lprp;->b:Lpro;

    .line 2
    .line 3
    invoke-interface {p0}, Lpro;->s()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lprp;->b:Lpro;

    .line 2
    .line 3
    invoke-interface {p0}, Lpro;->t()V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    return p0
.end method
