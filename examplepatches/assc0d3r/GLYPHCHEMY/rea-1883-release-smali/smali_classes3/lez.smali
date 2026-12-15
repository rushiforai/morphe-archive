.class public final Llez;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Llfc;

.field public b:Ljava/lang/String;

.field public c:Ljava/util/List;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Landroid/net/Network;

.field public g:I

.field public h:B

.field private i:I

.field private j:Z

.field private k:Z


# virtual methods
.method public final a()Llfa;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Llez;->a:Llfc;

    .line 4
    .line 5
    iget-object v2, v0, Llez;->b:Ljava/lang/String;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    if-nez v2, :cond_1

    .line 10
    .line 11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 12
    .line 13
    const-string v1, "#setAccount or #setObfuscatedGaiaId must be called."

    .line 14
    .line 15
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw v0

    .line 19
    :cond_0
    if-nez v2, :cond_b

    .line 20
    .line 21
    :cond_1
    iget-object v1, v0, Llez;->c:Ljava/util/List;

    .line 22
    .line 23
    if-eqz v1, :cond_a

    .line 24
    .line 25
    iget-object v1, v0, Llez;->d:Ljava/lang/String;

    .line 26
    .line 27
    if-eqz v1, :cond_2

    .line 28
    .line 29
    invoke-virtual {v0}, Llez;->b()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-nez v1, :cond_2

    .line 34
    .line 35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 36
    .line 37
    const-string v1, "Please provide a delegation type for the user id."

    .line 38
    .line 39
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw v0

    .line 43
    :cond_2
    invoke-virtual {v0}, Llez;->b()I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    const/4 v2, 0x1

    .line 48
    if-ne v1, v2, :cond_3

    .line 49
    .line 50
    iget-object v1, v0, Llez;->d:Ljava/lang/String;

    .line 51
    .line 52
    if-nez v1, :cond_3

    .line 53
    .line 54
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 55
    .line 56
    const-string v1, "Please provide a delegatee user ID."

    .line 57
    .line 58
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_3
    iget-byte v1, v0, Llez;->h:B

    .line 63
    .line 64
    const/16 v3, 0x1f

    .line 65
    .line 66
    if-eq v1, v3, :cond_9

    .line 67
    .line 68
    new-instance v1, Ljava/lang/StringBuilder;

    .line 69
    .line 70
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 71
    .line 72
    .line 73
    iget-byte v3, v0, Llez;->h:B

    .line 74
    .line 75
    and-int/2addr v3, v2

    .line 76
    if-nez v3, :cond_4

    .line 77
    .line 78
    const-string v2, " delegationType"

    .line 79
    .line 80
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    :cond_4
    iget-byte v2, v0, Llez;->h:B

    .line 84
    .line 85
    and-int/lit8 v2, v2, 0x2

    .line 86
    .line 87
    if-nez v2, :cond_5

    .line 88
    .line 89
    const-string v2, " handleNotification"

    .line 90
    .line 91
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    :cond_5
    iget-byte v2, v0, Llez;->h:B

    .line 95
    .line 96
    and-int/lit8 v2, v2, 0x4

    .line 97
    .line 98
    if-nez v2, :cond_6

    .line 99
    .line 100
    const-string v2, " suppressProgressScreen"

    .line 101
    .line 102
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    :cond_6
    iget-byte v2, v0, Llez;->h:B

    .line 106
    .line 107
    and-int/lit8 v2, v2, 0x8

    .line 108
    .line 109
    if-nez v2, :cond_7

    .line 110
    .line 111
    const-string v2, " useNewExceptions"

    .line 112
    .line 113
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    :cond_7
    iget-byte v0, v0, Llez;->h:B

    .line 117
    .line 118
    and-int/lit8 v0, v0, 0x10

    .line 119
    .line 120
    if-nez v0, :cond_8

    .line 121
    .line 122
    const-string v0, " clientVersion"

    .line 123
    .line 124
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 128
    .line 129
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    const-string v2, "Missing required properties:"

    .line 134
    .line 135
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    throw v0

    .line 143
    :cond_9
    new-instance v1, Llfa;

    .line 144
    .line 145
    move-object v2, v1

    .line 146
    iget-object v1, v0, Llez;->a:Llfc;

    .line 147
    .line 148
    move-object v3, v2

    .line 149
    iget-object v2, v0, Llez;->b:Ljava/lang/String;

    .line 150
    .line 151
    move-object v4, v3

    .line 152
    iget-object v3, v0, Llez;->c:Ljava/util/List;

    .line 153
    .line 154
    iget v7, v0, Llez;->i:I

    .line 155
    .line 156
    iget-object v8, v0, Llez;->d:Ljava/lang/String;

    .line 157
    .line 158
    iget-object v11, v0, Llez;->e:Ljava/lang/String;

    .line 159
    .line 160
    iget-boolean v12, v0, Llez;->j:Z

    .line 161
    .line 162
    iget-object v13, v0, Llez;->f:Landroid/net/Network;

    .line 163
    .line 164
    iget-boolean v14, v0, Llez;->k:Z

    .line 165
    .line 166
    iget v15, v0, Llez;->g:I

    .line 167
    .line 168
    move-object v0, v4

    .line 169
    const/4 v4, 0x0

    .line 170
    const/4 v5, 0x0

    .line 171
    const/4 v6, 0x0

    .line 172
    const/4 v9, 0x0

    .line 173
    const/4 v10, 0x0

    .line 174
    invoke-direct/range {v0 .. v15}, Llfa;-><init>(Llfc;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;ILjava/lang/String;Z[BLjava/lang/String;ZLandroid/net/Network;ZI)V

    .line 175
    .line 176
    .line 177
    return-object v0

    .line 178
    :cond_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 179
    .line 180
    const-string v1, "A token type must be specified."

    .line 181
    .line 182
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    throw v0

    .line 186
    :cond_b
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 187
    .line 188
    const-string v1, "Both setObfuscatedGaiaId and setAccount cannot be called."

    .line 189
    .line 190
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    throw v0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-byte v0, p0, Llez;->h:B

    .line 2
    .line 3
    and-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget p0, p0, Llez;->i:I

    .line 8
    .line 9
    return p0

    .line 10
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 11
    .line 12
    const-string v0, "Property \"delegationType\" has not been set"

    .line 13
    .line 14
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    throw p0
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Llez;->i:I

    .line 2
    .line 3
    iget-byte p1, p0, Llez;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Llez;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Llez;->j:Z

    .line 2
    .line 3
    iget-byte p1, p0, Llez;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Llez;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Llez;->k:Z

    .line 2
    .line 3
    iget-byte p1, p0, Llez;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Llez;->h:B

    .line 9
    .line 10
    return-void
.end method
