.class final Lwpd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final a:Lacdr;


# direct methods
.method public constructor <init>(Lacdr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwpd;->a:Lacdr;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    instance-of v0, p1, Ljava/util/concurrent/ExecutionException;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :cond_0
    iget-object p0, p0, Lwpd;->a:Lacdr;

    .line 10
    .line 11
    instance-of v0, p1, Lwoy;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    move-object v0, p1

    .line 16
    check-cast v0, Lwoy;

    .line 17
    .line 18
    invoke-interface {v0}, Lwoy;->a()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lacdr;->a:Labyw;

    .line 25
    .line 26
    sget-object v0, Lacdg;->l:Lacdg;

    .line 27
    .line 28
    const-string v1, "Credentials failed to obtain metadata"

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {v0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p0, p1}, Labyw;->a(Lacdg;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget-object p0, p0, Lacdr;->a:Labyw;

    .line 43
    .line 44
    sget-object v0, Lacdg;->g:Lacdg;

    .line 45
    .line 46
    const-string v1, "Failed computing credential metadata"

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {v0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p0, p1}, Labyw;->a(Lacdg;)V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    check-cast p1, Lwpe;

    .line 2
    .line 3
    iget-object p1, p1, Lwpe;->b:Ljava/util/Map;

    .line 4
    .line 5
    iget-object p0, p0, Lwpd;->a:Lacdr;

    .line 6
    .line 7
    :try_start_0
    iget-object v0, p0, Lacdr;->b:Lacdu;

    .line 8
    .line 9
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 10
    :try_start_1
    iget-object v1, v0, Lacdu;->e:Ljava/util/Map;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    if-eq v1, p1, :cond_4

    .line 15
    .line 16
    :cond_0
    new-instance v1, Lacca;

    .line 17
    .line 18
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-eqz v3, :cond_3

    .line 34
    .line 35
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    check-cast v3, Ljava/lang/String;

    .line 40
    .line 41
    const-string v4, "-bin"

    .line 42
    .line 43
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_1

    .line 48
    .line 49
    sget-object v4, Lacca;->b:Lacbt;

    .line 50
    .line 51
    sget v5, Lacbv;->d:I

    .line 52
    .line 53
    new-instance v5, Lacbs;

    .line 54
    .line 55
    invoke-direct {v5, v3, v4}, Lacbs;-><init>(Ljava/lang/String;Lacbt;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {p1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Ljava/util/List;

    .line 63
    .line 64
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    if-eqz v4, :cond_2

    .line 73
    .line 74
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    check-cast v4, Ljava/lang/String;

    .line 79
    .line 80
    sget-object v6, Lxnn;->d:Lxnn;

    .line 81
    .line 82
    invoke-virtual {v6, v4}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-virtual {v1, v5, v4}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_1
    sget-object v4, Lacca;->c:Lacbr;

    .line 91
    .line 92
    sget v5, Lacbv;->d:I

    .line 93
    .line 94
    new-instance v5, Lacbq;

    .line 95
    .line 96
    invoke-direct {v5, v3, v4}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {p1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    check-cast v3, Ljava/util/List;

    .line 104
    .line 105
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-eqz v4, :cond_2

    .line 114
    .line 115
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    check-cast v4, Ljava/lang/String;

    .line 120
    .line 121
    invoke-virtual {v1, v5, v4}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_2
    goto :goto_0

    .line 126
    :cond_3
    iput-object v1, v0, Lacdu;->d:Lacca;

    .line 127
    .line 128
    iput-object p1, v0, Lacdu;->e:Ljava/util/Map;

    .line 129
    .line 130
    :cond_4
    iget-object p1, v0, Lacdu;->d:Lacca;

    .line 131
    .line 132
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 133
    iget-object p0, p0, Lacdr;->a:Labyw;

    .line 134
    .line 135
    iget-boolean v0, p0, Labyw;->i:Z

    .line 136
    .line 137
    xor-int/lit8 v0, v0, 0x1

    .line 138
    .line 139
    const-string v1, "apply() or fail() already called"

    .line 140
    .line 141
    invoke-static {v0, v1}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    const-string v0, "headers"

    .line 145
    .line 146
    invoke-static {p1, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    iget-object v0, p0, Labyw;->c:Lacca;

    .line 150
    .line 151
    invoke-virtual {v0, p1}, Lacca;->e(Lacca;)V

    .line 152
    .line 153
    .line 154
    iget-object p1, p0, Labyw;->e:Labzq;

    .line 155
    .line 156
    invoke-virtual {p1}, Labzq;->a()Labzq;

    .line 157
    .line 158
    .line 159
    move-result-object p1

    .line 160
    :try_start_2
    iget-object v1, p0, Labyw;->a:Lache;

    .line 161
    .line 162
    iget-object v2, p0, Labyw;->b:Lacce;

    .line 163
    .line 164
    iget-object v3, p0, Labyw;->d:Labyz;

    .line 165
    .line 166
    iget-object v4, p0, Labyw;->f:[Labzf;

    .line 167
    .line 168
    invoke-interface {v1, v2, v0, v3, v4}, Lache;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 169
    .line 170
    .line 171
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 172
    iget-object v1, p0, Labyw;->e:Labzq;

    .line 173
    .line 174
    invoke-virtual {v1, p1}, Labzq;->c(Labzq;)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {p0, v0}, Labyw;->b(Lachb;)V

    .line 178
    .line 179
    .line 180
    goto :goto_4

    .line 181
    :catchall_0
    move-exception v0

    .line 182
    iget-object p0, p0, Labyw;->e:Labzq;

    .line 183
    .line 184
    invoke-virtual {p0, p1}, Labzq;->c(Labzq;)V

    .line 185
    .line 186
    .line 187
    throw v0

    .line 188
    :goto_3
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 189
    :try_start_4
    throw p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 190
    :catchall_1
    move-exception p1

    .line 191
    goto :goto_3

    .line 192
    :catchall_2
    move-exception p1

    .line 193
    iget-object p0, p0, Lacdr;->a:Labyw;

    .line 194
    .line 195
    sget-object v0, Lacdg;->g:Lacdg;

    .line 196
    .line 197
    const-string v1, "Failed to convert credential metadata"

    .line 198
    .line 199
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    invoke-virtual {v0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    invoke-virtual {p0, p1}, Labyw;->a(Lacdg;)V

    .line 208
    .line 209
    .line 210
    :goto_4
    return-void
.end method
