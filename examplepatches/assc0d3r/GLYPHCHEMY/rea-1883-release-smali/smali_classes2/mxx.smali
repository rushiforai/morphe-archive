.class public final Lmxx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lqxf;

.field public final c:Ljava/lang/Runnable;

.field public final d:Ljava/lang/Runnable;

.field public e:Landroid/view/View;

.field public f:Landroid/animation/Animator;

.field public g:Landroid/view/View$OnLayoutChangeListener;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqxf;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmxx;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lmxx;->b:Lqxf;

    .line 7
    .line 8
    iput-object p3, p0, Lmxx;->c:Ljava/lang/Runnable;

    .line 9
    .line 10
    iput-object p4, p0, Lmxx;->d:Ljava/lang/Runnable;

    .line 11
    .line 12
    return-void
.end method

.method public static d(Landroid/view/View;Landroid/view/View;Landroid/view/View;)Z
    .locals 6

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p2, p1, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p2}, Landroid/view/View;->getScaleY()F

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    const/4 v1, 0x0

    .line 14
    cmpl-float v1, p1, v1

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    if-lez v1, :cond_0

    .line 18
    .line 19
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 20
    .line 21
    int-to-float v0, v0

    .line 22
    div-float/2addr v0, p1

    .line 23
    float-to-int p1, v0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move p1, v2

    .line 26
    :goto_0
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 37
    .line 38
    if-ne v1, p2, :cond_1

    .line 39
    .line 40
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 41
    .line 42
    if-eq v1, p1, :cond_6

    .line 43
    .line 44
    :cond_1
    if-nez v0, :cond_2

    .line 45
    .line 46
    new-instance v0, Landroid/view/ViewGroup$LayoutParams;

    .line 47
    .line 48
    invoke-direct {v0, p2, p1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_2
    iput p2, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 53
    .line 54
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 55
    .line 56
    :goto_1
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 57
    .line 58
    .line 59
    const v0, 0x7f0b0081

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationFooter;

    .line 67
    .line 68
    const v1, 0x7f0b0082

    .line 69
    .line 70
    .line 71
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationIllustration;

    .line 76
    .line 77
    if-eqz v0, :cond_5

    .line 78
    .line 79
    if-eqz v1, :cond_5

    .line 80
    .line 81
    const/high16 v3, 0x40000000    # 2.0f

    .line 82
    .line 83
    invoke-static {p2, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 84
    .line 85
    .line 86
    move-result p2

    .line 87
    invoke-static {p1, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    invoke-virtual {p0, p2, v3}, Landroid/view/View;->measure(II)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    const v3, 0x7f070053

    .line 99
    .line 100
    .line 101
    invoke-virtual {p2, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 102
    .line 103
    .line 104
    move-result p2

    .line 105
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationIllustration;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    check-cast v3, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 110
    .line 111
    if-lez p2, :cond_3

    .line 112
    .line 113
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationIllustration;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    instance-of v5, v4, Lden;

    .line 118
    .line 119
    if-eqz v5, :cond_3

    .line 120
    .line 121
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationIllustration;->getMeasuredWidth()I

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    invoke-virtual {v4}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    if-lez v1, :cond_3

    .line 130
    .line 131
    if-lez v4, :cond_3

    .line 132
    .line 133
    if-ge v1, v4, :cond_3

    .line 134
    .line 135
    int-to-float p2, p2

    .line 136
    int-to-float v1, v1

    .line 137
    int-to-float v4, v4

    .line 138
    div-float/2addr v1, v4

    .line 139
    mul-float/2addr v1, p2

    .line 140
    float-to-int p2, v1

    .line 141
    :cond_3
    sub-int/2addr p1, p2

    .line 142
    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    .line 143
    .line 144
    .line 145
    move-result p0

    .line 146
    sub-int/2addr p1, p0

    .line 147
    if-eqz v3, :cond_4

    .line 148
    .line 149
    iget v2, v3, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 150
    .line 151
    :cond_4
    sub-int/2addr p1, v2

    .line 152
    iput p1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationFooter;->c:I

    .line 153
    .line 154
    if-gtz p1, :cond_5

    .line 155
    .line 156
    iget-object p0, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationFooter;->a:Landroid/widget/TextView;

    .line 157
    .line 158
    if-eqz p0, :cond_5

    .line 159
    .line 160
    iget p1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationFooter;->b:I

    .line 161
    .line 162
    if-lez p1, :cond_5

    .line 163
    .line 164
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsEditModeEducationFooter;->a(Landroid/widget/TextView;I)V

    .line 165
    .line 166
    .line 167
    :cond_5
    const/4 v2, 0x1

    .line 168
    :cond_6
    return v2
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lmxx;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lmxx;->b:Lqxf;

    .line 9
    .line 10
    iget-object v2, p0, Lmxx;->e:Landroid/view/View;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-interface {v0, v2, v1, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iput-object v1, p0, Lmxx;->e:Landroid/view/View;

    .line 17
    .line 18
    return-void
.end method

.method public final b(Landroid/view/View;Landroid/view/View;Landroid/view/View;)V
    .locals 7

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p3}, Lqye;->e(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Lqye;->O()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Lqye;->R()V

    .line 15
    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    invoke-virtual {v0, v1}, Lqye;->B(Z)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lqye;->f(Z)V

    .line 22
    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {v0, v1}, Lqye;->K(I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lqye;->L(I)V

    .line 29
    .line 30
    .line 31
    new-instance v1, Lnad;

    .line 32
    .line 33
    const/4 v6, 0x1

    .line 34
    move-object v2, p0

    .line 35
    move-object v3, p1

    .line 36
    move-object v4, p2

    .line 37
    move-object v5, p3

    .line 38
    invoke-direct/range {v1 .. v6}, Lnad;-><init>(Lmxx;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)V

    .line 39
    .line 40
    .line 41
    iput-object v1, v0, Lqye;->d:Lqxc;

    .line 42
    .line 43
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    iget-object p1, v2, Lmxx;->b:Lqxf;

    .line 48
    .line 49
    invoke-interface {p1, p0}, Lqxf;->v(Lqyi;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final c()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lmxx;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lmxx;->b:Lqxf;

    .line 6
    .line 7
    invoke-interface {p0, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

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
