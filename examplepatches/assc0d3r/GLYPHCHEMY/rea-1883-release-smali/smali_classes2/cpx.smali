.class final Lcpx;
.super Lbnb;
.source "PG"


# instance fields
.field final synthetic a:Lcqa;


# direct methods
.method public constructor <init>(Lcqa;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcpx;->a:Lcqa;

    .line 5
    .line 6
    invoke-direct {p0}, Lbnb;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(Landroid/view/View;Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lbnb;->b(Landroid/view/View;Landroid/view/accessibility/AccessibilityEvent;)V

    .line 2
    .line 3
    .line 4
    const-class p0, Lcql;

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p2, p0}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final c(Landroid/view/View;Lbqr;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Lbnb;->c(Landroid/view/View;Lbqr;)V

    .line 2
    .line 3
    .line 4
    const-class p1, Lcql;

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-virtual {p2, p1}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lcpx;->a:Lcqa;

    .line 14
    .line 15
    iget-object p1, p0, Lcqa;->b:Lcqb;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p1}, Lcqb;->i()I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    const/4 v1, 0x1

    .line 25
    if-le p1, v1, :cond_0

    .line 26
    .line 27
    move v0, v1

    .line 28
    :cond_0
    invoke-virtual {p2, v0}, Lbqr;->A(Z)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Lcqa;->b:Lcqb;

    .line 32
    .line 33
    if-eqz p1, :cond_1

    .line 34
    .line 35
    iget v0, p0, Lcqa;->c:I

    .line 36
    .line 37
    if-ltz v0, :cond_1

    .line 38
    .line 39
    invoke-virtual {p1}, Lcqb;->i()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    add-int/lit8 p1, p1, -0x1

    .line 44
    .line 45
    if-ge v0, p1, :cond_1

    .line 46
    .line 47
    const/16 p1, 0x1000

    .line 48
    .line 49
    invoke-virtual {p2, p1}, Lbqr;->g(I)V

    .line 50
    .line 51
    .line 52
    :cond_1
    iget-object p1, p0, Lcqa;->b:Lcqb;

    .line 53
    .line 54
    if-eqz p1, :cond_2

    .line 55
    .line 56
    iget p0, p0, Lcqa;->c:I

    .line 57
    .line 58
    if-lez p0, :cond_2

    .line 59
    .line 60
    invoke-virtual {p1}, Lcqb;->i()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-ge p0, p1, :cond_2

    .line 65
    .line 66
    const/16 p0, 0x2000

    .line 67
    .line 68
    invoke-virtual {p2, p0}, Lbqr;->g(I)V

    .line 69
    .line 70
    .line 71
    :cond_2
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
    iget-object p0, p0, Lcpx;->a:Lcqa;

    .line 18
    .line 19
    iget-object p1, p0, Lcqa;->b:Lcqb;

    .line 20
    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    iget p2, p0, Lcqa;->c:I

    .line 24
    .line 25
    if-lez p2, :cond_1

    .line 26
    .line 27
    invoke-virtual {p1}, Lcqb;->i()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-ge p2, p1, :cond_1

    .line 32
    .line 33
    iget p1, p0, Lcqa;->c:I

    .line 34
    .line 35
    add-int/lit8 p1, p1, -0x1

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Lcqa;->fj(I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object p0, p0, Lcpx;->a:Lcqa;

    .line 42
    .line 43
    iget-object p1, p0, Lcqa;->b:Lcqb;

    .line 44
    .line 45
    if-eqz p1, :cond_1

    .line 46
    .line 47
    iget p2, p0, Lcqa;->c:I

    .line 48
    .line 49
    if-ltz p2, :cond_1

    .line 50
    .line 51
    invoke-virtual {p1}, Lcqb;->i()I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    add-int/lit8 p1, p1, -0x1

    .line 56
    .line 57
    if-ge p2, p1, :cond_1

    .line 58
    .line 59
    iget p1, p0, Lcqa;->c:I

    .line 60
    .line 61
    add-int/2addr p1, p3

    .line 62
    invoke-virtual {p0, p1}, Lcqa;->fj(I)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    move p3, v0

    .line 67
    :cond_2
    :goto_0
    return p3
.end method
