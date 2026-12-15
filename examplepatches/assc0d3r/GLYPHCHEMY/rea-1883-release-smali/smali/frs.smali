.class public final synthetic Lfrs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvc;


# instance fields
.field public final synthetic a:Lfrt;


# direct methods
.method public synthetic constructor <init>(Lfrt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfrs;->a:Lfrt;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lmvg;Landroid/view/View;)V
    .locals 6

    .line 1
    iget-object v1, p0, Lfrs;->a:Lfrt;

    .line 2
    .line 3
    iget-boolean p0, v1, Lfrt;->a:Z

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lmvg;->k:Lmvg;

    .line 8
    .line 9
    if-ne p1, p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    instance-of p1, p0, Lkbg;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    check-cast p0, Lkbg;

    .line 20
    .line 21
    invoke-interface {p0}, Lkbg;->a()Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const v0, 0x7f14090f

    .line 36
    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    invoke-virtual {p1, v0, v2}, Lcgm;->x(IZ)Z

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    if-nez p1, :cond_0

    .line 44
    .line 45
    const-class p1, Lsgi;

    .line 46
    .line 47
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lsgi;

    .line 52
    .line 53
    invoke-interface {p0}, Lsgi;->bh()Lsgf;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    const-string p0, "super_insert_quick_paste_used"

    .line 58
    .line 59
    invoke-virtual {v5, p0}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    const-string p1, "super_insert_clipboard_promo_shown"

    .line 64
    .line 65
    invoke-virtual {v5, p1}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    const/4 p1, 0x2

    .line 70
    new-array p1, p1, [Lycb;

    .line 71
    .line 72
    aput-object p0, p1, v2

    .line 73
    .line 74
    const/4 v0, 0x1

    .line 75
    aput-object v3, p1, v0

    .line 76
    .line 77
    invoke-static {p1}, Lxku;->aK([Lycb;)Laccp;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    new-instance v0, Lfrq;

    .line 82
    .line 83
    move-object v2, p0

    .line 84
    move-object v4, p2

    .line 85
    invoke-direct/range {v0 .. v5}, Lfrq;-><init>(Lfrt;Lycb;Lycb;Landroid/view/View;Lsgf;)V

    .line 86
    .line 87
    .line 88
    sget-object p0, Lnqi;->a:Lnqi;

    .line 89
    .line 90
    invoke-virtual {p1, v0, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 91
    .line 92
    .line 93
    :cond_0
    return-void
.end method
