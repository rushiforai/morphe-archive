.class public final Lulu;
.super Lumb;
.source "PG"


# instance fields
.field public final a:Luld;

.field public final b:J

.field public final c:I

.field public final d:I

.field public final e:J

.field public final f:Ljava/lang/String;

.field public final g:I

.field private final h:Lukd;

.field private volatile transient i:Ljava/lang/String;


# direct methods
.method public constructor <init>(Lukd;Luld;JIIJLjava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lumb;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lulu;->h:Lukd;

    .line 5
    .line 6
    iput-object p2, p0, Lulu;->a:Luld;

    .line 7
    .line 8
    iput-wide p3, p0, Lulu;->b:J

    .line 9
    .line 10
    iput p5, p0, Lulu;->c:I

    .line 11
    .line 12
    iput p6, p0, Lulu;->d:I

    .line 13
    .line 14
    iput-wide p7, p0, Lulu;->e:J

    .line 15
    .line 16
    iput-object p9, p0, Lulu;->f:Ljava/lang/String;

    .line 17
    .line 18
    iput p10, p0, Lulu;->g:I

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lulu;->c:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget p0, p0, Lulu;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lulu;->g:I

    .line 2
    .line 3
    return p0
.end method

.method public final d()J
    .locals 2

    .line 1
    iget-wide v0, p0, Lulu;->e:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public final e()J
    .locals 2

    .line 1
    iget-wide v0, p0, Lulu;->b:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_3

    .line 3
    .line 4
    instance-of v1, p1, Lumb;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    check-cast p1, Lumb;

    .line 10
    .line 11
    iget-object v1, p0, Lulu;->h:Lukd;

    .line 12
    .line 13
    invoke-virtual {p1}, Lumb;->f()Lukd;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_2

    .line 22
    .line 23
    iget-object v1, p0, Lulu;->a:Luld;

    .line 24
    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1}, Lumb;->g()Luld;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    if-nez v1, :cond_2

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-virtual {p1}, Lumb;->g()Luld;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_2

    .line 43
    .line 44
    :goto_0
    iget-wide v3, p0, Lulu;->b:J

    .line 45
    .line 46
    invoke-virtual {p1}, Lumb;->e()J

    .line 47
    .line 48
    .line 49
    move-result-wide v5

    .line 50
    cmp-long v1, v3, v5

    .line 51
    .line 52
    if-nez v1, :cond_2

    .line 53
    .line 54
    iget v1, p0, Lulu;->c:I

    .line 55
    .line 56
    invoke-virtual {p1}, Lumb;->a()I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    if-ne v1, v3, :cond_2

    .line 61
    .line 62
    iget v1, p0, Lulu;->d:I

    .line 63
    .line 64
    invoke-virtual {p1}, Lumb;->b()I

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    if-ne v1, v3, :cond_2

    .line 69
    .line 70
    iget-wide v3, p0, Lulu;->e:J

    .line 71
    .line 72
    invoke-virtual {p1}, Lumb;->d()J

    .line 73
    .line 74
    .line 75
    move-result-wide v5

    .line 76
    cmp-long v1, v3, v5

    .line 77
    .line 78
    if-nez v1, :cond_2

    .line 79
    .line 80
    iget-object v1, p0, Lulu;->f:Ljava/lang/String;

    .line 81
    .line 82
    if-nez v1, :cond_1

    .line 83
    .line 84
    invoke-virtual {p1}, Lumb;->h()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    if-nez v1, :cond_2

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_1
    invoke-virtual {p1}, Lumb;->h()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_2

    .line 100
    .line 101
    :goto_1
    iget p0, p0, Lulu;->g:I

    .line 102
    .line 103
    invoke-virtual {p1}, Lumb;->c()I

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    if-eq p0, p1, :cond_3

    .line 108
    .line 109
    :cond_2
    move v0, v2

    .line 110
    :cond_3
    return v0
.end method

.method public final f()Lukd;
    .locals 0

    .line 1
    iget-object p0, p0, Lulu;->h:Lukd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g()Luld;
    .locals 0

    .line 1
    iget-object p0, p0, Lulu;->a:Luld;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lulu;->f:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final hashCode()I
    .locals 8

    .line 1
    iget-object v0, p0, Lulu;->h:Lukd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    iget-object v2, p0, Lulu;->a:Luld;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    move v2, v3

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    :goto_0
    mul-int/2addr v0, v1

    .line 23
    xor-int/2addr v0, v2

    .line 24
    mul-int/2addr v0, v1

    .line 25
    iget-wide v4, p0, Lulu;->b:J

    .line 26
    .line 27
    const/16 v2, 0x20

    .line 28
    .line 29
    ushr-long v6, v4, v2

    .line 30
    .line 31
    xor-long/2addr v6, v4

    .line 32
    long-to-int v4, v6

    .line 33
    xor-int/2addr v0, v4

    .line 34
    mul-int/2addr v0, v1

    .line 35
    iget v4, p0, Lulu;->c:I

    .line 36
    .line 37
    xor-int/2addr v0, v4

    .line 38
    mul-int/2addr v0, v1

    .line 39
    iget v4, p0, Lulu;->d:I

    .line 40
    .line 41
    xor-int/2addr v0, v4

    .line 42
    mul-int/2addr v0, v1

    .line 43
    iget-wide v4, p0, Lulu;->e:J

    .line 44
    .line 45
    ushr-long v6, v4, v2

    .line 46
    .line 47
    xor-long/2addr v6, v4

    .line 48
    long-to-int v2, v6

    .line 49
    xor-int/2addr v0, v2

    .line 50
    mul-int/2addr v0, v1

    .line 51
    iget-object v2, p0, Lulu;->f:Ljava/lang/String;

    .line 52
    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    :cond_1
    xor-int/2addr v0, v3

    .line 60
    mul-int/2addr v0, v1

    .line 61
    iget p0, p0, Lulu;->g:I

    .line 62
    .line 63
    xor-int/2addr v0, p0

    .line 64
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Lulu;->i:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lulu;->i:Ljava/lang/String;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    new-instance v0, Lwrj;

    .line 11
    .line 12
    const-string v1, ""

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lwrj;->d()V

    .line 18
    .line 19
    .line 20
    iget-object v1, p0, Lulu;->h:Lukd;

    .line 21
    .line 22
    const-string v2, "name"

    .line 23
    .line 24
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget v1, p0, Lulu;->d:I

    .line 28
    .line 29
    invoke-static {v1}, Lulc;->i(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const-string v2, "state"

    .line 34
    .line 35
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iget-wide v1, p0, Lulu;->b:J

    .line 39
    .line 40
    const-string v3, "size"

    .line 41
    .line 42
    invoke-virtual {v0, v3, v1, v2}, Lwrj;->g(Ljava/lang/String;J)V

    .line 43
    .line 44
    .line 45
    iget v1, p0, Lulu;->c:I

    .line 46
    .line 47
    const-string v2, "priority"

    .line 48
    .line 49
    invoke-virtual {v0, v2, v1}, Lwrj;->f(Ljava/lang/String;I)V

    .line 50
    .line 51
    .line 52
    iget-wide v1, p0, Lulu;->e:J

    .line 53
    .line 54
    invoke-static {v1, v2}, Lulc;->d(J)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    const-string v2, "last access"

    .line 59
    .line 60
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iget-object v1, p0, Lulu;->f:Ljava/lang/String;

    .line 64
    .line 65
    const-string v2, "source"

    .line 66
    .line 67
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    iget v1, p0, Lulu;->g:I

    .line 71
    .line 72
    const-string v2, "validation failure"

    .line 73
    .line 74
    invoke-virtual {v0, v2, v1}, Lwrj;->f(Ljava/lang/String;I)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    iput-object v0, p0, Lulu;->i:Ljava/lang/String;

    .line 82
    .line 83
    iget-object v0, p0, Lulu;->i:Ljava/lang/String;

    .line 84
    .line 85
    if-nez v0, :cond_0

    .line 86
    .line 87
    new-instance v0, Ljava/lang/NullPointerException;

    .line 88
    .line 89
    const-string v1, "toString() cannot return null"

    .line 90
    .line 91
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw v0

    .line 95
    :cond_0
    monitor-exit p0

    .line 96
    goto :goto_1

    .line 97
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 98
    throw v0

    .line 99
    :catchall_0
    move-exception v0

    .line 100
    goto :goto_0

    .line 101
    :cond_1
    :goto_1
    iget-object p0, p0, Lulu;->i:Ljava/lang/String;

    .line 102
    .line 103
    return-object p0
.end method
