.class public final Ladwy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladvs;


# static fields
.field public static final a:Ljava/util/List;

.field public static final b:Ljava/util/List;


# instance fields
.field private final c:Ladvr;

.field private final d:Ladvu;

.field private final e:Ladwx;

.field private volatile f:Ladxe;

.field private final g:Ladsx;

.field private volatile h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 12

    .line 1
    const-string v10, ":scheme"

    .line 2
    .line 3
    const-string v11, ":authority"

    .line 4
    .line 5
    const-string v0, "connection"

    .line 6
    .line 7
    const-string v1, "host"

    .line 8
    .line 9
    const-string v2, "keep-alive"

    .line 10
    .line 11
    const-string v3, "proxy-connection"

    .line 12
    .line 13
    const-string v4, "te"

    .line 14
    .line 15
    const-string v5, "transfer-encoding"

    .line 16
    .line 17
    const-string v6, "encoding"

    .line 18
    .line 19
    const-string v7, "upgrade"

    .line 20
    .line 21
    const-string v8, ":method"

    .line 22
    .line 23
    const-string v9, ":path"

    .line 24
    .line 25
    filled-new-array/range {v0 .. v11}, [Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {v0}, Ladtq;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Ladwy;->a:Ljava/util/List;

    .line 34
    .line 35
    const-string v6, "encoding"

    .line 36
    .line 37
    const-string v7, "upgrade"

    .line 38
    .line 39
    const-string v0, "connection"

    .line 40
    .line 41
    const-string v1, "host"

    .line 42
    .line 43
    const-string v2, "keep-alive"

    .line 44
    .line 45
    const-string v3, "proxy-connection"

    .line 46
    .line 47
    const-string v4, "te"

    .line 48
    .line 49
    const-string v5, "transfer-encoding"

    .line 50
    .line 51
    filled-new-array/range {v0 .. v7}, [Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0}, Ladtq;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Ladwy;->b:Ljava/util/List;

    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Ladsw;Ladvr;Ladvu;Ladwx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Ladwy;->c:Ladvr;

    .line 5
    .line 6
    iput-object p3, p0, Ladwy;->d:Ladvu;

    .line 7
    .line 8
    iput-object p4, p0, Ladwy;->e:Ladwx;

    .line 9
    .line 10
    iget-object p1, p1, Ladsw;->s:Ljava/util/List;

    .line 11
    .line 12
    sget-object p2, Ladsx;->e:Ladsx;

    .line 13
    .line 14
    invoke-interface {p1, p2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    sget-object p2, Ladsx;->d:Ladsx;

    .line 21
    .line 22
    :cond_0
    iput-object p2, p0, Ladwy;->g:Ladsx;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a(Ladtd;)J
    .locals 0

    .line 1
    invoke-static {p1}, Ladvt;->b(Ladtd;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const-wide/16 p0, 0x0

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p1}, Ladtq;->a(Ladtd;)J

    .line 11
    .line 12
    .line 13
    move-result-wide p0

    .line 14
    :goto_0
    return-wide p0
.end method

.method public final b(Z)Ladtc;
    .locals 9

    .line 1
    iget-object v0, p0, Ladwy;->f:Ladxe;

    .line 2
    .line 3
    if-eqz v0, :cond_10

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :goto_0
    :try_start_0
    iget-object v1, v0, Ladxe;->f:Ljava/util/ArrayDeque;

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v1, :cond_5

    .line 14
    .line 15
    invoke-virtual {v0}, Ladxe;->c()Ladwh;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    if-nez v1, :cond_5

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {v0}, Ladxe;->l()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_1

    .line 29
    .line 30
    :cond_0
    move v2, v1

    .line 31
    :cond_1
    if-eqz v2, :cond_2

    .line 32
    .line 33
    iget-object v1, v0, Ladxe;->i:Ladxd;

    .line 34
    .line 35
    invoke-virtual {v1}, Ladzd;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 36
    .line 37
    .line 38
    :cond_2
    :try_start_1
    invoke-virtual {v0}, Ladxe;->k()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    .line 40
    .line 41
    if-eqz v2, :cond_3

    .line 42
    .line 43
    :try_start_2
    iget-object v1, v0, Ladxe;->i:Ladxd;

    .line 44
    .line 45
    invoke-virtual {v1}, Ladxd;->b()V

    .line 46
    .line 47
    .line 48
    :cond_3
    goto :goto_0

    .line 49
    :catchall_0
    move-exception p0

    .line 50
    if-eqz v2, :cond_4

    .line 51
    .line 52
    iget-object p1, v0, Ladxe;->i:Ladxd;

    .line 53
    .line 54
    invoke-virtual {p1}, Ladxd;->b()V

    .line 55
    .line 56
    .line 57
    :cond_4
    throw p0

    .line 58
    :cond_5
    iget-object v1, v0, Ladxe;->f:Ljava/util/ArrayDeque;

    .line 59
    .line 60
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-nez v3, :cond_d

    .line 65
    .line 66
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->removeFirst()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    const-string v3, "removeFirst(...)"

    .line 71
    .line 72
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    check-cast v1, Ladsq;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 76
    .line 77
    monitor-exit v0

    .line 78
    iget-object p0, p0, Ladwy;->g:Ladsx;

    .line 79
    .line 80
    if-nez v1, :cond_6

    .line 81
    .line 82
    const-string v0, "headerBlock"

    .line 83
    .line 84
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    :cond_6
    new-instance v0, Lzxb;

    .line 88
    .line 89
    const/4 v3, 0x0

    .line 90
    invoke-direct {v0, v3, v3}, Lzxb;-><init>([B[B)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v1}, Ladsq;->a()I

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    move-object v5, v3

    .line 98
    :goto_1
    if-ge v2, v4, :cond_9

    .line 99
    .line 100
    invoke-static {v1, v2}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    invoke-static {v1, v2}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    const-string v8, ":status"

    .line 109
    .line 110
    invoke-static {v6, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v8

    .line 114
    if-eqz v8, :cond_7

    .line 115
    .line 116
    const-string v5, "HTTP/1.1 "

    .line 117
    .line 118
    invoke-virtual {v5, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    invoke-static {v5}, Ladcl;->v(Ljava/lang/String;)Ladvx;

    .line 123
    .line 124
    .line 125
    move-result-object v5

    .line 126
    goto :goto_2

    .line 127
    :cond_7
    sget-object v8, Ladwy;->b:Ljava/util/List;

    .line 128
    .line 129
    invoke-interface {v8, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    if-nez v8, :cond_8

    .line 134
    .line 135
    invoke-virtual {v0, v6, v7}, Lzxb;->J(Ljava/lang/String;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    :cond_8
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_9
    if-eqz v5, :cond_c

    .line 142
    .line 143
    new-instance v1, Ladtc;

    .line 144
    .line 145
    invoke-direct {v1}, Ladtc;-><init>()V

    .line 146
    .line 147
    .line 148
    iput-object p0, v1, Ladtc;->a:Ladsx;

    .line 149
    .line 150
    iget p0, v5, Ladvx;->b:I

    .line 151
    .line 152
    iput p0, v1, Ladtc;->b:I

    .line 153
    .line 154
    iget-object p0, v5, Ladvx;->c:Ljava/lang/String;

    .line 155
    .line 156
    invoke-virtual {v1, p0}, Ladtc;->e(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    invoke-static {v0}, Ladcl;->I(Lzxb;)Ladsq;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-virtual {v1, p0}, Ladtc;->d(Ladsq;)V

    .line 164
    .line 165
    .line 166
    if-eqz p1, :cond_a

    .line 167
    .line 168
    iget p0, v1, Ladtc;->b:I

    .line 169
    .line 170
    const/16 p1, 0x64

    .line 171
    .line 172
    if-eq p0, p1, :cond_b

    .line 173
    .line 174
    :cond_a
    move-object v3, v1

    .line 175
    :cond_b
    return-object v3

    .line 176
    :cond_c
    new-instance p0, Ljava/net/ProtocolException;

    .line 177
    .line 178
    const-string p1, "Expected \':status\' header not present"

    .line 179
    .line 180
    invoke-direct {p0, p1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    throw p0

    .line 184
    :cond_d
    :try_start_3
    iget-object p0, v0, Ladxe;->k:Ljava/io/IOException;

    .line 185
    .line 186
    if-nez p0, :cond_f

    .line 187
    .line 188
    new-instance p0, Ladxl;

    .line 189
    .line 190
    invoke-virtual {v0}, Ladxe;->c()Ladwh;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    if-nez p1, :cond_e

    .line 195
    .line 196
    invoke-static {}, Lacyo;->g()V

    .line 197
    .line 198
    .line 199
    :cond_e
    invoke-direct {p0, p1}, Ladxl;-><init>(Ladwh;)V

    .line 200
    .line 201
    .line 202
    :cond_f
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 203
    :catchall_1
    move-exception p0

    .line 204
    monitor-exit v0

    .line 205
    throw p0

    .line 206
    :cond_10
    new-instance p0, Ljava/io/IOException;

    .line 207
    .line 208
    const-string p1, "stream wasn\'t created"

    .line 209
    .line 210
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    throw p0
.end method

.method public final c()Ladvr;
    .locals 0

    .line 1
    iget-object p0, p0, Ladwy;->c:Ladvr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(Ladsz;J)Laeam;
    .locals 0

    .line 1
    const-string p2, "request"

    .line 2
    .line 3
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 7
    .line 8
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ladxe;->h:Ladxb;

    .line 12
    .line 13
    return-object p0
.end method

.method public final e()Laean;
    .locals 0

    .line 1
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 2
    .line 3
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final f(Ladtd;)Laeao;
    .locals 0

    .line 1
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lacyo;->g()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Ladxe;->g:Ladxc;

    .line 9
    .line 10
    return-object p0
.end method

.method public final g()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ladwy;->h:Z

    .line 3
    .line 4
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    sget-object v0, Ladwh;->i:Ladwh;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Ladxe;->h(Ladwh;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lacyo;->g()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Ladxe;->h:Ladxb;

    .line 9
    .line 10
    invoke-virtual {p0}, Ladxb;->close()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final i()V
    .locals 0

    .line 1
    iget-object p0, p0, Ladwy;->e:Ladwx;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladwx;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j(Ladsz;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    const-string v2, "request"

    .line 8
    .line 9
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v2, v0, Ladwy;->f:Ladxe;

    .line 13
    .line 14
    if-nez v2, :cond_24

    .line 15
    .line 16
    iget-object v2, v1, Ladsz;->d:Ladtb;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    if-eqz v2, :cond_1

    .line 20
    .line 21
    const/4 v2, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    move v2, v3

    .line 24
    :goto_0
    if-nez v1, :cond_2

    .line 25
    .line 26
    const-string v5, "request"

    .line 27
    .line 28
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_2
    iget-object v5, v1, Ladsz;->c:Ladsq;

    .line 32
    .line 33
    new-instance v6, Ljava/util/ArrayList;

    .line 34
    .line 35
    invoke-virtual {v5}, Ladsq;->a()I

    .line 36
    .line 37
    .line 38
    move-result v7

    .line 39
    const/4 v8, 0x4

    .line 40
    add-int/2addr v7, v8

    .line 41
    invoke-direct {v6, v7}, Ljava/util/ArrayList;-><init>(I)V

    .line 42
    .line 43
    .line 44
    iget-object v7, v1, Ladsz;->b:Ljava/lang/String;

    .line 45
    .line 46
    new-instance v9, Ladwj;

    .line 47
    .line 48
    sget-object v10, Ladwj;->c:Ladzj;

    .line 49
    .line 50
    invoke-direct {v9, v10, v7}, Ladwj;-><init>(Ladzj;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v6, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    iget-object v7, v1, Ladsz;->a:Ladss;

    .line 57
    .line 58
    new-instance v9, Ladwj;

    .line 59
    .line 60
    sget-object v10, Ladwj;->d:Ladzj;

    .line 61
    .line 62
    invoke-static {v7}, Ladcl;->w(Ladss;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v11

    .line 66
    invoke-direct {v9, v10, v11}, Ladwj;-><init>(Ladzj;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v6, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    const-string v9, "Host"

    .line 73
    .line 74
    invoke-virtual {v1, v9}, Ladsz;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    if-eqz v1, :cond_3

    .line 79
    .line 80
    new-instance v9, Ladwj;

    .line 81
    .line 82
    sget-object v10, Ladwj;->f:Ladzj;

    .line 83
    .line 84
    invoke-direct {v9, v10, v1}, Ladwj;-><init>(Ladzj;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v6, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    :cond_3
    iget-object v1, v7, Ladss;->a:Ljava/lang/String;

    .line 91
    .line 92
    new-instance v7, Ladwj;

    .line 93
    .line 94
    sget-object v9, Ladwj;->e:Ladzj;

    .line 95
    .line 96
    invoke-direct {v7, v9, v1}, Ladwj;-><init>(Ladzj;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v6, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    invoke-virtual {v5}, Ladsq;->a()I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    move v7, v3

    .line 107
    :goto_1
    if-ge v7, v1, :cond_6

    .line 108
    .line 109
    invoke-static {v5, v7}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v9

    .line 113
    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 114
    .line 115
    const-string v11, "US"

    .line 116
    .line 117
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v9, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v9

    .line 124
    const-string v10, "toLowerCase(...)"

    .line 125
    .line 126
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    sget-object v10, Ladwy;->a:Ljava/util/List;

    .line 130
    .line 131
    invoke-interface {v10, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v10

    .line 135
    if-eqz v10, :cond_4

    .line 136
    .line 137
    const-string v10, "te"

    .line 138
    .line 139
    invoke-static {v9, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    move-result v10

    .line 143
    if-eqz v10, :cond_5

    .line 144
    .line 145
    invoke-static {v5, v7}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v10

    .line 149
    const-string v11, "trailers"

    .line 150
    .line 151
    invoke-static {v10, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v10

    .line 155
    if-eqz v10, :cond_5

    .line 156
    .line 157
    :cond_4
    new-instance v10, Ladwj;

    .line 158
    .line 159
    invoke-static {v5, v7}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v11

    .line 163
    invoke-direct {v10, v9, v11}, Ladwj;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v6, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    :cond_5
    add-int/lit8 v7, v7, 0x1

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_6
    iget-object v11, v0, Ladwy;->e:Ladwx;

    .line 173
    .line 174
    xor-int/lit8 v12, v2, 0x1

    .line 175
    .line 176
    iget-object v1, v11, Ladwx;->u:Ladxf;

    .line 177
    .line 178
    monitor-enter v1

    .line 179
    :try_start_0
    monitor-enter v11
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 180
    :try_start_1
    iget v5, v11, Ladwx;->f:I

    .line 181
    .line 182
    const v7, 0x3fffffff    # 1.9999999f

    .line 183
    .line 184
    .line 185
    if-le v5, v7, :cond_7

    .line 186
    .line 187
    sget-object v5, Ladwh;->h:Ladwh;

    .line 188
    .line 189
    invoke-virtual {v11, v5}, Ladwx;->f(Ladwh;)V

    .line 190
    .line 191
    .line 192
    :cond_7
    iget-boolean v5, v11, Ladwx;->g:Z

    .line 193
    .line 194
    if-nez v5, :cond_23

    .line 195
    .line 196
    iget v10, v11, Ladwx;->f:I

    .line 197
    .line 198
    add-int/lit8 v5, v10, 0x2

    .line 199
    .line 200
    iput v5, v11, Ladwx;->f:I

    .line 201
    .line 202
    new-instance v9, Ladxe;

    .line 203
    .line 204
    const/4 v13, 0x0

    .line 205
    const/4 v14, 0x0

    .line 206
    invoke-direct/range {v9 .. v14}, Ladxe;-><init>(ILadwx;ZZLadsq;)V

    .line 207
    .line 208
    .line 209
    if-eqz v2, :cond_8

    .line 210
    .line 211
    iget-wide v12, v11, Ladwx;->s:J

    .line 212
    .line 213
    iget-wide v14, v11, Ladwx;->t:J

    .line 214
    .line 215
    cmp-long v5, v12, v14

    .line 216
    .line 217
    if-gez v5, :cond_8

    .line 218
    .line 219
    iget-wide v12, v9, Ladxe;->d:J

    .line 220
    .line 221
    iget-wide v14, v9, Ladxe;->e:J

    .line 222
    .line 223
    cmp-long v5, v12, v14

    .line 224
    .line 225
    if-gez v5, :cond_8

    .line 226
    .line 227
    move v5, v3

    .line 228
    goto :goto_2

    .line 229
    :cond_8
    const/4 v5, 0x1

    .line 230
    :goto_2
    invoke-virtual {v9}, Ladxe;->n()Z

    .line 231
    .line 232
    .line 233
    move-result v7

    .line 234
    if-eqz v7, :cond_9

    .line 235
    .line 236
    iget-object v7, v11, Ladwx;->c:Ljava/util/Map;

    .line 237
    .line 238
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 239
    .line 240
    .line 241
    move-result-object v12

    .line 242
    invoke-interface {v7, v12, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 243
    .line 244
    .line 245
    :cond_9
    :try_start_2
    monitor-exit v11

    .line 246
    iget-object v7, v11, Ladwx;->u:Ladxf;

    .line 247
    .line 248
    monitor-enter v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 249
    :try_start_3
    iget-boolean v11, v7, Ladxf;->e:Z

    .line 250
    .line 251
    if-nez v11, :cond_22

    .line 252
    .line 253
    iget-object v11, v7, Ladxf;->f:Ladwl;

    .line 254
    .line 255
    iget-boolean v12, v11, Ladwl;->c:Z

    .line 256
    .line 257
    if-eqz v12, :cond_b

    .line 258
    .line 259
    iget v12, v11, Ladwl;->b:I

    .line 260
    .line 261
    iget v13, v11, Ladwl;->d:I

    .line 262
    .line 263
    const/16 v14, 0x20

    .line 264
    .line 265
    const/16 v15, 0x1f

    .line 266
    .line 267
    if-ge v12, v13, :cond_a

    .line 268
    .line 269
    invoke-virtual {v11, v12, v15, v14}, Ladwl;->d(III)V

    .line 270
    .line 271
    .line 272
    :cond_a
    iput-boolean v3, v11, Ladwl;->c:Z

    .line 273
    .line 274
    const v12, 0x7fffffff

    .line 275
    .line 276
    .line 277
    iput v12, v11, Ladwl;->b:I

    .line 278
    .line 279
    iget v12, v11, Ladwl;->d:I

    .line 280
    .line 281
    invoke-virtual {v11, v12, v15, v14}, Ladwl;->d(III)V

    .line 282
    .line 283
    .line 284
    :cond_b
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 285
    .line 286
    .line 287
    move-result v12

    .line 288
    move v13, v3

    .line 289
    :goto_3
    if-ge v13, v12, :cond_18

    .line 290
    .line 291
    invoke-interface {v6, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v14

    .line 295
    check-cast v14, Ladwj;

    .line 296
    .line 297
    iget-object v15, v14, Ladwj;->g:Ladzj;

    .line 298
    .line 299
    invoke-virtual {v15}, Ladzj;->l()Ladzj;

    .line 300
    .line 301
    .line 302
    move-result-object v15

    .line 303
    iget-object v8, v14, Ladwj;->h:Ladzj;

    .line 304
    .line 305
    sget-object v16, Ladwm;->a:[Ladwj;

    .line 306
    .line 307
    const/16 v16, 0x1

    .line 308
    .line 309
    sget-object v4, Ladwm;->b:Ljava/util/Map;

    .line 310
    .line 311
    invoke-interface {v4, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v4

    .line 315
    check-cast v4, Ljava/lang/Integer;

    .line 316
    .line 317
    if-eqz v4, :cond_e

    .line 318
    .line 319
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 320
    .line 321
    .line 322
    move-result v4

    .line 323
    add-int/lit8 v3, v4, 0x1

    .line 324
    .line 325
    move/from16 v17, v2

    .line 326
    .line 327
    const/4 v2, 0x2

    .line 328
    if-lt v3, v2, :cond_d

    .line 329
    .line 330
    const/16 v2, 0x8

    .line 331
    .line 332
    if-ge v3, v2, :cond_d

    .line 333
    .line 334
    sget-object v2, Ladwm;->a:[Ladwj;

    .line 335
    .line 336
    move-object/from16 v18, v2

    .line 337
    .line 338
    aget-object v2, v18, v4

    .line 339
    .line 340
    iget-object v2, v2, Ladwj;->h:Ladzj;

    .line 341
    .line 342
    invoke-static {v2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    move-result v2

    .line 346
    if-eqz v2, :cond_c

    .line 347
    .line 348
    move v2, v3

    .line 349
    goto :goto_5

    .line 350
    :cond_c
    aget-object v2, v18, v3

    .line 351
    .line 352
    iget-object v2, v2, Ladwj;->h:Ladzj;

    .line 353
    .line 354
    invoke-static {v2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 355
    .line 356
    .line 357
    move-result v2

    .line 358
    if-eqz v2, :cond_d

    .line 359
    .line 360
    add-int/lit8 v2, v4, 0x2

    .line 361
    .line 362
    move v4, v3

    .line 363
    move v3, v2

    .line 364
    move v2, v4

    .line 365
    goto :goto_5

    .line 366
    :cond_d
    move v2, v3

    .line 367
    goto :goto_4

    .line 368
    :cond_e
    move/from16 v17, v2

    .line 369
    .line 370
    const/4 v2, -0x1

    .line 371
    :goto_4
    const/4 v3, -0x1

    .line 372
    :goto_5
    const/4 v4, -0x1

    .line 373
    if-ne v3, v4, :cond_14

    .line 374
    .line 375
    iget v3, v11, Ladwl;->f:I

    .line 376
    .line 377
    add-int/lit8 v3, v3, 0x1

    .line 378
    .line 379
    iget-object v4, v11, Ladwl;->e:[Ladwj;

    .line 380
    .line 381
    array-length v4, v4

    .line 382
    :goto_6
    if-ge v3, v4, :cond_13

    .line 383
    .line 384
    move/from16 v18, v3

    .line 385
    .line 386
    iget-object v3, v11, Ladwl;->e:[Ladwj;

    .line 387
    .line 388
    aget-object v3, v3, v18

    .line 389
    .line 390
    if-nez v3, :cond_f

    .line 391
    .line 392
    invoke-static {}, Lacyo;->g()V

    .line 393
    .line 394
    .line 395
    :cond_f
    iget-object v3, v3, Ladwj;->g:Ladzj;

    .line 396
    .line 397
    invoke-static {v3, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 398
    .line 399
    .line 400
    move-result v3

    .line 401
    if-eqz v3, :cond_12

    .line 402
    .line 403
    iget-object v3, v11, Ladwl;->e:[Ladwj;

    .line 404
    .line 405
    aget-object v3, v3, v18

    .line 406
    .line 407
    if-nez v3, :cond_10

    .line 408
    .line 409
    invoke-static {}, Lacyo;->g()V

    .line 410
    .line 411
    .line 412
    :cond_10
    iget-object v3, v3, Ladwj;->h:Ladzj;

    .line 413
    .line 414
    invoke-static {v3, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 415
    .line 416
    .line 417
    move-result v3

    .line 418
    if-eqz v3, :cond_11

    .line 419
    .line 420
    iget v3, v11, Ladwl;->f:I

    .line 421
    .line 422
    sub-int v3, v18, v3

    .line 423
    .line 424
    sget-object v4, Ladwm;->a:[Ladwj;

    .line 425
    .line 426
    array-length v4, v4

    .line 427
    add-int/lit8 v3, v3, 0x3d

    .line 428
    .line 429
    goto :goto_7

    .line 430
    :cond_11
    const/4 v3, -0x1

    .line 431
    if-ne v2, v3, :cond_12

    .line 432
    .line 433
    iget v2, v11, Ladwl;->f:I

    .line 434
    .line 435
    sub-int v3, v18, v2

    .line 436
    .line 437
    sget-object v2, Ladwm;->a:[Ladwj;

    .line 438
    .line 439
    array-length v2, v2

    .line 440
    add-int/lit8 v3, v3, 0x3d

    .line 441
    .line 442
    move v2, v3

    .line 443
    :cond_12
    add-int/lit8 v3, v18, 0x1

    .line 444
    .line 445
    goto :goto_6

    .line 446
    :cond_13
    const/4 v3, -0x1

    .line 447
    :goto_7
    const/4 v4, -0x1

    .line 448
    :cond_14
    if-eq v3, v4, :cond_15

    .line 449
    .line 450
    const/16 v2, 0x7f

    .line 451
    .line 452
    const/16 v4, 0x80

    .line 453
    .line 454
    invoke-virtual {v11, v3, v2, v4}, Ladwl;->d(III)V

    .line 455
    .line 456
    .line 457
    goto :goto_8

    .line 458
    :cond_15
    const/16 v3, 0x40

    .line 459
    .line 460
    if-ne v2, v4, :cond_16

    .line 461
    .line 462
    iget-object v2, v11, Ladwl;->a:Ladzg;

    .line 463
    .line 464
    invoke-virtual {v2, v3}, Ladzg;->N(I)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v11, v15}, Ladwl;->c(Ladzj;)V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v11, v8}, Ladwl;->c(Ladzj;)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v11, v14}, Ladwl;->b(Ladwj;)V

    .line 474
    .line 475
    .line 476
    :goto_8
    const/4 v4, 0x0

    .line 477
    goto :goto_9

    .line 478
    :cond_16
    sget-object v4, Ladwj;->a:Ladzj;

    .line 479
    .line 480
    invoke-virtual {v15, v4}, Ladzj;->n(Ladzj;)Z

    .line 481
    .line 482
    .line 483
    move-result v4

    .line 484
    if-eqz v4, :cond_17

    .line 485
    .line 486
    sget-object v4, Ladwj;->f:Ladzj;

    .line 487
    .line 488
    invoke-static {v4, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 489
    .line 490
    .line 491
    move-result v4

    .line 492
    if-nez v4, :cond_17

    .line 493
    .line 494
    const/16 v3, 0xf

    .line 495
    .line 496
    const/4 v4, 0x0

    .line 497
    invoke-virtual {v11, v2, v3, v4}, Ladwl;->d(III)V

    .line 498
    .line 499
    .line 500
    invoke-virtual {v11, v8}, Ladwl;->c(Ladzj;)V

    .line 501
    .line 502
    .line 503
    goto :goto_9

    .line 504
    :cond_17
    const/4 v4, 0x0

    .line 505
    const/16 v15, 0x3f

    .line 506
    .line 507
    invoke-virtual {v11, v2, v15, v3}, Ladwl;->d(III)V

    .line 508
    .line 509
    .line 510
    invoke-virtual {v11, v8}, Ladwl;->c(Ladzj;)V

    .line 511
    .line 512
    .line 513
    invoke-virtual {v11, v14}, Ladwl;->b(Ladwj;)V

    .line 514
    .line 515
    .line 516
    :goto_9
    add-int/lit8 v13, v13, 0x1

    .line 517
    .line 518
    move v3, v4

    .line 519
    move/from16 v2, v17

    .line 520
    .line 521
    goto/16 :goto_3

    .line 522
    .line 523
    :cond_18
    move/from16 v17, v2

    .line 524
    .line 525
    move v4, v3

    .line 526
    const/16 v16, 0x1

    .line 527
    .line 528
    iget-object v2, v7, Ladxf;->c:Ladzg;

    .line 529
    .line 530
    iget-wide v11, v2, Ladzg;->b:J

    .line 531
    .line 532
    iget v3, v7, Ladxf;->d:I

    .line 533
    .line 534
    int-to-long v13, v3

    .line 535
    invoke-static {v13, v14, v11, v12}, Ljava/lang/Math;->min(JJ)J

    .line 536
    .line 537
    .line 538
    move-result-wide v13

    .line 539
    cmp-long v3, v11, v13

    .line 540
    .line 541
    if-nez v3, :cond_19

    .line 542
    .line 543
    const/4 v6, 0x4

    .line 544
    goto :goto_a

    .line 545
    :cond_19
    move v6, v4

    .line 546
    :goto_a
    if-nez v17, :cond_1a

    .line 547
    .line 548
    or-int/lit8 v6, v6, 0x1

    .line 549
    .line 550
    :cond_1a
    long-to-int v8, v13

    .line 551
    move/from16 v15, v16

    .line 552
    .line 553
    invoke-virtual {v7, v10, v8, v15, v6}, Ladxf;->c(IIII)V

    .line 554
    .line 555
    .line 556
    iget-object v6, v7, Ladxf;->b:Ladzh;

    .line 557
    .line 558
    invoke-interface {v6, v2, v13, v14}, Ladzh;->jW(Ladzg;J)V

    .line 559
    .line 560
    .line 561
    if-lez v3, :cond_1c

    .line 562
    .line 563
    sub-long/2addr v11, v13

    .line 564
    :goto_b
    const-wide/16 v13, 0x0

    .line 565
    .line 566
    cmp-long v3, v11, v13

    .line 567
    .line 568
    if-lez v3, :cond_1c

    .line 569
    .line 570
    iget v3, v7, Ladxf;->d:I

    .line 571
    .line 572
    move/from16 p1, v5

    .line 573
    .line 574
    int-to-long v4, v3

    .line 575
    invoke-static {v4, v5, v11, v12}, Ljava/lang/Math;->min(JJ)J

    .line 576
    .line 577
    .line 578
    move-result-wide v3

    .line 579
    sub-long/2addr v11, v3

    .line 580
    long-to-int v5, v3

    .line 581
    cmp-long v8, v11, v13

    .line 582
    .line 583
    if-nez v8, :cond_1b

    .line 584
    .line 585
    const/4 v8, 0x4

    .line 586
    goto :goto_c

    .line 587
    :cond_1b
    const/4 v8, 0x0

    .line 588
    :goto_c
    const/16 v13, 0x9

    .line 589
    .line 590
    invoke-virtual {v7, v10, v5, v13, v8}, Ladxf;->c(IIII)V

    .line 591
    .line 592
    .line 593
    invoke-interface {v6, v2, v3, v4}, Ladzh;->jW(Ladzg;J)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 594
    .line 595
    .line 596
    move/from16 v5, p1

    .line 597
    .line 598
    goto :goto_b

    .line 599
    :cond_1c
    move/from16 p1, v5

    .line 600
    .line 601
    :try_start_4
    monitor-exit v7
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 602
    monitor-exit v1

    .line 603
    if-eqz p1, :cond_1d

    .line 604
    .line 605
    invoke-virtual {v7}, Ladxf;->b()V

    .line 606
    .line 607
    .line 608
    :cond_1d
    iput-object v9, v0, Ladwy;->f:Ladxe;

    .line 609
    .line 610
    iget-boolean v1, v0, Ladwy;->h:Z

    .line 611
    .line 612
    iget-object v2, v0, Ladwy;->f:Ladxe;

    .line 613
    .line 614
    if-eqz v1, :cond_1f

    .line 615
    .line 616
    if-nez v2, :cond_1e

    .line 617
    .line 618
    invoke-static {}, Lacyo;->g()V

    .line 619
    .line 620
    .line 621
    :cond_1e
    sget-object v0, Ladwh;->i:Ladwh;

    .line 622
    .line 623
    invoke-virtual {v2, v0}, Ladxe;->h(Ladwh;)V

    .line 624
    .line 625
    .line 626
    new-instance v0, Ljava/io/IOException;

    .line 627
    .line 628
    const-string v1, "Canceled"

    .line 629
    .line 630
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 631
    .line 632
    .line 633
    throw v0

    .line 634
    :cond_1f
    if-nez v2, :cond_20

    .line 635
    .line 636
    invoke-static {}, Lacyo;->g()V

    .line 637
    .line 638
    .line 639
    :cond_20
    iget-object v1, v0, Ladwy;->d:Ladvu;

    .line 640
    .line 641
    iget-object v2, v2, Ladxe;->i:Ladxd;

    .line 642
    .line 643
    iget v3, v1, Ladvu;->e:I

    .line 644
    .line 645
    int-to-long v3, v3

    .line 646
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 647
    .line 648
    invoke-virtual {v2, v3, v4, v5}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 649
    .line 650
    .line 651
    iget-object v0, v0, Ladwy;->f:Ladxe;

    .line 652
    .line 653
    if-nez v0, :cond_21

    .line 654
    .line 655
    invoke-static {}, Lacyo;->g()V

    .line 656
    .line 657
    .line 658
    :cond_21
    iget v1, v1, Ladvu;->f:I

    .line 659
    .line 660
    iget-object v0, v0, Ladxe;->j:Ladxd;

    .line 661
    .line 662
    int-to-long v1, v1

    .line 663
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 664
    .line 665
    invoke-virtual {v0, v1, v2, v3}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 666
    .line 667
    .line 668
    goto :goto_d

    .line 669
    :cond_22
    :try_start_5
    new-instance v0, Ljava/io/IOException;

    .line 670
    .line 671
    const-string v2, "closed"

    .line 672
    .line 673
    invoke-direct {v0, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 674
    .line 675
    .line 676
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 677
    :catchall_0
    move-exception v0

    .line 678
    :try_start_6
    monitor-exit v7

    .line 679
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 680
    :cond_23
    :try_start_7
    new-instance v0, Ladwg;

    .line 681
    .line 682
    invoke-direct {v0}, Ladwg;-><init>()V

    .line 683
    .line 684
    .line 685
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 686
    :catchall_1
    move-exception v0

    .line 687
    :try_start_8
    monitor-exit v11

    .line 688
    throw v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 689
    :catchall_2
    move-exception v0

    .line 690
    monitor-exit v1

    .line 691
    throw v0

    .line 692
    :cond_24
    :goto_d
    return-void
.end method

.method public final k()Z
    .locals 4

    .line 1
    iget-object p0, p0, Ladwy;->f:Ladxe;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    monitor-enter p0

    .line 7
    :try_start_0
    iget-object v1, p0, Ladxe;->g:Ladxc;

    .line 8
    .line 9
    iget-boolean v2, v1, Ladxc;->b:Z

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    iget-object v1, v1, Ladxc;->d:Ladzg;

    .line 15
    .line 16
    invoke-virtual {v1}, Ladzg;->C()Z

    .line 17
    .line 18
    .line 19
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    move v1, v3

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move v1, v0

    .line 25
    :goto_0
    monitor-exit p0

    .line 26
    if-ne v1, v3, :cond_1

    .line 27
    .line 28
    move v0, v3

    .line 29
    goto :goto_1

    .line 30
    :catchall_0
    move-exception v0

    .line 31
    monitor-exit p0

    .line 32
    throw v0

    .line 33
    :cond_1
    :goto_1
    return v0
.end method
