.class public final Lbsq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final synthetic a:Lacyu;

.field final synthetic b:Lacyx;

.field final synthetic c:Lbua;

.field final synthetic d:Ladno;


# direct methods
.method public constructor <init>(Ladno;Lacyu;Lacyx;Lbua;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbsq;->d:Ladno;

    .line 2
    .line 3
    iput-object p2, p0, Lbsq;->a:Lacyu;

    .line 4
    .line 5
    iput-object p3, p0, Lbsq;->b:Lacyx;

    .line 6
    .line 7
    iput-object p4, p0, Lbsq;->c:Lbua;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lacxw;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Lbsp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lbsp;

    .line 7
    .line 8
    iget v1, v0, Lbsp;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lbsp;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbsp;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lbsp;-><init>(Lbsq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lbsp;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lbsp;->e:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const/4 v4, 0x2

    .line 33
    const/4 v5, 0x1

    .line 34
    const/4 v6, 0x0

    .line 35
    if-eqz v2, :cond_4

    .line 36
    .line 37
    if-eq v2, v5, :cond_3

    .line 38
    .line 39
    if-eq v2, v4, :cond_2

    .line 40
    .line 41
    if-ne v2, v3, :cond_1

    .line 42
    .line 43
    iget-object p0, v0, Lbsp;->b:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p1, v0, Lbsp;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p1, Lacyx;

    .line 48
    .line 49
    iget-object v0, v0, Lbsp;->h:Ladno;

    .line 50
    .line 51
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    goto/16 :goto_3

    .line 55
    .line 56
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 57
    .line 58
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 59
    .line 60
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0

    .line 64
    :cond_2
    iget-object p0, v0, Lbsp;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lbua;

    .line 67
    .line 68
    iget-object p1, v0, Lbsp;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p1, Lacyx;

    .line 71
    .line 72
    iget-object v2, v0, Lbsp;->h:Ladno;

    .line 73
    .line 74
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 75
    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_3
    iget-object p0, v0, Lbsp;->f:Lbua;

    .line 79
    .line 80
    iget-object p1, v0, Lbsp;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p1, Lacyx;

    .line 83
    .line 84
    iget-object v2, v0, Lbsp;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v2, Lacyu;

    .line 87
    .line 88
    iget-object v5, v0, Lbsp;->h:Ladno;

    .line 89
    .line 90
    iget-object v7, v0, Lbsp;->g:Lbsl;

    .line 91
    .line 92
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    move-object p2, v5

    .line 96
    goto :goto_1

    .line 97
    :cond_4
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object p2, p0, Lbsq;->d:Ladno;

    .line 101
    .line 102
    iget-object v2, p0, Lbsq;->a:Lacyu;

    .line 103
    .line 104
    iget-object v7, p0, Lbsq;->b:Lacyx;

    .line 105
    .line 106
    iget-object p0, p0, Lbsq;->c:Lbua;

    .line 107
    .line 108
    move-object v8, p1

    .line 109
    check-cast v8, Lbsl;

    .line 110
    .line 111
    iput-object v8, v0, Lbsp;->g:Lbsl;

    .line 112
    .line 113
    iput-object p2, v0, Lbsp;->h:Ladno;

    .line 114
    .line 115
    iput-object v2, v0, Lbsp;->a:Ljava/lang/Object;

    .line 116
    .line 117
    iput-object v7, v0, Lbsp;->b:Ljava/lang/Object;

    .line 118
    .line 119
    iput-object p0, v0, Lbsp;->f:Lbua;

    .line 120
    .line 121
    iput v5, v0, Lbsp;->e:I

    .line 122
    .line 123
    invoke-virtual {p2, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v5

    .line 127
    if-eq v5, v1, :cond_7

    .line 128
    .line 129
    move-object v9, v7

    .line 130
    move-object v7, p1

    .line 131
    move-object p1, v9

    .line 132
    :goto_1
    :try_start_2
    iget-boolean v2, v2, Lacyu;->a:Z

    .line 133
    .line 134
    if-nez v2, :cond_6

    .line 135
    .line 136
    iget-object v2, p1, Lacyx;->a:Ljava/lang/Object;

    .line 137
    .line 138
    iput-object v6, v0, Lbsp;->g:Lbsl;

    .line 139
    .line 140
    iput-object p2, v0, Lbsp;->h:Ladno;

    .line 141
    .line 142
    iput-object p1, v0, Lbsp;->a:Ljava/lang/Object;

    .line 143
    .line 144
    iput-object p0, v0, Lbsp;->b:Ljava/lang/Object;

    .line 145
    .line 146
    iput-object v6, v0, Lbsp;->f:Lbua;

    .line 147
    .line 148
    iput v4, v0, Lbsp;->e:I

    .line 149
    .line 150
    invoke-interface {v7, v2, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 154
    if-eq v2, v1, :cond_7

    .line 155
    .line 156
    move-object v9, v2

    .line 157
    move-object v2, p2

    .line 158
    move-object p2, v9

    .line 159
    :goto_2
    :try_start_3
    iget-object v4, p1, Lacyx;->a:Ljava/lang/Object;

    .line 160
    .line 161
    invoke-static {p2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    move-result v4

    .line 165
    if-nez v4, :cond_5

    .line 166
    .line 167
    iput-object v6, v0, Lbsp;->g:Lbsl;

    .line 168
    .line 169
    iput-object v2, v0, Lbsp;->h:Ladno;

    .line 170
    .line 171
    iput-object p1, v0, Lbsp;->a:Ljava/lang/Object;

    .line 172
    .line 173
    iput-object p2, v0, Lbsp;->b:Ljava/lang/Object;

    .line 174
    .line 175
    iput v3, v0, Lbsp;->e:I

    .line 176
    .line 177
    const/4 v3, 0x0

    .line 178
    invoke-virtual {p0, p2, v3, v0}, Lbua;->h(Ljava/lang/Object;ZLacvx;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 182
    if-eq p0, v1, :cond_7

    .line 183
    .line 184
    move-object p0, p2

    .line 185
    move-object v0, v2

    .line 186
    :goto_3
    :try_start_4
    iput-object p0, p1, Lacyx;->a:Ljava/lang/Object;

    .line 187
    .line 188
    goto :goto_4

    .line 189
    :cond_5
    move-object v0, v2

    .line 190
    :goto_4
    iget-object v1, p1, Lacyx;->a:Ljava/lang/Object;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 191
    .line 192
    invoke-virtual {v0}, Ladno;->d()V

    .line 193
    .line 194
    .line 195
    goto :goto_6

    .line 196
    :catchall_0
    move-exception p0

    .line 197
    goto :goto_5

    .line 198
    :catchall_1
    move-exception p0

    .line 199
    move-object v0, v2

    .line 200
    goto :goto_5

    .line 201
    :cond_6
    :try_start_5
    const-string p0, "InitializerApi.updateData should not be called after initialization is complete."

    .line 202
    .line 203
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 204
    .line 205
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 209
    :catchall_2
    move-exception p0

    .line 210
    move-object v0, p2

    .line 211
    :goto_5
    invoke-virtual {v0}, Ladno;->d()V

    .line 212
    .line 213
    .line 214
    throw p0

    .line 215
    :cond_7
    :goto_6
    return-object v1
.end method
