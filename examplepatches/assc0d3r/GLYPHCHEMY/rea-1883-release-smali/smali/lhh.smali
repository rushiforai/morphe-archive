.class public final Llhh;
.super Lljl;
.source "PG"

# interfaces
.implements Llgc;


# static fields
.field public static final a:Llhu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Llhu;

    .line 2
    .line 3
    invoke-direct {v0}, Llhu;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Llhh;->a:Llhu;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 6

    .line 1
    sget-object v3, Llgb;->l:Lrig;

    .line 2
    .line 3
    sget-object v4, Lljd;->a:Lljb;

    .line 4
    .line 5
    new-instance v0, Lljj;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v1, Llqe;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v1, v0, Lljj;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-virtual {v0}, Lljj;->a()Lljk;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    const/4 v2, 0x0

    .line 22
    move-object v0, p0

    .line 23
    move-object v1, p1

    .line 24
    invoke-direct/range {v0 .. v5}, Lljl;-><init>(Landroid/content/Context;Landroid/app/Activity;Lrig;Lljd;Lljk;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Llfx;Llgz;)Lmgt;
    .locals 3

    .line 1
    invoke-static {}, Llhm;->b()Llhm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "UNKNOWN"

    .line 6
    .line 7
    const/16 v2, 0x3ef

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Llhm;->d(Ljava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lljl;->i:Lljp;

    .line 13
    .line 14
    new-instance v1, Llhg;

    .line 15
    .line 16
    invoke-direct {v1, p0, p1, v0, p2}, Llhg;-><init>(Llhh;Llfx;Lljp;Llgz;)V

    .line 17
    .line 18
    .line 19
    const/4 p1, 0x2

    .line 20
    invoke-super {p0, p1, v1}, Lljl;->j(ILlkl;)V

    .line 21
    .line 22
    .line 23
    invoke-static {v1}, Llnw;->b(Lljt;)Lmgt;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final b(Llfx;)Lmgt;
    .locals 8

    .line 1
    new-instance v0, Lgeg;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-boolean p0, p1, Llfx;->k:Z

    .line 9
    .line 10
    const-string v1, "AbstractLogEventBuilder"

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    const/4 v3, 0x0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    const-string p0, "resolveComplianceData should not be invoked more than once per log."

    .line 17
    .line 18
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 19
    .line 20
    .line 21
    sget-object p0, Lybx;->a:Lycb;

    .line 22
    .line 23
    goto/16 :goto_2

    .line 24
    .line 25
    :cond_0
    iput-boolean v2, p1, Llfx;->k:Z

    .line 26
    .line 27
    iget-object p0, p1, Llfx;->a:Llfw;

    .line 28
    .line 29
    iget-object v4, p0, Llfw;->k:Llhc;

    .line 30
    .line 31
    if-eqz v4, :cond_1

    .line 32
    .line 33
    iget-object v4, v4, Llhc;->a:Ljava/lang/Object;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    move-object v4, v3

    .line 37
    :goto_0
    const/4 v5, 0x4

    .line 38
    if-eqz v4, :cond_2

    .line 39
    .line 40
    move-object v6, v4

    .line 41
    check-cast v6, Llgf;

    .line 42
    .line 43
    iget v6, v6, Llgf;->a:I

    .line 44
    .line 45
    if-eq v6, v5, :cond_2

    .line 46
    .line 47
    add-int/lit8 v6, v6, -0x1

    .line 48
    .line 49
    invoke-static {v6}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    new-instance v6, Ljava/lang/StringBuilder;

    .line 54
    .line 55
    const-string v7, "The provided logger-level ProductIdOrigin value "

    .line 56
    .line 57
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v4, " is not one of the values expected for a logger-level provider: 3 or 4"

    .line 64
    .line 65
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    invoke-static {v1, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 73
    .line 74
    .line 75
    move-object v4, v3

    .line 76
    :cond_2
    if-eqz v4, :cond_3

    .line 77
    .line 78
    move-object v1, v4

    .line 79
    check-cast v1, Llgf;

    .line 80
    .line 81
    iget v6, v1, Llgf;->a:I

    .line 82
    .line 83
    if-ne v6, v5, :cond_3

    .line 84
    .line 85
    invoke-virtual {p1, v1}, Llfx;->d(Llgf;)V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_3
    iget-object v1, p1, Llfx;->i:Llgf;

    .line 90
    .line 91
    if-eqz v1, :cond_4

    .line 92
    .line 93
    iget v5, v1, Llgf;->a:I

    .line 94
    .line 95
    const/4 v6, 0x2

    .line 96
    if-ne v5, v6, :cond_4

    .line 97
    .line 98
    invoke-virtual {p1, v1}, Llfx;->d(Llgf;)V

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_4
    if-eqz v4, :cond_5

    .line 103
    .line 104
    check-cast v4, Llgf;

    .line 105
    .line 106
    invoke-virtual {p1, v4}, Llfx;->d(Llgf;)V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_5
    if-eqz v1, :cond_6

    .line 111
    .line 112
    invoke-virtual {p1, v1}, Llfx;->d(Llgf;)V

    .line 113
    .line 114
    .line 115
    :cond_6
    :goto_1
    invoke-virtual {p0}, Llfw;->d()Z

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    if-nez p0, :cond_7

    .line 120
    .line 121
    sget-object p0, Lybx;->a:Lycb;

    .line 122
    .line 123
    new-instance v1, Lfyd;

    .line 124
    .line 125
    const/4 v4, 0x6

    .line 126
    invoke-direct {v1, p1, p0, v4}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 127
    .line 128
    .line 129
    sget-object v4, Lyav;->a:Lyav;

    .line 130
    .line 131
    sget v5, Lyab;->c:I

    .line 132
    .line 133
    new-instance v5, Lxzz;

    .line 134
    .line 135
    invoke-direct {v5, p0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 136
    .line 137
    .line 138
    invoke-static {v4, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 139
    .line 140
    .line 141
    move-result-object v1

    .line 142
    invoke-interface {p0, v5, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 143
    .line 144
    .line 145
    new-instance p0, Lgeg;

    .line 146
    .line 147
    const/16 v1, 0x8

    .line 148
    .line 149
    invoke-direct {p0, p1, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    new-instance v1, Lyaa;

    .line 153
    .line 154
    invoke-direct {v1, v5, p0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 155
    .line 156
    .line 157
    invoke-static {v4, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    invoke-interface {v5, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 162
    .line 163
    .line 164
    move-object p0, v1

    .line 165
    goto :goto_2

    .line 166
    :cond_7
    sget-object p0, Lybx;->a:Lycb;

    .line 167
    .line 168
    :goto_2
    invoke-interface {p0}, Lycb;->isDone()Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    if-eqz v1, :cond_8

    .line 173
    .line 174
    invoke-interface {p0}, Lycb;->isCancelled()Z

    .line 175
    .line 176
    .line 177
    move-result v1

    .line 178
    if-nez v1, :cond_8

    .line 179
    .line 180
    :try_start_0
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 181
    .line 182
    .line 183
    invoke-interface {v0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    goto :goto_3

    .line 188
    :catch_0
    :cond_8
    new-instance v1, Lsl;

    .line 189
    .line 190
    invoke-direct {v1, v3, v3}, Lsl;-><init>([C[B)V

    .line 191
    .line 192
    .line 193
    iget-object v3, v1, Lsl;->a:Ljava/lang/Object;

    .line 194
    .line 195
    new-instance v4, Llhc;

    .line 196
    .line 197
    check-cast v3, Lkpp;

    .line 198
    .line 199
    invoke-direct {v4, v3}, Llhc;-><init>(Lkpp;)V

    .line 200
    .line 201
    .line 202
    new-instance v3, Lmps;

    .line 203
    .line 204
    const/4 v5, 0x0

    .line 205
    invoke-direct {v3, v4, p0, v1, v5}, Lmps;-><init>(Llhc;Lycb;Lsl;I)V

    .line 206
    .line 207
    .line 208
    sget-object v1, Lyav;->a:Lyav;

    .line 209
    .line 210
    invoke-static {p0, v3, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 211
    .line 212
    .line 213
    iget-object p0, v4, Llhc;->a:Ljava/lang/Object;

    .line 214
    .line 215
    new-instance v3, Lmey;

    .line 216
    .line 217
    invoke-direct {v3, v0, p1, v2}, Lmey;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 218
    .line 219
    .line 220
    check-cast p0, Lmgt;

    .line 221
    .line 222
    invoke-virtual {p0, v1, v3}, Lmgt;->b(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    :goto_3
    check-cast p0, Lmgt;

    .line 227
    .line 228
    return-object p0
.end method
