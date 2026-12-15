.class public final Lrdo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;
.implements Ljava/lang/AutoCloseable;


# instance fields
.field private final a:Landroid/database/Cursor;


# direct methods
.method public constructor <init>(Landroid/database/Cursor;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrdo;->a:Landroid/database/Cursor;

    .line 5
    .line 6
    invoke-interface {p1}, Landroid/database/Cursor;->moveToFirst()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    move v0, p0

    .line 14
    :goto_0
    invoke-interface {p1}, Landroid/database/Cursor;->getColumnCount()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-ge v0, v1, :cond_1

    .line 19
    .line 20
    invoke-interface {p1, v0}, Landroid/database/Cursor;->getType(I)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    add-int/lit8 v0, v0, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 30
    .line 31
    invoke-interface {p1, v0}, Landroid/database/Cursor;->getColumnName(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const/4 v0, 0x1

    .line 36
    new-array v0, v0, [Ljava/lang/Object;

    .line 37
    .line 38
    aput-object p1, v0, p0

    .line 39
    .line 40
    const-string p0, "Value of column \'%s\' is null. Consider IFNULL function."

    .line 41
    .line 42
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw v1

    .line 50
    :cond_1
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrdo;->a:Landroid/database/Cursor;

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/database/Cursor;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final hasNext()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lrdo;->a:Landroid/database/Cursor;

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/database/Cursor;->isAfterLast()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Landroid/database/Cursor;->isClosed()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final bridge synthetic next()Ljava/lang/Object;
    .locals 8

    .line 1
    invoke-virtual {p0}, Lrdo;->hasNext()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    iget-object p0, p0, Lrdo;->a:Landroid/database/Cursor;

    .line 8
    .line 9
    sget-object v0, Laeiu;->a:Laeiu;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x0

    .line 16
    move v2, v1

    .line 17
    :goto_0
    invoke-interface {p0}, Landroid/database/Cursor;->getColumnCount()I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const/4 v4, 0x1

    .line 22
    if-ge v2, v3, :cond_4

    .line 23
    .line 24
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getColumnName(I)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getType(I)I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    const/4 v6, 0x2

    .line 33
    if-ne v5, v6, :cond_0

    .line 34
    .line 35
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getFloat(I)F

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    sget-object v5, Laeir;->a:Laeir;

    .line 40
    .line 41
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    sget-object v7, Laeiv;->a:Laeiv;

    .line 46
    .line 47
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-virtual {v7, v4}, Laawz;->df(F)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    check-cast v4, Laeiv;

    .line 59
    .line 60
    invoke-virtual {v5}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast v7, Laeir;

    .line 66
    .line 67
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iput-object v4, v7, Laeir;->c:Ljava/lang/Object;

    .line 71
    .line 72
    iput v6, v7, Laeir;->b:I

    .line 73
    .line 74
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    check-cast v4, Laeir;

    .line 79
    .line 80
    invoke-virtual {v0, v3, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_0
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getType(I)I

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    if-ne v5, v4, :cond_1

    .line 89
    .line 90
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getLong(I)J

    .line 91
    .line 92
    .line 93
    move-result-wide v4

    .line 94
    invoke-static {v4, v5}, Lnrp;->aa(J)Laeir;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-virtual {v0, v3, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_1
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getType(I)I

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    const/4 v6, 0x3

    .line 107
    if-ne v5, v6, :cond_2

    .line 108
    .line 109
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    invoke-static {v4}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    invoke-static {v4}, Lnrp;->X(Ljava/lang/String;)Laeir;

    .line 118
    .line 119
    .line 120
    move-result-object v4

    .line 121
    invoke-virtual {v0, v3, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_2
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getType(I)I

    .line 126
    .line 127
    .line 128
    move-result v5

    .line 129
    const/4 v6, 0x4

    .line 130
    if-ne v5, v6, :cond_3

    .line 131
    .line 132
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getBlob(I)[B

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    sget-object v6, Laeir;->a:Laeir;

    .line 137
    .line 138
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    sget-object v7, Laeio;->a:Laeio;

    .line 143
    .line 144
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 145
    .line 146
    .line 147
    move-result-object v7

    .line 148
    invoke-static {v5}, Laawg;->s([B)Laawg;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    invoke-virtual {v7, v5}, Laawz;->dd(Laawg;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 156
    .line 157
    .line 158
    move-result-object v5

    .line 159
    check-cast v5, Laeio;

    .line 160
    .line 161
    invoke-virtual {v6}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v7, Laeir;

    .line 167
    .line 168
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    iput-object v5, v7, Laeir;->c:Ljava/lang/Object;

    .line 172
    .line 173
    iput v4, v7, Laeir;->b:I

    .line 174
    .line 175
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 176
    .line 177
    .line 178
    move-result-object v4

    .line 179
    check-cast v4, Laeir;

    .line 180
    .line 181
    invoke-virtual {v0, v3, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 182
    .line 183
    .line 184
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 185
    .line 186
    goto/16 :goto_0

    .line 187
    .line 188
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 189
    .line 190
    invoke-interface {p0, v2}, Landroid/database/Cursor;->getType(I)I

    .line 191
    .line 192
    .line 193
    move-result p0

    .line 194
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    new-array v2, v4, [Ljava/lang/Object;

    .line 199
    .line 200
    aput-object p0, v2, v1

    .line 201
    .line 202
    const-string p0, "%s not supported."

    .line 203
    .line 204
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    throw v0

    .line 212
    :cond_4
    sget-object v1, Laeip;->a:Laeip;

    .line 213
    .line 214
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    invoke-virtual {v1}, Laawz;->O()V

    .line 219
    .line 220
    .line 221
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 222
    .line 223
    check-cast v2, Laeip;

    .line 224
    .line 225
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    check-cast v0, Laeiu;

    .line 230
    .line 231
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    iput-object v0, v2, Laeip;->c:Laeiu;

    .line 235
    .line 236
    iget v0, v2, Laeip;->b:I

    .line 237
    .line 238
    or-int/2addr v0, v4

    .line 239
    iput v0, v2, Laeip;->b:I

    .line 240
    .line 241
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    check-cast v0, Laeip;

    .line 246
    .line 247
    invoke-interface {p0}, Landroid/database/Cursor;->moveToNext()Z

    .line 248
    .line 249
    .line 250
    return-object v0

    .line 251
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 252
    .line 253
    const-string v0, "It does not have available example data."

    .line 254
    .line 255
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    throw p0
.end method
