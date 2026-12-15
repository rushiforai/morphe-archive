.class final Lnqd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lycf;


# instance fields
.field private final a:Lycf;


# direct methods
.method public constructor <init>(Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnqd;->a:Lycf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final awaitTermination(JLjava/util/concurrent/TimeUnit;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lycf;->awaitTermination(JLjava/util/concurrent/TimeUnit;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p6}, Lycf;->c(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, La;->r(Ljava/util/concurrent/ExecutorService;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p6}, Lycf;->d(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final execute(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final hV(Ljava/lang/Runnable;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final hW(Ljava/util/concurrent/Callable;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lycf;->hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final invokeAll(Ljava/util/Collection;)Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lycf;->invokeAll(Ljava/util/Collection;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final invokeAll(Ljava/util/Collection;JLjava/util/concurrent/TimeUnit;)Ljava/util/List;
    .locals 0

    .line 8
    iget-object p0, p0, Lnqd;->a:Lycf;

    invoke-interface {p0, p1, p2, p3, p4}, Lycf;->invokeAll(Ljava/util/Collection;JLjava/util/concurrent/TimeUnit;)Ljava/util/List;

    move-result-object p0

    return-object p0
.end method

.method public final invokeAny(Ljava/util/Collection;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lycf;->invokeAny(Ljava/util/Collection;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final invokeAny(Ljava/util/Collection;JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    .locals 0

    .line 8
    iget-object p0, p0, Lnqd;->a:Lycf;

    invoke-interface {p0, p1, p2, p3, p4}, Lycf;->invokeAny(Ljava/util/Collection;JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

.method public final isShutdown()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0}, Lycf;->isShutdown()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final isTerminated()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0}, Lycf;->isTerminated()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final bridge synthetic schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lnqd;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic schedule(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;
    .locals 0

    .line 6
    invoke-virtual {p0, p1, p2, p3, p4}, Lnqd;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    move-result-object p0

    return-object p0
.end method

.method public final bridge synthetic scheduleAtFixedRate(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;
    .locals 0

    .line 1
    invoke-virtual/range {p0 .. p6}, Lnqd;->c(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic scheduleWithFixedDelay(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;
    .locals 0

    .line 1
    invoke-virtual/range {p0 .. p6}, Lnqd;->d(Ljava/lang/Runnable;JJLjava/util/concurrent/TimeUnit;)Lycd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final shutdown()V
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0}, Lycf;->shutdown()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final shutdownNow()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lnqd;->a:Lycf;

    .line 2
    .line 3
    invoke-interface {p0}, Lycf;->shutdownNow()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final bridge synthetic submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lnqd;->hV(Ljava/lang/Runnable;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic submit(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Future;
    .locals 0

    .line 6
    invoke-virtual {p0, p1, p2}, Lnqd;->hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;

    move-result-object p0

    return-object p0
.end method

.method public final bridge synthetic submit(Ljava/util/concurrent/Callable;)Ljava/util/concurrent/Future;
    .locals 0

    .line 7
    invoke-virtual {p0, p1}, Lnqd;->hW(Ljava/util/concurrent/Callable;)Lycb;

    move-result-object p0

    return-object p0
.end method
