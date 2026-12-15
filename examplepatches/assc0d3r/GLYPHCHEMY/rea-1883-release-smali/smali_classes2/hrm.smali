.class public final Lhrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/Animator$AnimatorListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcmg;Lcmf;I)V
    .locals 0

    .line 14
    iput p3, p0, Lhrm;->$cid:I

    iput-object p2, p0, Lhrm;->a:Ljava/lang/Object;

    iput-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhrn;Landroid/view/View;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhrm;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lhrm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lhrn;Landroid/view/View;I[B)V
    .locals 0

    .line 15
    iput p3, p0, Lhrm;->$cid:I

    iput-object p2, p0, Lhrm;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lkol;Ljava/lang/Runnable;I)V
    .locals 0

    .line 16
    iput p3, p0, Lhrm;->$cid:I

    iput-object p2, p0, Lhrm;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhrm;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqwg;Landroid/view/View;I)V
    .locals 0

    .line 17
    iput p3, p0, Lhrm;->$cid:I

    iput-object p2, p0, Lhrm;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onAnimationCancel(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 3

    .line 1
    iget p1, p0, Lhrm;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x21

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz p1, :cond_4

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eq p1, v2, :cond_8

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    if-eq p1, v2, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lhrm;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x3

    .line 17
    if-eq p1, v1, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lhrm;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lqwg;

    .line 22
    .line 23
    iget-object p0, p0, Lqwg;->c:Lpxm;

    .line 24
    .line 25
    check-cast v0, Landroid/view/View;

    .line 26
    .line 27
    invoke-interface {p0, v0, v2}, Lpxm;->d(Landroid/view/View;I)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :cond_0
    check-cast v0, Lkol;

    .line 32
    .line 33
    iget-object p1, v0, Lkol;->c:Lcom/airbnb/lottie/LottieAnimationView;

    .line 34
    .line 35
    invoke-virtual {p1}, Lcom/airbnb/lottie/LottieAnimationView;->g()V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lhrm;->b:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    iget-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p1, Lhrn;

    .line 47
    .line 48
    iget-object v2, p1, Lhrn;->c:Landroid/animation/ValueAnimator;

    .line 49
    .line 50
    if-eqz v2, :cond_2

    .line 51
    .line 52
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->isStarted()Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-eqz v2, :cond_2

    .line 57
    .line 58
    iget-object v2, p1, Lhrn;->c:Landroid/animation/ValueAnimator;

    .line 59
    .line 60
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 61
    .line 62
    .line 63
    :cond_2
    iget-object p0, p0, Lhrm;->a:Ljava/lang/Object;

    .line 64
    .line 65
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 66
    .line 67
    if-lt v2, v0, :cond_3

    .line 68
    .line 69
    move-object v0, p0

    .line 70
    check-cast v0, Landroid/view/View;

    .line 71
    .line 72
    invoke-virtual {v0}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    instance-of v2, v0, Lhwt;

    .line 77
    .line 78
    if-eqz v2, :cond_3

    .line 79
    .line 80
    check-cast v0, Lhwt;

    .line 81
    .line 82
    iget-object v0, v0, Lhwt;->c:Landroid/animation/ValueAnimator;

    .line 83
    .line 84
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 85
    .line 86
    .line 87
    :cond_3
    iput-object v1, p1, Lhrn;->c:Landroid/animation/ValueAnimator;

    .line 88
    .line 89
    check-cast p0, Landroid/view/View;

    .line 90
    .line 91
    invoke-virtual {p0, v1}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 92
    .line 93
    .line 94
    iget-object p0, p1, Lhrn;->d:Ljava/lang/Runnable;

    .line 95
    .line 96
    if-eqz p0, :cond_8

    .line 97
    .line 98
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_4
    iget-object p1, p0, Lhrm;->b:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p1, Lhrn;

    .line 105
    .line 106
    iget-object v2, p1, Lhrn;->b:Landroid/animation/ValueAnimator;

    .line 107
    .line 108
    if-eqz v2, :cond_5

    .line 109
    .line 110
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->isStarted()Z

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    if-eqz v2, :cond_5

    .line 115
    .line 116
    iget-object v2, p1, Lhrn;->b:Landroid/animation/ValueAnimator;

    .line 117
    .line 118
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 119
    .line 120
    .line 121
    :cond_5
    iget-object p0, p0, Lhrm;->a:Ljava/lang/Object;

    .line 122
    .line 123
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 124
    .line 125
    if-lt v2, v0, :cond_6

    .line 126
    .line 127
    move-object v0, p0

    .line 128
    check-cast v0, Landroid/view/View;

    .line 129
    .line 130
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    instance-of v2, v0, Lhwv;

    .line 135
    .line 136
    if-eqz v2, :cond_6

    .line 137
    .line 138
    check-cast v0, Lhwv;

    .line 139
    .line 140
    iget-object v0, v0, Lhwv;->b:Landroid/animation/ValueAnimator;

    .line 141
    .line 142
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 143
    .line 144
    .line 145
    :cond_6
    check-cast p0, Landroid/view/View;

    .line 146
    .line 147
    const v0, 0x7f0b2a91

    .line 148
    .line 149
    .line 150
    invoke-static {p0, v0}, Ltrw;->f(Landroid/view/View;I)Landroid/view/View;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    instance-of v2, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;

    .line 155
    .line 156
    if-eqz v2, :cond_7

    .line 157
    .line 158
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ExtendBackgroundView;->a(Landroid/view/View;)V

    .line 161
    .line 162
    .line 163
    :cond_7
    iput-object v1, p1, Lhrn;->b:Landroid/animation/ValueAnimator;

    .line 164
    .line 165
    invoke-virtual {p0, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 166
    .line 167
    .line 168
    :cond_8
    :goto_0
    return-void
.end method

.method public final onAnimationRepeat(Landroid/animation/Animator;)V
    .locals 4

    .line 1
    iget v0, p0, Lhrm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/4 p1, 0x3

    .line 7
    if-ne v0, p1, :cond_2

    .line 8
    .line 9
    iget-object p0, p0, Lhrm;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Lhrm;->b:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object p0, p0, Lhrm;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lcmf;

    .line 20
    .line 21
    check-cast v0, Lcmg;

    .line 22
    .line 23
    const/high16 v2, 0x3f800000    # 1.0f

    .line 24
    .line 25
    invoke-virtual {v0, v2, p0, v1}, Lcmg;->a(FLcmf;Z)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lcmf;->f()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lcmf;->g()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Lcmf;->h()V

    .line 35
    .line 36
    .line 37
    iget-boolean v1, v0, Lcmg;->c:Z

    .line 38
    .line 39
    if-eqz v1, :cond_1

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    iput-boolean v1, v0, Lcmg;->c:Z

    .line 43
    .line 44
    invoke-virtual {p1}, Landroid/animation/Animator;->cancel()V

    .line 45
    .line 46
    .line 47
    const-wide/16 v2, 0x534

    .line 48
    .line 49
    invoke-virtual {p1, v2, v3}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1}, Landroid/animation/Animator;->start()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0, v1}, Lcmf;->d(Z)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    iget p0, v0, Lcmg;->b:F

    .line 60
    .line 61
    add-float/2addr p0, v2

    .line 62
    iput p0, v0, Lcmg;->b:F

    .line 63
    .line 64
    :cond_2
    :goto_0
    return-void
.end method

.method public final onAnimationStart(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    iget p1, p0, Lhrm;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lhrm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lcmg;

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput p1, p0, Lcmg;->b:F

    .line 12
    .line 13
    :cond_0
    return-void
.end method
