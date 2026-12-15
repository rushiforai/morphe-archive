.class public final Lprm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxc;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lppl;I)V
    .locals 0

    .line 1
    iput p2, p0, Lprm;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lprm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lprn;I)V
    .locals 0

    .line 12
    iput p2, p0, Lprm;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lprm;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic c(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 1

    .line 1
    iget v0, p0, Lprm;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lprm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lppl;

    .line 8
    .line 9
    iget-object p0, p0, Lppl;->a:Lppk;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lppk;->f(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    check-cast p0, Lprn;

    .line 16
    .line 17
    iget-object p0, p0, Lprn;->j:Lacnd;

    .line 18
    .line 19
    invoke-virtual {p0}, Lacnd;->d()V

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 4

    .line 1
    iget v0, p0, Lprm;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lprm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lppl;

    .line 8
    .line 9
    iget-object p0, p0, Lppl;->a:Lppk;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lppk;->g(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    check-cast p0, Lprn;

    .line 16
    .line 17
    iget-object p1, p0, Lprn;->e:Landroid/view/View;

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Lprn;->j:Lacnd;

    .line 22
    .line 23
    invoke-virtual {p0}, Lacnd;->c()V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lacnd;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Landroid/content/Context;

    .line 29
    .line 30
    const-class v1, Lsgi;

    .line 31
    .line 32
    invoke-static {v0, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lsgi;

    .line 37
    .line 38
    invoke-interface {v0}, Lsgi;->bh()Lsgf;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    const-string v1, "floating_keyboard_dock_hint_tooltip"

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    new-instance v1, Losu;

    .line 49
    .line 50
    const/16 v2, 0x13

    .line 51
    .line 52
    invoke-direct {v1, v2}, Losu;-><init>(I)V

    .line 53
    .line 54
    .line 55
    sget-object v2, Lnqi;->a:Lnqi;

    .line 56
    .line 57
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    iput-object v0, p0, Lacnd;->c:Ljava/lang/Object;

    .line 62
    .line 63
    new-instance v1, Lovn;

    .line 64
    .line 65
    const/4 v3, 0x2

    .line 66
    invoke-direct {v1, p0, v0, p1, v3}, Lovn;-><init>(Lacnd;Lycb;Landroid/view/View;I)V

    .line 67
    .line 68
    .line 69
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 70
    .line 71
    .line 72
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic f(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic i(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method
