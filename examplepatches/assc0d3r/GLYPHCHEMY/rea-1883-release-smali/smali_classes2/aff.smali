.class public final Laff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laei;


# static fields
.field private static final f:J

.field private static final g:J

.field private static final h:J


# instance fields
.field private final A:Lmbk;

.field public final a:Ladci;

.field public final b:Ljava/lang/Object;

.field public c:Laek;

.field public final d:Ljava/util/concurrent/CountDownLatch;

.field public e:I

.field private final i:Laez;

.field private final j:Lzw;

.field private final k:Lzd;

.field private final l:Labl;

.field private final m:I

.field private final n:Ladbg;

.field private final o:Ljava/util/Map;

.field private final p:Ljava/util/Map;

.field private q:Lagx;

.field private r:Lafa;

.field private s:Ljava/util/Map;

.field private t:Ljava/util/Map;

.field private final u:Ljava/util/concurrent/CountDownLatch;

.field private v:Z

.field private w:Ljava/util/Map;

.field private final x:Ljava/util/Map;

.field private final y:Lahy;

.field private final z:Lzpm;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    sget-object v0, Ladbc;->d:Ladbc;

    .line 4
    .line 5
    const/4 v1, 0x3

    .line 6
    invoke-static {v1, v0}, Lacyo;->M(ILadbc;)J

    .line 7
    .line 8
    .line 9
    move-result-wide v2

    .line 10
    sput-wide v2, Laff;->f:J

    .line 11
    .line 12
    const/4 v0, 0x2

    .line 13
    sget-object v2, Ladbc;->d:Ladbc;

    .line 14
    .line 15
    invoke-static {v0, v2}, Lacyo;->M(ILadbc;)J

    .line 16
    .line 17
    .line 18
    move-result-wide v2

    .line 19
    sput-wide v2, Laff;->g:J

    .line 20
    .line 21
    sget-object v0, Ladbc;->d:Ladbc;

    .line 22
    .line 23
    invoke-static {v1, v0}, Lacyo;->M(ILadbc;)J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    sput-wide v0, Laff;->h:J

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lahy;Laez;Lmbk;Lzw;Lagq;Lzd;Labl;Ljz;Lzpm;Ladci;)V
    .locals 1

    .line 1
    const-string v0, "captureSessionFactory"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "cameraSurfaceManager"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "timeSource"

    .line 12
    .line 13
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string p5, "strictMode"

    .line 17
    .line 18
    invoke-static {p8, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p5, "threads"

    .line 22
    .line 23
    invoke-static {p9, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string p5, "scope"

    .line 27
    .line 28
    invoke-static {p10, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Laff;->y:Lahy;

    .line 35
    .line 36
    iput-object p2, p0, Laff;->i:Laez;

    .line 37
    .line 38
    iput-object p3, p0, Laff;->A:Lmbk;

    .line 39
    .line 40
    iput-object p4, p0, Laff;->j:Lzw;

    .line 41
    .line 42
    iput-object p6, p0, Laff;->k:Lzd;

    .line 43
    .line 44
    iput-object p7, p0, Laff;->l:Labl;

    .line 45
    .line 46
    iput-object p9, p0, Laff;->z:Lzpm;

    .line 47
    .line 48
    iput-object p10, p0, Laff;->a:Ladci;

    .line 49
    .line 50
    sget-object p1, Lafg;->a:Ladbe;

    .line 51
    .line 52
    invoke-virtual {p1}, Ladbe;->c()I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    iput p1, p0, Laff;->m:I

    .line 57
    .line 58
    new-instance p1, Ljava/lang/Object;

    .line 59
    .line 60
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 61
    .line 62
    .line 63
    iput-object p1, p0, Laff;->b:Ljava/lang/Object;

    .line 64
    .line 65
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 66
    .line 67
    sget-object p2, Ladbh;->a:Ladbh;

    .line 68
    .line 69
    new-instance p3, Ladbg;

    .line 70
    .line 71
    invoke-direct {p3, p1, p2}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 72
    .line 73
    .line 74
    iput-object p3, p0, Laff;->n:Ladbg;

    .line 75
    .line 76
    new-instance p1, Ljava/util/HashMap;

    .line 77
    .line 78
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    iput-object p1, p0, Laff;->o:Ljava/util/Map;

    .line 86
    .line 87
    new-instance p1, Ljava/util/HashMap;

    .line 88
    .line 89
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 90
    .line 91
    .line 92
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    iput-object p1, p0, Laff;->p:Ljava/util/Map;

    .line 97
    .line 98
    const/4 p1, 0x1

    .line 99
    iput p1, p0, Laff;->e:I

    .line 100
    .line 101
    new-instance p2, Ljava/util/concurrent/CountDownLatch;

    .line 102
    .line 103
    invoke-direct {p2, p1}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 104
    .line 105
    .line 106
    iput-object p2, p0, Laff;->u:Ljava/util/concurrent/CountDownLatch;

    .line 107
    .line 108
    new-instance p2, Ljava/util/concurrent/CountDownLatch;

    .line 109
    .line 110
    invoke-direct {p2, p1}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 111
    .line 112
    .line 113
    iput-object p2, p0, Laff;->d:Ljava/util/concurrent/CountDownLatch;

    .line 114
    .line 115
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 116
    .line 117
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 118
    .line 119
    .line 120
    iput-object p1, p0, Laff;->x:Ljava/util/Map;

    .line 121
    .line 122
    return-void
.end method

.method public static synthetic o(Laff;)V
    .locals 2

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    sget-object v1, Ladbc;->c:Ladbc;

    .line 5
    .line 6
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    invoke-virtual {p0, v0, v1}, Laff;->m(J)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final p(Laej;)V
    .locals 12

    .line 1
    const-string v0, "Configured "

    .line 2
    .line 3
    iget-object v1, p0, Laff;->b:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget-object v2, p0, Laff;->r:Lafa;

    .line 7
    .line 8
    if-nez v2, :cond_0

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object v2, p0, Laff;->A:Lmbk;

    .line 13
    .line 14
    iget-object v6, p0, Laff;->o:Ljava/util/Map;

    .line 15
    .line 16
    const-string v3, "activeStreamSurfaceMap"

    .line 17
    .line 18
    invoke-static {v6, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object v7, p0, Laff;->p:Ljava/util/Map;

    .line 22
    .line 23
    const-string v3, "activeOutputSurfaceMap"

    .line 24
    .line 25
    invoke-static {v7, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    const-string v3, "streamToSurfaceMap"

    .line 29
    .line 30
    invoke-static {v6, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string v3, "outputToSurfaceMap"

    .line 34
    .line 35
    invoke-static {v7, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    new-instance v3, Lade;

    .line 39
    .line 40
    iget-object v4, v2, Lmbk;->e:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object v5, v2, Lmbk;->c:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v8, v2, Lmbk;->a:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object v9, v2, Lmbk;->b:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object v2, v2, Lmbk;->d:Ljava/lang/Object;

    .line 49
    .line 50
    move-object v10, v2

    .line 51
    check-cast v10, Laef;

    .line 52
    .line 53
    iget-object v10, v10, Laef;->d:Ljz;

    .line 54
    .line 55
    sget-object v10, Lzk;->a:Lzj;

    .line 56
    .line 57
    check-cast v2, Laef;

    .line 58
    .line 59
    iget-object v2, v2, Laef;->c:Lzpm;

    .line 60
    .line 61
    check-cast v5, Lzb;

    .line 62
    .line 63
    iget-object v5, v5, Lzb;->a:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {v2, v5}, Lzpm;->f(Ljava/lang/String;)Lzk;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-virtual {v10, v2}, Lzj;->d(Lzk;)Z

    .line 70
    .line 71
    .line 72
    move-result v10

    .line 73
    check-cast v9, Ljz;

    .line 74
    .line 75
    move-object v5, v4

    .line 76
    check-cast v5, Lzpm;

    .line 77
    .line 78
    move-object v4, p1

    .line 79
    invoke-direct/range {v3 .. v10}, Lade;-><init>(Laej;Lzpm;Ljava/util/Map;Ljava/util/Map;Labl;Ljz;Z)V

    .line 80
    .line 81
    .line 82
    new-instance v2, Lafa;

    .line 83
    .line 84
    new-instance p1, Lahz;

    .line 85
    .line 86
    invoke-direct {p1, v3}, Lahz;-><init>(Lzy;)V

    .line 87
    .line 88
    .line 89
    invoke-direct {v2, v4, p1, v3}, Lafa;-><init>(Laej;Lahz;Lade;)V

    .line 90
    .line 91
    .line 92
    iput-object v2, p0, Laff;->r:Lafa;

    .line 93
    .line 94
    :cond_0
    if-eqz v2, :cond_1

    .line 95
    .line 96
    iget p1, p0, Laff;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    .line 98
    const/4 v3, 0x4

    .line 99
    const/4 v4, 0x3

    .line 100
    const/4 v5, 0x1

    .line 101
    const/4 v6, 0x0

    .line 102
    if-eq p1, v4, :cond_2

    .line 103
    .line 104
    if-eq p1, v3, :cond_4

    .line 105
    .line 106
    :cond_1
    monitor-exit v1

    .line 107
    return-void

    .line 108
    :cond_2
    :try_start_1
    const-string p1, "CXCP"

    .line 109
    .line 110
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 111
    .line 112
    .line 113
    move-result-wide v7

    .line 114
    iget-object v9, p0, Laff;->q:Lagx;

    .line 115
    .line 116
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    iget-wide v9, v9, Lagx;->a:J

    .line 120
    .line 121
    sget v11, Ladba;->b:I

    .line 122
    .line 123
    sub-long/2addr v7, v9

    .line 124
    sget-object v9, Ladbc;->a:Ladbc;

    .line 125
    .line 126
    invoke-static {v7, v8, v9}, Lacyo;->N(JLadbc;)J

    .line 127
    .line 128
    .line 129
    move-result-wide v7

    .line 130
    const-string v9, "%."

    .line 131
    .line 132
    const-string v10, "f ms"

    .line 133
    .line 134
    invoke-static {v4, v9, v10}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    sget-object v9, Ladbc;->c:Ladbc;

    .line 139
    .line 140
    invoke-static {v7, v8, v9}, Ladba;->a(JLadbc;)D

    .line 141
    .line 142
    .line 143
    move-result-wide v7

    .line 144
    invoke-static {v7, v8}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 145
    .line 146
    .line 147
    move-result-object v7

    .line 148
    new-array v8, v5, [Ljava/lang/Object;

    .line 149
    .line 150
    aput-object v7, v8, v6

    .line 151
    .line 152
    invoke-static {v8, v5}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v7

    .line 156
    const/4 v8, 0x0

    .line 157
    invoke-static {v8, v4, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    const-string v7, "format(...)"

    .line 162
    .line 163
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    new-instance v7, Ljava/lang/StringBuilder;

    .line 167
    .line 168
    invoke-direct {v7, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    const-string v0, " in "

    .line 175
    .line 176
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 177
    .line 178
    .line 179
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-static {p1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 187
    .line 188
    .line 189
    iget-object p1, p0, Laff;->y:Lahy;

    .line 190
    .line 191
    iget-object v0, v2, Lafa;->b:Lahz;

    .line 192
    .line 193
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    iget-object v2, p1, Lahy;->d:Ladjd;

    .line 197
    .line 198
    sget-object v4, Laag;->a:Laag;

    .line 199
    .line 200
    invoke-virtual {v2, v4}, Ladjd;->e(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    iget-object v2, p1, Lahy;->b:Lahw;

    .line 204
    .line 205
    invoke-virtual {v2, v0}, Lahw;->j(Lahz;)V

    .line 206
    .line 207
    .line 208
    iget-object p1, p1, Lahy;->c:Ljava/util/List;

    .line 209
    .line 210
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    if-eqz v0, :cond_3

    .line 219
    .line 220
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    check-cast v0, Lbfo;

    .line 225
    .line 226
    invoke-virtual {v0}, Lbfo;->c()Lahd;

    .line 227
    .line 228
    .line 229
    move-result-object v2

    .line 230
    iget-object v0, v0, Lbfo;->c:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast v0, Lpn;

    .line 233
    .line 234
    invoke-virtual {v0, v2, v4}, Lpn;->b(Lahd;Laak;)V

    .line 235
    .line 236
    .line 237
    goto :goto_0

    .line 238
    :cond_3
    iput v3, p0, Laff;->e:I

    .line 239
    .line 240
    :cond_4
    iget-object p1, p0, Laff;->s:Ljava/util/Map;

    .line 241
    .line 242
    if-eqz p1, :cond_5

    .line 243
    .line 244
    iget-object p1, p0, Laff;->t:Ljava/util/Map;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 245
    .line 246
    if-nez p1, :cond_6

    .line 247
    .line 248
    :cond_5
    move v5, v6

    .line 249
    :cond_6
    monitor-exit v1

    .line 250
    if-eqz v5, :cond_7

    .line 251
    .line 252
    invoke-virtual {p0}, Laff;->l()V

    .line 253
    .line 254
    .line 255
    :cond_7
    return-void

    .line 256
    :catchall_0
    move-exception v0

    .line 257
    move-object p0, v0

    .line 258
    monitor-exit v1

    .line 259
    throw p0
.end method


# virtual methods
.method public final a(Laej;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final b(Laej;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final c(Laej;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    const-string p1, "#onClosed"

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Laff;->n()V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Laff;->d:Ljava/util/concurrent/CountDownLatch;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 31
    .line 32
    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final d(Laej;)V
    .locals 2

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    const-string p1, " Configuration Failed"

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string v0, "CXCP"

    .line 20
    .line 21
    invoke-static {v0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    const-string p1, "#onConfigureFailed"

    .line 28
    .line 29
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    new-instance p1, Laaf;

    .line 41
    .line 42
    const/16 v0, 0x9

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-direct {p1, v0, v1}, Laaf;-><init>(IZ)V

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Laff;->y:Lahy;

    .line 49
    .line 50
    invoke-virtual {v0, p1}, Lahy;->b(Laaf;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0}, Laff;->n()V

    .line 54
    .line 55
    .line 56
    iget-object p0, p0, Laff;->d:Ljava/util/concurrent/CountDownLatch;

    .line 57
    .line 58
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 59
    .line 60
    .line 61
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final e(Laej;)V
    .locals 2

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    const-string v0, "#configure"

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-direct {p0, p1}, Laff;->p(Laej;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Laff;->d:Ljava/util/concurrent/CountDownLatch;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 31
    .line 32
    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final f(Laej;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    const-string v0, "#onSessionDisconnected"

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Laff;->k()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    const-string v0, "#onSessionDisconnected Await"

    .line 27
    .line 28
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Laff;->u:Ljava/util/concurrent/CountDownLatch;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->await()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    .line 43
    .line 44
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 45
    .line 46
    .line 47
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 53
    .line 54
    .line 55
    throw p0
.end method

.method public final h()V
    .locals 3

    .line 1
    iget-object v0, p0, Laff;->n:Ladbg;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    const-string v0, "#onSessionFinalized"

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Laff;->d:Ljava/util/concurrent/CountDownLatch;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Laff;->n()V

    .line 38
    .line 39
    .line 40
    invoke-static {p0}, Laff;->o(Laff;)V

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    :cond_0
    return-void
.end method

.method public final i(Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    instance-of v0, p1, Lafe;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lafe;

    .line 7
    .line 8
    iget v1, v0, Lafe;->c:I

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
    iput v1, v0, Lafe;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lafe;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lafe;-><init>(Laff;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lafe;->a:Ljava/lang/Object;

    .line 26
    .line 27
    iget v0, v0, Lafe;->c:I

    .line 28
    .line 29
    const/4 v1, 0x2

    .line 30
    const/4 v2, 0x1

    .line 31
    const/4 v3, 0x0

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    if-ne v0, v2, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    move-object p1, v3

    .line 40
    move-object v0, p1

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance p1, Lacyx;

    .line 54
    .line 55
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 56
    .line 57
    .line 58
    new-instance v0, Lacyx;

    .line 59
    .line 60
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 61
    .line 62
    .line 63
    iget-object v4, p0, Laff;->b:Ljava/lang/Object;

    .line 64
    .line 65
    monitor-enter v4

    .line 66
    :try_start_0
    iget v5, p0, Laff;->e:I

    .line 67
    .line 68
    if-eq v5, v2, :cond_3

    .line 69
    .line 70
    sget-object p0, Lactx;->a:Lactx;

    .line 71
    .line 72
    goto/16 :goto_7

    .line 73
    .line 74
    :cond_3
    iget-object v5, p0, Laff;->w:Ljava/util/Map;

    .line 75
    .line 76
    iput-object v5, p1, Lacyx;->a:Ljava/lang/Object;

    .line 77
    .line 78
    iget-object v5, p0, Laff;->c:Laek;

    .line 79
    .line 80
    iput-object v5, v0, Lacyx;->a:Ljava/lang/Object;

    .line 81
    .line 82
    iget-object v5, p1, Lacyx;->a:Ljava/lang/Object;

    .line 83
    .line 84
    if-eqz v5, :cond_f

    .line 85
    .line 86
    iget-object v5, v0, Lacyx;->a:Ljava/lang/Object;

    .line 87
    .line 88
    if-eqz v5, :cond_f

    .line 89
    .line 90
    iput v1, p0, Laff;->e:I

    .line 91
    .line 92
    iput-boolean v2, p0, Laff;->v:Z

    .line 93
    .line 94
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 95
    .line 96
    .line 97
    move-result-wide v5

    .line 98
    new-instance v2, Lagx;

    .line 99
    .line 100
    invoke-direct {v2, v5, v6}, Lagx;-><init>(J)V

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Laff;->q:Lagx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 104
    .line 105
    monitor-exit v4

    .line 106
    :goto_1
    iget-object v2, v0, Lacyx;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v2, Laek;

    .line 109
    .line 110
    if-eqz v2, :cond_4

    .line 111
    .line 112
    invoke-interface {v2}, Laek;->c()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    goto :goto_2

    .line 117
    :cond_4
    move-object v2, v3

    .line 118
    :goto_2
    if-nez v2, :cond_5

    .line 119
    .line 120
    const-string v2, "null"

    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_5
    invoke-static {v2}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    :goto_3
    iget-object v4, p1, Lacyx;->a:Ljava/lang/Object;

    .line 128
    .line 129
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    check-cast v4, Ljava/util/Map;

    .line 133
    .line 134
    const-string v5, "surfaceMap"

    .line 135
    .line 136
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    new-instance v5, Ljava/util/ArrayList;

    .line 140
    .line 141
    invoke-interface {v4}, Ljava/util/Map;->size()I

    .line 142
    .line 143
    .line 144
    move-result v6

    .line 145
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 146
    .line 147
    .line 148
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 153
    .line 154
    .line 155
    move-result-object v4

    .line 156
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 157
    .line 158
    .line 159
    move-result v6

    .line 160
    if-eqz v6, :cond_6

    .line 161
    .line 162
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v6

    .line 166
    check-cast v6, Ljava/util/Map$Entry;

    .line 167
    .line 168
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v7

    .line 172
    check-cast v7, Labm;

    .line 173
    .line 174
    iget v7, v7, Labm;->a:I

    .line 175
    .line 176
    invoke-static {v7}, Labm;->a(I)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    const/16 v8, 0xa

    .line 181
    .line 182
    const/16 v9, 0x20

    .line 183
    .line 184
    invoke-static {v7, v8, v9}, Lacyo;->ad(Ljava/lang/String;IC)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v7

    .line 188
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v6

    .line 192
    new-instance v8, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    const-string v7, " -> "

    .line 201
    .line 202
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 203
    .line 204
    .line 205
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v6

    .line 212
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    goto :goto_4

    .line 216
    :cond_6
    const-string v6, "\n"

    .line 217
    .line 218
    const/4 v9, 0x0

    .line 219
    const/16 v10, 0x3e

    .line 220
    .line 221
    const/4 v7, 0x0

    .line 222
    const/4 v8, 0x0

    .line 223
    invoke-static/range {v5 .. v10}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v4

    .line 227
    new-instance v5, Ljava/lang/StringBuilder;

    .line 228
    .line 229
    const-string v6, "Creating CameraCaptureSession from "

    .line 230
    .line 231
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 235
    .line 236
    .line 237
    const-string v2, " using "

    .line 238
    .line 239
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 240
    .line 241
    .line 242
    invoke-virtual {v5, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 243
    .line 244
    .line 245
    const-string v2, " with: \n"

    .line 246
    .line 247
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 248
    .line 249
    .line 250
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    const-string v4, "CXCP"

    .line 258
    .line 259
    invoke-static {v4, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 260
    .line 261
    .line 262
    iget-object v2, v0, Lacyx;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast v2, Laek;

    .line 265
    .line 266
    if-eqz v2, :cond_7

    .line 267
    .line 268
    invoke-interface {v2}, Laek;->c()Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v2

    .line 272
    goto :goto_5

    .line 273
    :cond_7
    move-object v2, v3

    .line 274
    :goto_5
    const-string v4, "CameraDevice-"

    .line 275
    .line 276
    const-string v5, "#createCaptureSession"

    .line 277
    .line 278
    invoke-static {v2, v4, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    :try_start_1
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    iget-object v2, p0, Laff;->i:Laez;

    .line 286
    .line 287
    iget-object v0, v0, Lacyx;->a:Ljava/lang/Object;

    .line 288
    .line 289
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    check-cast v0, Laek;

    .line 293
    .line 294
    iget-object v4, p1, Lacyx;->a:Ljava/lang/Object;

    .line 295
    .line 296
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    check-cast v4, Ljava/util/Map;

    .line 300
    .line 301
    invoke-interface {v2, v0, v4, p0}, Laez;->a(Laek;Ljava/util/Map;Laff;)Laey;

    .line 302
    .line 303
    .line 304
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 305
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 306
    .line 307
    .line 308
    instance-of v2, v0, Laex;

    .line 309
    .line 310
    if-nez v2, :cond_8

    .line 311
    .line 312
    const/16 p1, 0x21

    .line 313
    .line 314
    const-string v0, "Failed to create capture session for "

    .line 315
    .line 316
    invoke-static {p1, p0, v0}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    const-string p1, "CXCP"

    .line 321
    .line 322
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 323
    .line 324
    .line 325
    sget-object p0, Lactx;->a:Lactx;

    .line 326
    .line 327
    return-object p0

    .line 328
    :cond_8
    iget-object v2, p0, Laff;->b:Ljava/lang/Object;

    .line 329
    .line 330
    monitor-enter v2

    .line 331
    :try_start_2
    iget v4, p0, Laff;->e:I

    .line 332
    .line 333
    const/4 v5, 0x5

    .line 334
    if-eq v4, v5, :cond_e

    .line 335
    .line 336
    const/4 v5, 0x6

    .line 337
    if-eq v4, v5, :cond_e

    .line 338
    .line 339
    if-ne v4, v1, :cond_d

    .line 340
    .line 341
    const/4 v1, 0x3

    .line 342
    iput v1, p0, Laff;->e:I

    .line 343
    .line 344
    iget-object v1, p0, Laff;->o:Ljava/util/Map;

    .line 345
    .line 346
    iget-object v4, p1, Lacyx;->a:Ljava/lang/Object;

    .line 347
    .line 348
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 349
    .line 350
    .line 351
    check-cast v4, Ljava/util/Map;

    .line 352
    .line 353
    invoke-interface {v1, v4}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 354
    .line 355
    .line 356
    iget-object v1, p0, Laff;->p:Ljava/util/Map;

    .line 357
    .line 358
    check-cast v0, Laex;

    .line 359
    .line 360
    iget-object v4, v0, Laex;->b:Ljava/util/Map;

    .line 361
    .line 362
    invoke-interface {v1, v4}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 363
    .line 364
    .line 365
    iget-object v0, v0, Laex;->a:Ljava/util/Map;

    .line 366
    .line 367
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 368
    .line 369
    .line 370
    move-result v1

    .line 371
    if-nez v1, :cond_c

    .line 372
    .line 373
    const-string v1, "CXCP"

    .line 374
    .line 375
    iget-object p1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 376
    .line 377
    check-cast p1, Ljava/util/Map;

    .line 378
    .line 379
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 380
    .line 381
    .line 382
    move-result-object p1

    .line 383
    invoke-static {p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 384
    .line 385
    .line 386
    move-result-object p1

    .line 387
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 388
    .line 389
    .line 390
    move-result-object v4

    .line 391
    invoke-static {v4}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 392
    .line 393
    .line 394
    move-result-object v4

    .line 395
    new-instance v5, Ljava/lang/StringBuilder;

    .line 396
    .line 397
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 398
    .line 399
    .line 400
    const-string v6, "Created "

    .line 401
    .line 402
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 403
    .line 404
    .line 405
    invoke-virtual {v5, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 406
    .line 407
    .line 408
    const-string v6, " with "

    .line 409
    .line 410
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 411
    .line 412
    .line 413
    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 414
    .line 415
    .line 416
    const-string p1, ". Waiting to finalize "

    .line 417
    .line 418
    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 419
    .line 420
    .line 421
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 422
    .line 423
    .line 424
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object p1

    .line 428
    invoke-static {v1, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 429
    .line 430
    .line 431
    iput-object v0, p0, Laff;->s:Ljava/util/Map;

    .line 432
    .line 433
    iget-object p1, p0, Laff;->w:Ljava/util/Map;

    .line 434
    .line 435
    if-eqz p1, :cond_a

    .line 436
    .line 437
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 438
    .line 439
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 440
    .line 441
    .line 442
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 443
    .line 444
    .line 445
    move-result-object p1

    .line 446
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 447
    .line 448
    .line 449
    move-result-object p1

    .line 450
    :goto_6
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 451
    .line 452
    .line 453
    move-result v4

    .line 454
    if-eqz v4, :cond_b

    .line 455
    .line 456
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object v4

    .line 460
    check-cast v4, Ljava/util/Map$Entry;

    .line 461
    .line 462
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v5

    .line 466
    invoke-interface {v0, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 467
    .line 468
    .line 469
    move-result v5

    .line 470
    if-eqz v5, :cond_9

    .line 471
    .line 472
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v5

    .line 476
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    move-result-object v4

    .line 480
    invoke-interface {v1, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    :cond_9
    goto :goto_6

    .line 484
    :cond_a
    move-object v1, v3

    .line 485
    :cond_b
    if-eqz v1, :cond_c

    .line 486
    .line 487
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 488
    .line 489
    .line 490
    move-result p1

    .line 491
    invoke-interface {v0}, Ljava/util/Map;->size()I

    .line 492
    .line 493
    .line 494
    move-result v0

    .line 495
    if-ne p1, v0, :cond_c

    .line 496
    .line 497
    iput-object v1, p0, Laff;->t:Ljava/util/Map;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 498
    .line 499
    :cond_c
    monitor-exit v2

    .line 500
    invoke-direct {p0, v3}, Laff;->p(Laej;)V

    .line 501
    .line 502
    .line 503
    sget-object p0, Lactx;->a:Lactx;

    .line 504
    .line 505
    goto :goto_8

    .line 506
    :cond_d
    :try_start_3
    new-instance p0, Ljava/lang/StringBuilder;

    .line 507
    .line 508
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 509
    .line 510
    .line 511
    const-string p1, "Unexpected state: "

    .line 512
    .line 513
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 514
    .line 515
    .line 516
    invoke-static {v4}, Lagq;->m(I)Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object p1

    .line 520
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 521
    .line 522
    .line 523
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 528
    .line 529
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    throw p1

    .line 533
    :cond_e
    const-string p1, "CXCP"

    .line 534
    .line 535
    new-instance v0, Ljava/lang/StringBuilder;

    .line 536
    .line 537
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 538
    .line 539
    .line 540
    const-string v1, "Warning: "

    .line 541
    .line 542
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 543
    .line 544
    .line 545
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 546
    .line 547
    .line 548
    const-string p0, " was "

    .line 549
    .line 550
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 551
    .line 552
    .line 553
    invoke-static {v4}, Lagq;->m(I)Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 558
    .line 559
    .line 560
    const-string p0, " while configuration was in progress."

    .line 561
    .line 562
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 563
    .line 564
    .line 565
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 566
    .line 567
    .line 568
    move-result-object p0

    .line 569
    invoke-static {p1, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 570
    .line 571
    .line 572
    sget-object p0, Lactx;->a:Lactx;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 573
    .line 574
    monitor-exit v2

    .line 575
    goto :goto_8

    .line 576
    :catchall_0
    move-exception v0

    .line 577
    move-object p0, v0

    .line 578
    monitor-exit v2

    .line 579
    throw p0

    .line 580
    :catchall_1
    move-exception v0

    .line 581
    move-object p0, v0

    .line 582
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 583
    .line 584
    .line 585
    throw p0

    .line 586
    :cond_f
    :try_start_4
    sget-object p0, Lactx;->a:Lactx;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 587
    .line 588
    :goto_7
    monitor-exit v4

    .line 589
    :goto_8
    return-object p0

    .line 590
    :catchall_2
    move-exception v0

    .line 591
    move-object p0, v0

    .line 592
    monitor-exit v4

    .line 593
    throw p0
.end method

.method public final j(Ljava/util/Map;)V
    .locals 8

    .line 1
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Laff;->e:I

    .line 5
    .line 6
    const/4 v2, 0x5

    .line 7
    if-eq v1, v2, :cond_8

    .line 8
    .line 9
    const/4 v2, 0x6

    .line 10
    if-eq v1, v2, :cond_8

    .line 11
    .line 12
    iget-object v1, p0, Laff;->w:Ljava/util/Map;

    .line 13
    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    sget-object v1, Lacup;->a:Lacup;

    .line 17
    .line 18
    :cond_0
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-static {v1}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-interface {p1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-static {v2}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-static {v1, v2}, Lzws;->U(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    const/4 v5, 0x0

    .line 47
    if-eqz v4, :cond_3

    .line 48
    .line 49
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Landroid/view/Surface;

    .line 54
    .line 55
    iget-object v6, p0, Laff;->x:Ljava/util/Map;

    .line 56
    .line 57
    invoke-interface {v6, v4}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    check-cast v6, Ljava/lang/AutoCloseable;

    .line 62
    .line 63
    if-eqz v6, :cond_1

    .line 64
    .line 65
    invoke-static {v6}, Laakf;->s(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    move-object v5, v6

    .line 69
    :cond_1
    if-eqz v5, :cond_2

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    const-string p0, "Surface "

    .line 73
    .line 74
    const-string p1, " doesn\'t have a matching surface token!"

    .line 75
    .line 76
    invoke-static {v4, p0, p1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 81
    .line 82
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    throw p1

    .line 86
    :cond_3
    invoke-static {v2, v1}, Lzws;->U(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-eqz v2, :cond_4

    .line 99
    .line 100
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    check-cast v2, Landroid/view/Surface;

    .line 105
    .line 106
    iget-object v3, p0, Laff;->j:Lzw;

    .line 107
    .line 108
    invoke-virtual {v3, v2}, Lzw;->a(Landroid/view/Surface;)Ljava/lang/AutoCloseable;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    iget-object v4, p0, Laff;->x:Ljava/util/Map;

    .line 113
    .line 114
    invoke-interface {v4, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_4
    iput-object p1, p0, Laff;->w:Ljava/util/Map;

    .line 119
    .line 120
    iget-object v1, p0, Laff;->s:Ljava/util/Map;

    .line 121
    .line 122
    const/4 v2, 0x0

    .line 123
    const/4 v3, 0x3

    .line 124
    if-eqz v1, :cond_7

    .line 125
    .line 126
    iget-object v4, p0, Laff;->t:Ljava/util/Map;

    .line 127
    .line 128
    if-nez v4, :cond_7

    .line 129
    .line 130
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 131
    .line 132
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 133
    .line 134
    .line 135
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v6

    .line 147
    if-eqz v6, :cond_6

    .line 148
    .line 149
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v6

    .line 153
    check-cast v6, Ljava/util/Map$Entry;

    .line 154
    .line 155
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v7

    .line 159
    invoke-interface {v1, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-result v7

    .line 163
    if-eqz v7, :cond_5

    .line 164
    .line 165
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v7

    .line 169
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v6

    .line 173
    invoke-interface {v4, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    :cond_5
    goto :goto_2

    .line 177
    :cond_6
    invoke-interface {v4}, Ljava/util/Map;->size()I

    .line 178
    .line 179
    .line 180
    move-result p1

    .line 181
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    if-ne p1, v1, :cond_7

    .line 186
    .line 187
    iput-object v4, p0, Laff;->t:Ljava/util/Map;

    .line 188
    .line 189
    iget-object p1, p0, Laff;->a:Ladci;

    .line 190
    .line 191
    new-instance v1, Lvj;

    .line 192
    .line 193
    invoke-direct {v1, p0, v5, v3}, Lvj;-><init>(Laff;Lacvx;I)V

    .line 194
    .line 195
    .line 196
    invoke-static {p1, v5, v2, v1, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 197
    .line 198
    .line 199
    :cond_7
    iget-object p1, p0, Laff;->a:Ladci;

    .line 200
    .line 201
    new-instance v1, Lpi;

    .line 202
    .line 203
    const/16 v4, 0x11

    .line 204
    .line 205
    invoke-direct {v1, p0, v5, v4, v5}, Lpi;-><init>(Laff;Lacvx;I[B)V

    .line 206
    .line 207
    .line 208
    invoke-static {p1, v5, v2, v1, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 209
    .line 210
    .line 211
    :cond_8
    monitor-exit v0

    .line 212
    return-void

    .line 213
    :catchall_0
    move-exception p0

    .line 214
    monitor-exit v0

    .line 215
    throw p0
.end method

.method public final k()V
    .locals 11

    .line 1
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Laff;->e:I

    .line 5
    .line 6
    const/4 v2, 0x5

    .line 7
    if-eq v1, v2, :cond_8

    .line 8
    .line 9
    const/4 v3, 0x6

    .line 10
    if-eq v1, v3, :cond_8

    .line 11
    .line 12
    iput v2, p0, Laff;->e:I

    .line 13
    .line 14
    iget-object v1, p0, Laff;->r:Lafa;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    iput-object v3, p0, Laff;->r:Lafa;

    .line 21
    .line 22
    move-object v4, v1

    .line 23
    move v1, v2

    .line 24
    goto :goto_1

    .line 25
    :cond_0
    iget-object v1, p0, Laff;->k:Lzd;

    .line 26
    .line 27
    iget-boolean v1, v1, Lzd;->c:Z

    .line 28
    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    iget-boolean v1, p0, Laff;->v:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 32
    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    const/4 v1, 0x1

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    move v1, v2

    .line 38
    :goto_0
    move-object v4, v3

    .line 39
    :goto_1
    monitor-exit v0

    .line 40
    if-eqz v1, :cond_3

    .line 41
    .line 42
    iget-object v0, p0, Laff;->z:Lzpm;

    .line 43
    .line 44
    sget-wide v4, Laff;->f:J

    .line 45
    .line 46
    new-instance v1, Lafc;

    .line 47
    .line 48
    invoke-direct {v1, p0, v3, v2}, Lafc;-><init>(Laff;Lacvx;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, v4, v5, v1}, Lzpm;->c(JLacxs;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lactx;

    .line 56
    .line 57
    if-nez v0, :cond_2

    .line 58
    .line 59
    const-string v0, "CXCP"

    .line 60
    .line 61
    const-string v1, "Waiting for CameraCaptureSession configuration timed out"

    .line 62
    .line 63
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 64
    .line 65
    .line 66
    :cond_2
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 67
    .line 68
    monitor-enter v0

    .line 69
    :try_start_1
    iget-object v4, p0, Laff;->r:Lafa;

    .line 70
    .line 71
    iput-object v3, p0, Laff;->r:Lafa;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 72
    .line 73
    monitor-exit v0

    .line 74
    goto :goto_2

    .line 75
    :catchall_0
    move-exception p0

    .line 76
    monitor-exit v0

    .line 77
    throw p0

    .line 78
    :cond_3
    :goto_2
    iget-object v0, p0, Laff;->y:Lahy;

    .line 79
    .line 80
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    const-string v1, "#onGraphStopping"

    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    invoke-virtual {v5, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    iget-object v1, v0, Lahy;->d:Ladjd;

    .line 100
    .line 101
    sget-object v5, Laaj;->a:Laaj;

    .line 102
    .line 103
    invoke-virtual {v1, v5}, Ladjd;->e(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    iget-object v1, v0, Lahy;->b:Lahw;

    .line 107
    .line 108
    invoke-virtual {v1, v3}, Lahw;->j(Lahz;)V

    .line 109
    .line 110
    .line 111
    iget-object v1, v0, Lahy;->c:Ljava/util/List;

    .line 112
    .line 113
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-eqz v6, :cond_4

    .line 122
    .line 123
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    check-cast v6, Lbfo;

    .line 128
    .line 129
    invoke-virtual {v6}, Lbfo;->c()Lahd;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    iget-object v6, v6, Lbfo;->c:Ljava/lang/Object;

    .line 134
    .line 135
    check-cast v6, Lpn;

    .line 136
    .line 137
    invoke-virtual {v6, v7, v5}, Lpn;->b(Lahd;Laak;)V

    .line 138
    .line 139
    .line 140
    goto :goto_3

    .line 141
    :cond_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 142
    .line 143
    .line 144
    if-eqz v4, :cond_7

    .line 145
    .line 146
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    const-string v1, "#shutdown"

    .line 153
    .line 154
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v5

    .line 158
    invoke-virtual {v5, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    iget-object v1, p0, Laff;->k:Lzd;

    .line 166
    .line 167
    iget-boolean v5, v1, Lzd;->a:Z

    .line 168
    .line 169
    if-eqz v5, :cond_5

    .line 170
    .line 171
    iget-object v5, v4, Lafa;->b:Lahz;

    .line 172
    .line 173
    iget-object v6, p0, Laff;->z:Lzpm;

    .line 174
    .line 175
    sget-wide v7, Laff;->g:J

    .line 176
    .line 177
    new-instance v9, Lafb;

    .line 178
    .line 179
    const/4 v10, 0x2

    .line 180
    invoke-direct {v9, p0, v5, v3, v10}, Lafb;-><init>(Laff;Lahz;Lacvx;I)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v6, v7, v8, v9}, Lzpm;->c(JLacxs;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    check-cast v5, Lactx;

    .line 188
    .line 189
    if-nez v5, :cond_5

    .line 190
    .line 191
    invoke-static {v7, v8}, Ladba;->k(J)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    const-string v6, "Failed to abort captures in "

    .line 196
    .line 197
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v5

    .line 201
    const-string v6, "CXCP"

    .line 202
    .line 203
    invoke-static {v6, v5}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    :cond_5
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    const-string v5, "#disconnect"

    .line 210
    .line 211
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v5

    .line 219
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    iget-object v5, v4, Lafa;->c:Lade;

    .line 223
    .line 224
    invoke-virtual {v5}, Lade;->a()V

    .line 225
    .line 226
    .line 227
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 228
    .line 229
    .line 230
    iget-boolean v1, v1, Lzd;->c:Z

    .line 231
    .line 232
    if-eqz v1, :cond_6

    .line 233
    .line 234
    iget-object v1, p0, Laff;->z:Lzpm;

    .line 235
    .line 236
    sget-wide v5, Laff;->h:J

    .line 237
    .line 238
    new-instance v7, Lafb;

    .line 239
    .line 240
    invoke-direct {v7, p0, v4, v3, v2}, Lafb;-><init>(Laff;Lafa;Lacvx;I)V

    .line 241
    .line 242
    .line 243
    invoke-virtual {v1, v5, v6, v7}, Lzpm;->c(JLacxs;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v1

    .line 247
    check-cast v1, Lactx;

    .line 248
    .line 249
    if-nez v1, :cond_6

    .line 250
    .line 251
    invoke-static {v5, v6}, Ladba;->k(J)Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    const-string v2, "Failed to close the capture session in "

    .line 256
    .line 257
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object v1

    .line 261
    const-string v2, "CXCP"

    .line 262
    .line 263
    invoke-static {v2, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 264
    .line 265
    .line 266
    :cond_6
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    const-string v1, "#onGraphStopped"

    .line 270
    .line 271
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v0}, Lahy;->f()V

    .line 283
    .line 284
    .line 285
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 286
    .line 287
    .line 288
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 289
    .line 290
    .line 291
    goto :goto_4

    .line 292
    :cond_7
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    const-string v1, "#onGraphStopped"

    .line 296
    .line 297
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object v1

    .line 305
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0}, Lahy;->f()V

    .line 309
    .line 310
    .line 311
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 312
    .line 313
    .line 314
    :goto_4
    iget-object p0, p0, Laff;->u:Ljava/util/concurrent/CountDownLatch;

    .line 315
    .line 316
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 317
    .line 318
    .line 319
    goto :goto_5

    .line 320
    :cond_8
    monitor-exit v0

    .line 321
    :goto_5
    return-void

    .line 322
    :catchall_1
    move-exception p0

    .line 323
    monitor-exit v0

    .line 324
    throw p0
.end method

.method public final l()V
    .locals 12

    .line 1
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Laff;->r:Lafa;

    .line 5
    .line 6
    iget-object v2, p0, Laff;->s:Ljava/util/Map;

    .line 7
    .line 8
    iget-object v3, p0, Laff;->t:Ljava/util/Map;

    .line 9
    .line 10
    if-eqz v1, :cond_a

    .line 11
    .line 12
    if-eqz v2, :cond_a

    .line 13
    .line 14
    if-eqz v3, :cond_a

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    iput-object v4, p0, Laff;->s:Ljava/util/Map;

    .line 18
    .line 19
    iput-object v4, p0, Laff;->t:Ljava/util/Map;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 20
    .line 21
    monitor-exit v0

    .line 22
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    const-string v0, "#finalizeOutputConfigurations"

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    invoke-virtual {v5, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 39
    .line 40
    .line 41
    move-result-wide v5

    .line 42
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 51
    .line 52
    .line 53
    move-result v7

    .line 54
    if-eqz v7, :cond_1

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    check-cast v7, Ljava/util/Map$Entry;

    .line 61
    .line 62
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v8

    .line 66
    check-cast v8, Labm;

    .line 67
    .line 68
    iget v8, v8, Labm;->a:I

    .line 69
    .line 70
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v7

    .line 74
    check-cast v7, Lach;

    .line 75
    .line 76
    new-instance v9, Labm;

    .line 77
    .line 78
    invoke-direct {v9, v8}, Labm;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-interface {v3, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v8

    .line 85
    if-eqz v8, :cond_0

    .line 86
    .line 87
    check-cast v8, Landroid/view/Surface;

    .line 88
    .line 89
    invoke-virtual {v7, v8}, Lach;->a(Landroid/view/Surface;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 94
    .line 95
    const-string v0, "Required value was null."

    .line 96
    .line 97
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    throw p0

    .line 101
    :cond_1
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 102
    .line 103
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 104
    .line 105
    .line 106
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 107
    .line 108
    .line 109
    move-result-object v7

    .line 110
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 115
    .line 116
    .line 117
    move-result v8

    .line 118
    if-eqz v8, :cond_2

    .line 119
    .line 120
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    check-cast v8, Ljava/util/Map$Entry;

    .line 125
    .line 126
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    check-cast v8, Lach;

    .line 131
    .line 132
    invoke-interface {v0, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_2
    invoke-static {v0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    iget-object v1, v1, Lafa;->a:Laej;

    .line 141
    .line 142
    invoke-interface {v1, v0}, Laej;->i(Ljava/util/List;)V

    .line 143
    .line 144
    .line 145
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 146
    .line 147
    monitor-enter v0

    .line 148
    :try_start_1
    iget v1, p0, Laff;->e:I

    .line 149
    .line 150
    const/4 v7, 0x0

    .line 151
    const/4 v8, 0x3

    .line 152
    if-eq v1, v8, :cond_3

    .line 153
    .line 154
    const/4 v9, 0x4

    .line 155
    if-ne v1, v9, :cond_8

    .line 156
    .line 157
    :cond_3
    iget-object v1, p0, Laff;->o:Ljava/util/Map;

    .line 158
    .line 159
    invoke-interface {v1, v3}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 160
    .line 161
    .line 162
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 171
    .line 172
    .line 173
    move-result v3

    .line 174
    const/4 v9, 0x1

    .line 175
    if-eqz v3, :cond_6

    .line 176
    .line 177
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v3

    .line 181
    check-cast v3, Ljava/util/Map$Entry;

    .line 182
    .line 183
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v10

    .line 187
    check-cast v10, Labm;

    .line 188
    .line 189
    iget v10, v10, Labm;->a:I

    .line 190
    .line 191
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v3

    .line 195
    check-cast v3, Landroid/view/Surface;

    .line 196
    .line 197
    iget-object v11, p0, Laff;->l:Labl;

    .line 198
    .line 199
    invoke-static {v11, v10}, Ljz;->L(Labl;I)Lzt;

    .line 200
    .line 201
    .line 202
    move-result-object v10

    .line 203
    if-eqz v10, :cond_5

    .line 204
    .line 205
    iget-object v10, v10, Lzt;->b:Ljava/util/List;

    .line 206
    .line 207
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 208
    .line 209
    .line 210
    move-result v11

    .line 211
    if-ne v11, v9, :cond_4

    .line 212
    .line 213
    iget-object v9, p0, Laff;->p:Ljava/util/Map;

    .line 214
    .line 215
    const-string v11, "activeOutputSurfaceMap"

    .line 216
    .line 217
    invoke-static {v9, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    invoke-static {v10}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v10

    .line 224
    check-cast v10, Laig;

    .line 225
    .line 226
    iget v10, v10, Laig;->a:I

    .line 227
    .line 228
    new-instance v11, Laap;

    .line 229
    .line 230
    invoke-direct {v11, v10}, Laap;-><init>(I)V

    .line 231
    .line 232
    .line 233
    invoke-interface {v9, v11, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    goto :goto_2

    .line 237
    :cond_4
    const-string p0, "Cannot finalize a multi-output stream!"

    .line 238
    .line 239
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 240
    .line 241
    invoke-direct {v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    throw v1

    .line 245
    :cond_5
    const-string p0, "Required value was null."

    .line 246
    .line 247
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 248
    .line 249
    invoke-direct {v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    throw v1

    .line 253
    :cond_6
    const-string v1, "CXCP"

    .line 254
    .line 255
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 256
    .line 257
    .line 258
    move-result-wide v10

    .line 259
    sget v3, Ladba;->b:I

    .line 260
    .line 261
    sub-long/2addr v10, v5

    .line 262
    sget-object v3, Ladbc;->a:Ladbc;

    .line 263
    .line 264
    invoke-static {v10, v11, v3}, Lacyo;->N(JLadbc;)J

    .line 265
    .line 266
    .line 267
    move-result-wide v5

    .line 268
    new-instance v3, Ljava/util/ArrayList;

    .line 269
    .line 270
    invoke-interface {v2}, Ljava/util/Map;->size()I

    .line 271
    .line 272
    .line 273
    move-result v10

    .line 274
    invoke-direct {v3, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 275
    .line 276
    .line 277
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 286
    .line 287
    .line 288
    move-result v10

    .line 289
    if-eqz v10, :cond_7

    .line 290
    .line 291
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v10

    .line 295
    check-cast v10, Ljava/util/Map$Entry;

    .line 296
    .line 297
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v10

    .line 301
    check-cast v10, Labm;

    .line 302
    .line 303
    iget v10, v10, Labm;->a:I

    .line 304
    .line 305
    new-instance v11, Labm;

    .line 306
    .line 307
    invoke-direct {v11, v10}, Labm;-><init>(I)V

    .line 308
    .line 309
    .line 310
    invoke-interface {v3, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    goto :goto_3

    .line 314
    :cond_7
    const-string v2, "%."

    .line 315
    .line 316
    const-string v10, "f ms"

    .line 317
    .line 318
    invoke-static {v8, v2, v10}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v2

    .line 322
    sget-object v8, Ladbc;->c:Ladbc;

    .line 323
    .line 324
    invoke-static {v5, v6, v8}, Ladba;->a(JLadbc;)D

    .line 325
    .line 326
    .line 327
    move-result-wide v5

    .line 328
    invoke-static {v5, v6}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 329
    .line 330
    .line 331
    move-result-object v5

    .line 332
    new-array v6, v9, [Ljava/lang/Object;

    .line 333
    .line 334
    aput-object v5, v6, v7

    .line 335
    .line 336
    invoke-static {v6, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v5

    .line 340
    invoke-static {v4, v2, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v2

    .line 344
    const-string v4, "format(...)"

    .line 345
    .line 346
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    new-instance v4, Ljava/lang/StringBuilder;

    .line 350
    .line 351
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 352
    .line 353
    .line 354
    const-string v5, "Finalized "

    .line 355
    .line 356
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 357
    .line 358
    .line 359
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 360
    .line 361
    .line 362
    const-string v3, " for "

    .line 363
    .line 364
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 368
    .line 369
    .line 370
    const-string v3, " in "

    .line 371
    .line 372
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 373
    .line 374
    .line 375
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 376
    .line 377
    .line 378
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 379
    .line 380
    .line 381
    move-result-object v2

    .line 382
    invoke-static {v1, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 383
    .line 384
    .line 385
    move v7, v9

    .line 386
    :cond_8
    monitor-exit v0

    .line 387
    if-eqz v7, :cond_9

    .line 388
    .line 389
    iget-object p0, p0, Laff;->y:Lahy;

    .line 390
    .line 391
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 392
    .line 393
    .line 394
    iget-object p0, p0, Lahy;->b:Lahw;

    .line 395
    .line 396
    invoke-virtual {p0}, Lahw;->e()V

    .line 397
    .line 398
    .line 399
    :cond_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 400
    .line 401
    .line 402
    goto :goto_4

    .line 403
    :catchall_0
    move-exception p0

    .line 404
    monitor-exit v0

    .line 405
    throw p0

    .line 406
    :cond_a
    monitor-exit v0

    .line 407
    :goto_4
    return-void

    .line 408
    :catchall_1
    move-exception p0

    .line 409
    monitor-exit v0

    .line 410
    throw p0
.end method

.method public final m(J)V
    .locals 4

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    sget-object v0, Ladbc;->c:Ladbc;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v1, v0}, Lacyo;->M(ILadbc;)J

    .line 7
    .line 8
    .line 9
    move-result-wide v2

    .line 10
    invoke-static {p1, p2, v2, v3}, La;->q(JJ)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Laff;->b:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter p1

    .line 22
    :try_start_0
    iget-object p0, p0, Laff;->x:Ljava/util/Map;

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-static {p2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    invoke-interface {p0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit p1

    .line 36
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Ljava/lang/AutoCloseable;

    .line 51
    .line 52
    invoke-static {p1}, Laakf;->s(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    monitor-exit p1

    .line 58
    throw p0

    .line 59
    :cond_0
    iget-object v0, p0, Laff;->a:Ladci;

    .line 60
    .line 61
    new-instance v2, Lafd;

    .line 62
    .line 63
    const/4 v3, 0x0

    .line 64
    invoke-direct {v2, p1, p2, p0, v3}, Lafd;-><init>(JLaff;Lacvx;)V

    .line 65
    .line 66
    .line 67
    const/4 p0, 0x3

    .line 68
    invoke-static {v0, v3, v1, v2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 69
    .line 70
    .line 71
    :cond_1
    return-void
.end method

.method public final n()V
    .locals 8

    .line 1
    invoke-virtual {p0}, Laff;->k()V

    .line 2
    .line 3
    .line 4
    sget v0, Ladba;->b:I

    .line 5
    .line 6
    sget-object v0, Ladbc;->c:Ladbc;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-static {v1, v0}, Lacyo;->M(ILadbc;)J

    .line 10
    .line 11
    .line 12
    move-result-wide v2

    .line 13
    iget-object v0, p0, Laff;->b:Ljava/lang/Object;

    .line 14
    .line 15
    monitor-enter v0

    .line 16
    :try_start_0
    iget v4, p0, Laff;->e:I

    .line 17
    .line 18
    const/4 v5, 0x6

    .line 19
    if-eq v4, v5, :cond_1

    .line 20
    .line 21
    iget-object v4, p0, Laff;->c:Laek;

    .line 22
    .line 23
    const/4 v6, 0x1

    .line 24
    if-eqz v4, :cond_0

    .line 25
    .line 26
    iget-boolean v4, p0, Laff;->v:Z

    .line 27
    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    iget-object v4, p0, Laff;->k:Lzd;

    .line 31
    .line 32
    iget v4, v4, Lzd;->b:I

    .line 33
    .line 34
    invoke-static {v4, v6}, Lrfl;->T(II)Z

    .line 35
    .line 36
    .line 37
    move-result v7

    .line 38
    if-nez v7, :cond_0

    .line 39
    .line 40
    const/4 v7, 0x2

    .line 41
    invoke-static {v4, v7}, Lrfl;->T(II)Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-eqz v4, :cond_1

    .line 46
    .line 47
    sget-object v1, Ladbc;->d:Ladbc;

    .line 48
    .line 49
    invoke-static {v7, v1}, Lacyo;->M(ILadbc;)J

    .line 50
    .line 51
    .line 52
    move-result-wide v2

    .line 53
    :cond_0
    move v1, v6

    .line 54
    :cond_1
    const/4 v4, 0x0

    .line 55
    iput-object v4, p0, Laff;->c:Laek;

    .line 56
    .line 57
    iput v5, p0, Laff;->e:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    .line 59
    monitor-exit v0

    .line 60
    if-eqz v1, :cond_2

    .line 61
    .line 62
    invoke-virtual {p0, v2, v3}, Laff;->m(J)V

    .line 63
    .line 64
    .line 65
    :cond_2
    return-void

    .line 66
    :catchall_0
    move-exception p0

    .line 67
    monitor-exit v0

    .line 68
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "CaptureSessionState-"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget p0, p0, Laff;->m:I

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
