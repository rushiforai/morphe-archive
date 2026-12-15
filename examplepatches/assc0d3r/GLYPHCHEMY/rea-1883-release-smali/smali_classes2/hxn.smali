.class final Lhxn;
.super Lbsa;
.source "PG"


# instance fields
.field final synthetic f:Lhxp;


# direct methods
.method public constructor <init>(Lhxp;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhxn;->f:Lhxp;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lbsa;-><init>(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final j(FF)I
    .locals 2

    .line 1
    iget-object p0, p0, Lhxn;->f:Lhxp;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhxp;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/high16 v1, -0x80000000

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lhxp;->d:Landroid/graphics/Rect;

    .line 12
    .line 13
    float-to-int p1, p1

    .line 14
    float-to-int p2, p2

    .line 15
    invoke-virtual {v0, p1, p2}, Landroid/graphics/Rect;->contains(II)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object p0, p0, Lhxp;->e:Landroid/graphics/Rect;

    .line 24
    .line 25
    invoke-virtual {p0, p1, p2}, Landroid/graphics/Rect;->contains(II)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    const/4 v1, 0x2

    .line 32
    :cond_1
    :goto_0
    return v1
.end method

.method protected final m(Ljava/util/List;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhxn;->f:Lhxp;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhxp;->f()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x2

    .line 18
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method protected final o(ILandroid/view/accessibility/AccessibilityEvent;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lhxn;->f:Lhxp;

    .line 2
    .line 3
    iget-object p0, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x1

    .line 10
    if-ne p1, v0, :cond_0

    .line 11
    .line 12
    const p1, 0x7f141700

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const p1, 0x7f1416ff

    .line 17
    .line 18
    .line 19
    :goto_0
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {p2, p0}, Landroid/view/accessibility/AccessibilityEvent;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    const-class p0, Landroid/widget/Button;

    .line 27
    .line 28
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-virtual {p2, p0}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method protected final q(ILbqr;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lhxn;->f:Lhxp;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhxp;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    if-ne p1, v3, :cond_0

    .line 10
    .line 11
    move p1, v3

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move p1, v2

    .line 14
    :goto_0
    if-eqz v1, :cond_2

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Lhxp;->h()Z

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-eqz v4, :cond_2

    .line 23
    .line 24
    goto :goto_1

    .line 25
    :cond_1
    invoke-virtual {v0}, Lhxp;->g()Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-eqz v4, :cond_2

    .line 30
    .line 31
    :goto_1
    move v2, v3

    .line 32
    :cond_2
    if-eq v3, p1, :cond_3

    .line 33
    .line 34
    const v3, 0x7f1416ff

    .line 35
    .line 36
    .line 37
    goto :goto_2

    .line 38
    :cond_3
    const v3, 0x7f141700

    .line 39
    .line 40
    .line 41
    :goto_2
    if-eqz p1, :cond_4

    .line 42
    .line 43
    iget-object p1, v0, Lhxp;->b:Landroid/graphics/Rect;

    .line 44
    .line 45
    goto :goto_3

    .line 46
    :cond_4
    iget-object p1, v0, Lhxp;->c:Landroid/graphics/Rect;

    .line 47
    .line 48
    :goto_3
    iget-object v0, v0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 49
    .line 50
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {v0, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {p2, v0}, Lbqr;->u(Ljava/lang/CharSequence;)V

    .line 59
    .line 60
    .line 61
    const-class v0, Landroid/widget/Button;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-virtual {p2, v0}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p2, v1}, Lbqr;->x(Z)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p2, v2}, Lbqr;->w(Z)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p2, v2}, Lbqr;->r(Z)V

    .line 77
    .line 78
    .line 79
    if-eqz v2, :cond_5

    .line 80
    .line 81
    const/16 v0, 0x10

    .line 82
    .line 83
    invoke-virtual {p2, v0}, Lbqr;->g(I)V

    .line 84
    .line 85
    .line 86
    :cond_5
    invoke-virtual {p1}, Landroid/graphics/Rect;->isEmpty()Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eqz v0, :cond_6

    .line 91
    .line 92
    sget-object p1, Lhxp;->a:Landroid/graphics/Rect;

    .line 93
    .line 94
    :cond_6
    invoke-virtual {p0, p2, p1}, Lbsa;->s(Lbqr;Landroid/graphics/Rect;)V

    .line 95
    .line 96
    .line 97
    return-void
.end method

.method public final w(IILandroid/os/Bundle;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhxn;->f:Lhxp;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhxp;->f()Z

    .line 4
    .line 5
    .line 6
    move-result p3

    .line 7
    if-eqz p3, :cond_1

    .line 8
    .line 9
    const/16 p3, 0x10

    .line 10
    .line 11
    if-ne p2, p3, :cond_1

    .line 12
    .line 13
    const/4 p2, 0x1

    .line 14
    if-ne p1, p2, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lhxp;->k()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p2, 0x2

    .line 22
    if-ne p1, p2, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Lhxp;->i()Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method
