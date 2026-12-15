.class public final Lnao;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final n:Lj$/time/Duration;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/Runnable;

.field public c:Landroid/view/View;

.field public d:Ljava/lang/Runnable;

.field public e:Ljava/lang/Runnable;

.field public f:Ljava/lang/Runnable;

.field public g:Lbwe;

.field public h:Lbwe;

.field public i:Lnas;

.field public j:Lnan;

.field public k:Z

.field public l:Z

.field public m:Z

.field private final o:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0xa

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnao;->n:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnao;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lnao;->b:Ljava/lang/Runnable;

    .line 7
    .line 8
    iput-object p3, p0, Lnao;->o:Ljava/lang/Runnable;

    .line 9
    .line 10
    return-void
.end method

.method public static b(Landroid/view/View;Z)V
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    const v0, 0x7f0b05e9

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->setSelected(Z)V

    .line 17
    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    sget-object p1, Landroid/text/TextUtils$TruncateAt;->MARQUEE:Landroid/text/TextUtils$TruncateAt;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p1, 0x0

    .line 25
    :goto_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public static h(Landroid/view/View;F)V
    .locals 1

    .line 1
    const v0, 0x7f0b05e9

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;

    .line 13
    .line 14
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->a:F

    .line 15
    .line 16
    cmpl-float v0, v0, p1

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->a:F

    .line 21
    .line 22
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarExpandLabelView;->requestLayout()V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public static i(Landroid/view/View;I)V
    .locals 2

    .line 1
    const v0, 0x7f0b03c6

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 17
    .line 18
    if-eq v1, p1, :cond_0

    .line 19
    .line 20
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lnao;->i:Lnas;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v1, v0, Lnas;->b:Landroid/animation/Animator;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1}, Landroid/animation/Animator;->cancel()V

    .line 11
    .line 12
    .line 13
    iput-object v2, v0, Lnas;->b:Landroid/animation/Animator;

    .line 14
    .line 15
    :cond_0
    iget-object v1, v0, Lnas;->c:Lbwe;

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {v1}, Lbvz;->d()V

    .line 20
    .line 21
    .line 22
    iput-object v2, v0, Lnas;->c:Lbwe;

    .line 23
    .line 24
    :cond_1
    iget-object v1, v0, Lnas;->d:Lbwe;

    .line 25
    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    invoke-virtual {v1}, Lbvz;->d()V

    .line 29
    .line 30
    .line 31
    iput-object v2, v0, Lnas;->d:Lbwe;

    .line 32
    .line 33
    :cond_2
    const/4 v1, 0x0

    .line 34
    invoke-virtual {v0, v1}, Lnas;->d(I)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 38
    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    iget-object v1, p0, Lnao;->i:Lnas;

    .line 42
    .line 43
    invoke-virtual {v1, v0}, Lnas;->c(Landroid/view/View;)V

    .line 44
    .line 45
    .line 46
    :cond_3
    iput-object v2, p0, Lnao;->i:Lnas;

    .line 47
    .line 48
    :cond_4
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lnao;->l:Z

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lnao;->m:Z

    .line 6
    .line 7
    iget-object p0, p0, Lnao;->o:Ljava/lang/Runnable;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final d(Z)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnao;->g:Lbwe;

    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    invoke-virtual {p0, v0}, Lnao;->g(I)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lnao;->c:Landroid/view/View;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-static {v0, v1}, Lnao;->b(Landroid/view/View;Z)V

    .line 12
    .line 13
    .line 14
    if-nez p1, :cond_3

    .line 15
    .line 16
    iget-object p1, p0, Lnao;->i:Lnas;

    .line 17
    .line 18
    if-eqz p1, :cond_2

    .line 19
    .line 20
    new-instance v0, Lacjv;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p1, Lnas;->b:Landroid/animation/Animator;

    .line 26
    .line 27
    if-eqz p0, :cond_0

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/animation/Animator;->isStarted()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-nez p0, :cond_4

    .line 34
    .line 35
    :cond_0
    iget-object p0, p1, Lnas;->c:Lbwe;

    .line 36
    .line 37
    if-eqz p0, :cond_1

    .line 38
    .line 39
    iget-boolean p0, p0, Lbvz;->q:Z

    .line 40
    .line 41
    if-nez p0, :cond_4

    .line 42
    .line 43
    :cond_1
    const/4 p0, 0x2

    .line 44
    new-array v2, p0, [F

    .line 45
    .line 46
    fill-array-data v2, :array_0

    .line 47
    .line 48
    .line 49
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    new-instance v3, Lhth;

    .line 54
    .line 55
    const/16 v4, 0x12

    .line 56
    .line 57
    invoke-direct {v3, p1, v4}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v3}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 61
    .line 62
    .line 63
    new-instance v3, Lnar;

    .line 64
    .line 65
    invoke-direct {v3, p1}, Lnar;-><init>(Lnas;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2, v3}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 69
    .line 70
    .line 71
    const-wide/16 v3, 0x640

    .line 72
    .line 73
    invoke-virtual {v2, v3, v4}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 74
    .line 75
    .line 76
    new-instance v3, Landroid/view/animation/LinearInterpolator;

    .line 77
    .line 78
    invoke-direct {v3}, Landroid/view/animation/LinearInterpolator;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2, v3}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 82
    .line 83
    .line 84
    const/16 v3, 0xff

    .line 85
    .line 86
    const/4 v4, 0x0

    .line 87
    filled-new-array {v3, v4}, [I

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    invoke-static {v3}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    const-wide/16 v5, 0x384

    .line 96
    .line 97
    invoke-virtual {v3, v5, v6}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 98
    .line 99
    .line 100
    new-instance v5, Lggm;

    .line 101
    .line 102
    const/4 v6, 0x6

    .line 103
    invoke-direct {v5, p1, v3, v6}, Lggm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v3, v5}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->getDuration()J

    .line 110
    .line 111
    .line 112
    move-result-wide v5

    .line 113
    const-wide/16 v7, -0x258

    .line 114
    .line 115
    add-long/2addr v5, v7

    .line 116
    invoke-virtual {v3, v5, v6}, Landroid/animation/ValueAnimator;->setStartDelay(J)V

    .line 117
    .line 118
    .line 119
    new-instance v5, Landroid/animation/AnimatorSet;

    .line 120
    .line 121
    invoke-direct {v5}, Landroid/animation/AnimatorSet;-><init>()V

    .line 122
    .line 123
    .line 124
    new-array p0, p0, [Landroid/animation/Animator;

    .line 125
    .line 126
    aput-object v2, p0, v4

    .line 127
    .line 128
    aput-object v3, p0, v1

    .line 129
    .line 130
    invoke-virtual {v5, p0}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 131
    .line 132
    .line 133
    new-instance p0, Lnaq;

    .line 134
    .line 135
    invoke-direct {p0, p1, v0}, Lnaq;-><init>(Lnas;Lacjv;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v5, p0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 139
    .line 140
    .line 141
    iput-object v5, p1, Lnas;->b:Landroid/animation/Animator;

    .line 142
    .line 143
    iget-object p0, p1, Lnas;->b:Landroid/animation/Animator;

    .line 144
    .line 145
    invoke-virtual {p0}, Landroid/animation/Animator;->start()V

    .line 146
    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_2
    invoke-virtual {p0}, Lnao;->l()V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_3
    invoke-virtual {p0}, Lnao;->a()V

    .line 154
    .line 155
    .line 156
    invoke-virtual {p0}, Lnao;->c()V

    .line 157
    .line 158
    .line 159
    :cond_4
    :goto_0
    return-void

    .line 160
    nop

    .line 161
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public final e(Landroid/view/View;)V
    .locals 2

    .line 1
    const/high16 v0, -0x40800000    # -1.0f

    .line 2
    .line 3
    invoke-static {p1, v0}, Lnao;->h(Landroid/view/View;F)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const v1, 0x7f070055

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-static {p1, v0}, Lnao;->i(Landroid/view/View;I)V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    invoke-static {p1, v0}, Lnao;->b(Landroid/view/View;Z)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lnao;->i:Lnas;

    .line 29
    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Lnas;->c(Landroid/view/View;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final f(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnao;->j:Lnan;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lnao;->c:Landroid/view/View;

    .line 6
    .line 7
    iput p1, v0, Lnan;->e:I

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lnao;->i(Landroid/view/View;I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final g(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnao;->j:Lnan;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lnao;->c:Landroid/view/View;

    .line 6
    .line 7
    if-ltz p1, :cond_0

    .line 8
    .line 9
    iget v1, v0, Lnan;->c:I

    .line 10
    .line 11
    int-to-float p1, p1

    .line 12
    int-to-float v1, v1

    .line 13
    div-float/2addr p1, v1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/high16 p1, -0x40800000    # -1.0f

    .line 16
    .line 17
    :goto_0
    iput p1, v0, Lnan;->d:F

    .line 18
    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    invoke-static {p0, p1}, Lnao;->h(Landroid/view/View;F)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final j(II)V
    .locals 3

    .line 1
    if-eq p1, p2, :cond_0

    .line 2
    .line 3
    new-instance v0, Lbwe;

    .line 4
    .line 5
    new-instance v1, Lbwc;

    .line 6
    .line 7
    invoke-direct {v1}, Lbwc;-><init>()V

    .line 8
    .line 9
    .line 10
    int-to-float v2, p2

    .line 11
    invoke-direct {v0, v1, v2}, Lbwe;-><init>(Lbwc;F)V

    .line 12
    .line 13
    .line 14
    int-to-float p1, p1

    .line 15
    invoke-virtual {v0, p1}, Lbvz;->o(F)V

    .line 16
    .line 17
    .line 18
    iget-object p1, v0, Lbwe;->t:Lbwf;

    .line 19
    .line 20
    const/high16 v1, 0x43be0000    # 380.0f

    .line 21
    .line 22
    invoke-virtual {p1, v1}, Lbwf;->e(F)V

    .line 23
    .line 24
    .line 25
    const v1, 0x3f4ccccd    # 0.8f

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1, v1}, Lbwf;->c(F)V

    .line 29
    .line 30
    .line 31
    new-instance p1, Lnal;

    .line 32
    .line 33
    const/4 v1, 0x2

    .line 34
    invoke-direct {p1, p0, v1}, Lnal;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, p1}, Lbvz;->m(Lbvx;)V

    .line 38
    .line 39
    .line 40
    new-instance p1, Lnam;

    .line 41
    .line 42
    invoke-direct {p1, p0, p2}, Lnam;-><init>(Lnao;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v0, p1}, Lbvz;->l(Lbvw;)V

    .line 46
    .line 47
    .line 48
    iput-object v0, p0, Lnao;->h:Lbwe;

    .line 49
    .line 50
    invoke-virtual {v0}, Lbvz;->j()V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method public final k(IIZ)V
    .locals 2

    .line 1
    new-instance v0, Lbwe;

    .line 2
    .line 3
    new-instance v1, Lbwc;

    .line 4
    .line 5
    invoke-direct {v1}, Lbwc;-><init>()V

    .line 6
    .line 7
    .line 8
    int-to-float p2, p2

    .line 9
    invoke-direct {v0, v1, p2}, Lbwe;-><init>(Lbwc;F)V

    .line 10
    .line 11
    .line 12
    int-to-float p1, p1

    .line 13
    invoke-virtual {v0, p1}, Lbvz;->o(F)V

    .line 14
    .line 15
    .line 16
    iget-object p1, v0, Lbwe;->t:Lbwf;

    .line 17
    .line 18
    const/high16 p2, 0x43be0000    # 380.0f

    .line 19
    .line 20
    invoke-virtual {p1, p2}, Lbwf;->e(F)V

    .line 21
    .line 22
    .line 23
    const p2, 0x3f4ccccd    # 0.8f

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, p2}, Lbwf;->c(F)V

    .line 27
    .line 28
    .line 29
    new-instance p1, Lnal;

    .line 30
    .line 31
    const/4 p2, 0x0

    .line 32
    invoke-direct {p1, p0, p2}, Lnal;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, p1}, Lbvz;->m(Lbvx;)V

    .line 36
    .line 37
    .line 38
    new-instance p1, Lnmp;

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    invoke-direct {p1, p0, p3, v1}, Lnmp;-><init>(Lnao;ZI)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, p1}, Lbvz;->l(Lbvw;)V

    .line 45
    .line 46
    .line 47
    iput-object v0, p0, Lnao;->g:Lbwe;

    .line 48
    .line 49
    iget-object p0, p0, Lnao;->c:Landroid/view/View;

    .line 50
    .line 51
    invoke-static {p0, p2}, Lnao;->b(Landroid/view/View;Z)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0}, Lbvz;->j()V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    new-instance v0, Lmvn;

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iput-object v0, p0, Lnao;->f:Ljava/lang/Runnable;

    .line 9
    .line 10
    sget-object p0, Lnao;->n:Lj$/time/Duration;

    .line 11
    .line 12
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 13
    .line 14
    .line 15
    move-result-wide v1

    .line 16
    invoke-static {v0, v1, v2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
