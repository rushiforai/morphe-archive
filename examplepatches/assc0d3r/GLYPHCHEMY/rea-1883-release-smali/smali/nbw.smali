.class public final Lnbw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnbw;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lnbw;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lnbw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_b

    .line 5
    .line 6
    const-string v2, "call to \'resume\' before \'invoke\' with coroutine"

    .line 7
    .line 8
    const/high16 v3, -0x80000000

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    if-eq v0, v1, :cond_7

    .line 12
    .line 13
    instance-of v0, p2, Ladhq;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    move-object v0, p2

    .line 18
    check-cast v0, Ladhq;

    .line 19
    .line 20
    iget v5, v0, Ladhq;->b:I

    .line 21
    .line 22
    and-int v6, v5, v3

    .line 23
    .line 24
    if-eqz v6, :cond_0

    .line 25
    .line 26
    sub-int/2addr v5, v3

    .line 27
    iput v5, v0, Ladhq;->b:I

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v0, Ladhq;

    .line 31
    .line 32
    invoke-direct {v0, p0, p2}, Ladhq;-><init>(Lnbw;Lacvx;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    iget-object p2, v0, Ladhq;->a:Ljava/lang/Object;

    .line 36
    .line 37
    sget-object v5, Lacwf;->a:Lacwf;

    .line 38
    .line 39
    iget v3, v0, Ladhq;->b:I

    .line 40
    .line 41
    const/4 v6, 0x0

    .line 42
    const/4 v7, 0x2

    .line 43
    if-eqz v3, :cond_3

    .line 44
    .line 45
    if-eq v3, v1, :cond_2

    .line 46
    .line 47
    if-ne v3, v7, :cond_1

    .line 48
    .line 49
    iget-wide v2, v0, Ladhq;->e:J

    .line 50
    .line 51
    iget-object p1, v0, Ladhq;->d:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v8, v0, Ladhq;->c:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    goto :goto_3

    .line 59
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :cond_2
    iget p1, v0, Ladhq;->f:I

    .line 66
    .line 67
    iget-wide v2, v0, Ladhq;->e:J

    .line 68
    .line 69
    iget-object p1, v0, Ladhq;->c:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    goto :goto_2

    .line 75
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    const-wide/16 v2, 0x0

    .line 79
    .line 80
    :goto_1
    iput-object p1, v0, Ladhq;->c:Ljava/lang/Object;

    .line 81
    .line 82
    iput-object v4, v0, Ladhq;->d:Ljava/lang/Object;

    .line 83
    .line 84
    iput-wide v2, v0, Ladhq;->e:J

    .line 85
    .line 86
    iput v6, v0, Ladhq;->f:I

    .line 87
    .line 88
    iput v1, v0, Ladhq;->b:I

    .line 89
    .line 90
    iget-object p2, p0, Lnbw;->a:Ljava/lang/Object;

    .line 91
    .line 92
    invoke-static {p2, p1, v0}, Lacyo;->aJ(Ladhd;Ladhe;Lacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p2

    .line 96
    if-eq p2, v5, :cond_c

    .line 97
    .line 98
    :goto_2
    move-object v8, p1

    .line 99
    move-object p1, p2

    .line 100
    check-cast p1, Ljava/lang/Throwable;

    .line 101
    .line 102
    if-eqz p1, :cond_5

    .line 103
    .line 104
    new-instance p2, Ljava/lang/Long;

    .line 105
    .line 106
    invoke-direct {p2, v2, v3}, Ljava/lang/Long;-><init>(J)V

    .line 107
    .line 108
    .line 109
    iput-object v8, v0, Ladhq;->c:Ljava/lang/Object;

    .line 110
    .line 111
    iput-object p1, v0, Ladhq;->d:Ljava/lang/Object;

    .line 112
    .line 113
    iput-wide v2, v0, Ladhq;->e:J

    .line 114
    .line 115
    iput v7, v0, Ladhq;->b:I

    .line 116
    .line 117
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 118
    .line 119
    .line 120
    move-result-wide v9

    .line 121
    new-instance p2, Lcxl;

    .line 122
    .line 123
    invoke-direct {p2, v0}, Lcxl;-><init>(Lacvx;)V

    .line 124
    .line 125
    .line 126
    iput-object p1, p2, Lcxl;->b:Ljava/lang/Object;

    .line 127
    .line 128
    iput-wide v9, p2, Lcxl;->c:J

    .line 129
    .line 130
    sget-object v9, Lactx;->a:Lactx;

    .line 131
    .line 132
    invoke-virtual {p2, v9}, Lcxl;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p2

    .line 136
    if-eq p2, v5, :cond_c

    .line 137
    .line 138
    :goto_3
    check-cast p2, Ljava/lang/Boolean;

    .line 139
    .line 140
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 141
    .line 142
    .line 143
    move-result p2

    .line 144
    if-eqz p2, :cond_4

    .line 145
    .line 146
    const-wide/16 p1, 0x1

    .line 147
    .line 148
    add-long/2addr v2, p1

    .line 149
    move p2, v1

    .line 150
    goto :goto_4

    .line 151
    :cond_4
    check-cast p1, Ljava/lang/Throwable;

    .line 152
    .line 153
    throw p1

    .line 154
    :cond_5
    move p2, v6

    .line 155
    :goto_4
    move-object p1, v8

    .line 156
    if-nez p2, :cond_6

    .line 157
    .line 158
    sget-object v5, Lactx;->a:Lactx;

    .line 159
    .line 160
    goto :goto_7

    .line 161
    :cond_6
    goto :goto_1

    .line 162
    :cond_7
    instance-of v0, p2, Lczg;

    .line 163
    .line 164
    if-eqz v0, :cond_8

    .line 165
    .line 166
    move-object v0, p2

    .line 167
    check-cast v0, Lczg;

    .line 168
    .line 169
    iget v5, v0, Lczg;->b:I

    .line 170
    .line 171
    and-int v6, v5, v3

    .line 172
    .line 173
    if-eqz v6, :cond_8

    .line 174
    .line 175
    sub-int/2addr v5, v3

    .line 176
    iput v5, v0, Lczg;->b:I

    .line 177
    .line 178
    goto :goto_5

    .line 179
    :cond_8
    new-instance v0, Lczg;

    .line 180
    .line 181
    invoke-direct {v0, p0, p2}, Lczg;-><init>(Lnbw;Lacvx;)V

    .line 182
    .line 183
    .line 184
    :goto_5
    iget-object p2, v0, Lczg;->a:Ljava/lang/Object;

    .line 185
    .line 186
    sget-object v5, Lacwf;->a:Lacwf;

    .line 187
    .line 188
    iget v3, v0, Lczg;->b:I

    .line 189
    .line 190
    if-eqz v3, :cond_a

    .line 191
    .line 192
    if-ne v3, v1, :cond_9

    .line 193
    .line 194
    iget-object p0, v0, Lczg;->e:Ljava/lang/Object;

    .line 195
    .line 196
    iget-object p0, v0, Lczg;->d:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object p0, v0, Lczg;->c:Ljava/lang/Object;

    .line 199
    .line 200
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    goto :goto_6

    .line 204
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 205
    .line 206
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    throw p0

    .line 210
    :cond_a
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    iget-object p0, p0, Lnbw;->a:Ljava/lang/Object;

    .line 214
    .line 215
    new-instance p2, Lczh;

    .line 216
    .line 217
    check-cast p0, [Ladhd;

    .line 218
    .line 219
    invoke-direct {p2, p0}, Lczh;-><init>([Ladhd;)V

    .line 220
    .line 221
    .line 222
    new-instance v2, Lczi;

    .line 223
    .line 224
    invoke-direct {v2, v4}, Lczi;-><init>(Lacvx;)V

    .line 225
    .line 226
    .line 227
    iput-object v4, v0, Lczg;->c:Ljava/lang/Object;

    .line 228
    .line 229
    iput-object v4, v0, Lczg;->d:Ljava/lang/Object;

    .line 230
    .line 231
    iput-object v4, v0, Lczg;->e:Ljava/lang/Object;

    .line 232
    .line 233
    iput v1, v0, Lczg;->b:I

    .line 234
    .line 235
    invoke-static {p1, p0, p2, v2, v0}, Lacyz;->w(Ladhe;[Ladhd;Lacxh;Lacxx;Lacvx;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    if-eq p0, v5, :cond_c

    .line 240
    .line 241
    :goto_6
    sget-object v5, Lactx;->a:Lactx;

    .line 242
    .line 243
    goto :goto_7

    .line 244
    :cond_b
    new-instance v0, Ladia;

    .line 245
    .line 246
    invoke-direct {v0, p1, v1}, Ladia;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    iget-object p0, p0, Lnbw;->a:Ljava/lang/Object;

    .line 250
    .line 251
    invoke-interface {p0, v0, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v5

    .line 255
    sget-object p0, Lacwf;->a:Lacwf;

    .line 256
    .line 257
    if-eq v5, p0, :cond_c

    .line 258
    .line 259
    sget-object v5, Lactx;->a:Lactx;

    .line 260
    .line 261
    :cond_c
    :goto_7
    return-object v5
.end method
