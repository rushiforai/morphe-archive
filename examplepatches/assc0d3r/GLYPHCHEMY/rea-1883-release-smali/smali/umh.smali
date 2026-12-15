.class public final Lumh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Luld;

.field private b:Ljava/lang/String;

.field private c:I

.field private d:Lwyx;

.field private e:J

.field private f:Z

.field private g:Z

.field private h:Z

.field private i:Z

.field private j:I

.field private k:Ljava/lang/String;

.field private l:J

.field private m:B


# virtual methods
.method public final a()Lumi;
    .locals 15

    .line 1
    iget-byte v0, p0, Lumh;->m:B

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lumh;->b:Ljava/lang/String;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lumh;->d:Lwyx;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lumh;->k:Ljava/lang/String;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    new-instance v0, Lulv;

    .line 19
    .line 20
    iget-object v1, p0, Lumh;->b:Ljava/lang/String;

    .line 21
    .line 22
    iget-object v2, p0, Lumh;->a:Luld;

    .line 23
    .line 24
    iget v3, p0, Lumh;->c:I

    .line 25
    .line 26
    iget-object v4, p0, Lumh;->d:Lwyx;

    .line 27
    .line 28
    iget-wide v5, p0, Lumh;->e:J

    .line 29
    .line 30
    iget-boolean v7, p0, Lumh;->f:Z

    .line 31
    .line 32
    iget-boolean v8, p0, Lumh;->g:Z

    .line 33
    .line 34
    iget-boolean v9, p0, Lumh;->h:Z

    .line 35
    .line 36
    iget-boolean v10, p0, Lumh;->i:Z

    .line 37
    .line 38
    iget v11, p0, Lumh;->j:I

    .line 39
    .line 40
    iget-object v12, p0, Lumh;->k:Ljava/lang/String;

    .line 41
    .line 42
    iget-wide v13, p0, Lumh;->l:J

    .line 43
    .line 44
    invoke-direct/range {v0 .. v14}, Lulv;-><init>(Ljava/lang/String;Luld;ILwyx;JZZZZILjava/lang/String;J)V

    .line 45
    .line 46
    .line 47
    iget-wide v1, v0, Lulv;->e:J

    .line 48
    .line 49
    const-string p0, "startTimestampMillis"

    .line 50
    .line 51
    invoke-static {p0, v1, v2}, Lulc;->n(Ljava/lang/String;J)V

    .line 52
    .line 53
    .line 54
    iget-wide v1, v0, Lulv;->l:J

    .line 55
    .line 56
    const-string p0, "ttlMillis"

    .line 57
    .line 58
    invoke-static {p0, v1, v2}, Lulc;->n(Ljava/lang/String;J)V

    .line 59
    .line 60
    .line 61
    return-object v0

    .line 62
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 63
    .line 64
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 65
    .line 66
    .line 67
    iget-object v1, p0, Lumh;->b:Ljava/lang/String;

    .line 68
    .line 69
    if-nez v1, :cond_1

    .line 70
    .line 71
    const-string v1, " id"

    .line 72
    .line 73
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    :cond_1
    iget-byte v1, p0, Lumh;->m:B

    .line 77
    .line 78
    and-int/lit8 v1, v1, 0x1

    .line 79
    .line 80
    if-nez v1, :cond_2

    .line 81
    .line 82
    const-string v1, " priority"

    .line 83
    .line 84
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    :cond_2
    iget-object v1, p0, Lumh;->d:Lwyx;

    .line 88
    .line 89
    if-nez v1, :cond_3

    .line 90
    .line 91
    const-string v1, " urls"

    .line 92
    .line 93
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    :cond_3
    iget-byte v1, p0, Lumh;->m:B

    .line 97
    .line 98
    and-int/lit8 v1, v1, 0x2

    .line 99
    .line 100
    if-nez v1, :cond_4

    .line 101
    .line 102
    const-string v1, " startTimestampMillis"

    .line 103
    .line 104
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    :cond_4
    iget-byte v1, p0, Lumh;->m:B

    .line 108
    .line 109
    and-int/lit8 v1, v1, 0x4

    .line 110
    .line 111
    if-nez v1, :cond_5

    .line 112
    .line 113
    const-string v1, " requiresUnmeteredNetwork"

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    :cond_5
    iget-byte v1, p0, Lumh;->m:B

    .line 119
    .line 120
    and-int/lit8 v1, v1, 0x8

    .line 121
    .line 122
    if-nez v1, :cond_6

    .line 123
    .line 124
    const-string v1, " requiresCharging"

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    :cond_6
    iget-byte v1, p0, Lumh;->m:B

    .line 130
    .line 131
    and-int/lit8 v1, v1, 0x10

    .line 132
    .line 133
    if-nez v1, :cond_7

    .line 134
    .line 135
    const-string v1, " requiresIdle"

    .line 136
    .line 137
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    :cond_7
    iget-byte v1, p0, Lumh;->m:B

    .line 141
    .line 142
    and-int/lit8 v1, v1, 0x20

    .line 143
    .line 144
    if-nez v1, :cond_8

    .line 145
    .line 146
    const-string v1, " requiresBatteryNotLow"

    .line 147
    .line 148
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    :cond_8
    iget-byte v1, p0, Lumh;->m:B

    .line 152
    .line 153
    and-int/lit8 v1, v1, 0x40

    .line 154
    .line 155
    if-nez v1, :cond_9

    .line 156
    .line 157
    const-string v1, " schedulingFlags"

    .line 158
    .line 159
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    :cond_9
    iget-object v1, p0, Lumh;->k:Ljava/lang/String;

    .line 163
    .line 164
    if-nez v1, :cond_a

    .line 165
    .line 166
    const-string v1, " filePath"

    .line 167
    .line 168
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 169
    .line 170
    .line 171
    :cond_a
    iget-byte p0, p0, Lumh;->m:B

    .line 172
    .line 173
    and-int/lit16 p0, p0, 0x80

    .line 174
    .line 175
    if-nez p0, :cond_b

    .line 176
    .line 177
    const-string p0, " ttlMillis"

    .line 178
    .line 179
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 183
    .line 184
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    const-string v1, "Missing required properties:"

    .line 189
    .line 190
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    throw p0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lumh;->k:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null filePath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lumh;->b:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null id"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(I)V
    .locals 0

    .line 1
    iput p1, p0, Lumh;->c:I

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lumh;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lumh;->g:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lumh;->h:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final h(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lumh;->f:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Lumh;->j:I

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final j(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lumh;->e:J

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final k(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lumh;->l:J

    .line 2
    .line 3
    iget-byte p1, p0, Lumh;->m:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, -0x80

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lumh;->m:B

    .line 9
    .line 10
    return-void
.end method

.method public final l(Lwyx;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lumh;->d:Lwyx;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null urls"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
