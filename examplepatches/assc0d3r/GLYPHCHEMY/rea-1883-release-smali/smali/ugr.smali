.class public final Lugr;
.super Luiu;
.source "PG"


# instance fields
.field private final b:Lwyx;

.field private final c:Lwyx;

.field private final d:Lwyx;

.field private final e:Lwyx;

.field private final f:Z

.field private final g:Z

.field private final h:[B

.field private volatile transient i:Ljava/lang/String;


# direct methods
.method public constructor <init>(Lwyx;Lwyx;Lwyx;Lwyx;ZZ[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Luiu;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_3

    .line 5
    .line 6
    iput-object p1, p0, Lugr;->b:Lwyx;

    .line 7
    .line 8
    if-eqz p2, :cond_2

    .line 9
    .line 10
    iput-object p2, p0, Lugr;->c:Lwyx;

    .line 11
    .line 12
    if-eqz p3, :cond_1

    .line 13
    .line 14
    iput-object p3, p0, Lugr;->d:Lwyx;

    .line 15
    .line 16
    if-eqz p4, :cond_0

    .line 17
    .line 18
    iput-object p4, p0, Lugr;->e:Lwyx;

    .line 19
    .line 20
    iput-boolean p5, p0, Lugr;->f:Z

    .line 21
    .line 22
    iput-boolean p6, p0, Lugr;->g:Z

    .line 23
    .line 24
    iput-object p7, p0, Lugr;->h:[B

    .line 25
    .line 26
    return-void

    .line 27
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 28
    .line 29
    const-string p1, "Null removed"

    .line 30
    .line 31
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw p0

    .line 35
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 36
    .line 37
    const-string p1, "Null added"

    .line 38
    .line 39
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 44
    .line 45
    const-string p1, "Null newSelection"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 52
    .line 53
    const-string p1, "Null oldSelection"

    .line 54
    .line 55
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lugr;->d:Lwyx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lugr;->c:Lwyx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lugr;->b:Lwyx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lugr;->e:Lwyx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lugr;->f:Z

    .line 2
    .line 3
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Luiu;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast p1, Luiu;

    .line 10
    .line 11
    iget-object v1, p0, Lugr;->b:Lwyx;

    .line 12
    .line 13
    invoke-virtual {p1}, Luiu;->c()Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    iget-object v1, p0, Lugr;->c:Lwyx;

    .line 24
    .line 25
    invoke-virtual {p1}, Luiu;->b()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    iget-object v1, p0, Lugr;->d:Lwyx;

    .line 36
    .line 37
    invoke-virtual {p1}, Luiu;->a()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_1

    .line 46
    .line 47
    iget-object v1, p0, Lugr;->e:Lwyx;

    .line 48
    .line 49
    invoke-virtual {p1}, Luiu;->d()Lwyx;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_1

    .line 58
    .line 59
    iget-boolean v1, p0, Lugr;->f:Z

    .line 60
    .line 61
    invoke-virtual {p1}, Luiu;->e()Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    if-ne v1, v3, :cond_1

    .line 66
    .line 67
    iget-boolean v1, p0, Lugr;->g:Z

    .line 68
    .line 69
    invoke-virtual {p1}, Luiu;->f()Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-ne v1, v3, :cond_1

    .line 74
    .line 75
    iget-object p0, p0, Lugr;->h:[B

    .line 76
    .line 77
    instance-of v1, p1, Lugr;

    .line 78
    .line 79
    if-eqz v1, :cond_0

    .line 80
    .line 81
    check-cast p1, Lugr;

    .line 82
    .line 83
    iget-object p1, p1, Lugr;->h:[B

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_0
    invoke-virtual {p1}, Luiu;->g()[B

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    :goto_0
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-nez p0, :cond_2

    .line 95
    .line 96
    :cond_1
    move v0, v2

    .line 97
    :cond_2
    return v0
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lugr;->g:Z

    .line 2
    .line 3
    return p0
.end method

.method public final g()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lugr;->h:[B

    .line 2
    .line 3
    return-object p0
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-object v0, p0, Lugr;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->hashCode()I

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
    iget-object v2, p0, Lugr;->c:Lwyx;

    .line 12
    .line 13
    mul-int/2addr v0, v1

    .line 14
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    xor-int/2addr v0, v2

    .line 19
    iget-object v2, p0, Lugr;->d:Lwyx;

    .line 20
    .line 21
    mul-int/2addr v0, v1

    .line 22
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    xor-int/2addr v0, v2

    .line 27
    iget-object v2, p0, Lugr;->e:Lwyx;

    .line 28
    .line 29
    mul-int/2addr v0, v1

    .line 30
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    xor-int/2addr v0, v2

    .line 35
    iget-boolean v2, p0, Lugr;->f:Z

    .line 36
    .line 37
    const/16 v3, 0x4d5

    .line 38
    .line 39
    const/16 v4, 0x4cf

    .line 40
    .line 41
    const/4 v5, 0x1

    .line 42
    if-eq v5, v2, :cond_0

    .line 43
    .line 44
    move v2, v3

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    move v2, v4

    .line 47
    :goto_0
    mul-int/2addr v0, v1

    .line 48
    xor-int/2addr v0, v2

    .line 49
    mul-int/2addr v0, v1

    .line 50
    iget-boolean v2, p0, Lugr;->g:Z

    .line 51
    .line 52
    if-ne v5, v2, :cond_1

    .line 53
    .line 54
    move v3, v4

    .line 55
    :cond_1
    xor-int/2addr v0, v3

    .line 56
    mul-int/2addr v0, v1

    .line 57
    iget-object p0, p0, Lugr;->h:[B

    .line 58
    .line 59
    invoke-static {p0}, Ljava/util/Arrays;->hashCode([B)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    xor-int/2addr v0, p0

    .line 64
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lugr;->i:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lugr;->i:Ljava/lang/String;

    .line 7
    .line 8
    if-nez v0, :cond_1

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
    iget-object v1, p0, Lugr;->b:Lwyx;

    .line 18
    .line 19
    const-string v2, "old"

    .line 20
    .line 21
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v1, p0, Lugr;->c:Lwyx;

    .line 25
    .line 26
    const-string v2, "new"

    .line 27
    .line 28
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lugr;->h:[B

    .line 32
    .line 33
    if-eqz v1, :cond_0

    .line 34
    .line 35
    const/4 v1, 0x1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 v1, 0x0

    .line 38
    :goto_0
    const-string v2, "metadata"

    .line 39
    .line 40
    invoke-virtual {v0, v2, v1}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 41
    .line 42
    .line 43
    iget-boolean v1, p0, Lugr;->g:Z

    .line 44
    .line 45
    const-string v2, "last batch"

    .line 46
    .line 47
    invoke-virtual {v0, v2, v1}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    iput-object v0, p0, Lugr;->i:Ljava/lang/String;

    .line 55
    .line 56
    iget-object v0, p0, Lugr;->i:Ljava/lang/String;

    .line 57
    .line 58
    if-nez v0, :cond_1

    .line 59
    .line 60
    new-instance v0, Ljava/lang/NullPointerException;

    .line 61
    .line 62
    const-string v1, "toString() cannot return null"

    .line 63
    .line 64
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw v0

    .line 68
    :cond_1
    monitor-exit p0

    .line 69
    goto :goto_2

    .line 70
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    throw v0

    .line 72
    :catchall_0
    move-exception v0

    .line 73
    goto :goto_1

    .line 74
    :cond_2
    :goto_2
    iget-object p0, p0, Lugr;->i:Ljava/lang/String;

    .line 75
    .line 76
    return-object p0
.end method
