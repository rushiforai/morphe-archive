.class public final Lnqo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lnqo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static a()Lycf;
    .locals 2

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    const-string v1, "getDeferredUiExecutor(...)"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    return-object v0

    .line 11
    :cond_0
    new-instance v0, Ljava/lang/NullPointerException;

    .line 12
    .line 13
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 14
    .line 15
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw v0
.end method

.method public static b()Lycf;
    .locals 2

    .line 1
    sget-object v0, Lnqi;->a:Lnqi;

    .line 2
    .line 3
    const-string v1, "getUiExecutor(...)"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    return-object v0

    .line 11
    :cond_0
    new-instance v0, Ljava/lang/NullPointerException;

    .line 12
    .line 13
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 14
    .line 15
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw v0
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lnqo;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x7

    .line 4
    const-string v1, "getDeferredUiExecutor(...)"

    .line 5
    .line 6
    const-string v2, "Cannot return null from a non-@Nullable @Provides method"

    .line 7
    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    new-instance p0, Lfaf;

    .line 12
    .line 13
    const/16 v0, 0x11

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 16
    .line 17
    .line 18
    return-object p0

    .line 19
    :pswitch_0
    new-instance p0, Lfaf;

    .line 20
    .line 21
    const/16 v0, 0x10

    .line 22
    .line 23
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 24
    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_1
    new-instance p0, Lfaf;

    .line 28
    .line 29
    const/16 v0, 0xf

    .line 30
    .line 31
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 32
    .line 33
    .line 34
    return-object p0

    .line 35
    :pswitch_2
    new-instance p0, Lfaf;

    .line 36
    .line 37
    const/16 v0, 0xe

    .line 38
    .line 39
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 40
    .line 41
    .line 42
    return-object p0

    .line 43
    :pswitch_3
    new-instance p0, Liis;

    .line 44
    .line 45
    const/4 v0, 0x4

    .line 46
    invoke-direct {p0, v0}, Liis;-><init>(I)V

    .line 47
    .line 48
    .line 49
    return-object p0

    .line 50
    :pswitch_4
    new-instance p0, Lkuy;

    .line 51
    .line 52
    const/16 v0, 0xb

    .line 53
    .line 54
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 55
    .line 56
    .line 57
    return-object p0

    .line 58
    :pswitch_5
    new-instance p0, Lghe;

    .line 59
    .line 60
    invoke-direct {p0, v0}, Lghe;-><init>(I)V

    .line 61
    .line 62
    .line 63
    return-object p0

    .line 64
    :pswitch_6
    new-instance p0, Lghe;

    .line 65
    .line 66
    const/4 v0, 0x6

    .line 67
    invoke-direct {p0, v0}, Lghe;-><init>(I)V

    .line 68
    .line 69
    .line 70
    return-object p0

    .line 71
    :pswitch_7
    new-instance p0, Lppj;

    .line 72
    .line 73
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 74
    .line 75
    .line 76
    return-object p0

    .line 77
    :pswitch_8
    new-instance p0, Lkuy;

    .line 78
    .line 79
    const/16 v0, 0xa

    .line 80
    .line 81
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 82
    .line 83
    .line 84
    return-object p0

    .line 85
    :pswitch_9
    new-instance p0, Lkuy;

    .line 86
    .line 87
    const/16 v0, 0x9

    .line 88
    .line 89
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 90
    .line 91
    .line 92
    return-object p0

    .line 93
    :pswitch_a
    new-instance p0, Lkuy;

    .line 94
    .line 95
    const/16 v0, 0x8

    .line 96
    .line 97
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 98
    .line 99
    .line 100
    return-object p0

    .line 101
    :pswitch_b
    new-instance p0, Lkuy;

    .line 102
    .line 103
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 104
    .line 105
    .line 106
    return-object p0

    .line 107
    :pswitch_c
    invoke-static {}, Lnqo;->b()Lycf;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    new-instance v0, Lnyz;

    .line 112
    .line 113
    invoke-direct {v0}, Lnyz;-><init>()V

    .line 114
    .line 115
    .line 116
    new-instance v1, Laddl;

    .line 117
    .line 118
    invoke-direct {v1, p0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v1, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    return-object p0

    .line 129
    :pswitch_d
    sget-object p0, Lnqi;->b:Lnqi;

    .line 130
    .line 131
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    if-eqz p0, :cond_0

    .line 135
    .line 136
    new-instance v0, Lnyz;

    .line 137
    .line 138
    invoke-direct {v0}, Lnyz;-><init>()V

    .line 139
    .line 140
    .line 141
    new-instance v1, Laddl;

    .line 142
    .line 143
    invoke-direct {v1, p0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v1, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    if-nez p0, :cond_1

    .line 151
    .line 152
    new-instance p0, Ljava/lang/NullPointerException;

    .line 153
    .line 154
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    throw p0

    .line 158
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 159
    .line 160
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :pswitch_e
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 169
    .line 170
    new-instance v0, Lnyz;

    .line 171
    .line 172
    invoke-direct {v0}, Lnyz;-><init>()V

    .line 173
    .line 174
    .line 175
    new-instance v1, Laddl;

    .line 176
    .line 177
    invoke-direct {v1, p0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v1, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    if-nez p0, :cond_1

    .line 185
    .line 186
    new-instance p0, Ljava/lang/NullPointerException;

    .line 187
    .line 188
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw p0

    .line 192
    :pswitch_f
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    iget-object p0, p0, Lnqa;->d:Lycf;

    .line 197
    .line 198
    new-instance v0, Lnyz;

    .line 199
    .line 200
    invoke-direct {v0}, Lnyz;-><init>()V

    .line 201
    .line 202
    .line 203
    new-instance v1, Laddl;

    .line 204
    .line 205
    invoke-direct {v1, p0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v1, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    if-nez p0, :cond_1

    .line 213
    .line 214
    new-instance p0, Ljava/lang/NullPointerException;

    .line 215
    .line 216
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    throw p0

    .line 220
    :pswitch_10
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 225
    .line 226
    new-instance v0, Lnyz;

    .line 227
    .line 228
    invoke-direct {v0}, Lnyz;-><init>()V

    .line 229
    .line 230
    .line 231
    new-instance v1, Laddl;

    .line 232
    .line 233
    invoke-direct {v1, p0}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v1, v0}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    if-nez p0, :cond_1

    .line 241
    .line 242
    new-instance p0, Ljava/lang/NullPointerException;

    .line 243
    .line 244
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    throw p0

    .line 248
    :pswitch_11
    const/4 p0, 0x0

    .line 249
    throw p0

    .line 250
    :pswitch_12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 255
    .line 256
    goto :goto_0

    .line 257
    :pswitch_13
    sget-object p0, Lnqi;->b:Lnqi;

    .line 258
    .line 259
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    if-nez p0, :cond_1

    .line 263
    .line 264
    new-instance p0, Ljava/lang/NullPointerException;

    .line 265
    .line 266
    invoke-direct {p0, v2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    throw p0

    .line 270
    :cond_1
    :goto_0
    return-object p0

    .line 271
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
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
