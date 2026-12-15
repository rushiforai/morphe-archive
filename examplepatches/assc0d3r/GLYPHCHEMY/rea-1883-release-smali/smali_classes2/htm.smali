.class final Lhtm;
.super Landroid/animation/AnimatorListenerAdapter;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/material/button/MaterialButton;

.field final synthetic b:Lbwe;

.field final synthetic c:Z

.field final synthetic d:Lhtt;


# direct methods
.method public constructor <init>(Lhtt;Lcom/google/android/material/button/MaterialButton;Lbwe;Z)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhtm;->a:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    iput-object p3, p0, Lhtm;->b:Lbwe;

    .line 4
    .line 5
    iput-boolean p4, p0, Lhtm;->c:Z

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lhtm;->d:Lhtt;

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
    .locals 7

    .line 1
    iget-object p1, p0, Lhtm;->d:Lhtt;

    .line 2
    .line 3
    iget-object v0, p1, Lhtt;->i:Ljava/util/Map;

    .line 4
    .line 5
    iget-object v1, p0, Lhtm;->a:Lcom/google/android/material/button/MaterialButton;

    .line 6
    .line 7
    invoke-interface {v0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Lhtm;->b:Lbwe;

    .line 11
    .line 12
    invoke-virtual {v2}, Lbvz;->d()V

    .line 13
    .line 14
    .line 15
    const/4 v2, -0x2

    .line 16
    invoke-static {v1, v2}, Lhtt;->O(Landroid/view/View;I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1}, Lcom/google/android/material/button/MaterialButton;->getParent()Landroid/view/ViewParent;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iget-object v3, p1, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 24
    .line 25
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1, v1}, Lhtt;->X(Landroid/view/View;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-boolean p0, p0, Lhtm;->c:Z

    .line 37
    .line 38
    :goto_0
    const/4 v2, 0x1

    .line 39
    if-eqz p0, :cond_1

    .line 40
    .line 41
    invoke-virtual {v1, v2}, Lcom/google/android/material/button/MaterialButton;->setActivated(Z)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, v1, v2}, Lhtt;->D(Landroid/view/View;Z)V

    .line 45
    .line 46
    .line 47
    :cond_1
    invoke-virtual {v1}, Lcom/google/android/material/button/MaterialButton;->getParent()Landroid/view/ViewParent;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-static {v4, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    const/4 v5, 0x0

    .line 56
    if-eqz v4, :cond_2

    .line 57
    .line 58
    invoke-virtual {v3, v1}, Landroid/support/v7/widget/RecyclerView;->ih(Landroid/view/View;)I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    invoke-virtual {p1, v4}, Lhtt;->V(I)Z

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    if-eqz v4, :cond_2

    .line 67
    .line 68
    move v4, v2

    .line 69
    goto :goto_1

    .line 70
    :cond_2
    move v4, v5

    .line 71
    :goto_1
    iget-boolean v6, p1, Lhtt;->j:Z

    .line 72
    .line 73
    if-eqz v6, :cond_3

    .line 74
    .line 75
    if-nez p0, :cond_3

    .line 76
    .line 77
    move p0, v2

    .line 78
    goto :goto_2

    .line 79
    :cond_3
    move p0, v5

    .line 80
    :goto_2
    invoke-virtual {v1, p0}, Lcom/google/android/material/button/MaterialButton;->setClickable(Z)V

    .line 81
    .line 82
    .line 83
    iget-boolean p0, p1, Lhtt;->j:Z

    .line 84
    .line 85
    if-eqz p0, :cond_4

    .line 86
    .line 87
    if-nez v4, :cond_4

    .line 88
    .line 89
    move v2, v5

    .line 90
    :cond_4
    const p0, 0x7f0b0699

    .line 91
    .line 92
    .line 93
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    invoke-virtual {v1, p0, v2}, Lcom/google/android/material/button/MaterialButton;->setTag(ILjava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-eqz p0, :cond_5

    .line 105
    .line 106
    invoke-virtual {p1, v3}, Lhtt;->K(Landroid/support/v7/widget/RecyclerView;)V

    .line 107
    .line 108
    .line 109
    :cond_5
    return-void
.end method
