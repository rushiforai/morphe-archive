.class public final Lyuv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyve;


# static fields
.field private static final a:Lxin;


# instance fields
.field private final b:Lactd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "xRPC"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lyuv;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Lyuv;->b:Lactd;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lyvd;)Labza;
    .locals 10

    .line 1
    invoke-static {}, Lvmf;->b()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lyvd;->l:Lywi;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    :try_start_0
    iget-object p0, p0, Lyuv;->b:Lactd;

    .line 9
    .line 10
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p1}, Lyvd;->b()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    invoke-virtual {p1}, Lyvd;->a()I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    new-instance v5, Lacfr;

    .line 23
    .line 24
    move-object v6, p0

    .line 25
    check-cast v6, Lorg/chromium/net/CronetEngine;

    .line 26
    .line 27
    invoke-direct {v5, v3, v4, v6}, Lacfr;-><init>(Ljava/lang/String;ILorg/chromium/net/CronetEngine;)V

    .line 28
    .line 29
    .line 30
    new-instance v3, Lorg/chromium/net/CronetEngine$Builder;

    .line 31
    .line 32
    iget-object v4, p1, Lyvd;->b:Landroid/content/Context;

    .line 33
    .line 34
    invoke-direct {v3, v4}, Lorg/chromium/net/CronetEngine$Builder;-><init>(Landroid/content/Context;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v3}, Lorg/chromium/net/CronetEngine$Builder;->getDefaultUserAgent()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v5, v3}, Labzx;->g(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object v3, p1, Lyvd;->e:Ljava/util/concurrent/Executor;

    .line 45
    .line 46
    invoke-virtual {v5, v3}, Labzx;->c(Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    iget-object v3, p1, Lyvd;->d:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    invoke-virtual {v5, v3}, Lacbj;->f(Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    iget-wide v3, p1, Lyvd;->i:J

    .line 55
    .line 56
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 57
    .line 58
    invoke-virtual {v5, v3, v4, v6}, Labzx;->d(JLjava/util/concurrent/TimeUnit;)V

    .line 59
    .line 60
    .line 61
    iget v3, p1, Lyvd;->j:I

    .line 62
    .line 63
    const-string v4, "maxMessageSize must be >= 0"

    .line 64
    .line 65
    not-int v6, v3

    .line 66
    ushr-int/lit8 v6, v6, 0x1f

    .line 67
    .line 68
    invoke-static {v6, v4}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    iput v3, v5, Lacfr;->b:I

    .line 72
    .line 73
    iget-object v3, p1, Lyvd;->g:Ljava/lang/Integer;

    .line 74
    .line 75
    if-eqz v3, :cond_0

    .line 76
    .line 77
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    iput-boolean v2, v5, Lacfr;->e:Z

    .line 82
    .line 83
    iput v3, v5, Lacfr;->f:I

    .line 84
    .line 85
    :cond_0
    iget-object v3, p1, Lyvd;->h:Ljava/lang/Integer;

    .line 86
    .line 87
    if-eqz v3, :cond_1

    .line 88
    .line 89
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    iput-boolean v2, v5, Lacfr;->c:Z

    .line 94
    .line 95
    iput v3, v5, Lacfr;->d:I

    .line 96
    .line 97
    :cond_1
    invoke-virtual {v5}, Labzx;->a()Lacbh;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    new-array v4, v2, [Labzc;

    .line 102
    .line 103
    iget-object v5, p1, Lyvd;->f:Lwsj;

    .line 104
    .line 105
    new-instance v6, Lmpy;

    .line 106
    .line 107
    new-instance v7, Lacsb;

    .line 108
    .line 109
    invoke-direct {v7, v5, v2}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    invoke-direct {v6, v7}, Lmpy;-><init>(Lacsb;)V

    .line 113
    .line 114
    .line 115
    aput-object v6, v4, v1

    .line 116
    .line 117
    invoke-static {v3, v4}, Lzwz;->v(Labza;[Labzc;)Labza;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    const-string v4, "org.chromium.net.impl.JavaCronetEngine"

    .line 130
    .line 131
    invoke-virtual {p0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    if-eqz p0, :cond_2

    .line 136
    .line 137
    invoke-virtual {v0}, Lywi;->a()V

    .line 138
    .line 139
    .line 140
    return-object v3

    .line 141
    :cond_2
    invoke-virtual {v0}, Lywi;->a()V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 142
    .line 143
    .line 144
    return-object v3

    .line 145
    :catchall_0
    move-exception p0

    .line 146
    invoke-virtual {v0}, Lywi;->a()V

    .line 147
    .line 148
    .line 149
    throw p0

    .line 150
    :catch_0
    move-exception p0

    .line 151
    goto :goto_0

    .line 152
    :catch_1
    move-exception p0

    .line 153
    :goto_0
    sget-object v3, Lyuv;->a:Lxin;

    .line 154
    .line 155
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    check-cast v3, Lxij;

    .line 160
    .line 161
    invoke-interface {v3, p0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lxij;

    .line 166
    .line 167
    const/16 v3, 0x39

    .line 168
    .line 169
    const-string v4, "CronetWithOkHttpFallbackTransport.java"

    .line 170
    .line 171
    const-string v5, "com/google/frameworks/client/data/android/CronetWithOkHttpFallbackTransport"

    .line 172
    .line 173
    const-string v6, "getTransportChannel"

    .line 174
    .line 175
    invoke-interface {p0, v5, v6, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    check-cast p0, Lxij;

    .line 180
    .line 181
    const-string v3, "Failed to load Cronet, falling back on OkHttp implementation"

    .line 182
    .line 183
    invoke-interface {p0, v3}, Lxij;->t(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v0}, Lywi;->a()V

    .line 187
    .line 188
    .line 189
    invoke-virtual {p1}, Lyvd;->b()Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    invoke-virtual {p1}, Lyvd;->a()I

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    new-instance v3, Lacpn;

    .line 198
    .line 199
    invoke-direct {v3, p0, v0}, Lacpn;-><init>(Ljava/lang/String;I)V

    .line 200
    .line 201
    .line 202
    iget-object p0, p1, Lyvd;->e:Ljava/util/concurrent/Executor;

    .line 203
    .line 204
    invoke-virtual {v3, p0}, Labzx;->c(Ljava/util/concurrent/Executor;)V

    .line 205
    .line 206
    .line 207
    iget-object p0, p1, Lyvd;->d:Ljava/util/concurrent/Executor;

    .line 208
    .line 209
    if-nez p0, :cond_3

    .line 210
    .line 211
    sget-object v0, Lacpn;->d:Lacls;

    .line 212
    .line 213
    iput-object v0, v3, Lacpn;->f:Lacls;

    .line 214
    .line 215
    goto :goto_1

    .line 216
    :cond_3
    new-instance v0, Lacoa;

    .line 217
    .line 218
    invoke-direct {v0, p0, v2}, Lacoa;-><init>(Ljava/lang/Object;I)V

    .line 219
    .line 220
    .line 221
    iput-object v0, v3, Lacpn;->f:Lacls;

    .line 222
    .line 223
    :goto_1
    invoke-virtual {v3, p0}, Lacbj;->f(Ljava/util/concurrent/Executor;)V

    .line 224
    .line 225
    .line 226
    iget-wide v4, p1, Lyvd;->i:J

    .line 227
    .line 228
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 229
    .line 230
    invoke-virtual {v3, v4, v5, p0}, Labzx;->d(JLjava/util/concurrent/TimeUnit;)V

    .line 231
    .line 232
    .line 233
    iget-wide v4, p1, Lyvd;->k:J

    .line 234
    .line 235
    const-wide/16 v6, 0x0

    .line 236
    .line 237
    cmp-long p0, v4, v6

    .line 238
    .line 239
    if-lez p0, :cond_4

    .line 240
    .line 241
    move p0, v2

    .line 242
    goto :goto_2

    .line 243
    :cond_4
    move p0, v1

    .line 244
    :goto_2
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 245
    .line 246
    const-string v6, "keepalive time must be positive"

    .line 247
    .line 248
    invoke-static {p0, v6}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v0, v4, v5}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 252
    .line 253
    .line 254
    move-result-wide v6

    .line 255
    iput-wide v6, v3, Lacpn;->i:J

    .line 256
    .line 257
    sget-wide v8, Lacjx;->a:J

    .line 258
    .line 259
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->max(JJ)J

    .line 260
    .line 261
    .line 262
    move-result-wide v6

    .line 263
    iput-wide v6, v3, Lacpn;->i:J

    .line 264
    .line 265
    sget-wide v8, Lacpn;->c:J

    .line 266
    .line 267
    cmp-long v0, v6, v8

    .line 268
    .line 269
    if-ltz v0, :cond_5

    .line 270
    .line 271
    const-wide v6, 0x7fffffffffffffffL

    .line 272
    .line 273
    .line 274
    .line 275
    .line 276
    iput-wide v6, v3, Lacpn;->i:J

    .line 277
    .line 278
    :cond_5
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 279
    .line 280
    const-string v6, "keepalive timeout must be positive"

    .line 281
    .line 282
    invoke-static {p0, v6}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v0, v4, v5}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 286
    .line 287
    .line 288
    move-result-wide v4

    .line 289
    iput-wide v4, v3, Lacpn;->j:J

    .line 290
    .line 291
    sget-wide v6, Lacjx;->b:J

    .line 292
    .line 293
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->max(JJ)J

    .line 294
    .line 295
    .line 296
    move-result-wide v4

    .line 297
    iput-wide v4, v3, Lacpn;->j:J

    .line 298
    .line 299
    invoke-virtual {v3}, Labzx;->a()Lacbh;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    new-array v0, v2, [Labzc;

    .line 304
    .line 305
    iget-object p1, p1, Lyvd;->f:Lwsj;

    .line 306
    .line 307
    new-instance v3, Lacsb;

    .line 308
    .line 309
    invoke-direct {v3, p1, v2}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 310
    .line 311
    .line 312
    aput-object v3, v0, v1

    .line 313
    .line 314
    invoke-static {p0, v0}, Lzwz;->v(Labza;[Labzc;)Labza;

    .line 315
    .line 316
    .line 317
    move-result-object v3

    .line 318
    return-object v3
.end method
