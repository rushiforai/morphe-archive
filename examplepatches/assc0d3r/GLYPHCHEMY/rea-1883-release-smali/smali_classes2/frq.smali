.class public final synthetic Lfrq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lfrt;

.field public final synthetic b:Lycb;

.field public final synthetic c:Lycb;

.field public final synthetic d:Landroid/view/View;

.field public final synthetic e:Lsgf;


# direct methods
.method public synthetic constructor <init>(Lfrt;Lycb;Lycb;Landroid/view/View;Lsgf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfrq;->a:Lfrt;

    .line 5
    .line 6
    iput-object p2, p0, Lfrq;->b:Lycb;

    .line 7
    .line 8
    iput-object p3, p0, Lfrq;->c:Lycb;

    .line 9
    .line 10
    iput-object p4, p0, Lfrq;->d:Landroid/view/View;

    .line 11
    .line 12
    iput-object p5, p0, Lfrq;->e:Lsgf;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p0, Lfrq;->b:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lsft;

    .line 8
    .line 9
    iget-object v1, p0, Lfrq;->c:Lycb;

    .line 10
    .line 11
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Lsft;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Lsft;->b()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v0, 0x0

    .line 25
    :goto_0
    iget-object v2, p0, Lfrq;->a:Lfrt;

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    invoke-virtual {v1}, Lsft;->b()I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    const/4 v4, 0x3

    .line 35
    if-lt v1, v4, :cond_1

    .line 36
    .line 37
    iput-boolean v3, v2, Lfrt;->a:Z

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    if-eqz v0, :cond_2

    .line 41
    .line 42
    iget-object v0, p0, Lfrq;->e:Lsgf;

    .line 43
    .line 44
    iget-object p0, p0, Lfrq;->d:Landroid/view/View;

    .line 45
    .line 46
    const v1, 0x7f0e0074

    .line 47
    .line 48
    .line 49
    invoke-static {v1}, Lnrp;->H(I)Loyq;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    const-string v4, "super_insert_clipboard_promo"

    .line 54
    .line 55
    invoke-virtual {v1, v4}, Loyq;->s(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iput-object p0, v1, Loyq;->d:Landroid/view/View;

    .line 59
    .line 60
    const-wide/16 v4, 0xa

    .line 61
    .line 62
    invoke-static {v4, v5}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    invoke-virtual {v1, v4}, Loyq;->p(Lj$/time/Duration;)V

    .line 67
    .line 68
    .line 69
    new-instance v4, Lggy;

    .line 70
    .line 71
    invoke-direct {v4, v3}, Lggy;-><init>(I)V

    .line 72
    .line 73
    .line 74
    iput-object v4, v1, Loyq;->e:Loyv;

    .line 75
    .line 76
    new-instance v4, Lffj;

    .line 77
    .line 78
    const/4 v5, 0x6

    .line 79
    invoke-direct {v4, p0, v5}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    iput-object v4, v1, Loyq;->b:Loyy;

    .line 83
    .line 84
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 89
    .line 90
    .line 91
    const-string p0, "super_insert_clipboard_promo_shown"

    .line 92
    .line 93
    invoke-virtual {v0, p0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 94
    .line 95
    .line 96
    iput-boolean v3, v2, Lfrt;->a:Z

    .line 97
    .line 98
    :cond_2
    :goto_1
    const/4 p0, 0x0

    .line 99
    return-object p0
.end method
