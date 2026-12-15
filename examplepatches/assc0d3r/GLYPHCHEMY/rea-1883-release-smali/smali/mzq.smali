.class public Lmzq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ltqj;

.field public b:Lwsj;

.field public c:F

.field public d:Z

.field public e:Z

.field public f:Z

.field private final g:Landroid/content/Context;

.field private final h:Lmvg;

.field private final i:Z

.field private final j:Landroid/util/SparseArray;

.field private final k:Lnav;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lmvg;Landroid/util/AttributeSet;Z)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmzq;->j:Landroid/util/SparseArray;

    .line 10
    .line 11
    new-instance v0, Lfds;

    .line 12
    .line 13
    const/16 v1, 0xa

    .line 14
    .line 15
    invoke-direct {v0, v1}, Lfds;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lmzq;->b:Lwsj;

    .line 19
    .line 20
    const/high16 v0, 0x3f800000    # 1.0f

    .line 21
    .line 22
    iput v0, p0, Lmzq;->c:F

    .line 23
    .line 24
    iput-object p1, p0, Lmzq;->g:Landroid/content/Context;

    .line 25
    .line 26
    iput-object p2, p0, Lmzq;->h:Lmvg;

    .line 27
    .line 28
    iput-boolean p4, p0, Lmzq;->i:Z

    .line 29
    .line 30
    if-eqz p3, :cond_1

    .line 31
    .line 32
    :try_start_0
    sget-object p2, Lnbi;->c:[I

    .line 33
    .line 34
    const/4 p4, 0x0

    .line 35
    invoke-virtual {p1, p3, p2, p4, p4}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 36
    .line 37
    .line 38
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 39
    const/4 p2, 0x3

    .line 40
    :try_start_1
    invoke-virtual {p1, p2, p4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 41
    .line 42
    .line 43
    move-result p2

    .line 44
    const/4 p3, 0x4

    .line 45
    invoke-virtual {p1, p3, p4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 46
    .line 47
    .line 48
    move-result p3

    .line 49
    invoke-static {p2, p3}, Lnav;->a(II)Lnau;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const/4 p3, 0x1

    .line 54
    invoke-virtual {p1, p3, p4}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 55
    .line 56
    .line 57
    move-result p3

    .line 58
    invoke-virtual {p2, p3}, Lnau;->c(Z)V

    .line 59
    .line 60
    .line 61
    const/4 p3, 0x2

    .line 62
    invoke-virtual {p1, p3, p4}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 63
    .line 64
    .line 65
    move-result p3

    .line 66
    invoke-virtual {p2, p3}, Lnau;->d(Z)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p1, p4, p4}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 70
    .line 71
    .line 72
    move-result p3

    .line 73
    invoke-virtual {p2, p3}, Lnau;->b(Z)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p2}, Lnau;->a()Lnav;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    iput-object p2, p0, Lmzq;->k:Lnav;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 81
    .line 82
    if-eqz p1, :cond_2

    .line 83
    .line 84
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    goto :goto_0

    .line 90
    :catchall_1
    move-exception p0

    .line 91
    const/4 p1, 0x0

    .line 92
    :goto_0
    if-eqz p1, :cond_0

    .line 93
    .line 94
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 95
    .line 96
    .line 97
    :cond_0
    throw p0

    .line 98
    :cond_1
    sget-object p1, Lnav;->a:Lnav;

    .line 99
    .line 100
    iput-object p1, p0, Lmzq;->k:Lnav;

    .line 101
    .line 102
    :cond_2
    :goto_1
    return-void
.end method

.method public static b(Lmvd;IZZ)I
    .locals 2

    .line 1
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    const/4 v0, 0x4

    .line 6
    new-array v0, v0, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    aput-object p2, v0, v1

    .line 10
    .line 11
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const/4 p2, 0x2

    .line 16
    aput-object p1, v0, p2

    .line 17
    .line 18
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    const/4 p2, 0x0

    .line 23
    aput-object p0, v0, p2

    .line 24
    .line 25
    const/4 p0, 0x3

    .line 26
    aput-object p1, v0, p0

    .line 27
    .line 28
    invoke-static {v0}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    return p0
.end method


# virtual methods
.method public final a(Lmvd;I)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmzq;->i:Z

    .line 2
    .line 3
    iget-object p0, p0, Lmzq;->h:Lmvg;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Lmvd;->a(Lmvg;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p1, p0}, Lmvd;->f(Lmvg;)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    if-eqz p0, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 29
    .line 30
    .line 31
    move-result p2

    .line 32
    :cond_1
    return p2
.end method

.method public final c(Lmvd;Z)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 8

    .line 1
    iget-object v0, p0, Lmzq;->k:Lnav;

    .line 2
    .line 3
    iget v4, v0, Lnav;->c:I

    .line 4
    .line 5
    iget-boolean v5, v0, Lnav;->d:Z

    .line 6
    .line 7
    iget-boolean v6, v0, Lnav;->e:Z

    .line 8
    .line 9
    iget-boolean v7, v0, Lnav;->f:Z

    .line 10
    .line 11
    move-object v1, p0

    .line 12
    move-object v2, p1

    .line 13
    move v3, p2

    .line 14
    invoke-virtual/range {v1 .. v7}, Lmzq;->d(Lmvd;ZIZZZ)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final d(Lmvd;ZIZZZ)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 7

    .line 1
    invoke-virtual {p0, p1, p3}, Lmzq;->a(Lmvd;I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-boolean v1, p0, Lmzq;->e:Z

    .line 6
    .line 7
    iget-boolean v2, p0, Lmzq;->f:Z

    .line 8
    .line 9
    invoke-static {p1, v0, v1, v2}, Lmzq;->b(Lmvd;IZZ)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    iget-object v2, p0, Lmzq;->j:Landroid/util/SparseArray;

    .line 14
    .line 15
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 20
    .line 21
    if-nez v3, :cond_a

    .line 22
    .line 23
    new-instance v3, Lqgs;

    .line 24
    .line 25
    invoke-direct {v3}, Lqgs;-><init>()V

    .line 26
    .line 27
    .line 28
    const/4 v4, 0x1

    .line 29
    iput-boolean v4, v3, Lqgs;->r:Z

    .line 30
    .line 31
    iput v0, v3, Lqgs;->h:I

    .line 32
    .line 33
    const v5, 0x7f0b0083

    .line 34
    .line 35
    .line 36
    const v6, 0x7f0b05e9

    .line 37
    .line 38
    .line 39
    if-eq v0, p3, :cond_2

    .line 40
    .line 41
    iget-object p3, p0, Lmzq;->g:Landroid/content/Context;

    .line 42
    .line 43
    invoke-static {p3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 44
    .line 45
    .line 46
    move-result-object p4

    .line 47
    new-instance p5, Landroid/widget/FrameLayout;

    .line 48
    .line 49
    invoke-direct {p5, p3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p4, v0, p5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object p3

    .line 56
    const/4 p6, 0x0

    .line 57
    if-eqz p3, :cond_0

    .line 58
    .line 59
    invoke-virtual {p3, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object p4

    .line 63
    if-eqz p4, :cond_0

    .line 64
    .line 65
    move p5, v4

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    move p5, p6

    .line 68
    :goto_0
    if-eqz p3, :cond_1

    .line 69
    .line 70
    const p4, 0x7f0b03c6

    .line 71
    .line 72
    .line 73
    invoke-virtual {p3, p4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object p4

    .line 77
    if-eqz p4, :cond_1

    .line 78
    .line 79
    move p4, v4

    .line 80
    goto :goto_1

    .line 81
    :cond_1
    move p4, p6

    .line 82
    :goto_1
    if-eqz p3, :cond_2

    .line 83
    .line 84
    invoke-virtual {p3, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 85
    .line 86
    .line 87
    move-result-object p3

    .line 88
    if-eqz p3, :cond_2

    .line 89
    .line 90
    move p6, v4

    .line 91
    :cond_2
    iget p3, p1, Lmvd;->g:I

    .line 92
    .line 93
    if-eqz p3, :cond_3

    .line 94
    .line 95
    iget-object v0, p0, Lmzq;->g:Landroid/content/Context;

    .line 96
    .line 97
    invoke-virtual {v0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object p3

    .line 101
    iput-object p3, v3, Lqgs;->b:Ljava/lang/String;

    .line 102
    .line 103
    :cond_3
    iget p3, p1, Lmvd;->h:I

    .line 104
    .line 105
    if-eqz p3, :cond_4

    .line 106
    .line 107
    iget-object v0, p0, Lmzq;->g:Landroid/content/Context;

    .line 108
    .line 109
    invoke-virtual {v0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p3

    .line 113
    iput-object p3, v3, Lqgs;->c:Ljava/lang/String;

    .line 114
    .line 115
    :cond_4
    iget p3, p1, Lmvd;->i:I

    .line 116
    .line 117
    iput p3, v3, Lqgs;->d:I

    .line 118
    .line 119
    iget-boolean p3, p0, Lmzq;->f:Z

    .line 120
    .line 121
    if-nez p3, :cond_5

    .line 122
    .line 123
    iget-object p3, p0, Lmzq;->h:Lmvg;

    .line 124
    .line 125
    iget-boolean v0, p0, Lmzq;->e:Z

    .line 126
    .line 127
    invoke-static {v3, p1, p3, v0}, Lmug;->e(Lqgs;Lmvd;Lmvg;Z)V

    .line 128
    .line 129
    .line 130
    goto :goto_2

    .line 131
    :cond_5
    iget-boolean p3, p0, Lmzq;->e:Z

    .line 132
    .line 133
    if-eqz p3, :cond_6

    .line 134
    .line 135
    invoke-static {v3, p1}, Lmug;->f(Lqgs;Lmvd;)V

    .line 136
    .line 137
    .line 138
    :cond_6
    :goto_2
    if-eqz p4, :cond_7

    .line 139
    .line 140
    iget-object p3, p0, Lmzq;->g:Landroid/content/Context;

    .line 141
    .line 142
    invoke-static {p3, v3, p1}, Lmug;->i(Landroid/content/Context;Lqgs;Lmvd;)V

    .line 143
    .line 144
    .line 145
    :cond_7
    if-eqz p5, :cond_8

    .line 146
    .line 147
    iget-object p3, p0, Lmzq;->g:Landroid/content/Context;

    .line 148
    .line 149
    invoke-virtual {p1, p3}, Lmvd;->h(Landroid/content/Context;)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p3

    .line 153
    if-eqz p3, :cond_8

    .line 154
    .line 155
    invoke-virtual {v3, v6, p3}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 156
    .line 157
    .line 158
    :cond_8
    if-eqz p6, :cond_9

    .line 159
    .line 160
    invoke-virtual {p1}, Lmvd;->q()Z

    .line 161
    .line 162
    .line 163
    move-result p3

    .line 164
    if-eqz p3, :cond_9

    .line 165
    .line 166
    const p3, 0x7f080428

    .line 167
    .line 168
    .line 169
    invoke-virtual {v3, v5, p3}, Lqgs;->z(II)V

    .line 170
    .line 171
    .line 172
    :cond_9
    iget-object p0, p0, Lmzq;->g:Landroid/content/Context;

    .line 173
    .line 174
    invoke-static {p0, p1, p2}, Lmug;->c(Landroid/content/Context;Lmvd;Z)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    iput-object p0, v3, Lqgs;->t:Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {v3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    invoke-virtual {v2, v1, v3}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    :cond_a
    return-object v3
.end method

.method public e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 3

    .line 1
    iget-object v0, p0, Lmzq;->k:Lnav;

    .line 2
    .line 3
    iget-object v1, p0, Lmzq;->g:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget v0, v0, Lnav;->b:I

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-virtual {v1, v0, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 17
    .line 18
    iget-object v0, p0, Lmzq;->a:Ltqj;

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lmzq;->b:Lwsj;

    .line 24
    .line 25
    iput-object v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 26
    .line 27
    iget v0, p0, Lmzq;->c:F

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->o(F)V

    .line 30
    .line 31
    .line 32
    iget-boolean p0, p0, Lmzq;->d:Z

    .line 33
    .line 34
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->m(Z)V

    .line 35
    .line 36
    .line 37
    return-object p1
.end method

.method public final f(Lmvd;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmzq;->k:Lnav;

    .line 2
    .line 3
    iget v0, v0, Lnav;->c:I

    .line 4
    .line 5
    invoke-virtual {p0, p1, v0}, Lmzq;->a(Lmvd;I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-boolean v1, p0, Lmzq;->e:Z

    .line 10
    .line 11
    iget-boolean v2, p0, Lmzq;->f:Z

    .line 12
    .line 13
    invoke-static {p1, v0, v1, v2}, Lmzq;->b(Lmvd;IZZ)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iget-object p0, p0, Lmzq;->j:Landroid/util/SparseArray;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->remove(I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final g(Ljava/util/Collection;)V
    .locals 4

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lmzq;->k:Lnav;

    .line 8
    .line 9
    new-instance v1, Llwz;

    .line 10
    .line 11
    const/4 v2, 0x5

    .line 12
    invoke-direct {v1, p0, v0, v2}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    new-instance v0, Lwwi;

    .line 16
    .line 17
    invoke-direct {v0, p1, v1}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 18
    .line 19
    .line 20
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    new-instance v0, Ljava/util/HashSet;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 27
    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    :goto_0
    iget-object v2, p0, Lmzq;->j:Landroid/util/SparseArray;

    .line 31
    .line 32
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-ge v1, v3, :cond_1

    .line 37
    .line 38
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->keyAt(I)I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-virtual {p1, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-nez v3, :cond_0

    .line 51
    .line 52
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-eqz p1, :cond_3

    .line 67
    .line 68
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Ljava/lang/Integer;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    invoke-virtual {v2, p1}, Landroid/util/SparseArray;->remove(I)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_2
    iget-object p0, p0, Lmzq;->j:Landroid/util/SparseArray;

    .line 83
    .line 84
    invoke-virtual {p0}, Landroid/util/SparseArray;->clear()V

    .line 85
    .line 86
    .line 87
    :cond_3
    return-void
.end method

.method public final h(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmzq;->e:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lmzq;->e:Z

    .line 6
    .line 7
    :cond_0
    return-void
.end method

.method public final i(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmzq;->f:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lmzq;->f:Z

    .line 6
    .line 7
    :cond_0
    return-void
.end method
