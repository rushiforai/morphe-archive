.class public final Lnmz;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lnmv;


# direct methods
.method public constructor <init>(Lnmv;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnmz;->a:Lnmv;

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
    .locals 0

    .line 1
    iget-object p0, p0, Lnmz;->a:Lnmv;

    .line 2
    .line 3
    iget-object p0, p0, Lnmv;->a:Landroid/view/View;

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final onAnimationStart(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lnmz;->a:Lnmv;

    .line 2
    .line 3
    iget-object p1, p0, Lnmv;->f:Landroid/view/View;

    .line 4
    .line 5
    const/16 v0, 0x8

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 8
    .line 9
    .line 10
    iget-boolean v0, p0, Lnmv;->b:Z

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    const/4 v0, 0x1

    .line 15
    iput-boolean v0, p0, Lnmv;->b:Z

    .line 16
    .line 17
    iget-object v0, p0, Lnmv;->g:Ljava/lang/Runnable;

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-static {p1}, Lpvp;->a(Landroid/content/Context;)I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    invoke-virtual {p0, p1}, Lnmv;->a(I)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lnmv;->c:Lpvo;

    .line 34
    .line 35
    if-nez p1, :cond_1

    .line 36
    .line 37
    new-instance p1, Lnmu;

    .line 38
    .line 39
    invoke-direct {p1, p0}, Lnmu;-><init>(Lnmv;)V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Lnmv;->c:Lpvo;

    .line 43
    .line 44
    iget-object p0, p0, Lnmv;->c:Lpvo;

    .line 45
    .line 46
    sget-object p1, Lyav;->a:Lyav;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lpvo;->c(Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    :cond_1
    return-void
.end method
