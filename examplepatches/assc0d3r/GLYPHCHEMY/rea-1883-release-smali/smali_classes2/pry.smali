.class public final Lpry;
.super Lpta;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final af:I

.field private final ag:I

.field private final ah:I

.field private final ai:Landroid/animation/ValueAnimator;

.field private final aj:Landroid/animation/ValueAnimator;

.field private ak:Landroid/view/View;

.field private al:Z

.field private final am:Landroid/view/View;

.field public final b:Landroid/graphics/Rect;

.field public final c:Landroid/graphics/Rect;

.field public final d:Ljava/lang/Runnable;

.field public final e:Z

.field public final f:Landroid/animation/ObjectAnimator;

.field public final g:Landroid/view/View;

.field public final h:I

.field public final i:Landroid/view/View;

.field public final j:Landroid/view/View;

.field public k:Z

.field public final l:Ljava/lang/Runnable;

.field public final m:I

.field public final n:I

.field public final o:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/FloatingKeyboardEditingViewHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpry;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpsz;)V
    .locals 6

    .line 1
    invoke-direct {p0, p1}, Lpta;-><init>(Lpsz;)V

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
    iput-object v0, p0, Lpry;->b:Landroid/graphics/Rect;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lpry;->c:Landroid/graphics/Rect;

    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    new-array v1, v0, [F

    .line 20
    .line 21
    fill-array-data v1, :array_0

    .line 22
    .line 23
    .line 24
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iput-object v1, p0, Lpry;->ai:Landroid/animation/ValueAnimator;

    .line 29
    .line 30
    new-array v0, v0, [F

    .line 31
    .line 32
    fill-array-data v0, :array_1

    .line 33
    .line 34
    .line 35
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iput-object v0, p0, Lpry;->aj:Landroid/animation/ValueAnimator;

    .line 40
    .line 41
    new-instance v2, Lpog;

    .line 42
    .line 43
    const/16 v3, 0xa

    .line 44
    .line 45
    invoke-direct {v2, p0, v3}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object v2, p0, Lpry;->l:Ljava/lang/Runnable;

    .line 49
    .line 50
    new-instance v2, Lpog;

    .line 51
    .line 52
    const/16 v3, 0xb

    .line 53
    .line 54
    invoke-direct {v2, p0, v3}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v2, p0, Lpry;->o:Ljava/lang/Runnable;

    .line 58
    .line 59
    iget-object v2, p0, Lpry;->z:Landroid/view/View;

    .line 60
    .line 61
    const v3, 0x7f0b02d8

    .line 62
    .line 63
    .line 64
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    iput-object v2, p0, Lpry;->g:Landroid/view/View;

    .line 69
    .line 70
    iget-object v2, p0, Lpry;->z:Landroid/view/View;

    .line 71
    .line 72
    const v3, 0x7f0b05df

    .line 73
    .line 74
    .line 75
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    iput-object v2, p0, Lpry;->i:Landroid/view/View;

    .line 80
    .line 81
    iget-object v2, p0, Lpry;->z:Landroid/view/View;

    .line 82
    .line 83
    const v3, 0x7f0b05be

    .line 84
    .line 85
    .line 86
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    iput-object v2, p0, Lpry;->j:Landroid/view/View;

    .line 91
    .line 92
    iget-object v2, p0, Lpry;->z:Landroid/view/View;

    .line 93
    .line 94
    const v3, 0x7f0b05bf

    .line 95
    .line 96
    .line 97
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    iput-object v2, p0, Lpry;->am:Landroid/view/View;

    .line 102
    .line 103
    iget v2, p1, Lpsz;->h:I

    .line 104
    .line 105
    iput v2, p0, Lpry;->m:I

    .line 106
    .line 107
    iget v2, p1, Lpsz;->i:I

    .line 108
    .line 109
    iput v2, p0, Lpry;->n:I

    .line 110
    .line 111
    iget v2, p1, Lpsz;->j:I

    .line 112
    .line 113
    iput v2, p0, Lpry;->h:I

    .line 114
    .line 115
    iget v2, p1, Lpsz;->u:I

    .line 116
    .line 117
    iput v2, p0, Lpry;->af:I

    .line 118
    .line 119
    iget-boolean v2, p1, Lpsz;->v:Z

    .line 120
    .line 121
    iput-boolean v2, p0, Lpry;->e:Z

    .line 122
    .line 123
    if-eqz v2, :cond_0

    .line 124
    .line 125
    new-instance v3, Lpog;

    .line 126
    .line 127
    const/16 v4, 0xc

    .line 128
    .line 129
    invoke-direct {v3, p0, v4}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 130
    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_0
    new-instance v3, Lpog;

    .line 134
    .line 135
    const/16 v4, 0xd

    .line 136
    .line 137
    invoke-direct {v3, p0, v4}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    :goto_0
    iput-object v3, p0, Lpry;->d:Ljava/lang/Runnable;

    .line 141
    .line 142
    if-eqz v2, :cond_1

    .line 143
    .line 144
    iget-object v3, p0, Lpry;->w:Landroid/content/Context;

    .line 145
    .line 146
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    const v4, 0x7f0701a6

    .line 151
    .line 152
    .line 153
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    goto :goto_1

    .line 158
    :cond_1
    iget v3, p0, Lpry;->F:I

    .line 159
    .line 160
    :goto_1
    iput v3, p0, Lpry;->ag:I

    .line 161
    .line 162
    if-eqz v2, :cond_2

    .line 163
    .line 164
    iget-object v3, p0, Lpry;->w:Landroid/content/Context;

    .line 165
    .line 166
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    const v4, 0x7f0701a7

    .line 171
    .line 172
    .line 173
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 174
    .line 175
    .line 176
    move-result v3

    .line 177
    goto :goto_2

    .line 178
    :cond_2
    iget v3, p0, Lpry;->F:I

    .line 179
    .line 180
    :goto_2
    iput v3, p0, Lpry;->ah:I

    .line 181
    .line 182
    const/4 v3, 0x0

    .line 183
    if-eqz v2, :cond_3

    .line 184
    .line 185
    move-object p1, v3

    .line 186
    goto :goto_3

    .line 187
    :cond_3
    iget-object p1, p1, Lpsz;->p:Landroid/content/Context;

    .line 188
    .line 189
    const v4, 0x7f02001c

    .line 190
    .line 191
    .line 192
    invoke-static {p1, v4}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    check-cast p1, Landroid/animation/ObjectAnimator;

    .line 197
    .line 198
    :goto_3
    iput-object p1, p0, Lpry;->f:Landroid/animation/ObjectAnimator;

    .line 199
    .line 200
    if-nez v2, :cond_4

    .line 201
    .line 202
    const-wide/16 v4, 0x32

    .line 203
    .line 204
    invoke-virtual {v1, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v0, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 208
    .line 209
    .line 210
    new-instance p1, Lnxf;

    .line 211
    .line 212
    const/4 v2, 0x5

    .line 213
    invoke-direct {p1, p0, v2}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    new-instance v2, Lnxf;

    .line 217
    .line 218
    const/4 v4, 0x6

    .line 219
    invoke-direct {v2, p0, v4, v3}, Lnxf;-><init>(Lpry;I[B)V

    .line 220
    .line 221
    .line 222
    new-instance v3, Lpru;

    .line 223
    .line 224
    invoke-direct {v3, p0}, Lpru;-><init>(Lpry;)V

    .line 225
    .line 226
    .line 227
    new-instance v4, Lprv;

    .line 228
    .line 229
    invoke-direct {v4, p0}, Lprv;-><init>(Lpry;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {v0, p1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v1, v4}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v0, v3}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 242
    .line 243
    .line 244
    :cond_4
    return-void

    .line 245
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 246
    .line 247
    .line 248
    .line 249
    .line 250
    .line 251
    .line 252
    .line 253
    :array_1
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data
.end method

.method private final K()Landroid/animation/Animator;
    .locals 1

    .line 1
    invoke-static {}, Lskm;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lpry;->ai:Landroid/animation/ValueAnimator;

    .line 10
    .line 11
    :goto_0
    return-object p0
.end method

.method private final L()Landroid/animation/Animator;
    .locals 1

    .line 1
    invoke-static {}, Lskm;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lpry;->aj:Landroid/animation/ValueAnimator;

    .line 10
    .line 11
    :goto_0
    return-object p0
.end method

.method private final M(Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->b()V

    .line 2
    .line 3
    .line 4
    iget v2, p0, Lpry;->ah:I

    .line 5
    .line 6
    iget v3, p0, Lpry;->ag:I

    .line 7
    .line 8
    iget-object v0, p0, Lpry;->U:Landroid/view/View;

    .line 9
    .line 10
    move v4, v2

    .line 11
    move v5, v3

    .line 12
    move v1, v3

    .line 13
    move v3, v2

    .line 14
    move v2, v1

    .line 15
    move-object v1, p1

    .line 16
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 17
    .line 18
    .line 19
    move v6, v3

    .line 20
    move v3, v2

    .line 21
    move v2, v6

    .line 22
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 23
    .line 24
    move v4, v3

    .line 25
    move v3, v2

    .line 26
    move v5, v4

    .line 27
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 28
    .line 29
    .line 30
    move v3, v4

    .line 31
    iget-object v0, p0, Lpry;->T:Landroid/view/View;

    .line 32
    .line 33
    move v5, v2

    .line 34
    move v6, v4

    .line 35
    move v4, v2

    .line 36
    move v2, v6

    .line 37
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 38
    .line 39
    .line 40
    move v3, v2

    .line 41
    move v2, v4

    .line 42
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 43
    .line 44
    move v4, v3

    .line 45
    move v5, v2

    .line 46
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lpry;->N:Landroid/view/View;

    .line 50
    .line 51
    const/4 v3, 0x0

    .line 52
    const/4 v5, 0x0

    .line 53
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Lpry;->P:Landroid/view/View;

    .line 57
    .line 58
    const/4 v3, 0x0

    .line 59
    move v6, v4

    .line 60
    move v4, v2

    .line 61
    move v2, v6

    .line 62
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 63
    .line 64
    .line 65
    move v3, v2

    .line 66
    iget-object v0, p0, Lpry;->O:Landroid/view/View;

    .line 67
    .line 68
    const/4 v2, 0x0

    .line 69
    move v5, v4

    .line 70
    const/4 v4, 0x0

    .line 71
    move v6, v5

    .line 72
    move v5, v3

    .line 73
    move v3, v6

    .line 74
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 75
    .line 76
    .line 77
    move v2, v3

    .line 78
    move v3, v5

    .line 79
    iget-object v0, p0, Lpry;->Q:Landroid/view/View;

    .line 80
    .line 81
    move v4, v2

    .line 82
    const/4 v2, 0x0

    .line 83
    move v5, v4

    .line 84
    const/4 v4, 0x0

    .line 85
    invoke-static/range {v0 .. v5}, Lpry;->N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V

    .line 86
    .line 87
    .line 88
    return-void
.end method

.method private static final N(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;IIII)V
    .locals 2

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    new-instance v0, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, p1, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 9
    .line 10
    .line 11
    iget v1, v0, Landroid/graphics/Rect;->left:I

    .line 12
    .line 13
    sub-int/2addr v1, p2

    .line 14
    iput v1, v0, Landroid/graphics/Rect;->left:I

    .line 15
    .line 16
    iget p2, v0, Landroid/graphics/Rect;->top:I

    .line 17
    .line 18
    sub-int/2addr p2, p3

    .line 19
    iput p2, v0, Landroid/graphics/Rect;->top:I

    .line 20
    .line 21
    iget p2, v0, Landroid/graphics/Rect;->right:I

    .line 22
    .line 23
    add-int/2addr p2, p4

    .line 24
    iput p2, v0, Landroid/graphics/Rect;->right:I

    .line 25
    .line 26
    iget p2, v0, Landroid/graphics/Rect;->bottom:I

    .line 27
    .line 28
    add-int/2addr p2, p5

    .line 29
    iput p2, v0, Landroid/graphics/Rect;->bottom:I

    .line 30
    .line 31
    invoke-virtual {p1, v0, p0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->a(Landroid/graphics/Rect;Landroid/view/View;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method public static f(Landroid/view/View;)V
    .locals 5

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    new-instance v0, Lbwe;

    .line 4
    .line 5
    sget-object v1, Lbwe;->d:Lbvy;

    .line 6
    .line 7
    const/high16 v2, 0x3f800000    # 1.0f

    .line 8
    .line 9
    invoke-direct {v0, p0, v1, v2}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 10
    .line 11
    .line 12
    new-instance v1, Lbwe;

    .line 13
    .line 14
    sget-object v3, Lbwe;->e:Lbvy;

    .line 15
    .line 16
    invoke-direct {v1, p0, v3, v2}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 17
    .line 18
    .line 19
    iget-object p0, v0, Lbwe;->t:Lbwf;

    .line 20
    .line 21
    const/high16 v2, 0x43960000    # 300.0f

    .line 22
    .line 23
    invoke-virtual {p0, v2}, Lbwf;->e(F)V

    .line 24
    .line 25
    .line 26
    const v3, 0x3f666666    # 0.9f

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, v3}, Lbwf;->c(F)V

    .line 30
    .line 31
    .line 32
    const/high16 p0, 0x41700000    # 15.0f

    .line 33
    .line 34
    iput p0, v0, Lbvz;->l:F

    .line 35
    .line 36
    iget-object v4, v1, Lbwe;->t:Lbwf;

    .line 37
    .line 38
    invoke-virtual {v4, v2}, Lbwf;->e(F)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v4, v3}, Lbwf;->c(F)V

    .line 42
    .line 43
    .line 44
    iput p0, v1, Lbvz;->l:F

    .line 45
    .line 46
    invoke-virtual {v0}, Lbvz;->j()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1}, Lbvz;->j()V

    .line 50
    .line 51
    .line 52
    :cond_0
    return-void
.end method

.method public static s(Landroid/view/View;F)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method

.method static bridge synthetic w(Lpry;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpry;->k:Z

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpry;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/16 p0, 0x2710

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lpry;->D:Lptd;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-interface {p0}, Lptd;->iK()Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    const p0, 0xea60

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-static {}, Lskm;->h()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_2

    .line 27
    .line 28
    const/16 p0, 0xbb8

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    const/16 p0, 0x7530

    .line 32
    .line 33
    :goto_0
    return p0
.end method

.method protected final b()I
    .locals 0

    .line 1
    iget-boolean p0, p0, Lpry;->e:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const p0, 0x7f0e01ec

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const p0, 0x7f0e01eb

    .line 10
    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method protected final c(II)Landroid/view/View$OnTouchListener;
    .locals 1

    .line 1
    new-instance v0, Lprx;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Lprx;-><init>(Lpry;II)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method protected final d()Landroid/view/View$OnTouchListener;
    .locals 2

    .line 1
    new-instance v0, Leyp;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method protected final e()Lpud;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final g()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lpry;->K()Landroid/animation/Animator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-direct {p0}, Lpry;->L()Landroid/animation/Animator;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 29
    .line 30
    .line 31
    :cond_1
    invoke-virtual {p0}, Lpry;->h()V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 2
    .line 3
    const/high16 v1, 0x3f800000    # 1.0f

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/view/View;->clearAnimation()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleX(F)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleY(F)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {v0}, Landroid/view/View;->clearAnimation()V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 28
    .line 29
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleX(F)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleY(F)V

    .line 35
    .line 36
    .line 37
    :cond_1
    iget-object v0, p0, Lpry;->U:Landroid/view/View;

    .line 38
    .line 39
    if-eqz v0, :cond_2

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/view/View;->clearAnimation()V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lpry;->U:Landroid/view/View;

    .line 45
    .line 46
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleX(F)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lpry;->U:Landroid/view/View;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleY(F)V

    .line 52
    .line 53
    .line 54
    :cond_2
    iget-object v0, p0, Lpry;->T:Landroid/view/View;

    .line 55
    .line 56
    if-eqz v0, :cond_3

    .line 57
    .line 58
    invoke-virtual {v0}, Landroid/view/View;->clearAnimation()V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lpry;->T:Landroid/view/View;

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Landroid/view/View;->setScaleX(F)V

    .line 64
    .line 65
    .line 66
    iget-object p0, p0, Lpry;->T:Landroid/view/View;

    .line 67
    .line 68
    invoke-virtual {p0, v1}, Landroid/view/View;->setScaleY(F)V

    .line 69
    .line 70
    .line 71
    :cond_3
    return-void
.end method

.method public final i()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lpry;->r(Z)V

    .line 3
    .line 4
    .line 5
    iput-boolean v0, p0, Lpry;->Y:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lpry;->k:Z

    .line 8
    .line 9
    iget-object v1, p0, Lpry;->z:Landroid/view/View;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-object v2, p0, Lpry;->ad:Landroid/view/View$OnLayoutChangeListener;

    .line 14
    .line 15
    invoke-virtual {v1, v2}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    invoke-virtual {p0}, Lpry;->p()V

    .line 19
    .line 20
    .line 21
    iget-object v1, p0, Lpry;->H:Landroid/view/View;

    .line 22
    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    invoke-static {v1, v0}, Ltrw;->z(Landroid/view/View;Z)V

    .line 26
    .line 27
    .line 28
    :cond_1
    iget-object p0, p0, Lpry;->D:Lptd;

    .line 29
    .line 30
    invoke-interface {p0}, Lptd;->R()V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpry;->p()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpry;->B:Lqxf;

    .line 5
    .line 6
    iget-object p0, p0, Lpry;->H:Landroid/view/View;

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

.method public final k()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpry;->Y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {p0}, Lpry;->p()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Lpta;->A(Z)V

    .line 10
    .line 11
    .line 12
    iget-boolean v1, p0, Lpry;->e:Z

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    const/4 v3, 0x0

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lpry;->B:Lqxf;

    .line 19
    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    iget-object p0, p0, Lpry;->H:Landroid/view/View;

    .line 23
    .line 24
    invoke-interface {v0, p0, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-direct {p0}, Lpry;->L()Landroid/animation/Animator;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    if-eqz v1, :cond_1

    .line 33
    .line 34
    invoke-virtual {v1}, Landroid/animation/Animator;->isRunning()Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-nez v4, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0}, Lpry;->g()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v1}, Landroid/animation/Animator;->start()V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    invoke-static {}, Lskm;->h()Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-nez v1, :cond_2

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Lpry;->r(Z)V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Lpry;->B:Lqxf;

    .line 57
    .line 58
    if-eqz v0, :cond_2

    .line 59
    .line 60
    iget-object p0, p0, Lpry;->H:Landroid/view/View;

    .line 61
    .line 62
    invoke-interface {v0, p0, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 63
    .line 64
    .line 65
    :cond_2
    :goto_0
    return-void
.end method

.method protected final l()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpry;->e:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0}, Lpta;->l()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lpry;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-direct {p0, v0}, Lpry;->M(Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 14
    .line 15
    .line 16
    :cond_1
    iget-object v0, p0, Lpry;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 17
    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    invoke-direct {p0, v0}, Lpry;->M(Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 21
    .line 22
    .line 23
    :cond_2
    :goto_0
    return-void
.end method

.method public final m(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lpta;->m(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lpry;->H:Landroid/view/View;

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    const v0, 0x7f0b05ce

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lpry;->ak:Landroid/view/View;

    .line 16
    .line 17
    iget-boolean p1, p0, Lpry;->e:Z

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    iget-object p1, p0, Lpry;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    new-instance v1, Lprs;

    .line 27
    .line 28
    invoke-direct {v1, p0, v0}, Lprs;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setOnHoverListener(Landroid/view/View$OnHoverListener;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    iget-object p1, p0, Lpry;->M:Landroid/view/View;

    .line 35
    .line 36
    if-eqz p1, :cond_1

    .line 37
    .line 38
    new-instance v1, Lprt;

    .line 39
    .line 40
    invoke-direct {v1, p0, v0}, Lprt;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    return-void
.end method

.method public final n()V
    .locals 2

    .line 1
    iget v0, p0, Lpry;->Z:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lpta;->l()V

    .line 7
    .line 8
    .line 9
    :cond_0
    iget-object v0, p0, Lpry;->ak:Landroid/view/View;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget-object v1, p0, Lpry;->b:Landroid/graphics/Rect;

    .line 14
    .line 15
    invoke-static {v0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    iget-object v0, p0, Lpry;->am:Landroid/view/View;

    .line 19
    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    iget-object p0, p0, Lpry;->c:Landroid/graphics/Rect;

    .line 23
    .line 24
    invoke-static {v0, p0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 25
    .line 26
    .line 27
    :cond_2
    return-void
.end method

.method protected final o()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpry;->Y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpry;->z:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lpta;->u()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpry;->H:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpry;->l:Ljava/lang/Runnable;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lpry;->d:Ljava/lang/Runnable;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lpry;->H:Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lpry;->f:Landroid/animation/ObjectAnimator;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Landroid/animation/ObjectAnimator;->isRunning()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/animation/ObjectAnimator;->cancel()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method protected final q(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpry;->H:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final r(Z)V
    .locals 5

    .line 1
    iput-boolean p1, p0, Lpry;->al:Z

    .line 2
    .line 3
    iget-object v0, p0, Lpry;->D:Lptd;

    .line 4
    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    xor-int/lit8 v1, p1, 0x1

    .line 8
    .line 9
    iget-boolean p0, p0, Lpry;->e:Z

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-interface {v0}, Lptd;->ae()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    xor-int/2addr p0, v2

    .line 19
    or-int/2addr v1, p0

    .line 20
    :cond_0
    invoke-interface {v0}, Lptd;->E()Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const/4 v3, 0x0

    .line 25
    const/16 v4, 0x8

    .line 26
    .line 27
    if-eqz p0, :cond_2

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    invoke-interface {v0}, Lptd;->ae()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_1

    .line 36
    .line 37
    move p1, v3

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    move p1, v4

    .line 40
    :goto_0
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 41
    .line 42
    .line 43
    :cond_2
    invoke-interface {v0}, Lptd;->F()Landroid/view/View;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    if-eqz p0, :cond_4

    .line 48
    .line 49
    if-eq v2, v1, :cond_3

    .line 50
    .line 51
    move p1, v4

    .line 52
    goto :goto_1

    .line 53
    :cond_3
    move p1, v3

    .line 54
    :goto_1
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 55
    .line 56
    .line 57
    :cond_4
    invoke-interface {v0}, Lptd;->D()Landroid/view/View;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    if-eqz p0, :cond_6

    .line 62
    .line 63
    if-eq v2, v1, :cond_5

    .line 64
    .line 65
    move v3, v4

    .line 66
    :cond_5
    invoke-virtual {p0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 67
    .line 68
    .line 69
    :cond_6
    return-void
.end method

.method public final t()V
    .locals 5

    .line 1
    iget-object v0, p0, Lpry;->B:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v1, p0, Lpry;->z:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_4

    .line 8
    .line 9
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-lez v1, :cond_4

    .line 14
    .line 15
    iget-object v1, p0, Lpry;->w:Landroid/content/Context;

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Lpta;->m(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lpry;->g()V

    .line 21
    .line 22
    .line 23
    iget-object v1, p0, Lpry;->H:Landroid/view/View;

    .line 24
    .line 25
    if-eqz v1, :cond_4

    .line 26
    .line 27
    iget-object v1, p0, Lpry;->z:Landroid/view/View;

    .line 28
    .line 29
    iget-object v2, p0, Lpry;->ad:Landroid/view/View$OnLayoutChangeListener;

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 32
    .line 33
    .line 34
    const/4 v1, 0x1

    .line 35
    iput-boolean v1, p0, Lpry;->Y:Z

    .line 36
    .line 37
    iget-object v2, p0, Lpry;->H:Landroid/view/View;

    .line 38
    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    invoke-static {}, Lqyi;->v()Lqye;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    iget-object v3, p0, Lpry;->H:Landroid/view/View;

    .line 46
    .line 47
    invoke-virtual {v2, v3}, Lqye;->F(Landroid/view/View;)V

    .line 48
    .line 49
    .line 50
    iget-object v3, p0, Lpry;->z:Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {v2, v3}, Lqye;->e(Landroid/view/View;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2}, Lqye;->N()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v1}, Lqye;->B(Z)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v2, v1}, Lqye;->o(Z)V

    .line 62
    .line 63
    .line 64
    new-instance v3, Lpsy;

    .line 65
    .line 66
    invoke-direct {v3, p0, v1}, Lpsy;-><init>(Lpry;I)V

    .line 67
    .line 68
    .line 69
    iput-object v3, v2, Lqye;->d:Lqxc;

    .line 70
    .line 71
    invoke-virtual {v2}, Lqye;->c()Lqyi;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    invoke-interface {v0, v2}, Lqxf;->v(Lqyi;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Lpry;->H:Landroid/view/View;

    .line 79
    .line 80
    if-eqz v0, :cond_0

    .line 81
    .line 82
    invoke-static {v0, v1}, Ltrw;->z(Landroid/view/View;Z)V

    .line 83
    .line 84
    .line 85
    :cond_0
    iget-boolean v0, p0, Lpry;->e:Z

    .line 86
    .line 87
    if-nez v0, :cond_1

    .line 88
    .line 89
    iget-object v0, p0, Lpry;->H:Landroid/view/View;

    .line 90
    .line 91
    if-eqz v0, :cond_1

    .line 92
    .line 93
    iget-object v2, p0, Lpry;->d:Ljava/lang/Runnable;

    .line 94
    .line 95
    if-eqz v2, :cond_1

    .line 96
    .line 97
    invoke-virtual {p0}, Lpry;->a()I

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    int-to-long v3, v3

    .line 102
    invoke-virtual {v0, v2, v3, v4}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 103
    .line 104
    .line 105
    iget-object v0, p0, Lpry;->H:Landroid/view/View;

    .line 106
    .line 107
    iget-object v2, p0, Lpry;->I:[I

    .line 108
    .line 109
    invoke-virtual {v0, v2}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 110
    .line 111
    .line 112
    :cond_1
    invoke-virtual {p0}, Lpta;->u()V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, v1}, Lpta;->A(Z)V

    .line 116
    .line 117
    .line 118
    iget-boolean v0, p0, Lpry;->e:Z

    .line 119
    .line 120
    if-nez v0, :cond_3

    .line 121
    .line 122
    invoke-direct {p0}, Lpry;->K()Landroid/animation/Animator;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    if-eqz v0, :cond_2

    .line 127
    .line 128
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    if-nez v2, :cond_2

    .line 133
    .line 134
    invoke-virtual {p0}, Lpry;->g()V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_2
    invoke-static {}, Lskm;->h()Z

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    if-nez v0, :cond_3

    .line 146
    .line 147
    invoke-virtual {p0, v1}, Lpry;->r(Z)V

    .line 148
    .line 149
    .line 150
    :cond_3
    :goto_0
    iget v0, p0, Lpry;->F:I

    .line 151
    .line 152
    iget v1, p0, Lpry;->af:I

    .line 153
    .line 154
    add-int/2addr v0, v1

    .line 155
    add-int/lit8 v0, v0, 0x4b

    .line 156
    .line 157
    invoke-virtual {p0, v0, v0}, Lpta;->E(II)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {p0}, Lpta;->l()V

    .line 161
    .line 162
    .line 163
    :cond_4
    return-void
.end method

.method public final u()V
    .locals 8

    .line 1
    iget-object v0, p0, Lpry;->z:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Lpry;->E:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-static {v0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-lez v0, :cond_2

    .line 15
    .line 16
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-lez v0, :cond_2

    .line 21
    .line 22
    iget-object v0, p0, Lpry;->M:Landroid/view/View;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Landroid/widget/FrameLayout$LayoutParams;

    .line 31
    .line 32
    iget v2, p0, Lpry;->af:I

    .line 33
    .line 34
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    shl-int/lit8 v4, v2, 0x1

    .line 39
    .line 40
    add-int/2addr v3, v4

    .line 41
    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 42
    .line 43
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    add-int/2addr v3, v4

    .line 48
    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 49
    .line 50
    iget-object v3, p0, Lpry;->M:Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {v3, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 53
    .line 54
    .line 55
    iget v3, v1, Landroid/graphics/Rect;->left:I

    .line 56
    .line 57
    sub-int/2addr v3, v2

    .line 58
    iget v1, v1, Landroid/graphics/Rect;->top:I

    .line 59
    .line 60
    sub-int/2addr v1, v2

    .line 61
    iget-object v4, p0, Lpry;->H:Landroid/view/View;

    .line 62
    .line 63
    if-eqz v4, :cond_0

    .line 64
    .line 65
    iget-object v5, p0, Lpry;->I:[I

    .line 66
    .line 67
    invoke-virtual {v4, v5}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 68
    .line 69
    .line 70
    :cond_0
    iget-object v4, p0, Lpry;->M:Landroid/view/View;

    .line 71
    .line 72
    invoke-virtual {p0, v3}, Lpta;->y(I)I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    int-to-float v3, v3

    .line 77
    invoke-virtual {v4, v3}, Landroid/view/View;->setX(F)V

    .line 78
    .line 79
    .line 80
    iget-object v3, p0, Lpry;->M:Landroid/view/View;

    .line 81
    .line 82
    invoke-virtual {p0, v1}, Lpta;->z(I)I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    int-to-float v1, v1

    .line 87
    invoke-virtual {v3, v1}, Landroid/view/View;->setY(F)V

    .line 88
    .line 89
    .line 90
    iget-boolean v1, p0, Lpry;->e:Z

    .line 91
    .line 92
    const/4 v3, 0x1

    .line 93
    const/4 v4, 0x0

    .line 94
    if-eqz v1, :cond_1

    .line 95
    .line 96
    iget-boolean v1, p0, Lpry;->al:Z

    .line 97
    .line 98
    if-nez v1, :cond_1

    .line 99
    .line 100
    move v3, v4

    .line 101
    :cond_1
    invoke-virtual {p0, v3}, Lpry;->r(Z)V

    .line 102
    .line 103
    .line 104
    iget-object v1, p0, Lpry;->M:Landroid/view/View;

    .line 105
    .line 106
    iget-object v3, p0, Lpry;->v:Landroid/graphics/Rect;

    .line 107
    .line 108
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    .line 109
    .line 110
    .line 111
    move-result v5

    .line 112
    const/high16 v6, -0x80000000

    .line 113
    .line 114
    invoke-static {v5, v6}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 115
    .line 116
    .line 117
    move-result v5

    .line 118
    iget v7, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 119
    .line 120
    invoke-static {v5, v4, v7}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    invoke-static {v3, v6}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 129
    .line 130
    .line 131
    move-result v3

    .line 132
    iget v0, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 133
    .line 134
    invoke-static {v3, v4, v0}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    invoke-virtual {v1, v5, v0}, Landroid/view/View;->measure(II)V

    .line 139
    .line 140
    .line 141
    iget-object v0, p0, Lpry;->M:Landroid/view/View;

    .line 142
    .line 143
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredWidth()I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    iget-object v3, p0, Lpry;->M:Landroid/view/View;

    .line 148
    .line 149
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 150
    .line 151
    .line 152
    move-result v3

    .line 153
    invoke-virtual {v0, v4, v4, v1, v3}, Landroid/view/View;->layout(IIII)V

    .line 154
    .line 155
    .line 156
    iget-object v0, p0, Lpry;->M:Landroid/view/View;

    .line 157
    .line 158
    iget-object v1, p0, Lpry;->ab:Ljava/lang/Runnable;

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 161
    .line 162
    .line 163
    iget v0, p0, Lpry;->F:I

    .line 164
    .line 165
    add-int/2addr v0, v2

    .line 166
    add-int/lit8 v0, v0, 0x4b

    .line 167
    .line 168
    invoke-virtual {p0, v0, v0}, Lpta;->E(II)V

    .line 169
    .line 170
    .line 171
    :cond_2
    return-void
.end method

.method public final v()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lpry;->g:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-lez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method
