.class public final synthetic Luby;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Luby;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luby;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 5

    .line 1
    iget v0, p0, Luby;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Ladxy;

    .line 8
    .line 9
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lvow;

    .line 12
    .line 13
    iget-object p0, p0, Lvow;->b:Lwmp;

    .line 14
    .line 15
    invoke-virtual {p0}, Lwmp;->a()Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0

    .line 20
    :pswitch_0
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    sget-object p0, Lybx;->a:Lycb;

    .line 29
    .line 30
    return-object p0

    .line 31
    :cond_0
    new-instance p1, Lybx;

    .line 32
    .line 33
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    goto/16 :goto_1

    .line 37
    .line 38
    :pswitch_1
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 39
    .line 40
    move-object p1, p0

    .line 41
    check-cast p1, Lvou;

    .line 42
    .line 43
    iget-object v0, p1, Lvou;->e:Ljava/lang/Object;

    .line 44
    .line 45
    monitor-enter v0

    .line 46
    :try_start_0
    check-cast p0, Lvou;

    .line 47
    .line 48
    iget-object p0, p0, Lvou;->f:Lycb;

    .line 49
    .line 50
    monitor-exit v0

    .line 51
    return-object p0

    .line 52
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    throw p0

    .line 54
    :catchall_0
    move-exception p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_2
    check-cast p1, Landroid/net/Uri;

    .line 57
    .line 58
    const-string v0, ".bak"

    .line 59
    .line 60
    invoke-static {p1, v0}, Lwcs;->w(Landroid/net/Uri;Ljava/lang/String;)Landroid/net/Uri;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 65
    .line 66
    :try_start_1
    check-cast p0, Lvou;

    .line 67
    .line 68
    iget-object p0, p0, Lvou;->g:Lysr;

    .line 69
    .line 70
    invoke-virtual {p0, v0}, Lysr;->n(Landroid/net/Uri;)Z

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    if-eqz v1, :cond_1

    .line 75
    .line 76
    invoke-virtual {p0, v0, p1}, Lysr;->m(Landroid/net/Uri;Landroid/net/Uri;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 77
    .line 78
    .line 79
    :cond_1
    sget-object p0, Lybx;->a:Lycb;

    .line 80
    .line 81
    return-object p0

    .line 82
    :catch_0
    move-exception p0

    .line 83
    new-instance p1, Lyco;

    .line 84
    .line 85
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 86
    .line 87
    .line 88
    goto/16 :goto_1

    .line 89
    .line 90
    :pswitch_3
    check-cast p1, Ljava/lang/Throwable;

    .line 91
    .line 92
    sget-object v0, Lujt;->a:Lxin;

    .line 93
    .line 94
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lxij;

    .line 99
    .line 100
    invoke-interface {v0, p1}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Lxij;

    .line 105
    .line 106
    const-string v0, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadTask"

    .line 107
    .line 108
    const-string v1, "download"

    .line 109
    .line 110
    const/16 v2, 0x7b

    .line 111
    .line 112
    const-string v3, "ScheduledDownloadTask.java"

    .line 113
    .line 114
    invoke-interface {p1, v0, v1, v2, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    check-cast p1, Lxij;

    .line 119
    .line 120
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lumg;

    .line 123
    .line 124
    invoke-virtual {p0}, Lumg;->f()Lukd;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    const/4 v0, 0x1

    .line 129
    invoke-virtual {p0, v0}, Lukd;->e(Z)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    const-string v0, "Download %s failed to stop"

    .line 134
    .line 135
    invoke-interface {p1, v0, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    new-instance p0, Lulj;

    .line 139
    .line 140
    const/4 p1, 0x0

    .line 141
    invoke-direct {p0, p1}, Lulj;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0

    .line 149
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 150
    .line 151
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast p0, Ljava/lang/Throwable;

    .line 154
    .line 155
    throw p0

    .line 156
    :pswitch_5
    check-cast p1, Ltyb;

    .line 157
    .line 158
    if-nez p1, :cond_2

    .line 159
    .line 160
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 161
    .line 162
    const-string p1, "%s: Shared file not found, newFileKey = %s"

    .line 163
    .line 164
    const-string v0, "DownloaderCallbackImpl"

    .line 165
    .line 166
    invoke-static {p1, v0, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 167
    .line 168
    .line 169
    new-instance p0, Ltxc;

    .line 170
    .line 171
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 172
    .line 173
    .line 174
    iput v1, p0, Ltxc;->d:I

    .line 175
    .line 176
    sget-object p1, Ltxd;->w:Ltxd;

    .line 177
    .line 178
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 179
    .line 180
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    new-instance p1, Lyco;

    .line 185
    .line 186
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 187
    .line 188
    .line 189
    goto :goto_1

    .line 190
    :cond_2
    new-instance p0, Lybx;

    .line 191
    .line 192
    invoke-direct {p0, p1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    return-object p0

    .line 196
    :pswitch_6
    check-cast p1, Ljava/lang/Boolean;

    .line 197
    .line 198
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 199
    .line 200
    .line 201
    move-result p1

    .line 202
    if-nez p1, :cond_3

    .line 203
    .line 204
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 205
    .line 206
    const-string p1, "%s: Unable to write back download info for file entry with %s"

    .line 207
    .line 208
    const-string v0, "DownloaderCallbackImpl"

    .line 209
    .line 210
    invoke-static {p1, v0, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    new-instance p0, Ltxc;

    .line 214
    .line 215
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 216
    .line 217
    .line 218
    iput v1, p0, Ltxc;->d:I

    .line 219
    .line 220
    sget-object p1, Ltxd;->I:Ltxd;

    .line 221
    .line 222
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 223
    .line 224
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    new-instance p1, Lyco;

    .line 229
    .line 230
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 231
    .line 232
    .line 233
    :goto_1
    move-object p0, p1

    .line 234
    goto :goto_3

    .line 235
    :cond_3
    sget-object p0, Lybx;->a:Lycb;

    .line 236
    .line 237
    goto :goto_3

    .line 238
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 239
    .line 240
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 241
    .line 242
    .line 243
    move-result p1

    .line 244
    if-nez p1, :cond_4

    .line 245
    .line 246
    iget-object p0, p0, Luby;->a:Ljava/lang/Object;

    .line 247
    .line 248
    const-string p1, "%s: Unable to modify file subscription for key %s"

    .line 249
    .line 250
    const-string v0, "SharedFileManager"

    .line 251
    .line 252
    invoke-static {p1, v0, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 256
    .line 257
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    goto :goto_3

    .line 262
    :cond_4
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 263
    .line 264
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    goto :goto_3

    .line 269
    :pswitch_8
    check-cast p1, Ljava/util/List;

    .line 270
    .line 271
    new-instance v0, Ljava/util/ArrayList;

    .line 272
    .line 273
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 274
    .line 275
    .line 276
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    :goto_2
    iget-object v2, p0, Luby;->a:Ljava/lang/Object;

    .line 281
    .line 282
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 283
    .line 284
    .line 285
    move-result v3

    .line 286
    if-eqz v3, :cond_5

    .line 287
    .line 288
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v3

    .line 292
    check-cast v3, Ltxx;

    .line 293
    .line 294
    check-cast v2, Lubz;

    .line 295
    .line 296
    invoke-virtual {v2, v3}, Lubz;->g(Ltxx;)Lycb;

    .line 297
    .line 298
    .line 299
    move-result-object v2

    .line 300
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 301
    .line 302
    .line 303
    goto :goto_2

    .line 304
    :cond_5
    new-instance p0, Lucg;

    .line 305
    .line 306
    new-instance v1, Laccp;

    .line 307
    .line 308
    const/4 v3, 0x0

    .line 309
    invoke-static {v0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    invoke-direct {v1, v3, v4}, Laccp;-><init>(ZLwyx;)V

    .line 314
    .line 315
    .line 316
    invoke-direct {p0, v1}, Lucg;-><init>(Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    new-instance v1, Ltim;

    .line 320
    .line 321
    const/4 v3, 0x5

    .line 322
    invoke-direct {v1, p1, v0, v3}, Ltim;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 323
    .line 324
    .line 325
    check-cast v2, Lubz;

    .line 326
    .line 327
    iget-object p1, v2, Lubz;->a:Ljava/util/concurrent/Executor;

    .line 328
    .line 329
    invoke-virtual {p0, v1, p1}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    :goto_3
    return-object p0

    .line 334
    nop

    .line 335
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
