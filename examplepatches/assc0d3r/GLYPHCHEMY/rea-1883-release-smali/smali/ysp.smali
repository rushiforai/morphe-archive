.class public final synthetic Lysp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyrn;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lysp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lyrm;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget p0, p0, Lysp;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    const-class p0, Laauq;

    .line 7
    .line 8
    new-instance v0, Laaup;

    .line 9
    .line 10
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Laauq;

    .line 15
    .line 16
    const-class v1, Lzxb;

    .line 17
    .line 18
    invoke-interface {p1, v1}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Lzxb;

    .line 23
    .line 24
    invoke-direct {v0, p0, p1}, Laaup;-><init>(Laauq;Lzxb;)V

    .line 25
    .line 26
    .line 27
    return-object v0

    .line 28
    :pswitch_0
    const-class p0, Lzxg;

    .line 29
    .line 30
    new-instance v0, Laauq;

    .line 31
    .line 32
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lzxg;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Laauq;-><init>(Lzxg;)V

    .line 39
    .line 40
    .line 41
    return-object v0

    .line 42
    :pswitch_1
    const-class p0, Laatr;

    .line 43
    .line 44
    invoke-static {p1, p0}, Lxku;->V(Lyrm;Ljava/lang/Class;)Ljava/util/Set;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    new-instance v0, Laats;

    .line 49
    .line 50
    invoke-direct {v0, p0}, Laats;-><init>(Ljava/util/Set;)V

    .line 51
    .line 52
    .line 53
    return-object v0

    .line 54
    :pswitch_2
    const-class p0, Landroid/content/Context;

    .line 55
    .line 56
    new-instance v0, Lzxp;

    .line 57
    .line 58
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Landroid/content/Context;

    .line 63
    .line 64
    invoke-direct {v0, p0}, Lzxp;-><init>(Landroid/content/Context;)V

    .line 65
    .line 66
    .line 67
    return-object v0

    .line 68
    :pswitch_3
    new-instance v0, Lzwv;

    .line 69
    .line 70
    const-class p0, Lzws;

    .line 71
    .line 72
    const-class v1, Lzwt;

    .line 73
    .line 74
    invoke-interface {p1, p0}, Lyrm;->b(Ljava/lang/Class;)Lyuk;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    invoke-direct {v0, v1, p0}, Lzwv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    return-object v0

    .line 82
    :pswitch_4
    const-class p0, Lzxg;

    .line 83
    .line 84
    new-instance v0, Lzws;

    .line 85
    .line 86
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lzxg;

    .line 91
    .line 92
    invoke-direct {v0}, Lzws;-><init>()V

    .line 93
    .line 94
    .line 95
    return-object v0

    .line 96
    :pswitch_5
    const-class p0, Lzwy;

    .line 97
    .line 98
    new-instance v0, Lzwz;

    .line 99
    .line 100
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, Lzwy;

    .line 105
    .line 106
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 107
    .line 108
    .line 109
    return-object v0

    .line 110
    :pswitch_6
    new-instance v0, Lzwy;

    .line 111
    .line 112
    invoke-direct {v0}, Lzwy;-><init>()V

    .line 113
    .line 114
    .line 115
    new-instance p0, Lacjg;

    .line 116
    .line 117
    const/4 p1, 0x1

    .line 118
    invoke-direct {p0, p1}, Lacjg;-><init>(I)V

    .line 119
    .line 120
    .line 121
    iget-object v1, v0, Lzwy;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iget-object v2, v0, Lzwy;->b:Ljava/lang/Object;

    .line 124
    .line 125
    new-instance v3, Lzwx;

    .line 126
    .line 127
    move-object v4, v1

    .line 128
    check-cast v4, Ljava/lang/ref/ReferenceQueue;

    .line 129
    .line 130
    invoke-direct {v3, v0, v4, v2, p0}, Lzwx;-><init>(Ljava/lang/Object;Ljava/lang/ref/ReferenceQueue;Ljava/util/Set;Ljava/lang/Runnable;)V

    .line 131
    .line 132
    .line 133
    invoke-interface {v2, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    new-instance p0, Lysi;

    .line 137
    .line 138
    const/16 v3, 0x11

    .line 139
    .line 140
    invoke-direct {p0, v1, v2, v3}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 141
    .line 142
    .line 143
    const-string v1, "MlKitCleaner"

    .line 144
    .line 145
    new-instance v2, Ljava/lang/Thread;

    .line 146
    .line 147
    invoke-direct {v2, p0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v2, p1}, Ljava/lang/Thread;->setDaemon(Z)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v2}, Ljava/lang/Thread;->start()V

    .line 154
    .line 155
    .line 156
    goto :goto_2

    .line 157
    :pswitch_7
    const-class p0, Lzxj;

    .line 158
    .line 159
    new-instance v0, Lzxb;

    .line 160
    .line 161
    invoke-interface {p1, p0}, Lyrm;->b(Ljava/lang/Class;)Lyuk;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-direct {v0, p0}, Lzxb;-><init>(Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    goto :goto_2

    .line 169
    :pswitch_8
    const-class p0, Lzwv;

    .line 170
    .line 171
    invoke-static {p1, p0}, Lxku;->V(Lyrm;Ljava/lang/Class;)Ljava/util/Set;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    new-instance v0, Lzww;

    .line 176
    .line 177
    invoke-direct {v0, p0}, Lzww;-><init>(Ljava/util/Set;)V

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :pswitch_9
    new-instance v0, Lzxj;

    .line 182
    .line 183
    invoke-direct {v0}, Lzxj;-><init>()V

    .line 184
    .line 185
    .line 186
    goto :goto_2

    .line 187
    :pswitch_a
    const-class p0, Lzxg;

    .line 188
    .line 189
    new-instance v0, Lzxs;

    .line 190
    .line 191
    invoke-interface {p1, p0}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    check-cast p0, Lzxg;

    .line 196
    .line 197
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 198
    .line 199
    .line 200
    goto :goto_2

    .line 201
    :pswitch_b
    const-class p0, Lyun;

    .line 202
    .line 203
    new-instance v0, Lyul;

    .line 204
    .line 205
    invoke-static {p1, p0}, Lxku;->V(Lyrm;Ljava/lang/Class;)Ljava/util/Set;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    sget-object p1, Lyum;->a:Lyum;

    .line 210
    .line 211
    if-nez p1, :cond_1

    .line 212
    .line 213
    const-class v1, Lyum;

    .line 214
    .line 215
    monitor-enter v1

    .line 216
    :try_start_0
    sget-object p1, Lyum;->a:Lyum;

    .line 217
    .line 218
    if-nez p1, :cond_0

    .line 219
    .line 220
    new-instance p1, Lyum;

    .line 221
    .line 222
    invoke-direct {p1}, Lyum;-><init>()V

    .line 223
    .line 224
    .line 225
    sput-object p1, Lyum;->a:Lyum;

    .line 226
    .line 227
    :cond_0
    monitor-exit v1

    .line 228
    goto :goto_1

    .line 229
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 230
    throw p0

    .line 231
    :catchall_0
    move-exception p0

    .line 232
    goto :goto_0

    .line 233
    :cond_1
    :goto_1
    invoke-direct {v0, p0, p1}, Lyul;-><init>(Ljava/util/Set;Lyum;)V

    .line 234
    .line 235
    .line 236
    goto :goto_2

    .line 237
    :pswitch_c
    invoke-static {p1}, Lcom/google/firebase/dynamiclinks/internal/FirebaseDynamicLinkRegistrar;->lambda$getComponents$0(Lyrm;)Lysr;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    goto :goto_2

    .line 242
    :pswitch_d
    sget-object v0, Lysq;->a:Lysq;

    .line 243
    .line 244
    goto :goto_2

    .line 245
    :pswitch_e
    sget-object p0, Lcom/google/firebase/concurrent/ExecutorsRegistrar;->b:Lyrz;

    .line 246
    .line 247
    invoke-virtual {p0}, Lyrz;->a()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    move-object v0, p0

    .line 252
    check-cast v0, Ljava/util/concurrent/ScheduledExecutorService;

    .line 253
    .line 254
    goto :goto_2

    .line 255
    :pswitch_f
    sget-object p0, Lcom/google/firebase/concurrent/ExecutorsRegistrar;->a:Lyrz;

    .line 256
    .line 257
    invoke-virtual {p0}, Lyrz;->a()Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    move-object v0, p0

    .line 262
    check-cast v0, Ljava/util/concurrent/ScheduledExecutorService;

    .line 263
    .line 264
    goto :goto_2

    .line 265
    :pswitch_10
    sget-object p0, Lcom/google/firebase/concurrent/ExecutorsRegistrar;->c:Lyrz;

    .line 266
    .line 267
    invoke-virtual {p0}, Lyrz;->a()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    move-object v0, p0

    .line 272
    check-cast v0, Ljava/util/concurrent/ScheduledExecutorService;

    .line 273
    .line 274
    :goto_2
    return-object v0

    .line 275
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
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
