.method final awaitFrames()V
    .locals 7

    # The caller owns this monitor. A stock frame callback wakes the waiter.
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v0
    const-wide/16 v2, 0x1388    # 5 seconds to receive the buffered frames
    add-long/2addr v0, v2
    const-wide/16 v4, 0x0

    :wait
    iget-boolean v6, p0, Lqaq;->b:Z
    if-eqz v6, :ready
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v2
    sub-long v2, v0, v2
    cmp-long v6, v2, v4
    if-lez v6, :timeout
    invoke-virtual {p0, v2, v3}, Ljava/lang/Object;->wait(J)V
    goto :wait

    :timeout
    new-instance v0, Ljava/util/concurrent/CancellationException;
    const-string v1, "Timed out waiting for buffered camera frames"
    invoke-direct {v0, v1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V
    throw v0

    :ready
    return-void
.end method

.method private final declared-synchronized acceptFrame(Lvdq;)Z
    .locals 1
    monitor-enter p0

    :try_start
    iget-boolean v0, p0, Lqaq;->b:Z
    if-eqz v0, :done
    iget-object v0, p0, Lqaq;->a:Ljava/util/List;
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    move-result v0

    :done
    monitor-exit p0
    :try_end
    .catchall {:try_start .. :try_end} :failed
    return v0

    :failed
    move-exception v0
    monitor-exit p0
    throw v0
.end method

.method final closeQueuedFrames()V
    .locals 3
    iget-object v0, p0, Lqaq;->a:Ljava/util/List;
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v1

    :next
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
    move-result v2
    if-eqz v2, :done
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v2
    check-cast v2, Lvdq;
    invoke-interface {v2}, Lvdq;->close()V
    goto :next

    :done
    invoke-interface {v0}, Ljava/util/List;->clear()V
    return-void
.end method
