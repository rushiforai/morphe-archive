.class public final Lhaf;
.super Logv;
.source "PG"


# instance fields
.field private final e:Lqxf;

.field private final f:Landroid/content/Context;

.field private g:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpnq;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Logv;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhaf;->f:Landroid/content/Context;

    .line 5
    .line 6
    invoke-interface {p2}, Lpnq;->E()Lqxf;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lhaf;->e:Lqxf;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhaf;->c()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhaf;->c()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhaf;->g:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhaf;->e:Lqxf;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Lhaf;->f:Landroid/content/Context;

    .line 10
    .line 11
    const v3, 0x7f020057

    .line 12
    .line 13
    .line 14
    invoke-static {v2, v3}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v2, v0}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-interface {v1, v0, v2, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    const/4 v0, 0x0

    .line 26
    iput-object v0, p0, Lhaf;->g:Landroid/view/View;

    .line 27
    .line 28
    return-void
.end method

.method protected final d(Landroid/view/View;Landroid/graphics/drawable/Drawable;Landroid/widget/PopupWindow$OnDismissListener;FLandroid/view/View;Landroid/view/View;[IFI)V
    .locals 2

    .line 1
    iget-object p7, p0, Lhaf;->e:Lqxf;

    .line 2
    .line 3
    if-eqz p7, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/view/ViewGroup$LayoutParams;

    .line 6
    .line 7
    const/4 v1, -0x2

    .line 8
    invoke-direct {v0, v1, v1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lhaf;->g:Landroid/view/View;

    .line 15
    .line 16
    invoke-virtual {p1, p2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, p4}, Landroid/view/View;->setElevation(F)V

    .line 20
    .line 21
    .line 22
    const/4 p2, 0x2

    .line 23
    new-array p4, p2, [I

    .line 24
    .line 25
    invoke-virtual {p6}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0, p4}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Ldtb;

    .line 33
    .line 34
    const/4 v1, 0x5

    .line 35
    invoke-direct {v0, v1}, Ldtb;-><init>(I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 39
    .line 40
    .line 41
    invoke-static {}, Lqyi;->v()Lqye;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, p6}, Lqye;->e(Landroid/view/View;)V

    .line 49
    .line 50
    .line 51
    const/16 p6, 0x1000

    .line 52
    .line 53
    invoke-virtual {v0, p6}, Lqye;->w(I)V

    .line 54
    .line 55
    .line 56
    const/4 p6, 0x0

    .line 57
    aget p6, p4, p6

    .line 58
    .line 59
    int-to-float p6, p6

    .line 60
    add-float/2addr p8, p6

    .line 61
    float-to-int p6, p8

    .line 62
    invoke-virtual {v0, p6}, Lqye;->K(I)V

    .line 63
    .line 64
    .line 65
    const/4 p6, 0x1

    .line 66
    aget p4, p4, p6

    .line 67
    .line 68
    add-int/2addr p9, p4

    .line 69
    invoke-virtual {v0, p9}, Lqye;->L(I)V

    .line 70
    .line 71
    .line 72
    iget-object p4, p0, Lhaf;->f:Landroid/content/Context;

    .line 73
    .line 74
    const p8, 0x7f020058

    .line 75
    .line 76
    .line 77
    invoke-static {p4, p8}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 78
    .line 79
    .line 80
    move-result-object p4

    .line 81
    new-instance p8, Lhae;

    .line 82
    .line 83
    invoke-direct {p8, p1}, Lhae;-><init>(Landroid/view/View;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p4, p8}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p4, p1}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iput-object p4, v0, Lqye;->c:Landroid/animation/Animator;

    .line 93
    .line 94
    invoke-virtual {v0, p6}, Lqye;->B(Z)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v0, p6}, Lqye;->o(Z)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0, p6}, Lqye;->q(Z)V

    .line 101
    .line 102
    .line 103
    new-instance p1, Lhad;

    .line 104
    .line 105
    invoke-direct {p1, p0, p5, p3}, Lhad;-><init>(Lhaf;Landroid/view/View;Landroid/widget/PopupWindow$OnDismissListener;)V

    .line 106
    .line 107
    .line 108
    iput-object p1, v0, Lqye;->d:Lqxc;

    .line 109
    .line 110
    new-instance p1, Lfmq;

    .line 111
    .line 112
    invoke-direct {p1, p0, p2}, Lfmq;-><init>(Lhaf;I)V

    .line 113
    .line 114
    .line 115
    iput-object p1, v0, Lqye;->g:Lqxh;

    .line 116
    .line 117
    new-instance p1, Lfmp;

    .line 118
    .line 119
    const/4 p2, 0x3

    .line 120
    invoke-direct {p1, p0, p2}, Lfmp;-><init>(Lhaf;I)V

    .line 121
    .line 122
    .line 123
    iput-object p1, v0, Lqye;->h:Lqxg;

    .line 124
    .line 125
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-interface {p7, p0}, Lqxf;->v(Lqyi;)V

    .line 130
    .line 131
    .line 132
    :cond_0
    return-void
.end method
