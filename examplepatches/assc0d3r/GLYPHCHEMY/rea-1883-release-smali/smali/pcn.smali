.class public final Lpcn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Lozz;

.field private final b:Lpab;

.field private final c:Z

.field private d:I

.field private e:J

.field private f:I

.field private g:I

.field private h:I

.field private final i:Lqhw;


# direct methods
.method public constructor <init>(Lpab;Lozz;Lpad;Z)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lpcn;->d:I

    .line 6
    .line 7
    const-wide/16 v1, 0x0

    .line 8
    .line 9
    iput-wide v1, p0, Lpcn;->e:J

    .line 10
    .line 11
    iput v0, p0, Lpcn;->f:I

    .line 12
    .line 13
    iput v0, p0, Lpcn;->g:I

    .line 14
    .line 15
    iput v0, p0, Lpcn;->h:I

    .line 16
    .line 17
    iput-object p1, p0, Lpcn;->b:Lpab;

    .line 18
    .line 19
    iput-object p2, p0, Lpcn;->a:Lozz;

    .line 20
    .line 21
    invoke-interface {p3}, Lpad;->R()Lqhw;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Lpcn;->i:Lqhw;

    .line 26
    .line 27
    iput-boolean p4, p0, Lpcn;->c:Z

    .line 28
    .line 29
    return-void
.end method

.method static final d(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x200d

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method static final e(I)Z
    .locals 1

    .line 1
    const v0, 0x1f1e6

    .line 2
    .line 3
    .line 4
    if-lt p0, v0, :cond_0

    .line 5
    .line 6
    const v0, 0x1f1ff

    .line 7
    .line 8
    .line 9
    if-gt p0, v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method static final f(I)Z
    .locals 1

    .line 1
    invoke-static {p0}, Ljava/lang/Character$UnicodeBlock;->of(I)Ljava/lang/Character$UnicodeBlock;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Ljava/lang/Character$UnicodeBlock;->TAGS:Ljava/lang/Character$UnicodeBlock;

    .line 6
    .line 7
    if-ne p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method static final g(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x2060

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method private static i(I)Z
    .locals 3

    .line 1
    const/16 v0, 0x300

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-lt p0, v0, :cond_0

    .line 5
    .line 6
    const/16 v0, 0x36f

    .line 7
    .line 8
    if-le p0, v0, :cond_9

    .line 9
    .line 10
    :cond_0
    const/16 v0, 0x180b

    .line 11
    .line 12
    if-lt p0, v0, :cond_1

    .line 13
    .line 14
    const/16 v0, 0x180d

    .line 15
    .line 16
    if-le p0, v0, :cond_9

    .line 17
    .line 18
    :cond_1
    const/16 v0, 0x1ab0

    .line 19
    .line 20
    if-lt p0, v0, :cond_2

    .line 21
    .line 22
    const/16 v0, 0x1aff

    .line 23
    .line 24
    if-le p0, v0, :cond_9

    .line 25
    .line 26
    :cond_2
    const/16 v0, 0x1dc0

    .line 27
    .line 28
    if-lt p0, v0, :cond_3

    .line 29
    .line 30
    const/16 v0, 0x1dff

    .line 31
    .line 32
    if-le p0, v0, :cond_9

    .line 33
    .line 34
    :cond_3
    const/16 v0, 0x20d0

    .line 35
    .line 36
    if-lt p0, v0, :cond_4

    .line 37
    .line 38
    const/16 v0, 0x20ff

    .line 39
    .line 40
    if-le p0, v0, :cond_9

    .line 41
    .line 42
    :cond_4
    const v0, 0xfe00

    .line 43
    .line 44
    .line 45
    if-lt p0, v0, :cond_5

    .line 46
    .line 47
    const v0, 0xfe0f

    .line 48
    .line 49
    .line 50
    if-le p0, v0, :cond_9

    .line 51
    .line 52
    :cond_5
    const v0, 0xfe20

    .line 53
    .line 54
    .line 55
    if-lt p0, v0, :cond_6

    .line 56
    .line 57
    const v0, 0xfe2f

    .line 58
    .line 59
    .line 60
    if-le p0, v0, :cond_9

    .line 61
    .line 62
    :cond_6
    const v0, 0x1f3fb

    .line 63
    .line 64
    .line 65
    if-lt p0, v0, :cond_7

    .line 66
    .line 67
    const v0, 0x1f3ff

    .line 68
    .line 69
    .line 70
    if-le p0, v0, :cond_9

    .line 71
    .line 72
    :cond_7
    const v0, 0xe0100

    .line 73
    .line 74
    .line 75
    const/4 v2, 0x0

    .line 76
    if-lt p0, v0, :cond_8

    .line 77
    .line 78
    const v0, 0xe01ef

    .line 79
    .line 80
    .line 81
    if-le p0, v0, :cond_9

    .line 82
    .line 83
    :cond_8
    move v1, v2

    .line 84
    :cond_9
    return v1
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget v0, p0, Lpcn;->f:I

    .line 2
    .line 3
    neg-int v0, v0

    .line 4
    iget-object v1, p0, Lpcn;->a:Lozz;

    .line 5
    .line 6
    invoke-interface {v1, v0, v0}, Lozz;->n(II)V

    .line 7
    .line 8
    .line 9
    iget v0, p0, Lpcn;->g:I

    .line 10
    .line 11
    if-gtz v0, :cond_0

    .line 12
    .line 13
    iget v2, p0, Lpcn;->h:I

    .line 14
    .line 15
    if-lez v2, :cond_1

    .line 16
    .line 17
    :cond_0
    iget p0, p0, Lpcn;->h:I

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-interface {v1, v0, p0, v2}, Lozz;->t(IILjava/lang/CharSequence;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final b(Lbmt;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lpcn;->d:I

    .line 3
    .line 4
    iput v0, p0, Lpcn;->f:I

    .line 5
    .line 6
    iget-object v1, p1, Lbmt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    move v1, v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    check-cast v1, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    :goto_0
    iput v1, p0, Lpcn;->g:I

    .line 19
    .line 20
    iget-object p1, p1, Lbmt;->b:Ljava/lang/Object;

    .line 21
    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    move p1, v0

    .line 25
    goto :goto_1

    .line 26
    :cond_1
    check-cast p1, Ljava/lang/Integer;

    .line 27
    .line 28
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    :goto_1
    iput p1, p0, Lpcn;->h:I

    .line 33
    .line 34
    iget-object p1, p0, Lpcn;->a:Lozz;

    .line 35
    .line 36
    invoke-interface {p1}, Lozz;->j()V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Lpcn;->b:Lpab;

    .line 40
    .line 41
    invoke-interface {p0, v0, v0, v0}, Lpab;->gq(III)Lpgo;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0}, Lpgo;->p()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_2

    .line 50
    .line 51
    invoke-virtual {p0}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    div-int/lit8 v0, p0, 0x2

    .line 60
    .line 61
    sub-int/2addr p0, v0

    .line 62
    neg-int p0, p0

    .line 63
    invoke-interface {p1, v0, p0}, Lozz;->n(II)V

    .line 64
    .line 65
    .line 66
    invoke-interface {p1}, Lozz;->I()V

    .line 67
    .line 68
    .line 69
    :cond_2
    return-void
.end method

.method public final c(I)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lpcn;->h(I)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lpcn;->i:Lqhw;

    .line 5
    .line 6
    sget-object p1, Lpah;->c:Lpah;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    new-array v0, v0, [Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final h(I)V
    .locals 8

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-wide v2, p0, Lpcn;->e:J

    .line 6
    .line 7
    sub-long v2, v0, v2

    .line 8
    .line 9
    iget v4, p0, Lpcn;->d:I

    .line 10
    .line 11
    if-eq p1, v4, :cond_a

    .line 12
    .line 13
    const-wide/16 v5, 0x64

    .line 14
    .line 15
    cmp-long v2, v2, v5

    .line 16
    .line 17
    if-gez v2, :cond_0

    .line 18
    .line 19
    const/4 v2, 0x2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v2, 0x1

    .line 22
    :goto_0
    iget-boolean v3, p0, Lpcn;->c:Z

    .line 23
    .line 24
    sub-int v4, p1, v4

    .line 25
    .line 26
    mul-int/2addr v4, v2

    .line 27
    if-eqz v3, :cond_1

    .line 28
    .line 29
    neg-int v4, v4

    .line 30
    :cond_1
    iget-object v2, p0, Lpcn;->b:Lpab;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    if-gez v4, :cond_6

    .line 34
    .line 35
    neg-int v4, v4

    .line 36
    shl-int/lit8 v5, v4, 0x5

    .line 37
    .line 38
    invoke-interface {v2, v5}, Lpab;->gv(I)Ljava/lang/CharSequence;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    if-eqz v4, :cond_5

    .line 43
    .line 44
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    if-eqz v5, :cond_5

    .line 49
    .line 50
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    :goto_1
    if-lez v3, :cond_4

    .line 55
    .line 56
    if-lez v4, :cond_4

    .line 57
    .line 58
    invoke-static {v2, v3}, Ljava/lang/Character;->codePointBefore(Ljava/lang/CharSequence;I)I

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    sub-int/2addr v3, v6

    .line 67
    :goto_2
    if-lez v3, :cond_3

    .line 68
    .line 69
    invoke-static {v2, v3}, Ljava/lang/Character;->codePointBefore(Ljava/lang/CharSequence;I)I

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    invoke-static {v5}, Lpcn;->i(I)Z

    .line 74
    .line 75
    .line 76
    move-result v7

    .line 77
    if-nez v7, :cond_2

    .line 78
    .line 79
    invoke-static {v5}, Lpcn;->d(I)Z

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    if-nez v7, :cond_2

    .line 84
    .line 85
    invoke-static {v6}, Lpcn;->d(I)Z

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    if-nez v7, :cond_2

    .line 90
    .line 91
    invoke-static {v5}, Lpcn;->f(I)Z

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    if-nez v7, :cond_2

    .line 96
    .line 97
    invoke-static {v5}, Lpcn;->g(I)Z

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    if-nez v7, :cond_2

    .line 102
    .line 103
    invoke-static {v5}, Lpcn;->e(I)Z

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    if-eqz v5, :cond_3

    .line 108
    .line 109
    invoke-static {v6}, Lpcn;->e(I)Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-eqz v5, :cond_3

    .line 114
    .line 115
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 116
    .line 117
    .line 118
    move-result v5

    .line 119
    sub-int/2addr v3, v5

    .line 120
    goto :goto_3

    .line 121
    :cond_2
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 122
    .line 123
    .line 124
    move-result v5

    .line 125
    sub-int/2addr v3, v5

    .line 126
    move v5, v6

    .line 127
    goto :goto_2

    .line 128
    :cond_3
    :goto_3
    add-int/lit8 v4, v4, -0x1

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_4
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    sub-int v3, v2, v3

    .line 136
    .line 137
    :cond_5
    neg-int v3, v3

    .line 138
    goto :goto_7

    .line 139
    :cond_6
    shl-int/lit8 v5, v4, 0x5

    .line 140
    .line 141
    invoke-interface {v2, v5}, Lpab;->gu(I)Ljava/lang/CharSequence;

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    if-eqz v4, :cond_9

    .line 146
    .line 147
    if-eqz v2, :cond_9

    .line 148
    .line 149
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    if-eqz v5, :cond_9

    .line 154
    .line 155
    :goto_4
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    if-ge v3, v5, :cond_9

    .line 160
    .line 161
    if-lez v4, :cond_9

    .line 162
    .line 163
    invoke-static {v2, v3}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 164
    .line 165
    .line 166
    move-result v5

    .line 167
    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    .line 168
    .line 169
    .line 170
    move-result v6

    .line 171
    add-int/2addr v3, v6

    .line 172
    :goto_5
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 173
    .line 174
    .line 175
    move-result v6

    .line 176
    if-ge v3, v6, :cond_8

    .line 177
    .line 178
    invoke-static {v2, v3}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 179
    .line 180
    .line 181
    move-result v6

    .line 182
    invoke-static {v6}, Lpcn;->i(I)Z

    .line 183
    .line 184
    .line 185
    move-result v7

    .line 186
    if-nez v7, :cond_7

    .line 187
    .line 188
    invoke-static {v6}, Lpcn;->d(I)Z

    .line 189
    .line 190
    .line 191
    move-result v7

    .line 192
    if-nez v7, :cond_7

    .line 193
    .line 194
    invoke-static {v5}, Lpcn;->d(I)Z

    .line 195
    .line 196
    .line 197
    move-result v7

    .line 198
    if-nez v7, :cond_7

    .line 199
    .line 200
    invoke-static {v6}, Lpcn;->f(I)Z

    .line 201
    .line 202
    .line 203
    move-result v7

    .line 204
    if-nez v7, :cond_7

    .line 205
    .line 206
    invoke-static {v5}, Lpcn;->g(I)Z

    .line 207
    .line 208
    .line 209
    move-result v7

    .line 210
    if-nez v7, :cond_7

    .line 211
    .line 212
    invoke-static {v6}, Lpcn;->e(I)Z

    .line 213
    .line 214
    .line 215
    move-result v7

    .line 216
    if-eqz v7, :cond_8

    .line 217
    .line 218
    invoke-static {v5}, Lpcn;->e(I)Z

    .line 219
    .line 220
    .line 221
    move-result v5

    .line 222
    if-eqz v5, :cond_8

    .line 223
    .line 224
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 225
    .line 226
    .line 227
    move-result v5

    .line 228
    add-int/2addr v3, v5

    .line 229
    goto :goto_6

    .line 230
    :cond_7
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 231
    .line 232
    .line 233
    move-result v5

    .line 234
    add-int/2addr v3, v5

    .line 235
    move v5, v6

    .line 236
    goto :goto_5

    .line 237
    :cond_8
    :goto_6
    add-int/lit8 v4, v4, -0x1

    .line 238
    .line 239
    goto :goto_4

    .line 240
    :cond_9
    :goto_7
    iget-object v2, p0, Lpcn;->a:Lozz;

    .line 241
    .line 242
    invoke-interface {v2, v3, v3}, Lozz;->n(II)V

    .line 243
    .line 244
    .line 245
    iget v4, p0, Lpcn;->f:I

    .line 246
    .line 247
    add-int/2addr v4, v3

    .line 248
    iput v4, p0, Lpcn;->f:I

    .line 249
    .line 250
    if-eqz v3, :cond_a

    .line 251
    .line 252
    invoke-static {}, Lskm;->o()Z

    .line 253
    .line 254
    .line 255
    move-result v3

    .line 256
    if-eqz v3, :cond_a

    .line 257
    .line 258
    new-instance v3, Lqey;

    .line 259
    .line 260
    const/16 v4, -0x276b

    .line 261
    .line 262
    const v5, 0x7fffffff

    .line 263
    .line 264
    .line 265
    const/4 v6, 0x0

    .line 266
    invoke-direct {v3, v4, v6, v6, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 267
    .line 268
    .line 269
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    invoke-interface {v2, v3}, Lozz;->h(Lojj;)V

    .line 274
    .line 275
    .line 276
    :cond_a
    iput p1, p0, Lpcn;->d:I

    .line 277
    .line 278
    iput-wide v0, p0, Lpcn;->e:J

    .line 279
    .line 280
    return-void
.end method
