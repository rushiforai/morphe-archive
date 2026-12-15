.class final Lnpz;
.super Ljava/util/concurrent/SynchronousQueue;
.source "PG"


# direct methods
.method private static e(Ljava/lang/String;Ljava/lang/UnsupportedOperationException;)V
    .locals 4

    .line 1
    sget-object v0, Lnqa;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Lxhd;

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 17
    .line 18
    invoke-interface {p1, v0, v1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Lxhd;

    .line 23
    .line 24
    const/16 v0, 0x2b8

    .line 25
    .line 26
    const-string v1, "Executors.java"

    .line 27
    .line 28
    const-string v2, "com/google/android/libraries/inputmethod/concurrent/Executors$SafeSynchronousQueue"

    .line 29
    .line 30
    const-string v3, "logUnsupportedOperation"

    .line 31
    .line 32
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lxhd;

    .line 37
    .line 38
    const-string v0, "SynchronousQueue.%s threw UOE"

    .line 39
    .line 40
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Runnable;
    .locals 1

    .line 1
    :try_start_0
    invoke-super {p0}, Ljava/util/concurrent/SynchronousQueue;->poll()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Runnable;
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :catch_0
    move-exception p0

    .line 9
    const-string v0, "poll()"

    .line 10
    .line 11
    invoke-static {v0, p0}, Lnpz;->e(Ljava/lang/String;Ljava/lang/UnsupportedOperationException;)V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final b(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Runnable;
    .locals 0

    .line 1
    :try_start_0
    invoke-super {p0, p1, p2, p3}, Ljava/util/concurrent/SynchronousQueue;->poll(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Ljava/lang/Runnable;
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :catch_0
    move-exception p0

    .line 9
    const-string p1, "poll(timeout)"

    .line 10
    .line 11
    invoke-static {p1, p0}, Lnpz;->e(Ljava/lang/String;Ljava/lang/UnsupportedOperationException;)V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/lang/Runnable;)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-super {p0, p1}, Ljava/util/concurrent/SynchronousQueue;->offer(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    const-string p1, "offer"

    .line 8
    .line 9
    invoke-static {p1, p0}, Lnpz;->e(Ljava/lang/String;Ljava/lang/UnsupportedOperationException;)V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final d(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-super {p0, p1, p2, p3, p4}, Ljava/util/concurrent/SynchronousQueue;->offer(Ljava/lang/Object;JLjava/util/concurrent/TimeUnit;)Z

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    const-string p1, "offer(timeout)"

    .line 8
    .line 9
    invoke-static {p1, p0}, Lnpz;->e(Ljava/lang/String;Ljava/lang/UnsupportedOperationException;)V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final bridge synthetic offer(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    check-cast p1, Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lnpz;->c(Ljava/lang/Runnable;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final bridge synthetic offer(Ljava/lang/Object;JLjava/util/concurrent/TimeUnit;)Z
    .locals 0

    .line 8
    check-cast p1, Ljava/lang/Runnable;

    invoke-virtual {p0, p1, p2, p3, p4}, Lnpz;->d(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Z

    move-result p0

    return p0
.end method

.method public final bridge synthetic poll()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpz;->a()Ljava/lang/Runnable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic poll(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    .locals 0

    .line 6
    invoke-virtual {p0, p1, p2, p3}, Lnpz;->b(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Runnable;

    move-result-object p0

    return-object p0
.end method
