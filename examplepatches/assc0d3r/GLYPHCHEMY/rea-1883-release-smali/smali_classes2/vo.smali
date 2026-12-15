.class public final Lvo;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lvp;

.field final synthetic c:Z

.field final synthetic d:Z

.field final synthetic e:Ladby;


# direct methods
.method public constructor <init>(Lacvx;Lvp;Ladby;ZZ)V
    .locals 0

    .line 1
    iput-object p2, p0, Lvo;->b:Lvp;

    .line 2
    .line 3
    iput-object p3, p0, Lvo;->e:Ladby;

    .line 4
    .line 5
    iput-boolean p4, p0, Lvo;->c:Z

    .line 6
    .line 7
    iput-boolean p5, p0, Lvo;->d:Z

    .line 8
    .line 9
    const/4 p2, 0x2

    .line 10
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lvo;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lvo;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lvo;->a:I

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Lvo;->b:Lvp;

    .line 13
    .line 14
    iget-object p1, p1, Lvp;->i:Ladco;

    .line 15
    .line 16
    if-eqz p1, :cond_2

    .line 17
    .line 18
    iput v3, p0, Lvo;->a:I

    .line 19
    .line 20
    invoke-interface {p1, p0}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    if-eq p1, v0, :cond_a

    .line 25
    .line 26
    :cond_0
    check-cast p1, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    iget-object p1, p0, Lvo;->b:Lvp;

    .line 35
    .line 36
    iget-object v0, p1, Lvp;->b:Ljava/lang/Object;

    .line 37
    .line 38
    monitor-enter v0

    .line 39
    :try_start_0
    invoke-virtual {p1, v2}, Lvp;->g(I)Z

    .line 40
    .line 41
    .line 42
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    monitor-exit v0

    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    iget-object p1, p0, Lvo;->b:Lvp;

    .line 47
    .line 48
    invoke-virtual {p1}, Lvp;->f()V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object p0, p0, Lvo;->e:Ladby;

    .line 52
    .line 53
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 54
    .line 55
    const-string v0, "Low Light Boost is disabled when expected frame rate range exceeds 30."

    .line 56
    .line 57
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 61
    .line 62
    .line 63
    goto/16 :goto_3

    .line 64
    .line 65
    :catchall_0
    move-exception p0

    .line 66
    monitor-exit v0

    .line 67
    throw p0

    .line 68
    :cond_2
    iget-object p1, p0, Lvo;->b:Lvp;

    .line 69
    .line 70
    iget-object v0, p1, Lvp;->b:Ljava/lang/Object;

    .line 71
    .line 72
    monitor-enter v0

    .line 73
    :try_start_1
    iget-boolean v1, p0, Lvo;->c:Z

    .line 74
    .line 75
    iput-boolean v1, p1, Lvp;->d:Z

    .line 76
    .line 77
    const/4 v4, 0x0

    .line 78
    if-nez v1, :cond_3

    .line 79
    .line 80
    iget-object v1, p1, Lvp;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 81
    .line 82
    invoke-virtual {v1, v4}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 83
    .line 84
    .line 85
    iput-boolean v4, p1, Lvp;->e:Z

    .line 86
    .line 87
    invoke-virtual {p1, v2}, Lvp;->g(I)Z

    .line 88
    .line 89
    .line 90
    move-result v4

    .line 91
    goto :goto_0

    .line 92
    :cond_3
    iget-object v1, p1, Lvp;->c:Lwu;

    .line 93
    .line 94
    if-eqz v1, :cond_4

    .line 95
    .line 96
    invoke-virtual {p1, v4}, Lvp;->g(I)Z

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    :cond_4
    :goto_0
    iget-object p1, p1, Lvp;->c:Lwu;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 101
    .line 102
    monitor-exit v0

    .line 103
    if-eqz v4, :cond_5

    .line 104
    .line 105
    iget-object v0, p0, Lvo;->b:Lvp;

    .line 106
    .line 107
    invoke-virtual {v0}, Lvp;->f()V

    .line 108
    .line 109
    .line 110
    :cond_5
    if-eqz p1, :cond_9

    .line 111
    .line 112
    iget-boolean p1, p0, Lvo;->d:Z

    .line 113
    .line 114
    iget-object v0, p0, Lvo;->b:Lvp;

    .line 115
    .line 116
    if-eqz p1, :cond_6

    .line 117
    .line 118
    invoke-virtual {v0}, Lvp;->e()V

    .line 119
    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_6
    iget-object p1, v0, Lvp;->j:Ladby;

    .line 123
    .line 124
    if-eqz p1, :cond_7

    .line 125
    .line 126
    iget-object v0, p0, Lvo;->e:Ladby;

    .line 127
    .line 128
    invoke-static {v0, p1}, Ljz;->G(Ladco;Ladby;)V

    .line 129
    .line 130
    .line 131
    :cond_7
    :goto_1
    iget-object p1, p0, Lvo;->b:Lvp;

    .line 132
    .line 133
    iget-object v0, p0, Lvo;->e:Ladby;

    .line 134
    .line 135
    iput-object v0, p1, Lvp;->j:Ladby;

    .line 136
    .line 137
    iget-boolean p0, p0, Lvo;->c:Z

    .line 138
    .line 139
    const/4 v1, 0x0

    .line 140
    if-eqz p0, :cond_8

    .line 141
    .line 142
    new-instance p0, Ljava/lang/Integer;

    .line 143
    .line 144
    const/4 v2, 0x6

    .line 145
    invoke-direct {p0, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 146
    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_8
    move-object p0, v1

    .line 150
    :goto_2
    iget-object v2, p1, Lvp;->a:Lwb;

    .line 151
    .line 152
    invoke-virtual {v2, p0, v1}, Lwb;->g(Ljava/lang/Integer;Lahe;)Ladco;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    new-instance v1, Lxr;

    .line 157
    .line 158
    invoke-direct {v1, v0, v3}, Lxr;-><init>(Ljava/lang/Object;I)V

    .line 159
    .line 160
    .line 161
    invoke-interface {p0, v1}, Ladco;->z(Lacxs;)V

    .line 162
    .line 163
    .line 164
    new-instance p0, Lrnd;

    .line 165
    .line 166
    invoke-direct {p0, v0, p1, v3}, Lrnd;-><init>(Ladby;Lvp;I)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v0, p0}, Ladef;->z(Lacxs;)V

    .line 170
    .line 171
    .line 172
    goto :goto_3

    .line 173
    :cond_9
    iget-object p0, p0, Lvo;->e:Ladby;

    .line 174
    .line 175
    new-instance p1, Lakk;

    .line 176
    .line 177
    const-string v0, "Camera is not active."

    .line 178
    .line 179
    invoke-direct {p1, v0}, Lakk;-><init>(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {p0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 183
    .line 184
    .line 185
    :goto_3
    sget-object v0, Lactx;->a:Lactx;

    .line 186
    .line 187
    :cond_a
    return-object v0

    .line 188
    :catchall_1
    move-exception p0

    .line 189
    monitor-exit v0

    .line 190
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget-object v2, p0, Lvo;->b:Lvp;

    .line 2
    .line 3
    iget-object v3, p0, Lvo;->e:Ladby;

    .line 4
    .line 5
    iget-boolean v4, p0, Lvo;->c:Z

    .line 6
    .line 7
    iget-boolean v5, p0, Lvo;->d:Z

    .line 8
    .line 9
    new-instance v0, Lvo;

    .line 10
    .line 11
    move-object v1, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Lvo;-><init>(Lacvx;Lvp;Ladby;ZZ)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
