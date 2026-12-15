.class final Lacgq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lachh;


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field private final b:Lachh;


# direct methods
.method public constructor <init>(Lachh;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iput-object p1, p0, Lacgq;->b:Lachh;

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iput-object p2, p0, Lacgq;->a:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    return-void

    .line 13
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 14
    .line 15
    const-string p1, "appExecutor"

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 22
    .line 23
    const-string p1, "delegate"

    .line 24
    .line 25
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method


# virtual methods
.method public final a(Ljava/net/SocketAddress;Lachg;Labzb;)Lacho;
    .locals 2

    .line 1
    new-instance v0, Lacgp;

    .line 2
    .line 3
    iget-object v1, p0, Lacgq;->b:Lachh;

    .line 4
    .line 5
    invoke-interface {v1, p1, p2, p3}, Lachh;->a(Ljava/net/SocketAddress;Lachg;Labzb;)Lacho;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iget-object p2, p2, Lachg;->a:Ljava/lang/String;

    .line 10
    .line 11
    invoke-direct {v0, p0, p1, p2}, Lacgp;-><init>(Lacgq;Lacho;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method

.method public final b()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Lacgq;->b:Lachh;

    .line 2
    .line 3
    invoke-interface {p0}, Lachh;->b()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Ljava/util/concurrent/ScheduledExecutorService;
    .locals 0

    .line 1
    iget-object p0, p0, Lacgq;->b:Lachh;

    .line 2
    .line 3
    invoke-interface {p0}, Lachh;->c()Ljava/util/concurrent/ScheduledExecutorService;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lacgq;->b:Lachh;

    .line 2
    .line 3
    invoke-interface {p0}, Lachh;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
