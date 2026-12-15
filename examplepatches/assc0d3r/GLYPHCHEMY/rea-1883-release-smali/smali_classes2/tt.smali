.class public final Ltt;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Luj;

.field final synthetic d:Z

.field final synthetic e:Ljava/util/List;

.field final synthetic f:Lacxw;

.field final synthetic g:Z


# direct methods
.method public constructor <init>(Luj;ZLjava/util/List;Lacxw;ZLacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltt;->c:Luj;

    .line 2
    .line 3
    iput-boolean p2, p0, Ltt;->d:Z

    .line 4
    .line 5
    iput-object p3, p0, Ltt;->e:Ljava/util/List;

    .line 6
    .line 7
    iput-object p4, p0, Ltt;->f:Lacxw;

    .line 8
    .line 9
    iput-boolean p5, p0, Ltt;->g:Z

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Ltt;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ltt;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ltt;->b:I

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x2

    .line 9
    const/4 v6, 0x3

    .line 10
    const/4 v7, 0x1

    .line 11
    if-eqz v1, :cond_4

    .line 12
    .line 13
    if-eq v1, v7, :cond_3

    .line 14
    .line 15
    if-eq v1, v5, :cond_2

    .line 16
    .line 17
    iget-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 18
    .line 19
    if-eq v1, v6, :cond_1

    .line 20
    .line 21
    if-eq v1, v2, :cond_0

    .line 22
    .line 23
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    goto/16 :goto_7

    .line 27
    .line 28
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto/16 :goto_6

    .line 32
    .line 33
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 34
    .line 35
    .line 36
    goto/16 :goto_4

    .line 37
    .line 38
    :cond_2
    iget-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 39
    .line 40
    :try_start_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 41
    .line 42
    .line 43
    goto :goto_3

    .line 44
    :cond_3
    :try_start_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_4
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    :try_start_3
    iget-object p1, p0, Ltt;->c:Luj;

    .line 52
    .line 53
    iget-object p1, p1, Luj;->d:Lsw;

    .line 54
    .line 55
    iput v7, p0, Ltt;->b:I

    .line 56
    .line 57
    invoke-virtual {p1, p0}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    if-eq p1, v0, :cond_d

    .line 62
    .line 63
    :goto_0
    check-cast p1, Lahe;
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_0

    .line 64
    .line 65
    move-object v8, p1

    .line 66
    goto :goto_1

    .line 67
    :catch_0
    move-object v8, v4

    .line 68
    :goto_1
    :try_start_4
    iget-boolean p1, p0, Ltt;->d:Z

    .line 69
    .line 70
    if-eqz p1, :cond_7

    .line 71
    .line 72
    if-eqz v8, :cond_7

    .line 73
    .line 74
    iget-object p1, p0, Ltt;->c:Luj;

    .line 75
    .line 76
    iget-object p1, p1, Luj;->f:Lacth;

    .line 77
    .line 78
    invoke-interface {p1}, Lacth;->a()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lxk;

    .line 83
    .line 84
    iput-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 85
    .line 86
    iput v5, p0, Ltt;->b:I

    .line 87
    .line 88
    iget-object v1, p1, Lxk;->a:Ljava/lang/Object;

    .line 89
    .line 90
    monitor-enter v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 91
    :try_start_5
    iget-boolean v9, p1, Lxk;->d:Z

    .line 92
    .line 93
    if-eqz v9, :cond_5

    .line 94
    .line 95
    sget-object p1, Lactx;->a:Lactx;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 96
    .line 97
    :try_start_6
    monitor-exit v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 98
    goto :goto_2

    .line 99
    :cond_5
    :try_start_7
    iput-boolean v7, p1, Lxk;->e:Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 100
    .line 101
    :try_start_8
    monitor-exit v1

    .line 102
    invoke-virtual {p1, v8, p0}, Lxk;->b(Lahe;Lacvx;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    sget-object v1, Lacwf;->a:Lacwf;

    .line 107
    .line 108
    if-eq p1, v1, :cond_6

    .line 109
    .line 110
    sget-object p1, Lactx;->a:Lactx;

    .line 111
    .line 112
    :cond_6
    :goto_2
    if-eq p1, v0, :cond_d

    .line 113
    .line 114
    goto :goto_3

    .line 115
    :catchall_0
    move-exception p0

    .line 116
    monitor-exit v1

    .line 117
    throw p0

    .line 118
    :cond_7
    :goto_3
    iget-object p1, p0, Ltt;->e:Ljava/util/List;

    .line 119
    .line 120
    sget-object v1, Ltk;->c:Ltk;

    .line 121
    .line 122
    invoke-interface {p1, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    if-eqz p1, :cond_8

    .line 127
    .line 128
    iget-object p1, p0, Ltt;->f:Lacxw;

    .line 129
    .line 130
    if-eqz p1, :cond_8

    .line 131
    .line 132
    iput-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 133
    .line 134
    iput v6, p0, Ltt;->b:I

    .line 135
    .line 136
    invoke-interface {p1, v8, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    if-eq p1, v0, :cond_d

    .line 141
    .line 142
    :cond_8
    :goto_4
    iget-boolean p1, p0, Ltt;->g:Z

    .line 143
    .line 144
    if-eqz p1, :cond_b

    .line 145
    .line 146
    if-eqz v8, :cond_b

    .line 147
    .line 148
    const-string p1, "CXCP"

    .line 149
    .line 150
    invoke-static {p1, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 151
    .line 152
    .line 153
    iget-object p1, p0, Ltt;->c:Luj;

    .line 154
    .line 155
    iget-object v1, p1, Luj;->a:Lwn;

    .line 156
    .line 157
    iget-object p1, p1, Luj;->d:Lsw;

    .line 158
    .line 159
    iget-boolean p1, p1, Lsw;->e:Z

    .line 160
    .line 161
    if-eq v7, p1, :cond_9

    .line 162
    .line 163
    move-object p1, v8

    .line 164
    goto :goto_5

    .line 165
    :cond_9
    move-object p1, v4

    .line 166
    :goto_5
    check-cast p1, Lahe;

    .line 167
    .line 168
    invoke-virtual {v1, v3, v7, v3, p1}, Lwn;->c(IZZLahe;)Ladco;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    iput-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 173
    .line 174
    iput v2, p0, Ltt;->b:I

    .line 175
    .line 176
    invoke-interface {p1, p0}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    if-eq p1, v0, :cond_d

    .line 181
    .line 182
    :goto_6
    iget-object p1, p0, Ltt;->c:Luj;

    .line 183
    .line 184
    iget-object v1, p1, Luj;->a:Lwn;

    .line 185
    .line 186
    iget-object p1, p1, Luj;->d:Lsw;

    .line 187
    .line 188
    iget-boolean p1, p1, Lsw;->e:Z

    .line 189
    .line 190
    if-eq v7, p1, :cond_a

    .line 191
    .line 192
    move-object v4, v8

    .line 193
    :cond_a
    check-cast v4, Lahe;

    .line 194
    .line 195
    invoke-virtual {v1, v5, v7, v3, v4}, Lwn;->c(IZZLahe;)Ladco;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    iput-object v8, p0, Ltt;->a:Ljava/lang/Object;

    .line 200
    .line 201
    const/4 v1, 0x5

    .line 202
    iput v1, p0, Ltt;->b:I

    .line 203
    .line 204
    invoke-interface {p1, p0}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    if-eq p0, v0, :cond_d

    .line 209
    .line 210
    :goto_7
    const-string p0, "CXCP"

    .line 211
    .line 212
    invoke-static {p0, v6}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 213
    .line 214
    .line 215
    :cond_b
    if-eqz v8, :cond_c

    .line 216
    .line 217
    invoke-interface {v8}, Ljava/lang/AutoCloseable;->close()V

    .line 218
    .line 219
    .line 220
    :cond_c
    sget-object v0, Lactx;->a:Lactx;

    .line 221
    .line 222
    :cond_d
    return-object v0

    .line 223
    :catchall_1
    move-exception p0

    .line 224
    if-eqz v8, :cond_e

    .line 225
    .line 226
    invoke-interface {v8}, Ljava/lang/AutoCloseable;->close()V

    .line 227
    .line 228
    .line 229
    :cond_e
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Ltt;

    .line 2
    .line 3
    iget-object v1, p0, Ltt;->c:Luj;

    .line 4
    .line 5
    iget-boolean v2, p0, Ltt;->d:Z

    .line 6
    .line 7
    iget-object v3, p0, Ltt;->e:Ljava/util/List;

    .line 8
    .line 9
    iget-object v4, p0, Ltt;->f:Lacxw;

    .line 10
    .line 11
    iget-boolean v5, p0, Ltt;->g:Z

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Ltt;-><init>(Luj;ZLjava/util/List;Lacxw;ZLacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
