.class final Lyvs;
.super Labza;
.source "PG"


# instance fields
.field private final a:Lwmp;

.field private final b:Ljava/lang/String;

.field private final c:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Lyve;Lyvd;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Labza;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p2, Lyvd;->c:Ljava/net/URI;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/net/URI;->getAuthority()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lyvs;->b:Ljava/lang/String;

    .line 11
    .line 12
    iget-object v0, p2, Lyvd;->e:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    iput-object v0, p0, Lyvs;->c:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    new-instance v0, Lwmp;

    .line 17
    .line 18
    new-instance v1, Lyvq;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    invoke-direct {v1, p1, p2, v2}, Lyvq;-><init>(Lyve;Lyvd;I)V

    .line 22
    .line 23
    .line 24
    iget-object p1, p2, Lyvd;->d:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    invoke-direct {v0, v1, p1}, Lwmp;-><init>(Lyag;Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lyvs;->a:Lwmp;

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lyvs;->b:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lacce;Labyz;)Lzwz;
    .locals 5

    .line 1
    sget-object v0, Lmpw;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {}, Laawt;->a()Laawt;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lacro;->a:Laawt;

    .line 16
    .line 17
    const-string v1, "newRegistry"

    .line 18
    .line 19
    invoke-static {v0, v1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lacro;->a:Laawt;

    .line 23
    .line 24
    :cond_0
    iget-object v0, p2, Labyz;->c:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    iget-object v1, p0, Lyvs;->a:Lwmp;

    .line 27
    .line 28
    invoke-static {}, Labzq;->b()Labzq;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1}, Lwmp;->a()Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    new-instance v2, Ltci;

    .line 36
    .line 37
    const/16 v3, 0x13

    .line 38
    .line 39
    const/4 v4, 0x0

    .line 40
    invoke-direct {v2, p1, p2, v3, v4}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 41
    .line 42
    .line 43
    if-nez v0, :cond_1

    .line 44
    .line 45
    iget-object v0, p0, Lyvs;->c:Ljava/util/concurrent/Executor;

    .line 46
    .line 47
    :cond_1
    invoke-static {v1, v2, v0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    new-instance p1, Lyvr;

    .line 52
    .line 53
    invoke-direct {p1, p0, p2}, Lyvr;-><init>(Lycb;Labyz;)V

    .line 54
    .line 55
    .line 56
    return-object p1
.end method
