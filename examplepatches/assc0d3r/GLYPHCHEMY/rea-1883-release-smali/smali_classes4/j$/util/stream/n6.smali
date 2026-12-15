.class public final Lj$/util/stream/n6;
.super Lj$/util/stream/b;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final j:Lj$/util/stream/a;

.field public final k:Ljava/util/function/IntFunction;

.field public final l:J

.field public final m:J

.field public n:J

.field public volatile o:Z


# direct methods
.method public constructor <init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;JJ)V
    .locals 0

    .line 21
    invoke-direct {p0, p2, p3}, Lj$/util/stream/b;-><init>(Lj$/util/stream/a;Lj$/util/Spliterator;)V

    .line 22
    iput-object p1, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 23
    iput-object p4, p0, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 24
    iput-wide p5, p0, Lj$/util/stream/n6;->l:J

    .line 25
    iput-wide p7, p0, Lj$/util/stream/n6;->m:J

    return-void
.end method

.method public constructor <init>(Lj$/util/stream/n6;Lj$/util/Spliterator;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Lj$/util/stream/b;-><init>(Lj$/util/stream/b;Lj$/util/Spliterator;)V

    .line 2
    .line 3
    .line 4
    iget-object p2, p1, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 5
    .line 6
    iput-object p2, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 7
    .line 8
    iget-object p2, p1, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 9
    .line 10
    iput-object p2, p0, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 11
    .line 12
    iget-wide v0, p1, Lj$/util/stream/n6;->l:J

    .line 13
    .line 14
    iput-wide v0, p0, Lj$/util/stream/n6;->l:J

    .line 15
    .line 16
    iget-wide p1, p1, Lj$/util/stream/n6;->m:J

    .line 17
    .line 18
    iput-wide p1, p0, Lj$/util/stream/n6;->m:J

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lj$/util/stream/d;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-wide/16 v1, -0x1

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    sget-object v0, Lj$/util/stream/t7;->SIZED:Lj$/util/stream/t7;

    .line 10
    .line 11
    iget-object v3, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 12
    .line 13
    iget v4, v3, Lj$/util/stream/a;->c:I

    .line 14
    .line 15
    iget v0, v0, Lj$/util/stream/t7;->e:I

    .line 16
    .line 17
    and-int/2addr v4, v0

    .line 18
    if-ne v4, v0, :cond_0

    .line 19
    .line 20
    iget-object v0, p0, Lj$/util/stream/d;->b:Lj$/util/Spliterator;

    .line 21
    .line 22
    invoke-virtual {v3, v0}, Lj$/util/stream/a;->B(Lj$/util/Spliterator;)J

    .line 23
    .line 24
    .line 25
    move-result-wide v1

    .line 26
    :cond_0
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 27
    .line 28
    iget-object v3, p0, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2, v3}, Lj$/util/stream/a;->E(JLjava/util/function/IntFunction;)Lj$/util/stream/k2;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iget-object v1, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 35
    .line 36
    iget-object v2, p0, Lj$/util/stream/d;->a:Lj$/util/stream/a;

    .line 37
    .line 38
    iget v2, v2, Lj$/util/stream/a;->f:I

    .line 39
    .line 40
    invoke-virtual {v1, v2, v0}, Lj$/util/stream/a;->I(ILj$/util/stream/d6;)Lj$/util/stream/d6;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    iget-object v2, p0, Lj$/util/stream/d;->a:Lj$/util/stream/a;

    .line 45
    .line 46
    invoke-virtual {v2, v1}, Lj$/util/stream/a;->N(Lj$/util/stream/d6;)Lj$/util/stream/d6;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iget-object p0, p0, Lj$/util/stream/d;->b:Lj$/util/Spliterator;

    .line 51
    .line 52
    invoke-virtual {v2, p0, v1}, Lj$/util/stream/a;->l(Lj$/util/Spliterator;Lj$/util/stream/d6;)Z

    .line 53
    .line 54
    .line 55
    invoke-interface {v0}, Lj$/util/stream/k2;->build()Lj$/util/stream/s2;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    goto :goto_1

    .line 60
    :cond_1
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 61
    .line 62
    iget-object v3, p0, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 63
    .line 64
    invoke-virtual {v0, v1, v2, v3}, Lj$/util/stream/a;->E(JLjava/util/function/IntFunction;)Lj$/util/stream/k2;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    iget-wide v1, p0, Lj$/util/stream/n6;->l:J

    .line 69
    .line 70
    const-wide/16 v3, 0x0

    .line 71
    .line 72
    cmp-long v1, v1, v3

    .line 73
    .line 74
    if-nez v1, :cond_2

    .line 75
    .line 76
    iget-object v1, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 77
    .line 78
    iget-object v2, p0, Lj$/util/stream/d;->a:Lj$/util/stream/a;

    .line 79
    .line 80
    iget v2, v2, Lj$/util/stream/a;->f:I

    .line 81
    .line 82
    invoke-virtual {v1, v2, v0}, Lj$/util/stream/a;->I(ILj$/util/stream/d6;)Lj$/util/stream/d6;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    iget-object v2, p0, Lj$/util/stream/d;->a:Lj$/util/stream/a;

    .line 87
    .line 88
    invoke-virtual {v2, v1}, Lj$/util/stream/a;->N(Lj$/util/stream/d6;)Lj$/util/stream/d6;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    iget-object v3, p0, Lj$/util/stream/d;->b:Lj$/util/Spliterator;

    .line 93
    .line 94
    invoke-virtual {v2, v3, v1}, Lj$/util/stream/a;->l(Lj$/util/Spliterator;Lj$/util/stream/d6;)Z

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    iget-object v1, p0, Lj$/util/stream/d;->a:Lj$/util/stream/a;

    .line 99
    .line 100
    iget-object v2, p0, Lj$/util/stream/d;->b:Lj$/util/Spliterator;

    .line 101
    .line 102
    invoke-virtual {v1, v2, v0}, Lj$/util/stream/a;->M(Lj$/util/Spliterator;Lj$/util/stream/d6;)V

    .line 103
    .line 104
    .line 105
    :goto_0
    invoke-interface {v0}, Lj$/util/stream/k2;->build()Lj$/util/stream/s2;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-interface {v0}, Lj$/util/stream/s2;->count()J

    .line 110
    .line 111
    .line 112
    move-result-wide v1

    .line 113
    iput-wide v1, p0, Lj$/util/stream/n6;->n:J

    .line 114
    .line 115
    const/4 v1, 0x1

    .line 116
    iput-boolean v1, p0, Lj$/util/stream/n6;->o:Z

    .line 117
    .line 118
    const/4 v1, 0x0

    .line 119
    iput-object v1, p0, Lj$/util/stream/d;->b:Lj$/util/Spliterator;

    .line 120
    .line 121
    move-object p0, v0

    .line 122
    :goto_1
    return-object p0
.end method

.method public final e(Lj$/util/Spliterator;)Lj$/util/stream/d;
    .locals 1

    .line 1
    new-instance v0, Lj$/util/stream/n6;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lj$/util/stream/n6;-><init>(Lj$/util/stream/n6;Lj$/util/Spliterator;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final h()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lj$/util/stream/b;->i:Z

    .line 3
    .line 4
    iget-boolean v0, p0, Lj$/util/stream/n6;->o:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 9
    .line 10
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Lj$/util/stream/l4;->E(Lj$/util/stream/u7;)Lj$/util/stream/m3;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {p0, v0}, Lj$/util/stream/b;->f(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final j()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 2
    .line 3
    invoke-virtual {p0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lj$/util/stream/l4;->E(Lj$/util/stream/u7;)Lj$/util/stream/m3;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final l(J)J
    .locals 4

    .line 1
    iget-boolean v0, p0, Lj$/util/stream/n6;->o:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide p0, p0, Lj$/util/stream/n6;->n:J

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object v0, p0, Lj$/util/stream/d;->d:Lj$/util/stream/d;

    .line 9
    .line 10
    check-cast v0, Lj$/util/stream/n6;

    .line 11
    .line 12
    iget-object v1, p0, Lj$/util/stream/d;->e:Lj$/util/stream/d;

    .line 13
    .line 14
    check-cast v1, Lj$/util/stream/n6;

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    invoke-virtual {v0, p1, p2}, Lj$/util/stream/n6;->l(J)J

    .line 21
    .line 22
    .line 23
    move-result-wide v2

    .line 24
    cmp-long p0, v2, p1

    .line 25
    .line 26
    if-ltz p0, :cond_1

    .line 27
    .line 28
    move-wide p0, v2

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    invoke-virtual {v1, p1, p2}, Lj$/util/stream/n6;->l(J)J

    .line 31
    .line 32
    .line 33
    move-result-wide p0

    .line 34
    add-long/2addr p0, v2

    .line 35
    goto :goto_0

    .line 36
    :cond_2
    iget-wide p0, p0, Lj$/util/stream/n6;->n:J

    .line 37
    .line 38
    :goto_0
    return-wide p0
.end method

.method public final onCompletion(Ljava/util/concurrent/CountedCompleter;)V
    .locals 12

    .line 1
    iget-object v0, p0, Lj$/util/stream/d;->d:Lj$/util/stream/d;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const-wide/16 v2, 0x0

    .line 5
    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    check-cast v0, Lj$/util/stream/n6;

    .line 9
    .line 10
    iget-wide v4, v0, Lj$/util/stream/n6;->n:J

    .line 11
    .line 12
    iget-object v0, p0, Lj$/util/stream/d;->e:Lj$/util/stream/d;

    .line 13
    .line 14
    check-cast v0, Lj$/util/stream/n6;

    .line 15
    .line 16
    iget-wide v6, v0, Lj$/util/stream/n6;->n:J

    .line 17
    .line 18
    add-long/2addr v4, v6

    .line 19
    iput-wide v4, p0, Lj$/util/stream/n6;->n:J

    .line 20
    .line 21
    iget-boolean v0, p0, Lj$/util/stream/b;->i:Z

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iput-wide v2, p0, Lj$/util/stream/n6;->n:J

    .line 26
    .line 27
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 28
    .line 29
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-static {v0}, Lj$/util/stream/l4;->E(Lj$/util/stream/u7;)Lj$/util/stream/m3;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-wide v4, p0, Lj$/util/stream/n6;->n:J

    .line 39
    .line 40
    cmp-long v0, v4, v2

    .line 41
    .line 42
    if-nez v0, :cond_1

    .line 43
    .line 44
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 45
    .line 46
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-static {v0}, Lj$/util/stream/l4;->E(Lj$/util/stream/u7;)Lj$/util/stream/m3;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    iget-object v0, p0, Lj$/util/stream/d;->d:Lj$/util/stream/d;

    .line 56
    .line 57
    check-cast v0, Lj$/util/stream/n6;

    .line 58
    .line 59
    iget-wide v4, v0, Lj$/util/stream/n6;->n:J

    .line 60
    .line 61
    cmp-long v0, v4, v2

    .line 62
    .line 63
    if-nez v0, :cond_2

    .line 64
    .line 65
    iget-object v0, p0, Lj$/util/stream/d;->e:Lj$/util/stream/d;

    .line 66
    .line 67
    check-cast v0, Lj$/util/stream/n6;

    .line 68
    .line 69
    invoke-virtual {v0}, Lj$/util/stream/b;->k()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lj$/util/stream/s2;

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iget-object v0, p0, Lj$/util/stream/n6;->j:Lj$/util/stream/a;

    .line 77
    .line 78
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    iget-object v4, p0, Lj$/util/stream/d;->d:Lj$/util/stream/d;

    .line 83
    .line 84
    check-cast v4, Lj$/util/stream/n6;

    .line 85
    .line 86
    invoke-virtual {v4}, Lj$/util/stream/b;->k()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    check-cast v4, Lj$/util/stream/s2;

    .line 91
    .line 92
    iget-object v5, p0, Lj$/util/stream/d;->e:Lj$/util/stream/d;

    .line 93
    .line 94
    check-cast v5, Lj$/util/stream/n6;

    .line 95
    .line 96
    invoke-virtual {v5}, Lj$/util/stream/b;->k()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    check-cast v5, Lj$/util/stream/s2;

    .line 101
    .line 102
    invoke-static {v0, v4, v5}, Lj$/util/stream/l4;->C(Lj$/util/stream/u7;Lj$/util/stream/s2;Lj$/util/stream/s2;)Lj$/util/stream/u2;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    :goto_0
    move-object v4, v0

    .line 107
    invoke-virtual {p0}, Lj$/util/stream/d;->d()Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    if-eqz v0, :cond_4

    .line 112
    .line 113
    iget-wide v5, p0, Lj$/util/stream/n6;->m:J

    .line 114
    .line 115
    cmp-long v0, v5, v2

    .line 116
    .line 117
    if-ltz v0, :cond_3

    .line 118
    .line 119
    invoke-interface {v4}, Lj$/util/stream/s2;->count()J

    .line 120
    .line 121
    .line 122
    move-result-wide v5

    .line 123
    iget-wide v7, p0, Lj$/util/stream/n6;->l:J

    .line 124
    .line 125
    iget-wide v9, p0, Lj$/util/stream/n6;->m:J

    .line 126
    .line 127
    add-long/2addr v7, v9

    .line 128
    invoke-static {v5, v6, v7, v8}, Ljava/lang/Math;->min(JJ)J

    .line 129
    .line 130
    .line 131
    move-result-wide v5

    .line 132
    goto :goto_1

    .line 133
    :cond_3
    iget-wide v5, p0, Lj$/util/stream/n6;->n:J

    .line 134
    .line 135
    :goto_1
    move-wide v7, v5

    .line 136
    iget-wide v5, p0, Lj$/util/stream/n6;->l:J

    .line 137
    .line 138
    iget-object v9, p0, Lj$/util/stream/n6;->k:Ljava/util/function/IntFunction;

    .line 139
    .line 140
    invoke-interface/range {v4 .. v9}, Lj$/util/stream/s2;->k(JJLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 141
    .line 142
    .line 143
    move-result-object v4

    .line 144
    :cond_4
    invoke-virtual {p0, v4}, Lj$/util/stream/b;->f(Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    iput-boolean v1, p0, Lj$/util/stream/n6;->o:Z

    .line 148
    .line 149
    :cond_5
    iget-wide v4, p0, Lj$/util/stream/n6;->m:J

    .line 150
    .line 151
    cmp-long v0, v4, v2

    .line 152
    .line 153
    if-ltz v0, :cond_a

    .line 154
    .line 155
    invoke-virtual {p0}, Lj$/util/stream/d;->d()Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-nez v0, :cond_a

    .line 160
    .line 161
    iget-wide v2, p0, Lj$/util/stream/n6;->l:J

    .line 162
    .line 163
    iget-wide v4, p0, Lj$/util/stream/n6;->m:J

    .line 164
    .line 165
    add-long/2addr v2, v4

    .line 166
    iget-boolean v0, p0, Lj$/util/stream/n6;->o:Z

    .line 167
    .line 168
    if-eqz v0, :cond_6

    .line 169
    .line 170
    iget-wide v4, p0, Lj$/util/stream/n6;->n:J

    .line 171
    .line 172
    goto :goto_2

    .line 173
    :cond_6
    invoke-virtual {p0, v2, v3}, Lj$/util/stream/n6;->l(J)J

    .line 174
    .line 175
    .line 176
    move-result-wide v4

    .line 177
    :goto_2
    cmp-long v0, v4, v2

    .line 178
    .line 179
    if-gez v0, :cond_9

    .line 180
    .line 181
    invoke-virtual {p0}, Lj$/util/stream/d;->b()Lj$/util/stream/d;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    check-cast v0, Lj$/util/stream/n6;

    .line 186
    .line 187
    move-object v6, p0

    .line 188
    :goto_3
    if-eqz v0, :cond_8

    .line 189
    .line 190
    iget-object v7, v0, Lj$/util/stream/d;->e:Lj$/util/stream/d;

    .line 191
    .line 192
    if-ne v6, v7, :cond_7

    .line 193
    .line 194
    iget-object v6, v0, Lj$/util/stream/d;->d:Lj$/util/stream/d;

    .line 195
    .line 196
    check-cast v6, Lj$/util/stream/n6;

    .line 197
    .line 198
    if-eqz v6, :cond_7

    .line 199
    .line 200
    invoke-virtual {v6, v2, v3}, Lj$/util/stream/n6;->l(J)J

    .line 201
    .line 202
    .line 203
    move-result-wide v6

    .line 204
    add-long/2addr v6, v4

    .line 205
    cmp-long v4, v6, v2

    .line 206
    .line 207
    if-gez v4, :cond_9

    .line 208
    .line 209
    move-wide v4, v6

    .line 210
    :cond_7
    invoke-virtual {v0}, Lj$/util/stream/d;->b()Lj$/util/stream/d;

    .line 211
    .line 212
    .line 213
    move-result-object v6

    .line 214
    check-cast v6, Lj$/util/stream/n6;

    .line 215
    .line 216
    move-object v11, v6

    .line 217
    move-object v6, v0

    .line 218
    move-object v0, v11

    .line 219
    goto :goto_3

    .line 220
    :cond_8
    cmp-long v0, v4, v2

    .line 221
    .line 222
    not-int v0, v0

    .line 223
    ushr-int/lit8 v1, v0, 0x1f

    .line 224
    .line 225
    :cond_9
    if-eqz v1, :cond_a

    .line 226
    .line 227
    invoke-virtual {p0}, Lj$/util/stream/b;->i()V

    .line 228
    .line 229
    .line 230
    :cond_a
    invoke-super {p0, p1}, Lj$/util/stream/d;->onCompletion(Ljava/util/concurrent/CountedCompleter;)V

    .line 231
    .line 232
    .line 233
    return-void
.end method
