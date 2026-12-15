.class public final Ladmv;
.super Ljava/lang/Thread;
.source "PG"


# instance fields
.field public final a:Ladbe;

.field public b:Z

.field final synthetic c:Ladmw;

.field public d:I

.field public final e:Laalr;

.field private final f:Lacyx;

.field private g:J

.field private h:J

.field private i:I

.field public volatile indexInArray:I

.field public volatile nextParkedWorker:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladmw;I)V
    .locals 2

    .line 1
    iput-object p1, p0, Ladmv;->c:Ladmw;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Thread;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    invoke-virtual {p0, v0}, Ladmv;->setDaemon(Z)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {p0, p1}, Ladmv;->setContextClassLoader(Ljava/lang/ClassLoader;)V

    .line 19
    .line 20
    .line 21
    new-instance p1, Laalr;

    .line 22
    .line 23
    invoke-direct {p1}, Laalr;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Ladmv;->e:Laalr;

    .line 27
    .line 28
    new-instance p1, Lacyx;

    .line 29
    .line 30
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object p1, p0, Ladmv;->f:Lacyx;

    .line 34
    .line 35
    const/4 p1, 0x4

    .line 36
    iput p1, p0, Ladmv;->d:I

    .line 37
    .line 38
    sget-object p1, Ladbh;->a:Ladbh;

    .line 39
    .line 40
    new-instance v0, Ladbe;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    invoke-direct {v0, v1, p1}, Ladbe;-><init>(ILacyz;)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Ladmv;->a:Ladbe;

    .line 47
    .line 48
    sget-object p1, Ladmw;->a:Ladme;

    .line 49
    .line 50
    iput-object p1, p0, Ladmv;->nextParkedWorker:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 53
    .line 54
    .line 55
    move-result-wide v0

    .line 56
    long-to-int p1, v0

    .line 57
    if-nez p1, :cond_0

    .line 58
    .line 59
    const/16 p1, 0x2a

    .line 60
    .line 61
    :cond_0
    iput p1, p0, Ladmv;->i:I

    .line 62
    .line 63
    invoke-virtual {p0, p2}, Ladmv;->c(I)V

    .line 64
    .line 65
    .line 66
    return-void
.end method

.method private final e()Ladna;
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-virtual {p0, v0}, Ladmv;->a(I)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    iget-object p0, p0, Ladmv;->c:Ladmw;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Ladmw;->i:Lzxb;

    .line 11
    .line 12
    invoke-virtual {v0}, Lzxb;->w()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ladna;

    .line 17
    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    iget-object p0, p0, Ladmw;->j:Lzxb;

    .line 21
    .line 22
    invoke-virtual {p0}, Lzxb;->w()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    move-object v0, p0

    .line 27
    check-cast v0, Ladna;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object v0, p0, Ladmw;->j:Lzxb;

    .line 31
    .line 32
    invoke-virtual {v0}, Lzxb;->w()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Ladna;

    .line 37
    .line 38
    if-nez v0, :cond_1

    .line 39
    .line 40
    iget-object p0, p0, Ladmw;->i:Lzxb;

    .line 41
    .line 42
    invoke-virtual {p0}, Lzxb;->w()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    move-object v0, p0

    .line 47
    check-cast v0, Ladna;

    .line 48
    .line 49
    :cond_1
    :goto_0
    return-object v0
.end method

.method private final f(I)Ladna;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Ladmv;->c:Ladmw;

    .line 6
    .line 7
    iget-object v3, v2, Ladmw;->h:Ladbf;

    .line 8
    .line 9
    iget-wide v3, v3, Ladbf;->b:J

    .line 10
    .line 11
    const-wide/32 v5, 0x1fffff

    .line 12
    .line 13
    .line 14
    and-long/2addr v3, v5

    .line 15
    long-to-int v3, v3

    .line 16
    const/4 v5, 0x2

    .line 17
    if-ge v3, v5, :cond_0

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    return-object v4

    .line 21
    :cond_0
    invoke-virtual {v0, v3}, Ladmv;->a(I)I

    .line 22
    .line 23
    .line 24
    move-result v6

    .line 25
    const/4 v10, 0x0

    .line 26
    const-wide v11, 0x7fffffffffffffffL

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    :goto_0
    if-ge v10, v3, :cond_f

    .line 32
    .line 33
    const/4 v15, 0x1

    .line 34
    add-int/2addr v6, v15

    .line 35
    if-le v6, v3, :cond_1

    .line 36
    .line 37
    move v6, v15

    .line 38
    :cond_1
    iget-object v5, v2, Ladmw;->g:Ladma;

    .line 39
    .line 40
    invoke-virtual {v5, v6}, Ladma;->a(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    check-cast v5, Ladmv;

    .line 45
    .line 46
    if-eqz v5, :cond_e

    .line 47
    .line 48
    if-eq v5, v0, :cond_e

    .line 49
    .line 50
    iget-object v5, v5, Ladmv;->e:Laalr;

    .line 51
    .line 52
    iget-object v7, v0, Ladmv;->f:Lacyx;

    .line 53
    .line 54
    const/4 v8, 0x3

    .line 55
    if-ne v1, v8, :cond_2

    .line 56
    .line 57
    invoke-virtual {v5}, Laalr;->c()Ladna;

    .line 58
    .line 59
    .line 60
    move-result-object v8

    .line 61
    const-wide/16 v18, 0x0

    .line 62
    .line 63
    goto :goto_3

    .line 64
    :cond_2
    if-ne v1, v15, :cond_3

    .line 65
    .line 66
    move v8, v15

    .line 67
    goto :goto_1

    .line 68
    :cond_3
    const/4 v8, 0x0

    .line 69
    :goto_1
    iget-object v9, v5, Laalr;->e:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast v9, Ladbe;

    .line 72
    .line 73
    iget v9, v9, Ladbe;->b:I

    .line 74
    .line 75
    const-wide/16 v18, 0x0

    .line 76
    .line 77
    iget-object v13, v5, Laalr;->c:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v13, Ladbe;

    .line 80
    .line 81
    iget v13, v13, Ladbe;->b:I

    .line 82
    .line 83
    :goto_2
    if-eq v9, v13, :cond_6

    .line 84
    .line 85
    if-eqz v8, :cond_4

    .line 86
    .line 87
    iget-object v14, v5, Laalr;->d:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v14, Ladbe;

    .line 90
    .line 91
    iget v14, v14, Ladbe;->b:I

    .line 92
    .line 93
    if-eqz v14, :cond_6

    .line 94
    .line 95
    :cond_4
    add-int/lit8 v14, v9, 0x1

    .line 96
    .line 97
    invoke-virtual {v5, v9, v8}, Laalr;->d(IZ)Ladna;

    .line 98
    .line 99
    .line 100
    move-result-object v9

    .line 101
    if-nez v9, :cond_5

    .line 102
    .line 103
    move v9, v14

    .line 104
    goto :goto_2

    .line 105
    :cond_5
    move-object v8, v9

    .line 106
    goto :goto_3

    .line 107
    :cond_6
    const/4 v8, 0x0

    .line 108
    :goto_3
    if-eqz v8, :cond_7

    .line 109
    .line 110
    iput-object v8, v7, Lacyx;->a:Ljava/lang/Object;

    .line 111
    .line 112
    const/4 v4, 0x0

    .line 113
    const-wide/16 v13, -0x1

    .line 114
    .line 115
    const-wide/16 v22, -0x1

    .line 116
    .line 117
    goto :goto_7

    .line 118
    :cond_7
    :goto_4
    iget-object v8, v5, Laalr;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v8, Ladbg;

    .line 121
    .line 122
    iget-object v9, v8, Ladbg;->a:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast v9, Ladna;

    .line 125
    .line 126
    const-wide/16 v20, -0x2

    .line 127
    .line 128
    if-nez v9, :cond_8

    .line 129
    .line 130
    const/4 v4, 0x0

    .line 131
    const-wide/16 v22, -0x1

    .line 132
    .line 133
    goto :goto_6

    .line 134
    :cond_8
    const-wide/16 v22, -0x1

    .line 135
    .line 136
    iget-boolean v13, v9, Ladna;->h:Z

    .line 137
    .line 138
    if-eq v15, v13, :cond_9

    .line 139
    .line 140
    const/4 v13, 0x2

    .line 141
    goto :goto_5

    .line 142
    :cond_9
    move v13, v15

    .line 143
    :goto_5
    and-int/2addr v13, v1

    .line 144
    if-eqz v13, :cond_a

    .line 145
    .line 146
    sget-object v13, Ladnc;->a:Ljava/lang/String;

    .line 147
    .line 148
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 149
    .line 150
    .line 151
    move-result-wide v13

    .line 152
    move-object/from16 v21, v5

    .line 153
    .line 154
    iget-wide v4, v9, Ladna;->g:J

    .line 155
    .line 156
    sub-long/2addr v13, v4

    .line 157
    sget-wide v4, Ladnc;->b:J

    .line 158
    .line 159
    cmp-long v24, v13, v4

    .line 160
    .line 161
    if-gez v24, :cond_b

    .line 162
    .line 163
    sub-long/2addr v4, v13

    .line 164
    move-wide/from16 v20, v4

    .line 165
    .line 166
    :cond_a
    const/4 v4, 0x0

    .line 167
    goto :goto_6

    .line 168
    :cond_b
    const/4 v4, 0x0

    .line 169
    invoke-virtual {v8, v9, v4}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    if-eqz v5, :cond_d

    .line 174
    .line 175
    iput-object v9, v7, Lacyx;->a:Ljava/lang/Object;

    .line 176
    .line 177
    move-wide/from16 v20, v22

    .line 178
    .line 179
    :goto_6
    move-wide/from16 v13, v20

    .line 180
    .line 181
    :goto_7
    cmp-long v5, v13, v22

    .line 182
    .line 183
    if-nez v5, :cond_c

    .line 184
    .line 185
    iget-object v0, v7, Lacyx;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast v0, Ladna;

    .line 188
    .line 189
    iput-object v4, v7, Lacyx;->a:Ljava/lang/Object;

    .line 190
    .line 191
    move-object v4, v0

    .line 192
    goto :goto_9

    .line 193
    :cond_c
    cmp-long v5, v13, v18

    .line 194
    .line 195
    if-lez v5, :cond_e

    .line 196
    .line 197
    invoke-static {v11, v12, v13, v14}, Ljava/lang/Math;->min(JJ)J

    .line 198
    .line 199
    .line 200
    move-result-wide v11

    .line 201
    goto :goto_8

    .line 202
    :cond_d
    move-object/from16 v5, v21

    .line 203
    .line 204
    goto :goto_4

    .line 205
    :cond_e
    :goto_8
    add-int/lit8 v10, v10, 0x1

    .line 206
    .line 207
    goto/16 :goto_0

    .line 208
    .line 209
    :cond_f
    const/4 v4, 0x0

    .line 210
    const-wide v16, 0x7fffffffffffffffL

    .line 211
    .line 212
    .line 213
    .line 214
    .line 215
    const-wide/16 v18, 0x0

    .line 216
    .line 217
    cmp-long v1, v11, v16

    .line 218
    .line 219
    if-nez v1, :cond_10

    .line 220
    .line 221
    move-wide/from16 v11, v18

    .line 222
    .line 223
    :cond_10
    iput-wide v11, v0, Ladmv;->h:J

    .line 224
    .line 225
    :goto_9
    return-object v4
.end method

.method private final g()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ladmv;->nextParkedWorker:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v0, Ladmw;->a:Ladme;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(I)I
    .locals 2

    .line 1
    iget v0, p0, Ladmv;->i:I

    .line 2
    .line 3
    shl-int/lit8 v1, v0, 0xd

    .line 4
    .line 5
    xor-int/2addr v0, v1

    .line 6
    shr-int/lit8 v1, v0, 0x11

    .line 7
    .line 8
    xor-int/2addr v0, v1

    .line 9
    shl-int/lit8 v1, v0, 0x5

    .line 10
    .line 11
    xor-int/2addr v0, v1

    .line 12
    iput v0, p0, Ladmv;->i:I

    .line 13
    .line 14
    add-int/lit8 p0, p1, -0x1

    .line 15
    .line 16
    and-int v1, p0, p1

    .line 17
    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    and-int/2addr v0, p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const p0, 0x7fffffff

    .line 23
    .line 24
    .line 25
    and-int/2addr v0, p0

    .line 26
    rem-int/2addr v0, p1

    .line 27
    :goto_0
    return v0
.end method

.method public final b(Z)Ladna;
    .locals 9

    .line 1
    iget v0, p0, Ladmv;->d:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eq v0, v2, :cond_5

    .line 6
    .line 7
    iget-object v0, p0, Ladmv;->c:Ladmw;

    .line 8
    .line 9
    :goto_0
    iget-object v3, v0, Ladmw;->h:Ladbf;

    .line 10
    .line 11
    iget-wide v4, v3, Ladbf;->b:J

    .line 12
    .line 13
    const-wide v6, 0x7ffffc0000000000L

    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    and-long/2addr v6, v4

    .line 19
    const/16 v8, 0x2a

    .line 20
    .line 21
    shr-long/2addr v6, v8

    .line 22
    long-to-int v6, v6

    .line 23
    if-nez v6, :cond_4

    .line 24
    .line 25
    iget-object p1, p0, Ladmv;->e:Laalr;

    .line 26
    .line 27
    :goto_1
    iget-object v3, p1, Laalr;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v3, Ladbg;

    .line 30
    .line 31
    iget-object v4, v3, Ladbg;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v4, Ladna;

    .line 34
    .line 35
    if-eqz v4, :cond_1

    .line 36
    .line 37
    iget-boolean v5, v4, Ladna;->h:Z

    .line 38
    .line 39
    if-ne v5, v2, :cond_1

    .line 40
    .line 41
    invoke-virtual {v3, v4, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_0

    .line 46
    .line 47
    move-object v1, v4

    .line 48
    goto :goto_3

    .line 49
    :cond_0
    goto :goto_1

    .line 50
    :cond_1
    iget-object v3, p1, Laalr;->e:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v3, Ladbe;

    .line 53
    .line 54
    iget v3, v3, Ladbe;->b:I

    .line 55
    .line 56
    iget-object v4, p1, Laalr;->c:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v4, Ladbe;

    .line 59
    .line 60
    iget v4, v4, Ladbe;->b:I

    .line 61
    .line 62
    :goto_2
    if-eq v3, v4, :cond_3

    .line 63
    .line 64
    iget-object v5, p1, Laalr;->d:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v5, Ladbe;

    .line 67
    .line 68
    iget v5, v5, Ladbe;->b:I

    .line 69
    .line 70
    if-eqz v5, :cond_3

    .line 71
    .line 72
    add-int/lit8 v4, v4, -0x1

    .line 73
    .line 74
    invoke-virtual {p1, v4, v2}, Laalr;->d(IZ)Ladna;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    if-eqz v5, :cond_2

    .line 79
    .line 80
    move-object v1, v5

    .line 81
    goto :goto_3

    .line 82
    :cond_2
    goto :goto_2

    .line 83
    :cond_3
    :goto_3
    if-nez v1, :cond_b

    .line 84
    .line 85
    iget-object p1, v0, Ladmw;->j:Lzxb;

    .line 86
    .line 87
    invoke-virtual {p1}, Lzxb;->w()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    move-object v1, p1

    .line 92
    check-cast v1, Ladna;

    .line 93
    .line 94
    if-nez v1, :cond_b

    .line 95
    .line 96
    invoke-direct {p0, v2}, Ladmv;->f(I)Ladna;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    goto :goto_5

    .line 101
    :cond_4
    const-wide v6, -0x40000000000L

    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    add-long/2addr v6, v4

    .line 107
    invoke-virtual {v3, v4, v5, v6, v7}, Ladbf;->d(JJ)Z

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    if-eqz v3, :cond_c

    .line 112
    .line 113
    iput v2, p0, Ladmv;->d:I

    .line 114
    .line 115
    :cond_5
    if-eqz p1, :cond_9

    .line 116
    .line 117
    iget-object p1, p0, Ladmv;->c:Ladmw;

    .line 118
    .line 119
    iget p1, p1, Ladmw;->b:I

    .line 120
    .line 121
    shl-int/2addr p1, v2

    .line 122
    invoke-virtual {p0, p1}, Ladmv;->a(I)I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    if-eqz p1, :cond_6

    .line 127
    .line 128
    const/4 v2, 0x0

    .line 129
    :cond_6
    if-eqz v2, :cond_7

    .line 130
    .line 131
    invoke-direct {p0}, Ladmv;->e()Ladna;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    if-eqz p1, :cond_7

    .line 136
    .line 137
    move-object v1, p1

    .line 138
    goto :goto_5

    .line 139
    :cond_7
    iget-object p1, p0, Ladmv;->e:Laalr;

    .line 140
    .line 141
    iget-object v0, p1, Laalr;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast v0, Ladbg;

    .line 144
    .line 145
    invoke-virtual {v0, v1}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Ladna;

    .line 150
    .line 151
    if-nez v0, :cond_8

    .line 152
    .line 153
    invoke-virtual {p1}, Laalr;->c()Ladna;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    move-object v1, p1

    .line 158
    goto :goto_4

    .line 159
    :cond_8
    move-object v1, v0

    .line 160
    :goto_4
    if-nez v1, :cond_b

    .line 161
    .line 162
    if-nez v2, :cond_a

    .line 163
    .line 164
    invoke-direct {p0}, Ladmv;->e()Ladna;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    if-eqz v1, :cond_a

    .line 169
    .line 170
    goto :goto_5

    .line 171
    :cond_9
    invoke-direct {p0}, Ladmv;->e()Ladna;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    if-nez v1, :cond_b

    .line 176
    .line 177
    :cond_a
    const/4 p1, 0x3

    .line 178
    invoke-direct {p0, p1}, Ladmv;->f(I)Ladna;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    :cond_b
    :goto_5
    return-object v1

    .line 183
    :cond_c
    goto/16 :goto_0
.end method

.method public final c(I)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "TERMINATED"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    :goto_0
    iget-object v1, p0, Ladmv;->c:Ladmw;

    .line 11
    .line 12
    new-instance v2, Ljava/lang/StringBuilder;

    .line 13
    .line 14
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 15
    .line 16
    .line 17
    iget-object v1, v1, Ladmw;->e:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    const-string v1, "-worker-"

    .line 23
    .line 24
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {p0, v0}, Ladmv;->setName(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iput p1, p0, Ladmv;->indexInArray:I

    .line 38
    .line 39
    return-void
.end method

.method public final d(I)Z
    .locals 5

    .line 1
    iget v0, p0, Ladmv;->d:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :cond_0
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v2, p0, Ladmv;->c:Ladmw;

    .line 10
    .line 11
    iget-object v2, v2, Ladmw;->h:Ladbf;

    .line 12
    .line 13
    const-wide v3, 0x40000000000L

    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v3, v4}, Ladbf;->a(J)J

    .line 19
    .line 20
    .line 21
    :cond_1
    if-eq v0, p1, :cond_2

    .line 22
    .line 23
    iput p1, p0, Ladmv;->d:I

    .line 24
    .line 25
    :cond_2
    return v1
.end method

.method public final run()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    move v2, v1

    .line 5
    :goto_0
    iget-object v3, v0, Ladmv;->c:Ladmw;

    .line 6
    .line 7
    invoke-virtual {v3}, Ladmw;->d()Z

    .line 8
    .line 9
    .line 10
    move-result v4

    .line 11
    const/4 v5, 0x5

    .line 12
    if-nez v4, :cond_e

    .line 13
    .line 14
    iget v4, v0, Ladmv;->d:I

    .line 15
    .line 16
    if-eq v4, v5, :cond_e

    .line 17
    .line 18
    iget-boolean v4, v0, Ladmv;->b:Z

    .line 19
    .line 20
    invoke-virtual {v0, v4}, Ladmv;->b(Z)Ladna;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    const-wide/32 v6, -0x200000

    .line 25
    .line 26
    .line 27
    const/4 v8, 0x3

    .line 28
    const-wide/16 v9, 0x0

    .line 29
    .line 30
    if-eqz v4, :cond_3

    .line 31
    .line 32
    iput-wide v9, v0, Ladmv;->h:J

    .line 33
    .line 34
    iput-wide v9, v0, Ladmv;->g:J

    .line 35
    .line 36
    iget v2, v0, Ladmv;->d:I

    .line 37
    .line 38
    const/4 v9, 0x2

    .line 39
    if-ne v2, v8, :cond_0

    .line 40
    .line 41
    sget-boolean v2, Ladck;->a:Z

    .line 42
    .line 43
    iput v9, v0, Ladmv;->d:I

    .line 44
    .line 45
    :cond_0
    iget-boolean v2, v4, Ladna;->h:Z

    .line 46
    .line 47
    if-eqz v2, :cond_2

    .line 48
    .line 49
    invoke-virtual {v0, v9}, Ladmv;->d(I)Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    invoke-virtual {v3}, Ladmw;->c()V

    .line 56
    .line 57
    .line 58
    :cond_1
    invoke-static {v4}, Ladmw;->e(Ladna;)V

    .line 59
    .line 60
    .line 61
    iget-object v2, v3, Ladmw;->h:Ladbf;

    .line 62
    .line 63
    invoke-virtual {v2, v6, v7}, Ladbf;->a(J)J

    .line 64
    .line 65
    .line 66
    iget v2, v0, Ladmv;->d:I

    .line 67
    .line 68
    if-eq v2, v5, :cond_5

    .line 69
    .line 70
    sget-boolean v2, Ladck;->a:Z

    .line 71
    .line 72
    const/4 v2, 0x4

    .line 73
    iput v2, v0, Ladmv;->d:I

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_2
    invoke-static {v4}, Ladmw;->e(Ladna;)V

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_3
    iput-boolean v1, v0, Ladmv;->b:Z

    .line 81
    .line 82
    iget-wide v11, v0, Ladmv;->h:J

    .line 83
    .line 84
    cmp-long v4, v11, v9

    .line 85
    .line 86
    const/4 v11, 0x1

    .line 87
    if-eqz v4, :cond_6

    .line 88
    .line 89
    if-nez v2, :cond_4

    .line 90
    .line 91
    move v2, v11

    .line 92
    goto/16 :goto_5

    .line 93
    .line 94
    :cond_4
    invoke-virtual {v0, v8}, Ladmv;->d(I)Z

    .line 95
    .line 96
    .line 97
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 98
    .line 99
    .line 100
    iget-wide v2, v0, Ladmv;->h:J

    .line 101
    .line 102
    invoke-static {v2, v3}, Ljava/util/concurrent/locks/LockSupport;->parkNanos(J)V

    .line 103
    .line 104
    .line 105
    iput-wide v9, v0, Ladmv;->h:J

    .line 106
    .line 107
    :cond_5
    :goto_1
    move v2, v1

    .line 108
    goto/16 :goto_5

    .line 109
    .line 110
    :cond_6
    invoke-direct {v0}, Ladmv;->g()Z

    .line 111
    .line 112
    .line 113
    move-result v4

    .line 114
    const-wide/32 v12, 0x1fffff

    .line 115
    .line 116
    .line 117
    if-nez v4, :cond_7

    .line 118
    .line 119
    iget-object v4, v0, Ladmv;->nextParkedWorker:Ljava/lang/Object;

    .line 120
    .line 121
    sget-object v5, Ladmw;->a:Ladme;

    .line 122
    .line 123
    if-ne v4, v5, :cond_d

    .line 124
    .line 125
    iget-object v4, v3, Ladmw;->f:Ladbf;

    .line 126
    .line 127
    :goto_2
    iget-wide v8, v4, Ladbf;->b:J

    .line 128
    .line 129
    and-long v10, v8, v12

    .line 130
    .line 131
    const-wide/32 v14, 0x200000

    .line 132
    .line 133
    .line 134
    add-long/2addr v14, v8

    .line 135
    iget v5, v0, Ladmv;->indexInArray:I

    .line 136
    .line 137
    sget-boolean v16, Ladck;->a:Z

    .line 138
    .line 139
    move-wide/from16 v16, v6

    .line 140
    .line 141
    iget-object v6, v3, Ladmw;->g:Ladma;

    .line 142
    .line 143
    long-to-int v7, v10

    .line 144
    invoke-virtual {v6, v7}, Ladma;->a(I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v6

    .line 148
    iput-object v6, v0, Ladmv;->nextParkedWorker:Ljava/lang/Object;

    .line 149
    .line 150
    and-long v14, v14, v16

    .line 151
    .line 152
    int-to-long v5, v5

    .line 153
    or-long/2addr v14, v5

    .line 154
    invoke-virtual {v4, v8, v9, v14, v15}, Ladbf;->d(JJ)Z

    .line 155
    .line 156
    .line 157
    move-result v5

    .line 158
    if-nez v5, :cond_d

    .line 159
    .line 160
    move-wide/from16 v6, v16

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_7
    iget-object v4, v0, Ladmv;->a:Ladbe;

    .line 164
    .line 165
    const/4 v6, -0x1

    .line 166
    iput v6, v4, Ladbe;->b:I

    .line 167
    .line 168
    :goto_3
    invoke-direct {v0}, Ladmv;->g()Z

    .line 169
    .line 170
    .line 171
    move-result v7

    .line 172
    if-eqz v7, :cond_d

    .line 173
    .line 174
    iget v7, v4, Ladbe;->b:I

    .line 175
    .line 176
    if-ne v7, v6, :cond_d

    .line 177
    .line 178
    invoke-virtual {v3}, Ladmw;->d()Z

    .line 179
    .line 180
    .line 181
    move-result v7

    .line 182
    if-nez v7, :cond_d

    .line 183
    .line 184
    iget v7, v0, Ladmv;->d:I

    .line 185
    .line 186
    if-eq v7, v5, :cond_d

    .line 187
    .line 188
    invoke-virtual {v0, v8}, Ladmv;->d(I)Z

    .line 189
    .line 190
    .line 191
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 192
    .line 193
    .line 194
    iget-wide v14, v0, Ladmv;->g:J

    .line 195
    .line 196
    cmp-long v7, v14, v9

    .line 197
    .line 198
    if-nez v7, :cond_8

    .line 199
    .line 200
    iget-wide v14, v3, Ladmw;->d:J

    .line 201
    .line 202
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 203
    .line 204
    .line 205
    move-result-wide v16

    .line 206
    add-long v14, v16, v14

    .line 207
    .line 208
    iput-wide v14, v0, Ladmv;->g:J

    .line 209
    .line 210
    :cond_8
    iget-wide v14, v3, Ladmw;->d:J

    .line 211
    .line 212
    invoke-static {v14, v15}, Ljava/util/concurrent/locks/LockSupport;->parkNanos(J)V

    .line 213
    .line 214
    .line 215
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 216
    .line 217
    .line 218
    move-result-wide v14

    .line 219
    move-wide/from16 v16, v12

    .line 220
    .line 221
    iget-wide v12, v0, Ladmv;->g:J

    .line 222
    .line 223
    sub-long/2addr v14, v12

    .line 224
    cmp-long v7, v14, v9

    .line 225
    .line 226
    if-ltz v7, :cond_c

    .line 227
    .line 228
    iput-wide v9, v0, Ladmv;->g:J

    .line 229
    .line 230
    iget-object v7, v3, Ladmw;->g:Ladma;

    .line 231
    .line 232
    monitor-enter v7

    .line 233
    :try_start_0
    invoke-virtual {v3}, Ladmw;->d()Z

    .line 234
    .line 235
    .line 236
    move-result v12

    .line 237
    if-nez v12, :cond_9

    .line 238
    .line 239
    iget-object v12, v3, Ladmw;->h:Ladbf;

    .line 240
    .line 241
    iget-wide v13, v12, Ladbf;->b:J

    .line 242
    .line 243
    and-long v13, v13, v16

    .line 244
    .line 245
    iget v15, v3, Ladmw;->b:I

    .line 246
    .line 247
    long-to-int v13, v13

    .line 248
    if-le v13, v15, :cond_9

    .line 249
    .line 250
    invoke-virtual {v4, v6, v11}, Ladbe;->d(II)Z

    .line 251
    .line 252
    .line 253
    move-result v13
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 254
    if-nez v13, :cond_a

    .line 255
    .line 256
    :cond_9
    monitor-exit v7

    .line 257
    goto :goto_4

    .line 258
    :cond_a
    :try_start_1
    iget v13, v0, Ladmv;->indexInArray:I

    .line 259
    .line 260
    invoke-virtual {v0, v1}, Ladmv;->c(I)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v3, v0, v13, v1}, Ladmw;->b(Ladmv;II)V

    .line 264
    .line 265
    .line 266
    sget-object v14, Ladbf;->a:Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;

    .line 267
    .line 268
    invoke-virtual {v14, v12}, Ljava/util/concurrent/atomic/AtomicLongFieldUpdater;->getAndDecrement(Ljava/lang/Object;)J

    .line 269
    .line 270
    .line 271
    move-result-wide v14

    .line 272
    and-long v14, v14, v16

    .line 273
    .line 274
    long-to-int v12, v14

    .line 275
    if-eq v12, v13, :cond_b

    .line 276
    .line 277
    invoke-virtual {v7, v12}, Ladma;->a(I)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v14

    .line 281
    invoke-static {v14}, Lacyo;->c(Ljava/lang/Object;)V

    .line 282
    .line 283
    .line 284
    check-cast v14, Ladmv;

    .line 285
    .line 286
    invoke-virtual {v7, v13, v14}, Ladma;->b(ILjava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {v14, v13}, Ladmv;->c(I)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v3, v14, v12, v13}, Ladmw;->b(Ladmv;II)V

    .line 293
    .line 294
    .line 295
    :cond_b
    const/4 v13, 0x0

    .line 296
    invoke-virtual {v7, v12, v13}, Ladma;->b(ILjava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 297
    .line 298
    .line 299
    monitor-exit v7

    .line 300
    iput v5, v0, Ladmv;->d:I

    .line 301
    .line 302
    goto :goto_4

    .line 303
    :catchall_0
    move-exception v0

    .line 304
    monitor-exit v7

    .line 305
    throw v0

    .line 306
    :cond_c
    :goto_4
    move-wide/from16 v12, v16

    .line 307
    .line 308
    goto/16 :goto_3

    .line 309
    .line 310
    :cond_d
    :goto_5
    goto/16 :goto_0

    .line 311
    .line 312
    :cond_e
    invoke-virtual {v0, v5}, Ladmv;->d(I)Z

    .line 313
    .line 314
    .line 315
    return-void
.end method
