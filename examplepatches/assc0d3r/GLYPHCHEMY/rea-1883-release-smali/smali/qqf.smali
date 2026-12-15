.class public final Lqqf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;
.implements Lqzl;
.implements Lomf;


# static fields
.field static final a:Lona;

.field public static final synthetic e:I

.field private static final f:Lxhg;

.field private static volatile g:Lqqf;


# instance fields
.field public final b:Lqzm;

.field public c:Lqpw;

.field public d:Lqpy;

.field private final h:Landroid/content/Context;

.field private final i:Z

.field private final j:Lqpw;

.field private k:Lwyx;

.field private l:Lwyx;

.field private m:I

.field private n:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqqf;->f:Lxhg;

    .line 8
    .line 9
    const-string v0, "additional_oem_configs"

    .line 10
    .line 11
    sget-object v1, Lqpw;->a:Lqpw;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lqqf;->a:Lona;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    sput-object v0, Lqqf;->g:Lqqf;

    .line 21
    .line 22
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 11

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lqqf;->k:Lwyx;

    .line 7
    .line 8
    iput-object v0, p0, Lqqf;->l:Lwyx;

    .line 9
    .line 10
    sget-object v0, Lqpy;->b:Lqpy;

    .line 11
    .line 12
    iput-object v0, p0, Lqqf;->d:Lqpy;

    .line 13
    .line 14
    const/4 v1, -0x1

    .line 15
    iput v1, p0, Lqqf;->m:I

    .line 16
    .line 17
    iput-object p1, p0, Lqqf;->h:Landroid/content/Context;

    .line 18
    .line 19
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    iput-boolean v0, p0, Lqqf;->i:Z

    .line 24
    .line 25
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iput-object p1, p0, Lqqf;->b:Lqzm;

    .line 30
    .line 31
    const-string v0, "oem_configs_for_test"

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-virtual {p1, v0, v2}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    if-eqz v5, :cond_0

    .line 39
    .line 40
    :try_start_0
    const-string v9, "OemConfigs.java"

    .line 41
    .line 42
    const/4 p1, 0x0

    .line 43
    invoke-static {v5, p1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 44
    .line 45
    .line 46
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 47
    :try_start_1
    sget-object v3, Lqpw;->a:Lqpw;

    .line 48
    .line 49
    array-length v4, v0

    .line 50
    sget-object v6, Laawt;->a:Laawt;

    .line 51
    .line 52
    invoke-static {v3, v0, p1, v4, v6}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-static {p1}, Laaxe;->S(Laaxe;)V

    .line 57
    .line 58
    .line 59
    check-cast p1, Lqpw;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :catch_0
    move-exception v0

    .line 63
    move-object p1, v0

    .line 64
    move-object v10, p1

    .line 65
    :try_start_2
    sget-object p1, Lqqf;->f:Lxhg;

    .line 66
    .line 67
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    const-string v6, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 72
    .line 73
    const-string v7, "base64StringToConfigs"

    .line 74
    .line 75
    const-string v4, "Failed to decode %s to OEM configs."

    .line 76
    .line 77
    const/16 v8, 0x43d

    .line 78
    .line 79
    invoke-static/range {v3 .. v10}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :catch_1
    move-exception v0

    .line 84
    move-object p1, v0

    .line 85
    move-object v9, p1

    .line 86
    sget-object p1, Lqqf;->f:Lxhg;

    .line 87
    .line 88
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    const/16 v7, 0x103

    .line 93
    .line 94
    const-string v8, "OemConfigs.java"

    .line 95
    .line 96
    const-string v4, "Failed to load OEM configs from from preferences."

    .line 97
    .line 98
    const-string v5, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 99
    .line 100
    const-string v6, "loadFromPreferencesForTest"

    .line 101
    .line 102
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    :cond_0
    :goto_0
    move-object p1, v2

    .line 106
    :goto_1
    if-nez p1, :cond_2

    .line 107
    .line 108
    sget-object v0, Lrod;->b:Lrod;

    .line 109
    .line 110
    const-string v3, "ro.com.google.ime.config_file"

    .line 111
    .line 112
    invoke-virtual {v0, v3}, Lrod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    const-string v4, "OemConfigs.java"

    .line 121
    .line 122
    if-nez v0, :cond_2

    .line 123
    .line 124
    sget v0, Lqht;->a:I

    .line 125
    .line 126
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 127
    .line 128
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lqhw;

    .line 133
    .line 134
    sget-object v5, Lqqe;->a:Lqqe;

    .line 135
    .line 136
    invoke-interface {v0, v5}, Lqhw;->e(Lqif;)Lqib;

    .line 137
    .line 138
    .line 139
    move-result-object v5

    .line 140
    :try_start_3
    const-string v0, ".zip"

    .line 141
    .line 142
    invoke-virtual {v3, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    if-eqz v0, :cond_1

    .line 147
    .line 148
    new-instance v0, Ljava/util/zip/InflaterInputStream;

    .line 149
    .line 150
    new-instance v6, Ljava/io/FileInputStream;

    .line 151
    .line 152
    invoke-direct {v6, v3}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-direct {v0, v6}, Ljava/util/zip/InflaterInputStream;-><init>(Ljava/io/InputStream;)V

    .line 156
    .line 157
    .line 158
    goto :goto_2

    .line 159
    :cond_1
    new-instance v0, Ljava/io/FileInputStream;

    .line 160
    .line 161
    invoke-direct {v0, v3}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 162
    .line 163
    .line 164
    :goto_2
    move-object v6, v0

    .line 165
    :try_start_4
    sget-object v0, Lqpw;->a:Lqpw;

    .line 166
    .line 167
    sget v7, Laawj;->l:I

    .line 168
    .line 169
    new-instance v7, Laawi;

    .line 170
    .line 171
    const/16 v8, 0x1000

    .line 172
    .line 173
    invoke-direct {v7, v6, v8}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 174
    .line 175
    .line 176
    sget-object v8, Laawt;->a:Laawt;

    .line 177
    .line 178
    invoke-static {v0, v7, v8}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 183
    .line 184
    .line 185
    check-cast v0, Lqpw;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 186
    .line 187
    :try_start_5
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_2
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 188
    .line 189
    .line 190
    invoke-interface {v5}, Lqib;->b()V

    .line 191
    .line 192
    .line 193
    move-object v2, v0

    .line 194
    goto :goto_4

    .line 195
    :catchall_0
    move-exception v0

    .line 196
    move-object v7, v0

    .line 197
    :try_start_6
    invoke-virtual {v6}, Ljava/io/InputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 198
    .line 199
    .line 200
    goto :goto_3

    .line 201
    :catchall_1
    move-exception v0

    .line 202
    :try_start_7
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 203
    .line 204
    .line 205
    :goto_3
    throw v7
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 206
    :catch_2
    move-exception v0

    .line 207
    :try_start_8
    sget-object v6, Lqqf;->f:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v6

    .line 213
    check-cast v6, Lxhd;

    .line 214
    .line 215
    invoke-interface {v6, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lxhd;

    .line 220
    .line 221
    const-string v6, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 222
    .line 223
    const-string v7, "loadFromFile"

    .line 224
    .line 225
    const/16 v8, 0x115

    .line 226
    .line 227
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    check-cast v0, Lxhd;

    .line 232
    .line 233
    const-string v4, "Fail to parse configs from %s"

    .line 234
    .line 235
    invoke-interface {v0, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 236
    .line 237
    .line 238
    invoke-interface {v5}, Lqib;->b()V

    .line 239
    .line 240
    .line 241
    goto :goto_4

    .line 242
    :catchall_2
    move-exception v0

    .line 243
    move-object p0, v0

    .line 244
    invoke-interface {v5}, Lqib;->b()V

    .line 245
    .line 246
    .line 247
    throw p0

    .line 248
    :cond_2
    :goto_4
    iput-object v2, p0, Lqqf;->j:Lqpw;

    .line 249
    .line 250
    sget-object v0, Lobw;->b:Lobw;

    .line 251
    .line 252
    invoke-virtual {v0, p0}, Lobw;->a(Lobz;)V

    .line 253
    .line 254
    .line 255
    invoke-direct {p0, v1}, Lqqf;->k(I)V

    .line 256
    .line 257
    .line 258
    if-eqz p1, :cond_3

    .line 259
    .line 260
    sget-object v0, Lqpy;->d:Lqpy;

    .line 261
    .line 262
    invoke-direct {p0, p1, v0}, Lqqf;->l(Lqpw;Lqpy;)V

    .line 263
    .line 264
    .line 265
    goto :goto_5

    .line 266
    :cond_3
    invoke-direct {p0}, Lqqf;->m()V

    .line 267
    .line 268
    .line 269
    sget-object p1, Lqqf;->a:Lona;

    .line 270
    .line 271
    sget-object v0, Lnqi;->a:Lnqi;

    .line 272
    .line 273
    invoke-virtual {p1, p0, v0}, Lona;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 274
    .line 275
    .line 276
    :goto_5
    iget-boolean p1, p0, Lqqf;->i:Z

    .line 277
    .line 278
    if-nez p1, :cond_4

    .line 279
    .line 280
    iget-object p1, p0, Lqqf;->b:Lqzm;

    .line 281
    .line 282
    const-string v0, "current_oem_display_config_index"

    .line 283
    .line 284
    invoke-virtual {p1, p0, v0}, Lqzm;->aa(Lqzl;Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    :cond_4
    return-void
.end method

.method public static a(Landroid/content/Context;)Lqqf;
    .locals 2

    .line 1
    sget-object v0, Lqqf;->g:Lqqf;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lqqf;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lqqf;->g:Lqqf;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lqqf;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Lqqf;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lqqf;->g:Lqqf;

    .line 22
    .line 23
    :cond_0
    monitor-exit v1

    .line 24
    goto :goto_1

    .line 25
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    :goto_1
    return-object v0
.end method

.method private static e(Lqpu;)Ljava/lang/Object;
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_9

    .line 3
    .line 4
    iget v1, p0, Lqpu;->b:I

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x2

    .line 9
    const/4 v5, 0x1

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    if-eq v1, v5, :cond_2

    .line 13
    .line 14
    if-eq v1, v4, :cond_1

    .line 15
    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    move v6, v2

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v6, v3

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move v6, v4

    .line 23
    goto :goto_0

    .line 24
    :cond_2
    move v6, v5

    .line 25
    goto :goto_0

    .line 26
    :cond_3
    const/4 v6, 0x4

    .line 27
    :goto_0
    if-eqz v6, :cond_a

    .line 28
    .line 29
    add-int/lit8 v6, v6, -0x1

    .line 30
    .line 31
    if-eqz v6, :cond_7

    .line 32
    .line 33
    if-eq v6, v5, :cond_5

    .line 34
    .line 35
    if-ne v6, v4, :cond_9

    .line 36
    .line 37
    if-ne v1, v3, :cond_4

    .line 38
    .line 39
    iget-object p0, p0, Lqpu;->c:Ljava/lang/Object;

    .line 40
    .line 41
    move-object v0, p0

    .line 42
    check-cast v0, Ljava/lang/String;

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_4
    const-string v0, ""

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_5
    if-ne v1, v4, :cond_6

    .line 49
    .line 50
    iget-object p0, p0, Lqpu;->c:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Ljava/lang/Integer;

    .line 53
    .line 54
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    :cond_6
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    goto :goto_1

    .line 63
    :cond_7
    if-ne v1, v5, :cond_8

    .line 64
    .line 65
    iget-object p0, p0, Lqpu;->c:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    :cond_8
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    :cond_9
    :goto_1
    return-object v0

    .line 78
    :cond_a
    throw v0
.end method

.method private final f(I)Ljava/util/Map;
    .locals 0

    .line 1
    iget-object p0, p0, Lqqf;->c:Lqpw;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    if-ltz p1, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Lqpw;->d:Laaxu;

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lqpt;

    .line 14
    .line 15
    iget-object p0, p0, Lqpt;->d:Lqpv;

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    sget-object p0, Lqpv;->a:Lqpv;

    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Lqpv;->c:Laayf;

    .line 22
    .line 23
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    sget-object p0, Lxei;->b:Lwze;

    .line 29
    .line 30
    :goto_0
    return-object p0
.end method

.method private final g(Lqpw;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lqqf;->c:Lqpw;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lqpw;->a:Lqpw;

    .line 6
    .line 7
    :cond_0
    if-eqz p1, :cond_1

    .line 8
    .line 9
    iget-object p1, p1, Lqpw;->c:Laayf;

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iget-object v1, v0, Lqpw;->c:Laayf;

    .line 20
    .line 21
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-static {p1, v1}, Lxku;->l(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    sget-object p1, Lxej;->a:Lxej;

    .line 35
    .line 36
    :goto_0
    invoke-static {}, Lqht;->b()Lqhw;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    sget-object v2, Lqqe;->b:Lqqe;

    .line 41
    .line 42
    invoke-interface {v1, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    iget-object v2, v0, Lqpw;->b:Laayf;

    .line 47
    .line 48
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    new-instance v3, Lwza;

    .line 53
    .line 54
    const/4 v4, 0x4

    .line 55
    invoke-direct {v3, v4}, Lwza;-><init>(I)V

    .line 56
    .line 57
    .line 58
    invoke-interface {v2}, Ljava/util/Map;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    const/4 v5, 0x0

    .line 63
    if-nez v4, :cond_2

    .line 64
    .line 65
    iget-object v4, p0, Lqqf;->b:Lqzm;

    .line 66
    .line 67
    invoke-virtual {v4}, Lqzm;->F()Lqyr;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    invoke-static {v2, v6, v3, v5}, Lqqf;->j(Ljava/util/Map;Lqyr;Lwza;Z)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v4, v6}, Lqzm;->Q(Lqyr;)V

    .line 75
    .line 76
    .line 77
    :cond_2
    iget-object v2, p0, Lqqf;->b:Lqzm;

    .line 78
    .line 79
    const/4 v4, 0x1

    .line 80
    invoke-virtual {v3, v4}, Lwza;->f(Z)Lwze;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    invoke-virtual {v2, v3, v5}, Lqzm;->af(Lwze;Z)V

    .line 85
    .line 86
    .line 87
    iget-object v0, v0, Lqpw;->c:Laayf;

    .line 88
    .line 89
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-static {v0, p1}, Lqqf;->h(Ljava/util/Map;Ljava/util/Set;)V

    .line 94
    .line 95
    .line 96
    iget-object p1, p0, Lqqf;->h:Landroid/content/Context;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lqqf;->d(Landroid/content/Context;)Z

    .line 99
    .line 100
    .line 101
    invoke-interface {v1}, Lqib;->b()V

    .line 102
    .line 103
    .line 104
    return-void
.end method

.method private static h(Ljava/util/Map;Ljava/util/Set;)V
    .locals 4

    .line 1
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_7

    .line 12
    .line 13
    :cond_0
    sget-object v0, Lonp;->e:Lonp;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-static {v0, v1, v2}, Lomk;->q(Lonp;ZLjava/lang/String;)Lomi;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :try_start_0
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_5

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Ljava/util/Map$Entry;

    .line 40
    .line 41
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Lqpu;

    .line 46
    .line 47
    invoke-static {v2}, Lqqf;->e(Lqpu;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    if-eqz v2, :cond_4

    .line 52
    .line 53
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Ljava/lang/String;

    .line 58
    .line 59
    instance-of v3, v2, Ljava/lang/Boolean;

    .line 60
    .line 61
    if-eqz v3, :cond_1

    .line 62
    .line 63
    check-cast v2, Ljava/lang/Boolean;

    .line 64
    .line 65
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    invoke-virtual {v0, v1, v2}, Lomi;->e(Ljava/lang/String;Z)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_1
    instance-of v3, v2, Ljava/lang/Integer;

    .line 74
    .line 75
    if-eqz v3, :cond_2

    .line 76
    .line 77
    check-cast v2, Ljava/lang/Integer;

    .line 78
    .line 79
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    int-to-long v2, v2

    .line 84
    invoke-virtual {v0, v1, v2, v3}, Lomi;->i(Ljava/lang/String;J)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    instance-of v3, v2, Ljava/lang/String;

    .line 89
    .line 90
    if-eqz v3, :cond_3

    .line 91
    .line 92
    check-cast v2, Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {v0, v1, v2}, Lomi;->j(Ljava/lang/String;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 99
    .line 100
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    new-instance v1, Ljava/lang/StringBuilder;

    .line 109
    .line 110
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 111
    .line 112
    .line 113
    const-string v2, "Unsupported type: "

    .line 114
    .line 115
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0

    .line 129
    :cond_4
    :goto_1
    goto :goto_0

    .line 130
    :cond_5
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    if-eqz p1, :cond_6

    .line 139
    .line 140
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    check-cast p1, Ljava/lang/String;

    .line 145
    .line 146
    invoke-virtual {v0, p1}, Lomi;->d(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 147
    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_6
    invoke-virtual {v0}, Lomi;->close()V

    .line 151
    .line 152
    .line 153
    :cond_7
    return-void

    .line 154
    :catchall_0
    move-exception p0

    .line 155
    :try_start_1
    invoke-virtual {v0}, Lomi;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 156
    .line 157
    .line 158
    goto :goto_3

    .line 159
    :catchall_1
    move-exception p1

    .line 160
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 161
    .line 162
    .line 163
    :goto_3
    throw p0
.end method

.method private static i(Landroid/util/Printer;Ljava/util/Map;Ljava/util/Map;)V
    .locals 7

    .line 1
    new-instance v0, Loca;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Loca;-><init>(Landroid/util/Printer;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "Features:"

    .line 7
    .line 8
    invoke-interface {p0, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x1

    .line 24
    const/4 v3, 0x0

    .line 25
    const/4 v4, 0x2

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Ljava/util/Map$Entry;

    .line 33
    .line 34
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    new-array v4, v4, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v6, v4, v3

    .line 43
    .line 44
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Lqpu;

    .line 49
    .line 50
    invoke-static {v1}, Lqqf;->e(Lqpu;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    aput-object v1, v4, v2

    .line 55
    .line 56
    const-string v1, "%s: %s"

    .line 57
    .line 58
    invoke-static {v5, v1, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-interface {v0, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    const-string p1, "Preferences:"

    .line 67
    .line 68
    invoke-interface {p0, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-interface {p2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-eqz p1, :cond_2

    .line 84
    .line 85
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    check-cast p1, Ljava/util/Map$Entry;

    .line 90
    .line 91
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    check-cast p2, Lqpz;

    .line 96
    .line 97
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 98
    .line 99
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    iget-boolean v5, p2, Lqpz;->d:Z

    .line 104
    .line 105
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    iget-object p2, p2, Lqpz;->c:Lqpu;

    .line 110
    .line 111
    if-nez p2, :cond_1

    .line 112
    .line 113
    sget-object p2, Lqpu;->a:Lqpu;

    .line 114
    .line 115
    :cond_1
    invoke-static {p2}, Lqqf;->e(Lqpu;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    const/4 v6, 0x3

    .line 120
    new-array v6, v6, [Ljava/lang/Object;

    .line 121
    .line 122
    aput-object p1, v6, v3

    .line 123
    .line 124
    aput-object v5, v6, v2

    .line 125
    .line 126
    aput-object p2, v6, v4

    .line 127
    .line 128
    const-string p1, "%s: invisible=%s value=%s"

    .line 129
    .line 130
    invoke-static {v1, p1, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-interface {v0, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_2
    return-void
.end method

.method private static j(Ljava/util/Map;Lqyr;Lwza;Z)V
    .locals 5

    .line 1
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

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
    move-result v0

    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Ljava/util/Map$Entry;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lqpz;

    .line 26
    .line 27
    iget-object v2, v1, Lqpz;->c:Lqpu;

    .line 28
    .line 29
    if-nez v2, :cond_0

    .line 30
    .line 31
    sget-object v2, Lqpu;->a:Lqpu;

    .line 32
    .line 33
    :cond_0
    invoke-static {v2}, Lqqf;->e(Lqpu;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Ljava/lang/String;

    .line 42
    .line 43
    iget v3, v1, Lqpz;->b:I

    .line 44
    .line 45
    and-int/lit8 v3, v3, 0x2

    .line 46
    .line 47
    const/4 v4, 0x0

    .line 48
    if-eqz v3, :cond_3

    .line 49
    .line 50
    iget-boolean v1, v1, Lqpz;->d:Z

    .line 51
    .line 52
    if-eqz v1, :cond_2

    .line 53
    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    move-object v1, v2

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    sget-object v1, Lqzm;->b:Ljava/lang/Object;

    .line 59
    .line 60
    :goto_1
    invoke-virtual {p2, v0, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    const/4 v4, 0x1

    .line 64
    goto :goto_2

    .line 65
    :cond_2
    if-eqz p3, :cond_3

    .line 66
    .line 67
    sget-object v1, Lqzm;->c:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-virtual {p2, v0, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :cond_3
    :goto_2
    if-eqz v2, :cond_4

    .line 73
    .line 74
    if-nez v4, :cond_4

    .line 75
    .line 76
    iget-object v1, p1, Lqyr;->a:Ljava/util/Map;

    .line 77
    .line 78
    invoke-interface {v1, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    :cond_4
    goto :goto_0

    .line 82
    :cond_5
    return-void
.end method

.method private final k(I)V
    .locals 1

    .line 1
    iput p1, p0, Lqqf;->m:I

    .line 2
    .line 3
    iget-boolean v0, p0, Lqqf;->i:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqqf;->b:Lqzm;

    .line 8
    .line 9
    const-string v0, "current_oem_display_config_index"

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private final l(Lqpw;Lqpy;)V
    .locals 9

    .line 1
    iput-object p1, p0, Lqqf;->c:Lqpw;

    .line 2
    .line 3
    iput-object p2, p0, Lqqf;->d:Lqpy;

    .line 4
    .line 5
    sget-object p2, Lqqf;->f:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    check-cast p2, Lxhd;

    .line 12
    .line 13
    const/16 v0, 0xb1

    .line 14
    .line 15
    const-string v1, "OemConfigs.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 18
    .line 19
    const-string v3, "updateConfigs"

    .line 20
    .line 21
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    check-cast p2, Lxhd;

    .line 26
    .line 27
    const-string v0, "OEM configs apply status: %s"

    .line 28
    .line 29
    iget-object v1, p0, Lqqf;->d:Lqpy;

    .line 30
    .line 31
    invoke-interface {p2, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 p2, 0x0

    .line 35
    if-eqz p1, :cond_0

    .line 36
    .line 37
    iget-object v0, p1, Lqpw;->d:Laaxu;

    .line 38
    .line 39
    invoke-interface {v0}, Laaxu;->size()I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move v0, p2

    .line 45
    :goto_0
    sget-object v1, Lxed;->a:Lwyx;

    .line 46
    .line 47
    const/4 v2, 0x1

    .line 48
    if-eqz p1, :cond_3

    .line 49
    .line 50
    if-lez v0, :cond_3

    .line 51
    .line 52
    new-instance v1, Lwys;

    .line 53
    .line 54
    invoke-direct {v1, v0}, Lwym;-><init>(I)V

    .line 55
    .line 56
    .line 57
    new-instance v3, Lwys;

    .line 58
    .line 59
    invoke-direct {v3, v0}, Lwym;-><init>(I)V

    .line 60
    .line 61
    .line 62
    iget-object v4, p1, Lqpw;->d:Laaxu;

    .line 63
    .line 64
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    if-eqz v5, :cond_2

    .line 73
    .line 74
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    check-cast v5, Lqpt;

    .line 79
    .line 80
    iget-object v6, p0, Lqqf;->b:Lqzm;

    .line 81
    .line 82
    invoke-virtual {v6}, Lqzm;->F()Lqyr;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    new-instance v7, Lwza;

    .line 87
    .line 88
    const/4 v8, 0x4

    .line 89
    invoke-direct {v7, v8}, Lwza;-><init>(I)V

    .line 90
    .line 91
    .line 92
    iget-object v5, v5, Lqpt;->d:Lqpv;

    .line 93
    .line 94
    if-nez v5, :cond_1

    .line 95
    .line 96
    sget-object v5, Lqpv;->a:Lqpv;

    .line 97
    .line 98
    :cond_1
    iget-object v5, v5, Lqpv;->b:Laayf;

    .line 99
    .line 100
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    invoke-static {v5, v6, v7, v2}, Lqqf;->j(Ljava/util/Map;Lqyr;Lwza;Z)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v6}, Lqyr;->a()Lwze;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    invoke-virtual {v1, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v7, p2}, Lwza;->f(Z)Lwze;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    invoke-virtual {v3, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_2
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    goto :goto_2

    .line 131
    :cond_3
    move-object v3, v1

    .line 132
    :goto_2
    iput-object v1, p0, Lqqf;->k:Lwyx;

    .line 133
    .line 134
    iput-object v3, p0, Lqqf;->l:Lwyx;

    .line 135
    .line 136
    if-eqz p1, :cond_5

    .line 137
    .line 138
    sget-object p0, Lqqj;->a:Lqpc;

    .line 139
    .line 140
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 141
    .line 142
    .line 143
    if-lez v0, :cond_4

    .line 144
    .line 145
    sget-object p0, Lqqj;->b:Lqpc;

    .line 146
    .line 147
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 148
    .line 149
    .line 150
    goto :goto_3

    .line 151
    :cond_4
    sget-object p0, Lqqj;->b:Lqpc;

    .line 152
    .line 153
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 154
    .line 155
    .line 156
    goto :goto_3

    .line 157
    :cond_5
    const/4 p0, 0x2

    .line 158
    new-array p0, p0, [Lqpc;

    .line 159
    .line 160
    sget-object p1, Lqqj;->a:Lqpc;

    .line 161
    .line 162
    aput-object p1, p0, p2

    .line 163
    .line 164
    sget-object p1, Lqqj;->b:Lqpc;

    .line 165
    .line 166
    aput-object p1, p0, v2

    .line 167
    .line 168
    invoke-static {p0}, Lqpg;->d([Lqpc;)V

    .line 169
    .line 170
    .line 171
    :goto_3
    return-void
.end method

.method private final m()V
    .locals 6

    .line 1
    sget-object v0, Lqqf;->a:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqpw;

    .line 8
    .line 9
    sget-object v1, Lqpw;->a:Lqpw;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    iget-object v2, p0, Lqqf;->j:Lqpw;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    move-object v0, v2

    .line 20
    goto/16 :goto_3

    .line 21
    .line 22
    :cond_0
    if-eqz v2, :cond_9

    .line 23
    .line 24
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1, v0}, Laawz;->T(Laaxe;)V

    .line 29
    .line 30
    .line 31
    iget-object v2, v2, Lqpw;->d:Laaxu;

    .line 32
    .line 33
    invoke-interface {v2}, Laaxu;->size()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_8

    .line 38
    .line 39
    iget-object v0, v0, Lqpw;->d:Laaxu;

    .line 40
    .line 41
    invoke-interface {v0}, Laaxu;->size()I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_8

    .line 46
    .line 47
    new-instance v0, Ljava/util/HashMap;

    .line 48
    .line 49
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 50
    .line 51
    .line 52
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v2, Lqpw;

    .line 55
    .line 56
    iget-object v2, v2, Lqpw;->d:Laaxu;

    .line 57
    .line 58
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-eqz v3, :cond_5

    .line 71
    .line 72
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    check-cast v3, Lqpt;

    .line 77
    .line 78
    iget-object v4, v3, Lqpt;->c:Lqps;

    .line 79
    .line 80
    if-nez v4, :cond_1

    .line 81
    .line 82
    sget-object v4, Lqps;->a:Lqps;

    .line 83
    .line 84
    :cond_1
    invoke-virtual {v0, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    check-cast v5, Lqpv;

    .line 89
    .line 90
    if-eqz v5, :cond_3

    .line 91
    .line 92
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    iget-object v3, v3, Lqpt;->d:Lqpv;

    .line 97
    .line 98
    if-nez v3, :cond_2

    .line 99
    .line 100
    sget-object v3, Lqpv;->a:Lqpv;

    .line 101
    .line 102
    :cond_2
    invoke-virtual {v5, v3}, Laawz;->T(Laaxe;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    check-cast v3, Lqpv;

    .line 110
    .line 111
    invoke-virtual {v0, v4, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_3
    iget-object v3, v3, Lqpt;->d:Lqpv;

    .line 116
    .line 117
    if-nez v3, :cond_4

    .line 118
    .line 119
    sget-object v3, Lqpv;->a:Lqpv;

    .line 120
    .line 121
    :cond_4
    invoke-virtual {v0, v4, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    :goto_1
    goto :goto_0

    .line 125
    :cond_5
    invoke-virtual {v1}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast v2, Lqpw;

    .line 131
    .line 132
    sget-object v3, Laayr;->a:Laayr;

    .line 133
    .line 134
    iput-object v3, v2, Lqpw;->d:Laaxu;

    .line 135
    .line 136
    invoke-virtual {v0}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 145
    .line 146
    .line 147
    move-result v2

    .line 148
    if-eqz v2, :cond_7

    .line 149
    .line 150
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    check-cast v2, Ljava/util/Map$Entry;

    .line 155
    .line 156
    sget-object v3, Lqpt;->a:Lqpt;

    .line 157
    .line 158
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    check-cast v4, Lqps;

    .line 167
    .line 168
    invoke-virtual {v3}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v5, Lqpt;

    .line 174
    .line 175
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    iput-object v4, v5, Lqpt;->c:Lqps;

    .line 179
    .line 180
    iget v4, v5, Lqpt;->b:I

    .line 181
    .line 182
    or-int/lit8 v4, v4, 0x1

    .line 183
    .line 184
    iput v4, v5, Lqpt;->b:I

    .line 185
    .line 186
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    check-cast v2, Lqpv;

    .line 191
    .line 192
    invoke-virtual {v3}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v4, Lqpt;

    .line 198
    .line 199
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    iput-object v2, v4, Lqpt;->d:Lqpv;

    .line 203
    .line 204
    iget v2, v4, Lqpt;->b:I

    .line 205
    .line 206
    or-int/lit8 v2, v2, 0x2

    .line 207
    .line 208
    iput v2, v4, Lqpt;->b:I

    .line 209
    .line 210
    invoke-virtual {v1}, Laawz;->O()V

    .line 211
    .line 212
    .line 213
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast v2, Lqpw;

    .line 216
    .line 217
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 218
    .line 219
    .line 220
    move-result-object v3

    .line 221
    check-cast v3, Lqpt;

    .line 222
    .line 223
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    iget-object v4, v2, Lqpw;->d:Laaxu;

    .line 227
    .line 228
    invoke-interface {v4}, Laaxu;->c()Z

    .line 229
    .line 230
    .line 231
    move-result v5

    .line 232
    if-nez v5, :cond_6

    .line 233
    .line 234
    invoke-interface {v4}, Laaxu;->size()I

    .line 235
    .line 236
    .line 237
    move-result v5

    .line 238
    shl-int/lit8 v5, v5, 0x1

    .line 239
    .line 240
    invoke-interface {v4, v5}, Laaxu;->e(I)Laaxu;

    .line 241
    .line 242
    .line 243
    move-result-object v4

    .line 244
    iput-object v4, v2, Lqpw;->d:Laaxu;

    .line 245
    .line 246
    :cond_6
    iget-object v2, v2, Lqpw;->d:Laaxu;

    .line 247
    .line 248
    invoke-interface {v2, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 249
    .line 250
    .line 251
    goto :goto_2

    .line 252
    :cond_7
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    check-cast v0, Lqpw;

    .line 257
    .line 258
    goto :goto_3

    .line 259
    :cond_8
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    check-cast v0, Lqpw;

    .line 264
    .line 265
    :cond_9
    :goto_3
    if-eqz v0, :cond_a

    .line 266
    .line 267
    sget-object v1, Lqpy;->c:Lqpy;

    .line 268
    .line 269
    goto :goto_4

    .line 270
    :cond_a
    sget-object v1, Lqpy;->b:Lqpy;

    .line 271
    .line 272
    :goto_4
    invoke-direct {p0, v0, v1}, Lqqf;->l(Lqpw;Lqpy;)V

    .line 273
    .line 274
    .line 275
    return-void
.end method

.method private final n(I)Z
    .locals 9

    .line 1
    iget v0, p0, Lqqf;->m:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq v0, p1, :cond_6

    .line 5
    .line 6
    sget-object v0, Lqqf;->f:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lxhd;

    .line 13
    .line 14
    const/16 v2, 0x17f

    .line 15
    .line 16
    const-string v3, "OemConfigs.java"

    .line 17
    .line 18
    const-string v4, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 19
    .line 20
    const-string v5, "switchToConditionalConfig"

    .line 21
    .line 22
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v2, "Switch to conditional oem config #%d"

    .line 29
    .line 30
    invoke-interface {v0, v2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lqqf;->b:Lqzm;

    .line 34
    .line 35
    const/4 v2, -0x1

    .line 36
    if-ne p1, v2, :cond_0

    .line 37
    .line 38
    sget-object v3, Lxei;->b:Lwze;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object v3, p0, Lqqf;->k:Lwyx;

    .line 42
    .line 43
    invoke-virtual {v3, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Lwze;

    .line 48
    .line 49
    :goto_0
    if-ne p1, v2, :cond_1

    .line 50
    .line 51
    sget-object v2, Lxei;->b:Lwze;

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_1
    iget-object v2, p0, Lqqf;->l:Lwyx;

    .line 55
    .line 56
    invoke-virtual {v2, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, Lwze;

    .line 61
    .line 62
    :goto_1
    sget-object v4, Lqzm;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Lxhd;

    .line 69
    .line 70
    const/16 v5, 0x4a0

    .line 71
    .line 72
    const-string v6, "Preferences.java"

    .line 73
    .line 74
    const-string v7, "com/google/android/libraries/inputmethod/preferences/Preferences"

    .line 75
    .line 76
    const-string v8, "onSwitchOemConditionalConfig"

    .line 77
    .line 78
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    check-cast v4, Lxhd;

    .line 83
    .line 84
    const-string v5, "Switch conditional config"

    .line 85
    .line 86
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    iget-object v4, v0, Lqzm;->g:Lwze;

    .line 90
    .line 91
    iget-object v5, v0, Lqzm;->j:Lwze;

    .line 92
    .line 93
    iput-object v3, v0, Lqzm;->g:Lwze;

    .line 94
    .line 95
    iput-object v2, v0, Lqzm;->j:Lwze;

    .line 96
    .line 97
    const/4 v6, 0x4

    .line 98
    new-array v7, v6, [Ljava/util/Set;

    .line 99
    .line 100
    invoke-virtual {v4}, Lwze;->f()Lxaf;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    aput-object v4, v7, v1

    .line 105
    .line 106
    invoke-virtual {v2}, Lwze;->f()Lxaf;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    const/4 v4, 0x1

    .line 111
    aput-object v2, v7, v4

    .line 112
    .line 113
    invoke-virtual {v5}, Lwze;->f()Lxaf;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    const/4 v5, 0x2

    .line 118
    aput-object v2, v7, v5

    .line 119
    .line 120
    const/4 v2, 0x3

    .line 121
    invoke-virtual {v3}, Lwze;->f()Lxaf;

    .line 122
    .line 123
    .line 124
    move-result-object v3

    .line 125
    aput-object v3, v7, v2

    .line 126
    .line 127
    invoke-static {v7}, Lpjh;->aV([Ljava/util/Set;)Lxaf;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    invoke-virtual {v0, v2}, Lqzm;->S(Ljava/util/Set;)V

    .line 132
    .line 133
    .line 134
    iget v0, p0, Lqqf;->m:I

    .line 135
    .line 136
    iget-object v2, p0, Lqqf;->c:Lqpw;

    .line 137
    .line 138
    if-eqz v2, :cond_5

    .line 139
    .line 140
    new-instance v3, Lwza;

    .line 141
    .line 142
    invoke-direct {v3, v6}, Lwza;-><init>(I)V

    .line 143
    .line 144
    .line 145
    new-instance v6, Lxad;

    .line 146
    .line 147
    invoke-direct {v6}, Lxad;-><init>()V

    .line 148
    .line 149
    .line 150
    iget-object v2, v2, Lqpw;->c:Laayf;

    .line 151
    .line 152
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    invoke-direct {p0, v0}, Lqqf;->f(I)Ljava/util/Map;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    invoke-direct {p0, p1}, Lqqf;->f(I)Ljava/util/Map;

    .line 161
    .line 162
    .line 163
    move-result-object v7

    .line 164
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    new-array v5, v5, [Ljava/util/Set;

    .line 169
    .line 170
    aput-object v0, v5, v1

    .line 171
    .line 172
    invoke-interface {v7}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    aput-object v0, v5, v4

    .line 177
    .line 178
    invoke-static {v5}, Lpjh;->aV([Ljava/util/Set;)Lxaf;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 187
    .line 188
    .line 189
    move-result v5

    .line 190
    if-eqz v5, :cond_4

    .line 191
    .line 192
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v5

    .line 196
    check-cast v5, Ljava/lang/String;

    .line 197
    .line 198
    invoke-interface {v7, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v8

    .line 202
    check-cast v8, Lqpu;

    .line 203
    .line 204
    if-nez v8, :cond_2

    .line 205
    .line 206
    invoke-interface {v2, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v8

    .line 210
    check-cast v8, Lqpu;

    .line 211
    .line 212
    :cond_2
    if-eqz v8, :cond_3

    .line 213
    .line 214
    invoke-virtual {v3, v5, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    goto :goto_3

    .line 218
    :cond_3
    invoke-virtual {v6, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    :goto_3
    goto :goto_2

    .line 222
    :cond_4
    invoke-virtual {v3, v1}, Lwza;->f(Z)Lwze;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-virtual {v6}, Lxad;->g()Lxaf;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    invoke-static {v0, v1}, Lqqf;->h(Ljava/util/Map;Ljava/util/Set;)V

    .line 231
    .line 232
    .line 233
    :cond_5
    invoke-direct {p0, p1}, Lqqf;->k(I)V

    .line 234
    .line 235
    .line 236
    move v1, v4

    .line 237
    :cond_6
    return v1
.end method


# virtual methods
.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lqqf;->n:Z

    .line 3
    .line 4
    iget-object v0, p0, Lqqf;->c:Lqpw;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-direct {p0, v0}, Lqqf;->g(Lqpw;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final d(Landroid/content/Context;)Z
    .locals 31

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Lqqf;->c:Lqpw;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    return v2

    .line 9
    :cond_0
    iget-object v3, v0, Lqpw;->d:Laaxu;

    .line 10
    .line 11
    invoke-interface {v3}, Laaxu;->size()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-lez v3, :cond_32

    .line 16
    .line 17
    iget-object v3, v0, Lqpw;->d:Laaxu;

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    :goto_0
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-ge v4, v0, :cond_32

    .line 25
    .line 26
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lqpt;

    .line 31
    .line 32
    iget-object v0, v0, Lqpt;->c:Lqps;

    .line 33
    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    sget-object v0, Lqps;->a:Lqps;

    .line 37
    .line 38
    :cond_1
    invoke-static/range {p1 .. p1}, Lnig;->e(Landroid/content/Context;)Landroid/view/Display;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    invoke-virtual {v5}, Landroid/view/Display;->getDisplayId()I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    invoke-virtual {v5}, Landroid/view/Display;->getName()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v10

    .line 50
    invoke-virtual {v5}, Landroid/view/Display;->getRotation()I

    .line 51
    .line 52
    .line 53
    move-result v7

    .line 54
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 55
    .line 56
    .line 57
    move-result-object v8

    .line 58
    invoke-virtual {v8}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 59
    .line 60
    .line 61
    move-result-object v8

    .line 62
    iget v8, v8, Landroid/content/res/Configuration;->orientation:I

    .line 63
    .line 64
    sget v9, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 65
    .line 66
    const/16 v11, 0x1f

    .line 67
    .line 68
    if-lt v9, v11, :cond_2

    .line 69
    .line 70
    invoke-static {v5}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/view/Display;)Landroid/hardware/display/DeviceProductInfo;

    .line 71
    .line 72
    .line 73
    move-result-object v9

    .line 74
    goto :goto_1

    .line 75
    :cond_2
    const/4 v9, 0x0

    .line 76
    :goto_1
    move-object v13, v9

    .line 77
    new-instance v9, Landroid/util/DisplayMetrics;

    .line 78
    .line 79
    invoke-direct {v9}, Landroid/util/DisplayMetrics;-><init>()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v5, v9}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V

    .line 83
    .line 84
    .line 85
    iget v5, v9, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 86
    .line 87
    iget v12, v9, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 88
    .line 89
    iget v14, v9, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 90
    .line 91
    int-to-float v14, v14

    .line 92
    iget v15, v9, Landroid/util/DisplayMetrics;->xdpi:F

    .line 93
    .line 94
    div-float/2addr v14, v15

    .line 95
    iget v15, v9, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 96
    .line 97
    int-to-float v15, v15

    .line 98
    iget v11, v9, Landroid/util/DisplayMetrics;->ydpi:F

    .line 99
    .line 100
    div-float/2addr v15, v11

    .line 101
    move-object/from16 v18, v3

    .line 102
    .line 103
    float-to-double v2, v14

    .line 104
    float-to-double v14, v15

    .line 105
    invoke-static {v2, v3, v14, v15}, Ljava/lang/Math;->hypot(DD)D

    .line 106
    .line 107
    .line 108
    move-result-wide v2

    .line 109
    double-to-float v2, v2

    .line 110
    iget v3, v9, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 111
    .line 112
    int-to-float v3, v3

    .line 113
    iget v9, v9, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 114
    .line 115
    int-to-float v9, v9

    .line 116
    sget-object v19, Lqqf;->f:Lxhg;

    .line 117
    .line 118
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object v11

    .line 122
    check-cast v11, Lxhd;

    .line 123
    .line 124
    const/16 v14, 0x25c

    .line 125
    .line 126
    const-string v15, "OemConfigs.java"

    .line 127
    .line 128
    move/from16 v20, v2

    .line 129
    .line 130
    const-string v2, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 131
    .line 132
    move/from16 v17, v3

    .line 133
    .line 134
    const-string v3, "checkIfConditionInfoMatched"

    .line 135
    .line 136
    invoke-interface {v11, v2, v3, v14, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    check-cast v3, Lxhd;

    .line 141
    .line 142
    move v11, v9

    .line 143
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 144
    .line 145
    .line 146
    move-result-object v9

    .line 147
    move v14, v11

    .line 148
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 149
    .line 150
    .line 151
    move-result-object v11

    .line 152
    move v15, v12

    .line 153
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 154
    .line 155
    .line 156
    move-result-object v12

    .line 157
    move/from16 v21, v14

    .line 158
    .line 159
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 160
    .line 161
    .line 162
    move-result-object v14

    .line 163
    move/from16 v22, v15

    .line 164
    .line 165
    invoke-static/range {v22 .. v22}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 166
    .line 167
    .line 168
    move-result-object v15

    .line 169
    const/16 v23, 0x1f

    .line 170
    .line 171
    invoke-static/range {v20 .. v20}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 172
    .line 173
    .line 174
    move-result-object v16

    .line 175
    div-float v21, v17, v21

    .line 176
    .line 177
    invoke-static/range {v21 .. v21}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 178
    .line 179
    .line 180
    move-result-object v17

    .line 181
    move/from16 v24, v8

    .line 182
    .line 183
    const-string v8, "Current display status: id=%d, name=%s, rotation=%d, orientation=%d, deviceProductInfo=%s, widthPixels=%d, heightPixels=%d, diagonalSize=%f, aspectRatio=%f"

    .line 184
    .line 185
    move/from16 v1, v23

    .line 186
    .line 187
    move-object/from16 v23, v2

    .line 188
    .line 189
    move v2, v1

    .line 190
    move v1, v7

    .line 191
    move-object v7, v3

    .line 192
    move v3, v1

    .line 193
    move/from16 v1, v22

    .line 194
    .line 195
    move/from16 v22, v4

    .line 196
    .line 197
    move v4, v1

    .line 198
    move/from16 v1, v24

    .line 199
    .line 200
    invoke-interface/range {v7 .. v17}, Lxhd;->U(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    iget v7, v0, Lqps;->b:I

    .line 204
    .line 205
    and-int/lit8 v8, v7, 0x1

    .line 206
    .line 207
    if-eqz v8, :cond_3

    .line 208
    .line 209
    iget v8, v0, Lqps;->c:I

    .line 210
    .line 211
    if-ne v8, v6, :cond_31

    .line 212
    .line 213
    :cond_3
    and-int/lit8 v7, v7, 0x2

    .line 214
    .line 215
    if-eqz v7, :cond_4

    .line 216
    .line 217
    iget-object v6, v0, Lqps;->d:Ljava/lang/String;

    .line 218
    .line 219
    invoke-virtual {v6, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    move-result v6

    .line 223
    if-eqz v6, :cond_31

    .line 224
    .line 225
    :cond_4
    iget v6, v0, Lqps;->b:I

    .line 226
    .line 227
    and-int/lit16 v7, v6, 0x800

    .line 228
    .line 229
    const/4 v8, 0x3

    .line 230
    const/4 v9, 0x2

    .line 231
    const/4 v10, 0x1

    .line 232
    if-eqz v7, :cond_9

    .line 233
    .line 234
    iget v7, v0, Lqps;->n:I

    .line 235
    .line 236
    invoke-static {v7}, La;->aw(I)I

    .line 237
    .line 238
    .line 239
    move-result v7

    .line 240
    if-nez v7, :cond_5

    .line 241
    .line 242
    move v7, v10

    .line 243
    :cond_5
    add-int/lit8 v7, v7, -0x2

    .line 244
    .line 245
    if-eqz v7, :cond_8

    .line 246
    .line 247
    if-eq v7, v10, :cond_7

    .line 248
    .line 249
    if-eq v7, v9, :cond_6

    .line 250
    .line 251
    if-ne v7, v8, :cond_8

    .line 252
    .line 253
    move v7, v8

    .line 254
    goto :goto_2

    .line 255
    :cond_6
    move v7, v9

    .line 256
    goto :goto_2

    .line 257
    :cond_7
    move v7, v10

    .line 258
    goto :goto_2

    .line 259
    :cond_8
    const/4 v7, 0x0

    .line 260
    :goto_2
    if-ne v7, v3, :cond_31

    .line 261
    .line 262
    :cond_9
    and-int/lit16 v6, v6, 0x1000

    .line 263
    .line 264
    if-eqz v6, :cond_d

    .line 265
    .line 266
    iget v3, v0, Lqps;->o:I

    .line 267
    .line 268
    invoke-static {v3}, La;->au(I)I

    .line 269
    .line 270
    .line 271
    move-result v3

    .line 272
    if-nez v3, :cond_a

    .line 273
    .line 274
    move v3, v10

    .line 275
    :cond_a
    add-int/lit8 v3, v3, -0x2

    .line 276
    .line 277
    if-eqz v3, :cond_c

    .line 278
    .line 279
    if-eq v3, v10, :cond_b

    .line 280
    .line 281
    if-ne v3, v9, :cond_c

    .line 282
    .line 283
    move v3, v9

    .line 284
    goto :goto_3

    .line 285
    :cond_b
    move v3, v10

    .line 286
    goto :goto_3

    .line 287
    :cond_c
    const/4 v3, 0x0

    .line 288
    :goto_3
    if-ne v1, v3, :cond_31

    .line 289
    .line 290
    :cond_d
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 291
    .line 292
    const/16 v3, 0x10

    .line 293
    .line 294
    if-lt v1, v2, :cond_19

    .line 295
    .line 296
    iget v1, v0, Lqps;->b:I

    .line 297
    .line 298
    and-int/lit8 v1, v1, 0x4

    .line 299
    .line 300
    if-eqz v1, :cond_19

    .line 301
    .line 302
    if-eqz v13, :cond_19

    .line 303
    .line 304
    iget-object v1, v0, Lqps;->e:Lqpx;

    .line 305
    .line 306
    if-nez v1, :cond_e

    .line 307
    .line 308
    sget-object v1, Lqpx;->a:Lqpx;

    .line 309
    .line 310
    :cond_e
    iget v2, v1, Lqpx;->b:I

    .line 311
    .line 312
    and-int/2addr v2, v10

    .line 313
    if-eqz v2, :cond_13

    .line 314
    .line 315
    iget v2, v1, Lqpx;->c:I

    .line 316
    .line 317
    invoke-static {v2}, La;->aw(I)I

    .line 318
    .line 319
    .line 320
    move-result v2

    .line 321
    if-nez v2, :cond_f

    .line 322
    .line 323
    move v2, v10

    .line 324
    :cond_f
    add-int/lit8 v2, v2, -0x2

    .line 325
    .line 326
    if-eqz v2, :cond_12

    .line 327
    .line 328
    if-eq v2, v10, :cond_11

    .line 329
    .line 330
    if-eq v2, v9, :cond_10

    .line 331
    .line 332
    if-ne v2, v8, :cond_12

    .line 333
    .line 334
    move v2, v8

    .line 335
    goto :goto_4

    .line 336
    :cond_10
    move v2, v9

    .line 337
    goto :goto_4

    .line 338
    :cond_11
    move v2, v10

    .line 339
    goto :goto_4

    .line 340
    :cond_12
    const/4 v2, 0x0

    .line 341
    :goto_4
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/hardware/display/DeviceProductInfo;)I

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    if-ne v2, v6, :cond_31

    .line 346
    .line 347
    :cond_13
    iget v2, v1, Lqpx;->b:I

    .line 348
    .line 349
    and-int/2addr v2, v9

    .line 350
    if-eqz v2, :cond_14

    .line 351
    .line 352
    iget v2, v1, Lqpx;->d:I

    .line 353
    .line 354
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m$1(Landroid/hardware/display/DeviceProductInfo;)I

    .line 355
    .line 356
    .line 357
    move-result v6

    .line 358
    if-ne v2, v6, :cond_31

    .line 359
    .line 360
    :cond_14
    iget v2, v1, Lqpx;->b:I

    .line 361
    .line 362
    and-int/lit8 v2, v2, 0x4

    .line 363
    .line 364
    if-eqz v2, :cond_15

    .line 365
    .line 366
    iget v2, v1, Lqpx;->e:I

    .line 367
    .line 368
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m$2(Landroid/hardware/display/DeviceProductInfo;)I

    .line 369
    .line 370
    .line 371
    move-result v6

    .line 372
    if-ne v2, v6, :cond_31

    .line 373
    .line 374
    :cond_15
    iget v2, v1, Lqpx;->b:I

    .line 375
    .line 376
    and-int/lit8 v2, v2, 0x8

    .line 377
    .line 378
    if-eqz v2, :cond_16

    .line 379
    .line 380
    iget-object v2, v1, Lqpx;->f:Ljava/lang/String;

    .line 381
    .line 382
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/hardware/display/DeviceProductInfo;)Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object v6

    .line 386
    invoke-virtual {v2, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 387
    .line 388
    .line 389
    move-result v2

    .line 390
    if-eqz v2, :cond_31

    .line 391
    .line 392
    :cond_16
    iget v2, v1, Lqpx;->b:I

    .line 393
    .line 394
    and-int/2addr v2, v3

    .line 395
    if-eqz v2, :cond_17

    .line 396
    .line 397
    iget v2, v1, Lqpx;->g:I

    .line 398
    .line 399
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m$3(Landroid/hardware/display/DeviceProductInfo;)I

    .line 400
    .line 401
    .line 402
    move-result v6

    .line 403
    if-ne v2, v6, :cond_31

    .line 404
    .line 405
    :cond_17
    iget v2, v1, Lqpx;->b:I

    .line 406
    .line 407
    and-int/lit8 v2, v2, 0x20

    .line 408
    .line 409
    if-eqz v2, :cond_18

    .line 410
    .line 411
    iget-object v2, v1, Lqpx;->h:Ljava/lang/String;

    .line 412
    .line 413
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m$1(Landroid/hardware/display/DeviceProductInfo;)Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object v6

    .line 417
    invoke-virtual {v2, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 418
    .line 419
    .line 420
    move-result v2

    .line 421
    if-eqz v2, :cond_31

    .line 422
    .line 423
    :cond_18
    iget v2, v1, Lqpx;->b:I

    .line 424
    .line 425
    and-int/lit8 v2, v2, 0x40

    .line 426
    .line 427
    if-eqz v2, :cond_19

    .line 428
    .line 429
    iget-object v1, v1, Lqpx;->i:Ljava/lang/String;

    .line 430
    .line 431
    invoke-static {v13}, Lpz$$ExternalSyntheticApiModelOutline6;->m$2(Landroid/hardware/display/DeviceProductInfo;)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object v2

    .line 435
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    move-result v1

    .line 439
    if-eqz v1, :cond_31

    .line 440
    .line 441
    :cond_19
    iget v1, v0, Lqps;->b:I

    .line 442
    .line 443
    and-int/lit8 v2, v1, 0x8

    .line 444
    .line 445
    if-eqz v2, :cond_1a

    .line 446
    .line 447
    iget v2, v0, Lqps;->f:I

    .line 448
    .line 449
    if-lt v5, v2, :cond_31

    .line 450
    .line 451
    :cond_1a
    and-int/lit8 v2, v1, 0x10

    .line 452
    .line 453
    if-eqz v2, :cond_1b

    .line 454
    .line 455
    iget v2, v0, Lqps;->g:I

    .line 456
    .line 457
    if-gt v5, v2, :cond_31

    .line 458
    .line 459
    :cond_1b
    and-int/lit8 v2, v1, 0x20

    .line 460
    .line 461
    if-eqz v2, :cond_1c

    .line 462
    .line 463
    iget v2, v0, Lqps;->h:I

    .line 464
    .line 465
    if-lt v4, v2, :cond_31

    .line 466
    .line 467
    :cond_1c
    and-int/lit8 v2, v1, 0x40

    .line 468
    .line 469
    if-eqz v2, :cond_1d

    .line 470
    .line 471
    iget v2, v0, Lqps;->i:I

    .line 472
    .line 473
    if-gt v4, v2, :cond_31

    .line 474
    .line 475
    :cond_1d
    and-int/lit16 v2, v1, 0x80

    .line 476
    .line 477
    if-eqz v2, :cond_1e

    .line 478
    .line 479
    iget v2, v0, Lqps;->j:F

    .line 480
    .line 481
    cmpl-float v2, v2, v20

    .line 482
    .line 483
    if-gtz v2, :cond_31

    .line 484
    .line 485
    :cond_1e
    and-int/lit16 v2, v1, 0x100

    .line 486
    .line 487
    if-eqz v2, :cond_1f

    .line 488
    .line 489
    iget v2, v0, Lqps;->k:F

    .line 490
    .line 491
    cmpg-float v2, v2, v20

    .line 492
    .line 493
    if-ltz v2, :cond_31

    .line 494
    .line 495
    :cond_1f
    and-int/lit16 v2, v1, 0x200

    .line 496
    .line 497
    if-eqz v2, :cond_20

    .line 498
    .line 499
    iget v2, v0, Lqps;->l:F

    .line 500
    .line 501
    cmpl-float v2, v2, v21

    .line 502
    .line 503
    if-gtz v2, :cond_31

    .line 504
    .line 505
    :cond_20
    and-int/lit16 v1, v1, 0x400

    .line 506
    .line 507
    if-eqz v1, :cond_21

    .line 508
    .line 509
    iget v1, v0, Lqps;->m:F

    .line 510
    .line 511
    cmpg-float v1, v1, v21

    .line 512
    .line 513
    if-ltz v1, :cond_31

    .line 514
    .line 515
    :cond_21
    iget-object v1, v0, Lqps;->p:Laaxu;

    .line 516
    .line 517
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 518
    .line 519
    .line 520
    move-result v2

    .line 521
    if-nez v2, :cond_28

    .line 522
    .line 523
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 524
    .line 525
    .line 526
    move-result-object v2

    .line 527
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 528
    .line 529
    .line 530
    move-result-object v1

    .line 531
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 532
    .line 533
    .line 534
    move-result v4

    .line 535
    if-eqz v4, :cond_28

    .line 536
    .line 537
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 538
    .line 539
    .line 540
    move-result-object v4

    .line 541
    check-cast v4, Lqqa;

    .line 542
    .line 543
    iget v5, v4, Lqqa;->b:I

    .line 544
    .line 545
    invoke-static {v5}, Lqqb;->b(I)Lqqb;

    .line 546
    .line 547
    .line 548
    move-result-object v5

    .line 549
    if-nez v5, :cond_22

    .line 550
    .line 551
    sget-object v5, Lqqb;->e:Lqqb;

    .line 552
    .line 553
    :cond_22
    iget-object v6, v4, Lqqa;->c:Ljava/lang/String;

    .line 554
    .line 555
    iget-object v7, v4, Lqqa;->d:Ljava/lang/String;

    .line 556
    .line 557
    iget-object v4, v4, Lqqa;->e:Ljava/lang/String;

    .line 558
    .line 559
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 560
    .line 561
    .line 562
    move-result v11

    .line 563
    const-string v12, "checkIfSettingsConfigsMatched"

    .line 564
    .line 565
    const-string v13, "OemConfigs.java"

    .line 566
    .line 567
    if-eqz v11, :cond_23

    .line 568
    .line 569
    invoke-virtual/range {v19 .. v19}, Lxgw;->d()Lxhu;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    check-cast v0, Lxhd;

    .line 574
    .line 575
    const/16 v1, 0x32e

    .line 576
    .line 577
    move-object/from16 v11, v23

    .line 578
    .line 579
    invoke-interface {v0, v11, v12, v1, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    check-cast v0, Lxhd;

    .line 584
    .line 585
    const-string v1, "Empty setting name."

    .line 586
    .line 587
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 588
    .line 589
    .line 590
    goto/16 :goto_b

    .line 591
    .line 592
    :cond_23
    move-object/from16 v11, v23

    .line 593
    .line 594
    :try_start_0
    invoke-virtual {v5}, Lqqb;->ordinal()I

    .line 595
    .line 596
    .line 597
    move-result v14

    .line 598
    if-eq v14, v10, :cond_26

    .line 599
    .line 600
    if-eq v14, v9, :cond_25

    .line 601
    .line 602
    if-eq v14, v8, :cond_24

    .line 603
    .line 604
    invoke-virtual/range {v19 .. v19}, Lxgw;->c()Lxhu;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    check-cast v0, Lxhd;

    .line 609
    .line 610
    const/16 v1, 0x33f

    .line 611
    .line 612
    invoke-interface {v0, v11, v12, v1, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    check-cast v0, Lxhd;

    .line 617
    .line 618
    const-string v1, "Unknown setting type %s !"

    .line 619
    .line 620
    invoke-virtual {v5}, Lqqb;->name()Ljava/lang/String;

    .line 621
    .line 622
    .line 623
    move-result-object v2

    .line 624
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 625
    .line 626
    .line 627
    goto/16 :goto_b

    .line 628
    .line 629
    :cond_24
    invoke-static {v2, v6}, Landroid/provider/Settings$Secure;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v14

    .line 633
    goto :goto_6

    .line 634
    :cond_25
    invoke-static {v2, v6}, Landroid/provider/Settings$System;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 635
    .line 636
    .line 637
    move-result-object v14

    .line 638
    goto :goto_6

    .line 639
    :cond_26
    invoke-static {v2, v6}, Landroid/provider/Settings$Global;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 640
    .line 641
    .line 642
    move-result-object v14
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 643
    :goto_6
    if-nez v14, :cond_27

    .line 644
    .line 645
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 646
    .line 647
    .line 648
    move-result-object v14

    .line 649
    check-cast v14, Lxhd;

    .line 650
    .line 651
    const/16 v15, 0x349

    .line 652
    .line 653
    invoke-interface {v14, v11, v12, v15, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 654
    .line 655
    .line 656
    move-result-object v12

    .line 657
    check-cast v12, Lxhd;

    .line 658
    .line 659
    const-string v13, "Setting \"%s\" (type=%s) does not exist, use default value \"%s\" instead"

    .line 660
    .line 661
    invoke-interface {v12, v13, v6, v5, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 662
    .line 663
    .line 664
    goto :goto_7

    .line 665
    :cond_27
    move-object v4, v14

    .line 666
    :goto_7
    invoke-virtual {v7, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 667
    .line 668
    .line 669
    move-result v4

    .line 670
    if-eqz v4, :cond_31

    .line 671
    .line 672
    move-object/from16 v23, v11

    .line 673
    .line 674
    goto/16 :goto_5

    .line 675
    .line 676
    :catch_0
    move-exception v0

    .line 677
    move-object/from16 v30, v0

    .line 678
    .line 679
    sget-object v0, Lqqf;->f:Lxhg;

    .line 680
    .line 681
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 682
    .line 683
    .line 684
    move-result-object v24

    .line 685
    const-string v27, "checkIfSettingsConfigsMatched"

    .line 686
    .line 687
    const/16 v28, 0x345

    .line 688
    .line 689
    const-string v25, "Failed to get system settings!"

    .line 690
    .line 691
    const-string v26, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 692
    .line 693
    move-object/from16 v29, v13

    .line 694
    .line 695
    invoke-static/range {v24 .. v30}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 696
    .line 697
    .line 698
    goto/16 :goto_b

    .line 699
    .line 700
    :cond_28
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 701
    .line 702
    .line 703
    move-result-object v1

    .line 704
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 705
    .line 706
    .line 707
    move-result-object v1

    .line 708
    iget-object v2, v0, Lqps;->q:Laaxu;

    .line 709
    .line 710
    invoke-interface {v2}, Laaxu;->size()I

    .line 711
    .line 712
    .line 713
    move-result v2

    .line 714
    if-lez v2, :cond_2c

    .line 715
    .line 716
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 717
    .line 718
    .line 719
    move-result-object v2

    .line 720
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;)Z

    .line 721
    .line 722
    .line 723
    move-result v2

    .line 724
    if-eqz v2, :cond_29

    .line 725
    .line 726
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 727
    .line 728
    .line 729
    move-result-object v2

    .line 730
    const/4 v4, 0x0

    .line 731
    goto :goto_8

    .line 732
    :cond_29
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 733
    .line 734
    .line 735
    move-result-object v2

    .line 736
    const/4 v4, 0x0

    .line 737
    invoke-static {v2, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 738
    .line 739
    .line 740
    move-result-object v2

    .line 741
    :goto_8
    iget-object v5, v0, Lqps;->q:Laaxu;

    .line 742
    .line 743
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 744
    .line 745
    .line 746
    move-result-object v5

    .line 747
    :goto_9
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 748
    .line 749
    .line 750
    move-result v6

    .line 751
    if-eqz v6, :cond_31

    .line 752
    .line 753
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 754
    .line 755
    .line 756
    move-result-object v6

    .line 757
    check-cast v6, Ljava/lang/String;

    .line 758
    .line 759
    invoke-static {v6}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 760
    .line 761
    .line 762
    move-result-object v6

    .line 763
    invoke-virtual {v2}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 764
    .line 765
    .line 766
    move-result-object v7

    .line 767
    invoke-virtual {v6}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 768
    .line 769
    .line 770
    move-result-object v8

    .line 771
    invoke-static {v7, v8}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 772
    .line 773
    .line 774
    move-result v7

    .line 775
    invoke-virtual {v6}, Ljava/util/Locale;->getCountry()Ljava/lang/String;

    .line 776
    .line 777
    .line 778
    move-result-object v8

    .line 779
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 780
    .line 781
    .line 782
    move-result v8

    .line 783
    if-nez v8, :cond_2a

    .line 784
    .line 785
    invoke-virtual {v2}, Ljava/util/Locale;->getCountry()Ljava/lang/String;

    .line 786
    .line 787
    .line 788
    move-result-object v8

    .line 789
    invoke-virtual {v6}, Ljava/util/Locale;->getCountry()Ljava/lang/String;

    .line 790
    .line 791
    .line 792
    move-result-object v6

    .line 793
    invoke-static {v8, v6}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 794
    .line 795
    .line 796
    move-result v6

    .line 797
    if-nez v6, :cond_2a

    .line 798
    .line 799
    move v6, v4

    .line 800
    goto :goto_a

    .line 801
    :cond_2a
    move v6, v10

    .line 802
    :goto_a
    if-eqz v7, :cond_2b

    .line 803
    .line 804
    if-nez v6, :cond_2c

    .line 805
    .line 806
    :cond_2b
    goto :goto_9

    .line 807
    :cond_2c
    iget-object v2, v0, Lqps;->r:Laaxu;

    .line 808
    .line 809
    invoke-interface {v2}, Laaxu;->size()I

    .line 810
    .line 811
    .line 812
    move-result v2

    .line 813
    if-lez v2, :cond_2d

    .line 814
    .line 815
    iget-object v2, v0, Lqps;->r:Laaxu;

    .line 816
    .line 817
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 818
    .line 819
    .line 820
    move-result-object v2

    .line 821
    new-instance v5, Lndx;

    .line 822
    .line 823
    const/16 v6, 0xf

    .line 824
    .line 825
    invoke-direct {v5, v1, v6}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 826
    .line 827
    .line 828
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 829
    .line 830
    .line 831
    move-result v1

    .line 832
    if-eqz v1, :cond_31

    .line 833
    .line 834
    :cond_2d
    iget-object v1, v0, Lqps;->s:Laaxu;

    .line 835
    .line 836
    invoke-interface {v1}, Laaxu;->size()I

    .line 837
    .line 838
    .line 839
    move-result v1

    .line 840
    if-gtz v1, :cond_2e

    .line 841
    .line 842
    iget-object v1, v0, Lqps;->t:Laaxu;

    .line 843
    .line 844
    invoke-interface {v1}, Laaxu;->size()I

    .line 845
    .line 846
    .line 847
    move-result v1

    .line 848
    if-lez v1, :cond_30

    .line 849
    .line 850
    :cond_2e
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 851
    .line 852
    .line 853
    move-result-object v1

    .line 854
    const-class v2, Lriy;

    .line 855
    .line 856
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    check-cast v1, Lriy;

    .line 861
    .line 862
    if-eqz v1, :cond_31

    .line 863
    .line 864
    iget-object v2, v0, Lqps;->s:Laaxu;

    .line 865
    .line 866
    invoke-interface {v2}, Laaxu;->size()I

    .line 867
    .line 868
    .line 869
    move-result v2

    .line 870
    if-lez v2, :cond_2f

    .line 871
    .line 872
    iget-object v2, v1, Lriy;->a:Ljava/lang/String;

    .line 873
    .line 874
    if-eqz v2, :cond_31

    .line 875
    .line 876
    iget-object v5, v0, Lqps;->s:Laaxu;

    .line 877
    .line 878
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 879
    .line 880
    .line 881
    move-result-object v5

    .line 882
    new-instance v6, Lndx;

    .line 883
    .line 884
    invoke-direct {v6, v2, v3}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 885
    .line 886
    .line 887
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 888
    .line 889
    .line 890
    move-result v2

    .line 891
    if-eqz v2, :cond_31

    .line 892
    .line 893
    :cond_2f
    iget-object v2, v0, Lqps;->t:Laaxu;

    .line 894
    .line 895
    invoke-interface {v2}, Laaxu;->size()I

    .line 896
    .line 897
    .line 898
    move-result v2

    .line 899
    if-lez v2, :cond_30

    .line 900
    .line 901
    iget-object v1, v1, Lriy;->b:Ljava/lang/String;

    .line 902
    .line 903
    if-eqz v1, :cond_31

    .line 904
    .line 905
    iget-object v0, v0, Lqps;->t:Laaxu;

    .line 906
    .line 907
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 908
    .line 909
    .line 910
    move-result-object v0

    .line 911
    new-instance v2, Lndx;

    .line 912
    .line 913
    const/16 v3, 0x11

    .line 914
    .line 915
    invoke-direct {v2, v1, v3}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 916
    .line 917
    .line 918
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 919
    .line 920
    .line 921
    move-result v0

    .line 922
    if-eqz v0, :cond_31

    .line 923
    .line 924
    :cond_30
    move-object/from16 v1, p0

    .line 925
    .line 926
    move/from16 v2, v22

    .line 927
    .line 928
    invoke-direct {v1, v2}, Lqqf;->n(I)Z

    .line 929
    .line 930
    .line 931
    move-result v2

    .line 932
    goto :goto_c

    .line 933
    :cond_31
    :goto_b
    move-object/from16 v1, p0

    .line 934
    .line 935
    move/from16 v2, v22

    .line 936
    .line 937
    add-int/lit8 v0, v2, 0x1

    .line 938
    .line 939
    move v4, v0

    .line 940
    move-object/from16 v3, v18

    .line 941
    .line 942
    goto/16 :goto_0

    .line 943
    .line 944
    :cond_32
    const/4 v0, -0x1

    .line 945
    invoke-direct {v1, v0}, Lqqf;->n(I)Z

    .line 946
    .line 947
    .line 948
    move-result v2

    .line 949
    :goto_c
    return v2
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lqqf;->c:Lqpw;

    .line 6
    .line 7
    if-eqz v2, :cond_2c

    .line 8
    .line 9
    const-string v3, "OemConfigs:"

    .line 10
    .line 11
    invoke-interface {v1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance v3, Loca;

    .line 15
    .line 16
    invoke-direct {v3, v1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 17
    .line 18
    .line 19
    new-instance v1, Loca;

    .line 20
    .line 21
    invoke-direct {v1, v3}, Loca;-><init>(Landroid/util/Printer;)V

    .line 22
    .line 23
    .line 24
    const-string v4, "Default configs:"

    .line 25
    .line 26
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v4, v2, Lqpw;->c:Laayf;

    .line 30
    .line 31
    invoke-static {v4}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    iget-object v5, v2, Lqpw;->b:Laayf;

    .line 36
    .line 37
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    invoke-static {v1, v4, v5}, Lqqf;->i(Landroid/util/Printer;Ljava/util/Map;Ljava/util/Map;)V

    .line 42
    .line 43
    .line 44
    iget-object v2, v2, Lqpw;->d:Laaxu;

    .line 45
    .line 46
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-nez v4, :cond_2b

    .line 51
    .line 52
    new-instance v4, Loca;

    .line 53
    .line 54
    invoke-direct {v4, v1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 55
    .line 56
    .line 57
    const/4 v5, 0x0

    .line 58
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-ge v5, v6, :cond_2a

    .line 63
    .line 64
    const-string v6, "Conditional Config #"

    .line 65
    .line 66
    invoke-static {v5, v6}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    invoke-interface {v3, v6}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    check-cast v6, Lqpt;

    .line 78
    .line 79
    const-string v7, "ConditionInfo:"

    .line 80
    .line 81
    invoke-interface {v1, v7}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    iget-object v7, v6, Lqpt;->c:Lqps;

    .line 85
    .line 86
    if-nez v7, :cond_0

    .line 87
    .line 88
    sget-object v7, Lqps;->a:Lqps;

    .line 89
    .line 90
    :cond_0
    iget v8, v7, Lqps;->b:I

    .line 91
    .line 92
    and-int/lit8 v8, v8, 0x1

    .line 93
    .line 94
    if-eqz v8, :cond_1

    .line 95
    .line 96
    iget v8, v7, Lqps;->c:I

    .line 97
    .line 98
    new-instance v9, Ljava/lang/StringBuilder;

    .line 99
    .line 100
    const-string v10, "display_id = "

    .line 101
    .line 102
    invoke-direct {v9, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v8

    .line 112
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    :cond_1
    iget v8, v7, Lqps;->b:I

    .line 116
    .line 117
    const/4 v9, 0x2

    .line 118
    and-int/2addr v8, v9

    .line 119
    if-eqz v8, :cond_2

    .line 120
    .line 121
    iget-object v8, v7, Lqps;->d:Ljava/lang/String;

    .line 122
    .line 123
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v8

    .line 127
    const-string v10, "display_name = "

    .line 128
    .line 129
    invoke-virtual {v10, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v8

    .line 133
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    :cond_2
    iget v8, v7, Lqps;->b:I

    .line 137
    .line 138
    const/4 v10, 0x4

    .line 139
    and-int/2addr v8, v10

    .line 140
    const/4 v11, 0x5

    .line 141
    const/4 v12, 0x3

    .line 142
    const-string v13, "UNRECOGNIZED"

    .line 143
    .line 144
    if-eqz v8, :cond_f

    .line 145
    .line 146
    const-string v8, "device_product_info:"

    .line 147
    .line 148
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    new-instance v8, Loca;

    .line 152
    .line 153
    invoke-direct {v8, v4}, Loca;-><init>(Landroid/util/Printer;)V

    .line 154
    .line 155
    .line 156
    iget-object v14, v7, Lqps;->e:Lqpx;

    .line 157
    .line 158
    if-nez v14, :cond_3

    .line 159
    .line 160
    sget-object v14, Lqpx;->a:Lqpx;

    .line 161
    .line 162
    :cond_3
    iget v15, v14, Lqpx;->b:I

    .line 163
    .line 164
    and-int/lit8 v15, v15, 0x1

    .line 165
    .line 166
    if-eqz v15, :cond_9

    .line 167
    .line 168
    iget v15, v14, Lqpx;->c:I

    .line 169
    .line 170
    invoke-static {v15}, La;->aw(I)I

    .line 171
    .line 172
    .line 173
    move-result v15

    .line 174
    if-eqz v15, :cond_4

    .line 175
    .line 176
    if-eq v15, v9, :cond_8

    .line 177
    .line 178
    if-eq v15, v12, :cond_7

    .line 179
    .line 180
    if-eq v15, v10, :cond_6

    .line 181
    .line 182
    if-eq v15, v11, :cond_5

    .line 183
    .line 184
    :cond_4
    move-object v15, v13

    .line 185
    goto :goto_1

    .line 186
    :cond_5
    const-string v15, "CONNECTION_TO_SINK_TRANSITIVE"

    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_6
    const-string v15, "CONNECTION_TO_SINK_DIRECT"

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_7
    const-string v15, "CONNECTION_TO_SINK_BUILT_IN"

    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_8
    const-string v15, "CONNECTION_TO_SINK_UNKNOWN"

    .line 196
    .line 197
    :goto_1
    const-string v11, "connection_to_sink_type = "

    .line 198
    .line 199
    invoke-virtual {v11, v15}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v11

    .line 203
    invoke-interface {v8, v11}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :cond_9
    iget v11, v14, Lqpx;->b:I

    .line 207
    .line 208
    and-int/2addr v11, v9

    .line 209
    if-eqz v11, :cond_a

    .line 210
    .line 211
    iget v11, v14, Lqpx;->d:I

    .line 212
    .line 213
    new-instance v15, Ljava/lang/StringBuilder;

    .line 214
    .line 215
    move/from16 v16, v10

    .line 216
    .line 217
    const-string v10, "manufacture_week = "

    .line 218
    .line 219
    invoke-direct {v15, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {v15, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v10

    .line 229
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_a
    move/from16 v16, v10

    .line 234
    .line 235
    :goto_2
    iget v10, v14, Lqpx;->b:I

    .line 236
    .line 237
    and-int/lit8 v10, v10, 0x4

    .line 238
    .line 239
    if-eqz v10, :cond_b

    .line 240
    .line 241
    iget v10, v14, Lqpx;->e:I

    .line 242
    .line 243
    new-instance v11, Ljava/lang/StringBuilder;

    .line 244
    .line 245
    const-string v15, "manufacture_year = "

    .line 246
    .line 247
    invoke-direct {v11, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v10

    .line 257
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    :cond_b
    iget v10, v14, Lqpx;->b:I

    .line 261
    .line 262
    and-int/lit8 v10, v10, 0x8

    .line 263
    .line 264
    if-eqz v10, :cond_c

    .line 265
    .line 266
    iget-object v10, v14, Lqpx;->f:Ljava/lang/String;

    .line 267
    .line 268
    invoke-static {v10}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v10

    .line 272
    const-string v11, "manufacturer_pnp_id = "

    .line 273
    .line 274
    invoke-virtual {v11, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v10

    .line 278
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    :cond_c
    iget v10, v14, Lqpx;->b:I

    .line 282
    .line 283
    and-int/lit8 v10, v10, 0x10

    .line 284
    .line 285
    if-eqz v10, :cond_d

    .line 286
    .line 287
    iget v10, v14, Lqpx;->g:I

    .line 288
    .line 289
    new-instance v11, Ljava/lang/StringBuilder;

    .line 290
    .line 291
    const-string v15, "model_year = "

    .line 292
    .line 293
    invoke-direct {v11, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 297
    .line 298
    .line 299
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object v10

    .line 303
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    :cond_d
    iget v10, v14, Lqpx;->b:I

    .line 307
    .line 308
    and-int/lit8 v10, v10, 0x20

    .line 309
    .line 310
    if-eqz v10, :cond_e

    .line 311
    .line 312
    iget-object v10, v14, Lqpx;->h:Ljava/lang/String;

    .line 313
    .line 314
    invoke-static {v10}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object v10

    .line 318
    const-string v11, "name = "

    .line 319
    .line 320
    invoke-virtual {v11, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object v10

    .line 324
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    :cond_e
    iget v10, v14, Lqpx;->b:I

    .line 328
    .line 329
    and-int/lit8 v10, v10, 0x40

    .line 330
    .line 331
    if-eqz v10, :cond_10

    .line 332
    .line 333
    iget-object v10, v14, Lqpx;->i:Ljava/lang/String;

    .line 334
    .line 335
    invoke-static {v10}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 336
    .line 337
    .line 338
    move-result-object v10

    .line 339
    const-string v11, "product_id = "

    .line 340
    .line 341
    invoke-virtual {v11, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 342
    .line 343
    .line 344
    move-result-object v10

    .line 345
    invoke-interface {v8, v10}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    goto :goto_3

    .line 349
    :cond_f
    move/from16 v16, v10

    .line 350
    .line 351
    :cond_10
    :goto_3
    iget v8, v7, Lqps;->b:I

    .line 352
    .line 353
    and-int/lit8 v8, v8, 0x8

    .line 354
    .line 355
    if-eqz v8, :cond_11

    .line 356
    .line 357
    iget v8, v7, Lqps;->f:I

    .line 358
    .line 359
    new-instance v10, Ljava/lang/StringBuilder;

    .line 360
    .line 361
    const-string v11, "min_width_pixels = "

    .line 362
    .line 363
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v8

    .line 373
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    :cond_11
    iget v8, v7, Lqps;->b:I

    .line 377
    .line 378
    and-int/lit8 v8, v8, 0x10

    .line 379
    .line 380
    if-eqz v8, :cond_12

    .line 381
    .line 382
    iget v8, v7, Lqps;->g:I

    .line 383
    .line 384
    new-instance v10, Ljava/lang/StringBuilder;

    .line 385
    .line 386
    const-string v11, "max_width_pixels = "

    .line 387
    .line 388
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 392
    .line 393
    .line 394
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object v8

    .line 398
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    :cond_12
    iget v8, v7, Lqps;->b:I

    .line 402
    .line 403
    and-int/lit8 v8, v8, 0x20

    .line 404
    .line 405
    if-eqz v8, :cond_13

    .line 406
    .line 407
    iget v8, v7, Lqps;->h:I

    .line 408
    .line 409
    new-instance v10, Ljava/lang/StringBuilder;

    .line 410
    .line 411
    const-string v11, "min_height_pixels = "

    .line 412
    .line 413
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 417
    .line 418
    .line 419
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object v8

    .line 423
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    :cond_13
    iget v8, v7, Lqps;->b:I

    .line 427
    .line 428
    and-int/lit8 v8, v8, 0x40

    .line 429
    .line 430
    if-eqz v8, :cond_14

    .line 431
    .line 432
    iget v8, v7, Lqps;->i:I

    .line 433
    .line 434
    new-instance v10, Ljava/lang/StringBuilder;

    .line 435
    .line 436
    const-string v11, "max_height_pixels = "

    .line 437
    .line 438
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 442
    .line 443
    .line 444
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v8

    .line 448
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    :cond_14
    iget v8, v7, Lqps;->b:I

    .line 452
    .line 453
    and-int/lit16 v8, v8, 0x80

    .line 454
    .line 455
    if-eqz v8, :cond_15

    .line 456
    .line 457
    iget v8, v7, Lqps;->j:F

    .line 458
    .line 459
    new-instance v10, Ljava/lang/StringBuilder;

    .line 460
    .line 461
    const-string v11, "min_size_inches = "

    .line 462
    .line 463
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 464
    .line 465
    .line 466
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 467
    .line 468
    .line 469
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 470
    .line 471
    .line 472
    move-result-object v8

    .line 473
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 474
    .line 475
    .line 476
    :cond_15
    iget v8, v7, Lqps;->b:I

    .line 477
    .line 478
    and-int/lit16 v8, v8, 0x100

    .line 479
    .line 480
    if-eqz v8, :cond_16

    .line 481
    .line 482
    iget v8, v7, Lqps;->k:F

    .line 483
    .line 484
    new-instance v10, Ljava/lang/StringBuilder;

    .line 485
    .line 486
    const-string v11, "max_size_inches = "

    .line 487
    .line 488
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 489
    .line 490
    .line 491
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 492
    .line 493
    .line 494
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v8

    .line 498
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 499
    .line 500
    .line 501
    :cond_16
    iget v8, v7, Lqps;->b:I

    .line 502
    .line 503
    and-int/lit16 v8, v8, 0x200

    .line 504
    .line 505
    if-eqz v8, :cond_17

    .line 506
    .line 507
    iget v8, v7, Lqps;->l:F

    .line 508
    .line 509
    new-instance v10, Ljava/lang/StringBuilder;

    .line 510
    .line 511
    const-string v11, "min_aspect_ratio = "

    .line 512
    .line 513
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 514
    .line 515
    .line 516
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 517
    .line 518
    .line 519
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 520
    .line 521
    .line 522
    move-result-object v8

    .line 523
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 524
    .line 525
    .line 526
    :cond_17
    iget v8, v7, Lqps;->b:I

    .line 527
    .line 528
    and-int/lit16 v8, v8, 0x400

    .line 529
    .line 530
    if-eqz v8, :cond_18

    .line 531
    .line 532
    iget v8, v7, Lqps;->m:F

    .line 533
    .line 534
    new-instance v10, Ljava/lang/StringBuilder;

    .line 535
    .line 536
    const-string v11, "max_aspect_ratio = "

    .line 537
    .line 538
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 542
    .line 543
    .line 544
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 545
    .line 546
    .line 547
    move-result-object v8

    .line 548
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 549
    .line 550
    .line 551
    :cond_18
    iget v8, v7, Lqps;->b:I

    .line 552
    .line 553
    and-int/lit16 v8, v8, 0x800

    .line 554
    .line 555
    if-eqz v8, :cond_1e

    .line 556
    .line 557
    iget v8, v7, Lqps;->n:I

    .line 558
    .line 559
    invoke-static {v8}, La;->aw(I)I

    .line 560
    .line 561
    .line 562
    move-result v8

    .line 563
    if-eqz v8, :cond_19

    .line 564
    .line 565
    if-eq v8, v9, :cond_1d

    .line 566
    .line 567
    if-eq v8, v12, :cond_1c

    .line 568
    .line 569
    move/from16 v10, v16

    .line 570
    .line 571
    if-eq v8, v10, :cond_1b

    .line 572
    .line 573
    const/4 v10, 0x5

    .line 574
    if-eq v8, v10, :cond_1a

    .line 575
    .line 576
    :cond_19
    move-object v8, v13

    .line 577
    goto :goto_4

    .line 578
    :cond_1a
    const-string v8, "ROTATION_270"

    .line 579
    .line 580
    goto :goto_4

    .line 581
    :cond_1b
    const-string v8, "ROTATION_180"

    .line 582
    .line 583
    goto :goto_4

    .line 584
    :cond_1c
    const-string v8, "ROTATION_90"

    .line 585
    .line 586
    goto :goto_4

    .line 587
    :cond_1d
    const-string v8, "ROTATION_0"

    .line 588
    .line 589
    :goto_4
    const-string v10, "rotation = "

    .line 590
    .line 591
    invoke-virtual {v10, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 592
    .line 593
    .line 594
    move-result-object v8

    .line 595
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 596
    .line 597
    .line 598
    :cond_1e
    iget v8, v7, Lqps;->b:I

    .line 599
    .line 600
    and-int/lit16 v8, v8, 0x1000

    .line 601
    .line 602
    if-eqz v8, :cond_22

    .line 603
    .line 604
    iget v8, v7, Lqps;->o:I

    .line 605
    .line 606
    invoke-static {v8}, La;->au(I)I

    .line 607
    .line 608
    .line 609
    move-result v8

    .line 610
    if-eqz v8, :cond_21

    .line 611
    .line 612
    if-eq v8, v9, :cond_20

    .line 613
    .line 614
    if-eq v8, v12, :cond_1f

    .line 615
    .line 616
    const/4 v10, 0x4

    .line 617
    if-ne v8, v10, :cond_21

    .line 618
    .line 619
    const-string v13, "ORIENTATION_LANDSCAPE"

    .line 620
    .line 621
    goto :goto_5

    .line 622
    :cond_1f
    const-string v13, "ORIENTATION_PORTRAIT"

    .line 623
    .line 624
    goto :goto_5

    .line 625
    :cond_20
    const-string v13, "ORIENTATION_UNDEFINED"

    .line 626
    .line 627
    :cond_21
    :goto_5
    const-string v8, "orientation = "

    .line 628
    .line 629
    invoke-virtual {v8, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v8

    .line 633
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 634
    .line 635
    .line 636
    :cond_22
    iget-object v8, v7, Lqps;->p:Laaxu;

    .line 637
    .line 638
    invoke-interface {v8}, Laaxu;->size()I

    .line 639
    .line 640
    .line 641
    move-result v8

    .line 642
    if-lez v8, :cond_23

    .line 643
    .line 644
    iget-object v8, v7, Lqps;->p:Laaxu;

    .line 645
    .line 646
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v8

    .line 650
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 651
    .line 652
    .line 653
    move-result-object v8

    .line 654
    const-string v9, "settings = "

    .line 655
    .line 656
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 657
    .line 658
    .line 659
    move-result-object v8

    .line 660
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 661
    .line 662
    .line 663
    :cond_23
    if-nez p2, :cond_27

    .line 664
    .line 665
    iget-object v8, v7, Lqps;->q:Laaxu;

    .line 666
    .line 667
    invoke-interface {v8}, Laaxu;->size()I

    .line 668
    .line 669
    .line 670
    move-result v8

    .line 671
    if-lez v8, :cond_24

    .line 672
    .line 673
    iget-object v8, v7, Lqps;->q:Laaxu;

    .line 674
    .line 675
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 676
    .line 677
    .line 678
    move-result-object v8

    .line 679
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object v8

    .line 683
    const-string v9, "system_locales = "

    .line 684
    .line 685
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 686
    .line 687
    .line 688
    move-result-object v8

    .line 689
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 690
    .line 691
    .line 692
    :cond_24
    iget-object v8, v7, Lqps;->r:Laaxu;

    .line 693
    .line 694
    invoke-interface {v8}, Laaxu;->size()I

    .line 695
    .line 696
    .line 697
    move-result v8

    .line 698
    if-lez v8, :cond_25

    .line 699
    .line 700
    iget-object v8, v7, Lqps;->r:Laaxu;

    .line 701
    .line 702
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 703
    .line 704
    .line 705
    move-result-object v8

    .line 706
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 707
    .line 708
    .line 709
    move-result-object v8

    .line 710
    const-string v9, "mcc_mncs = "

    .line 711
    .line 712
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v8

    .line 716
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 717
    .line 718
    .line 719
    :cond_25
    iget-object v8, v7, Lqps;->s:Laaxu;

    .line 720
    .line 721
    invoke-interface {v8}, Laaxu;->size()I

    .line 722
    .line 723
    .line 724
    move-result v8

    .line 725
    if-lez v8, :cond_26

    .line 726
    .line 727
    iget-object v8, v7, Lqps;->s:Laaxu;

    .line 728
    .line 729
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 730
    .line 731
    .line 732
    move-result-object v8

    .line 733
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 734
    .line 735
    .line 736
    move-result-object v8

    .line 737
    const-string v9, "sim_country_isos = "

    .line 738
    .line 739
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 740
    .line 741
    .line 742
    move-result-object v8

    .line 743
    invoke-interface {v4, v8}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 744
    .line 745
    .line 746
    :cond_26
    iget-object v8, v7, Lqps;->t:Laaxu;

    .line 747
    .line 748
    invoke-interface {v8}, Laaxu;->size()I

    .line 749
    .line 750
    .line 751
    move-result v8

    .line 752
    if-lez v8, :cond_27

    .line 753
    .line 754
    iget-object v7, v7, Lqps;->t:Laaxu;

    .line 755
    .line 756
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 757
    .line 758
    .line 759
    move-result-object v7

    .line 760
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 761
    .line 762
    .line 763
    move-result-object v7

    .line 764
    const-string v8, "network_country_isos = "

    .line 765
    .line 766
    invoke-virtual {v8, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 767
    .line 768
    .line 769
    move-result-object v7

    .line 770
    invoke-interface {v4, v7}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 771
    .line 772
    .line 773
    :cond_27
    iget-object v7, v6, Lqpt;->d:Lqpv;

    .line 774
    .line 775
    if-nez v7, :cond_28

    .line 776
    .line 777
    sget-object v7, Lqpv;->a:Lqpv;

    .line 778
    .line 779
    :cond_28
    iget-object v7, v7, Lqpv;->c:Laayf;

    .line 780
    .line 781
    invoke-static {v7}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 782
    .line 783
    .line 784
    move-result-object v7

    .line 785
    iget-object v6, v6, Lqpt;->d:Lqpv;

    .line 786
    .line 787
    if-nez v6, :cond_29

    .line 788
    .line 789
    sget-object v6, Lqpv;->a:Lqpv;

    .line 790
    .line 791
    :cond_29
    iget-object v6, v6, Lqpv;->b:Laayf;

    .line 792
    .line 793
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 794
    .line 795
    .line 796
    move-result-object v6

    .line 797
    invoke-static {v1, v7, v6}, Lqqf;->i(Landroid/util/Printer;Ljava/util/Map;Ljava/util/Map;)V

    .line 798
    .line 799
    .line 800
    add-int/lit8 v5, v5, 0x1

    .line 801
    .line 802
    goto/16 :goto_0

    .line 803
    .line 804
    :cond_2a
    iget v0, v0, Lqqf;->m:I

    .line 805
    .line 806
    new-instance v1, Ljava/lang/StringBuilder;

    .line 807
    .line 808
    const-string v2, "currentConditionalConfigIndex: "

    .line 809
    .line 810
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 814
    .line 815
    .line 816
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 817
    .line 818
    .line 819
    move-result-object v0

    .line 820
    invoke-interface {v3, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 821
    .line 822
    .line 823
    goto :goto_6

    .line 824
    :cond_2b
    const-string v0, "No conditional configs."

    .line 825
    .line 826
    invoke-interface {v3, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 827
    .line 828
    .line 829
    :cond_2c
    :goto_6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 830
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final flagUpdated(Lomh;)V
    .locals 1

    .line 1
    sget-object p1, Lqqf;->g:Lqqf;

    .line 2
    .line 3
    if-ne p1, p0, :cond_1

    .line 4
    .line 5
    const/4 p1, -0x1

    .line 6
    invoke-direct {p0, p1}, Lqqf;->n(I)Z

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lqqf;->c:Lqpw;

    .line 10
    .line 11
    invoke-direct {p0}, Lqqf;->m()V

    .line 12
    .line 13
    .line 14
    if-nez p1, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lqqf;->c:Lqpw;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    :cond_0
    iget-boolean v0, p0, Lqqf;->n:Z

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-direct {p0, p1}, Lqqf;->g(Lqpw;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "OemConfigs"

    .line 2
    .line 3
    return-object p0
.end method

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 4

    .line 1
    const-string p2, "current_oem_display_config_index"

    .line 2
    .line 3
    const/4 v0, -0x1

    .line 4
    invoke-virtual {p1, p2, v0}, Lcgm;->b(Ljava/lang/String;I)I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    sget-object p2, Lqqf;->f:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Lxhd;

    .line 15
    .line 16
    const/16 v0, 0x19a

    .line 17
    .line 18
    const-string v1, "OemConfigs.java"

    .line 19
    .line 20
    const-string v2, "com/google/android/libraries/inputmethod/oem/OemConfigs"

    .line 21
    .line 22
    const-string v3, "onPreferenceChanged"

    .line 23
    .line 24
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    check-cast p2, Lxhd;

    .line 29
    .line 30
    const-string v0, "Maybe switch conditional config #%d in non-main process"

    .line 31
    .line 32
    invoke-interface {p2, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 33
    .line 34
    .line 35
    invoke-direct {p0, p1}, Lqqf;->n(I)Z

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
