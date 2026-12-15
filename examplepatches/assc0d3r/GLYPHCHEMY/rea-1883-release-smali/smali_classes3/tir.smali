.class public final synthetic Ltir;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ltir;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    iget p0, p0, Ltir;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    move-object v2, p1

    .line 8
    move-object p1, v2

    .line 9
    check-cast p1, Leph;

    .line 10
    .line 11
    invoke-interface {p1}, Leph;->a()Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0

    .line 16
    :pswitch_0
    check-cast p1, Ltwo;

    .line 17
    .line 18
    sget-object p0, Lybx;->a:Lycb;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_1
    check-cast p1, Ltxz;

    .line 22
    .line 23
    sget p0, Ludb;->b:I

    .line 24
    .line 25
    new-instance p0, Lwza;

    .line 26
    .line 27
    const/4 v1, 0x4

    .line 28
    invoke-direct {p0, v1}, Lwza;-><init>(I)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p1, Ltxz;->f:Laayf;

    .line 32
    .line 33
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Ljava/util/Map$Entry;

    .line 56
    .line 57
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    check-cast v2, Ljava/lang/String;

    .line 62
    .line 63
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Laazg;

    .line 68
    .line 69
    invoke-static {v1}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    invoke-virtual {p0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-virtual {p0, v0}, Lwza;->f(Z)Lwze;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    return-object p0

    .line 86
    :pswitch_2
    check-cast p1, Ljava/lang/Boolean;

    .line 87
    .line 88
    new-instance p0, Lubw;

    .line 89
    .line 90
    invoke-direct {p0}, Lubw;-><init>()V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    if-nez p1, :cond_1

    .line 98
    .line 99
    new-instance p1, Ljava/io/IOException;

    .line 100
    .line 101
    const-string v0, "failed to save sharedFilesMetadata"

    .line 102
    .line 103
    invoke-direct {p1, v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 104
    .line 105
    .line 106
    throw p1

    .line 107
    :cond_1
    throw p0

    .line 108
    :pswitch_3
    check-cast p1, Ljava/lang/Exception;

    .line 109
    .line 110
    sget-boolean p0, Lubk;->a:Z

    .line 111
    .line 112
    new-array p0, v0, [Ljava/lang/Object;

    .line 113
    .line 114
    const-string v0, "MDDManager"

    .line 115
    .line 116
    const/4 v1, 0x0

    .line 117
    aput-object v0, p0, v1

    .line 118
    .line 119
    const-string v0, "%s: GC failed"

    .line 120
    .line 121
    invoke-static {p1, v0, p0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    sget-object p0, Lybx;->a:Lycb;

    .line 125
    .line 126
    goto :goto_1

    .line 127
    :pswitch_4
    check-cast p1, Ljava/io/IOException;

    .line 128
    .line 129
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    sget-object v0, Ltxd;->J:Ltxd;

    .line 134
    .line 135
    iput-object v0, p0, Ltxc;->a:Ltxd;

    .line 136
    .line 137
    iput-object p1, p0, Ltxc;->c:Ljava/lang/Throwable;

    .line 138
    .line 139
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    goto :goto_1

    .line 148
    :pswitch_5
    check-cast p1, Ljava/lang/Boolean;

    .line 149
    .line 150
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    if-nez p0, :cond_2

    .line 155
    .line 156
    new-instance p0, Ljava/io/IOException;

    .line 157
    .line 158
    const-string p1, "Failed to commit new group metadata to disk."

    .line 159
    .line 160
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    new-instance p1, Lyco;

    .line 164
    .line 165
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 166
    .line 167
    .line 168
    move-object p0, p1

    .line 169
    goto :goto_1

    .line 170
    :cond_2
    sget-object p0, Lybx;->a:Lycb;

    .line 171
    .line 172
    goto :goto_1

    .line 173
    :pswitch_6
    check-cast p1, Ljava/lang/Boolean;

    .line 174
    .line 175
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 176
    .line 177
    .line 178
    sget-object p0, Lybx;->a:Lycb;

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :pswitch_7
    check-cast p1, Ljava/lang/Boolean;

    .line 182
    .line 183
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    if-nez p0, :cond_3

    .line 188
    .line 189
    const-string p0, "%s: Failed to write back stale groups!"

    .line 190
    .line 191
    const-string p1, "ExpirationHandler"

    .line 192
    .line 193
    invoke-static {p0, p1}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    :cond_3
    sget-object p0, Lybx;->a:Lycb;

    .line 197
    .line 198
    goto :goto_1

    .line 199
    :pswitch_8
    check-cast p1, Ljava/lang/Exception;

    .line 200
    .line 201
    sget p0, Lucy;->a:I

    .line 202
    .line 203
    sget-object p0, Lybx;->a:Lycb;

    .line 204
    .line 205
    goto :goto_1

    .line 206
    :pswitch_9
    move-object p0, p1

    .line 207
    check-cast p0, Lycb;

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :pswitch_a
    sget-object p0, Ltit;->a:Lxhg;

    .line 211
    .line 212
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    const/16 v6, 0x4c

    .line 217
    .line 218
    const-string v7, "SbgLanguagePackManager.java"

    .line 219
    .line 220
    const-string v3, "Failed to complete LP download future. Possibly GC exception. [SD]"

    .line 221
    .line 222
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgLanguagePackManager"

    .line 223
    .line 224
    const-string v5, "requestLanguagePackDownload"

    .line 225
    .line 226
    move-object v2, p1

    .line 227
    invoke-static/range {v1 .. v7}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 228
    .line 229
    .line 230
    new-instance p0, Laekn;

    .line 231
    .line 232
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 233
    .line 234
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    invoke-direct {p0, v0, p1}, Laekn;-><init>(ILjava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    :goto_1
    return-object p0

    .line 246
    nop

    .line 247
    :pswitch_data_0
    .packed-switch 0x0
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
