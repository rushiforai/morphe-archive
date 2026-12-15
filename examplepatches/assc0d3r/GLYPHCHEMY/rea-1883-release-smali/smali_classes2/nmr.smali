.class public final Lnmr;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lqxf;

.field final synthetic b:Landroid/view/View;

.field final synthetic c:I

.field final synthetic d:I

.field final synthetic e:Z


# direct methods
.method public constructor <init>(Lqxf;Landroid/view/View;IIZ)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnmr;->a:Lqxf;

    .line 2
    .line 3
    iput-object p2, p0, Lnmr;->b:Landroid/view/View;

    .line 4
    .line 5
    iput p3, p0, Lnmr;->c:I

    .line 6
    .line 7
    iput p4, p0, Lnmr;->d:I

    .line 8
    .line 9
    iput-boolean p5, p0, Lnmr;->e:Z

    .line 10
    .line 11
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lnmr;->a:Lqxf;

    .line 2
    .line 3
    iget-object p0, p0, Lnmr;->b:Landroid/view/View;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-interface {p1, p0, v0, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final onAnimationStart(Landroid/animation/Animator;)V
    .locals 2

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lnmr;->b:Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Lqye;->F(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lnmr;->a:Lqxf;

    .line 11
    .line 12
    invoke-interface {v0}, Lqxf;->a()Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p1, v1}, Lqye;->e(Landroid/view/View;)V

    .line 17
    .line 18
    .line 19
    const v1, 0x8100

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1, v1}, Lqye;->w(I)V

    .line 23
    .line 24
    .line 25
    iget v1, p0, Lnmr;->c:I

    .line 26
    .line 27
    invoke-virtual {p1, v1}, Lqye;->K(I)V

    .line 28
    .line 29
    .line 30
    iget v1, p0, Lnmr;->d:I

    .line 31
    .line 32
    invoke-virtual {p1, v1}, Lqye;->L(I)V

    .line 33
    .line 34
    .line 35
    iget-boolean p0, p0, Lnmr;->e:Z

    .line 36
    .line 37
    invoke-virtual {p1, p0}, Lqye;->x(Z)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1}, Lqye;->c()Lqyi;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-interface {v0, p0}, Lqxf;->v(Lqyi;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method
