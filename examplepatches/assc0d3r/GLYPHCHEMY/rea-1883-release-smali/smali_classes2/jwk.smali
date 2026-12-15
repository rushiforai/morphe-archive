.class public final Ljwk;
.super Ljwm;
.source "PG"


# instance fields
.field private volatile transient e:I

.field private volatile transient f:Z


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Ljwk;

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0}, Ljwm;->hashCode()I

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
    if-ne v1, v2, :cond_1

    .line 17
    .line 18
    if-eq p0, p1, :cond_2

    .line 19
    .line 20
    instance-of v1, p1, Ljwm;

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    check-cast p1, Ljwm;

    .line 25
    .line 26
    iget-object v1, p0, Ljwm;->a:[F

    .line 27
    .line 28
    instance-of v2, p1, Ljwm;

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    iget-object v2, p1, Ljwm;->a:[F

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object v2, p1, Ljwm;->a:[F

    .line 36
    .line 37
    :goto_0
    invoke-static {v1, v2}, Ljava/util/Arrays;->equals([F[F)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    iget v1, p0, Ljwm;->b:I

    .line 44
    .line 45
    iget v2, p1, Ljwm;->b:I

    .line 46
    .line 47
    if-ne v1, v2, :cond_1

    .line 48
    .line 49
    iget v1, p0, Ljwm;->c:F

    .line 50
    .line 51
    iget v2, p1, Ljwm;->c:F

    .line 52
    .line 53
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-ne v1, v2, :cond_1

    .line 62
    .line 63
    iget p0, p0, Ljwm;->d:I

    .line 64
    .line 65
    iget p1, p1, Ljwm;->d:I

    .line 66
    .line 67
    if-eq p0, p1, :cond_2

    .line 68
    .line 69
    :cond_1
    const/4 v0, 0x0

    .line 70
    :cond_2
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Ljwk;->f:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-boolean v0, p0, Ljwk;->f:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Ljwm;->a:[F

    .line 11
    .line 12
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([F)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const v1, 0xf4243

    .line 17
    .line 18
    .line 19
    xor-int/2addr v0, v1

    .line 20
    iget v2, p0, Ljwm;->b:I

    .line 21
    .line 22
    mul-int/2addr v0, v1

    .line 23
    xor-int/2addr v0, v2

    .line 24
    mul-int/2addr v0, v1

    .line 25
    iget v2, p0, Ljwm;->c:F

    .line 26
    .line 27
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    xor-int/2addr v0, v2

    .line 32
    mul-int/2addr v0, v1

    .line 33
    iget v1, p0, Ljwm;->d:I

    .line 34
    .line 35
    xor-int/2addr v0, v1

    .line 36
    iput v0, p0, Ljwk;->e:I

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    iput-boolean v0, p0, Ljwk;->f:Z

    .line 40
    .line 41
    :cond_0
    monitor-exit p0

    .line 42
    goto :goto_1

    .line 43
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    throw v0

    .line 45
    :catchall_0
    move-exception v0

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    :goto_1
    iget p0, p0, Ljwk;->e:I

    .line 48
    .line 49
    return p0
.end method
