.class public final synthetic Lupc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lupc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lupc;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lupc;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lupc;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lupf;Lumn;Lyce;I)V
    .locals 0

    .line 13
    iput p4, p0, Lupc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lupc;->a:Ljava/lang/Object;

    iput-object p2, p0, Lupc;->b:Ljava/lang/Object;

    iput-object p3, p0, Lupc;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    iget v0, p0, Lupc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_7

    .line 5
    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x1

    .line 8
    if-eq v0, v3, :cond_4

    .line 9
    .line 10
    if-eq v0, v2, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    check-cast p1, Ljava/lang/Void;

    .line 16
    .line 17
    iget-object p1, p0, Lupc;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p1, Ladxy;

    .line 20
    .line 21
    iget-object p1, p1, Ladxy;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p1, Lvow;

    .line 24
    .line 25
    iget-object p1, p1, Lvow;->e:Lvou;

    .line 26
    .line 27
    iget-object v0, p0, Lupc;->c:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object p0, p0, Lupc;->a:Ljava/lang/Object;

    .line 30
    .line 31
    invoke-virtual {p1, p0, v0}, Lvou;->d(Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0

    .line 36
    :cond_0
    iget-object p1, p0, Lupc;->c:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v0, p0, Lupc;->a:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object p0, p0, Lupc;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lvow;

    .line 43
    .line 44
    iget-object p0, p0, Lvow;->e:Lvou;

    .line 45
    .line 46
    invoke-virtual {p0, v0, p1}, Lvou;->d(Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0

    .line 51
    :cond_1
    const-string v0, "Future was expected to be done: %s"

    .line 52
    .line 53
    iget-object v1, p0, Lupc;->a:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-interface {v1}, Ljava/util/concurrent/Future;->isDone()Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    invoke-static {v2, v0, v1}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const-string v0, "Future was expected to be done: %s"

    .line 63
    .line 64
    iget-object v2, p0, Lupc;->c:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-interface {v2}, Ljava/util/concurrent/Future;->isDone()Z

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    invoke-static {v4, v0, v2}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    invoke-static {v2}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    iget-object p0, p0, Lupc;->b:Ljava/lang/Object;

    .line 86
    .line 87
    if-eqz v0, :cond_3

    .line 88
    .line 89
    if-nez p1, :cond_2

    .line 90
    .line 91
    sget-object p0, Lybx;->a:Lycb;

    .line 92
    .line 93
    return-object p0

    .line 94
    :cond_2
    new-instance p0, Lybx;

    .line 95
    .line 96
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    return-object p0

    .line 100
    :cond_3
    new-instance p1, Lubf;

    .line 101
    .line 102
    const/16 v0, 0x8

    .line 103
    .line 104
    invoke-direct {p1, p0, v2, v0}, Lubf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 105
    .line 106
    .line 107
    sget v0, Lwnx;->a:I

    .line 108
    .line 109
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    new-instance v1, Lyaj;

    .line 114
    .line 115
    invoke-direct {v1, v0, p1, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 116
    .line 117
    .line 118
    check-cast p0, Lvou;

    .line 119
    .line 120
    iget-object p1, p0, Lvou;->c:Ljava/util/concurrent/Executor;

    .line 121
    .line 122
    new-instance v0, Lxzz;

    .line 123
    .line 124
    invoke-direct {v0, v2, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 125
    .line 126
    .line 127
    invoke-static {p1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    invoke-interface {v2, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 132
    .line 133
    .line 134
    iget-object v4, p0, Lvou;->e:Ljava/lang/Object;

    .line 135
    .line 136
    monitor-enter v4

    .line 137
    :try_start_0
    monitor-exit v4

    .line 138
    move-object p0, v0

    .line 139
    goto :goto_1

    .line 140
    :goto_0
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 141
    throw p0

    .line 142
    :catchall_0
    move-exception v0

    .line 143
    move-object p0, v0

    .line 144
    goto :goto_0

    .line 145
    :cond_4
    check-cast p1, Ljava/lang/Throwable;

    .line 146
    .line 147
    invoke-static {p1}, Lswy;->f(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 152
    .line 153
    if-nez v0, :cond_6

    .line 154
    .line 155
    iget-object v0, p0, Lupc;->a:Ljava/lang/Object;

    .line 156
    .line 157
    iget-object v4, p0, Lupc;->b:Ljava/lang/Object;

    .line 158
    .line 159
    new-instance v5, Luql;

    .line 160
    .line 161
    invoke-direct {v5, v3}, Luql;-><init>(I)V

    .line 162
    .line 163
    .line 164
    check-cast v4, Luin;

    .line 165
    .line 166
    iget-object v4, v4, Luin;->n:Lucg;

    .line 167
    .line 168
    invoke-virtual {v4, v5}, Lucg;->r(Luen;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    check-cast v0, Lujd;

    .line 176
    .line 177
    iget-object v0, v0, Lujd;->a:Ljava/lang/String;

    .line 178
    .line 179
    sget-object v4, Lujr;->a:Lujr;

    .line 180
    .line 181
    invoke-virtual {v4, v0}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-interface {v0, v2}, Lujm;->f(I)V

    .line 186
    .line 187
    .line 188
    if-nez p1, :cond_5

    .line 189
    .line 190
    const-string p1, ""

    .line 191
    .line 192
    :cond_5
    new-array v2, v3, [Ljava/lang/Object;

    .line 193
    .line 194
    aput-object p1, v2, v1

    .line 195
    .line 196
    const-string p1, "api"

    .line 197
    .line 198
    const-string v1, "register_failed"

    .line 199
    .line 200
    invoke-interface {v0, p1, v1, v2}, Lujm;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    :cond_6
    iget-object p0, p0, Lupc;->c:Ljava/lang/Object;

    .line 204
    .line 205
    goto :goto_1

    .line 206
    :cond_7
    move-object v5, p1

    .line 207
    check-cast v5, Ljava/util/Map;

    .line 208
    .line 209
    invoke-interface {v5}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    new-instance v0, Laccp;

    .line 214
    .line 215
    invoke-static {p1}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    invoke-direct {v0, v1, p1}, Laccp;-><init>(ZLwyx;)V

    .line 220
    .line 221
    .line 222
    iget-object v4, p0, Lupc;->b:Ljava/lang/Object;

    .line 223
    .line 224
    new-instance v2, Lgkv;

    .line 225
    .line 226
    iget-object v3, p0, Lupc;->a:Ljava/lang/Object;

    .line 227
    .line 228
    const/16 v6, 0x8

    .line 229
    .line 230
    const/4 v7, 0x0

    .line 231
    invoke-direct/range {v2 .. v7}, Lgkv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 232
    .line 233
    .line 234
    iget-object p0, p0, Lupc;->c:Ljava/lang/Object;

    .line 235
    .line 236
    invoke-virtual {v0, v2, p0}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    :goto_1
    return-object p0
.end method
