.class final Lrwh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field final synthetic a:Lrwi;


# direct methods
.method public constructor <init>(Lrwi;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrwh;->a:Lrwi;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lrwh;->a:Lrwi;

    .line 2
    .line 3
    iget-object p0, p0, Lrwi;->d:Lrwg;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lrwg;->a()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lrwh;->a:Lrwi;

    .line 2
    .line 3
    iget-object p1, p0, Lrwi;->d:Lrwg;

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Lrwi;->a:Landroid/content/Context;

    .line 8
    .line 9
    iget-object p2, p0, Lrwi;->b:Lqhw;

    .line 10
    .line 11
    new-instance p3, Lrwg;

    .line 12
    .line 13
    invoke-direct {p3, p1, p2}, Lrwg;-><init>(Landroid/content/Context;Lqhw;)V

    .line 14
    .line 15
    .line 16
    iput-object p3, p0, Lrwi;->d:Lrwg;

    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Lrwi;->d:Lrwg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lrwg;->c()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    iget-object p1, p0, Lrwg;->d:Lqzm;

    .line 27
    .line 28
    const p2, 0x7f140aaa

    .line 29
    .line 30
    .line 31
    const/4 p3, 0x0

    .line 32
    invoke-virtual {p1, p2, p3}, Lcgm;->x(IZ)Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-nez p1, :cond_2

    .line 37
    .line 38
    iget-object p1, p0, Lrwg;->b:Landroid/content/Context;

    .line 39
    .line 40
    invoke-static {p1}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-static {p1, p2}, Lrsp;->a(Landroid/content/Context;Lrrp;)Lrri;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    if-eqz p2, :cond_1

    .line 49
    .line 50
    invoke-interface {p2}, Lrri;->c()Lrxd;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    const/4 p2, 0x0

    .line 56
    :goto_0
    invoke-static {p1, p2}, Lpjh;->bF(Landroid/content/Context;Lrxd;)I

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    const/4 p2, 0x2

    .line 61
    if-ne p1, p2, :cond_2

    .line 62
    .line 63
    iget-object p0, p0, Lrwg;->c:Loyz;

    .line 64
    .line 65
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 66
    .line 67
    .line 68
    :cond_2
    return-void
.end method
