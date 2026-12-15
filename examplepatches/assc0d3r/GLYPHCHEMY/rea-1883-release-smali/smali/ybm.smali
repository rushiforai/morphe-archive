.class public abstract Lybm;
.super Lybi;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lyce;


# direct methods
.method protected constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lybi;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, La;->r(Ljava/util/concurrent/ExecutorService;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method protected abstract e()Lyce;
.end method

.method protected bridge synthetic g()Ljava/util/concurrent/ExecutorService;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final hV(Ljava/lang/Runnable;)Lycb;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lybm;->e()Lyce;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lyce;->hV(Ljava/lang/Runnable;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final hW(Ljava/util/concurrent/Callable;)Lycb;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lybm;->e()Lyce;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lybm;->e()Lyce;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2}, Lyce;->hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final bridge synthetic submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lybm;->hV(Ljava/lang/Runnable;)Lycb;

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
    invoke-virtual {p0, p1, p2}, Lybm;->hX(Ljava/lang/Runnable;Ljava/lang/Object;)Lycb;

    move-result-object p0

    return-object p0
.end method

.method public final bridge synthetic submit(Ljava/util/concurrent/Callable;)Ljava/util/concurrent/Future;
    .locals 0

    .line 7
    invoke-virtual {p0, p1}, Lybm;->hW(Ljava/util/concurrent/Callable;)Lycb;

    move-result-object p0

    return-object p0
.end method
