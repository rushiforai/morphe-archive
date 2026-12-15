.class public final Ladxc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeao;


# instance fields
.field public final a:J

.field public b:Z

.field public final c:Ladzg;

.field public final d:Ladzg;

.field public e:Z

.field final synthetic f:Ladxe;


# direct methods
.method public constructor <init>(Ladxe;JZ)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladxc;->f:Ladxe;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-wide p2, p0, Ladxc;->a:J

    .line 7
    .line 8
    iput-boolean p4, p0, Ladxc;->b:Z

    .line 9
    .line 10
    new-instance p1, Ladzg;

    .line 11
    .line 12
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Ladxc;->c:Ladzg;

    .line 16
    .line 17
    new-instance p1, Ladzg;

    .line 18
    .line 19
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Ladxc;->d:Ladzg;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final b(Ladzg;J)J
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    :goto_0
    iget-object v1, v0, Ladxc;->f:Ladxe;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    invoke-virtual {v1}, Ladxe;->l()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    iget-object v3, v1, Ladxe;->i:Ladxd;

    .line 13
    .line 14
    invoke-virtual {v3}, Ladzd;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 15
    .line 16
    .line 17
    :cond_0
    :try_start_1
    invoke-virtual {v1}, Ladxe;->c()Ladwh;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    if-eqz v3, :cond_2

    .line 22
    .line 23
    iget-boolean v3, v0, Ladxc;->b:Z

    .line 24
    .line 25
    if-nez v3, :cond_2

    .line 26
    .line 27
    iget-object v3, v1, Ladxe;->k:Ljava/io/IOException;

    .line 28
    .line 29
    if-nez v3, :cond_3

    .line 30
    .line 31
    new-instance v3, Ladxl;

    .line 32
    .line 33
    invoke-virtual {v1}, Ladxe;->c()Ladwh;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    if-nez v5, :cond_1

    .line 38
    .line 39
    invoke-static {}, Lacyo;->g()V

    .line 40
    .line 41
    .line 42
    :cond_1
    invoke-direct {v3, v5}, Ladxl;-><init>(Ladwh;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    const/4 v3, 0x0

    .line 47
    :cond_3
    :goto_1
    iget-boolean v5, v0, Ladxc;->e:Z

    .line 48
    .line 49
    if-nez v5, :cond_c

    .line 50
    .line 51
    iget-object v5, v0, Ladxc;->d:Ladzg;

    .line 52
    .line 53
    iget-wide v6, v5, Ladzg;->b:J

    .line 54
    .line 55
    const-wide/16 v8, 0x0

    .line 56
    .line 57
    cmp-long v10, v6, v8

    .line 58
    .line 59
    const/4 v13, 0x0

    .line 60
    if-lez v10, :cond_5

    .line 61
    .line 62
    const-wide/16 v14, 0x2000

    .line 63
    .line 64
    invoke-static {v14, v15, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 65
    .line 66
    .line 67
    move-result-wide v6

    .line 68
    move-object/from16 v10, p1

    .line 69
    .line 70
    invoke-virtual {v5, v10, v6, v7}, Ladzg;->b(Ladzg;J)J

    .line 71
    .line 72
    .line 73
    move-result-wide v5

    .line 74
    iget-object v7, v1, Ladxe;->c:Ladxm;

    .line 75
    .line 76
    invoke-virtual {v7, v5, v6, v8, v9}, Ladxm;->b(JJ)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v7}, Ladxm;->a()J

    .line 80
    .line 81
    .line 82
    move-result-wide v14

    .line 83
    if-nez v3, :cond_4

    .line 84
    .line 85
    iget-object v3, v1, Ladxe;->b:Ladwx;

    .line 86
    .line 87
    iget-object v4, v3, Ladwx;->q:Ladxk;

    .line 88
    .line 89
    invoke-virtual {v4}, Ladxk;->c()I

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    div-int/lit8 v4, v4, 0x2

    .line 94
    .line 95
    const-wide/16 v16, -0x1

    .line 96
    .line 97
    int-to-long v11, v4

    .line 98
    cmp-long v4, v14, v11

    .line 99
    .line 100
    if-ltz v4, :cond_6

    .line 101
    .line 102
    iget v4, v1, Ladxe;->a:I

    .line 103
    .line 104
    invoke-virtual {v3, v4, v14, v15}, Ladwx;->l(IJ)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v7, v8, v9, v14, v15}, Ladxm;->b(JJ)V

    .line 108
    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_4
    const-wide/16 v16, -0x1

    .line 112
    .line 113
    move-object v4, v3

    .line 114
    goto :goto_3

    .line 115
    :cond_5
    const-wide/16 v16, -0x1

    .line 116
    .line 117
    iget-boolean v4, v0, Ladxc;->b:Z

    .line 118
    .line 119
    if-nez v4, :cond_7

    .line 120
    .line 121
    if-nez v3, :cond_7

    .line 122
    .line 123
    invoke-virtual {v1}, Ladxe;->k()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 124
    .line 125
    .line 126
    const/4 v13, 0x1

    .line 127
    move-wide/from16 v5, v16

    .line 128
    .line 129
    :cond_6
    :goto_2
    const/4 v4, 0x0

    .line 130
    goto :goto_3

    .line 131
    :cond_7
    move-object v4, v3

    .line 132
    move-wide/from16 v5, v16

    .line 133
    .line 134
    :goto_3
    if-eqz v2, :cond_8

    .line 135
    .line 136
    :try_start_2
    iget-object v2, v1, Ladxe;->i:Ladxd;

    .line 137
    .line 138
    invoke-virtual {v2}, Ladxd;->b()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 139
    .line 140
    .line 141
    :cond_8
    monitor-exit v1

    .line 142
    if-nez v13, :cond_b

    .line 143
    .line 144
    cmp-long v0, v5, v16

    .line 145
    .line 146
    if-eqz v0, :cond_9

    .line 147
    .line 148
    move-wide v11, v5

    .line 149
    goto :goto_4

    .line 150
    :cond_9
    if-nez v4, :cond_a

    .line 151
    .line 152
    move-wide/from16 v11, v16

    .line 153
    .line 154
    :goto_4
    return-wide v11

    .line 155
    :cond_a
    throw v4

    .line 156
    :cond_b
    goto/16 :goto_0

    .line 157
    .line 158
    :cond_c
    :try_start_3
    new-instance v0, Ljava/io/IOException;

    .line 159
    .line 160
    const-string v3, "stream closed"

    .line 161
    .line 162
    invoke-direct {v0, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 166
    :catchall_0
    move-exception v0

    .line 167
    if-eqz v2, :cond_d

    .line 168
    .line 169
    :try_start_4
    iget-object v2, v1, Ladxe;->i:Ladxd;

    .line 170
    .line 171
    invoke-virtual {v2}, Ladxd;->b()V

    .line 172
    .line 173
    .line 174
    :cond_d
    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 175
    :catchall_1
    move-exception v0

    .line 176
    monitor-exit v1

    .line 177
    throw v0
.end method

.method public final c(J)V
    .locals 1

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    iget-object p0, p0, Ladxc;->f:Ladxe;

    .line 4
    .line 5
    iget-object p0, p0, Ladxe;->b:Ladwx;

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Ladwx;->g(J)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final close()V
    .locals 4

    .line 1
    iget-object v0, p0, Ladxc;->f:Ladxe;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x1

    .line 5
    :try_start_0
    iput-boolean v1, p0, Ladxc;->e:Z

    .line 6
    .line 7
    iget-object v1, p0, Ladxc;->d:Ladzg;

    .line 8
    .line 9
    iget-wide v2, v1, Ladzg;->b:J

    .line 10
    .line 11
    invoke-virtual {v1}, Ladzg;->z()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Object;->notifyAll()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    monitor-exit v0

    .line 18
    const-wide/16 v0, 0x0

    .line 19
    .line 20
    cmp-long v0, v2, v0

    .line 21
    .line 22
    if-lez v0, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0, v2, v3}, Ladxc;->c(J)V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-object p0, p0, Ladxc;->f:Ladxe;

    .line 28
    .line 29
    invoke-virtual {p0}, Ladxe;->e()V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    monitor-exit v0

    .line 35
    throw p0
.end method

.method public final jV()Laeaq;
    .locals 0

    .line 1
    iget-object p0, p0, Ladxc;->f:Ladxe;

    .line 2
    .line 3
    iget-object p0, p0, Ladxe;->i:Ladxd;

    .line 4
    .line 5
    return-object p0
.end method
