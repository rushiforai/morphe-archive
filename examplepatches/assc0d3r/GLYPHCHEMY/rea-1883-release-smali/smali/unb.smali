.class public final Lunb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukn;


# static fields
.field static final a:Lwrm;

.field public static final synthetic n:I

.field private static final o:J


# instance fields
.field public final b:Ljava/lang/Object;

.field public final d:Ljava/util/Map;

.field public final e:Lumc;

.field public final f:Lukq;

.field public final g:Lujl;

.field public final h:Lune;

.field public final i:Ljava/util/Map;

.field public final j:J

.field public k:J

.field final l:Luip;

.field public final m:Lucg;

.field private final p:Lwsj;

.field private final q:J

.field private final r:Lumd;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfzb;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lunb;->a:Lwrm;

    .line 9
    .line 10
    sget-object v0, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 11
    .line 12
    const-wide/32 v0, 0xa4cb800

    .line 13
    .line 14
    .line 15
    sput-wide v0, Lunb;->o:J

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lwsj;Lumc;Lukq;Lujl;JLuip;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lunb;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lunb;->d:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lunb;->i:Ljava/util/Map;

    .line 24
    .line 25
    sget-wide v0, Lunb;->o:J

    .line 26
    .line 27
    iput-wide v0, p0, Lunb;->j:J

    .line 28
    .line 29
    iput-object p3, p0, Lunb;->f:Lukq;

    .line 30
    .line 31
    iput-object p4, p0, Lunb;->g:Lujl;

    .line 32
    .line 33
    invoke-static {p1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lunb;->p:Lwsj;

    .line 38
    .line 39
    iput-object p2, p0, Lunb;->e:Lumc;

    .line 40
    .line 41
    iput-wide p5, p0, Lunb;->q:J

    .line 42
    .line 43
    iput-object p7, p0, Lunb;->l:Luip;

    .line 44
    .line 45
    new-instance p2, Lucg;

    .line 46
    .line 47
    const/4 p3, 0x0

    .line 48
    invoke-direct {p2, p3}, Lucg;-><init>([C)V

    .line 49
    .line 50
    .line 51
    iput-object p2, p0, Lunb;->m:Lucg;

    .line 52
    .line 53
    new-instance p2, Ladxy;

    .line 54
    .line 55
    invoke-direct {p2, p0}, Ladxy;-><init>(Lunb;)V

    .line 56
    .line 57
    .line 58
    new-instance p3, Lrhm;

    .line 59
    .line 60
    const/16 p5, 0xf

    .line 61
    .line 62
    invoke-direct {p3, p5}, Lrhm;-><init>(I)V

    .line 63
    .line 64
    .line 65
    new-instance p5, Lune;

    .line 66
    .line 67
    invoke-direct {p5, p2, p3}, Lune;-><init>(Ladxy;Lwqz;)V

    .line 68
    .line 69
    .line 70
    iput-object p5, p0, Lunb;->h:Lune;

    .line 71
    .line 72
    new-instance p2, Lumd;

    .line 73
    .line 74
    const/4 p3, 0x1

    .line 75
    invoke-direct {p2, p1, p4, p3}, Lumd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    iput-object p2, p0, Lunb;->r:Lumd;

    .line 79
    .line 80
    return-void
.end method

.method private static v(Lunl;)V
    .locals 4

    .line 1
    new-instance v0, Lwrj;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "reserved all"

    .line 9
    .line 10
    invoke-virtual {p0}, Lunl;->a()J

    .line 11
    .line 12
    .line 13
    move-result-wide v2

    .line 14
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 15
    .line 16
    .line 17
    const-string v1, "reserved ns"

    .line 18
    .line 19
    invoke-virtual {p0}, Lunl;->b()J

    .line 20
    .line 21
    .line 22
    move-result-wide v2

    .line 23
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 24
    .line 25
    .line 26
    const-string v1, "used all"

    .line 27
    .line 28
    invoke-virtual {p0}, Lunl;->c()J

    .line 29
    .line 30
    .line 31
    move-result-wide v2

    .line 32
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 33
    .line 34
    .line 35
    const-string v1, "used ns"

    .line 36
    .line 37
    invoke-virtual {p0}, Lunl;->d()J

    .line 38
    .line 39
    .line 40
    move-result-wide v2

    .line 41
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 42
    .line 43
    .line 44
    const-string v1, "cum. used"

    .line 45
    .line 46
    iget-wide v2, p0, Lunl;->h:J

    .line 47
    .line 48
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 49
    .line 50
    .line 51
    const-string v1, "cum. deleted"

    .line 52
    .line 53
    iget-wide v2, p0, Lunl;->i:J

    .line 54
    .line 55
    invoke-virtual {v0, v1, v2, v3}, Lwrj;->g(Ljava/lang/String;J)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    return-void
.end method


# virtual methods
.method public final a(Lukd;)I
    .locals 0

    .line 1
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lumc;->a(Lukd;)Lumb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lulu;

    .line 8
    .line 9
    iget p0, p0, Lulu;->g:I

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    invoke-static {p1, p0}, Ljava/lang/Math;->max(II)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final b(Ljava/lang/String;)Lujf;
    .locals 1

    .line 1
    iget-object v0, p0, Lunb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lunb;->i:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lujf;

    .line 11
    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lujf;->a:Lujf;

    .line 15
    .line 16
    :cond_0
    monitor-exit v0

    .line 17
    return-object p0

    .line 18
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    throw p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    goto :goto_0
.end method

.method public final c(Lukd;)Luld;
    .locals 0

    .line 1
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lumc;->a(Lukd;)Lumb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lulu;

    .line 8
    .line 9
    iget-object p0, p0, Lulu;->a:Luld;

    .line 10
    .line 11
    return-object p0
.end method

.method public final d(Ljava/lang/String;)Lunk;
    .locals 0

    .line 1
    iget-object p0, p0, Lunb;->d:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lunk;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    return-object p0

    .line 12
    :cond_0
    const-string p0, "Namespace is not registered: "

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p1
.end method

.method public final e(Ljava/io/PrintWriter;Z)V
    .locals 13

    .line 1
    iget-object v0, p0, Lunb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lunb;->i()Ljava/io/File;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const-string v2, "## FileManager status report"

    .line 9
    .line 10
    invoke-virtual {p1, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 14
    .line 15
    const-string v3, "- root dir: %s\n"

    .line 16
    .line 17
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    const/4 v5, 0x1

    .line 22
    new-array v6, v5, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v7, 0x0

    .line 25
    aput-object v4, v6, v7

    .line 26
    .line 27
    invoke-virtual {p1, v2, v3, v6}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 28
    .line 29
    .line 30
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 31
    .line 32
    const-string v3, "- gc min ttl: %d ms\n"

    .line 33
    .line 34
    iget-wide v8, p0, Lunb;->j:J

    .line 35
    .line 36
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    new-array v6, v5, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v4, v6, v7

    .line 43
    .line 44
    invoke-virtual {p1, v2, v3, v6}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 45
    .line 46
    .line 47
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 48
    .line 49
    const-string v3, "- last gc: %s\n"

    .line 50
    .line 51
    iget-wide v8, p0, Lunb;->k:J

    .line 52
    .line 53
    const-wide/16 v10, 0x0

    .line 54
    .line 55
    cmp-long v4, v8, v10

    .line 56
    .line 57
    if-nez v4, :cond_0

    .line 58
    .line 59
    const-string v4, "never"

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    invoke-static {v8, v9}, Lulc;->d(J)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    :goto_0
    new-array v6, v5, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v4, v6, v7

    .line 69
    .line 70
    invoke-virtual {p1, v2, v3, v6}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 71
    .line 72
    .line 73
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 74
    .line 75
    const-string v3, "- free space on device storage: %s\n"

    .line 76
    .line 77
    invoke-static {v1}, Lukq;->a(Ljava/io/File;)J

    .line 78
    .line 79
    .line 80
    move-result-wide v8

    .line 81
    invoke-static {v8, v9}, Lulc;->c(J)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    new-array v4, v5, [Ljava/lang/Object;

    .line 86
    .line 87
    aput-object v1, v4, v7

    .line 88
    .line 89
    invoke-virtual {p1, v2, v3, v4}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 90
    .line 91
    .line 92
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 93
    .line 94
    .line 95
    iget-object v1, p0, Lunb;->h:Lune;

    .line 96
    .line 97
    invoke-virtual {v1, p1, p2}, Lune;->e(Ljava/io/PrintWriter;Z)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 101
    .line 102
    .line 103
    const-string v1, "## Namespace table"

    .line 104
    .line 105
    invoke-virtual {p1, v1}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-static {}, Luku;->a()Lukt;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    const/16 v2, 0x7c

    .line 113
    .line 114
    invoke-virtual {v1, v2}, Lukt;->b(C)V

    .line 115
    .line 116
    .line 117
    invoke-static {}, Lulc;->a()Luks;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    const-string v3, "namespace"

    .line 122
    .line 123
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 124
    .line 125
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-virtual {v2, v3}, Luks;->b(Luku;)V

    .line 130
    .line 131
    .line 132
    const-string v3, "quota"

    .line 133
    .line 134
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 135
    .line 136
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    invoke-virtual {v2, v3}, Luks;->b(Luku;)V

    .line 141
    .line 142
    .line 143
    const-string v3, "total reserved"

    .line 144
    .line 145
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 146
    .line 147
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    invoke-virtual {v2, v3}, Luks;->b(Luku;)V

    .line 152
    .line 153
    .line 154
    const-string v3, "total used"

    .line 155
    .line 156
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 157
    .line 158
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    invoke-virtual {v2, v3}, Luks;->b(Luku;)V

    .line 163
    .line 164
    .line 165
    const-string v3, "gc prio"

    .line 166
    .line 167
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 168
    .line 169
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    invoke-virtual {v2, v3}, Luks;->b(Luku;)V

    .line 174
    .line 175
    .line 176
    const-string v3, "gc behavior"

    .line 177
    .line 178
    iput-object v3, v1, Lukt;->a:Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {v1}, Lukt;->a()Luku;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    invoke-virtual {v2, v1}, Luks;->b(Luku;)V

    .line 185
    .line 186
    .line 187
    const-string v1, "-There are no registered namespaces-"

    .line 188
    .line 189
    iput-object v1, v2, Luks;->b:Ljava/lang/String;

    .line 190
    .line 191
    iget-object v1, p0, Lunb;->d:Ljava/util/Map;

    .line 192
    .line 193
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 194
    .line 195
    .line 196
    move-result-object v1

    .line 197
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 198
    .line 199
    .line 200
    move-result-object v1

    .line 201
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 202
    .line 203
    .line 204
    move-result v3

    .line 205
    if-eqz v3, :cond_3

    .line 206
    .line 207
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v3

    .line 211
    check-cast v3, Lunk;

    .line 212
    .line 213
    iget-boolean v4, v3, Lunk;->c:Z

    .line 214
    .line 215
    if-eqz v4, :cond_1

    .line 216
    .line 217
    const-string v4, "(detached)"

    .line 218
    .line 219
    goto :goto_2

    .line 220
    :cond_1
    iget-wide v8, v3, Lunk;->b:J

    .line 221
    .line 222
    const-wide v10, 0x7fffffffffffffffL

    .line 223
    .line 224
    .line 225
    .line 226
    .line 227
    cmp-long v4, v8, v10

    .line 228
    .line 229
    if-nez v4, :cond_2

    .line 230
    .line 231
    const-string v4, "<unlimited>"

    .line 232
    .line 233
    goto :goto_2

    .line 234
    :cond_2
    invoke-static {v8, v9}, Lulc;->c(J)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    :goto_2
    const-string v6, ""

    .line 239
    .line 240
    const-string v8, ""
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 241
    .line 242
    :try_start_1
    iget-object v9, v3, Lunk;->a:Ljava/lang/String;

    .line 243
    .line 244
    sget-object v10, Lunb;->a:Lwrm;

    .line 245
    .line 246
    invoke-virtual {p0, v9, v10}, Lunb;->m(Ljava/lang/String;Lwrm;)Ljava/util/Map;

    .line 247
    .line 248
    .line 249
    move-result-object v9

    .line 250
    invoke-interface {v9}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 251
    .line 252
    .line 253
    move-result-object v10

    .line 254
    invoke-static {v10}, Lvki;->B(Ljava/util/Collection;)J

    .line 255
    .line 256
    .line 257
    move-result-wide v10

    .line 258
    invoke-static {v10, v11}, Lulc;->c(J)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v6

    .line 262
    invoke-interface {v9}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 263
    .line 264
    .line 265
    move-result-object v9

    .line 266
    invoke-static {v9}, Lvki;->C(Ljava/util/Collection;)J

    .line 267
    .line 268
    .line 269
    move-result-wide v9

    .line 270
    invoke-static {v9, v10}, Lulc;->c(J)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object v8
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 274
    goto :goto_3

    .line 275
    :catch_0
    move-exception v9

    .line 276
    :try_start_2
    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 277
    .line 278
    const-string v11, "Error reading file stats: %s\n"

    .line 279
    .line 280
    invoke-virtual {v9}, Ljava/io/IOException;->toString()Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v9

    .line 284
    new-array v12, v5, [Ljava/lang/Object;

    .line 285
    .line 286
    aput-object v9, v12, v7

    .line 287
    .line 288
    invoke-virtual {p1, v10, v11, v12}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 289
    .line 290
    .line 291
    :goto_3
    iget-object v3, v3, Lunk;->a:Ljava/lang/String;

    .line 292
    .line 293
    invoke-virtual {p0, v3}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 294
    .line 295
    .line 296
    move-result-object v9

    .line 297
    iget-object v10, p0, Lunb;->l:Luip;

    .line 298
    .line 299
    invoke-virtual {v10, v3}, Luip;->f(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    const/4 v10, 0x6

    .line 303
    new-array v10, v10, [Ljava/lang/Object;

    .line 304
    .line 305
    aput-object v3, v10, v7

    .line 306
    .line 307
    aput-object v4, v10, v5

    .line 308
    .line 309
    const/4 v3, 0x2

    .line 310
    aput-object v6, v10, v3

    .line 311
    .line 312
    const/4 v3, 0x3

    .line 313
    aput-object v8, v10, v3

    .line 314
    .line 315
    const/4 v3, 0x4

    .line 316
    aput-object v9, v10, v3

    .line 317
    .line 318
    const-string v3, "chill"

    .line 319
    .line 320
    const/4 v4, 0x5

    .line 321
    aput-object v3, v10, v4

    .line 322
    .line 323
    invoke-virtual {v2, v10}, Luks;->c([Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    goto :goto_1

    .line 327
    :cond_3
    invoke-virtual {v2}, Luks;->a()Lukx;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    invoke-virtual {v1, p1}, Lukx;->m(Ljava/io/PrintWriter;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 335
    .line 336
    .line 337
    iget-object v1, p0, Lunb;->e:Lumc;

    .line 338
    .line 339
    check-cast v1, Lumr;

    .line 340
    .line 341
    iget-object v1, v1, Lumr;->c:Lukn;

    .line 342
    .line 343
    invoke-interface {v1, p1, p2}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 347
    .line 348
    .line 349
    iget-object p0, p0, Lunb;->r:Lumd;

    .line 350
    .line 351
    invoke-virtual {p0, p1, p2}, Lumd;->e(Ljava/io/PrintWriter;Z)V

    .line 352
    .line 353
    .line 354
    monitor-exit v0

    .line 355
    return-void

    .line 356
    :goto_4
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 357
    throw p0

    .line 358
    :catchall_0
    move-exception p0

    .line 359
    goto :goto_4
.end method

.method public final f(Lukd;)Ljava/io/File;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    invoke-static {p1}, Lukq;->b(Ljava/io/File;)V

    .line 13
    .line 14
    .line 15
    return-object p0
.end method

.method public final g(Lukd;)Ljava/io/File;
    .locals 2

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-virtual {p1}, Lukd;->b()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0, v1}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p1}, Lukd;->a()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method

.method public final h(Ljava/lang/String;)Ljava/io/File;
    .locals 1

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-virtual {p0}, Lunb;->i()Ljava/io/File;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public final i()Ljava/io/File;
    .locals 0

    .line 1
    iget-object p0, p0, Lunb;->p:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/io/File;

    .line 8
    .line 9
    return-object p0
.end method

.method public final j(Lukd;)Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lumc;->a(Lukd;)Lumb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lulu;

    .line 8
    .line 9
    iget-object p0, p0, Lulu;->f:Ljava/lang/String;

    .line 10
    .line 11
    return-object p0
.end method

.method public final k(Lukd;)Ljava/lang/String;
    .locals 4

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Lunb;->j(Lukd;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    sget-object v0, Lujt;->a:Lxin;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxij;

    .line 14
    .line 15
    invoke-interface {v0, p0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lxij;

    .line 20
    .line 21
    const/16 v0, 0x200

    .line 22
    .line 23
    const-string v1, "FileManager.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 26
    .line 27
    const-string v3, "getSourceOrLog"

    .line 28
    .line 29
    invoke-interface {p0, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxij;

    .line 34
    .line 35
    const/4 v0, 0x1

    .line 36
    invoke-virtual {p1, v0}, Lukd;->e(Z)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const-string v0, "Failed to get source for %s"

    .line 41
    .line 42
    invoke-interface {p0, v0, p1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    const/4 p0, 0x0

    .line 46
    :goto_0
    return-object p0
.end method

.method public final l(Ljava/lang/String;JZ)Ljava/util/List;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lunb;->d:Ljava/util/Map;

    .line 6
    .line 7
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lunk;

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    sget-object v0, Lujt;->a:Lxin;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxij;

    .line 22
    .line 23
    const/16 v2, 0x3e7

    .line 24
    .line 25
    const-string v3, "FileManager.java"

    .line 26
    .line 27
    const-string v4, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 28
    .line 29
    const-string v5, "findGcCandidates"

    .line 30
    .line 31
    invoke-interface {v0, v4, v5, v2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxij;

    .line 36
    .line 37
    const-string v2, "Skipping unregistered directory found during GC: %s"

    .line 38
    .line 39
    invoke-interface {v0, v2, v1}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 43
    .line 44
    return-object v0

    .line 45
    :cond_0
    iget-boolean v2, v2, Lunk;->c:Z

    .line 46
    .line 47
    if-eqz v2, :cond_1

    .line 48
    .line 49
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 50
    .line 51
    return-object v0

    .line 52
    :cond_1
    invoke-virtual/range {p0 .. p1}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    const/4 v3, 0x0

    .line 57
    invoke-static {v2, v3}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    new-instance v3, Ljava/util/ArrayList;

    .line 62
    .line 63
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 68
    .line 69
    .line 70
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-eqz v4, :cond_2

    .line 79
    .line 80
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    check-cast v4, Ljava/io/File;

    .line 85
    .line 86
    invoke-virtual {v4}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    sget v5, Lukd;->c:I

    .line 91
    .line 92
    new-instance v5, Luix;

    .line 93
    .line 94
    invoke-direct {v5, v1, v4}, Luix;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_2
    iget-object v2, v0, Lunb;->l:Luip;

    .line 102
    .line 103
    invoke-virtual {v2, v1}, Luip;->c(Ljava/lang/String;)Luio;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    iget-object v1, v1, Luio;->c:Luhs;

    .line 108
    .line 109
    sget-object v1, Lxej;->a:Lxej;

    .line 110
    .line 111
    new-instance v4, Ljava/util/LinkedList;

    .line 112
    .line 113
    invoke-direct {v4}, Ljava/util/LinkedList;-><init>()V

    .line 114
    .line 115
    .line 116
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 117
    .line 118
    .line 119
    move-result v5

    .line 120
    const/4 v6, 0x0

    .line 121
    :goto_1
    if-ge v6, v5, :cond_5

    .line 122
    .line 123
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    check-cast v7, Lukd;

    .line 128
    .line 129
    invoke-interface {v1, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    if-nez v8, :cond_3

    .line 134
    .line 135
    invoke-virtual {v0, v7}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 136
    .line 137
    .line 138
    move-result-object v8

    .line 139
    iget-object v9, v0, Lunb;->h:Lune;

    .line 140
    .line 141
    invoke-virtual {v9, v8}, Lune;->b(Ljava/io/File;)Z

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    if-nez v9, :cond_4

    .line 146
    .line 147
    invoke-virtual {v7}, Lukd;->b()Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v9

    .line 151
    invoke-virtual {v2, v9}, Luip;->f(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    if-nez p4, :cond_4

    .line 155
    .line 156
    iget-object v9, v0, Lunb;->e:Lumc;

    .line 157
    .line 158
    invoke-interface {v9, v7}, Lumc;->a(Lukd;)Lumb;

    .line 159
    .line 160
    .line 161
    move-result-object v9

    .line 162
    check-cast v9, Lulu;

    .line 163
    .line 164
    iget v10, v9, Lulu;->d:I

    .line 165
    .line 166
    if-nez v10, :cond_4

    .line 167
    .line 168
    iget-wide v9, v9, Lulu;->e:J

    .line 169
    .line 170
    invoke-virtual {v8}, Ljava/io/File;->lastModified()J

    .line 171
    .line 172
    .line 173
    move-result-wide v11

    .line 174
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->max(JJ)J

    .line 175
    .line 176
    .line 177
    move-result-wide v13

    .line 178
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 179
    .line 180
    .line 181
    move-result-wide v15

    .line 182
    sub-long/2addr v15, v13

    .line 183
    sget-object v8, Lujt;->a:Lxin;

    .line 184
    .line 185
    invoke-static {v9, v10}, Lulc;->d(J)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    invoke-static {v11, v12}, Lulc;->d(J)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    cmp-long v8, v15, p2

    .line 192
    .line 193
    if-ltz v8, :cond_4

    .line 194
    .line 195
    :cond_3
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    :cond_4
    add-int/lit8 v6, v6, 0x1

    .line 199
    .line 200
    goto :goto_1

    .line 201
    :cond_5
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    return-object v0
.end method

.method public final m(Ljava/lang/String;Lwrm;)Ljava/util/Map;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v2, p0, Lunb;->g:Lujl;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-static {v1, v3}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Ljava/io/File;

    .line 38
    .line 39
    new-instance v4, Lvmi;

    .line 40
    .line 41
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v3}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    sget v6, Lukd;->c:I

    .line 49
    .line 50
    new-instance v6, Luix;

    .line 51
    .line 52
    invoke-direct {v6, p1, v5}, Luix;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    iput-object v6, v4, Lvmi;->a:Ljava/lang/Object;

    .line 56
    .line 57
    iput-object v3, v4, Lvmi;->c:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-virtual {p0, p1}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    iput-object v3, v4, Lvmi;->e:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v3, p0, Lunb;->e:Lumc;

    .line 66
    .line 67
    iput-object v3, v4, Lvmi;->d:Ljava/lang/Object;

    .line 68
    .line 69
    iput-object v2, v4, Lvmi;->f:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-virtual {v4}, Lvmi;->a()Lumx;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    iget-object v4, v3, Lumx;->a:Lukd;

    .line 76
    .line 77
    invoke-interface {v0, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    iget-object v1, p0, Lunb;->e:Lumc;

    .line 82
    .line 83
    check-cast v1, Lumr;

    .line 84
    .line 85
    invoke-virtual {v1, p1}, Lumr;->d(Ljava/lang/String;)Ljava/util/List;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    if-eqz v2, :cond_2

    .line 98
    .line 99
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    check-cast v2, Lumb;

    .line 104
    .line 105
    invoke-virtual {v2}, Lumb;->b()I

    .line 106
    .line 107
    .line 108
    move-result v3

    .line 109
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    invoke-interface {p2, v3}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v3

    .line 117
    if-eqz v3, :cond_1

    .line 118
    .line 119
    invoke-virtual {v2}, Lumb;->f()Lukd;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    new-instance v4, Lvmi;

    .line 124
    .line 125
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0, v3}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 129
    .line 130
    .line 131
    move-result-object v5

    .line 132
    iput-object v5, v4, Lvmi;->c:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object v3, v4, Lvmi;->a:Ljava/lang/Object;

    .line 135
    .line 136
    invoke-virtual {p0, p1}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 137
    .line 138
    .line 139
    move-result-object v5

    .line 140
    iput-object v5, v4, Lvmi;->e:Ljava/lang/Object;

    .line 141
    .line 142
    iput-object v2, v4, Lvmi;->b:Ljava/lang/Object;

    .line 143
    .line 144
    iget-object v2, p0, Lunb;->g:Lujl;

    .line 145
    .line 146
    iput-object v2, v4, Lvmi;->f:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-virtual {v4}, Lvmi;->a()Lumx;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    invoke-interface {v0, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    :cond_1
    goto :goto_1

    .line 156
    :cond_2
    return-object v0
.end method

.method public final n(Lukd;ZLupn;)V
    .locals 2

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lunb;->b:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    if-eqz p2, :cond_1

    .line 11
    .line 12
    :try_start_0
    iget-object p2, p0, Lunb;->h:Lune;

    .line 13
    .line 14
    invoke-virtual {p2, v0}, Lune;->b(Ljava/io/File;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-nez p2, :cond_0

    .line 19
    .line 20
    const/4 p2, 0x1

    .line 21
    invoke-virtual {p0, p1, p3, p2}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    sget-object p2, Lujt;->a:Lxin;

    .line 26
    .line 27
    :cond_1
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 32
    .line 33
    if-eqz p2, :cond_2

    .line 34
    .line 35
    const/4 p2, 0x0

    .line 36
    invoke-interface {p0, p1, p2}, Lumc;->c(Lukd;I)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    invoke-interface {p0, p1}, Lumc;->b(Lukd;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    monitor-exit v1

    .line 44
    return-void

    .line 45
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    throw p0

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    goto :goto_1
.end method

.method public final o(Ljava/util/List;)V
    .locals 39

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v3, p1

    .line 4
    .line 5
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_18

    .line 10
    .line 11
    const/4 v6, 0x0

    .line 12
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lung;

    .line 17
    .line 18
    invoke-virtual {v0}, Lung;->e()Lukd;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Luix;

    .line 23
    .line 24
    iget-object v7, v0, Luix;->a:Ljava/lang/String;

    .line 25
    .line 26
    :try_start_0
    iget-object v8, v1, Lunb;->b:Ljava/lang/Object;

    .line 27
    .line 28
    monitor-enter v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 29
    :try_start_1
    invoke-virtual {v1, v7}, Lunb;->d(Ljava/lang/String;)Lunk;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-virtual {v2}, Lunk;->a()V

    .line 34
    .line 35
    .line 36
    new-instance v0, Llpe;

    .line 37
    .line 38
    const/4 v9, 0x6

    .line 39
    invoke-direct {v0, v9}, Llpe;-><init>(I)V

    .line 40
    .line 41
    .line 42
    invoke-static {v3, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 43
    .line 44
    .line 45
    iget-object v0, v2, Lunk;->a:Ljava/lang/String;

    .line 46
    .line 47
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    const/4 v5, 0x0

    .line 52
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v10

    .line 56
    const/4 v11, 0x2

    .line 57
    const/4 v12, 0x1

    .line 58
    if-eqz v10, :cond_2

    .line 59
    .line 60
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v10

    .line 64
    check-cast v10, Lung;

    .line 65
    .line 66
    invoke-virtual {v10}, Lung;->e()Lukd;

    .line 67
    .line 68
    .line 69
    move-result-object v10

    .line 70
    invoke-virtual {v10, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v13

    .line 74
    if-nez v13, :cond_1

    .line 75
    .line 76
    move-object v13, v10

    .line 77
    check-cast v13, Luix;

    .line 78
    .line 79
    iget-object v13, v13, Luix;->a:Ljava/lang/String;

    .line 80
    .line 81
    if-eqz v5, :cond_0

    .line 82
    .line 83
    invoke-static {v13, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    if-nez v5, :cond_0

    .line 88
    .line 89
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 90
    .line 91
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 92
    .line 93
    const-string v4, "All files in the reservation block need to be in the same namespace. Found: %s, other: %s"

    .line 94
    .line 95
    new-array v5, v11, [Ljava/lang/Object;

    .line 96
    .line 97
    aput-object v13, v5, v6

    .line 98
    .line 99
    aput-object v0, v5, v12

    .line 100
    .line 101
    invoke-static {v3, v4, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw v2

    .line 109
    :cond_0
    move-object v5, v10

    .line 110
    goto :goto_0

    .line 111
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 112
    .line 113
    invoke-virtual {v10}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    const-string v3, "Found duplicate reservation for "

    .line 118
    .line 119
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    throw v0

    .line 127
    :cond_2
    new-instance v0, Llpe;

    .line 128
    .line 129
    const/4 v4, 0x7

    .line 130
    invoke-direct {v0, v4}, Llpe;-><init>(I)V

    .line 131
    .line 132
    .line 133
    invoke-static {v3, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v1}, Lunb;->i()Ljava/io/File;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v0}, Lukq;->a(Ljava/io/File;)J

    .line 141
    .line 142
    .line 143
    move-result-wide v4

    .line 144
    new-instance v13, Lunl;

    .line 145
    .line 146
    move-object v0, v13

    .line 147
    invoke-direct/range {v0 .. v5}, Lunl;-><init>(Lunb;Lunk;Ljava/util/List;J)V

    .line 148
    .line 149
    .line 150
    move-object v13, v0

    .line 151
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    const-wide/16 v3, 0x0

    .line 160
    .line 161
    if-eqz v2, :cond_14

    .line 162
    .line 163
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v2

    .line 167
    check-cast v2, Lung;

    .line 168
    .line 169
    invoke-virtual {v2}, Lung;->e()Lukd;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    move-object v10, v5

    .line 174
    check-cast v10, Luix;

    .line 175
    .line 176
    iget-object v10, v10, Luix;->a:Ljava/lang/String;

    .line 177
    .line 178
    new-instance v14, Lvmi;

    .line 179
    .line 180
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 181
    .line 182
    .line 183
    iput-object v5, v14, Lvmi;->a:Ljava/lang/Object;

    .line 184
    .line 185
    invoke-virtual {v1, v5}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 186
    .line 187
    .line 188
    move-result-object v15

    .line 189
    iput-object v15, v14, Lvmi;->c:Ljava/lang/Object;

    .line 190
    .line 191
    invoke-virtual {v1, v10}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 192
    .line 193
    .line 194
    move-result-object v15

    .line 195
    iput-object v15, v14, Lvmi;->e:Ljava/lang/Object;

    .line 196
    .line 197
    iget-object v15, v1, Lunb;->e:Lumc;

    .line 198
    .line 199
    iput-object v15, v14, Lvmi;->d:Ljava/lang/Object;

    .line 200
    .line 201
    iget-object v15, v1, Lunb;->g:Lujl;

    .line 202
    .line 203
    iput-object v15, v14, Lvmi;->f:Ljava/lang/Object;

    .line 204
    .line 205
    invoke-virtual {v14}, Lvmi;->a()Lumx;

    .line 206
    .line 207
    .line 208
    move-result-object v19

    .line 209
    invoke-virtual/range {v19 .. v19}, Lumx;->c()Lumb;

    .line 210
    .line 211
    .line 212
    move-result-object v14

    .line 213
    invoke-virtual {v2}, Lung;->c()J

    .line 214
    .line 215
    .line 216
    move-result-wide v15

    .line 217
    move/from16 v20, v6

    .line 218
    .line 219
    invoke-virtual {v14}, Lumb;->b()I

    .line 220
    .line 221
    .line 222
    move-result v6

    .line 223
    if-eq v6, v12, :cond_12

    .line 224
    .line 225
    if-eq v6, v11, :cond_12

    .line 226
    .line 227
    invoke-virtual {v1, v10}, Lunb;->d(Ljava/lang/String;)Lunk;

    .line 228
    .line 229
    .line 230
    move-result-object v5

    .line 231
    iget-wide v5, v5, Lunk;->b:J

    .line 232
    .line 233
    sget-object v10, Lujt;->a:Lxin;

    .line 234
    .line 235
    invoke-static {v5, v6}, Lulc;->c(J)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    iget-wide v14, v1, Lunb;->q:J

    .line 239
    .line 240
    invoke-static {v14, v15}, Lulc;->c(J)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    invoke-static {v13}, Lunb;->v(Lunl;)V

    .line 244
    .line 245
    .line 246
    const-string v10, "FileManager.java"

    .line 247
    .line 248
    invoke-virtual {v2}, Lung;->c()J

    .line 249
    .line 250
    .line 251
    move-result-wide v21

    .line 252
    invoke-virtual {v13}, Lunl;->b()J

    .line 253
    .line 254
    .line 255
    move-result-wide v16

    .line 256
    add-long v16, v16, v21

    .line 257
    .line 258
    sub-long v16, v16, v5

    .line 259
    .line 260
    cmp-long v18, v16, v3

    .line 261
    .line 262
    if-lez v18, :cond_3

    .line 263
    .line 264
    sget-object v18, Lujt;->a:Lxin;

    .line 265
    .line 266
    invoke-virtual/range {v18 .. v18}, Lxgw;->b()Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v18

    .line 270
    move-object/from16 v9, v18

    .line 271
    .line 272
    check-cast v9, Lxij;

    .line 273
    .line 274
    const-string v11, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 275
    .line 276
    move-wide/from16 v24, v3

    .line 277
    .line 278
    const-string v3, "checkNamespaceQuota"

    .line 279
    .line 280
    const/16 v4, 0x527

    .line 281
    .line 282
    invoke-interface {v9, v11, v3, v4, v10}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object v3

    .line 286
    check-cast v3, Lxij;

    .line 287
    .line 288
    const-string v4, "An extra %d bytes are needed to stay under namespace reservation quota for  %s, quota: %d"

    .line 289
    .line 290
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 291
    .line 292
    .line 293
    move-result-object v9

    .line 294
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 295
    .line 296
    .line 297
    move-result-object v10

    .line 298
    invoke-interface {v3, v4, v9, v2, v10}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    move-wide v3, v14

    .line 302
    move-wide/from16 v14, v16

    .line 303
    .line 304
    const/16 v17, 0x1

    .line 305
    .line 306
    const/16 v18, 0x1

    .line 307
    .line 308
    move-object/from16 v16, v2

    .line 309
    .line 310
    invoke-virtual/range {v13 .. v18}, Lunl;->e(JLung;II)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v13}, Lunl;->b()J

    .line 314
    .line 315
    .line 316
    move-result-wide v9

    .line 317
    add-long v9, v9, v21

    .line 318
    .line 319
    sub-long/2addr v9, v5

    .line 320
    cmp-long v9, v9, v24

    .line 321
    .line 322
    if-lez v9, :cond_4

    .line 323
    .line 324
    new-instance v0, Lujx;

    .line 325
    .line 326
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    new-instance v3, Ljava/lang/StringBuilder;

    .line 331
    .line 332
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 333
    .line 334
    .line 335
    const-string v4, "Not enough namespace quota ("

    .line 336
    .line 337
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 338
    .line 339
    .line 340
    invoke-virtual {v3, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 341
    .line 342
    .line 343
    const-string v4, ") for "

    .line 344
    .line 345
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 346
    .line 347
    .line 348
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 349
    .line 350
    .line 351
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    invoke-direct {v0, v2}, Lujx;-><init>(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    throw v0

    .line 359
    :cond_3
    move-wide/from16 v24, v3

    .line 360
    .line 361
    move-wide v3, v14

    .line 362
    :cond_4
    const-string v9, "FileManager.java"

    .line 363
    .line 364
    invoke-virtual {v2}, Lung;->c()J

    .line 365
    .line 366
    .line 367
    move-result-wide v10

    .line 368
    invoke-virtual {v13}, Lunl;->a()J

    .line 369
    .line 370
    .line 371
    move-result-wide v14

    .line 372
    add-long/2addr v14, v10

    .line 373
    sub-long/2addr v14, v3

    .line 374
    move-object/from16 p1, v0

    .line 375
    .line 376
    move/from16 v0, v20

    .line 377
    .line 378
    :goto_2
    cmp-long v16, v14, v24

    .line 379
    .line 380
    if-lez v16, :cond_5

    .line 381
    .line 382
    if-gt v0, v12, :cond_5

    .line 383
    .line 384
    sget-object v16, Lujt;->a:Lxin;

    .line 385
    .line 386
    invoke-virtual/range {v16 .. v16}, Lxgw;->b()Lxhu;

    .line 387
    .line 388
    .line 389
    move-result-object v16

    .line 390
    move-object/from16 v12, v16

    .line 391
    .line 392
    check-cast v12, Lxij;

    .line 393
    .line 394
    move/from16 v18, v0

    .line 395
    .line 396
    const-string v0, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 397
    .line 398
    move-wide/from16 v26, v5

    .line 399
    .line 400
    const-string v5, "checkGlobalQuota"

    .line 401
    .line 402
    const/16 v6, 0x542

    .line 403
    .line 404
    invoke-interface {v12, v0, v5, v6, v9}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object v0

    .line 408
    check-cast v0, Lxij;

    .line 409
    .line 410
    const-string v5, "An extra %d bytes are needed to stay under global quota for %s, quota: %d"

    .line 411
    .line 412
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 413
    .line 414
    .line 415
    move-result-object v6

    .line 416
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 417
    .line 418
    .line 419
    move-result-object v12

    .line 420
    invoke-interface {v0, v5, v6, v2, v12}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 421
    .line 422
    .line 423
    const/16 v17, 0x3

    .line 424
    .line 425
    move-object/from16 v16, v2

    .line 426
    .line 427
    invoke-virtual/range {v13 .. v18}, Lunl;->e(JLung;II)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {v13}, Lunl;->a()J

    .line 431
    .line 432
    .line 433
    move-result-wide v5

    .line 434
    add-long/2addr v5, v10

    .line 435
    sub-long v14, v5, v3

    .line 436
    .line 437
    add-int/lit8 v0, v18, 0x1

    .line 438
    .line 439
    move-wide/from16 v5, v26

    .line 440
    .line 441
    const/4 v12, 0x1

    .line 442
    goto :goto_2

    .line 443
    :cond_5
    move-wide/from16 v26, v5

    .line 444
    .line 445
    if-gtz v16, :cond_11

    .line 446
    .line 447
    const-string v0, "FileManager.java"

    .line 448
    .line 449
    invoke-virtual {v2}, Lung;->c()J

    .line 450
    .line 451
    .line 452
    move-result-wide v5

    .line 453
    invoke-virtual/range {v19 .. v19}, Lumx;->b()J

    .line 454
    .line 455
    .line 456
    move-result-wide v9

    .line 457
    sub-long/2addr v5, v9

    .line 458
    cmp-long v9, v5, v24

    .line 459
    .line 460
    if-lez v9, :cond_6

    .line 461
    .line 462
    invoke-virtual {v13}, Lunl;->d()J

    .line 463
    .line 464
    .line 465
    move-result-wide v9

    .line 466
    add-long v11, v9, v5

    .line 467
    .line 468
    sub-long v14, v11, v26

    .line 469
    .line 470
    cmp-long v11, v14, v24

    .line 471
    .line 472
    if-lez v11, :cond_6

    .line 473
    .line 474
    sget-object v11, Lujt;->a:Lxin;

    .line 475
    .line 476
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 477
    .line 478
    .line 479
    move-result-object v11

    .line 480
    check-cast v11, Lxij;

    .line 481
    .line 482
    const-string v12, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 483
    .line 484
    move-object/from16 v16, v2

    .line 485
    .line 486
    const-string v2, "checkActualSizeAgainstNamespaceQuota"

    .line 487
    .line 488
    move-wide/from16 v28, v5

    .line 489
    .line 490
    const/16 v5, 0x560

    .line 491
    .line 492
    invoke-interface {v11, v12, v2, v5, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    move-object/from16 v30, v2

    .line 497
    .line 498
    check-cast v30, Lxij;

    .line 499
    .line 500
    const-string v31, "An extra %d bytes are needed to stay under actual usage quota, total used: %d, namespace quota: %d, requested: %d"

    .line 501
    .line 502
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 503
    .line 504
    .line 505
    move-result-object v32

    .line 506
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 507
    .line 508
    .line 509
    move-result-object v33

    .line 510
    invoke-static/range {v26 .. v27}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 511
    .line 512
    .line 513
    move-result-object v34

    .line 514
    invoke-static/range {v28 .. v29}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 515
    .line 516
    .line 517
    move-result-object v35

    .line 518
    invoke-interface/range {v30 .. v35}, Lxij;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 519
    .line 520
    .line 521
    const/16 v17, 0x2

    .line 522
    .line 523
    const/16 v18, 0x0

    .line 524
    .line 525
    invoke-virtual/range {v13 .. v18}, Lunl;->e(JLung;II)V

    .line 526
    .line 527
    .line 528
    invoke-virtual {v13}, Lunl;->d()J

    .line 529
    .line 530
    .line 531
    move-result-wide v5

    .line 532
    add-long v5, v5, v28

    .line 533
    .line 534
    sub-long v5, v5, v26

    .line 535
    .line 536
    cmp-long v2, v5, v24

    .line 537
    .line 538
    if-lez v2, :cond_7

    .line 539
    .line 540
    sget-object v2, Lujt;->a:Lxin;

    .line 541
    .line 542
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    check-cast v2, Lxij;

    .line 547
    .line 548
    const-string v9, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 549
    .line 550
    const-string v10, "checkActualSizeAgainstNamespaceQuota"

    .line 551
    .line 552
    const/16 v11, 0x56f

    .line 553
    .line 554
    invoke-interface {v2, v9, v10, v11, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    check-cast v0, Lxij;

    .line 559
    .line 560
    const-string v2, "Extra space needed is still needed for namespace, this should not happen: %d"

    .line 561
    .line 562
    invoke-interface {v0, v2, v5, v6}, Lxij;->v(Ljava/lang/String;J)V

    .line 563
    .line 564
    .line 565
    goto :goto_3

    .line 566
    :cond_6
    move-object/from16 v16, v2

    .line 567
    .line 568
    :cond_7
    :goto_3
    const-string v0, "FileManager.java"

    .line 569
    .line 570
    invoke-virtual/range {v16 .. v16}, Lung;->c()J

    .line 571
    .line 572
    .line 573
    move-result-wide v5

    .line 574
    invoke-virtual/range {v19 .. v19}, Lumx;->b()J

    .line 575
    .line 576
    .line 577
    move-result-wide v9

    .line 578
    sub-long v9, v5, v9

    .line 579
    .line 580
    cmp-long v2, v9, v24

    .line 581
    .line 582
    if-lez v2, :cond_9

    .line 583
    .line 584
    invoke-virtual {v13}, Lunl;->c()J

    .line 585
    .line 586
    .line 587
    move-result-wide v11

    .line 588
    add-long v14, v11, v9

    .line 589
    .line 590
    sub-long/2addr v14, v3

    .line 591
    move/from16 v2, v20

    .line 592
    .line 593
    :goto_4
    cmp-long v17, v14, v24

    .line 594
    .line 595
    if-lez v17, :cond_8

    .line 596
    .line 597
    move-wide/from16 v28, v5

    .line 598
    .line 599
    const/4 v5, 0x1

    .line 600
    if-gt v2, v5, :cond_8

    .line 601
    .line 602
    sget-object v5, Lujt;->a:Lxin;

    .line 603
    .line 604
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object v5

    .line 608
    check-cast v5, Lxij;

    .line 609
    .line 610
    const-string v6, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 611
    .line 612
    move/from16 v18, v2

    .line 613
    .line 614
    const-string v2, "checkActualSizeAgainstGlobalQuota"

    .line 615
    .line 616
    move-wide/from16 v30, v9

    .line 617
    .line 618
    const/16 v9, 0x589

    .line 619
    .line 620
    invoke-interface {v5, v6, v2, v9, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 621
    .line 622
    .line 623
    move-result-object v2

    .line 624
    move-object/from16 v32, v2

    .line 625
    .line 626
    check-cast v32, Lxij;

    .line 627
    .line 628
    const-string v33, "An extra %d bytes are needed to stay under actual usage quota, total used: %d, quota: %d, requested: %d"

    .line 629
    .line 630
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 631
    .line 632
    .line 633
    move-result-object v34

    .line 634
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 635
    .line 636
    .line 637
    move-result-object v35

    .line 638
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 639
    .line 640
    .line 641
    move-result-object v36

    .line 642
    invoke-static/range {v30 .. v31}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 643
    .line 644
    .line 645
    move-result-object v37

    .line 646
    invoke-interface/range {v32 .. v37}, Lxij;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 647
    .line 648
    .line 649
    const/16 v17, 0x3

    .line 650
    .line 651
    invoke-virtual/range {v13 .. v18}, Lunl;->e(JLung;II)V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v13}, Lunl;->a()J

    .line 655
    .line 656
    .line 657
    move-result-wide v5

    .line 658
    add-long v5, v5, v28

    .line 659
    .line 660
    sub-long v14, v5, v3

    .line 661
    .line 662
    add-int/lit8 v2, v18, 0x1

    .line 663
    .line 664
    move-wide/from16 v5, v28

    .line 665
    .line 666
    move-wide/from16 v9, v30

    .line 667
    .line 668
    goto :goto_4

    .line 669
    :cond_8
    if-lez v17, :cond_9

    .line 670
    .line 671
    sget-object v2, Lujt;->a:Lxin;

    .line 672
    .line 673
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 674
    .line 675
    .line 676
    move-result-object v2

    .line 677
    check-cast v2, Lxij;

    .line 678
    .line 679
    const-string v5, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 680
    .line 681
    const-string v6, "checkActualSizeAgainstGlobalQuota"

    .line 682
    .line 683
    const/16 v9, 0x599

    .line 684
    .line 685
    invoke-interface {v2, v5, v6, v9, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 686
    .line 687
    .line 688
    move-result-object v0

    .line 689
    check-cast v0, Lxij;

    .line 690
    .line 691
    const-string v2, "Extra space needed is still needed for all namespaces, this should not happen: %d"

    .line 692
    .line 693
    invoke-interface {v0, v2, v14, v15}, Lxij;->v(Ljava/lang/String;J)V

    .line 694
    .line 695
    .line 696
    :cond_9
    const-string v0, "FileManager.java"

    .line 697
    .line 698
    invoke-virtual/range {v16 .. v16}, Lung;->c()J

    .line 699
    .line 700
    .line 701
    move-result-wide v5

    .line 702
    iget-wide v9, v13, Lunl;->g:J

    .line 703
    .line 704
    sub-long v9, v5, v9

    .line 705
    .line 706
    iget-wide v11, v13, Lunl;->h:J

    .line 707
    .line 708
    add-long/2addr v9, v11

    .line 709
    move-wide v14, v9

    .line 710
    move/from16 v2, v20

    .line 711
    .line 712
    :goto_5
    cmp-long v9, v14, v24

    .line 713
    .line 714
    if-lez v9, :cond_a

    .line 715
    .line 716
    const/4 v10, 0x1

    .line 717
    if-gt v2, v10, :cond_a

    .line 718
    .line 719
    sget-object v9, Lujt;->a:Lxin;

    .line 720
    .line 721
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 722
    .line 723
    .line 724
    move-result-object v9

    .line 725
    check-cast v9, Lxij;

    .line 726
    .line 727
    const-string v10, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 728
    .line 729
    const-string v11, "checkDiskSpace"

    .line 730
    .line 731
    const/16 v12, 0x5ab

    .line 732
    .line 733
    invoke-interface {v9, v10, v11, v12, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 734
    .line 735
    .line 736
    move-result-object v9

    .line 737
    check-cast v9, Lxij;

    .line 738
    .line 739
    const-string v10, "An extra %d bytes are needed to fit within disk space"

    .line 740
    .line 741
    invoke-interface {v9, v10, v14, v15}, Lxij;->v(Ljava/lang/String;J)V

    .line 742
    .line 743
    .line 744
    const/16 v17, 0x3

    .line 745
    .line 746
    move/from16 v18, v2

    .line 747
    .line 748
    invoke-virtual/range {v13 .. v18}, Lunl;->e(JLung;II)V

    .line 749
    .line 750
    .line 751
    iget-wide v9, v13, Lunl;->g:J

    .line 752
    .line 753
    sub-long v9, v5, v9

    .line 754
    .line 755
    iget-wide v11, v13, Lunl;->h:J

    .line 756
    .line 757
    add-long v14, v9, v11

    .line 758
    .line 759
    add-int/lit8 v2, v18, 0x1

    .line 760
    .line 761
    goto :goto_5

    .line 762
    :cond_a
    if-gtz v9, :cond_10

    .line 763
    .line 764
    invoke-virtual/range {v16 .. v16}, Lung;->e()Lukd;

    .line 765
    .line 766
    .line 767
    move-result-object v0

    .line 768
    iget-object v2, v13, Lunl;->f:Luni;

    .line 769
    .line 770
    invoke-virtual/range {v16 .. v16}, Lung;->e()Lukd;

    .line 771
    .line 772
    .line 773
    move-result-object v5

    .line 774
    invoke-virtual/range {v16 .. v16}, Lung;->f()I

    .line 775
    .line 776
    .line 777
    move-result v6

    .line 778
    invoke-virtual/range {v16 .. v16}, Lung;->b()I

    .line 779
    .line 780
    .line 781
    move-result v9

    .line 782
    invoke-virtual/range {v16 .. v16}, Lung;->c()J

    .line 783
    .line 784
    .line 785
    move-result-wide v10

    .line 786
    iget-object v12, v2, Luni;->b:Ljava/util/Map;

    .line 787
    .line 788
    monitor-enter v12
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 789
    :try_start_2
    invoke-interface {v12, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 790
    .line 791
    .line 792
    move-result-object v14

    .line 793
    check-cast v14, Lunj;

    .line 794
    .line 795
    if-nez v14, :cond_b

    .line 796
    .line 797
    sget-object v14, Luni;->a:Lumb;

    .line 798
    .line 799
    new-instance v28, Lunj;

    .line 800
    .line 801
    move-object v15, v14

    .line 802
    check-cast v15, Lulu;

    .line 803
    .line 804
    move-object/from16 v17, v14

    .line 805
    .line 806
    iget-wide v14, v15, Lulu;->b:J

    .line 807
    .line 808
    move-object/from16 v29, v5

    .line 809
    .line 810
    move-object/from16 v5, v17

    .line 811
    .line 812
    check-cast v5, Lulu;

    .line 813
    .line 814
    iget v5, v5, Lulu;->c:I

    .line 815
    .line 816
    move/from16 v32, v5

    .line 817
    .line 818
    move-object/from16 v5, v17

    .line 819
    .line 820
    check-cast v5, Lulu;

    .line 821
    .line 822
    iget v5, v5, Lulu;->d:I

    .line 823
    .line 824
    move/from16 v33, v5

    .line 825
    .line 826
    move-object/from16 v5, v17

    .line 827
    .line 828
    check-cast v5, Lulu;

    .line 829
    .line 830
    move-wide/from16 v30, v14

    .line 831
    .line 832
    iget-wide v14, v5, Lulu;->e:J

    .line 833
    .line 834
    move-object/from16 v5, v17

    .line 835
    .line 836
    check-cast v5, Lulu;

    .line 837
    .line 838
    iget-object v5, v5, Lulu;->f:Ljava/lang/String;

    .line 839
    .line 840
    move-object/from16 v36, v5

    .line 841
    .line 842
    move-object/from16 v5, v17

    .line 843
    .line 844
    check-cast v5, Lulu;

    .line 845
    .line 846
    iget-object v5, v5, Lulu;->a:Luld;

    .line 847
    .line 848
    move-object/from16 v37, v5

    .line 849
    .line 850
    move-object/from16 v5, v17

    .line 851
    .line 852
    check-cast v5, Lulu;

    .line 853
    .line 854
    iget v5, v5, Lulu;->g:I

    .line 855
    .line 856
    move/from16 v38, v5

    .line 857
    .line 858
    move-wide/from16 v34, v14

    .line 859
    .line 860
    invoke-direct/range {v28 .. v38}, Lunj;-><init>(Lukd;JIIJLjava/lang/String;Luld;I)V

    .line 861
    .line 862
    .line 863
    move-object/from16 v14, v28

    .line 864
    .line 865
    move-object/from16 v5, v29

    .line 866
    .line 867
    invoke-interface {v12, v5, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 868
    .line 869
    .line 870
    :cond_b
    monitor-exit v12
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 871
    :try_start_3
    iget v5, v14, Lunj;->c:I

    .line 872
    .line 873
    if-eq v6, v5, :cond_c

    .line 874
    .line 875
    iput v6, v14, Lunj;->c:I

    .line 876
    .line 877
    invoke-virtual {v14}, Lunj;->a()V

    .line 878
    .line 879
    .line 880
    :cond_c
    iget v5, v14, Lunj;->d:I

    .line 881
    .line 882
    if-eq v9, v5, :cond_d

    .line 883
    .line 884
    iput v9, v14, Lunj;->d:I

    .line 885
    .line 886
    invoke-virtual {v14}, Lunj;->a()V

    .line 887
    .line 888
    .line 889
    :cond_d
    iget-wide v5, v14, Lunj;->b:J

    .line 890
    .line 891
    cmp-long v5, v10, v5

    .line 892
    .line 893
    if-eqz v5, :cond_e

    .line 894
    .line 895
    iput-wide v10, v14, Lunj;->b:J

    .line 896
    .line 897
    invoke-virtual {v14}, Lunj;->a()V

    .line 898
    .line 899
    .line 900
    :cond_e
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 901
    .line 902
    .line 903
    move-result-wide v5

    .line 904
    iget-wide v9, v14, Lunj;->e:J

    .line 905
    .line 906
    cmp-long v9, v5, v9

    .line 907
    .line 908
    if-eqz v9, :cond_f

    .line 909
    .line 910
    iput-wide v5, v14, Lunj;->e:J

    .line 911
    .line 912
    invoke-virtual {v14}, Lunj;->a()V

    .line 913
    .line 914
    .line 915
    :cond_f
    new-instance v5, Lvmi;

    .line 916
    .line 917
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 918
    .line 919
    .line 920
    iput-object v0, v5, Lvmi;->a:Ljava/lang/Object;

    .line 921
    .line 922
    iget-object v6, v13, Lunl;->a:Lunb;

    .line 923
    .line 924
    invoke-virtual {v6, v0}, Lunb;->g(Lukd;)Ljava/io/File;

    .line 925
    .line 926
    .line 927
    move-result-object v9

    .line 928
    iput-object v9, v5, Lvmi;->c:Ljava/lang/Object;

    .line 929
    .line 930
    move-object v9, v0

    .line 931
    check-cast v9, Luix;

    .line 932
    .line 933
    iget-object v9, v9, Luix;->a:Ljava/lang/String;

    .line 934
    .line 935
    invoke-virtual {v6, v9}, Lunb;->b(Ljava/lang/String;)Lujf;

    .line 936
    .line 937
    .line 938
    move-result-object v9

    .line 939
    iput-object v9, v5, Lvmi;->e:Ljava/lang/Object;

    .line 940
    .line 941
    iput-object v2, v5, Lvmi;->d:Ljava/lang/Object;

    .line 942
    .line 943
    iget-object v2, v6, Lunb;->g:Lujl;

    .line 944
    .line 945
    iput-object v2, v5, Lvmi;->f:Ljava/lang/Object;

    .line 946
    .line 947
    invoke-virtual {v5}, Lvmi;->a()Lumx;

    .line 948
    .line 949
    .line 950
    move-result-object v2

    .line 951
    iget-object v5, v13, Lunl;->e:Ljava/util/Map;

    .line 952
    .line 953
    invoke-interface {v5, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 954
    .line 955
    .line 956
    iget-object v5, v13, Lunl;->d:Ljava/util/Map;

    .line 957
    .line 958
    invoke-interface {v5, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 959
    .line 960
    .line 961
    iget-wide v5, v13, Lunl;->h:J

    .line 962
    .line 963
    invoke-virtual/range {v16 .. v16}, Lung;->c()J

    .line 964
    .line 965
    .line 966
    move-result-wide v9

    .line 967
    invoke-virtual {v2}, Lumx;->b()J

    .line 968
    .line 969
    .line 970
    move-result-wide v11

    .line 971
    sub-long/2addr v9, v11

    .line 972
    move-wide/from16 v11, v24

    .line 973
    .line 974
    invoke-static {v11, v12, v9, v10}, Ljava/lang/Math;->max(JJ)J

    .line 975
    .line 976
    .line 977
    move-result-wide v9

    .line 978
    add-long/2addr v5, v9

    .line 979
    iput-wide v5, v13, Lunl;->h:J

    .line 980
    .line 981
    sget-object v0, Lujt;->a:Lxin;

    .line 982
    .line 983
    invoke-virtual {v13}, Lunl;->d()J

    .line 984
    .line 985
    .line 986
    move-result-wide v5

    .line 987
    invoke-static {v5, v6}, Lulc;->c(J)Ljava/lang/String;

    .line 988
    .line 989
    .line 990
    invoke-virtual {v13}, Lunl;->b()J

    .line 991
    .line 992
    .line 993
    move-result-wide v5

    .line 994
    invoke-static {v5, v6}, Lulc;->c(J)Ljava/lang/String;

    .line 995
    .line 996
    .line 997
    invoke-static/range {v26 .. v27}, Lulc;->c(J)Ljava/lang/String;

    .line 998
    .line 999
    .line 1000
    invoke-static {v3, v4}, Lulc;->c(J)Ljava/lang/String;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 1001
    .line 1002
    .line 1003
    goto :goto_7

    .line 1004
    :goto_6
    :try_start_4
    monitor-exit v12
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 1005
    :try_start_5
    throw v0

    .line 1006
    :catchall_0
    move-exception v0

    .line 1007
    goto :goto_6

    .line 1008
    :cond_10
    new-instance v0, Lujy;

    .line 1009
    .line 1010
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1011
    .line 1012
    const-string v3, "Not enough available space (%d) for reservation of %d bytes."

    .line 1013
    .line 1014
    iget-wide v9, v13, Lunl;->g:J

    .line 1015
    .line 1016
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v4

    .line 1020
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v5

    .line 1024
    const/4 v6, 0x2

    .line 1025
    new-array v6, v6, [Ljava/lang/Object;

    .line 1026
    .line 1027
    aput-object v4, v6, v20

    .line 1028
    .line 1029
    const/16 v21, 0x1

    .line 1030
    .line 1031
    aput-object v5, v6, v21

    .line 1032
    .line 1033
    invoke-static {v2, v3, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v2

    .line 1037
    invoke-direct {v0, v2}, Lujy;-><init>(Ljava/lang/String;)V

    .line 1038
    .line 1039
    .line 1040
    throw v0

    .line 1041
    :cond_11
    move-object/from16 v16, v2

    .line 1042
    .line 1043
    new-instance v0, Lujx;

    .line 1044
    .line 1045
    invoke-static/range {v16 .. v16}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v2

    .line 1049
    new-instance v5, Ljava/lang/StringBuilder;

    .line 1050
    .line 1051
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 1052
    .line 1053
    .line 1054
    const-string v6, "Not enough global quota ("

    .line 1055
    .line 1056
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1057
    .line 1058
    .line 1059
    invoke-virtual {v5, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 1060
    .line 1061
    .line 1062
    const-string v3, ") for "

    .line 1063
    .line 1064
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1065
    .line 1066
    .line 1067
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1068
    .line 1069
    .line 1070
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v2

    .line 1074
    invoke-direct {v0, v2}, Lujx;-><init>(Ljava/lang/String;)V

    .line 1075
    .line 1076
    .line 1077
    throw v0

    .line 1078
    :cond_12
    move-object/from16 p1, v0

    .line 1079
    .line 1080
    invoke-virtual {v14}, Lumb;->e()J

    .line 1081
    .line 1082
    .line 1083
    move-result-wide v2

    .line 1084
    cmp-long v0, v15, v2

    .line 1085
    .line 1086
    if-nez v0, :cond_13

    .line 1087
    .line 1088
    sget-object v0, Lujt;->a:Lxin;

    .line 1089
    .line 1090
    :goto_7
    move-object/from16 v0, p1

    .line 1091
    .line 1092
    move/from16 v6, v20

    .line 1093
    .line 1094
    const/4 v11, 0x2

    .line 1095
    const/4 v12, 0x1

    .line 1096
    goto/16 :goto_1

    .line 1097
    .line 1098
    :cond_13
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1099
    .line 1100
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1101
    .line 1102
    const-string v6, "File %s is already reserved with a different size of %d, new size: %d"

    .line 1103
    .line 1104
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v2

    .line 1108
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v3

    .line 1112
    const/4 v9, 0x3

    .line 1113
    new-array v9, v9, [Ljava/lang/Object;

    .line 1114
    .line 1115
    aput-object v5, v9, v20

    .line 1116
    .line 1117
    const/16 v21, 0x1

    .line 1118
    .line 1119
    aput-object v2, v9, v21

    .line 1120
    .line 1121
    const/16 v23, 0x2

    .line 1122
    .line 1123
    aput-object v3, v9, v23

    .line 1124
    .line 1125
    invoke-static {v4, v6, v9}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1126
    .line 1127
    .line 1128
    move-result-object v2

    .line 1129
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1130
    .line 1131
    .line 1132
    throw v0

    .line 1133
    :cond_14
    move-wide v11, v3

    .line 1134
    const-string v0, "FileManager.java"

    .line 1135
    .line 1136
    iget-object v2, v13, Lunl;->c:Ljava/util/List;

    .line 1137
    .line 1138
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v3

    .line 1142
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1143
    .line 1144
    .line 1145
    move-result v4

    .line 1146
    if-eqz v4, :cond_15

    .line 1147
    .line 1148
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1149
    .line 1150
    .line 1151
    move-result-object v4

    .line 1152
    check-cast v4, Lumx;

    .line 1153
    .line 1154
    invoke-virtual {v4}, Lumx;->b()J

    .line 1155
    .line 1156
    .line 1157
    move-result-wide v5

    .line 1158
    add-long/2addr v11, v5

    .line 1159
    iget-object v4, v4, Lumx;->a:Lukd;

    .line 1160
    .line 1161
    sget-object v5, Lupn;->c:Lupn;

    .line 1162
    .line 1163
    const/4 v10, 0x1

    .line 1164
    invoke-virtual {v1, v4, v5, v10}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 1165
    .line 1166
    .line 1167
    goto :goto_8

    .line 1168
    :cond_15
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 1169
    .line 1170
    .line 1171
    move-result v3

    .line 1172
    if-nez v3, :cond_16

    .line 1173
    .line 1174
    sget-object v3, Lujt;->a:Lxin;

    .line 1175
    .line 1176
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1177
    .line 1178
    .line 1179
    move-result-object v3

    .line 1180
    check-cast v3, Lxij;

    .line 1181
    .line 1182
    const-string v4, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 1183
    .line 1184
    const-string v5, "commitReservation"

    .line 1185
    .line 1186
    const/16 v6, 0x4bb

    .line 1187
    .line 1188
    invoke-interface {v3, v4, v5, v6, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1189
    .line 1190
    .line 1191
    move-result-object v0

    .line 1192
    check-cast v0, Lxij;

    .line 1193
    .line 1194
    const-string v3, "%d files were deleted to commit the reservation, total size: %d bytes"

    .line 1195
    .line 1196
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1197
    .line 1198
    .line 1199
    move-result v2

    .line 1200
    invoke-interface {v0, v3, v2, v11, v12}, Lxij;->A(Ljava/lang/String;IJ)V

    .line 1201
    .line 1202
    .line 1203
    :cond_16
    sget-object v0, Lujt;->a:Lxin;

    .line 1204
    .line 1205
    invoke-static {v13}, Lunb;->v(Lunl;)V

    .line 1206
    .line 1207
    .line 1208
    iget-object v0, v13, Lunl;->b:Ljava/util/List;

    .line 1209
    .line 1210
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1211
    .line 1212
    .line 1213
    move-result-object v0

    .line 1214
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 1215
    .line 1216
    .line 1217
    move-result v2

    .line 1218
    if-eqz v2, :cond_17

    .line 1219
    .line 1220
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1221
    .line 1222
    .line 1223
    move-result-object v2

    .line 1224
    check-cast v2, Lung;

    .line 1225
    .line 1226
    iget-object v3, v1, Lunb;->e:Lumc;

    .line 1227
    .line 1228
    invoke-virtual {v2}, Lung;->e()Lukd;

    .line 1229
    .line 1230
    .line 1231
    move-result-object v4

    .line 1232
    invoke-virtual {v2}, Lung;->f()I

    .line 1233
    .line 1234
    .line 1235
    move-result v5

    .line 1236
    invoke-virtual {v2}, Lung;->b()I

    .line 1237
    .line 1238
    .line 1239
    move-result v6

    .line 1240
    invoke-virtual {v2}, Lung;->c()J

    .line 1241
    .line 1242
    .line 1243
    move-result-wide v9

    .line 1244
    new-instance v2, Landroid/content/ContentValues;

    .line 1245
    .line 1246
    const/4 v11, 0x6

    .line 1247
    invoke-direct {v2, v11}, Landroid/content/ContentValues;-><init>(I)V

    .line 1248
    .line 1249
    .line 1250
    const-string v12, "namespace"

    .line 1251
    .line 1252
    move-object v13, v4

    .line 1253
    check-cast v13, Luix;

    .line 1254
    .line 1255
    iget-object v13, v13, Luix;->a:Ljava/lang/String;

    .line 1256
    .line 1257
    invoke-virtual {v2, v12, v13}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 1258
    .line 1259
    .line 1260
    const-string v12, "name"

    .line 1261
    .line 1262
    move-object v13, v4

    .line 1263
    check-cast v13, Luix;

    .line 1264
    .line 1265
    iget-object v13, v13, Luix;->b:Ljava/lang/String;

    .line 1266
    .line 1267
    invoke-virtual {v2, v12, v13}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 1268
    .line 1269
    .line 1270
    const-string v12, "gc_priority"

    .line 1271
    .line 1272
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1273
    .line 1274
    .line 1275
    move-result-object v5

    .line 1276
    invoke-virtual {v2, v12, v5}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 1277
    .line 1278
    .line 1279
    const-string v5, "reservation_state"

    .line 1280
    .line 1281
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1282
    .line 1283
    .line 1284
    move-result-object v6

    .line 1285
    invoke-virtual {v2, v5, v6}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 1286
    .line 1287
    .line 1288
    const-string v5, "reserved_size"

    .line 1289
    .line 1290
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1291
    .line 1292
    .line 1293
    move-result-object v6

    .line 1294
    invoke-virtual {v2, v5, v6}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 1295
    .line 1296
    .line 1297
    const-string v5, "last_access_millis"

    .line 1298
    .line 1299
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 1300
    .line 1301
    .line 1302
    move-result-wide v9

    .line 1303
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1304
    .line 1305
    .line 1306
    move-result-object v6

    .line 1307
    invoke-virtual {v2, v5, v6}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 1308
    .line 1309
    .line 1310
    check-cast v3, Lumr;

    .line 1311
    .line 1312
    invoke-virtual {v3, v4, v2}, Lumr;->e(Lukd;Landroid/content/ContentValues;)V

    .line 1313
    .line 1314
    .line 1315
    goto :goto_9

    .line 1316
    :cond_17
    monitor-exit v8

    .line 1317
    :cond_18
    return-void

    .line 1318
    :goto_a
    monitor-exit v8
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 1319
    :try_start_6
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 1320
    :catchall_1
    move-exception v0

    .line 1321
    goto :goto_a

    .line 1322
    :catchall_2
    move-exception v0

    .line 1323
    iget-object v1, v1, Lunb;->m:Lucg;

    .line 1324
    .line 1325
    new-instance v2, Lugu;

    .line 1326
    .line 1327
    const/4 v3, 0x4

    .line 1328
    invoke-direct {v2, v7, v0, v3}, Lugu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1329
    .line 1330
    .line 1331
    invoke-virtual {v1, v2}, Lucg;->r(Luen;)V

    .line 1332
    .line 1333
    .line 1334
    throw v0
.end method

.method public final p(Lukd;Ljava/lang/String;)V
    .locals 2

    .line 1
    new-instance v0, Landroid/content/ContentValues;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Landroid/content/ContentValues;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "source"

    .line 8
    .line 9
    invoke-virtual {v0, v1, p2}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 13
    .line 14
    check-cast p0, Lumr;

    .line 15
    .line 16
    invoke-virtual {p0, p1, v0}, Lumr;->e(Lukd;Landroid/content/ContentValues;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final q(Lukd;Luld;)V
    .locals 3

    .line 1
    new-instance v0, Landroid/content/ContentValues;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Landroid/content/ContentValues;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "superpack_name"

    .line 8
    .line 9
    invoke-virtual {p2}, Luld;->b()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v0, v1, v2}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p2}, Luld;->a()I

    .line 17
    .line 18
    .line 19
    move-result p2

    .line 20
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    const-string v1, "superpack_version"

    .line 25
    .line 26
    invoke-virtual {v0, v1, p2}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 27
    .line 28
    .line 29
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 30
    .line 31
    check-cast p0, Lumr;

    .line 32
    .line 33
    invoke-virtual {p0, p1, v0}, Lumr;->e(Lukd;Landroid/content/ContentValues;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final r(Lukd;Lupn;Z)Z
    .locals 7

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    invoke-virtual {p1}, Lukd;->b()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0, v1}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {p1}, Lukd;->a()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lunb;->h:Lune;

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Lune;->b(Ljava/io/File;)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    const/4 v2, 0x1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    sget-object v1, Lujt;->a:Lxin;

    .line 28
    .line 29
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lxij;

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/micore/superpacks/gc/FileManager"

    .line 36
    .line 37
    const-string v4, "deleteFile"

    .line 38
    .line 39
    const/16 v5, 0x35e

    .line 40
    .line 41
    const-string v6, "FileManager.java"

    .line 42
    .line 43
    invoke-interface {v1, v3, v4, v5, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    check-cast v1, Lxij;

    .line 48
    .line 49
    invoke-virtual {p1}, Lukd;->b()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-static {v0}, Lulc;->e(Ljava/io/File;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    sget-object v5, Lulc;->b:Ljava/lang/Object;

    .line 58
    .line 59
    monitor-enter v5

    .line 60
    :try_start_0
    sget-object v6, Lulc;->a:Ljava/util/Set;

    .line 61
    .line 62
    invoke-interface {v6, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 67
    if-ne v2, v3, :cond_0

    .line 68
    .line 69
    const-string v4, "redacted"

    .line 70
    .line 71
    :cond_0
    const-string v3, "Deleting referenced file %s!"

    .line 72
    .line 73
    invoke-interface {v1, v3, v4}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :goto_0
    :try_start_1
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    throw p0

    .line 79
    :catchall_0
    move-exception p0

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    :goto_1
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    const/4 v3, 0x0

    .line 86
    if-eqz v1, :cond_2

    .line 87
    .line 88
    iget-object v1, p0, Lunb;->g:Lujl;

    .line 89
    .line 90
    invoke-virtual {p1}, Lukd;->b()Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v1, v4, v0, p2}, Lujl;->b(Ljava/lang/String;Ljava/io/File;Lupn;)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    iget-object v0, p0, Lunb;->m:Lucg;

    .line 101
    .line 102
    new-instance v1, Luil;

    .line 103
    .line 104
    const/4 v3, 0x2

    .line 105
    invoke-direct {v1, p0, p1, p2, v3}, Luil;-><init>(Lunb;Lukd;Lupn;I)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v0, v1}, Lucg;->r(Luen;)V

    .line 109
    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_2
    move v2, v3

    .line 113
    :goto_2
    if-eqz p3, :cond_3

    .line 114
    .line 115
    iget-object p0, p0, Lunb;->e:Lumc;

    .line 116
    .line 117
    invoke-interface {p0, p1}, Lumc;->b(Lukd;)V

    .line 118
    .line 119
    .line 120
    :cond_3
    return v2
.end method

.method public final s(Ljava/lang/String;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lunb;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lunb;->d:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lunk;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    iget-boolean p0, p0, Lunk;->c:Z

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p1, 0x1

    .line 20
    :cond_0
    monitor-exit v0

    .line 21
    return p1

    .line 22
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    throw p0

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    goto :goto_0
.end method

.method public final t(Ljava/util/List;Lupn;)I
    .locals 3

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lukd;

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    invoke-virtual {p0, v1, p2, v2}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    add-int/lit8 v0, v0, 0x1

    .line 26
    .line 27
    :cond_0
    goto :goto_0

    .line 28
    :cond_1
    return v0
.end method

.method public final u(Lukd;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    sget-object v1, Lupn;->i:Lupn;

    .line 3
    .line 4
    invoke-virtual {p0, p1, v0, v1}, Lunb;->n(Lukd;ZLupn;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
