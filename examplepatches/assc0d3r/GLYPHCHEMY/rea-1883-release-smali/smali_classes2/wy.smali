.class public final Lwy;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Ljava/util/List;

.field final synthetic c:Lxg;

.field final synthetic d:Ljava/util/List;

.field final synthetic e:I

.field final synthetic f:I

.field final synthetic g:I


# direct methods
.method public constructor <init>(Ljava/util/List;Lacvx;Lxg;Ljava/util/List;III)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwy;->b:Ljava/util/List;

    .line 2
    .line 3
    iput-object p3, p0, Lwy;->c:Lxg;

    .line 4
    .line 5
    iput-object p4, p0, Lwy;->d:Ljava/util/List;

    .line 6
    .line 7
    iput p5, p0, Lwy;->e:I

    .line 8
    .line 9
    iput p6, p0, Lwy;->f:I

    .line 10
    .line 11
    iput p7, p0, Lwy;->g:I

    .line 12
    .line 13
    const/4 p1, 0x2

    .line 14
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 15
    .line 16
    .line 17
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
    check-cast p0, Lwy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lwy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lwy;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    move-object v10, p0

    .line 11
    goto/16 :goto_3

    .line 12
    .line 13
    :cond_0
    const-string p1, "CXCP"

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    invoke-static {p1, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lwy;->c:Lxg;

    .line 20
    .line 21
    iget-boolean v2, p1, Lxg;->h:Z

    .line 22
    .line 23
    iget-object v3, p0, Lwy;->d:Ljava/util/List;

    .line 24
    .line 25
    if-eqz v2, :cond_1

    .line 26
    .line 27
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    const-string v0, "Capture request is cancelled on closed CameraGraph"

    .line 32
    .line 33
    invoke-static {p1, v0, v1}, Lxg;->q(ILjava/lang/String;I)Ljava/util/List;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    goto :goto_2

    .line 38
    :cond_1
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_5

    .line 47
    .line 48
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    check-cast v3, Laqv;

    .line 53
    .line 54
    invoke-virtual {v3}, Laqv;->d()Ljava/util/List;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-nez v4, :cond_2

    .line 63
    .line 64
    invoke-virtual {v3}, Laqv;->d()Ljava/util/List;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    const-string v4, "getSurfaces(...)"

    .line 69
    .line 70
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_4

    .line 82
    .line 83
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Lard;

    .line 88
    .line 89
    iget-object v5, p1, Lxg;->d:Lsw;

    .line 90
    .line 91
    invoke-virtual {v5}, Lsw;->b()Ljava/util/Map;

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    if-nez v4, :cond_3

    .line 100
    .line 101
    :cond_2
    iget-object p1, p0, Lwy;->d:Ljava/util/List;

    .line 102
    .line 103
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    const-string v0, "Capture request failed due to invalid surface"

    .line 108
    .line 109
    const/4 v1, 0x2

    .line 110
    invoke-static {p1, v0, v1}, Lxg;->q(ILjava/lang/String;I)Ljava/util/List;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    :goto_2
    move-object v10, p0

    .line 115
    goto :goto_4

    .line 116
    :cond_3
    goto :goto_1

    .line 117
    :cond_4
    goto :goto_0

    .line 118
    :cond_5
    iget-object p1, p1, Lxg;->i:Ljava/util/Map;

    .line 119
    .line 120
    monitor-enter p1

    .line 121
    :try_start_0
    invoke-static {p1}, Lxg;->r(Ljava/util/Map;)Lww;

    .line 122
    .line 123
    .line 124
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 125
    monitor-exit p1

    .line 126
    const-string p1, "CXCP"

    .line 127
    .line 128
    invoke-static {p1, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 129
    .line 130
    .line 131
    iget-object p1, p0, Lwy;->c:Lxg;

    .line 132
    .line 133
    iget-object v4, p0, Lwy;->d:Ljava/util/List;

    .line 134
    .line 135
    invoke-virtual {p1}, Lxg;->a()Lti;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    iget-object p1, v2, Lww;->d:Labh;

    .line 140
    .line 141
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    iget v5, p1, Labh;->a:I

    .line 145
    .line 146
    iget-object p1, v2, Lww;->a:Lsx;

    .line 147
    .line 148
    iget v7, p0, Lwy;->e:I

    .line 149
    .line 150
    iget v8, p0, Lwy;->f:I

    .line 151
    .line 152
    iget v9, p0, Lwy;->g:I

    .line 153
    .line 154
    invoke-virtual {p1}, Lsx;->a()Lsy;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    const/4 p1, 0x1

    .line 159
    iput p1, p0, Lwy;->a:I

    .line 160
    .line 161
    move-object v10, p0

    .line 162
    invoke-interface/range {v3 .. v10}, Lti;->a(Ljava/util/List;ILaqz;IIILacvx;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    if-eq p1, v0, :cond_8

    .line 167
    .line 168
    :goto_3
    check-cast p1, Ljava/util/List;

    .line 169
    .line 170
    :goto_4
    iget-object p0, v10, Lwy;->b:Ljava/util/List;

    .line 171
    .line 172
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    const/4 v0, 0x0

    .line 177
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 178
    .line 179
    .line 180
    move-result v1

    .line 181
    if-eqz v1, :cond_7

    .line 182
    .line 183
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v1

    .line 187
    add-int/lit8 v2, v0, 0x1

    .line 188
    .line 189
    if-gez v0, :cond_6

    .line 190
    .line 191
    invoke-static {}, Lzws;->as()V

    .line 192
    .line 193
    .line 194
    :cond_6
    check-cast v1, Ladco;

    .line 195
    .line 196
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    check-cast v0, Ladby;

    .line 201
    .line 202
    invoke-static {v1, v0}, Ljz;->G(Ladco;Ladby;)V

    .line 203
    .line 204
    .line 205
    move v0, v2

    .line 206
    goto :goto_5

    .line 207
    :cond_7
    sget-object v0, Lactx;->a:Lactx;

    .line 208
    .line 209
    :cond_8
    return-object v0

    .line 210
    :catchall_0
    move-exception v0

    .line 211
    move-object p0, v0

    .line 212
    monitor-exit p1

    .line 213
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    iget-object v3, p0, Lwy;->c:Lxg;

    .line 2
    .line 3
    iget-object v4, p0, Lwy;->d:Ljava/util/List;

    .line 4
    .line 5
    iget v5, p0, Lwy;->e:I

    .line 6
    .line 7
    iget v6, p0, Lwy;->f:I

    .line 8
    .line 9
    iget v7, p0, Lwy;->g:I

    .line 10
    .line 11
    new-instance v0, Lwy;

    .line 12
    .line 13
    iget-object v1, p0, Lwy;->b:Ljava/util/List;

    .line 14
    .line 15
    move-object v2, p2

    .line 16
    invoke-direct/range {v0 .. v7}, Lwy;-><init>(Ljava/util/List;Lacvx;Lxg;Ljava/util/List;III)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method
