.class public final Lucn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lactd;Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Lucn;->b:Ljava/lang/Object;

    .line 8
    .line 9
    iput-object p2, p0, Lucn;->a:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucn;->a:Ljava/lang/Object;

    iput-object p2, p0, Lucn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lysr;Landroid/content/Context;)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lucn;->b:Ljava/lang/Object;

    iput-object p2, p0, Lucn;->a:Ljava/lang/Object;

    return-void
.end method

.method public static final a(Ljava/io/File;JJ)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_1

    .line 7
    .line 8
    const-wide/16 v1, 0x0

    .line 9
    .line 10
    cmp-long p0, p1, v1

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    if-ltz p0, :cond_0

    .line 14
    .line 15
    cmp-long p0, p3, p1

    .line 16
    .line 17
    if-nez p0, :cond_1

    .line 18
    .line 19
    :cond_0
    move v0, v1

    .line 20
    :cond_1
    return v0
.end method

.method private static final d(IZLwrk;)Ladqh;
    .locals 6

    .line 1
    sget-object v0, Ladqh;->a:Ladqh;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {}, Landroid/os/Process;->getElapsedCpuTime()J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v3, Ladqh;

    .line 17
    .line 18
    iget v4, v3, Ladqh;->b:I

    .line 19
    .line 20
    const/4 v5, 0x1

    .line 21
    or-int/2addr v4, v5

    .line 22
    iput v4, v3, Ladqh;->b:I

    .line 23
    .line 24
    iput-wide v1, v3, Ladqh;->c:J

    .line 25
    .line 26
    invoke-virtual {v0}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v1, Ladqh;

    .line 32
    .line 33
    iget v2, v1, Ladqh;->b:I

    .line 34
    .line 35
    or-int/lit8 v2, v2, 0x2

    .line 36
    .line 37
    iput v2, v1, Ladqh;->b:I

    .line 38
    .line 39
    iput-boolean p1, v1, Ladqh;->d:Z

    .line 40
    .line 41
    invoke-static {}, Ljava/lang/Thread;->activeCount()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    invoke-virtual {v0}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v1, Ladqh;

    .line 51
    .line 52
    iget v2, v1, Ladqh;->b:I

    .line 53
    .line 54
    or-int/lit8 v2, v2, 0x4

    .line 55
    .line 56
    iput v2, v1, Ladqh;->b:I

    .line 57
    .line 58
    iput p1, v1, Ladqh;->e:I

    .line 59
    .line 60
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 61
    .line 62
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    new-array v2, v5, [Ljava/lang/Object;

    .line 67
    .line 68
    const/4 v3, 0x0

    .line 69
    aput-object v1, v2, v3

    .line 70
    .line 71
    const-string v1, "/proc/%d/oom_score_adj"

    .line 72
    .line 73
    invoke-static {p1, v1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :try_start_0
    new-instance v2, Ljava/io/RandomAccessFile;

    .line 82
    .line 83
    const-string v3, "r"

    .line 84
    .line 85
    invoke-direct {v2, p1, v3}, Ljava/io/RandomAccessFile;-><init>(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 86
    .line 87
    .line 88
    :try_start_1
    invoke-virtual {v2}, Ljava/io/RandomAccessFile;->readLine()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-static {p1}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    new-instance v3, Lrhm;

    .line 97
    .line 98
    const/16 v4, 0x12

    .line 99
    .line 100
    invoke-direct {v3, v4}, Lrhm;-><init>(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p1, v3}, Lwrk;->a(Lwqz;)Lwrk;

    .line 104
    .line 105
    .line 106
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 107
    :try_start_2
    invoke-virtual {v2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :catchall_0
    move-exception p1

    .line 112
    :try_start_3
    invoke-virtual {v2}, Ljava/io/RandomAccessFile;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :catchall_1
    move-exception v2

    .line 117
    :try_start_4
    invoke-virtual {p1, v2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 118
    .line 119
    .line 120
    :goto_0
    throw p1
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 121
    :catch_0
    :try_start_5
    sget-object p1, Lwpr;->a:Lwpr;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 122
    .line 123
    :goto_1
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    const/16 v2, 0x10

    .line 131
    .line 132
    if-eqz v1, :cond_0

    .line 133
    .line 134
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    check-cast p1, Ljava/lang/Integer;

    .line 139
    .line 140
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    invoke-virtual {v0}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v1, Ladqh;

    .line 150
    .line 151
    iget v3, v1, Ladqh;->b:I

    .line 152
    .line 153
    or-int/2addr v3, v2

    .line 154
    iput v3, v1, Ladqh;->b:I

    .line 155
    .line 156
    iput p1, v1, Ladqh;->g:I

    .line 157
    .line 158
    :cond_0
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 159
    .line 160
    .line 161
    move-result p1

    .line 162
    if-eqz p1, :cond_2

    .line 163
    .line 164
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    check-cast p1, Luvg;

    .line 169
    .line 170
    iget-boolean p2, p1, Luvg;->a:Z

    .line 171
    .line 172
    if-nez p2, :cond_1

    .line 173
    .line 174
    sget-object p0, Lwpr;->a:Lwpr;

    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_1
    invoke-virtual {p1}, Luvg;->a()Lwyx;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    new-instance p2, Luve;

    .line 182
    .line 183
    invoke-direct {p2, p0}, Luve;-><init>(I)V

    .line 184
    .line 185
    .line 186
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    invoke-static {p0, p2}, Lwcs;->ai(Ljava/util/Iterator;Lwrm;)Lwrk;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    new-instance p1, Lrhm;

    .line 195
    .line 196
    invoke-direct {p1, v2}, Lrhm;-><init>(I)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0, p1}, Lwrk;->a(Lwqz;)Lwrk;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    sget-object p1, Lwpr;->a:Lwpr;

    .line 204
    .line 205
    invoke-virtual {p0, p1}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    check-cast p0, Lwrk;

    .line 210
    .line 211
    :goto_2
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    if-eqz p1, :cond_2

    .line 216
    .line 217
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    check-cast p0, Landroid/content/ComponentName;

    .line 222
    .line 223
    invoke-virtual {p0}, Landroid/content/ComponentName;->flattenToString()Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    invoke-virtual {v0}, Laawz;->O()V

    .line 228
    .line 229
    .line 230
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 231
    .line 232
    check-cast p1, Ladqh;

    .line 233
    .line 234
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    iget p2, p1, Ladqh;->b:I

    .line 238
    .line 239
    or-int/lit8 p2, p2, 0x20

    .line 240
    .line 241
    iput p2, p1, Ladqh;->b:I

    .line 242
    .line 243
    iput-object p0, p1, Ladqh;->h:Ljava/lang/String;

    .line 244
    .line 245
    :cond_2
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Ladqh;

    .line 250
    .line 251
    return-object p0

    .line 252
    :catchall_2
    move-exception p0

    .line 253
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 254
    .line 255
    .line 256
    throw p0
.end method


# virtual methods
.method public final b()Ladqh;
    .locals 4

    .line 1
    iget-object v0, p0, Lucn;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    check-cast v0, Landroid/content/Context;

    .line 8
    .line 9
    const-string v2, "getAndroidProcessStats"

    .line 10
    .line 11
    invoke-static {v0, v2}, Luvf;->b(Landroid/content/Context;Ljava/lang/String;)Luvg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v2, Lpvb;

    .line 16
    .line 17
    const/16 v3, 0x13

    .line 18
    .line 19
    invoke-direct {v2, v0, v3}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lysr;

    .line 25
    .line 26
    invoke-virtual {p0, v2}, Lysr;->q(Lwsj;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-static {v0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-static {v1, p0, v0}, Lucn;->d(IZLwrk;)Ladqh;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method

.method public final c(ILwsj;)Ladqh;
    .locals 0

    .line 1
    iget-object p0, p0, Lucn;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lysr;

    .line 4
    .line 5
    invoke-virtual {p0, p2}, Lysr;->q(Lwsj;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-interface {p2}, Lwsj;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    check-cast p2, Luvg;

    .line 14
    .line 15
    invoke-static {p2}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    invoke-static {p1, p0, p2}, Lucn;->d(IZLwrk;)Ladqh;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method
