.class final Luno;
.super Luoh;
.source "PG"


# instance fields
.field private final a:Luls;

.field private final b:Lulk;

.field private final c:Lulh;

.field private final d:Lult;

.field private final e:Lwze;

.field private final f:Lujf;

.field private volatile transient g:Luli;

.field private volatile transient h:Ljava/lang/String;


# direct methods
.method public constructor <init>(Luls;Lulk;Lulh;Lult;Lwze;Lujf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Luoh;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    iput-object p1, p0, Luno;->a:Luls;

    .line 7
    .line 8
    iput-object p2, p0, Luno;->b:Lulk;

    .line 9
    .line 10
    iput-object p3, p0, Luno;->c:Lulh;

    .line 11
    .line 12
    iput-object p4, p0, Luno;->d:Lult;

    .line 13
    .line 14
    iput-object p5, p0, Luno;->e:Lwze;

    .line 15
    .line 16
    iput-object p6, p0, Luno;->f:Lujf;

    .line 17
    .line 18
    return-void

    .line 19
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 20
    .line 21
    const-string p1, "Null slice"

    .line 22
    .line 23
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0
.end method


# virtual methods
.method public final a()Lujf;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->f:Lujf;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Lulh;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->c:Lulh;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lulk;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->b:Lulk;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Luls;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->a:Luls;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Lult;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->d:Lult;

    .line 2
    .line 3
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Luoh;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast p1, Luoh;

    .line 10
    .line 11
    iget-object v1, p0, Luno;->a:Luls;

    .line 12
    .line 13
    invoke-virtual {p1}, Luoh;->d()Luls;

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
    if-eqz v1, :cond_1

    .line 22
    .line 23
    iget-object v1, p0, Luno;->b:Lulk;

    .line 24
    .line 25
    invoke-virtual {p1}, Luoh;->c()Lulk;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    iget-object v1, p0, Luno;->c:Lulh;

    .line 36
    .line 37
    invoke-virtual {p1}, Luoh;->b()Lulh;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-eqz v1, :cond_1

    .line 46
    .line 47
    iget-object v1, p0, Luno;->d:Lult;

    .line 48
    .line 49
    if-nez v1, :cond_0

    .line 50
    .line 51
    invoke-virtual {p1}, Luoh;->e()Lult;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    if-nez v1, :cond_1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    invoke-virtual {p1}, Luoh;->e()Lult;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_1

    .line 67
    .line 68
    :goto_0
    iget-object v1, p0, Luno;->e:Lwze;

    .line 69
    .line 70
    invoke-virtual {p1}, Luoh;->f()Lwze;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-static {v1, v3}, Lwcs;->X(Ljava/util/Map;Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-eqz v1, :cond_1

    .line 79
    .line 80
    iget-object p0, p0, Luno;->f:Lujf;

    .line 81
    .line 82
    invoke-virtual {p1}, Luoh;->a()Lujf;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    if-nez p0, :cond_2

    .line 91
    .line 92
    :cond_1
    move v0, v2

    .line 93
    :cond_2
    return v0
.end method

.method public final f()Lwze;
    .locals 0

    .line 1
    iget-object p0, p0, Luno;->e:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g()Luli;
    .locals 7

    .line 1
    iget-object v0, p0, Luno;->g:Luli;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Luno;->g:Luli;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Luno;->f:Lujf;

    .line 11
    .line 12
    iget-object v0, p0, Luno;->a:Luls;

    .line 13
    .line 14
    invoke-virtual {v0}, Luls;->c()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    invoke-virtual {v0}, Luls;->b()I

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    invoke-virtual {v0}, Luls;->d()I

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    invoke-virtual {v0}, Luls;->a()I

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    invoke-virtual {v0}, Luls;->e()I

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    sget-object v0, Luli;->g:Luli;

    .line 35
    .line 36
    new-instance v0, Lule;

    .line 37
    .line 38
    invoke-direct/range {v0 .. v6}, Lule;-><init>(Lujf;IIIII)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Luno;->g:Luli;

    .line 42
    .line 43
    iget-object v0, p0, Luno;->g:Luli;

    .line 44
    .line 45
    if-nez v0, :cond_0

    .line 46
    .line 47
    new-instance v0, Ljava/lang/NullPointerException;

    .line 48
    .line 49
    const-string v1, "fetchParams() cannot return null"

    .line 50
    .line 51
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw v0

    .line 55
    :cond_0
    monitor-exit p0

    .line 56
    goto :goto_1

    .line 57
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    throw v0

    .line 59
    :catchall_0
    move-exception v0

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    :goto_1
    iget-object p0, p0, Luno;->g:Luli;

    .line 62
    .line 63
    return-object p0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Luno;->a:Luls;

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
    iget-object v2, p0, Luno;->b:Lulk;

    .line 12
    .line 13
    mul-int/2addr v0, v1

    .line 14
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    xor-int/2addr v0, v2

    .line 19
    iget-object v2, p0, Luno;->c:Lulh;

    .line 20
    .line 21
    mul-int/2addr v0, v1

    .line 22
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    xor-int/2addr v0, v2

    .line 27
    iget-object v2, p0, Luno;->d:Lult;

    .line 28
    .line 29
    if-nez v2, :cond_0

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    :goto_0
    mul-int/2addr v0, v1

    .line 38
    xor-int/2addr v0, v2

    .line 39
    mul-int/2addr v0, v1

    .line 40
    iget-object v2, p0, Luno;->e:Lwze;

    .line 41
    .line 42
    invoke-virtual {v2}, Lwze;->hashCode()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    xor-int/2addr v0, v2

    .line 47
    mul-int/2addr v0, v1

    .line 48
    iget-object p0, p0, Luno;->f:Lujf;

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    xor-int/2addr v0, p0

    .line 55
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Luno;->h:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Luno;->h:Ljava/lang/String;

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
    invoke-virtual {v0}, Lwrj;->d()V

    .line 18
    .line 19
    .line 20
    iget-object v1, p0, Luno;->b:Lulk;

    .line 21
    .line 22
    invoke-static {v1}, Lvki;->E(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    const-string v2, "fetcher"

    .line 27
    .line 28
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Luno;->d:Lult;

    .line 32
    .line 33
    invoke-static {v1}, Lvki;->E(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    const-string v2, "unpacker"

    .line 38
    .line 39
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v1, p0, Luno;->e:Lwze;

    .line 43
    .line 44
    invoke-virtual {v1}, Lwze;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-nez v2, :cond_0

    .line 49
    .line 50
    invoke-virtual {v1}, Lwze;->js()Lxaf;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_0

    .line 63
    .line 64
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    check-cast v2, Ljava/util/Map$Entry;

    .line 69
    .line 70
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Ljava/lang/String;

    .line 75
    .line 76
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    check-cast v2, Lunq;

    .line 81
    .line 82
    invoke-static {v2}, Lvki;->E(Ljava/lang/Object;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    new-instance v4, Ljava/lang/StringBuilder;

    .line 87
    .line 88
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    const-string v3, ": "

    .line 95
    .line 96
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    const-string v3, "validator"

    .line 107
    .line 108
    invoke-virtual {v0, v3, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_0
    iget-object v1, p0, Luno;->a:Luls;

    .line 113
    .line 114
    invoke-virtual {v1}, Luls;->f()Lulo;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-virtual {v1}, Lulo;->d()J

    .line 119
    .line 120
    .line 121
    move-result-wide v1

    .line 122
    const-string v3, "size"

    .line 123
    .line 124
    invoke-virtual {v0, v3, v1, v2}, Lwrj;->g(Ljava/lang/String;J)V

    .line 125
    .line 126
    .line 127
    iget-object v1, p0, Luno;->c:Lulh;

    .line 128
    .line 129
    iget-wide v2, v1, Lulh;->a:J

    .line 130
    .line 131
    const-string v4, "compressed"

    .line 132
    .line 133
    invoke-virtual {v0, v4, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 134
    .line 135
    .line 136
    iget-object v1, v1, Lulh;->b:Ljava/lang/String;

    .line 137
    .line 138
    const-string v2, "scheme"

    .line 139
    .line 140
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p0}, Luoh;->g()Luli;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    const-string v2, "params"

    .line 148
    .line 149
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    iput-object v0, p0, Luno;->h:Ljava/lang/String;

    .line 157
    .line 158
    iget-object v0, p0, Luno;->h:Ljava/lang/String;

    .line 159
    .line 160
    if-nez v0, :cond_1

    .line 161
    .line 162
    new-instance v0, Ljava/lang/NullPointerException;

    .line 163
    .line 164
    const-string v1, "toString() cannot return null"

    .line 165
    .line 166
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw v0

    .line 170
    :cond_1
    monitor-exit p0

    .line 171
    goto :goto_2

    .line 172
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 173
    throw v0

    .line 174
    :catchall_0
    move-exception v0

    .line 175
    goto :goto_1

    .line 176
    :cond_2
    :goto_2
    iget-object p0, p0, Luno;->h:Ljava/lang/String;

    .line 177
    .line 178
    return-object p0
.end method
