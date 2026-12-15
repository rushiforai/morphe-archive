.class public final Llwg;
.super Llww;
.source "PG"


# instance fields
.field final synthetic a:Lyco;

.field final synthetic b:Llug;

.field final synthetic c:Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;


# direct methods
.method public constructor <init>(Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;Lyco;Llug;)V
    .locals 0

    .line 1
    iput-object p2, p0, Llwg;->a:Lyco;

    .line 2
    .line 3
    iput-object p3, p0, Llwg;->b:Llug;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Llwg;->c:Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;

    .line 9
    .line 10
    invoke-direct {p0}, Llww;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final b([B)V
    .locals 7

    .line 1
    :try_start_0
    iget-object v0, p0, Llwg;->c:Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;

    .line 2
    .line 3
    iget-object v1, v0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 14
    .line 15
    .line 16
    move-result v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 17
    if-eqz v0, :cond_9

    .line 18
    .line 19
    :cond_0
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sget-object v1, Lzrm;->a:Lzrm;

    .line 24
    .line 25
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lzrm;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 30
    .line 31
    :try_start_2
    iget-object v0, p1, Lzrm;->c:Lzqn;

    .line 32
    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    sget-object v0, Lzqn;->a:Lzqn;

    .line 36
    .line 37
    :cond_1
    iget-object v1, p0, Llwg;->c:Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;

    .line 38
    .line 39
    iget-object v2, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    const/4 v3, 0x1

    .line 46
    if-eqz v2, :cond_5

    .line 47
    .line 48
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-virtual {v2}, Laawz;->O()V

    .line 53
    .line 54
    .line 55
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 56
    .line 57
    check-cast v4, Lzqn;

    .line 58
    .line 59
    sget-object v5, Laayr;->a:Laayr;

    .line 60
    .line 61
    iput-object v5, v4, Lzqn;->c:Laaxu;

    .line 62
    .line 63
    iget-object v0, v0, Lzqn;->c:Laaxu;

    .line 64
    .line 65
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    if-eqz v4, :cond_4

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    check-cast v4, Lzrl;

    .line 80
    .line 81
    iget-object v5, v4, Lzrl;->d:Laavs;

    .line 82
    .line 83
    if-nez v5, :cond_2

    .line 84
    .line 85
    sget-object v5, Laavs;->a:Laavs;

    .line 86
    .line 87
    :cond_2
    invoke-virtual {v5}, Laavp;->j()[B

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    invoke-static {v5}, Lzqh;->b([B)Laavs;

    .line 92
    .line 93
    .line 94
    move-result-object v5

    .line 95
    if-nez v5, :cond_3

    .line 96
    .line 97
    invoke-virtual {v2}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast v5, Lzqn;

    .line 103
    .line 104
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v5}, Lzqn;->b()V

    .line 108
    .line 109
    .line 110
    iget-object v5, v5, Lzqn;->c:Laaxu;

    .line 111
    .line 112
    invoke-interface {v5, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_3
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    invoke-virtual {v4}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v6, Lzrl;

    .line 126
    .line 127
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    iput-object v5, v6, Lzrl;->d:Laavs;

    .line 131
    .line 132
    iget v5, v6, Lzrl;->b:I

    .line 133
    .line 134
    or-int/2addr v5, v3

    .line 135
    iput v5, v6, Lzrl;->b:I

    .line 136
    .line 137
    invoke-virtual {v2}, Laawz;->O()V

    .line 138
    .line 139
    .line 140
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 141
    .line 142
    check-cast v5, Lzqn;

    .line 143
    .line 144
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    check-cast v4, Lzrl;

    .line 149
    .line 150
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v5}, Lzqn;->b()V

    .line 154
    .line 155
    .line 156
    iget-object v5, v5, Lzqn;->c:Laaxu;

    .line 157
    .line 158
    invoke-interface {v5, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    :goto_1
    goto :goto_0

    .line 162
    :cond_4
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    check-cast v0, Lzqn;

    .line 167
    .line 168
    :cond_5
    sget-object v2, Lmag;->a:Lmag;

    .line 169
    .line 170
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    iget-boolean v4, p1, Lzrm;->b:Z

    .line 175
    .line 176
    if-eq v3, v4, :cond_6

    .line 177
    .line 178
    const/4 v4, 0x4

    .line 179
    goto :goto_2

    .line 180
    :cond_6
    const/4 v4, 0x3

    .line 181
    :goto_2
    invoke-virtual {v2}, Laawz;->O()V

    .line 182
    .line 183
    .line 184
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 185
    .line 186
    check-cast v5, Lmag;

    .line 187
    .line 188
    invoke-static {v4}, La;->ap(I)I

    .line 189
    .line 190
    .line 191
    move-result v4

    .line 192
    iput v4, v5, Lmag;->c:I

    .line 193
    .line 194
    invoke-virtual {v2}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v4, Lmag;

    .line 200
    .line 201
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    iput-object v0, v4, Lmag;->d:Lzqn;

    .line 205
    .line 206
    iget v0, v4, Lmag;->b:I

    .line 207
    .line 208
    or-int/2addr v0, v3

    .line 209
    iput v0, v4, Lmag;->b:I

    .line 210
    .line 211
    iget-object v0, p1, Lzrm;->d:Ljava/lang/String;

    .line 212
    .line 213
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-nez v0, :cond_7

    .line 218
    .line 219
    iget-object p1, p1, Lzrm;->d:Ljava/lang/String;

    .line 220
    .line 221
    invoke-virtual {v2}, Laawz;->O()V

    .line 222
    .line 223
    .line 224
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 225
    .line 226
    check-cast v0, Lmag;

    .line 227
    .line 228
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    iput-object p1, v0, Lmag;->e:Ljava/lang/String;

    .line 232
    .line 233
    :cond_7
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    check-cast p1, Lmag;

    .line 238
    .line 239
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 240
    .line 241
    monitor-enter v0
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 242
    :try_start_3
    iget-object v1, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 243
    .line 244
    if-eqz v1, :cond_8

    .line 245
    .line 246
    invoke-static {v1, p1}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b(Llzb;Lmag;)V

    .line 247
    .line 248
    .line 249
    goto :goto_3

    .line 250
    :cond_8
    iget-object p1, p0, Llwg;->b:Llug;

    .line 251
    .line 252
    sget-object v1, Lufj;->fW:Lufj;

    .line 253
    .line 254
    invoke-interface {p1, v1}, Llug;->e(Lufj;)V

    .line 255
    .line 256
    .line 257
    :goto_3
    monitor-exit v0

    .line 258
    :cond_9
    return-void

    .line 259
    :goto_4
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 260
    :try_start_4
    throw p1

    .line 261
    :catchall_0
    move-exception p1

    .line 262
    goto :goto_4

    .line 263
    :catch_0
    move-exception p1

    .line 264
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 265
    .line 266
    invoke-direct {v0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 267
    .line 268
    .line 269
    throw v0
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 270
    :catch_1
    move-exception p1

    .line 271
    iget-object p0, p0, Llwg;->c:Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;

    .line 272
    .line 273
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 274
    .line 275
    if-eqz p0, :cond_a

    .line 276
    .line 277
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 278
    .line 279
    .line 280
    :cond_a
    throw p1
.end method

.method public final c([BI)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-eqz p2, :cond_2

    .line 4
    .line 5
    if-eq p2, v1, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    if-eq p2, v2, :cond_2

    .line 9
    .line 10
    sget-object v0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 11
    .line 12
    const-string v1, "Training ended in unknown state."

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Luey;->e(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    goto :goto_2

    .line 18
    :cond_0
    if-eqz p1, :cond_1

    .line 19
    .line 20
    move v2, v1

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move v2, v0

    .line 23
    :goto_0
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 24
    .line 25
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    new-array v1, v1, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object v2, v1, v0

    .line 32
    .line 33
    const-string v0, "Training ended with error (hasRetryWindow=%s). "

    .line 34
    .line 35
    invoke-virtual {v3, v0, v1}, Luey;->i(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_2

    .line 39
    :cond_2
    if-eqz p1, :cond_3

    .line 40
    .line 41
    move v2, v1

    .line 42
    goto :goto_1

    .line 43
    :cond_3
    move v2, v0

    .line 44
    :goto_1
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 45
    .line 46
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    new-array v1, v1, [Ljava/lang/Object;

    .line 51
    .line 52
    aput-object v2, v1, v0

    .line 53
    .line 54
    const-string v0, "Training ended with success (hasRetryWindow=%s)."

    .line 55
    .line 56
    invoke-virtual {v3, v0, v1}, Luey;->g(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    :goto_2
    iget-object p0, p0, Llwg;->a:Lyco;

    .line 60
    .line 61
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    new-instance v0, Lwrl;

    .line 66
    .line 67
    invoke-direct {v0, p1, p2}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p0, v0}, Lyco;->n(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    return-void
.end method
