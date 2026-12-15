.class final Lwgj;
.super Lwgi;
.source "PG"


# instance fields
.field private volatile transient c:I

.field private volatile transient d:Z


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lwgj;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lwgi;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-ne v1, v2, :cond_0

    .line 17
    .line 18
    if-eq p0, p1, :cond_1

    .line 19
    .line 20
    instance-of v1, p1, Lcom/google/android/odml/image/ImageProperties;

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    check-cast p1, Lcom/google/android/odml/image/ImageProperties;

    .line 25
    .line 26
    iget v1, p0, Lwgi;->a:I

    .line 27
    .line 28
    invoke-virtual {p1}, Lcom/google/android/odml/image/ImageProperties;->a()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-ne v1, v2, :cond_0

    .line 33
    .line 34
    iget p0, p0, Lwgi;->b:I

    .line 35
    .line 36
    invoke-virtual {p1}, Lcom/google/android/odml/image/ImageProperties;->b()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    if-eq p0, p1, :cond_1

    .line 41
    .line 42
    :cond_0
    const/4 v0, 0x0

    .line 43
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Lwgj;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-boolean v0, p0, Lwgj;->d:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget v0, p0, Lwgi;->a:I

    .line 11
    .line 12
    const v1, 0xf4243

    .line 13
    .line 14
    .line 15
    xor-int/2addr v0, v1

    .line 16
    iget v2, p0, Lwgi;->b:I

    .line 17
    .line 18
    mul-int/2addr v0, v1

    .line 19
    xor-int/2addr v0, v2

    .line 20
    iput v0, p0, Lwgj;->c:I

    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lwgj;->d:Z

    .line 24
    .line 25
    :cond_0
    monitor-exit p0

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw v0

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    iget p0, p0, Lwgj;->c:I

    .line 32
    .line 33
    return p0
.end method
