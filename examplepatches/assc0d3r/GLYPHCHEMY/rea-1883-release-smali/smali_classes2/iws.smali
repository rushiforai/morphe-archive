.class public final Liws;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:I

.field final synthetic f:Liwt;

.field final synthetic g:Landroid/content/Context;

.field final synthetic h:Ljava/util/Set;


# direct methods
.method public constructor <init>(Liwt;Landroid/content/Context;Ljava/util/Set;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Liws;->f:Liwt;

    .line 2
    .line 3
    iput-object p2, p0, Liws;->g:Landroid/content/Context;

    .line 4
    .line 5
    iput-object p3, p0, Liws;->h:Ljava/util/Set;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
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
    check-cast p0, Liws;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Liws;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v7, p0

    .line 2
    .line 3
    const-string v0, "hints"

    .line 4
    .line 5
    sget-object v8, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v1, v7, Liws;->e:I

    .line 8
    .line 9
    const/4 v9, 0x1

    .line 10
    const/4 v10, 0x0

    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    if-ne v1, v9, :cond_0

    .line 14
    .line 15
    iget-object v1, v7, Liws;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v2, v7, Liws;->c:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v2, Landroid/content/Context;

    .line 20
    .line 21
    iget-object v3, v7, Liws;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v4, v7, Liws;->a:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v1, v7, Liws;->a:Ljava/lang/Object;

    .line 30
    .line 31
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Liwq; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 32
    .line 33
    .line 34
    goto/16 :goto_1

    .line 35
    .line 36
    :cond_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget-object v3, v7, Liws;->f:Liwt;

    .line 40
    .line 41
    iget-object v2, v7, Liws;->g:Landroid/content/Context;

    .line 42
    .line 43
    iget-object v1, v7, Liws;->h:Ljava/util/Set;

    .line 44
    .line 45
    sget-object v4, Liwt;->d:Ladno;

    .line 46
    .line 47
    iput-object v4, v7, Liws;->a:Ljava/lang/Object;

    .line 48
    .line 49
    iput-object v3, v7, Liws;->b:Ljava/lang/Object;

    .line 50
    .line 51
    iput-object v2, v7, Liws;->c:Ljava/lang/Object;

    .line 52
    .line 53
    iput-object v1, v7, Liws;->d:Ljava/lang/Object;

    .line 54
    .line 55
    iput v9, v7, Liws;->e:I

    .line 56
    .line 57
    invoke-virtual {v4, v7}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    if-eq v5, v8, :cond_3

    .line 62
    .line 63
    :goto_0
    move-object v12, v1

    .line 64
    move-object v1, v2

    .line 65
    move-object v2, v4

    .line 66
    :try_start_1
    sget-wide v4, Liwt;->a:J

    .line 67
    .line 68
    check-cast v3, Liwt;

    .line 69
    .line 70
    iget-object v3, v3, Liwt;->b:Lacxh;

    .line 71
    .line 72
    new-instance v3, Lykw;

    .line 73
    .line 74
    sget-wide v4, Liwt;->a:J

    .line 75
    .line 76
    const/4 v6, 0x5

    .line 77
    invoke-direct {v3, v4, v5, v6}, Lykw;-><init>(JI)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 78
    .line 79
    .line 80
    :try_start_2
    invoke-static {v12, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    new-instance v11, Ldlr;

    .line 84
    .line 85
    sget-object v4, Ldmk;->b:Ldmk;

    .line 86
    .line 87
    invoke-static {v4}, Ldls;->c(Ldmk;)I

    .line 88
    .line 89
    .line 90
    move-result v13

    .line 91
    invoke-static {v4}, Ldls;->c(Ldmk;)I

    .line 92
    .line 93
    .line 94
    move-result v14

    .line 95
    invoke-static {v10}, Lck$$ExternalSyntheticApiModelOutline1;->m(I)Landroid/graphics/Color;

    .line 96
    .line 97
    .line 98
    move-result-object v15

    .line 99
    const-string v4, "valueOf(...)"

    .line 100
    .line 101
    invoke-static {v15, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-static {v12, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    const-string v0, "backgroundColor"

    .line 108
    .line 109
    invoke-static {v15, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    sget-object v0, Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;

    .line 113
    .line 114
    const-string v4, "EMPTY"

    .line 115
    .line 116
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    const/16 v21, 0x0

    .line 120
    .line 121
    const/16 v16, 0x3

    .line 122
    .line 123
    const/16 v17, 0x1

    .line 124
    .line 125
    const/16 v18, 0x0

    .line 126
    .line 127
    const/16 v19, 0x0

    .line 128
    .line 129
    move-object/from16 v20, v0

    .line 130
    .line 131
    invoke-direct/range {v11 .. v21}, Ldlr;-><init>(Ljava/util/Set;IILandroid/graphics/Color;IZZILandroid/os/Bundle;Landroid/content/res/Configuration;)V

    .line 132
    .line 133
    .line 134
    new-instance v6, Liwr;

    .line 135
    .line 136
    const/4 v0, 0x0

    .line 137
    invoke-direct {v6, v0}, Liwr;-><init>(Lacvx;)V

    .line 138
    .line 139
    .line 140
    iput-object v2, v7, Liws;->a:Ljava/lang/Object;

    .line 141
    .line 142
    iput-object v0, v7, Liws;->b:Ljava/lang/Object;

    .line 143
    .line 144
    iput-object v0, v7, Liws;->c:Ljava/lang/Object;

    .line 145
    .line 146
    iput-object v0, v7, Liws;->d:Ljava/lang/Object;

    .line 147
    .line 148
    const/4 v0, 0x2

    .line 149
    iput v0, v7, Liws;->e:I

    .line 150
    .line 151
    move-object v0, v3

    .line 152
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    const-string v4, "randomUUID(...)"

    .line 157
    .line 158
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    new-instance v4, Lcsk;

    .line 162
    .line 163
    const/16 v5, 0xa

    .line 164
    .line 165
    invoke-direct {v4, v5}, Lcsk;-><init>(I)V

    .line 166
    .line 167
    .line 168
    new-instance v5, Lcsk;

    .line 169
    .line 170
    const/16 v12, 0xb

    .line 171
    .line 172
    invoke-direct {v5, v12}, Lcsk;-><init>(I)V
    :try_end_2
    .catch Liwq; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    .line 174
    .line 175
    move-object/from16 v22, v11

    .line 176
    .line 177
    move-object v11, v2

    .line 178
    move-object/from16 v2, v22

    .line 179
    .line 180
    :try_start_3
    invoke-virtual/range {v0 .. v7}, Lykw;->a(Landroid/content/Context;Ldlr;Ljava/util/UUID;Lacxs;Lacxs;Lacxx;Lacvx;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v0
    :try_end_3
    .catch Liwq; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 184
    if-eq v0, v8, :cond_3

    .line 185
    .line 186
    move-object v1, v11

    .line 187
    :goto_1
    :try_start_4
    new-instance v0, Lactg;

    .line 188
    .line 189
    invoke-direct {v0}, Lactg;-><init>()V

    .line 190
    .line 191
    .line 192
    throw v0
    :try_end_4
    .catch Liwq; {:try_start_4 .. :try_end_4} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 193
    :catch_0
    move-exception v0

    .line 194
    goto :goto_3

    .line 195
    :catch_1
    move-exception v0

    .line 196
    goto :goto_2

    .line 197
    :catchall_0
    move-object v11, v2

    .line 198
    :catchall_1
    move-object v1, v11

    .line 199
    goto :goto_4

    .line 200
    :catch_2
    move-exception v0

    .line 201
    move-object v11, v2

    .line 202
    :goto_2
    move-object v1, v11

    .line 203
    :goto_3
    :try_start_5
    invoke-virtual {v0}, Ljava/util/concurrent/CancellationException;->getCause()Ljava/lang/Throwable;

    .line 204
    .line 205
    .line 206
    move-result-object v2

    .line 207
    instance-of v2, v2, Ldmp;

    .line 208
    .line 209
    if-nez v2, :cond_2

    .line 210
    .line 211
    invoke-virtual {v0}, Ljava/util/concurrent/CancellationException;->getCause()Ljava/lang/Throwable;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    instance-of v2, v2, Ldmn;

    .line 216
    .line 217
    if-nez v2, :cond_2

    .line 218
    .line 219
    invoke-virtual {v0}, Ljava/util/concurrent/CancellationException;->getCause()Ljava/lang/Throwable;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    instance-of v2, v2, Ldmo;

    .line 224
    .line 225
    if-nez v2, :cond_2

    .line 226
    .line 227
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 228
    :catchall_2
    :cond_2
    :goto_4
    move-object v2, v1

    .line 229
    move v9, v10

    .line 230
    goto :goto_5

    .line 231
    :catchall_3
    move-exception v0

    .line 232
    move-object v2, v1

    .line 233
    goto :goto_6

    .line 234
    :catch_3
    move-object v11, v2

    .line 235
    :catch_4
    move-object v1, v11

    .line 236
    :catch_5
    move-object v2, v1

    .line 237
    :goto_5
    :try_start_6
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 238
    .line 239
    .line 240
    move-result-object v8
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 241
    check-cast v2, Ladno;

    .line 242
    .line 243
    invoke-virtual {v2}, Ladno;->d()V

    .line 244
    .line 245
    .line 246
    goto :goto_7

    .line 247
    :catchall_4
    move-exception v0

    .line 248
    goto :goto_6

    .line 249
    :catchall_5
    move-exception v0

    .line 250
    move-object v11, v2

    .line 251
    move-object v2, v11

    .line 252
    :goto_6
    check-cast v2, Ladno;

    .line 253
    .line 254
    invoke-virtual {v2}, Ladno;->d()V

    .line 255
    .line 256
    .line 257
    throw v0

    .line 258
    :cond_3
    :goto_7
    return-object v8
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance p1, Liws;

    .line 2
    .line 3
    iget-object v0, p0, Liws;->f:Liwt;

    .line 4
    .line 5
    iget-object v1, p0, Liws;->g:Landroid/content/Context;

    .line 6
    .line 7
    iget-object p0, p0, Liws;->h:Ljava/util/Set;

    .line 8
    .line 9
    invoke-direct {p1, v0, v1, p0, p2}, Liws;-><init>(Liwt;Landroid/content/Context;Ljava/util/Set;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object p1
.end method
