.class public final Lfnc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqxf;

.field public final c:Lqhw;

.field public final d:Ljava/lang/Runnable;

.field public e:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerAlToolbarFeedbackHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfnc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqxf;Lqhw;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfnc;->b:Lqxf;

    .line 5
    .line 6
    iput-object p2, p0, Lfnc;->c:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Lfnc;->d:Ljava/lang/Runnable;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfnc;->e:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lfnc;->b:Lqxf;

    .line 7
    .line 8
    invoke-interface {v2, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lfnc;->e:Landroid/view/View;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-interface {v2, v0, v1, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iput-object v1, p0, Lfnc;->e:Landroid/view/View;

    .line 21
    .line 22
    return-void
.end method

.method public final b(Landroid/view/View;Landroid/view/View;IIZ)V
    .locals 8

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p2, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p2, v0}, Landroid/view/View;->setClickable(Z)V

    .line 6
    .line 7
    .line 8
    const v1, 0x7f0b0323

    .line 9
    .line 10
    .line 11
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    move-object v3, v1

    .line 16
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 17
    .line 18
    const v1, 0x7f0b0322

    .line 19
    .line 20
    .line 21
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    move-object v4, v1

    .line 26
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 27
    .line 28
    new-instance v1, Lfdn;

    .line 29
    .line 30
    const/4 v6, 0x6

    .line 31
    move-object v2, p0

    .line 32
    move-object v5, p2

    .line 33
    invoke-direct/range {v1 .. v6}, Lfdn;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v3, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 37
    .line 38
    .line 39
    new-instance v1, Lfdn;

    .line 40
    .line 41
    const/4 v6, 0x7

    .line 42
    move-object v7, v4

    .line 43
    move-object v4, v3

    .line 44
    move-object v3, v7

    .line 45
    invoke-direct/range {v1 .. v6}, Lfdn;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    move-object v4, v3

    .line 49
    invoke-virtual {v4, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 50
    .line 51
    .line 52
    iput-object v5, v2, Lfnc;->e:Landroid/view/View;

    .line 53
    .line 54
    new-instance p0, Lfbq;

    .line 55
    .line 56
    const/4 p2, 0x2

    .line 57
    invoke-direct {p0, v2, p2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-static {}, Lqyi;->v()Lqye;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    if-eqz p5, :cond_0

    .line 65
    .line 66
    invoke-virtual {p2}, Lqye;->M()V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    invoke-virtual {p2}, Lqye;->U()V

    .line 71
    .line 72
    .line 73
    :goto_0
    iget-object v1, v2, Lfnc;->b:Lqxf;

    .line 74
    .line 75
    invoke-virtual {p2, p1}, Lqye;->e(Landroid/view/View;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p2, v5}, Lqye;->F(Landroid/view/View;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p2}, Lqye;->R()V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p2, v0}, Lqye;->z(Z)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p2, p3}, Lqye;->K(I)V

    .line 88
    .line 89
    .line 90
    if-eqz p5, :cond_1

    .line 91
    .line 92
    neg-int p4, p4

    .line 93
    :cond_1
    invoke-virtual {p2, p4}, Lqye;->L(I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p2, v0}, Lqye;->B(Z)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p2, v0}, Lqye;->o(Z)V

    .line 100
    .line 101
    .line 102
    new-instance p3, Lfnb;

    .line 103
    .line 104
    invoke-direct {p3, v2, p1, p0}, Lfnb;-><init>(Lfnc;Landroid/view/View;Landroid/view/View$OnLayoutChangeListener;)V

    .line 105
    .line 106
    .line 107
    iput-object p3, p2, Lqye;->d:Lqxc;

    .line 108
    .line 109
    invoke-virtual {p2}, Lqye;->c()Lqyi;

    .line 110
    .line 111
    .line 112
    move-result-object p2

    .line 113
    invoke-interface {v1, p2}, Lqxf;->v(Lqyi;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1, p0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 117
    .line 118
    .line 119
    return-void
.end method
