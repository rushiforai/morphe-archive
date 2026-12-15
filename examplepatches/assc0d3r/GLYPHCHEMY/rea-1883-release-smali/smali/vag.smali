.class public final Lvag;
.super Lvki;
.source "PG"

# interfaces
.implements Luwi;
.implements Luun;


# instance fields
.field private final a:Luur;

.field private final b:Lactd;


# direct methods
.method public constructor <init>(Luur;Labso;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lvki;-><init>([B)V

    .line 3
    .line 4
    .line 5
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lvag;->a:Luur;

    .line 11
    .line 12
    new-instance p1, Lvaf;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    invoke-direct {p1, p2, v0}, Lvaf;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lvag;->b:Lactd;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final g(Lusg;)V
    .locals 3

    .line 1
    iget-object p1, p0, Lvag;->a:Luur;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Luur;->b(Luun;)V

    .line 4
    .line 5
    .line 6
    sget-object p1, Lvad;->a:Lvad;

    .line 7
    .line 8
    iget-object v0, p1, Lvad;->b:Ltre;

    .line 9
    .line 10
    iget-object p1, p1, Lvad;->c:Ltre;

    .line 11
    .line 12
    iget-object p0, p0, Lvag;->b:Lactd;

    .line 13
    .line 14
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    sget-object p0, Lusp;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 p1, 0x123

    .line 32
    .line 33
    const-string v0, "StartupMetricServiceImpl.java"

    .line 34
    .line 35
    const-string v1, "com/google/android/libraries/performance/primes/metrics/startup/StartupMetricServiceImpl"

    .line 36
    .line 37
    const-string v2, "onAppToBackground"

    .line 38
    .line 39
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const-string p1, "missing firstDraw timestamp"

    .line 46
    .line 47
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method public final synthetic j(Lusg;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Lvag;->a:Luur;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Luur;->a(Luun;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
