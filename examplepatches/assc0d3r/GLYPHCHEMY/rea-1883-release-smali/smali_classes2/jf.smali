.class public Ljf;
.super Landroid/view/ViewGroup;
.source "PG"


# instance fields
.field private a:Z

.field private b:I

.field private c:I

.field private d:I

.field private e:I

.field public f:I

.field public g:Landroid/graphics/drawable/Drawable;

.field public h:I

.field private i:F

.field private j:Z

.field private k:[I

.field private l:[I

.field private m:I

.field private n:I

.field private o:I


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 171
    invoke-direct {p0, p1, v0}, Ljf;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 170
    invoke-direct {p0, p1, p2, v0}, Ljf;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 11

    .line 1
    invoke-direct {p0, p1, p2, p3}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Ljf;->a:Z

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    iput v1, p0, Ljf;->b:I

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    iput v2, p0, Ljf;->c:I

    .line 12
    .line 13
    const v3, 0x800033

    .line 14
    .line 15
    .line 16
    iput v3, p0, Ljf;->f:I

    .line 17
    .line 18
    sget-object v5, Ldo;->n:[I

    .line 19
    .line 20
    invoke-static {p1, p2, v5, p3, v2}, Lyay;->B(Landroid/content/Context;Landroid/util/AttributeSet;[III)Lyay;

    .line 21
    .line 22
    .line 23
    move-result-object v10

    .line 24
    iget-object v3, v10, Lyay;->a:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v7, v3

    .line 27
    check-cast v7, Landroid/content/res/TypedArray;

    .line 28
    .line 29
    const/4 v9, 0x0

    .line 30
    move-object v3, p0

    .line 31
    move-object v4, p1

    .line 32
    move-object v6, p2

    .line 33
    move v8, p3

    .line 34
    invoke-static/range {v3 .. v9}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v10, v0, v1}, Lyay;->d(II)I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-ltz p0, :cond_0

    .line 42
    .line 43
    invoke-virtual {v3, p0}, Ljf;->r(I)V

    .line 44
    .line 45
    .line 46
    :cond_0
    invoke-virtual {v10, v2, v1}, Lyay;->d(II)I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-ltz p0, :cond_3

    .line 51
    .line 52
    iget p1, v3, Ljf;->f:I

    .line 53
    .line 54
    if-eq p1, p0, :cond_3

    .line 55
    .line 56
    const p1, 0x800007

    .line 57
    .line 58
    .line 59
    and-int/2addr p1, p0

    .line 60
    if-nez p1, :cond_1

    .line 61
    .line 62
    const p1, 0x800003

    .line 63
    .line 64
    .line 65
    or-int/2addr p0, p1

    .line 66
    :cond_1
    and-int/lit8 p1, p0, 0x70

    .line 67
    .line 68
    if-nez p1, :cond_2

    .line 69
    .line 70
    or-int/lit8 p0, p0, 0x30

    .line 71
    .line 72
    :cond_2
    iput p0, v3, Ljf;->f:I

    .line 73
    .line 74
    invoke-virtual {v3}, Ljf;->requestLayout()V

    .line 75
    .line 76
    .line 77
    :cond_3
    const/4 p0, 0x2

    .line 78
    invoke-virtual {v10, p0, v0}, Lyay;->n(IZ)Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-nez p0, :cond_4

    .line 83
    .line 84
    invoke-virtual {v3}, Ljf;->t()V

    .line 85
    .line 86
    .line 87
    :cond_4
    iget-object p0, v10, Lyay;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Landroid/content/res/TypedArray;

    .line 90
    .line 91
    const/4 p1, 0x4

    .line 92
    const/high16 p2, -0x40800000    # -1.0f

    .line 93
    .line 94
    invoke-virtual {p0, p1, p2}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    iput p0, v3, Ljf;->i:F

    .line 99
    .line 100
    const/4 p0, 0x3

    .line 101
    invoke-virtual {v10, p0, v1}, Lyay;->d(II)I

    .line 102
    .line 103
    .line 104
    move-result p0

    .line 105
    iput p0, v3, Ljf;->b:I

    .line 106
    .line 107
    const/4 p0, 0x7

    .line 108
    invoke-virtual {v10, p0, v2}, Lyay;->n(IZ)Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    iput-boolean p0, v3, Ljf;->j:Z

    .line 113
    .line 114
    const/4 p0, 0x5

    .line 115
    invoke-virtual {v10, p0}, Lyay;->i(I)Landroid/graphics/drawable/Drawable;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    iget-object p1, v3, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 120
    .line 121
    if-eq p0, p1, :cond_6

    .line 122
    .line 123
    iput-object p0, v3, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 124
    .line 125
    if-eqz p0, :cond_5

    .line 126
    .line 127
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 128
    .line 129
    .line 130
    move-result p1

    .line 131
    iput p1, v3, Ljf;->h:I

    .line 132
    .line 133
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    iput p0, v3, Ljf;->m:I

    .line 138
    .line 139
    move v0, v2

    .line 140
    goto :goto_0

    .line 141
    :cond_5
    iput v2, v3, Ljf;->h:I

    .line 142
    .line 143
    iput v2, v3, Ljf;->m:I

    .line 144
    .line 145
    :goto_0
    invoke-virtual {v3, v0}, Ljf;->setWillNotDraw(Z)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v3}, Ljf;->requestLayout()V

    .line 149
    .line 150
    .line 151
    :cond_6
    const/16 p0, 0x8

    .line 152
    .line 153
    invoke-virtual {v10, p0, v2}, Lyay;->d(II)I

    .line 154
    .line 155
    .line 156
    move-result p0

    .line 157
    iput p0, v3, Ljf;->n:I

    .line 158
    .line 159
    const/4 p0, 0x6

    .line 160
    invoke-virtual {v10, p0, v2}, Lyay;->c(II)I

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    iput p0, v3, Ljf;->o:I

    .line 165
    .line 166
    invoke-virtual {v10}, Lyay;->m()V

    .line 167
    .line 168
    .line 169
    return-void
.end method


# virtual methods
.method protected checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lje;

    .line 2
    .line 3
    return p0
.end method

.method protected d()Lje;
    .locals 1

    .line 1
    iget p0, p0, Ljf;->d:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lje;

    .line 6
    .line 7
    const/4 v0, -0x2

    .line 8
    invoke-direct {p0, v0}, Lje;-><init>(I)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x1

    .line 13
    if-ne p0, v0, :cond_1

    .line 14
    .line 15
    new-instance p0, Lje;

    .line 16
    .line 17
    const/4 v0, -0x1

    .line 18
    invoke-direct {p0, v0}, Lje;-><init>(I)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method protected bridge synthetic generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljf;->d()Lje;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public bridge synthetic generateLayoutParams(Landroid/util/AttributeSet;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Ljf;->jm(Landroid/util/AttributeSet;)Lje;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected bridge synthetic generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 6
    invoke-virtual {p0, p1}, Ljf;->jn(Landroid/view/ViewGroup$LayoutParams;)Lje;

    move-result-object p0

    return-object p0
.end method

.method public final getBaseline()I
    .locals 5

    .line 1
    iget v0, p0, Ljf;->b:I

    .line 2
    .line 3
    if-gez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0}, Landroid/view/ViewGroup;->getBaseline()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    invoke-virtual {p0}, Ljf;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    iget v1, p0, Ljf;->b:I

    .line 15
    .line 16
    if-le v0, v1, :cond_5

    .line 17
    .line 18
    invoke-virtual {p0, v1}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Landroid/view/View;->getBaseline()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    const/4 v2, -0x1

    .line 27
    if-ne v1, v2, :cond_2

    .line 28
    .line 29
    iget p0, p0, Ljf;->b:I

    .line 30
    .line 31
    if-nez p0, :cond_1

    .line 32
    .line 33
    move p0, v2

    .line 34
    goto :goto_1

    .line 35
    :cond_1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 36
    .line 37
    const-string v0, "mBaselineAlignedChildIndex of LinearLayout points to a View that doesn\'t know how to get its baseline."

    .line 38
    .line 39
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_2
    iget v2, p0, Ljf;->c:I

    .line 44
    .line 45
    iget v3, p0, Ljf;->d:I

    .line 46
    .line 47
    const/4 v4, 0x1

    .line 48
    if-ne v3, v4, :cond_4

    .line 49
    .line 50
    iget v3, p0, Ljf;->f:I

    .line 51
    .line 52
    and-int/lit8 v3, v3, 0x70

    .line 53
    .line 54
    const/16 v4, 0x30

    .line 55
    .line 56
    if-eq v3, v4, :cond_4

    .line 57
    .line 58
    const/16 v4, 0x10

    .line 59
    .line 60
    if-eq v3, v4, :cond_3

    .line 61
    .line 62
    const/16 v4, 0x50

    .line 63
    .line 64
    if-ne v3, v4, :cond_4

    .line 65
    .line 66
    invoke-virtual {p0}, Ljf;->getBottom()I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    invoke-virtual {p0}, Ljf;->getTop()I

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    sub-int/2addr v2, v3

    .line 75
    invoke-virtual {p0}, Ljf;->getPaddingBottom()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    sub-int/2addr v2, v3

    .line 80
    iget p0, p0, Ljf;->e:I

    .line 81
    .line 82
    sub-int/2addr v2, p0

    .line 83
    goto :goto_0

    .line 84
    :cond_3
    invoke-virtual {p0}, Ljf;->getBottom()I

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    invoke-virtual {p0}, Ljf;->getTop()I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    sub-int/2addr v3, v4

    .line 93
    invoke-virtual {p0}, Ljf;->getPaddingTop()I

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    sub-int/2addr v3, v4

    .line 98
    invoke-virtual {p0}, Ljf;->getPaddingBottom()I

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    sub-int/2addr v3, v4

    .line 103
    iget p0, p0, Ljf;->e:I

    .line 104
    .line 105
    sub-int/2addr v3, p0

    .line 106
    div-int/lit8 v3, v3, 0x2

    .line 107
    .line 108
    add-int/2addr v2, v3

    .line 109
    :cond_4
    :goto_0
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    check-cast p0, Lje;

    .line 114
    .line 115
    iget p0, p0, Lje;->topMargin:I

    .line 116
    .line 117
    add-int/2addr v2, p0

    .line 118
    add-int p0, v2, v1

    .line 119
    .line 120
    :goto_1
    return p0

    .line 121
    :cond_5
    new-instance p0, Ljava/lang/RuntimeException;

    .line 122
    .line 123
    const-string v0, "mBaselineAlignedChildIndex of LinearLayout set to an index that is out of bounds."

    .line 124
    .line 125
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0
.end method

.method public jm(Landroid/util/AttributeSet;)Lje;
    .locals 1

    .line 1
    new-instance v0, Lje;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljf;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0, p1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method protected jn(Landroid/view/ViewGroup$LayoutParams;)Lje;
    .locals 0

    .line 1
    instance-of p0, p1, Lje;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lje;

    .line 6
    .line 7
    check-cast p1, Lje;

    .line 8
    .line 9
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/view/ViewGroup$MarginLayoutParams;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    instance-of p0, p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 14
    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    new-instance p0, Lje;

    .line 18
    .line 19
    check-cast p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 20
    .line 21
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/view/ViewGroup$MarginLayoutParams;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    new-instance p0, Lje;

    .line 26
    .line 27
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method protected final onDraw(Landroid/graphics/Canvas;)V
    .locals 6

    .line 1
    iget-object v0, p0, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    if-eqz v0, :cond_a

    .line 4
    .line 5
    iget v0, p0, Ljf;->d:I

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x1

    .line 11
    if-ne v0, v3, :cond_3

    .line 12
    .line 13
    invoke-virtual {p0}, Ljf;->getChildCount()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    :goto_0
    if-ge v2, v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0, v2}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-eq v4, v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, v2}, Ljf;->s(I)Z

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, Lje;

    .line 42
    .line 43
    invoke-virtual {v3}, Landroid/view/View;->getTop()I

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    iget v4, v4, Lje;->topMargin:I

    .line 48
    .line 49
    sub-int/2addr v3, v4

    .line 50
    iget v4, p0, Ljf;->m:I

    .line 51
    .line 52
    sub-int/2addr v3, v4

    .line 53
    invoke-virtual {p0, p1, v3}, Ljf;->p(Landroid/graphics/Canvas;I)V

    .line 54
    .line 55
    .line 56
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    invoke-virtual {p0, v0}, Ljf;->s(I)Z

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-eqz v1, :cond_a

    .line 64
    .line 65
    add-int/lit8 v0, v0, -0x1

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    if-nez v0, :cond_2

    .line 72
    .line 73
    invoke-virtual {p0}, Ljf;->getHeight()I

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    invoke-virtual {p0}, Ljf;->getPaddingBottom()I

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    sub-int/2addr v0, v1

    .line 82
    iget v1, p0, Ljf;->m:I

    .line 83
    .line 84
    sub-int/2addr v0, v1

    .line 85
    goto :goto_1

    .line 86
    :cond_2
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    check-cast v1, Lje;

    .line 91
    .line 92
    invoke-virtual {v0}, Landroid/view/View;->getBottom()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    iget v1, v1, Lje;->bottomMargin:I

    .line 97
    .line 98
    add-int/2addr v0, v1

    .line 99
    :goto_1
    invoke-virtual {p0, p1, v0}, Ljf;->p(Landroid/graphics/Canvas;I)V

    .line 100
    .line 101
    .line 102
    goto :goto_6

    .line 103
    :cond_3
    invoke-virtual {p0}, Ljf;->getChildCount()I

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    invoke-static {p0}, Lly;->a(Landroid/view/View;)Z

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    :goto_2
    if-ge v2, v0, :cond_6

    .line 112
    .line 113
    invoke-virtual {p0, v2}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    if-eqz v4, :cond_5

    .line 118
    .line 119
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 120
    .line 121
    .line 122
    move-result v5

    .line 123
    if-eq v5, v1, :cond_5

    .line 124
    .line 125
    invoke-virtual {p0, v2}, Ljf;->s(I)Z

    .line 126
    .line 127
    .line 128
    move-result v5

    .line 129
    if-eqz v5, :cond_5

    .line 130
    .line 131
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    check-cast v5, Lje;

    .line 136
    .line 137
    if-eqz v3, :cond_4

    .line 138
    .line 139
    invoke-virtual {v4}, Landroid/view/View;->getRight()I

    .line 140
    .line 141
    .line 142
    move-result v4

    .line 143
    iget v5, v5, Lje;->rightMargin:I

    .line 144
    .line 145
    add-int/2addr v4, v5

    .line 146
    goto :goto_3

    .line 147
    :cond_4
    invoke-virtual {v4}, Landroid/view/View;->getLeft()I

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    iget v5, v5, Lje;->leftMargin:I

    .line 152
    .line 153
    sub-int/2addr v4, v5

    .line 154
    iget v5, p0, Ljf;->h:I

    .line 155
    .line 156
    sub-int/2addr v4, v5

    .line 157
    :goto_3
    invoke-virtual {p0, p1, v4}, Ljf;->q(Landroid/graphics/Canvas;I)V

    .line 158
    .line 159
    .line 160
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_6
    invoke-virtual {p0, v0}, Ljf;->s(I)Z

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    if-eqz v1, :cond_a

    .line 168
    .line 169
    add-int/lit8 v0, v0, -0x1

    .line 170
    .line 171
    invoke-virtual {p0, v0}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    if-nez v0, :cond_8

    .line 176
    .line 177
    if-eqz v3, :cond_7

    .line 178
    .line 179
    invoke-virtual {p0}, Ljf;->getPaddingLeft()I

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    goto :goto_5

    .line 184
    :cond_7
    invoke-virtual {p0}, Ljf;->getWidth()I

    .line 185
    .line 186
    .line 187
    move-result v0

    .line 188
    invoke-virtual {p0}, Ljf;->getPaddingRight()I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    sub-int/2addr v0, v1

    .line 193
    iget v1, p0, Ljf;->h:I

    .line 194
    .line 195
    goto :goto_4

    .line 196
    :cond_8
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    check-cast v1, Lje;

    .line 201
    .line 202
    if-eqz v3, :cond_9

    .line 203
    .line 204
    invoke-virtual {v0}, Landroid/view/View;->getLeft()I

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    iget v1, v1, Lje;->leftMargin:I

    .line 209
    .line 210
    sub-int/2addr v0, v1

    .line 211
    iget v1, p0, Ljf;->h:I

    .line 212
    .line 213
    :goto_4
    sub-int/2addr v0, v1

    .line 214
    goto :goto_5

    .line 215
    :cond_9
    invoke-virtual {v0}, Landroid/view/View;->getRight()I

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    iget v1, v1, Lje;->rightMargin:I

    .line 220
    .line 221
    add-int/2addr v0, v1

    .line 222
    :goto_5
    invoke-virtual {p0, p1, v0}, Ljf;->q(Landroid/graphics/Canvas;I)V

    .line 223
    .line 224
    .line 225
    :cond_a
    :goto_6
    return-void
.end method

.method public final onInitializeAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onInitializeAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V

    .line 2
    .line 3
    .line 4
    const-string p0, "android.support.v7.widget.LinearLayoutCompat"

    .line 5
    .line 6
    invoke-virtual {p1, p0}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final onInitializeAccessibilityNodeInfo(Landroid/view/accessibility/AccessibilityNodeInfo;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onInitializeAccessibilityNodeInfo(Landroid/view/accessibility/AccessibilityNodeInfo;)V

    .line 2
    .line 3
    .line 4
    const-string p0, "android.support.v7.widget.LinearLayoutCompat"

    .line 5
    .line 6
    invoke-virtual {p1, p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->setClassName(Ljava/lang/CharSequence;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected onLayout(ZIIII)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ljf;->d:I

    .line 4
    .line 5
    const/16 v2, 0x8

    .line 6
    .line 7
    const/16 v3, 0x50

    .line 8
    .line 9
    const/16 v4, 0x10

    .line 10
    .line 11
    const/4 v5, 0x5

    .line 12
    const v6, 0x800007

    .line 13
    .line 14
    .line 15
    const/4 v8, 0x2

    .line 16
    const/4 v9, 0x1

    .line 17
    if-ne v1, v9, :cond_7

    .line 18
    .line 19
    sub-int v1, p4, p2

    .line 20
    .line 21
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 22
    .line 23
    .line 24
    move-result v10

    .line 25
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 26
    .line 27
    .line 28
    move-result v11

    .line 29
    sub-int v11, v1, v11

    .line 30
    .line 31
    sub-int/2addr v1, v10

    .line 32
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 33
    .line 34
    .line 35
    move-result v12

    .line 36
    sub-int/2addr v1, v12

    .line 37
    invoke-virtual {v0}, Ljf;->getChildCount()I

    .line 38
    .line 39
    .line 40
    move-result v12

    .line 41
    iget v13, v0, Ljf;->f:I

    .line 42
    .line 43
    and-int/lit8 v14, v13, 0x70

    .line 44
    .line 45
    and-int/2addr v13, v6

    .line 46
    if-eq v14, v4, :cond_1

    .line 47
    .line 48
    if-eq v14, v3, :cond_0

    .line 49
    .line 50
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    add-int v3, v3, p5

    .line 60
    .line 61
    sub-int v3, v3, p3

    .line 62
    .line 63
    iget v4, v0, Ljf;->e:I

    .line 64
    .line 65
    sub-int/2addr v3, v4

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    sub-int v3, p5, p3

    .line 68
    .line 69
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    iget v6, v0, Ljf;->e:I

    .line 74
    .line 75
    sub-int/2addr v3, v6

    .line 76
    div-int/2addr v3, v8

    .line 77
    add-int/2addr v3, v4

    .line 78
    :goto_0
    const/4 v7, 0x0

    .line 79
    :goto_1
    if-ge v7, v12, :cond_15

    .line 80
    .line 81
    invoke-virtual {v0, v7}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    if-eqz v4, :cond_6

    .line 86
    .line 87
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 88
    .line 89
    .line 90
    move-result v6

    .line 91
    if-eq v6, v2, :cond_6

    .line 92
    .line 93
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredWidth()I

    .line 94
    .line 95
    .line 96
    move-result v6

    .line 97
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredHeight()I

    .line 98
    .line 99
    .line 100
    move-result v14

    .line 101
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 102
    .line 103
    .line 104
    move-result-object v15

    .line 105
    check-cast v15, Lje;

    .line 106
    .line 107
    move/from16 p1, v8

    .line 108
    .line 109
    iget v8, v15, Lje;->gravity:I

    .line 110
    .line 111
    if-gez v8, :cond_2

    .line 112
    .line 113
    move v8, v13

    .line 114
    :cond_2
    invoke-virtual {v0}, Ljf;->getLayoutDirection()I

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    invoke-static {v8, v2}, Landroid/view/Gravity;->getAbsoluteGravity(II)I

    .line 119
    .line 120
    .line 121
    move-result v2

    .line 122
    and-int/lit8 v2, v2, 0x7

    .line 123
    .line 124
    if-eq v2, v9, :cond_4

    .line 125
    .line 126
    if-eq v2, v5, :cond_3

    .line 127
    .line 128
    iget v2, v15, Lje;->leftMargin:I

    .line 129
    .line 130
    add-int/2addr v2, v10

    .line 131
    goto :goto_3

    .line 132
    :cond_3
    sub-int v2, v11, v6

    .line 133
    .line 134
    iget v8, v15, Lje;->rightMargin:I

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_4
    sub-int v2, v1, v6

    .line 138
    .line 139
    div-int/lit8 v2, v2, 0x2

    .line 140
    .line 141
    add-int/2addr v2, v10

    .line 142
    iget v8, v15, Lje;->leftMargin:I

    .line 143
    .line 144
    add-int/2addr v2, v8

    .line 145
    iget v8, v15, Lje;->rightMargin:I

    .line 146
    .line 147
    :goto_2
    sub-int/2addr v2, v8

    .line 148
    :goto_3
    invoke-virtual {v0, v7}, Ljf;->s(I)Z

    .line 149
    .line 150
    .line 151
    move-result v8

    .line 152
    if-eqz v8, :cond_5

    .line 153
    .line 154
    iget v8, v0, Ljf;->m:I

    .line 155
    .line 156
    add-int/2addr v3, v8

    .line 157
    :cond_5
    iget v8, v15, Lje;->topMargin:I

    .line 158
    .line 159
    add-int/2addr v3, v8

    .line 160
    add-int/2addr v6, v2

    .line 161
    add-int v8, v3, v14

    .line 162
    .line 163
    invoke-virtual {v4, v2, v3, v6, v8}, Landroid/view/View;->layout(IIII)V

    .line 164
    .line 165
    .line 166
    iget v2, v15, Lje;->bottomMargin:I

    .line 167
    .line 168
    add-int/2addr v14, v2

    .line 169
    add-int/2addr v3, v14

    .line 170
    goto :goto_4

    .line 171
    :cond_6
    move/from16 p1, v8

    .line 172
    .line 173
    :goto_4
    add-int/lit8 v7, v7, 0x1

    .line 174
    .line 175
    move/from16 v8, p1

    .line 176
    .line 177
    const/16 v2, 0x8

    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_7
    move/from16 p1, v8

    .line 181
    .line 182
    sub-int v1, p5, p3

    .line 183
    .line 184
    invoke-static {v0}, Lly;->a(Landroid/view/View;)Z

    .line 185
    .line 186
    .line 187
    move-result v2

    .line 188
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 189
    .line 190
    .line 191
    move-result v8

    .line 192
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 193
    .line 194
    .line 195
    move-result v10

    .line 196
    sub-int v10, v1, v10

    .line 197
    .line 198
    sub-int/2addr v1, v8

    .line 199
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 200
    .line 201
    .line 202
    move-result v11

    .line 203
    sub-int/2addr v1, v11

    .line 204
    invoke-virtual {v0}, Ljf;->getChildCount()I

    .line 205
    .line 206
    .line 207
    move-result v11

    .line 208
    iget v12, v0, Ljf;->f:I

    .line 209
    .line 210
    and-int/2addr v6, v12

    .line 211
    and-int/lit8 v12, v12, 0x70

    .line 212
    .line 213
    iget-boolean v13, v0, Ljf;->a:Z

    .line 214
    .line 215
    iget-object v14, v0, Ljf;->k:[I

    .line 216
    .line 217
    iget-object v15, v0, Ljf;->l:[I

    .line 218
    .line 219
    invoke-virtual {v0}, Ljf;->getLayoutDirection()I

    .line 220
    .line 221
    .line 222
    move-result v7

    .line 223
    invoke-static {v6, v7}, Landroid/view/Gravity;->getAbsoluteGravity(II)I

    .line 224
    .line 225
    .line 226
    move-result v6

    .line 227
    if-eq v6, v9, :cond_9

    .line 228
    .line 229
    if-eq v6, v5, :cond_8

    .line 230
    .line 231
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 232
    .line 233
    .line 234
    move-result v5

    .line 235
    goto :goto_5

    .line 236
    :cond_8
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 237
    .line 238
    .line 239
    move-result v5

    .line 240
    add-int v5, v5, p4

    .line 241
    .line 242
    sub-int v5, v5, p2

    .line 243
    .line 244
    iget v6, v0, Ljf;->e:I

    .line 245
    .line 246
    sub-int/2addr v5, v6

    .line 247
    goto :goto_5

    .line 248
    :cond_9
    sub-int v5, p4, p2

    .line 249
    .line 250
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 251
    .line 252
    .line 253
    move-result v6

    .line 254
    iget v7, v0, Ljf;->e:I

    .line 255
    .line 256
    sub-int/2addr v5, v7

    .line 257
    div-int/lit8 v5, v5, 0x2

    .line 258
    .line 259
    add-int/2addr v5, v6

    .line 260
    :goto_5
    if-eqz v2, :cond_a

    .line 261
    .line 262
    add-int/lit8 v2, v11, -0x1

    .line 263
    .line 264
    const/4 v7, -0x1

    .line 265
    goto :goto_6

    .line 266
    :cond_a
    move v7, v9

    .line 267
    const/4 v2, 0x0

    .line 268
    :goto_6
    move/from16 v17, v9

    .line 269
    .line 270
    const/4 v9, 0x0

    .line 271
    :goto_7
    if-ge v9, v11, :cond_15

    .line 272
    .line 273
    mul-int v18, v7, v9

    .line 274
    .line 275
    add-int v3, v2, v18

    .line 276
    .line 277
    invoke-virtual {v0, v3}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 278
    .line 279
    .line 280
    move-result-object v4

    .line 281
    if-eqz v4, :cond_13

    .line 282
    .line 283
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 284
    .line 285
    .line 286
    move-result v6

    .line 287
    move/from16 p3, v1

    .line 288
    .line 289
    const/16 v1, 0x8

    .line 290
    .line 291
    if-eq v6, v1, :cond_14

    .line 292
    .line 293
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredWidth()I

    .line 294
    .line 295
    .line 296
    move-result v6

    .line 297
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredHeight()I

    .line 298
    .line 299
    .line 300
    move-result v16

    .line 301
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 302
    .line 303
    .line 304
    move-result-object v19

    .line 305
    move-object/from16 v1, v19

    .line 306
    .line 307
    check-cast v1, Lje;

    .line 308
    .line 309
    move/from16 p5, v2

    .line 310
    .line 311
    if-eqz v13, :cond_b

    .line 312
    .line 313
    iget v2, v1, Lje;->height:I

    .line 314
    .line 315
    move/from16 v19, v5

    .line 316
    .line 317
    const/4 v5, -0x1

    .line 318
    if-eq v2, v5, :cond_c

    .line 319
    .line 320
    invoke-virtual {v4}, Landroid/view/View;->getBaseline()I

    .line 321
    .line 322
    .line 323
    move-result v5

    .line 324
    goto :goto_8

    .line 325
    :cond_b
    move/from16 v19, v5

    .line 326
    .line 327
    :cond_c
    const/4 v5, -0x1

    .line 328
    :goto_8
    iget v2, v1, Lje;->gravity:I

    .line 329
    .line 330
    if-gez v2, :cond_d

    .line 331
    .line 332
    move v2, v12

    .line 333
    :cond_d
    and-int/lit8 v2, v2, 0x70

    .line 334
    .line 335
    move/from16 v20, v6

    .line 336
    .line 337
    const/16 v6, 0x10

    .line 338
    .line 339
    if-eq v2, v6, :cond_10

    .line 340
    .line 341
    const/16 v6, 0x30

    .line 342
    .line 343
    if-eq v2, v6, :cond_f

    .line 344
    .line 345
    const/16 v6, 0x50

    .line 346
    .line 347
    if-eq v2, v6, :cond_e

    .line 348
    .line 349
    move v2, v8

    .line 350
    goto :goto_a

    .line 351
    :cond_e
    sub-int v2, v10, v16

    .line 352
    .line 353
    iget v6, v1, Lje;->bottomMargin:I

    .line 354
    .line 355
    sub-int/2addr v2, v6

    .line 356
    const/4 v6, -0x1

    .line 357
    if-eq v5, v6, :cond_11

    .line 358
    .line 359
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredHeight()I

    .line 360
    .line 361
    .line 362
    move-result v21

    .line 363
    sub-int v21, v21, v5

    .line 364
    .line 365
    aget v5, v15, p1

    .line 366
    .line 367
    sub-int v5, v5, v21

    .line 368
    .line 369
    goto :goto_9

    .line 370
    :cond_f
    const/4 v6, -0x1

    .line 371
    iget v2, v1, Lje;->topMargin:I

    .line 372
    .line 373
    add-int/2addr v2, v8

    .line 374
    if-eq v5, v6, :cond_11

    .line 375
    .line 376
    aget v21, v14, v17

    .line 377
    .line 378
    sub-int v21, v21, v5

    .line 379
    .line 380
    add-int v2, v2, v21

    .line 381
    .line 382
    goto :goto_a

    .line 383
    :cond_10
    sub-int v2, p3, v16

    .line 384
    .line 385
    div-int/lit8 v2, v2, 0x2

    .line 386
    .line 387
    add-int/2addr v2, v8

    .line 388
    iget v5, v1, Lje;->topMargin:I

    .line 389
    .line 390
    add-int/2addr v2, v5

    .line 391
    iget v5, v1, Lje;->bottomMargin:I

    .line 392
    .line 393
    :goto_9
    sub-int/2addr v2, v5

    .line 394
    :cond_11
    :goto_a
    invoke-virtual {v0, v3}, Ljf;->s(I)Z

    .line 395
    .line 396
    .line 397
    move-result v3

    .line 398
    if-eqz v3, :cond_12

    .line 399
    .line 400
    iget v3, v0, Ljf;->h:I

    .line 401
    .line 402
    add-int v5, v19, v3

    .line 403
    .line 404
    goto :goto_b

    .line 405
    :cond_12
    move/from16 v5, v19

    .line 406
    .line 407
    :goto_b
    iget v3, v1, Lje;->leftMargin:I

    .line 408
    .line 409
    add-int/2addr v5, v3

    .line 410
    add-int v3, v5, v20

    .line 411
    .line 412
    add-int v6, v2, v16

    .line 413
    .line 414
    invoke-virtual {v4, v5, v2, v3, v6}, Landroid/view/View;->layout(IIII)V

    .line 415
    .line 416
    .line 417
    iget v1, v1, Lje;->rightMargin:I

    .line 418
    .line 419
    add-int v6, v20, v1

    .line 420
    .line 421
    add-int/2addr v5, v6

    .line 422
    goto :goto_c

    .line 423
    :cond_13
    move/from16 p3, v1

    .line 424
    .line 425
    :cond_14
    move/from16 p5, v2

    .line 426
    .line 427
    move/from16 v19, v5

    .line 428
    .line 429
    move/from16 v5, v19

    .line 430
    .line 431
    :goto_c
    add-int/lit8 v9, v9, 0x1

    .line 432
    .line 433
    move/from16 v1, p3

    .line 434
    .line 435
    move/from16 v2, p5

    .line 436
    .line 437
    goto/16 :goto_7

    .line 438
    .line 439
    :cond_15
    return-void
.end method

.method protected onMeasure(II)V
    .locals 35

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ljf;->d:I

    .line 4
    .line 5
    const/4 v6, -0x2

    .line 6
    const/high16 v8, -0x80000000

    .line 7
    .line 8
    const/16 v9, 0x8

    .line 9
    .line 10
    const/high16 v11, 0x40000000    # 2.0f

    .line 11
    .line 12
    const/4 v13, 0x0

    .line 13
    const/4 v14, 0x1

    .line 14
    if-ne v1, v14, :cond_25

    .line 15
    .line 16
    iput v13, v0, Ljf;->e:I

    .line 17
    .line 18
    invoke-virtual {v0}, Ljf;->getChildCount()I

    .line 19
    .line 20
    .line 21
    move-result v15

    .line 22
    invoke-static/range {p1 .. p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-static/range {p2 .. p2}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    iget v3, v0, Ljf;->b:I

    .line 31
    .line 32
    iget-boolean v4, v0, Ljf;->j:Z

    .line 33
    .line 34
    move v5, v13

    .line 35
    move v7, v5

    .line 36
    move v10, v7

    .line 37
    move/from16 v19, v10

    .line 38
    .line 39
    move/from16 v22, v19

    .line 40
    .line 41
    move/from16 v23, v22

    .line 42
    .line 43
    move/from16 v24, v23

    .line 44
    .line 45
    move/from16 v21, v14

    .line 46
    .line 47
    const/16 v16, 0x0

    .line 48
    .line 49
    const v17, 0xffffff

    .line 50
    .line 51
    .line 52
    const/16 v18, 0x0

    .line 53
    .line 54
    move/from16 v14, v24

    .line 55
    .line 56
    :goto_0
    if-ge v5, v15, :cond_d

    .line 57
    .line 58
    move/from16 v25, v1

    .line 59
    .line 60
    invoke-virtual {v0, v5}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    if-eqz v1, :cond_c

    .line 65
    .line 66
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 67
    .line 68
    .line 69
    move-result v12

    .line 70
    if-eq v12, v9, :cond_c

    .line 71
    .line 72
    invoke-virtual {v0, v5}, Ljf;->s(I)Z

    .line 73
    .line 74
    .line 75
    move-result v12

    .line 76
    if-eqz v12, :cond_0

    .line 77
    .line 78
    iget v12, v0, Ljf;->e:I

    .line 79
    .line 80
    iget v9, v0, Ljf;->m:I

    .line 81
    .line 82
    add-int/2addr v12, v9

    .line 83
    iput v12, v0, Ljf;->e:I

    .line 84
    .line 85
    :cond_0
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    check-cast v9, Lje;

    .line 90
    .line 91
    iget v12, v9, Lje;->weight:F

    .line 92
    .line 93
    add-float v16, v16, v12

    .line 94
    .line 95
    if-ne v2, v11, :cond_1

    .line 96
    .line 97
    iget v12, v9, Lje;->height:I

    .line 98
    .line 99
    if-nez v12, :cond_1

    .line 100
    .line 101
    iget v12, v9, Lje;->weight:F

    .line 102
    .line 103
    cmpl-float v12, v12, v18

    .line 104
    .line 105
    if-lez v12, :cond_1

    .line 106
    .line 107
    iget v12, v0, Ljf;->e:I

    .line 108
    .line 109
    iget v11, v9, Lje;->topMargin:I

    .line 110
    .line 111
    add-int/2addr v11, v12

    .line 112
    iget v13, v9, Lje;->bottomMargin:I

    .line 113
    .line 114
    add-int/2addr v11, v13

    .line 115
    invoke-static {v12, v11}, Ljava/lang/Math;->max(II)I

    .line 116
    .line 117
    .line 118
    move-result v11

    .line 119
    iput v11, v0, Ljf;->e:I

    .line 120
    .line 121
    move/from16 v29, v2

    .line 122
    .line 123
    move v6, v3

    .line 124
    move/from16 v28, v4

    .line 125
    .line 126
    move v12, v5

    .line 127
    move/from16 v13, v25

    .line 128
    .line 129
    const/16 v19, 0x1

    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_1
    iget v11, v9, Lje;->height:I

    .line 133
    .line 134
    if-nez v11, :cond_2

    .line 135
    .line 136
    iget v11, v9, Lje;->weight:F

    .line 137
    .line 138
    cmpl-float v11, v11, v18

    .line 139
    .line 140
    if-lez v11, :cond_2

    .line 141
    .line 142
    iput v6, v9, Lje;->height:I

    .line 143
    .line 144
    const/4 v11, 0x0

    .line 145
    goto :goto_1

    .line 146
    :cond_2
    move v11, v8

    .line 147
    :goto_1
    cmpl-float v12, v16, v18

    .line 148
    .line 149
    if-nez v12, :cond_3

    .line 150
    .line 151
    iget v12, v0, Ljf;->e:I

    .line 152
    .line 153
    move v13, v5

    .line 154
    move v5, v12

    .line 155
    goto :goto_2

    .line 156
    :cond_3
    move v13, v5

    .line 157
    const/4 v5, 0x0

    .line 158
    :goto_2
    move v12, v3

    .line 159
    const/4 v3, 0x0

    .line 160
    move/from16 v29, v2

    .line 161
    .line 162
    move/from16 v28, v4

    .line 163
    .line 164
    move v6, v12

    .line 165
    move v12, v13

    .line 166
    move/from16 v13, v25

    .line 167
    .line 168
    move/from16 v2, p1

    .line 169
    .line 170
    move/from16 v4, p2

    .line 171
    .line 172
    invoke-virtual/range {v0 .. v5}, Ljf;->measureChildWithMargins(Landroid/view/View;IIII)V

    .line 173
    .line 174
    .line 175
    if-eq v11, v8, :cond_4

    .line 176
    .line 177
    const/4 v3, 0x0

    .line 178
    iput v3, v9, Lje;->height:I

    .line 179
    .line 180
    :cond_4
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredHeight()I

    .line 181
    .line 182
    .line 183
    move-result v3

    .line 184
    iget v5, v0, Ljf;->e:I

    .line 185
    .line 186
    add-int v11, v5, v3

    .line 187
    .line 188
    iget v8, v9, Lje;->topMargin:I

    .line 189
    .line 190
    add-int/2addr v11, v8

    .line 191
    iget v8, v9, Lje;->bottomMargin:I

    .line 192
    .line 193
    add-int/2addr v11, v8

    .line 194
    invoke-static {v5, v11}, Ljava/lang/Math;->max(II)I

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    iput v5, v0, Ljf;->e:I

    .line 199
    .line 200
    if-eqz v28, :cond_5

    .line 201
    .line 202
    invoke-static {v3, v14}, Ljava/lang/Math;->max(II)I

    .line 203
    .line 204
    .line 205
    move-result v14

    .line 206
    :cond_5
    :goto_3
    if-ltz v6, :cond_6

    .line 207
    .line 208
    add-int/lit8 v5, v12, 0x1

    .line 209
    .line 210
    if-ne v6, v5, :cond_6

    .line 211
    .line 212
    iget v3, v0, Ljf;->e:I

    .line 213
    .line 214
    iput v3, v0, Ljf;->c:I

    .line 215
    .line 216
    :cond_6
    if-ge v12, v6, :cond_7

    .line 217
    .line 218
    iget v3, v9, Lje;->weight:F

    .line 219
    .line 220
    cmpl-float v3, v3, v18

    .line 221
    .line 222
    if-lez v3, :cond_7

    .line 223
    .line 224
    new-instance v0, Ljava/lang/RuntimeException;

    .line 225
    .line 226
    const-string v1, "A child of LinearLayout with index less than mBaselineAlignedChildIndex has weight > 0, which won\'t work.  Either remove the weight, or don\'t set mBaselineAlignedChildIndex."

    .line 227
    .line 228
    invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    throw v0

    .line 232
    :cond_7
    const/high16 v3, 0x40000000    # 2.0f

    .line 233
    .line 234
    if-eq v13, v3, :cond_8

    .line 235
    .line 236
    iget v3, v9, Lje;->width:I

    .line 237
    .line 238
    const/4 v5, -0x1

    .line 239
    if-ne v3, v5, :cond_8

    .line 240
    .line 241
    const/4 v3, 0x1

    .line 242
    const/16 v22, 0x1

    .line 243
    .line 244
    goto :goto_4

    .line 245
    :cond_8
    const/4 v3, 0x0

    .line 246
    :goto_4
    iget v5, v9, Lje;->leftMargin:I

    .line 247
    .line 248
    iget v8, v9, Lje;->rightMargin:I

    .line 249
    .line 250
    add-int/2addr v5, v8

    .line 251
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 252
    .line 253
    .line 254
    move-result v8

    .line 255
    add-int/2addr v8, v5

    .line 256
    move/from16 v11, v23

    .line 257
    .line 258
    invoke-static {v11, v8}, Ljava/lang/Math;->max(II)I

    .line 259
    .line 260
    .line 261
    move-result v23

    .line 262
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredState()I

    .line 263
    .line 264
    .line 265
    move-result v1

    .line 266
    move/from16 v11, v24

    .line 267
    .line 268
    invoke-static {v11, v1}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 269
    .line 270
    .line 271
    move-result v24

    .line 272
    if-eqz v21, :cond_9

    .line 273
    .line 274
    iget v1, v9, Lje;->width:I

    .line 275
    .line 276
    const/4 v11, -0x1

    .line 277
    if-ne v1, v11, :cond_9

    .line 278
    .line 279
    const/4 v1, 0x1

    .line 280
    goto :goto_5

    .line 281
    :cond_9
    const/4 v1, 0x0

    .line 282
    :goto_5
    const/4 v11, 0x1

    .line 283
    if-eq v11, v3, :cond_a

    .line 284
    .line 285
    move v5, v8

    .line 286
    :cond_a
    iget v3, v9, Lje;->weight:F

    .line 287
    .line 288
    cmpl-float v3, v3, v18

    .line 289
    .line 290
    if-lez v3, :cond_b

    .line 291
    .line 292
    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    .line 293
    .line 294
    .line 295
    move-result v10

    .line 296
    goto :goto_6

    .line 297
    :cond_b
    invoke-static {v7, v5}, Ljava/lang/Math;->max(II)I

    .line 298
    .line 299
    .line 300
    move-result v7

    .line 301
    :goto_6
    move/from16 v21, v1

    .line 302
    .line 303
    goto :goto_7

    .line 304
    :cond_c
    move/from16 v29, v2

    .line 305
    .line 306
    move v6, v3

    .line 307
    move/from16 v28, v4

    .line 308
    .line 309
    move v12, v5

    .line 310
    move/from16 v11, v23

    .line 311
    .line 312
    move/from16 v1, v24

    .line 313
    .line 314
    move/from16 v13, v25

    .line 315
    .line 316
    move/from16 v24, v1

    .line 317
    .line 318
    move/from16 v23, v11

    .line 319
    .line 320
    :goto_7
    add-int/lit8 v5, v12, 0x1

    .line 321
    .line 322
    move v3, v6

    .line 323
    move v1, v13

    .line 324
    move/from16 v4, v28

    .line 325
    .line 326
    move/from16 v2, v29

    .line 327
    .line 328
    const/4 v6, -0x2

    .line 329
    const/high16 v8, -0x80000000

    .line 330
    .line 331
    const/16 v9, 0x8

    .line 332
    .line 333
    const/high16 v11, 0x40000000    # 2.0f

    .line 334
    .line 335
    goto/16 :goto_0

    .line 336
    .line 337
    :cond_d
    move v13, v1

    .line 338
    move/from16 v29, v2

    .line 339
    .line 340
    move/from16 v28, v4

    .line 341
    .line 342
    move/from16 v11, v23

    .line 343
    .line 344
    move/from16 v1, v24

    .line 345
    .line 346
    move/from16 v2, p1

    .line 347
    .line 348
    move/from16 v4, p2

    .line 349
    .line 350
    iget v3, v0, Ljf;->e:I

    .line 351
    .line 352
    if-lez v3, :cond_e

    .line 353
    .line 354
    invoke-virtual {v0, v15}, Ljf;->s(I)Z

    .line 355
    .line 356
    .line 357
    move-result v3

    .line 358
    if-eqz v3, :cond_e

    .line 359
    .line 360
    iget v3, v0, Ljf;->e:I

    .line 361
    .line 362
    iget v5, v0, Ljf;->m:I

    .line 363
    .line 364
    add-int/2addr v3, v5

    .line 365
    iput v3, v0, Ljf;->e:I

    .line 366
    .line 367
    :cond_e
    move/from16 v3, v29

    .line 368
    .line 369
    if-eqz v28, :cond_12

    .line 370
    .line 371
    const/high16 v5, -0x80000000

    .line 372
    .line 373
    if-eq v3, v5, :cond_f

    .line 374
    .line 375
    if-nez v3, :cond_11

    .line 376
    .line 377
    const/4 v3, 0x0

    .line 378
    :cond_f
    const/4 v5, 0x0

    .line 379
    iput v5, v0, Ljf;->e:I

    .line 380
    .line 381
    const/4 v5, 0x0

    .line 382
    :goto_8
    if-ge v5, v15, :cond_11

    .line 383
    .line 384
    invoke-virtual {v0, v5}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 385
    .line 386
    .line 387
    move-result-object v6

    .line 388
    if-eqz v6, :cond_10

    .line 389
    .line 390
    invoke-virtual {v6}, Landroid/view/View;->getVisibility()I

    .line 391
    .line 392
    .line 393
    move-result v8

    .line 394
    const/16 v9, 0x8

    .line 395
    .line 396
    if-eq v8, v9, :cond_10

    .line 397
    .line 398
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 399
    .line 400
    .line 401
    move-result-object v6

    .line 402
    check-cast v6, Lje;

    .line 403
    .line 404
    iget v8, v0, Ljf;->e:I

    .line 405
    .line 406
    add-int v9, v8, v14

    .line 407
    .line 408
    iget v12, v6, Lje;->topMargin:I

    .line 409
    .line 410
    add-int/2addr v9, v12

    .line 411
    iget v6, v6, Lje;->bottomMargin:I

    .line 412
    .line 413
    add-int/2addr v9, v6

    .line 414
    invoke-static {v8, v9}, Ljava/lang/Math;->max(II)I

    .line 415
    .line 416
    .line 417
    move-result v6

    .line 418
    iput v6, v0, Ljf;->e:I

    .line 419
    .line 420
    :cond_10
    add-int/lit8 v5, v5, 0x1

    .line 421
    .line 422
    goto :goto_8

    .line 423
    :cond_11
    const/4 v5, 0x1

    .line 424
    goto :goto_9

    .line 425
    :cond_12
    const/4 v5, 0x0

    .line 426
    :goto_9
    iget v6, v0, Ljf;->e:I

    .line 427
    .line 428
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 429
    .line 430
    .line 431
    move-result v8

    .line 432
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 433
    .line 434
    .line 435
    move-result v9

    .line 436
    add-int/2addr v8, v9

    .line 437
    add-int/2addr v6, v8

    .line 438
    iput v6, v0, Ljf;->e:I

    .line 439
    .line 440
    invoke-virtual {v0}, Ljf;->getSuggestedMinimumHeight()I

    .line 441
    .line 442
    .line 443
    move-result v8

    .line 444
    invoke-static {v6, v8}, Ljava/lang/Math;->max(II)I

    .line 445
    .line 446
    .line 447
    move-result v6

    .line 448
    const/4 v8, 0x0

    .line 449
    invoke-static {v6, v4, v8}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 450
    .line 451
    .line 452
    move-result v6

    .line 453
    and-int v8, v6, v17

    .line 454
    .line 455
    iget v9, v0, Ljf;->e:I

    .line 456
    .line 457
    sub-int/2addr v8, v9

    .line 458
    if-nez v19, :cond_15

    .line 459
    .line 460
    if-eqz v8, :cond_13

    .line 461
    .line 462
    cmpl-float v9, v16, v18

    .line 463
    .line 464
    if-gtz v9, :cond_15

    .line 465
    .line 466
    :cond_13
    invoke-static {v7, v10}, Ljava/lang/Math;->max(II)I

    .line 467
    .line 468
    .line 469
    move-result v7

    .line 470
    if-eqz v5, :cond_21

    .line 471
    .line 472
    const/high16 v5, 0x40000000    # 2.0f

    .line 473
    .line 474
    if-eq v3, v5, :cond_21

    .line 475
    .line 476
    const/4 v3, 0x0

    .line 477
    :goto_a
    if-ge v3, v15, :cond_21

    .line 478
    .line 479
    invoke-virtual {v0, v3}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 480
    .line 481
    .line 482
    move-result-object v5

    .line 483
    if-eqz v5, :cond_14

    .line 484
    .line 485
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 486
    .line 487
    .line 488
    move-result v8

    .line 489
    const/16 v9, 0x8

    .line 490
    .line 491
    if-eq v8, v9, :cond_14

    .line 492
    .line 493
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 494
    .line 495
    .line 496
    move-result-object v8

    .line 497
    check-cast v8, Lje;

    .line 498
    .line 499
    iget v8, v8, Lje;->weight:F

    .line 500
    .line 501
    cmpl-float v8, v8, v18

    .line 502
    .line 503
    if-lez v8, :cond_14

    .line 504
    .line 505
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredWidth()I

    .line 506
    .line 507
    .line 508
    move-result v8

    .line 509
    const/high16 v9, 0x40000000    # 2.0f

    .line 510
    .line 511
    invoke-static {v8, v9}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 512
    .line 513
    .line 514
    move-result v8

    .line 515
    invoke-static {v14, v9}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 516
    .line 517
    .line 518
    move-result v10

    .line 519
    invoke-virtual {v5, v8, v10}, Landroid/view/View;->measure(II)V

    .line 520
    .line 521
    .line 522
    :cond_14
    add-int/lit8 v3, v3, 0x1

    .line 523
    .line 524
    goto :goto_a

    .line 525
    :cond_15
    iget v5, v0, Ljf;->i:F

    .line 526
    .line 527
    cmpl-float v9, v5, v18

    .line 528
    .line 529
    if-lez v9, :cond_16

    .line 530
    .line 531
    move/from16 v16, v5

    .line 532
    .line 533
    :cond_16
    const/4 v5, 0x0

    .line 534
    iput v5, v0, Ljf;->e:I

    .line 535
    .line 536
    const/4 v5, 0x0

    .line 537
    :goto_b
    if-ge v5, v15, :cond_20

    .line 538
    .line 539
    invoke-virtual {v0, v5}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 540
    .line 541
    .line 542
    move-result-object v9

    .line 543
    invoke-virtual {v9}, Landroid/view/View;->getVisibility()I

    .line 544
    .line 545
    .line 546
    move-result v10

    .line 547
    const/16 v12, 0x8

    .line 548
    .line 549
    if-eq v10, v12, :cond_1f

    .line 550
    .line 551
    invoke-virtual {v9}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 552
    .line 553
    .line 554
    move-result-object v10

    .line 555
    check-cast v10, Lje;

    .line 556
    .line 557
    iget v12, v10, Lje;->weight:F

    .line 558
    .line 559
    cmpl-float v14, v12, v18

    .line 560
    .line 561
    if-lez v14, :cond_1b

    .line 562
    .line 563
    int-to-float v14, v8

    .line 564
    mul-float/2addr v14, v12

    .line 565
    div-float v14, v14, v16

    .line 566
    .line 567
    sub-float v16, v16, v12

    .line 568
    .line 569
    float-to-int v12, v14

    .line 570
    sub-int/2addr v8, v12

    .line 571
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 572
    .line 573
    .line 574
    move-result v14

    .line 575
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 576
    .line 577
    .line 578
    move-result v17

    .line 579
    add-int v14, v14, v17

    .line 580
    .line 581
    iget v4, v10, Lje;->leftMargin:I

    .line 582
    .line 583
    add-int/2addr v14, v4

    .line 584
    iget v4, v10, Lje;->rightMargin:I

    .line 585
    .line 586
    add-int/2addr v14, v4

    .line 587
    iget v4, v10, Lje;->width:I

    .line 588
    .line 589
    invoke-static {v2, v14, v4}, Ljf;->getChildMeasureSpec(III)I

    .line 590
    .line 591
    .line 592
    move-result v4

    .line 593
    iget v14, v10, Lje;->height:I

    .line 594
    .line 595
    if-nez v14, :cond_18

    .line 596
    .line 597
    const/high16 v14, 0x40000000    # 2.0f

    .line 598
    .line 599
    if-ne v3, v14, :cond_19

    .line 600
    .line 601
    if-gtz v12, :cond_17

    .line 602
    .line 603
    const/4 v12, 0x0

    .line 604
    :cond_17
    invoke-static {v12, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 605
    .line 606
    .line 607
    move-result v12

    .line 608
    invoke-virtual {v9, v4, v12}, Landroid/view/View;->measure(II)V

    .line 609
    .line 610
    .line 611
    goto :goto_c

    .line 612
    :cond_18
    const/high16 v14, 0x40000000    # 2.0f

    .line 613
    .line 614
    :cond_19
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredHeight()I

    .line 615
    .line 616
    .line 617
    move-result v17

    .line 618
    add-int v12, v17, v12

    .line 619
    .line 620
    if-gez v12, :cond_1a

    .line 621
    .line 622
    const/4 v12, 0x0

    .line 623
    :cond_1a
    invoke-static {v12, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 624
    .line 625
    .line 626
    move-result v12

    .line 627
    invoke-virtual {v9, v4, v12}, Landroid/view/View;->measure(II)V

    .line 628
    .line 629
    .line 630
    :goto_c
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredState()I

    .line 631
    .line 632
    .line 633
    move-result v4

    .line 634
    and-int/lit16 v4, v4, -0x100

    .line 635
    .line 636
    invoke-static {v1, v4}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 637
    .line 638
    .line 639
    move-result v1

    .line 640
    :cond_1b
    iget v4, v10, Lje;->leftMargin:I

    .line 641
    .line 642
    iget v12, v10, Lje;->rightMargin:I

    .line 643
    .line 644
    add-int/2addr v4, v12

    .line 645
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredWidth()I

    .line 646
    .line 647
    .line 648
    move-result v12

    .line 649
    add-int/2addr v12, v4

    .line 650
    invoke-static {v11, v12}, Ljava/lang/Math;->max(II)I

    .line 651
    .line 652
    .line 653
    move-result v11

    .line 654
    const/high16 v14, 0x40000000    # 2.0f

    .line 655
    .line 656
    if-eq v13, v14, :cond_1c

    .line 657
    .line 658
    iget v14, v10, Lje;->width:I

    .line 659
    .line 660
    move/from16 v17, v1

    .line 661
    .line 662
    const/4 v1, -0x1

    .line 663
    if-ne v14, v1, :cond_1d

    .line 664
    .line 665
    goto :goto_d

    .line 666
    :cond_1c
    move/from16 v17, v1

    .line 667
    .line 668
    const/4 v1, -0x1

    .line 669
    :cond_1d
    move v4, v12

    .line 670
    :goto_d
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    .line 671
    .line 672
    .line 673
    move-result v4

    .line 674
    if-eqz v21, :cond_1e

    .line 675
    .line 676
    iget v7, v10, Lje;->width:I

    .line 677
    .line 678
    if-ne v7, v1, :cond_1e

    .line 679
    .line 680
    const/4 v1, 0x1

    .line 681
    goto :goto_e

    .line 682
    :cond_1e
    const/4 v1, 0x0

    .line 683
    :goto_e
    iget v7, v0, Ljf;->e:I

    .line 684
    .line 685
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredHeight()I

    .line 686
    .line 687
    .line 688
    move-result v9

    .line 689
    add-int/2addr v9, v7

    .line 690
    iget v12, v10, Lje;->topMargin:I

    .line 691
    .line 692
    add-int/2addr v9, v12

    .line 693
    iget v10, v10, Lje;->bottomMargin:I

    .line 694
    .line 695
    add-int/2addr v9, v10

    .line 696
    invoke-static {v7, v9}, Ljava/lang/Math;->max(II)I

    .line 697
    .line 698
    .line 699
    move-result v7

    .line 700
    iput v7, v0, Ljf;->e:I

    .line 701
    .line 702
    move/from16 v21, v1

    .line 703
    .line 704
    move v7, v4

    .line 705
    move/from16 v1, v17

    .line 706
    .line 707
    :cond_1f
    add-int/lit8 v5, v5, 0x1

    .line 708
    .line 709
    goto/16 :goto_b

    .line 710
    .line 711
    :cond_20
    iget v3, v0, Ljf;->e:I

    .line 712
    .line 713
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 714
    .line 715
    .line 716
    move-result v4

    .line 717
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 718
    .line 719
    .line 720
    move-result v5

    .line 721
    add-int/2addr v4, v5

    .line 722
    add-int/2addr v3, v4

    .line 723
    iput v3, v0, Ljf;->e:I

    .line 724
    .line 725
    :cond_21
    move/from16 v23, v11

    .line 726
    .line 727
    if-nez v21, :cond_22

    .line 728
    .line 729
    const/high16 v14, 0x40000000    # 2.0f

    .line 730
    .line 731
    if-ne v13, v14, :cond_23

    .line 732
    .line 733
    :cond_22
    move/from16 v7, v23

    .line 734
    .line 735
    :cond_23
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 736
    .line 737
    .line 738
    move-result v3

    .line 739
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 740
    .line 741
    .line 742
    move-result v4

    .line 743
    add-int/2addr v3, v4

    .line 744
    invoke-virtual {v0}, Ljf;->getSuggestedMinimumWidth()I

    .line 745
    .line 746
    .line 747
    move-result v4

    .line 748
    add-int/2addr v7, v3

    .line 749
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    .line 750
    .line 751
    .line 752
    move-result v3

    .line 753
    invoke-static {v3, v2, v1}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 754
    .line 755
    .line 756
    move-result v1

    .line 757
    invoke-virtual {v0, v1, v6}, Ljf;->setMeasuredDimension(II)V

    .line 758
    .line 759
    .line 760
    if-eqz v22, :cond_5a

    .line 761
    .line 762
    invoke-virtual {v0}, Ljf;->getMeasuredWidth()I

    .line 763
    .line 764
    .line 765
    move-result v1

    .line 766
    const/high16 v14, 0x40000000    # 2.0f

    .line 767
    .line 768
    invoke-static {v1, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 769
    .line 770
    .line 771
    move-result v2

    .line 772
    const/4 v13, 0x0

    .line 773
    :goto_f
    if-ge v13, v15, :cond_5a

    .line 774
    .line 775
    invoke-virtual {v0, v13}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 776
    .line 777
    .line 778
    move-result-object v1

    .line 779
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 780
    .line 781
    .line 782
    move-result v3

    .line 783
    const/16 v9, 0x8

    .line 784
    .line 785
    if-eq v3, v9, :cond_24

    .line 786
    .line 787
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 788
    .line 789
    .line 790
    move-result-object v3

    .line 791
    move-object v6, v3

    .line 792
    check-cast v6, Lje;

    .line 793
    .line 794
    iget v3, v6, Lje;->width:I

    .line 795
    .line 796
    const/4 v5, -0x1

    .line 797
    if-ne v3, v5, :cond_24

    .line 798
    .line 799
    iget v7, v6, Lje;->height:I

    .line 800
    .line 801
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredHeight()I

    .line 802
    .line 803
    .line 804
    move-result v3

    .line 805
    iput v3, v6, Lje;->height:I

    .line 806
    .line 807
    const/4 v3, 0x0

    .line 808
    const/4 v5, 0x0

    .line 809
    move/from16 v4, p2

    .line 810
    .line 811
    invoke-virtual/range {v0 .. v5}, Ljf;->measureChildWithMargins(Landroid/view/View;IIII)V

    .line 812
    .line 813
    .line 814
    iput v7, v6, Lje;->height:I

    .line 815
    .line 816
    :cond_24
    add-int/lit8 v13, v13, 0x1

    .line 817
    .line 818
    goto :goto_f

    .line 819
    :cond_25
    move/from16 v2, p1

    .line 820
    .line 821
    move v5, v13

    .line 822
    const v17, 0xffffff

    .line 823
    .line 824
    .line 825
    const/16 v18, 0x0

    .line 826
    .line 827
    iput v5, v0, Ljf;->e:I

    .line 828
    .line 829
    invoke-virtual {v0}, Ljf;->getChildCount()I

    .line 830
    .line 831
    .line 832
    move-result v6

    .line 833
    invoke-static {v2}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 834
    .line 835
    .line 836
    move-result v7

    .line 837
    invoke-static/range {p2 .. p2}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 838
    .line 839
    .line 840
    move-result v8

    .line 841
    iget-object v1, v0, Ljf;->k:[I

    .line 842
    .line 843
    if-eqz v1, :cond_26

    .line 844
    .line 845
    iget-object v3, v0, Ljf;->l:[I

    .line 846
    .line 847
    if-eqz v3, :cond_26

    .line 848
    .line 849
    move-object v9, v1

    .line 850
    move-object v10, v3

    .line 851
    goto :goto_10

    .line 852
    :cond_26
    const/4 v1, 0x4

    .line 853
    new-array v3, v1, [I

    .line 854
    .line 855
    iput-object v3, v0, Ljf;->k:[I

    .line 856
    .line 857
    new-array v1, v1, [I

    .line 858
    .line 859
    iput-object v1, v0, Ljf;->l:[I

    .line 860
    .line 861
    move-object v10, v1

    .line 862
    move-object v9, v3

    .line 863
    :goto_10
    const/4 v11, 0x3

    .line 864
    const/16 v26, -0x1

    .line 865
    .line 866
    aput v26, v9, v11

    .line 867
    .line 868
    const/4 v12, 0x2

    .line 869
    aput v26, v9, v12

    .line 870
    .line 871
    const/16 v20, 0x1

    .line 872
    .line 873
    aput v26, v9, v20

    .line 874
    .line 875
    const/16 v27, 0x0

    .line 876
    .line 877
    aput v26, v9, v27

    .line 878
    .line 879
    aput v26, v10, v11

    .line 880
    .line 881
    aput v26, v10, v12

    .line 882
    .line 883
    aput v26, v10, v20

    .line 884
    .line 885
    aput v26, v10, v27

    .line 886
    .line 887
    iget-boolean v13, v0, Ljf;->a:Z

    .line 888
    .line 889
    iget-boolean v14, v0, Ljf;->j:Z

    .line 890
    .line 891
    move/from16 v21, v11

    .line 892
    .line 893
    move/from16 v22, v12

    .line 894
    .line 895
    move/from16 v23, v18

    .line 896
    .line 897
    const/4 v1, 0x0

    .line 898
    const/4 v3, 0x0

    .line 899
    const/4 v4, 0x0

    .line 900
    const/4 v5, 0x0

    .line 901
    const/4 v11, 0x0

    .line 902
    const/4 v12, 0x0

    .line 903
    const/4 v15, 0x0

    .line 904
    const/16 v16, 0x1

    .line 905
    .line 906
    const/16 v19, 0x0

    .line 907
    .line 908
    :goto_11
    if-ge v1, v6, :cond_39

    .line 909
    .line 910
    invoke-virtual {v0, v1}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 911
    .line 912
    .line 913
    move-result-object v2

    .line 914
    if-nez v2, :cond_27

    .line 915
    .line 916
    move-object/from16 v32, v9

    .line 917
    .line 918
    move-object/from16 v24, v10

    .line 919
    .line 920
    move v9, v3

    .line 921
    move v10, v4

    .line 922
    move/from16 v2, p1

    .line 923
    .line 924
    move/from16 v29, v1

    .line 925
    .line 926
    move/from16 v25, v13

    .line 927
    .line 928
    move/from16 v28, v14

    .line 929
    .line 930
    move/from16 v30, v15

    .line 931
    .line 932
    move v13, v5

    .line 933
    goto/16 :goto_1d

    .line 934
    .line 935
    :cond_27
    move/from16 v24, v3

    .line 936
    .line 937
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 938
    .line 939
    .line 940
    move-result v3

    .line 941
    move/from16 v28, v4

    .line 942
    .line 943
    const/16 v4, 0x8

    .line 944
    .line 945
    if-eq v3, v4, :cond_38

    .line 946
    .line 947
    invoke-virtual {v0, v1}, Ljf;->s(I)Z

    .line 948
    .line 949
    .line 950
    move-result v3

    .line 951
    if-eqz v3, :cond_28

    .line 952
    .line 953
    iget v3, v0, Ljf;->e:I

    .line 954
    .line 955
    iget v4, v0, Ljf;->h:I

    .line 956
    .line 957
    add-int/2addr v3, v4

    .line 958
    iput v3, v0, Ljf;->e:I

    .line 959
    .line 960
    :cond_28
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 961
    .line 962
    .line 963
    move-result-object v3

    .line 964
    check-cast v3, Lje;

    .line 965
    .line 966
    iget v4, v3, Lje;->weight:F

    .line 967
    .line 968
    add-float v23, v23, v4

    .line 969
    .line 970
    const/high16 v4, 0x40000000    # 2.0f

    .line 971
    .line 972
    if-ne v7, v4, :cond_2b

    .line 973
    .line 974
    iget v4, v3, Lje;->width:I

    .line 975
    .line 976
    if-nez v4, :cond_2a

    .line 977
    .line 978
    iget v4, v3, Lje;->weight:F

    .line 979
    .line 980
    cmpl-float v4, v4, v18

    .line 981
    .line 982
    if-lez v4, :cond_2a

    .line 983
    .line 984
    iget v4, v0, Ljf;->e:I

    .line 985
    .line 986
    move/from16 v29, v1

    .line 987
    .line 988
    iget v1, v3, Lje;->leftMargin:I

    .line 989
    .line 990
    move/from16 v30, v1

    .line 991
    .line 992
    iget v1, v3, Lje;->rightMargin:I

    .line 993
    .line 994
    add-int v1, v30, v1

    .line 995
    .line 996
    add-int/2addr v4, v1

    .line 997
    iput v4, v0, Ljf;->e:I

    .line 998
    .line 999
    if-eqz v13, :cond_29

    .line 1000
    .line 1001
    const/4 v1, 0x0

    .line 1002
    invoke-virtual {v2, v1, v1}, Landroid/view/View;->measure(II)V

    .line 1003
    .line 1004
    .line 1005
    move-object/from16 v31, v2

    .line 1006
    .line 1007
    move-object/from16 v32, v9

    .line 1008
    .line 1009
    move/from16 v25, v13

    .line 1010
    .line 1011
    move/from16 v30, v15

    .line 1012
    .line 1013
    move/from16 v9, v24

    .line 1014
    .line 1015
    const/4 v1, 0x1

    .line 1016
    goto :goto_12

    .line 1017
    :cond_29
    move-object/from16 v31, v2

    .line 1018
    .line 1019
    move-object/from16 v32, v9

    .line 1020
    .line 1021
    move/from16 v25, v13

    .line 1022
    .line 1023
    move/from16 v30, v15

    .line 1024
    .line 1025
    move/from16 v9, v24

    .line 1026
    .line 1027
    const/4 v1, 0x0

    .line 1028
    const/16 v19, 0x1

    .line 1029
    .line 1030
    :goto_12
    move/from16 v2, p1

    .line 1031
    .line 1032
    move v13, v5

    .line 1033
    move-object/from16 v24, v10

    .line 1034
    .line 1035
    move/from16 v10, v28

    .line 1036
    .line 1037
    move/from16 v28, v14

    .line 1038
    .line 1039
    move-object v14, v3

    .line 1040
    goto/16 :goto_17

    .line 1041
    .line 1042
    :cond_2a
    move/from16 v29, v1

    .line 1043
    .line 1044
    const/high16 v1, 0x40000000    # 2.0f

    .line 1045
    .line 1046
    goto :goto_13

    .line 1047
    :cond_2b
    move/from16 v29, v1

    .line 1048
    .line 1049
    move v1, v7

    .line 1050
    :goto_13
    iget v4, v3, Lje;->width:I

    .line 1051
    .line 1052
    if-nez v4, :cond_2c

    .line 1053
    .line 1054
    iget v4, v3, Lje;->weight:F

    .line 1055
    .line 1056
    cmpl-float v4, v4, v18

    .line 1057
    .line 1058
    if-lez v4, :cond_2c

    .line 1059
    .line 1060
    const/4 v4, -0x2

    .line 1061
    iput v4, v3, Lje;->width:I

    .line 1062
    .line 1063
    const/16 v31, 0x0

    .line 1064
    .line 1065
    goto :goto_14

    .line 1066
    :cond_2c
    const/high16 v31, -0x80000000

    .line 1067
    .line 1068
    :goto_14
    cmpl-float v25, v23, v18

    .line 1069
    .line 1070
    if-nez v25, :cond_2d

    .line 1071
    .line 1072
    iget v4, v0, Ljf;->e:I

    .line 1073
    .line 1074
    move/from16 v30, v4

    .line 1075
    .line 1076
    move-object v4, v3

    .line 1077
    move/from16 v3, v30

    .line 1078
    .line 1079
    goto :goto_15

    .line 1080
    :cond_2d
    move-object v4, v3

    .line 1081
    const/4 v3, 0x0

    .line 1082
    :goto_15
    move/from16 v30, v5

    .line 1083
    .line 1084
    const/4 v5, 0x0

    .line 1085
    move-object/from16 v32, v9

    .line 1086
    .line 1087
    move/from16 v25, v13

    .line 1088
    .line 1089
    move/from16 v9, v24

    .line 1090
    .line 1091
    move/from16 v13, v30

    .line 1092
    .line 1093
    move-object/from16 v24, v10

    .line 1094
    .line 1095
    move/from16 v30, v15

    .line 1096
    .line 1097
    move/from16 v10, v28

    .line 1098
    .line 1099
    move v15, v1

    .line 1100
    move-object v1, v2

    .line 1101
    move/from16 v28, v14

    .line 1102
    .line 1103
    move/from16 v2, p1

    .line 1104
    .line 1105
    move-object v14, v4

    .line 1106
    move/from16 v4, p2

    .line 1107
    .line 1108
    invoke-virtual/range {v0 .. v5}, Ljf;->measureChildWithMargins(Landroid/view/View;IIII)V

    .line 1109
    .line 1110
    .line 1111
    move/from16 v3, v31

    .line 1112
    .line 1113
    const/high16 v5, -0x80000000

    .line 1114
    .line 1115
    if-eq v3, v5, :cond_2e

    .line 1116
    .line 1117
    const/4 v5, 0x0

    .line 1118
    iput v5, v14, Lje;->width:I

    .line 1119
    .line 1120
    :cond_2e
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 1121
    .line 1122
    .line 1123
    move-result v3

    .line 1124
    iget v5, v0, Ljf;->e:I

    .line 1125
    .line 1126
    move-object/from16 v31, v1

    .line 1127
    .line 1128
    const/high16 v1, 0x40000000    # 2.0f

    .line 1129
    .line 1130
    if-ne v15, v1, :cond_2f

    .line 1131
    .line 1132
    iget v1, v14, Lje;->leftMargin:I

    .line 1133
    .line 1134
    add-int/2addr v1, v3

    .line 1135
    iget v15, v14, Lje;->rightMargin:I

    .line 1136
    .line 1137
    add-int/2addr v1, v15

    .line 1138
    add-int/2addr v5, v1

    .line 1139
    iput v5, v0, Ljf;->e:I

    .line 1140
    .line 1141
    goto :goto_16

    .line 1142
    :cond_2f
    add-int v1, v5, v3

    .line 1143
    .line 1144
    iget v15, v14, Lje;->leftMargin:I

    .line 1145
    .line 1146
    add-int/2addr v1, v15

    .line 1147
    iget v15, v14, Lje;->rightMargin:I

    .line 1148
    .line 1149
    add-int/2addr v1, v15

    .line 1150
    invoke-static {v5, v1}, Ljava/lang/Math;->max(II)I

    .line 1151
    .line 1152
    .line 1153
    move-result v1

    .line 1154
    iput v1, v0, Ljf;->e:I

    .line 1155
    .line 1156
    :goto_16
    if-eqz v28, :cond_30

    .line 1157
    .line 1158
    invoke-static {v3, v11}, Ljava/lang/Math;->max(II)I

    .line 1159
    .line 1160
    .line 1161
    move-result v11

    .line 1162
    :cond_30
    move/from16 v1, v25

    .line 1163
    .line 1164
    :goto_17
    const/high16 v3, 0x40000000    # 2.0f

    .line 1165
    .line 1166
    if-eq v8, v3, :cond_31

    .line 1167
    .line 1168
    iget v3, v14, Lje;->height:I

    .line 1169
    .line 1170
    const/4 v5, -0x1

    .line 1171
    if-ne v3, v5, :cond_31

    .line 1172
    .line 1173
    const/4 v3, 0x1

    .line 1174
    const/16 v30, 0x1

    .line 1175
    .line 1176
    goto :goto_18

    .line 1177
    :cond_31
    const/4 v3, 0x0

    .line 1178
    :goto_18
    iget v5, v14, Lje;->topMargin:I

    .line 1179
    .line 1180
    iget v15, v14, Lje;->bottomMargin:I

    .line 1181
    .line 1182
    add-int/2addr v5, v15

    .line 1183
    invoke-virtual/range {v31 .. v31}, Landroid/view/View;->getMeasuredHeight()I

    .line 1184
    .line 1185
    .line 1186
    move-result v15

    .line 1187
    add-int/2addr v15, v5

    .line 1188
    move/from16 v34, v1

    .line 1189
    .line 1190
    invoke-virtual/range {v31 .. v31}, Landroid/view/View;->getMeasuredState()I

    .line 1191
    .line 1192
    .line 1193
    move-result v1

    .line 1194
    invoke-static {v12, v1}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 1195
    .line 1196
    .line 1197
    move-result v1

    .line 1198
    if-eqz v34, :cond_33

    .line 1199
    .line 1200
    invoke-virtual/range {v31 .. v31}, Landroid/view/View;->getBaseline()I

    .line 1201
    .line 1202
    .line 1203
    move-result v12

    .line 1204
    move/from16 v31, v1

    .line 1205
    .line 1206
    const/4 v1, -0x1

    .line 1207
    if-eq v12, v1, :cond_34

    .line 1208
    .line 1209
    iget v1, v14, Lje;->gravity:I

    .line 1210
    .line 1211
    if-gez v1, :cond_32

    .line 1212
    .line 1213
    iget v1, v0, Ljf;->f:I

    .line 1214
    .line 1215
    goto :goto_19

    .line 1216
    :cond_32
    iget v1, v14, Lje;->gravity:I

    .line 1217
    .line 1218
    :goto_19
    and-int/lit8 v1, v1, 0x70

    .line 1219
    .line 1220
    shr-int/lit8 v1, v1, 0x5

    .line 1221
    .line 1222
    move/from16 v34, v1

    .line 1223
    .line 1224
    aget v1, v32, v34

    .line 1225
    .line 1226
    invoke-static {v1, v12}, Ljava/lang/Math;->max(II)I

    .line 1227
    .line 1228
    .line 1229
    move-result v1

    .line 1230
    aput v1, v32, v34

    .line 1231
    .line 1232
    aget v1, v24, v34

    .line 1233
    .line 1234
    sub-int v12, v15, v12

    .line 1235
    .line 1236
    invoke-static {v1, v12}, Ljava/lang/Math;->max(II)I

    .line 1237
    .line 1238
    .line 1239
    move-result v1

    .line 1240
    aput v1, v24, v34

    .line 1241
    .line 1242
    goto :goto_1a

    .line 1243
    :cond_33
    move/from16 v31, v1

    .line 1244
    .line 1245
    :cond_34
    :goto_1a
    invoke-static {v9, v15}, Ljava/lang/Math;->max(II)I

    .line 1246
    .line 1247
    .line 1248
    move-result v1

    .line 1249
    if-eqz v16, :cond_35

    .line 1250
    .line 1251
    iget v9, v14, Lje;->height:I

    .line 1252
    .line 1253
    const/4 v12, -0x1

    .line 1254
    if-ne v9, v12, :cond_35

    .line 1255
    .line 1256
    const/4 v9, 0x1

    .line 1257
    goto :goto_1b

    .line 1258
    :cond_35
    const/4 v9, 0x0

    .line 1259
    :goto_1b
    const/4 v12, 0x1

    .line 1260
    if-eq v12, v3, :cond_36

    .line 1261
    .line 1262
    move v5, v15

    .line 1263
    :cond_36
    iget v3, v14, Lje;->weight:F

    .line 1264
    .line 1265
    cmpl-float v3, v3, v18

    .line 1266
    .line 1267
    if-lez v3, :cond_37

    .line 1268
    .line 1269
    invoke-static {v13, v5}, Ljava/lang/Math;->max(II)I

    .line 1270
    .line 1271
    .line 1272
    move-result v5

    .line 1273
    move v3, v10

    .line 1274
    goto :goto_1c

    .line 1275
    :cond_37
    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    .line 1276
    .line 1277
    .line 1278
    move-result v3

    .line 1279
    move v5, v13

    .line 1280
    :goto_1c
    move v10, v3

    .line 1281
    move/from16 v16, v9

    .line 1282
    .line 1283
    move/from16 v12, v31

    .line 1284
    .line 1285
    move v3, v1

    .line 1286
    goto :goto_1e

    .line 1287
    :cond_38
    move-object/from16 v32, v9

    .line 1288
    .line 1289
    move/from16 v9, v24

    .line 1290
    .line 1291
    move-object/from16 v24, v10

    .line 1292
    .line 1293
    move/from16 v10, v28

    .line 1294
    .line 1295
    move/from16 v2, p1

    .line 1296
    .line 1297
    move/from16 v29, v1

    .line 1298
    .line 1299
    move/from16 v25, v13

    .line 1300
    .line 1301
    move/from16 v30, v15

    .line 1302
    .line 1303
    move v13, v5

    .line 1304
    move/from16 v28, v14

    .line 1305
    .line 1306
    :goto_1d
    move v3, v9

    .line 1307
    move v5, v13

    .line 1308
    :goto_1e
    move/from16 v15, v30

    .line 1309
    .line 1310
    add-int/lit8 v1, v29, 0x1

    .line 1311
    .line 1312
    move v4, v10

    .line 1313
    move-object/from16 v10, v24

    .line 1314
    .line 1315
    move/from16 v13, v25

    .line 1316
    .line 1317
    move/from16 v14, v28

    .line 1318
    .line 1319
    move-object/from16 v9, v32

    .line 1320
    .line 1321
    goto/16 :goto_11

    .line 1322
    .line 1323
    :cond_39
    move-object/from16 v32, v9

    .line 1324
    .line 1325
    move-object/from16 v24, v10

    .line 1326
    .line 1327
    move/from16 v25, v13

    .line 1328
    .line 1329
    move/from16 v28, v14

    .line 1330
    .line 1331
    move/from16 v30, v15

    .line 1332
    .line 1333
    move v9, v3

    .line 1334
    move v10, v4

    .line 1335
    move v13, v5

    .line 1336
    move/from16 v4, p2

    .line 1337
    .line 1338
    iget v1, v0, Ljf;->e:I

    .line 1339
    .line 1340
    if-lez v1, :cond_3a

    .line 1341
    .line 1342
    invoke-virtual {v0, v6}, Ljf;->s(I)Z

    .line 1343
    .line 1344
    .line 1345
    move-result v1

    .line 1346
    if-eqz v1, :cond_3a

    .line 1347
    .line 1348
    iget v1, v0, Ljf;->e:I

    .line 1349
    .line 1350
    iget v3, v0, Ljf;->h:I

    .line 1351
    .line 1352
    add-int/2addr v1, v3

    .line 1353
    iput v1, v0, Ljf;->e:I

    .line 1354
    .line 1355
    :cond_3a
    const/16 v20, 0x1

    .line 1356
    .line 1357
    aget v1, v32, v20

    .line 1358
    .line 1359
    const/4 v5, -0x1

    .line 1360
    if-ne v1, v5, :cond_3c

    .line 1361
    .line 1362
    const/16 v27, 0x0

    .line 1363
    .line 1364
    aget v1, v32, v27

    .line 1365
    .line 1366
    if-ne v1, v5, :cond_3b

    .line 1367
    .line 1368
    aget v1, v32, v22

    .line 1369
    .line 1370
    if-ne v1, v5, :cond_3b

    .line 1371
    .line 1372
    aget v1, v32, v21

    .line 1373
    .line 1374
    if-ne v1, v5, :cond_3b

    .line 1375
    .line 1376
    move v3, v9

    .line 1377
    goto :goto_1f

    .line 1378
    :cond_3b
    const/4 v1, -0x1

    .line 1379
    :cond_3c
    aget v3, v32, v21

    .line 1380
    .line 1381
    const/16 v27, 0x0

    .line 1382
    .line 1383
    aget v5, v32, v27

    .line 1384
    .line 1385
    aget v14, v32, v22

    .line 1386
    .line 1387
    invoke-static {v1, v14}, Ljava/lang/Math;->max(II)I

    .line 1388
    .line 1389
    .line 1390
    move-result v1

    .line 1391
    invoke-static {v5, v1}, Ljava/lang/Math;->max(II)I

    .line 1392
    .line 1393
    .line 1394
    move-result v1

    .line 1395
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 1396
    .line 1397
    .line 1398
    move-result v1

    .line 1399
    aget v3, v24, v21

    .line 1400
    .line 1401
    aget v5, v24, v27

    .line 1402
    .line 1403
    const/16 v20, 0x1

    .line 1404
    .line 1405
    aget v14, v24, v20

    .line 1406
    .line 1407
    aget v15, v24, v22

    .line 1408
    .line 1409
    invoke-static {v14, v15}, Ljava/lang/Math;->max(II)I

    .line 1410
    .line 1411
    .line 1412
    move-result v14

    .line 1413
    invoke-static {v5, v14}, Ljava/lang/Math;->max(II)I

    .line 1414
    .line 1415
    .line 1416
    move-result v5

    .line 1417
    invoke-static {v3, v5}, Ljava/lang/Math;->max(II)I

    .line 1418
    .line 1419
    .line 1420
    move-result v3

    .line 1421
    add-int/2addr v1, v3

    .line 1422
    invoke-static {v9, v1}, Ljava/lang/Math;->max(II)I

    .line 1423
    .line 1424
    .line 1425
    move-result v3

    .line 1426
    :goto_1f
    if-eqz v28, :cond_41

    .line 1427
    .line 1428
    const/high16 v5, -0x80000000

    .line 1429
    .line 1430
    if-eq v7, v5, :cond_3e

    .line 1431
    .line 1432
    if-nez v7, :cond_3d

    .line 1433
    .line 1434
    const/4 v1, 0x0

    .line 1435
    const/4 v7, 0x0

    .line 1436
    goto :goto_20

    .line 1437
    :cond_3d
    move v1, v7

    .line 1438
    goto :goto_23

    .line 1439
    :cond_3e
    move v1, v7

    .line 1440
    :goto_20
    const/4 v5, 0x0

    .line 1441
    iput v5, v0, Ljf;->e:I

    .line 1442
    .line 1443
    const/4 v5, 0x0

    .line 1444
    :goto_21
    if-ge v5, v6, :cond_40

    .line 1445
    .line 1446
    invoke-virtual {v0, v5}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 1447
    .line 1448
    .line 1449
    move-result-object v9

    .line 1450
    if-eqz v9, :cond_3f

    .line 1451
    .line 1452
    invoke-virtual {v9}, Landroid/view/View;->getVisibility()I

    .line 1453
    .line 1454
    .line 1455
    move-result v14

    .line 1456
    const/16 v15, 0x8

    .line 1457
    .line 1458
    if-eq v14, v15, :cond_3f

    .line 1459
    .line 1460
    invoke-virtual {v9}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1461
    .line 1462
    .line 1463
    move-result-object v9

    .line 1464
    check-cast v9, Lje;

    .line 1465
    .line 1466
    iget v14, v0, Ljf;->e:I

    .line 1467
    .line 1468
    add-int v15, v14, v11

    .line 1469
    .line 1470
    move/from16 v28, v1

    .line 1471
    .line 1472
    iget v1, v9, Lje;->leftMargin:I

    .line 1473
    .line 1474
    add-int/2addr v15, v1

    .line 1475
    iget v1, v9, Lje;->rightMargin:I

    .line 1476
    .line 1477
    add-int/2addr v15, v1

    .line 1478
    invoke-static {v14, v15}, Ljava/lang/Math;->max(II)I

    .line 1479
    .line 1480
    .line 1481
    move-result v1

    .line 1482
    iput v1, v0, Ljf;->e:I

    .line 1483
    .line 1484
    goto :goto_22

    .line 1485
    :cond_3f
    move/from16 v28, v1

    .line 1486
    .line 1487
    :goto_22
    add-int/lit8 v5, v5, 0x1

    .line 1488
    .line 1489
    move/from16 v1, v28

    .line 1490
    .line 1491
    goto :goto_21

    .line 1492
    :cond_40
    :goto_23
    const/4 v5, 0x1

    .line 1493
    goto :goto_24

    .line 1494
    :cond_41
    move v1, v7

    .line 1495
    const/4 v5, 0x0

    .line 1496
    :goto_24
    iget v9, v0, Ljf;->e:I

    .line 1497
    .line 1498
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 1499
    .line 1500
    .line 1501
    move-result v14

    .line 1502
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 1503
    .line 1504
    .line 1505
    move-result v15

    .line 1506
    add-int/2addr v14, v15

    .line 1507
    add-int/2addr v9, v14

    .line 1508
    iput v9, v0, Ljf;->e:I

    .line 1509
    .line 1510
    invoke-virtual {v0}, Ljf;->getSuggestedMinimumWidth()I

    .line 1511
    .line 1512
    .line 1513
    move-result v14

    .line 1514
    invoke-static {v9, v14}, Ljava/lang/Math;->max(II)I

    .line 1515
    .line 1516
    .line 1517
    move-result v9

    .line 1518
    const/4 v14, 0x0

    .line 1519
    invoke-static {v9, v2, v14}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 1520
    .line 1521
    .line 1522
    move-result v9

    .line 1523
    and-int v14, v9, v17

    .line 1524
    .line 1525
    iget v15, v0, Ljf;->e:I

    .line 1526
    .line 1527
    sub-int/2addr v14, v15

    .line 1528
    if-nez v19, :cond_45

    .line 1529
    .line 1530
    if-eqz v14, :cond_42

    .line 1531
    .line 1532
    cmpl-float v17, v23, v18

    .line 1533
    .line 1534
    if-gtz v17, :cond_45

    .line 1535
    .line 1536
    :cond_42
    invoke-static {v10, v13}, Ljava/lang/Math;->max(II)I

    .line 1537
    .line 1538
    .line 1539
    move-result v1

    .line 1540
    if-eqz v5, :cond_44

    .line 1541
    .line 1542
    const/high16 v14, 0x40000000    # 2.0f

    .line 1543
    .line 1544
    if-eq v7, v14, :cond_44

    .line 1545
    .line 1546
    const/4 v5, 0x0

    .line 1547
    :goto_25
    if-ge v5, v6, :cond_44

    .line 1548
    .line 1549
    invoke-virtual {v0, v5}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 1550
    .line 1551
    .line 1552
    move-result-object v7

    .line 1553
    if-eqz v7, :cond_43

    .line 1554
    .line 1555
    invoke-virtual {v7}, Landroid/view/View;->getVisibility()I

    .line 1556
    .line 1557
    .line 1558
    move-result v10

    .line 1559
    const/16 v13, 0x8

    .line 1560
    .line 1561
    if-eq v10, v13, :cond_43

    .line 1562
    .line 1563
    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1564
    .line 1565
    .line 1566
    move-result-object v10

    .line 1567
    check-cast v10, Lje;

    .line 1568
    .line 1569
    iget v10, v10, Lje;->weight:F

    .line 1570
    .line 1571
    cmpl-float v10, v10, v18

    .line 1572
    .line 1573
    if-lez v10, :cond_43

    .line 1574
    .line 1575
    const/high16 v14, 0x40000000    # 2.0f

    .line 1576
    .line 1577
    invoke-static {v11, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 1578
    .line 1579
    .line 1580
    move-result v10

    .line 1581
    invoke-virtual {v7}, Landroid/view/View;->getMeasuredHeight()I

    .line 1582
    .line 1583
    .line 1584
    move-result v13

    .line 1585
    invoke-static {v13, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 1586
    .line 1587
    .line 1588
    move-result v13

    .line 1589
    invoke-virtual {v7, v10, v13}, Landroid/view/View;->measure(II)V

    .line 1590
    .line 1591
    .line 1592
    :cond_43
    add-int/lit8 v5, v5, 0x1

    .line 1593
    .line 1594
    goto :goto_25

    .line 1595
    :cond_44
    const/high16 v17, -0x1000000

    .line 1596
    .line 1597
    goto/16 :goto_2f

    .line 1598
    .line 1599
    :cond_45
    iget v3, v0, Ljf;->i:F

    .line 1600
    .line 1601
    cmpl-float v5, v3, v18

    .line 1602
    .line 1603
    if-lez v5, :cond_46

    .line 1604
    .line 1605
    move/from16 v23, v3

    .line 1606
    .line 1607
    :cond_46
    const/16 v26, -0x1

    .line 1608
    .line 1609
    aput v26, v32, v21

    .line 1610
    .line 1611
    aput v26, v32, v22

    .line 1612
    .line 1613
    const/16 v20, 0x1

    .line 1614
    .line 1615
    aput v26, v32, v20

    .line 1616
    .line 1617
    const/4 v5, 0x0

    .line 1618
    aput v26, v32, v5

    .line 1619
    .line 1620
    aput v26, v24, v21

    .line 1621
    .line 1622
    aput v26, v24, v22

    .line 1623
    .line 1624
    aput v26, v24, v20

    .line 1625
    .line 1626
    aput v26, v24, v5

    .line 1627
    .line 1628
    iput v5, v0, Ljf;->e:I

    .line 1629
    .line 1630
    const/4 v3, 0x0

    .line 1631
    const/4 v5, -0x1

    .line 1632
    :goto_26
    if-ge v3, v6, :cond_54

    .line 1633
    .line 1634
    invoke-virtual {v0, v3}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 1635
    .line 1636
    .line 1637
    move-result-object v11

    .line 1638
    if-eqz v11, :cond_53

    .line 1639
    .line 1640
    invoke-virtual {v11}, Landroid/view/View;->getVisibility()I

    .line 1641
    .line 1642
    .line 1643
    move-result v13

    .line 1644
    const/16 v15, 0x8

    .line 1645
    .line 1646
    const/high16 v17, -0x1000000

    .line 1647
    .line 1648
    if-eq v13, v15, :cond_53

    .line 1649
    .line 1650
    invoke-virtual {v11}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1651
    .line 1652
    .line 1653
    move-result-object v13

    .line 1654
    check-cast v13, Lje;

    .line 1655
    .line 1656
    iget v15, v13, Lje;->weight:F

    .line 1657
    .line 1658
    cmpl-float v19, v15, v18

    .line 1659
    .line 1660
    if-lez v19, :cond_4b

    .line 1661
    .line 1662
    int-to-float v2, v14

    .line 1663
    mul-float/2addr v2, v15

    .line 1664
    div-float v2, v2, v23

    .line 1665
    .line 1666
    sub-float v23, v23, v15

    .line 1667
    .line 1668
    float-to-int v2, v2

    .line 1669
    sub-int/2addr v14, v2

    .line 1670
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 1671
    .line 1672
    .line 1673
    move-result v15

    .line 1674
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 1675
    .line 1676
    .line 1677
    move-result v19

    .line 1678
    add-int v15, v15, v19

    .line 1679
    .line 1680
    move/from16 v19, v2

    .line 1681
    .line 1682
    iget v2, v13, Lje;->topMargin:I

    .line 1683
    .line 1684
    add-int/2addr v15, v2

    .line 1685
    iget v2, v13, Lje;->bottomMargin:I

    .line 1686
    .line 1687
    add-int/2addr v15, v2

    .line 1688
    iget v2, v13, Lje;->height:I

    .line 1689
    .line 1690
    invoke-static {v4, v15, v2}, Ljf;->getChildMeasureSpec(III)I

    .line 1691
    .line 1692
    .line 1693
    move-result v2

    .line 1694
    iget v15, v13, Lje;->width:I

    .line 1695
    .line 1696
    if-nez v15, :cond_48

    .line 1697
    .line 1698
    const/high16 v15, 0x40000000    # 2.0f

    .line 1699
    .line 1700
    move/from16 v28, v3

    .line 1701
    .line 1702
    if-ne v7, v15, :cond_49

    .line 1703
    .line 1704
    if-lez v19, :cond_47

    .line 1705
    .line 1706
    move/from16 v3, v19

    .line 1707
    .line 1708
    goto :goto_27

    .line 1709
    :cond_47
    const/4 v3, 0x0

    .line 1710
    :goto_27
    invoke-static {v3, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 1711
    .line 1712
    .line 1713
    move-result v3

    .line 1714
    invoke-virtual {v11, v3, v2}, Landroid/view/View;->measure(II)V

    .line 1715
    .line 1716
    .line 1717
    goto :goto_28

    .line 1718
    :cond_48
    const/high16 v15, 0x40000000    # 2.0f

    .line 1719
    .line 1720
    move/from16 v28, v3

    .line 1721
    .line 1722
    :cond_49
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredWidth()I

    .line 1723
    .line 1724
    .line 1725
    move-result v3

    .line 1726
    add-int v3, v3, v19

    .line 1727
    .line 1728
    if-gez v3, :cond_4a

    .line 1729
    .line 1730
    const/4 v3, 0x0

    .line 1731
    :cond_4a
    invoke-static {v3, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 1732
    .line 1733
    .line 1734
    move-result v3

    .line 1735
    invoke-virtual {v11, v3, v2}, Landroid/view/View;->measure(II)V

    .line 1736
    .line 1737
    .line 1738
    :goto_28
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredState()I

    .line 1739
    .line 1740
    .line 1741
    move-result v2

    .line 1742
    and-int v2, v2, v17

    .line 1743
    .line 1744
    invoke-static {v12, v2}, Landroid/view/View;->combineMeasuredStates(II)I

    .line 1745
    .line 1746
    .line 1747
    move-result v12

    .line 1748
    goto :goto_29

    .line 1749
    :cond_4b
    move/from16 v28, v3

    .line 1750
    .line 1751
    const/high16 v15, 0x40000000    # 2.0f

    .line 1752
    .line 1753
    :goto_29
    iget v2, v0, Ljf;->e:I

    .line 1754
    .line 1755
    if-ne v1, v15, :cond_4c

    .line 1756
    .line 1757
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredWidth()I

    .line 1758
    .line 1759
    .line 1760
    move-result v3

    .line 1761
    iget v15, v13, Lje;->leftMargin:I

    .line 1762
    .line 1763
    add-int/2addr v3, v15

    .line 1764
    iget v15, v13, Lje;->rightMargin:I

    .line 1765
    .line 1766
    add-int/2addr v3, v15

    .line 1767
    add-int/2addr v2, v3

    .line 1768
    iput v2, v0, Ljf;->e:I

    .line 1769
    .line 1770
    goto :goto_2a

    .line 1771
    :cond_4c
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredWidth()I

    .line 1772
    .line 1773
    .line 1774
    move-result v3

    .line 1775
    add-int/2addr v3, v2

    .line 1776
    iget v15, v13, Lje;->leftMargin:I

    .line 1777
    .line 1778
    add-int/2addr v3, v15

    .line 1779
    iget v15, v13, Lje;->rightMargin:I

    .line 1780
    .line 1781
    add-int/2addr v3, v15

    .line 1782
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 1783
    .line 1784
    .line 1785
    move-result v2

    .line 1786
    iput v2, v0, Ljf;->e:I

    .line 1787
    .line 1788
    :goto_2a
    const/high16 v3, 0x40000000    # 2.0f

    .line 1789
    .line 1790
    if-eq v8, v3, :cond_4d

    .line 1791
    .line 1792
    iget v2, v13, Lje;->height:I

    .line 1793
    .line 1794
    const/4 v3, -0x1

    .line 1795
    if-ne v2, v3, :cond_4d

    .line 1796
    .line 1797
    const/4 v2, 0x1

    .line 1798
    goto :goto_2b

    .line 1799
    :cond_4d
    const/4 v2, 0x0

    .line 1800
    :goto_2b
    iget v3, v13, Lje;->topMargin:I

    .line 1801
    .line 1802
    iget v15, v13, Lje;->bottomMargin:I

    .line 1803
    .line 1804
    add-int/2addr v3, v15

    .line 1805
    invoke-virtual {v11}, Landroid/view/View;->getMeasuredHeight()I

    .line 1806
    .line 1807
    .line 1808
    move-result v15

    .line 1809
    add-int/2addr v15, v3

    .line 1810
    invoke-static {v5, v15}, Ljava/lang/Math;->max(II)I

    .line 1811
    .line 1812
    .line 1813
    move-result v5

    .line 1814
    move/from16 v19, v1

    .line 1815
    .line 1816
    const/4 v1, 0x1

    .line 1817
    if-eq v1, v2, :cond_4e

    .line 1818
    .line 1819
    move v3, v15

    .line 1820
    :cond_4e
    invoke-static {v10, v3}, Ljava/lang/Math;->max(II)I

    .line 1821
    .line 1822
    .line 1823
    move-result v1

    .line 1824
    if-eqz v16, :cond_4f

    .line 1825
    .line 1826
    iget v2, v13, Lje;->height:I

    .line 1827
    .line 1828
    const/4 v3, -0x1

    .line 1829
    if-ne v2, v3, :cond_50

    .line 1830
    .line 1831
    const/4 v2, 0x1

    .line 1832
    goto :goto_2c

    .line 1833
    :cond_4f
    const/4 v3, -0x1

    .line 1834
    :cond_50
    const/4 v2, 0x0

    .line 1835
    :goto_2c
    if-eqz v25, :cond_52

    .line 1836
    .line 1837
    invoke-virtual {v11}, Landroid/view/View;->getBaseline()I

    .line 1838
    .line 1839
    .line 1840
    move-result v10

    .line 1841
    if-eq v10, v3, :cond_52

    .line 1842
    .line 1843
    iget v3, v13, Lje;->gravity:I

    .line 1844
    .line 1845
    if-gez v3, :cond_51

    .line 1846
    .line 1847
    iget v3, v0, Ljf;->f:I

    .line 1848
    .line 1849
    goto :goto_2d

    .line 1850
    :cond_51
    iget v3, v13, Lje;->gravity:I

    .line 1851
    .line 1852
    :goto_2d
    and-int/lit8 v3, v3, 0x70

    .line 1853
    .line 1854
    shr-int/lit8 v3, v3, 0x5

    .line 1855
    .line 1856
    aget v11, v32, v3

    .line 1857
    .line 1858
    invoke-static {v11, v10}, Ljava/lang/Math;->max(II)I

    .line 1859
    .line 1860
    .line 1861
    move-result v11

    .line 1862
    aput v11, v32, v3

    .line 1863
    .line 1864
    aget v11, v24, v3

    .line 1865
    .line 1866
    sub-int/2addr v15, v10

    .line 1867
    invoke-static {v11, v15}, Ljava/lang/Math;->max(II)I

    .line 1868
    .line 1869
    .line 1870
    move-result v10

    .line 1871
    aput v10, v24, v3

    .line 1872
    .line 1873
    :cond_52
    move v10, v1

    .line 1874
    move/from16 v16, v2

    .line 1875
    .line 1876
    goto :goto_2e

    .line 1877
    :cond_53
    move/from16 v19, v1

    .line 1878
    .line 1879
    move/from16 v28, v3

    .line 1880
    .line 1881
    :goto_2e
    add-int/lit8 v3, v28, 0x1

    .line 1882
    .line 1883
    move/from16 v1, v19

    .line 1884
    .line 1885
    goto/16 :goto_26

    .line 1886
    .line 1887
    :cond_54
    const/high16 v17, -0x1000000

    .line 1888
    .line 1889
    iget v1, v0, Ljf;->e:I

    .line 1890
    .line 1891
    invoke-virtual {v0}, Ljf;->getPaddingLeft()I

    .line 1892
    .line 1893
    .line 1894
    move-result v2

    .line 1895
    invoke-virtual {v0}, Ljf;->getPaddingRight()I

    .line 1896
    .line 1897
    .line 1898
    move-result v3

    .line 1899
    add-int/2addr v2, v3

    .line 1900
    add-int/2addr v1, v2

    .line 1901
    iput v1, v0, Ljf;->e:I

    .line 1902
    .line 1903
    const/16 v20, 0x1

    .line 1904
    .line 1905
    aget v1, v32, v20

    .line 1906
    .line 1907
    const/4 v3, -0x1

    .line 1908
    if-ne v1, v3, :cond_56

    .line 1909
    .line 1910
    const/16 v27, 0x0

    .line 1911
    .line 1912
    aget v1, v32, v27

    .line 1913
    .line 1914
    if-ne v1, v3, :cond_55

    .line 1915
    .line 1916
    aget v1, v32, v22

    .line 1917
    .line 1918
    if-ne v1, v3, :cond_55

    .line 1919
    .line 1920
    aget v1, v32, v21

    .line 1921
    .line 1922
    if-ne v1, v3, :cond_55

    .line 1923
    .line 1924
    move v3, v5

    .line 1925
    move v1, v10

    .line 1926
    :goto_2f
    const/16 v27, 0x0

    .line 1927
    .line 1928
    goto :goto_30

    .line 1929
    :cond_55
    const/4 v1, -0x1

    .line 1930
    :cond_56
    aget v2, v32, v21

    .line 1931
    .line 1932
    const/16 v27, 0x0

    .line 1933
    .line 1934
    aget v3, v32, v27

    .line 1935
    .line 1936
    aget v7, v32, v22

    .line 1937
    .line 1938
    invoke-static {v1, v7}, Ljava/lang/Math;->max(II)I

    .line 1939
    .line 1940
    .line 1941
    move-result v1

    .line 1942
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 1943
    .line 1944
    .line 1945
    move-result v1

    .line 1946
    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    .line 1947
    .line 1948
    .line 1949
    move-result v1

    .line 1950
    aget v2, v24, v21

    .line 1951
    .line 1952
    aget v3, v24, v27

    .line 1953
    .line 1954
    const/16 v20, 0x1

    .line 1955
    .line 1956
    aget v7, v24, v20

    .line 1957
    .line 1958
    aget v11, v24, v22

    .line 1959
    .line 1960
    invoke-static {v7, v11}, Ljava/lang/Math;->max(II)I

    .line 1961
    .line 1962
    .line 1963
    move-result v7

    .line 1964
    invoke-static {v3, v7}, Ljava/lang/Math;->max(II)I

    .line 1965
    .line 1966
    .line 1967
    move-result v3

    .line 1968
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 1969
    .line 1970
    .line 1971
    move-result v2

    .line 1972
    add-int/2addr v1, v2

    .line 1973
    invoke-static {v5, v1}, Ljava/lang/Math;->max(II)I

    .line 1974
    .line 1975
    .line 1976
    move-result v3

    .line 1977
    move v1, v10

    .line 1978
    :goto_30
    if-nez v16, :cond_57

    .line 1979
    .line 1980
    const/high16 v14, 0x40000000    # 2.0f

    .line 1981
    .line 1982
    if-ne v8, v14, :cond_58

    .line 1983
    .line 1984
    :cond_57
    move v1, v3

    .line 1985
    :cond_58
    invoke-virtual {v0}, Ljf;->getPaddingTop()I

    .line 1986
    .line 1987
    .line 1988
    move-result v2

    .line 1989
    invoke-virtual {v0}, Ljf;->getPaddingBottom()I

    .line 1990
    .line 1991
    .line 1992
    move-result v3

    .line 1993
    add-int/2addr v2, v3

    .line 1994
    invoke-virtual {v0}, Ljf;->getSuggestedMinimumHeight()I

    .line 1995
    .line 1996
    .line 1997
    move-result v3

    .line 1998
    add-int/2addr v1, v2

    .line 1999
    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    .line 2000
    .line 2001
    .line 2002
    move-result v1

    .line 2003
    and-int v15, v12, v17

    .line 2004
    .line 2005
    or-int/2addr v9, v15

    .line 2006
    shl-int/lit8 v12, v12, 0x10

    .line 2007
    .line 2008
    invoke-static {v1, v4, v12}, Landroid/view/View;->resolveSizeAndState(III)I

    .line 2009
    .line 2010
    .line 2011
    move-result v1

    .line 2012
    invoke-virtual {v0, v9, v1}, Ljf;->setMeasuredDimension(II)V

    .line 2013
    .line 2014
    .line 2015
    if-eqz v30, :cond_5a

    .line 2016
    .line 2017
    invoke-virtual {v0}, Ljf;->getMeasuredHeight()I

    .line 2018
    .line 2019
    .line 2020
    move-result v1

    .line 2021
    const/high16 v14, 0x40000000    # 2.0f

    .line 2022
    .line 2023
    invoke-static {v1, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 2024
    .line 2025
    .line 2026
    move-result v4

    .line 2027
    move/from16 v13, v27

    .line 2028
    .line 2029
    :goto_31
    if-ge v13, v6, :cond_5a

    .line 2030
    .line 2031
    invoke-virtual {v0, v13}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 2032
    .line 2033
    .line 2034
    move-result-object v1

    .line 2035
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 2036
    .line 2037
    .line 2038
    move-result v2

    .line 2039
    const/16 v9, 0x8

    .line 2040
    .line 2041
    if-eq v2, v9, :cond_59

    .line 2042
    .line 2043
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2044
    .line 2045
    .line 2046
    move-result-object v2

    .line 2047
    move-object v7, v2

    .line 2048
    check-cast v7, Lje;

    .line 2049
    .line 2050
    iget v2, v7, Lje;->height:I

    .line 2051
    .line 2052
    const/4 v11, -0x1

    .line 2053
    if-ne v2, v11, :cond_59

    .line 2054
    .line 2055
    iget v8, v7, Lje;->width:I

    .line 2056
    .line 2057
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredWidth()I

    .line 2058
    .line 2059
    .line 2060
    move-result v2

    .line 2061
    iput v2, v7, Lje;->width:I

    .line 2062
    .line 2063
    const/4 v3, 0x0

    .line 2064
    const/4 v5, 0x0

    .line 2065
    move/from16 v2, p1

    .line 2066
    .line 2067
    invoke-virtual/range {v0 .. v5}, Ljf;->measureChildWithMargins(Landroid/view/View;IIII)V

    .line 2068
    .line 2069
    .line 2070
    iput v8, v7, Lje;->width:I

    .line 2071
    .line 2072
    :cond_59
    add-int/lit8 v13, v13, 0x1

    .line 2073
    .line 2074
    move-object/from16 v0, p0

    .line 2075
    .line 2076
    goto :goto_31

    .line 2077
    :cond_5a
    return-void
.end method

.method final p(Landroid/graphics/Canvas;I)V
    .locals 4

    .line 1
    iget-object v0, p0, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljf;->getPaddingLeft()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget v2, p0, Ljf;->o:I

    .line 8
    .line 9
    add-int/2addr v1, v2

    .line 10
    invoke-virtual {p0}, Ljf;->getWidth()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    invoke-virtual {p0}, Ljf;->getPaddingRight()I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    sub-int/2addr v2, v3

    .line 19
    iget v3, p0, Ljf;->o:I

    .line 20
    .line 21
    sub-int/2addr v2, v3

    .line 22
    iget v3, p0, Ljf;->m:I

    .line 23
    .line 24
    add-int/2addr v3, p2

    .line 25
    invoke-virtual {v0, v1, p2, v2, v3}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method final q(Landroid/graphics/Canvas;I)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljf;->getPaddingTop()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget v2, p0, Ljf;->o:I

    .line 8
    .line 9
    add-int/2addr v1, v2

    .line 10
    iget v2, p0, Ljf;->h:I

    .line 11
    .line 12
    add-int/2addr v2, p2

    .line 13
    invoke-virtual {p0}, Ljf;->getHeight()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    invoke-virtual {p0}, Ljf;->getPaddingBottom()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    sub-int/2addr v3, v4

    .line 22
    iget v4, p0, Ljf;->o:I

    .line 23
    .line 24
    sub-int/2addr v3, v4

    .line 25
    invoke-virtual {v0, p2, v1, v2, v3}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Ljf;->g:Landroid/graphics/drawable/Drawable;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final r(I)V
    .locals 1

    .line 1
    iget v0, p0, Ljf;->d:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Ljf;->d:I

    .line 6
    .line 7
    invoke-virtual {p0}, Ljf;->requestLayout()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method protected final s(I)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    iget p0, p0, Ljf;->n:I

    .line 6
    .line 7
    and-int/2addr p0, v1

    .line 8
    if-eqz p0, :cond_3

    .line 9
    .line 10
    goto :goto_1

    .line 11
    :cond_0
    invoke-virtual {p0}, Ljf;->getChildCount()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iget v3, p0, Ljf;->n:I

    .line 16
    .line 17
    if-ne p1, v2, :cond_1

    .line 18
    .line 19
    and-int/lit8 v3, v3, 0x4

    .line 20
    .line 21
    if-eqz v3, :cond_3

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    and-int/lit8 v3, v3, 0x2

    .line 25
    .line 26
    if-eqz v3, :cond_3

    .line 27
    .line 28
    goto :goto_2

    .line 29
    :goto_0
    if-ltz p1, :cond_3

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Ljf;->getChildAt(I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    const/16 v3, 0x8

    .line 40
    .line 41
    if-eq v2, v3, :cond_2

    .line 42
    .line 43
    :goto_1
    move v0, v1

    .line 44
    goto :goto_3

    .line 45
    :cond_2
    :goto_2
    add-int/lit8 p1, p1, -0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_3
    :goto_3
    return v0
.end method

.method public final shouldDelayChildPressedState()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ljf;->a:Z

    .line 3
    .line 4
    return-void
.end method
