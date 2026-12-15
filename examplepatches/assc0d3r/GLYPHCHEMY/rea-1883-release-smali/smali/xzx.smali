.class abstract Lxzx;
.super Lycy;
.source "PG"

# interfaces
.implements Lycb;


# static fields
.field static final j:Ljava/lang/Object;

.field static final k:Lyca;

.field static final l:Z

.field public static final m:Lxzr;


# instance fields
.field volatile listenersField:Lxzn;

.field volatile valueField:Ljava/lang/Object;

.field volatile waitersField:Lxzw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxzx;->j:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v0, Lyca;

    .line 9
    .line 10
    const-class v1, Lxzq;

    .line 11
    .line 12
    invoke-direct {v0, v1}, Lyca;-><init>(Ljava/lang/Class;)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lxzx;->k:Lyca;

    .line 16
    .line 17
    :try_start_0
    const-string v0, "guava.concurrent.generate_cancellation_cause"

    .line 18
    .line 19
    const-string v1, "false"

    .line 20
    .line 21
    invoke-static {v0, v1}, Ljava/lang/System;->getProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Ljava/lang/Boolean;->parseBoolean(Ljava/lang/String;)Z

    .line 26
    .line 27
    .line 28
    move-result v0
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    goto :goto_0

    .line 30
    :catch_0
    const/4 v0, 0x0

    .line 31
    :goto_0
    sput-boolean v0, Lxzx;->l:Z

    .line 32
    .line 33
    const-string v0, "java.runtime.name"

    .line 34
    .line 35
    const-string v1, ""

    .line 36
    .line 37
    invoke-static {v0, v1}, Ljava/lang/System;->getProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    if-eqz v0, :cond_0

    .line 42
    .line 43
    const-string v1, "Android"

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_0

    .line 50
    .line 51
    new-instance v0, Lxzs;

    .line 52
    .line 53
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_0
    :try_start_1
    new-instance v0, Lxzv;

    .line 58
    .line 59
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Error; {:try_start_1 .. :try_end_1} :catch_1

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :catch_1
    new-instance v0, Lxzs;

    .line 64
    .line 65
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 66
    .line 67
    .line 68
    :goto_1
    sput-object v0, Lxzx;->m:Lxzr;

    .line 69
    .line 70
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lycy;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final a(Lxzw;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p1, Lxzw;->thread:Ljava/lang/Thread;

    .line 3
    .line 4
    :goto_0
    iget-object p1, p0, Lxzx;->waitersField:Lxzw;

    .line 5
    .line 6
    sget-object v1, Lxzw;->a:Lxzw;

    .line 7
    .line 8
    if-eq p1, v1, :cond_3

    .line 9
    .line 10
    move-object v1, v0

    .line 11
    :goto_1
    if-eqz p1, :cond_3

    .line 12
    .line 13
    iget-object v2, p1, Lxzw;->next:Lxzw;

    .line 14
    .line 15
    iget-object v3, p1, Lxzw;->thread:Ljava/lang/Thread;

    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    move-object v1, p1

    .line 20
    goto :goto_3

    .line 21
    :cond_0
    if-eqz v1, :cond_1

    .line 22
    .line 23
    iput-object v2, v1, Lxzw;->next:Lxzw;

    .line 24
    .line 25
    iget-object p1, v1, Lxzw;->thread:Ljava/lang/Thread;

    .line 26
    .line 27
    if-nez p1, :cond_2

    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_1
    invoke-direct {p0, p1, v2}, Lxzx;->c(Lxzw;Lxzw;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_2

    .line 35
    .line 36
    :goto_2
    goto :goto_0

    .line 37
    :cond_2
    :goto_3
    move-object p1, v2

    .line 38
    goto :goto_1

    .line 39
    :cond_3
    return-void
.end method

.method private final c(Lxzw;Lxzw;)Z
    .locals 1

    .line 1
    sget-object v0, Lxzx;->m:Lxzr;

    .line 2
    .line 3
    invoke-virtual {v0, p0, p1, p2}, Lxzr;->g(Lxzx;Lxzw;Lxzw;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method


# virtual methods
.method public final r()Ljava/lang/Object;
    .locals 6

    .line 1
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_7

    .line 6
    .line 7
    iget-object v0, p0, Lxzx;->valueField:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    const/4 v2, 0x1

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    move v3, v2

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v3, v1

    .line 16
    :goto_0
    sget v4, Lxzq;->i:I

    .line 17
    .line 18
    instance-of v4, v0, Lxzk;

    .line 19
    .line 20
    xor-int/2addr v4, v2

    .line 21
    and-int/2addr v3, v4

    .line 22
    if-eqz v3, :cond_1

    .line 23
    .line 24
    invoke-static {v0}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_4

    .line 29
    :cond_1
    iget-object v0, p0, Lxzx;->waitersField:Lxzw;

    .line 30
    .line 31
    sget-object v3, Lxzw;->a:Lxzw;

    .line 32
    .line 33
    if-eq v0, v3, :cond_6

    .line 34
    .line 35
    new-instance v3, Lxzw;

    .line 36
    .line 37
    invoke-direct {v3}, Lxzw;-><init>()V

    .line 38
    .line 39
    .line 40
    :goto_1
    sget-object v4, Lxzx;->m:Lxzr;

    .line 41
    .line 42
    invoke-virtual {v4, v3, v0}, Lxzr;->c(Lxzw;Lxzw;)V

    .line 43
    .line 44
    .line 45
    invoke-direct {p0, v0, v3}, Lxzx;->c(Lxzw;Lxzw;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_5

    .line 50
    .line 51
    :goto_2
    invoke-static {p0}, Ljava/util/concurrent/locks/LockSupport;->park(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-nez v0, :cond_4

    .line 59
    .line 60
    iget-object v0, p0, Lxzx;->valueField:Ljava/lang/Object;

    .line 61
    .line 62
    if-eqz v0, :cond_2

    .line 63
    .line 64
    move v4, v2

    .line 65
    goto :goto_3

    .line 66
    :cond_2
    move v4, v1

    .line 67
    :goto_3
    instance-of v5, v0, Lxzk;

    .line 68
    .line 69
    xor-int/2addr v5, v2

    .line 70
    and-int/2addr v4, v5

    .line 71
    if-eqz v4, :cond_3

    .line 72
    .line 73
    invoke-static {v0}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    goto :goto_4

    .line 78
    :cond_3
    goto :goto_2

    .line 79
    :cond_4
    invoke-direct {p0, v3}, Lxzx;->a(Lxzw;)V

    .line 80
    .line 81
    .line 82
    new-instance p0, Ljava/lang/InterruptedException;

    .line 83
    .line 84
    invoke-direct {p0}, Ljava/lang/InterruptedException;-><init>()V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :cond_5
    iget-object v0, p0, Lxzx;->waitersField:Lxzw;

    .line 89
    .line 90
    sget-object v4, Lxzw;->a:Lxzw;

    .line 91
    .line 92
    if-eq v0, v4, :cond_6

    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_6
    iget-object p0, p0, Lxzx;->valueField:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    invoke-static {p0}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_4
    return-object p0

    .line 106
    :cond_7
    new-instance p0, Ljava/lang/InterruptedException;

    .line 107
    .line 108
    invoke-direct {p0}, Ljava/lang/InterruptedException;-><init>()V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method public final s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v3, p3

    .line 6
    .line 7
    invoke-virtual {v3, v1, v2}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 8
    .line 9
    .line 10
    move-result-wide v4

    .line 11
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 12
    .line 13
    .line 14
    move-result v6

    .line 15
    if-nez v6, :cond_14

    .line 16
    .line 17
    iget-object v6, v0, Lxzx;->valueField:Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v8, 0x1

    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    move v9, v8

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v9, 0x0

    .line 25
    :goto_0
    sget v10, Lxzq;->i:I

    .line 26
    .line 27
    instance-of v10, v6, Lxzk;

    .line 28
    .line 29
    xor-int/2addr v10, v8

    .line 30
    and-int/2addr v9, v10

    .line 31
    if-eqz v9, :cond_1

    .line 32
    .line 33
    invoke-static {v6}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    return-object v0

    .line 38
    :cond_1
    const-wide/16 v9, 0x0

    .line 39
    .line 40
    cmp-long v6, v4, v9

    .line 41
    .line 42
    if-lez v6, :cond_2

    .line 43
    .line 44
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 45
    .line 46
    .line 47
    move-result-wide v11

    .line 48
    add-long/2addr v11, v4

    .line 49
    goto :goto_1

    .line 50
    :cond_2
    move-wide v11, v9

    .line 51
    :goto_1
    const-wide/16 v13, 0x3e8

    .line 52
    .line 53
    cmp-long v6, v4, v13

    .line 54
    .line 55
    if-ltz v6, :cond_9

    .line 56
    .line 57
    iget-object v6, v0, Lxzx;->waitersField:Lxzw;

    .line 58
    .line 59
    sget-object v15, Lxzw;->a:Lxzw;

    .line 60
    .line 61
    if-eq v6, v15, :cond_8

    .line 62
    .line 63
    new-instance v15, Lxzw;

    .line 64
    .line 65
    invoke-direct {v15}, Lxzw;-><init>()V

    .line 66
    .line 67
    .line 68
    :goto_2
    sget-object v7, Lxzx;->m:Lxzr;

    .line 69
    .line 70
    invoke-virtual {v7, v15, v6}, Lxzr;->c(Lxzw;Lxzw;)V

    .line 71
    .line 72
    .line 73
    invoke-direct {v0, v6, v15}, Lxzx;->c(Lxzw;Lxzw;)Z

    .line 74
    .line 75
    .line 76
    move-result v6

    .line 77
    if-eqz v6, :cond_7

    .line 78
    .line 79
    :goto_3
    const-wide v6, 0x1dcd64ffffffffffL    # 3.98785104510193E-165

    .line 80
    .line 81
    .line 82
    .line 83
    .line 84
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 85
    .line 86
    .line 87
    move-result-wide v4

    .line 88
    invoke-static {v0, v4, v5}, Ljava/util/concurrent/locks/LockSupport;->parkNanos(Ljava/lang/Object;J)V

    .line 89
    .line 90
    .line 91
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-nez v4, :cond_6

    .line 96
    .line 97
    iget-object v4, v0, Lxzx;->valueField:Ljava/lang/Object;

    .line 98
    .line 99
    if-eqz v4, :cond_3

    .line 100
    .line 101
    move v5, v8

    .line 102
    goto :goto_4

    .line 103
    :cond_3
    const/4 v5, 0x0

    .line 104
    :goto_4
    instance-of v6, v4, Lxzk;

    .line 105
    .line 106
    xor-int/2addr v6, v8

    .line 107
    and-int/2addr v5, v6

    .line 108
    if-eqz v5, :cond_4

    .line 109
    .line 110
    invoke-static {v4}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    goto :goto_7

    .line 115
    :cond_4
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 116
    .line 117
    .line 118
    move-result-wide v4

    .line 119
    sub-long v4, v11, v4

    .line 120
    .line 121
    cmp-long v6, v4, v13

    .line 122
    .line 123
    if-gez v6, :cond_5

    .line 124
    .line 125
    invoke-direct {v0, v15}, Lxzx;->a(Lxzw;)V

    .line 126
    .line 127
    .line 128
    goto :goto_5

    .line 129
    :cond_5
    goto :goto_3

    .line 130
    :cond_6
    invoke-direct {v0, v15}, Lxzx;->a(Lxzw;)V

    .line 131
    .line 132
    .line 133
    new-instance v0, Ljava/lang/InterruptedException;

    .line 134
    .line 135
    invoke-direct {v0}, Ljava/lang/InterruptedException;-><init>()V

    .line 136
    .line 137
    .line 138
    throw v0

    .line 139
    :cond_7
    iget-object v6, v0, Lxzx;->waitersField:Lxzw;

    .line 140
    .line 141
    sget-object v7, Lxzw;->a:Lxzw;

    .line 142
    .line 143
    if-eq v6, v7, :cond_8

    .line 144
    .line 145
    goto :goto_2

    .line 146
    :cond_8
    iget-object v0, v0, Lxzx;->valueField:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-static {v0}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    goto :goto_7

    .line 157
    :cond_9
    :goto_5
    cmp-long v6, v4, v9

    .line 158
    .line 159
    if-lez v6, :cond_d

    .line 160
    .line 161
    iget-object v4, v0, Lxzx;->valueField:Ljava/lang/Object;

    .line 162
    .line 163
    if-eqz v4, :cond_a

    .line 164
    .line 165
    move v5, v8

    .line 166
    goto :goto_6

    .line 167
    :cond_a
    const/4 v5, 0x0

    .line 168
    :goto_6
    instance-of v6, v4, Lxzk;

    .line 169
    .line 170
    xor-int/2addr v6, v8

    .line 171
    and-int/2addr v5, v6

    .line 172
    if-eqz v5, :cond_b

    .line 173
    .line 174
    invoke-static {v4}, Lxzq;->h(Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    :goto_7
    return-object v0

    .line 179
    :cond_b
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 180
    .line 181
    .line 182
    move-result v4

    .line 183
    if-nez v4, :cond_c

    .line 184
    .line 185
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 186
    .line 187
    .line 188
    move-result-wide v4

    .line 189
    sub-long v4, v11, v4

    .line 190
    .line 191
    goto :goto_5

    .line 192
    :cond_c
    new-instance v0, Ljava/lang/InterruptedException;

    .line 193
    .line 194
    invoke-direct {v0}, Ljava/lang/InterruptedException;-><init>()V

    .line 195
    .line 196
    .line 197
    throw v0

    .line 198
    :cond_d
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    invoke-virtual {v3}, Ljava/util/concurrent/TimeUnit;->toString()Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v7

    .line 206
    sget-object v11, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 207
    .line 208
    invoke-virtual {v7, v11}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    invoke-virtual {v3}, Ljava/util/concurrent/TimeUnit;->toString()Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v11

    .line 216
    sget-object v12, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 217
    .line 218
    invoke-virtual {v11, v12}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v11

    .line 222
    new-instance v12, Ljava/lang/StringBuilder;

    .line 223
    .line 224
    const-string v15, "Waited "

    .line 225
    .line 226
    invoke-direct {v12, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v12, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 230
    .line 231
    .line 232
    const/16 v1, 0x20

    .line 233
    .line 234
    invoke-virtual {v12, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 235
    .line 236
    .line 237
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    add-long v11, v4, v13

    .line 245
    .line 246
    cmp-long v11, v11, v9

    .line 247
    .line 248
    if-gez v11, :cond_12

    .line 249
    .line 250
    const-string v11, " (plus "

    .line 251
    .line 252
    invoke-virtual {v2, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    neg-long v4, v4

    .line 257
    sget-object v11, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 258
    .line 259
    invoke-virtual {v3, v4, v5, v11}, Ljava/util/concurrent/TimeUnit;->convert(JLjava/util/concurrent/TimeUnit;)J

    .line 260
    .line 261
    .line 262
    move-result-wide v11

    .line 263
    invoke-virtual {v3, v11, v12}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 264
    .line 265
    .line 266
    move-result-wide v16

    .line 267
    sub-long v4, v4, v16

    .line 268
    .line 269
    cmp-long v3, v11, v9

    .line 270
    .line 271
    if-eqz v3, :cond_e

    .line 272
    .line 273
    cmp-long v9, v4, v13

    .line 274
    .line 275
    if-gtz v9, :cond_e

    .line 276
    .line 277
    const/4 v8, 0x0

    .line 278
    :cond_e
    if-lez v3, :cond_10

    .line 279
    .line 280
    new-instance v3, Ljava/lang/StringBuilder;

    .line 281
    .line 282
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 286
    .line 287
    .line 288
    invoke-virtual {v3, v11, v12}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 289
    .line 290
    .line 291
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 292
    .line 293
    .line 294
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    if-eqz v8, :cond_f

    .line 302
    .line 303
    const-string v2, ","

    .line 304
    .line 305
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v1

    .line 309
    :cond_f
    const-string v2, " "

    .line 310
    .line 311
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    :cond_10
    if-eqz v8, :cond_11

    .line 316
    .line 317
    new-instance v1, Ljava/lang/StringBuilder;

    .line 318
    .line 319
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 323
    .line 324
    .line 325
    invoke-virtual {v1, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 326
    .line 327
    .line 328
    const-string v2, " nanoseconds "

    .line 329
    .line 330
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 331
    .line 332
    .line 333
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    :cond_11
    const-string v1, "delay)"

    .line 338
    .line 339
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object v2

    .line 343
    :cond_12
    invoke-virtual {v0}, Lxzx;->isDone()Z

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    if-eqz v0, :cond_13

    .line 348
    .line 349
    const-string v0, " but future completed as timeout expired"

    .line 350
    .line 351
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    new-instance v1, Ljava/util/concurrent/TimeoutException;

    .line 356
    .line 357
    invoke-direct {v1, v0}, Ljava/util/concurrent/TimeoutException;-><init>(Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    throw v1

    .line 361
    :cond_13
    new-instance v0, Ljava/util/concurrent/TimeoutException;

    .line 362
    .line 363
    new-instance v1, Ljava/lang/StringBuilder;

    .line 364
    .line 365
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 369
    .line 370
    .line 371
    const-string v2, " for "

    .line 372
    .line 373
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 377
    .line 378
    .line 379
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    invoke-direct {v0, v1}, Ljava/util/concurrent/TimeoutException;-><init>(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    throw v0

    .line 387
    :cond_14
    new-instance v0, Ljava/lang/InterruptedException;

    .line 388
    .line 389
    invoke-direct {v0}, Ljava/lang/InterruptedException;-><init>()V

    .line 390
    .line 391
    .line 392
    throw v0
.end method
