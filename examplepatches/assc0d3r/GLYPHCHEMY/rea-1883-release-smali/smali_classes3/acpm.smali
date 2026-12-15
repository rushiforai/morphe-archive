.class final Lacpm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lachh;


# instance fields
.field final a:Ljava/util/concurrent/Executor;

.field final b:Ljava/util/concurrent/ScheduledExecutorService;

.field final c:Ljavax/net/ssl/SSLSocketFactory;

.field final d:Lacqm;

.field final e:I

.field final f:I

.field final g:I

.field final h:Laaqf;

.field private final i:Lacls;

.field private final j:Lacls;

.field private final k:Z

.field private final l:Lacgk;

.field private final m:J

.field private n:Z


# direct methods
.method public constructor <init>(Lacls;Lacls;Ljavax/net/ssl/SSLSocketFactory;Lacqm;IZJJIILaaqf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacpm;->i:Lacls;

    invoke-interface {p1}, Lacls;->a()Ljava/lang/Object;

    move-result-object p1

    iput-object p1, p0, Lacpm;->a:Ljava/util/concurrent/Executor;

    iput-object p2, p0, Lacpm;->j:Lacls;

    .line 2
    invoke-interface {p2}, Lacls;->a()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/util/concurrent/ScheduledExecutorService;

    iput-object p1, p0, Lacpm;->b:Ljava/util/concurrent/ScheduledExecutorService;

    iput-object p3, p0, Lacpm;->c:Ljavax/net/ssl/SSLSocketFactory;

    iput-object p4, p0, Lacpm;->d:Lacqm;

    iput p5, p0, Lacpm;->e:I

    iput-boolean p6, p0, Lacpm;->k:Z

    .line 3
    new-instance p1, Lacgk;

    invoke-direct {p1, p7, p8}, Lacgk;-><init>(J)V

    iput-object p1, p0, Lacpm;->l:Lacgk;

    iput-wide p9, p0, Lacpm;->m:J

    iput p11, p0, Lacpm;->f:I

    iput p12, p0, Lacpm;->g:I

    const-string p1, "transportTracerFactory"

    .line 4
    invoke-static {p13, p1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    iput-object p13, p0, Lacpm;->h:Laaqf;

    return-void
.end method


# virtual methods
.method public final a(Ljava/net/SocketAddress;Lachg;Labzb;)Lacho;
    .locals 10

    .line 1
    iget-boolean p3, p0, Lacpm;->n:Z

    .line 2
    .line 3
    if-nez p3, :cond_1

    .line 4
    .line 5
    iget-object p3, p0, Lacpm;->l:Lacgk;

    .line 6
    .line 7
    new-instance v0, Lacgj;

    .line 8
    .line 9
    iget-object v1, p3, Lacgk;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-direct {v0, p3, v1, v2}, Lacgj;-><init>(Lacgk;J)V

    .line 16
    .line 17
    .line 18
    new-instance v9, Lackb;

    .line 19
    .line 20
    const/16 p3, 0x12

    .line 21
    .line 22
    invoke-direct {v9, p0, v0, p3}, Lackb;-><init>(Lacpm;Lacgj;I)V

    .line 23
    .line 24
    .line 25
    move-object v3, p1

    .line 26
    check-cast v3, Ljava/net/InetSocketAddress;

    .line 27
    .line 28
    new-instance v1, Lacpx;

    .line 29
    .line 30
    iget-object v4, p2, Lachg;->a:Ljava/lang/String;

    .line 31
    .line 32
    iget-object v5, p2, Lachg;->c:Ljava/lang/String;

    .line 33
    .line 34
    iget-object v6, p2, Lachg;->b:Labyv;

    .line 35
    .line 36
    iget-object v8, p2, Lachg;->d:Lacac;

    .line 37
    .line 38
    sget-object v7, Lacjc;->o:Lwsj;

    .line 39
    .line 40
    sget-object p1, Lacrh;->a:Ljava/util/logging/Logger;

    .line 41
    .line 42
    move-object v2, p0

    .line 43
    invoke-direct/range {v1 .. v9}, Lacpx;-><init>(Lacpm;Ljava/net/InetSocketAddress;Ljava/lang/String;Ljava/lang/String;Labyv;Lwsj;Lacac;Ljava/lang/Runnable;)V

    .line 44
    .line 45
    .line 46
    iget-boolean p0, v2, Lacpm;->k:Z

    .line 47
    .line 48
    if-eqz p0, :cond_0

    .line 49
    .line 50
    iget-wide p0, v0, Lacgj;->a:J

    .line 51
    .line 52
    iget-wide p2, v2, Lacpm;->m:J

    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    iput-boolean v0, v1, Lacpx;->D:Z

    .line 56
    .line 57
    iput-wide p0, v1, Lacpx;->E:J

    .line 58
    .line 59
    iput-wide p2, v1, Lacpx;->F:J

    .line 60
    .line 61
    :cond_0
    return-object v1

    .line 62
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 63
    .line 64
    const-string p1, "The transport factory is closed."

    .line 65
    .line 66
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final b()Ljava/util/Collection;
    .locals 2

    .line 1
    sget-wide v0, Lacpn;->c:J

    .line 2
    .line 3
    const-class p0, Ljava/net/InetSocketAddress;

    .line 4
    .line 5
    invoke-static {p0}, Ljava/util/Collections;->singleton(Ljava/lang/Object;)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final c()Ljava/util/concurrent/ScheduledExecutorService;
    .locals 0

    .line 1
    iget-object p0, p0, Lacpm;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 2
    .line 3
    return-object p0
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lacpm;->n:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lacpm;->n:Z

    .line 7
    .line 8
    iget-object v0, p0, Lacpm;->i:Lacls;

    .line 9
    .line 10
    iget-object v1, p0, Lacpm;->a:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    invoke-interface {v0, v1}, Lacls;->b(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lacpm;->j:Lacls;

    .line 16
    .line 17
    iget-object p0, p0, Lacpm;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 18
    .line 19
    invoke-interface {v0, p0}, Lacls;->b(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method
