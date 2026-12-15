.class public final Lsbo;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:J

.field public final b:Lwyx;

.field public final c:Lzdi;

.field public final d:Lzkd;

.field private final e:J

.field private final f:Ljava/lang/String;

.field private final g:Ljava/lang/String;

.field private final h:Z


# direct methods
.method public constructor <init>(JLwyx;Lzdi;Lzkd;JLjava/lang/String;Ljava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-wide p1, p0, Lsbo;->a:J

    .line 5
    .line 6
    iput-object p3, p0, Lsbo;->b:Lwyx;

    .line 7
    .line 8
    iput-object p4, p0, Lsbo;->c:Lzdi;

    .line 9
    .line 10
    iput-object p5, p0, Lsbo;->d:Lzkd;

    .line 11
    .line 12
    iput-wide p6, p0, Lsbo;->e:J

    .line 13
    .line 14
    iput-object p8, p0, Lsbo;->f:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p9, p0, Lsbo;->g:Ljava/lang/String;

    .line 17
    .line 18
    iput-boolean p10, p0, Lsbo;->h:Z

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 6

    .line 1
    instance-of v0, p1, Lsbo;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lsbo;

    .line 7
    .line 8
    iget-boolean v0, p0, Lsbo;->h:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lsbo;->h:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-wide v2, p0, Lsbo;->a:J

    .line 15
    .line 16
    iget-wide v4, p1, Lsbo;->a:J

    .line 17
    .line 18
    cmp-long v0, v2, v4

    .line 19
    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    iget-wide v2, p0, Lsbo;->e:J

    .line 23
    .line 24
    iget-wide v4, p1, Lsbo;->e:J

    .line 25
    .line 26
    cmp-long v0, v2, v4

    .line 27
    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    iget-object v0, p0, Lsbo;->b:Lwyx;

    .line 31
    .line 32
    iget-object v2, p1, Lsbo;->b:Lwyx;

    .line 33
    .line 34
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_0

    .line 39
    .line 40
    iget-object v0, p0, Lsbo;->c:Lzdi;

    .line 41
    .line 42
    iget-object v2, p1, Lsbo;->c:Lzdi;

    .line 43
    .line 44
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    iget-object v0, p0, Lsbo;->d:Lzkd;

    .line 51
    .line 52
    iget-object v2, p1, Lsbo;->d:Lzkd;

    .line 53
    .line 54
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_0

    .line 59
    .line 60
    iget-object v0, p0, Lsbo;->f:Ljava/lang/String;

    .line 61
    .line 62
    iget-object v2, p1, Lsbo;->f:Ljava/lang/String;

    .line 63
    .line 64
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_0

    .line 69
    .line 70
    iget-object p0, p0, Lsbo;->g:Ljava/lang/String;

    .line 71
    .line 72
    iget-object p1, p1, Lsbo;->g:Ljava/lang/String;

    .line 73
    .line 74
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    if-eqz p0, :cond_0

    .line 79
    .line 80
    const/4 v1, 0x1

    .line 81
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-boolean v0, p0, Lsbo;->h:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lsbo;->b:Lwyx;

    .line 8
    .line 9
    iget-wide v2, p0, Lsbo;->e:J

    .line 10
    .line 11
    iget-wide v4, p0, Lsbo;->a:J

    .line 12
    .line 13
    mul-int/lit8 v0, v0, 0x1f

    .line 14
    .line 15
    invoke-static {v4, v5}, La;->j(J)I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    add-int/2addr v0, v4

    .line 20
    mul-int/lit8 v0, v0, 0x1f

    .line 21
    .line 22
    invoke-static {v2, v3}, La;->j(J)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    add-int/2addr v0, v2

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    add-int/2addr v0, v1

    .line 34
    iget-object v1, p0, Lsbo;->c:Lzdi;

    .line 35
    .line 36
    mul-int/lit8 v0, v0, 0x1f

    .line 37
    .line 38
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    add-int/2addr v0, v1

    .line 43
    iget-object v1, p0, Lsbo;->d:Lzkd;

    .line 44
    .line 45
    mul-int/lit8 v0, v0, 0x1f

    .line 46
    .line 47
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    add-int/2addr v0, v1

    .line 52
    iget-object v1, p0, Lsbo;->f:Ljava/lang/String;

    .line 53
    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    add-int/2addr v0, v1

    .line 61
    iget-object p0, p0, Lsbo;->g:Ljava/lang/String;

    .line 62
    .line 63
    mul-int/lit8 v0, v0, 0x1f

    .line 64
    .line 65
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    add-int/2addr v0, p0

    .line 70
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-wide v0, p0, Lsbo;->a:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    new-array v1, v1, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    iget-object v0, p0, Lsbo;->b:Lwyx;

    .line 15
    .line 16
    iget-object v3, p0, Lsbo;->c:Lzdi;

    .line 17
    .line 18
    iget-object v4, p0, Lsbo;->d:Lzkd;

    .line 19
    .line 20
    iget-wide v5, p0, Lsbo;->e:J

    .line 21
    .line 22
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    const/4 v6, 0x4

    .line 27
    aput-object v5, v1, v6

    .line 28
    .line 29
    iget-object v5, p0, Lsbo;->f:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v6, p0, Lsbo;->g:Ljava/lang/String;

    .line 32
    .line 33
    iget-boolean p0, p0, Lsbo;->h:Z

    .line 34
    .line 35
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    const/4 v7, 0x1

    .line 40
    aput-object v0, v1, v7

    .line 41
    .line 42
    const/4 v0, 0x2

    .line 43
    aput-object v3, v1, v0

    .line 44
    .line 45
    const/4 v0, 0x3

    .line 46
    aput-object v4, v1, v0

    .line 47
    .line 48
    const/4 v0, 0x5

    .line 49
    aput-object v5, v1, v0

    .line 50
    .line 51
    const/4 v0, 0x6

    .line 52
    aput-object v6, v1, v0

    .line 53
    .line 54
    const/4 v0, 0x7

    .line 55
    aput-object p0, v1, v0

    .line 56
    .line 57
    const-string p0, "sessionId;inputActions;keyboardLayout;unifiedParams;inputViewSessionId;conversationId;packageName;inputActionsTruncated"

    .line 58
    .line 59
    const-string v0, ";"

    .line 60
    .line 61
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    new-instance v0, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v3, "sbo["

    .line 68
    .line 69
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    :goto_0
    array-length v3, p0

    .line 73
    if-ge v2, v3, :cond_1

    .line 74
    .line 75
    aget-object v4, p0, v2

    .line 76
    .line 77
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    const/16 v4, 0x3d

    .line 81
    .line 82
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    aget-object v4, v1, v2

    .line 86
    .line 87
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    add-int/lit8 v3, v3, -0x1

    .line 91
    .line 92
    if-eq v2, v3, :cond_0

    .line 93
    .line 94
    const-string v3, ", "

    .line 95
    .line 96
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    const/16 p0, 0x5d

    .line 103
    .line 104
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    return-object p0
.end method
