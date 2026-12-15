.class final Lacpz;
.super Lacqa;
.source "PG"


# static fields
.field private static final d:Ljava/lang/reflect/Method;

.field private static final e:Ljava/lang/reflect/Method;

.field private static final f:Ljava/lang/reflect/Method;

.field private static final g:Ljava/lang/reflect/Method;

.field private static final h:Ljava/lang/reflect/Method;

.field private static final i:Ljava/lang/reflect/Method;

.field private static final j:Ljava/lang/reflect/Constructor;

.field private static final k:Lzzx;

.field private static final l:Lzzx;

.field private static final m:Lzzx;

.field private static final n:Lzzx;

.field private static final o:Lzzx;

.field private static final p:Lzzx;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    const-class v1, Ljavax/net/ssl/SSLParameters;

    .line 2
    .line 3
    new-instance v0, Lzzx;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    new-array v3, v2, [Ljava/lang/Class;

    .line 7
    .line 8
    sget-object v4, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 9
    .line 10
    const/4 v5, 0x0

    .line 11
    aput-object v4, v3, v5

    .line 12
    .line 13
    const/4 v4, 0x0

    .line 14
    const-string v6, "setUseSessionTickets"

    .line 15
    .line 16
    invoke-direct {v0, v4, v6, v3}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lacpz;->k:Lzzx;

    .line 20
    .line 21
    new-instance v0, Lzzx;

    .line 22
    .line 23
    new-array v3, v2, [Ljava/lang/Class;

    .line 24
    .line 25
    const-class v7, Ljava/lang/String;

    .line 26
    .line 27
    aput-object v7, v3, v5

    .line 28
    .line 29
    const-string v8, "setHostname"

    .line 30
    .line 31
    invoke-direct {v0, v4, v8, v3}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lacpz;->l:Lzzx;

    .line 35
    .line 36
    new-instance v0, Lzzx;

    .line 37
    .line 38
    const-string v3, "getAlpnSelectedProtocol"

    .line 39
    .line 40
    new-array v8, v5, [Ljava/lang/Class;

    .line 41
    .line 42
    const-class v9, [B

    .line 43
    .line 44
    invoke-direct {v0, v9, v3, v8}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 45
    .line 46
    .line 47
    sput-object v0, Lacpz;->m:Lzzx;

    .line 48
    .line 49
    new-instance v0, Lzzx;

    .line 50
    .line 51
    new-array v3, v2, [Ljava/lang/Class;

    .line 52
    .line 53
    aput-object v9, v3, v5

    .line 54
    .line 55
    const-string v8, "setAlpnProtocols"

    .line 56
    .line 57
    invoke-direct {v0, v4, v8, v3}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lacpz;->n:Lzzx;

    .line 61
    .line 62
    new-instance v0, Lzzx;

    .line 63
    .line 64
    const-string v3, "getNpnSelectedProtocol"

    .line 65
    .line 66
    new-array v8, v5, [Ljava/lang/Class;

    .line 67
    .line 68
    invoke-direct {v0, v9, v3, v8}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lacpz;->o:Lzzx;

    .line 72
    .line 73
    new-instance v0, Lzzx;

    .line 74
    .line 75
    new-array v3, v2, [Ljava/lang/Class;

    .line 76
    .line 77
    aput-object v9, v3, v5

    .line 78
    .line 79
    const-string v8, "setNpnProtocols"

    .line 80
    .line 81
    invoke-direct {v0, v4, v8, v3}, Lzzx;-><init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lacpz;->p:Lzzx;

    .line 85
    .line 86
    :try_start_0
    const-string v0, "setApplicationProtocols"

    .line 87
    .line 88
    new-array v3, v2, [Ljava/lang/Class;

    .line 89
    .line 90
    const-class v8, [Ljava/lang/String;

    .line 91
    .line 92
    aput-object v8, v3, v5

    .line 93
    .line 94
    invoke-virtual {v1, v0, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 95
    .line 96
    .line 97
    move-result-object v3
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_9
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_8

    .line 98
    :try_start_1
    const-string v0, "getApplicationProtocols"

    .line 99
    .line 100
    invoke-virtual {v1, v0, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 101
    .line 102
    .line 103
    move-result-object v8
    :try_end_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1 .. :try_end_1} :catch_7
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_6

    .line 104
    :try_start_2
    const-class v0, Ljavax/net/ssl/SSLSocket;

    .line 105
    .line 106
    const-string v9, "getApplicationProtocol"

    .line 107
    .line 108
    invoke-virtual {v0, v9, v4}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 109
    .line 110
    .line 111
    move-result-object v9
    :try_end_2
    .catch Ljava/lang/ClassNotFoundException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/NoSuchMethodException; {:try_start_2 .. :try_end_2} :catch_4

    .line 112
    :try_start_3
    const-string v10, "android.net.ssl.SSLSockets"

    .line 113
    .line 114
    invoke-static {v10}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 115
    .line 116
    .line 117
    move-result-object v10

    .line 118
    const-string v11, "isSupportedSocket"

    .line 119
    .line 120
    new-array v12, v2, [Ljava/lang/Class;

    .line 121
    .line 122
    aput-object v0, v12, v5

    .line 123
    .line 124
    invoke-virtual {v10, v11, v12}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 125
    .line 126
    .line 127
    move-result-object v11
    :try_end_3
    .catch Ljava/lang/ClassNotFoundException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/NoSuchMethodException; {:try_start_3 .. :try_end_3} :catch_2

    .line 128
    const/4 v12, 0x2

    .line 129
    :try_start_4
    new-array v12, v12, [Ljava/lang/Class;

    .line 130
    .line 131
    aput-object v0, v12, v5

    .line 132
    .line 133
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 134
    .line 135
    aput-object v0, v12, v2

    .line 136
    .line 137
    invoke-virtual {v10, v6, v12}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 138
    .line 139
    .line 140
    move-result-object v0
    :try_end_4
    .catch Ljava/lang/ClassNotFoundException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_4 .. :try_end_4} :catch_0

    .line 141
    goto/16 :goto_5

    .line 142
    .line 143
    :catch_0
    move-exception v0

    .line 144
    move-object v13, v0

    .line 145
    move-object v0, v8

    .line 146
    move-object v6, v9

    .line 147
    move-object v14, v11

    .line 148
    goto :goto_1

    .line 149
    :catch_1
    move-exception v0

    .line 150
    move-object v13, v0

    .line 151
    move-object v0, v8

    .line 152
    move-object v6, v9

    .line 153
    move-object v14, v11

    .line 154
    goto/16 :goto_3

    .line 155
    .line 156
    :catch_2
    move-exception v0

    .line 157
    move-object v13, v0

    .line 158
    move-object v14, v4

    .line 159
    move-object v0, v8

    .line 160
    move-object v6, v9

    .line 161
    goto :goto_1

    .line 162
    :catch_3
    move-exception v0

    .line 163
    move-object v13, v0

    .line 164
    move-object v14, v4

    .line 165
    move-object v0, v8

    .line 166
    move-object v6, v9

    .line 167
    goto :goto_3

    .line 168
    :catch_4
    move-exception v0

    .line 169
    move-object v13, v0

    .line 170
    move-object v6, v4

    .line 171
    move-object v14, v6

    .line 172
    move-object v0, v8

    .line 173
    goto :goto_1

    .line 174
    :catch_5
    move-exception v0

    .line 175
    move-object v13, v0

    .line 176
    move-object v6, v4

    .line 177
    move-object v14, v6

    .line 178
    move-object v0, v8

    .line 179
    goto :goto_3

    .line 180
    :catch_6
    move-exception v0

    .line 181
    move-object v13, v0

    .line 182
    move-object v0, v4

    .line 183
    move-object v6, v0

    .line 184
    goto :goto_0

    .line 185
    :catch_7
    move-exception v0

    .line 186
    move-object v13, v0

    .line 187
    move-object v0, v4

    .line 188
    move-object v6, v0

    .line 189
    goto :goto_2

    .line 190
    :catch_8
    move-exception v0

    .line 191
    move-object v13, v0

    .line 192
    move-object v0, v4

    .line 193
    move-object v3, v0

    .line 194
    move-object v6, v3

    .line 195
    :goto_0
    move-object v14, v6

    .line 196
    :goto_1
    sget-object v8, Lacqa;->a:Ljava/util/logging/Logger;

    .line 197
    .line 198
    sget-object v9, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 199
    .line 200
    const-string v11, "<clinit>"

    .line 201
    .line 202
    const-string v12, "Failed to find Android 10.0+ APIs"

    .line 203
    .line 204
    const-string v10, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 205
    .line 206
    invoke-virtual/range {v8 .. v13}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 207
    .line 208
    .line 209
    goto :goto_4

    .line 210
    :catch_9
    move-exception v0

    .line 211
    move-object v13, v0

    .line 212
    move-object v0, v4

    .line 213
    move-object v3, v0

    .line 214
    move-object v6, v3

    .line 215
    :goto_2
    move-object v14, v6

    .line 216
    :goto_3
    sget-object v8, Lacqa;->a:Ljava/util/logging/Logger;

    .line 217
    .line 218
    sget-object v9, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 219
    .line 220
    const-string v11, "<clinit>"

    .line 221
    .line 222
    const-string v12, "Failed to find Android 10.0+ APIs"

    .line 223
    .line 224
    const-string v10, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 225
    .line 226
    invoke-virtual/range {v8 .. v13}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 227
    .line 228
    .line 229
    :goto_4
    move-object v8, v0

    .line 230
    move-object v0, v4

    .line 231
    move-object v9, v6

    .line 232
    move-object v11, v14

    .line 233
    :goto_5
    sput-object v3, Lacpz;->f:Ljava/lang/reflect/Method;

    .line 234
    .line 235
    sput-object v8, Lacpz;->g:Ljava/lang/reflect/Method;

    .line 236
    .line 237
    sput-object v9, Lacpz;->h:Ljava/lang/reflect/Method;

    .line 238
    .line 239
    sput-object v11, Lacpz;->d:Ljava/lang/reflect/Method;

    .line 240
    .line 241
    sput-object v0, Lacpz;->e:Ljava/lang/reflect/Method;

    .line 242
    .line 243
    :try_start_5
    const-string v0, "setServerNames"

    .line 244
    .line 245
    new-array v3, v2, [Ljava/lang/Class;

    .line 246
    .line 247
    const-class v6, Ljava/util/List;

    .line 248
    .line 249
    aput-object v6, v3, v5

    .line 250
    .line 251
    invoke-virtual {v1, v0, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 252
    .line 253
    .line 254
    move-result-object v1
    :try_end_5
    .catch Ljava/lang/ClassNotFoundException; {:try_start_5 .. :try_end_5} :catch_d
    .catch Ljava/lang/NoSuchMethodException; {:try_start_5 .. :try_end_5} :catch_c

    .line 255
    :try_start_6
    const-string v0, "javax.net.ssl.SNIHostName"

    .line 256
    .line 257
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    new-array v2, v2, [Ljava/lang/Class;

    .line 262
    .line 263
    aput-object v7, v2, v5

    .line 264
    .line 265
    invoke-virtual {v0, v2}, Ljava/lang/Class;->getConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 266
    .line 267
    .line 268
    move-result-object v4
    :try_end_6
    .catch Ljava/lang/ClassNotFoundException; {:try_start_6 .. :try_end_6} :catch_b
    .catch Ljava/lang/NoSuchMethodException; {:try_start_6 .. :try_end_6} :catch_a

    .line 269
    goto :goto_8

    .line 270
    :catch_a
    move-exception v0

    .line 271
    goto :goto_6

    .line 272
    :catch_b
    move-exception v0

    .line 273
    goto :goto_7

    .line 274
    :catch_c
    move-exception v0

    .line 275
    move-object v1, v4

    .line 276
    :goto_6
    move-object v10, v0

    .line 277
    sget-object v5, Lacqa;->a:Ljava/util/logging/Logger;

    .line 278
    .line 279
    sget-object v6, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 280
    .line 281
    const-string v8, "<clinit>"

    .line 282
    .line 283
    const-string v9, "Failed to find Android 7.0+ APIs"

    .line 284
    .line 285
    const-string v7, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 286
    .line 287
    invoke-virtual/range {v5 .. v10}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 288
    .line 289
    .line 290
    goto :goto_8

    .line 291
    :catch_d
    move-exception v0

    .line 292
    move-object v1, v4

    .line 293
    :goto_7
    move-object v10, v0

    .line 294
    sget-object v5, Lacqa;->a:Ljava/util/logging/Logger;

    .line 295
    .line 296
    sget-object v6, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 297
    .line 298
    const-string v8, "<clinit>"

    .line 299
    .line 300
    const-string v9, "Failed to find Android 7.0+ APIs"

    .line 301
    .line 302
    const-string v7, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 303
    .line 304
    invoke-virtual/range {v5 .. v10}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 305
    .line 306
    .line 307
    :goto_8
    sput-object v1, Lacpz;->i:Ljava/lang/reflect/Method;

    .line 308
    .line 309
    sput-object v4, Lacpz;->j:Ljava/lang/reflect/Constructor;

    .line 310
    .line 311
    return-void
.end method


# virtual methods
.method public final a(Ljavax/net/ssl/SSLSocket;)Ljava/lang/String;
    .locals 10

    .line 1
    sget-object v0, Lacpz;->h:Ljava/lang/reflect/Method;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    :try_start_0
    invoke-virtual {v0, p1, v1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/String;
    :try_end_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    move-object v1, v0

    .line 13
    return-object v1

    .line 14
    :catch_0
    move-exception v0

    .line 15
    invoke-virtual {v0}, Ljava/lang/reflect/InvocationTargetException;->getTargetException()Ljava/lang/Throwable;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    instance-of v2, v2, Ljava/lang/UnsupportedOperationException;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    sget-object v0, Lacqa;->a:Ljava/util/logging/Logger;

    .line 24
    .line 25
    sget-object v2, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 26
    .line 27
    const-string v3, "getSelectedProtocol"

    .line 28
    .line 29
    const-string v4, "Socket unsupported for getApplicationProtocol, will try old methods"

    .line 30
    .line 31
    const-string v5, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 32
    .line 33
    invoke-virtual {v0, v2, v5, v3, v4}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 38
    .line 39
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :catch_1
    move-exception v0

    .line 44
    move-object p0, v0

    .line 45
    new-instance p1, Ljava/lang/RuntimeException;

    .line 46
    .line 47
    invoke-direct {p1, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    throw p1

    .line 51
    :cond_1
    :goto_0
    iget-object v0, p0, Lacpz;->c:Lacqt;

    .line 52
    .line 53
    invoke-virtual {v0}, Lacqt;->c()I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    const/4 v2, 0x1

    .line 58
    const/4 v3, 0x0

    .line 59
    if-ne v0, v2, :cond_2

    .line 60
    .line 61
    :try_start_1
    sget-object v0, Lacpz;->m:Lzzx;

    .line 62
    .line 63
    new-array v2, v3, [Ljava/lang/Object;

    .line 64
    .line 65
    invoke-virtual {v0, p1, v2}, Lzzx;->b(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, [B

    .line 70
    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    new-instance v2, Ljava/lang/String;

    .line 74
    .line 75
    sget-object v4, Lacqw;->b:Ljava/nio/charset/Charset;

    .line 76
    .line 77
    invoke-direct {v2, v0, v4}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_2

    .line 78
    .line 79
    .line 80
    move-object v1, v2

    .line 81
    goto :goto_1

    .line 82
    :catch_2
    move-exception v0

    .line 83
    move-object v9, v0

    .line 84
    sget-object v4, Lacqa;->a:Ljava/util/logging/Logger;

    .line 85
    .line 86
    sget-object v5, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 87
    .line 88
    const-string v7, "getSelectedProtocol"

    .line 89
    .line 90
    const-string v8, "Failed calling getAlpnSelectedProtocol()"

    .line 91
    .line 92
    const-string v6, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 93
    .line 94
    invoke-virtual/range {v4 .. v9}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 95
    .line 96
    .line 97
    :cond_2
    iget-object p0, p0, Lacpz;->c:Lacqt;

    .line 98
    .line 99
    invoke-virtual {p0}, Lacqt;->c()I

    .line 100
    .line 101
    .line 102
    move-result p0

    .line 103
    const/4 v0, 0x3

    .line 104
    if-eq p0, v0, :cond_3

    .line 105
    .line 106
    :try_start_2
    sget-object p0, Lacpz;->o:Lzzx;

    .line 107
    .line 108
    new-array v0, v3, [Ljava/lang/Object;

    .line 109
    .line 110
    invoke-virtual {p0, p1, v0}, Lzzx;->b(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, [B

    .line 115
    .line 116
    if-eqz p0, :cond_3

    .line 117
    .line 118
    new-instance p1, Ljava/lang/String;

    .line 119
    .line 120
    sget-object v0, Lacqw;->b:Ljava/nio/charset/Charset;

    .line 121
    .line 122
    invoke-direct {p1, p0, v0}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_3

    .line 123
    .line 124
    .line 125
    move-object v1, p1

    .line 126
    goto :goto_1

    .line 127
    :catch_3
    move-exception v0

    .line 128
    move-object p0, v0

    .line 129
    move-object v7, p0

    .line 130
    sget-object v2, Lacqa;->a:Ljava/util/logging/Logger;

    .line 131
    .line 132
    sget-object v3, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 133
    .line 134
    const-string v5, "getSelectedProtocol"

    .line 135
    .line 136
    const-string v6, "Failed calling getNpnSelectedProtocol()"

    .line 137
    .line 138
    const-string v4, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 139
    .line 140
    invoke-virtual/range {v2 .. v7}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 141
    .line 142
    .line 143
    :cond_3
    :goto_1
    return-object v1
.end method

.method public final b(Ljavax/net/ssl/SSLSocket;Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lacqa;->a(Ljavax/net/ssl/SSLSocket;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-super {p0, p1, p2, p3}, Lacqa;->b(Ljavax/net/ssl/SSLSocket;Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :cond_0
    return-object v0
.end method

.method protected final c(Ljavax/net/ssl/SSLSocket;Ljava/lang/String;Ljava/util/List;)V
    .locals 17

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    new-instance v2, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-interface/range {p3 .. p3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    if-eqz v4, :cond_0

    .line 19
    .line 20
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    check-cast v4, Lacqu;

    .line 25
    .line 26
    iget-object v4, v4, Lacqu;->e:Ljava/lang/String;

    .line 27
    .line 28
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 v3, 0x0

    .line 33
    new-array v4, v3, [Ljava/lang/String;

    .line 34
    .line 35
    invoke-interface {v2, v4}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, [Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v1}, Ljavax/net/ssl/SSLSocket;->getSSLParameters()Ljavax/net/ssl/SSLParameters;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    const/4 v5, 0x0

    .line 46
    const/4 v6, 0x1

    .line 47
    if-eqz v0, :cond_e

    .line 48
    .line 49
    :try_start_0
    const-string v7, "_"

    .line 50
    .line 51
    invoke-virtual {v0, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 52
    .line 53
    .line 54
    move-result v7
    :try_end_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_2

    .line 55
    if-nez v7, :cond_e

    .line 56
    .line 57
    :try_start_1
    invoke-static {v0}, Lacjc;->f(Ljava/lang/String;)Ljava/net/URI;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-virtual {v7}, Ljava/net/URI;->getAuthority()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    const/16 v8, 0x40

    .line 66
    .line 67
    invoke-virtual {v7, v8}, Ljava/lang/String;->indexOf(I)I

    .line 68
    .line 69
    .line 70
    move-result v7

    .line 71
    const/4 v8, -0x1

    .line 72
    if-ne v7, v8, :cond_1

    .line 73
    .line 74
    move v7, v6

    .line 75
    goto :goto_1

    .line 76
    :cond_1
    move v7, v3

    .line 77
    :goto_1
    const-string v9, "Userinfo must not be present on authority: \'%s\'"

    .line 78
    .line 79
    invoke-static {v7, v9, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_1 .. :try_end_1} :catch_2

    .line 80
    .line 81
    .line 82
    :try_start_2
    sget-object v7, Lacpz;->d:Ljava/lang/reflect/Method;

    .line 83
    .line 84
    const/4 v9, 0x2

    .line 85
    if-eqz v7, :cond_2

    .line 86
    .line 87
    new-array v10, v6, [Ljava/lang/Object;

    .line 88
    .line 89
    aput-object v1, v10, v3

    .line 90
    .line 91
    invoke-virtual {v7, v5, v10}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    check-cast v7, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    if-eqz v7, :cond_2

    .line 102
    .line 103
    sget-object v7, Lacpz;->e:Ljava/lang/reflect/Method;

    .line 104
    .line 105
    new-array v10, v9, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object v1, v10, v3

    .line 108
    .line 109
    sget-object v11, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 110
    .line 111
    aput-object v11, v10, v6

    .line 112
    .line 113
    invoke-virtual {v7, v5, v10}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_2
    sget-object v7, Lacpz;->k:Lzzx;

    .line 118
    .line 119
    new-array v10, v6, [Ljava/lang/Object;

    .line 120
    .line 121
    sget-object v11, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 122
    .line 123
    aput-object v11, v10, v3

    .line 124
    .line 125
    invoke-virtual {v7, v1, v10}, Lzzx;->d(Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    :goto_2
    sget-object v7, Lacpz;->i:Ljava/lang/reflect/Method;

    .line 129
    .line 130
    if-eqz v7, :cond_d

    .line 131
    .line 132
    sget-object v10, Lacpz;->j:Ljava/lang/reflect/Constructor;

    .line 133
    .line 134
    if-eqz v10, :cond_d

    .line 135
    .line 136
    const-string v11, "["

    .line 137
    .line 138
    invoke-virtual {v0, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 139
    .line 140
    .line 141
    move-result v11

    .line 142
    const/16 v12, 0x3a

    .line 143
    .line 144
    if-nez v11, :cond_4

    .line 145
    .line 146
    invoke-virtual {v0, v12}, Ljava/lang/String;->indexOf(I)I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    if-ltz v9, :cond_3

    .line 151
    .line 152
    add-int/lit8 v11, v9, 0x1

    .line 153
    .line 154
    invoke-virtual {v0, v12, v11}, Ljava/lang/String;->indexOf(II)I

    .line 155
    .line 156
    .line 157
    move-result v12

    .line 158
    if-ne v12, v8, :cond_3

    .line 159
    .line 160
    invoke-virtual {v0, v3, v9}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v9

    .line 164
    invoke-virtual {v0, v11}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v11

    .line 168
    goto/16 :goto_8

    .line 169
    .line 170
    :cond_3
    move-object v9, v0

    .line 171
    move-object v11, v5

    .line 172
    goto/16 :goto_8

    .line 173
    .line 174
    :cond_4
    invoke-virtual {v0, v3}, Ljava/lang/String;->charAt(I)C

    .line 175
    .line 176
    .line 177
    move-result v11

    .line 178
    const/16 v13, 0x5b

    .line 179
    .line 180
    if-ne v11, v13, :cond_5

    .line 181
    .line 182
    move v11, v6

    .line 183
    goto :goto_3

    .line 184
    :cond_5
    move v11, v3

    .line 185
    :goto_3
    const-string v13, "Bracketed host-port string must start with a bracket: %s"

    .line 186
    .line 187
    invoke-static {v11, v13, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v0, v12}, Ljava/lang/String;->indexOf(I)I

    .line 191
    .line 192
    .line 193
    move-result v11

    .line 194
    const/16 v13, 0x5d

    .line 195
    .line 196
    invoke-virtual {v0, v13}, Ljava/lang/String;->indexOf(I)I

    .line 197
    .line 198
    .line 199
    move-result v13

    .line 200
    if-ltz v11, :cond_6

    .line 201
    .line 202
    if-le v13, v11, :cond_6

    .line 203
    .line 204
    move v11, v6

    .line 205
    goto :goto_4

    .line 206
    :cond_6
    move v11, v3

    .line 207
    :goto_4
    const-string v14, "Invalid bracketed host/port: %s"

    .line 208
    .line 209
    invoke-static {v11, v14, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {v0, v6, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v11

    .line 216
    add-int/lit8 v14, v13, 0x1

    .line 217
    .line 218
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 219
    .line 220
    .line 221
    move-result v15

    .line 222
    if-ne v14, v15, :cond_7

    .line 223
    .line 224
    const-string v9, ""

    .line 225
    .line 226
    filled-new-array {v11, v9}, [Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v9

    .line 230
    goto :goto_7

    .line 231
    :cond_7
    invoke-virtual {v0, v14}, Ljava/lang/String;->charAt(I)C

    .line 232
    .line 233
    .line 234
    move-result v14

    .line 235
    if-ne v14, v12, :cond_8

    .line 236
    .line 237
    move v12, v6

    .line 238
    goto :goto_5

    .line 239
    :cond_8
    move v12, v3

    .line 240
    :goto_5
    const-string v14, "Only a colon may follow a close bracket: %s"

    .line 241
    .line 242
    invoke-static {v12, v14, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    add-int/2addr v13, v9

    .line 246
    move v9, v13

    .line 247
    :goto_6
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 248
    .line 249
    .line 250
    move-result v12

    .line 251
    if-ge v9, v12, :cond_9

    .line 252
    .line 253
    invoke-virtual {v0, v9}, Ljava/lang/String;->charAt(I)C

    .line 254
    .line 255
    .line 256
    move-result v12

    .line 257
    invoke-static {v12}, Ljava/lang/Character;->isDigit(C)Z

    .line 258
    .line 259
    .line 260
    move-result v12

    .line 261
    const-string v14, "Port must be numeric: %s"

    .line 262
    .line 263
    invoke-static {v12, v14, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    add-int/lit8 v9, v9, 0x1

    .line 267
    .line 268
    goto :goto_6

    .line 269
    :cond_9
    invoke-virtual {v0, v13}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v9

    .line 273
    filled-new-array {v11, v9}, [Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v9

    .line 277
    :goto_7
    aget-object v11, v9, v3

    .line 278
    .line 279
    aget-object v9, v9, v6

    .line 280
    .line 281
    move-object/from16 v16, v11

    .line 282
    .line 283
    move-object v11, v9

    .line 284
    move-object/from16 v9, v16

    .line 285
    .line 286
    :goto_8
    invoke-static {v11}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 287
    .line 288
    .line 289
    move-result v12

    .line 290
    if-eqz v12, :cond_a

    .line 291
    .line 292
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 293
    .line 294
    .line 295
    move-result-object v8

    .line 296
    goto :goto_b

    .line 297
    :cond_a
    invoke-static {v11}, Lxku;->aI(Ljava/lang/String;)Ljava/lang/Integer;

    .line 298
    .line 299
    .line 300
    move-result-object v8

    .line 301
    if-eqz v8, :cond_b

    .line 302
    .line 303
    move v11, v6

    .line 304
    goto :goto_9

    .line 305
    :cond_b
    move v11, v3

    .line 306
    :goto_9
    const-string v12, "Unparseable port number: %s"

    .line 307
    .line 308
    invoke-static {v11, v12, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 312
    .line 313
    .line 314
    move-result v11

    .line 315
    if-ltz v11, :cond_c

    .line 316
    .line 317
    const v12, 0xffff

    .line 318
    .line 319
    .line 320
    if-gt v11, v12, :cond_c

    .line 321
    .line 322
    move v11, v6

    .line 323
    goto :goto_a

    .line 324
    :cond_c
    move v11, v3

    .line 325
    :goto_a
    const-string v12, "Port number out of range: %s"

    .line 326
    .line 327
    invoke-static {v11, v12, v0}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 328
    .line 329
    .line 330
    :goto_b
    new-instance v11, Lxys;

    .line 331
    .line 332
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 333
    .line 334
    .line 335
    move-result v8

    .line 336
    invoke-direct {v11, v9, v8}, Lxys;-><init>(Ljava/lang/String;I)V

    .line 337
    .line 338
    .line 339
    iget-object v8, v11, Lxys;->a:Ljava/lang/String;

    .line 340
    .line 341
    invoke-static {v8, v5}, Lxyu;->c(Ljava/lang/String;Lxyt;)[B

    .line 342
    .line 343
    .line 344
    move-result-object v8

    .line 345
    if-nez v8, :cond_d

    .line 346
    .line 347
    new-array v8, v6, [Ljava/lang/Object;

    .line 348
    .line 349
    aput-object v0, v8, v3

    .line 350
    .line 351
    invoke-virtual {v10, v8}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    new-array v8, v6, [Ljava/lang/Object;

    .line 360
    .line 361
    aput-object v0, v8, v3

    .line 362
    .line 363
    invoke-virtual {v7, v4, v8}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    goto :goto_c

    .line 367
    :cond_d
    sget-object v7, Lacpz;->l:Lzzx;

    .line 368
    .line 369
    new-array v8, v6, [Ljava/lang/Object;

    .line 370
    .line 371
    aput-object v0, v8, v3

    .line 372
    .line 373
    invoke-virtual {v7, v1, v8}, Lzzx;->d(Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    :catch_0
    :cond_e
    :goto_c
    sget-object v0, Lacpz;->h:Ljava/lang/reflect/Method;
    :try_end_2
    .catch Ljava/lang/IllegalAccessException; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_2 .. :try_end_2} :catch_2

    .line 377
    .line 378
    if-eqz v0, :cond_10

    .line 379
    .line 380
    :try_start_3
    invoke-virtual {v0, v1, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    sget-object v0, Lacpz;->f:Ljava/lang/reflect/Method;

    .line 384
    .line 385
    new-array v7, v6, [Ljava/lang/Object;

    .line 386
    .line 387
    aput-object v2, v7, v3

    .line 388
    .line 389
    invoke-virtual {v0, v4, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_3
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/lang/InstantiationException; {:try_start_3 .. :try_end_3} :catch_2

    .line 390
    .line 391
    .line 392
    move v0, v6

    .line 393
    goto :goto_e

    .line 394
    :catch_1
    move-exception v0

    .line 395
    :try_start_4
    invoke-virtual {v0}, Ljava/lang/reflect/InvocationTargetException;->getTargetException()Ljava/lang/Throwable;

    .line 396
    .line 397
    .line 398
    move-result-object v7

    .line 399
    instance-of v7, v7, Ljava/lang/UnsupportedOperationException;

    .line 400
    .line 401
    if-eqz v7, :cond_f

    .line 402
    .line 403
    sget-object v0, Lacqa;->a:Ljava/util/logging/Logger;

    .line 404
    .line 405
    sget-object v7, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 406
    .line 407
    const-string v8, "io.grpc.okhttp.OkHttpProtocolNegotiator$AndroidNegotiator"

    .line 408
    .line 409
    const-string v9, "configureTlsExtensions"

    .line 410
    .line 411
    const-string v10, "setApplicationProtocol unsupported, will try old methods"

    .line 412
    .line 413
    invoke-virtual {v0, v7, v8, v9, v10}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    goto :goto_d

    .line 417
    :cond_f
    throw v0

    .line 418
    :cond_10
    :goto_d
    move v0, v3

    .line 419
    :goto_e
    invoke-virtual {v1, v4}, Ljavax/net/ssl/SSLSocket;->setSSLParameters(Ljavax/net/ssl/SSLParameters;)V

    .line 420
    .line 421
    .line 422
    if-eqz v0, :cond_11

    .line 423
    .line 424
    sget-object v0, Lacpz;->g:Ljava/lang/reflect/Method;

    .line 425
    .line 426
    if-eqz v0, :cond_11

    .line 427
    .line 428
    invoke-virtual {v1}, Ljavax/net/ssl/SSLSocket;->getSSLParameters()Ljavax/net/ssl/SSLParameters;

    .line 429
    .line 430
    .line 431
    move-result-object v4

    .line 432
    invoke-virtual {v0, v4, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    check-cast v0, [Ljava/lang/String;

    .line 437
    .line 438
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 439
    .line 440
    .line 441
    move-result v0
    :try_end_4
    .catch Ljava/lang/IllegalAccessException; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_4 .. :try_end_4} :catch_2

    .line 442
    if-nez v0, :cond_13

    .line 443
    .line 444
    :cond_11
    invoke-static/range {p3 .. p3}, Lacqt;->e(Ljava/util/List;)[B

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    new-array v2, v6, [Ljava/lang/Object;

    .line 449
    .line 450
    aput-object v0, v2, v3

    .line 451
    .line 452
    move-object/from16 v3, p0

    .line 453
    .line 454
    iget-object v0, v3, Lacpz;->c:Lacqt;

    .line 455
    .line 456
    invoke-virtual {v0}, Lacqt;->c()I

    .line 457
    .line 458
    .line 459
    move-result v3

    .line 460
    if-ne v3, v6, :cond_12

    .line 461
    .line 462
    sget-object v3, Lacpz;->n:Lzzx;

    .line 463
    .line 464
    invoke-virtual {v3, v1, v2}, Lzzx;->b(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    :cond_12
    invoke-virtual {v0}, Lacqt;->c()I

    .line 468
    .line 469
    .line 470
    move-result v0

    .line 471
    const/4 v3, 0x3

    .line 472
    if-eq v0, v3, :cond_14

    .line 473
    .line 474
    sget-object v0, Lacpz;->p:Lzzx;

    .line 475
    .line 476
    invoke-virtual {v0, v1, v2}, Lzzx;->b(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 477
    .line 478
    .line 479
    :cond_13
    return-void

    .line 480
    :cond_14
    new-instance v0, Ljava/lang/RuntimeException;

    .line 481
    .line 482
    const-string v1, "We can not do TLS handshake on this Android version, please install the Google Play Services Dynamic Security Provider to use TLS"

    .line 483
    .line 484
    invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 485
    .line 486
    .line 487
    throw v0

    .line 488
    :catch_2
    move-exception v0

    .line 489
    new-instance v1, Ljava/lang/RuntimeException;

    .line 490
    .line 491
    invoke-direct {v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 492
    .line 493
    .line 494
    throw v1

    .line 495
    :catch_3
    move-exception v0

    .line 496
    new-instance v1, Ljava/lang/RuntimeException;

    .line 497
    .line 498
    invoke-direct {v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 499
    .line 500
    .line 501
    throw v1

    .line 502
    :catch_4
    move-exception v0

    .line 503
    new-instance v1, Ljava/lang/RuntimeException;

    .line 504
    .line 505
    invoke-direct {v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 506
    .line 507
    .line 508
    throw v1
.end method
