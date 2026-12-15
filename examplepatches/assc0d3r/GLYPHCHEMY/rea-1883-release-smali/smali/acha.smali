.class final Lacha;
.super Lzwz;
.source "PG"


# static fields
.field public static final a:Ljava/util/logging/Logger;

.field public static final b:D


# instance fields
.field public final c:Lacce;

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Lacgr;

.field public final f:Labzq;

.field public g:Lacgu;

.field public h:Labyz;

.field public i:Lachb;

.field public final j:Ljava/util/concurrent/ScheduledExecutorService;

.field public k:Labzt;

.field private final l:Z

.field private final m:Z

.field private n:Z

.field private o:Z

.field private final p:Lacke;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-class v0, Lacha;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lacha;->a:Ljava/util/logging/Logger;

    .line 12
    .line 13
    const-string v0, "gzip"

    .line 14
    .line 15
    const-string v1, "US-ASCII"

    .line 16
    .line 17
    invoke-static {v1}, Ljava/nio/charset/Charset;->forName(Ljava/lang/String;)Ljava/nio/charset/Charset;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 22
    .line 23
    .line 24
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 25
    .line 26
    const-wide v0, 0x41cdcd6500000000L    # 1.0E9

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    sput-wide v0, Lacha;->b:D

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Lacce;Ljava/util/concurrent/Executor;Labyz;Lacke;Ljava/util/concurrent/ScheduledExecutorService;Lacgr;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    sget-object v0, Labzt;->b:Labzt;

    .line 6
    .line 7
    iput-object v0, p0, Lacha;->k:Labzt;

    .line 8
    .line 9
    sget-object v0, Labzj;->a:Labzj;

    .line 10
    .line 11
    iput-object p1, p0, Lacha;->c:Lacce;

    .line 12
    .line 13
    iget-object v0, p1, Lacce;->b:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 16
    .line 17
    .line 18
    sget v0, Lacso;->a:I

    .line 19
    .line 20
    sget-object v0, Lyav;->a:Lyav;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    const/4 v2, 0x1

    .line 24
    if-ne p2, v0, :cond_0

    .line 25
    .line 26
    new-instance p2, Lacnp;

    .line 27
    .line 28
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p2, p0, Lacha;->d:Ljava/util/concurrent/Executor;

    .line 32
    .line 33
    iput-boolean v2, p0, Lacha;->l:Z

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    new-instance v0, Lacnt;

    .line 37
    .line 38
    invoke-direct {v0, p2}, Lacnt;-><init>(Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Lacha;->d:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    iput-boolean v1, p0, Lacha;->l:Z

    .line 44
    .line 45
    :goto_0
    iput-object p6, p0, Lacha;->e:Lacgr;

    .line 46
    .line 47
    sget-object p2, Labzq;->b:Labzq;

    .line 48
    .line 49
    sget-object p2, Labzo;->a:Labzp;

    .line 50
    .line 51
    invoke-virtual {p2}, Labzp;->a()Labzq;

    .line 52
    .line 53
    .line 54
    move-result-object p2

    .line 55
    if-nez p2, :cond_1

    .line 56
    .line 57
    sget-object p2, Labzq;->b:Labzq;

    .line 58
    .line 59
    :cond_1
    iput-object p2, p0, Lacha;->f:Labzq;

    .line 60
    .line 61
    iget-object p1, p1, Lacce;->a:Laccd;

    .line 62
    .line 63
    sget-object p2, Laccd;->a:Laccd;

    .line 64
    .line 65
    if-eq p1, p2, :cond_2

    .line 66
    .line 67
    sget-object p2, Laccd;->c:Laccd;

    .line 68
    .line 69
    if-ne p1, p2, :cond_3

    .line 70
    .line 71
    :cond_2
    move v1, v2

    .line 72
    :cond_3
    iput-boolean v1, p0, Lacha;->m:Z

    .line 73
    .line 74
    iput-object p3, p0, Lacha;->h:Labyz;

    .line 75
    .line 76
    iput-object p4, p0, Lacha;->p:Lacke;

    .line 77
    .line 78
    iput-object p5, p0, Lacha;->j:Ljava/util/concurrent/ScheduledExecutorService;

    .line 79
    .line 80
    return-void
.end method

.method private final l(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iget-boolean v1, p0, Lacha;->n:Z

    .line 6
    .line 7
    if-nez v1, :cond_4

    .line 8
    .line 9
    iget-boolean v1, p0, Lacha;->o:Z

    .line 10
    .line 11
    if-nez v1, :cond_3

    .line 12
    .line 13
    :try_start_0
    instance-of v1, v0, Lacnk;

    .line 14
    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    check-cast v0, Lacnk;

    .line 18
    .line 19
    iget-object v1, v0, Lacnk;->r:Lacng;

    .line 20
    .line 21
    iget-boolean v2, v1, Lacng;->a:Z

    .line 22
    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    iget-object v1, v1, Lacng;->f:Lacni;

    .line 26
    .line 27
    iget-object v1, v1, Lacni;->a:Lachb;

    .line 28
    .line 29
    iget-object v0, v0, Lacnk;->f:Lacce;

    .line 30
    .line 31
    invoke-virtual {v0, p1}, Lacce;->a(Ljava/lang/Object;)Ljava/io/InputStream;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-interface {v1, p1}, Lachb;->n(Ljava/io/InputStream;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    new-instance v1, Lacmz;

    .line 40
    .line 41
    invoke-direct {v1, v0, p1}, Lacmz;-><init>(Lacnk;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v1}, Lacnk;->s(Lacnb;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget-object v1, p0, Lacha;->c:Lacce;

    .line 49
    .line 50
    invoke-virtual {v1, p1}, Lacce;->a(Ljava/lang/Object;)Ljava/io/InputStream;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-interface {v0, p1}, Lachb;->n(Ljava/io/InputStream;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 55
    .line 56
    .line 57
    :goto_0
    iget-boolean p1, p0, Lacha;->m:Z

    .line 58
    .line 59
    if-nez p1, :cond_2

    .line 60
    .line 61
    iget-object p0, p0, Lacha;->i:Lachb;

    .line 62
    .line 63
    invoke-interface {p0}, Lachb;->d()V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :catch_0
    move-exception p1

    .line 68
    iget-object p0, p0, Lacha;->i:Lachb;

    .line 69
    .line 70
    sget-object v0, Lacdg;->c:Lacdg;

    .line 71
    .line 72
    const-string v1, "Client sendMessage() failed with Error"

    .line 73
    .line 74
    invoke-virtual {v0, v1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-interface {p0, v0}, Lachb;->c(Lacdg;)V

    .line 79
    .line 80
    .line 81
    throw p1

    .line 82
    :catch_1
    move-exception p1

    .line 83
    iget-object p0, p0, Lacha;->i:Lachb;

    .line 84
    .line 85
    sget-object v0, Lacdg;->c:Lacdg;

    .line 86
    .line 87
    invoke-virtual {v0, p1}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    const-string v0, "Failed to stream message"

    .line 92
    .line 93
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    invoke-interface {p0, p1}, Lachb;->c(Lacdg;)V

    .line 98
    .line 99
    .line 100
    :cond_2
    :goto_1
    return-void

    .line 101
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 102
    .line 103
    const-string p1, "call was half-closed"

    .line 104
    .line 105
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 110
    .line 111
    const-string p1, "call was cancelled"

    .line 112
    .line 113
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0

    .line 117
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 118
    .line 119
    const-string p1, "Not started"

    .line 120
    .line 121
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw p0
.end method


# virtual methods
.method public final b(Lzwz;Lacca;)V
    .locals 12

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 4
    .line 5
    const-string v1, "Already started"

    .line 6
    .line 7
    if-nez v0, :cond_19

    .line 8
    .line 9
    iget-boolean v0, p0, Lacha;->n:Z

    .line 10
    .line 11
    const-string v1, "call was cancelled"

    .line 12
    .line 13
    if-nez v0, :cond_18

    .line 14
    .line 15
    const-string v0, "observer"

    .line 16
    .line 17
    if-eqz p1, :cond_17

    .line 18
    .line 19
    const-string v0, "headers"

    .line 20
    .line 21
    if-eqz p2, :cond_16

    .line 22
    .line 23
    iget-object v7, p0, Lacha;->f:Labzq;

    .line 24
    .line 25
    iget-object v0, p0, Lacha;->h:Labyz;

    .line 26
    .line 27
    sget-object v1, Laclc;->a:Labyy;

    .line 28
    .line 29
    invoke-virtual {v0, v1}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Laclc;

    .line 34
    .line 35
    if-eqz v0, :cond_7

    .line 36
    .line 37
    iget-object v2, v0, Laclc;->b:Ljava/lang/Long;

    .line 38
    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 42
    .line 43
    .line 44
    move-result-wide v2

    .line 45
    sget-object v4, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 46
    .line 47
    invoke-static {v2, v3, v4}, Labzr;->c(JLjava/util/concurrent/TimeUnit;)Labzr;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    iget-object v3, p0, Lacha;->h:Labyz;

    .line 52
    .line 53
    iget-object v3, v3, Labyz;->b:Labzr;

    .line 54
    .line 55
    if-eqz v3, :cond_0

    .line 56
    .line 57
    invoke-virtual {v2, v3}, Labzr;->a(Labzr;)I

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-gez v3, :cond_1

    .line 62
    .line 63
    :cond_0
    iget-object v3, p0, Lacha;->h:Labyz;

    .line 64
    .line 65
    invoke-virtual {v3, v2}, Labyz;->b(Labzr;)Labyz;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    iput-object v2, p0, Lacha;->h:Labyz;

    .line 70
    .line 71
    :cond_1
    iget-object v2, v0, Laclc;->c:Ljava/lang/Boolean;

    .line 72
    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    iget-object v3, p0, Lacha;->h:Labyz;

    .line 80
    .line 81
    if-eqz v2, :cond_2

    .line 82
    .line 83
    invoke-static {v3}, Labyz;->a(Labyz;)Labyx;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 88
    .line 89
    iput-object v3, v2, Labyx;->e:Ljava/lang/Boolean;

    .line 90
    .line 91
    new-instance v3, Labyz;

    .line 92
    .line 93
    invoke-direct {v3, v2}, Labyz;-><init>(Labyx;)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_2
    invoke-static {v3}, Labyz;->a(Labyz;)Labyx;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 102
    .line 103
    iput-object v3, v2, Labyx;->e:Ljava/lang/Boolean;

    .line 104
    .line 105
    new-instance v3, Labyz;

    .line 106
    .line 107
    invoke-direct {v3, v2}, Labyz;-><init>(Labyx;)V

    .line 108
    .line 109
    .line 110
    :goto_0
    iput-object v3, p0, Lacha;->h:Labyz;

    .line 111
    .line 112
    :cond_3
    iget-object v2, v0, Laclc;->d:Ljava/lang/Integer;

    .line 113
    .line 114
    if-eqz v2, :cond_5

    .line 115
    .line 116
    iget-object v3, p0, Lacha;->h:Labyz;

    .line 117
    .line 118
    iget-object v4, v3, Labyz;->e:Ljava/lang/Integer;

    .line 119
    .line 120
    if-eqz v4, :cond_4

    .line 121
    .line 122
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 127
    .line 128
    .line 129
    move-result v2

    .line 130
    invoke-static {v4, v2}, Ljava/lang/Math;->min(II)I

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    invoke-virtual {v3, v2}, Labyz;->c(I)Labyz;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    iput-object v2, p0, Lacha;->h:Labyz;

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_4
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    invoke-virtual {v3, v2}, Labyz;->c(I)Labyz;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    iput-object v2, p0, Lacha;->h:Labyz;

    .line 150
    .line 151
    :cond_5
    :goto_1
    iget-object v0, v0, Laclc;->e:Ljava/lang/Integer;

    .line 152
    .line 153
    if-eqz v0, :cond_7

    .line 154
    .line 155
    iget-object v2, p0, Lacha;->h:Labyz;

    .line 156
    .line 157
    iget-object v3, v2, Labyz;->f:Ljava/lang/Integer;

    .line 158
    .line 159
    if-eqz v3, :cond_6

    .line 160
    .line 161
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    invoke-static {v3, v0}, Ljava/lang/Math;->min(II)I

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    invoke-virtual {v2, v0}, Labyz;->d(I)Labyz;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    iput-object v0, p0, Lacha;->h:Labyz;

    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_6
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    invoke-virtual {v2, v0}, Labyz;->d(I)Labyz;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    iput-object v0, p0, Lacha;->h:Labyz;

    .line 189
    .line 190
    :cond_7
    :goto_2
    sget-object v8, Labzg;->a:Labzh;

    .line 191
    .line 192
    iget-object v0, p0, Lacha;->k:Labzt;

    .line 193
    .line 194
    sget-object v2, Lacjc;->f:Lacbv;

    .line 195
    .line 196
    invoke-virtual {p2, v2}, Lacca;->d(Lacbv;)V

    .line 197
    .line 198
    .line 199
    sget-object v2, Lacjc;->b:Lacbv;

    .line 200
    .line 201
    invoke-virtual {p2, v2}, Lacca;->d(Lacbv;)V

    .line 202
    .line 203
    .line 204
    sget-object v2, Lacjc;->c:Lacbv;

    .line 205
    .line 206
    invoke-virtual {p2, v2}, Lacca;->d(Lacbv;)V

    .line 207
    .line 208
    .line 209
    iget-object v0, v0, Labzt;->d:[B

    .line 210
    .line 211
    array-length v3, v0

    .line 212
    if-eqz v3, :cond_8

    .line 213
    .line 214
    invoke-virtual {p2, v2, v0}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    :cond_8
    sget-object v0, Lacjc;->d:Lacbv;

    .line 218
    .line 219
    invoke-virtual {p2, v0}, Lacca;->d(Lacbv;)V

    .line 220
    .line 221
    .line 222
    sget-object v0, Lacjc;->e:Lacbv;

    .line 223
    .line 224
    invoke-virtual {p2, v0}, Lacca;->d(Lacbv;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {p0}, Lacha;->k()Labzr;

    .line 228
    .line 229
    .line 230
    move-result-object v9

    .line 231
    const/4 v0, 0x1

    .line 232
    const/4 v2, 0x0

    .line 233
    const/4 v3, 0x0

    .line 234
    if-eqz v9, :cond_9

    .line 235
    .line 236
    invoke-virtual {v9, v2}, Labzr;->equals(Ljava/lang/Object;)Z

    .line 237
    .line 238
    .line 239
    move-result v4

    .line 240
    if-eqz v4, :cond_9

    .line 241
    .line 242
    move v4, v0

    .line 243
    goto :goto_3

    .line 244
    :cond_9
    move v4, v3

    .line 245
    :goto_3
    new-instance v5, Lacgu;

    .line 246
    .line 247
    invoke-direct {v5, p0, v9, v4}, Lacgu;-><init>(Lacha;Labzr;Z)V

    .line 248
    .line 249
    .line 250
    iput-object v5, p0, Lacha;->g:Lacgu;

    .line 251
    .line 252
    if-eqz v9, :cond_c

    .line 253
    .line 254
    iget-wide v5, v5, Lacgu;->c:J

    .line 255
    .line 256
    const-wide/16 v10, 0x0

    .line 257
    .line 258
    cmp-long v5, v5, v10

    .line 259
    .line 260
    if-gtz v5, :cond_c

    .line 261
    .line 262
    iget-object p2, p0, Lacha;->h:Labyz;

    .line 263
    .line 264
    invoke-static {p2, v3, v3, v3}, Lacjc;->k(Labyz;IZZ)[Labzf;

    .line 265
    .line 266
    .line 267
    move-result-object p2

    .line 268
    const-string v1, "Context"

    .line 269
    .line 270
    const-string v2, "CallOptions"

    .line 271
    .line 272
    if-eq v0, v4, :cond_a

    .line 273
    .line 274
    move-object v1, v2

    .line 275
    :cond_a
    iget-object v2, p0, Lacha;->h:Labyz;

    .line 276
    .line 277
    sget-object v4, Labzf;->f:Labyy;

    .line 278
    .line 279
    invoke-virtual {v2, v4}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v2

    .line 283
    check-cast v2, Ljava/lang/Long;

    .line 284
    .line 285
    const-string v4, "ClientCall started after %s deadline was exceeded %.9f seconds ago. Name resolution delay %.9f seconds."

    .line 286
    .line 287
    iget-object v5, p0, Lacha;->g:Lacgu;

    .line 288
    .line 289
    iget-wide v5, v5, Lacgu;->c:J

    .line 290
    .line 291
    long-to-double v5, v5

    .line 292
    sget-wide v10, Lacha;->b:D

    .line 293
    .line 294
    div-double/2addr v5, v10

    .line 295
    invoke-static {v5, v6}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 296
    .line 297
    .line 298
    move-result-object v5

    .line 299
    if-nez v2, :cond_b

    .line 300
    .line 301
    const-wide/16 v6, 0x0

    .line 302
    .line 303
    goto :goto_4

    .line 304
    :cond_b
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 305
    .line 306
    .line 307
    move-result-wide v6

    .line 308
    long-to-double v6, v6

    .line 309
    div-double/2addr v6, v10

    .line 310
    :goto_4
    invoke-static {v6, v7}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    const/4 v6, 0x3

    .line 315
    new-array v6, v6, [Ljava/lang/Object;

    .line 316
    .line 317
    aput-object v1, v6, v3

    .line 318
    .line 319
    aput-object v5, v6, v0

    .line 320
    .line 321
    const/4 v0, 0x2

    .line 322
    aput-object v2, v6, v0

    .line 323
    .line 324
    invoke-static {v4, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    new-instance v1, Lacil;

    .line 329
    .line 330
    sget-object v2, Lacdg;->e:Lacdg;

    .line 331
    .line 332
    invoke-virtual {v2, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    invoke-direct {v1, v0, p2}, Lacil;-><init>(Lacdg;[Labzf;)V

    .line 337
    .line 338
    .line 339
    iput-object v1, p0, Lacha;->i:Lachb;

    .line 340
    .line 341
    goto :goto_8

    .line 342
    :cond_c
    move-object v0, v1

    .line 343
    iget-object v1, p0, Lacha;->p:Lacke;

    .line 344
    .line 345
    move-object v4, v2

    .line 346
    iget-object v2, p0, Lacha;->c:Lacce;

    .line 347
    .line 348
    move-object v5, v4

    .line 349
    iget-object v4, p0, Lacha;->h:Labyz;

    .line 350
    .line 351
    iget-object v6, v1, Lacke;->b:Lacks;

    .line 352
    .line 353
    iget-boolean v10, v6, Lacks;->P:Z

    .line 354
    .line 355
    if-nez v10, :cond_d

    .line 356
    .line 357
    invoke-static {v4, v3, v3, v3}, Lacjc;->k(Labyz;IZZ)[Labzf;

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    invoke-virtual {v7}, Labzq;->a()Labzq;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    :try_start_0
    iget-object v3, v6, Lacks;->z:Lacia;

    .line 366
    .line 367
    invoke-virtual {v3, v2, p2, v4, v0}, Lacia;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 368
    .line 369
    .line 370
    move-result-object p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 371
    invoke-virtual {v7, v1}, Labzq;->c(Labzq;)V

    .line 372
    .line 373
    .line 374
    goto :goto_7

    .line 375
    :catchall_0
    move-exception v0

    .line 376
    move-object p0, v0

    .line 377
    invoke-virtual {v7, v1}, Labzq;->c(Labzq;)V

    .line 378
    .line 379
    .line 380
    throw p0

    .line 381
    :cond_d
    invoke-virtual {v4, v0}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    check-cast v0, Laclc;

    .line 386
    .line 387
    if-nez v0, :cond_e

    .line 388
    .line 389
    move-object v3, v5

    .line 390
    goto :goto_5

    .line 391
    :cond_e
    iget-object v3, v0, Laclc;->f:Lacnl;

    .line 392
    .line 393
    :goto_5
    if-nez v0, :cond_f

    .line 394
    .line 395
    move-object v6, v5

    .line 396
    goto :goto_6

    .line 397
    :cond_f
    iget-object v0, v0, Laclc;->g:Lacjd;

    .line 398
    .line 399
    move-object v6, v0

    .line 400
    :goto_6
    new-instance v0, Lacnk;

    .line 401
    .line 402
    move-object v5, v3

    .line 403
    move-object v3, p2

    .line 404
    invoke-direct/range {v0 .. v7}, Lacnk;-><init>(Lacke;Lacce;Lacca;Labyz;Lacnl;Lacjd;Labzq;)V

    .line 405
    .line 406
    .line 407
    move-object p2, v0

    .line 408
    :goto_7
    iput-object p2, p0, Lacha;->i:Lachb;

    .line 409
    .line 410
    :goto_8
    iget-boolean p2, p0, Lacha;->l:Z

    .line 411
    .line 412
    if-eqz p2, :cond_10

    .line 413
    .line 414
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 415
    .line 416
    invoke-interface {p2}, Lachb;->f()V

    .line 417
    .line 418
    .line 419
    :cond_10
    iget-object p2, p0, Lacha;->h:Labyz;

    .line 420
    .line 421
    iget-object p2, p2, Labyz;->e:Ljava/lang/Integer;

    .line 422
    .line 423
    if-eqz p2, :cond_11

    .line 424
    .line 425
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 426
    .line 427
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 428
    .line 429
    .line 430
    move-result p2

    .line 431
    invoke-interface {v0, p2}, Lachb;->k(I)V

    .line 432
    .line 433
    .line 434
    :cond_11
    iget-object p2, p0, Lacha;->h:Labyz;

    .line 435
    .line 436
    iget-object p2, p2, Labyz;->f:Ljava/lang/Integer;

    .line 437
    .line 438
    if-eqz p2, :cond_12

    .line 439
    .line 440
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 441
    .line 442
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 443
    .line 444
    .line 445
    move-result p2

    .line 446
    invoke-interface {v0, p2}, Lachb;->l(I)V

    .line 447
    .line 448
    .line 449
    :cond_12
    if-eqz v9, :cond_13

    .line 450
    .line 451
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 452
    .line 453
    invoke-interface {p2, v9}, Lachb;->i(Labzr;)V

    .line 454
    .line 455
    .line 456
    :cond_13
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 457
    .line 458
    invoke-interface {p2, v8}, Lachb;->h(Labzi;)V

    .line 459
    .line 460
    .line 461
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 462
    .line 463
    iget-object v0, p0, Lacha;->k:Labzt;

    .line 464
    .line 465
    invoke-interface {p2, v0}, Lachb;->j(Labzt;)V

    .line 466
    .line 467
    .line 468
    iget-object p2, p0, Lacha;->e:Lacgr;

    .line 469
    .line 470
    invoke-virtual {p2}, Lacgr;->b()V

    .line 471
    .line 472
    .line 473
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 474
    .line 475
    new-instance v0, Lacgz;

    .line 476
    .line 477
    invoke-direct {v0, p0, p1}, Lacgz;-><init>(Lacha;Lzwz;)V

    .line 478
    .line 479
    .line 480
    invoke-interface {p2, v0}, Lachb;->m(Lachd;)V

    .line 481
    .line 482
    .line 483
    iget-object p0, p0, Lacha;->g:Lacgu;

    .line 484
    .line 485
    iget-boolean p1, p0, Lacgu;->e:Z

    .line 486
    .line 487
    if-nez p1, :cond_15

    .line 488
    .line 489
    iget-boolean p1, p0, Lacgu;->b:Z

    .line 490
    .line 491
    if-eqz p1, :cond_14

    .line 492
    .line 493
    iget-boolean p1, p0, Lacgu;->a:Z

    .line 494
    .line 495
    if-nez p1, :cond_14

    .line 496
    .line 497
    iget-object p1, p0, Lacgu;->f:Lacha;

    .line 498
    .line 499
    iget-object p1, p1, Lacha;->j:Ljava/util/concurrent/ScheduledExecutorService;

    .line 500
    .line 501
    if-eqz p1, :cond_14

    .line 502
    .line 503
    new-instance p2, Lacjy;

    .line 504
    .line 505
    invoke-direct {p2, p0}, Lacjy;-><init>(Ljava/lang/Runnable;)V

    .line 506
    .line 507
    .line 508
    iget-wide v0, p0, Lacgu;->c:J

    .line 509
    .line 510
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 511
    .line 512
    invoke-interface {p1, p2, v0, v1, v2}, Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;

    .line 513
    .line 514
    .line 515
    move-result-object p1

    .line 516
    iput-object p1, p0, Lacgu;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 517
    .line 518
    :cond_14
    iget-object p1, p0, Lacgu;->f:Lacha;

    .line 519
    .line 520
    iget-boolean p1, p0, Lacgu;->e:Z

    .line 521
    .line 522
    if-eqz p1, :cond_15

    .line 523
    .line 524
    invoke-virtual {p0}, Lacgu;->b()V

    .line 525
    .line 526
    .line 527
    :cond_15
    return-void

    .line 528
    :cond_16
    new-instance p0, Ljava/lang/NullPointerException;

    .line 529
    .line 530
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 531
    .line 532
    .line 533
    throw p0

    .line 534
    :cond_17
    new-instance p0, Ljava/lang/NullPointerException;

    .line 535
    .line 536
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    throw p0

    .line 540
    :cond_18
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 541
    .line 542
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 543
    .line 544
    .line 545
    throw p0

    .line 546
    :cond_19
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 547
    .line 548
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 549
    .line 550
    .line 551
    throw p0
.end method

.method public final d(Ljava/lang/String;Ljava/lang/Throwable;)V
    .locals 6

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    new-instance v5, Ljava/util/concurrent/CancellationException;

    .line 8
    .line 9
    const-string p2, "Cancelled without a message or cause"

    .line 10
    .line 11
    invoke-direct {v5, p2}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    sget-object v0, Lacha;->a:Ljava/util/logging/Logger;

    .line 15
    .line 16
    sget-object v1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 17
    .line 18
    const-string v2, "io.grpc.internal.ClientCallImpl"

    .line 19
    .line 20
    const-string v3, "cancelInternal"

    .line 21
    .line 22
    const-string v4, "Cancelling without a message or cause is suboptimal"

    .line 23
    .line 24
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    move-object p2, v5

    .line 28
    :cond_0
    iget-boolean v0, p0, Lacha;->n:Z

    .line 29
    .line 30
    if-nez v0, :cond_4

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    iput-boolean v0, p0, Lacha;->n:Z

    .line 34
    .line 35
    :try_start_0
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 36
    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    sget-object v0, Lacdg;->c:Lacdg;

    .line 40
    .line 41
    if-eqz p1, :cond_1

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    const-string p1, "Call cancelled without message"

    .line 49
    .line 50
    invoke-virtual {v0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    :goto_0
    if-eqz p2, :cond_2

    .line 55
    .line 56
    invoke-virtual {p1, p2}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    :cond_2
    iget-object p2, p0, Lacha;->i:Lachb;

    .line 61
    .line 62
    invoke-interface {p2, p1}, Lachb;->c(Lacdg;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 63
    .line 64
    .line 65
    :cond_3
    iget-object p0, p0, Lacha;->g:Lacgu;

    .line 66
    .line 67
    if-eqz p0, :cond_4

    .line 68
    .line 69
    invoke-virtual {p0}, Lacgu;->b()V

    .line 70
    .line 71
    .line 72
    :cond_4
    return-void

    .line 73
    :catchall_0
    move-exception v0

    .line 74
    move-object p1, v0

    .line 75
    iget-object p0, p0, Lacha;->g:Lacgu;

    .line 76
    .line 77
    if-eqz p0, :cond_5

    .line 78
    .line 79
    invoke-virtual {p0}, Lacgu;->b()V

    .line 80
    .line 81
    .line 82
    :cond_5
    throw p1
.end method

.method public final e()V
    .locals 3

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lacha;->i:Lachb;

    .line 4
    .line 5
    const-string v1, "Not started"

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-boolean v1, p0, Lacha;->n:Z

    .line 10
    .line 11
    const-string v2, "call was cancelled"

    .line 12
    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    iget-boolean v1, p0, Lacha;->o:Z

    .line 16
    .line 17
    const-string v2, "call already half-closed"

    .line 18
    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    iput-boolean v1, p0, Lacha;->o:Z

    .line 23
    .line 24
    invoke-interface {v0}, Lachb;->e()V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 29
    .line 30
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw p0

    .line 34
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 35
    .line 36
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0
.end method

.method public final f(I)V
    .locals 1

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    iget-object p0, p0, Lacha;->i:Lachb;

    .line 4
    .line 5
    const-string v0, "Not started"

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    const-string v0, "Number requested must be non-negative"

    .line 10
    .line 11
    if-ltz p1, :cond_0

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lachb;->g(I)V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 18
    .line 19
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 24
    .line 25
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public final g(Ljava/lang/Object;)V
    .locals 1

    .line 1
    sget v0, Lacso;->a:I

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lacha;->l(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k()Labzr;
    .locals 0

    .line 1
    iget-object p0, p0, Lacha;->h:Labyz;

    .line 2
    .line 3
    iget-object p0, p0, Labyz;->b:Labzr;

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    :cond_0
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "method"

    .line 6
    .line 7
    iget-object p0, p0, Lacha;->c:Lacce;

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final y()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lacha;->o:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lacha;->i:Lachb;

    .line 8
    .line 9
    invoke-interface {p0}, Lachb;->o()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    :goto_0
    return p0
.end method
