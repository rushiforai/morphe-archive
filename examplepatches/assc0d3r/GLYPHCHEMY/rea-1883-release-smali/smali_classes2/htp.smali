.class final Lhtp;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Z

.field final synthetic b:Landroid/view/View;

.field final synthetic c:I

.field final synthetic d:Lhtt;


# direct methods
.method public constructor <init>(Lhtt;ZLandroid/view/View;I)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Lhtp;->a:Z

    .line 2
    .line 3
    iput-object p3, p0, Lhtp;->b:Landroid/view/View;

    .line 4
    .line 5
    iput p4, p0, Lhtp;->c:I

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lhtp;->d:Lhtt;

    .line 11
    .line 12
    invoke-direct {p0}, Landroid/animation/AnimatorListenerAdapter;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 2

    .line 1
    iget-boolean p1, p0, Lhtp;->a:Z

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lhtp;->d:Lhtt;

    .line 6
    .line 7
    iget-object v0, p0, Lhtp;->b:Landroid/view/View;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lhtt;->X(Landroid/view/View;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-virtual {v0, v1}, Landroid/view/View;->setActivated(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, v0, v1}, Lhtt;->D(Landroid/view/View;Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object p1, p0, Lhtp;->d:Lhtt;

    .line 23
    .line 24
    iget-object v0, p1, Lhtt;->h:Ljava/util/Set;

    .line 25
    .line 26
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_1

    .line 31
    .line 32
    iget p0, p0, Lhtp;->c:I

    .line 33
    .line 34
    invoke-static {v0}, Ljava/util/Collections;->max(Ljava/util/Collection;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Ljava/lang/Integer;

    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-ne p0, v0, :cond_1

    .line 45
    .line 46
    iget-object p0, p1, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 47
    .line 48
    invoke-virtual {p1, p0}, Lhtt;->K(Landroid/support/v7/widget/RecyclerView;)V

    .line 49
    .line 50
    .line 51
    :cond_1
    return-void
.end method
