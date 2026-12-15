.class public Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;
.super Landroid/widget/LinearLayout;
.source "PG"

# interfaces
.implements Lfas;
.implements Ltpe;
.implements Ltoe;


# static fields
.field private static final i:Lxhg;


# instance fields
.field public a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public b:Z

.field public final c:Lfay;

.field public final d:I

.field public e:Ltoc;

.field public f:I

.field public g:I

.field public h:Lqhw;

.field private final j:Lwyx;

.field private final k:Lwyx;

.field private final l:Ltol;

.field private final m:I

.field private final n:F

.field private o:Lwyx;

.field private p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field private q:I

.field private r:Z

.field private s:Z

.field private t:Lhvr;

.field private u:Landroid/view/View;

.field private v:Lucg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 204
    invoke-direct {p0, p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 6

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 6
    .line 7
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g:I

    .line 8
    .line 9
    :try_start_0
    sget-object v1, Lfba;->b:[I

    .line 10
    .line 11
    invoke-virtual {p1, p2, v1}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 12
    .line 13
    .line 14
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 15
    const v2, 0x3ecccccd    # 0.4f

    .line 16
    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    :try_start_1
    invoke-virtual {v1, v3, v2}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    iput v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 24
    .line 25
    const/16 v4, 0x9

    .line 26
    .line 27
    const/4 v5, 0x2

    .line 28
    invoke-virtual {v1, v5, v4}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    iput v4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 37
    .line 38
    .line 39
    :cond_0
    rem-int/lit8 v1, v4, 0x2

    .line 40
    .line 41
    if-nez v1, :cond_1

    .line 42
    .line 43
    add-float/2addr v2, v2

    .line 44
    const/high16 v1, 0x3f800000    # 1.0f

    .line 45
    .line 46
    cmpl-float v1, v2, v1

    .line 47
    .line 48
    if-lez v1, :cond_1

    .line 49
    .line 50
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 51
    .line 52
    const-string p1, "The bestCandidateWidthPercentile * 2 should not exceed 1 when there are even candidates, the middle two candidates will have the same width"

    .line 53
    .line 54
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_1
    const-string v1, "max_width"

    .line 59
    .line 60
    const/high16 v2, -0x40800000    # -1.0f

    .line 61
    .line 62
    invoke-static {p1, p2, v1, v2}, Lslx;->v(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;F)F

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    float-to-int v1, v1

    .line 67
    iput v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->m:I

    .line 68
    .line 69
    new-instance v1, Lfav;

    .line 70
    .line 71
    invoke-direct {v1, p1, p2}, Lfav;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0, p1, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->A(Landroid/content/Context;Lfav;)Ltol;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 79
    .line 80
    add-int/2addr v4, v0

    .line 81
    const-string p2, "expectedSize"

    .line 82
    .line 83
    invoke-static {v4, p2}, Lwcs;->aY(ILjava/lang/String;)V

    .line 84
    .line 85
    .line 86
    new-instance v0, Lwys;

    .line 87
    .line 88
    invoke-direct {v0, v4}, Lwym;-><init>(I)V

    .line 89
    .line 90
    .line 91
    move v1, v3

    .line 92
    :goto_0
    if-ge v1, v4, :cond_2

    .line 93
    .line 94
    invoke-virtual {p1}, Ltol;->e()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    const/16 v5, 0x8

    .line 99
    .line 100
    invoke-virtual {v2, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setVisibility(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    add-int/lit8 v1, v1, 0x1

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 114
    .line 115
    new-instance v0, Lfay;

    .line 116
    .line 117
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 118
    .line 119
    move-object v2, p1

    .line 120
    check-cast v2, Lxed;

    .line 121
    .line 122
    iget v2, v2, Lxed;->d:I

    .line 123
    .line 124
    sget-object v4, Lgjf;->o:Lomh;

    .line 125
    .line 126
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v4

    .line 130
    check-cast v4, Ljava/lang/Long;

    .line 131
    .line 132
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 133
    .line 134
    .line 135
    move-result v4

    .line 136
    invoke-direct {v0, v1, v2, v4}, Lfay;-><init>(Ltol;II)V

    .line 137
    .line 138
    .line 139
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 140
    .line 141
    const v1, 0x7f0b066e

    .line 142
    .line 143
    .line 144
    invoke-virtual {v0, v1}, Lfay;->setId(I)V

    .line 145
    .line 146
    .line 147
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 148
    .line 149
    invoke-virtual {v1, v0}, Ltol;->h(Landroid/view/View;)V

    .line 150
    .line 151
    .line 152
    iget v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 153
    .line 154
    invoke-static {v1, p2}, Lwcs;->aY(ILjava/lang/String;)V

    .line 155
    .line 156
    .line 157
    new-instance p2, Lwys;

    .line 158
    .line 159
    invoke-direct {p2, v1}, Lwym;-><init>(I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p2, p1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {p2}, Lwys;->g()Lwyx;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 173
    .line 174
    move-object p2, p1

    .line 175
    check-cast p2, Lxed;

    .line 176
    .line 177
    iget p2, p2, Lxed;->d:I

    .line 178
    .line 179
    :goto_1
    if-ge v3, p2, :cond_3

    .line 180
    .line 181
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    check-cast v0, Landroid/view/View;

    .line 186
    .line 187
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->addView(Landroid/view/View;)V

    .line 188
    .line 189
    .line 190
    add-int/lit8 v3, v3, 0x1

    .line 191
    .line 192
    goto :goto_1

    .line 193
    :cond_3
    return-void

    .line 194
    :catchall_0
    move-exception p0

    .line 195
    goto :goto_2

    .line 196
    :catchall_1
    move-exception p0

    .line 197
    const/4 v1, 0x0

    .line 198
    :goto_2
    if-eqz v1, :cond_4

    .line 199
    .line 200
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 201
    .line 202
    .line 203
    :cond_4
    throw p0
.end method

.method static F(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq v0, p1, :cond_0

    .line 3
    .line 4
    const/4 p1, 0x4

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/16 p1, 0x8

    .line 7
    .line 8
    :goto_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setVisibility(I)V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setEnabled(Z)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method static I(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lozm;IZ)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Ltol;->f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0e062f

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p3, p2, p4, v0}, Ltol;->d(ILozm;ZI)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setVisibility(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method static M(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZZZ)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setBackgroundResource(I)V

    .line 5
    .line 6
    .line 7
    :cond_0
    invoke-virtual {p0, p1, p3, p5}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 8
    .line 9
    .line 10
    if-nez p4, :cond_1

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public static O(Lqey;)Z
    .locals 1

    .line 1
    iget p0, p0, Lqey;->c:I

    .line 2
    .line 3
    const/4 v0, 0x7

    .line 4
    if-le p0, v0, :cond_0

    .line 5
    .line 6
    const/16 v0, 0x10

    .line 7
    .line 8
    if-gt p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method private final P()F
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 2
    .line 3
    check-cast v0, Lxed;

    .line 4
    .line 5
    iget v0, v0, Lxed;->d:I

    .line 6
    .line 7
    rem-int/lit8 v1, v0, 0x2

    .line 8
    .line 9
    const/high16 v2, 0x3f800000    # 1.0f

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 14
    .line 15
    sub-float/2addr v2, p0

    .line 16
    add-int/lit8 v0, v0, -0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 v1, 0x2

    .line 20
    if-le v0, v1, :cond_1

    .line 21
    .line 22
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 23
    .line 24
    add-float/2addr p0, p0

    .line 25
    sub-float/2addr v2, p0

    .line 26
    add-int/lit8 v0, v0, -0x2

    .line 27
    .line 28
    :goto_0
    int-to-float p0, v0

    .line 29
    div-float/2addr v2, p0

    .line 30
    goto :goto_1

    .line 31
    :cond_1
    const/4 v2, 0x0

    .line 32
    :goto_1
    return v2
.end method

.method private final Q()I
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-boolean v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->b:Z

    .line 7
    .line 8
    if-eqz v2, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    move v1, v2

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {v0, v1, v1}, Landroid/view/View;->measure(II)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredWidth()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    :cond_1
    :goto_0
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->m:I

    .line 26
    .line 27
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getWidth()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    sub-int/2addr p0, v1

    .line 36
    const/4 v0, 0x1

    .line 37
    invoke-static {p0, v0}, Ljava/lang/Math;->max(II)I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    return p0
.end method

.method private final R(I)Lozm;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Lozm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    return-object p0
.end method

.method private final S()Lwyx;
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lxed;

    .line 5
    .line 6
    iget v1, v1, Lxed;->d:I

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-ne v1, v2, :cond_0

    .line 10
    .line 11
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->i:Lxhg;

    .line 12
    .line 13
    sget-object v0, Lood;->a:Lood;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const/16 v0, 0x3c0

    .line 20
    .line 21
    const-string v1, "LatinFixedCountCandidatesHolderView.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView"

    .line 24
    .line 25
    const-string v3, "layoutViewsLegacy"

    .line 26
    .line 27
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string v0, "layoutViewsLegacy(): Does not support holder with single child view"

    .line 34
    .line 35
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const/4 p0, 0x0

    .line 39
    goto :goto_2

    .line 40
    :cond_0
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->P()F

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    div-int/lit8 v1, v1, 0x2

    .line 45
    .line 46
    new-instance v4, Lwys;

    .line 47
    .line 48
    const/4 v5, 0x4

    .line 49
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 50
    .line 51
    .line 52
    const/4 v5, 0x0

    .line 53
    :goto_0
    iget v6, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 54
    .line 55
    if-ge v5, v6, :cond_2

    .line 56
    .line 57
    invoke-direct {p0, v5, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->W(II)Z

    .line 58
    .line 59
    .line 60
    move-result v6

    .line 61
    if-eqz v6, :cond_1

    .line 62
    .line 63
    iget v6, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 64
    .line 65
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 66
    .line 67
    .line 68
    move-result-object v6

    .line 69
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_1
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    invoke-virtual {v4, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    :goto_1
    add-int/lit8 v5, v5, 0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_2
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    invoke-direct {p0, v0, v1, v3, v2}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 92
    .line 93
    .line 94
    move-object p0, v1

    .line 95
    :goto_2
    return-object p0
.end method

.method private final T(Lwyx;Lwyx;IZ)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    move v4, v3

    .line 9
    :goto_0
    move-object v5, v1

    .line 10
    check-cast v5, Lxed;

    .line 11
    .line 12
    iget v5, v5, Lxed;->d:I

    .line 13
    .line 14
    if-ge v4, v5, :cond_10

    .line 15
    .line 16
    invoke-virtual {v1, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v6

    .line 20
    check-cast v6, Landroid/view/View;

    .line 21
    .line 22
    move-object v7, v2

    .line 23
    check-cast v7, Lxed;

    .line 24
    .line 25
    iget v7, v7, Lxed;->d:I

    .line 26
    .line 27
    const/4 v8, -0x1

    .line 28
    add-int/2addr v7, v8

    .line 29
    if-ge v4, v7, :cond_0

    .line 30
    .line 31
    invoke-virtual {v2, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    check-cast v5, Ljava/lang/Float;

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    add-int/lit8 v5, v5, -0x1

    .line 39
    .line 40
    if-ne v4, v5, :cond_1

    .line 41
    .line 42
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    if-nez v5, :cond_1

    .line 47
    .line 48
    invoke-static {v2}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    check-cast v5, Ljava/lang/Float;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    const/4 v5, 0x0

    .line 56
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    :goto_1
    move/from16 v7, p3

    .line 61
    .line 62
    int-to-float v9, v7

    .line 63
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 64
    .line 65
    .line 66
    move-result v10

    .line 67
    mul-float/2addr v10, v9

    .line 68
    float-to-int v10, v10

    .line 69
    if-lez v10, :cond_f

    .line 70
    .line 71
    invoke-virtual {v6, v3}, Landroid/view/View;->setVisibility(I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 75
    .line 76
    .line 77
    move-result-object v11

    .line 78
    if-eqz v11, :cond_2

    .line 79
    .line 80
    iget v12, v11, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 81
    .line 82
    if-eq v12, v10, :cond_2

    .line 83
    .line 84
    iput v10, v11, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 85
    .line 86
    invoke-virtual {v6, v11}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 87
    .line 88
    .line 89
    :cond_2
    instance-of v10, v6, Lfay;

    .line 90
    .line 91
    if-eqz v10, :cond_e

    .line 92
    .line 93
    if-eqz p4, :cond_e

    .line 94
    .line 95
    check-cast v6, Lfay;

    .line 96
    .line 97
    iget v10, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 98
    .line 99
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 100
    .line 101
    .line 102
    move-result v5

    .line 103
    iget v11, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 104
    .line 105
    new-instance v12, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 108
    .line 109
    .line 110
    iget v13, v6, Lfay;->d:I

    .line 111
    .line 112
    const/4 v14, 0x2

    .line 113
    if-eq v13, v14, :cond_a

    .line 114
    .line 115
    rem-int/2addr v10, v14

    .line 116
    const/4 v14, 0x6

    .line 117
    const/4 v15, 0x5

    .line 118
    const/4 v3, 0x4

    .line 119
    const/4 v8, 0x3

    .line 120
    const/high16 v16, 0x40000000    # 2.0f

    .line 121
    .line 122
    if-nez v10, :cond_6

    .line 123
    .line 124
    if-eq v13, v8, :cond_5

    .line 125
    .line 126
    if-eq v13, v3, :cond_4

    .line 127
    .line 128
    if-eq v13, v15, :cond_3

    .line 129
    .line 130
    if-ne v13, v14, :cond_a

    .line 131
    .line 132
    invoke-static {v5, v11}, Lfay;->b(FF)Z

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    if-eqz v3, :cond_a

    .line 137
    .line 138
    div-float v5, v5, v16

    .line 139
    .line 140
    sub-float/2addr v5, v11

    .line 141
    div-float v11, v11, v16

    .line 142
    .line 143
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    goto/16 :goto_2

    .line 170
    .line 171
    :cond_3
    add-float v3, v11, v11

    .line 172
    .line 173
    invoke-static {v5, v3}, Lfay;->b(FF)Z

    .line 174
    .line 175
    .line 176
    move-result v3

    .line 177
    if-eqz v3, :cond_a

    .line 178
    .line 179
    div-float v5, v5, v16

    .line 180
    .line 181
    sub-float/2addr v5, v11

    .line 182
    div-float v3, v11, v16

    .line 183
    .line 184
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 185
    .line 186
    .line 187
    move-result-object v8

    .line 188
    invoke-virtual {v12, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 189
    .line 190
    .line 191
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 192
    .line 193
    .line 194
    move-result-object v3

    .line 195
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 202
    .line 203
    .line 204
    move-result-object v3

    .line 205
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    goto/16 :goto_2

    .line 212
    .line 213
    :cond_4
    add-float v3, v11, v11

    .line 214
    .line 215
    invoke-static {v5, v3}, Lfay;->b(FF)Z

    .line 216
    .line 217
    .line 218
    move-result v3

    .line 219
    if-eqz v3, :cond_a

    .line 220
    .line 221
    div-float v5, v5, v16

    .line 222
    .line 223
    sub-float/2addr v5, v11

    .line 224
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 225
    .line 226
    .line 227
    move-result-object v3

    .line 228
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    goto/16 :goto_2

    .line 245
    .line 246
    :cond_5
    add-float v3, v11, v11

    .line 247
    .line 248
    invoke-static {v5, v3}, Lfay;->b(FF)Z

    .line 249
    .line 250
    .line 251
    move-result v8

    .line 252
    if-eqz v8, :cond_a

    .line 253
    .line 254
    sub-float/2addr v5, v3

    .line 255
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 256
    .line 257
    .line 258
    move-result-object v3

    .line 259
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 266
    .line 267
    .line 268
    move-result-object v3

    .line 269
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    goto/16 :goto_2

    .line 273
    .line 274
    :cond_6
    if-eq v13, v8, :cond_9

    .line 275
    .line 276
    if-eq v13, v3, :cond_8

    .line 277
    .line 278
    if-eq v13, v15, :cond_7

    .line 279
    .line 280
    if-ne v13, v14, :cond_a

    .line 281
    .line 282
    invoke-static {v5, v11}, Lfay;->b(FF)Z

    .line 283
    .line 284
    .line 285
    move-result v3

    .line 286
    if-eqz v3, :cond_a

    .line 287
    .line 288
    sub-float/2addr v5, v11

    .line 289
    div-float v5, v5, v16

    .line 290
    .line 291
    div-float v5, v5, v16

    .line 292
    .line 293
    div-float v11, v11, v16

    .line 294
    .line 295
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 296
    .line 297
    .line 298
    move-result-object v3

    .line 299
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 300
    .line 301
    .line 302
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 306
    .line 307
    .line 308
    move-result-object v5

    .line 309
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 316
    .line 317
    .line 318
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 319
    .line 320
    .line 321
    goto :goto_2

    .line 322
    :cond_7
    invoke-static {v5, v11}, Lfay;->b(FF)Z

    .line 323
    .line 324
    .line 325
    move-result v3

    .line 326
    if-eqz v3, :cond_a

    .line 327
    .line 328
    sub-float/2addr v5, v11

    .line 329
    div-float v5, v5, v16

    .line 330
    .line 331
    div-float v3, v5, v16

    .line 332
    .line 333
    div-float v11, v11, v16

    .line 334
    .line 335
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 336
    .line 337
    .line 338
    move-result-object v5

    .line 339
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 340
    .line 341
    .line 342
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 343
    .line 344
    .line 345
    move-result-object v5

    .line 346
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 347
    .line 348
    .line 349
    invoke-virtual {v12, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 350
    .line 351
    .line 352
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 353
    .line 354
    .line 355
    move-result-object v3

    .line 356
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 357
    .line 358
    .line 359
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 360
    .line 361
    .line 362
    goto :goto_2

    .line 363
    :cond_8
    invoke-static {v5, v11}, Lfay;->b(FF)Z

    .line 364
    .line 365
    .line 366
    move-result v3

    .line 367
    if-eqz v3, :cond_a

    .line 368
    .line 369
    sub-float/2addr v5, v11

    .line 370
    div-float v5, v5, v16

    .line 371
    .line 372
    div-float v11, v11, v16

    .line 373
    .line 374
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 375
    .line 376
    .line 377
    move-result-object v3

    .line 378
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 379
    .line 380
    .line 381
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 382
    .line 383
    .line 384
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 385
    .line 386
    .line 387
    move-result-object v3

    .line 388
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 389
    .line 390
    .line 391
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 392
    .line 393
    .line 394
    goto :goto_2

    .line 395
    :cond_9
    invoke-static {v5, v11}, Lfay;->b(FF)Z

    .line 396
    .line 397
    .line 398
    move-result v3

    .line 399
    if-eqz v3, :cond_a

    .line 400
    .line 401
    sub-float/2addr v5, v11

    .line 402
    div-float v5, v5, v16

    .line 403
    .line 404
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 405
    .line 406
    .line 407
    move-result-object v3

    .line 408
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 409
    .line 410
    .line 411
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 412
    .line 413
    .line 414
    move-result-object v3

    .line 415
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 419
    .line 420
    .line 421
    :cond_a
    :goto_2
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 422
    .line 423
    .line 424
    move-result v3

    .line 425
    iget v5, v6, Lfay;->d:I

    .line 426
    .line 427
    if-ne v3, v5, :cond_c

    .line 428
    .line 429
    const/4 v3, 0x0

    .line 430
    :goto_3
    invoke-virtual {v12}, Ljava/util/ArrayList;->size()I

    .line 431
    .line 432
    .line 433
    move-result v5

    .line 434
    if-ge v3, v5, :cond_d

    .line 435
    .line 436
    iget-object v5, v6, Lfay;->c:Lwyx;

    .line 437
    .line 438
    invoke-virtual {v5, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v5

    .line 442
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 443
    .line 444
    invoke-virtual {v12, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object v8

    .line 448
    check-cast v8, Ljava/lang/Float;

    .line 449
    .line 450
    invoke-virtual {v8}, Ljava/lang/Float;->floatValue()F

    .line 451
    .line 452
    .line 453
    move-result v8

    .line 454
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 455
    .line 456
    .line 457
    move-result-object v10

    .line 458
    mul-float/2addr v8, v9

    .line 459
    iget v11, v10, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 460
    .line 461
    float-to-int v8, v8

    .line 462
    if-eq v11, v8, :cond_b

    .line 463
    .line 464
    iput v8, v10, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 465
    .line 466
    invoke-virtual {v5, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 467
    .line 468
    .line 469
    :cond_b
    add-int/lit8 v3, v3, 0x1

    .line 470
    .line 471
    goto :goto_3

    .line 472
    :cond_c
    const/4 v3, 0x0

    .line 473
    :goto_4
    iget-object v5, v6, Lfay;->c:Lwyx;

    .line 474
    .line 475
    move-object v8, v5

    .line 476
    check-cast v8, Lxed;

    .line 477
    .line 478
    iget v8, v8, Lxed;->d:I

    .line 479
    .line 480
    if-ge v3, v8, :cond_d

    .line 481
    .line 482
    invoke-virtual {v5, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object v5

    .line 486
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 487
    .line 488
    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    .line 489
    .line 490
    const/high16 v9, 0x3f800000    # 1.0f

    .line 491
    .line 492
    const/4 v10, -0x1

    .line 493
    const/4 v11, 0x0

    .line 494
    invoke-direct {v8, v11, v10, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    .line 495
    .line 496
    .line 497
    invoke-virtual {v5, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 498
    .line 499
    .line 500
    add-int/lit8 v3, v3, 0x1

    .line 501
    .line 502
    goto :goto_4

    .line 503
    :cond_d
    const/4 v11, 0x0

    .line 504
    goto :goto_5

    .line 505
    :cond_e
    move v11, v3

    .line 506
    goto :goto_5

    .line 507
    :cond_f
    move v11, v3

    .line 508
    const/16 v3, 0x8

    .line 509
    .line 510
    invoke-virtual {v6, v3}, Landroid/view/View;->setVisibility(I)V

    .line 511
    .line 512
    .line 513
    :goto_5
    add-int/lit8 v4, v4, 0x1

    .line 514
    .line 515
    move v3, v11

    .line 516
    goto/16 :goto_0

    .line 517
    .line 518
    :cond_10
    return-void
.end method

.method private final U(Z)V
    .locals 11

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Y()Z

    .line 2
    .line 3
    .line 4
    move-result v3

    .line 5
    iget-boolean v4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->r:Z

    .line 6
    .line 7
    const/4 v6, 0x0

    .line 8
    move v7, v6

    .line 9
    :goto_0
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 10
    .line 11
    if-ge v7, v0, :cond_5

    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 14
    .line 15
    invoke-virtual {v0, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Landroid/view/View;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    const/4 v1, 0x4

    .line 26
    if-eq v0, v1, :cond_1

    .line 27
    .line 28
    invoke-direct {p0, v7}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->X(I)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    const/4 v8, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    iget-object v9, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 36
    .line 37
    move v10, v6

    .line 38
    :goto_1
    iget v0, v9, Lfay;->d:I

    .line 39
    .line 40
    if-ge v10, v0, :cond_1

    .line 41
    .line 42
    iget-object v0, v9, Lfay;->a:Ltol;

    .line 43
    .line 44
    iget-object v1, v9, Lfay;->c:Lwyx;

    .line 45
    .line 46
    invoke-virtual {v1, v10}, Lwyx;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 51
    .line 52
    iget v2, v9, Lfay;->d:I

    .line 53
    .line 54
    add-int/lit8 v2, v2, -0x1

    .line 55
    .line 56
    if-ne v10, v2, :cond_0

    .line 57
    .line 58
    move v5, v8

    .line 59
    goto :goto_2

    .line 60
    :cond_0
    move v5, v6

    .line 61
    :goto_2
    move v2, p1

    .line 62
    invoke-static/range {v0 .. v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->M(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZZZ)V

    .line 63
    .line 64
    .line 65
    add-int/lit8 v10, v10, 0x1

    .line 66
    .line 67
    move p1, v2

    .line 68
    goto :goto_1

    .line 69
    :cond_1
    move v2, p1

    .line 70
    goto :goto_4

    .line 71
    :cond_2
    move v2, p1

    .line 72
    invoke-virtual {p0, v7}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    if-eqz v1, :cond_4

    .line 77
    .line 78
    iget p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 79
    .line 80
    if-ne p1, v8, :cond_3

    .line 81
    .line 82
    move v5, v8

    .line 83
    goto :goto_3

    .line 84
    :cond_3
    move v5, v6

    .line 85
    :goto_3
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 86
    .line 87
    invoke-static/range {v0 .. v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->M(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZZZ)V

    .line 88
    .line 89
    .line 90
    :cond_4
    :goto_4
    add-int/lit8 v7, v7, 0x1

    .line 91
    .line 92
    move p1, v2

    .line 93
    goto :goto_0

    .line 94
    :cond_5
    return-void
.end method

.method private final V()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->t:Lhvr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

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

.method private final W(II)Z
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p2, :cond_1

    .line 3
    .line 4
    add-int/lit8 p2, p2, -0x1

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-ne p1, p2, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 10
    .line 11
    check-cast p0, Lxed;

    .line 12
    .line 13
    iget p0, p0, Lxed;->d:I

    .line 14
    .line 15
    rem-int/lit8 p0, p0, 0x2

    .line 16
    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    :cond_0
    move v0, v1

    .line 20
    :cond_1
    return v0
.end method

.method private final X(I)Z
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 2
    .line 3
    add-int/lit8 p0, p0, -0x1

    .line 4
    .line 5
    if-ne p1, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method private final Y()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->r:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->s:Z

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public static z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Lozm;
    .locals 2

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    sget-object v1, Lqdz;->a:Lqdz;

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->b(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move-object p0, v0

    .line 14
    :goto_0
    if-eqz p0, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_1

    .line 21
    :cond_1
    move-object p0, v0

    .line 22
    :goto_1
    if-eqz p0, :cond_2

    .line 23
    .line 24
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 25
    .line 26
    goto :goto_2

    .line 27
    :cond_2
    move-object p0, v0

    .line 28
    :goto_2
    instance-of v1, p0, Ltoi;

    .line 29
    .line 30
    if-eqz v1, :cond_3

    .line 31
    .line 32
    check-cast p0, Ltoi;

    .line 33
    .line 34
    goto :goto_3

    .line 35
    :cond_3
    move-object p0, v0

    .line 36
    :goto_3
    if-eqz p0, :cond_4

    .line 37
    .line 38
    iget-object v0, p0, Ltoi;->a:Lozm;

    .line 39
    .line 40
    :cond_4
    return-object v0
.end method


# virtual methods
.method protected A(Landroid/content/Context;Lfav;)Ltol;
    .locals 2

    .line 1
    new-instance p0, Lfau;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-direct {p0, p1, p2, v0, v1}, Lfau;-><init>(Landroid/content/Context;Lfav;ZI)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public final B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 2

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 4
    .line 5
    move-object v1, v0

    .line 6
    check-cast v1, Lxed;

    .line 7
    .line 8
    iget v1, v1, Lxed;->d:I

    .line 9
    .line 10
    if-ge p1, v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 20
    .line 21
    iget v0, p0, Lfay;->b:I

    .line 22
    .line 23
    sub-int/2addr p1, v0

    .line 24
    if-ltz p1, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Lfay;->c:Lwyx;

    .line 27
    .line 28
    move-object v0, p0

    .line 29
    check-cast v0, Lxed;

    .line 30
    .line 31
    iget v0, v0, Lxed;->d:I

    .line 32
    .line 33
    if-ge p1, v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    const/4 p0, 0x0

    .line 43
    :goto_0
    return-object p0
.end method

.method public final C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 5

    .line 1
    if-ltz p1, :cond_4

    .line 2
    .line 3
    new-instance v0, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    move v2, v1

    .line 10
    :goto_0
    iget-object v3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 11
    .line 12
    move-object v4, v3

    .line 13
    check-cast v4, Lxed;

    .line 14
    .line 15
    iget v4, v4, Lxed;->d:I

    .line 16
    .line 17
    if-ge v2, v4, :cond_1

    .line 18
    .line 19
    invoke-virtual {v3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 24
    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-nez v4, :cond_0

    .line 32
    .line 33
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eqz v4, :cond_0

    .line 38
    .line 39
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    :goto_1
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 46
    .line 47
    invoke-virtual {v2}, Lfay;->getChildCount()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-ge v1, v3, :cond_3

    .line 52
    .line 53
    invoke-virtual {v2, v1}, Lfay;->getChildAt(I)Landroid/view/View;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    instance-of v3, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 58
    .line 59
    if-eqz v3, :cond_2

    .line 60
    .line 61
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 62
    .line 63
    if-eqz v2, :cond_2

    .line 64
    .line 65
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 66
    .line 67
    .line 68
    move-result v3

    .line 69
    if-nez v3, :cond_2

    .line 70
    .line 71
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    if-eqz v3, :cond_2

    .line 76
    .line 77
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result p0

    .line 87
    if-ge p1, p0, :cond_4

    .line 88
    .line 89
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 94
    .line 95
    goto :goto_2

    .line 96
    :cond_4
    const/4 p0, 0x0

    .line 97
    :goto_2
    return-object p0
.end method

.method public final D(Ljava/util/List;Ljava/util/ArrayList;)V
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    if-eqz v1, :cond_23

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-nez v3, :cond_23

    .line 14
    .line 15
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->v()Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-nez v3, :cond_23

    .line 20
    .line 21
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    const/4 v4, 0x0

    .line 26
    const/4 v5, 0x1

    .line 27
    if-ne v3, v5, :cond_0

    .line 28
    .line 29
    move v3, v5

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v3, v4

    .line 32
    :goto_0
    iget v6, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 33
    .line 34
    new-instance v7, Lwys;

    .line 35
    .line 36
    const/4 v8, 0x4

    .line 37
    invoke-direct {v7, v8}, Lwym;-><init>(I)V

    .line 38
    .line 39
    .line 40
    invoke-static {v1}, Lfat;->b(Ljava/util/List;)Z

    .line 41
    .line 42
    .line 43
    move-result v9

    .line 44
    const/4 v10, 0x3

    .line 45
    if-eqz v9, :cond_1

    .line 46
    .line 47
    invoke-static {v1}, Lfat;->e(Ljava/util/List;)Z

    .line 48
    .line 49
    .line 50
    move-result v9

    .line 51
    if-nez v9, :cond_1

    .line 52
    .line 53
    new-instance v9, Lfat;

    .line 54
    .line 55
    invoke-direct {v9, v1}, Lfat;-><init>(Ljava/util/List;)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    if-le v9, v5, :cond_2

    .line 64
    .line 65
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    new-instance v11, Lequ;

    .line 70
    .line 71
    invoke-direct {v11, v10}, Lequ;-><init>(I)V

    .line 72
    .line 73
    .line 74
    invoke-interface {v9, v11}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 75
    .line 76
    .line 77
    move-result v9

    .line 78
    if-nez v9, :cond_2

    .line 79
    .line 80
    new-instance v9, Lfat;

    .line 81
    .line 82
    invoke-direct {v9, v1}, Lfat;-><init>(Ljava/util/List;)V

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_2
    new-instance v9, Ltoj;

    .line 87
    .line 88
    invoke-direct {v9, v1}, Ltoj;-><init>(Ljava/util/List;)V

    .line 89
    .line 90
    .line 91
    :goto_1
    if-eqz v2, :cond_3

    .line 92
    .line 93
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 94
    .line 95
    .line 96
    :cond_3
    invoke-static {v1}, Lfat;->b(Ljava/util/List;)Z

    .line 97
    .line 98
    .line 99
    move-result v11

    .line 100
    move v13, v4

    .line 101
    move v12, v6

    .line 102
    :goto_2
    iget v14, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 103
    .line 104
    if-ge v6, v14, :cond_10

    .line 105
    .line 106
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result v16

    .line 110
    if-eqz v16, :cond_10

    .line 111
    .line 112
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v16

    .line 116
    const/16 v17, -0x1

    .line 117
    .line 118
    move-object/from16 v15, v16

    .line 119
    .line 120
    check-cast v15, Lozm;

    .line 121
    .line 122
    invoke-static {v15}, Lfat;->c(Lozm;)Z

    .line 123
    .line 124
    .line 125
    move-result v16

    .line 126
    if-eqz v16, :cond_4

    .line 127
    .line 128
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result v10

    .line 132
    if-ge v10, v14, :cond_4

    .line 133
    .line 134
    rem-int/lit8 v10, v14, 0x2

    .line 135
    .line 136
    if-nez v10, :cond_4

    .line 137
    .line 138
    if-nez v11, :cond_4

    .line 139
    .line 140
    move-object/from16 v21, v7

    .line 141
    .line 142
    goto/16 :goto_9

    .line 143
    .line 144
    :cond_4
    invoke-virtual {v0, v6}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 145
    .line 146
    .line 147
    move-result-object v10

    .line 148
    iput-object v10, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 149
    .line 150
    if-nez v10, :cond_5

    .line 151
    .line 152
    sget-object v2, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->i:Lxhg;

    .line 153
    .line 154
    sget-object v3, Lood;->a:Lood;

    .line 155
    .line 156
    invoke-virtual {v2, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    const/16 v3, 0x196

    .line 161
    .line 162
    const-string v9, "LatinFixedCountCandidatesHolderView.java"

    .line 163
    .line 164
    const-string v10, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView"

    .line 165
    .line 166
    const-string v11, "appendCandidatesInternal"

    .line 167
    .line 168
    invoke-interface {v2, v10, v11, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Lxhd;

    .line 173
    .line 174
    const-string v3, "SoftKeyView is null for %d"

    .line 175
    .line 176
    invoke-interface {v2, v3, v6}, Lxhd;->u(Ljava/lang/String;I)V

    .line 177
    .line 178
    .line 179
    move-object/from16 v21, v7

    .line 180
    .line 181
    goto/16 :goto_a

    .line 182
    .line 183
    :cond_5
    invoke-static {v15}, Lfat;->d(Lozm;)Z

    .line 184
    .line 185
    .line 186
    move-result v14

    .line 187
    if-eqz v14, :cond_6

    .line 188
    .line 189
    invoke-virtual {v7, v15}, Lwys;->h(Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    add-int/lit8 v13, v13, 0x1

    .line 193
    .line 194
    :cond_6
    invoke-direct {v0, v6}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->X(I)Z

    .line 195
    .line 196
    .line 197
    move-result v14

    .line 198
    if-nez v14, :cond_8

    .line 199
    .line 200
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 201
    .line 202
    .line 203
    move-result v14

    .line 204
    if-eqz v14, :cond_8

    .line 205
    .line 206
    iget-object v14, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 207
    .line 208
    invoke-static {v15}, Lfat;->c(Lozm;)Z

    .line 209
    .line 210
    .line 211
    move-result v18

    .line 212
    if-eqz v18, :cond_7

    .line 213
    .line 214
    move/from16 v26, v17

    .line 215
    .line 216
    move/from16 v17, v12

    .line 217
    .line 218
    move/from16 v12, v26

    .line 219
    .line 220
    goto :goto_3

    .line 221
    :cond_7
    add-int/lit8 v17, v12, 0x1

    .line 222
    .line 223
    :goto_3
    invoke-static {v14, v10, v15, v12, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->I(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lozm;IZ)V

    .line 224
    .line 225
    .line 226
    move v8, v5

    .line 227
    move-object/from16 v21, v7

    .line 228
    .line 229
    goto/16 :goto_8

    .line 230
    .line 231
    :cond_8
    iget-object v14, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 232
    .line 233
    invoke-static {v15}, Lfat;->c(Lozm;)Z

    .line 234
    .line 235
    .line 236
    move-result v18

    .line 237
    if-eqz v18, :cond_9

    .line 238
    .line 239
    move/from16 v26, v17

    .line 240
    .line 241
    move/from16 v17, v12

    .line 242
    .line 243
    move/from16 v12, v26

    .line 244
    .line 245
    goto :goto_4

    .line 246
    :cond_9
    add-int/lit8 v17, v12, 0x1

    .line 247
    .line 248
    :goto_4
    invoke-virtual {v14, v4}, Lfay;->setVisibility(I)V

    .line 249
    .line 250
    .line 251
    iget v4, v15, Lozm;->w:I

    .line 252
    .line 253
    if-ne v4, v8, :cond_d

    .line 254
    .line 255
    iget-object v4, v15, Lozm;->n:Ljava/lang/Object;

    .line 256
    .line 257
    instance-of v8, v4, [Lozm;

    .line 258
    .line 259
    if-eqz v8, :cond_c

    .line 260
    .line 261
    check-cast v4, [Lozm;

    .line 262
    .line 263
    array-length v8, v4

    .line 264
    iget-object v5, v14, Lfay;->c:Lwyx;

    .line 265
    .line 266
    move-object/from16 v20, v4

    .line 267
    .line 268
    move-object v4, v5

    .line 269
    check-cast v4, Lxed;

    .line 270
    .line 271
    iget v4, v4, Lxed;->d:I

    .line 272
    .line 273
    move-object/from16 v21, v7

    .line 274
    .line 275
    invoke-static {v8, v4}, Ljava/lang/Math;->min(II)I

    .line 276
    .line 277
    .line 278
    move-result v7

    .line 279
    iput v7, v14, Lfay;->d:I

    .line 280
    .line 281
    const/4 v7, 0x0

    .line 282
    :goto_5
    if-ge v7, v4, :cond_b

    .line 283
    .line 284
    invoke-virtual {v5, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v22

    .line 288
    move/from16 v23, v4

    .line 289
    .line 290
    move-object/from16 v4, v22

    .line 291
    .line 292
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 293
    .line 294
    move-object/from16 v22, v5

    .line 295
    .line 296
    if-ge v7, v8, :cond_a

    .line 297
    .line 298
    iget-object v5, v14, Lfay;->a:Ltol;

    .line 299
    .line 300
    move/from16 v24, v7

    .line 301
    .line 302
    aget-object v7, v20, v24

    .line 303
    .line 304
    move/from16 v25, v8

    .line 305
    .line 306
    add-int v8, v12, v24

    .line 307
    .line 308
    invoke-static {v5, v4, v7, v8, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->I(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lozm;IZ)V

    .line 309
    .line 310
    .line 311
    aget-object v4, v20, v24

    .line 312
    .line 313
    invoke-virtual {v14, v4}, Lfay;->a(Lozm;)V

    .line 314
    .line 315
    .line 316
    goto :goto_6

    .line 317
    :cond_a
    move/from16 v24, v7

    .line 318
    .line 319
    move/from16 v25, v8

    .line 320
    .line 321
    const/4 v5, 0x1

    .line 322
    invoke-static {v4, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->F(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 323
    .line 324
    .line 325
    :goto_6
    add-int/lit8 v7, v24, 0x1

    .line 326
    .line 327
    move-object/from16 v5, v22

    .line 328
    .line 329
    move/from16 v4, v23

    .line 330
    .line 331
    move/from16 v8, v25

    .line 332
    .line 333
    goto :goto_5

    .line 334
    :cond_b
    const/4 v5, 0x1

    .line 335
    iput-boolean v5, v14, Lfay;->e:Z

    .line 336
    .line 337
    move v8, v5

    .line 338
    goto :goto_8

    .line 339
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 340
    .line 341
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 342
    .line 343
    .line 344
    move-result-object v1

    .line 345
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 346
    .line 347
    .line 348
    move-result-object v1

    .line 349
    const-string v2, "Split candidate data is invalid: "

    .line 350
    .line 351
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    throw v0

    .line 359
    :cond_d
    move-object/from16 v21, v7

    .line 360
    .line 361
    iput v5, v14, Lfay;->d:I

    .line 362
    .line 363
    iget-object v4, v14, Lfay;->c:Lwyx;

    .line 364
    .line 365
    const/4 v5, 0x0

    .line 366
    invoke-virtual {v4, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    move-result-object v7

    .line 370
    check-cast v7, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 371
    .line 372
    iget-object v5, v14, Lfay;->a:Ltol;

    .line 373
    .line 374
    invoke-static {v5, v7, v15, v12, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->I(Ltol;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lozm;IZ)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {v14, v15}, Lfay;->a(Lozm;)V

    .line 378
    .line 379
    .line 380
    const/4 v5, 0x1

    .line 381
    :goto_7
    move-object v7, v4

    .line 382
    check-cast v7, Lxed;

    .line 383
    .line 384
    iget v7, v7, Lxed;->d:I

    .line 385
    .line 386
    if-ge v5, v7, :cond_e

    .line 387
    .line 388
    invoke-virtual {v4, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    move-result-object v7

    .line 392
    check-cast v7, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 393
    .line 394
    const/4 v8, 0x1

    .line 395
    invoke-static {v7, v8}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->F(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 396
    .line 397
    .line 398
    add-int/lit8 v5, v5, 0x1

    .line 399
    .line 400
    goto :goto_7

    .line 401
    :cond_e
    const/4 v5, 0x0

    .line 402
    const/4 v8, 0x1

    .line 403
    iput-boolean v5, v14, Lfay;->e:Z

    .line 404
    .line 405
    :goto_8
    invoke-static {v15}, Lfat;->c(Lozm;)Z

    .line 406
    .line 407
    .line 408
    move-result v4

    .line 409
    xor-int/2addr v4, v8

    .line 410
    invoke-virtual {v10, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setEnabled(Z)V

    .line 411
    .line 412
    .line 413
    if-eqz v2, :cond_f

    .line 414
    .line 415
    invoke-virtual {v2, v15}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    :cond_f
    add-int/lit8 v6, v6, 0x1

    .line 419
    .line 420
    move/from16 v12, v17

    .line 421
    .line 422
    :goto_9
    move-object/from16 v7, v21

    .line 423
    .line 424
    const/4 v4, 0x0

    .line 425
    const/4 v5, 0x1

    .line 426
    const/4 v8, 0x4

    .line 427
    goto/16 :goto_2

    .line 428
    .line 429
    :cond_10
    move-object/from16 v21, v7

    .line 430
    .line 431
    const/16 v17, -0x1

    .line 432
    .line 433
    :goto_a
    iput v6, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 434
    .line 435
    invoke-static {v1}, Lfat;->e(Ljava/util/List;)Z

    .line 436
    .line 437
    .line 438
    move-result v2

    .line 439
    const/4 v5, 0x0

    .line 440
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    check-cast v1, Lozm;

    .line 445
    .line 446
    iget v1, v1, Lozm;->w:I

    .line 447
    .line 448
    const/high16 v3, 0x3f800000    # 1.0f

    .line 449
    .line 450
    if-lez v13, :cond_15

    .line 451
    .line 452
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 453
    .line 454
    move-object v5, v4

    .line 455
    check-cast v5, Lxed;

    .line 456
    .line 457
    iget v5, v5, Lxed;->d:I

    .line 458
    .line 459
    if-ge v13, v5, :cond_15

    .line 460
    .line 461
    if-nez v2, :cond_15

    .line 462
    .line 463
    new-instance v1, Lwys;

    .line 464
    .line 465
    const/4 v2, 0x4

    .line 466
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 467
    .line 468
    .line 469
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->P()F

    .line 470
    .line 471
    .line 472
    move-result v2

    .line 473
    const/16 v19, 0x1

    .line 474
    .line 475
    shr-int/lit8 v5, v5, 0x1

    .line 476
    .line 477
    const/4 v6, 0x0

    .line 478
    :goto_b
    iget v7, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 479
    .line 480
    add-int/lit8 v7, v7, -0x1

    .line 481
    .line 482
    if-ge v6, v7, :cond_14

    .line 483
    .line 484
    iget-object v7, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 485
    .line 486
    invoke-virtual {v7, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object v7

    .line 490
    check-cast v7, Landroid/view/View;

    .line 491
    .line 492
    invoke-virtual {v7}, Landroid/view/View;->isEnabled()Z

    .line 493
    .line 494
    .line 495
    move-result v8

    .line 496
    if-nez v8, :cond_11

    .line 497
    .line 498
    const/4 v7, 0x0

    .line 499
    invoke-static {v7}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 500
    .line 501
    .line 502
    move-result-object v7

    .line 503
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    goto :goto_c

    .line 507
    :cond_11
    const v8, 0x7f0b015a

    .line 508
    .line 509
    .line 510
    invoke-virtual {v7, v8}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 511
    .line 512
    .line 513
    move-result-object v7

    .line 514
    if-eqz v7, :cond_12

    .line 515
    .line 516
    const/4 v8, 0x0

    .line 517
    invoke-virtual {v7, v8}, Landroid/view/View;->setVisibility(I)V

    .line 518
    .line 519
    .line 520
    :cond_12
    invoke-direct {v0, v6, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->W(II)Z

    .line 521
    .line 522
    .line 523
    move-result v7

    .line 524
    if-eqz v7, :cond_13

    .line 525
    .line 526
    iget v7, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 527
    .line 528
    sub-float/2addr v3, v7

    .line 529
    invoke-static {v7}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 530
    .line 531
    .line 532
    move-result-object v7

    .line 533
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 534
    .line 535
    .line 536
    goto :goto_c

    .line 537
    :cond_13
    sub-float/2addr v3, v2

    .line 538
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 539
    .line 540
    .line 541
    move-result-object v7

    .line 542
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 543
    .line 544
    .line 545
    :goto_c
    add-int/lit8 v6, v6, 0x1

    .line 546
    .line 547
    goto :goto_b

    .line 548
    :cond_14
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 549
    .line 550
    .line 551
    move-result-object v2

    .line 552
    invoke-virtual {v1, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 553
    .line 554
    .line 555
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 556
    .line 557
    .line 558
    move-result-object v1

    .line 559
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 560
    .line 561
    .line 562
    move-result v2

    .line 563
    const/4 v5, 0x1

    .line 564
    invoke-direct {v0, v4, v1, v2, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 565
    .line 566
    .line 567
    goto :goto_e

    .line 568
    :cond_15
    const/4 v5, 0x1

    .line 569
    iget v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 570
    .line 571
    const/16 v4, 0x8

    .line 572
    .line 573
    if-eq v2, v5, :cond_1b

    .line 574
    .line 575
    const/high16 v3, 0x3f000000    # 0.5f

    .line 576
    .line 577
    const/4 v5, 0x2

    .line 578
    if-eq v2, v5, :cond_18

    .line 579
    .line 580
    const/4 v6, 0x3

    .line 581
    if-ne v2, v6, :cond_17

    .line 582
    .line 583
    const/4 v2, 0x4

    .line 584
    if-ne v14, v2, :cond_17

    .line 585
    .line 586
    :goto_d
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 587
    .line 588
    move-object v2, v1

    .line 589
    check-cast v2, Lxed;

    .line 590
    .line 591
    iget v2, v2, Lxed;->d:I

    .line 592
    .line 593
    add-int/lit8 v2, v2, -0x1

    .line 594
    .line 595
    if-ge v5, v2, :cond_16

    .line 596
    .line 597
    invoke-virtual {v1, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 598
    .line 599
    .line 600
    move-result-object v1

    .line 601
    check-cast v1, Landroid/view/View;

    .line 602
    .line 603
    invoke-virtual {v1, v4}, Landroid/view/View;->setVisibility(I)V

    .line 604
    .line 605
    .line 606
    add-int/lit8 v5, v5, 0x1

    .line 607
    .line 608
    goto :goto_d

    .line 609
    :cond_16
    iget v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->n:F

    .line 610
    .line 611
    sub-float/2addr v3, v2

    .line 612
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 613
    .line 614
    .line 615
    move-result-object v3

    .line 616
    add-float/2addr v2, v2

    .line 617
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 618
    .line 619
    .line 620
    move-result-object v2

    .line 621
    invoke-static {v3, v2, v3}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 622
    .line 623
    .line 624
    move-result-object v2

    .line 625
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 626
    .line 627
    .line 628
    move-result v3

    .line 629
    const/4 v5, 0x0

    .line 630
    invoke-direct {v0, v1, v2, v3, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 631
    .line 632
    .line 633
    move-object v1, v2

    .line 634
    goto :goto_11

    .line 635
    :cond_17
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->S()Lwyx;

    .line 636
    .line 637
    .line 638
    move-result-object v1

    .line 639
    goto :goto_e

    .line 640
    :cond_18
    const/16 v2, 0x9

    .line 641
    .line 642
    if-eq v1, v2, :cond_19

    .line 643
    .line 644
    rem-int/2addr v14, v5

    .line 645
    if-eqz v14, :cond_19

    .line 646
    .line 647
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->S()Lwyx;

    .line 648
    .line 649
    .line 650
    move-result-object v1

    .line 651
    :goto_e
    const/4 v5, 0x0

    .line 652
    goto :goto_11

    .line 653
    :cond_19
    const/4 v1, 0x1

    .line 654
    :goto_f
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 655
    .line 656
    move-object v5, v2

    .line 657
    check-cast v5, Lxed;

    .line 658
    .line 659
    iget v5, v5, Lxed;->d:I

    .line 660
    .line 661
    add-int/lit8 v5, v5, -0x1

    .line 662
    .line 663
    if-ge v1, v5, :cond_1a

    .line 664
    .line 665
    invoke-virtual {v2, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 666
    .line 667
    .line 668
    move-result-object v2

    .line 669
    check-cast v2, Landroid/view/View;

    .line 670
    .line 671
    invoke-virtual {v2, v4}, Landroid/view/View;->setVisibility(I)V

    .line 672
    .line 673
    .line 674
    add-int/lit8 v1, v1, 0x1

    .line 675
    .line 676
    goto :goto_f

    .line 677
    :cond_1a
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 678
    .line 679
    .line 680
    move-result-object v1

    .line 681
    invoke-static {v1, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 682
    .line 683
    .line 684
    move-result-object v1

    .line 685
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 686
    .line 687
    .line 688
    move-result v3

    .line 689
    const/4 v5, 0x0

    .line 690
    invoke-direct {v0, v2, v1, v3, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 691
    .line 692
    .line 693
    goto :goto_11

    .line 694
    :cond_1b
    const/4 v1, 0x0

    .line 695
    :goto_10
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 696
    .line 697
    move-object v5, v2

    .line 698
    check-cast v5, Lxed;

    .line 699
    .line 700
    iget v5, v5, Lxed;->d:I

    .line 701
    .line 702
    add-int/lit8 v5, v5, -0x1

    .line 703
    .line 704
    if-ge v1, v5, :cond_1c

    .line 705
    .line 706
    invoke-virtual {v2, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 707
    .line 708
    .line 709
    move-result-object v2

    .line 710
    check-cast v2, Landroid/view/View;

    .line 711
    .line 712
    invoke-virtual {v2, v4}, Landroid/view/View;->setVisibility(I)V

    .line 713
    .line 714
    .line 715
    add-int/lit8 v1, v1, 0x1

    .line 716
    .line 717
    goto :goto_10

    .line 718
    :cond_1c
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 719
    .line 720
    .line 721
    move-result-object v1

    .line 722
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 723
    .line 724
    .line 725
    move-result-object v1

    .line 726
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 727
    .line 728
    .line 729
    move-result v3

    .line 730
    const/4 v5, 0x0

    .line 731
    invoke-direct {v0, v2, v1, v3, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 732
    .line 733
    .line 734
    :goto_11
    iput-object v1, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->o:Lwyx;

    .line 735
    .line 736
    if-eqz v1, :cond_1d

    .line 737
    .line 738
    check-cast v1, Lxed;

    .line 739
    .line 740
    iget v1, v1, Lxed;->d:I

    .line 741
    .line 742
    iput v1, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 743
    .line 744
    goto :goto_12

    .line 745
    :cond_1d
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->G()V

    .line 746
    .line 747
    .line 748
    :goto_12
    invoke-direct {v0, v5}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 749
    .line 750
    .line 751
    invoke-virtual/range {v21 .. v21}, Lwys;->g()Lwyx;

    .line 752
    .line 753
    .line 754
    move-result-object v1

    .line 755
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 756
    .line 757
    .line 758
    move-result v2

    .line 759
    if-nez v2, :cond_23

    .line 760
    .line 761
    move-object v2, v1

    .line 762
    check-cast v2, Lxed;

    .line 763
    .line 764
    iget v2, v2, Lxed;->d:I

    .line 765
    .line 766
    const/4 v3, 0x0

    .line 767
    const/4 v4, 0x0

    .line 768
    const/4 v5, 0x0

    .line 769
    :goto_13
    if-ge v5, v2, :cond_21

    .line 770
    .line 771
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 772
    .line 773
    .line 774
    move-result-object v6

    .line 775
    check-cast v6, Lozm;

    .line 776
    .line 777
    iget v7, v6, Lozm;->w:I

    .line 778
    .line 779
    const/4 v8, 0x6

    .line 780
    if-ne v7, v8, :cond_1e

    .line 781
    .line 782
    const/16 v19, 0x0

    .line 783
    .line 784
    goto :goto_14

    .line 785
    :cond_1e
    const/16 v19, 0x1

    .line 786
    .line 787
    :goto_14
    const/4 v8, 0x1

    .line 788
    xor-int/lit8 v9, v19, 0x1

    .line 789
    .line 790
    or-int/2addr v3, v9

    .line 791
    const/4 v8, 0x4

    .line 792
    if-ne v7, v8, :cond_1f

    .line 793
    .line 794
    iget-object v6, v6, Lozm;->n:Ljava/lang/Object;

    .line 795
    .line 796
    instance-of v7, v6, [Lozm;

    .line 797
    .line 798
    if-eqz v7, :cond_20

    .line 799
    .line 800
    check-cast v6, [Lozm;

    .line 801
    .line 802
    array-length v6, v6

    .line 803
    add-int/2addr v4, v6

    .line 804
    goto :goto_15

    .line 805
    :cond_1f
    add-int/lit8 v4, v4, 0x1

    .line 806
    .line 807
    :cond_20
    :goto_15
    add-int/lit8 v5, v5, 0x1

    .line 808
    .line 809
    goto :goto_13

    .line 810
    :cond_21
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->h:Lqhw;

    .line 811
    .line 812
    if-eqz v1, :cond_23

    .line 813
    .line 814
    if-eqz v3, :cond_22

    .line 815
    .line 816
    sget-object v2, Lgyn;->O:Lgyn;

    .line 817
    .line 818
    const/4 v5, 0x0

    .line 819
    new-array v3, v5, [Ljava/lang/Object;

    .line 820
    .line 821
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 822
    .line 823
    .line 824
    goto :goto_16

    .line 825
    :cond_22
    const/4 v5, 0x0

    .line 826
    :goto_16
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->h:Lqhw;

    .line 827
    .line 828
    sget-object v1, Lgyn;->U:Lgyn;

    .line 829
    .line 830
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 831
    .line 832
    .line 833
    move-result-object v2

    .line 834
    const/4 v8, 0x1

    .line 835
    new-array v3, v8, [Ljava/lang/Object;

    .line 836
    .line 837
    aput-object v2, v3, v5

    .line 838
    .line 839
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 840
    .line 841
    .line 842
    :cond_23
    return-void
.end method

.method public final E()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->V()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->t:Lhvr;

    .line 8
    .line 9
    iget-object v1, v0, Lhvr;->a:Landroid/view/View;

    .line 10
    .line 11
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->removeView(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->u:Landroid/view/View;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->addView(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    iput-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->u:Landroid/view/View;

    .line 23
    .line 24
    :cond_0
    iput-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->t:Lhvr;

    .line 25
    .line 26
    iget-object p0, v0, Lhvr;->e:Ljava/lang/Runnable;

    .line 27
    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final G()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 6
    .line 7
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g:I

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 11
    .line 12
    return-void
.end method

.method public final synthetic H()V
    .locals 0

    .line 1
    return-void
.end method

.method public final J(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->s:Z

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final K(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-nez p1, :cond_0

    .line 5
    .line 6
    iput-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->b:Z

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-nez p1, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    :cond_1
    iput-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->b:Z

    .line 17
    .line 18
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 19
    .line 20
    new-instance v0, Lfaw;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Lfaw;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i(Ltqh;)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-void
.end method

.method public final L(Lhvr;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->V()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->t:Lhvr;

    .line 8
    .line 9
    if-eq p1, v0, :cond_8

    .line 10
    .line 11
    :cond_0
    iget-object v0, p1, Lhvr;->f:Ljava/util/function/Consumer;

    .line 12
    .line 13
    const v1, 0x7f0b066e

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    if-eqz v1, :cond_7

    .line 21
    .line 22
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 23
    .line 24
    iget-boolean v2, v1, Lfay;->e:Z

    .line 25
    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    iget-boolean v2, p1, Lhvr;->c:Z

    .line 29
    .line 30
    if-nez v2, :cond_1

    .line 31
    .line 32
    if-eqz v0, :cond_8

    .line 33
    .line 34
    sget-object p0, Lhvq;->c:Lhvq;

    .line 35
    .line 36
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->v()Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-nez v2, :cond_2

    .line 45
    .line 46
    if-eqz v0, :cond_8

    .line 47
    .line 48
    sget-object p0, Lhvq;->d:Lhvq;

    .line 49
    .line 50
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :cond_2
    iget-object v0, p1, Lhvr;->a:Landroid/view/View;

    .line 55
    .line 56
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    if-eqz v2, :cond_3

    .line 61
    .line 62
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->i:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const/16 p1, 0x1e6

    .line 71
    .line 72
    const-string v0, "LatinFixedCountCandidatesHolderView.java"

    .line 73
    .line 74
    const-string v1, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView"

    .line 75
    .line 76
    const-string v2, "showPreemptiveFixedCandidateView"

    .line 77
    .line 78
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string p1, "The preemptive candidate has already been added"

    .line 85
    .line 86
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    :cond_3
    invoke-virtual {v1}, Lfay;->getWidth()I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->removeView(Landroid/view/View;)V

    .line 95
    .line 96
    .line 97
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->t:Lhvr;

    .line 98
    .line 99
    iget-object v3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->u:Landroid/view/View;

    .line 100
    .line 101
    if-nez v3, :cond_4

    .line 102
    .line 103
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->u:Landroid/view/View;

    .line 104
    .line 105
    :cond_4
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->addView(Landroid/view/View;)V

    .line 106
    .line 107
    .line 108
    new-instance v1, Landroid/graphics/Rect;

    .line 109
    .line 110
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getLocalVisibleRect(Landroid/graphics/Rect;)Z

    .line 114
    .line 115
    .line 116
    invoke-static {v0, v1}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 121
    .line 122
    .line 123
    move-result p0

    .line 124
    add-int/lit8 p0, p0, 0x4

    .line 125
    .line 126
    const/16 v1, 0x8

    .line 127
    .line 128
    if-lt p0, v2, :cond_5

    .line 129
    .line 130
    iget p0, p1, Lhvr;->b:I

    .line 131
    .line 132
    if-eqz p0, :cond_5

    .line 133
    .line 134
    invoke-virtual {v0, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    if-eqz p0, :cond_5

    .line 139
    .line 140
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 141
    .line 142
    .line 143
    :cond_5
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    const-string v3, "has_shown_jarvis_candidate_tooltip"

    .line 152
    .line 153
    const/4 v4, 0x0

    .line 154
    invoke-virtual {v2, v3, v4, v4}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 155
    .line 156
    .line 157
    move-result v2

    .line 158
    if-nez v2, :cond_6

    .line 159
    .line 160
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-eqz v2, :cond_6

    .line 165
    .line 166
    check-cast v0, Landroid/widget/FrameLayout;

    .line 167
    .line 168
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getChildCount()I

    .line 169
    .line 170
    .line 171
    move-result v2

    .line 172
    if-eqz v2, :cond_6

    .line 173
    .line 174
    invoke-virtual {v0, v4}, Landroid/widget/FrameLayout;->getChildAt(I)Landroid/view/View;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-static {}, Loyz;->a()Loyq;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    const-string v3, "JARVIS_CANDIDATE_TOOLTIP"

    .line 183
    .line 184
    invoke-virtual {v2, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    sget-object v3, Loyw;->a:Loyw;

    .line 188
    .line 189
    iput-object v3, v2, Loyq;->a:Loyw;

    .line 190
    .line 191
    iput-object v0, v2, Loyq;->d:Landroid/view/View;

    .line 192
    .line 193
    const v3, 0x7f0e0193

    .line 194
    .line 195
    .line 196
    invoke-virtual {v2, v3}, Loyq;->A(I)V

    .line 197
    .line 198
    .line 199
    const/4 v3, 0x1

    .line 200
    invoke-virtual {v2, v3}, Loyq;->r(Z)V

    .line 201
    .line 202
    .line 203
    new-instance v3, Lffj;

    .line 204
    .line 205
    const/16 v4, 0xd

    .line 206
    .line 207
    invoke-direct {v3, v0, v4}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 208
    .line 209
    .line 210
    iput-object v3, v2, Loyq;->b:Loyy;

    .line 211
    .line 212
    const v0, 0x7f140531

    .line 213
    .line 214
    .line 215
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-virtual {v2, v0}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 220
    .line 221
    .line 222
    sget-object v0, Loyx;->c:Loyx;

    .line 223
    .line 224
    iput-object v0, v2, Loyq;->h:Loyx;

    .line 225
    .line 226
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 227
    .line 228
    invoke-virtual {v2, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 229
    .line 230
    .line 231
    new-instance v0, Lggy;

    .line 232
    .line 233
    const/4 v3, 0x5

    .line 234
    invoke-direct {v0, v3}, Lggy;-><init>(I)V

    .line 235
    .line 236
    .line 237
    iput-object v0, v2, Loyq;->e:Loyv;

    .line 238
    .line 239
    new-instance v0, Lhug;

    .line 240
    .line 241
    invoke-direct {v0, p0, v1}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 242
    .line 243
    .line 244
    iput-object v0, v2, Loyq;->k:Ljava/lang/Runnable;

    .line 245
    .line 246
    invoke-virtual {v2}, Loyq;->a()Loyz;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 251
    .line 252
    .line 253
    :cond_6
    iget-object p0, p1, Lhvr;->d:Ljava/lang/Runnable;

    .line 254
    .line 255
    if-eqz p0, :cond_8

    .line 256
    .line 257
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 258
    .line 259
    .line 260
    goto :goto_0

    .line 261
    :cond_7
    if-eqz v0, :cond_8

    .line 262
    .line 263
    sget-object p0, Lhvq;->b:Lhvq;

    .line 264
    .line 265
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    :cond_8
    :goto_0
    return-void
.end method

.method public final N()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->o:Lwyx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->j:Lwyx;

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Q()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x1

    .line 12
    invoke-direct {p0, v1, v0, v2, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->T(Lwyx;Lwyx;IZ)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 2
    .line 3
    return p0
.end method

.method public final e(I)Lozm;
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 2
    .line 3
    if-ltz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iput p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 16
    .line 17
    if-ltz p1, :cond_2

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->B(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    const/4 v1, 0x1

    .line 26
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 27
    .line 28
    .line 29
    :cond_1
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->R(I)Lozm;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_2
    const/4 p0, 0x0

    .line 35
    :goto_0
    return-object p0
.end method

.method public final f(Lqey;)Lozm;
    .locals 3

    .line 1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget v1, p1, Lqey;->c:I

    .line 6
    .line 7
    const/16 v2, 0x15

    .line 8
    .line 9
    if-eq v1, v2, :cond_2

    .line 10
    .line 11
    const/16 v2, 0x16

    .line 12
    .line 13
    if-eq v1, v2, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->y(Lqey;)I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-ltz p1, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 27
    .line 28
    if-ltz p1, :cond_1

    .line 29
    .line 30
    add-int/lit8 v0, v0, -0x1

    .line 31
    .line 32
    if-ge p1, v0, :cond_1

    .line 33
    .line 34
    add-int/lit8 p1, p1, 0x1

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    const/4 p0, 0x0

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iget p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 44
    .line 45
    if-lez p1, :cond_3

    .line 46
    .line 47
    add-int/lit8 p1, p1, -0x1

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_3
    if-gez p1, :cond_4

    .line 55
    .line 56
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g()Lozm;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :cond_4
    const/4 p1, 0x0

    .line 62
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->R(I)Lozm;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    :goto_0
    return-object p0
.end method

.method public final g()Lozm;
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final gK()Lozm;
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->q:I

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->R(I)Lozm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final gL([I)V
    .locals 1

    .line 1
    new-instance v0, Lucg;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lucg;-><init>([I)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->v:Lucg;

    .line 7
    .line 8
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 9
    .line 10
    iput-object p1, p0, Ltol;->j:[I

    .line 11
    .line 12
    return-void
.end method

.method public final gM(F)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 2
    .line 3
    iput p1, p0, Ltol;->e:F

    .line 4
    .line 5
    return-void
.end method

.method public final h()Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    return-object p0
.end method

.method public final j(Ljava/util/List;)Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->D(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public final k(Ljava/util/List;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->D(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final l()V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 4
    .line 5
    move-object v3, v2

    .line 6
    check-cast v3, Lxed;

    .line 7
    .line 8
    iget v3, v3, Lxed;->d:I

    .line 9
    .line 10
    if-ge v1, v3, :cond_0

    .line 11
    .line 12
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 17
    .line 18
    invoke-static {v2, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->F(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 19
    .line 20
    .line 21
    add-int/lit8 v1, v1, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->E()V

    .line 25
    .line 26
    .line 27
    iput-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->r:Z

    .line 28
    .line 29
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 30
    .line 31
    iput v0, v1, Lfay;->d:I

    .line 32
    .line 33
    const/4 v2, 0x4

    .line 34
    invoke-virtual {v1, v2}, Lfay;->setVisibility(I)V

    .line 35
    .line 36
    .line 37
    iget-object v1, v1, Lfay;->c:Lwyx;

    .line 38
    .line 39
    move-object v2, v1

    .line 40
    check-cast v2, Lxed;

    .line 41
    .line 42
    iget v2, v2, Lxed;->d:I

    .line 43
    .line 44
    move v3, v0

    .line 45
    :goto_1
    if-ge v3, v2, :cond_2

    .line 46
    .line 47
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 52
    .line 53
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    if-nez v5, :cond_1

    .line 58
    .line 59
    invoke-static {v4, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->F(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 60
    .line 61
    .line 62
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->G()V

    .line 66
    .line 67
    .line 68
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->r:Z

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final synthetic n(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lwsj;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 2
    .line 3
    iput-object p1, v0, Ltol;->h:Lwsj;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    move v1, v0

    .line 7
    :goto_0
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 8
    .line 9
    move-object v3, v2

    .line 10
    check-cast v3, Lxed;

    .line 11
    .line 12
    iget v3, v3, Lxed;->d:I

    .line 13
    .line 14
    if-ge v1, v3, :cond_0

    .line 15
    .line 16
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 21
    .line 22
    iput-object p1, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 28
    .line 29
    iget-object p0, p0, Lfay;->c:Lwyx;

    .line 30
    .line 31
    move-object v1, p0

    .line 32
    check-cast v1, Lxed;

    .line 33
    .line 34
    iget v1, v1, Lxed;->d:I

    .line 35
    .line 36
    :goto_1
    if-ge v0, v1, :cond_1

    .line 37
    .line 38
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 43
    .line 44
    iput-object p1, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 45
    .line 46
    add-int/lit8 v0, v0, 0x1

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_1
    return-void
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e:Ltoc;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    if-lez p1, :cond_1

    .line 6
    .line 7
    if-gtz p4, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Ltoc;->a()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-interface {p0}, Ltoc;->b()V

    .line 14
    .line 15
    .line 16
    :cond_1
    :goto_0
    return-void
.end method

.method public final r(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 2
    .line 3
    iput-boolean p1, v0, Ltol;->i:Z

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    move v1, v0

    .line 7
    :goto_0
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 8
    .line 9
    move-object v3, v2

    .line 10
    check-cast v3, Lxed;

    .line 11
    .line 12
    iget v3, v3, Lxed;->d:I

    .line 13
    .line 14
    if-ge v1, v3, :cond_0

    .line 15
    .line 16
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 21
    .line 22
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->m(Z)V

    .line 23
    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 29
    .line 30
    iget-object p0, p0, Lfay;->c:Lwyx;

    .line 31
    .line 32
    move-object v1, p0

    .line 33
    check-cast v1, Lxed;

    .line 34
    .line 35
    iget v1, v1, Lxed;->d:I

    .line 36
    .line 37
    :goto_1
    if-ge v0, v1, :cond_1

    .line 38
    .line 39
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 44
    .line 45
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->m(Z)V

    .line 46
    .line 47
    .line 48
    add-int/lit8 v0, v0, 0x1

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_1
    return-void
.end method

.method public final s(Ltoc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e:Ltoc;

    .line 2
    .line 3
    return-void
.end method

.method public final setLayoutDirection(I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getLayoutDirection()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-super {p0, p1}, Landroid/widget/LinearLayout;->setLayoutDirection(I)V

    .line 6
    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final t(FF)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 2
    .line 3
    iput p1, p0, Ltol;->f:F

    .line 4
    .line 5
    return-void
.end method

.method public final u(Ltqj;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l:Ltol;

    .line 2
    .line 3
    iput-object p1, v0, Ltol;->g:Ltqj;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    move v1, v0

    .line 7
    :goto_0
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->k:Lwyx;

    .line 8
    .line 9
    move-object v3, v2

    .line 10
    check-cast v3, Lxed;

    .line 11
    .line 12
    iget v3, v3, Lxed;->d:I

    .line 13
    .line 14
    if-ge v1, v3, :cond_0

    .line 15
    .line 16
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 21
    .line 22
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 23
    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 29
    .line 30
    iget-object p0, p0, Lfay;->c:Lwyx;

    .line 31
    .line 32
    move-object v1, p0

    .line 33
    check-cast v1, Lxed;

    .line 34
    .line 35
    iget v1, v1, Lxed;->d:I

    .line 36
    .line 37
    :goto_1
    if-ge v0, v1, :cond_1

    .line 38
    .line 39
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 44
    .line 45
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 46
    .line 47
    .line 48
    add-int/lit8 v0, v0, 0x1

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_1
    return-void
.end method

.method public final v()Z
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 2
    .line 3
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 4
    .line 5
    if-lt v0, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final w()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getHeight()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-lez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final x(Lozm;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const/4 p1, -0x1

    .line 6
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 7
    .line 8
    .line 9
    invoke-direct {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 10
    .line 11
    .line 12
    goto :goto_1

    .line 13
    :cond_0
    invoke-direct {p0, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->U(Z)V

    .line 14
    .line 15
    .line 16
    move v2, v1

    .line 17
    :goto_0
    iget v3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 18
    .line 19
    if-ge v2, v3, :cond_2

    .line 20
    .line 21
    invoke-direct {p0, v2}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->R(I)Lozm;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-virtual {p1, v3}, Lozm;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_1

    .line 30
    .line 31
    invoke-virtual {p0, v2}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e(I)Lozm;

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    move v0, v1

    .line 39
    :goto_1
    return v0
.end method

.method public y(Lqey;)I
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->v:Lucg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->Y()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lucg;->h(Lqey;)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, -0x1

    .line 17
    :goto_0
    return p0
.end method
