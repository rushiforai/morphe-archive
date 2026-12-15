.class public final synthetic Lfbq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lfbq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfbq;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmzy;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfbq;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfbq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 5

    iget v0, p0, Lfbq;->$cid:I

    const/4 v1, 0x2

    const/16 v2, 0x8

    const/4 v3, 0x1

    const/4 v4, 0x0

    packed-switch v0, :pswitch_data_0

    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Landroid/view/View;

    const p1, 0x7f0b03a6

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    const p2, 0x7f0b03a5

    .line 2
    invoke-virtual {p0, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p2

    const p3, 0x7f0b05e9

    .line 3
    invoke-virtual {p0, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p3

    const p4, 0x7f0b03c6

    .line 4
    invoke-virtual {p0, p4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p5

    const-class p6, Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 5
    invoke-static {p0, p6}, Ltrw;->q(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroidx/constraintlayout/widget/ConstraintLayout;

    if-eqz p1, :cond_16

    if-eqz p2, :cond_16

    .line 6
    instance-of p6, p3, Landroid/widget/TextView;

    if-eqz p6, :cond_16

    check-cast p3, Landroid/widget/TextView;

    instance-of p6, p3, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;

    if-eqz p6, :cond_f

    .line 7
    invoke-virtual {p3}, Landroid/widget/TextView;->getTextScaleX()F

    move-result p7

    const/high16 p8, 0x3f000000    # 0.5f

    cmpg-float p7, p7, p8

    if-gez p7, :cond_16

    goto/16 :goto_2

    .line 8
    :pswitch_0
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Landroid/animation/ValueAnimator;

    .line 9
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->isStarted()Z

    move-result p2

    sub-int/2addr p5, p3

    if-nez p2, :cond_0

    sub-int/2addr p9, p7

    if-eq p5, p9, :cond_16

    int-to-float p0, p5

    .line 10
    invoke-virtual {p1, p0}, Landroid/view/View;->setTranslationY(F)V

    return-void

    :cond_0
    if-lez p5, :cond_16

    const/high16 p2, 0x3f800000    # 1.0f

    .line 11
    invoke-virtual {p1, p2}, Landroid/view/View;->setAlpha(F)V

    int-to-float p3, p5

    new-array p4, v1, [F

    aput p3, p4, v4

    const/4 p5, 0x0

    aput p5, p4, v3

    .line 12
    invoke-virtual {p0, p4}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 13
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    move-result p0

    sub-float/2addr p2, p0

    mul-float/2addr p3, p2

    invoke-static {p3}, Ljava/lang/Math;->round(F)I

    move-result p0

    int-to-float p0, p0

    .line 14
    invoke-virtual {p1, p0}, Landroid/view/View;->setTranslationY(F)V

    return-void

    :pswitch_1
    iget-object p4, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p4, Lmzy;

    iget-object p4, p4, Lmzy;->b:Lbar;

    .line 15
    invoke-virtual {p4, p1}, Lbar;->containsKey(Ljava/lang/Object;)Z

    move-result p4

    if-eqz p4, :cond_1

    sub-int/2addr p6, p2

    .line 16
    invoke-virtual {p1}, Landroid/view/View;->getTranslationX()F

    move-result p2

    int-to-float p4, p6

    add-float/2addr p4, p2

    invoke-virtual {p1, p4}, Landroid/view/View;->setTranslationX(F)V

    sub-int/2addr p7, p3

    .line 17
    invoke-virtual {p1}, Landroid/view/View;->getTranslationY()F

    move-result p2

    int-to-float p3, p7

    add-float/2addr p3, p2

    invoke-virtual {p1, p3}, Landroid/view/View;->setTranslationY(F)V

    .line 18
    :cond_1
    invoke-virtual {p1, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    return-void

    :pswitch_2
    sub-int/2addr p8, p6

    sub-int/2addr p4, p2

    if-eq p8, p4, :cond_16

    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Landroid/widget/TextView;

    .line 19
    invoke-virtual {p0, v4}, Landroid/widget/TextView;->setScrollY(I)V

    return-void

    :pswitch_3
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lmtg;

    .line 20
    invoke-virtual {p0}, Lmtg;->x()Z

    move-result p1

    .line 21
    invoke-virtual {p0}, Lmtg;->w()V

    if-eqz p1, :cond_16

    iget-object p0, p0, Lmtg;->k:Lmtj;

    if-eqz p0, :cond_16

    .line 22
    invoke-interface {p0, v3}, Lmtj;->a(Z)V

    return-void

    :pswitch_4
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lkgb;

    .line 23
    invoke-virtual {p0}, Lkgb;->d()V

    return-void

    :pswitch_5
    sub-int/2addr p8, p6

    sub-int/2addr p4, p2

    if-ne p4, p8, :cond_2

    sub-int/2addr p9, p7

    sub-int/2addr p5, p3

    if-eq p5, p9, :cond_16

    :cond_2
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Ljlh;

    iget-object p1, p0, Ljlh;->k:Lwyx;

    .line 24
    invoke-virtual {p1}, Lwyx;->size()I

    move-result p1

    invoke-virtual {p0, p1}, Ljlh;->c(I)I

    move-result p1

    iget p2, p0, Ljlh;->l:I

    if-eq p1, p2, :cond_3

    iget-object p1, p0, Ljlh;->k:Lwyx;

    .line 25
    invoke-virtual {p0, p1}, Ljlh;->j(Ljava/util/List;)V

    :cond_3
    iget-object p0, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 26
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance p1, Ljhh;

    invoke-direct {p1, p0, v2}, Ljhh;-><init>(Ljava/lang/Object;I)V

    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    return-void

    :pswitch_6
    const-string v0, "view"

    .line 27
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    sub-int/2addr p4, p2

    if-lez p4, :cond_4

    sub-int/2addr p8, p6

    if-eq p4, p8, :cond_4

    move p2, v3

    goto :goto_0

    :cond_4
    move p2, v4

    :goto_0
    sub-int/2addr p5, p3

    if-lez p5, :cond_5

    sub-int/2addr p9, p7

    if-ne p5, p9, :cond_6

    :cond_5
    move v3, v4

    .line 28
    :cond_6
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    move-result p1

    if-nez p1, :cond_16

    if-nez p2, :cond_7

    if-eqz v3, :cond_16

    :cond_7
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 29
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->h()V

    return-void

    :pswitch_7
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    iget p1, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->r:I

    .line 30
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->j(I)V

    return-void

    :pswitch_8
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    move-object p1, p0

    check-cast p1, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    iget-object p2, p1, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->d:Landroid/view/SurfaceView;

    if-eqz p2, :cond_16

    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->c:Lqxf;

    if-eqz p1, :cond_16

    .line 31
    invoke-interface {p1, p0}, Lqxf;->p(Lqxj;)V

    return-void

    :pswitch_9
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    move-object p2, p0

    check-cast p2, Lhtt;

    iget-object p3, p2, Lhtt;->r:Landroid/view/View;

    .line 32
    invoke-virtual {p1, p3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result p3

    if-eqz p3, :cond_9

    .line 33
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object p3

    iget-object p4, p2, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    invoke-static {p3, p4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result p3

    if-eqz p3, :cond_8

    iget-object p3, p4, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    if-ne p3, p0, :cond_9

    .line 34
    invoke-virtual {p2, p1}, Lhtt;->X(Landroid/view/View;)Z

    move-result p0

    if-eqz p0, :cond_9

    .line 35
    :cond_8
    invoke-virtual {p2, p1, v3}, Lhtt;->S(Landroid/view/View;Z)V

    return-void

    :cond_9
    iget-object p0, p2, Lhtt;->k:Landroid/view/View$OnLayoutChangeListener;

    .line 36
    invoke-virtual {p1, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 37
    invoke-virtual {p1, v4}, Landroid/view/View;->setSelected(Z)V

    return-void

    :pswitch_a
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lhsn;

    .line 38
    invoke-virtual {p0}, Lhsn;->A()V

    return-void

    :pswitch_b
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lhsn;

    .line 39
    invoke-virtual {p0}, Lhsn;->E()V

    return-void

    :pswitch_c
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lhsa;

    .line 40
    invoke-virtual {p0}, Lhsa;->l()V

    return-void

    :pswitch_d
    sub-int/2addr p8, p6

    sub-int/2addr p4, p2

    if-eq p8, p4, :cond_16

    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    .line 41
    sget-object p1, Lnqi;->b:Lnqi;

    new-instance p2, Lhnr;

    const/4 p3, 0x4

    invoke-direct {p2, p0, p3}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 42
    invoke-interface {p1, p2}, Lycf;->execute(Ljava/lang/Runnable;)V

    return-void

    :pswitch_e
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Lhnq;

    iget-object p1, p0, Lhnq;->e:Ljava/lang/Integer;

    if-eqz p1, :cond_16

    iget-object p2, p0, Lhnq;->b:Lhor;

    if-eqz p2, :cond_16

    sub-int/2addr p9, p7

    if-nez p9, :cond_a

    sub-int/2addr p5, p3

    if-eqz p5, :cond_16

    .line 43
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    invoke-virtual {p2, p1}, Lhor;->B(I)Z

    const/4 p1, 0x0

    iput-object p1, p0, Lhnq;->e:Ljava/lang/Integer;

    return-void

    :cond_a
    if-eqz p9, :cond_16

    sub-int/2addr p5, p3

    if-nez p5, :cond_16

    .line 44
    invoke-virtual {p2, p1}, Lhor;->A(Ljava/lang/Integer;)V

    return-void

    :pswitch_f
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Landroid/view/View;

    .line 45
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    move-result p1

    int-to-float p1, p1

    invoke-virtual {p0, p1}, Landroid/view/View;->setPivotY(F)V

    return-void

    :pswitch_10
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    check-cast p0, Landroid/view/ViewGroup;

    .line 46
    invoke-static {p0, p1}, Lgom;->J(Landroid/view/ViewGroup;Landroid/view/View;)V

    return-void

    .line 47
    :pswitch_11
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    move-result p1

    if-nez p1, :cond_16

    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    sget-object p1, Lfnc;->a:Lxhg;

    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    const/16 p2, 0x64

    const-string p3, "RamblerAlToolbarFeedbackHandler.java"

    const-string p4, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerAlToolbarFeedbackHandler"

    const-string p5, "showPopupView"

    invoke-interface {p1, p4, p5, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    const-string p2, "Dismiss feedback as widget inner width is 0"

    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    check-cast p0, Lfnc;

    .line 49
    invoke-virtual {p0}, Lfnc;->a()V

    return-void

    :pswitch_12
    sub-int/2addr p4, p2

    sub-int/2addr p8, p6

    if-ne p4, p8, :cond_b

    sub-int/2addr p5, p3

    sub-int/2addr p9, p7

    if-ne p5, p9, :cond_b

    move p1, v4

    goto :goto_1

    :cond_b
    move p1, v3

    :goto_1
    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    if-nez p1, :cond_c

    move-object p2, p0

    check-cast p2, Landroidx/camera/view/PreviewView;

    iget-boolean p2, p2, Landroidx/camera/view/PreviewView;->i:Z

    if-nez p2, :cond_c

    move v3, v4

    :cond_c
    check-cast p0, Landroidx/camera/view/PreviewView;

    iput-boolean v4, p0, Landroidx/camera/view/PreviewView;->i:Z

    .line 50
    invoke-virtual {p0, v3}, Landroidx/camera/view/PreviewView;->d(Z)Z

    move-result p2

    if-nez p1, :cond_d

    if-eqz p2, :cond_e

    .line 51
    :cond_d
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->b()V

    :cond_e
    if-eqz p1, :cond_16

    .line 52
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->g()V

    return-void

    :pswitch_13
    sub-int/2addr p4, p2

    sub-int/2addr p8, p6

    if-eq p4, p8, :cond_16

    iget-object p0, p0, Lfbq;->a:Ljava/lang/Object;

    new-instance p2, Ldsw;

    const/16 p3, 0xf

    invoke-direct {p2, p0, p3}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 53
    invoke-virtual {p1, p2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    goto :goto_6

    .line 54
    :cond_f
    invoke-virtual {p3}, Landroid/widget/TextView;->getLineCount()I

    move-result p7

    if-le p7, v1, :cond_16

    :goto_2
    if-eqz p5, :cond_16

    if-eqz p0, :cond_16

    .line 55
    invoke-virtual {p1}, Landroid/view/View;->getX()F

    move-result p1

    invoke-virtual {p2}, Landroid/view/View;->getX()F

    move-result p2

    sub-float/2addr p1, p2

    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result p1

    float-to-int p1, p1

    div-int/2addr p1, v1

    .line 56
    invoke-virtual {p5}, Landroid/view/View;->getVisibility()I

    move-result p2

    if-eq p2, v2, :cond_11

    if-nez p6, :cond_10

    .line 57
    invoke-virtual {p3}, Landroid/widget/TextView;->getWidth()I

    move-result p2

    if-ge p2, p1, :cond_11

    :cond_10
    move p2, v3

    goto :goto_3

    :cond_11
    move p2, v4

    .line 58
    :goto_3
    invoke-virtual {p3}, Landroid/widget/TextView;->getWidth()I

    move-result p3

    .line 59
    invoke-virtual {p5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object p6

    instance-of p7, p6, Landroid/view/ViewGroup$MarginLayoutParams;

    if-eqz p7, :cond_12

    check-cast p6, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 60
    invoke-virtual {p6}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    move-result p7

    invoke-virtual {p6}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginEnd()I

    move-result p6

    add-int/2addr p7, p6

    goto :goto_4

    :cond_12
    move p7, v4

    .line 61
    :goto_4
    invoke-virtual {p5}, Landroid/view/View;->getWidth()I

    move-result p5

    add-int/2addr p5, p7

    add-int/2addr p3, p5

    if-ge p3, p1, :cond_13

    move v4, v3

    :cond_13
    if-nez p2, :cond_14

    if-eqz v4, :cond_16

    goto :goto_5

    :cond_14
    move v3, v4

    .line 62
    :goto_5
    new-instance p1, Lbjd;

    invoke-direct {p1}, Lbjd;-><init>()V

    .line 63
    invoke-virtual {p1, p0}, Lbjd;->h(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 64
    invoke-virtual {p1, p4, v2}, Lbjd;->q(II)V

    if-eqz v3, :cond_15

    .line 65
    invoke-virtual {p0}, Landroidx/constraintlayout/widget/ConstraintLayout;->getResources()Landroid/content/res/Resources;

    move-result-object p2

    const p3, 0x7f0700db

    .line 66
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result p2

    const p3, 0x7f0b014d

    .line 67
    invoke-virtual {p1, p3, p2}, Lbjd;->j(II)V

    const p3, 0x7f0b07b0

    .line 68
    invoke-virtual {p1, p3, p2}, Lbjd;->j(II)V

    .line 69
    :cond_15
    invoke-virtual {p1, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    :cond_16
    :goto_6
    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
