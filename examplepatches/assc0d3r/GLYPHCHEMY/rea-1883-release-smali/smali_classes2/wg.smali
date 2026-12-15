.class final Lwg;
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

.field final synthetic g:Lwk;

.field final synthetic h:Lwu;

.field final synthetic i:J

.field final synthetic j:Lwe;


# direct methods
.method public constructor <init>(Lwk;Lwu;JLwe;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwg;->g:Lwk;

    .line 2
    .line 3
    iput-object p2, p0, Lwg;->h:Lwu;

    .line 4
    .line 5
    iput-wide p3, p0, Lwg;->i:J

    .line 6
    .line 7
    iput-object p5, p0, Lwg;->j:Lwe;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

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
    check-cast p0, Lwg;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lwg;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lwg;->f:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    if-eq v1, v2, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lwg;->d:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lwe;

    .line 13
    .line 14
    iget-object v1, p0, Lwg;->c:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v1, Lwk;

    .line 17
    .line 18
    iget-object v2, p0, Lwg;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v2, Ladno;

    .line 21
    .line 22
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    goto/16 :goto_1

    .line 26
    .line 27
    :cond_0
    iget-wide v1, p0, Lwg;->e:J

    .line 28
    .line 29
    iget-object v3, p0, Lwg;->d:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v3, Lwk;

    .line 32
    .line 33
    iget-object v4, p0, Lwg;->c:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v4, Lwu;

    .line 36
    .line 37
    iget-object v5, p0, Lwg;->b:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v5, Lwe;

    .line 40
    .line 41
    iget-object v6, p0, Lwg;->a:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    move-wide v11, v1

    .line 47
    move-object v7, v6

    .line 48
    move-object v1, v3

    .line 49
    move-object v3, v5

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    new-instance v6, Lacyu;

    .line 55
    .line 56
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-boolean v2, v6, Lacyu;->a:Z

    .line 60
    .line 61
    iget-object v3, p0, Lwg;->g:Lwk;

    .line 62
    .line 63
    iget-object v4, v3, Lwk;->c:Lwu;

    .line 64
    .line 65
    if-eqz v4, :cond_3

    .line 66
    .line 67
    iget-object p1, p0, Lwg;->h:Lwu;

    .line 68
    .line 69
    iget-wide v7, p0, Lwg;->i:J

    .line 70
    .line 71
    iget-object v5, p0, Lwg;->j:Lwe;

    .line 72
    .line 73
    invoke-static {p1, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-eqz p1, :cond_2

    .line 78
    .line 79
    iget-boolean p1, v3, Lwk;->b:Z

    .line 80
    .line 81
    if-eqz p1, :cond_3

    .line 82
    .line 83
    iget-wide v9, v3, Lwk;->a:J

    .line 84
    .line 85
    cmp-long p1, v7, v9

    .line 86
    .line 87
    if-eqz p1, :cond_3

    .line 88
    .line 89
    :cond_2
    iget-wide v7, v3, Lwk;->a:J

    .line 90
    .line 91
    iput-object v6, p0, Lwg;->a:Ljava/lang/Object;

    .line 92
    .line 93
    iput-object v5, p0, Lwg;->b:Ljava/lang/Object;

    .line 94
    .line 95
    iput-object v4, p0, Lwg;->c:Ljava/lang/Object;

    .line 96
    .line 97
    iput-object v3, p0, Lwg;->d:Ljava/lang/Object;

    .line 98
    .line 99
    iput-wide v7, p0, Lwg;->e:J

    .line 100
    .line 101
    iput v2, p0, Lwg;->f:I

    .line 102
    .line 103
    invoke-virtual {v3, v5, v4, p0}, Lwk;->c(Lwe;Lwu;Lacvx;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    if-eq p1, v0, :cond_5

    .line 108
    .line 109
    move-wide v11, v7

    .line 110
    move-object v1, v3

    .line 111
    move-object v3, v5

    .line 112
    move-object v7, v6

    .line 113
    :goto_0
    move-wide v5, v11

    .line 114
    move-object v2, p1

    .line 115
    check-cast v2, Ladco;

    .line 116
    .line 117
    invoke-virtual/range {v1 .. v6}, Lwk;->d(Ladco;Lwe;Lwu;J)V

    .line 118
    .line 119
    .line 120
    move-object p1, v7

    .line 121
    check-cast p1, Lacyu;

    .line 122
    .line 123
    const/4 v1, 0x0

    .line 124
    iput-boolean v1, p1, Lacyu;->a:Z

    .line 125
    .line 126
    move-object v6, v7

    .line 127
    :cond_3
    check-cast v6, Lacyu;

    .line 128
    .line 129
    iget-boolean p1, v6, Lacyu;->a:Z

    .line 130
    .line 131
    if-eqz p1, :cond_4

    .line 132
    .line 133
    iget-object v1, p0, Lwg;->g:Lwk;

    .line 134
    .line 135
    iget-object p1, p0, Lwg;->j:Lwe;

    .line 136
    .line 137
    const/4 v2, 0x0

    .line 138
    iput-object v2, p0, Lwg;->a:Ljava/lang/Object;

    .line 139
    .line 140
    iget-object v2, v1, Lwk;->e:Ladno;

    .line 141
    .line 142
    iput-object v2, p0, Lwg;->b:Ljava/lang/Object;

    .line 143
    .line 144
    iput-object v1, p0, Lwg;->c:Ljava/lang/Object;

    .line 145
    .line 146
    iput-object p1, p0, Lwg;->d:Ljava/lang/Object;

    .line 147
    .line 148
    const/4 v3, 0x2

    .line 149
    iput v3, p0, Lwg;->f:I

    .line 150
    .line 151
    invoke-virtual {v2, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    if-eq v3, v0, :cond_5

    .line 156
    .line 157
    move-object v0, p1

    .line 158
    :goto_1
    :try_start_0
    iget-object p1, v1, Lwk;->d:Ljava/util/LinkedList;

    .line 159
    .line 160
    invoke-virtual {p1, v0}, Ljava/util/LinkedList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 161
    .line 162
    .line 163
    invoke-virtual {v2}, Ladno;->d()V

    .line 164
    .line 165
    .line 166
    iget-object p0, p0, Lwg;->j:Lwe;

    .line 167
    .line 168
    const-string p1, "CXCP"

    .line 169
    .line 170
    const/4 v0, 0x3

    .line 171
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 172
    .line 173
    .line 174
    move-result p1

    .line 175
    if-eqz p1, :cond_4

    .line 176
    .line 177
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :catchall_0
    move-exception v0

    .line 182
    move-object p0, v0

    .line 183
    invoke-virtual {v2}, Ladno;->d()V

    .line 184
    .line 185
    .line 186
    throw p0

    .line 187
    :cond_4
    :goto_2
    sget-object v0, Lactx;->a:Lactx;

    .line 188
    .line 189
    :cond_5
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lwg;

    .line 2
    .line 3
    iget-object v1, p0, Lwg;->g:Lwk;

    .line 4
    .line 5
    iget-object v2, p0, Lwg;->h:Lwu;

    .line 6
    .line 7
    iget-wide v3, p0, Lwg;->i:J

    .line 8
    .line 9
    iget-object v5, p0, Lwg;->j:Lwe;

    .line 10
    .line 11
    move-object v6, p2

    .line 12
    invoke-direct/range {v0 .. v6}, Lwg;-><init>(Lwk;Lwu;JLwe;Lacvx;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
