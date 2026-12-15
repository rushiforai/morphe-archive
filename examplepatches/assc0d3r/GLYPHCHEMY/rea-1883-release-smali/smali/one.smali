.class public final Lone;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lond;


# static fields
.field private static final e:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/flag/persist/sharedpreferences/FlagPersistModuleProvider$Module"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lone;->e:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lone;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lone;->c:Lqhw;

    .line 7
    .line 8
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p1}, Lnqa;->c()Lycf;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lone;->d:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Lonp;)Landroid/content/SharedPreferences;
    .locals 1

    .line 1
    sget-object v0, Lonp;->f:Lonp;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lonp;->c:Lonp;

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_1

    .line 11
    :cond_0
    iget-object p0, p0, Lone;->b:Landroid/content/Context;

    .line 12
    .line 13
    sget-object v0, Lonp;->c:Lonp;

    .line 14
    .line 15
    if-ne p1, v0, :cond_1

    .line 16
    .line 17
    const-string p1, "flag_value"

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const-string p1, "flag_override"

    .line 21
    .line 22
    :goto_0
    const/4 v0, 0x0

    .line 23
    invoke-virtual {p0, p1, v0}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_1
    return-object p0
.end method

.method public final b(Lonp;)V
    .locals 1

    .line 1
    const-string v0, "FlagPersistModuleProvider$Module.clearFlagValuesSync"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0, p1}, Lone;->a(Lonp;)Landroid/content/SharedPreferences;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->clear()Landroid/content/SharedPreferences$Editor;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final c(Lonp;)V
    .locals 9

    .line 1
    invoke-virtual {p0, p1}, Lone;->a(Lonp;)Landroid/content/SharedPreferences;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_b

    .line 6
    .line 7
    sget-object v0, Lomk;->a:Lomh;

    .line 8
    .line 9
    new-instance v1, Lomi;

    .line 10
    .line 11
    sget-object v2, Lomq;->a:Lomq;

    .line 12
    .line 13
    const/4 v6, 0x0

    .line 14
    const/4 v7, 0x1

    .line 15
    const/4 v4, 0x0

    .line 16
    const/4 v5, 0x0

    .line 17
    move-object v3, p1

    .line 18
    invoke-direct/range {v1 .. v7}, Lomi;-><init>(Lomq;Lonp;ZZLjava/lang/String;Z)V

    .line 19
    .line 20
    .line 21
    :try_start_0
    invoke-interface {p0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-eqz p1, :cond_a

    .line 38
    .line 39
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Ljava/util/Map$Entry;

    .line 44
    .line 45
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Ljava/lang/String;

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-nez v2, :cond_9

    .line 60
    .line 61
    if-eqz p1, :cond_9

    .line 62
    .line 63
    instance-of v2, p1, Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    .line 65
    const-string v3, "loadFlagValuesSync"

    .line 66
    .line 67
    const-string v4, "com/google/android/libraries/inputmethod/flag/persist/sharedpreferences/FlagPersistModuleProvider$Module"

    .line 68
    .line 69
    const-string v5, "FlagPersistModuleProvider.java"

    .line 70
    .line 71
    if-eqz v2, :cond_0

    .line 72
    .line 73
    :try_start_1
    move-object v2, p1

    .line 74
    check-cast v2, Ljava/lang/String;

    .line 75
    .line 76
    const-string v6, "__bytes__"

    .line 77
    .line 78
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 79
    .line 80
    .line 81
    move-result v6

    .line 82
    if-eqz v6, :cond_0

    .line 83
    .line 84
    const/16 p1, 0x9

    .line 85
    .line 86
    invoke-virtual {v0, p1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 90
    :try_start_2
    sget-object v0, Lxnn;->d:Lxnn;

    .line 91
    .line 92
    invoke-virtual {v0, v2}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 93
    .line 94
    .line 95
    move-result-object v0
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 96
    goto :goto_1

    .line 97
    :catch_0
    move-exception v0

    .line 98
    :try_start_3
    sget-object v2, Lone;->e:Lxhg;

    .line 99
    .line 100
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    check-cast v2, Lxhd;

    .line 105
    .line 106
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxhd;

    .line 111
    .line 112
    const/16 v2, 0xb7

    .line 113
    .line 114
    invoke-interface {v0, v4, v3, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    check-cast v0, Lxhd;

    .line 119
    .line 120
    const-string v2, "Failed to base64-decode preference %s"

    .line 121
    .line 122
    invoke-interface {v0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    const-string v0, ""

    .line 126
    .line 127
    :goto_1
    move-object v8, v0

    .line 128
    move-object v0, p1

    .line 129
    move-object p1, v8

    .line 130
    goto :goto_2

    .line 131
    :cond_0
    const-string v2, "__double__"

    .line 132
    .line 133
    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-eqz v2, :cond_2

    .line 138
    .line 139
    instance-of v2, p1, Ljava/lang/Long;

    .line 140
    .line 141
    if-eqz v2, :cond_1

    .line 142
    .line 143
    check-cast p1, Ljava/lang/Long;

    .line 144
    .line 145
    const/16 v2, 0xa

    .line 146
    .line 147
    invoke-virtual {v0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 152
    .line 153
    .line 154
    move-result-wide v2

    .line 155
    invoke-static {v2, v3}, Ljava/lang/Double;->longBitsToDouble(J)D

    .line 156
    .line 157
    .line 158
    move-result-wide v2

    .line 159
    invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    goto :goto_2

    .line 164
    :cond_1
    sget-object p1, Lone;->e:Lxhg;

    .line 165
    .line 166
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    check-cast p1, Lxhd;

    .line 171
    .line 172
    const/16 v2, 0xbc

    .line 173
    .line 174
    invoke-interface {p1, v4, v3, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    check-cast p1, Lxhd;

    .line 179
    .line 180
    const-string v2, "Unexpected value type for double preference %s"

    .line 181
    .line 182
    invoke-interface {p1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    goto :goto_3

    .line 186
    :cond_2
    :goto_2
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    const/4 v2, 0x0

    .line 190
    const/16 v3, 0x8

    .line 191
    .line 192
    invoke-static {v2, v3}, Lj$/util/Objects;->checkIndex(II)I

    .line 193
    .line 194
    .line 195
    instance-of v2, p1, [B

    .line 196
    .line 197
    if-eqz v2, :cond_3

    .line 198
    .line 199
    check-cast p1, [B

    .line 200
    .line 201
    invoke-virtual {v1, v0, p1}, Lomi;->f(Ljava/lang/String;[B)V

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_3
    instance-of v2, p1, Ljava/lang/String;

    .line 206
    .line 207
    if-eqz v2, :cond_4

    .line 208
    .line 209
    check-cast p1, Ljava/lang/String;

    .line 210
    .line 211
    invoke-virtual {v1, v0, p1}, Lomi;->j(Ljava/lang/String;Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    goto :goto_3

    .line 215
    :cond_4
    instance-of v2, p1, Ljava/lang/Boolean;

    .line 216
    .line 217
    if-eqz v2, :cond_5

    .line 218
    .line 219
    check-cast p1, Ljava/lang/Boolean;

    .line 220
    .line 221
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    invoke-virtual {v1, v0, p1}, Lomi;->e(Ljava/lang/String;Z)V

    .line 226
    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_5
    instance-of v2, p1, Ljava/lang/Long;

    .line 230
    .line 231
    if-eqz v2, :cond_6

    .line 232
    .line 233
    check-cast p1, Ljava/lang/Long;

    .line 234
    .line 235
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 236
    .line 237
    .line 238
    move-result-wide v2

    .line 239
    invoke-virtual {v1, v0, v2, v3}, Lomi;->i(Ljava/lang/String;J)V

    .line 240
    .line 241
    .line 242
    goto :goto_3

    .line 243
    :cond_6
    instance-of v2, p1, Ljava/lang/Integer;

    .line 244
    .line 245
    if-eqz v2, :cond_7

    .line 246
    .line 247
    check-cast p1, Ljava/lang/Integer;

    .line 248
    .line 249
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    invoke-static {p1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 254
    .line 255
    .line 256
    move-result-wide v2

    .line 257
    invoke-virtual {v1, v0, v2, v3}, Lomi;->i(Ljava/lang/String;J)V

    .line 258
    .line 259
    .line 260
    goto :goto_3

    .line 261
    :cond_7
    instance-of v2, p1, Ljava/lang/Float;

    .line 262
    .line 263
    if-eqz v2, :cond_8

    .line 264
    .line 265
    check-cast p1, Ljava/lang/Float;

    .line 266
    .line 267
    invoke-virtual {p1}, Ljava/lang/Float;->doubleValue()D

    .line 268
    .line 269
    .line 270
    move-result-wide v2

    .line 271
    invoke-virtual {v1, v0, v2, v3}, Lomi;->g(Ljava/lang/String;D)V

    .line 272
    .line 273
    .line 274
    goto :goto_3

    .line 275
    :cond_8
    instance-of v2, p1, Ljava/lang/Double;

    .line 276
    .line 277
    if-eqz v2, :cond_9

    .line 278
    .line 279
    check-cast p1, Ljava/lang/Double;

    .line 280
    .line 281
    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    .line 282
    .line 283
    .line 284
    move-result-wide v2

    .line 285
    invoke-virtual {v1, v0, v2, v3}, Lomi;->g(Ljava/lang/String;D)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 286
    .line 287
    .line 288
    :cond_9
    :goto_3
    goto/16 :goto_0

    .line 289
    .line 290
    :cond_a
    invoke-virtual {v1}, Lomi;->close()V

    .line 291
    .line 292
    .line 293
    goto :goto_5

    .line 294
    :catchall_0
    move-exception v0

    .line 295
    move-object p0, v0

    .line 296
    :try_start_4
    invoke-virtual {v1}, Lomi;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 297
    .line 298
    .line 299
    goto :goto_4

    .line 300
    :catchall_1
    move-exception v0

    .line 301
    move-object p1, v0

    .line 302
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 303
    .line 304
    .line 305
    :goto_4
    throw p0

    .line 306
    :cond_b
    :goto_5
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "FlagPersistModuleProvider$Module.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "FlagPersistModuleProvider.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Lone;->e:Lxhg;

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
    const-string v0, "com/google/android/libraries/inputmethod/flag/persist/sharedpreferences/FlagPersistModuleProvider$Module"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0x76

    .line 21
    .line 22
    invoke-interface {p2, v0, v1, v2, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    invoke-interface {p1}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    sget-object p1, Lomk;->a:Lomh;

    .line 32
    .line 33
    sget-object p1, Lomq;->a:Lomq;

    .line 34
    .line 35
    invoke-virtual {p1, p0}, Lomq;->q(Lomz;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    throw p0
.end method

.method public final gc()V
    .locals 4

    .line 1
    const-string p0, "FlagPersistModuleProvider$Module.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "FlagPersistModuleProvider.java"

    .line 7
    .line 8
    :try_start_0
    sget-object v0, Lone;->e:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    const-string v1, "com/google/android/libraries/inputmethod/flag/persist/sharedpreferences/FlagPersistModuleProvider$Module"

    .line 17
    .line 18
    const-string v2, "onDestroy"

    .line 19
    .line 20
    const/16 v3, 0x7d

    .line 21
    .line 22
    invoke-interface {v0, v1, v2, v3, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    invoke-interface {p0}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    sget-object p0, Lomk;->a:Lomh;

    .line 32
    .line 33
    sget-object p0, Lomq;->a:Lomq;

    .line 34
    .line 35
    invoke-virtual {p0}, Lomq;->p()V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lskh;->b:Lqpc;

    .line 39
    .line 40
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :catchall_0
    move-exception p0

    .line 48
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
