.class public final synthetic Liwh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhpn;Lovu;Lyxf;Ljava/lang/String;Lpgo;Lpgo;Lote;I)V
    .locals 0

    .line 23
    iput p8, p0, Liwh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liwh;->g:Ljava/lang/Object;

    iput-object p2, p0, Liwh;->d:Ljava/lang/Object;

    iput-object p3, p0, Liwh;->c:Ljava/lang/Object;

    iput-object p4, p0, Liwh;->f:Ljava/lang/Object;

    iput-object p5, p0, Liwh;->a:Ljava/lang/Object;

    iput-object p6, p0, Liwh;->b:Ljava/lang/Object;

    iput-object p7, p0, Liwh;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/StringBuffer;Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicBoolean;Lj$/time/Duration;I)V
    .locals 0

    .line 22
    iput p8, p0, Liwh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liwh;->a:Ljava/lang/Object;

    iput-object p2, p0, Liwh;->b:Ljava/lang/Object;

    iput-object p3, p0, Liwh;->c:Ljava/lang/Object;

    iput-object p4, p0, Liwh;->d:Ljava/lang/Object;

    iput-object p5, p0, Liwh;->e:Ljava/lang/Object;

    iput-object p6, p0, Liwh;->f:Ljava/lang/Object;

    iput-object p7, p0, Liwh;->g:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lrye;Lryh;Ljava/lang/String;[B[BLycf;I)V
    .locals 0

    .line 1
    iput p7, p0, Liwh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liwh;->g:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Liwh;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Liwh;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Liwh;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Liwh;->f:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-object p1, p0, Liwh;->d:Ljava/lang/Object;

    .line 18
    .line 19
    iput-object p6, p0, Liwh;->a:Ljava/lang/Object;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 11

    .line 1
    iget v0, p0, Liwh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    check-cast p1, Ljava/lang/Void;

    .line 10
    .line 11
    iget-object p1, p0, Liwh;->a:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v0, p0, Liwh;->f:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v1, p0, Liwh;->c:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v2, p0, Liwh;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v3, p0, Liwh;->e:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object v4, p0, Liwh;->g:Ljava/lang/Object;

    .line 22
    .line 23
    monitor-enter v4

    .line 24
    :try_start_0
    move-object p0, v4

    .line 25
    check-cast p0, Lrye;

    .line 26
    .line 27
    iget-object p0, p0, Lrye;->e:Lycb;

    .line 28
    .line 29
    if-nez p0, :cond_0

    .line 30
    .line 31
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 32
    .line 33
    const-string p1, "storageAdapterFuture is null"

    .line 34
    .line 35
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    monitor-exit v4

    .line 43
    return-object p0

    .line 44
    :cond_0
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    new-instance v5, Lrxz;

    .line 49
    .line 50
    move-object v6, v4

    .line 51
    check-cast v6, Lrye;

    .line 52
    .line 53
    move-object v7, v3

    .line 54
    check-cast v7, Lryh;

    .line 55
    .line 56
    move-object v8, v2

    .line 57
    check-cast v8, Ljava/lang/String;

    .line 58
    .line 59
    move-object v9, v1

    .line 60
    check-cast v9, [B

    .line 61
    .line 62
    move-object v10, v0

    .line 63
    check-cast v10, [B

    .line 64
    .line 65
    invoke-direct/range {v5 .. v10}, Lrxz;-><init>(Lrye;Lryh;Ljava/lang/String;[B[B)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0, v5, p1}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    monitor-exit v4

    .line 73
    return-object p0

    .line 74
    :goto_0
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 75
    throw p0

    .line 76
    :catchall_0
    move-exception v0

    .line 77
    move-object p0, v0

    .line 78
    goto :goto_0

    .line 79
    :cond_1
    check-cast p1, Lrco;

    .line 80
    .line 81
    sget-object v0, Lhxj;->i:Lhxj;

    .line 82
    .line 83
    iget-object v3, p0, Liwh;->d:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object v4, p0, Liwh;->c:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object v5, p0, Liwh;->f:Ljava/lang/Object;

    .line 88
    .line 89
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 90
    .line 91
    .line 92
    move-result v5

    .line 93
    xor-int/2addr v5, v2

    .line 94
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    iget-object v6, p0, Liwh;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v6, Lpgo;

    .line 101
    .line 102
    invoke-virtual {v6}, Lpgo;->p()Z

    .line 103
    .line 104
    .line 105
    move-result v7

    .line 106
    iget-object v8, p0, Liwh;->b:Ljava/lang/Object;

    .line 107
    .line 108
    if-eqz v7, :cond_2

    .line 109
    .line 110
    move-object v7, v8

    .line 111
    check-cast v7, Lpgo;

    .line 112
    .line 113
    invoke-virtual {v7}, Lpgo;->e()I

    .line 114
    .line 115
    .line 116
    move-result v7

    .line 117
    invoke-virtual {v6}, Lpgo;->e()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-eq v7, v6, :cond_2

    .line 122
    .line 123
    move v6, v2

    .line 124
    goto :goto_1

    .line 125
    :cond_2
    move v6, v1

    .line 126
    :goto_1
    iget-object v7, p0, Liwh;->g:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object p0, p0, Liwh;->e:Ljava/lang/Object;

    .line 129
    .line 130
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    const/4 v9, 0x6

    .line 135
    new-array v9, v9, [Ljava/lang/Object;

    .line 136
    .line 137
    const/4 v10, 0x4

    .line 138
    aput-object v6, v9, v10

    .line 139
    .line 140
    check-cast v8, Lpgo;

    .line 141
    .line 142
    iget-object v6, v8, Lpgo;->b:Ljava/lang/CharSequence;

    .line 143
    .line 144
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v6

    .line 148
    aput-object p1, v9, v1

    .line 149
    .line 150
    aput-object v3, v9, v2

    .line 151
    .line 152
    const/4 v1, 0x2

    .line 153
    aput-object v4, v9, v1

    .line 154
    .line 155
    const/4 v1, 0x3

    .line 156
    aput-object v5, v9, v1

    .line 157
    .line 158
    const/4 v1, 0x5

    .line 159
    aput-object v6, v9, v1

    .line 160
    .line 161
    check-cast v7, Lhpn;

    .line 162
    .line 163
    iget-object v1, v7, Lhpn;->e:Lqhw;

    .line 164
    .line 165
    invoke-interface {v1, v0, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    check-cast v3, Lovu;

    .line 169
    .line 170
    invoke-virtual {v7, p1, v3, p0}, Lhpn;->B(Lrco;Lovu;Lote;)Lycb;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    goto :goto_2

    .line 175
    :cond_3
    check-cast p1, Ljava/lang/Throwable;

    .line 176
    .line 177
    iget-object v0, p0, Liwh;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 182
    .line 183
    .line 184
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 185
    .line 186
    if-eqz v0, :cond_6

    .line 187
    .line 188
    iget-object v0, p0, Liwh;->b:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 191
    .line 192
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    if-eqz v0, :cond_4

    .line 197
    .line 198
    new-instance v0, Lepg;

    .line 199
    .line 200
    const-string v3, "Streaming suggestion is canned."

    .line 201
    .line 202
    const/4 v4, 0x0

    .line 203
    const/4 v5, 0x0

    .line 204
    const/4 v1, 0x2

    .line 205
    const/16 v2, 0xf

    .line 206
    .line 207
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 208
    .line 209
    .line 210
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    goto :goto_2

    .line 215
    :cond_4
    iget-object v0, p0, Liwh;->c:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 218
    .line 219
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    if-eqz v0, :cond_5

    .line 224
    .line 225
    iget-object p1, p0, Liwh;->e:Ljava/lang/Object;

    .line 226
    .line 227
    iget-object p0, p0, Liwh;->d:Ljava/lang/Object;

    .line 228
    .line 229
    new-instance v0, Liuy;

    .line 230
    .line 231
    check-cast p0, Ljava/lang/StringBuffer;

    .line 232
    .line 233
    invoke-virtual {p0}, Ljava/lang/StringBuffer;->toString()Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    const/4 v1, 0x0

    .line 238
    check-cast p1, Ljava/lang/String;

    .line 239
    .line 240
    invoke-direct {v0, p0, v1, p1}, Liuy;-><init>(Ljava/lang/String;FLjava/lang/String;)V

    .line 241
    .line 242
    .line 243
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    goto :goto_2

    .line 252
    :cond_5
    iget-object v0, p0, Liwh;->f:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 255
    .line 256
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 257
    .line 258
    .line 259
    move-result v0

    .line 260
    if-eqz v0, :cond_6

    .line 261
    .line 262
    iget-object p0, p0, Liwh;->g:Ljava/lang/Object;

    .line 263
    .line 264
    new-instance p1, Ljava/util/concurrent/TimeoutException;

    .line 265
    .line 266
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    const-string v0, "Streaming callback not called in "

    .line 275
    .line 276
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    invoke-direct {p1, p0}, Ljava/util/concurrent/TimeoutException;-><init>(Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    goto :goto_2

    .line 288
    :cond_6
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    :goto_2
    return-object p0
.end method
