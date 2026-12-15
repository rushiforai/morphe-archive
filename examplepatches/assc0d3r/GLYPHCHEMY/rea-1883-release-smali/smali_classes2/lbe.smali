.class public final synthetic Llbe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Llbi;

.field public final synthetic b:Llaw;

.field public final synthetic c:Lybv;


# direct methods
.method public synthetic constructor <init>(Llbi;Lybv;Llaw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llbe;->a:Llbi;

    .line 5
    .line 6
    iput-object p2, p0, Llbe;->c:Lybv;

    .line 7
    .line 8
    iput-object p3, p0, Llbe;->b:Llaw;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-object v0, p0, Llbe;->b:Llaw;

    .line 2
    .line 3
    iget-object v1, p0, Llbe;->c:Lybv;

    .line 4
    .line 5
    invoke-virtual {v1}, Lxzq;->isCancelled()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Llbe;->a:Llbi;

    .line 12
    .line 13
    iget-object v1, p0, Llbi;->f:Ljava/lang/Object;

    .line 14
    .line 15
    monitor-enter v1

    .line 16
    :try_start_0
    iget-object v2, p0, Llbi;->e:Ljava/util/Map;

    .line 17
    .line 18
    iget-object v0, v0, Llaw;->f:Lvnn;

    .line 19
    .line 20
    invoke-interface {v2, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Llba;

    .line 25
    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    iget-object v2, v2, Llba;->f:Lycc;

    .line 29
    .line 30
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-nez v3, :cond_0

    .line 35
    .line 36
    iget-object p0, p0, Llbi;->i:Llbk;

    .line 37
    .line 38
    const-string v3, "Request cancelled before completion; cleaning up request context for destination: %s"

    .line 39
    .line 40
    const/4 v4, 0x1

    .line 41
    new-array v4, v4, [Ljava/lang/Object;

    .line 42
    .line 43
    const/4 v5, 0x0

    .line 44
    aput-object v0, v4, v5

    .line 45
    .line 46
    invoke-virtual {p0, v3, v4}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v2, v5}, Lycb;->cancel(Z)Z

    .line 50
    .line 51
    .line 52
    :cond_0
    monitor-exit v1

    .line 53
    goto :goto_1

    .line 54
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    throw p0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    goto :goto_0

    .line 58
    :cond_1
    :goto_1
    return-void
.end method
