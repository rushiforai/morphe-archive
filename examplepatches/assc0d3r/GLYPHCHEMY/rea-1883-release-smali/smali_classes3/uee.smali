.class public final Luee;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field public final synthetic a:Luel;


# direct methods
.method public constructor <init>(Luel;)V
    .locals 0

    .line 1
    iput-object p1, p0, Luee;->a:Luel;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Luee;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Luee;->a:Luel;

    .line 8
    .line 9
    invoke-virtual {p0}, Luel;->f()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    const-string v0, "t"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Luee;->d()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Luee;->a:Luel;

    .line 13
    .line 14
    invoke-static {p1}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    new-instance v0, Lacdh;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-direct {v0, p1, v1}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v0}, Luel;->e(Ljava/lang/Exception;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final synthetic c(Ljava/lang/Object;)V
    .locals 8

    .line 1
    check-cast p1, Labhg;

    .line 2
    .line 3
    const-string v0, "response"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Luee;->d()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_8

    .line 13
    .line 14
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget v0, p1, Labhg;->e:I

    .line 18
    .line 19
    const-string v1, "onNext"

    .line 20
    .line 21
    const-string v2, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl$SessionResponseObserver"

    .line 22
    .line 23
    const-string v3, "PrivateArateaClientImpl.kt"

    .line 24
    .line 25
    if-gtz v0, :cond_0

    .line 26
    .line 27
    sget-object p0, Luel;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    const/16 p1, 0x120

    .line 34
    .line 35
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string p1, "PrivateAratea response is missing request ID."

    .line 42
    .line 43
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :cond_0
    iget-object p0, p0, Luee;->a:Luel;

    .line 48
    .line 49
    iget-object v4, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 50
    .line 51
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    invoke-virtual {v4, v5}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    check-cast v4, Ladby;

    .line 60
    .line 61
    iget-object p0, p0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 62
    .line 63
    invoke-virtual {p0, v5}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v5

    .line 67
    check-cast v5, Ladgf;

    .line 68
    .line 69
    if-eqz v4, :cond_1

    .line 70
    .line 71
    invoke-virtual {v4, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    if-nez p0, :cond_8

    .line 76
    .line 77
    sget-object p0, Luel;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    const/16 p1, 0x12b

    .line 84
    .line 85
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Lxhd;

    .line 90
    .line 91
    const-string p1, "PrivateArateaClient received response for already completed request with ID %d."

    .line 92
    .line 93
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :cond_1
    if-eqz v5, :cond_7

    .line 98
    .line 99
    invoke-interface {v5, p1}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    invoke-static {v4}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    if-nez v6, :cond_2

    .line 108
    .line 109
    sget-object v6, Luel;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    const/16 v7, 0x136

    .line 116
    .line 117
    invoke-interface {v6, v2, v1, v7, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    check-cast v1, Lxhd;

    .line 122
    .line 123
    invoke-static {v4}, Ladgj;->b(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    const-string v3, "PrivateArateaClient failed to send streaming response for request ID %d: %s"

    .line 128
    .line 129
    invoke-interface {v1, v3, v0, v2}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    :cond_2
    iget v1, p1, Labhg;->c:I

    .line 133
    .line 134
    const/4 v2, 0x3

    .line 135
    if-ne v1, v2, :cond_8

    .line 136
    .line 137
    if-ne v1, v2, :cond_3

    .line 138
    .line 139
    iget-object p1, p1, Labhg;->d:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p1, Labhb;

    .line 142
    .line 143
    goto :goto_0

    .line 144
    :cond_3
    sget-object p1, Labhb;->a:Labhb;

    .line 145
    .line 146
    :goto_0
    iget-object p1, p1, Labhb;->c:Laaxu;

    .line 147
    .line 148
    const-string v1, "getCandidatesList(...)"

    .line 149
    .line 150
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    instance-of v1, p1, Ljava/util/Collection;

    .line 154
    .line 155
    if-eqz v1, :cond_4

    .line 156
    .line 157
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    if-nez v1, :cond_8

    .line 162
    .line 163
    :cond_4
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v1

    .line 171
    if-eqz v1, :cond_8

    .line 172
    .line 173
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    check-cast v1, Labgp;

    .line 178
    .line 179
    iget v1, v1, Labgp;->e:I

    .line 180
    .line 181
    invoke-static {v1}, La;->aA(I)I

    .line 182
    .line 183
    .line 184
    move-result v2

    .line 185
    if-eqz v2, :cond_5

    .line 186
    .line 187
    const/4 v3, 0x2

    .line 188
    if-eq v2, v3, :cond_6

    .line 189
    .line 190
    :cond_5
    invoke-static {v1}, La;->aA(I)I

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    if-eqz v1, :cond_6

    .line 195
    .line 196
    const/4 v2, 0x1

    .line 197
    if-eq v1, v2, :cond_6

    .line 198
    .line 199
    const/4 p1, 0x0

    .line 200
    invoke-interface {v5, p1}, Ladgs;->u(Ljava/lang/Throwable;)Z

    .line 201
    .line 202
    .line 203
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    invoke-virtual {p0, p1, v5}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 208
    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_6
    goto :goto_1

    .line 212
    :cond_7
    sget-object p0, Luel;->a:Lxhg;

    .line 213
    .line 214
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    const/16 p1, 0x144

    .line 219
    .line 220
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const-string p1, "PrivateArateaClient received response for unknown request with ID %d."

    .line 227
    .line 228
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 229
    .line 230
    .line 231
    :cond_8
    :goto_2
    return-void
.end method

.method public final d()Z
    .locals 1

    .line 1
    iget-object v0, p0, Luee;->a:Luel;

    .line 2
    .line 3
    iget-object v0, v0, Luel;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-ne v0, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
