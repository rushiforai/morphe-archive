.class final Lktz;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lkuc;


# direct methods
.method public constructor <init>(Lkuc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lktz;->a:Lkuc;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lktz;->a:Lkuc;

    .line 2
    .line 3
    iget-object p0, p0, Lkuc;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    sget-object p3, Lsnk;->Q:Lomh;

    .line 2
    .line 3
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    check-cast p3, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p3

    .line 13
    if-nez p3, :cond_2

    .line 14
    .line 15
    iget-object p0, p0, Lktz;->a:Lkuc;

    .line 16
    .line 17
    if-eqz p2, :cond_0

    .line 18
    .line 19
    move-object p1, p2

    .line 20
    :cond_0
    iget-object p2, p0, Lkuc;->b:Landroid/content/Context;

    .line 21
    .line 22
    invoke-static {p2, p1, p4}, Lkrl;->m(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 23
    .line 24
    .line 25
    move-result p3

    .line 26
    if-eqz p3, :cond_2

    .line 27
    .line 28
    invoke-static {p2}, Lkrl;->n(Landroid/content/Context;)Z

    .line 29
    .line 30
    .line 31
    move-result p3

    .line 32
    const/16 p4, 0x14

    .line 33
    .line 34
    if-eqz p3, :cond_1

    .line 35
    .line 36
    invoke-static {p2}, Lkrl;->c(Landroid/content/Context;)V

    .line 37
    .line 38
    .line 39
    new-instance p1, Lkak;

    .line 40
    .line 41
    invoke-direct {p1, p0, p4}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lkuc;->f:Lqhw;

    .line 45
    .line 46
    invoke-static {p1, p0}, Lkrl;->b(Ljava/util/function/Consumer;Lqhw;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    iget-object p3, p0, Lkuc;->d:Lrfe;

    .line 51
    .line 52
    invoke-static {p2, p1, p3}, Lkrl;->r(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lrfe;)Z

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    if-eqz p1, :cond_2

    .line 57
    .line 58
    new-instance p1, Lkak;

    .line 59
    .line 60
    invoke-direct {p1, p0, p4}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Lkuc;->f:Lqhw;

    .line 64
    .line 65
    invoke-static {p1, p0}, Lkrl;->b(Ljava/util/function/Consumer;Lqhw;)V

    .line 66
    .line 67
    .line 68
    :cond_2
    :goto_0
    return-void
.end method
