.class public final Laeep;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laefd;

.field final b:Ljava/util/concurrent/Executor;

.field final c:Ljava/util/concurrent/Executor;

.field public final synthetic d:Laeer;


# direct methods
.method public constructor <init>(Laeer;Lorg/chromium/net/UrlRequest$Callback;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laeep;->d:Laeer;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v0, Laefd;

    .line 10
    .line 11
    invoke-direct {v0, p2}, Laefd;-><init>(Lorg/chromium/net/UrlRequest$Callback;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Laeep;->a:Laefd;

    .line 15
    .line 16
    iget-boolean p1, p1, Laeer;->h:Z

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    iput-object p3, p0, Laeep;->b:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    iput-object p1, p0, Laeep;->c:Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance p1, Lblp;

    .line 27
    .line 28
    const/4 p2, 0x3

    .line 29
    invoke-direct {p1, p3, p2}, Lblp;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Laeep;->b:Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    iput-object p3, p0, Laeep;->c:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Laees;Ljava/lang/String;)V
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Laeep;->d:Laeer;

    .line 2
    .line 3
    new-instance v1, Ladfo;

    .line 4
    .line 5
    const/16 v2, 0x8

    .line 6
    .line 7
    invoke-direct {v1, v0, p1, v2}, Ladfo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v1, p2}, Laeep;->b(Ljava/lang/Runnable;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception p1

    .line 15
    iget-object p0, p0, Laeep;->d:Laeer;

    .line 16
    .line 17
    new-instance p2, Laedr;

    .line 18
    .line 19
    const-string v0, "Exception posting task to executor"

    .line 20
    .line 21
    invoke-direct {p2, v0, p1}, Laedr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, p2}, Laeer;->b(Lorg/chromium/net/CronetException;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-void
.end method

.method final b(Ljava/lang/Runnable;Ljava/lang/String;)V
    .locals 3

    .line 1
    new-instance v0, Laecf;

    .line 2
    .line 3
    const-string v1, "Cronet JavaUrlRequest.AsyncUrlRequestCallback#executeOnUserExecutor "

    .line 4
    .line 5
    invoke-virtual {v1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v0, v1, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 11
    .line 12
    .line 13
    :try_start_0
    iget-object p0, p0, Laeep;->b:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    new-instance v0, Ladfo;

    .line 16
    .line 17
    const/16 v1, 0xd

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-direct {v0, p2, p1, v1, v2}, Ladfo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    :try_start_1
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :catchall_1
    move-exception p1

    .line 36
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    throw p0
.end method

.method public final c()V
    .locals 2

    .line 1
    new-instance v0, Laeek;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Laeek;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Laeep;->d:Laeer;

    .line 8
    .line 9
    const-string v1, "maybeReportMetrics"

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Laeer;->d(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method final d()V
    .locals 2

    .line 1
    new-instance v0, Laeeg;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p0, v1}, Laeeg;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "onResponseStarted"

    .line 8
    .line 9
    invoke-virtual {p0, v0, v1}, Laeep;->a(Laees;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
