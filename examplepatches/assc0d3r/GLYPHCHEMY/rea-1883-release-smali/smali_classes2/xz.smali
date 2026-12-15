.class public final Lxz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public final a:Lqz;

.field private b:Lwu;


# direct methods
.method public constructor <init>(Lqz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxz;->a:Lqz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lxz;->a:Lqz;

    .line 2
    .line 3
    iget-object p0, p0, Lxz;->b:Lwu;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-virtual {v0, p0, v1}, Lqz;->o(Lwu;Z)Ladco;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0, p1}, Ljz;->C(Ladco;Ljava/lang/Object;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0}, Laus;->p(Lycb;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const-string p1, "nonCancellationPropagating(...)"

    .line 19
    .line 20
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final dq()V
    .locals 4

    .line 1
    iget-object p0, p0, Lxz;->a:Lqz;

    .line 2
    .line 3
    iget-object v0, p0, Lqz;->b:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lqz;->d:Lri;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iput-object v2, p0, Lqz;->d:Lri;

    .line 12
    .line 13
    iget-object v1, v1, Lri;->b:Ladby;

    .line 14
    .line 15
    const-string v3, "The camera control has became inactive."

    .line 16
    .line 17
    invoke-static {v1, v3}, Lqz;->p(Ladby;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v1, p0, Lqz;->e:Lri;

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    iput-object v2, p0, Lqz;->e:Lri;

    .line 25
    .line 26
    iget-object p0, v1, Lri;->b:Ladby;

    .line 27
    .line 28
    const-string v1, "The camera control has became inactive."

    .line 29
    .line 30
    invoke-static {p0, v1}, Lqz;->p(Ladby;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    :cond_1
    monitor-exit v0

    .line 34
    return-void

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    monitor-exit v0

    .line 37
    throw p0
.end method

.method public final dr(Lwu;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lxz;->b:Lwu;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lxz;->a:Lqz;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, p1, v0}, Lqz;->o(Lwu;Z)Ladco;

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method
