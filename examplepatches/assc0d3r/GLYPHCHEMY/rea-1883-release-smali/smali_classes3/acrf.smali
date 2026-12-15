.class public final Lacrf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# instance fields
.field public final a:Ladzi;

.field public final b:Lacra;

.field private final c:Lacrd;


# direct methods
.method public constructor <init>(Ladzi;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacrf;->a:Ladzi;

    .line 5
    .line 6
    new-instance v0, Lacrd;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Lacrd;-><init>(Ladzi;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lacrf;->c:Lacrd;

    .line 12
    .line 13
    new-instance p1, Lacra;

    .line 14
    .line 15
    invoke-direct {p1, v0}, Lacra;-><init>(Laeao;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lacrf;->b:Lacra;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(ISBI)Ljava/util/List;
    .locals 1

    .line 1
    iget-object v0, p0, Lacrf;->c:Lacrd;

    .line 2
    .line 3
    iput p1, v0, Lacrd;->d:I

    .line 4
    .line 5
    iput p1, v0, Lacrd;->a:I

    .line 6
    .line 7
    iput-short p2, v0, Lacrd;->e:S

    .line 8
    .line 9
    iput-byte p3, v0, Lacrd;->b:B

    .line 10
    .line 11
    iput p4, v0, Lacrd;->c:I

    .line 12
    .line 13
    :goto_0
    iget-object p1, p0, Lacrf;->b:Lacra;

    .line 14
    .line 15
    iget-object p2, p1, Lacra;->b:Ladzi;

    .line 16
    .line 17
    invoke-interface {p2}, Ladzi;->C()Z

    .line 18
    .line 19
    .line 20
    move-result p3

    .line 21
    if-nez p3, :cond_9

    .line 22
    .line 23
    invoke-interface {p2}, Ladzi;->d()B

    .line 24
    .line 25
    .line 26
    move-result p2

    .line 27
    and-int/lit16 p3, p2, 0xff

    .line 28
    .line 29
    const/16 p4, 0x80

    .line 30
    .line 31
    if-eq p3, p4, :cond_8

    .line 32
    .line 33
    and-int/lit16 v0, p2, 0x80

    .line 34
    .line 35
    if-ne v0, p4, :cond_2

    .line 36
    .line 37
    const/16 p2, 0x7f

    .line 38
    .line 39
    invoke-virtual {p1, p3, p2}, Lacra;->b(II)I

    .line 40
    .line 41
    .line 42
    move-result p2

    .line 43
    add-int/lit8 p3, p2, -0x1

    .line 44
    .line 45
    invoke-static {p3}, Lacra;->g(I)Z

    .line 46
    .line 47
    .line 48
    move-result p4

    .line 49
    if-eqz p4, :cond_0

    .line 50
    .line 51
    sget-object p2, Lacrc;->b:[Lacqz;

    .line 52
    .line 53
    aget-object p2, p2, p3

    .line 54
    .line 55
    iget-object p1, p1, Lacra;->a:Ljava/util/List;

    .line 56
    .line 57
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    goto/16 :goto_1

    .line 61
    .line 62
    :cond_0
    sget-object p3, Lacrc;->b:[Lacqz;

    .line 63
    .line 64
    array-length p3, p3

    .line 65
    add-int/lit8 p3, p2, -0x3e

    .line 66
    .line 67
    invoke-virtual {p1, p3}, Lacra;->a(I)I

    .line 68
    .line 69
    .line 70
    move-result p3

    .line 71
    if-ltz p3, :cond_1

    .line 72
    .line 73
    iget-object p4, p1, Lacra;->e:[Lacqz;

    .line 74
    .line 75
    array-length v0, p4

    .line 76
    add-int/lit8 v0, v0, -0x1

    .line 77
    .line 78
    if-gt p3, v0, :cond_1

    .line 79
    .line 80
    iget-object p1, p1, Lacra;->a:Ljava/util/List;

    .line 81
    .line 82
    aget-object p2, p4, p3

    .line 83
    .line 84
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    goto/16 :goto_1

    .line 88
    .line 89
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 90
    .line 91
    new-instance p1, Ljava/lang/StringBuilder;

    .line 92
    .line 93
    const-string p3, "Header index too large "

    .line 94
    .line 95
    invoke-direct {p1, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_2
    const/16 p4, 0x40

    .line 110
    .line 111
    if-ne p3, p4, :cond_3

    .line 112
    .line 113
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 114
    .line 115
    .line 116
    move-result-object p2

    .line 117
    invoke-static {p2}, Lacrc;->a(Ladzj;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 121
    .line 122
    .line 123
    move-result-object p3

    .line 124
    new-instance p4, Lacqz;

    .line 125
    .line 126
    invoke-direct {p4, p2, p3}, Lacqz;-><init>(Ladzj;Ladzj;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p1, p4}, Lacra;->f(Lacqz;)V

    .line 130
    .line 131
    .line 132
    goto/16 :goto_1

    .line 133
    .line 134
    :cond_3
    and-int/lit8 v0, p2, 0x40

    .line 135
    .line 136
    if-ne v0, p4, :cond_4

    .line 137
    .line 138
    const/16 p2, 0x3f

    .line 139
    .line 140
    invoke-virtual {p1, p3, p2}, Lacra;->b(II)I

    .line 141
    .line 142
    .line 143
    move-result p2

    .line 144
    add-int/lit8 p2, p2, -0x1

    .line 145
    .line 146
    invoke-virtual {p1, p2}, Lacra;->c(I)Ladzj;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 151
    .line 152
    .line 153
    move-result-object p3

    .line 154
    new-instance p4, Lacqz;

    .line 155
    .line 156
    invoke-direct {p4, p2, p3}, Lacqz;-><init>(Ladzj;Ladzj;)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {p1, p4}, Lacra;->f(Lacqz;)V

    .line 160
    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_4
    and-int/lit8 p2, p2, 0x20

    .line 164
    .line 165
    const/16 p4, 0x20

    .line 166
    .line 167
    if-ne p2, p4, :cond_6

    .line 168
    .line 169
    const/16 p2, 0x1f

    .line 170
    .line 171
    invoke-virtual {p1, p3, p2}, Lacra;->b(II)I

    .line 172
    .line 173
    .line 174
    move-result p2

    .line 175
    iput p2, p1, Lacra;->d:I

    .line 176
    .line 177
    if-ltz p2, :cond_5

    .line 178
    .line 179
    iget p3, p1, Lacra;->c:I

    .line 180
    .line 181
    if-gt p2, p3, :cond_5

    .line 182
    .line 183
    invoke-virtual {p1}, Lacra;->e()V

    .line 184
    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_5
    new-instance p0, Ljava/io/IOException;

    .line 188
    .line 189
    const-string p1, "Invalid dynamic table size update "

    .line 190
    .line 191
    invoke-static {p2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    throw p0

    .line 199
    :cond_6
    const/16 p2, 0x10

    .line 200
    .line 201
    if-eq p3, p2, :cond_7

    .line 202
    .line 203
    if-eqz p3, :cond_7

    .line 204
    .line 205
    const/16 p2, 0xf

    .line 206
    .line 207
    invoke-virtual {p1, p3, p2}, Lacra;->b(II)I

    .line 208
    .line 209
    .line 210
    move-result p2

    .line 211
    add-int/lit8 p2, p2, -0x1

    .line 212
    .line 213
    invoke-virtual {p1, p2}, Lacra;->c(I)Ladzj;

    .line 214
    .line 215
    .line 216
    move-result-object p2

    .line 217
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 218
    .line 219
    .line 220
    move-result-object p3

    .line 221
    iget-object p1, p1, Lacra;->a:Ljava/util/List;

    .line 222
    .line 223
    new-instance p4, Lacqz;

    .line 224
    .line 225
    invoke-direct {p4, p2, p3}, Lacqz;-><init>(Ladzj;Ladzj;)V

    .line 226
    .line 227
    .line 228
    invoke-interface {p1, p4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :cond_7
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 233
    .line 234
    .line 235
    move-result-object p2

    .line 236
    invoke-static {p2}, Lacrc;->a(Ladzj;)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {p1}, Lacra;->d()Ladzj;

    .line 240
    .line 241
    .line 242
    move-result-object p3

    .line 243
    iget-object p1, p1, Lacra;->a:Ljava/util/List;

    .line 244
    .line 245
    new-instance p4, Lacqz;

    .line 246
    .line 247
    invoke-direct {p4, p2, p3}, Lacqz;-><init>(Ladzj;Ladzj;)V

    .line 248
    .line 249
    .line 250
    invoke-interface {p1, p4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    :goto_1
    goto/16 :goto_0

    .line 254
    .line 255
    :cond_8
    new-instance p0, Ljava/io/IOException;

    .line 256
    .line 257
    const-string p1, "index == 0"

    .line 258
    .line 259
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    throw p0

    .line 263
    :cond_9
    iget-object p0, p1, Lacra;->a:Ljava/util/List;

    .line 264
    .line 265
    new-instance p1, Ljava/util/ArrayList;

    .line 266
    .line 267
    invoke-direct {p1, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 268
    .line 269
    .line 270
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 271
    .line 272
    .line 273
    return-object p1
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lacrf;->a:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->f()I

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ladzi;->d()B

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lacrf;->a:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
