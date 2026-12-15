.class final Lcqg;
.super Lbnb;
.source "PG"


# instance fields
.field final synthetic a:Lcql;


# direct methods
.method public constructor <init>(Lcql;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcqg;->a:Lcql;

    .line 2
    .line 3
    invoke-direct {p0}, Lbnb;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private final j()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lcqg;->a:Lcql;

    .line 2
    .line 3
    iget-object p0, p0, Lcql;->b:Lcqb;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcqb;->i()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    const/4 v0, 0x1

    .line 12
    if-gt p0, v0, :cond_1

    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :cond_1
    return v0
.end method


# virtual methods
.method public final b(Landroid/view/View;Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Lbnb;->b(Landroid/view/View;Landroid/view/accessibility/AccessibilityEvent;)V

    .line 2
    .line 3
    .line 4
    const-string p1, "androidx.viewpager.widget.ViewPager"

    .line 5
    .line 6
    invoke-virtual {p2, p1}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lcqg;->j()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    invoke-virtual {p2, p1}, Landroid/view/accessibility/AccessibilityEvent;->setScrollable(Z)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p2}, Landroid/view/accessibility/AccessibilityEvent;->getEventType()I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    const/16 v0, 0x1000

    .line 21
    .line 22
    if-ne p1, v0, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Lcqg;->a:Lcql;

    .line 25
    .line 26
    iget-object p1, p0, Lcql;->b:Lcqb;

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Lcqb;->i()I

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    invoke-virtual {p2, p1}, Landroid/view/accessibility/AccessibilityEvent;->setItemCount(I)V

    .line 35
    .line 36
    .line 37
    iget p1, p0, Lcql;->c:I

    .line 38
    .line 39
    invoke-virtual {p2, p1}, Landroid/view/accessibility/AccessibilityEvent;->setFromIndex(I)V

    .line 40
    .line 41
    .line 42
    iget p0, p0, Lcql;->c:I

    .line 43
    .line 44
    invoke-virtual {p2, p0}, Landroid/view/accessibility/AccessibilityEvent;->setToIndex(I)V

    .line 45
    .line 46
    .line 47
    :cond_0
    return-void
.end method

.method public final c(Landroid/view/View;Lbqr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lbnb;->c(Landroid/view/View;Lbqr;)V

    .line 2
    .line 3
    .line 4
    const-string p1, "androidx.viewpager.widget.ViewPager"

    .line 5
    .line 6
    invoke-virtual {p2, p1}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lcqg;->j()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    invoke-virtual {p2, p1}, Lbqr;->A(Z)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lcqg;->a:Lcql;

    .line 17
    .line 18
    const/4 p1, 0x1

    .line 19
    invoke-virtual {p0, p1}, Lcql;->canScrollHorizontally(I)Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    const/16 p1, 0x1000

    .line 26
    .line 27
    invoke-virtual {p2, p1}, Lbqr;->g(I)V

    .line 28
    .line 29
    .line 30
    :cond_0
    const/4 p1, -0x1

    .line 31
    invoke-virtual {p0, p1}, Lcql;->canScrollHorizontally(I)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    const/16 p0, 0x2000

    .line 38
    .line 39
    invoke-virtual {p2, p0}, Lbqr;->g(I)V

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void
.end method

.method public final i(Landroid/view/View;ILandroid/os/Bundle;)Z
    .locals 1

    .line 1
    invoke-super {p0, p1, p2, p3}, Lbnb;->i(Landroid/view/View;ILandroid/os/Bundle;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 p3, 0x1

    .line 6
    if-nez p1, :cond_2

    .line 7
    .line 8
    const/16 p1, 0x1000

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    if-eq p2, p1, :cond_0

    .line 12
    .line 13
    const/16 p1, 0x2000

    .line 14
    .line 15
    if-ne p2, p1, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Lcqg;->a:Lcql;

    .line 18
    .line 19
    const/4 p1, -0x1

    .line 20
    invoke-virtual {p0, p1}, Lcql;->canScrollHorizontally(I)Z

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    iget p2, p0, Lcql;->c:I

    .line 27
    .line 28
    add-int/2addr p2, p1

    .line 29
    invoke-virtual {p0, p2}, Lcql;->l(I)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object p0, p0, Lcqg;->a:Lcql;

    .line 34
    .line 35
    invoke-virtual {p0, p3}, Lcql;->canScrollHorizontally(I)Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-eqz p1, :cond_1

    .line 40
    .line 41
    iget p1, p0, Lcql;->c:I

    .line 42
    .line 43
    add-int/2addr p1, p3

    .line 44
    invoke-virtual {p0, p1}, Lcql;->l(I)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    move p3, v0

    .line 49
    :cond_2
    :goto_0
    return p3
.end method
