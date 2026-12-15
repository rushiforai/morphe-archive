.class public final Lagv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field final synthetic e:Lagb;

.field private synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lagb;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lagv;->e:Lagb;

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
    check-cast p0, Lagv;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lagv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget-object v0, p0, Lagv;->f:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladci;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Lagv;->d:I

    .line 8
    .line 9
    const-string v3, "CXCP"

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    iget-object v2, p0, Lagv;->c:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v5, p0, Lagv;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v6, p0, Lagv;->a:Ljava/lang/Object;

    .line 19
    .line 20
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    new-instance p1, Lacyx;

    .line 28
    .line 29
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    new-instance v2, Lacyx;

    .line 33
    .line 34
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    new-instance v5, Lacyx;

    .line 38
    .line 39
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    move-object v6, v5

    .line 43
    move-object v5, v2

    .line 44
    move-object v2, v6

    .line 45
    move-object v6, p1

    .line 46
    :goto_0
    invoke-static {v0}, Ladcl;->l(Ladci;)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_4

    .line 51
    .line 52
    :try_start_1
    iget-object p1, p0, Lagv;->e:Lagb;

    .line 53
    .line 54
    new-instance v7, Ladnk;

    .line 55
    .line 56
    invoke-interface {p0}, Lacvx;->dm()Lacwc;

    .line 57
    .line 58
    .line 59
    move-result-object v8

    .line 60
    invoke-direct {v7, v8}, Ladnk;-><init>(Lacwc;)V

    .line 61
    .line 62
    .line 63
    iget-object v8, p1, Lagb;->e:Ljava/lang/Object;

    .line 64
    .line 65
    invoke-interface {v8}, Ladgf;->B()Ladng;

    .line 66
    .line 67
    .line 68
    move-result-object v8

    .line 69
    new-instance v9, Lagt;

    .line 70
    .line 71
    move-object v10, v6

    .line 72
    check-cast v10, Lacyx;

    .line 73
    .line 74
    move-object v11, v5

    .line 75
    check-cast v11, Lacyx;

    .line 76
    .line 77
    invoke-direct {v9, p1, v10, v11, v4}, Lagt;-><init>(Lagb;Lacyx;Lacyx;Lacvx;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v7, v8, v9}, Ladnk;->h(Ladng;Lacxw;)V

    .line 81
    .line 82
    .line 83
    move-object p1, v2

    .line 84
    check-cast p1, Lacyx;

    .line 85
    .line 86
    iget-object p1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p1, Ladco;

    .line 89
    .line 90
    if-eqz p1, :cond_1

    .line 91
    .line 92
    invoke-interface {p1}, Ladco;->g()Ladng;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    new-instance v8, Lagu;

    .line 97
    .line 98
    move-object v9, v6

    .line 99
    check-cast v9, Lacyx;

    .line 100
    .line 101
    move-object v10, v5

    .line 102
    check-cast v10, Lacyx;

    .line 103
    .line 104
    move-object v11, v2

    .line 105
    check-cast v11, Lacyx;

    .line 106
    .line 107
    const/4 v12, 0x0

    .line 108
    const/4 v13, 0x0

    .line 109
    invoke-direct/range {v8 .. v13}, Lagu;-><init>(Lacyx;Lacyx;Lacyx;Lacvx;I)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v7, p1, v8}, Ladnk;->h(Ladng;Lacxw;)V

    .line 113
    .line 114
    .line 115
    :cond_1
    iput-object v0, p0, Lagv;->f:Ljava/lang/Object;

    .line 116
    .line 117
    iput-object v6, p0, Lagv;->a:Ljava/lang/Object;

    .line 118
    .line 119
    iput-object v5, p0, Lagv;->b:Ljava/lang/Object;

    .line 120
    .line 121
    iput-object v2, p0, Lagv;->c:Ljava/lang/Object;

    .line 122
    .line 123
    const/4 p1, 0x1

    .line 124
    iput p1, p0, Lagv;->d:I

    .line 125
    .line 126
    invoke-static {v7, p0}, Ladnk;->c(Ladnk;Lacvx;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 130
    if-eq p1, v1, :cond_5

    .line 131
    .line 132
    :goto_1
    iget-object v8, p0, Lagv;->e:Lagb;

    .line 133
    .line 134
    iget-object p1, v8, Lagb;->b:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast p1, Lacul;

    .line 137
    .line 138
    invoke-virtual {p1}, Lacul;->isEmpty()Z

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    if-nez v7, :cond_3

    .line 143
    .line 144
    move-object v13, v2

    .line 145
    check-cast v13, Lacyx;

    .line 146
    .line 147
    iget-object v7, v13, Lacyx;->a:Ljava/lang/Object;

    .line 148
    .line 149
    if-nez v7, :cond_3

    .line 150
    .line 151
    invoke-virtual {p1}, Lacul;->removeFirst()Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v9

    .line 155
    new-instance v10, Ladby;

    .line 156
    .line 157
    invoke-direct {v10}, Ladby;-><init>()V

    .line 158
    .line 159
    .line 160
    new-instance v7, Laeq;

    .line 161
    .line 162
    const/4 v11, 0x0

    .line 163
    const/4 v12, 0x2

    .line 164
    invoke-direct/range {v7 .. v12}, Laeq;-><init>(Lagb;Ljava/lang/Object;Ladby;Lacvx;I)V

    .line 165
    .line 166
    .line 167
    const/4 p1, 0x3

    .line 168
    const/4 v8, 0x0

    .line 169
    invoke-static {v0, v4, v8, v7, p1}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    invoke-interface {p1}, Ladco;->v()Z

    .line 174
    .line 175
    .line 176
    move-result v7

    .line 177
    if-eqz v7, :cond_2

    .line 178
    .line 179
    check-cast v6, Lacyx;

    .line 180
    .line 181
    iget-object p1, v6, Lacyx;->a:Ljava/lang/Object;

    .line 182
    .line 183
    new-instance v0, Ljava/lang/StringBuilder;

    .line 184
    .line 185
    const-string v1, "Unable to process "

    .line 186
    .line 187
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    const-string p1, " due to Job cancellation"

    .line 194
    .line 195
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    invoke-static {v3, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 203
    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_2
    move-object v7, v6

    .line 207
    check-cast v7, Lacyx;

    .line 208
    .line 209
    iput-object v9, v7, Lacyx;->a:Ljava/lang/Object;

    .line 210
    .line 211
    move-object v7, v5

    .line 212
    check-cast v7, Lacyx;

    .line 213
    .line 214
    iput-object v10, v7, Lacyx;->a:Ljava/lang/Object;

    .line 215
    .line 216
    iput-object p1, v13, Lacyx;->a:Ljava/lang/Object;

    .line 217
    .line 218
    :cond_3
    goto/16 :goto_0

    .line 219
    .line 220
    :catchall_0
    move-exception v0

    .line 221
    move-object p1, v0

    .line 222
    const-string v0, "Encountered exception during processing"

    .line 223
    .line 224
    invoke-static {v3, v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 225
    .line 226
    .line 227
    goto :goto_3

    .line 228
    :catch_0
    :cond_4
    :goto_2
    move-object p1, v4

    .line 229
    :goto_3
    iget-object p0, p0, Lagv;->e:Lagb;

    .line 230
    .line 231
    invoke-virtual {p0, p1}, Lagb;->g(Ljava/lang/Throwable;)V

    .line 232
    .line 233
    .line 234
    if-nez p1, :cond_6

    .line 235
    .line 236
    move-object v1, v4

    .line 237
    :cond_5
    return-object v1

    .line 238
    :cond_6
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance v0, Lagv;

    .line 2
    .line 3
    iget-object p0, p0, Lagv;->e:Lagb;

    .line 4
    .line 5
    invoke-direct {v0, p0, p2}, Lagv;-><init>(Lagb;Lacvx;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, v0, Lagv;->f:Ljava/lang/Object;

    .line 9
    .line 10
    return-object v0
.end method
