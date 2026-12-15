.class public final Lj$/time/format/h;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/format/e;


# instance fields
.field public final synthetic a:B

.field public final b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(BLjava/lang/Object;)V
    .locals 0

    .line 1
    iput-byte p1, p0, Lj$/time/format/h;->a:B

    .line 2
    .line 3
    iput-object p2, p0, Lj$/time/format/h;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static a(Ljava/lang/StringBuilder;I)V
    .locals 1

    .line 1
    div-int/lit8 v0, p1, 0xa

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x30

    .line 4
    .line 5
    int-to-char v0, v0

    .line 6
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 7
    .line 8
    .line 9
    rem-int/lit8 p1, p1, 0xa

    .line 10
    .line 11
    add-int/lit8 p1, p1, 0x30

    .line 12
    .line 13
    int-to-char p1, p1

    .line 14
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public static b(Ljava/lang/CharSequence;I)I
    .locals 1

    .line 1
    invoke-interface {p0, p1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/16 p1, 0x30

    .line 6
    .line 7
    if-lt p0, p1, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x39

    .line 10
    .line 11
    if-gt p0, v0, :cond_0

    .line 12
    .line 13
    sub-int/2addr p0, p1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, -0x1

    .line 16
    :goto_0
    return p0
.end method


# virtual methods
.method public final h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z
    .locals 5

    .line 1
    iget-byte v0, p0, Lj$/time/format/h;->a:B

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    iget-object p0, p0, Lj$/time/format/h;->b:Ljava/lang/Object;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p0, Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    sget-object v0, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Lj$/time/format/x;->a(Lj$/time/temporal/m;)Ljava/lang/Long;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    if-nez p1, :cond_1

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    goto :goto_1

    .line 24
    :cond_1
    const-string v0, "GMT"

    .line 25
    .line 26
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 30
    .line 31
    .line 32
    move-result-wide v2

    .line 33
    invoke-static {v2, v3}, Lj$/com/android/tools/r8/c;->B(J)I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-eqz p1, :cond_6

    .line 38
    .line 39
    div-int/lit16 v0, p1, 0xe10

    .line 40
    .line 41
    rem-int/lit8 v0, v0, 0x64

    .line 42
    .line 43
    invoke-static {v0}, Ljava/lang/Math;->abs(I)I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    div-int/lit8 v2, p1, 0x3c

    .line 48
    .line 49
    rem-int/lit8 v2, v2, 0x3c

    .line 50
    .line 51
    invoke-static {v2}, Ljava/lang/Math;->abs(I)I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    rem-int/lit8 v3, p1, 0x3c

    .line 56
    .line 57
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-gez p1, :cond_2

    .line 62
    .line 63
    const-string p1, "-"

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    const-string p1, "+"

    .line 67
    .line 68
    :goto_0
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    check-cast p0, Lj$/time/format/TextStyle;

    .line 72
    .line 73
    sget-object p1, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 74
    .line 75
    const/16 v4, 0x3a

    .line 76
    .line 77
    if-ne p0, p1, :cond_3

    .line 78
    .line 79
    invoke-static {p2, v0}, Lj$/time/format/h;->a(Ljava/lang/StringBuilder;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-static {p2, v2}, Lj$/time/format/h;->a(Ljava/lang/StringBuilder;I)V

    .line 86
    .line 87
    .line 88
    if-eqz v3, :cond_6

    .line 89
    .line 90
    invoke-virtual {p2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    invoke-static {p2, v3}, Lj$/time/format/h;->a(Ljava/lang/StringBuilder;I)V

    .line 94
    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_3
    const/16 p0, 0xa

    .line 98
    .line 99
    if-lt v0, p0, :cond_4

    .line 100
    .line 101
    div-int/lit8 p1, v0, 0xa

    .line 102
    .line 103
    add-int/lit8 p1, p1, 0x30

    .line 104
    .line 105
    int-to-char p1, p1

    .line 106
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    :cond_4
    rem-int/2addr v0, p0

    .line 110
    add-int/lit8 v0, v0, 0x30

    .line 111
    .line 112
    int-to-char p0, v0

    .line 113
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    if-nez v2, :cond_5

    .line 117
    .line 118
    if-eqz v3, :cond_6

    .line 119
    .line 120
    :cond_5
    invoke-virtual {p2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-static {p2, v2}, Lj$/time/format/h;->a(Ljava/lang/StringBuilder;I)V

    .line 124
    .line 125
    .line 126
    if-eqz v3, :cond_6

    .line 127
    .line 128
    invoke-virtual {p2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-static {p2, v3}, Lj$/time/format/h;->a(Ljava/lang/StringBuilder;I)V

    .line 132
    .line 133
    .line 134
    :cond_6
    :goto_1
    return v1
.end method

.method public final i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I
    .locals 10

    .line 1
    iget-byte v0, p0, Lj$/time/format/h;->a:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/time/format/h;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    move-object v3, p0

    .line 8
    check-cast v3, Ljava/lang/String;

    .line 9
    .line 10
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-gt p3, p0, :cond_0

    .line 15
    .line 16
    if-ltz p3, :cond_0

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    move-object v0, p1

    .line 24
    move-object v1, p2

    .line 25
    move v2, p3

    .line 26
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->g(Ljava/lang/CharSequence;ILjava/lang/CharSequence;II)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    move v4, v2

    .line 31
    if-eqz p0, :cond_5

    .line 32
    .line 33
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    add-int/2addr p0, v4

    .line 38
    return p0

    .line 39
    :cond_0
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 40
    .line 41
    invoke-direct {p0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_1
    move-object v0, p1

    .line 46
    move-object v1, p2

    .line 47
    move v4, p3

    .line 48
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    move v2, v4

    .line 53
    const/4 v4, 0x0

    .line 54
    const/4 v5, 0x3

    .line 55
    const-string v3, "GMT"

    .line 56
    .line 57
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->g(Ljava/lang/CharSequence;ILjava/lang/CharSequence;II)Z

    .line 58
    .line 59
    .line 60
    move-result p2

    .line 61
    move v4, v2

    .line 62
    if-eqz p2, :cond_5

    .line 63
    .line 64
    add-int/lit8 v5, v4, 0x3

    .line 65
    .line 66
    if-ne v5, p1, :cond_2

    .line 67
    .line 68
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 69
    .line 70
    const-wide/16 v2, 0x0

    .line 71
    .line 72
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    return p0

    .line 77
    :cond_2
    invoke-interface {v1, v5}, Ljava/lang/CharSequence;->charAt(I)C

    .line 78
    .line 79
    .line 80
    move-result p2

    .line 81
    const/16 p3, 0x2b

    .line 82
    .line 83
    if-ne p2, p3, :cond_3

    .line 84
    .line 85
    const/4 p2, 0x1

    .line 86
    goto :goto_0

    .line 87
    :cond_3
    const/16 p3, 0x2d

    .line 88
    .line 89
    if-ne p2, p3, :cond_b

    .line 90
    .line 91
    const/4 p2, -0x1

    .line 92
    :goto_0
    add-int/lit8 p3, v4, 0x4

    .line 93
    .line 94
    check-cast p0, Lj$/time/format/TextStyle;

    .line 95
    .line 96
    sget-object v2, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 97
    .line 98
    const/4 v3, 0x0

    .line 99
    const/16 v5, 0x3a

    .line 100
    .line 101
    if-ne p0, v2, :cond_4

    .line 102
    .line 103
    add-int/lit8 p0, v4, 0x5

    .line 104
    .line 105
    invoke-static {v1, p3}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 106
    .line 107
    .line 108
    move-result p3

    .line 109
    add-int/lit8 v2, v4, 0x6

    .line 110
    .line 111
    invoke-static {v1, p0}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    if-ltz p3, :cond_5

    .line 116
    .line 117
    if-ltz p0, :cond_5

    .line 118
    .line 119
    add-int/lit8 v6, v4, 0x7

    .line 120
    .line 121
    invoke-interface {v1, v2}, Ljava/lang/CharSequence;->charAt(I)C

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    if-ne v2, v5, :cond_5

    .line 126
    .line 127
    mul-int/lit8 p3, p3, 0xa

    .line 128
    .line 129
    add-int/2addr p3, p0

    .line 130
    add-int/lit8 p0, v4, 0x8

    .line 131
    .line 132
    invoke-static {v1, v6}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    add-int/lit8 v6, v4, 0x9

    .line 137
    .line 138
    invoke-static {v1, p0}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    if-ltz v2, :cond_5

    .line 143
    .line 144
    if-ltz p0, :cond_5

    .line 145
    .line 146
    mul-int/lit8 v2, v2, 0xa

    .line 147
    .line 148
    add-int/2addr v2, p0

    .line 149
    add-int/lit8 p0, v4, 0xb

    .line 150
    .line 151
    if-ge p0, p1, :cond_8

    .line 152
    .line 153
    invoke-interface {v1, v6}, Ljava/lang/CharSequence;->charAt(I)C

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    if-ne p1, v5, :cond_8

    .line 158
    .line 159
    add-int/lit8 p1, v4, 0xa

    .line 160
    .line 161
    invoke-static {v1, p1}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 162
    .line 163
    .line 164
    move-result p1

    .line 165
    invoke-static {v1, p0}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 166
    .line 167
    .line 168
    move-result p0

    .line 169
    if-ltz p1, :cond_8

    .line 170
    .line 171
    if-ltz p0, :cond_8

    .line 172
    .line 173
    mul-int/lit8 p1, p1, 0xa

    .line 174
    .line 175
    add-int v3, p1, p0

    .line 176
    .line 177
    add-int/lit8 v6, v4, 0xc

    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_4
    add-int/lit8 v6, v4, 0x5

    .line 181
    .line 182
    invoke-static {v1, p3}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 183
    .line 184
    .line 185
    move-result p3

    .line 186
    if-gez p3, :cond_6

    .line 187
    .line 188
    :cond_5
    not-int p0, v4

    .line 189
    goto :goto_4

    .line 190
    :cond_6
    if-ge v6, p1, :cond_a

    .line 191
    .line 192
    invoke-static {v1, v6}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 193
    .line 194
    .line 195
    move-result p0

    .line 196
    if-ltz p0, :cond_7

    .line 197
    .line 198
    mul-int/lit8 p3, p3, 0xa

    .line 199
    .line 200
    add-int/2addr p3, p0

    .line 201
    add-int/lit8 p0, v4, 0x6

    .line 202
    .line 203
    move v6, p0

    .line 204
    :cond_7
    add-int/lit8 p0, v6, 0x2

    .line 205
    .line 206
    if-ge p0, p1, :cond_a

    .line 207
    .line 208
    invoke-interface {v1, v6}, Ljava/lang/CharSequence;->charAt(I)C

    .line 209
    .line 210
    .line 211
    move-result v2

    .line 212
    if-ne v2, v5, :cond_a

    .line 213
    .line 214
    if-ge p0, p1, :cond_a

    .line 215
    .line 216
    invoke-interface {v1, v6}, Ljava/lang/CharSequence;->charAt(I)C

    .line 217
    .line 218
    .line 219
    move-result v2

    .line 220
    if-ne v2, v5, :cond_a

    .line 221
    .line 222
    add-int/lit8 v2, v6, 0x1

    .line 223
    .line 224
    invoke-static {v1, v2}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 225
    .line 226
    .line 227
    move-result v2

    .line 228
    invoke-static {v1, p0}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 229
    .line 230
    .line 231
    move-result p0

    .line 232
    if-ltz v2, :cond_a

    .line 233
    .line 234
    if-ltz p0, :cond_a

    .line 235
    .line 236
    mul-int/lit8 v2, v2, 0xa

    .line 237
    .line 238
    add-int/2addr v2, p0

    .line 239
    add-int/lit8 p0, v6, 0x3

    .line 240
    .line 241
    add-int/lit8 v7, v6, 0x5

    .line 242
    .line 243
    if-ge v7, p1, :cond_9

    .line 244
    .line 245
    invoke-interface {v1, p0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 246
    .line 247
    .line 248
    move-result p1

    .line 249
    if-ne p1, v5, :cond_9

    .line 250
    .line 251
    add-int/lit8 p1, v6, 0x4

    .line 252
    .line 253
    invoke-static {v1, p1}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 254
    .line 255
    .line 256
    move-result p1

    .line 257
    invoke-static {v1, v7}, Lj$/time/format/h;->b(Ljava/lang/CharSequence;I)I

    .line 258
    .line 259
    .line 260
    move-result v1

    .line 261
    if-ltz p1, :cond_9

    .line 262
    .line 263
    if-ltz v1, :cond_9

    .line 264
    .line 265
    mul-int/lit8 p1, p1, 0xa

    .line 266
    .line 267
    add-int v3, p1, v1

    .line 268
    .line 269
    add-int/lit8 v6, v6, 0x6

    .line 270
    .line 271
    :cond_8
    :goto_1
    move p0, v3

    .line 272
    move v5, v6

    .line 273
    goto :goto_2

    .line 274
    :cond_9
    move v5, p0

    .line 275
    move p0, v3

    .line 276
    :goto_2
    move v3, v2

    .line 277
    goto :goto_3

    .line 278
    :cond_a
    move p0, v3

    .line 279
    move v5, v6

    .line 280
    :goto_3
    int-to-long p1, p2

    .line 281
    int-to-long v1, p3

    .line 282
    const-wide/16 v6, 0xe10

    .line 283
    .line 284
    mul-long/2addr v1, v6

    .line 285
    int-to-long v6, v3

    .line 286
    const-wide/16 v8, 0x3c

    .line 287
    .line 288
    mul-long/2addr v6, v8

    .line 289
    add-long/2addr v6, v1

    .line 290
    int-to-long v1, p0

    .line 291
    add-long/2addr v6, v1

    .line 292
    mul-long v2, v6, p1

    .line 293
    .line 294
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 295
    .line 296
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 297
    .line 298
    .line 299
    move-result p0

    .line 300
    goto :goto_4

    .line 301
    :cond_b
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 302
    .line 303
    const-wide/16 v2, 0x0

    .line 304
    .line 305
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 306
    .line 307
    .line 308
    move-result p0

    .line 309
    :goto_4
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-byte v0, p0, Lj$/time/format/h;->a:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/time/format/h;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    const-string v0, "\'\'"

    .line 10
    .line 11
    const-string v1, "\'"

    .line 12
    .line 13
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {v1, p0, v1}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p0, Lj$/time/format/TextStyle;

    .line 23
    .line 24
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const-string v0, "LocalizedOffset("

    .line 29
    .line 30
    const-string v1, ")"

    .line 31
    .line 32
    invoke-static {v0, p0, v1}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :goto_0
    return-object p0
.end method
