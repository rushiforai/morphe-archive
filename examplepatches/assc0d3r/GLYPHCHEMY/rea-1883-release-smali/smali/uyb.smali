.class public final Luyb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lutm;


# instance fields
.field private final a:Lactd;


# direct methods
.method public constructor <init>(Lactd;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Luyb;->a:Lactd;

    .line 10
    .line 11
    return-void
.end method

.method private static b(Laawz;I)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 3
    .line 4
    check-cast v1, Ladoz;

    .line 5
    .line 6
    iget-object v1, v1, Ladoz;->q:Laaxu;

    .line 7
    .line 8
    invoke-interface {v1}, Laaxu;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-ge v0, v1, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Laawz;->cW(I)Ladoy;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iget v2, v1, Ladoy;->c:I

    .line 19
    .line 20
    if-ne v2, p1, :cond_0

    .line 21
    .line 22
    iget v1, v1, Ladoy;->b:I

    .line 23
    .line 24
    and-int/lit8 v1, v1, 0x2

    .line 25
    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    const/4 v0, -0x1

    .line 32
    :cond_2
    return v0
.end method


# virtual methods
.method public final a(Lutd;Laawz;)V
    .locals 7

    .line 1
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Ladoz;

    .line 4
    .line 5
    iget v0, v0, Ladoz;->b:I

    .line 6
    .line 7
    and-int/lit16 v0, v0, 0x200

    .line 8
    .line 9
    if-eqz v0, :cond_7

    .line 10
    .line 11
    iget-object p0, p0, Luyb;->a:Lactd;

    .line 12
    .line 13
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_7

    .line 24
    .line 25
    iget-object p0, p1, Lutd;->e:Laaxu;

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_7

    .line 36
    .line 37
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lusz;

    .line 42
    .line 43
    iget v0, p1, Lusz;->b:I

    .line 44
    .line 45
    const/4 v1, 0x5

    .line 46
    if-ne v0, v1, :cond_6

    .line 47
    .line 48
    iget-object p1, p1, Lusz;->c:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p1, Lusy;

    .line 51
    .line 52
    iget v0, p1, Lusy;->b:I

    .line 53
    .line 54
    and-int/lit8 v1, v0, 0x8

    .line 55
    .line 56
    const-string v2, "Could not find started CUI with ID %d"

    .line 57
    .line 58
    const-string v3, "maybeAddCuis"

    .line 59
    .line 60
    const-string v4, "com/google/android/libraries/performance/primes/metrics/cui/FlightRecorderCuiListener"

    .line 61
    .line 62
    const/4 v5, 0x1

    .line 63
    const-string v6, "FlightRecorderCuiListener.java"

    .line 64
    .line 65
    if-eqz v1, :cond_1

    .line 66
    .line 67
    iget v0, p1, Lusy;->c:I

    .line 68
    .line 69
    invoke-static {p2, v0}, Luyb;->b(Laawz;I)I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-gez v0, :cond_0

    .line 74
    .line 75
    sget-object v0, Lusp;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lxhd;

    .line 82
    .line 83
    const/16 v1, 0x8b

    .line 84
    .line 85
    invoke-interface {v0, v4, v3, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Lxhd;

    .line 90
    .line 91
    iget p1, p1, Lusy;->c:I

    .line 92
    .line 93
    invoke-interface {v0, v2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    goto/16 :goto_1

    .line 97
    .line 98
    :cond_0
    invoke-virtual {p2, v0}, Laawz;->cW(I)Ladoy;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    iget p1, p1, Lusy;->f:I

    .line 107
    .line 108
    invoke-virtual {v1}, Laawz;->O()V

    .line 109
    .line 110
    .line 111
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 112
    .line 113
    check-cast v2, Ladoy;

    .line 114
    .line 115
    iget v3, v2, Ladoy;->b:I

    .line 116
    .line 117
    or-int/2addr v3, v5

    .line 118
    iput v3, v2, Ladoy;->b:I

    .line 119
    .line 120
    iput p1, v2, Ladoy;->c:I

    .line 121
    .line 122
    invoke-virtual {p2, v0, v1}, Laawz;->cX(ILaawz;)V

    .line 123
    .line 124
    .line 125
    goto/16 :goto_1

    .line 126
    .line 127
    :cond_1
    and-int/lit8 v0, v0, 0x2

    .line 128
    .line 129
    if-eqz v0, :cond_5

    .line 130
    .line 131
    iget v0, p1, Lusy;->c:I

    .line 132
    .line 133
    invoke-static {p2, v0}, Luyb;->b(Laawz;I)I

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-gez v0, :cond_2

    .line 138
    .line 139
    sget-object v0, Lusp;->a:Lxhg;

    .line 140
    .line 141
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lxhd;

    .line 146
    .line 147
    const/16 v1, 0x99

    .line 148
    .line 149
    invoke-interface {v0, v4, v3, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, Lxhd;

    .line 154
    .line 155
    iget p1, p1, Lusy;->c:I

    .line 156
    .line 157
    invoke-interface {v0, v2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 158
    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_2
    invoke-virtual {p2, v0}, Laawz;->cW(I)Ladoy;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    iget-object v2, p1, Lusy;->d:Laawq;

    .line 170
    .line 171
    if-nez v2, :cond_3

    .line 172
    .line 173
    sget-object v2, Laawq;->a:Laawq;

    .line 174
    .line 175
    :cond_3
    invoke-virtual {v1}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast v3, Ladoy;

    .line 181
    .line 182
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iput-object v2, v3, Ladoy;->d:Laawq;

    .line 186
    .line 187
    iget v2, v3, Ladoy;->b:I

    .line 188
    .line 189
    or-int/lit8 v2, v2, 0x2

    .line 190
    .line 191
    iput v2, v3, Ladoy;->b:I

    .line 192
    .line 193
    iget p1, p1, Lusy;->e:I

    .line 194
    .line 195
    invoke-static {p1}, La;->ay(I)I

    .line 196
    .line 197
    .line 198
    move-result p1

    .line 199
    if-eqz p1, :cond_4

    .line 200
    .line 201
    move v5, p1

    .line 202
    :cond_4
    invoke-virtual {v1}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast p1, Ladoy;

    .line 208
    .line 209
    add-int/lit8 v5, v5, -0x1

    .line 210
    .line 211
    iput v5, p1, Ladoy;->e:I

    .line 212
    .line 213
    iget v2, p1, Ladoy;->b:I

    .line 214
    .line 215
    or-int/lit8 v2, v2, 0x4

    .line 216
    .line 217
    iput v2, p1, Ladoy;->b:I

    .line 218
    .line 219
    invoke-virtual {p2, v0, v1}, Laawz;->cX(ILaawz;)V

    .line 220
    .line 221
    .line 222
    goto :goto_1

    .line 223
    :cond_5
    sget-object v0, Ladoy;->a:Ladoy;

    .line 224
    .line 225
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    iget p1, p1, Lusy;->c:I

    .line 230
    .line 231
    invoke-virtual {v0}, Laawz;->O()V

    .line 232
    .line 233
    .line 234
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 235
    .line 236
    check-cast v1, Ladoy;

    .line 237
    .line 238
    iget v2, v1, Ladoy;->b:I

    .line 239
    .line 240
    or-int/2addr v2, v5

    .line 241
    iput v2, v1, Ladoy;->b:I

    .line 242
    .line 243
    iput p1, v1, Ladoy;->c:I

    .line 244
    .line 245
    invoke-virtual {p2}, Laawz;->O()V

    .line 246
    .line 247
    .line 248
    iget-object p1, p2, Laawz;->b:Laaxe;

    .line 249
    .line 250
    check-cast p1, Ladoz;

    .line 251
    .line 252
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    check-cast v0, Ladoy;

    .line 257
    .line 258
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    invoke-virtual {p1}, Ladoz;->b()V

    .line 262
    .line 263
    .line 264
    iget-object p1, p1, Ladoz;->q:Laaxu;

    .line 265
    .line 266
    invoke-interface {p1, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    :cond_6
    :goto_1
    goto/16 :goto_0

    .line 270
    .line 271
    :cond_7
    return-void
.end method
