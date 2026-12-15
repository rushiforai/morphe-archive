.class public final Lwf;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:J

.field f:I

.field final synthetic g:Ljava/util/List;

.field final synthetic h:I

.field final synthetic i:I

.field final synthetic j:Lwk;

.field final synthetic k:Ladby;


# direct methods
.method public constructor <init>(Ljava/util/List;IILadby;Lwk;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwf;->g:Ljava/util/List;

    .line 2
    .line 3
    iput p2, p0, Lwf;->h:I

    .line 4
    .line 5
    iput p3, p0, Lwf;->i:I

    .line 6
    .line 7
    iput-object p4, p0, Lwf;->k:Ladby;

    .line 8
    .line 9
    iput-object p5, p0, Lwf;->j:Lwk;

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
    check-cast p0, Lwf;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lwf;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lwf;->f:I

    .line 4
    .line 5
    const-string v2, "Required value was null."

    .line 6
    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x2

    .line 9
    const/4 v5, 0x1

    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    if-eq v1, v5, :cond_1

    .line 13
    .line 14
    if-eq v1, v4, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lwf;->d:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v1, p0, Lwf;->c:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v1, Ladno;

    .line 21
    .line 22
    iget-object p0, p0, Lwf;->a:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    goto/16 :goto_2

    .line 28
    .line 29
    :cond_0
    iget-wide v0, p0, Lwf;->e:J

    .line 30
    .line 31
    iget-object v3, p0, Lwf;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v3, Lwk;

    .line 34
    .line 35
    iget-object v4, p0, Lwf;->b:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object p0, p0, Lwf;->a:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    move-wide v7, v0

    .line 43
    move-object v6, v4

    .line 44
    goto :goto_1

    .line 45
    :cond_1
    iget-object v1, p0, Lwf;->b:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v5, p0, Lwf;->a:Ljava/lang/Object;

    .line 48
    .line 49
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p1, p0, Lwf;->g:Ljava/util/List;

    .line 57
    .line 58
    iget v1, p0, Lwf;->h:I

    .line 59
    .line 60
    iget v6, p0, Lwf;->i:I

    .line 61
    .line 62
    iget-object v7, p0, Lwf;->k:Ladby;

    .line 63
    .line 64
    new-instance v8, Lwe;

    .line 65
    .line 66
    invoke-direct {v8, p1, v1, v6, v7}, Lwe;-><init>(Ljava/util/List;IILadby;)V

    .line 67
    .line 68
    .line 69
    iget-object p1, p0, Lwf;->j:Lwk;

    .line 70
    .line 71
    iget-object p1, p1, Lwk;->c:Lwu;

    .line 72
    .line 73
    if-eqz p1, :cond_5

    .line 74
    .line 75
    iput-object v8, p0, Lwf;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iput-object p1, p0, Lwf;->b:Ljava/lang/Object;

    .line 78
    .line 79
    iput v5, p0, Lwf;->f:I

    .line 80
    .line 81
    invoke-interface {p1, p0}, Lwu;->b(Lacvx;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    if-eq v1, v0, :cond_8

    .line 86
    .line 87
    move-object v5, v1

    .line 88
    move-object v1, p1

    .line 89
    move-object p1, v5

    .line 90
    move-object v5, v8

    .line 91
    :goto_0
    check-cast p1, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    if-eqz p1, :cond_6

    .line 98
    .line 99
    iget-object v3, p0, Lwf;->j:Lwk;

    .line 100
    .line 101
    iget-wide v6, v3, Lwk;->a:J

    .line 102
    .line 103
    if-eqz v1, :cond_4

    .line 104
    .line 105
    iput-object v5, p0, Lwf;->a:Ljava/lang/Object;

    .line 106
    .line 107
    iput-object v1, p0, Lwf;->b:Ljava/lang/Object;

    .line 108
    .line 109
    iput-object v3, p0, Lwf;->c:Ljava/lang/Object;

    .line 110
    .line 111
    iput-wide v6, p0, Lwf;->e:J

    .line 112
    .line 113
    iput v4, p0, Lwf;->f:I

    .line 114
    .line 115
    move-object p1, v5

    .line 116
    check-cast p1, Lwe;

    .line 117
    .line 118
    invoke-virtual {v3, p1, v1, p0}, Lwk;->c(Lwe;Lwu;Lacvx;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    if-eq p1, v0, :cond_8

    .line 123
    .line 124
    move-object p0, v5

    .line 125
    move-wide v7, v6

    .line 126
    move-object v6, v1

    .line 127
    :goto_1
    move-object v4, p1

    .line 128
    check-cast v4, Ladco;

    .line 129
    .line 130
    if-eqz v6, :cond_3

    .line 131
    .line 132
    move-object v5, p0

    .line 133
    check-cast v5, Lwe;

    .line 134
    .line 135
    invoke-virtual/range {v3 .. v8}, Lwk;->d(Ladco;Lwe;Lwu;J)V

    .line 136
    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 140
    .line 141
    invoke-direct {p0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw p0

    .line 145
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 146
    .line 147
    invoke-direct {p0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    throw p0

    .line 151
    :cond_5
    move-object v5, v8

    .line 152
    :cond_6
    iget-object p1, p0, Lwf;->j:Lwk;

    .line 153
    .line 154
    iput-object v5, p0, Lwf;->a:Ljava/lang/Object;

    .line 155
    .line 156
    const/4 v1, 0x0

    .line 157
    iput-object v1, p0, Lwf;->b:Ljava/lang/Object;

    .line 158
    .line 159
    iget-object v1, p1, Lwk;->e:Ladno;

    .line 160
    .line 161
    iput-object v1, p0, Lwf;->c:Ljava/lang/Object;

    .line 162
    .line 163
    iput-object p1, p0, Lwf;->d:Ljava/lang/Object;

    .line 164
    .line 165
    iput v3, p0, Lwf;->f:I

    .line 166
    .line 167
    invoke-virtual {v1, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    if-eq p0, v0, :cond_8

    .line 172
    .line 173
    move-object v0, p1

    .line 174
    move-object p0, v5

    .line 175
    :goto_2
    :try_start_0
    check-cast v0, Lwk;

    .line 176
    .line 177
    iget-object p1, v0, Lwk;->d:Ljava/util/LinkedList;

    .line 178
    .line 179
    invoke-virtual {p1, p0}, Ljava/util/LinkedList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 180
    .line 181
    .line 182
    invoke-virtual {v1}, Ladno;->d()V

    .line 183
    .line 184
    .line 185
    const-string p1, "CXCP"

    .line 186
    .line 187
    invoke-static {p1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 188
    .line 189
    .line 190
    move-result p1

    .line 191
    if-eqz p1, :cond_7

    .line 192
    .line 193
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    :cond_7
    :goto_3
    sget-object v0, Lactx;->a:Lactx;

    .line 197
    .line 198
    goto :goto_4

    .line 199
    :catchall_0
    move-exception v0

    .line 200
    move-object p0, v0

    .line 201
    invoke-virtual {v1}, Ladno;->d()V

    .line 202
    .line 203
    .line 204
    throw p0

    .line 205
    :cond_8
    :goto_4
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lwf;

    .line 2
    .line 3
    iget-object v1, p0, Lwf;->g:Ljava/util/List;

    .line 4
    .line 5
    iget v2, p0, Lwf;->h:I

    .line 6
    .line 7
    iget v3, p0, Lwf;->i:I

    .line 8
    .line 9
    iget-object v4, p0, Lwf;->k:Ladby;

    .line 10
    .line 11
    iget-object v5, p0, Lwf;->j:Lwk;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Lwf;-><init>(Ljava/util/List;IILadby;Lwk;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
