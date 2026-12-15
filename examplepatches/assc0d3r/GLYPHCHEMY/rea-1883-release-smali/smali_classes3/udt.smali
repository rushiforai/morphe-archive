.class public final Ludt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:Ludz;

.field private c:Z

.field private final d:Luee;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/mdi/privatearatea/ForwardingSessionResponseObserver"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ludt;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Luee;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ludt;->d:Luee;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ludt;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ludt;->d:Luee;

    .line 6
    .line 7
    invoke-virtual {p0}, Luee;->a()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ludt;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ludt;->d:Luee;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Luee;->b(Ljava/lang/Throwable;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final synthetic c(Ljava/lang/Object;)V
    .locals 10

    .line 1
    check-cast p1, Lkvp;

    .line 2
    .line 3
    iget v0, p1, Lkvp;->b:I

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    if-ne v0, v2, :cond_7

    .line 8
    .line 9
    iget-object v0, p0, Ludt;->a:Ludz;

    .line 10
    .line 11
    if-eqz v0, :cond_6

    .line 12
    .line 13
    iget-object p1, p1, Lkvp;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Lkvs;

    .line 16
    .line 17
    iget-boolean v3, p1, Lkvs;->b:Z

    .line 18
    .line 19
    if-eqz v3, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Ludt;->d:Luee;

    .line 22
    .line 23
    invoke-virtual {p0}, Luee;->d()Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_c

    .line 28
    .line 29
    iget-object p1, p0, Luee;->a:Luel;

    .line 30
    .line 31
    iget-object v1, p1, Luel;->c:Ljava/lang/Object;

    .line 32
    .line 33
    monitor-enter v1

    .line 34
    :try_start_0
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p1, Luel;->f:Lwrk;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    monitor-exit v1

    .line 41
    iget-object p0, p0, Luee;->a:Luel;

    .line 42
    .line 43
    :goto_0
    iget-object p1, p0, Luel;->j:Ladjd;

    .line 44
    .line 45
    invoke-virtual {p1}, Ladjd;->c()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    move-object v1, v0

    .line 50
    check-cast v1, Lueb;

    .line 51
    .line 52
    sget-object v1, Lueb;->c:Lueb;

    .line 53
    .line 54
    invoke-virtual {p1, v0, v1}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_0

    .line 59
    .line 60
    sget-object p1, Luel;->a:Lxhg;

    .line 61
    .line 62
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-string v0, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl$SessionResponseObserver"

    .line 67
    .line 68
    const-string v1, "onSessionReady"

    .line 69
    .line 70
    const/16 v2, 0x106

    .line 71
    .line 72
    const-string v3, "PrivateArateaClientImpl.kt"

    .line 73
    .line 74
    invoke-interface {p1, v0, v1, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Lxhd;

    .line 79
    .line 80
    const-string v0, "PrivateArateaClient session is ready."

    .line 81
    .line 82
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    iget-object p0, p0, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 86
    .line 87
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Ladby;

    .line 92
    .line 93
    if-eqz p0, :cond_c

    .line 94
    .line 95
    sget-object p1, Lactx;->a:Lactx;

    .line 96
    .line 97
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :cond_0
    goto :goto_0

    .line 102
    :catchall_0
    move-exception v0

    .line 103
    move-object p0, v0

    .line 104
    monitor-exit v1

    .line 105
    throw p0

    .line 106
    :cond_1
    iput-boolean v2, p0, Ludt;->c:Z

    .line 107
    .line 108
    iget-object v0, p0, Ludt;->d:Luee;

    .line 109
    .line 110
    const-string v3, "response"

    .line 111
    .line 112
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0}, Luee;->d()Z

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    const/4 v4, 0x0

    .line 120
    if-eqz v3, :cond_5

    .line 121
    .line 122
    iget p1, p1, Lkvs;->c:I

    .line 123
    .line 124
    invoke-static {p1}, La;->aw(I)I

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    if-nez p1, :cond_2

    .line 129
    .line 130
    move p1, v2

    .line 131
    :cond_2
    add-int/lit8 p1, p1, -0x2

    .line 132
    .line 133
    if-eq p1, v2, :cond_4

    .line 134
    .line 135
    if-eq p1, v1, :cond_4

    .line 136
    .line 137
    const/4 v1, 0x3

    .line 138
    if-eq p1, v1, :cond_3

    .line 139
    .line 140
    sget-object p1, Lacdg;->d:Lacdg;

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_3
    sget-object p1, Lacdg;->k:Lacdg;

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_4
    sget-object p1, Lacdg;->f:Lacdg;

    .line 147
    .line 148
    :goto_1
    iget-object v0, v0, Luee;->a:Luel;

    .line 149
    .line 150
    new-instance v1, Lacdh;

    .line 151
    .line 152
    invoke-direct {v1, p1, v4}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v0, v1}, Luel;->e(Ljava/lang/Exception;)V

    .line 156
    .line 157
    .line 158
    :cond_5
    iget-object p0, p0, Ludt;->a:Ludz;

    .line 159
    .line 160
    sget-object p1, Lacdg;->c:Lacdg;

    .line 161
    .line 162
    const-string v0, "Session initialization failed"

    .line 163
    .line 164
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    new-instance v0, Lacdh;

    .line 169
    .line 170
    invoke-direct {v0, p1, v4}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0, v0}, Ludz;->b(Ljava/lang/Throwable;)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 178
    .line 179
    const-string p1, "wrappedOakSessionRequestObserver is not set. You must call `setWrappedOakSessionRequestObserver()` before using this observer."

    .line 180
    .line 181
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    throw p0

    .line 185
    :cond_7
    if-ne v0, v1, :cond_c

    .line 186
    .line 187
    iget-object v0, p1, Lkvp;->c:Ljava/lang/Object;

    .line 188
    .line 189
    check-cast v0, Lkvn;

    .line 190
    .line 191
    iget v3, v0, Lkvn;->b:I

    .line 192
    .line 193
    if-ne v3, v2, :cond_8

    .line 194
    .line 195
    iget-object v0, v0, Lkvn;->c:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v0, Laawg;

    .line 198
    .line 199
    goto :goto_2

    .line 200
    :cond_8
    sget-object v0, Laawg;->d:Laawg;

    .line 201
    .line 202
    :goto_2
    const-string v8, "ForwardingSessionResponseObserver.java"

    .line 203
    .line 204
    invoke-virtual {v0}, Laawg;->y()Z

    .line 205
    .line 206
    .line 207
    move-result v0

    .line 208
    if-nez v0, :cond_b

    .line 209
    .line 210
    :try_start_1
    iget v0, p1, Lkvp;->b:I

    .line 211
    .line 212
    if-ne v0, v1, :cond_9

    .line 213
    .line 214
    iget-object p1, p1, Lkvp;->c:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast p1, Lkvn;

    .line 217
    .line 218
    goto :goto_3

    .line 219
    :cond_9
    sget-object p1, Lkvn;->a:Lkvn;

    .line 220
    .line 221
    :goto_3
    iget v0, p1, Lkvn;->b:I

    .line 222
    .line 223
    if-ne v0, v2, :cond_a

    .line 224
    .line 225
    iget-object p1, p1, Lkvn;->c:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p1, Laawg;

    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_a
    sget-object p1, Laawg;->d:Laawg;

    .line 231
    .line 232
    :goto_4
    invoke-static {}, Laawt;->a()Laawt;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    sget-object v1, Labhg;->a:Labhg;

    .line 237
    .line 238
    invoke-static {v1, p1, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    check-cast p1, Labhg;

    .line 243
    .line 244
    iget-object v0, p0, Ludt;->d:Luee;

    .line 245
    .line 246
    invoke-virtual {v0, p1}, Luee;->c(Ljava/lang/Object;)V
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 247
    .line 248
    .line 249
    goto :goto_5

    .line 250
    :catch_0
    move-exception v0

    .line 251
    move-object p1, v0

    .line 252
    move-object v9, p1

    .line 253
    sget-object p1, Ludt;->b:Lxhg;

    .line 254
    .line 255
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object v3

    .line 259
    const-string v4, "Failed to parse PrivateArateaResponse."

    .line 260
    .line 261
    const-string v5, "com/google/android/libraries/mdi/privatearatea/ForwardingSessionResponseObserver"

    .line 262
    .line 263
    const-string v6, "onNext"

    .line 264
    .line 265
    const/16 v7, 0x48

    .line 266
    .line 267
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 268
    .line 269
    .line 270
    iget-object p0, p0, Ludt;->d:Luee;

    .line 271
    .line 272
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 273
    .line 274
    const-string v0, "Failed to parse PrivateArateaResponse."

    .line 275
    .line 276
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0, p1}, Luee;->b(Ljava/lang/Throwable;)V

    .line 280
    .line 281
    .line 282
    goto :goto_5

    .line 283
    :cond_b
    sget-object p0, Ludt;->b:Lxhg;

    .line 284
    .line 285
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    check-cast p0, Lxhd;

    .line 290
    .line 291
    const-string p1, "com/google/android/libraries/mdi/privatearatea/ForwardingSessionResponseObserver"

    .line 292
    .line 293
    const-string v0, "onNext"

    .line 294
    .line 295
    const/16 v1, 0x3e

    .line 296
    .line 297
    invoke-interface {p0, p1, v0, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 298
    .line 299
    .line 300
    move-result-object p0

    .line 301
    check-cast p0, Lxhd;

    .line 302
    .line 303
    const-string p1, "Ignoring InferenceResponse with empty payload."

    .line 304
    .line 305
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    :cond_c
    :goto_5
    return-void
.end method
