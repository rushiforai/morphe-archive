.class final Lkse;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lksf;


# direct methods
.method public constructor <init>(Lksf;I)V
    .locals 0

    .line 12
    iput p2, p0, Lkse;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lkse;->a:Lksf;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lksf;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lkse;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkse;->a:Lksf;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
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
    .locals 1

    .line 1
    iget p3, p0, Lkse;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lkse;->a:Lksf;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p3, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lksf;->a(Z)Lsmm;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_1

    .line 13
    .line 14
    invoke-interface {p0, p1, p2}, Lsmm;->m(Lqgi;Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iput-boolean v0, p0, Lksf;->h:Z

    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 3

    .line 1
    iget p1, p0, Lkse;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lkse;->a:Lksf;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p1, :cond_3

    .line 7
    .line 8
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object v1, p0, Lksf;->d:Lmsa;

    .line 13
    .line 14
    sget-object v2, Lmsa;->c:Lmsa;

    .line 15
    .line 16
    if-ne v1, v2, :cond_0

    .line 17
    .line 18
    if-eq p1, v2, :cond_0

    .line 19
    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    iput-object p1, p0, Lksf;->d:Lmsa;

    .line 24
    .line 25
    iget-object p0, p0, Lksf;->m:Ladxy;

    .line 26
    .line 27
    sget-object p1, Lkrx;->a:Lxhg;

    .line 28
    .line 29
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object p1, Lsna;->c:Lsna;

    .line 32
    .line 33
    check-cast p0, Lkrx;

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lkrx;->q(Lsna;)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_0
    iget-boolean v1, p0, Lksf;->e:Z

    .line 40
    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    iget-boolean p1, p0, Lksf;->g:Z

    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lksf;->g(Z)Z

    .line 46
    .line 47
    .line 48
    iput-boolean v0, p0, Lksf;->e:Z

    .line 49
    .line 50
    invoke-static {p0}, Lksf;->h(Lksf;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    if-ne p1, v2, :cond_2

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Lksf;->a(Z)Lsmm;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    if-eqz p1, :cond_2

    .line 61
    .line 62
    invoke-interface {p1, p2, p3}, Lsmm;->x(Lqgi;Landroid/view/View;)V

    .line 63
    .line 64
    .line 65
    :cond_2
    :goto_0
    new-instance p1, Liec;

    .line 66
    .line 67
    const/16 p2, 0x14

    .line 68
    .line 69
    invoke-direct {p1, p2}, Liec;-><init>(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p0, p1}, Lksf;->c(Ljava/util/function/Consumer;)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_3
    const/4 p1, 0x1

    .line 77
    iput-boolean p1, p0, Lksf;->h:Z

    .line 78
    .line 79
    iget-boolean p1, p0, Lksf;->f:Z

    .line 80
    .line 81
    if-eqz p1, :cond_4

    .line 82
    .line 83
    iget-boolean p1, p0, Lksf;->g:Z

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Lksf;->g(Z)Z

    .line 86
    .line 87
    .line 88
    iput-boolean v0, p0, Lksf;->f:Z

    .line 89
    .line 90
    invoke-static {p0}, Lksf;->h(Lksf;)V

    .line 91
    .line 92
    .line 93
    :cond_4
    new-instance p1, Lglp;

    .line 94
    .line 95
    const/4 p2, 0x6

    .line 96
    invoke-direct {p1, p2}, Lglp;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, p1}, Lksf;->c(Ljava/util/function/Consumer;)V

    .line 100
    .line 101
    .line 102
    :goto_1
    return-void
.end method

.method public final synthetic gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method
