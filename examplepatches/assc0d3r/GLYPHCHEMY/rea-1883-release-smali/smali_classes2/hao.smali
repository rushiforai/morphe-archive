.class public final synthetic Lhao;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field public final synthetic a:Landroid/content/Context;

.field public final synthetic b:Lwsj;

.field public final synthetic c:Lwsj;

.field public final synthetic d:Lwqz;

.field public final synthetic e:Lqnd;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;Lwsj;Lwsj;Lwqz;Lqnd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhao;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lhao;->b:Lwsj;

    .line 7
    .line 8
    iput-object p3, p0, Lhao;->c:Lwsj;

    .line 9
    .line 10
    iput-object p4, p0, Lhao;->d:Lwqz;

    .line 11
    .line 12
    iput-object p5, p0, Lhao;->e:Lqnd;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lhat;->a:Lxhg;

    .line 4
    .line 5
    iget-object v1, v0, Lhao;->a:Landroid/content/Context;

    .line 6
    .line 7
    sget-object v7, Lnhz;->a:Lmph;

    .line 8
    .line 9
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 10
    .line 11
    .line 12
    move-result-wide v9

    .line 13
    invoke-static {}, Lqiq;->b()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    move-object v2, v3

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v2, Lhnm;

    .line 23
    .line 24
    const/16 v4, 0x8

    .line 25
    .line 26
    invoke-direct {v2, v1, v4}, Lhnm;-><init>(Landroid/content/Context;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {v2}, Lqiq;->a(Lwsj;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Llgb;

    .line 34
    .line 35
    :goto_0
    const/4 v4, 0x7

    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    invoke-static {}, Lqiq;->b()Z

    .line 39
    .line 40
    .line 41
    move-result v5

    .line 42
    if-nez v5, :cond_1

    .line 43
    .line 44
    new-instance v5, Lhnm;

    .line 45
    .line 46
    invoke-direct {v5, v2, v4}, Lhnm;-><init>(Llgb;I)V

    .line 47
    .line 48
    .line 49
    invoke-static {v5}, Lqiq;->a(Lwsj;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Llgt;

    .line 54
    .line 55
    :cond_1
    iget-object v5, v0, Lhao;->e:Lqnd;

    .line 56
    .line 57
    move-object v6, v2

    .line 58
    new-instance v2, Lhar;

    .line 59
    .line 60
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 61
    .line 62
    .line 63
    move-result-object v8

    .line 64
    iget-object v13, v8, Lnqa;->d:Lycf;

    .line 65
    .line 66
    sget-object v8, Lqnn;->b:Lqnn;

    .line 67
    .line 68
    new-instance v11, Lgko;

    .line 69
    .line 70
    const/4 v12, 0x5

    .line 71
    invoke-direct {v11, v12}, Lgko;-><init>(I)V

    .line 72
    .line 73
    .line 74
    sget-object v12, Lxre;->l:Lxre;

    .line 75
    .line 76
    invoke-virtual {v8, v11, v12}, Lqnn;->a(Lwrm;Lxre;)V

    .line 77
    .line 78
    .line 79
    new-instance v11, Lgko;

    .line 80
    .line 81
    const/4 v12, 0x6

    .line 82
    invoke-direct {v11, v12}, Lgko;-><init>(I)V

    .line 83
    .line 84
    .line 85
    sget-object v12, Lxre;->r:Lxre;

    .line 86
    .line 87
    invoke-virtual {v8, v11, v12}, Lqnn;->a(Lwrm;Lxre;)V

    .line 88
    .line 89
    .line 90
    new-instance v11, Lgko;

    .line 91
    .line 92
    invoke-direct {v11, v4}, Lgko;-><init>(I)V

    .line 93
    .line 94
    .line 95
    sget-object v4, Lxre;->s:Lxre;

    .line 96
    .line 97
    invoke-virtual {v8, v11, v4}, Lqnn;->a(Lwrm;Lxre;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 101
    .line 102
    .line 103
    move-result-object v12

    .line 104
    sget-object v14, Lhat;->b:Lyqg;

    .line 105
    .line 106
    new-instance v4, Lhnm;

    .line 107
    .line 108
    const/4 v8, 0x1

    .line 109
    invoke-direct {v4, v5, v1, v8}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    invoke-static {v4}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 113
    .line 114
    .line 115
    move-result-object v15

    .line 116
    sget-object v4, Lhbg;->e:Lomh;

    .line 117
    .line 118
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    move-object/from16 v16, v4

    .line 123
    .line 124
    check-cast v16, Ljava/lang/String;

    .line 125
    .line 126
    sget-object v4, Lhbg;->b:Lomh;

    .line 127
    .line 128
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v4

    .line 132
    check-cast v4, Ljava/lang/String;

    .line 133
    .line 134
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 135
    .line 136
    .line 137
    move-result v8

    .line 138
    if-nez v8, :cond_2

    .line 139
    .line 140
    new-instance v8, Lnyp;

    .line 141
    .line 142
    invoke-direct {v8, v1, v5}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    invoke-static {v4}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 146
    .line 147
    .line 148
    move-result-object v1

    .line 149
    move-object/from16 v20, v1

    .line 150
    .line 151
    move-object/from16 v19, v8

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_2
    move-object/from16 v19, v3

    .line 155
    .line 156
    move-object/from16 v20, v19

    .line 157
    .line 158
    :goto_1
    if-nez v6, :cond_3

    .line 159
    .line 160
    move-object v6, v3

    .line 161
    :cond_3
    if-eqz v14, :cond_6

    .line 162
    .line 163
    if-eqz v15, :cond_5

    .line 164
    .line 165
    if-eqz v16, :cond_4

    .line 166
    .line 167
    iget-object v1, v0, Lhao;->d:Lwqz;

    .line 168
    .line 169
    iget-object v5, v0, Lhao;->c:Lwsj;

    .line 170
    .line 171
    iget-object v4, v0, Lhao;->b:Lwsj;

    .line 172
    .line 173
    new-instance v11, Lvlt;

    .line 174
    .line 175
    new-instance v0, Limy;

    .line 176
    .line 177
    invoke-direct {v0, v12, v3, v3}, Limy;-><init>(Landroid/content/Context;[B[B)V

    .line 178
    .line 179
    .line 180
    new-instance v3, Lvlw;

    .line 181
    .line 182
    invoke-direct {v3, v14, v6}, Lvlw;-><init>(Lyqg;Llgb;)V

    .line 183
    .line 184
    .line 185
    move-object/from16 v17, v0

    .line 186
    .line 187
    move-object/from16 v18, v3

    .line 188
    .line 189
    invoke-direct/range {v11 .. v20}, Lvlt;-><init>(Landroid/content/Context;Lyce;Lyqg;Lwsj;Ljava/lang/String;Limy;Lvlw;Lnyp;Landroid/net/Uri;)V

    .line 190
    .line 191
    .line 192
    move-object v3, v11

    .line 193
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    iget-object v8, v0, Lnqa;->c:Lycf;

    .line 198
    .line 199
    move-object v6, v1

    .line 200
    invoke-direct/range {v2 .. v8}, Lhar;-><init>(Lvlt;Lwsj;Lwsj;Lwqz;Lmph;Ljava/util/concurrent/Executor;)V

    .line 201
    .line 202
    .line 203
    invoke-static {}, Lqht;->b()Lqhw;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    sget-object v1, Lgyr;->n:Lgyr;

    .line 208
    .line 209
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 210
    .line 211
    .line 212
    move-result-wide v3

    .line 213
    sub-long/2addr v3, v9

    .line 214
    invoke-interface {v0, v1, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 215
    .line 216
    .line 217
    return-object v2

    .line 218
    :cond_4
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 219
    .line 220
    const-string v1, "apiKey == null"

    .line 221
    .line 222
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    throw v0

    .line 226
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 227
    .line 228
    const-string v1, "rpcChannelSupplier and rpcChannel both null"

    .line 229
    .line 230
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    throw v0

    .line 234
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 235
    .line 236
    const-string v1, "clientInfo == null"

    .line 237
    .line 238
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    throw v0
.end method
