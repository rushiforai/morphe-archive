.class public final Lprx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public a:F

.field public b:F

.field public c:I

.field public d:I

.field final synthetic e:Lpry;

.field private f:F

.field private g:F

.field private final h:I

.field private final i:I

.field private final j:Landroid/graphics/Rect;

.field private k:I

.field private l:I

.field private m:I

.field private n:I

.field private o:F

.field private p:F

.field private final q:Z

.field private r:Landroid/view/PointerIcon;

.field private s:Z


# direct methods
.method public constructor <init>(Lpry;II)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lprx;->e:Lpry;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v0, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lprx;->j:Landroid/graphics/Rect;

    .line 15
    .line 16
    iput p2, p0, Lprx;->h:I

    .line 17
    .line 18
    iput p3, p0, Lprx;->i:I

    .line 19
    .line 20
    iget-boolean p1, p1, Lpry;->e:Z

    .line 21
    .line 22
    const/4 p2, 0x0

    .line 23
    if-nez p1, :cond_0

    .line 24
    .line 25
    invoke-static {}, Lskm;->h()Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    const/4 p2, 0x1

    .line 32
    :cond_0
    iput-boolean p2, p0, Lprx;->q:Z

    .line 33
    .line 34
    return-void
.end method

.method private static b(FF)F
    .locals 4

    .line 1
    const/high16 v0, 0x40800000    # 4.0f

    .line 2
    .line 3
    mul-float/2addr p1, v0

    .line 4
    div-float p1, p0, p1

    .line 5
    .line 6
    const/high16 v0, 0x3f800000    # 1.0f

    .line 7
    .line 8
    sub-float/2addr v0, p1

    .line 9
    float-to-double v0, v0

    .line 10
    const-wide/high16 v2, 0x4008000000000000L    # 3.0

    .line 11
    .line 12
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->pow(DD)D

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    double-to-float p1, v0

    .line 17
    mul-float/2addr p1, p0

    .line 18
    return p1
.end method

.method private static c(FFF)F
    .locals 1

    .line 1
    cmpg-float v0, p0, p1

    .line 2
    .line 3
    if-gez v0, :cond_0

    .line 4
    .line 5
    const p2, 0x3e99999a    # 0.3f

    .line 6
    .line 7
    .line 8
    mul-float/2addr p2, p1

    .line 9
    sub-float v0, p1, p2

    .line 10
    .line 11
    invoke-static {p0, v0}, Ljava/lang/Math;->max(FF)F

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    sub-float p0, p1, p0

    .line 16
    .line 17
    invoke-static {p0, p2}, Lprx;->b(FF)F

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    sub-float/2addr p1, p0

    .line 22
    invoke-static {v0, p1}, Ljava/lang/Math;->max(FF)F

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    cmpl-float p1, p0, p2

    .line 28
    .line 29
    if-lez p1, :cond_1

    .line 30
    .line 31
    const p1, 0x3e4ccccd    # 0.2f

    .line 32
    .line 33
    .line 34
    mul-float/2addr p1, p2

    .line 35
    add-float v0, p2, p1

    .line 36
    .line 37
    invoke-static {p0, v0}, Ljava/lang/Math;->min(FF)F

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    sub-float/2addr p0, p2

    .line 42
    invoke-static {p0, p1}, Lprx;->b(FF)F

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    add-float/2addr p2, p0

    .line 47
    invoke-static {v0, p2}, Ljava/lang/Math;->min(FF)F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    :cond_1
    :goto_0
    return p0
.end method

.method private final d(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lprx;->e:Lpry;

    .line 2
    .line 3
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Landroid/view/View;->setPressed(Z)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Landroid/view/View;->setPressed(Z)V

    .line 15
    .line 16
    .line 17
    :cond_1
    iget-object v0, p0, Lpry;->T:Landroid/view/View;

    .line 18
    .line 19
    if-eqz v0, :cond_2

    .line 20
    .line 21
    invoke-virtual {v0, p1}, Landroid/view/View;->setPressed(Z)V

    .line 22
    .line 23
    .line 24
    :cond_2
    iget-object p0, p0, Lpry;->U:Landroid/view/View;

    .line 25
    .line 26
    if-eqz p0, :cond_3

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Landroid/view/View;->setPressed(Z)V

    .line 29
    .line 30
    .line 31
    :cond_3
    return-void
.end method

.method private final e(Landroid/view/View;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lprx;->e:Lpry;

    .line 2
    .line 3
    iget-boolean v1, v0, Lpry;->e:Z

    .line 4
    .line 5
    if-eqz v1, :cond_4

    .line 6
    .line 7
    iget-object v1, p0, Lprx;->r:Landroid/view/PointerIcon;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Landroid/view/PointerIcon;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iput-object v1, p0, Lprx;->r:Landroid/view/PointerIcon;

    .line 16
    .line 17
    :cond_0
    if-nez p2, :cond_1

    .line 18
    .line 19
    iget-object p0, v0, Lpry;->w:Landroid/content/Context;

    .line 20
    .line 21
    const/16 p2, 0x3f4

    .line 22
    .line 23
    invoke-static {p0, p2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;I)Landroid/view/PointerIcon;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    :cond_1
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Landroid/view/PointerIcon;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-nez p0, :cond_2

    .line 36
    .line 37
    invoke-static {p1, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Landroid/view/PointerIcon;)V

    .line 38
    .line 39
    .line 40
    :cond_2
    iget-object p0, v0, Lpry;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 41
    .line 42
    if-eqz p0, :cond_3

    .line 43
    .line 44
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->getPointerIcon()Landroid/view/PointerIcon;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-static {p0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-nez p0, :cond_3

    .line 53
    .line 54
    iget-object p0, v0, Lpry;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 55
    .line 56
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setPointerIcon(Landroid/view/PointerIcon;)V

    .line 57
    .line 58
    .line 59
    :cond_3
    iget-object p0, v0, Lpry;->M:Landroid/view/View;

    .line 60
    .line 61
    if-eqz p0, :cond_4

    .line 62
    .line 63
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Landroid/view/PointerIcon;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-static {p0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    if-nez p0, :cond_4

    .line 72
    .line 73
    iget-object p0, v0, Lpry;->M:Landroid/view/View;

    .line 74
    .line 75
    invoke-static {p0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Landroid/view/PointerIcon;)V

    .line 76
    .line 77
    .line 78
    :cond_4
    return-void
.end method

.method private final f(FF)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lprx;->e:Lpry;

    .line 2
    .line 3
    iget v1, v0, Lpry;->q:I

    .line 4
    .line 5
    int-to-float v1, v1

    .line 6
    cmpg-float v1, p1, v1

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    if-gez v1, :cond_0

    .line 11
    .line 12
    iget v1, v0, Lpry;->r:I

    .line 13
    .line 14
    int-to-float v1, v1

    .line 15
    cmpl-float p1, p1, v1

    .line 16
    .line 17
    if-lez p1, :cond_0

    .line 18
    .line 19
    move p1, v2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move p1, v3

    .line 22
    :goto_0
    iget v1, v0, Lpry;->s:I

    .line 23
    .line 24
    int-to-float v1, v1

    .line 25
    cmpg-float v1, p2, v1

    .line 26
    .line 27
    if-gez v1, :cond_1

    .line 28
    .line 29
    iget v1, v0, Lpry;->t:I

    .line 30
    .line 31
    int-to-float v1, v1

    .line 32
    cmpl-float p2, p2, v1

    .line 33
    .line 34
    if-lez p2, :cond_1

    .line 35
    .line 36
    move p2, v2

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move p2, v3

    .line 39
    :goto_1
    iget-boolean v0, v0, Lpry;->e:Z

    .line 40
    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    if-eqz p1, :cond_5

    .line 44
    .line 45
    if-eqz p2, :cond_5

    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_2
    iget v0, p0, Lprx;->h:I

    .line 49
    .line 50
    const/4 v1, -0x1

    .line 51
    if-ne v0, v1, :cond_3

    .line 52
    .line 53
    move v2, p2

    .line 54
    goto :goto_2

    .line 55
    :cond_3
    iget p0, p0, Lprx;->i:I

    .line 56
    .line 57
    if-ne p0, v1, :cond_4

    .line 58
    .line 59
    move v2, p1

    .line 60
    goto :goto_2

    .line 61
    :cond_4
    if-nez p1, :cond_6

    .line 62
    .line 63
    if-nez p2, :cond_6

    .line 64
    .line 65
    :cond_5
    move v2, v3

    .line 66
    :cond_6
    :goto_2
    return v2
.end method


# virtual methods
.method public final a(FFZ)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lpry;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lxhd;

    .line 12
    .line 13
    const/16 v3, 0x1d3

    .line 14
    .line 15
    const-string v4, "FloatingKeyboardEditingViewHelper.java"

    .line 16
    .line 17
    const-string v5, "com/google/android/libraries/inputmethod/keyboardmode/FloatingKeyboardEditingViewHelper$KeyboardEditingViewExpandListener"

    .line 18
    .line 19
    const-string v6, "setWidthAndHeightToKeyboard"

    .line 20
    .line 21
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lxhd;

    .line 26
    .line 27
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    invoke-static/range {p2 .. p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    iget v3, v0, Lprx;->m:I

    .line 36
    .line 37
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    iget v3, v0, Lprx;->n:I

    .line 42
    .line 43
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    const-string v3, "Setting newWidth %s, newHeight %s to keyboard with initial width %s, initial height %s"

    .line 48
    .line 49
    invoke-interface/range {v2 .. v7}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Lprx;->e:Lpry;

    .line 53
    .line 54
    iget v3, v2, Lpry;->h:I

    .line 55
    .line 56
    if-nez v3, :cond_0

    .line 57
    .line 58
    iget v3, v2, Lpry;->m:I

    .line 59
    .line 60
    :cond_0
    iget v4, v2, Lpry;->y:I

    .line 61
    .line 62
    iget v5, v2, Lpry;->x:I

    .line 63
    .line 64
    iget v6, v2, Lpry;->n:I

    .line 65
    .line 66
    iget v7, v2, Lpry;->u:I

    .line 67
    .line 68
    int-to-float v7, v7

    .line 69
    div-float v7, v1, v7

    .line 70
    .line 71
    add-int v8, v5, v4

    .line 72
    .line 73
    add-int/2addr v8, v3

    .line 74
    add-int/2addr v8, v6

    .line 75
    int-to-float v3, v8

    .line 76
    div-float v3, p2, v3

    .line 77
    .line 78
    invoke-static {v7, v3}, Ljava/lang/Math;->min(FF)F

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    const/high16 v7, 0x3f800000    # 1.0f

    .line 83
    .line 84
    invoke-static {v7, v3}, Ljava/lang/Math;->min(FF)F

    .line 85
    .line 86
    .line 87
    move-result v10

    .line 88
    iget-object v3, v2, Lpry;->j:Landroid/view/View;

    .line 89
    .line 90
    if-eqz v3, :cond_1

    .line 91
    .line 92
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 93
    .line 94
    .line 95
    move-result v8

    .line 96
    if-nez v8, :cond_1

    .line 97
    .line 98
    float-to-double v8, v10

    .line 99
    invoke-static {v8, v9}, Ljava/lang/Math;->sqrt(D)D

    .line 100
    .line 101
    .line 102
    move-result-wide v8

    .line 103
    double-to-float v8, v8

    .line 104
    goto :goto_0

    .line 105
    :cond_1
    move v8, v10

    .line 106
    :goto_0
    const/high16 v9, -0x40800000    # -1.0f

    .line 107
    .line 108
    const/4 v15, 0x0

    .line 109
    if-eqz v3, :cond_5

    .line 110
    .line 111
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 112
    .line 113
    .line 114
    move-result v11

    .line 115
    if-nez v11, :cond_5

    .line 116
    .line 117
    iget v11, v0, Lprx;->p:F

    .line 118
    .line 119
    cmpl-float v11, v11, v15

    .line 120
    .line 121
    if-lez v11, :cond_5

    .line 122
    .line 123
    iget-object v9, v2, Lpry;->i:Landroid/view/View;

    .line 124
    .line 125
    if-eqz v9, :cond_4

    .line 126
    .line 127
    invoke-virtual {v9}, Landroid/view/View;->isShown()Z

    .line 128
    .line 129
    .line 130
    move-result v7

    .line 131
    if-eqz v7, :cond_2

    .line 132
    .line 133
    int-to-float v5, v5

    .line 134
    mul-float/2addr v5, v8

    .line 135
    goto :goto_1

    .line 136
    :cond_2
    move v5, v15

    .line 137
    :goto_1
    iget v7, v0, Lprx;->o:F

    .line 138
    .line 139
    cmpl-float v7, v7, v15

    .line 140
    .line 141
    if-lez v7, :cond_3

    .line 142
    .line 143
    iget-object v7, v2, Lpry;->g:Landroid/view/View;

    .line 144
    .line 145
    if-eqz v7, :cond_3

    .line 146
    .line 147
    invoke-virtual {v2}, Lpry;->v()Z

    .line 148
    .line 149
    .line 150
    move-result v9

    .line 151
    if-eqz v9, :cond_3

    .line 152
    .line 153
    iget v9, v0, Lprx;->o:F

    .line 154
    .line 155
    check-cast v7, Ltpy;

    .line 156
    .line 157
    iget v7, v7, Ltob;->m:F

    .line 158
    .line 159
    div-float/2addr v9, v7

    .line 160
    mul-float/2addr v9, v8

    .line 161
    goto :goto_2

    .line 162
    :cond_3
    iget v7, v2, Lpry;->m:I

    .line 163
    .line 164
    int-to-float v9, v7

    .line 165
    :goto_2
    sub-float v5, p2, v5

    .line 166
    .line 167
    int-to-float v4, v4

    .line 168
    mul-float/2addr v4, v10

    .line 169
    int-to-float v7, v6

    .line 170
    sub-float/2addr v5, v9

    .line 171
    sub-float/2addr v5, v7

    .line 172
    div-float v7, v5, v4

    .line 173
    .line 174
    :cond_4
    move v11, v7

    .line 175
    goto :goto_3

    .line 176
    :cond_5
    move v11, v9

    .line 177
    :goto_3
    invoke-virtual {v2}, Lpry;->v()Z

    .line 178
    .line 179
    .line 180
    move-result v4

    .line 181
    const/4 v5, 0x0

    .line 182
    if-eqz v4, :cond_6

    .line 183
    .line 184
    iget v4, v0, Lprx;->o:F

    .line 185
    .line 186
    cmpl-float v4, v4, v15

    .line 187
    .line 188
    if-lez v4, :cond_6

    .line 189
    .line 190
    const/4 v4, 0x1

    .line 191
    goto :goto_4

    .line 192
    :cond_6
    move v4, v5

    .line 193
    :goto_4
    iget-boolean v7, v0, Lprx;->s:Z

    .line 194
    .line 195
    if-ne v4, v7, :cond_d

    .line 196
    .line 197
    iget-object v8, v2, Lpry;->D:Lptd;

    .line 198
    .line 199
    float-to-double v12, v1

    .line 200
    invoke-static {v12, v13}, Ljava/lang/Math;->ceil(D)D

    .line 201
    .line 202
    .line 203
    move-result-wide v12

    .line 204
    double-to-int v9, v12

    .line 205
    const/4 v12, 0x0

    .line 206
    const/4 v13, 0x0

    .line 207
    move/from16 v14, p3

    .line 208
    .line 209
    invoke-interface/range {v8 .. v14}, Lptd;->K(IFFIIZ)V

    .line 210
    .line 211
    .line 212
    iget-object v1, v2, Lpry;->z:Landroid/view/View;

    .line 213
    .line 214
    if-eqz v1, :cond_d

    .line 215
    .line 216
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    iget-object v4, v2, Lpry;->z:Landroid/view/View;

    .line 221
    .line 222
    iget-object v7, v2, Lpry;->v:Landroid/graphics/Rect;

    .line 223
    .line 224
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    .line 225
    .line 226
    .line 227
    move-result v9

    .line 228
    const/high16 v10, -0x80000000

    .line 229
    .line 230
    invoke-static {v9, v10}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 231
    .line 232
    .line 233
    move-result v9

    .line 234
    if-eqz v1, :cond_7

    .line 235
    .line 236
    iget v11, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_7
    move v11, v5

    .line 240
    :goto_5
    invoke-static {v9, v5, v11}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 241
    .line 242
    .line 243
    move-result v9

    .line 244
    invoke-virtual {v7}, Landroid/graphics/Rect;->height()I

    .line 245
    .line 246
    .line 247
    move-result v7

    .line 248
    invoke-static {v7, v10}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 249
    .line 250
    .line 251
    move-result v7

    .line 252
    if-eqz v1, :cond_8

    .line 253
    .line 254
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 255
    .line 256
    goto :goto_6

    .line 257
    :cond_8
    move v1, v5

    .line 258
    :goto_6
    invoke-static {v7, v5, v1}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    invoke-virtual {v4, v9, v1}, Landroid/view/View;->measure(II)V

    .line 263
    .line 264
    .line 265
    iget-object v1, v2, Lpry;->z:Landroid/view/View;

    .line 266
    .line 267
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 268
    .line 269
    .line 270
    move-result v1

    .line 271
    int-to-float v1, v1

    .line 272
    iget-object v4, v2, Lpry;->z:Landroid/view/View;

    .line 273
    .line 274
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredHeight()I

    .line 275
    .line 276
    .line 277
    move-result v4

    .line 278
    int-to-float v4, v4

    .line 279
    iget v7, v2, Lpry;->m:I

    .line 280
    .line 281
    add-int/2addr v6, v7

    .line 282
    int-to-float v6, v6

    .line 283
    cmpg-float v6, v4, v6

    .line 284
    .line 285
    if-lez v6, :cond_d

    .line 286
    .line 287
    iget-object v6, v2, Lpry;->g:Landroid/view/View;

    .line 288
    .line 289
    if-eqz v6, :cond_9

    .line 290
    .line 291
    invoke-virtual {v2}, Lpry;->v()Z

    .line 292
    .line 293
    .line 294
    move-result v2

    .line 295
    if-eqz v2, :cond_9

    .line 296
    .line 297
    invoke-virtual {v6}, Landroid/view/View;->getMeasuredHeight()I

    .line 298
    .line 299
    .line 300
    move-result v2

    .line 301
    int-to-float v2, v2

    .line 302
    goto :goto_7

    .line 303
    :cond_9
    move v2, v15

    .line 304
    :goto_7
    iput v2, v0, Lprx;->o:F

    .line 305
    .line 306
    if-eqz v3, :cond_a

    .line 307
    .line 308
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    int-to-float v15, v2

    .line 313
    :cond_a
    iput v15, v0, Lprx;->p:F

    .line 314
    .line 315
    iget v2, v0, Lprx;->h:I

    .line 316
    .line 317
    const/4 v3, -0x1

    .line 318
    if-ne v2, v3, :cond_b

    .line 319
    .line 320
    move v2, v5

    .line 321
    goto :goto_8

    .line 322
    :cond_b
    iget v6, v0, Lprx;->a:F

    .line 323
    .line 324
    sub-float/2addr v6, v1

    .line 325
    int-to-float v2, v2

    .line 326
    mul-float/2addr v6, v2

    .line 327
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 328
    .line 329
    .line 330
    move-result v2

    .line 331
    :goto_8
    iget v6, v0, Lprx;->i:I

    .line 332
    .line 333
    if-eq v6, v3, :cond_c

    .line 334
    .line 335
    iget v3, v0, Lprx;->b:F

    .line 336
    .line 337
    sub-float v3, v4, v3

    .line 338
    .line 339
    int-to-float v5, v6

    .line 340
    mul-float/2addr v3, v5

    .line 341
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 342
    .line 343
    .line 344
    move-result v5

    .line 345
    :cond_c
    move/from16 v14, p3

    .line 346
    .line 347
    invoke-interface {v8, v2, v5, v14}, Lptd;->f(IIZ)V

    .line 348
    .line 349
    .line 350
    iput v1, v0, Lprx;->a:F

    .line 351
    .line 352
    iput v4, v0, Lprx;->b:F

    .line 353
    .line 354
    :cond_d
    return-void
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, -0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    const/4 v4, 0x0

    .line 16
    const/4 v5, 0x1

    .line 17
    if-eqz v0, :cond_11

    .line 18
    .line 19
    if-eq v0, v5, :cond_b

    .line 20
    .line 21
    const/4 v6, 0x2

    .line 22
    if-eq v0, v6, :cond_0

    .line 23
    .line 24
    const/4 v6, 0x3

    .line 25
    if-eq v0, v6, :cond_b

    .line 26
    .line 27
    const/4 v6, 0x5

    .line 28
    if-eq v0, v6, :cond_11

    .line 29
    .line 30
    const/4 p2, 0x6

    .line 31
    if-eq v0, p2, :cond_b

    .line 32
    .line 33
    goto/16 :goto_5

    .line 34
    .line 35
    :cond_0
    iget-object v0, p0, Lprx;->e:Lpry;

    .line 36
    .line 37
    iget v2, v0, Lpry;->Z:I

    .line 38
    .line 39
    if-ne v1, v2, :cond_1a

    .line 40
    .line 41
    iget-object v1, v0, Lpry;->z:Landroid/view/View;

    .line 42
    .line 43
    if-eqz v1, :cond_1a

    .line 44
    .line 45
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    cmpg-float v2, v1, v4

    .line 54
    .line 55
    if-ltz v2, :cond_1a

    .line 56
    .line 57
    cmpg-float v2, p2, v4

    .line 58
    .line 59
    if-ltz v2, :cond_1a

    .line 60
    .line 61
    iget v2, p0, Lprx;->f:F

    .line 62
    .line 63
    sub-float/2addr v1, v2

    .line 64
    iget-object v2, v0, Lpry;->v:Landroid/graphics/Rect;

    .line 65
    .line 66
    iget v6, v2, Landroid/graphics/Rect;->left:I

    .line 67
    .line 68
    iget v7, p0, Lprx;->k:I

    .line 69
    .line 70
    sub-int/2addr v6, v7

    .line 71
    iget v7, v2, Landroid/graphics/Rect;->right:I

    .line 72
    .line 73
    iget v8, p0, Lprx;->k:I

    .line 74
    .line 75
    sub-int/2addr v7, v8

    .line 76
    int-to-float v6, v6

    .line 77
    int-to-float v7, v7

    .line 78
    invoke-static {v1, v6, v7}, Lslw;->a(FFF)F

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    iget v6, p0, Lprx;->g:F

    .line 83
    .line 84
    sub-float/2addr p2, v6

    .line 85
    iget v6, v2, Landroid/graphics/Rect;->top:I

    .line 86
    .line 87
    iget v7, p0, Lprx;->l:I

    .line 88
    .line 89
    sub-int/2addr v6, v7

    .line 90
    iget v2, v2, Landroid/graphics/Rect;->bottom:I

    .line 91
    .line 92
    iget v7, p0, Lprx;->l:I

    .line 93
    .line 94
    sub-int/2addr v2, v7

    .line 95
    cmpl-float v7, v1, v4

    .line 96
    .line 97
    int-to-float v6, v6

    .line 98
    int-to-float v2, v2

    .line 99
    invoke-static {p2, v6, v2}, Lslw;->a(FFF)F

    .line 100
    .line 101
    .line 102
    move-result p2

    .line 103
    if-nez v7, :cond_1

    .line 104
    .line 105
    cmpl-float v2, p2, v4

    .line 106
    .line 107
    if-eqz v2, :cond_1a

    .line 108
    .line 109
    :cond_1
    iget v2, p0, Lprx;->m:I

    .line 110
    .line 111
    int-to-float v2, v2

    .line 112
    iget v4, p0, Lprx;->h:I

    .line 113
    .line 114
    if-ne v4, v5, :cond_2

    .line 115
    .line 116
    sub-float/2addr v2, v1

    .line 117
    float-to-double v1, v2

    .line 118
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 119
    .line 120
    .line 121
    move-result-wide v1

    .line 122
    goto :goto_0

    .line 123
    :cond_2
    if-nez v4, :cond_3

    .line 124
    .line 125
    add-float/2addr v2, v1

    .line 126
    float-to-double v1, v2

    .line 127
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 128
    .line 129
    .line 130
    move-result-wide v1

    .line 131
    :goto_0
    double-to-int v1, v1

    .line 132
    int-to-float v2, v1

    .line 133
    :cond_3
    iget v1, p0, Lprx;->n:I

    .line 134
    .line 135
    int-to-float v1, v1

    .line 136
    iget v4, p0, Lprx;->i:I

    .line 137
    .line 138
    if-nez v4, :cond_4

    .line 139
    .line 140
    sub-float/2addr v1, p2

    .line 141
    float-to-double v6, v1

    .line 142
    invoke-static {v6, v7}, Ljava/lang/Math;->ceil(D)D

    .line 143
    .line 144
    .line 145
    move-result-wide v6

    .line 146
    goto :goto_1

    .line 147
    :cond_4
    if-ne v4, v5, :cond_5

    .line 148
    .line 149
    add-float/2addr v1, p2

    .line 150
    float-to-double v6, v1

    .line 151
    invoke-static {v6, v7}, Ljava/lang/Math;->ceil(D)D

    .line 152
    .line 153
    .line 154
    move-result-wide v6

    .line 155
    :goto_1
    double-to-int p2, v6

    .line 156
    int-to-float v1, p2

    .line 157
    :cond_5
    invoke-direct {p0, v2, v1}, Lprx;->f(FF)Z

    .line 158
    .line 159
    .line 160
    move-result p2

    .line 161
    invoke-virtual {v0, p2}, Lpta;->q(Z)V

    .line 162
    .line 163
    .line 164
    invoke-direct {p0, p1, p2}, Lprx;->e(Landroid/view/View;Z)V

    .line 165
    .line 166
    .line 167
    iget p1, p0, Lprx;->b:F

    .line 168
    .line 169
    cmpl-float p1, v1, p1

    .line 170
    .line 171
    if-nez p1, :cond_6

    .line 172
    .line 173
    iget p1, p0, Lprx;->a:F

    .line 174
    .line 175
    cmpl-float p1, v2, p1

    .line 176
    .line 177
    if-eqz p1, :cond_1a

    .line 178
    .line 179
    :cond_6
    iget p1, v0, Lpry;->r:I

    .line 180
    .line 181
    iget p2, v0, Lpry;->q:I

    .line 182
    .line 183
    int-to-float p1, p1

    .line 184
    int-to-float p2, p2

    .line 185
    invoke-static {v2, p1, p2}, Lbou;->q(FFF)F

    .line 186
    .line 187
    .line 188
    move-result v4

    .line 189
    float-to-int v4, v4

    .line 190
    iput v4, p0, Lprx;->c:I

    .line 191
    .line 192
    iget v4, v0, Lpry;->t:I

    .line 193
    .line 194
    iget v0, v0, Lpry;->s:I

    .line 195
    .line 196
    int-to-float v4, v4

    .line 197
    int-to-float v0, v0

    .line 198
    invoke-static {v1, v4, v0}, Lbou;->q(FFF)F

    .line 199
    .line 200
    .line 201
    move-result v6

    .line 202
    float-to-int v6, v6

    .line 203
    iput v6, p0, Lprx;->d:I

    .line 204
    .line 205
    iget-boolean v6, p0, Lprx;->q:Z

    .line 206
    .line 207
    if-eqz v6, :cond_7

    .line 208
    .line 209
    invoke-static {v2, p1, p2}, Lprx;->c(FFF)F

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    invoke-static {v1, v4, v0}, Lprx;->c(FFF)F

    .line 214
    .line 215
    .line 216
    move-result p2

    .line 217
    goto :goto_2

    .line 218
    :cond_7
    invoke-static {v2, p1, p2}, Lslw;->a(FFF)F

    .line 219
    .line 220
    .line 221
    move-result p1

    .line 222
    invoke-static {v1, v4, v0}, Lslw;->a(FFF)F

    .line 223
    .line 224
    .line 225
    move-result p2

    .line 226
    :goto_2
    if-eqz v6, :cond_8

    .line 227
    .line 228
    invoke-direct {p0, p1, p2}, Lprx;->f(FF)Z

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    if-eqz v0, :cond_9

    .line 233
    .line 234
    :cond_8
    move v3, v5

    .line 235
    :cond_9
    iget v0, p0, Lprx;->a:F

    .line 236
    .line 237
    sub-float v0, p1, v0

    .line 238
    .line 239
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    const/high16 v1, 0x40400000    # 3.0f

    .line 244
    .line 245
    cmpl-float v0, v0, v1

    .line 246
    .line 247
    if-gez v0, :cond_a

    .line 248
    .line 249
    iget v0, p0, Lprx;->b:F

    .line 250
    .line 251
    sub-float v0, p2, v0

    .line 252
    .line 253
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    cmpl-float v0, v0, v1

    .line 258
    .line 259
    if-ltz v0, :cond_1a

    .line 260
    .line 261
    :cond_a
    invoke-virtual {p0, p1, p2, v3}, Lprx;->a(FFZ)V

    .line 262
    .line 263
    .line 264
    goto/16 :goto_5

    .line 265
    .line 266
    :cond_b
    iget-object p2, p0, Lprx;->e:Lpry;

    .line 267
    .line 268
    iget v0, p2, Lpry;->Z:I

    .line 269
    .line 270
    if-ne v1, v0, :cond_1a

    .line 271
    .line 272
    invoke-static {p2}, Lpry;->w(Lpry;)V

    .line 273
    .line 274
    .line 275
    iget-object v0, p2, Lpry;->D:Lptd;

    .line 276
    .line 277
    invoke-interface {v0}, Lptd;->iA()V

    .line 278
    .line 279
    .line 280
    invoke-virtual {p2, v5}, Lpta;->q(Z)V

    .line 281
    .line 282
    .line 283
    invoke-direct {p0, p1, v5}, Lprx;->e(Landroid/view/View;Z)V

    .line 284
    .line 285
    .line 286
    iget-object p1, p2, Lpry;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 287
    .line 288
    const/4 v0, 0x0

    .line 289
    if-eqz p1, :cond_c

    .line 290
    .line 291
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setPointerIcon(Landroid/view/PointerIcon;)V

    .line 292
    .line 293
    .line 294
    :cond_c
    iget-object p1, p2, Lpry;->M:Landroid/view/View;

    .line 295
    .line 296
    if-eqz p1, :cond_d

    .line 297
    .line 298
    invoke-static {p1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Landroid/view/PointerIcon;)V

    .line 299
    .line 300
    .line 301
    :cond_d
    invoke-direct {p0, v3}, Lprx;->d(Z)V

    .line 302
    .line 303
    .line 304
    iput v2, p2, Lpry;->Z:I

    .line 305
    .line 306
    invoke-virtual {p2}, Lpry;->v()Z

    .line 307
    .line 308
    .line 309
    move-result p1

    .line 310
    iput-boolean p1, p0, Lprx;->s:Z

    .line 311
    .line 312
    iget-boolean p1, p0, Lprx;->q:Z

    .line 313
    .line 314
    if-eqz p1, :cond_f

    .line 315
    .line 316
    iget p1, p0, Lprx;->a:F

    .line 317
    .line 318
    iget v1, p0, Lprx;->b:F

    .line 319
    .line 320
    invoke-direct {p0, p1, v1}, Lprx;->f(FF)Z

    .line 321
    .line 322
    .line 323
    move-result p1

    .line 324
    if-nez p1, :cond_f

    .line 325
    .line 326
    iget-object p1, p2, Lpry;->f:Landroid/animation/ObjectAnimator;

    .line 327
    .line 328
    if-eqz p1, :cond_e

    .line 329
    .line 330
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->removeAllListeners()V

    .line 331
    .line 332
    .line 333
    invoke-virtual {p1}, Landroid/animation/ObjectAnimator;->removeAllUpdateListeners()V

    .line 334
    .line 335
    .line 336
    new-instance p2, Lnxf;

    .line 337
    .line 338
    const/4 v0, 0x7

    .line 339
    invoke-direct {p2, p0, v0}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 340
    .line 341
    .line 342
    new-instance v0, Lprw;

    .line 343
    .line 344
    invoke-direct {v0, p0}, Lprw;-><init>(Lprx;)V

    .line 345
    .line 346
    .line 347
    invoke-virtual {p1, p2}, Landroid/animation/ObjectAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 348
    .line 349
    .line 350
    invoke-virtual {p1, v0}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 351
    .line 352
    .line 353
    move-object v0, p1

    .line 354
    :cond_e
    if-eqz v0, :cond_1a

    .line 355
    .line 356
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 357
    .line 358
    .line 359
    goto/16 :goto_5

    .line 360
    .line 361
    :cond_f
    iget-object p0, p2, Lpry;->H:Landroid/view/View;

    .line 362
    .line 363
    if-eqz p0, :cond_10

    .line 364
    .line 365
    iget-object p1, p2, Lpry;->d:Ljava/lang/Runnable;

    .line 366
    .line 367
    if-eqz p1, :cond_10

    .line 368
    .line 369
    invoke-virtual {p2}, Lpry;->a()I

    .line 370
    .line 371
    .line 372
    move-result v0

    .line 373
    int-to-long v0, v0

    .line 374
    invoke-virtual {p0, p1, v0, v1}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 375
    .line 376
    .line 377
    :cond_10
    invoke-virtual {p2}, Lpta;->l()V

    .line 378
    .line 379
    .line 380
    goto/16 :goto_5

    .line 381
    .line 382
    :cond_11
    iget-object p1, p0, Lprx;->e:Lpry;

    .line 383
    .line 384
    iget v0, p1, Lpry;->Z:I

    .line 385
    .line 386
    if-ne v0, v2, :cond_1a

    .line 387
    .line 388
    iget-object v0, p1, Lpry;->M:Landroid/view/View;

    .line 389
    .line 390
    if-eqz v0, :cond_1a

    .line 391
    .line 392
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 393
    .line 394
    .line 395
    move-result v0

    .line 396
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 397
    .line 398
    .line 399
    move-result p2

    .line 400
    iget-boolean v2, p1, Lpry;->e:Z

    .line 401
    .line 402
    if-nez v2, :cond_12

    .line 403
    .line 404
    iget-object v2, p1, Lpry;->b:Landroid/graphics/Rect;

    .line 405
    .line 406
    float-to-int v6, v0

    .line 407
    float-to-int v7, p2

    .line 408
    invoke-virtual {v2, v6, v7}, Landroid/graphics/Rect;->contains(II)Z

    .line 409
    .line 410
    .line 411
    move-result v2

    .line 412
    if-eqz v2, :cond_12

    .line 413
    .line 414
    invoke-virtual {p1}, Lpta;->k()V

    .line 415
    .line 416
    .line 417
    return v3

    .line 418
    :cond_12
    invoke-static {p1}, Lpry;->w(Lpry;)V

    .line 419
    .line 420
    .line 421
    invoke-virtual {p1, v5}, Lpry;->r(Z)V

    .line 422
    .line 423
    .line 424
    iget-object v2, p1, Lpry;->D:Lptd;

    .line 425
    .line 426
    invoke-interface {v2}, Lptd;->iB()V

    .line 427
    .line 428
    .line 429
    iput v1, p1, Lpry;->Z:I

    .line 430
    .line 431
    invoke-virtual {p1}, Lpry;->p()V

    .line 432
    .line 433
    .line 434
    invoke-virtual {p1}, Lpry;->g()V

    .line 435
    .line 436
    .line 437
    iput-boolean v5, p1, Lpry;->Y:Z

    .line 438
    .line 439
    iget-object v1, p1, Lpry;->M:Landroid/view/View;

    .line 440
    .line 441
    const/high16 v3, 0x3f800000    # 1.0f

    .line 442
    .line 443
    if-eqz v1, :cond_13

    .line 444
    .line 445
    invoke-virtual {v1, v3}, Landroid/view/View;->setAlpha(F)V

    .line 446
    .line 447
    .line 448
    :cond_13
    invoke-interface {v2}, Lptd;->E()Landroid/view/View;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    if-eqz v1, :cond_14

    .line 453
    .line 454
    invoke-virtual {v1, v3}, Landroid/view/View;->setAlpha(F)V

    .line 455
    .line 456
    .line 457
    :cond_14
    invoke-direct {p0, v5}, Lprx;->d(Z)V

    .line 458
    .line 459
    .line 460
    iput v0, p0, Lprx;->f:F

    .line 461
    .line 462
    iput p2, p0, Lprx;->g:F

    .line 463
    .line 464
    iget-object p2, p1, Lpry;->M:Landroid/view/View;

    .line 465
    .line 466
    if-eqz p2, :cond_1a

    .line 467
    .line 468
    iget-object p2, p1, Lpry;->z:Landroid/view/View;

    .line 469
    .line 470
    if-eqz p2, :cond_1a

    .line 471
    .line 472
    invoke-virtual {p1}, Lpry;->v()Z

    .line 473
    .line 474
    .line 475
    move-result p2

    .line 476
    iput-boolean p2, p0, Lprx;->s:Z

    .line 477
    .line 478
    iget-object p2, p1, Lpry;->z:Landroid/view/View;

    .line 479
    .line 480
    iget-object v0, p0, Lprx;->j:Landroid/graphics/Rect;

    .line 481
    .line 482
    invoke-static {p2, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 483
    .line 484
    .line 485
    iget-object p2, p1, Lpry;->z:Landroid/view/View;

    .line 486
    .line 487
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 488
    .line 489
    .line 490
    move-result p2

    .line 491
    iput p2, p0, Lprx;->m:I

    .line 492
    .line 493
    iget-object p2, p1, Lpry;->z:Landroid/view/View;

    .line 494
    .line 495
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 496
    .line 497
    .line 498
    move-result p2

    .line 499
    iput p2, p0, Lprx;->n:I

    .line 500
    .line 501
    iget v1, p0, Lprx;->m:I

    .line 502
    .line 503
    iput v1, p0, Lprx;->c:I

    .line 504
    .line 505
    iput p2, p0, Lprx;->d:I

    .line 506
    .line 507
    int-to-float v1, v1

    .line 508
    iput v1, p0, Lprx;->a:F

    .line 509
    .line 510
    int-to-float p2, p2

    .line 511
    iput p2, p0, Lprx;->b:F

    .line 512
    .line 513
    iget-object p2, p1, Lpry;->g:Landroid/view/View;

    .line 514
    .line 515
    if-eqz p2, :cond_15

    .line 516
    .line 517
    invoke-virtual {p1}, Lpry;->v()Z

    .line 518
    .line 519
    .line 520
    move-result v1

    .line 521
    if-eqz v1, :cond_15

    .line 522
    .line 523
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 524
    .line 525
    .line 526
    move-result p2

    .line 527
    int-to-float p2, p2

    .line 528
    goto :goto_3

    .line 529
    :cond_15
    move p2, v4

    .line 530
    :goto_3
    iput p2, p0, Lprx;->o:F

    .line 531
    .line 532
    iget-object p1, p1, Lpry;->j:Landroid/view/View;

    .line 533
    .line 534
    if-eqz p1, :cond_16

    .line 535
    .line 536
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 537
    .line 538
    .line 539
    move-result p1

    .line 540
    int-to-float v4, p1

    .line 541
    :cond_16
    iput v4, p0, Lprx;->p:F

    .line 542
    .line 543
    iget p1, p0, Lprx;->h:I

    .line 544
    .line 545
    if-ne p1, v5, :cond_17

    .line 546
    .line 547
    iget p1, v0, Landroid/graphics/Rect;->left:I

    .line 548
    .line 549
    iput p1, p0, Lprx;->k:I

    .line 550
    .line 551
    goto :goto_4

    .line 552
    :cond_17
    if-nez p1, :cond_18

    .line 553
    .line 554
    iget p1, v0, Landroid/graphics/Rect;->right:I

    .line 555
    .line 556
    iput p1, p0, Lprx;->k:I

    .line 557
    .line 558
    :cond_18
    :goto_4
    iget p1, p0, Lprx;->i:I

    .line 559
    .line 560
    if-ne p1, v5, :cond_19

    .line 561
    .line 562
    iget p1, v0, Landroid/graphics/Rect;->bottom:I

    .line 563
    .line 564
    iput p1, p0, Lprx;->l:I

    .line 565
    .line 566
    goto :goto_5

    .line 567
    :cond_19
    if-nez p1, :cond_1a

    .line 568
    .line 569
    iget p1, v0, Landroid/graphics/Rect;->top:I

    .line 570
    .line 571
    iput p1, p0, Lprx;->l:I

    .line 572
    .line 573
    :cond_1a
    :goto_5
    move v3, v5

    .line 574
    return v3
.end method
