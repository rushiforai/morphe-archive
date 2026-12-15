.class public final Looh;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Look;

.field private b:Z


# direct methods
.method public constructor <init>(Look;)V
    .locals 0

    .line 1
    iput-object p1, p0, Looh;->a:Look;

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onAnimationCancel(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    const-string v0, "animation"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x1

    .line 7
    iput-boolean p1, p0, Looh;->b:Z

    .line 8
    .line 9
    return-void
.end method

.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 2

    .line 1
    const-string v0, "animation"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Looh;->a:Look;

    .line 7
    .line 8
    iget-object v1, v0, Look;->l:Landroid/animation/ValueAnimator;

    .line 9
    .line 10
    if-ne v1, p1, :cond_0

    .line 11
    .line 12
    invoke-static {v0}, Look;->g(Look;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-boolean p0, p0, Looh;->b:Z

    .line 16
    .line 17
    if-nez p0, :cond_1

    .line 18
    .line 19
    iget-boolean p0, v0, Look;->m:Z

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x0

    .line 24
    iput-boolean p0, v0, Look;->m:Z

    .line 25
    .line 26
    iget-boolean p0, v0, Look;->n:Z

    .line 27
    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    iget-object p0, v0, Look;->b:Lqxf;

    .line 31
    .line 32
    iget-object p1, v0, Look;->k:Loqm;

    .line 33
    .line 34
    invoke-interface {p0, p1}, Lqxf;->A(Landroid/view/View;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_1

    .line 39
    .line 40
    invoke-interface {p0, p1}, Lqxf;->h(Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-void
.end method
