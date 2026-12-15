.class public final Lliv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Ljava/util/HashSet;

.field public static volatile b:Ljava/util/HashSet;

.field private static e:Lliv;


# instance fields
.field public final c:Ljava/lang/Object;

.field public volatile d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArraySet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p1

    iput-object p1, p0, Lliv;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llhc;)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lliv;->c:Ljava/lang/Object;

    return-void
.end method

.method public static a(Landroid/content/Context;)Lliv;
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    const-class v0, Lliv;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    sget-object v1, Lliv;->e:Lliv;

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-static {p0}, Llin;->a(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    new-instance v1, Lliv;

    .line 14
    .line 15
    invoke-direct {v1, p0}, Lliv;-><init>(Landroid/content/Context;)V

    .line 16
    .line 17
    .line 18
    sput-object v1, Lliv;->e:Lliv;

    .line 19
    .line 20
    :cond_0
    monitor-exit v0

    .line 21
    return-object v1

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

    .line 26
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 27
    .line 28
    const-string v0, "null reference"

    .line 29
    .line 30
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public static final c(Landroid/content/pm/PackageInfo;Z)Z
    .locals 10
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_e

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    iget-object v2, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;

    .line 8
    .line 9
    const-string v3, "com.android.vending"

    .line 10
    .line 11
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;

    .line 18
    .line 19
    const-string v3, "com.google.android.gms"

    .line 20
    .line 21
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_2

    .line 26
    .line 27
    :cond_0
    iget-object p1, p0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    iget p1, p1, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 32
    .line 33
    and-int/lit16 p1, p1, 0x81

    .line 34
    .line 35
    if-eqz p1, :cond_1

    .line 36
    .line 37
    move p1, v1

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    move p1, v0

    .line 40
    :cond_2
    :goto_0
    if-eqz p1, :cond_3

    .line 41
    .line 42
    :try_start_0
    sget-object v2, Llim;->b:Lwyx;

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_3
    sget-object v2, Llim;->a:Lwyx;

    .line 46
    .line 47
    :goto_1
    sget v3, Llpx;->a:I

    .line 48
    .line 49
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 50
    .line 51
    const/16 v4, 0x1c

    .line 52
    .line 53
    if-ge v3, v4, :cond_6

    .line 54
    .line 55
    iget-object v3, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 56
    .line 57
    const/4 v4, 0x0

    .line 58
    if-eqz v3, :cond_4

    .line 59
    .line 60
    iget-object v3, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 61
    .line 62
    array-length v3, v3

    .line 63
    if-ne v3, v1, :cond_4

    .line 64
    .line 65
    iget-object v3, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 66
    .line 67
    aget-object v3, v3, v0

    .line 68
    .line 69
    invoke-virtual {v3}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    :cond_4
    if-eqz v4, :cond_5

    .line 74
    .line 75
    new-array v3, v1, [Ljava/lang/Object;

    .line 76
    .line 77
    aput-object v4, v3, v0

    .line 78
    .line 79
    invoke-static {v3, v1}, Lxku;->y([Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    new-instance v4, Lxed;

    .line 83
    .line 84
    invoke-direct {v4, v3, v1}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    goto :goto_3

    .line 88
    :cond_5
    sget-object v4, Lxed;->a:Lwyx;

    .line 89
    .line 90
    goto :goto_3

    .line 91
    :cond_6
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 92
    .line 93
    if-lt v3, v4, :cond_b

    .line 94
    .line 95
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    if-eqz v3, :cond_8

    .line 100
    .line 101
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-nez v4, :cond_8

    .line 106
    .line 107
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    if-eqz v4, :cond_8

    .line 112
    .line 113
    new-instance v4, Lwys;

    .line 114
    .line 115
    const/4 v5, 0x4

    .line 116
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 117
    .line 118
    .line 119
    invoke-static {v3}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    array-length v5, v3

    .line 124
    move v6, v0

    .line 125
    :goto_2
    if-ge v6, v5, :cond_7

    .line 126
    .line 127
    aget-object v7, v3, v6

    .line 128
    .line 129
    invoke-virtual {v7}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    invoke-virtual {v4, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    add-int/lit8 v6, v6, 0x1

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_7
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    goto :goto_3

    .line 144
    :cond_8
    sget-object v4, Lxed;->a:Lwyx;

    .line 145
    .line 146
    :goto_3
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    if-nez v3, :cond_a

    .line 151
    .line 152
    invoke-virtual {v4}, Lwyx;->a()Lwyx;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    move v5, v0

    .line 161
    :goto_4
    if-ge v5, v4, :cond_e

    .line 162
    .line 163
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v6

    .line 167
    check-cast v6, [B

    .line 168
    .line 169
    invoke-virtual {v2, v0}, Lwyx;->E(I)Lxfp;

    .line 170
    .line 171
    .line 172
    move-result-object v7

    .line 173
    :goto_5
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 174
    .line 175
    .line 176
    move-result v8

    .line 177
    add-int/lit8 v9, v5, 0x1

    .line 178
    .line 179
    if-eqz v8, :cond_9

    .line 180
    .line 181
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v8

    .line 185
    check-cast v8, [B

    .line 186
    .line 187
    invoke-static {v6, v8}, Ljava/util/Arrays;->equals([B[B)Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-nez v8, :cond_d

    .line 192
    .line 193
    goto :goto_5

    .line 194
    :cond_9
    move v5, v9

    .line 195
    goto :goto_4

    .line 196
    :cond_a
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 197
    .line 198
    const-string v3, "Unable to obtain package certificate history."

    .line 199
    .line 200
    invoke-direct {v2, v3}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    throw v2

    .line 204
    :cond_b
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 205
    .line 206
    invoke-direct {v2}, Ljava/lang/IllegalStateException;-><init>()V

    .line 207
    .line 208
    .line 209
    throw v2
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 210
    :catch_0
    const-string v2, "GoogleSignatureVerifier"

    .line 211
    .line 212
    const-string v3, "package info is not set correctly"

    .line 213
    .line 214
    invoke-static {v2, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 215
    .line 216
    .line 217
    if-eqz p1, :cond_c

    .line 218
    .line 219
    sget-object p1, Llim;->c:[Llnn;

    .line 220
    .line 221
    invoke-static {p0, p1}, Lliv;->h(Landroid/content/pm/PackageInfo;[Llnn;)Llnn;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    goto :goto_6

    .line 226
    :cond_c
    new-array p1, v1, [Llnn;

    .line 227
    .line 228
    sget-object v2, Llim;->c:[Llnn;

    .line 229
    .line 230
    aget-object v2, v2, v0

    .line 231
    .line 232
    aput-object v2, p1, v0

    .line 233
    .line 234
    invoke-static {p0, p1}, Lliv;->h(Landroid/content/pm/PackageInfo;[Llnn;)Llnn;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    :goto_6
    if-eqz p0, :cond_e

    .line 239
    .line 240
    :cond_d
    move v0, v1

    .line 241
    :cond_e
    return v0
.end method

.method private static varargs h(Landroid/content/pm/PackageInfo;[Llnn;)Llnn;
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    iget-object v0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 7
    .line 8
    array-length v0, v0

    .line 9
    const/4 v2, 0x1

    .line 10
    if-eq v0, v2, :cond_0

    .line 11
    .line 12
    const-string p0, "GoogleSignatureVerifier"

    .line 13
    .line 14
    const-string p1, "Package has more than one signature."

    .line 15
    .line 16
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 17
    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    new-instance v0, Llik;

    .line 21
    .line 22
    iget-object p0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    aget-object p0, p0, v2

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, p0}, Llik;-><init>([B)V

    .line 32
    .line 33
    .line 34
    :goto_0
    array-length p0, p1

    .line 35
    if-ge v2, p0, :cond_2

    .line 36
    .line 37
    aget-object p0, p1, v2

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Llnn;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-eqz p0, :cond_1

    .line 44
    .line 45
    aget-object v1, p1, v2

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    :goto_1
    return-object v1
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lliv;->d(Ljava/lang/String;)Llir;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-boolean p0, p0, Llir;->b:Z

    .line 6
    .line 7
    return p0
.end method

.method public final d(Ljava/lang/String;)Llir;
    .locals 14

    .line 1
    move-object v2, p1

    .line 2
    const-string v9, "Failed to get Google certificates from remote"

    .line 3
    .line 4
    const-string v10, "GoogleCertificates"

    .line 5
    .line 6
    const/4 v11, 0x0

    .line 7
    if-eqz v2, :cond_e

    .line 8
    .line 9
    sget v0, Llpv;->a:I

    .line 10
    .line 11
    iget-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object v0, Llir;->a:Llir;

    .line 20
    .line 21
    return-object v0

    .line 22
    :cond_0
    const-string v0, "com.google.android.gms"

    .line 23
    .line 24
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    const v3, 0x8000040

    .line 29
    .line 30
    .line 31
    const/16 v4, 0x40

    .line 32
    .line 33
    const/16 v5, 0x1c

    .line 34
    .line 35
    const/4 v12, 0x1

    .line 36
    if-eqz v1, :cond_6

    .line 37
    .line 38
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 39
    .line 40
    if-ge v1, v5, :cond_1

    .line 41
    .line 42
    move v3, v4

    .line 43
    :cond_1
    :try_start_0
    iget-object v1, p0, Lliv;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v1, Landroid/content/Context;

    .line 46
    .line 47
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-virtual {v1, v0, v3}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 52
    .line 53
    .line 54
    move-result-object v0
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 55
    invoke-static {v0, v11}, Lliv;->c(Landroid/content/pm/PackageInfo;Z)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_3

    .line 60
    .line 61
    iget-object v1, v0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 62
    .line 63
    if-eqz v1, :cond_2

    .line 64
    .line 65
    iget-object v0, v0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 66
    .line 67
    iget v0, v0, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 68
    .line 69
    and-int/lit8 v0, v0, 0x2

    .line 70
    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    new-instance v0, Llir;

    .line 74
    .line 75
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 76
    .line 77
    .line 78
    goto/16 :goto_2

    .line 79
    .line 80
    :cond_2
    sget-object v0, Llir;->a:Llir;

    .line 81
    .line 82
    goto/16 :goto_2

    .line 83
    .line 84
    :cond_3
    invoke-static {v0, v12}, Lliv;->c(Landroid/content/pm/PackageInfo;Z)Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_5

    .line 89
    .line 90
    iget-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v0, Landroid/content/Context;

    .line 93
    .line 94
    invoke-static {v0}, Lliu;->d(Landroid/content/Context;)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eqz v0, :cond_4

    .line 99
    .line 100
    sget-object v0, Llir;->a:Llir;

    .line 101
    .line 102
    goto/16 :goto_2

    .line 103
    .line 104
    :cond_4
    new-instance v0, Llir;

    .line 105
    .line 106
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 107
    .line 108
    .line 109
    goto/16 :goto_2

    .line 110
    .line 111
    :cond_5
    new-instance v0, Llir;

    .line 112
    .line 113
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 114
    .line 115
    .line 116
    goto/16 :goto_2

    .line 117
    .line 118
    :catch_0
    new-instance v0, Llir;

    .line 119
    .line 120
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 121
    .line 122
    .line 123
    goto/16 :goto_2

    .line 124
    .line 125
    :cond_6
    sget-object v0, Llin;->c:Landroid/content/Context;

    .line 126
    .line 127
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    :try_start_1
    invoke-static {}, Llin;->b()V

    .line 132
    .line 133
    .line 134
    sget-object v0, Llin;->d:Llnr;

    .line 135
    .line 136
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    const/4 v7, 0x7

    .line 141
    invoke-virtual {v0, v7, v6}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-static {v0}, Lemm;->e(Landroid/os/Parcel;)Z

    .line 146
    .line 147
    .line 148
    move-result v6

    .line 149
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V
    :try_end_1
    .catch Llrx; {:try_start_1 .. :try_end_1} :catch_4
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_3
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 150
    .line 151
    .line 152
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 153
    .line 154
    .line 155
    if-eqz v6, :cond_9

    .line 156
    .line 157
    iget-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast v0, Landroid/content/Context;

    .line 160
    .line 161
    invoke-static {v0}, Lliu;->d(Landroid/content/Context;)Z

    .line 162
    .line 163
    .line 164
    move-result v3

    .line 165
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 172
    .line 173
    .line 174
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 175
    .line 176
    .line 177
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskReads()Landroid/os/StrictMode$ThreadPolicy;

    .line 178
    .line 179
    .line 180
    move-result-object v13

    .line 181
    :try_start_2
    sget-object v0, Llin;->c:Landroid/content/Context;

    .line 182
    .line 183
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 184
    .line 185
    .line 186
    :try_start_3
    invoke-static {}, Llin;->b()V
    :try_end_3
    .catch Llrx; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 187
    .line 188
    .line 189
    :try_start_4
    sget-object v0, Llin;->c:Landroid/content/Context;

    .line 190
    .line 191
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    sget-object v0, Llin;->c:Landroid/content/Context;

    .line 195
    .line 196
    new-instance v1, Llio;

    .line 197
    .line 198
    new-instance v5, Llro;

    .line 199
    .line 200
    invoke-direct {v5, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    const/4 v7, 0x1

    .line 204
    const/4 v8, 0x0

    .line 205
    const/4 v4, 0x0

    .line 206
    const/4 v6, 0x0

    .line 207
    invoke-direct/range {v1 .. v8}, Llio;-><init>(Ljava/lang/String;ZZLandroid/os/IBinder;ZZZ)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 208
    .line 209
    .line 210
    :try_start_5
    sget-object v0, Llin;->d:Llnr;

    .line 211
    .line 212
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    invoke-static {v3, v1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 217
    .line 218
    .line 219
    const/4 v1, 0x6

    .line 220
    invoke-virtual {v0, v1, v3}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    sget-object v1, Llip;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 225
    .line 226
    invoke-static {v0, v1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    check-cast v1, Llip;

    .line 231
    .line 232
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 233
    .line 234
    .line 235
    :try_start_6
    iget-boolean v0, v1, Llip;->a:Z

    .line 236
    .line 237
    if-eqz v0, :cond_7

    .line 238
    .line 239
    invoke-virtual {v1}, Llip;->b()V

    .line 240
    .line 241
    .line 242
    iget-wide v3, v1, Llip;->e:J

    .line 243
    .line 244
    new-instance v0, Llir;

    .line 245
    .line 246
    invoke-direct {v0, v12}, Llir;-><init>(Z)V

    .line 247
    .line 248
    .line 249
    goto :goto_0

    .line 250
    :cond_7
    iget-object v0, v1, Llip;->b:Ljava/lang/String;

    .line 251
    .line 252
    invoke-virtual {v1}, Llip;->a()I

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    const/4 v3, 0x4

    .line 257
    if-ne v0, v3, :cond_8

    .line 258
    .line 259
    new-instance v0, Landroid/content/pm/PackageManager$NameNotFoundException;

    .line 260
    .line 261
    invoke-direct {v0}, Landroid/content/pm/PackageManager$NameNotFoundException;-><init>()V

    .line 262
    .line 263
    .line 264
    :cond_8
    invoke-virtual {v1}, Llip;->b()V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v1}, Llip;->a()I

    .line 268
    .line 269
    .line 270
    new-instance v0, Llir;

    .line 271
    .line 272
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 273
    .line 274
    .line 275
    goto :goto_0

    .line 276
    :catch_1
    move-exception v0

    .line 277
    invoke-static {v10, v9, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 278
    .line 279
    .line 280
    new-instance v0, Llir;

    .line 281
    .line 282
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 283
    .line 284
    .line 285
    goto :goto_0

    .line 286
    :catch_2
    move-exception v0

    .line 287
    invoke-static {v10, v9, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 288
    .line 289
    .line 290
    invoke-virtual {v0}, Llrx;->getMessage()Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    new-instance v0, Llir;

    .line 294
    .line 295
    invoke-direct {v0, v11}, Llir;-><init>(Z)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 296
    .line 297
    .line 298
    :goto_0
    invoke-static {v13}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 299
    .line 300
    .line 301
    goto/16 :goto_2

    .line 302
    .line 303
    :catchall_0
    move-exception v0

    .line 304
    invoke-static {v13}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 305
    .line 306
    .line 307
    throw v0

    .line 308
    :catch_3
    move-exception v0

    .line 309
    goto :goto_1

    .line 310
    :catch_4
    move-exception v0

    .line 311
    :goto_1
    :try_start_7
    invoke-static {v10, v9, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 312
    .line 313
    .line 314
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 315
    .line 316
    .line 317
    :cond_9
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 318
    .line 319
    if-ge v0, v5, :cond_a

    .line 320
    .line 321
    move v3, v4

    .line 322
    :cond_a
    :try_start_8
    iget-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast v0, Landroid/content/Context;

    .line 325
    .line 326
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 327
    .line 328
    .line 329
    move-result-object v0

    .line 330
    invoke-virtual {v0, p1, v3}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 331
    .line 332
    .line 333
    move-result-object v0
    :try_end_8
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_8 .. :try_end_8} :catch_5

    .line 334
    iget-object v1, p0, Lliv;->c:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast v1, Landroid/content/Context;

    .line 337
    .line 338
    invoke-static {v1}, Lliu;->d(Landroid/content/Context;)Z

    .line 339
    .line 340
    .line 341
    move-result v1

    .line 342
    if-nez v0, :cond_b

    .line 343
    .line 344
    new-instance v0, Llir;

    .line 345
    .line 346
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 347
    .line 348
    .line 349
    goto :goto_2

    .line 350
    :cond_b
    iget-object v3, v0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 351
    .line 352
    if-eqz v3, :cond_d

    .line 353
    .line 354
    iget-object v3, v0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 355
    .line 356
    array-length v3, v3

    .line 357
    if-ne v3, v12, :cond_d

    .line 358
    .line 359
    new-instance v3, Llik;

    .line 360
    .line 361
    iget-object v4, v0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 362
    .line 363
    aget-object v4, v4, v11

    .line 364
    .line 365
    invoke-virtual {v4}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 366
    .line 367
    .line 368
    move-result-object v4

    .line 369
    invoke-direct {v3, v4}, Llik;-><init>([B)V

    .line 370
    .line 371
    .line 372
    iget-object v4, v0, Landroid/content/pm/PackageInfo;->packageName:Ljava/lang/String;

    .line 373
    .line 374
    invoke-static {v4, v3, v1, v11}, Llin;->c(Ljava/lang/String;Llnn;ZZ)Llir;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    iget-boolean v5, v1, Llir;->b:Z

    .line 379
    .line 380
    if-eqz v5, :cond_c

    .line 381
    .line 382
    iget-object v5, v0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 383
    .line 384
    if-eqz v5, :cond_c

    .line 385
    .line 386
    iget-object v0, v0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 387
    .line 388
    iget v0, v0, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 389
    .line 390
    and-int/lit8 v0, v0, 0x2

    .line 391
    .line 392
    if-eqz v0, :cond_c

    .line 393
    .line 394
    invoke-static {v4, v3, v11, v12}, Llin;->c(Ljava/lang/String;Llnn;ZZ)Llir;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    iget-boolean v0, v0, Llir;->b:Z

    .line 399
    .line 400
    if-eqz v0, :cond_c

    .line 401
    .line 402
    new-instance v0, Llir;

    .line 403
    .line 404
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 405
    .line 406
    .line 407
    goto :goto_2

    .line 408
    :cond_c
    move-object v0, v1

    .line 409
    goto :goto_2

    .line 410
    :cond_d
    new-instance v0, Llir;

    .line 411
    .line 412
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 413
    .line 414
    .line 415
    :goto_2
    iget-boolean v1, v0, Llir;->b:Z

    .line 416
    .line 417
    if-eqz v1, :cond_f

    .line 418
    .line 419
    iput-object v2, p0, Lliv;->d:Ljava/lang/Object;

    .line 420
    .line 421
    goto :goto_3

    .line 422
    :catch_5
    :cond_e
    new-instance v0, Llir;

    .line 423
    .line 424
    invoke-direct {v0, v11}, Llir;-><init>(Z)V

    .line 425
    .line 426
    .line 427
    :cond_f
    :goto_3
    return-object v0

    .line 428
    :catchall_1
    move-exception v0

    .line 429
    invoke-static {v1}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 430
    .line 431
    .line 432
    throw v0
.end method

.method public final e()Ldzh;
    .locals 4

    .line 1
    iget-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-nez v0, :cond_5

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 7
    .line 8
    if-nez v0, :cond_3

    .line 9
    .line 10
    iget-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Llhc;

    .line 13
    .line 14
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 15
    .line 16
    move-object v1, v0

    .line 17
    check-cast v1, Lihy;

    .line 18
    .line 19
    iget-object v1, v1, Lihy;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v1, Landroid/content/Context;

    .line 22
    .line 23
    invoke-virtual {v1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const/4 v2, 0x0

    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    move-object v3, v2

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    new-instance v3, Ljava/io/File;

    .line 33
    .line 34
    check-cast v0, Lihy;

    .line 35
    .line 36
    iget-object v0, v0, Lihy;->b:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v0, Ljava/lang/String;

    .line 39
    .line 40
    invoke-direct {v3, v1, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    if-eqz v3, :cond_2

    .line 44
    .line 45
    invoke-virtual {v3}, Ljava/io/File;->isDirectory()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    invoke-virtual {v3}, Ljava/io/File;->mkdirs()Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    :cond_1
    new-instance v2, Ldzj;

    .line 58
    .line 59
    invoke-direct {v2, v3}, Ldzj;-><init>(Ljava/io/File;)V

    .line 60
    .line 61
    .line 62
    :cond_2
    iput-object v2, p0, Lliv;->d:Ljava/lang/Object;

    .line 63
    .line 64
    :cond_3
    iget-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 65
    .line 66
    if-nez v0, :cond_4

    .line 67
    .line 68
    new-instance v0, Ldzi;

    .line 69
    .line 70
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 71
    .line 72
    .line 73
    iput-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 74
    .line 75
    :cond_4
    monitor-exit p0

    .line 76
    goto :goto_2

    .line 77
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 78
    throw v0

    .line 79
    :catchall_0
    move-exception v0

    .line 80
    goto :goto_1

    .line 81
    :cond_5
    :goto_2
    iget-object p0, p0, Lliv;->d:Ljava/lang/Object;

    .line 82
    .line 83
    return-object p0
.end method

.method public final f()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lliv;->d:Ljava/lang/Object;

    .line 3
    .line 4
    return-void
.end method

.method public final g(Landroid/content/Context;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lliv;->d:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p0, p0, Lliv;->c:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lnj;

    .line 20
    .line 21
    invoke-interface {p1}, Lnj;->a()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    return-void
.end method
