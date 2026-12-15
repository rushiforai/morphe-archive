.class public final Lvql;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Lyld;Z)V
    .locals 0

    .line 45
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvql;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvql;->c:Ljava/lang/Object;

    iput-object p3, p0, Lvql;->e:Ljava/lang/Object;

    const-string p1, "AIzaSyDPejeIUWuoRgIrn35eLPSjig2WR8C3jBg"

    iput-object p1, p0, Lvql;->d:Ljava/lang/Object;

    iput-boolean p4, p0, Lvql;->a:Z

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lwrk;Lvcg;Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;)V
    .locals 2

    .line 46
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvql;->b:Ljava/lang/Object;

    new-instance v0, Luwp;

    const/4 v1, 0x3

    invoke-direct {v0, p1, v1}, Luwp;-><init>(Ljava/lang/Object;I)V

    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    move-result-object p1

    iput-object p1, p0, Lvql;->c:Ljava/lang/Object;

    .line 47
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    invoke-virtual {p2, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Boolean;

    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p1

    iput-boolean p1, p0, Lvql;->a:Z

    iput-object p3, p0, Lvql;->e:Ljava/lang/Object;

    iput-object p4, p0, Lvql;->d:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lth;Lsw;Lqu;Laalt;Lsd;)V
    .locals 1

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "useCaseCameraContext"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "zslControl"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "threads"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lvql;->d:Ljava/lang/Object;

    .line 25
    .line 26
    iput-object p3, p0, Lvql;->b:Ljava/lang/Object;

    .line 27
    .line 28
    iput-object p4, p0, Lvql;->c:Ljava/lang/Object;

    .line 29
    .line 30
    iput-object p5, p0, Lvql;->e:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object p2, Lzk;->a:Lzj;

    .line 33
    .line 34
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p2, p1}, Lzj;->d(Lzk;)Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    iput-boolean p1, p0, Lvql;->a:Z

    .line 43
    .line 44
    return-void
.end method

.method public static final a(Ljava/util/concurrent/atomic/AtomicReference;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    check-cast p0, Lamm;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-interface {p0}, Lamm;->close()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method
