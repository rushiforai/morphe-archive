.class public final Lj$/time/zone/d;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field private static final serialVersionUID:J = 0x5f9acf201199524bL


# instance fields
.field public final a:Lj$/time/j;

.field public final b:B

.field public final c:Lj$/time/DayOfWeek;

.field public final d:Lj$/time/i;

.field public final e:Z

.field public final f:Lj$/time/zone/c;

.field public final g:Lj$/time/ZoneOffset;

.field public final h:Lj$/time/ZoneOffset;

.field public final i:Lj$/time/ZoneOffset;


# direct methods
.method public constructor <init>(Lj$/time/j;ILj$/time/DayOfWeek;Lj$/time/i;ZLj$/time/zone/c;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 5
    .line 6
    int-to-byte p1, p2

    .line 7
    iput-byte p1, p0, Lj$/time/zone/d;->b:B

    .line 8
    .line 9
    iput-object p3, p0, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 10
    .line 11
    iput-object p4, p0, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 12
    .line 13
    iput-boolean p5, p0, Lj$/time/zone/d;->e:Z

    .line 14
    .line 15
    iput-object p6, p0, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 16
    .line 17
    iput-object p7, p0, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 18
    .line 19
    iput-object p8, p0, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 20
    .line 21
    iput-object p9, p0, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 22
    .line 23
    return-void
.end method

.method public static a(Ljava/io/ObjectInput;)Lj$/time/zone/d;
    .locals 17

    .line 1
    invoke-interface/range {p0 .. p0}, Ljava/io/DataInput;->readInt()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    ushr-int/lit8 v1, v0, 0x1c

    .line 6
    .line 7
    invoke-static {v1}, Lj$/time/j;->G(I)Lj$/time/j;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/high16 v1, 0xfc00000

    .line 12
    .line 13
    and-int/2addr v1, v0

    .line 14
    ushr-int/lit8 v1, v1, 0x16

    .line 15
    .line 16
    add-int/lit8 v3, v1, -0x20

    .line 17
    .line 18
    const/high16 v1, 0x380000

    .line 19
    .line 20
    and-int/2addr v1, v0

    .line 21
    ushr-int/lit8 v1, v1, 0x13

    .line 22
    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {v1}, Lj$/time/DayOfWeek;->D(I)Lj$/time/DayOfWeek;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :goto_0
    const v5, 0x7c000

    .line 32
    .line 33
    .line 34
    and-int/2addr v5, v0

    .line 35
    ushr-int/lit8 v5, v5, 0xe

    .line 36
    .line 37
    invoke-static {}, Lj$/time/zone/c;->values()[Lj$/time/zone/c;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    and-int/lit16 v7, v0, 0x3000

    .line 42
    .line 43
    ushr-int/lit8 v7, v7, 0xc

    .line 44
    .line 45
    aget-object v7, v6, v7

    .line 46
    .line 47
    and-int/lit16 v6, v0, 0xff0

    .line 48
    .line 49
    ushr-int/lit8 v6, v6, 0x4

    .line 50
    .line 51
    and-int/lit8 v8, v0, 0xc

    .line 52
    .line 53
    ushr-int/lit8 v8, v8, 0x2

    .line 54
    .line 55
    const/4 v9, 0x3

    .line 56
    and-int/2addr v0, v9

    .line 57
    const/16 v10, 0x1f

    .line 58
    .line 59
    const/4 v11, 0x0

    .line 60
    if-ne v5, v10, :cond_1

    .line 61
    .line 62
    invoke-interface/range {p0 .. p0}, Ljava/io/DataInput;->readInt()I

    .line 63
    .line 64
    .line 65
    move-result v12

    .line 66
    int-to-long v12, v12

    .line 67
    sget-object v14, Lj$/time/i;->e:Lj$/time/i;

    .line 68
    .line 69
    sget-object v14, Lj$/time/temporal/a;->SECOND_OF_DAY:Lj$/time/temporal/a;

    .line 70
    .line 71
    invoke-virtual {v14, v12, v13}, Lj$/time/temporal/a;->v(J)V

    .line 72
    .line 73
    .line 74
    const-wide/16 v14, 0xe10

    .line 75
    .line 76
    div-long v14, v12, v14

    .line 77
    .line 78
    long-to-int v14, v14

    .line 79
    mul-int/lit16 v15, v14, 0xe10

    .line 80
    .line 81
    move/from16 v16, v5

    .line 82
    .line 83
    int-to-long v4, v15

    .line 84
    sub-long/2addr v12, v4

    .line 85
    const-wide/16 v4, 0x3c

    .line 86
    .line 87
    div-long v4, v12, v4

    .line 88
    .line 89
    long-to-int v4, v4

    .line 90
    mul-int/lit8 v5, v4, 0x3c

    .line 91
    .line 92
    int-to-long v9, v5

    .line 93
    sub-long/2addr v12, v9

    .line 94
    long-to-int v5, v12

    .line 95
    invoke-static {v14, v4, v5, v11}, Lj$/time/i;->E(IIII)Lj$/time/i;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    goto :goto_1

    .line 100
    :cond_1
    move/from16 v16, v5

    .line 101
    .line 102
    rem-int/lit8 v5, v16, 0x18

    .line 103
    .line 104
    sget-object v4, Lj$/time/i;->e:Lj$/time/i;

    .line 105
    .line 106
    sget-object v4, Lj$/time/temporal/a;->HOUR_OF_DAY:Lj$/time/temporal/a;

    .line 107
    .line 108
    int-to-long v9, v5

    .line 109
    invoke-virtual {v4, v9, v10}, Lj$/time/temporal/a;->v(J)V

    .line 110
    .line 111
    .line 112
    sget-object v4, Lj$/time/i;->h:[Lj$/time/i;

    .line 113
    .line 114
    aget-object v4, v4, v5

    .line 115
    .line 116
    :goto_1
    move-object v5, v4

    .line 117
    const/16 v4, 0xff

    .line 118
    .line 119
    if-ne v6, v4, :cond_2

    .line 120
    .line 121
    invoke-interface/range {p0 .. p0}, Ljava/io/DataInput;->readInt()I

    .line 122
    .line 123
    .line 124
    move-result v4

    .line 125
    invoke-static {v4}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    goto :goto_2

    .line 130
    :cond_2
    add-int/lit8 v6, v6, -0x80

    .line 131
    .line 132
    mul-int/lit16 v6, v6, 0x384

    .line 133
    .line 134
    invoke-static {v6}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    :goto_2
    const/4 v15, 0x3

    .line 139
    if-ne v8, v15, :cond_3

    .line 140
    .line 141
    invoke-interface/range {p0 .. p0}, Ljava/io/DataInput;->readInt()I

    .line 142
    .line 143
    .line 144
    move-result v6

    .line 145
    invoke-static {v6}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 146
    .line 147
    .line 148
    move-result-object v6

    .line 149
    goto :goto_3

    .line 150
    :cond_3
    invoke-virtual {v4}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 151
    .line 152
    .line 153
    move-result v6

    .line 154
    mul-int/lit16 v8, v8, 0x708

    .line 155
    .line 156
    add-int/2addr v8, v6

    .line 157
    invoke-static {v8}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    :goto_3
    move-object v9, v6

    .line 162
    if-ne v0, v15, :cond_4

    .line 163
    .line 164
    invoke-interface/range {p0 .. p0}, Ljava/io/DataInput;->readInt()I

    .line 165
    .line 166
    .line 167
    move-result v0

    .line 168
    goto :goto_4

    .line 169
    :cond_4
    invoke-virtual {v4}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 170
    .line 171
    .line 172
    move-result v6

    .line 173
    mul-int/lit16 v0, v0, 0x708

    .line 174
    .line 175
    add-int/2addr v0, v6

    .line 176
    :goto_4
    invoke-static {v0}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    move-object v10, v0

    .line 181
    const/16 v0, 0x18

    .line 182
    .line 183
    move/from16 v6, v16

    .line 184
    .line 185
    if-ne v6, v0, :cond_5

    .line 186
    .line 187
    const/4 v11, 0x1

    .line 188
    :cond_5
    move v6, v11

    .line 189
    const-string v0, "month"

    .line 190
    .line 191
    invoke-static {v2, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    const-string v0, "time"

    .line 195
    .line 196
    invoke-static {v5, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    const-string v0, "timeDefnition"

    .line 200
    .line 201
    invoke-static {v7, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    const-string v0, "standardOffset"

    .line 205
    .line 206
    invoke-static {v4, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    const-string v0, "offsetBefore"

    .line 210
    .line 211
    invoke-static {v9, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    const-string v0, "offsetAfter"

    .line 215
    .line 216
    invoke-static {v10, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    const/16 v0, -0x1c

    .line 220
    .line 221
    if-lt v3, v0, :cond_8

    .line 222
    .line 223
    const/16 v0, 0x1f

    .line 224
    .line 225
    if-gt v3, v0, :cond_8

    .line 226
    .line 227
    if-eqz v3, :cond_8

    .line 228
    .line 229
    if-eqz v6, :cond_6

    .line 230
    .line 231
    sget-object v0, Lj$/time/i;->g:Lj$/time/i;

    .line 232
    .line 233
    invoke-virtual {v5, v0}, Lj$/time/i;->equals(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result v0

    .line 237
    if-nez v0, :cond_6

    .line 238
    .line 239
    const-string v0, "Time must be midnight when end of day flag is true"

    .line 240
    .line 241
    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    goto :goto_5

    .line 245
    :cond_6
    iget v0, v5, Lj$/time/i;->d:I

    .line 246
    .line 247
    if-nez v0, :cond_7

    .line 248
    .line 249
    move-object v8, v4

    .line 250
    move-object v4, v1

    .line 251
    new-instance v1, Lj$/time/zone/d;

    .line 252
    .line 253
    invoke-direct/range {v1 .. v10}, Lj$/time/zone/d;-><init>(Lj$/time/j;ILj$/time/DayOfWeek;Lj$/time/i;ZLj$/time/zone/c;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V

    .line 254
    .line 255
    .line 256
    move-object v4, v1

    .line 257
    goto :goto_6

    .line 258
    :cond_7
    const-string v0, "Time\'s nano-of-second must be zero"

    .line 259
    .line 260
    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    goto :goto_5

    .line 264
    :cond_8
    const-string v0, "Day of month indicator must be between -28 and 31 inclusive excluding zero"

    .line 265
    .line 266
    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    :goto_5
    const/4 v4, 0x0

    .line 270
    :goto_6
    return-object v4
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 2
    .line 3
    const-string p1, "Deserialization via serialization delegate"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method private writeReplace()Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lj$/time/zone/a;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1, p0}, Lj$/time/zone/a;-><init>(BLjava/io/Serializable;)V

    .line 5
    .line 6
    .line 7
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lj$/time/zone/d;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lj$/time/zone/d;

    .line 10
    .line 11
    iget-object v1, p0, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 12
    .line 13
    iget-object v3, p1, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-byte v1, p0, Lj$/time/zone/d;->b:B

    .line 18
    .line 19
    iget-byte v3, p1, Lj$/time/zone/d;->b:B

    .line 20
    .line 21
    if-ne v1, v3, :cond_0

    .line 22
    .line 23
    iget-object v1, p0, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 24
    .line 25
    iget-object v3, p1, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 26
    .line 27
    if-ne v1, v3, :cond_0

    .line 28
    .line 29
    iget-object v1, p0, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 30
    .line 31
    iget-object v3, p1, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 32
    .line 33
    if-ne v1, v3, :cond_0

    .line 34
    .line 35
    iget-object v1, p0, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 36
    .line 37
    iget-object v3, p1, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 38
    .line 39
    invoke-virtual {v1, v3}, Lj$/time/i;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    iget-boolean v1, p0, Lj$/time/zone/d;->e:Z

    .line 46
    .line 47
    iget-boolean v3, p1, Lj$/time/zone/d;->e:Z

    .line 48
    .line 49
    if-ne v1, v3, :cond_0

    .line 50
    .line 51
    iget-object v1, p0, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 52
    .line 53
    iget-object v3, p1, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 54
    .line 55
    invoke-virtual {v1, v3}, Lj$/time/ZoneOffset;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    iget-object v1, p0, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 62
    .line 63
    iget-object v3, p1, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 64
    .line 65
    invoke-virtual {v1, v3}, Lj$/time/ZoneOffset;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-eqz v1, :cond_0

    .line 70
    .line 71
    iget-object p0, p0, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 72
    .line 73
    iget-object p1, p1, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Lj$/time/ZoneOffset;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    if-nez p0, :cond_1

    .line 80
    .line 81
    :cond_0
    move v0, v2

    .line 82
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/time/i;->Q()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lj$/time/zone/d;->e:Z

    .line 8
    .line 9
    add-int/2addr v0, v1

    .line 10
    shl-int/lit8 v0, v0, 0xf

    .line 11
    .line 12
    iget-object v1, p0, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/lang/Enum;->ordinal()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    shl-int/lit8 v1, v1, 0xb

    .line 19
    .line 20
    add-int/2addr v0, v1

    .line 21
    iget-byte v1, p0, Lj$/time/zone/d;->b:B

    .line 22
    .line 23
    add-int/lit8 v1, v1, 0x20

    .line 24
    .line 25
    shl-int/lit8 v1, v1, 0x5

    .line 26
    .line 27
    add-int/2addr v0, v1

    .line 28
    iget-object v1, p0, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 29
    .line 30
    if-nez v1, :cond_0

    .line 31
    .line 32
    const/4 v1, 0x7

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-virtual {v1}, Ljava/lang/Enum;->ordinal()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    :goto_0
    shl-int/lit8 v1, v1, 0x2

    .line 39
    .line 40
    add-int/2addr v0, v1

    .line 41
    iget-object v1, p0, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/Enum;->ordinal()I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    add-int/2addr v1, v0

    .line 48
    iget-object v0, p0, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 49
    .line 50
    iget v0, v0, Lj$/time/ZoneOffset;->b:I

    .line 51
    .line 52
    xor-int/2addr v1, v0

    .line 53
    iget-object v0, p0, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 54
    .line 55
    iget v0, v0, Lj$/time/ZoneOffset;->b:I

    .line 56
    .line 57
    xor-int/2addr v1, v0

    .line 58
    iget-object p0, p0, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 59
    .line 60
    iget p0, p0, Lj$/time/ZoneOffset;->b:I

    .line 61
    .line 62
    xor-int/2addr v1, p0

    .line 63
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "TransitionRule["

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 14
    .line 15
    iget v3, v2, Lj$/time/ZoneOffset;->b:I

    .line 16
    .line 17
    iget v4, v1, Lj$/time/ZoneOffset;->b:I

    .line 18
    .line 19
    sub-int/2addr v3, v4

    .line 20
    if-lez v3, :cond_0

    .line 21
    .line 22
    const-string v3, "Gap "

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const-string v3, "Overlap "

    .line 26
    .line 27
    :goto_0
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, " to "

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string v1, ", "

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    const/16 v1, 0x20

    .line 47
    .line 48
    iget-object v2, p0, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 49
    .line 50
    iget-byte v3, p0, Lj$/time/zone/d;->b:B

    .line 51
    .line 52
    iget-object v4, p0, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 53
    .line 54
    if-eqz v4, :cond_3

    .line 55
    .line 56
    const/4 v5, -0x1

    .line 57
    if-ne v3, v5, :cond_1

    .line 58
    .line 59
    invoke-virtual {v4}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    const-string v1, " on or before last day of "

    .line 67
    .line 68
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    if-gez v3, :cond_2

    .line 80
    .line 81
    invoke-virtual {v4}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    const-string v1, " on or before last day minus "

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    neg-int v1, v3

    .line 94
    add-int/lit8 v1, v1, -0x1

    .line 95
    .line 96
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    const-string v1, " of "

    .line 100
    .line 101
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {v2}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_2
    invoke-virtual {v4}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    const-string v4, " on or after "

    .line 120
    .line 121
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 122
    .line 123
    .line 124
    invoke-virtual {v2}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_3
    invoke-virtual {v2}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    :goto_1
    const-string v1, " at "

    .line 152
    .line 153
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    iget-boolean v1, p0, Lj$/time/zone/d;->e:Z

    .line 157
    .line 158
    if-eqz v1, :cond_4

    .line 159
    .line 160
    const-string v1, "24:00"

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_4
    iget-object v1, p0, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 164
    .line 165
    invoke-virtual {v1}, Lj$/time/i;->toString()Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    :goto_2
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 170
    .line 171
    .line 172
    const-string v1, " "

    .line 173
    .line 174
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 175
    .line 176
    .line 177
    iget-object v1, p0, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 178
    .line 179
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const-string v1, ", standard offset "

    .line 183
    .line 184
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    iget-object p0, p0, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 188
    .line 189
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    const/16 p0, 0x5d

    .line 193
    .line 194
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 195
    .line 196
    .line 197
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    return-object p0
.end method

.method public final writeExternal(Ljava/io/ObjectOutput;)V
    .locals 14

    .line 1
    iget-object v0, p0, Lj$/time/zone/d;->d:Lj$/time/i;

    .line 2
    .line 3
    iget-boolean v1, p0, Lj$/time/zone/d;->e:Z

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    const v2, 0x15180

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {v0}, Lj$/time/i;->Q()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    :goto_0
    iget-object v3, p0, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 16
    .line 17
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    iget-object v4, p0, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 22
    .line 23
    invoke-virtual {v4}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    sub-int/2addr v5, v3

    .line 28
    iget-object v6, p0, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    .line 29
    .line 30
    invoke-virtual {v6}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 31
    .line 32
    .line 33
    move-result v7

    .line 34
    sub-int/2addr v7, v3

    .line 35
    rem-int/lit16 v8, v2, 0xe10

    .line 36
    .line 37
    const/16 v9, 0x1f

    .line 38
    .line 39
    if-nez v8, :cond_2

    .line 40
    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    const/16 v0, 0x18

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    iget-byte v0, v0, Lj$/time/i;->a:B

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_2
    move v0, v9

    .line 50
    :goto_1
    rem-int/lit16 v1, v3, 0x384

    .line 51
    .line 52
    const/16 v8, 0xff

    .line 53
    .line 54
    if-nez v1, :cond_3

    .line 55
    .line 56
    div-int/lit16 v1, v3, 0x384

    .line 57
    .line 58
    add-int/lit16 v1, v1, 0x80

    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_3
    move v1, v8

    .line 62
    :goto_2
    const/16 v10, 0xe10

    .line 63
    .line 64
    const/4 v11, 0x3

    .line 65
    const/16 v12, 0x708

    .line 66
    .line 67
    if-eqz v5, :cond_4

    .line 68
    .line 69
    if-eq v5, v12, :cond_4

    .line 70
    .line 71
    if-eq v5, v10, :cond_4

    .line 72
    .line 73
    move v5, v11

    .line 74
    goto :goto_3

    .line 75
    :cond_4
    div-int/2addr v5, v12

    .line 76
    :goto_3
    if-eqz v7, :cond_5

    .line 77
    .line 78
    if-eq v7, v12, :cond_5

    .line 79
    .line 80
    if-eq v7, v10, :cond_5

    .line 81
    .line 82
    move v7, v11

    .line 83
    goto :goto_4

    .line 84
    :cond_5
    div-int/2addr v7, v12

    .line 85
    :goto_4
    iget-object v10, p0, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    .line 86
    .line 87
    if-nez v10, :cond_6

    .line 88
    .line 89
    const/4 v10, 0x0

    .line 90
    goto :goto_5

    .line 91
    :cond_6
    invoke-virtual {v10}, Lj$/time/DayOfWeek;->getValue()I

    .line 92
    .line 93
    .line 94
    move-result v10

    .line 95
    :goto_5
    iget-object v12, p0, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 96
    .line 97
    invoke-virtual {v12}, Lj$/time/j;->getValue()I

    .line 98
    .line 99
    .line 100
    move-result v12

    .line 101
    shl-int/lit8 v12, v12, 0x1c

    .line 102
    .line 103
    iget-byte v13, p0, Lj$/time/zone/d;->b:B

    .line 104
    .line 105
    add-int/lit8 v13, v13, 0x20

    .line 106
    .line 107
    shl-int/lit8 v13, v13, 0x16

    .line 108
    .line 109
    add-int/2addr v12, v13

    .line 110
    shl-int/lit8 v10, v10, 0x13

    .line 111
    .line 112
    add-int/2addr v12, v10

    .line 113
    shl-int/lit8 v10, v0, 0xe

    .line 114
    .line 115
    add-int/2addr v12, v10

    .line 116
    iget-object p0, p0, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    .line 117
    .line 118
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    shl-int/lit8 p0, p0, 0xc

    .line 123
    .line 124
    add-int/2addr v12, p0

    .line 125
    shl-int/lit8 p0, v1, 0x4

    .line 126
    .line 127
    add-int/2addr v12, p0

    .line 128
    shl-int/lit8 p0, v5, 0x2

    .line 129
    .line 130
    add-int/2addr v12, p0

    .line 131
    add-int/2addr v12, v7

    .line 132
    invoke-interface {p1, v12}, Ljava/io/DataOutput;->writeInt(I)V

    .line 133
    .line 134
    .line 135
    if-ne v0, v9, :cond_7

    .line 136
    .line 137
    invoke-interface {p1, v2}, Ljava/io/DataOutput;->writeInt(I)V

    .line 138
    .line 139
    .line 140
    :cond_7
    if-ne v1, v8, :cond_8

    .line 141
    .line 142
    invoke-interface {p1, v3}, Ljava/io/DataOutput;->writeInt(I)V

    .line 143
    .line 144
    .line 145
    :cond_8
    if-ne v5, v11, :cond_9

    .line 146
    .line 147
    invoke-virtual {v4}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 152
    .line 153
    .line 154
    :cond_9
    if-ne v7, v11, :cond_a

    .line 155
    .line 156
    invoke-virtual {v6}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 157
    .line 158
    .line 159
    move-result p0

    .line 160
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 161
    .line 162
    .line 163
    :cond_a
    return-void
.end method
