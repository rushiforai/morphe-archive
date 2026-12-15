.class public final Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;
.super Landroid/widget/FrameLayout;
.source "PG"

# interfaces
.implements Lnem;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/widget/ImageView;

.field private final c:Landroid/view/View;

.field private final d:Landroid/view/View;

.field private final e:I

.field private final f:Lnej;

.field private final g:Z

.field private final h:I

.field private i:Landroid/util/Size;

.field private j:Lnev;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/animatedview/AnimatedImageView"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 10

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/Size;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1, v1}, Landroid/util/Size;-><init>(II)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i:Landroid/util/Size;

    .line 11
    .line 12
    sget-object v0, Lnev;->a:Lnev;

    .line 13
    .line 14
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->j:Lnev;

    .line 15
    .line 16
    new-instance v5, Lgz;

    .line 17
    .line 18
    invoke-direct {v5, p1}, Lgz;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    new-instance v0, Landroid/widget/FrameLayout$LayoutParams;

    .line 22
    .line 23
    const/4 v2, -0x1

    .line 24
    invoke-direct {v0, v2, v2}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v5, v0}, Landroid/widget/ImageView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v5, v1}, Landroid/widget/ImageView;->setClickable(Z)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v5, v1}, Landroid/widget/ImageView;->setFocusable(Z)V

    .line 34
    .line 35
    .line 36
    const/4 v0, 0x1

    .line 37
    invoke-virtual {v5, v0}, Landroid/widget/ImageView;->setDuplicateParentStateEnabled(Z)V

    .line 38
    .line 39
    .line 40
    const/4 v3, 0x2

    .line 41
    invoke-virtual {v5, v3}, Landroid/widget/ImageView;->setImportantForAccessibility(I)V

    .line 42
    .line 43
    .line 44
    if-eqz p2, :cond_1

    .line 45
    .line 46
    const v4, 0x101011d

    .line 47
    .line 48
    .line 49
    filled-new-array {v4}, [I

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-virtual {p1, p2, v4}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    invoke-virtual {v4, v1, v2}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 58
    .line 59
    .line 60
    move-result v6

    .line 61
    invoke-static {}, Landroid/widget/ImageView$ScaleType;->values()[Landroid/widget/ImageView$ScaleType;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    if-ltz v6, :cond_0

    .line 66
    .line 67
    array-length v8, v7

    .line 68
    if-ge v6, v8, :cond_0

    .line 69
    .line 70
    aget-object v6, v7, v6

    .line 71
    .line 72
    invoke-virtual {v5, v6}, Landroid/widget/ImageView;->setScaleType(Landroid/widget/ImageView$ScaleType;)V

    .line 73
    .line 74
    .line 75
    :cond_0
    invoke-virtual {v4}, Landroid/content/res/TypedArray;->recycle()V

    .line 76
    .line 77
    .line 78
    :cond_1
    iput-object v5, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->b:Landroid/widget/ImageView;

    .line 79
    .line 80
    new-instance v6, Landroid/view/View;

    .line 81
    .line 82
    invoke-direct {v6, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 83
    .line 84
    .line 85
    new-instance v4, Landroid/widget/FrameLayout$LayoutParams;

    .line 86
    .line 87
    invoke-direct {v4, v2, v2}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v6, v4}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v6, v1}, Landroid/view/View;->setClickable(Z)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v6, v1}, Landroid/view/View;->setFocusable(Z)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v6, v0}, Landroid/view/View;->setDuplicateParentStateEnabled(Z)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v6, v3}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 103
    .line 104
    .line 105
    iput-object v6, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->c:Landroid/view/View;

    .line 106
    .line 107
    const v2, 0x7f0e0688

    .line 108
    .line 109
    .line 110
    const/4 v4, 0x0

    .line 111
    invoke-static {p1, v2, v4}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->d:Landroid/view/View;

    .line 116
    .line 117
    const v2, 0x7f080608

    .line 118
    .line 119
    .line 120
    if-nez p2, :cond_2

    .line 121
    .line 122
    iput v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->e:I

    .line 123
    .line 124
    iput v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->h:I

    .line 125
    .line 126
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->g:Z

    .line 127
    .line 128
    move v8, v1

    .line 129
    move v9, v8

    .line 130
    goto :goto_0

    .line 131
    :cond_2
    sget-object v4, Lneu;->a:[I

    .line 132
    .line 133
    invoke-virtual {p1, p2, v4, v1, v1}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    invoke-virtual {v4, v0, v1}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    iput v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->e:I

    .line 142
    .line 143
    const/4 v0, 0x3

    .line 144
    invoke-virtual {v4, v0}, Landroid/content/res/TypedArray;->hasValueOrEmpty(I)Z

    .line 145
    .line 146
    .line 147
    move-result v7

    .line 148
    if-eqz v7, :cond_3

    .line 149
    .line 150
    invoke-virtual {v4, v0, v1}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    move v2, v0

    .line 155
    :cond_3
    invoke-virtual {v4, v3, v1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    iput v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->h:I

    .line 160
    .line 161
    const/4 v0, 0x4

    .line 162
    invoke-virtual {v4, v0, v1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    invoke-virtual {v4, v1, v1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->g:Z

    .line 171
    .line 172
    invoke-virtual {v4}, Landroid/content/res/TypedArray;->recycle()V

    .line 173
    .line 174
    .line 175
    move v8, v0

    .line 176
    move v9, v1

    .line 177
    :goto_0
    move v7, v2

    .line 178
    new-instance v2, Lnej;

    .line 179
    .line 180
    move-object v3, p1

    .line 181
    move-object v4, p2

    .line 182
    invoke-direct/range {v2 .. v9}, Lnej;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;Landroid/widget/ImageView;Landroid/view/View;IZZ)V

    .line 183
    .line 184
    .line 185
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f:Lnej;

    .line 186
    .line 187
    return-void
.end method

.method private final g(I)I
    .locals 5

    .line 1
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->a:Lxhg;

    .line 8
    .line 9
    sget-object v1, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0xe8

    .line 16
    .line 17
    const-string v2, "AnimatedImageView.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/animatedview/AnimatedImageView"

    .line 20
    .line 21
    const-string v4, "measureVariableHeight"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "measured with unspecified width"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i:Landroid/util/Size;

    .line 39
    .line 40
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->b:Landroid/widget/ImageView;

    .line 41
    .line 42
    invoke-virtual {v1}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-static {v0, v1}, Lppj;->r(Landroid/util/Size;Landroid/graphics/drawable/Drawable;)Landroid/util/Size;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    int-to-float v1, p1

    .line 51
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    int-to-float v2, v2

    .line 56
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    int-to-float v0, v0

    .line 61
    div-float/2addr v1, v2

    .line 62
    mul-float/2addr v0, v1

    .line 63
    const/high16 v1, 0x3f000000    # 0.5f

    .line 64
    .line 65
    add-float/2addr v0, v1

    .line 66
    float-to-int v0, v0

    .line 67
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setMeasuredDimension(II)V

    .line 68
    .line 69
    .line 70
    return v0
.end method

.method private final h(I)I
    .locals 5

    .line 1
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->a:Lxhg;

    .line 8
    .line 9
    sget-object v1, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0xf4

    .line 16
    .line 17
    const-string v2, "AnimatedImageView.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/animatedview/AnimatedImageView"

    .line 20
    .line 21
    const-string v4, "measureVariableWidth"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "measured with unspecified height"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i:Landroid/util/Size;

    .line 39
    .line 40
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->b:Landroid/widget/ImageView;

    .line 41
    .line 42
    invoke-virtual {v1}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-static {v0, v1}, Lppj;->r(Landroid/util/Size;Landroid/graphics/drawable/Drawable;)Landroid/util/Size;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    int-to-float v1, p1

    .line 51
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    int-to-float v2, v2

    .line 56
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    int-to-float v0, v0

    .line 61
    div-float/2addr v1, v2

    .line 62
    mul-float/2addr v0, v1

    .line 63
    const/high16 v1, 0x3f000000    # 0.5f

    .line 64
    .line 65
    add-float/2addr v0, v1

    .line 66
    float-to-int v0, v0

    .line 67
    invoke-virtual {p0, v0, p1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setMeasuredDimension(II)V

    .line 68
    .line 69
    .line 70
    return v0
.end method

.method private final i(Lduk;Ljava/lang/Object;)Ldut;
    .locals 2

    .line 1
    invoke-static {}, Legc;->a()Legc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Ldxv;->d:Ldxv;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lefu;->y(Ldxv;)Lefu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Legc;

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Lefu;->M(Lduk;)Lefu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Legc;

    .line 18
    .line 19
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->e:I

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lefu;->A(I)Lefu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Legc;

    .line 32
    .line 33
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->getContext()Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-static {p0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-virtual {p0}, Lduw;->c()Ldut;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0, v0}, Ldut;->b(Lefu;)Ldut;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-virtual {p0, p1}, Lefu;->M(Lduk;)Lefu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Ldut;

    .line 54
    .line 55
    invoke-virtual {p0, p2}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0
.end method


# virtual methods
.method public final a()Lnev;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->j:Lnev;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lozf;Lnel;Lduk;)V
    .locals 10

    .line 1
    new-instance v0, Lnek;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p2, p1, v1}, Lnek;-><init>(Lnel;Lozf;I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f:Lnej;

    .line 8
    .line 9
    iget v3, p1, Lozf;->s:I

    .line 10
    .line 11
    if-nez v3, :cond_0

    .line 12
    .line 13
    iget v3, v2, Lnej;->b:I

    .line 14
    .line 15
    :cond_0
    iput v3, v2, Lnej;->c:I

    .line 16
    .line 17
    iget v3, p1, Lozf;->g:I

    .line 18
    .line 19
    iget v4, p1, Lozf;->f:I

    .line 20
    .line 21
    if-eqz v3, :cond_1

    .line 22
    .line 23
    if-nez v4, :cond_2

    .line 24
    .line 25
    const/4 v4, 0x0

    .line 26
    :cond_1
    sget-object v5, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v5

    .line 32
    check-cast v5, Lxhd;

    .line 33
    .line 34
    const/16 v6, 0xac

    .line 35
    .line 36
    const-string v7, "AnimatedImageView.java"

    .line 37
    .line 38
    const-string v8, "com/google/android/libraries/inputmethod/animatedview/AnimatedImageView"

    .line 39
    .line 40
    const-string v9, "prepareWithSize"

    .line 41
    .line 42
    invoke-interface {v5, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    check-cast v5, Lxhd;

    .line 47
    .line 48
    const-string v6, "Images should provide a non-zero width and height"

    .line 49
    .line 50
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    new-instance v5, Landroid/util/Size;

    .line 54
    .line 55
    invoke-direct {v5, v4, v3}, Landroid/util/Size;-><init>(II)V

    .line 56
    .line 57
    .line 58
    iput-object v5, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i:Landroid/util/Size;

    .line 59
    .line 60
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->invalidate()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->requestLayout()V

    .line 64
    .line 65
    .line 66
    iget-object v3, p1, Lozf;->t:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-direct {p0, p3, v3}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i(Lduk;Ljava/lang/Object;)Ldut;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-virtual {v3, v0}, Ldut;->e(Legb;)Ldut;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    iget-object v4, p1, Lozf;->i:Landroid/net/Uri;

    .line 77
    .line 78
    const/4 v5, 0x0

    .line 79
    if-eqz v4, :cond_5

    .line 80
    .line 81
    sget-object v6, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 82
    .line 83
    invoke-virtual {v6, v4}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    if-nez v6, :cond_5

    .line 88
    .line 89
    new-instance v5, Lnek;

    .line 90
    .line 91
    const/4 v6, 0x2

    .line 92
    invoke-direct {v5, p2, p1, v6}, Lnek;-><init>(Lnel;Lozf;I)V

    .line 93
    .line 94
    .line 95
    iget-object p2, p1, Lozf;->r:Lqnz;

    .line 96
    .line 97
    iget-object v6, p2, Lqnz;->x:Lxre;

    .line 98
    .line 99
    sget-object v7, Lxre;->e:Lxre;

    .line 100
    .line 101
    if-ne v6, v7, :cond_3

    .line 102
    .line 103
    sget-object p2, Lqnz;->l:Lqnz;

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_3
    sget-object v7, Lxre;->i:Lxre;

    .line 107
    .line 108
    if-ne v6, v7, :cond_4

    .line 109
    .line 110
    sget-object p2, Lqnz;->g:Lqnz;

    .line 111
    .line 112
    :cond_4
    :goto_0
    invoke-static {v4, p2}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p2

    .line 116
    invoke-direct {p0, p3, p2}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i(Lduk;Ljava/lang/Object;)Ldut;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-virtual {p2, v5}, Ldut;->e(Legb;)Ldut;

    .line 121
    .line 122
    .line 123
    move-result-object v5

    .line 124
    :cond_5
    if-eqz v5, :cond_6

    .line 125
    .line 126
    invoke-virtual {v3, v5}, Ldut;->o(Ldut;)Ldut;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    :cond_6
    invoke-virtual {p1}, Lozf;->r()Ljava/io/File;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    if-eqz p1, :cond_7

    .line 135
    .line 136
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->getContext()Landroid/content/Context;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    invoke-static {p2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 141
    .line 142
    .line 143
    move-result-object p2

    .line 144
    invoke-virtual {p2}, Lduw;->c()Ldut;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    invoke-static {}, Legc;->a()Legc;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    invoke-virtual {p2, v4}, Ldut;->b(Lefu;)Ldut;

    .line 153
    .line 154
    .line 155
    move-result-object p2

    .line 156
    new-instance v4, Lown;

    .line 157
    .line 158
    invoke-direct {v4, p0, v0, v1}, Lown;-><init>(Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;Legb;I)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {p2, v4}, Ldut;->e(Legb;)Ldut;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-virtual {p0, v3}, Ldut;->d(Ldut;)Ldut;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    invoke-virtual {p0, p3}, Lefu;->M(Lduk;)Lefu;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, Ldut;

    .line 174
    .line 175
    invoke-virtual {p0, p1}, Ldut;->i(Ljava/io/File;)Ldut;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    invoke-virtual {p0, v2}, Ldut;->t(Legn;)V

    .line 180
    .line 181
    .line 182
    goto :goto_1

    .line 183
    :cond_7
    invoke-virtual {v3, v2}, Ldut;->t(Legn;)V

    .line 184
    .line 185
    .line 186
    :goto_1
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f:Lnej;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lduw;->l(Legn;)V

    .line 12
    .line 13
    .line 14
    sget-object v0, Lnev;->a:Lnev;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->e(Lnev;)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lnet;->b:Lnet;

    .line 20
    .line 21
    invoke-virtual {v1, p0}, Lnej;->j(Lnet;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final d(Lnet;)V
    .locals 3

    .line 1
    sget-object v0, Lnet;->b:Lnet;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->j:Lnev;

    .line 7
    .line 8
    sget-object v2, Lnev;->b:Lnev;

    .line 9
    .line 10
    if-eq v0, v2, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    :cond_0
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setClickable(Z)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f:Lnej;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lnej;->j(Lnet;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final e(Lnev;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->j:Lnev;

    .line 2
    .line 3
    invoke-virtual {p1}, Lnev;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    const/4 v0, 0x0

    .line 8
    const/4 v1, 0x1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    if-ne p1, v1, :cond_2

    .line 12
    .line 13
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->d:Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setClickable(Z)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->d:Landroid/view/View;

    .line 23
    .line 24
    const/16 v2, 0x8

    .line 25
    .line 26
    invoke-virtual {p1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->f:Lnej;

    .line 30
    .line 31
    iget-object p1, p1, Lnej;->d:Lnet;

    .line 32
    .line 33
    sget-object v2, Lnet;->b:Lnet;

    .line 34
    .line 35
    if-ne p1, v2, :cond_1

    .line 36
    .line 37
    move v0, v1

    .line 38
    :cond_1
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setClickable(Z)V

    .line 39
    .line 40
    .line 41
    :cond_2
    :goto_0
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->e:I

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

.method public final hasOverlappingRendering()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final onFinishInflate()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onFinishInflate()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->b:Landroid/widget/ImageView;

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->addView(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->c:Landroid/view/View;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->addView(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->d:Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->addView(Landroid/view/View;)V

    .line 17
    .line 18
    .line 19
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->g:Z

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 5

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->h:I

    .line 2
    .line 3
    const/high16 v1, 0x40000000    # 2.0f

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_0

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    if-ne v0, v1, :cond_4

    .line 15
    .line 16
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-static {p2}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->i:Landroid/util/Size;

    .line 29
    .line 30
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->b:Landroid/widget/ImageView;

    .line 31
    .line 32
    invoke-virtual {v4}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-static {v3, v4}, Lppj;->r(Landroid/util/Size;Landroid/graphics/drawable/Drawable;)Landroid/util/Size;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    int-to-float v2, v2

    .line 41
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    int-to-float v4, v4

    .line 46
    int-to-float v0, v0

    .line 47
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    int-to-float v3, v3

    .line 52
    div-float/2addr v2, v4

    .line 53
    div-float/2addr v0, v3

    .line 54
    cmpg-float v0, v2, v0

    .line 55
    .line 56
    if-gez v0, :cond_1

    .line 57
    .line 58
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->g(I)I

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    invoke-static {p2, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 63
    .line 64
    .line 65
    move-result p2

    .line 66
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-direct {p0, p2}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->h(I)I

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    invoke-static {p1, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    invoke-direct {p0, p2}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->h(I)I

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    invoke-static {p1, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_3
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->g(I)I

    .line 95
    .line 96
    .line 97
    move-result p2

    .line 98
    invoke-static {p2, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    invoke-super {p0, p1, p2}, Landroid/widget/FrameLayout;->onMeasure(II)V

    .line 103
    .line 104
    .line 105
    :cond_4
    :goto_0
    return-void
.end method
