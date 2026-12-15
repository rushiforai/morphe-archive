.class public final Ldxz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldyc;Legd;I)V
    .locals 0

    .line 14
    iput p3, p0, Ldxz;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldxz;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Ldxz;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ldyc;Legd;I[B)V
    .locals 0

    .line 1
    iput p3, p0, Ldxz;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldxz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Ldxz;->b:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lwph;Lycc;I)V
    .locals 0

    .line 15
    iput p3, p0, Ldxz;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldxz;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Ldxz;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Ldxz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Ldxz;->b:Ljava/lang/Object;

    .line 9
    .line 10
    move-object v1, v0

    .line 11
    check-cast v1, Legd;

    .line 12
    .line 13
    invoke-virtual {v1}, Legd;->a()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    monitor-enter v1

    .line 18
    :try_start_0
    iget-object p0, p0, Ldxz;->a:Ljava/lang/Object;

    .line 19
    .line 20
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 21
    :try_start_1
    move-object v2, p0

    .line 22
    check-cast v2, Ldyc;

    .line 23
    .line 24
    iget-object v2, v2, Ldyc;->a:Ldyb;

    .line 25
    .line 26
    move-object v3, v0

    .line 27
    check-cast v3, Legd;

    .line 28
    .line 29
    invoke-virtual {v2, v3}, Ldyb;->d(Legd;)Z

    .line 30
    .line 31
    .line 32
    move-result v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 33
    if-eqz v2, :cond_0

    .line 34
    .line 35
    :try_start_2
    move-object v2, p0

    .line 36
    check-cast v2, Ldyc;

    .line 37
    .line 38
    iget-object v2, v2, Ldyc;->h:Ldyg;

    .line 39
    .line 40
    check-cast v0, Legd;

    .line 41
    .line 42
    const/4 v3, 0x5

    .line 43
    invoke-virtual {v0, v2, v3}, Legd;->d(Ldyg;I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :catchall_0
    move-exception v0

    .line 48
    :try_start_3
    new-instance v2, Ldxh;

    .line 49
    .line 50
    invoke-direct {v2, v0}, Ldxh;-><init>(Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    throw v2

    .line 54
    :cond_0
    :goto_0
    move-object v0, p0

    .line 55
    check-cast v0, Ldyc;

    .line 56
    .line 57
    invoke-virtual {v0}, Ldyc;->c()V

    .line 58
    .line 59
    .line 60
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 61
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 62
    return-void

    .line 63
    :goto_1
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 64
    :try_start_6
    throw v0

    .line 65
    :catchall_1
    move-exception v0

    .line 66
    goto :goto_1

    .line 67
    :goto_2
    monitor-exit v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 68
    throw p0

    .line 69
    :catchall_2
    move-exception p0

    .line 70
    goto :goto_2

    .line 71
    :cond_1
    iget-object v0, p0, Ldxz;->a:Ljava/lang/Object;

    .line 72
    .line 73
    move-object v1, v0

    .line 74
    check-cast v1, Lwph;

    .line 75
    .line 76
    iget-object v1, v1, Lwph;->e:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object p0, p0, Ldxz;->b:Ljava/lang/Object;

    .line 79
    .line 80
    monitor-enter v1

    .line 81
    const/4 v2, 0x0

    .line 82
    :try_start_7
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    check-cast v3, Lwpe;

    .line 87
    .line 88
    move-object v4, v0

    .line 89
    check-cast v4, Lwph;

    .line 90
    .line 91
    iput-object v3, v4, Lwph;->f:Lwpe;

    .line 92
    .line 93
    throw v2
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 94
    :catchall_3
    move-exception v3

    .line 95
    :try_start_8
    move-object v4, v0

    .line 96
    check-cast v4, Lwph;

    .line 97
    .line 98
    iget-object v4, v4, Lwph;->g:Lwpg;

    .line 99
    .line 100
    if-eqz v4, :cond_2

    .line 101
    .line 102
    iget-object v4, v4, Lwpg;->a:Lycc;

    .line 103
    .line 104
    if-ne v4, p0, :cond_2

    .line 105
    .line 106
    check-cast v0, Lwph;

    .line 107
    .line 108
    iput-object v2, v0, Lwph;->g:Lwpg;

    .line 109
    .line 110
    :cond_2
    throw v3

    .line 111
    :catch_0
    move-object v3, v0

    .line 112
    check-cast v3, Lwph;

    .line 113
    .line 114
    iget-object v3, v3, Lwph;->g:Lwpg;

    .line 115
    .line 116
    if-eqz v3, :cond_3

    .line 117
    .line 118
    iget-object v3, v3, Lwpg;->a:Lycc;

    .line 119
    .line 120
    if-ne v3, p0, :cond_3

    .line 121
    .line 122
    check-cast v0, Lwph;

    .line 123
    .line 124
    iput-object v2, v0, Lwph;->g:Lwpg;

    .line 125
    .line 126
    :cond_3
    monitor-exit v1

    .line 127
    goto :goto_5

    .line 128
    :goto_3
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 129
    throw p0

    .line 130
    :catchall_4
    move-exception p0

    .line 131
    goto :goto_3

    .line 132
    :cond_4
    iget-object v0, p0, Ldxz;->b:Ljava/lang/Object;

    .line 133
    .line 134
    move-object v1, v0

    .line 135
    check-cast v1, Legd;

    .line 136
    .line 137
    invoke-virtual {v1}, Legd;->a()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    monitor-enter v1

    .line 142
    :try_start_9
    iget-object v2, p0, Ldxz;->a:Ljava/lang/Object;

    .line 143
    .line 144
    monitor-enter v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_7

    .line 145
    :try_start_a
    move-object v3, v2

    .line 146
    check-cast v3, Ldyc;

    .line 147
    .line 148
    iget-object v3, v3, Ldyc;->a:Ldyb;

    .line 149
    .line 150
    move-object v4, v0

    .line 151
    check-cast v4, Legd;

    .line 152
    .line 153
    invoke-virtual {v3, v4}, Ldyb;->d(Legd;)Z

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    if-eqz v3, :cond_5

    .line 158
    .line 159
    move-object v3, v2

    .line 160
    check-cast v3, Ldyc;

    .line 161
    .line 162
    iget-object v3, v3, Ldyc;->j:Ldye;

    .line 163
    .line 164
    invoke-virtual {v3}, Ldye;->d()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    .line 165
    .line 166
    .line 167
    :try_start_b
    move-object v3, v2

    .line 168
    check-cast v3, Ldyc;

    .line 169
    .line 170
    iget-object v3, v3, Ldyc;->j:Ldye;

    .line 171
    .line 172
    move-object v4, v2

    .line 173
    check-cast v4, Ldyc;

    .line 174
    .line 175
    iget v4, v4, Ldyc;->l:I

    .line 176
    .line 177
    check-cast v0, Legd;

    .line 178
    .line 179
    invoke-virtual {v0, v3, v4}, Legd;->g(Ldyk;I)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 180
    .line 181
    .line 182
    :try_start_c
    iget-object v0, p0, Ldxz;->a:Ljava/lang/Object;

    .line 183
    .line 184
    iget-object v3, p0, Ldxz;->b:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v3, Legd;

    .line 187
    .line 188
    check-cast v0, Ldyc;

    .line 189
    .line 190
    invoke-virtual {v0, v3}, Ldyc;->h(Legd;)V

    .line 191
    .line 192
    .line 193
    goto :goto_4

    .line 194
    :catchall_5
    move-exception p0

    .line 195
    new-instance v0, Ldxh;

    .line 196
    .line 197
    invoke-direct {v0, p0}, Ldxh;-><init>(Ljava/lang/Throwable;)V

    .line 198
    .line 199
    .line 200
    throw v0

    .line 201
    :cond_5
    :goto_4
    iget-object p0, p0, Ldxz;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Ldyc;

    .line 204
    .line 205
    invoke-virtual {p0}, Ldyc;->c()V

    .line 206
    .line 207
    .line 208
    monitor-exit v2
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 209
    :try_start_d
    monitor-exit v1
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 210
    :goto_5
    return-void

    .line 211
    :goto_6
    :try_start_e
    monitor-exit v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 212
    :try_start_f
    throw p0

    .line 213
    :catchall_6
    move-exception p0

    .line 214
    goto :goto_6

    .line 215
    :goto_7
    monitor-exit v1
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_7

    .line 216
    throw p0

    .line 217
    :catchall_7
    move-exception p0

    .line 218
    goto :goto_7
.end method
