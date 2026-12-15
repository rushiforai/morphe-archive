.class public final Lqai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpzw;
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqaf;

.field public final c:I

.field public volatile d:J

.field volatile e:Z

.field volatile f:Z

.field private final g:Landroid/content/Context;

.field private final h:Landroid/content/SharedPreferences;

.field private final i:Lqhw;

.field private j:Lqak;

.field private final k:Lqaa;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/lethe/impl/CrashProtector"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqai;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/content/SharedPreferences;Lqhw;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqah;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lqah;-><init>(Lqai;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqai;->k:Lqaa;

    .line 10
    .line 11
    iput-object p1, p0, Lqai;->g:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lqai;->h:Landroid/content/SharedPreferences;

    .line 14
    .line 15
    iput-object p3, p0, Lqai;->i:Lqhw;

    .line 16
    .line 17
    invoke-static {}, Lnfp;->a()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iput v1, p0, Lqai;->c:I

    .line 22
    .line 23
    new-instance v1, Lqaf;

    .line 24
    .line 25
    sget-object v2, Lskp;->b:Lskp;

    .line 26
    .line 27
    invoke-direct {v1, p1, p2, p3, v2}, Lqaf;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Lqhw;Lskp;)V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Lqai;->b:Lqaf;

    .line 31
    .line 32
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const-class p2, Lqab;

    .line 37
    .line 38
    sget-object p3, Lyav;->a:Lyav;

    .line 39
    .line 40
    invoke-virtual {p1, v0, p2, p3}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 41
    .line 42
    .line 43
    sget-object p1, Lobw;->b:Lobw;

    .line 44
    .line 45
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lqai;->e:Z

    .line 3
    .line 4
    const-wide/16 v1, 0x0

    .line 5
    .line 6
    iput-wide v1, p0, Lqai;->d:J

    .line 7
    .line 8
    iput-boolean v0, p0, Lqai;->f:Z

    .line 9
    .line 10
    return-void
.end method

.method private final f(Ljava/lang/String;I)Z
    .locals 4

    .line 1
    iget-object p0, p0, Lqai;->h:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    const-wide/16 v0, -0x1

    .line 4
    .line 5
    invoke-interface {p0, p1, v0, v1}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 6
    .line 7
    .line 8
    move-result-wide p0

    .line 9
    cmp-long v0, p0, v0

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    int-to-long v0, p2

    .line 14
    const-wide/16 v2, 0x1

    .line 15
    .line 16
    add-long/2addr p0, v2

    .line 17
    cmp-long p0, v0, p0

    .line 18
    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method private static final g(J)Z
    .locals 10

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    cmp-long v2, v0, p0

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const-string v4, "isValidCrashTime"

    .line 13
    .line 14
    const-string v5, "com/google/android/libraries/inputmethod/lethe/impl/CrashProtector"

    .line 15
    .line 16
    const-string v6, "CrashProtector.java"

    .line 17
    .line 18
    if-gez v2, :cond_0

    .line 19
    .line 20
    sget-object v0, Lqai;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const/16 v1, 0x1e1

    .line 29
    .line 30
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    const-string v1, "Invalid timestamp: %s, which is larger than current."

    .line 37
    .line 38
    invoke-interface {v0, v1, p0, p1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    sub-long/2addr v0, p0

    .line 43
    const-wide/32 v7, 0x493e0

    .line 44
    .line 45
    .line 46
    cmp-long v2, v0, v7

    .line 47
    .line 48
    if-lez v2, :cond_1

    .line 49
    .line 50
    sget-object v2, Lqai;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lxhd;

    .line 57
    .line 58
    const/16 v7, 0x1e6

    .line 59
    .line 60
    invoke-interface {v2, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    move-object v4, v2

    .line 65
    check-cast v4, Lxhd;

    .line 66
    .line 67
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-virtual {v0}, Lj$/time/Duration;->toMinutes()J

    .line 72
    .line 73
    .line 74
    move-result-wide v8

    .line 75
    const-string v5, "Invalid timestamp: %s, which is %s minutes ago."

    .line 76
    .line 77
    move-wide v6, p0

    .line 78
    invoke-interface/range {v4 .. v9}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    const/4 v3, 0x1

    .line 83
    :goto_0
    return v3
.end method


# virtual methods
.method public final a()V
    .locals 33

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    :try_start_0
    invoke-static {}, Lpjh;->bd()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v2, v1, Lqai;->g:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {v2}, Lslh;->b(Landroid/content/Context;)Z

    .line 10
    .line 11
    .line 12
    move-result v2
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_6

    .line 13
    const-string v3, "anr_"

    .line 14
    .line 15
    const-string v4, "Cannot delete %s"

    .line 16
    .line 17
    const-string v5, "crash_info"

    .line 18
    .line 19
    const-string v6, "cache_cleared_app_start_counter"

    .line 20
    .line 21
    const-string v7, "crash_recovery_app_start_counter"

    .line 22
    .line 23
    const-string v8, "CrashDataStore.java"

    .line 24
    .line 25
    const-string v9, "flag_safe_mode_app_start_counter"

    .line 26
    .line 27
    const-string v10, "com/google/android/libraries/inputmethod/lethe/impl/CrashDataStore"

    .line 28
    .line 29
    const-string v11, "skip_experiment_flags_timestamp"

    .line 30
    .line 31
    const/4 v12, 0x0

    .line 32
    if-eqz v2, :cond_28

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    move-object/from16 v24, v3

    .line 37
    .line 38
    goto/16 :goto_11

    .line 39
    .line 40
    :cond_0
    :try_start_1
    iget-object v0, v1, Lqai;->i:Lqhw;

    .line 41
    .line 42
    sget-object v2, Lpzy;->a:Lpzy;

    .line 43
    .line 44
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    sget-object v13, Lpzy;->c:Lpzy;

    .line 49
    .line 50
    invoke-interface {v0, v13}, Lqhw;->e(Lqif;)Lqib;

    .line 51
    .line 52
    .line 53
    move-result-object v13

    .line 54
    iget-object v14, v1, Lqai;->b:Lqaf;

    .line 55
    .line 56
    iget-object v0, v14, Lqaf;->b:Landroid/content/SharedPreferences;

    .line 57
    .line 58
    invoke-interface {v0, v5, v12}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const-string v20, "CrashDataStore.java"

    .line 63
    .line 64
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 65
    .line 66
    .line 67
    move-result v5
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_6

    .line 68
    const/4 v15, 0x0

    .line 69
    if-nez v5, :cond_1

    .line 70
    .line 71
    :try_start_2
    invoke-static {v0, v15}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    if-eqz v0, :cond_1

    .line 76
    .line 77
    array-length v5, v0

    .line 78
    if-lez v5, :cond_1

    .line 79
    .line 80
    invoke-static {}, Laawt;->a()Laawt;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    sget-object v15, Lqad;->a:Lqad;

    .line 85
    .line 86
    invoke-static {v15, v0, v5}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lqad;
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/ClassCastException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/NullPointerException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_6

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :catch_0
    move-exception v0

    .line 94
    goto :goto_0

    .line 95
    :catch_1
    move-exception v0

    .line 96
    goto :goto_0

    .line 97
    :catch_2
    move-exception v0

    .line 98
    goto :goto_0

    .line 99
    :catch_3
    move-exception v0

    .line 100
    :goto_0
    move-object/from16 v21, v0

    .line 101
    .line 102
    :try_start_3
    sget-object v0, Lqaf;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v15

    .line 108
    const-string v17, "com/google/android/libraries/inputmethod/lethe/impl/CrashDataStore"

    .line 109
    .line 110
    const-string v18, "parseCrashInfoFromString"

    .line 111
    .line 112
    const-string v16, "Failed to parse crash info."

    .line 113
    .line 114
    const/16 v19, 0x63

    .line 115
    .line 116
    invoke-static/range {v15 .. v21}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 117
    .line 118
    .line 119
    :cond_1
    move-object v0, v12

    .line 120
    :goto_1
    if-eqz v0, :cond_2

    .line 121
    .line 122
    iget-object v14, v14, Lqaf;->e:Ljava/util/TreeSet;

    .line 123
    .line 124
    iget-object v0, v0, Lqad;->b:Laaxu;

    .line 125
    .line 126
    invoke-virtual {v14, v0}, Ljava/util/TreeSet;->addAll(Ljava/util/Collection;)Z

    .line 127
    .line 128
    .line 129
    :cond_2
    invoke-interface {v13}, Lqib;->b()V

    .line 130
    .line 131
    .line 132
    iget-object v0, v1, Lqai;->i:Lqhw;

    .line 133
    .line 134
    sget-object v13, Lpzy;->d:Lpzy;

    .line 135
    .line 136
    invoke-interface {v0, v13}, Lqhw;->e(Lqif;)Lqib;

    .line 137
    .line 138
    .line 139
    move-result-object v13

    .line 140
    iget-object v14, v1, Lqai;->b:Lqaf;

    .line 141
    .line 142
    iget-object v0, v14, Lqaf;->b:Landroid/content/SharedPreferences;

    .line 143
    .line 144
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 145
    .line 146
    .line 147
    move-result-object v15

    .line 148
    invoke-interface {v0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 157
    .line 158
    .line 159
    move-result-object v16

    .line 160
    :goto_2
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->hasNext()Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    const/16 v19, 0x2

    .line 165
    .line 166
    if-eqz v0, :cond_7

    .line 167
    .line 168
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    check-cast v0, Ljava/util/Map$Entry;

    .line 173
    .line 174
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v20

    .line 178
    const/16 v21, 0x1

    .line 179
    .line 180
    move-object/from16 v12, v20

    .line 181
    .line 182
    check-cast v12, Ljava/lang/String;

    .line 183
    .line 184
    invoke-virtual {v12, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 185
    .line 186
    .line 187
    move-result v20

    .line 188
    if-eqz v20, :cond_6

    .line 189
    .line 190
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    instance-of v0, v5, Ljava/lang/String;
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_6

    .line 195
    .line 196
    move-object/from16 v22, v2

    .line 197
    .line 198
    const-string v2, "Invalid data read from %s, %s"

    .line 199
    .line 200
    move-object/from16 v23, v13

    .line 201
    .line 202
    const-string v13, "readAndSaveNativeAnrInLastStartup"

    .line 203
    .line 204
    if-nez v0, :cond_3

    .line 205
    .line 206
    :try_start_4
    sget-object v0, Lqaf;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxhd;

    .line 213
    .line 214
    move-object/from16 v24, v3

    .line 215
    .line 216
    const/16 v3, 0xa0

    .line 217
    .line 218
    invoke-interface {v0, v10, v13, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    check-cast v0, Lxhd;

    .line 223
    .line 224
    invoke-interface {v0, v2, v12, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    move-object/from16 v32, v11

    .line 228
    .line 229
    goto/16 :goto_6

    .line 230
    .line 231
    :cond_3
    move-object/from16 v24, v3

    .line 232
    .line 233
    move-object v0, v5

    .line 234
    check-cast v0, Ljava/lang/String;

    .line 235
    .line 236
    const-string v30, "CrashDataStore.java"

    .line 237
    .line 238
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 239
    .line 240
    .line 241
    move-result v3
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_6

    .line 242
    if-nez v3, :cond_4

    .line 243
    .line 244
    const/4 v3, 0x0

    .line 245
    :try_start_5
    invoke-static {v0, v3}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    if-eqz v0, :cond_4

    .line 250
    .line 251
    array-length v3, v0

    .line 252
    if-lez v3, :cond_4

    .line 253
    .line 254
    invoke-static {}, Laawt;->a()Laawt;

    .line 255
    .line 256
    .line 257
    move-result-object v3
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_6

    .line 258
    move-object/from16 v32, v11

    .line 259
    .line 260
    :try_start_6
    sget-object v11, Lqac;->a:Lqac;

    .line 261
    .line 262
    invoke-static {v11, v0, v3}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    check-cast v0, Lqac;
    :try_end_6
    .catch Laaya; {:try_start_6 .. :try_end_6} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_6

    .line 267
    .line 268
    goto :goto_5

    .line 269
    :catch_4
    move-exception v0

    .line 270
    goto :goto_3

    .line 271
    :cond_4
    move-object/from16 v32, v11

    .line 272
    .line 273
    goto :goto_4

    .line 274
    :catch_5
    move-exception v0

    .line 275
    move-object/from16 v32, v11

    .line 276
    .line 277
    :goto_3
    move-object/from16 v31, v0

    .line 278
    .line 279
    :try_start_7
    sget-object v0, Lqaf;->a:Lxhg;

    .line 280
    .line 281
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 282
    .line 283
    .line 284
    move-result-object v25

    .line 285
    const-string v27, "com/google/android/libraries/inputmethod/lethe/impl/CrashDataStore"

    .line 286
    .line 287
    const-string v28, "parseCrashDataFromString"

    .line 288
    .line 289
    const-string v26, "Failed to parse crash data."

    .line 290
    .line 291
    const/16 v29, 0x106

    .line 292
    .line 293
    invoke-static/range {v25 .. v31}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 294
    .line 295
    .line 296
    :goto_4
    const/4 v0, 0x0

    .line 297
    :goto_5
    invoke-interface {v15, v12}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 298
    .line 299
    .line 300
    if-nez v0, :cond_5

    .line 301
    .line 302
    sget-object v0, Lqaf;->a:Lxhg;

    .line 303
    .line 304
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    check-cast v0, Lxhd;

    .line 309
    .line 310
    const/16 v3, 0xa7

    .line 311
    .line 312
    invoke-interface {v0, v10, v13, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    check-cast v0, Lxhd;

    .line 317
    .line 318
    invoke-interface {v0, v2, v12, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 319
    .line 320
    .line 321
    goto :goto_6

    .line 322
    :cond_5
    invoke-virtual {v14, v0}, Lqaf;->b(Lqac;)V

    .line 323
    .line 324
    .line 325
    iget-object v2, v14, Lqaf;->c:Lqhw;

    .line 326
    .line 327
    sget-object v3, Lpzx;->a:Lpzx;

    .line 328
    .line 329
    iget v0, v0, Lqac;->j:I

    .line 330
    .line 331
    invoke-static {v0}, Lzfx;->b(I)Lzfx;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    sget-object v5, Lzim;->a:Lzim;

    .line 336
    .line 337
    iget v5, v5, Lzim;->x:I

    .line 338
    .line 339
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 340
    .line 341
    .line 342
    move-result-object v5

    .line 343
    const/4 v11, 0x3

    .line 344
    new-array v11, v11, [Ljava/lang/Object;

    .line 345
    .line 346
    sget-object v12, Lzea;->d:Lzea;

    .line 347
    .line 348
    const/16 v20, 0x0

    .line 349
    .line 350
    aput-object v12, v11, v20

    .line 351
    .line 352
    aput-object v0, v11, v21

    .line 353
    .line 354
    aput-object v5, v11, v19

    .line 355
    .line 356
    invoke-interface {v2, v3, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    goto :goto_6

    .line 360
    :cond_6
    move-object/from16 v22, v2

    .line 361
    .line 362
    move-object/from16 v24, v3

    .line 363
    .line 364
    move-object/from16 v32, v11

    .line 365
    .line 366
    move-object/from16 v23, v13

    .line 367
    .line 368
    :goto_6
    move-object/from16 v2, v22

    .line 369
    .line 370
    move-object/from16 v13, v23

    .line 371
    .line 372
    move-object/from16 v3, v24

    .line 373
    .line 374
    move-object/from16 v11, v32

    .line 375
    .line 376
    goto/16 :goto_2

    .line 377
    .line 378
    :cond_7
    move-object/from16 v22, v2

    .line 379
    .line 380
    move-object/from16 v32, v11

    .line 381
    .line 382
    move-object/from16 v23, v13

    .line 383
    .line 384
    const/16 v21, 0x1

    .line 385
    .line 386
    invoke-interface {v15}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 387
    .line 388
    .line 389
    invoke-virtual {v14}, Lqaf;->c()V

    .line 390
    .line 391
    .line 392
    invoke-interface/range {v23 .. v23}, Lqib;->b()V

    .line 393
    .line 394
    .line 395
    iget-object v0, v1, Lqai;->i:Lqhw;

    .line 396
    .line 397
    sget-object v2, Lpzy;->e:Lpzy;

    .line 398
    .line 399
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 400
    .line 401
    .line 402
    move-result-object v2

    .line 403
    iget-object v3, v1, Lqai;->b:Lqaf;

    .line 404
    .line 405
    invoke-virtual {v3}, Lqaf;->a()Ljava/io/File;

    .line 406
    .line 407
    .line 408
    move-result-object v5

    .line 409
    if-nez v5, :cond_8

    .line 410
    .line 411
    const/4 v12, 0x0

    .line 412
    goto :goto_7

    .line 413
    :cond_8
    iget-object v3, v3, Lqaf;->d:Lskp;

    .line 414
    .line 415
    sget-object v11, Lzeb;->a:Laaxm;

    .line 416
    .line 417
    const-class v11, Lzeb;

    .line 418
    .line 419
    invoke-static {v11}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 420
    .line 421
    .line 422
    move-result-object v11

    .line 423
    invoke-virtual {v3, v5, v11}, Lskp;->a(Ljava/io/File;Laayo;)Laayi;

    .line 424
    .line 425
    .line 426
    move-result-object v11

    .line 427
    check-cast v11, Lzeb;

    .line 428
    .line 429
    const/4 v12, 0x0

    .line 430
    invoke-virtual {v3, v5, v12}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 431
    .line 432
    .line 433
    move-result v3

    .line 434
    if-nez v3, :cond_9

    .line 435
    .line 436
    sget-object v3, Lqaf;->a:Lxhg;

    .line 437
    .line 438
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 439
    .line 440
    .line 441
    move-result-object v3

    .line 442
    check-cast v3, Lxhd;

    .line 443
    .line 444
    const-string v12, "readNativeCrashInLastStartup"

    .line 445
    .line 446
    const/16 v13, 0xc4

    .line 447
    .line 448
    invoke-interface {v3, v10, v12, v13, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 449
    .line 450
    .line 451
    move-result-object v3

    .line 452
    check-cast v3, Lxhd;

    .line 453
    .line 454
    invoke-interface {v3, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 455
    .line 456
    .line 457
    :cond_9
    move-object v12, v11

    .line 458
    :goto_7
    if-nez v12, :cond_a

    .line 459
    .line 460
    const/16 v16, 0x4

    .line 461
    .line 462
    goto/16 :goto_a

    .line 463
    .line 464
    :cond_a
    iget v4, v1, Lqai;->c:I

    .line 465
    .line 466
    invoke-direct {v1, v7, v4}, Lqai;->f(Ljava/lang/String;I)Z

    .line 467
    .line 468
    .line 469
    move-result v5

    .line 470
    invoke-direct {v1, v9, v4}, Lqai;->f(Ljava/lang/String;I)Z

    .line 471
    .line 472
    .line 473
    move-result v8

    .line 474
    invoke-direct {v1, v6, v4}, Lqai;->f(Ljava/lang/String;I)Z

    .line 475
    .line 476
    .line 477
    move-result v10

    .line 478
    sget-object v11, Lqac;->a:Lqac;

    .line 479
    .line 480
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 481
    .line 482
    .line 483
    move-result-object v11

    .line 484
    invoke-virtual {v11}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v13, Lqac;

    .line 490
    .line 491
    iget v14, v13, Lqac;->b:I

    .line 492
    .line 493
    or-int/lit8 v14, v14, 0x2

    .line 494
    .line 495
    iput v14, v13, Lqac;->b:I

    .line 496
    .line 497
    move/from16 v14, v21

    .line 498
    .line 499
    iput-boolean v14, v13, Lqac;->d:Z

    .line 500
    .line 501
    invoke-virtual {v11}, Laawz;->O()V

    .line 502
    .line 503
    .line 504
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 505
    .line 506
    check-cast v13, Lqac;

    .line 507
    .line 508
    iget v15, v13, Lqac;->b:I

    .line 509
    .line 510
    or-int/2addr v15, v14

    .line 511
    iput v15, v13, Lqac;->b:I

    .line 512
    .line 513
    iput-boolean v14, v13, Lqac;->c:Z

    .line 514
    .line 515
    iget v13, v12, Lzeb;->c:I

    .line 516
    .line 517
    invoke-static {v13}, Lzea;->b(I)Lzea;

    .line 518
    .line 519
    .line 520
    move-result-object v13

    .line 521
    if-nez v13, :cond_b

    .line 522
    .line 523
    sget-object v13, Lzea;->a:Lzea;

    .line 524
    .line 525
    :cond_b
    invoke-virtual {v13}, Lzea;->ordinal()I

    .line 526
    .line 527
    .line 528
    move-result v13

    .line 529
    const/4 v14, 0x1

    .line 530
    if-eq v13, v14, :cond_d

    .line 531
    .line 532
    move/from16 v14, v19

    .line 533
    .line 534
    if-eq v13, v14, :cond_c

    .line 535
    .line 536
    sget-object v13, Lqae;->d:Lqae;

    .line 537
    .line 538
    goto :goto_8

    .line 539
    :cond_c
    sget-object v13, Lqae;->f:Lqae;

    .line 540
    .line 541
    goto :goto_8

    .line 542
    :cond_d
    sget-object v13, Lqae;->e:Lqae;

    .line 543
    .line 544
    :goto_8
    invoke-virtual {v11}, Laawz;->O()V

    .line 545
    .line 546
    .line 547
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 548
    .line 549
    check-cast v14, Lqac;

    .line 550
    .line 551
    iget v13, v13, Lqae;->h:I

    .line 552
    .line 553
    iput v13, v14, Lqac;->h:I

    .line 554
    .line 555
    iget v13, v14, Lqac;->b:I

    .line 556
    .line 557
    or-int/lit8 v13, v13, 0x20

    .line 558
    .line 559
    iput v13, v14, Lqac;->b:I

    .line 560
    .line 561
    iget-wide v13, v12, Lzeb;->g:J

    .line 562
    .line 563
    invoke-virtual {v11}, Laawz;->O()V

    .line 564
    .line 565
    .line 566
    iget-object v15, v11, Laawz;->b:Laaxe;

    .line 567
    .line 568
    check-cast v15, Lqac;

    .line 569
    .line 570
    const/16 v16, 0x4

    .line 571
    .line 572
    iget v3, v15, Lqac;->b:I

    .line 573
    .line 574
    or-int/lit8 v3, v3, 0x4

    .line 575
    .line 576
    iput v3, v15, Lqac;->b:I

    .line 577
    .line 578
    iput-wide v13, v15, Lqac;->e:J

    .line 579
    .line 580
    invoke-virtual {v11}, Laawz;->O()V

    .line 581
    .line 582
    .line 583
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 584
    .line 585
    check-cast v3, Lqac;

    .line 586
    .line 587
    iget v13, v3, Lqac;->b:I

    .line 588
    .line 589
    or-int/lit8 v13, v13, 0x10

    .line 590
    .line 591
    iput v13, v3, Lqac;->b:I

    .line 592
    .line 593
    iput-boolean v8, v3, Lqac;->g:Z

    .line 594
    .line 595
    invoke-virtual {v11}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 599
    .line 600
    check-cast v3, Lqac;

    .line 601
    .line 602
    iget v8, v3, Lqac;->b:I

    .line 603
    .line 604
    or-int/lit8 v8, v8, 0x40

    .line 605
    .line 606
    iput v8, v3, Lqac;->b:I

    .line 607
    .line 608
    iput-boolean v5, v3, Lqac;->i:Z

    .line 609
    .line 610
    iget v3, v12, Lzeb;->d:I

    .line 611
    .line 612
    new-instance v5, Ljava/lang/StringBuilder;

    .line 613
    .line 614
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 615
    .line 616
    .line 617
    const-string v8, "signal: "

    .line 618
    .line 619
    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 620
    .line 621
    .line 622
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 623
    .line 624
    .line 625
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 626
    .line 627
    .line 628
    move-result-object v3

    .line 629
    invoke-virtual {v11, v3}, Laawz;->aB(Ljava/lang/String;)V

    .line 630
    .line 631
    .line 632
    iget v3, v12, Lzeb;->f:I

    .line 633
    .line 634
    invoke-static {v3}, Lzim;->b(I)Lzim;

    .line 635
    .line 636
    .line 637
    move-result-object v3

    .line 638
    if-nez v3, :cond_e

    .line 639
    .line 640
    sget-object v3, Lzim;->a:Lzim;

    .line 641
    .line 642
    :cond_e
    iget v3, v3, Lzim;->x:I

    .line 643
    .line 644
    new-instance v5, Ljava/lang/StringBuilder;

    .line 645
    .line 646
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 647
    .line 648
    .line 649
    const-string v8, "lm:"

    .line 650
    .line 651
    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 652
    .line 653
    .line 654
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 655
    .line 656
    .line 657
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 658
    .line 659
    .line 660
    move-result-object v3

    .line 661
    invoke-virtual {v11, v3}, Laawz;->aB(Ljava/lang/String;)V

    .line 662
    .line 663
    .line 664
    new-instance v3, Laaxn;

    .line 665
    .line 666
    iget-object v5, v12, Lzeb;->e:Laaxl;

    .line 667
    .line 668
    sget-object v8, Lzeb;->a:Laaxm;

    .line 669
    .line 670
    invoke-direct {v3, v5, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 671
    .line 672
    .line 673
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 674
    .line 675
    .line 676
    move-result-object v3

    .line 677
    const-string v5, "calls: "

    .line 678
    .line 679
    invoke-virtual {v5, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object v3

    .line 683
    invoke-virtual {v11, v3}, Laawz;->aB(Ljava/lang/String;)V

    .line 684
    .line 685
    .line 686
    invoke-virtual {v11}, Laawz;->O()V

    .line 687
    .line 688
    .line 689
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 690
    .line 691
    check-cast v3, Lqac;

    .line 692
    .line 693
    iget v5, v3, Lqac;->b:I

    .line 694
    .line 695
    or-int/lit16 v5, v5, 0x100

    .line 696
    .line 697
    iput v5, v3, Lqac;->b:I

    .line 698
    .line 699
    iput-boolean v10, v3, Lqac;->k:Z

    .line 700
    .line 701
    add-int/lit8 v4, v4, -0x1

    .line 702
    .line 703
    invoke-virtual {v11}, Laawz;->O()V

    .line 704
    .line 705
    .line 706
    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 707
    .line 708
    check-cast v3, Lqac;

    .line 709
    .line 710
    iget v5, v3, Lqac;->b:I

    .line 711
    .line 712
    or-int/lit16 v5, v5, 0x200

    .line 713
    .line 714
    iput v5, v3, Lqac;->b:I

    .line 715
    .line 716
    iput v4, v3, Lqac;->l:I

    .line 717
    .line 718
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 719
    .line 720
    .line 721
    move-result-object v3

    .line 722
    check-cast v3, Lqac;

    .line 723
    .line 724
    invoke-virtual {v1, v3}, Lqai;->d(Lqac;)V

    .line 725
    .line 726
    .line 727
    iget-object v3, v12, Lzeb;->e:Laaxl;

    .line 728
    .line 729
    invoke-interface {v3}, Laaxl;->size()I

    .line 730
    .line 731
    .line 732
    move-result v3

    .line 733
    if-nez v3, :cond_11

    .line 734
    .line 735
    sget-object v3, Lpzx;->a:Lpzx;

    .line 736
    .line 737
    iget v4, v12, Lzeb;->c:I

    .line 738
    .line 739
    invoke-static {v4}, Lzea;->b(I)Lzea;

    .line 740
    .line 741
    .line 742
    move-result-object v4

    .line 743
    if-nez v4, :cond_f

    .line 744
    .line 745
    sget-object v4, Lzea;->a:Lzea;

    .line 746
    .line 747
    :cond_f
    iget v5, v12, Lzeb;->f:I

    .line 748
    .line 749
    invoke-static {v5}, Lzim;->b(I)Lzim;

    .line 750
    .line 751
    .line 752
    move-result-object v5

    .line 753
    if-nez v5, :cond_10

    .line 754
    .line 755
    sget-object v5, Lzim;->a:Lzim;

    .line 756
    .line 757
    :cond_10
    iget v5, v5, Lzim;->x:I

    .line 758
    .line 759
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 760
    .line 761
    .line 762
    move-result-object v5

    .line 763
    const/4 v11, 0x3

    .line 764
    new-array v8, v11, [Ljava/lang/Object;

    .line 765
    .line 766
    const/16 v20, 0x0

    .line 767
    .line 768
    aput-object v4, v8, v20

    .line 769
    .line 770
    sget-object v4, Lzfx;->a:Lzfx;

    .line 771
    .line 772
    const/16 v21, 0x1

    .line 773
    .line 774
    aput-object v4, v8, v21

    .line 775
    .line 776
    const/16 v19, 0x2

    .line 777
    .line 778
    aput-object v5, v8, v19

    .line 779
    .line 780
    invoke-interface {v0, v3, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 781
    .line 782
    .line 783
    goto :goto_a

    .line 784
    :cond_11
    new-instance v3, Laaxn;

    .line 785
    .line 786
    iget-object v4, v12, Lzeb;->e:Laaxl;

    .line 787
    .line 788
    invoke-direct {v3, v4, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 789
    .line 790
    .line 791
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 792
    .line 793
    .line 794
    move-result-object v3

    .line 795
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 796
    .line 797
    .line 798
    move-result v4

    .line 799
    if-eqz v4, :cond_14

    .line 800
    .line 801
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 802
    .line 803
    .line 804
    move-result-object v4

    .line 805
    check-cast v4, Lzfx;

    .line 806
    .line 807
    sget-object v5, Lpzx;->a:Lpzx;

    .line 808
    .line 809
    iget v8, v12, Lzeb;->c:I

    .line 810
    .line 811
    invoke-static {v8}, Lzea;->b(I)Lzea;

    .line 812
    .line 813
    .line 814
    move-result-object v8

    .line 815
    if-nez v8, :cond_12

    .line 816
    .line 817
    sget-object v8, Lzea;->a:Lzea;

    .line 818
    .line 819
    :cond_12
    iget v10, v12, Lzeb;->f:I

    .line 820
    .line 821
    invoke-static {v10}, Lzim;->b(I)Lzim;

    .line 822
    .line 823
    .line 824
    move-result-object v10

    .line 825
    if-nez v10, :cond_13

    .line 826
    .line 827
    sget-object v10, Lzim;->a:Lzim;

    .line 828
    .line 829
    :cond_13
    iget v10, v10, Lzim;->x:I

    .line 830
    .line 831
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 832
    .line 833
    .line 834
    move-result-object v10

    .line 835
    const/4 v11, 0x3

    .line 836
    new-array v13, v11, [Ljava/lang/Object;

    .line 837
    .line 838
    const/16 v20, 0x0

    .line 839
    .line 840
    aput-object v8, v13, v20

    .line 841
    .line 842
    const/16 v21, 0x1

    .line 843
    .line 844
    aput-object v4, v13, v21

    .line 845
    .line 846
    const/16 v19, 0x2

    .line 847
    .line 848
    aput-object v10, v13, v19

    .line 849
    .line 850
    invoke-interface {v0, v5, v13}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 851
    .line 852
    .line 853
    goto :goto_9

    .line 854
    :cond_14
    :goto_a
    invoke-interface {v2}, Lqib;->b()V

    .line 855
    .line 856
    .line 857
    iget-object v2, v1, Lqai;->h:Landroid/content/SharedPreferences;

    .line 858
    .line 859
    const-wide/16 v3, 0x0

    .line 860
    .line 861
    move-object/from16 v11, v32

    .line 862
    .line 863
    invoke-interface {v2, v11, v3, v4}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 864
    .line 865
    .line 866
    move-result-wide v12

    .line 867
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 868
    .line 869
    .line 870
    move-result-object v5

    .line 871
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 872
    .line 873
    .line 874
    move-result-wide v14
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_6

    .line 875
    cmp-long v5, v12, v3

    .line 876
    .line 877
    const-string v8, "CrashProtector.java"

    .line 878
    .line 879
    const-string v10, "com/google/android/libraries/inputmethod/lethe/impl/CrashProtector"

    .line 880
    .line 881
    if-lez v5, :cond_16

    .line 882
    .line 883
    cmp-long v5, v12, v14

    .line 884
    .line 885
    const-string v3, "isValidSkipFlagTimestamp"

    .line 886
    .line 887
    if-gtz v5, :cond_15

    .line 888
    .line 889
    :try_start_8
    sget-object v4, Lqai;->a:Lxhg;

    .line 890
    .line 891
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 892
    .line 893
    .line 894
    move-result-object v4

    .line 895
    check-cast v4, Lxhd;

    .line 896
    .line 897
    const/16 v5, 0xe5

    .line 898
    .line 899
    invoke-interface {v4, v10, v3, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 900
    .line 901
    .line 902
    move-result-object v3

    .line 903
    check-cast v3, Lxhd;

    .line 904
    .line 905
    const-string v4, "Skip flag-safe-mode as the effective time has passed, was %s minutes ago."

    .line 906
    .line 907
    sub-long/2addr v14, v12

    .line 908
    invoke-static {v14, v15}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 909
    .line 910
    .line 911
    move-result-object v5

    .line 912
    invoke-virtual {v5}, Lj$/time/Duration;->toMinutes()J

    .line 913
    .line 914
    .line 915
    move-result-wide v12

    .line 916
    invoke-interface {v3, v4, v12, v13}, Lxhd;->v(Ljava/lang/String;J)V

    .line 917
    .line 918
    .line 919
    goto :goto_b

    .line 920
    :cond_15
    sget-wide v4, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->CRASHRECOVERYEFFECTIVETIMEINSECONDS:J

    .line 921
    .line 922
    invoke-static {v4, v5}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 923
    .line 924
    .line 925
    move-result-object v4

    .line 926
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 927
    .line 928
    .line 929
    move-result-wide v27

    .line 930
    sub-long v25, v12, v14

    .line 931
    .line 932
    cmp-long v4, v25, v27

    .line 933
    .line 934
    sget-object v5, Lqai;->a:Lxhg;

    .line 935
    .line 936
    if-lez v4, :cond_23

    .line 937
    .line 938
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 939
    .line 940
    .line 941
    move-result-object v4

    .line 942
    check-cast v4, Lxhd;

    .line 943
    .line 944
    const/16 v5, 0xf0

    .line 945
    .line 946
    invoke-interface {v4, v10, v3, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 947
    .line 948
    .line 949
    move-result-object v3

    .line 950
    move-object/from16 v23, v3

    .line 951
    .line 952
    check-cast v23, Lxhd;

    .line 953
    .line 954
    const-string v24, "Skip flag-safe-mode as the effective time is incorrect (%s milliseconds, expect within %s milliseconds)."

    .line 955
    .line 956
    invoke-interface/range {v23 .. v28}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 957
    .line 958
    .line 959
    :cond_16
    :goto_b
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 960
    .line 961
    .line 962
    move-result-object v3

    .line 963
    invoke-interface {v3, v11}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 964
    .line 965
    .line 966
    move-result-object v3

    .line 967
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 968
    .line 969
    .line 970
    invoke-virtual {v1}, Lqai;->b()Ljava/util/TreeSet;

    .line 971
    .line 972
    .line 973
    move-result-object v3

    .line 974
    invoke-virtual {v3}, Ljava/util/TreeSet;->isEmpty()Z

    .line 975
    .line 976
    .line 977
    move-result v4

    .line 978
    if-eqz v4, :cond_17

    .line 979
    .line 980
    sget-object v3, Lpzx;->d:Lpzx;

    .line 981
    .line 982
    const/16 v20, 0x0

    .line 983
    .line 984
    invoke-static/range {v20 .. v20}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 985
    .line 986
    .line 987
    move-result-object v4

    .line 988
    const/4 v14, 0x1

    .line 989
    new-array v5, v14, [Ljava/lang/Object;

    .line 990
    .line 991
    aput-object v4, v5, v20

    .line 992
    .line 993
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 994
    .line 995
    .line 996
    goto/16 :goto_d

    .line 997
    .line 998
    :cond_17
    invoke-virtual {v3}, Ljava/util/TreeSet;->size()I

    .line 999
    .line 1000
    .line 1001
    move-result v4

    .line 1002
    const/4 v14, 0x1

    .line 1003
    if-ne v4, v14, :cond_18

    .line 1004
    .line 1005
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1006
    .line 1007
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v4

    .line 1011
    new-array v5, v14, [Ljava/lang/Object;

    .line 1012
    .line 1013
    const/16 v20, 0x0

    .line 1014
    .line 1015
    aput-object v4, v5, v20

    .line 1016
    .line 1017
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1018
    .line 1019
    .line 1020
    goto/16 :goto_d

    .line 1021
    .line 1022
    :cond_18
    invoke-virtual {v3}, Ljava/util/TreeSet;->descendingIterator()Ljava/util/Iterator;

    .line 1023
    .line 1024
    .line 1025
    move-result-object v4

    .line 1026
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1027
    .line 1028
    .line 1029
    move-result-object v5

    .line 1030
    check-cast v5, Lqac;

    .line 1031
    .line 1032
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v4

    .line 1036
    check-cast v4, Lqac;

    .line 1037
    .line 1038
    invoke-virtual {v3, v5}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z

    .line 1039
    .line 1040
    .line 1041
    iget-wide v12, v4, Lqac;->e:J

    .line 1042
    .line 1043
    invoke-static {v12, v13}, Lqai;->g(J)Z

    .line 1044
    .line 1045
    .line 1046
    move-result v3

    .line 1047
    if-eqz v3, :cond_22

    .line 1048
    .line 1049
    iget-wide v12, v5, Lqac;->e:J

    .line 1050
    .line 1051
    invoke-static {v12, v13}, Lqai;->g(J)Z

    .line 1052
    .line 1053
    .line 1054
    move-result v3

    .line 1055
    if-eqz v3, :cond_22

    .line 1056
    .line 1057
    iget v3, v5, Lqac;->h:I

    .line 1058
    .line 1059
    invoke-static {v3}, Lqae;->b(I)Lqae;

    .line 1060
    .line 1061
    .line 1062
    move-result-object v3

    .line 1063
    if-nez v3, :cond_19

    .line 1064
    .line 1065
    sget-object v3, Lqae;->a:Lqae;

    .line 1066
    .line 1067
    :cond_19
    iget v12, v4, Lqac;->h:I

    .line 1068
    .line 1069
    invoke-static {v12}, Lqae;->b(I)Lqae;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v12

    .line 1073
    if-nez v12, :cond_1a

    .line 1074
    .line 1075
    sget-object v12, Lqae;->a:Lqae;
    :try_end_8
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_6

    .line 1076
    .line 1077
    :cond_1a
    const-string v13, "shouldTriggerDecoderRecoveryMode"

    .line 1078
    .line 1079
    if-ne v3, v12, :cond_21

    .line 1080
    .line 1081
    :try_start_9
    iget-boolean v3, v5, Lqac;->c:Z

    .line 1082
    .line 1083
    iget-boolean v12, v4, Lqac;->c:Z

    .line 1084
    .line 1085
    if-ne v3, v12, :cond_21

    .line 1086
    .line 1087
    iget-boolean v3, v5, Lqac;->g:Z

    .line 1088
    .line 1089
    iget-boolean v12, v4, Lqac;->g:Z

    .line 1090
    .line 1091
    if-ne v3, v12, :cond_21

    .line 1092
    .line 1093
    iget-boolean v3, v5, Lqac;->i:Z

    .line 1094
    .line 1095
    iget-boolean v12, v4, Lqac;->i:Z

    .line 1096
    .line 1097
    if-ne v3, v12, :cond_21

    .line 1098
    .line 1099
    iget-object v3, v5, Lqac;->f:Laaxu;

    .line 1100
    .line 1101
    iget-object v4, v4, Lqac;->f:Laaxu;

    .line 1102
    .line 1103
    invoke-interface {v3, v4}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 1104
    .line 1105
    .line 1106
    move-result v3

    .line 1107
    if-eqz v3, :cond_21

    .line 1108
    .line 1109
    iget-boolean v3, v5, Lqac;->c:Z

    .line 1110
    .line 1111
    if-nez v3, :cond_1b

    .line 1112
    .line 1113
    sget-object v3, Lqai;->a:Lxhg;

    .line 1114
    .line 1115
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1116
    .line 1117
    .line 1118
    move-result-object v3

    .line 1119
    check-cast v3, Lxhd;

    .line 1120
    .line 1121
    const-string v4, "isValidCrashToTriggerFlagSafeMode"

    .line 1122
    .line 1123
    const/16 v5, 0x219

    .line 1124
    .line 1125
    invoke-interface {v3, v10, v4, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1126
    .line 1127
    .line 1128
    move-result-object v3

    .line 1129
    check-cast v3, Lxhd;

    .line 1130
    .line 1131
    const-string v4, "Won\'t trigger flag-safe-mode for background exceptions."

    .line 1132
    .line 1133
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1134
    .line 1135
    .line 1136
    goto/16 :goto_c

    .line 1137
    .line 1138
    :cond_1b
    iget-boolean v3, v5, Lqac;->g:Z

    .line 1139
    .line 1140
    if-nez v3, :cond_20

    .line 1141
    .line 1142
    iget-boolean v3, v5, Lqac;->i:Z

    .line 1143
    .line 1144
    if-nez v3, :cond_20

    .line 1145
    .line 1146
    iget-boolean v3, v5, Lqac;->d:Z

    .line 1147
    .line 1148
    if-eqz v3, :cond_20

    .line 1149
    .line 1150
    iget v3, v5, Lqac;->h:I

    .line 1151
    .line 1152
    invoke-static {v3}, Lqae;->b(I)Lqae;

    .line 1153
    .line 1154
    .line 1155
    move-result-object v4

    .line 1156
    if-nez v4, :cond_1c

    .line 1157
    .line 1158
    sget-object v4, Lqae;->a:Lqae;

    .line 1159
    .line 1160
    :cond_1c
    sget-object v12, Lqae;->c:Lqae;

    .line 1161
    .line 1162
    if-eq v4, v12, :cond_20

    .line 1163
    .line 1164
    invoke-static {v3}, Lqae;->b(I)Lqae;

    .line 1165
    .line 1166
    .line 1167
    move-result-object v3

    .line 1168
    if-nez v3, :cond_1d

    .line 1169
    .line 1170
    sget-object v3, Lqae;->a:Lqae;

    .line 1171
    .line 1172
    :cond_1d
    sget-object v4, Lqae;->g:Lqae;

    .line 1173
    .line 1174
    if-eq v3, v4, :cond_20

    .line 1175
    .line 1176
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1177
    .line 1178
    .line 1179
    move-result-object v3

    .line 1180
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1181
    .line 1182
    .line 1183
    move-result-object v4

    .line 1184
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 1185
    .line 1186
    .line 1187
    move-result-wide v14

    .line 1188
    sget-wide v23, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->CRASHRECOVERYEFFECTIVETIMEINSECONDS:J

    .line 1189
    .line 1190
    invoke-static/range {v23 .. v24}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v4

    .line 1194
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 1195
    .line 1196
    .line 1197
    move-result-wide v23

    .line 1198
    add-long v14, v14, v23

    .line 1199
    .line 1200
    invoke-interface {v3, v11, v14, v15}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1201
    .line 1202
    .line 1203
    move-result-object v4

    .line 1204
    iget v12, v1, Lqai;->c:I

    .line 1205
    .line 1206
    int-to-long v14, v12

    .line 1207
    invoke-interface {v4, v9, v14, v15}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v4

    .line 1211
    invoke-interface {v4}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1212
    .line 1213
    .line 1214
    sget-object v4, Lqai;->a:Lxhg;

    .line 1215
    .line 1216
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1217
    .line 1218
    .line 1219
    move-result-object v9

    .line 1220
    check-cast v9, Lxhd;

    .line 1221
    .line 1222
    const/16 v12, 0x1d0

    .line 1223
    .line 1224
    invoke-interface {v9, v10, v13, v12, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v9

    .line 1228
    check-cast v9, Lxhd;

    .line 1229
    .line 1230
    const-string v12, "Turn on flag-safe-mode."

    .line 1231
    .line 1232
    invoke-interface {v9, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 1233
    .line 1234
    .line 1235
    iget v5, v5, Lqac;->h:I

    .line 1236
    .line 1237
    invoke-static {v5}, Lqae;->b(I)Lqae;

    .line 1238
    .line 1239
    .line 1240
    move-result-object v5

    .line 1241
    if-nez v5, :cond_1e

    .line 1242
    .line 1243
    sget-object v5, Lqae;->a:Lqae;

    .line 1244
    .line 1245
    :cond_1e
    invoke-static {v5}, Lqag;->a(Lqae;)Z

    .line 1246
    .line 1247
    .line 1248
    move-result v5

    .line 1249
    if-eqz v5, :cond_1f

    .line 1250
    .line 1251
    invoke-interface {v3, v7, v14, v15}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1252
    .line 1253
    .line 1254
    move-result-object v3

    .line 1255
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1256
    .line 1257
    .line 1258
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1259
    .line 1260
    .line 1261
    move-result-object v3

    .line 1262
    check-cast v3, Lxhd;

    .line 1263
    .line 1264
    const/16 v4, 0x1d3

    .line 1265
    .line 1266
    invoke-interface {v3, v10, v13, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1267
    .line 1268
    .line 1269
    move-result-object v3

    .line 1270
    check-cast v3, Lxhd;

    .line 1271
    .line 1272
    const-string v4, "Turn on decoder-recovery-mode."

    .line 1273
    .line 1274
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1275
    .line 1276
    .line 1277
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1278
    .line 1279
    const/4 v4, 0x5

    .line 1280
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1281
    .line 1282
    .line 1283
    move-result-object v4

    .line 1284
    const/4 v14, 0x1

    .line 1285
    new-array v5, v14, [Ljava/lang/Object;

    .line 1286
    .line 1287
    const/16 v20, 0x0

    .line 1288
    .line 1289
    aput-object v4, v5, v20

    .line 1290
    .line 1291
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1292
    .line 1293
    .line 1294
    const/4 v15, 0x1

    .line 1295
    goto :goto_e

    .line 1296
    :cond_1f
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1297
    .line 1298
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1299
    .line 1300
    .line 1301
    move-result-object v4

    .line 1302
    const/4 v14, 0x1

    .line 1303
    new-array v5, v14, [Ljava/lang/Object;

    .line 1304
    .line 1305
    const/16 v20, 0x0

    .line 1306
    .line 1307
    aput-object v4, v5, v20

    .line 1308
    .line 1309
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1310
    .line 1311
    .line 1312
    goto :goto_d

    .line 1313
    :cond_20
    :goto_c
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1314
    .line 1315
    const/16 v4, 0x8

    .line 1316
    .line 1317
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1318
    .line 1319
    .line 1320
    move-result-object v4

    .line 1321
    const/4 v14, 0x1

    .line 1322
    new-array v5, v14, [Ljava/lang/Object;

    .line 1323
    .line 1324
    const/16 v20, 0x0

    .line 1325
    .line 1326
    aput-object v4, v5, v20

    .line 1327
    .line 1328
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1329
    .line 1330
    .line 1331
    sget-object v3, Lqai;->a:Lxhg;

    .line 1332
    .line 1333
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1334
    .line 1335
    .line 1336
    move-result-object v3

    .line 1337
    check-cast v3, Lxhd;

    .line 1338
    .line 1339
    const/16 v4, 0x1c2

    .line 1340
    .line 1341
    invoke-interface {v3, v10, v13, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1342
    .line 1343
    .line 1344
    move-result-object v3

    .line 1345
    check-cast v3, Lxhd;

    .line 1346
    .line 1347
    const-string v4, "Crash recovery is not triggered as the last crash is invalid."

    .line 1348
    .line 1349
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1350
    .line 1351
    .line 1352
    goto :goto_d

    .line 1353
    :cond_21
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1354
    .line 1355
    const/4 v4, 0x7

    .line 1356
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1357
    .line 1358
    .line 1359
    move-result-object v4

    .line 1360
    const/4 v14, 0x1

    .line 1361
    new-array v5, v14, [Ljava/lang/Object;

    .line 1362
    .line 1363
    const/16 v20, 0x0

    .line 1364
    .line 1365
    aput-object v4, v5, v20

    .line 1366
    .line 1367
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1368
    .line 1369
    .line 1370
    sget-object v3, Lqai;->a:Lxhg;

    .line 1371
    .line 1372
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1373
    .line 1374
    .line 1375
    move-result-object v3

    .line 1376
    check-cast v3, Lxhd;

    .line 1377
    .line 1378
    const/16 v4, 0x1bb

    .line 1379
    .line 1380
    invoke-interface {v3, v10, v13, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1381
    .line 1382
    .line 1383
    move-result-object v3

    .line 1384
    check-cast v3, Lxhd;

    .line 1385
    .line 1386
    const-string v4, "Crash recovery is not triggered as the last two crashes are not the same"

    .line 1387
    .line 1388
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1389
    .line 1390
    .line 1391
    goto :goto_d

    .line 1392
    :cond_22
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1393
    .line 1394
    const/16 v19, 0x2

    .line 1395
    .line 1396
    invoke-static/range {v19 .. v19}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1397
    .line 1398
    .line 1399
    move-result-object v4

    .line 1400
    const/4 v14, 0x1

    .line 1401
    new-array v5, v14, [Ljava/lang/Object;

    .line 1402
    .line 1403
    const/16 v20, 0x0

    .line 1404
    .line 1405
    aput-object v4, v5, v20

    .line 1406
    .line 1407
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1408
    .line 1409
    .line 1410
    :goto_d
    const/4 v15, 0x0

    .line 1411
    :goto_e
    iput-boolean v15, v1, Lqai;->e:Z

    .line 1412
    .line 1413
    const-wide/16 v3, 0x0

    .line 1414
    .line 1415
    invoke-interface {v2, v11, v3, v4}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 1416
    .line 1417
    .line 1418
    move-result-wide v3

    .line 1419
    iput-wide v3, v1, Lqai;->d:J

    .line 1420
    .line 1421
    const/4 v14, 0x1

    .line 1422
    goto :goto_f

    .line 1423
    :cond_23
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 1424
    .line 1425
    .line 1426
    move-result-object v4

    .line 1427
    check-cast v4, Lxhd;

    .line 1428
    .line 1429
    const/16 v7, 0xf7

    .line 1430
    .line 1431
    invoke-interface {v4, v10, v3, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1432
    .line 1433
    .line 1434
    move-result-object v3

    .line 1435
    move-object v14, v3

    .line 1436
    check-cast v14, Lxhd;

    .line 1437
    .line 1438
    const-string v15, "Valid to trigger flag-safe-mode: %s seconds left (%s seconds in total)."

    .line 1439
    .line 1440
    invoke-static/range {v25 .. v26}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 1441
    .line 1442
    .line 1443
    move-result-object v3

    .line 1444
    invoke-virtual {v3}, Lj$/time/Duration;->toSeconds()J

    .line 1445
    .line 1446
    .line 1447
    move-result-wide v16

    .line 1448
    sget-wide v18, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->CRASHRECOVERYEFFECTIVETIMEINSECONDS:J

    .line 1449
    .line 1450
    invoke-interface/range {v14 .. v19}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 1451
    .line 1452
    .line 1453
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 1454
    .line 1455
    .line 1456
    move-result-object v3

    .line 1457
    check-cast v3, Lxhd;

    .line 1458
    .line 1459
    const-string v4, "initInternal"

    .line 1460
    .line 1461
    const/16 v5, 0xc1

    .line 1462
    .line 1463
    invoke-interface {v3, v10, v4, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1464
    .line 1465
    .line 1466
    move-result-object v3

    .line 1467
    check-cast v3, Lxhd;

    .line 1468
    .line 1469
    const-string v4, "Starts in flag-safe-mode."

    .line 1470
    .line 1471
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1472
    .line 1473
    .line 1474
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1475
    .line 1476
    .line 1477
    move-result-object v3

    .line 1478
    iget v4, v1, Lqai;->c:I

    .line 1479
    .line 1480
    int-to-long v4, v4

    .line 1481
    invoke-interface {v3, v9, v4, v5}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1482
    .line 1483
    .line 1484
    move-result-object v3

    .line 1485
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1486
    .line 1487
    .line 1488
    sget-object v3, Lpzx;->d:Lpzx;

    .line 1489
    .line 1490
    const/4 v4, 0x6

    .line 1491
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1492
    .line 1493
    .line 1494
    move-result-object v4

    .line 1495
    const/4 v14, 0x1

    .line 1496
    new-array v5, v14, [Ljava/lang/Object;

    .line 1497
    .line 1498
    const/4 v7, 0x0

    .line 1499
    aput-object v4, v5, v7

    .line 1500
    .line 1501
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1502
    .line 1503
    .line 1504
    iput-boolean v7, v1, Lqai;->e:Z

    .line 1505
    .line 1506
    iput-wide v12, v1, Lqai;->d:J

    .line 1507
    .line 1508
    :goto_f
    invoke-virtual {v1}, Lqai;->b()Ljava/util/TreeSet;

    .line 1509
    .line 1510
    .line 1511
    move-result-object v3

    .line 1512
    invoke-virtual {v3}, Ljava/util/TreeSet;->isEmpty()Z

    .line 1513
    .line 1514
    .line 1515
    move-result v4

    .line 1516
    if-nez v4, :cond_24

    .line 1517
    .line 1518
    invoke-virtual {v3}, Ljava/util/TreeSet;->last()Ljava/lang/Object;

    .line 1519
    .line 1520
    .line 1521
    move-result-object v3

    .line 1522
    check-cast v3, Lqac;

    .line 1523
    .line 1524
    iget v4, v1, Lqai;->c:I

    .line 1525
    .line 1526
    iget-boolean v5, v3, Lqac;->c:Z

    .line 1527
    .line 1528
    if-nez v5, :cond_25

    .line 1529
    .line 1530
    :cond_24
    const/4 v15, 0x0

    .line 1531
    goto :goto_10

    .line 1532
    :cond_25
    iget-boolean v5, v3, Lqac;->d:Z

    .line 1533
    .line 1534
    if-eqz v5, :cond_27

    .line 1535
    .line 1536
    iget v5, v3, Lqac;->h:I

    .line 1537
    .line 1538
    invoke-static {v5}, Lqae;->b(I)Lqae;

    .line 1539
    .line 1540
    .line 1541
    move-result-object v5

    .line 1542
    if-nez v5, :cond_26

    .line 1543
    .line 1544
    sget-object v5, Lqae;->a:Lqae;

    .line 1545
    .line 1546
    :cond_26
    sget-object v7, Lqae;->a:Lqae;

    .line 1547
    .line 1548
    if-ne v5, v7, :cond_27

    .line 1549
    .line 1550
    iget-boolean v5, v3, Lqac;->k:Z

    .line 1551
    .line 1552
    if-nez v5, :cond_27

    .line 1553
    .line 1554
    iget v5, v3, Lqac;->l:I

    .line 1555
    .line 1556
    add-int/lit8 v7, v4, -0x1

    .line 1557
    .line 1558
    if-ne v5, v7, :cond_27

    .line 1559
    .line 1560
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1561
    .line 1562
    .line 1563
    move-result-object v2

    .line 1564
    int-to-long v4, v4

    .line 1565
    invoke-interface {v2, v6, v4, v5}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 1566
    .line 1567
    .line 1568
    move-result-object v2

    .line 1569
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1570
    .line 1571
    .line 1572
    sget-object v2, Lpzx;->e:Lpzx;

    .line 1573
    .line 1574
    const/4 v5, 0x0

    .line 1575
    new-array v4, v5, [Ljava/lang/Object;

    .line 1576
    .line 1577
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1578
    .line 1579
    .line 1580
    sget-object v0, Lqai;->a:Lxhg;

    .line 1581
    .line 1582
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1583
    .line 1584
    .line 1585
    move-result-object v0

    .line 1586
    check-cast v0, Lxhd;

    .line 1587
    .line 1588
    const-string v2, "getClearCacheDir"

    .line 1589
    .line 1590
    const/16 v4, 0x204

    .line 1591
    .line 1592
    invoke-interface {v0, v10, v2, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1593
    .line 1594
    .line 1595
    move-result-object v0

    .line 1596
    check-cast v0, Lxhd;

    .line 1597
    .line 1598
    const-string v2, "Clear caches due to crash: %s"

    .line 1599
    .line 1600
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1601
    .line 1602
    .line 1603
    move v15, v14

    .line 1604
    goto :goto_10

    .line 1605
    :cond_27
    const/4 v5, 0x0

    .line 1606
    move v15, v5

    .line 1607
    :goto_10
    iput-boolean v15, v1, Lqai;->f:Z

    .line 1608
    .line 1609
    move-object/from16 v2, v22

    .line 1610
    .line 1611
    goto/16 :goto_14

    .line 1612
    .line 1613
    :cond_28
    move-object/from16 v24, v3

    .line 1614
    .line 1615
    if-nez v0, :cond_29

    .line 1616
    .line 1617
    const/4 v12, 0x0

    .line 1618
    goto/16 :goto_13

    .line 1619
    .line 1620
    :cond_29
    :goto_11
    iget-object v0, v1, Lqai;->i:Lqhw;

    .line 1621
    .line 1622
    sget-object v2, Lpzy;->b:Lpzy;

    .line 1623
    .line 1624
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 1625
    .line 1626
    .line 1627
    move-result-object v0

    .line 1628
    iget-object v2, v1, Lqai;->b:Lqaf;

    .line 1629
    .line 1630
    iget-object v3, v2, Lqaf;->e:Ljava/util/TreeSet;

    .line 1631
    .line 1632
    invoke-virtual {v3}, Ljava/util/TreeSet;->clear()V

    .line 1633
    .line 1634
    .line 1635
    invoke-virtual {v2}, Lqaf;->a()Ljava/io/File;

    .line 1636
    .line 1637
    .line 1638
    move-result-object v3

    .line 1639
    if-eqz v3, :cond_2a

    .line 1640
    .line 1641
    iget-object v12, v2, Lqaf;->d:Lskp;

    .line 1642
    .line 1643
    const/4 v13, 0x0

    .line 1644
    invoke-virtual {v12, v3, v13}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 1645
    .line 1646
    .line 1647
    move-result v12

    .line 1648
    if-nez v12, :cond_2a

    .line 1649
    .line 1650
    sget-object v12, Lqaf;->a:Lxhg;

    .line 1651
    .line 1652
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 1653
    .line 1654
    .line 1655
    move-result-object v12

    .line 1656
    check-cast v12, Lxhd;

    .line 1657
    .line 1658
    const-string v13, "clear"

    .line 1659
    .line 1660
    const/16 v14, 0x70

    .line 1661
    .line 1662
    invoke-interface {v12, v10, v13, v14, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1663
    .line 1664
    .line 1665
    move-result-object v8

    .line 1666
    check-cast v8, Lxhd;

    .line 1667
    .line 1668
    invoke-interface {v8, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1669
    .line 1670
    .line 1671
    :cond_2a
    iget-object v2, v2, Lqaf;->b:Landroid/content/SharedPreferences;

    .line 1672
    .line 1673
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1674
    .line 1675
    .line 1676
    move-result-object v3

    .line 1677
    invoke-interface {v3, v5}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1678
    .line 1679
    .line 1680
    invoke-interface {v2}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 1681
    .line 1682
    .line 1683
    move-result-object v2

    .line 1684
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 1685
    .line 1686
    .line 1687
    move-result-object v2

    .line 1688
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1689
    .line 1690
    .line 1691
    move-result-object v2

    .line 1692
    :goto_12
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1693
    .line 1694
    .line 1695
    move-result v4

    .line 1696
    if-eqz v4, :cond_2c

    .line 1697
    .line 1698
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1699
    .line 1700
    .line 1701
    move-result-object v4

    .line 1702
    check-cast v4, Ljava/lang/String;

    .line 1703
    .line 1704
    move-object/from16 v5, v24

    .line 1705
    .line 1706
    invoke-virtual {v4, v5}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1707
    .line 1708
    .line 1709
    move-result v8

    .line 1710
    if-eqz v8, :cond_2b

    .line 1711
    .line 1712
    invoke-interface {v3, v4}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1713
    .line 1714
    .line 1715
    :cond_2b
    move-object/from16 v24, v5

    .line 1716
    .line 1717
    goto :goto_12

    .line 1718
    :cond_2c
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1719
    .line 1720
    .line 1721
    iget-object v2, v1, Lqai;->h:Landroid/content/SharedPreferences;

    .line 1722
    .line 1723
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 1724
    .line 1725
    .line 1726
    move-result-object v2

    .line 1727
    invoke-interface {v2, v11}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1728
    .line 1729
    .line 1730
    move-result-object v2

    .line 1731
    invoke-interface {v2, v7}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1732
    .line 1733
    .line 1734
    move-result-object v2

    .line 1735
    invoke-interface {v2, v9}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1736
    .line 1737
    .line 1738
    move-result-object v2

    .line 1739
    invoke-interface {v2, v6}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 1740
    .line 1741
    .line 1742
    move-result-object v2

    .line 1743
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1744
    .line 1745
    .line 1746
    move-object v12, v0

    .line 1747
    :goto_13
    invoke-direct {v1}, Lqai;->e()V

    .line 1748
    .line 1749
    .line 1750
    move-object v2, v12

    .line 1751
    :goto_14
    if-eqz v2, :cond_2d

    .line 1752
    .line 1753
    invoke-interface {v2}, Lqib;->b()V

    .line 1754
    .line 1755
    .line 1756
    :cond_2d
    iget-wide v2, v1, Lqai;->d:J

    .line 1757
    .line 1758
    iget-boolean v0, v1, Lqai;->e:Z

    .line 1759
    .line 1760
    iget-boolean v4, v1, Lqai;->f:Z

    .line 1761
    .line 1762
    sget-object v5, Lqam;->a:Lxhg;

    .line 1763
    .line 1764
    const-string v5, "CrashRecoveryNotification$Companion.notify->NotificationCenter.notify"

    .line 1765
    .line 1766
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 1767
    .line 1768
    .line 1769
    move-result-object v6

    .line 1770
    new-instance v7, Lqam;

    .line 1771
    .line 1772
    invoke-direct {v7, v2, v3, v0, v4}, Lqam;-><init>(JZZ)V

    .line 1773
    .line 1774
    .line 1775
    invoke-static {v5}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_9
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_6

    .line 1776
    .line 1777
    .line 1778
    :try_start_a
    invoke-virtual {v6, v7}, Lqpm;->k(Lqph;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 1779
    .line 1780
    .line 1781
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1782
    .line 1783
    .line 1784
    invoke-virtual {v1}, Lqai;->c()V

    .line 1785
    .line 1786
    .line 1787
    goto :goto_15

    .line 1788
    :catchall_0
    move-exception v0

    .line 1789
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1790
    .line 1791
    .line 1792
    throw v0
    :try_end_b
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_6

    .line 1793
    :catch_6
    move-exception v0

    .line 1794
    move-object v6, v0

    .line 1795
    invoke-direct {v1}, Lqai;->e()V

    .line 1796
    .line 1797
    .line 1798
    sget-object v0, Lqai;->a:Lxhg;

    .line 1799
    .line 1800
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1801
    .line 1802
    .line 1803
    move-result-object v0

    .line 1804
    const/16 v4, 0xa4

    .line 1805
    .line 1806
    const-string v5, "CrashProtector.java"

    .line 1807
    .line 1808
    const-string v1, "Failed to initialize and disable crash recovery."

    .line 1809
    .line 1810
    const-string v2, "com/google/android/libraries/inputmethod/lethe/impl/CrashProtector"

    .line 1811
    .line 1812
    const-string v3, "startCrashMonitor"

    .line 1813
    .line 1814
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1815
    .line 1816
    .line 1817
    :goto_15
    return-void
.end method

.method final b()Ljava/util/TreeSet;
    .locals 0

    .line 1
    iget-object p0, p0, Lqai;->b:Lqaf;

    .line 2
    .line 3
    iget-object p0, p0, Lqaf;->e:Ljava/util/TreeSet;

    .line 4
    .line 5
    return-object p0
.end method

.method final c()V
    .locals 7

    .line 1
    :try_start_0
    new-instance v0, Lqak;

    .line 2
    .line 3
    iget-object v1, p0, Lqai;->g:Landroid/content/Context;

    .line 4
    .line 5
    iget-object v2, p0, Lqai;->h:Landroid/content/SharedPreferences;

    .line 6
    .line 7
    iget-object v3, p0, Lqai;->i:Lqhw;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, v3}, Lqak;-><init>(Landroid/content/Context;Landroid/content/SharedPreferences;Lqai;Lqhw;)V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lqai;->j:Lqak;

    .line 13
    .line 14
    const-string p0, "UncaughtExceptionHandler.java"

    .line 15
    .line 16
    invoke-static {}, Lpjh;->bd()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-virtual {v0}, Lqak;->a()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v1, v0, Lqak;->c:Landroid/content/SharedPreferences;

    .line 27
    .line 28
    const-string v2, "disable_gmscore"

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    const-string v4, "signature_check_gms_version"

    .line 38
    .line 39
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    iget-object v3, v0, Lqak;->b:Landroid/content/Context;

    .line 44
    .line 45
    sget-object v4, Llic;->a:Llic;

    .line 46
    .line 47
    invoke-static {v3}, Lliu;->a(Landroid/content/Context;)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-eq v1, v3, :cond_1

    .line 52
    .line 53
    invoke-virtual {v0}, Lqak;->a()V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    sput-boolean v2, Losa;->b:Z

    .line 58
    .line 59
    if-eqz v2, :cond_2

    .line 60
    .line 61
    sget-object v1, Lqak;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Lxhd;

    .line 68
    .line 69
    const-string v2, "com/google/android/libraries/inputmethod/lethe/impl/UncaughtExceptionHandler"

    .line 70
    .line 71
    const-string v3, "init"

    .line 72
    .line 73
    const/16 v4, 0x8f

    .line 74
    .line 75
    invoke-interface {v1, v2, v3, v4, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxhd;

    .line 80
    .line 81
    const-string v1, "detect signature check security exception raised, GmsCore is disabled"

    .line 82
    .line 83
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 91
    .line 92
    new-instance v1, Lqaj;

    .line 93
    .line 94
    invoke-direct {v1, v0}, Lqaj;-><init>(Lqak;)V

    .line 95
    .line 96
    .line 97
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 98
    .line 99
    const-wide/16 v3, 0xa

    .line 100
    .line 101
    invoke-interface {p0, v1, v3, v4, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 102
    .line 103
    .line 104
    :goto_0
    invoke-static {v0}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler(Ljava/lang/Thread$UncaughtExceptionHandler;)V
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :catch_0
    move-exception v0

    .line 109
    move-object p0, v0

    .line 110
    move-object v6, p0

    .line 111
    sget-object p0, Lqai;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    const/16 v4, 0x10b

    .line 118
    .line 119
    const-string v5, "CrashProtector.java"

    .line 120
    .line 121
    const-string v1, "Failed to create UncaughtExceptionHandler"

    .line 122
    .line 123
    const-string v2, "com/google/android/libraries/inputmethod/lethe/impl/CrashProtector"

    .line 124
    .line 125
    const-string v3, "installUncaughtExceptionHandler"

    .line 126
    .line 127
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    :goto_1
    return-void
.end method

.method final d(Lqac;)V
    .locals 6

    .line 1
    iget-object p0, p0, Lqai;->b:Lqaf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lqaf;->b(Lqac;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lqaf;->c()V

    .line 7
    .line 8
    .line 9
    iget v0, p1, Lqac;->h:I

    .line 10
    .line 11
    invoke-static {v0}, Lqae;->b(I)Lqae;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lqae;->a:Lqae;

    .line 18
    .line 19
    :cond_0
    invoke-static {v0}, Lqag;->a(Lqae;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/4 v1, 0x0

    .line 24
    const/4 v2, 0x1

    .line 25
    if-nez v0, :cond_2

    .line 26
    .line 27
    iget-object v0, p0, Lqaf;->c:Lqhw;

    .line 28
    .line 29
    sget-object v3, Lpzx;->c:Lpzx;

    .line 30
    .line 31
    iget v4, p1, Lqac;->h:I

    .line 32
    .line 33
    invoke-static {v4}, Lqae;->b(I)Lqae;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    if-nez v4, :cond_1

    .line 38
    .line 39
    sget-object v4, Lqae;->a:Lqae;

    .line 40
    .line 41
    :cond_1
    iget v4, v4, Lqae;->h:I

    .line 42
    .line 43
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    new-array v5, v2, [Ljava/lang/Object;

    .line 48
    .line 49
    aput-object v4, v5, v1

    .line 50
    .line 51
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    iget-boolean v0, p1, Lqac;->g:Z

    .line 55
    .line 56
    if-eqz v0, :cond_4

    .line 57
    .line 58
    iget-object p0, p0, Lqaf;->c:Lqhw;

    .line 59
    .line 60
    sget-object v0, Lpzx;->b:Lpzx;

    .line 61
    .line 62
    iget p1, p1, Lqac;->h:I

    .line 63
    .line 64
    invoke-static {p1}, Lqae;->b(I)Lqae;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    if-nez p1, :cond_3

    .line 69
    .line 70
    sget-object p1, Lqae;->a:Lqae;

    .line 71
    .line 72
    :cond_3
    iget p1, p1, Lqae;->h:I

    .line 73
    .line 74
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    new-array v2, v2, [Ljava/lang/Object;

    .line 79
    .line 80
    aput-object p1, v2, v1

    .line 81
    .line 82
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    :cond_4
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    iget-wide v0, p0, Lqai;->d:J

    .line 2
    .line 3
    new-instance p2, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v2, "shouldSkipExperimentFlags: "

    .line 6
    .line 7
    invoke-direct {p2, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p2, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-boolean p2, p0, Lqai;->e:Z

    .line 21
    .line 22
    new-instance v0, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v1, "enableDecoderRecoveryMode: "

    .line 25
    .line 26
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-boolean p0, p0, Lqai;->f:Z

    .line 40
    .line 41
    new-instance p2, Ljava/lang/StringBuilder;

    .line 42
    .line 43
    const-string v0, "clearCacheDir: "

    .line 44
    .line 45
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 59
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "CrashProtector"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
