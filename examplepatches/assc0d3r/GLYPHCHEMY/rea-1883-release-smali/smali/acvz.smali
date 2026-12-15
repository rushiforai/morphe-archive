.class public final synthetic Lacvz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lacvz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget p0, p0, Lacvz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Ladml;

    .line 9
    .line 10
    check-cast p2, Lacwa;

    .line 11
    .line 12
    instance-of p0, p2, Ladfc;

    .line 13
    .line 14
    if-eqz p0, :cond_c

    .line 15
    .line 16
    check-cast p2, Ladfc;

    .line 17
    .line 18
    iget-object p0, p1, Ladml;->a:Lacwc;

    .line 19
    .line 20
    invoke-interface {p2, p0}, Ladfc;->jD(Lacwc;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    iget-object v0, p1, Ladml;->b:[Ljava/lang/Object;

    .line 25
    .line 26
    iget v1, p1, Ladml;->d:I

    .line 27
    .line 28
    aput-object p0, v0, v1

    .line 29
    .line 30
    iget-object p0, p1, Ladml;->c:[Ladfc;

    .line 31
    .line 32
    add-int/lit8 v0, v1, 0x1

    .line 33
    .line 34
    iput v0, p1, Ladml;->d:I

    .line 35
    .line 36
    const-string v0, "null cannot be cast to non-null type kotlinx.coroutines.ThreadContextElement<kotlin.Any?>"

    .line 37
    .line 38
    invoke-static {p2, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    aput-object p2, p0, v1

    .line 42
    .line 43
    return-object p1

    .line 44
    :pswitch_0
    check-cast p1, Ladfc;

    .line 45
    .line 46
    check-cast p2, Lacwa;

    .line 47
    .line 48
    if-nez p1, :cond_c

    .line 49
    .line 50
    instance-of p0, p2, Ladfc;

    .line 51
    .line 52
    if-eqz p0, :cond_0

    .line 53
    .line 54
    move-object p1, p2

    .line 55
    check-cast p1, Ladfc;

    .line 56
    .line 57
    return-object p1

    .line 58
    :cond_0
    move-object p1, v0

    .line 59
    return-object p1

    .line 60
    :pswitch_1
    check-cast p2, Lacwa;

    .line 61
    .line 62
    instance-of p0, p2, Ladfc;

    .line 63
    .line 64
    if-eqz p0, :cond_c

    .line 65
    .line 66
    instance-of p0, p1, Ljava/lang/Integer;

    .line 67
    .line 68
    if-eqz p0, :cond_1

    .line 69
    .line 70
    move-object v0, p1

    .line 71
    check-cast v0, Ljava/lang/Integer;

    .line 72
    .line 73
    :cond_1
    if-eqz v0, :cond_2

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    goto :goto_0

    .line 80
    :cond_2
    move p0, v1

    .line 81
    :goto_0
    if-eqz p0, :cond_b

    .line 82
    .line 83
    add-int/2addr p0, v1

    .line 84
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    return-object p1

    .line 89
    :pswitch_2
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    return-object p1

    .line 98
    :pswitch_3
    check-cast p1, Lacwc;

    .line 99
    .line 100
    check-cast p2, Lacwa;

    .line 101
    .line 102
    instance-of p0, p2, Ladcc;

    .line 103
    .line 104
    if-nez p0, :cond_3

    .line 105
    .line 106
    invoke-interface {p1, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    return-object p1

    .line 111
    :cond_3
    check-cast p2, Ladcc;

    .line 112
    .line 113
    invoke-interface {p2}, Ladcc;->a()Ladcc;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-interface {p1, p0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    return-object p1

    .line 122
    :pswitch_4
    check-cast p1, Lacwc;

    .line 123
    .line 124
    check-cast p2, Lacwa;

    .line 125
    .line 126
    instance-of p0, p2, Ladcc;

    .line 127
    .line 128
    if-eqz p0, :cond_c

    .line 129
    .line 130
    check-cast p2, Ladcc;

    .line 131
    .line 132
    invoke-interface {p2}, Ladcc;->a()Ladcc;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-interface {p1, p0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    goto :goto_2

    .line 141
    :pswitch_5
    check-cast p1, Ljava/lang/Boolean;

    .line 142
    .line 143
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 144
    .line 145
    .line 146
    move-result p0

    .line 147
    check-cast p2, Lacwa;

    .line 148
    .line 149
    if-nez p0, :cond_4

    .line 150
    .line 151
    instance-of p0, p2, Ladcc;

    .line 152
    .line 153
    if-nez p0, :cond_4

    .line 154
    .line 155
    const/4 v1, 0x0

    .line 156
    :cond_4
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 157
    .line 158
    .line 159
    move-result-object p1

    .line 160
    goto :goto_2

    .line 161
    :pswitch_6
    check-cast p1, Lvet;

    .line 162
    .line 163
    check-cast p2, Ljava/lang/Throwable;

    .line 164
    .line 165
    const-string p0, "msg"

    .line 166
    .line 167
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget-object p0, p1, Lvet;->a:Ljava/lang/Object;

    .line 171
    .line 172
    if-nez p2, :cond_5

    .line 173
    .line 174
    new-instance p2, Ljava/util/concurrent/CancellationException;

    .line 175
    .line 176
    const-string p1, "DataStore scope was cancelled before updateData could complete"

    .line 177
    .line 178
    invoke-direct {p2, p1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    :cond_5
    check-cast p0, Ladby;

    .line 182
    .line 183
    invoke-virtual {p0, p2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 184
    .line 185
    .line 186
    sget-object p1, Lactx;->a:Lactx;

    .line 187
    .line 188
    goto :goto_2

    .line 189
    :pswitch_7
    check-cast p1, Lacwc;

    .line 190
    .line 191
    move-object p0, p2

    .line 192
    check-cast p0, Lacwa;

    .line 193
    .line 194
    if-nez p1, :cond_6

    .line 195
    .line 196
    const-string p2, "acc"

    .line 197
    .line 198
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    :cond_6
    if-nez p0, :cond_7

    .line 202
    .line 203
    const-string p2, "element"

    .line 204
    .line 205
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    :cond_7
    invoke-interface {p0}, Lacwa;->getKey()Lacwb;

    .line 209
    .line 210
    .line 211
    move-result-object p2

    .line 212
    invoke-interface {p1, p2}, Lacwc;->minusKey(Lacwb;)Lacwc;

    .line 213
    .line 214
    .line 215
    move-result-object p1

    .line 216
    sget-object p2, Lacwd;->a:Lacwd;

    .line 217
    .line 218
    if-ne p1, p2, :cond_8

    .line 219
    .line 220
    move-object p1, p0

    .line 221
    goto :goto_2

    .line 222
    :cond_8
    sget-object v0, Lacvy;->b:Lcin;

    .line 223
    .line 224
    invoke-interface {p1, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 225
    .line 226
    .line 227
    move-result-object v1

    .line 228
    check-cast v1, Lacvy;

    .line 229
    .line 230
    if-nez v1, :cond_9

    .line 231
    .line 232
    new-instance p2, Lacvw;

    .line 233
    .line 234
    invoke-direct {p2, p1, p0}, Lacvw;-><init>(Lacwc;Lacwa;)V

    .line 235
    .line 236
    .line 237
    goto :goto_1

    .line 238
    :cond_9
    invoke-interface {p1, v0}, Lacwc;->minusKey(Lacwb;)Lacwc;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    if-ne p1, p2, :cond_a

    .line 243
    .line 244
    new-instance p1, Lacvw;

    .line 245
    .line 246
    invoke-direct {p1, p0, v1}, Lacvw;-><init>(Lacwc;Lacwa;)V

    .line 247
    .line 248
    .line 249
    goto :goto_2

    .line 250
    :cond_a
    new-instance p2, Lacvw;

    .line 251
    .line 252
    new-instance v0, Lacvw;

    .line 253
    .line 254
    invoke-direct {v0, p1, p0}, Lacvw;-><init>(Lacwc;Lacwa;)V

    .line 255
    .line 256
    .line 257
    invoke-direct {p2, v0, v1}, Lacvw;-><init>(Lacwc;Lacwa;)V

    .line 258
    .line 259
    .line 260
    :cond_b
    :goto_1
    move-object p1, p2

    .line 261
    :cond_c
    :goto_2
    return-object p1

    .line 262
    nop

    .line 263
    :pswitch_data_0
    .packed-switch 0x0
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
