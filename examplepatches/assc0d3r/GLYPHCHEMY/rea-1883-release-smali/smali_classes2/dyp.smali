.class final Ldyp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldxl;
.implements Ldxk;


# instance fields
.field public final a:Ldxm;

.field public final b:Ldxk;

.field public volatile c:Ljava/lang/Object;

.field public volatile d:Ldxj;

.field private volatile e:I

.field private volatile f:Ldxi;

.field private volatile g:Limy;


# direct methods
.method public constructor <init>(Ldxm;Ldxk;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldyp;->a:Ldxm;

    .line 5
    .line 6
    iput-object p2, p0, Ldyp;->b:Ldxk;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Ldyp;->g:Limy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Limy;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Ldwk;->eo()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final b(Ldvx;Ljava/lang/Exception;Ldwk;I)V
    .locals 0

    .line 1
    iget-object p4, p0, Ldyp;->g:Limy;

    .line 2
    .line 3
    iget-object p4, p4, Limy;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {p4}, Ldwk;->g()I

    .line 6
    .line 7
    .line 8
    move-result p4

    .line 9
    iget-object p0, p0, Ldyp;->b:Ldxk;

    .line 10
    .line 11
    invoke-interface {p0, p1, p2, p3, p4}, Ldxk;->b(Ldvx;Ljava/lang/Exception;Ldwk;I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final c()Z
    .locals 10

    .line 1
    iget-object v0, p0, Ldyp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Ldyp;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object v2, p0, Ldyp;->c:Ljava/lang/Object;

    .line 11
    .line 12
    :try_start_0
    sget-wide v4, Lehf;->a:D

    .line 13
    .line 14
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    .line 16
    .line 17
    :try_start_1
    iget-object v4, p0, Ldyp;->a:Ldxm;

    .line 18
    .line 19
    iget-object v5, v4, Ldxm;->c:Lduh;

    .line 20
    .line 21
    invoke-virtual {v5}, Lduh;->a()Lduq;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    invoke-virtual {v5, v0}, Lduq;->a(Ljava/lang/Object;)Ldwm;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {v0}, Ldwm;->a()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    iget-object v6, v4, Ldxm;->c:Lduh;

    .line 34
    .line 35
    invoke-virtual {v6}, Lduh;->a()Lduq;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    iget-object v6, v6, Lduq;->e:Ldir;

    .line 40
    .line 41
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    invoke-virtual {v6, v7}, Ldir;->q(Ljava/lang/Class;)Ldvn;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    if-eqz v6, :cond_1

    .line 50
    .line 51
    new-instance v7, Limy;

    .line 52
    .line 53
    iget-object v8, v4, Ldxm;->k:Ldwb;

    .line 54
    .line 55
    invoke-direct {v7, v6, v5, v8}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    new-instance v5, Ldxj;

    .line 59
    .line 60
    iget-object v6, p0, Ldyp;->g:Limy;

    .line 61
    .line 62
    iget-object v6, v6, Limy;->c:Ljava/lang/Object;

    .line 63
    .line 64
    iget-object v8, v4, Ldxm;->e:Ldvx;

    .line 65
    .line 66
    invoke-direct {v5, v6, v8}, Ldxj;-><init>(Ldvx;Ldvx;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v4}, Ldxm;->c()Ldzh;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    invoke-interface {v6, v5, v7}, Ldzh;->b(Ldvx;Limy;)V

    .line 74
    .line 75
    .line 76
    invoke-interface {v6, v5}, Ldzh;->a(Ldvx;)Ljava/io/File;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    if-eqz v6, :cond_0

    .line 81
    .line 82
    iput-object v5, p0, Ldyp;->d:Ldxj;

    .line 83
    .line 84
    new-instance v0, Ldxi;

    .line 85
    .line 86
    iget-object v5, p0, Ldyp;->g:Limy;

    .line 87
    .line 88
    iget-object v5, v5, Limy;->c:Ljava/lang/Object;

    .line 89
    .line 90
    invoke-static {v5}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    invoke-direct {v0, v5, v4, p0}, Ldxi;-><init>(Ljava/util/List;Ldxm;Ldxk;)V

    .line 95
    .line 96
    .line 97
    iput-object v0, p0, Ldyp;->f:Ldxi;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 98
    .line 99
    :try_start_2
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 100
    .line 101
    iget-object v0, v0, Limy;->b:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-interface {v0}, Ldwk;->d()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 104
    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_0
    :try_start_3
    iget-object v4, p0, Ldyp;->b:Ldxk;

    .line 108
    .line 109
    iget-object v5, p0, Ldyp;->g:Limy;

    .line 110
    .line 111
    iget-object v5, v5, Limy;->c:Ljava/lang/Object;

    .line 112
    .line 113
    invoke-interface {v0}, Ldwm;->a()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 118
    .line 119
    iget-object v7, v0, Limy;->b:Ljava/lang/Object;

    .line 120
    .line 121
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 122
    .line 123
    iget-object v0, v0, Limy;->b:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-interface {v0}, Ldwk;->g()I

    .line 126
    .line 127
    .line 128
    move-result v8

    .line 129
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 130
    .line 131
    iget-object v9, v0, Limy;->c:Ljava/lang/Object;

    .line 132
    .line 133
    invoke-interface/range {v4 .. v9}, Ldxk;->d(Ldvx;Ljava/lang/Object;Ldwk;ILdvx;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 134
    .line 135
    .line 136
    return v3

    .line 137
    :catchall_0
    move-exception v0

    .line 138
    move v4, v3

    .line 139
    goto :goto_0

    .line 140
    :cond_1
    :try_start_4
    new-instance v0, Ldup;

    .line 141
    .line 142
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    invoke-direct {v0, v4}, Ldup;-><init>(Ljava/lang/Class;)V

    .line 147
    .line 148
    .line 149
    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 150
    :catchall_1
    move-exception v0

    .line 151
    move v4, v1

    .line 152
    :goto_0
    if-nez v4, :cond_2

    .line 153
    .line 154
    :try_start_5
    iget-object v4, p0, Ldyp;->g:Limy;

    .line 155
    .line 156
    iget-object v4, v4, Limy;->b:Ljava/lang/Object;

    .line 157
    .line 158
    invoke-interface {v4}, Ldwk;->d()V

    .line 159
    .line 160
    .line 161
    :cond_2
    throw v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 162
    :catch_0
    :cond_3
    :goto_1
    iget-object v0, p0, Ldyp;->f:Ldxi;

    .line 163
    .line 164
    if-eqz v0, :cond_4

    .line 165
    .line 166
    iget-object v0, p0, Ldyp;->f:Ldxi;

    .line 167
    .line 168
    invoke-virtual {v0}, Ldxi;->c()Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-nez v0, :cond_8

    .line 173
    .line 174
    :cond_4
    iput-object v2, p0, Ldyp;->f:Ldxi;

    .line 175
    .line 176
    iput-object v2, p0, Ldyp;->g:Limy;

    .line 177
    .line 178
    :goto_2
    if-nez v1, :cond_7

    .line 179
    .line 180
    iget v0, p0, Ldyp;->e:I

    .line 181
    .line 182
    iget-object v2, p0, Ldyp;->a:Ldxm;

    .line 183
    .line 184
    invoke-virtual {v2}, Ldxm;->e()Ljava/util/List;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 189
    .line 190
    .line 191
    move-result v4

    .line 192
    if-ge v0, v4, :cond_7

    .line 193
    .line 194
    invoke-virtual {v2}, Ldxm;->e()Ljava/util/List;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    iget v4, p0, Ldyp;->e:I

    .line 199
    .line 200
    add-int/lit8 v5, v4, 0x1

    .line 201
    .line 202
    iput v5, p0, Ldyp;->e:I

    .line 203
    .line 204
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Limy;

    .line 209
    .line 210
    iput-object v0, p0, Ldyp;->g:Limy;

    .line 211
    .line 212
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 213
    .line 214
    if-eqz v0, :cond_6

    .line 215
    .line 216
    iget-object v0, v2, Ldxm;->l:Ldxv;

    .line 217
    .line 218
    iget-object v4, p0, Ldyp;->g:Limy;

    .line 219
    .line 220
    iget-object v4, v4, Limy;->b:Ljava/lang/Object;

    .line 221
    .line 222
    invoke-interface {v4}, Ldwk;->g()I

    .line 223
    .line 224
    .line 225
    move-result v4

    .line 226
    invoke-virtual {v0, v4}, Ldxv;->c(I)Z

    .line 227
    .line 228
    .line 229
    move-result v0

    .line 230
    if-nez v0, :cond_5

    .line 231
    .line 232
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 233
    .line 234
    iget-object v0, v0, Limy;->b:Ljava/lang/Object;

    .line 235
    .line 236
    invoke-interface {v0}, Ldwk;->a()Ljava/lang/Class;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    invoke-virtual {v2, v0}, Ldxm;->g(Ljava/lang/Class;)Z

    .line 241
    .line 242
    .line 243
    move-result v0

    .line 244
    if-eqz v0, :cond_6

    .line 245
    .line 246
    :cond_5
    iget-object v0, p0, Ldyp;->g:Limy;

    .line 247
    .line 248
    iget-object v1, p0, Ldyp;->g:Limy;

    .line 249
    .line 250
    iget-object v1, v1, Limy;->b:Ljava/lang/Object;

    .line 251
    .line 252
    iget-object v2, v2, Ldxm;->o:Lduk;

    .line 253
    .line 254
    new-instance v4, Ldyo;

    .line 255
    .line 256
    invoke-direct {v4, p0, v0}, Ldyo;-><init>(Ldyp;Limy;)V

    .line 257
    .line 258
    .line 259
    invoke-interface {v1, v2, v4}, Ldwk;->f(Lduk;Ldwj;)V

    .line 260
    .line 261
    .line 262
    move v1, v3

    .line 263
    :cond_6
    goto :goto_2

    .line 264
    :cond_7
    move v3, v1

    .line 265
    :cond_8
    return v3
.end method

.method public final d(Ldvx;Ljava/lang/Object;Ldwk;ILdvx;)V
    .locals 0

    .line 1
    iget-object p4, p0, Ldyp;->g:Limy;

    .line 2
    .line 3
    iget-object p4, p4, Limy;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {p4}, Ldwk;->g()I

    .line 6
    .line 7
    .line 8
    move-result p4

    .line 9
    iget-object p0, p0, Ldyp;->b:Ldxk;

    .line 10
    .line 11
    move-object p5, p1

    .line 12
    invoke-interface/range {p0 .. p5}, Ldxk;->d(Ldvx;Ljava/lang/Object;Ldwk;ILdvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method final e(Limy;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldyp;->g:Limy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    if-ne p0, p1, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method
