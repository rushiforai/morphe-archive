.class public final Lpxd;
.super Lpgx;
.source "PG"


# instance fields
.field public a:Lpho;

.field public final b:Lsl;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lpgx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lsl;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1, v1}, Lsl;-><init>([B[S)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpxd;->b:Lsl;

    .line 11
    .line 12
    return-void
.end method

.method public static g(ILandroid/view/KeyCharacterMap;Lpho;)Lzdi;
    .locals 9

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x21

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x0

    .line 7
    if-ge v0, v1, :cond_1

    .line 8
    .line 9
    new-instance p0, Lpxe;

    .line 10
    .line 11
    invoke-static {p2}, Lpit;->a(Lpho;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    invoke-direct {p0, p2}, Lpxe;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    sget-object p2, Lpwr;->a:Lpwr;

    .line 19
    .line 20
    invoke-virtual {p0, p2}, Lpxe;->b(Lpwr;)Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 25
    .line 26
    check-cast p2, Lzdi;

    .line 27
    .line 28
    iget-object p2, p2, Lzdi;->g:Laaxu;

    .line 29
    .line 30
    invoke-interface {p2}, Laaxu;->size()I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    move v0, v3

    .line 35
    :goto_0
    if-ge v0, p2, :cond_0

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Laawz;->bP(I)Lzdh;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    sget-object v4, Lzdh;->a:Lzdh;

    .line 42
    .line 43
    invoke-virtual {v4, v1}, Laaxe;->o(Laaxe;)Laawz;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v4, Lzdh;

    .line 50
    .line 51
    iget v4, v4, Lzdh;->e:I

    .line 52
    .line 53
    invoke-virtual {p1, v4, v3}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    invoke-virtual {v1}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v5, Lzdh;

    .line 63
    .line 64
    iget v6, v5, Lzdh;->b:I

    .line 65
    .line 66
    or-int/2addr v6, v2

    .line 67
    iput v6, v5, Lzdh;->b:I

    .line 68
    .line 69
    iput v4, v5, Lzdh;->d:I

    .line 70
    .line 71
    invoke-virtual {p0, v0, v1}, Laawz;->cg(ILaawz;)V

    .line 72
    .line 73
    .line 74
    add-int/lit8 v0, v0, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lzdi;

    .line 82
    .line 83
    return-object p0

    .line 84
    :cond_1
    invoke-static {p0}, Landroid/view/InputDevice;->getDevice(I)Landroid/view/InputDevice;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    const/4 p2, 0x0

    .line 89
    if-nez p0, :cond_2

    .line 90
    .line 91
    move-object p0, p2

    .line 92
    return-object p0

    .line 93
    :cond_2
    invoke-static {p0}, Lnrp;->E(Landroid/view/InputDevice;)Lpwr;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-virtual {v0}, Lpwr;->ordinal()I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    packed-switch v1, :pswitch_data_0

    .line 102
    .line 103
    .line 104
    new-instance p0, Ljava/lang/RuntimeException;

    .line 105
    .line 106
    invoke-direct {p0, p2, p2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :pswitch_0
    const/4 p2, 0x4

    .line 111
    goto :goto_1

    .line 112
    :pswitch_1
    const/4 p2, 0x1

    .line 113
    goto :goto_1

    .line 114
    :pswitch_2
    const/4 p2, 0x3

    .line 115
    goto :goto_1

    .line 116
    :pswitch_3
    move p2, v2

    .line 117
    :goto_1
    add-int/lit8 p2, p2, -0x1

    .line 118
    .line 119
    if-eqz p2, :cond_4

    .line 120
    .line 121
    if-eq p2, v2, :cond_3

    .line 122
    .line 123
    new-instance p2, Lpxg;

    .line 124
    .line 125
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_3
    new-instance p2, Lpxh;

    .line 130
    .line 131
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 132
    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_4
    new-instance p2, Lpxf;

    .line 136
    .line 137
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 138
    .line 139
    .line 140
    :goto_2
    invoke-interface {p2, v0}, Lpxa;->b(Lpwr;)Laawz;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v1, Lzdi;

    .line 147
    .line 148
    iget-object v1, v1, Lzdi;->g:Laaxu;

    .line 149
    .line 150
    invoke-interface {v1}, Laaxu;->size()I

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    move v4, v3

    .line 155
    :goto_3
    if-ge v4, v1, :cond_6

    .line 156
    .line 157
    invoke-virtual {v0, v4}, Laawz;->bP(I)Lzdh;

    .line 158
    .line 159
    .line 160
    move-result-object v5

    .line 161
    sget-object v6, Lzdh;->a:Lzdh;

    .line 162
    .line 163
    invoke-virtual {v6, v5}, Laaxe;->o(Laaxe;)Laawz;

    .line 164
    .line 165
    .line 166
    move-result-object v5

    .line 167
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 168
    .line 169
    check-cast v6, Lzdh;

    .line 170
    .line 171
    iget v6, v6, Lzdh;->e:I

    .line 172
    .line 173
    invoke-static {p0, v6}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/InputDevice;I)I

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    if-eqz v6, :cond_5

    .line 178
    .line 179
    invoke-interface {p2, v4}, Lpxa;->a(I)Z

    .line 180
    .line 181
    .line 182
    move-result v7

    .line 183
    if-nez v7, :cond_5

    .line 184
    .line 185
    invoke-virtual {p1, v6, v3}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 186
    .line 187
    .line 188
    move-result v6

    .line 189
    invoke-virtual {v5}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast v7, Lzdh;

    .line 195
    .line 196
    iget v8, v7, Lzdh;->b:I

    .line 197
    .line 198
    or-int/2addr v8, v2

    .line 199
    iput v8, v7, Lzdh;->b:I

    .line 200
    .line 201
    iput v6, v7, Lzdh;->d:I

    .line 202
    .line 203
    invoke-virtual {v0, v4, v5}, Laawz;->cg(ILaawz;)V

    .line 204
    .line 205
    .line 206
    goto :goto_4

    .line 207
    :cond_5
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v6, Lzdh;

    .line 210
    .line 211
    iget v6, v6, Lzdh;->e:I

    .line 212
    .line 213
    invoke-virtual {p1, v6, v3}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 214
    .line 215
    .line 216
    move-result v6

    .line 217
    invoke-virtual {v5}, Laawz;->O()V

    .line 218
    .line 219
    .line 220
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 221
    .line 222
    check-cast v7, Lzdh;

    .line 223
    .line 224
    iget v8, v7, Lzdh;->b:I

    .line 225
    .line 226
    or-int/2addr v8, v2

    .line 227
    iput v8, v7, Lzdh;->b:I

    .line 228
    .line 229
    iput v6, v7, Lzdh;->d:I

    .line 230
    .line 231
    invoke-virtual {v0, v4, v5}, Laawz;->cg(ILaawz;)V

    .line 232
    .line 233
    .line 234
    :goto_4
    add-int/lit8 v4, v4, 0x1

    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_6
    sget-object p0, Lzaz;->c:Lzaz;

    .line 238
    .line 239
    invoke-virtual {v0}, Laawz;->O()V

    .line 240
    .line 241
    .line 242
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 243
    .line 244
    check-cast p1, Lzdi;

    .line 245
    .line 246
    iget p0, p0, Lzaz;->d:I

    .line 247
    .line 248
    iput p0, p1, Lzdi;->q:I

    .line 249
    .line 250
    iget p0, p1, Lzdi;->b:I

    .line 251
    .line 252
    or-int/lit16 p0, p0, 0x1000

    .line 253
    .line 254
    iput p0, p1, Lzdi;->b:I

    .line 255
    .line 256
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lzdi;

    .line 261
    .line 262
    return-object p0

    .line 263
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_1
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_0
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
    .end packed-switch
.end method


# virtual methods
.method public final c(Lwze;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lpxd;->b:Lsl;

    .line 2
    .line 3
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lazo;

    .line 6
    .line 7
    invoke-virtual {v0}, Lazo;->entrySet()Ljava/util/Set;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/util/Map$Entry;

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Ljava/lang/Integer;

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, v1}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-nez v1, :cond_0

    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/Iterator;->remove()V

    .line 43
    .line 44
    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    invoke-virtual {p1}, Lwze;->js()Lxaf;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_3

    .line 59
    .line 60
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Ljava/util/Map$Entry;

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    check-cast v1, Ljava/lang/Integer;

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Lpgt;

    .line 81
    .line 82
    iget-boolean v1, v0, Lpgt;->f:Z

    .line 83
    .line 84
    if-eqz v1, :cond_2

    .line 85
    .line 86
    iget-object v0, v0, Lpgt;->b:Landroid/view/InputDevice;

    .line 87
    .line 88
    invoke-virtual {v0}, Landroid/view/InputDevice;->getKeyCharacterMap()Landroid/view/KeyCharacterMap;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    iget-object v5, p0, Lpxd;->a:Lpho;

    .line 93
    .line 94
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 99
    .line 100
    new-instance v1, Ldt;

    .line 101
    .line 102
    const/16 v6, 0x8

    .line 103
    .line 104
    move-object v2, p0

    .line 105
    invoke-direct/range {v1 .. v6}, Ldt;-><init>(Lpxd;ILandroid/view/KeyCharacterMap;Lpho;I)V

    .line 106
    .line 107
    .line 108
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 109
    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_2
    move-object v2, p0

    .line 113
    :goto_2
    move-object p0, v2

    .line 114
    goto :goto_1

    .line 115
    :cond_3
    return-void
.end method
