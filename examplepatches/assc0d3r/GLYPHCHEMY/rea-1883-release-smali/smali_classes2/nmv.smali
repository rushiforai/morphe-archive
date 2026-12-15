.class public final Lnmv;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field public a:Landroid/view/View;

.field public b:Z

.field public c:Lpvo;

.field final synthetic d:Landroid/view/View;

.field final synthetic e:Landroid/view/View;

.field final synthetic f:Landroid/view/View;

.field final synthetic g:Ljava/lang/Runnable;

.field final synthetic h:Landroid/view/View$OnLayoutChangeListener;

.field final synthetic i:Ljava/util/function/Supplier;

.field final synthetic j:Landroid/animation/ValueAnimator;

.field private k:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;Landroid/view/View$OnLayoutChangeListener;Ljava/util/function/Supplier;Landroid/animation/ValueAnimator;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnmv;->d:Landroid/view/View;

    .line 2
    .line 3
    iput-object p2, p0, Lnmv;->e:Landroid/view/View;

    .line 4
    .line 5
    iput-object p3, p0, Lnmv;->f:Landroid/view/View;

    .line 6
    .line 7
    iput-object p4, p0, Lnmv;->g:Ljava/lang/Runnable;

    .line 8
    .line 9
    iput-object p5, p0, Lnmv;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 10
    .line 11
    iput-object p6, p0, Lnmv;->i:Ljava/util/function/Supplier;

    .line 12
    .line 13
    iput-object p7, p0, Lnmv;->j:Landroid/animation/ValueAnimator;

    .line 14
    .line 15
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lnmv;->k:Landroid/view/View;

    .line 19
    .line 20
    iput-object p2, p0, Lnmv;->a:Landroid/view/View;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnmv;->a:Landroid/view/View;

    .line 2
    .line 3
    const/high16 v1, 0x3f800000    # 1.0f

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lnmv;->a:Landroid/view/View;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-virtual {v0, v2}, Landroid/view/View;->setTranslationY(F)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lnmv;->k:Landroid/view/View;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    invoke-virtual {v0, v3}, Landroid/view/View;->setEnabled(Z)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lnmv;->a:Landroid/view/View;

    .line 21
    .line 22
    iget-object v4, p0, Lnmv;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 23
    .line 24
    invoke-virtual {v0, v4}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lnmv;->i:Ljava/util/function/Supplier;

    .line 28
    .line 29
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Landroid/view/View;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    iput-object v0, p0, Lnmv;->k:Landroid/view/View;

    .line 38
    .line 39
    invoke-static {p1}, Lpvr;->u(I)Z

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    if-nez p1, :cond_0

    .line 44
    .line 45
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    instance-of v5, p1, Landroid/view/View;

    .line 50
    .line 51
    if-eqz v5, :cond_0

    .line 52
    .line 53
    move-object v0, p1

    .line 54
    check-cast v0, Landroid/view/View;

    .line 55
    .line 56
    :cond_0
    iput-object v0, p0, Lnmv;->a:Landroid/view/View;

    .line 57
    .line 58
    :cond_1
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 59
    .line 60
    invoke-virtual {p1, v4}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 61
    .line 62
    .line 63
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 64
    .line 65
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    iget-object v0, p0, Lnmv;->j:Landroid/animation/ValueAnimator;

    .line 70
    .line 71
    int-to-float v4, p1

    .line 72
    const/4 v5, 0x2

    .line 73
    new-array v5, v5, [F

    .line 74
    .line 75
    const/4 v6, 0x0

    .line 76
    aput v4, v5, v6

    .line 77
    .line 78
    aput v2, v5, v3

    .line 79
    .line 80
    invoke-virtual {v0, v5}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 81
    .line 82
    .line 83
    iget-object v3, p0, Lnmv;->a:Landroid/view/View;

    .line 84
    .line 85
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    sub-float v0, v1, v0

    .line 90
    .line 91
    mul-float/2addr v4, v0

    .line 92
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    int-to-float v0, v0

    .line 97
    invoke-virtual {v3, v0}, Landroid/view/View;->setTranslationY(F)V

    .line 98
    .line 99
    .line 100
    iget-object p0, p0, Lnmv;->a:Landroid/view/View;

    .line 101
    .line 102
    if-gtz p1, :cond_2

    .line 103
    .line 104
    move v1, v2

    .line 105
    :cond_2
    invoke-virtual {p0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 106
    .line 107
    .line 108
    return-void
.end method

.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lnmv;->c:Lpvo;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lpvo;->d()V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lnmv;->c:Lpvo;

    .line 10
    .line 11
    :cond_0
    iget-boolean p1, p0, Lnmv;->b:Z

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    if-nez p1, :cond_1

    .line 15
    .line 16
    iput-boolean v0, p0, Lnmv;->b:Z

    .line 17
    .line 18
    iget-object p1, p0, Lnmv;->g:Ljava/lang/Runnable;

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 24
    .line 25
    const/high16 v1, 0x3f800000    # 1.0f

    .line 26
    .line 27
    invoke-virtual {p1, v1}, Landroid/view/View;->setAlpha(F)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    invoke-virtual {p1, v1}, Landroid/view/View;->setTranslationY(F)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lnmv;->k:Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 39
    .line 40
    .line 41
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 42
    .line 43
    iget-object v0, p0, Lnmv;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 44
    .line 45
    invoke-virtual {p1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lnmv;->f:Landroid/view/View;

    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final onAnimationStart(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    int-to-float v0, v0

    .line 14
    invoke-virtual {p1, v0}, Landroid/view/View;->setTranslationY(F)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Lnmv;->k:Landroid/view/View;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    invoke-virtual {p1, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Lnmv;->a:Landroid/view/View;

    .line 24
    .line 25
    iget-object p0, p0, Lnmv;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 26
    .line 27
    invoke-virtual {p1, p0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method
