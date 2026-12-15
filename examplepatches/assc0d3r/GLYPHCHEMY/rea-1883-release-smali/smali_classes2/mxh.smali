.class abstract Lmxh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnu;


# instance fields
.field private final a:Ljava/lang/Runnable;

.field private b:Landroid/animation/Animator;

.field private c:Landroid/view/View;

.field private d:Landroid/view/View;


# direct methods
.method protected constructor <init>(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmxh;->a:Ljava/lang/Runnable;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected abstract a(Landroid/view/View;Landroid/view/View;)Landroid/animation/Animator;
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Lmxh;->b:Landroid/animation/Animator;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lmxh;->b:Landroid/animation/Animator;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lmxh;->c:Landroid/view/View;

    .line 12
    .line 13
    const/high16 v2, 0x3f800000    # 1.0f

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lmxh;->c:Landroid/view/View;

    .line 21
    .line 22
    :cond_1
    iget-object v0, p0, Lmxh;->d:Landroid/view/View;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Lmxh;->d:Landroid/view/View;

    .line 30
    .line 31
    :cond_2
    return-void
.end method

.method public final c(Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmxh;->c:Landroid/view/View;

    .line 2
    .line 3
    iput-object p2, p0, Lmxh;->d:Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {p0, p2}, Lmxh;->h(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Landroid/view/View;Landroid/view/View;Ljava/lang/String;Lqge;Ljava/lang/String;Lqge;Ljava/lang/Runnable;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Lmxh;->a(Landroid/view/View;Landroid/view/View;)Landroid/animation/Animator;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    iput-object p3, p0, Lmxh;->b:Landroid/animation/Animator;

    .line 6
    .line 7
    if-eqz p3, :cond_0

    .line 8
    .line 9
    new-instance p4, Lmxg;

    .line 10
    .line 11
    invoke-direct {p4, p0, p1, p2, p7}, Lmxg;-><init>(Lmxh;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p3, p4}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lmxh;->b:Landroid/animation/Animator;

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/animation/Animator;->start()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-eqz p7, :cond_1

    .line 24
    .line 25
    invoke-interface {p7}, Ljava/lang/Runnable;->run()V

    .line 26
    .line 27
    .line 28
    :cond_1
    invoke-virtual {p0, p1, p2}, Lmxh;->f(Landroid/view/View;Landroid/view/View;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    const/4 p0, 0x1

    .line 32
    return p0
.end method

.method public final e(Landroid/view/View;Landroid/view/View;Ljava/lang/String;Lqge;Ljava/lang/String;Lqge;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p4, p6}, Lmxh;->i(Landroid/view/View;Lqge;Lqge;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method protected f(Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lmxh;->b:Landroid/animation/Animator;

    .line 3
    .line 4
    iput-object p1, p0, Lmxh;->c:Landroid/view/View;

    .line 5
    .line 6
    iput-object p1, p0, Lmxh;->d:Landroid/view/View;

    .line 7
    .line 8
    iget-object p0, p0, Lmxh;->a:Ljava/lang/Runnable;

    .line 9
    .line 10
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method protected g(Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected h(Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected abstract i(Landroid/view/View;Lqge;Lqge;)Z
.end method
