.class public Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;
.super Landroid/widget/LinearLayout;
.source "PG"

# interfaces
.implements Ltoe;
.implements Ltpe;


# instance fields
.field protected a:Landroid/view/View;

.field protected b:I

.field protected final c:Ltol;

.field protected final d:I

.field protected e:I

.field protected final f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field protected g:Z

.field protected h:I

.field protected i:Z

.field protected j:I

.field private k:I

.field private l:Ltoc;

.field private m:Z

.field private n:Z

.field private o:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field private p:Ljava/util/List;

.field private final q:I

.field private r:Lucg;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 58
    invoke-direct {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 5

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 6
    .line 7
    const-string v0, "max_candidates_count"

    .line 8
    .line 9
    const/16 v1, 0x9

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-static {p1, p2, v2, v0, v1}, Lslx;->d(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;I)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->d:I

    .line 17
    .line 18
    const-string v1, "deletable_label"

    .line 19
    .line 20
    invoke-static {p1, p2, v2, v1}, Lslx;->k(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    new-array v0, v0, [Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 25
    .line 26
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 27
    .line 28
    new-instance v0, Ltol;

    .line 29
    .line 30
    new-instance v3, Ltom;

    .line 31
    .line 32
    invoke-direct {v3, p1, p2}, Ltom;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 33
    .line 34
    .line 35
    const/4 v4, 0x0

    .line 36
    invoke-direct {v0, p1, v3, v1, v4}, Ltol;-><init>(Landroid/content/Context;Ltom;Ljava/lang/String;I)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 40
    .line 41
    const-string v0, "center_single_candidate"

    .line 42
    .line 43
    invoke-static {p1, p2, v2, v0, v4}, Lslx;->o(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->i:Z

    .line 48
    .line 49
    const-string v0, "candidate_popup_layout"

    .line 50
    .line 51
    invoke-static {p1, p2, v2, v0, v4}, Lslx;->f(Landroid/content/Context;Landroid/util/AttributeSet;Ljava/lang/String;Ljava/lang/String;I)I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    iput p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->q:I

    .line 56
    .line 57
    return-void
.end method

.method private final D(I)Lozm;
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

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
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->n:Z

    .line 9
    .line 10
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->F()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    return-object p0
.end method

.method private final E(I)V
    .locals 12

    .line 1
    if-lez p1, :cond_0

    .line 2
    .line 3
    iput p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 4
    .line 5
    :cond_0
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    if-lez v0, :cond_9

    .line 9
    .line 10
    if-lez p1, :cond_9

    .line 11
    .line 12
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->B()V

    .line 13
    .line 14
    .line 15
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->C()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 29
    .line 30
    sub-int/2addr p1, v3

    .line 31
    :cond_1
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->d:I

    .line 32
    .line 33
    div-int v3, p1, v3

    .line 34
    .line 35
    const/4 v4, 0x0

    .line 36
    iput v4, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 37
    .line 38
    move v5, v4

    .line 39
    :goto_0
    iget v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 40
    .line 41
    const/16 v7, 0x8

    .line 42
    .line 43
    if-ge v5, v6, :cond_3

    .line 44
    .line 45
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 46
    .line 47
    aget-object v6, v6, v5

    .line 48
    .line 49
    if-eqz v6, :cond_2

    .line 50
    .line 51
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    if-eq v8, v7, :cond_2

    .line 56
    .line 57
    invoke-static {v6}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->y(Landroid/view/View;)I

    .line 58
    .line 59
    .line 60
    move-result v7

    .line 61
    invoke-static {v3, v7}, Ljava/lang/Math;->max(II)I

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    iget v8, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 66
    .line 67
    add-int/2addr v8, v7

    .line 68
    iput v8, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 69
    .line 70
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    iput v7, v6, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 75
    .line 76
    :cond_2
    add-int/lit8 v5, v5, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 80
    .line 81
    if-gt v3, p1, :cond_4

    .line 82
    .line 83
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->A(I)V

    .line 84
    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_4
    move v5, v4

    .line 88
    :goto_1
    iget v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 89
    .line 90
    if-ge v5, v6, :cond_6

    .line 91
    .line 92
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 93
    .line 94
    aget-object v6, v6, v5

    .line 95
    .line 96
    if-eqz v6, :cond_5

    .line 97
    .line 98
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 99
    .line 100
    .line 101
    move-result v8

    .line 102
    if-eq v8, v7, :cond_5

    .line 103
    .line 104
    int-to-float v8, v3

    .line 105
    int-to-float v9, p1

    .line 106
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 111
    .line 112
    .line 113
    move-result-object v11

    .line 114
    iget v11, v11, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 115
    .line 116
    int-to-float v11, v11

    .line 117
    div-float/2addr v9, v8

    .line 118
    mul-float/2addr v11, v9

    .line 119
    float-to-int v8, v11

    .line 120
    iput v8, v10, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 121
    .line 122
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->requestLayout()V

    .line 123
    .line 124
    .line 125
    :cond_5
    add-int/lit8 v5, v5, 0x1

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_6
    :goto_2
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    iput v1, p1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 133
    .line 134
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getContext()Landroid/content/Context;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-static {p1}, Lpvr;->r(Landroid/content/Context;)Z

    .line 139
    .line 140
    .line 141
    move-result p1

    .line 142
    if-eqz p1, :cond_7

    .line 143
    .line 144
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->requestLayout()V

    .line 145
    .line 146
    .line 147
    :cond_7
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 148
    .line 149
    if-eqz p1, :cond_b

    .line 150
    .line 151
    if-eq v0, v2, :cond_8

    .line 152
    .line 153
    move v4, v7

    .line 154
    :cond_8
    invoke-virtual {p1, v4}, Landroid/view/View;->setVisibility(I)V

    .line 155
    .line 156
    .line 157
    if-eqz v2, :cond_b

    .line 158
    .line 159
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 160
    .line 161
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 166
    .line 167
    iput v0, p1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 168
    .line 169
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 170
    .line 171
    invoke-virtual {p0, p1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 172
    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_9
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 176
    .line 177
    if-ne p1, v1, :cond_a

    .line 178
    .line 179
    move p1, v1

    .line 180
    :cond_a
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->p:Ljava/util/List;

    .line 181
    .line 182
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->l()V

    .line 183
    .line 184
    .line 185
    const/4 v2, 0x0

    .line 186
    invoke-virtual {p0, v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->z(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 187
    .line 188
    .line 189
    if-eq p1, v1, :cond_b

    .line 190
    .line 191
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 192
    .line 193
    .line 194
    :cond_b
    :goto_3
    return-void
.end method

.method private final F()V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 4
    .line 5
    if-ge v1, v2, :cond_1

    .line 6
    .line 7
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 8
    .line 9
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 10
    .line 11
    aget-object v4, v4, v1

    .line 12
    .line 13
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->G()Z

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    add-int/lit8 v2, v2, -0x1

    .line 18
    .line 19
    if-ne v1, v2, :cond_0

    .line 20
    .line 21
    const/4 v2, 0x1

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    move v2, v0

    .line 24
    :goto_1
    invoke-virtual {v3, v4, v5, v2}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v1, v1, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    return-void
.end method

.method private final G()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->m:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method protected static y(Landroid/view/View;)I
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0, v0}, Landroid/view/View;->measure(II)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredWidth()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method


# virtual methods
.method protected final A(I)V
    .locals 6

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-ne v0, v2, :cond_1

    .line 6
    .line 7
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 8
    .line 9
    if-gt v0, p1, :cond_0

    .line 10
    .line 11
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->i:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    move v0, v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iput p1, p0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 26
    .line 27
    goto :goto_2

    .line 28
    :cond_1
    :goto_0
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 29
    .line 30
    if-eqz v2, :cond_5

    .line 31
    .line 32
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 33
    .line 34
    if-eqz v2, :cond_5

    .line 35
    .line 36
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 37
    .line 38
    sub-int v3, p1, v3

    .line 39
    .line 40
    div-int/2addr v3, v0

    .line 41
    move v0, v1

    .line 42
    :goto_1
    iget v4, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 43
    .line 44
    const/4 v5, -0x1

    .line 45
    add-int/2addr v4, v5

    .line 46
    if-ge v1, v4, :cond_3

    .line 47
    .line 48
    aget-object v4, v2, v1

    .line 49
    .line 50
    if-eqz v4, :cond_2

    .line 51
    .line 52
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    iget v5, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 57
    .line 58
    add-int/2addr v5, v3

    .line 59
    iput v5, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 60
    .line 61
    aget-object v4, v2, v1

    .line 62
    .line 63
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    iget v4, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 68
    .line 69
    add-int/2addr v0, v4

    .line 70
    aget-object v4, v2, v1

    .line 71
    .line 72
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->requestLayout()V

    .line 73
    .line 74
    .line 75
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    aget-object v1, v2, v4

    .line 79
    .line 80
    if-eqz v1, :cond_4

    .line 81
    .line 82
    sub-int/2addr p1, v0

    .line 83
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 88
    .line 89
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 90
    .line 91
    add-int/2addr p1, v5

    .line 92
    aget-object p1, v2, p1

    .line 93
    .line 94
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->requestLayout()V

    .line 95
    .line 96
    .line 97
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    iput v5, p0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 102
    .line 103
    :cond_5
    :goto_2
    return-void
.end method

.method protected final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-virtual {v0, v1, v1}, Landroid/view/View;->measure(II)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredWidth()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method protected final C()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final H()V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->E(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final K(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->a:Landroid/view/View;

    .line 2
    .line 3
    return-void
.end method

.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 2
    .line 3
    return p0
.end method

.method public final e(I)Lozm;
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 2
    .line 3
    if-ge p1, v0, :cond_2

    .line 4
    .line 5
    const/4 v0, -0x1

    .line 6
    if-lt p1, v0, :cond_2

    .line 7
    .line 8
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 9
    .line 10
    if-ltz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iput p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 23
    .line 24
    if-ltz p1, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 34
    .line 35
    .line 36
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->gK()Lozm;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_2
    const/4 p0, 0x0

    .line 42
    :goto_0
    return-object p0
.end method

.method public final f(Lqey;)Lozm;
    .locals 4

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget v1, p1, Lqey;->c:I

    .line 6
    .line 7
    const/16 v2, 0x15

    .line 8
    .line 9
    const/4 v3, -0x1

    .line 10
    if-eq v1, v2, :cond_3

    .line 11
    .line 12
    const/16 v2, 0x16

    .line 13
    .line 14
    if-eq v1, v2, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->r:Lucg;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->G()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0, p1}, Lucg;->h(Lqey;)I

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    :cond_0
    if-ltz v3, :cond_2

    .line 31
    .line 32
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 33
    .line 34
    if-ge v3, p1, :cond_2

    .line 35
    .line 36
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 42
    .line 43
    if-ltz p1, :cond_2

    .line 44
    .line 45
    add-int/2addr v0, v3

    .line 46
    if-ge p1, v0, :cond_2

    .line 47
    .line 48
    add-int/lit8 p1, p1, 0x1

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    const/4 p0, 0x0

    .line 56
    goto :goto_0

    .line 57
    :cond_3
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 58
    .line 59
    if-lez p1, :cond_4

    .line 60
    .line 61
    add-int/2addr p1, v3

    .line 62
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_4
    if-gez p1, :cond_5

    .line 68
    .line 69
    const/4 p1, 0x0

    .line 70
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->D(I)Lozm;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    goto :goto_0

    .line 75
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->gK()Lozm;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    :goto_0
    return-object p0
.end method

.method public final g()Lozm;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->D(I)Lozm;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final gK()Lozm;
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 2
    .line 3
    if-ltz v0, :cond_0

    .line 4
    .line 5
    iget v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 6
    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 14
    .line 15
    invoke-static {p0}, Lswn;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Lozm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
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
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->r:Lucg;

    .line 7
    .line 8
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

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
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 2
    .line 3
    iput p1, p0, Ltol;->e:F

    .line 4
    .line 5
    return-void
.end method

.method public final h()Lozm;
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, -0x1

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->D(I)Lozm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->o:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    return-object p0
.end method

.method public final j(Ljava/util/List;)Ljava/util/List;
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->z(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 19
    .line 20
    .line 21
    move-object p0, v0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final k(Ljava/util/List;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->z(Ljava/util/List;Ljava/util/ArrayList;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 3
    .line 4
    iget v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 5
    .line 6
    const/4 v2, -0x1

    .line 7
    if-eq v1, v2, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Landroid/view/View;->setSelected(Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput v2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->k:I

    .line 19
    .line 20
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 21
    .line 22
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->o:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 26
    .line 27
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->p:Ljava/util/List;

    .line 28
    .line 29
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->m:Z

    .line 2
    .line 3
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->F()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic n(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lwsj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 2
    .line 3
    iput-object p1, p0, Ltol;->h:Lwsj;

    .line 4
    .line 5
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Landroid/widget/LinearLayout;->onLayout(ZIIII)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getWidth()I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    iget p2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 9
    .line 10
    if-eq p2, p1, :cond_0

    .line 11
    .line 12
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->E(I)V

    .line 13
    .line 14
    .line 15
    new-instance p1, Ltfh;

    .line 16
    .line 17
    const/16 p2, 0x10

    .line 18
    .line 19
    invoke-direct {p1, p0, p2}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->post(Ljava/lang/Runnable;)Z

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->l:Ltoc;

    .line 2
    .line 3
    if-eqz p2, :cond_1

    .line 4
    .line 5
    if-lez p1, :cond_1

    .line 6
    .line 7
    if-gtz p4, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 10
    .line 11
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getMeasuredHeight()I

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    iput p2, p1, Ltol;->d:I

    .line 16
    .line 17
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->l:Ltoc;

    .line 18
    .line 19
    invoke-interface {p0}, Ltoc;->a()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-eq p3, p1, :cond_1

    .line 24
    .line 25
    invoke-interface {p2}, Ltoc;->b()V

    .line 26
    .line 27
    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 2
    .line 3
    iput-boolean p1, p0, Ltol;->i:Z

    .line 4
    .line 5
    return-void
.end method

.method public final s(Ltoc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->l:Ltoc;

    .line 2
    .line 3
    return-void
.end method

.method public final t(FF)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 2
    .line 3
    iput p1, p0, Ltol;->f:F

    .line 4
    .line 5
    return-void
.end method

.method public final u(Ltqj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 2
    .line 3
    iput-object p1, p0, Ltol;->g:Ltqj;

    .line 4
    .line 5
    return-void
.end method

.method public final v()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 2
    .line 3
    return p0
.end method

.method public final w()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getHeight()I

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
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const/4 p1, -0x1

    .line 6
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 7
    .line 8
    .line 9
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->n:Z

    .line 10
    .line 11
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->F()V

    .line 12
    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_0
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->n:Z

    .line 16
    .line 17
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->F()V

    .line 18
    .line 19
    .line 20
    move v2, v0

    .line 21
    :goto_0
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 22
    .line 23
    if-ge v2, v3, :cond_2

    .line 24
    .line 25
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 30
    .line 31
    invoke-static {v3}, Lswn;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Lozm;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    if-ne p1, v3, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e(I)Lozm;

    .line 38
    .line 39
    .line 40
    :goto_1
    move v0, v1

    .line 41
    goto :goto_2

    .line 42
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_2
    :goto_2
    return v0
.end method

.method public final z(Ljava/util/List;Ljava/util/ArrayList;)V
    .locals 12

    .line 1
    if-eqz p1, :cond_11

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_11

    .line 8
    .line 9
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 10
    .line 11
    if-nez v0, :cond_11

    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->p:Ljava/util/List;

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    new-instance v0, Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->p:Ljava/util/List;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 26
    .line 27
    .line 28
    :goto_0
    if-eqz p2, :cond_1

    .line 29
    .line 30
    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 31
    .line 32
    .line 33
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->B()V

    .line 34
    .line 35
    .line 36
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 37
    .line 38
    if-gtz v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getWidth()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    int-to-float v0, v0

    .line 45
    invoke-static {p0}, Ltrw;->a(Landroid/view/View;)F

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    div-float/2addr v0, v1

    .line 50
    float-to-int v0, v0

    .line 51
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->j:I

    .line 52
    .line 53
    :cond_2
    const/4 v1, 0x1

    .line 54
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->C()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 63
    .line 64
    sub-int v3, v0, v3

    .line 65
    .line 66
    iget v4, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->d:I

    .line 67
    .line 68
    div-int v5, v3, v4

    .line 69
    .line 70
    if-eqz v2, :cond_3

    .line 71
    .line 72
    move v0, v3

    .line 73
    :cond_3
    new-instance v3, Ltoj;

    .line 74
    .line 75
    invoke-direct {v3, p1}, Ltoj;-><init>(Ljava/util/List;)V

    .line 76
    .line 77
    .line 78
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 79
    .line 80
    :goto_1
    iget v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 81
    .line 82
    const/4 v7, 0x0

    .line 83
    if-ge v6, v4, :cond_a

    .line 84
    .line 85
    invoke-virtual {v3}, Ltoj;->hasNext()Z

    .line 86
    .line 87
    .line 88
    move-result v6

    .line 89
    if-eqz v6, :cond_a

    .line 90
    .line 91
    invoke-virtual {v3}, Ltoj;->a()Lozm;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 96
    .line 97
    iget v9, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 98
    .line 99
    aget-object v9, v8, v9

    .line 100
    .line 101
    if-nez v9, :cond_4

    .line 102
    .line 103
    iget-object v9, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 104
    .line 105
    invoke-virtual {v9}, Ltol;->e()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 106
    .line 107
    .line 108
    move-result-object v9

    .line 109
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 110
    .line 111
    aput-object v9, v8, v10

    .line 112
    .line 113
    invoke-virtual {p0, v9}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->addView(Landroid/view/View;)V

    .line 114
    .line 115
    .line 116
    :cond_4
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 117
    .line 118
    invoke-virtual {v8, v9}, Ltol;->f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 119
    .line 120
    .line 121
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 122
    .line 123
    iget v11, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->q:I

    .line 124
    .line 125
    invoke-virtual {v8, v10, v6, v7, v11}, Ltol;->d(ILozm;ZI)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 126
    .line 127
    .line 128
    move-result-object v10

    .line 129
    invoke-virtual {v9, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 130
    .line 131
    .line 132
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->G()Z

    .line 133
    .line 134
    .line 135
    move-result v10

    .line 136
    invoke-virtual {v8, v9, v10, v7}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 137
    .line 138
    .line 139
    invoke-static {v9}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->y(Landroid/view/View;)I

    .line 140
    .line 141
    .line 142
    move-result v8

    .line 143
    if-ge v8, v5, :cond_5

    .line 144
    .line 145
    move v8, v5

    .line 146
    :cond_5
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 147
    .line 148
    if-lez v10, :cond_8

    .line 149
    .line 150
    if-eqz v2, :cond_6

    .line 151
    .line 152
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 153
    .line 154
    add-int/2addr v10, v8

    .line 155
    if-le v10, v0, :cond_8

    .line 156
    .line 157
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 158
    .line 159
    goto :goto_3

    .line 160
    :cond_6
    invoke-virtual {v3}, Ltoj;->hasNext()Z

    .line 161
    .line 162
    .line 163
    move-result v10

    .line 164
    if-nez v10, :cond_7

    .line 165
    .line 166
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 167
    .line 168
    add-int/2addr v10, v8

    .line 169
    if-le v10, v0, :cond_8

    .line 170
    .line 171
    iget p2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 172
    .line 173
    sub-int/2addr v0, p2

    .line 174
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_7
    invoke-virtual {v3}, Ltoj;->hasNext()Z

    .line 178
    .line 179
    .line 180
    move-result v10

    .line 181
    if-eqz v10, :cond_8

    .line 182
    .line 183
    iget v10, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 184
    .line 185
    add-int/2addr v10, v8

    .line 186
    iget v11, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 187
    .line 188
    add-int/2addr v10, v11

    .line 189
    if-le v10, v0, :cond_8

    .line 190
    .line 191
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 192
    .line 193
    sub-int/2addr v0, v11

    .line 194
    :goto_2
    move v2, v1

    .line 195
    goto :goto_3

    .line 196
    :cond_8
    if-eqz p2, :cond_9

    .line 197
    .line 198
    invoke-virtual {p2, v6}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    :cond_9
    invoke-virtual {v9, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setVisibility(I)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    iput v8, v6, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 209
    .line 210
    iget v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 211
    .line 212
    add-int/2addr v6, v8

    .line 213
    iput v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->h:I

    .line 214
    .line 215
    iget v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 216
    .line 217
    add-int/2addr v6, v1

    .line 218
    iput v6, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 219
    .line 220
    goto/16 :goto_1

    .line 221
    .line 222
    :cond_a
    :goto_3
    const/4 p2, -0x1

    .line 223
    if-lez p1, :cond_b

    .line 224
    .line 225
    iget v5, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 226
    .line 227
    if-ge p1, v5, :cond_b

    .line 228
    .line 229
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 230
    .line 231
    add-int/2addr p1, p2

    .line 232
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 233
    .line 234
    .line 235
    move-result-object p1

    .line 236
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 237
    .line 238
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->G()Z

    .line 239
    .line 240
    .line 241
    move-result v6

    .line 242
    invoke-virtual {v5, p1, v6, v7}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 243
    .line 244
    .line 245
    :cond_b
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 246
    .line 247
    if-ne p1, v4, :cond_c

    .line 248
    .line 249
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 250
    .line 251
    if-nez v2, :cond_c

    .line 252
    .line 253
    invoke-virtual {v3}, Ltoj;->hasNext()Z

    .line 254
    .line 255
    .line 256
    move-result p1

    .line 257
    if-eqz p1, :cond_c

    .line 258
    .line 259
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->b:I

    .line 260
    .line 261
    sub-int/2addr v0, p1

    .line 262
    move v2, v1

    .line 263
    :cond_c
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 264
    .line 265
    if-lez p1, :cond_d

    .line 266
    .line 267
    add-int/2addr p1, p2

    .line 268
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getChildAt(I)Landroid/view/View;

    .line 269
    .line 270
    .line 271
    move-result-object p1

    .line 272
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 273
    .line 274
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->c:Ltol;

    .line 275
    .line 276
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->G()Z

    .line 277
    .line 278
    .line 279
    move-result v5

    .line 280
    invoke-virtual {v3, p1, v5, v1}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 281
    .line 282
    .line 283
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->o:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 284
    .line 285
    :cond_d
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->A(I)V

    .line 286
    .line 287
    .line 288
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->g:Z

    .line 289
    .line 290
    if-eqz p1, :cond_f

    .line 291
    .line 292
    if-nez v2, :cond_e

    .line 293
    .line 294
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 295
    .line 296
    .line 297
    move-result-object p1

    .line 298
    iput v0, p1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 299
    .line 300
    goto :goto_4

    .line 301
    :cond_e
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 302
    .line 303
    .line 304
    move-result-object p1

    .line 305
    iput p2, p1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 306
    .line 307
    :cond_f
    :goto_4
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->e:I

    .line 308
    .line 309
    :goto_5
    if-ge p1, v4, :cond_11

    .line 310
    .line 311
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/FixedSizeCandidatesHolderView;->f:[Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 312
    .line 313
    aget-object p2, p2, p1

    .line 314
    .line 315
    if-eqz p2, :cond_10

    .line 316
    .line 317
    const/16 v0, 0x8

    .line 318
    .line 319
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setVisibility(I)V

    .line 320
    .line 321
    .line 322
    :cond_10
    add-int/lit8 p1, p1, 0x1

    .line 323
    .line 324
    goto :goto_5

    .line 325
    :cond_11
    return-void
.end method
