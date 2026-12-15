.class public final Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;
.super Landroid/widget/FrameLayout;
.source "PG"

# interfaces
.implements Ltpo;


# static fields
.field public static final a:Lomh;


# instance fields
.field private A:Ljava/lang/String;

.field private B:Lqey;

.field private C:Z

.field private D:Landroid/animation/Animator;

.field private E:Landroid/animation/Animator;

.field private F:Landroid/view/animation/AccelerateInterpolator;

.field private G:Landroid/view/animation/DecelerateInterpolator;

.field private final H:Landroid/animation/Animator$AnimatorListener;

.field private final I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

.field private final J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

.field private final K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

.field private final L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

.field public b:I

.field public c:Landroid/widget/ImageView;

.field public final d:Ltot;

.field public e:Ltou;

.field public f:Z

.field public g:Landroid/animation/AnimatorSet;

.field h:Landroid/animation/ValueAnimator;

.field i:Landroid/animation/ValueAnimator;

.field j:Landroid/animation/ValueAnimator;

.field k:Landroid/animation/ValueAnimator;

.field l:Landroid/animation/ValueAnimator;

.field m:Landroid/animation/ValueAnimator;

.field n:Landroid/animation/ValueAnimator;

.field private o:I

.field private p:I

.field private q:Z

.field private r:Landroid/graphics/ColorFilter;

.field private s:Landroid/view/View;

.field private t:Landroid/widget/TextView;

.field private u:Landroid/graphics/drawable/ColorDrawable;

.field private v:Landroid/view/ViewOverlay;

.field private w:Lwsj;

.field private x:Ljava/lang/String;

.field private y:Ljava/lang/String;

.field private z:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_remove_suggestion_v2"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->a:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Ltot;->a()Ltot;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 9
    .line 10
    new-instance v0, Lpse;

    .line 11
    .line 12
    const/16 v1, 0xc

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lpse;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    .line 18
    .line 19
    new-instance v0, Ltos;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Ltos;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->H:Landroid/animation/Animator$AnimatorListener;

    .line 25
    .line 26
    new-instance v0, Lnxf;

    .line 27
    .line 28
    const/16 v1, 0xd

    .line 29
    .line 30
    invoke-direct {v0, p0, v1}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 34
    .line 35
    new-instance v0, Lnxf;

    .line 36
    .line 37
    const/16 v1, 0xe

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[B)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 44
    .line 45
    new-instance v0, Lnxf;

    .line 46
    .line 47
    const/16 v1, 0xf

    .line 48
    .line 49
    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[C)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 53
    .line 54
    new-instance v0, Lnxf;

    .line 55
    .line 56
    const/16 v1, 0x10

    .line 57
    .line 58
    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[S)V

    .line 59
    .line 60
    .line 61
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 62
    .line 63
    invoke-direct {p0, p1, v2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 64
    .line 65
    .line 66
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 3

    .line 67
    invoke-direct {p0, p1, p2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 68
    invoke-static {}, Ltot;->a()Ltot;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    new-instance v0, Lpse;

    const/16 v1, 0xc

    invoke-direct {v0, v1}, Lpse;-><init>(I)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    new-instance v0, Ltos;

    .line 69
    invoke-direct {v0, p0}, Ltos;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->H:Landroid/animation/Animator$AnimatorListener;

    .line 70
    new-instance v0, Lnxf;

    const/16 v1, 0xd

    invoke-direct {v0, p0, v1}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 71
    new-instance v0, Lnxf;

    const/16 v1, 0xe

    const/4 v2, 0x0

    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[B)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 72
    new-instance v0, Lnxf;

    const/16 v1, 0xf

    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[C)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 73
    new-instance v0, Lnxf;

    const/16 v1, 0x10

    invoke-direct {v0, p0, v1, v2}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[S)V

    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 74
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 2

    .line 75
    invoke-direct {p0, p1, p2, p3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 76
    invoke-static {}, Ltot;->a()Ltot;

    move-result-object p3

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    new-instance p3, Lpse;

    const/16 v0, 0xc

    invoke-direct {p3, v0}, Lpse;-><init>(I)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    new-instance p3, Ltos;

    .line 77
    invoke-direct {p3, p0}, Ltos;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->H:Landroid/animation/Animator$AnimatorListener;

    .line 78
    new-instance p3, Lnxf;

    const/16 v0, 0xd

    invoke-direct {p3, p0, v0}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 79
    new-instance p3, Lnxf;

    const/16 v0, 0xe

    const/4 v1, 0x0

    invoke-direct {p3, p0, v0, v1}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[B)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 80
    new-instance p3, Lnxf;

    const/16 v0, 0xf

    invoke-direct {p3, p0, v0, v1}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[C)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 81
    new-instance p3, Lnxf;

    const/16 v0, 0x10

    invoke-direct {p3, p0, v0, v1}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[S)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 82
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 1

    .line 83
    invoke-direct {p0, p1, p2, p3, p4}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    .line 84
    invoke-static {}, Ltot;->a()Ltot;

    move-result-object p3

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    new-instance p3, Lpse;

    const/16 p4, 0xc

    invoke-direct {p3, p4}, Lpse;-><init>(I)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    new-instance p3, Ltos;

    .line 85
    invoke-direct {p3, p0}, Ltos;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->H:Landroid/animation/Animator$AnimatorListener;

    .line 86
    new-instance p3, Lnxf;

    const/16 p4, 0xd

    invoke-direct {p3, p0, p4}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 87
    new-instance p3, Lnxf;

    const/16 p4, 0xe

    const/4 v0, 0x0

    invoke-direct {p3, p0, p4, v0}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[B)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 88
    new-instance p3, Lnxf;

    const/16 p4, 0xf

    invoke-direct {p3, p0, p4, v0}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[C)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 89
    new-instance p3, Lnxf;

    const/16 p4, 0x10

    invoke-direct {p3, p0, p4, v0}, Lnxf;-><init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[S)V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 90
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method private final A(Z)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->B()V

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/animation/AnimatorSet;->cancel()V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    if-eq v0, p1, :cond_1

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const v1, 0x3f4ccccd    # 0.8f

    .line 25
    .line 26
    .line 27
    :goto_0
    const/high16 v2, 0x3f800000    # 1.0f

    .line 28
    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-nez p1, :cond_2

    .line 36
    .line 37
    const v2, 0x3f99999a    # 1.2f

    .line 38
    .line 39
    .line 40
    :cond_2
    new-instance p1, Landroid/animation/AnimatorSet;

    .line 41
    .line 42
    invoke-direct {p1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 46
    .line 47
    const/4 v3, 0x2

    .line 48
    new-array v3, v3, [Landroid/animation/Animator;

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    invoke-direct {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v(F)Landroid/animation/ValueAnimator;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    aput-object v2, v3, v4

    .line 56
    .line 57
    invoke-direct {p0, v1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s(F)Landroid/animation/ValueAnimator;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    aput-object v1, v3, v0

    .line 62
    .line 63
    invoke-virtual {p1, v3}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 64
    .line 65
    .line 66
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 67
    .line 68
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->G:Landroid/view/animation/DecelerateInterpolator;

    .line 69
    .line 70
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 71
    .line 72
    .line 73
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/animation/AnimatorSet;->start()V

    .line 76
    .line 77
    .line 78
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    .line 79
    .line 80
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    check-cast p1, Lmrd;

    .line 85
    .line 86
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-interface {p1, p0}, Lmrd;->g(Ljava/lang/CharSequence;)V

    .line 91
    .line 92
    .line 93
    :cond_3
    return-void
.end method

.method private final B()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->r:Landroid/graphics/ColorFilter;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Ltot;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    invoke-virtual {v1, v0}, Ltot;->setColorFilter(Landroid/graphics/ColorFilter;)V

    .line 15
    .line 16
    .line 17
    :goto_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 28
    .line 29
    invoke-virtual {v0, p0}, Landroid/view/View;->setActivated(Z)V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method private final C()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->q:Z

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

.method private final q(I)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    int-to-float p1, p1

    .line 6
    invoke-static {p0, p1}, Lpjh;->aI(Landroid/content/Context;F)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method private final r(F)Landroid/animation/ValueAnimator;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->h:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->h:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getAlpha()F

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const/4 v2, 0x2

    .line 13
    new-array v2, v2, [F

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    aput v1, v2, v3

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    aput p1, v2, v1

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->h:Landroid/animation/ValueAnimator;

    .line 25
    .line 26
    return-object p0
.end method

.method private final s(F)Landroid/animation/ValueAnimator;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->l:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->l:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 9
    .line 10
    iget v1, v1, Ltou;->d:F

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    new-array v2, v2, [F

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    aput v1, v2, v3

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    aput p1, v2, v1

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->l:Landroid/animation/ValueAnimator;

    .line 25
    .line 26
    return-object p0
.end method

.method private final t(F)Landroid/animation/ValueAnimator;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->m:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->m:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 9
    .line 10
    iget v1, v1, Ltou;->e:F

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    new-array v2, v2, [F

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    aput v1, v2, v3

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    aput p1, v2, v1

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->m:Landroid/animation/ValueAnimator;

    .line 25
    .line 26
    return-object p0
.end method

.method private final u(F)Landroid/animation/ValueAnimator;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->n:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->n:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 9
    .line 10
    iget v1, v1, Ltou;->f:F

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    new-array v2, v2, [F

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    aput v1, v2, v3

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    aput p1, v2, v1

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->n:Landroid/animation/ValueAnimator;

    .line 25
    .line 26
    return-object p0
.end method

.method private final v(F)Landroid/animation/ValueAnimator;
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->i:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->i:Landroid/animation/ValueAnimator;

    .line 7
    .line 8
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 9
    .line 10
    invoke-virtual {v1}, Landroid/widget/ImageView;->getScaleX()F

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x2

    .line 15
    new-array v2, v2, [F

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    aput v1, v2, v3

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    aput p1, v2, v1

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Landroid/animation/ValueAnimator;->setFloatValues([F)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->i:Landroid/animation/ValueAnimator;

    .line 27
    .line 28
    return-object p0
.end method

.method private static w(Landroid/view/View;)Landroid/graphics/Rect;
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-static {p0, v1, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method private final x()Lqey;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->B:Lqey;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method private final y()Ljava/lang/String;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->x:Ljava/lang/String;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z:Ljava/lang/String;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method private final z(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f060095

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getColor(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->p:I

    .line 13
    .line 14
    new-instance v1, Landroid/graphics/drawable/ColorDrawable;

    .line 15
    .line 16
    invoke-direct {v1, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 20
    .line 21
    if-eqz p2, :cond_0

    .line 22
    .line 23
    sget-object v0, Ltpq;->d:[I

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    invoke-virtual {p1, p2, v0, v1, v1}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    :try_start_0
    invoke-virtual {p1, v1, v1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->q:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_0
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(FFZ)Lqey;
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Ltou;->c(FF)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 7
    .line 8
    invoke-virtual {p1}, Ltou;->d()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->A(Z)V

    .line 13
    .line 14
    .line 15
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 16
    .line 17
    invoke-virtual {p1}, Ltou;->a()Landroid/graphics/Rect;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 22
    .line 23
    invoke-virtual {p2, p1}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    .line 24
    .line 25
    .line 26
    if-eqz p3, :cond_1

    .line 27
    .line 28
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    .line 29
    .line 30
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lmrd;

    .line 35
    .line 36
    iget-boolean p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 37
    .line 38
    if-eqz p2, :cond_0

    .line 39
    .line 40
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y:Ljava/lang/String;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->A:Ljava/lang/String;

    .line 44
    .line 45
    :goto_0
    invoke-interface {p1, p2}, Lmrd;->g(Ljava/lang/CharSequence;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->x()Lqey;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)Lqey;
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p5

    .line 1
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e()V

    const/4 v4, 0x0

    iput-boolean v4, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C:Z

    iget-object v5, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->H:Lwsj;

    iput-object v5, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    const/4 v5, 0x0

    .line 2
    invoke-virtual {v0, v5}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->setAlpha(F)V

    .line 3
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    move-result-object v6

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->B:Lqey;

    .line 4
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    move-result-object v6

    .line 5
    iget v7, v6, Lqey;->c:I

    const/16 v8, -0x272f

    const/4 v9, 0x1

    if-ne v7, v8, :cond_0

    .line 6
    iget-object v6, v6, Lqey;->e:Ljava/lang/Object;

    check-cast v6, Lozm;

    .line 7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v7

    iget-object v6, v6, Lozm;->a:Ljava/lang/CharSequence;

    new-array v8, v9, [Ljava/lang/Object;

    aput-object v6, v8, v4

    const v10, 0x7f140003

    invoke-virtual {v7, v10, v8}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v7

    iput-object v7, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->x:Ljava/lang/String;

    .line 8
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v7

    const v8, 0x7f140004

    invoke-virtual {v7, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v7

    iput-object v7, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y:Ljava/lang/String;

    .line 9
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v7

    new-array v8, v9, [Ljava/lang/Object;

    aput-object v6, v8, v4

    const v6, 0x7f140001

    invoke-virtual {v7, v6, v8}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v6

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z:Ljava/lang/String;

    .line 10
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v6

    const v7, 0x7f140002

    invoke-virtual {v6, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v6

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->A:Ljava/lang/String;

    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    move-result-object v6

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->x:Ljava/lang/String;

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y:Ljava/lang/String;

    .line 12
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v6

    const v7, 0x7f1404eb

    invoke-virtual {v6, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object v6

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->z:Ljava/lang/String;

    iput-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->A:Ljava/lang/String;

    .line 13
    :goto_0
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 14
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v6, v7}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 15
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    move-result-object v7

    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a(I)I

    move-result v3

    invoke-static {v7, v3}, Lslx;->g(Landroid/content/Context;I)I

    move-result v3

    .line 16
    invoke-virtual {v6, v3}, Landroid/widget/ImageView;->setImageResource(I)V

    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C()Z

    move-result v3

    if-nez v3, :cond_1

    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    const/4 v6, -0x1

    .line 17
    invoke-static {v6}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    move-result-object v6

    invoke-virtual {v3, v6}, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V

    .line 18
    :cond_1
    invoke-static {v2}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v11

    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C()Z

    move-result v3

    const/16 v6, 0x1000

    const/4 v7, 0x2

    if-eqz v3, :cond_12

    aput v6, p6, v7

    aput v4, p6, v4

    aput v4, p6, v9

    new-instance v3, Landroid/graphics/Rect;

    .line 19
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 20
    invoke-static {v3}, Ltsh;->z(Landroid/graphics/Rect;)V

    .line 21
    invoke-virtual {v3}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v6

    if-eqz v6, :cond_3

    .line 22
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getRootView()Landroid/view/View;

    move-result-object v6

    if-eqz v6, :cond_2

    .line 23
    invoke-virtual {v6}, Landroid/view/View;->getWidth()I

    move-result v8

    if-lez v8, :cond_2

    invoke-virtual {v6}, Landroid/view/View;->getHeight()I

    move-result v8

    if-lez v8, :cond_2

    .line 24
    invoke-virtual {v6}, Landroid/view/View;->getWidth()I

    move-result v8

    invoke-virtual {v6}, Landroid/view/View;->getHeight()I

    move-result v6

    invoke-virtual {v3, v4, v4, v8, v6}, Landroid/graphics/Rect;->set(IIII)V

    goto :goto_1

    .line 25
    :cond_2
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    invoke-virtual {v6}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v6

    iget v6, v6, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 26
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    move-result-object v8

    invoke-virtual {v8}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v8

    iget v8, v8, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 27
    invoke-virtual {v3, v4, v4, v6, v8}, Landroid/graphics/Rect;->set(IIII)V

    .line 28
    :cond_3
    :goto_1
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v6

    if-eqz v6, :cond_4

    .line 29
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v8

    iput v8, v6, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 30
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v8

    iput v8, v6, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 31
    invoke-virtual {v0, v6}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 32
    :cond_4
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    move-result-object v6

    const v8, 0x7f070849

    invoke-virtual {v6, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v6

    .line 33
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    move-result-object v8

    const v10, 0x7f07084a

    invoke-virtual {v8, v10}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v8

    const/16 v10, 0x18

    .line 34
    invoke-direct {v0, v10}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->q(I)I

    move-result v10

    .line 35
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v12

    shl-int/lit8 v13, v10, 0x1

    sub-int/2addr v12, v13

    invoke-static {v4, v12}, Ljava/lang/Math;->max(II)I

    move-result v12

    iget-object v13, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    const/high16 v14, -0x80000000

    .line 36
    invoke-static {v12, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    move-result v12

    const/high16 v14, 0x40000000    # 2.0f

    .line 37
    invoke-static {v6, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    move-result v15

    .line 38
    invoke-virtual {v13, v12, v15}, Landroid/view/View;->measure(II)V

    iget-object v12, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 39
    invoke-virtual {v12}, Landroid/view/View;->getMeasuredWidth()I

    move-result v12

    const v13, 0x7f0b05bb

    .line 40
    invoke-static {v1, v13}, Ltrw;->m(Landroid/view/View;I)Landroid/view/ViewGroup;

    move-result-object v13

    if-nez v13, :cond_5

    const-class v13, Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;

    .line 41
    invoke-static {v1, v13}, Ltrw;->p(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Landroid/view/View;

    :cond_5
    if-eqz v13, :cond_7

    .line 42
    invoke-virtual {v13}, Landroid/view/View;->getWidth()I

    move-result v15

    if-lez v15, :cond_7

    .line 43
    invoke-virtual {v13}, Landroid/view/View;->getHeight()I

    move-result v15

    if-lez v15, :cond_7

    .line 44
    invoke-virtual {v13}, Landroid/view/View;->getWidth()I

    move-result v15

    move/from16 p5, v7

    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v7

    if-lt v15, v7, :cond_6

    .line 45
    invoke-virtual {v13}, Landroid/view/View;->getHeight()I

    move-result v7

    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v15

    if-ge v7, v15, :cond_8

    .line 46
    :cond_6
    invoke-static {v13}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v1

    goto :goto_2

    :cond_7
    move/from16 p5, v7

    .line 47
    :cond_8
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWidth()I

    move-result v7

    if-lez v7, :cond_a

    .line 48
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getHeight()I

    move-result v7

    if-lez v7, :cond_a

    .line 49
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWidth()I

    move-result v7

    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v13

    if-lt v7, v13, :cond_9

    .line 50
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getHeight()I

    move-result v7

    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v13

    if-ge v7, v13, :cond_a

    .line 51
    :cond_9
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v1

    goto :goto_2

    :cond_a
    move-object v1, v11

    .line 52
    :goto_2
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v7

    .line 53
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v3

    sub-int v13, v7, v12

    div-int/lit8 v13, v13, 0x2

    .line 54
    invoke-static {v4, v13}, Ljava/lang/Math;->max(II)I

    move-result v13

    .line 55
    iget v15, v1, Landroid/graphics/Rect;->top:I

    sub-int/2addr v15, v8

    sub-int/2addr v15, v6

    if-lt v15, v10, :cond_b

    add-int v1, v13, v12

    add-int v3, v15, v6

    new-instance v7, Landroid/graphics/Rect;

    .line 56
    invoke-direct {v7, v13, v15, v1, v3}, Landroid/graphics/Rect;-><init>(IIII)V

    move/from16 p7, v9

    goto/16 :goto_4

    :cond_b
    move/from16 p7, v9

    .line 57
    iget v9, v1, Landroid/graphics/Rect;->bottom:I

    add-int/2addr v9, v8

    add-int v5, v9, v6

    sub-int v14, v3, v10

    if-gt v5, v14, :cond_c

    add-int v1, v13, v12

    new-instance v7, Landroid/graphics/Rect;

    .line 58
    invoke-direct {v7, v13, v9, v1, v5}, Landroid/graphics/Rect;-><init>(IIII)V

    goto/16 :goto_4

    .line 59
    :cond_c
    iget v5, v1, Landroid/graphics/Rect;->left:I

    .line 60
    iget v14, v1, Landroid/graphics/Rect;->right:I

    sub-int v14, v7, v14

    sub-int v4, v3, v6

    move/from16 p1, v3

    div-int/lit8 v3, v4, 0x2

    move/from16 v17, v7

    const/4 v7, 0x0

    .line 61
    invoke-static {v7, v3}, Ljava/lang/Math;->max(II)I

    move-result v3

    if-lt v5, v14, :cond_d

    add-int v7, v12, v10

    if-lt v5, v7, :cond_e

    add-int v4, v3, v6

    .line 62
    iget v5, v1, Landroid/graphics/Rect;->left:I

    sub-int/2addr v5, v8

    sub-int/2addr v5, v12

    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    move-result v5

    .line 63
    iget v1, v1, Landroid/graphics/Rect;->left:I

    sub-int/2addr v1, v5

    invoke-static {v12, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    add-int/2addr v1, v5

    new-instance v7, Landroid/graphics/Rect;

    .line 64
    invoke-direct {v7, v5, v3, v1, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    goto :goto_4

    :cond_d
    add-int v5, v12, v10

    if-lt v14, v5, :cond_e

    add-int v4, v3, v6

    sub-int v7, v17, v10

    sub-int/2addr v7, v12

    .line 65
    iget v1, v1, Landroid/graphics/Rect;->right:I

    add-int/2addr v1, v8

    invoke-static {v7, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    sub-int v7, v17, v1

    .line 66
    invoke-static {v12, v7}, Ljava/lang/Math;->min(II)I

    move-result v5

    add-int/2addr v5, v1

    new-instance v7, Landroid/graphics/Rect;

    .line 67
    invoke-direct {v7, v1, v3, v5, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    goto :goto_4

    :cond_e
    add-int v3, v13, v12

    .line 68
    iget v5, v1, Landroid/graphics/Rect;->top:I

    .line 69
    iget v7, v1, Landroid/graphics/Rect;->bottom:I

    sub-int v7, p1, v7

    if-lt v5, v7, :cond_f

    .line 70
    iget v1, v1, Landroid/graphics/Rect;->top:I

    sub-int/2addr v1, v6

    invoke-static {v15, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    const/4 v7, 0x0

    invoke-static {v7, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    goto :goto_3

    :cond_f
    const/4 v7, 0x0

    .line 71
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    move-result v4

    iget v1, v1, Landroid/graphics/Rect;->bottom:I

    invoke-static {v1, v9}, Ljava/lang/Math;->max(II)I

    move-result v1

    invoke-static {v4, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    :goto_3
    add-int v4, v1, v6

    .line 72
    new-instance v7, Landroid/graphics/Rect;

    .line 73
    invoke-direct {v7, v13, v1, v3, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 74
    :goto_4
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    move-result v1

    if-ge v1, v12, :cond_10

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 75
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    move-result v3

    const/high16 v4, 0x40000000    # 2.0f

    invoke-static {v3, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    move-result v3

    .line 76
    invoke-static {v6, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    move-result v4

    .line 77
    invoke-virtual {v1, v3, v4}, Landroid/view/View;->measure(II)V

    :cond_10
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 78
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    instance-of v3, v1, Landroid/widget/FrameLayout$LayoutParams;

    if-eqz v3, :cond_11

    check-cast v1, Landroid/widget/FrameLayout$LayoutParams;

    goto :goto_5

    .line 79
    :cond_11
    new-instance v1, Landroid/widget/FrameLayout$LayoutParams;

    .line 80
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    move-result v3

    invoke-virtual {v7}, Landroid/graphics/Rect;->height()I

    move-result v4

    invoke-direct {v1, v3, v4}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 81
    :goto_5
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    move-result v3

    iput v3, v1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 82
    invoke-virtual {v7}, Landroid/graphics/Rect;->height()I

    move-result v3

    iput v3, v1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    const/16 v3, 0x33

    .line 83
    iput v3, v1, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 84
    iget v3, v7, Landroid/graphics/Rect;->left:I

    iput v3, v1, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 85
    iget v3, v7, Landroid/graphics/Rect;->top:I

    iput v3, v1, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 86
    invoke-virtual {v3, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v10, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    const/4 v15, 0x1

    move/from16 v13, p3

    move/from16 v14, p4

    move-object v12, v7

    .line 87
    invoke-virtual/range {v10 .. v15}, Ltou;->b(Landroid/graphics/Rect;Landroid/graphics/Rect;FFZ)V

    goto :goto_6

    :cond_12
    move/from16 p5, v7

    move/from16 p7, v9

    .line 88
    aput v6, p6, p5

    const/16 v16, 0x0

    aput v16, p6, v16

    aput v16, p6, p7

    .line 89
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    new-instance v3, Landroid/graphics/Rect;

    .line 90
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 91
    invoke-static {v3}, Ltsh;->z(Landroid/graphics/Rect;)V

    .line 92
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    move-result v4

    iput v4, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 93
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v3

    iput v3, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 94
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 95
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    .line 96
    iget v3, v11, Landroid/graphics/Rect;->top:I

    iput v3, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 97
    invoke-virtual {v3, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v10, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 98
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w(Landroid/view/View;)Landroid/graphics/Rect;

    move-result-object v12

    const/4 v15, 0x0

    move/from16 v13, p3

    move/from16 v14, p4

    .line 99
    invoke-virtual/range {v10 .. v15}, Ltou;->b(Landroid/graphics/Rect;Landroid/graphics/Rect;FFZ)V

    .line 100
    :goto_6
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    const/16 v3, 0xff

    .line 101
    invoke-virtual {v1, v3}, Landroid/graphics/drawable/ColorDrawable;->setAlpha(I)V

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    iget v4, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->p:I

    .line 102
    invoke-virtual {v1, v4}, Landroid/graphics/drawable/ColorDrawable;->setColor(I)V

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 103
    invoke-virtual {v1, v11}, Landroid/graphics/drawable/ColorDrawable;->setBounds(Landroid/graphics/Rect;)V

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v:Landroid/view/ViewOverlay;

    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 104
    invoke-virtual {v1, v4}, Landroid/view/ViewOverlay;->add(Landroid/graphics/drawable/Drawable;)V

    move-object v1, v2

    :goto_7
    if-eqz v1, :cond_15

    .line 105
    invoke-virtual {v1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v4

    .line 106
    instance-of v5, v4, Landroid/graphics/drawable/ColorDrawable;

    if-eqz v5, :cond_13

    check-cast v4, Landroid/graphics/drawable/ColorDrawable;

    .line 107
    invoke-virtual {v4}, Landroid/graphics/drawable/ColorDrawable;->getColor()I

    move-result v1

    goto :goto_9

    .line 108
    :cond_13
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    move-result-object v1

    .line 109
    instance-of v4, v1, Landroid/view/View;

    if-eqz v4, :cond_14

    check-cast v1, Landroid/view/View;

    goto :goto_8

    :cond_14
    const/4 v1, 0x0

    :goto_8
    goto :goto_7

    :cond_15
    const/4 v1, 0x0

    .line 110
    :goto_9
    iput v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->b:I

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 111
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    move-result-object v4

    .line 112
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    move-result v5

    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    move-result v6

    sget-object v7, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-static {v5, v6, v7}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    move-result-object v5

    new-instance v6, Landroid/graphics/Canvas;

    .line 113
    invoke-direct {v6, v5}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 114
    invoke-virtual {v2}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v7

    if-eqz v7, :cond_16

    const/4 v8, 0x0

    .line 115
    invoke-virtual {v7, v8}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    :cond_16
    const v8, 0x7f0b0159

    .line 116
    invoke-virtual {v2, v8}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v8

    if-eqz v8, :cond_17

    const/4 v9, 0x0

    .line 117
    invoke-virtual {v8, v9}, Landroid/view/View;->setAlpha(F)V

    :cond_17
    const v9, 0x7f0b0157

    .line 118
    invoke-virtual {v2, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v9

    new-instance v10, Landroid/graphics/drawable/ColorDrawable;

    const/4 v11, 0x0

    .line 119
    invoke-direct {v10, v11}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    if-eqz v9, :cond_18

    .line 120
    invoke-virtual {v9}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v10

    new-instance v12, Landroid/graphics/drawable/ColorDrawable;

    .line 121
    invoke-direct {v12, v11}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    invoke-virtual {v9, v12}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 122
    :cond_18
    invoke-virtual {v2, v6}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V

    if-eqz v9, :cond_19

    .line 123
    invoke-virtual {v9, v10}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    :cond_19
    if-eqz v7, :cond_1a

    .line 124
    invoke-virtual {v7, v3}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    :cond_1a
    if-eqz v8, :cond_1b

    const/high16 v2, 0x3f800000    # 1.0f

    .line 125
    invoke-virtual {v8, v2}, Landroid/view/View;->setAlpha(F)V

    :cond_1b
    new-instance v2, Landroid/graphics/drawable/BitmapDrawable;

    .line 126
    invoke-direct {v2, v4, v5}, Landroid/graphics/drawable/BitmapDrawable;-><init>(Landroid/content/res/Resources;Landroid/graphics/Bitmap;)V

    move/from16 v4, p7

    .line 127
    invoke-virtual {v1, v4, v2}, Ltot;->setDrawableByLayerId(ILandroid/graphics/drawable/Drawable;)Z

    .line 128
    invoke-virtual {v1}, Ltot;->invalidateSelf()V

    .line 129
    invoke-virtual {v1, v3}, Ltot;->setAlpha(I)V

    iget v2, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->o:I

    .line 130
    invoke-virtual {v1, v2}, Ltot;->b(I)V

    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 131
    invoke-virtual {v2}, Ltou;->a()Landroid/graphics/Rect;

    move-result-object v2

    invoke-virtual {v1, v2}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v:Landroid/view/ViewOverlay;

    .line 132
    invoke-virtual {v2, v1}, Landroid/view/ViewOverlay;->add(Landroid/graphics/drawable/Drawable;)V

    const/4 v7, 0x0

    iput-boolean v7, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 133
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->B()V

    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 134
    invoke-virtual {v1}, Ltou;->d()Z

    move-result v1

    invoke-direct {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->A(Z)V

    .line 135
    sget-boolean v1, Lmqs;->a:Z

    .line 136
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w:Lwsj;

    if-eqz v1, :cond_1c

    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lmrd;

    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Lmrd;->g(Ljava/lang/CharSequence;)V

    goto :goto_a

    .line 137
    :cond_1c
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lmrd;

    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->y()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Lmrd;->x(Ljava/lang/CharSequence;)V

    .line 138
    :goto_a
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->x()Lqey;

    move-result-object v0

    return-object v0
.end method

.method public final synthetic c(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    invoke-static {}, La;->ak()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C:Z

    .line 8
    .line 9
    if-nez v0, :cond_4

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C:Z

    .line 13
    .line 14
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->D:Landroid/animation/Animator;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/animation/Animator;->isStarted()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->D:Landroid/animation/Animator;

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 27
    .line 28
    .line 29
    :cond_0
    const/4 v0, 0x0

    .line 30
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->D:Landroid/animation/Animator;

    .line 31
    .line 32
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    invoke-virtual {v1}, Landroid/animation/AnimatorSet;->isStarted()Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 43
    .line 44
    invoke-virtual {v1}, Landroid/animation/AnimatorSet;->cancel()V

    .line 45
    .line 46
    .line 47
    :cond_1
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->g:Landroid/animation/AnimatorSet;

    .line 48
    .line 49
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->E:Landroid/animation/Animator;

    .line 50
    .line 51
    if-eqz v1, :cond_2

    .line 52
    .line 53
    invoke-virtual {v1}, Landroid/animation/Animator;->isStarted()Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_2

    .line 58
    .line 59
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->E:Landroid/animation/Animator;

    .line 60
    .line 61
    invoke-virtual {v1}, Landroid/animation/Animator;->cancel()V

    .line 62
    .line 63
    .line 64
    :cond_2
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->E:Landroid/animation/Animator;

    .line 65
    .line 66
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v:Landroid/view/ViewOverlay;

    .line 67
    .line 68
    if-eqz v1, :cond_3

    .line 69
    .line 70
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 71
    .line 72
    invoke-virtual {v1, v2}, Landroid/view/ViewOverlay;->remove(Landroid/graphics/drawable/Drawable;)V

    .line 73
    .line 74
    .line 75
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v:Landroid/view/ViewOverlay;

    .line 76
    .line 77
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 78
    .line 79
    invoke-virtual {v1, v2}, Landroid/view/ViewOverlay;->remove(Landroid/graphics/drawable/Drawable;)V

    .line 80
    .line 81
    .line 82
    :cond_3
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->B:Lqey;

    .line 83
    .line 84
    :cond_4
    return-void

    .line 85
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 86
    .line 87
    const-string v0, "expect UI thread"

    .line 88
    .line 89
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0
.end method

.method public final synthetic f(Landroid/view/View$OnClickListener;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final g()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic i()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final j()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic k()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic l()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic m()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic n()V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lucg;)Landroid/animation/Animator;
    .locals 10

    .line 1
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->E:Landroid/animation/Animator;

    .line 2
    .line 3
    if-nez p1, :cond_1

    .line 4
    .line 5
    new-instance p1, Landroid/animation/AnimatorSet;

    .line 6
    .line 7
    invoke-direct {p1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->f:Z

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    const/4 v2, 0x2

    .line 14
    const/4 v3, 0x1

    .line 15
    const/4 v4, 0x4

    .line 16
    const/4 v5, 0x0

    .line 17
    const/4 v6, 0x0

    .line 18
    const/high16 v7, 0x3f800000    # 1.0f

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x6

    .line 23
    new-array v0, v0, [Landroid/animation/Animator;

    .line 24
    .line 25
    invoke-direct {p0, v5}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->r(F)Landroid/animation/ValueAnimator;

    .line 26
    .line 27
    .line 28
    move-result-object v8

    .line 29
    aput-object v8, v0, v6

    .line 30
    .line 31
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->j:Landroid/animation/ValueAnimator;

    .line 32
    .line 33
    invoke-virtual {v8}, Landroid/animation/ValueAnimator;->cancel()V

    .line 34
    .line 35
    .line 36
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->j:Landroid/animation/ValueAnimator;

    .line 37
    .line 38
    iget-object v9, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 39
    .line 40
    invoke-virtual {v9}, Landroid/graphics/drawable/ColorDrawable;->getAlpha()I

    .line 41
    .line 42
    .line 43
    move-result v9

    .line 44
    filled-new-array {v9, v6}, [I

    .line 45
    .line 46
    .line 47
    move-result-object v9

    .line 48
    invoke-virtual {v8, v9}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 49
    .line 50
    .line 51
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->j:Landroid/animation/ValueAnimator;

    .line 52
    .line 53
    aput-object v8, v0, v3

    .line 54
    .line 55
    invoke-direct {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s(F)Landroid/animation/ValueAnimator;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    aput-object v3, v0, v2

    .line 60
    .line 61
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->k:Landroid/animation/ValueAnimator;

    .line 62
    .line 63
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->cancel()V

    .line 64
    .line 65
    .line 66
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->k:Landroid/animation/ValueAnimator;

    .line 67
    .line 68
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 69
    .line 70
    invoke-virtual {v3}, Ltot;->getAlpha()I

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    filled-new-array {v3, v6}, [I

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    invoke-virtual {v2, v3}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 79
    .line 80
    .line 81
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->k:Landroid/animation/ValueAnimator;

    .line 82
    .line 83
    aput-object v2, v0, v1

    .line 84
    .line 85
    invoke-direct {p0, v5}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u(F)Landroid/animation/ValueAnimator;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    aput-object v1, v0, v4

    .line 90
    .line 91
    const/4 v1, 0x5

    .line 92
    invoke-direct {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v(F)Landroid/animation/ValueAnimator;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    aput-object v2, v0, v1

    .line 97
    .line 98
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 99
    .line 100
    .line 101
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->F:Landroid/view/animation/AccelerateInterpolator;

    .line 102
    .line 103
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_0
    new-array v0, v4, [Landroid/animation/Animator;

    .line 108
    .line 109
    invoke-direct {p0, v5}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->r(F)Landroid/animation/ValueAnimator;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    aput-object v4, v0, v6

    .line 114
    .line 115
    invoke-direct {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u(F)Landroid/animation/ValueAnimator;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    aput-object v4, v0, v3

    .line 120
    .line 121
    invoke-direct {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t(F)Landroid/animation/ValueAnimator;

    .line 122
    .line 123
    .line 124
    move-result-object v3

    .line 125
    aput-object v3, v0, v2

    .line 126
    .line 127
    invoke-direct {p0, v7}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v(F)Landroid/animation/ValueAnimator;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    aput-object v2, v0, v1

    .line 132
    .line 133
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 134
    .line 135
    .line 136
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->G:Landroid/view/animation/DecelerateInterpolator;

    .line 137
    .line 138
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 139
    .line 140
    .line 141
    :goto_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->H:Landroid/animation/Animator$AnimatorListener;

    .line 142
    .line 143
    invoke-virtual {p1, v0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 144
    .line 145
    .line 146
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->E:Landroid/animation/Animator;

    .line 147
    .line 148
    :cond_1
    return-object p1
.end method

.method protected final onFinishInflate()V
    .locals 8

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onFinishInflate()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getRootView()Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Landroid/view/View;->getOverlay()Landroid/view/ViewOverlay;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->v:Landroid/view/ViewOverlay;

    .line 13
    .line 14
    const v0, 0x7f0b024a

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->findViewById(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->s:Landroid/view/View;

    .line 22
    .line 23
    const v0, 0x7f0b024b

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->findViewById(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Landroid/widget/TextView;

    .line 31
    .line 32
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 33
    .line 34
    const v0, 0x7f0b024c

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->findViewById(I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Landroid/widget/ImageView;

    .line 42
    .line 43
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 44
    .line 45
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getResources()Landroid/content/res/Resources;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    const/high16 v1, 0x10e0000

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    div-int/lit8 v1, v0, 0x2

    .line 56
    .line 57
    new-instance v2, Landroid/view/animation/AccelerateInterpolator;

    .line 58
    .line 59
    invoke-direct {v2}, Landroid/view/animation/AccelerateInterpolator;-><init>()V

    .line 60
    .line 61
    .line 62
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->F:Landroid/view/animation/AccelerateInterpolator;

    .line 63
    .line 64
    new-instance v2, Landroid/view/animation/DecelerateInterpolator;

    .line 65
    .line 66
    invoke-direct {v2}, Landroid/view/animation/DecelerateInterpolator;-><init>()V

    .line 67
    .line 68
    .line 69
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->G:Landroid/view/animation/DecelerateInterpolator;

    .line 70
    .line 71
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getContext()Landroid/content/Context;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    const/4 v3, 0x0

    .line 76
    new-array v4, v3, [I

    .line 77
    .line 78
    invoke-static {v2}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    const v5, 0x7f0600ed

    .line 83
    .line 84
    .line 85
    invoke-interface {v2, v5}, Lnin;->c(I)Landroid/content/res/ColorStateList;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    invoke-virtual {v2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 90
    .line 91
    .line 92
    move-result v5

    .line 93
    invoke-virtual {v2, v4, v5}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    iput v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->o:I

    .line 98
    .line 99
    new-instance v2, Landroid/graphics/ColorMatrix;

    .line 100
    .line 101
    invoke-direct {v2}, Landroid/graphics/ColorMatrix;-><init>()V

    .line 102
    .line 103
    .line 104
    const/4 v4, 0x0

    .line 105
    invoke-virtual {v2, v4}, Landroid/graphics/ColorMatrix;->setSaturation(F)V

    .line 106
    .line 107
    .line 108
    new-instance v4, Landroid/graphics/ColorMatrix;

    .line 109
    .line 110
    invoke-direct {v4}, Landroid/graphics/ColorMatrix;-><init>()V

    .line 111
    .line 112
    .line 113
    const/high16 v5, 0x3f800000    # 1.0f

    .line 114
    .line 115
    invoke-virtual {v4, v5, v5, v5, v5}, Landroid/graphics/ColorMatrix;->setScale(FFFF)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v4, v2}, Landroid/graphics/ColorMatrix;->preConcat(Landroid/graphics/ColorMatrix;)V

    .line 119
    .line 120
    .line 121
    new-instance v2, Landroid/graphics/ColorMatrixColorFilter;

    .line 122
    .line 123
    invoke-direct {v2, v4}, Landroid/graphics/ColorMatrixColorFilter;-><init>(Landroid/graphics/ColorMatrix;)V

    .line 124
    .line 125
    .line 126
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->r:Landroid/graphics/ColorFilter;

    .line 127
    .line 128
    new-instance v2, Ltou;

    .line 129
    .line 130
    const/16 v4, 0x20

    .line 131
    .line 132
    invoke-direct {p0, v4}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->q(I)I

    .line 133
    .line 134
    .line 135
    move-result v4

    .line 136
    int-to-float v4, v4

    .line 137
    const/16 v5, 0x40

    .line 138
    .line 139
    invoke-direct {p0, v5}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->q(I)I

    .line 140
    .line 141
    .line 142
    move-result v5

    .line 143
    int-to-float v5, v5

    .line 144
    invoke-direct {v2, v4, v5}, Ltou;-><init>(FF)V

    .line 145
    .line 146
    .line 147
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 148
    .line 149
    const/4 v2, 0x2

    .line 150
    new-array v4, v2, [F

    .line 151
    .line 152
    fill-array-data v4, :array_0

    .line 153
    .line 154
    .line 155
    const-string v5, "alpha"

    .line 156
    .line 157
    invoke-static {p0, v5, v4}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    iput-object v4, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->h:Landroid/animation/ValueAnimator;

    .line 162
    .line 163
    int-to-long v6, v0

    .line 164
    invoke-virtual {v4, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 165
    .line 166
    .line 167
    new-array v0, v2, [F

    .line 168
    .line 169
    fill-array-data v0, :array_1

    .line 170
    .line 171
    .line 172
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->i:Landroid/animation/ValueAnimator;

    .line 177
    .line 178
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->L:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 179
    .line 180
    invoke-virtual {v0, v4}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 181
    .line 182
    .line 183
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->i:Landroid/animation/ValueAnimator;

    .line 184
    .line 185
    invoke-virtual {v0, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 186
    .line 187
    .line 188
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u:Landroid/graphics/drawable/ColorDrawable;

    .line 189
    .line 190
    filled-new-array {v3, v3}, [I

    .line 191
    .line 192
    .line 193
    move-result-object v4

    .line 194
    invoke-static {v0, v5, v4}, Landroid/animation/ObjectAnimator;->ofInt(Ljava/lang/Object;Ljava/lang/String;[I)Landroid/animation/ObjectAnimator;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->j:Landroid/animation/ValueAnimator;

    .line 199
    .line 200
    invoke-virtual {v0, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 201
    .line 202
    .line 203
    filled-new-array {v3, v3}, [I

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 208
    .line 209
    invoke-static {v3, v5, v0}, Landroid/animation/ObjectAnimator;->ofInt(Ljava/lang/Object;Ljava/lang/String;[I)Landroid/animation/ObjectAnimator;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->k:Landroid/animation/ValueAnimator;

    .line 214
    .line 215
    invoke-virtual {v0, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 216
    .line 217
    .line 218
    new-array v0, v2, [F

    .line 219
    .line 220
    fill-array-data v0, :array_2

    .line 221
    .line 222
    .line 223
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->l:Landroid/animation/ValueAnimator;

    .line 228
    .line 229
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->K:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 230
    .line 231
    invoke-virtual {v0, v3}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 232
    .line 233
    .line 234
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->l:Landroid/animation/ValueAnimator;

    .line 235
    .line 236
    invoke-virtual {v0, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 237
    .line 238
    .line 239
    new-array v0, v2, [F

    .line 240
    .line 241
    fill-array-data v0, :array_3

    .line 242
    .line 243
    .line 244
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->m:Landroid/animation/ValueAnimator;

    .line 249
    .line 250
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->J:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 251
    .line 252
    invoke-virtual {v0, v3}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 253
    .line 254
    .line 255
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->m:Landroid/animation/ValueAnimator;

    .line 256
    .line 257
    int-to-long v3, v1

    .line 258
    invoke-virtual {v0, v3, v4}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 259
    .line 260
    .line 261
    new-array v0, v2, [F

    .line 262
    .line 263
    fill-array-data v0, :array_4

    .line 264
    .line 265
    .line 266
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->n:Landroid/animation/ValueAnimator;

    .line 271
    .line 272
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->I:Landroid/animation/ValueAnimator$AnimatorUpdateListener;

    .line 273
    .line 274
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 275
    .line 276
    .line 277
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->n:Landroid/animation/ValueAnimator;

    .line 278
    .line 279
    invoke-virtual {p0, v3, v4}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 280
    .line 281
    .line 282
    return-void

    .line 283
    :array_0
    .array-data 4
        0x0
        0x0
    .end array-data

    .line 284
    .line 285
    .line 286
    .line 287
    .line 288
    .line 289
    .line 290
    .line 291
    :array_1
    .array-data 4
        0x0
        0x0
    .end array-data

    .line 292
    .line 293
    .line 294
    .line 295
    .line 296
    .line 297
    .line 298
    .line 299
    :array_2
    .array-data 4
        0x0
        0x0
    .end array-data

    .line 300
    .line 301
    .line 302
    .line 303
    .line 304
    .line 305
    .line 306
    .line 307
    :array_3
    .array-data 4
        0x0
        0x0
    .end array-data

    .line 308
    .line 309
    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    :array_4
    .array-data 4
        0x0
        0x0
    .end array-data
.end method

.method protected final onLayout(ZIIII)V
    .locals 6

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->C()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-super/range {p0 .. p5}, Landroid/widget/FrameLayout;->onLayout(ZIIII)V

    .line 8
    .line 9
    .line 10
    goto :goto_1

    .line 11
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 12
    .line 13
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->getWidth()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/high16 v2, 0x40000000    # 2.0f

    .line 18
    .line 19
    invoke-static {v1, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-virtual {v0, v1, v2}, Landroid/widget/TextView;->measure(II)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 28
    .line 29
    invoke-virtual {v0}, Landroid/widget/TextView;->getMeasuredHeight()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-super/range {p0 .. p5}, Landroid/widget/FrameLayout;->onLayout(ZIIII)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 37
    .line 38
    invoke-virtual {p1}, Landroid/widget/TextView;->getHeight()I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t:Landroid/widget/TextView;

    .line 43
    .line 44
    if-gt v0, p1, :cond_1

    .line 45
    .line 46
    invoke-virtual {p2, v2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    const/4 p1, 0x4

    .line 51
    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 52
    .line 53
    .line 54
    :goto_0
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 55
    .line 56
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->w(Landroid/view/View;)Landroid/graphics/Rect;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 61
    .line 62
    invoke-virtual {p1}, Ltou;->a()Landroid/graphics/Rect;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-virtual {p1, v2}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-nez p1, :cond_2

    .line 71
    .line 72
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 73
    .line 74
    iget-object v1, v0, Ltou;->a:Landroid/graphics/Rect;

    .line 75
    .line 76
    iget v3, v0, Ltou;->b:F

    .line 77
    .line 78
    iget v4, v0, Ltou;->c:F

    .line 79
    .line 80
    const/4 v5, 0x0

    .line 81
    invoke-virtual/range {v0 .. v5}, Ltou;->b(Landroid/graphics/Rect;Landroid/graphics/Rect;FFZ)V

    .line 82
    .line 83
    .line 84
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 85
    .line 86
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 87
    .line 88
    invoke-virtual {p0}, Ltou;->a()Landroid/graphics/Rect;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-virtual {p1, p0}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    .line 93
    .line 94
    .line 95
    :cond_2
    :goto_1
    return-void
.end method

.method public final p(Lucg;Z)Landroid/animation/Animator;
    .locals 2

    .line 1
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->D:Landroid/animation/Animator;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    new-instance p1, Landroid/animation/AnimatorSet;

    .line 6
    .line 7
    invoke-direct {p1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 8
    .line 9
    .line 10
    const/4 p2, 0x3

    .line 11
    new-array p2, p2, [Landroid/animation/Animator;

    .line 12
    .line 13
    const/high16 v0, 0x3f800000    # 1.0f

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->r(F)Landroid/animation/ValueAnimator;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/4 v1, 0x0

    .line 20
    aput-object v0, p2, v1

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->t(F)Landroid/animation/ValueAnimator;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/4 v1, 0x1

    .line 28
    aput-object v0, p2, v1

    .line 29
    .line 30
    const v0, 0x3f8ccccd    # 1.1f

    .line 31
    .line 32
    .line 33
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->u(F)Landroid/animation/ValueAnimator;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const/4 v1, 0x2

    .line 38
    aput-object v0, p2, v1

    .line 39
    .line 40
    invoke-virtual {p1, p2}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 41
    .line 42
    .line 43
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->G:Landroid/view/animation/DecelerateInterpolator;

    .line 44
    .line 45
    invoke-virtual {p1, p2}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->D:Landroid/animation/Animator;

    .line 49
    .line 50
    :cond_0
    return-object p1
.end method
