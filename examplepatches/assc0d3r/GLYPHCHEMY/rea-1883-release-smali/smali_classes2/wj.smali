.class final Lwj;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:Ljava/lang/Object;

.field f:Ljava/lang/Object;

.field g:J

.field h:I

.field final synthetic i:Lwk;


# direct methods
.method public constructor <init>(Lwk;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwj;->i:Lwk;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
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
    check-cast p0, Lwj;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lwj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lwj;->h:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    if-eq v1, v3, :cond_1

    .line 10
    .line 11
    if-eq v1, v2, :cond_0

    .line 12
    .line 13
    iget-wide v1, p0, Lwj;->g:J

    .line 14
    .line 15
    iget-object v3, p0, Lwj;->f:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v4, p0, Lwj;->e:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v5, p0, Lwj;->d:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object v6, p0, Lwj;->c:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v7, p0, Lwj;->b:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v8, p0, Lwj;->a:Ljava/lang/Object;

    .line 26
    .line 27
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 28
    .line 29
    .line 30
    move-object v9, v8

    .line 31
    move-object v8, v7

    .line 32
    move-object v7, v6

    .line 33
    move-wide v10, v1

    .line 34
    move-object v1, v5

    .line 35
    move-wide v5, v10

    .line 36
    goto/16 :goto_2

    .line 37
    .line 38
    :cond_0
    iget-object v1, p0, Lwj;->c:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v2, p0, Lwj;->b:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object v3, p0, Lwj;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    move-object v7, v2

    .line 48
    move-object v4, v3

    .line 49
    move-object v3, v1

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    iget-object v1, p0, Lwj;->a:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iget-object p1, p0, Lwj;->i:Lwk;

    .line 61
    .line 62
    iget-object v1, p1, Lwk;->c:Lwu;

    .line 63
    .line 64
    if-eqz v1, :cond_5

    .line 65
    .line 66
    iput-object v1, p0, Lwj;->a:Ljava/lang/Object;

    .line 67
    .line 68
    iput v3, p0, Lwj;->h:I

    .line 69
    .line 70
    invoke-interface {v1, p0}, Lwu;->b(Lacvx;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    if-eq p1, v0, :cond_6

    .line 75
    .line 76
    :goto_0
    check-cast p1, Ljava/lang/Boolean;

    .line 77
    .line 78
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    if-eqz p1, :cond_5

    .line 83
    .line 84
    iget-object p1, p0, Lwj;->i:Lwk;

    .line 85
    .line 86
    iput-object v1, p0, Lwj;->a:Ljava/lang/Object;

    .line 87
    .line 88
    iget-object v3, p1, Lwk;->e:Ladno;

    .line 89
    .line 90
    iput-object v3, p0, Lwj;->b:Ljava/lang/Object;

    .line 91
    .line 92
    iput-object p1, p0, Lwj;->c:Ljava/lang/Object;

    .line 93
    .line 94
    iput v2, p0, Lwj;->h:I

    .line 95
    .line 96
    invoke-virtual {v3, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    if-eq v2, v0, :cond_6

    .line 101
    .line 102
    move-object v4, v1

    .line 103
    move-object v7, v3

    .line 104
    move-object v3, p1

    .line 105
    :goto_1
    :try_start_1
    move-object p1, v3

    .line 106
    check-cast p1, Lwk;

    .line 107
    .line 108
    iget-object p1, p1, Lwk;->d:Ljava/util/LinkedList;

    .line 109
    .line 110
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 111
    .line 112
    .line 113
    move-result v1

    .line 114
    if-nez v1, :cond_4

    .line 115
    .line 116
    invoke-virtual {p1}, Ljava/util/LinkedList;->poll()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    move-object v5, p1

    .line 121
    check-cast v5, Lwe;

    .line 122
    .line 123
    if-eqz v5, :cond_3

    .line 124
    .line 125
    move-object p1, v3

    .line 126
    check-cast p1, Lwk;

    .line 127
    .line 128
    iget-wide v1, p1, Lwk;->a:J

    .line 129
    .line 130
    iput-object v4, p0, Lwj;->a:Ljava/lang/Object;

    .line 131
    .line 132
    iput-object v7, p0, Lwj;->b:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object v3, p0, Lwj;->c:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object v5, p0, Lwj;->d:Ljava/lang/Object;

    .line 137
    .line 138
    iput-object v4, p0, Lwj;->e:Ljava/lang/Object;

    .line 139
    .line 140
    iput-object v3, p0, Lwj;->f:Ljava/lang/Object;

    .line 141
    .line 142
    iput-wide v1, p0, Lwj;->g:J

    .line 143
    .line 144
    const/4 p1, 0x3

    .line 145
    iput p1, p0, Lwj;->h:I

    .line 146
    .line 147
    move-object p1, v3

    .line 148
    check-cast p1, Lwk;

    .line 149
    .line 150
    invoke-virtual {p1, v5, v4, p0}, Lwk;->c(Lwe;Lwu;Lacvx;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 154
    if-eq p1, v0, :cond_6

    .line 155
    .line 156
    move-wide v8, v1

    .line 157
    move-object v1, v5

    .line 158
    move-wide v5, v8

    .line 159
    move-object v9, v4

    .line 160
    move-object v8, v7

    .line 161
    move-object v7, v3

    .line 162
    :goto_2
    :try_start_2
    move-object v2, p1

    .line 163
    check-cast v2, Ladco;

    .line 164
    .line 165
    check-cast v3, Lwk;

    .line 166
    .line 167
    check-cast v1, Lwe;

    .line 168
    .line 169
    move-object v10, v3

    .line 170
    move-object v3, v1

    .line 171
    move-object v1, v10

    .line 172
    invoke-virtual/range {v1 .. v6}, Lwk;->d(Ladco;Lwe;Lwu;J)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    .line 174
    .line 175
    move-object v3, v7

    .line 176
    move-object v7, v8

    .line 177
    move-object v4, v9

    .line 178
    goto :goto_3

    .line 179
    :catchall_0
    move-exception v0

    .line 180
    move-object p0, v0

    .line 181
    move-object v7, v8

    .line 182
    goto :goto_4

    .line 183
    :cond_3
    :goto_3
    goto :goto_1

    .line 184
    :cond_4
    check-cast v7, Ladno;

    .line 185
    .line 186
    invoke-virtual {v7}, Ladno;->d()V

    .line 187
    .line 188
    .line 189
    goto :goto_5

    .line 190
    :catchall_1
    move-exception v0

    .line 191
    move-object p0, v0

    .line 192
    :goto_4
    check-cast v7, Ladno;

    .line 193
    .line 194
    invoke-virtual {v7}, Ladno;->d()V

    .line 195
    .line 196
    .line 197
    throw p0

    .line 198
    :cond_5
    :goto_5
    sget-object v0, Lactx;->a:Lactx;

    .line 199
    .line 200
    :cond_6
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lwj;

    .line 2
    .line 3
    iget-object p0, p0, Lwj;->i:Lwk;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lwj;-><init>(Lwk;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
