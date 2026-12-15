.class public final Labrf;
.super Labre;
.source "PG"


# static fields
.field private static final h:Ladzj;

.field private static final i:Ladzj;

.field private static final j:Ladzj;

.field private static final k:Ladzj;

.field private static final l:Ladzj;


# instance fields
.field public final e:Ladzi;

.field public f:I

.field public g:Ljava/lang/String;

.field private final m:Ladzg;

.field private n:J

.field private o:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Ladzj;->a:Ladzj;

    .line 2
    .line 3
    const-string v0, "\'\\"

    .line 4
    .line 5
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Labrf;->h:Ladzj;

    .line 10
    .line 11
    const-string v0, "\"\\"

    .line 12
    .line 13
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Labrf;->i:Ladzj;

    .line 18
    .line 19
    const-string v0, "{}[]:, \n\t\r\u000c/\\;#="

    .line 20
    .line 21
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Labrf;->j:Ladzj;

    .line 26
    .line 27
    const-string v0, "\n\r"

    .line 28
    .line 29
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Labrf;->k:Ladzj;

    .line 34
    .line 35
    const-string v0, "*/"

    .line 36
    .line 37
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Labrf;->l:Ladzj;

    .line 42
    .line 43
    return-void
.end method

.method public constructor <init>(Ladzi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Labre;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Labrf;->e:Ladzi;

    .line 5
    .line 6
    check-cast p1, Ladzg;

    .line 7
    .line 8
    iput-object p1, p0, Labrf;->m:Ladzg;

    .line 9
    .line 10
    const/4 p1, 0x6

    .line 11
    invoke-virtual {p0, p1}, Labre;->j(I)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final A()V
    .locals 4

    .line 1
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 2
    .line 3
    sget-object v1, Labrf;->j:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    iget-wide v0, p0, Ladzg;->b:J

    .line 18
    .line 19
    :cond_0
    invoke-virtual {p0, v0, v1}, Ladzg;->B(J)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private final B(I)Z
    .locals 2

    .line 1
    int-to-char p1, p1

    .line 2
    const/16 v0, 0x9

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eq p1, v0, :cond_1

    .line 6
    .line 7
    const/16 v0, 0xa

    .line 8
    .line 9
    if-eq p1, v0, :cond_1

    .line 10
    .line 11
    const/16 v0, 0xc

    .line 12
    .line 13
    if-eq p1, v0, :cond_1

    .line 14
    .line 15
    const/16 v0, 0xd

    .line 16
    .line 17
    if-eq p1, v0, :cond_1

    .line 18
    .line 19
    const/16 v0, 0x20

    .line 20
    .line 21
    if-eq p1, v0, :cond_1

    .line 22
    .line 23
    const/16 v0, 0x23

    .line 24
    .line 25
    if-eq p1, v0, :cond_0

    .line 26
    .line 27
    const/16 v0, 0x2c

    .line 28
    .line 29
    if-eq p1, v0, :cond_1

    .line 30
    .line 31
    const/16 v0, 0x2f

    .line 32
    .line 33
    if-eq p1, v0, :cond_0

    .line 34
    .line 35
    const/16 v0, 0x3d

    .line 36
    .line 37
    if-eq p1, v0, :cond_0

    .line 38
    .line 39
    const/16 v0, 0x7b

    .line 40
    .line 41
    if-eq p1, v0, :cond_1

    .line 42
    .line 43
    const/16 v0, 0x7d

    .line 44
    .line 45
    if-eq p1, v0, :cond_1

    .line 46
    .line 47
    const/16 v0, 0x3a

    .line 48
    .line 49
    if-eq p1, v0, :cond_1

    .line 50
    .line 51
    const/16 v0, 0x3b

    .line 52
    .line 53
    if-eq p1, v0, :cond_0

    .line 54
    .line 55
    packed-switch p1, :pswitch_data_0

    .line 56
    .line 57
    .line 58
    const/4 v1, 0x1

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    :pswitch_0
    invoke-direct {p0}, Labrf;->x()V

    .line 61
    .line 62
    .line 63
    :cond_1
    :goto_0
    :pswitch_1
    return v1

    .line 64
    nop

    .line 65
    :pswitch_data_0
    .packed-switch 0x5b
        :pswitch_1
        :pswitch_0
        :pswitch_1
    .end packed-switch
.end method

.method private final C(Ljava/lang/String;Laaqh;)I
    .locals 5

    .line 1
    iget-object p2, p2, Laaqh;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p2, [Ljava/lang/String;

    .line 4
    .line 5
    array-length v0, p2

    .line 6
    const/4 v1, 0x0

    .line 7
    move v2, v1

    .line 8
    :goto_0
    const/4 v3, -0x1

    .line 9
    if-ge v2, v0, :cond_0

    .line 10
    .line 11
    aget-object v4, p2, v2

    .line 12
    .line 13
    invoke-static {v4, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    if-nez v4, :cond_1

    .line 18
    .line 19
    add-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v2, v3

    .line 23
    :cond_1
    if-ltz v2, :cond_2

    .line 24
    .line 25
    iput v1, p0, Labrf;->f:I

    .line 26
    .line 27
    iget-object p2, p0, Labrf;->c:[Ljava/lang/String;

    .line 28
    .line 29
    iget p0, p0, Labrf;->a:I

    .line 30
    .line 31
    add-int/2addr p0, v3

    .line 32
    aput-object p1, p2, p0

    .line 33
    .line 34
    move v3, v2

    .line 35
    :cond_2
    return v3
.end method

.method private final t()C
    .locals 8

    .line 1
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 2
    .line 3
    const-wide/16 v1, 0x1

    .line 4
    .line 5
    invoke-interface {v0, v1, v2}, Ladzi;->D(J)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const-string v2, "Unterminated escape sequence at path "

    .line 10
    .line 11
    if-eqz v1, :cond_c

    .line 12
    .line 13
    iget-object v1, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    invoke-virtual {v1}, Ladzg;->d()B

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    int-to-char v3, v3

    .line 20
    const/16 v4, 0xa

    .line 21
    .line 22
    if-eq v3, v4, :cond_b

    .line 23
    .line 24
    const/16 v5, 0x22

    .line 25
    .line 26
    if-eq v3, v5, :cond_b

    .line 27
    .line 28
    const/16 v5, 0x27

    .line 29
    .line 30
    if-eq v3, v5, :cond_b

    .line 31
    .line 32
    const/16 v5, 0x2f

    .line 33
    .line 34
    if-eq v3, v5, :cond_b

    .line 35
    .line 36
    const/16 v5, 0x5c

    .line 37
    .line 38
    if-eq v3, v5, :cond_b

    .line 39
    .line 40
    const/16 v5, 0x62

    .line 41
    .line 42
    if-eq v3, v5, :cond_a

    .line 43
    .line 44
    const/16 v5, 0x66

    .line 45
    .line 46
    if-eq v3, v5, :cond_9

    .line 47
    .line 48
    const/16 v5, 0x6e

    .line 49
    .line 50
    if-eq v3, v5, :cond_8

    .line 51
    .line 52
    const/16 v4, 0x72

    .line 53
    .line 54
    if-eq v3, v4, :cond_7

    .line 55
    .line 56
    const/16 v4, 0x74

    .line 57
    .line 58
    if-eq v3, v4, :cond_6

    .line 59
    .line 60
    const/16 v4, 0x75

    .line 61
    .line 62
    const-string v5, " at path "

    .line 63
    .line 64
    if-ne v3, v4, :cond_5

    .line 65
    .line 66
    const-wide/16 v3, 0x4

    .line 67
    .line 68
    invoke-interface {v0, v3, v4}, Ladzi;->D(J)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_4

    .line 73
    .line 74
    const/4 v0, 0x0

    .line 75
    move v2, v0

    .line 76
    :goto_0
    const/4 v6, 0x4

    .line 77
    if-ge v0, v6, :cond_3

    .line 78
    .line 79
    shl-int/lit8 v2, v2, 0x4

    .line 80
    .line 81
    int-to-long v6, v0

    .line 82
    invoke-virtual {v1, v6, v7}, Ladzg;->c(J)B

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    int-to-char v6, v6

    .line 87
    const/16 v7, 0x30

    .line 88
    .line 89
    if-lt v6, v7, :cond_0

    .line 90
    .line 91
    const/16 v7, 0x3a

    .line 92
    .line 93
    if-ge v6, v7, :cond_0

    .line 94
    .line 95
    add-int/lit8 v6, v6, -0x30

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_0
    const/16 v7, 0x61

    .line 99
    .line 100
    if-lt v6, v7, :cond_1

    .line 101
    .line 102
    const/16 v7, 0x67

    .line 103
    .line 104
    if-ge v6, v7, :cond_1

    .line 105
    .line 106
    add-int/lit8 v6, v6, -0x57

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_1
    const/16 v7, 0x41

    .line 110
    .line 111
    if-lt v6, v7, :cond_2

    .line 112
    .line 113
    const/16 v7, 0x47

    .line 114
    .line 115
    if-ge v6, v7, :cond_2

    .line 116
    .line 117
    add-int/lit8 v6, v6, -0x37

    .line 118
    .line 119
    :goto_1
    int-to-char v2, v2

    .line 120
    add-int/2addr v2, v6

    .line 121
    int-to-char v2, v2

    .line 122
    add-int/lit8 v0, v0, 0x1

    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_2
    invoke-virtual {v1, v3, v4}, Ladzg;->q(J)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const-string v1, "\\u"

    .line 130
    .line 131
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    new-instance v1, Labrc;

    .line 136
    .line 137
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    new-instance v2, Ljava/lang/StringBuilder;

    .line 142
    .line 143
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    invoke-direct {v1, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw v1

    .line 163
    :cond_3
    invoke-virtual {v1, v3, v4}, Ladzg;->B(J)V

    .line 164
    .line 165
    .line 166
    move v3, v2

    .line 167
    goto :goto_2

    .line 168
    :cond_4
    new-instance v0, Ljava/io/EOFException;

    .line 169
    .line 170
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-direct {v0, p0}, Ljava/io/EOFException;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    throw v0

    .line 182
    :cond_5
    new-instance v0, Ljava/lang/StringBuilder;

    .line 183
    .line 184
    const-string v1, "Invalid escape sequence: \\"

    .line 185
    .line 186
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    new-instance v1, Labrc;

    .line 197
    .line 198
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    new-instance v2, Ljava/lang/StringBuilder;

    .line 203
    .line 204
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 211
    .line 212
    .line 213
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-direct {v1, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    throw v1

    .line 224
    :cond_6
    const/16 v3, 0x9

    .line 225
    .line 226
    goto :goto_2

    .line 227
    :cond_7
    const/16 v3, 0xd

    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_8
    move v3, v4

    .line 231
    goto :goto_2

    .line 232
    :cond_9
    const/16 v3, 0xc

    .line 233
    .line 234
    goto :goto_2

    .line 235
    :cond_a
    const/16 v3, 0x8

    .line 236
    .line 237
    :cond_b
    :goto_2
    return v3

    .line 238
    :cond_c
    new-instance v0, Labrc;

    .line 239
    .line 240
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    invoke-direct {v0, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    throw v0
.end method

.method private final u(Z)I
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    move-wide v3, v1

    .line 6
    :goto_0
    iget-object v5, v0, Labrf;->e:Ladzi;

    .line 7
    .line 8
    const-wide/16 v6, 0x1

    .line 9
    .line 10
    add-long v8, v3, v6

    .line 11
    .line 12
    invoke-interface {v5, v8, v9}, Ladzi;->D(J)Z

    .line 13
    .line 14
    .line 15
    move-result v10

    .line 16
    if-eqz v10, :cond_6

    .line 17
    .line 18
    iget-object v10, v0, Labrf;->m:Ladzg;

    .line 19
    .line 20
    invoke-virtual {v10, v3, v4}, Ladzg;->c(J)B

    .line 21
    .line 22
    .line 23
    move-result v11

    .line 24
    int-to-char v11, v11

    .line 25
    const/16 v12, 0x9

    .line 26
    .line 27
    if-eq v11, v12, :cond_5

    .line 28
    .line 29
    const/16 v12, 0xa

    .line 30
    .line 31
    if-eq v11, v12, :cond_5

    .line 32
    .line 33
    const/16 v12, 0xd

    .line 34
    .line 35
    if-eq v11, v12, :cond_5

    .line 36
    .line 37
    const/16 v12, 0x20

    .line 38
    .line 39
    if-eq v11, v12, :cond_5

    .line 40
    .line 41
    invoke-virtual {v10, v3, v4}, Ladzg;->B(J)V

    .line 42
    .line 43
    .line 44
    const/16 v3, 0x23

    .line 45
    .line 46
    if-eq v11, v3, :cond_3

    .line 47
    .line 48
    const/16 v3, 0x2f

    .line 49
    .line 50
    if-ne v11, v3, :cond_7

    .line 51
    .line 52
    const-wide/16 v8, 0x2

    .line 53
    .line 54
    invoke-interface {v5, v8, v9}, Ladzi;->D(J)Z

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    if-eqz v4, :cond_7

    .line 59
    .line 60
    invoke-direct {v0}, Labrf;->x()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v10, v6, v7}, Ladzg;->c(J)B

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    int-to-char v4, v4

    .line 68
    const/16 v6, 0x2a

    .line 69
    .line 70
    if-eq v4, v6, :cond_0

    .line 71
    .line 72
    if-ne v4, v3, :cond_7

    .line 73
    .line 74
    invoke-virtual {v10}, Ladzg;->d()B

    .line 75
    .line 76
    .line 77
    invoke-virtual {v10}, Ladzg;->d()B

    .line 78
    .line 79
    .line 80
    invoke-direct {v0}, Labrf;->z()V

    .line 81
    .line 82
    .line 83
    goto :goto_3

    .line 84
    :cond_0
    invoke-virtual {v10}, Ladzg;->d()B

    .line 85
    .line 86
    .line 87
    invoke-virtual {v10}, Ladzg;->d()B

    .line 88
    .line 89
    .line 90
    sget-object v12, Labrf;->l:Ladzj;

    .line 91
    .line 92
    const-string v3, "bytes"

    .line 93
    .line 94
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    sget-object v3, Laeas;->a:[B

    .line 104
    .line 105
    invoke-virtual {v12}, Ladzj;->c()I

    .line 106
    .line 107
    .line 108
    move-result v17

    .line 109
    move-object v11, v5

    .line 110
    check-cast v11, Ladzg;

    .line 111
    .line 112
    const-wide/16 v13, 0x0

    .line 113
    .line 114
    const-wide v15, 0x7fffffffffffffffL

    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    invoke-static/range {v11 .. v17}, Laeas;->c(Ladzg;Ladzj;JJI)J

    .line 120
    .line 121
    .line 122
    move-result-wide v3

    .line 123
    const-wide/16 v5, -0x1

    .line 124
    .line 125
    cmp-long v5, v3, v5

    .line 126
    .line 127
    if-eqz v5, :cond_1

    .line 128
    .line 129
    const/4 v5, 0x1

    .line 130
    goto :goto_1

    .line 131
    :cond_1
    const/4 v5, 0x0

    .line 132
    :goto_1
    if-eqz v5, :cond_2

    .line 133
    .line 134
    invoke-virtual {v12}, Ladzj;->c()I

    .line 135
    .line 136
    .line 137
    move-result v6

    .line 138
    int-to-long v6, v6

    .line 139
    add-long/2addr v3, v6

    .line 140
    goto :goto_2

    .line 141
    :cond_2
    iget-wide v3, v10, Ladzg;->b:J

    .line 142
    .line 143
    :goto_2
    invoke-virtual {v10, v3, v4}, Ladzg;->B(J)V

    .line 144
    .line 145
    .line 146
    if-nez v5, :cond_4

    .line 147
    .line 148
    new-instance v1, Labrc;

    .line 149
    .line 150
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    const-string v2, "Unterminated comment at path "

    .line 155
    .line 156
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw v1

    .line 164
    :cond_3
    invoke-direct {v0}, Labrf;->x()V

    .line 165
    .line 166
    .line 167
    invoke-direct {v0}, Labrf;->z()V

    .line 168
    .line 169
    .line 170
    :cond_4
    :goto_3
    move-wide v3, v1

    .line 171
    goto :goto_4

    .line 172
    :cond_5
    move-wide v3, v8

    .line 173
    :goto_4
    goto/16 :goto_0

    .line 174
    .line 175
    :cond_6
    if-nez p1, :cond_8

    .line 176
    .line 177
    const/4 v11, -0x1

    .line 178
    :cond_7
    return v11

    .line 179
    :cond_8
    new-instance v0, Ljava/io/EOFException;

    .line 180
    .line 181
    const-string v1, "End of input"

    .line 182
    .line 183
    invoke-direct {v0, v1}, Ljava/io/EOFException;-><init>(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    throw v0
.end method

.method private final v(Ladzj;)Ljava/lang/String;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Labrf;->e:Ladzi;

    .line 3
    .line 4
    invoke-interface {v1, p1}, Ladzi;->k(Ladzj;)J

    .line 5
    .line 6
    .line 7
    move-result-wide v1

    .line 8
    const-wide/16 v3, -0x1

    .line 9
    .line 10
    cmp-long v3, v1, v3

    .line 11
    .line 12
    if-eqz v3, :cond_3

    .line 13
    .line 14
    iget-object v3, p0, Labrf;->m:Ladzg;

    .line 15
    .line 16
    invoke-virtual {v3, v1, v2}, Ladzg;->c(J)B

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    int-to-char v4, v4

    .line 21
    const/16 v5, 0x5c

    .line 22
    .line 23
    if-ne v4, v5, :cond_1

    .line 24
    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    new-instance v0, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 30
    .line 31
    .line 32
    :cond_0
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v3}, Ladzg;->d()B

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Labrf;->t()C

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    if-nez v0, :cond_2

    .line 51
    .line 52
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-virtual {v3}, Ladzg;->d()B

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v3}, Ladzg;->d()B

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    :goto_1
    return-object p0

    .line 75
    :cond_3
    new-instance p1, Labrc;

    .line 76
    .line 77
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    const-string v0, "Unterminated string at path "

    .line 82
    .line 83
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-direct {p1, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw p1
.end method

.method private final w()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 2
    .line 3
    sget-object v1, Labrf;->j:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0, v1}, Ladzg;->q(J)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {p0}, Ladzg;->p()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method

.method private final x()V
    .locals 2

    .line 1
    new-instance v0, Labrc;

    .line 2
    .line 3
    const-string v1, "Use JsonReader.setLenient(true) to accept malformed JSON at path "

    .line 4
    .line 5
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-direct {v0, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    throw v0
.end method

.method private final y(Ladzj;)V
    .locals 6

    .line 1
    :goto_0
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ladzi;->k(Ladzj;)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    const-wide/16 v2, -0x1

    .line 8
    .line 9
    cmp-long v2, v0, v2

    .line 10
    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    iget-object v2, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    invoke-virtual {v2, v0, v1}, Ladzg;->c(J)B

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    int-to-char v3, v3

    .line 20
    const-wide/16 v4, 0x1

    .line 21
    .line 22
    add-long/2addr v0, v4

    .line 23
    invoke-virtual {v2, v0, v1}, Ladzg;->B(J)V

    .line 24
    .line 25
    .line 26
    const/16 v0, 0x5c

    .line 27
    .line 28
    if-ne v3, v0, :cond_0

    .line 29
    .line 30
    invoke-direct {p0}, Labrf;->t()C

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    return-void

    .line 35
    :cond_1
    new-instance p1, Labrc;

    .line 36
    .line 37
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const-string v0, "Unterminated string at path "

    .line 42
    .line 43
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-direct {p1, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p1
.end method

.method private final z()V
    .locals 4

    .line 1
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 2
    .line 3
    sget-object v1, Labrf;->k:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    const-wide/16 v2, 0x1

    .line 18
    .line 19
    add-long/2addr v0, v2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-wide v0, p0, Ladzg;->b:J

    .line 22
    .line 23
    :goto_0
    invoke-virtual {p0, v0, v1}, Ladzg;->B(J)V

    .line 24
    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()D
    .locals 7

    .line 1
    const-string v0, " at path "

    .line 2
    .line 3
    iget v1, p0, Labrf;->f:I

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Labrf;->q()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    :cond_0
    const/16 v2, 0x10

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    iput v3, p0, Labrf;->f:I

    .line 17
    .line 18
    iget-object v0, p0, Labrf;->d:[I

    .line 19
    .line 20
    iget v1, p0, Labrf;->a:I

    .line 21
    .line 22
    add-int/lit8 v1, v1, -0x1

    .line 23
    .line 24
    aget v2, v0, v1

    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    aput v2, v0, v1

    .line 29
    .line 30
    iget-wide v0, p0, Labrf;->n:J

    .line 31
    .line 32
    long-to-double v0, v0

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    const/16 v2, 0x11

    .line 35
    .line 36
    const-string v4, "Expected a double but was "

    .line 37
    .line 38
    if-eq v1, v2, :cond_2

    .line 39
    .line 40
    packed-switch v1, :pswitch_data_0

    .line 41
    .line 42
    .line 43
    new-instance v0, Labrb;

    .line 44
    .line 45
    invoke-static {p0, v4}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw v0

    .line 53
    :pswitch_0
    iget-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 54
    .line 55
    if-nez v1, :cond_3

    .line 56
    .line 57
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 58
    .line 59
    const-string v0, "Required value was null."

    .line 60
    .line 61
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :pswitch_1
    invoke-direct {p0}, Labrf;->w()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_2
    sget-object v1, Labrf;->i:Ladzj;

    .line 73
    .line 74
    invoke-direct {p0, v1}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_3
    sget-object v1, Labrf;->h:Ladzj;

    .line 82
    .line 83
    invoke-direct {p0, v1}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_2
    iget-object v1, p0, Labrf;->m:Ladzg;

    .line 91
    .line 92
    iget v2, p0, Labrf;->o:I

    .line 93
    .line 94
    int-to-long v5, v2

    .line 95
    invoke-virtual {v1, v5, v6}, Ladzg;->q(J)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 100
    .line 101
    :cond_3
    :goto_0
    const/16 v2, 0xb

    .line 102
    .line 103
    iput v2, p0, Labrf;->f:I

    .line 104
    .line 105
    :try_start_0
    invoke-static {v1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 106
    .line 107
    .line 108
    move-result-wide v1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 109
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-nez v4, :cond_4

    .line 114
    .line 115
    invoke-static {v1, v2}, Ljava/lang/Double;->isInfinite(D)Z

    .line 116
    .line 117
    .line 118
    move-result v4

    .line 119
    if-nez v4, :cond_4

    .line 120
    .line 121
    const/4 v0, 0x0

    .line 122
    iput-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 123
    .line 124
    iput v3, p0, Labrf;->f:I

    .line 125
    .line 126
    iget-object v0, p0, Labrf;->d:[I

    .line 127
    .line 128
    iget p0, p0, Labrf;->a:I

    .line 129
    .line 130
    add-int/lit8 p0, p0, -0x1

    .line 131
    .line 132
    aget v3, v0, p0

    .line 133
    .line 134
    add-int/lit8 v3, v3, 0x1

    .line 135
    .line 136
    aput v3, v0, p0

    .line 137
    .line 138
    move-wide v0, v1

    .line 139
    :goto_1
    return-wide v0

    .line 140
    :cond_4
    new-instance v3, Labrc;

    .line 141
    .line 142
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance v4, Ljava/lang/StringBuilder;

    .line 147
    .line 148
    const-string v5, "JSON forbids NaN and infinities: "

    .line 149
    .line 150
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v4, v1, v2}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    invoke-direct {v3, p0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw v3

    .line 170
    :catch_0
    new-instance v2, Labrb;

    .line 171
    .line 172
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    new-instance v3, Ljava/lang/StringBuilder;

    .line 177
    .line 178
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    invoke-direct {v2, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    throw v2

    .line 198
    nop

    .line 199
    :pswitch_data_0
    .packed-switch 0x8
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final b()I
    .locals 9

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0x10

    .line 10
    .line 11
    const-string v2, " at path "

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const-string v4, "Expected an int but was "

    .line 15
    .line 16
    if-ne v0, v1, :cond_2

    .line 17
    .line 18
    iget-wide v0, p0, Labrf;->n:J

    .line 19
    .line 20
    long-to-int v5, v0

    .line 21
    int-to-long v6, v5

    .line 22
    cmp-long v6, v0, v6

    .line 23
    .line 24
    if-nez v6, :cond_1

    .line 25
    .line 26
    iput v3, p0, Labrf;->f:I

    .line 27
    .line 28
    iget-object v0, p0, Labrf;->d:[I

    .line 29
    .line 30
    iget p0, p0, Labrf;->a:I

    .line 31
    .line 32
    add-int/lit8 p0, p0, -0x1

    .line 33
    .line 34
    aget v1, v0, p0

    .line 35
    .line 36
    add-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    aput v1, v0, p0

    .line 39
    .line 40
    return v5

    .line 41
    :cond_1
    new-instance v3, Labrb;

    .line 42
    .line 43
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    new-instance v5, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    invoke-direct {v5, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v5, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    invoke-virtual {v5, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-direct {v3, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw v3

    .line 69
    :cond_2
    const/16 v1, 0x8

    .line 70
    .line 71
    const/16 v5, 0xb

    .line 72
    .line 73
    const/16 v6, 0x9

    .line 74
    .line 75
    if-eq v0, v1, :cond_5

    .line 76
    .line 77
    if-eq v0, v6, :cond_5

    .line 78
    .line 79
    if-eq v0, v5, :cond_4

    .line 80
    .line 81
    const/16 v1, 0x11

    .line 82
    .line 83
    if-ne v0, v1, :cond_3

    .line 84
    .line 85
    iget-object v0, p0, Labrf;->m:Ladzg;

    .line 86
    .line 87
    iget v1, p0, Labrf;->o:I

    .line 88
    .line 89
    int-to-long v6, v1

    .line 90
    invoke-virtual {v0, v6, v7}, Ladzg;->q(J)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    iput-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_3
    new-instance v0, Labrb;

    .line 98
    .line 99
    invoke-static {p0, v4}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    throw v0

    .line 107
    :cond_4
    iget-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 108
    .line 109
    if-nez v0, :cond_7

    .line 110
    .line 111
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 112
    .line 113
    const-string v0, "Required value was null."

    .line 114
    .line 115
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    throw p0

    .line 119
    :cond_5
    if-ne v0, v6, :cond_6

    .line 120
    .line 121
    sget-object v0, Labrf;->i:Ladzj;

    .line 122
    .line 123
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    goto :goto_0

    .line 128
    :cond_6
    sget-object v0, Labrf;->h:Ladzj;

    .line 129
    .line 130
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    :goto_0
    iput-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 135
    .line 136
    :try_start_0
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    iput v3, p0, Labrf;->f:I

    .line 141
    .line 142
    iget-object v6, p0, Labrf;->d:[I

    .line 143
    .line 144
    iget v7, p0, Labrf;->a:I

    .line 145
    .line 146
    add-int/lit8 v7, v7, -0x1

    .line 147
    .line 148
    aget v8, v6, v7

    .line 149
    .line 150
    add-int/lit8 v8, v8, 0x1

    .line 151
    .line 152
    aput v8, v6, v7
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :catch_0
    :cond_7
    :goto_1
    iput v5, p0, Labrf;->f:I

    .line 156
    .line 157
    :try_start_1
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 158
    .line 159
    .line 160
    move-result-wide v5
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 161
    double-to-int v1, v5

    .line 162
    int-to-double v7, v1

    .line 163
    cmpg-double v5, v7, v5

    .line 164
    .line 165
    if-nez v5, :cond_8

    .line 166
    .line 167
    const/4 v0, 0x0

    .line 168
    iput-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 169
    .line 170
    iput v3, p0, Labrf;->f:I

    .line 171
    .line 172
    iget-object v0, p0, Labrf;->d:[I

    .line 173
    .line 174
    iget p0, p0, Labrf;->a:I

    .line 175
    .line 176
    add-int/lit8 p0, p0, -0x1

    .line 177
    .line 178
    aget v2, v0, p0

    .line 179
    .line 180
    add-int/lit8 v2, v2, 0x1

    .line 181
    .line 182
    aput v2, v0, p0

    .line 183
    .line 184
    :goto_2
    move v5, v1

    .line 185
    return v5

    .line 186
    :cond_8
    new-instance v1, Labrb;

    .line 187
    .line 188
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    new-instance v3, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    invoke-direct {v1, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    throw v1

    .line 214
    :catch_1
    new-instance v1, Labrb;

    .line 215
    .line 216
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    new-instance v3, Ljava/lang/StringBuilder;

    .line 221
    .line 222
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 226
    .line 227
    .line 228
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 229
    .line 230
    .line 231
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    invoke-direct {v1, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    throw v1
.end method

.method public final c()J
    .locals 9

    .line 1
    const-string v0, " at path "

    .line 2
    .line 3
    iget v1, p0, Labrf;->f:I

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Labrf;->q()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    :cond_0
    const/16 v2, 0x10

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    iput v3, p0, Labrf;->f:I

    .line 17
    .line 18
    iget-object v0, p0, Labrf;->d:[I

    .line 19
    .line 20
    iget v1, p0, Labrf;->a:I

    .line 21
    .line 22
    add-int/lit8 v1, v1, -0x1

    .line 23
    .line 24
    aget v2, v0, v1

    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    aput v2, v0, v1

    .line 29
    .line 30
    iget-wide v0, p0, Labrf;->n:J

    .line 31
    .line 32
    goto :goto_2

    .line 33
    :cond_1
    const/16 v2, 0x11

    .line 34
    .line 35
    const/16 v4, 0xb

    .line 36
    .line 37
    const-string v5, "Expected a long but was "

    .line 38
    .line 39
    if-ne v1, v2, :cond_2

    .line 40
    .line 41
    iget-object v1, p0, Labrf;->m:Ladzg;

    .line 42
    .line 43
    iget v2, p0, Labrf;->o:I

    .line 44
    .line 45
    int-to-long v6, v2

    .line 46
    invoke-virtual {v1, v6, v7}, Ladzg;->q(J)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    const/16 v2, 0x9

    .line 54
    .line 55
    if-eq v1, v2, :cond_4

    .line 56
    .line 57
    const/16 v2, 0x8

    .line 58
    .line 59
    if-ne v1, v2, :cond_3

    .line 60
    .line 61
    sget-object v1, Labrf;->h:Ladzj;

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_3
    if-eq v1, v4, :cond_5

    .line 65
    .line 66
    new-instance v0, Labrb;

    .line 67
    .line 68
    invoke-static {p0, v5}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v0

    .line 76
    :cond_4
    sget-object v1, Labrf;->i:Ladzj;

    .line 77
    .line 78
    :goto_0
    invoke-direct {p0, v1}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 83
    .line 84
    :try_start_0
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    invoke-static {v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 88
    .line 89
    .line 90
    move-result-wide v1

    .line 91
    iput v3, p0, Labrf;->f:I

    .line 92
    .line 93
    iget-object v6, p0, Labrf;->d:[I

    .line 94
    .line 95
    iget v7, p0, Labrf;->a:I

    .line 96
    .line 97
    add-int/lit8 v7, v7, -0x1

    .line 98
    .line 99
    aget v8, v6, v7

    .line 100
    .line 101
    add-int/lit8 v8, v8, 0x1

    .line 102
    .line 103
    aput v8, v6, v7
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 104
    .line 105
    move-wide v0, v1

    .line 106
    goto :goto_2

    .line 107
    :catch_0
    :cond_5
    :goto_1
    iput v4, p0, Labrf;->f:I

    .line 108
    .line 109
    :try_start_1
    new-instance v1, Ljava/math/BigDecimal;

    .line 110
    .line 111
    iget-object v2, p0, Labrf;->g:Ljava/lang/String;

    .line 112
    .line 113
    invoke-direct {v1, v2}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v1}, Ljava/math/BigDecimal;->longValueExact()J

    .line 117
    .line 118
    .line 119
    move-result-wide v0
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/ArithmeticException; {:try_start_1 .. :try_end_1} :catch_1

    .line 120
    const/4 v2, 0x0

    .line 121
    iput-object v2, p0, Labrf;->g:Ljava/lang/String;

    .line 122
    .line 123
    iput v3, p0, Labrf;->f:I

    .line 124
    .line 125
    iget-object v2, p0, Labrf;->d:[I

    .line 126
    .line 127
    iget p0, p0, Labrf;->a:I

    .line 128
    .line 129
    add-int/lit8 p0, p0, -0x1

    .line 130
    .line 131
    aget v3, v2, p0

    .line 132
    .line 133
    add-int/lit8 v3, v3, 0x1

    .line 134
    .line 135
    aput v3, v2, p0

    .line 136
    .line 137
    :goto_2
    return-wide v0

    .line 138
    :catch_1
    new-instance v1, Labrb;

    .line 139
    .line 140
    iget-object v2, p0, Labrf;->g:Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    new-instance v3, Ljava/lang/StringBuilder;

    .line 147
    .line 148
    invoke-direct {v3, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 155
    .line 156
    .line 157
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-direct {v1, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    throw v1

    .line 168
    :catch_2
    new-instance v1, Labrb;

    .line 169
    .line 170
    iget-object v2, p0, Labrf;->g:Ljava/lang/String;

    .line 171
    .line 172
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    new-instance v3, Ljava/lang/StringBuilder;

    .line 177
    .line 178
    invoke-direct {v3, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    invoke-direct {v1, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    throw v1
.end method

.method public final close()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Labrf;->f:I

    .line 3
    .line 4
    iget-object v1, p0, Labrf;->b:[I

    .line 5
    .line 6
    const/16 v2, 0x8

    .line 7
    .line 8
    aput v2, v1, v0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput v0, p0, Labrf;->a:I

    .line 12
    .line 13
    iget-object p0, p0, Labrf;->m:Ladzg;

    .line 14
    .line 15
    invoke-virtual {p0}, Ladzg;->z()V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final e()Ljava/lang/String;
    .locals 3

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0x10

    .line 10
    .line 11
    if-eq v0, v1, :cond_2

    .line 12
    .line 13
    const/16 v1, 0x11

    .line 14
    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    packed-switch v0, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    new-instance v0, Labrb;

    .line 21
    .line 22
    const-string v1, "Expected a string but was "

    .line 23
    .line 24
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw v0

    .line 32
    :pswitch_0
    iget-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_1
    invoke-direct {p0}, Labrf;->w()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_2
    sget-object v0, Labrf;->i:Ladzj;

    .line 47
    .line 48
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    goto :goto_0

    .line 53
    :pswitch_3
    sget-object v0, Labrf;->h:Ladzj;

    .line 54
    .line 55
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    goto :goto_0

    .line 60
    :cond_1
    iget-object v0, p0, Labrf;->m:Ladzg;

    .line 61
    .line 62
    iget v1, p0, Labrf;->o:I

    .line 63
    .line 64
    int-to-long v1, v1

    .line 65
    invoke-virtual {v0, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    goto :goto_0

    .line 70
    :cond_2
    iget-wide v0, p0, Labrf;->n:J

    .line 71
    .line 72
    invoke-static {v0, v1}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    :goto_0
    const/4 v1, 0x0

    .line 77
    iput v1, p0, Labrf;->f:I

    .line 78
    .line 79
    iget-object v1, p0, Labrf;->d:[I

    .line 80
    .line 81
    iget p0, p0, Labrf;->a:I

    .line 82
    .line 83
    add-int/lit8 p0, p0, -0x1

    .line 84
    .line 85
    aget v2, v1, p0

    .line 86
    .line 87
    add-int/lit8 v2, v2, 0x1

    .line 88
    .line 89
    aput v2, v1, p0

    .line 90
    .line 91
    return-object v0

    .line 92
    nop

    .line 93
    :pswitch_data_0
    .packed-switch 0x8
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final f()V
    .locals 3

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x3

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    invoke-virtual {p0, v0}, Labre;->j(I)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Labrf;->d:[I

    .line 17
    .line 18
    iget v1, p0, Labrf;->a:I

    .line 19
    .line 20
    add-int/lit8 v1, v1, -0x1

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    aput v2, v0, v1

    .line 24
    .line 25
    iput v2, p0, Labrf;->f:I

    .line 26
    .line 27
    return-void

    .line 28
    :cond_1
    new-instance v0, Labrb;

    .line 29
    .line 30
    const-string v1, "Expected BEGIN_ARRAY but was "

    .line 31
    .line 32
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw v0
.end method

.method public final g()V
    .locals 2

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x3

    .line 13
    invoke-virtual {p0, v0}, Labre;->j(I)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput v0, p0, Labrf;->f:I

    .line 18
    .line 19
    return-void

    .line 20
    :cond_1
    new-instance v0, Labrb;

    .line 21
    .line 22
    const-string v1, "Expected BEGIN_OBJECT but was "

    .line 23
    .line 24
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw v0
.end method

.method public final h()V
    .locals 3

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x4

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget v0, p0, Labrf;->a:I

    .line 13
    .line 14
    add-int/lit8 v1, v0, -0x1

    .line 15
    .line 16
    iput v1, p0, Labrf;->a:I

    .line 17
    .line 18
    iget-object v1, p0, Labrf;->d:[I

    .line 19
    .line 20
    add-int/lit8 v0, v0, -0x2

    .line 21
    .line 22
    aget v2, v1, v0

    .line 23
    .line 24
    add-int/lit8 v2, v2, 0x1

    .line 25
    .line 26
    aput v2, v1, v0

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput v0, p0, Labrf;->f:I

    .line 30
    .line 31
    return-void

    .line 32
    :cond_1
    new-instance v0, Labrb;

    .line 33
    .line 34
    const-string v1, "Expected END_ARRAY but was "

    .line 35
    .line 36
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw v0
.end method

.method public final i()V
    .locals 4

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x2

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget v0, p0, Labrf;->a:I

    .line 13
    .line 14
    add-int/lit8 v1, v0, -0x1

    .line 15
    .line 16
    iput v1, p0, Labrf;->a:I

    .line 17
    .line 18
    iget-object v2, p0, Labrf;->c:[Ljava/lang/String;

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    aput-object v3, v2, v1

    .line 22
    .line 23
    iget-object v1, p0, Labrf;->d:[I

    .line 24
    .line 25
    add-int/lit8 v0, v0, -0x2

    .line 26
    .line 27
    aget v2, v1, v0

    .line 28
    .line 29
    add-int/lit8 v2, v2, 0x1

    .line 30
    .line 31
    aput v2, v1, v0

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    iput v0, p0, Labrf;->f:I

    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    new-instance v0, Labrb;

    .line 38
    .line 39
    const-string v1, "Expected END_OBJECT but was "

    .line 40
    .line 41
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw v0
.end method

.method public final k()V
    .locals 2

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xe

    .line 10
    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    invoke-direct {p0}, Labrf;->A()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    const/16 v1, 0xd

    .line 18
    .line 19
    if-ne v0, v1, :cond_2

    .line 20
    .line 21
    sget-object v0, Labrf;->i:Ladzj;

    .line 22
    .line 23
    invoke-direct {p0, v0}, Labrf;->y(Ladzj;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    const/16 v1, 0xc

    .line 28
    .line 29
    if-ne v0, v1, :cond_3

    .line 30
    .line 31
    sget-object v0, Labrf;->h:Ladzj;

    .line 32
    .line 33
    invoke-direct {p0, v0}, Labrf;->y(Ladzj;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_3
    const/16 v1, 0xf

    .line 38
    .line 39
    if-ne v0, v1, :cond_4

    .line 40
    .line 41
    :goto_0
    const/4 v0, 0x0

    .line 42
    iput v0, p0, Labrf;->f:I

    .line 43
    .line 44
    iget-object v0, p0, Labrf;->c:[Ljava/lang/String;

    .line 45
    .line 46
    iget p0, p0, Labrf;->a:I

    .line 47
    .line 48
    add-int/lit8 p0, p0, -0x1

    .line 49
    .line 50
    const-string v1, "null"

    .line 51
    .line 52
    aput-object v1, v0, p0

    .line 53
    .line 54
    return-void

    .line 55
    :cond_4
    new-instance v0, Labrb;

    .line 56
    .line 57
    const-string v1, "Expected a name but was "

    .line 58
    .line 59
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw v0
.end method

.method public final l()V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Labrf;->f:I

    .line 4
    .line 5
    if-nez v2, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Labrf;->q()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    :cond_0
    const-string v3, "Expected a value but was "

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    packed-switch v2, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    :pswitch_0
    goto :goto_2

    .line 18
    :pswitch_1
    new-instance v0, Labrb;

    .line 19
    .line 20
    invoke-static {p0, v3}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw v0

    .line 28
    :pswitch_2
    iget-object v2, p0, Labrf;->m:Ladzg;

    .line 29
    .line 30
    iget v3, p0, Labrf;->o:I

    .line 31
    .line 32
    int-to-long v5, v3

    .line 33
    invoke-virtual {v2, v5, v6}, Ladzg;->B(J)V

    .line 34
    .line 35
    .line 36
    goto :goto_2

    .line 37
    :pswitch_3
    invoke-direct {p0}, Labrf;->A()V

    .line 38
    .line 39
    .line 40
    goto :goto_2

    .line 41
    :pswitch_4
    sget-object v2, Labrf;->i:Ladzj;

    .line 42
    .line 43
    invoke-direct {p0, v2}, Labrf;->y(Ladzj;)V

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :pswitch_5
    sget-object v2, Labrf;->h:Ladzj;

    .line 48
    .line 49
    invoke-direct {p0, v2}, Labrf;->y(Ladzj;)V

    .line 50
    .line 51
    .line 52
    goto :goto_2

    .line 53
    :pswitch_6
    add-int/lit8 v1, v1, -0x1

    .line 54
    .line 55
    if-ltz v1, :cond_1

    .line 56
    .line 57
    iget v2, p0, Labrf;->a:I

    .line 58
    .line 59
    add-int/lit8 v2, v2, -0x1

    .line 60
    .line 61
    iput v2, p0, Labrf;->a:I

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_1
    new-instance v0, Labrb;

    .line 65
    .line 66
    invoke-static {p0, v3}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw v0

    .line 74
    :pswitch_7
    invoke-virtual {p0, v4}, Labre;->j(I)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :pswitch_8
    add-int/lit8 v1, v1, -0x1

    .line 79
    .line 80
    if-ltz v1, :cond_2

    .line 81
    .line 82
    iget v2, p0, Labrf;->a:I

    .line 83
    .line 84
    add-int/lit8 v2, v2, -0x1

    .line 85
    .line 86
    iput v2, p0, Labrf;->a:I

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_2
    new-instance v0, Labrb;

    .line 90
    .line 91
    invoke-static {p0, v3}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw v0

    .line 99
    :pswitch_9
    const/4 v2, 0x3

    .line 100
    invoke-virtual {p0, v2}, Labre;->j(I)V

    .line 101
    .line 102
    .line 103
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 104
    .line 105
    :goto_2
    iput v0, p0, Labrf;->f:I

    .line 106
    .line 107
    if-nez v1, :cond_3

    .line 108
    .line 109
    iget-object v0, p0, Labrf;->d:[I

    .line 110
    .line 111
    iget v1, p0, Labrf;->a:I

    .line 112
    .line 113
    add-int/lit8 v1, v1, -0x1

    .line 114
    .line 115
    aget v2, v0, v1

    .line 116
    .line 117
    add-int/2addr v2, v4

    .line 118
    aput v2, v0, v1

    .line 119
    .line 120
    iget-object p0, p0, Labrf;->c:[Ljava/lang/String;

    .line 121
    .line 122
    const-string v0, "null"

    .line 123
    .line 124
    aput-object v0, p0, v1

    .line 125
    .line 126
    return-void

    .line 127
    :cond_3
    goto :goto_0

    .line 128
    nop

    .line 129
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_0
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_0
        :pswitch_0
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public final m()Z
    .locals 1

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 p0, 0x2

    .line 10
    if-eq v0, p0, :cond_1

    .line 11
    .line 12
    const/4 p0, 0x4

    .line 13
    if-eq v0, p0, :cond_1

    .line 14
    .line 15
    const/16 p0, 0x12

    .line 16
    .line 17
    if-eq v0, p0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final n()I
    .locals 1

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    const/16 p0, 0xa

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_0
    const/4 p0, 0x7

    .line 16
    goto :goto_0

    .line 17
    :pswitch_1
    const/4 p0, 0x5

    .line 18
    goto :goto_0

    .line 19
    :pswitch_2
    const/4 p0, 0x6

    .line 20
    goto :goto_0

    .line 21
    :pswitch_3
    const/16 p0, 0x9

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_4
    const/16 p0, 0x8

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_5
    const/4 p0, 0x2

    .line 28
    goto :goto_0

    .line 29
    :pswitch_6
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :pswitch_7
    const/4 p0, 0x4

    .line 32
    goto :goto_0

    .line 33
    :pswitch_8
    const/4 p0, 0x3

    .line 34
    :goto_0
    return p0

    .line 35
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final o()V
    .locals 2

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x7

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput v0, p0, Labrf;->f:I

    .line 14
    .line 15
    iget-object v0, p0, Labrf;->d:[I

    .line 16
    .line 17
    iget p0, p0, Labrf;->a:I

    .line 18
    .line 19
    add-int/lit8 p0, p0, -0x1

    .line 20
    .line 21
    aget v1, v0, p0

    .line 22
    .line 23
    add-int/lit8 v1, v1, 0x1

    .line 24
    .line 25
    aput v1, v0, p0

    .line 26
    .line 27
    return-void

    .line 28
    :cond_1
    new-instance v0, Labrb;

    .line 29
    .line 30
    const-string v1, "Expected null but was "

    .line 31
    .line 32
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw v0
.end method

.method public final p(Laaqh;)I
    .locals 4

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xc

    .line 10
    .line 11
    const/4 v2, -0x1

    .line 12
    if-lt v0, v1, :cond_4

    .line 13
    .line 14
    const/16 v1, 0xf

    .line 15
    .line 16
    if-gt v0, v1, :cond_4

    .line 17
    .line 18
    if-ne v0, v1, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 21
    .line 22
    invoke-direct {p0, v0, p1}, Labrf;->C(Ljava/lang/String;Laaqh;)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object v0, p0, Labrf;->e:Ladzi;

    .line 28
    .line 29
    iget-object v3, p1, Laaqh;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v3, Ladzy;

    .line 32
    .line 33
    invoke-interface {v0, v3}, Ladzi;->h(Ladzy;)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eq v0, v2, :cond_2

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    iput v1, p0, Labrf;->f:I

    .line 41
    .line 42
    iget-object v1, p0, Labrf;->c:[Ljava/lang/String;

    .line 43
    .line 44
    iget p0, p0, Labrf;->a:I

    .line 45
    .line 46
    add-int/2addr p0, v2

    .line 47
    iget-object p1, p1, Laaqh;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p1, [Ljava/lang/String;

    .line 50
    .line 51
    aget-object p1, p1, v0

    .line 52
    .line 53
    aput-object p1, v1, p0

    .line 54
    .line 55
    move v2, v0

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    iget-object v0, p0, Labrf;->c:[Ljava/lang/String;

    .line 58
    .line 59
    iget v3, p0, Labrf;->a:I

    .line 60
    .line 61
    add-int/2addr v3, v2

    .line 62
    aget-object v0, v0, v3

    .line 63
    .line 64
    invoke-virtual {p0}, Labrf;->r()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-direct {p0, v3, p1}, Labrf;->C(Ljava/lang/String;Laaqh;)I

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    if-ne p1, v2, :cond_3

    .line 73
    .line 74
    iput v1, p0, Labrf;->f:I

    .line 75
    .line 76
    iput-object v3, p0, Labrf;->g:Ljava/lang/String;

    .line 77
    .line 78
    iget-object p1, p0, Labrf;->c:[Ljava/lang/String;

    .line 79
    .line 80
    iget p0, p0, Labrf;->a:I

    .line 81
    .line 82
    add-int/2addr p0, v2

    .line 83
    aput-object v0, p1, p0

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_3
    move v2, p1

    .line 87
    :cond_4
    :goto_0
    return v2
.end method

.method public final q()I
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Labrf;->b:[I

    .line 4
    .line 5
    iget v2, v0, Labrf;->a:I

    .line 6
    .line 7
    const/4 v3, -0x1

    .line 8
    add-int/2addr v2, v3

    .line 9
    aget v4, v1, v2

    .line 10
    .line 11
    const/16 v6, 0x22

    .line 12
    .line 13
    const/16 v7, 0x3a

    .line 14
    .line 15
    const-wide/16 v9, 0x1

    .line 16
    .line 17
    const/16 v12, 0x3b

    .line 18
    .line 19
    const/16 v13, 0x2c

    .line 20
    .line 21
    const-wide/16 v14, 0x0

    .line 22
    .line 23
    const/16 v17, 0x4

    .line 24
    .line 25
    const/16 v18, 0x7

    .line 26
    .line 27
    const/4 v11, 0x5

    .line 28
    const/16 v19, 0x2

    .line 29
    .line 30
    const/4 v8, 0x0

    .line 31
    const/4 v5, 0x1

    .line 32
    packed-switch v4, :pswitch_data_0

    .line 33
    .line 34
    .line 35
    :pswitch_0
    const/16 v1, 0x8

    .line 36
    .line 37
    if-eq v4, v1, :cond_38

    .line 38
    .line 39
    goto/16 :goto_2

    .line 40
    .line 41
    :pswitch_1
    const/4 v0, 0x0

    .line 42
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    throw v0

    .line 46
    :pswitch_2
    invoke-direct {v0, v8}, Labrf;->u(Z)I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-ne v1, v3, :cond_0

    .line 51
    .line 52
    const/16 v1, 0x12

    .line 53
    .line 54
    goto/16 :goto_0

    .line 55
    .line 56
    :cond_0
    invoke-direct {v0}, Labrf;->x()V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_2

    .line 60
    .line 61
    :pswitch_3
    aput v18, v1, v2

    .line 62
    .line 63
    goto/16 :goto_2

    .line 64
    .line 65
    :pswitch_4
    aput v11, v1, v2

    .line 66
    .line 67
    invoke-direct {v0, v5}, Labrf;->u(Z)I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    int-to-char v1, v1

    .line 72
    iget-object v2, v0, Labrf;->m:Ladzg;

    .line 73
    .line 74
    invoke-virtual {v2}, Ladzg;->d()B

    .line 75
    .line 76
    .line 77
    if-eq v1, v7, :cond_d

    .line 78
    .line 79
    const/16 v3, 0x3d

    .line 80
    .line 81
    if-ne v1, v3, :cond_1

    .line 82
    .line 83
    invoke-direct {v0}, Labrf;->x()V

    .line 84
    .line 85
    .line 86
    iget-object v1, v0, Labrf;->e:Ladzi;

    .line 87
    .line 88
    invoke-interface {v1, v9, v10}, Ladzi;->D(J)Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-eqz v1, :cond_d

    .line 93
    .line 94
    invoke-virtual {v2, v14, v15}, Ladzg;->c(J)B

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    int-to-char v1, v1

    .line 99
    const/16 v3, 0x3e

    .line 100
    .line 101
    if-ne v1, v3, :cond_d

    .line 102
    .line 103
    invoke-virtual {v2}, Ladzg;->d()B

    .line 104
    .line 105
    .line 106
    goto/16 :goto_2

    .line 107
    .line 108
    :cond_1
    new-instance v1, Labrc;

    .line 109
    .line 110
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    const-string v2, "Expected \':\' at path "

    .line 115
    .line 116
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw v1

    .line 124
    :pswitch_5
    aput v17, v1, v2

    .line 125
    .line 126
    const/16 v1, 0x7d

    .line 127
    .line 128
    if-ne v4, v11, :cond_4

    .line 129
    .line 130
    invoke-direct {v0, v5}, Labrf;->u(Z)I

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    int-to-char v2, v2

    .line 135
    iget-object v3, v0, Labrf;->m:Ladzg;

    .line 136
    .line 137
    invoke-virtual {v3}, Ladzg;->d()B

    .line 138
    .line 139
    .line 140
    if-eq v2, v13, :cond_3

    .line 141
    .line 142
    if-eq v2, v12, :cond_2

    .line 143
    .line 144
    if-eq v2, v1, :cond_7

    .line 145
    .line 146
    new-instance v1, Labrc;

    .line 147
    .line 148
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    const-string v2, "Unterminated object at path "

    .line 153
    .line 154
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    throw v1

    .line 162
    :cond_2
    invoke-direct {v0}, Labrf;->x()V

    .line 163
    .line 164
    .line 165
    :cond_3
    move v4, v11

    .line 166
    :cond_4
    invoke-direct {v0, v5}, Labrf;->u(Z)I

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    int-to-char v2, v2

    .line 171
    if-eq v2, v6, :cond_a

    .line 172
    .line 173
    const/16 v3, 0x27

    .line 174
    .line 175
    if-eq v2, v3, :cond_9

    .line 176
    .line 177
    const-string v3, "Expected name at path "

    .line 178
    .line 179
    if-eq v2, v1, :cond_6

    .line 180
    .line 181
    invoke-direct {v0}, Labrf;->x()V

    .line 182
    .line 183
    .line 184
    invoke-direct {v0, v2}, Labrf;->B(I)Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-eqz v1, :cond_5

    .line 189
    .line 190
    const/16 v1, 0xe

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_5
    new-instance v1, Labrc;

    .line 194
    .line 195
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    throw v1

    .line 207
    :cond_6
    if-eq v4, v11, :cond_8

    .line 208
    .line 209
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 210
    .line 211
    invoke-virtual {v1}, Ladzg;->d()B

    .line 212
    .line 213
    .line 214
    :cond_7
    move/from16 v11, v19

    .line 215
    .line 216
    goto :goto_1

    .line 217
    :cond_8
    new-instance v1, Labrc;

    .line 218
    .line 219
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    throw v1

    .line 231
    :cond_9
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 232
    .line 233
    invoke-virtual {v1}, Ladzg;->d()B

    .line 234
    .line 235
    .line 236
    invoke-direct {v0}, Labrf;->x()V

    .line 237
    .line 238
    .line 239
    const/16 v1, 0xc

    .line 240
    .line 241
    goto :goto_0

    .line 242
    :cond_a
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 243
    .line 244
    invoke-virtual {v1}, Ladzg;->d()B

    .line 245
    .line 246
    .line 247
    const/16 v1, 0xd

    .line 248
    .line 249
    :goto_0
    move v11, v1

    .line 250
    goto :goto_1

    .line 251
    :pswitch_6
    invoke-direct {v0, v5}, Labrf;->u(Z)I

    .line 252
    .line 253
    .line 254
    move-result v1

    .line 255
    int-to-char v1, v1

    .line 256
    iget-object v2, v0, Labrf;->m:Ladzg;

    .line 257
    .line 258
    invoke-virtual {v2}, Ladzg;->d()B

    .line 259
    .line 260
    .line 261
    if-eq v1, v13, :cond_d

    .line 262
    .line 263
    if-eq v1, v12, :cond_c

    .line 264
    .line 265
    const/16 v2, 0x5d

    .line 266
    .line 267
    if-ne v1, v2, :cond_b

    .line 268
    .line 269
    move/from16 v11, v17

    .line 270
    .line 271
    :goto_1
    iput v11, v0, Labrf;->f:I

    .line 272
    .line 273
    return v11

    .line 274
    :cond_b
    new-instance v1, Labrc;

    .line 275
    .line 276
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    const-string v2, "Unterminated array at path "

    .line 281
    .line 282
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    throw v1

    .line 290
    :cond_c
    invoke-direct {v0}, Labrf;->x()V

    .line 291
    .line 292
    .line 293
    goto :goto_2

    .line 294
    :pswitch_7
    aput v19, v1, v2

    .line 295
    .line 296
    :cond_d
    :goto_2
    invoke-direct {v0, v5}, Labrf;->u(Z)I

    .line 297
    .line 298
    .line 299
    move-result v1

    .line 300
    int-to-char v1, v1

    .line 301
    if-eq v1, v6, :cond_36

    .line 302
    .line 303
    const/16 v3, 0x27

    .line 304
    .line 305
    if-eq v1, v3, :cond_35

    .line 306
    .line 307
    const-string v2, "Unexpected value at path "

    .line 308
    .line 309
    if-eq v1, v13, :cond_33

    .line 310
    .line 311
    if-eq v1, v12, :cond_33

    .line 312
    .line 313
    const/16 v3, 0x5b

    .line 314
    .line 315
    const/4 v6, 0x3

    .line 316
    if-eq v1, v3, :cond_32

    .line 317
    .line 318
    const/16 v3, 0x5d

    .line 319
    .line 320
    if-eq v1, v3, :cond_2f

    .line 321
    .line 322
    iget-object v2, v0, Labrf;->m:Ladzg;

    .line 323
    .line 324
    const/16 v3, 0x7b

    .line 325
    .line 326
    if-eq v1, v3, :cond_2e

    .line 327
    .line 328
    invoke-virtual {v2, v14, v15}, Ladzg;->c(J)B

    .line 329
    .line 330
    .line 331
    move-result v1

    .line 332
    int-to-char v1, v1

    .line 333
    const/16 v3, 0x46

    .line 334
    .line 335
    if-eq v1, v3, :cond_10

    .line 336
    .line 337
    const/16 v3, 0x4e

    .line 338
    .line 339
    if-eq v1, v3, :cond_f

    .line 340
    .line 341
    const/16 v3, 0x54

    .line 342
    .line 343
    if-eq v1, v3, :cond_e

    .line 344
    .line 345
    const/16 v3, 0x66

    .line 346
    .line 347
    if-eq v1, v3, :cond_10

    .line 348
    .line 349
    const/16 v3, 0x6e

    .line 350
    .line 351
    if-eq v1, v3, :cond_f

    .line 352
    .line 353
    const/16 v3, 0x74

    .line 354
    .line 355
    if-eq v1, v3, :cond_e

    .line 356
    .line 357
    move-wide/from16 v20, v9

    .line 358
    .line 359
    move-wide/from16 v22, v14

    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_e
    const-string v1, "TRUE"

    .line 363
    .line 364
    const-string v3, "true"

    .line 365
    .line 366
    move v12, v11

    .line 367
    goto :goto_3

    .line 368
    :cond_f
    const-string v1, "NULL"

    .line 369
    .line 370
    const-string v3, "null"

    .line 371
    .line 372
    move/from16 v12, v18

    .line 373
    .line 374
    goto :goto_3

    .line 375
    :cond_10
    const-string v1, "FALSE"

    .line 376
    .line 377
    const-string v3, "false"

    .line 378
    .line 379
    const/4 v12, 0x6

    .line 380
    :goto_3
    move v13, v5

    .line 381
    :goto_4
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 382
    .line 383
    .line 384
    move-result v8

    .line 385
    move-wide/from16 v20, v9

    .line 386
    .line 387
    iget-object v9, v0, Labrf;->e:Ladzi;

    .line 388
    .line 389
    move-wide/from16 v22, v14

    .line 390
    .line 391
    if-ge v13, v8, :cond_12

    .line 392
    .line 393
    int-to-long v14, v13

    .line 394
    add-long v4, v14, v20

    .line 395
    .line 396
    invoke-interface {v9, v4, v5}, Ladzi;->D(J)Z

    .line 397
    .line 398
    .line 399
    move-result v4

    .line 400
    if-eqz v4, :cond_13

    .line 401
    .line 402
    invoke-virtual {v2, v14, v15}, Ladzg;->c(J)B

    .line 403
    .line 404
    .line 405
    move-result v4

    .line 406
    int-to-char v4, v4

    .line 407
    invoke-virtual {v3, v13}, Ljava/lang/String;->charAt(I)C

    .line 408
    .line 409
    .line 410
    move-result v5

    .line 411
    if-eq v4, v5, :cond_11

    .line 412
    .line 413
    invoke-virtual {v1, v13}, Ljava/lang/String;->charAt(I)C

    .line 414
    .line 415
    .line 416
    move-result v5

    .line 417
    if-ne v4, v5, :cond_13

    .line 418
    .line 419
    :cond_11
    add-int/lit8 v13, v13, 0x1

    .line 420
    .line 421
    move-wide/from16 v9, v20

    .line 422
    .line 423
    move-wide/from16 v14, v22

    .line 424
    .line 425
    goto :goto_4

    .line 426
    :cond_12
    add-int/lit8 v1, v8, 0x1

    .line 427
    .line 428
    int-to-long v3, v8

    .line 429
    int-to-long v13, v1

    .line 430
    invoke-interface {v9, v13, v14}, Ladzi;->D(J)Z

    .line 431
    .line 432
    .line 433
    move-result v1

    .line 434
    if-eqz v1, :cond_14

    .line 435
    .line 436
    invoke-virtual {v2, v3, v4}, Ladzg;->c(J)B

    .line 437
    .line 438
    .line 439
    move-result v1

    .line 440
    invoke-direct {v0, v1}, Labrf;->B(I)Z

    .line 441
    .line 442
    .line 443
    move-result v1

    .line 444
    if-eqz v1, :cond_14

    .line 445
    .line 446
    :cond_13
    const/4 v8, 0x0

    .line 447
    goto :goto_5

    .line 448
    :cond_14
    invoke-virtual {v2, v3, v4}, Ladzg;->B(J)V

    .line 449
    .line 450
    .line 451
    iput v12, v0, Labrf;->f:I

    .line 452
    .line 453
    move v8, v12

    .line 454
    :goto_5
    if-nez v8, :cond_2d

    .line 455
    .line 456
    move-wide/from16 v4, v22

    .line 457
    .line 458
    move-wide v12, v4

    .line 459
    const/4 v1, 0x0

    .line 460
    const/4 v3, 0x1

    .line 461
    const/4 v8, 0x0

    .line 462
    :goto_6
    iget-object v9, v0, Labrf;->e:Ladzi;

    .line 463
    .line 464
    add-long v14, v4, v20

    .line 465
    .line 466
    invoke-interface {v9, v14, v15}, Ladzi;->D(J)Z

    .line 467
    .line 468
    .line 469
    move-result v9

    .line 470
    if-nez v9, :cond_15

    .line 471
    .line 472
    move/from16 v6, v19

    .line 473
    .line 474
    goto/16 :goto_8

    .line 475
    .line 476
    :cond_15
    invoke-virtual {v2, v4, v5}, Ladzg;->c(J)B

    .line 477
    .line 478
    .line 479
    move-result v9

    .line 480
    int-to-char v9, v9

    .line 481
    const/16 v10, 0x2b

    .line 482
    .line 483
    if-eq v9, v10, :cond_28

    .line 484
    .line 485
    const/16 v10, 0x45

    .line 486
    .line 487
    if-eq v9, v10, :cond_26

    .line 488
    .line 489
    const/16 v10, 0x65

    .line 490
    .line 491
    if-eq v9, v10, :cond_26

    .line 492
    .line 493
    const/16 v10, 0x2d

    .line 494
    .line 495
    if-eq v9, v10, :cond_24

    .line 496
    .line 497
    const/16 v10, 0x2e

    .line 498
    .line 499
    if-eq v9, v10, :cond_23

    .line 500
    .line 501
    const/16 v10, 0x30

    .line 502
    .line 503
    if-lt v9, v10, :cond_1c

    .line 504
    .line 505
    if-ge v9, v7, :cond_1c

    .line 506
    .line 507
    if-eqz v8, :cond_1b

    .line 508
    .line 509
    const/4 v10, 0x1

    .line 510
    if-eq v8, v10, :cond_1b

    .line 511
    .line 512
    move/from16 v4, v19

    .line 513
    .line 514
    if-eq v8, v4, :cond_18

    .line 515
    .line 516
    if-eq v8, v6, :cond_17

    .line 517
    .line 518
    if-eq v8, v11, :cond_16

    .line 519
    .line 520
    const/4 v4, 0x6

    .line 521
    if-ne v8, v4, :cond_2a

    .line 522
    .line 523
    :cond_16
    move/from16 v8, v18

    .line 524
    .line 525
    goto/16 :goto_b

    .line 526
    .line 527
    :cond_17
    move/from16 v8, v17

    .line 528
    .line 529
    goto/16 :goto_b

    .line 530
    .line 531
    :cond_18
    cmp-long v5, v12, v22

    .line 532
    .line 533
    if-eqz v5, :cond_2b

    .line 534
    .line 535
    add-int/lit8 v9, v9, -0x30

    .line 536
    .line 537
    const-wide/16 v24, 0xa

    .line 538
    .line 539
    mul-long v24, v24, v12

    .line 540
    .line 541
    const-wide v26, -0xcccccccccccccccL

    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    cmp-long v5, v12, v26

    .line 547
    .line 548
    move/from16 v26, v5

    .line 549
    .line 550
    int-to-long v4, v9

    .line 551
    sub-long v24, v24, v4

    .line 552
    .line 553
    if-gtz v26, :cond_1a

    .line 554
    .line 555
    if-nez v26, :cond_19

    .line 556
    .line 557
    cmp-long v4, v24, v12

    .line 558
    .line 559
    if-ltz v4, :cond_1a

    .line 560
    .line 561
    :cond_19
    const/4 v4, 0x0

    .line 562
    goto :goto_7

    .line 563
    :cond_1a
    const/4 v4, 0x1

    .line 564
    :goto_7
    and-int/2addr v3, v4

    .line 565
    move-wide/from16 v12, v24

    .line 566
    .line 567
    goto/16 :goto_b

    .line 568
    .line 569
    :cond_1b
    add-int/lit8 v9, v9, -0x30

    .line 570
    .line 571
    int-to-long v4, v9

    .line 572
    neg-long v12, v4

    .line 573
    const/4 v8, 0x2

    .line 574
    goto/16 :goto_b

    .line 575
    .line 576
    :cond_1c
    invoke-direct {v0, v9}, Labrf;->B(I)Z

    .line 577
    .line 578
    .line 579
    move-result v6

    .line 580
    if-nez v6, :cond_2b

    .line 581
    .line 582
    const/4 v6, 0x2

    .line 583
    :goto_8
    if-ne v8, v6, :cond_21

    .line 584
    .line 585
    if-eqz v3, :cond_20

    .line 586
    .line 587
    const-wide/high16 v6, -0x8000000000000000L

    .line 588
    .line 589
    cmp-long v3, v12, v6

    .line 590
    .line 591
    if-nez v3, :cond_1d

    .line 592
    .line 593
    if-eqz v1, :cond_20

    .line 594
    .line 595
    const/4 v1, 0x1

    .line 596
    :cond_1d
    cmp-long v3, v12, v22

    .line 597
    .line 598
    if-nez v3, :cond_1e

    .line 599
    .line 600
    if-nez v1, :cond_20

    .line 601
    .line 602
    goto :goto_9

    .line 603
    :cond_1e
    if-nez v1, :cond_1f

    .line 604
    .line 605
    :goto_9
    neg-long v12, v12

    .line 606
    :cond_1f
    iput-wide v12, v0, Labrf;->n:J

    .line 607
    .line 608
    invoke-virtual {v2, v4, v5}, Ladzg;->B(J)V

    .line 609
    .line 610
    .line 611
    const/16 v1, 0x10

    .line 612
    .line 613
    iput v1, v0, Labrf;->f:I

    .line 614
    .line 615
    goto :goto_a

    .line 616
    :cond_20
    const/4 v6, 0x2

    .line 617
    const/4 v8, 0x2

    .line 618
    :cond_21
    if-eq v8, v6, :cond_22

    .line 619
    .line 620
    move/from16 v1, v17

    .line 621
    .line 622
    if-eq v8, v1, :cond_22

    .line 623
    .line 624
    move/from16 v1, v18

    .line 625
    .line 626
    if-ne v8, v1, :cond_2b

    .line 627
    .line 628
    :cond_22
    long-to-int v1, v4

    .line 629
    iput v1, v0, Labrf;->o:I

    .line 630
    .line 631
    const/16 v1, 0x11

    .line 632
    .line 633
    iput v1, v0, Labrf;->f:I

    .line 634
    .line 635
    :goto_a
    move v11, v1

    .line 636
    goto :goto_d

    .line 637
    :cond_23
    move/from16 v4, v19

    .line 638
    .line 639
    if-ne v8, v4, :cond_2b

    .line 640
    .line 641
    move v8, v6

    .line 642
    goto :goto_b

    .line 643
    :cond_24
    const/16 v16, 0x6

    .line 644
    .line 645
    if-eqz v8, :cond_25

    .line 646
    .line 647
    if-eq v8, v11, :cond_29

    .line 648
    .line 649
    goto :goto_c

    .line 650
    :cond_25
    const/4 v1, 0x1

    .line 651
    const/4 v8, 0x1

    .line 652
    goto :goto_b

    .line 653
    :cond_26
    move/from16 v4, v19

    .line 654
    .line 655
    if-eq v8, v4, :cond_27

    .line 656
    .line 657
    const/4 v4, 0x4

    .line 658
    if-ne v8, v4, :cond_2b

    .line 659
    .line 660
    :cond_27
    move v8, v11

    .line 661
    goto :goto_b

    .line 662
    :cond_28
    const/16 v16, 0x6

    .line 663
    .line 664
    if-ne v8, v11, :cond_2b

    .line 665
    .line 666
    :cond_29
    move/from16 v8, v16

    .line 667
    .line 668
    :cond_2a
    :goto_b
    move-wide v4, v14

    .line 669
    const/16 v17, 0x4

    .line 670
    .line 671
    const/16 v18, 0x7

    .line 672
    .line 673
    const/16 v19, 0x2

    .line 674
    .line 675
    goto/16 :goto_6

    .line 676
    .line 677
    :cond_2b
    :goto_c
    const/4 v11, 0x0

    .line 678
    :goto_d
    if-nez v11, :cond_37

    .line 679
    .line 680
    move-wide/from16 v3, v22

    .line 681
    .line 682
    invoke-virtual {v2, v3, v4}, Ladzg;->c(J)B

    .line 683
    .line 684
    .line 685
    move-result v1

    .line 686
    invoke-direct {v0, v1}, Labrf;->B(I)Z

    .line 687
    .line 688
    .line 689
    move-result v1

    .line 690
    if-eqz v1, :cond_2c

    .line 691
    .line 692
    invoke-direct {v0}, Labrf;->x()V

    .line 693
    .line 694
    .line 695
    const/16 v1, 0xa

    .line 696
    .line 697
    iput v1, v0, Labrf;->f:I

    .line 698
    .line 699
    const/16 v11, 0xa

    .line 700
    .line 701
    goto :goto_f

    .line 702
    :cond_2c
    new-instance v1, Labrc;

    .line 703
    .line 704
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object v0

    .line 708
    const-string v2, "Expected value at path "

    .line 709
    .line 710
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 711
    .line 712
    .line 713
    move-result-object v0

    .line 714
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 715
    .line 716
    .line 717
    throw v1

    .line 718
    :cond_2d
    move v11, v8

    .line 719
    goto :goto_f

    .line 720
    :cond_2e
    invoke-virtual {v2}, Ladzg;->d()B

    .line 721
    .line 722
    .line 723
    const/4 v10, 0x1

    .line 724
    iput v10, v0, Labrf;->f:I

    .line 725
    .line 726
    move v11, v10

    .line 727
    goto :goto_f

    .line 728
    :cond_2f
    move v10, v5

    .line 729
    if-eq v4, v10, :cond_31

    .line 730
    .line 731
    const/4 v6, 0x2

    .line 732
    if-ne v4, v6, :cond_30

    .line 733
    .line 734
    invoke-direct {v0}, Labrf;->x()V

    .line 735
    .line 736
    .line 737
    const/4 v1, 0x7

    .line 738
    iput v1, v0, Labrf;->f:I

    .line 739
    .line 740
    const/4 v11, 0x7

    .line 741
    goto :goto_f

    .line 742
    :cond_30
    new-instance v1, Labrc;

    .line 743
    .line 744
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 745
    .line 746
    .line 747
    move-result-object v0

    .line 748
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 753
    .line 754
    .line 755
    throw v1

    .line 756
    :cond_31
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 757
    .line 758
    invoke-virtual {v1}, Ladzg;->d()B

    .line 759
    .line 760
    .line 761
    const/4 v1, 0x4

    .line 762
    iput v1, v0, Labrf;->f:I

    .line 763
    .line 764
    goto :goto_e

    .line 765
    :cond_32
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 766
    .line 767
    invoke-virtual {v1}, Ladzg;->d()B

    .line 768
    .line 769
    .line 770
    iput v6, v0, Labrf;->f:I

    .line 771
    .line 772
    move v11, v6

    .line 773
    goto :goto_f

    .line 774
    :cond_33
    move v10, v5

    .line 775
    if-eq v4, v10, :cond_34

    .line 776
    .line 777
    const/4 v6, 0x2

    .line 778
    if-eq v4, v6, :cond_34

    .line 779
    .line 780
    new-instance v1, Labrc;

    .line 781
    .line 782
    invoke-virtual {v0}, Labre;->d()Ljava/lang/String;

    .line 783
    .line 784
    .line 785
    move-result-object v0

    .line 786
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 787
    .line 788
    .line 789
    move-result-object v0

    .line 790
    invoke-direct {v1, v0}, Labrc;-><init>(Ljava/lang/String;)V

    .line 791
    .line 792
    .line 793
    throw v1

    .line 794
    :cond_34
    invoke-direct {v0}, Labrf;->x()V

    .line 795
    .line 796
    .line 797
    const/4 v1, 0x7

    .line 798
    iput v1, v0, Labrf;->f:I

    .line 799
    .line 800
    goto :goto_e

    .line 801
    :cond_35
    invoke-direct {v0}, Labrf;->x()V

    .line 802
    .line 803
    .line 804
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 805
    .line 806
    invoke-virtual {v1}, Ladzg;->d()B

    .line 807
    .line 808
    .line 809
    const/16 v1, 0x8

    .line 810
    .line 811
    iput v1, v0, Labrf;->f:I

    .line 812
    .line 813
    :goto_e
    move v11, v1

    .line 814
    goto :goto_f

    .line 815
    :cond_36
    iget-object v1, v0, Labrf;->m:Ladzg;

    .line 816
    .line 817
    invoke-virtual {v1}, Ladzg;->d()B

    .line 818
    .line 819
    .line 820
    const/16 v11, 0x9

    .line 821
    .line 822
    iput v11, v0, Labrf;->f:I

    .line 823
    .line 824
    :cond_37
    :goto_f
    return v11

    .line 825
    :cond_38
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 826
    .line 827
    const-string v1, "JsonReader is closed"

    .line 828
    .line 829
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 830
    .line 831
    .line 832
    throw v0

    .line 833
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_5
        :pswitch_3
        :pswitch_2
        :pswitch_0
        :pswitch_1
    .end packed-switch
.end method

.method public final r()Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p0, Labrf;->f:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Labrf;->q()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    new-instance v0, Labrb;

    .line 13
    .line 14
    const-string v1, "Expected a name but was "

    .line 15
    .line 16
    invoke-static {p0, v1}, Labqk;->o(Labrf;Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-direct {v0, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw v0

    .line 24
    :pswitch_0
    iget-object v0, p0, Labrf;->g:Ljava/lang/String;

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    iput-object v1, p0, Labrf;->g:Ljava/lang/String;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_1
    invoke-direct {p0}, Labrf;->w()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    goto :goto_0

    .line 38
    :pswitch_2
    sget-object v0, Labrf;->i:Ladzj;

    .line 39
    .line 40
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    goto :goto_0

    .line 45
    :pswitch_3
    sget-object v0, Labrf;->h:Ladzj;

    .line 46
    .line 47
    invoke-direct {p0, v0}, Labrf;->v(Ladzj;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    :goto_0
    const/4 v1, 0x0

    .line 52
    iput v1, p0, Labrf;->f:I

    .line 53
    .line 54
    iget-object v1, p0, Labrf;->c:[Ljava/lang/String;

    .line 55
    .line 56
    iget p0, p0, Labrf;->a:I

    .line 57
    .line 58
    add-int/lit8 p0, p0, -0x1

    .line 59
    .line 60
    aput-object v0, v1, p0

    .line 61
    .line 62
    return-object v0

    .line 63
    :pswitch_data_0
    .packed-switch 0xc
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final s(Ljava/lang/String;Laaqh;)I
    .locals 5

    .line 1
    iget-object p2, p2, Laaqh;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p2, [Ljava/lang/String;

    .line 4
    .line 5
    array-length v0, p2

    .line 6
    const/4 v1, 0x0

    .line 7
    move v2, v1

    .line 8
    :goto_0
    const/4 v3, -0x1

    .line 9
    if-ge v2, v0, :cond_0

    .line 10
    .line 11
    aget-object v4, p2, v2

    .line 12
    .line 13
    invoke-static {v4, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    if-nez v4, :cond_1

    .line 18
    .line 19
    add-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v2, v3

    .line 23
    :cond_1
    if-ltz v2, :cond_2

    .line 24
    .line 25
    iput v1, p0, Labrf;->f:I

    .line 26
    .line 27
    iget-object p1, p0, Labrf;->d:[I

    .line 28
    .line 29
    iget p0, p0, Labrf;->a:I

    .line 30
    .line 31
    add-int/2addr p0, v3

    .line 32
    aget p2, p1, p0

    .line 33
    .line 34
    add-int/lit8 p2, p2, 0x1

    .line 35
    .line 36
    aput p2, p1, p0

    .line 37
    .line 38
    move v3, v2

    .line 39
    :cond_2
    return v3
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "JsonReader("

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Labrf;->e:Ladzi;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x29

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
