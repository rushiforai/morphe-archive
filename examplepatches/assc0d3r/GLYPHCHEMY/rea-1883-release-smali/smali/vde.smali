.class public abstract Lvde;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic c:I = 0x0

.field private static final d:Ljava/lang/Object;

.field private static volatile e:Lvdd; = null

.field private static volatile f:Z = false

.field private static final g:Lvdn;

.field private static final h:Ljava/util/concurrent/atomic/AtomicInteger;


# instance fields
.field final a:Ljava/lang/String;

.field final b:Lysr;

.field private i:Ljava/lang/Object;

.field private volatile j:I

.field private volatile k:Ljava/lang/Object;

.field private volatile l:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lvde;->d:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lvdn;

    .line 14
    .line 15
    invoke-direct {v0}, Lvdn;-><init>()V

    .line 16
    .line 17
    .line 18
    sput-object v0, Lvde;->g:Lvdn;

    .line 19
    .line 20
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 21
    .line 22
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lvde;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Lysr;Ljava/lang/String;Ljava/lang/Object;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lvde;->j:I

    .line 6
    .line 7
    iget-object v0, p1, Lysr;->c:Ljava/lang/Object;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iput-object p1, p0, Lvde;->b:Lysr;

    .line 12
    .line 13
    iput-object p2, p0, Lvde;->a:Ljava/lang/String;

    .line 14
    .line 15
    iput-object p3, p0, Lvde;->i:Ljava/lang/Object;

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    iput-boolean p1, p0, Lvde;->l:Z

    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    const-string p1, "Must pass a valid SharedPreferences file name or ContentProvider URI"

    .line 24
    .line 25
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public static e()V
    .locals 1

    .line 1
    sget-object v0, Lvde;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static f(Landroid/content/Context;)V
    .locals 5

    .line 1
    sget-object v0, Lvde;->e:Lvdd;

    .line 2
    .line 3
    if-nez v0, :cond_7

    .line 4
    .line 5
    if-eqz p0, :cond_7

    .line 6
    .line 7
    sget-object v0, Lvde;->d:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    sget-object v1, Lvde;->e:Lvdd;

    .line 11
    .line 12
    if-nez v1, :cond_6

    .line 13
    .line 14
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 15
    :try_start_1
    sget-object v1, Lvde;->e:Lvdd;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    move-object p0, v2

    .line 24
    :cond_0
    if-eqz v1, :cond_4

    .line 25
    .line 26
    iget-object v1, v1, Lvdd;->a:Landroid/content/Context;

    .line 27
    .line 28
    if-eq v1, p0, :cond_5

    .line 29
    .line 30
    sget-object v1, Lvco;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 31
    .line 32
    invoke-interface {v1}, Ljava/util/concurrent/ConcurrentMap;->values()Ljava/util/Collection;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-eqz v2, :cond_3

    .line 45
    .line 46
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    check-cast v2, Lvco;

    .line 51
    .line 52
    monitor-enter v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 53
    :try_start_2
    iget-boolean v3, v2, Lvco;->f:Z

    .line 54
    .line 55
    if-eqz v3, :cond_1

    .line 56
    .line 57
    const/4 v3, 0x0

    .line 58
    iput-boolean v3, v2, Lvco;->f:Z

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    iget-object v3, v2, Lvco;->e:Landroid/database/ContentObserver;

    .line 62
    .line 63
    if-eqz v3, :cond_2

    .line 64
    .line 65
    iget-object v4, v2, Lvco;->c:Landroid/content/ContentResolver;

    .line 66
    .line 67
    invoke-virtual {v4, v3}, Landroid/content/ContentResolver;->unregisterContentObserver(Landroid/database/ContentObserver;)V

    .line 68
    .line 69
    .line 70
    const/4 v3, 0x0

    .line 71
    iput-object v3, v2, Lvco;->e:Landroid/database/ContentObserver;

    .line 72
    .line 73
    :cond_2
    :goto_1
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 74
    :try_start_3
    invoke-interface {v1}, Ljava/util/Iterator;->remove()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :goto_2
    :try_start_4
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 79
    :try_start_5
    throw p0

    .line 80
    :catchall_0
    move-exception p0

    .line 81
    goto :goto_2

    .line 82
    :cond_3
    invoke-static {}, Lvdg;->a()V

    .line 83
    .line 84
    .line 85
    invoke-static {}, Lvct;->a()V

    .line 86
    .line 87
    .line 88
    :cond_4
    new-instance v1, Luzq;

    .line 89
    .line 90
    const/16 v2, 0x8

    .line 91
    .line 92
    invoke-direct {v1, p0, v2}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-static {v1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    new-instance v2, Lvdd;

    .line 100
    .line 101
    invoke-direct {v2, p0, v1}, Lvdd;-><init>(Landroid/content/Context;Lwsj;)V

    .line 102
    .line 103
    .line 104
    sput-object v2, Lvde;->e:Lvdd;

    .line 105
    .line 106
    sget-object p0, Lvde;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 107
    .line 108
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 109
    .line 110
    .line 111
    :cond_5
    monitor-exit v0

    .line 112
    goto :goto_4

    .line 113
    :goto_3
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 114
    :try_start_6
    throw p0

    .line 115
    :catchall_1
    move-exception p0

    .line 116
    goto :goto_3

    .line 117
    :cond_6
    :goto_4
    monitor-exit v0

    .line 118
    goto :goto_6

    .line 119
    :goto_5
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 120
    throw p0

    .line 121
    :catchall_2
    move-exception p0

    .line 122
    goto :goto_5

    .line 123
    :cond_7
    :goto_6
    return-void
.end method

.method private final g(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object p0, p0, Lvde;->a:Ljava/lang/String;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :cond_0
    return-object p0
.end method


# virtual methods
.method public abstract a(Ljava/lang/Object;)Ljava/lang/Object;
.end method

.method public final b()Ljava/lang/Object;
    .locals 13

    .line 1
    sget-object v0, Lvde;->g:Lvdn;

    .line 2
    .line 3
    iget-boolean v0, v0, Lvdn;->a:Z

    .line 4
    .line 5
    sget-object v0, Lvde;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget v1, p0, Lvde;->j:I

    .line 12
    .line 13
    if-ge v1, v0, :cond_1c

    .line 14
    .line 15
    monitor-enter p0

    .line 16
    :try_start_0
    iget v1, p0, Lvde;->j:I

    .line 17
    .line 18
    if-ge v1, v0, :cond_1b

    .line 19
    .line 20
    sget-object v1, Lvde;->e:Lvdd;

    .line 21
    .line 22
    sget-object v2, Lwpr;->a:Lwpr;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v4, v1, Lvdd;->b:Lwsj;

    .line 28
    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lwrk;

    .line 36
    .line 37
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Lcdy;

    .line 48
    .line 49
    iget-object v5, p0, Lvde;->b:Lysr;

    .line 50
    .line 51
    iget-object v6, v5, Lysr;->c:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v5, v5, Lysr;->a:Ljava/lang/Object;

    .line 54
    .line 55
    iget-object v7, p0, Lvde;->a:Ljava/lang/String;

    .line 56
    .line 57
    check-cast v5, Ljava/lang/String;

    .line 58
    .line 59
    check-cast v6, Landroid/net/Uri;

    .line 60
    .line 61
    invoke-virtual {v4, v6, v5, v7}, Lcdy;->N(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    goto :goto_0

    .line 66
    :cond_0
    move-object v4, v3

    .line 67
    :goto_0
    const-string v5, "Must call PhenotypeFlagInitializer.maybeInit() first"

    .line 68
    .line 69
    if-eqz v1, :cond_1a

    .line 70
    .line 71
    iget-object v5, p0, Lvde;->b:Lysr;

    .line 72
    .line 73
    iget-object v5, v5, Lysr;->c:Ljava/lang/Object;

    .line 74
    .line 75
    if-eqz v5, :cond_19

    .line 76
    .line 77
    iget-object v6, v1, Lvdd;->a:Landroid/content/Context;

    .line 78
    .line 79
    sget-object v7, Lvcv;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v5, Landroid/net/Uri;

    .line 82
    .line 83
    invoke-virtual {v5}, Landroid/net/Uri;->getAuthority()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v5

    .line 87
    const-string v7, "com.google.android.gms.phenotype"

    .line 88
    .line 89
    invoke-virtual {v7, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v7

    .line 93
    const/4 v8, 0x1

    .line 94
    if-nez v7, :cond_1

    .line 95
    .line 96
    const-string v6, "PhenotypeClientHelper"

    .line 97
    .line 98
    const-string v7, " is an unsupported authority. Only com.google.android.gms.phenotype authority is supported."

    .line 99
    .line 100
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    invoke-virtual {v5, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v5

    .line 108
    invoke-static {v6, v5}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 109
    .line 110
    .line 111
    goto/16 :goto_5

    .line 112
    .line 113
    :cond_1
    sget-object v5, Lvcv;->a:Lwrk;

    .line 114
    .line 115
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    const/4 v7, 0x0

    .line 120
    if-eqz v5, :cond_2

    .line 121
    .line 122
    sget-object v5, Lvcv;->a:Lwrk;

    .line 123
    .line 124
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    check-cast v5, Ljava/lang/Boolean;

    .line 129
    .line 130
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 131
    .line 132
    .line 133
    move-result v5

    .line 134
    goto/16 :goto_3

    .line 135
    .line 136
    :cond_2
    sget-object v5, Lvcv;->b:Ljava/lang/Object;

    .line 137
    .line 138
    monitor-enter v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 139
    :try_start_1
    sget-object v9, Lvcv;->a:Lwrk;

    .line 140
    .line 141
    invoke-virtual {v9}, Lwrk;->f()Z

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    if-eqz v9, :cond_3

    .line 146
    .line 147
    sget-object v6, Lvcv;->a:Lwrk;

    .line 148
    .line 149
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v6

    .line 153
    check-cast v6, Ljava/lang/Boolean;

    .line 154
    .line 155
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 156
    .line 157
    .line 158
    move-result v6

    .line 159
    monitor-exit v5

    .line 160
    move v5, v6

    .line 161
    goto :goto_3

    .line 162
    :cond_3
    const-string v9, "com.google.android.gms"

    .line 163
    .line 164
    invoke-virtual {v6}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v10

    .line 168
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v9

    .line 172
    if-nez v9, :cond_5

    .line 173
    .line 174
    invoke-virtual {v6}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 175
    .line 176
    .line 177
    move-result-object v9

    .line 178
    const-string v10, "com.google.android.gms.phenotype"

    .line 179
    .line 180
    sget v11, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 181
    .line 182
    const/16 v12, 0x1d

    .line 183
    .line 184
    if-ge v11, v12, :cond_4

    .line 185
    .line 186
    move v11, v7

    .line 187
    goto :goto_1

    .line 188
    :cond_4
    const/high16 v11, 0x10000000

    .line 189
    .line 190
    :goto_1
    invoke-virtual {v9, v10, v11}, Landroid/content/pm/PackageManager;->resolveContentProvider(Ljava/lang/String;I)Landroid/content/pm/ProviderInfo;

    .line 191
    .line 192
    .line 193
    move-result-object v9

    .line 194
    if-eqz v9, :cond_6

    .line 195
    .line 196
    const-string v10, "com.google.android.gms"

    .line 197
    .line 198
    iget-object v9, v9, Landroid/content/pm/ProviderInfo;->packageName:Ljava/lang/String;

    .line 199
    .line 200
    invoke-virtual {v10, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 201
    .line 202
    .line 203
    move-result v9

    .line 204
    if-eqz v9, :cond_6

    .line 205
    .line 206
    :cond_5
    invoke-virtual {v6}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 207
    .line 208
    .line 209
    move-result-object v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 210
    :try_start_2
    const-string v9, "com.google.android.gms"

    .line 211
    .line 212
    invoke-virtual {v6, v9, v7}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 213
    .line 214
    .line 215
    move-result-object v6
    :try_end_2
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 216
    :try_start_3
    iget v6, v6, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 217
    .line 218
    and-int/lit16 v6, v6, 0x81

    .line 219
    .line 220
    if-eqz v6, :cond_6

    .line 221
    .line 222
    move v6, v8

    .line 223
    goto :goto_2

    .line 224
    :catch_0
    :cond_6
    move v6, v7

    .line 225
    :goto_2
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 226
    .line 227
    .line 228
    move-result-object v6

    .line 229
    new-instance v9, Lwrt;

    .line 230
    .line 231
    invoke-direct {v9, v6}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    sput-object v9, Lvcv;->a:Lwrk;

    .line 235
    .line 236
    monitor-exit v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 237
    :try_start_4
    sget-object v5, Lvcv;->a:Lwrk;

    .line 238
    .line 239
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v5

    .line 243
    check-cast v5, Ljava/lang/Boolean;

    .line 244
    .line 245
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 246
    .line 247
    .line 248
    move-result v5

    .line 249
    :goto_3
    if-eqz v5, :cond_8

    .line 250
    .line 251
    iget-object v5, v1, Lvdd;->a:Landroid/content/Context;

    .line 252
    .line 253
    invoke-virtual {v5}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 254
    .line 255
    .line 256
    move-result-object v5

    .line 257
    iget-object v6, p0, Lvde;->b:Lysr;

    .line 258
    .line 259
    iget-object v6, v6, Lysr;->c:Ljava/lang/Object;

    .line 260
    .line 261
    sget-object v9, Lvco;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 262
    .line 263
    if-eqz v6, :cond_8

    .line 264
    .line 265
    sget-object v9, Lvco;->a:Ljava/util/concurrent/ConcurrentMap;

    .line 266
    .line 267
    new-instance v10, Lsqn;

    .line 268
    .line 269
    const/4 v11, 0x2

    .line 270
    invoke-direct {v10, v5, v6, v11}, Lsqn;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 271
    .line 272
    .line 273
    invoke-static {v9, v6, v10}, Lj$/util/concurrent/ConcurrentMap$-EL;->computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v5

    .line 277
    check-cast v5, Lvco;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 278
    .line 279
    :try_start_5
    iget-boolean v6, v5, Lvco;->f:Z

    .line 280
    .line 281
    if-eqz v6, :cond_9

    .line 282
    .line 283
    monitor-enter v5
    :try_end_5
    .catch Ljava/lang/SecurityException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 284
    :try_start_6
    iget-boolean v6, v5, Lvco;->f:Z

    .line 285
    .line 286
    if-eqz v6, :cond_7

    .line 287
    .line 288
    new-instance v6, Lvcn;

    .line 289
    .line 290
    invoke-direct {v6, v5}, Lvcn;-><init>(Lvco;)V

    .line 291
    .line 292
    .line 293
    iget-object v9, v5, Lvco;->c:Landroid/content/ContentResolver;

    .line 294
    .line 295
    iget-object v10, v5, Lvco;->d:Landroid/net/Uri;

    .line 296
    .line 297
    invoke-virtual {v9, v10, v7, v6}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V

    .line 298
    .line 299
    .line 300
    iput-object v6, v5, Lvco;->e:Landroid/database/ContentObserver;

    .line 301
    .line 302
    iput-boolean v7, v5, Lvco;->f:Z

    .line 303
    .line 304
    :cond_7
    monitor-exit v5

    .line 305
    goto :goto_6

    .line 306
    :goto_4
    monitor-exit v5
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 307
    :try_start_7
    throw v6
    :try_end_7
    .catch Ljava/lang/SecurityException; {:try_start_7 .. :try_end_7} :catch_1
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 308
    :catchall_0
    move-exception v6

    .line 309
    goto :goto_4

    .line 310
    :catch_1
    :cond_8
    :goto_5
    move-object v5, v3

    .line 311
    :cond_9
    :goto_6
    if-eqz v5, :cond_d

    .line 312
    .line 313
    :try_start_8
    invoke-virtual {p0}, Lvde;->d()Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v6

    .line 317
    iget-object v7, v5, Lvco;->h:Ljava/util/Map;

    .line 318
    .line 319
    if-nez v7, :cond_b

    .line 320
    .line 321
    iget-object v7, v5, Lvco;->g:Ljava/lang/Object;

    .line 322
    .line 323
    monitor-enter v7
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 324
    :try_start_9
    iget-object v9, v5, Lvco;->h:Ljava/util/Map;

    .line 325
    .line 326
    if-nez v9, :cond_a

    .line 327
    .line 328
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 329
    .line 330
    .line 331
    move-result-object v9
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 332
    :try_start_a
    new-instance v10, Lvcm;

    .line 333
    .line 334
    invoke-direct {v10, v5}, Lvcm;-><init>(Lvco;)V

    .line 335
    .line 336
    .line 337
    invoke-static {v10}, Lvki;->p(Lvcq;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v10

    .line 341
    check-cast v10, Ljava/util/Map;
    :try_end_a
    .catch Ljava/lang/SecurityException; {:try_start_a .. :try_end_a} :catch_4
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_a .. :try_end_a} :catch_2
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 342
    .line 343
    goto :goto_8

    .line 344
    :catch_2
    move-exception v10

    .line 345
    goto :goto_7

    .line 346
    :catch_3
    move-exception v10

    .line 347
    goto :goto_7

    .line 348
    :catch_4
    move-exception v10

    .line 349
    :goto_7
    :try_start_b
    const-string v11, "ConfigurationContentLdr"

    .line 350
    .line 351
    const-string v12, "Unable to query ContentProvider, using default values"

    .line 352
    .line 353
    invoke-static {v11, v12, v10}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 354
    .line 355
    .line 356
    sget-object v10, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 357
    .line 358
    :goto_8
    :try_start_c
    invoke-static {v9}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 359
    .line 360
    .line 361
    iput-object v10, v5, Lvco;->h:Ljava/util/Map;

    .line 362
    .line 363
    move-object v9, v10

    .line 364
    goto :goto_9

    .line 365
    :catchall_1
    move-exception v0

    .line 366
    invoke-static {v9}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 367
    .line 368
    .line 369
    throw v0

    .line 370
    :cond_a
    :goto_9
    monitor-exit v7

    .line 371
    move-object v7, v9

    .line 372
    goto :goto_b

    .line 373
    :goto_a
    monitor-exit v7
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 374
    :try_start_d
    throw v0

    .line 375
    :catchall_2
    move-exception v0

    .line 376
    goto :goto_a

    .line 377
    :cond_b
    :goto_b
    if-nez v7, :cond_c

    .line 378
    .line 379
    sget-object v7, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;

    .line 380
    .line 381
    :cond_c
    invoke-interface {v7, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v5

    .line 385
    check-cast v5, Ljava/lang/String;

    .line 386
    .line 387
    if-eqz v5, :cond_d

    .line 388
    .line 389
    invoke-virtual {p0, v5}, Lvde;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v5

    .line 393
    goto :goto_c

    .line 394
    :cond_d
    move-object v5, v3

    .line 395
    :goto_c
    if-nez v5, :cond_15

    .line 396
    .line 397
    iget-object v1, v1, Lvdd;->a:Landroid/content/Context;

    .line 398
    .line 399
    const-class v5, Lvct;

    .line 400
    .line 401
    monitor-enter v5
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 402
    :try_start_e
    sget-object v6, Lvct;->a:Lvct;

    .line 403
    .line 404
    if-nez v6, :cond_f

    .line 405
    .line 406
    const-string v6, "com.google.android.providers.gsf.permission.READ_GSERVICES"

    .line 407
    .line 408
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 409
    .line 410
    .line 411
    move-result v7

    .line 412
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 413
    .line 414
    .line 415
    move-result v9

    .line 416
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v10

    .line 420
    invoke-static {v1, v6, v7, v9, v10}, Lbou;->z(Landroid/content/Context;Ljava/lang/String;IILjava/lang/String;)I

    .line 421
    .line 422
    .line 423
    move-result v6

    .line 424
    if-nez v6, :cond_e

    .line 425
    .line 426
    new-instance v6, Lvct;

    .line 427
    .line 428
    invoke-direct {v6, v1}, Lvct;-><init>(Landroid/content/Context;)V

    .line 429
    .line 430
    .line 431
    goto :goto_d

    .line 432
    :cond_e
    new-instance v6, Lvct;

    .line 433
    .line 434
    invoke-direct {v6}, Lvct;-><init>()V

    .line 435
    .line 436
    .line 437
    :goto_d
    sput-object v6, Lvct;->a:Lvct;

    .line 438
    .line 439
    :cond_f
    sget-object v6, Lvct;->a:Lvct;

    .line 440
    .line 441
    if-eqz v6, :cond_11

    .line 442
    .line 443
    iget-object v7, v6, Lvct;->c:Landroid/database/ContentObserver;

    .line 444
    .line 445
    if-eqz v7, :cond_11

    .line 446
    .line 447
    iget-boolean v6, v6, Lvct;->d:Z
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 448
    .line 449
    if-nez v6, :cond_11

    .line 450
    .line 451
    :try_start_f
    invoke-virtual {v1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 452
    .line 453
    .line 454
    move-result-object v1

    .line 455
    sget-object v6, Lmjz;->a:Landroid/net/Uri;

    .line 456
    .line 457
    sget-object v7, Lvct;->a:Lvct;

    .line 458
    .line 459
    iget-object v7, v7, Lvct;->c:Landroid/database/ContentObserver;

    .line 460
    .line 461
    invoke-virtual {v1, v6, v8, v7}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V

    .line 462
    .line 463
    .line 464
    sget-object v1, Lvct;->a:Lvct;

    .line 465
    .line 466
    if-eqz v1, :cond_10

    .line 467
    .line 468
    iput-boolean v8, v1, Lvct;->d:Z

    .line 469
    .line 470
    goto :goto_e

    .line 471
    :cond_10
    throw v3
    :try_end_f
    .catch Ljava/lang/SecurityException; {:try_start_f .. :try_end_f} :catch_5
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 472
    :catch_5
    move-exception v1

    .line 473
    :try_start_10
    const-string v6, "GservicesLoader"

    .line 474
    .line 475
    const-string v7, "Unable to register Gservices content observer"

    .line 476
    .line 477
    invoke-static {v6, v7, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 478
    .line 479
    .line 480
    :cond_11
    :goto_e
    sget-object v1, Lvct;->a:Lvct;

    .line 481
    .line 482
    if-eqz v1, :cond_18

    .line 483
    .line 484
    monitor-exit v5
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 485
    :try_start_11
    iget-object v5, p0, Lvde;->b:Lysr;

    .line 486
    .line 487
    iget-object v5, v5, Lysr;->b:Ljava/lang/Object;

    .line 488
    .line 489
    check-cast v5, Ljava/lang/String;

    .line 490
    .line 491
    invoke-direct {p0, v5}, Lvde;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 492
    .line 493
    .line 494
    move-result-object v5

    .line 495
    iget-object v6, v1, Lvct;->b:Landroid/content/Context;

    .line 496
    .line 497
    if-eqz v6, :cond_12

    .line 498
    .line 499
    invoke-static {v6}, Lmpr;->e(Landroid/content/Context;)Z

    .line 500
    .line 501
    .line 502
    move-result v6
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    .line 503
    if-eqz v6, :cond_12

    .line 504
    .line 505
    :try_start_12
    new-instance v6, Lvcr;

    .line 506
    .line 507
    invoke-direct {v6, v1, v5}, Lvcr;-><init>(Lvct;Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    invoke-static {v6}, Lvki;->p(Lvcq;)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v1

    .line 514
    check-cast v1, Ljava/lang/String;
    :try_end_12
    .catch Ljava/lang/IllegalStateException; {:try_start_12 .. :try_end_12} :catch_8
    .catch Ljava/lang/SecurityException; {:try_start_12 .. :try_end_12} :catch_7
    .catch Ljava/lang/NullPointerException; {:try_start_12 .. :try_end_12} :catch_6
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    .line 515
    .line 516
    goto :goto_10

    .line 517
    :catch_6
    move-exception v1

    .line 518
    goto :goto_f

    .line 519
    :catch_7
    move-exception v1

    .line 520
    goto :goto_f

    .line 521
    :catch_8
    move-exception v1

    .line 522
    :goto_f
    :try_start_13
    const-string v6, "Unable to read GServices for: "

    .line 523
    .line 524
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object v5

    .line 528
    const-string v6, "GservicesLoader"

    .line 529
    .line 530
    invoke-static {v6, v5, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 531
    .line 532
    .line 533
    :cond_12
    move-object v1, v3

    .line 534
    :goto_10
    if-eqz v1, :cond_13

    .line 535
    .line 536
    invoke-virtual {p0, v1}, Lvde;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object v3

    .line 540
    :cond_13
    if-nez v3, :cond_14

    .line 541
    .line 542
    invoke-virtual {p0}, Lvde;->c()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v5

    .line 546
    goto :goto_11

    .line 547
    :cond_14
    move-object v5, v3

    .line 548
    :cond_15
    :goto_11
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 549
    .line 550
    .line 551
    move-result v1

    .line 552
    if-eqz v1, :cond_17

    .line 553
    .line 554
    if-nez v4, :cond_16

    .line 555
    .line 556
    invoke-virtual {p0}, Lvde;->c()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v5

    .line 560
    goto :goto_12

    .line 561
    :cond_16
    invoke-virtual {p0, v4}, Lvde;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 562
    .line 563
    .line 564
    move-result-object v5

    .line 565
    :cond_17
    :goto_12
    iput-object v5, p0, Lvde;->k:Ljava/lang/Object;

    .line 566
    .line 567
    iput v0, p0, Lvde;->j:I
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_5

    .line 568
    .line 569
    goto :goto_15

    .line 570
    :cond_18
    :try_start_14
    throw v3

    .line 571
    :goto_13
    monitor-exit v5
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_3

    .line 572
    :try_start_15
    throw v0
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_5

    .line 573
    :catchall_3
    move-exception v0

    .line 574
    goto :goto_13

    .line 575
    :goto_14
    :try_start_16
    monitor-exit v5
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_4

    .line 576
    :try_start_17
    throw v0

    .line 577
    :catchall_4
    move-exception v0

    .line 578
    goto :goto_14

    .line 579
    :cond_19
    throw v3

    .line 580
    :cond_1a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 581
    .line 582
    invoke-direct {v0, v5}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    throw v0

    .line 586
    :cond_1b
    :goto_15
    monitor-exit p0

    .line 587
    goto :goto_17

    .line 588
    :goto_16
    monitor-exit p0
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_5

    .line 589
    throw v0

    .line 590
    :catchall_5
    move-exception v0

    .line 591
    goto :goto_16

    .line 592
    :cond_1c
    :goto_17
    iget-object p0, p0, Lvde;->k:Ljava/lang/Object;

    .line 593
    .line 594
    return-object p0
.end method

.method public final c()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lvde;->i:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object v0, p0, Lvde;->b:Lysr;

    .line 2
    .line 3
    iget-object v0, v0, Lysr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Ljava/lang/String;

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lvde;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
