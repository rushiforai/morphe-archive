.class public final Lggv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Z

.field public final b:Lipn;

.field public final c:Lggw;

.field public d:Landroid/view/ViewGroup;

.field public e:Landroid/view/View;


# direct methods
.method public constructor <init>(Loki;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lggu;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lggu;-><init>(Lggv;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lggv;->b:Lipn;

    .line 10
    .line 11
    new-instance v1, Lggw;

    .line 12
    .line 13
    invoke-direct {v1, p1}, Lggw;-><init>(Loki;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lggv;->c:Lggw;

    .line 17
    .line 18
    sget-object p0, Lyav;->a:Lyav;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lipn;->c(Ljava/util/concurrent/Executor;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static a()V
    .locals 2

    .line 1
    const v0, 0x7f0b04ff

    .line 2
    .line 3
    .line 4
    const v1, 0x7f0b2a81

    .line 5
    .line 6
    .line 7
    filled-new-array {v0, v1}, [I

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "pinned_action"

    .line 12
    .line 13
    invoke-static {v1, v0}, Lmvr;->c(Ljava/lang/String;[I)V

    .line 14
    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final b(Landroid/view/View;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lggv;->e:Landroid/view/View;

    .line 2
    .line 3
    iget-boolean p1, p0, Lggv;->a:Z

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-string v0, "pinned_action"

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Lmuy;->l(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Lgnx;

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-direct {v0, p0, v1}, Lgnx;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p1, Lmuy;->g:Lmvb;

    .line 23
    .line 24
    new-instance v0, Lgny;

    .line 25
    .line 26
    invoke-direct {v0, p0, v1}, Lgny;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p1, Lmuy;->h:Lmva;

    .line 30
    .line 31
    const p0, 0x7f0e0676

    .line 32
    .line 33
    .line 34
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const-string v0, "layout"

    .line 39
    .line 40
    invoke-virtual {p1, v0, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    sget-object p0, Lmsa;->b:Lmsa;

    .line 44
    .line 45
    new-instance v0, Lxev;

    .line 46
    .line 47
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const-string p0, "widget_modes"

    .line 51
    .line 52
    invoke-virtual {p1, p0, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1}, Lmuy;->a()Lmvd;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    const p1, 0x7f0b04ff

    .line 60
    .line 61
    .line 62
    const v0, 0x7f0b2a81

    .line 63
    .line 64
    .line 65
    filled-new-array {p1, v0}, [I

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    const/4 v0, 0x0

    .line 70
    invoke-static {p0, v0, p1}, Lmvp;->c(Lmvd;Z[I)V

    .line 71
    .line 72
    .line 73
    :cond_0
    return-void
.end method
