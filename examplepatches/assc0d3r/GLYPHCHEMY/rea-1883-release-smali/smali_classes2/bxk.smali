.class public final Lbxk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:J

.field public c:Lbxw;

.field private final d:Lbxt;

.field private e:I

.field private f:I

.field private g:I


# direct methods
.method public constructor <init>(Lbxt;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lbxk;->a:I

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lbxk;->e:I

    .line 9
    .line 10
    iput-object p1, p0, Lbxk;->d:Lbxt;

    .line 11
    .line 12
    return-void
.end method

.method private static e(I)Z
    .locals 1

    .line 1
    const v0, 0xfe0f

    .line 2
    .line 3
    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method private final f()Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lbxk;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-wide v2, p0, Lbxk;->b:J

    .line 9
    .line 10
    const/16 v0, 0x30

    .line 11
    .line 12
    ushr-long/2addr v2, v0

    .line 13
    const-wide/16 v4, 0x1

    .line 14
    .line 15
    and-long/2addr v2, v4

    .line 16
    const-wide/16 v4, 0x0

    .line 17
    .line 18
    cmp-long v0, v2, v4

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    iget p0, p0, Lbxk;->f:I

    .line 24
    .line 25
    invoke-static {p0}, Lbxk;->e(I)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v1, v2

    .line 32
    :cond_1
    return v1
.end method

.method private final g()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lbxk;->a:I

    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lbxk;->e:I

    .line 6
    .line 7
    const-wide/16 v0, 0x0

    .line 8
    .line 9
    iput-wide v0, p0, Lbxk;->b:J

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lbxk;->g:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 12

    .line 1
    iget v0, p0, Lbxk;->e:I

    .line 2
    .line 3
    iget-object v1, p0, Lbxk;->d:Lbxt;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, -0x1

    .line 7
    if-ne v0, v3, :cond_2

    .line 8
    .line 9
    const v0, -0x1f300

    .line 10
    .line 11
    .line 12
    add-int/2addr v0, p1

    .line 13
    if-ltz v0, :cond_0

    .line 14
    .line 15
    iget-object v4, v1, Lbxt;->d:[I

    .line 16
    .line 17
    array-length v5, v4

    .line 18
    if-ge v0, v5, :cond_0

    .line 19
    .line 20
    aget v0, v4, v0

    .line 21
    .line 22
    goto :goto_3

    .line 23
    :cond_0
    add-int/lit16 v0, p1, -0x2600

    .line 24
    .line 25
    if-ltz v0, :cond_1

    .line 26
    .line 27
    iget-object v4, v1, Lbxt;->e:[I

    .line 28
    .line 29
    array-length v5, v4

    .line 30
    if-ge v0, v5, :cond_1

    .line 31
    .line 32
    aget v0, v4, v0

    .line 33
    .line 34
    goto :goto_3

    .line 35
    :cond_1
    iget-object v0, v1, Lbxt;->f:[I

    .line 36
    .line 37
    invoke-static {v0, p1}, Ljava/util/Arrays;->binarySearch([II)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-ltz v0, :cond_7

    .line 42
    .line 43
    iget-object v1, v1, Lbxt;->g:[I

    .line 44
    .line 45
    aget v0, v1, v0

    .line 46
    .line 47
    goto :goto_3

    .line 48
    :cond_2
    iget-object v1, v1, Lbxt;->c:[J

    .line 49
    .line 50
    aget-wide v4, v1, v0

    .line 51
    .line 52
    const-wide/32 v6, 0xffff

    .line 53
    .line 54
    .line 55
    and-long/2addr v4, v6

    .line 56
    long-to-int v4, v4

    .line 57
    if-eqz v4, :cond_7

    .line 58
    .line 59
    add-int/2addr v0, v2

    .line 60
    const/16 v5, 0x8

    .line 61
    .line 62
    const/16 v6, 0x20

    .line 63
    .line 64
    if-gt v4, v5, :cond_4

    .line 65
    .line 66
    add-int/2addr v4, v0

    .line 67
    :goto_0
    if-ge v0, v4, :cond_7

    .line 68
    .line 69
    aget-wide v7, v1, v0

    .line 70
    .line 71
    ushr-long v9, v7, v6

    .line 72
    .line 73
    long-to-int v5, v9

    .line 74
    if-ne v5, p1, :cond_3

    .line 75
    .line 76
    long-to-int v0, v7

    .line 77
    goto :goto_3

    .line 78
    :cond_3
    if-gt v5, p1, :cond_7

    .line 79
    .line 80
    add-int/lit8 v0, v0, 0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_4
    add-int/2addr v4, v3

    .line 84
    const/4 v5, 0x0

    .line 85
    :goto_1
    if-gt v5, v4, :cond_7

    .line 86
    .line 87
    add-int v7, v5, v4

    .line 88
    .line 89
    ushr-int/2addr v7, v2

    .line 90
    add-int v8, v0, v7

    .line 91
    .line 92
    aget-wide v8, v1, v8

    .line 93
    .line 94
    ushr-long v10, v8, v6

    .line 95
    .line 96
    long-to-int v10, v10

    .line 97
    if-ge v10, p1, :cond_5

    .line 98
    .line 99
    add-int/lit8 v7, v7, 0x1

    .line 100
    .line 101
    move v5, v7

    .line 102
    goto :goto_2

    .line 103
    :cond_5
    if-le v10, p1, :cond_6

    .line 104
    .line 105
    add-int/lit8 v7, v7, -0x1

    .line 106
    .line 107
    move v4, v7

    .line 108
    :goto_2
    goto :goto_1

    .line 109
    :cond_6
    long-to-int v0, v8

    .line 110
    goto :goto_3

    .line 111
    :cond_7
    move v0, v3

    .line 112
    :goto_3
    iget v1, p0, Lbxk;->a:I

    .line 113
    .line 114
    const/4 v4, 0x2

    .line 115
    if-eq v1, v4, :cond_9

    .line 116
    .line 117
    if-ne v0, v3, :cond_8

    .line 118
    .line 119
    invoke-direct {p0}, Lbxk;->g()V

    .line 120
    .line 121
    .line 122
    goto/16 :goto_6

    .line 123
    .line 124
    :cond_8
    iput v4, p0, Lbxk;->a:I

    .line 125
    .line 126
    iput v0, p0, Lbxk;->e:I

    .line 127
    .line 128
    iget-object v1, p0, Lbxk;->d:Lbxt;

    .line 129
    .line 130
    invoke-virtual {v1, v0}, Lbxt;->b(I)J

    .line 131
    .line 132
    .line 133
    move-result-wide v0

    .line 134
    iput-wide v0, p0, Lbxk;->b:J

    .line 135
    .line 136
    iput v2, p0, Lbxk;->g:I

    .line 137
    .line 138
    goto :goto_4

    .line 139
    :cond_9
    if-eq v0, v3, :cond_a

    .line 140
    .line 141
    iput v0, p0, Lbxk;->e:I

    .line 142
    .line 143
    iget-object v1, p0, Lbxk;->d:Lbxt;

    .line 144
    .line 145
    invoke-virtual {v1, v0}, Lbxt;->b(I)J

    .line 146
    .line 147
    .line 148
    move-result-wide v0

    .line 149
    iput-wide v0, p0, Lbxk;->b:J

    .line 150
    .line 151
    iget v0, p0, Lbxk;->g:I

    .line 152
    .line 153
    add-int/2addr v0, v2

    .line 154
    iput v0, p0, Lbxk;->g:I

    .line 155
    .line 156
    goto :goto_4

    .line 157
    :cond_a
    const v0, 0xfe0e

    .line 158
    .line 159
    .line 160
    if-ne p1, v0, :cond_b

    .line 161
    .line 162
    invoke-direct {p0}, Lbxk;->g()V

    .line 163
    .line 164
    .line 165
    goto :goto_6

    .line 166
    :cond_b
    invoke-static {p1}, Lbxk;->e(I)Z

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    if-eqz v0, :cond_c

    .line 171
    .line 172
    :goto_4
    move v2, v4

    .line 173
    goto :goto_6

    .line 174
    :cond_c
    invoke-virtual {p0}, Lbxk;->c()Z

    .line 175
    .line 176
    .line 177
    move-result v0

    .line 178
    if-eqz v0, :cond_f

    .line 179
    .line 180
    iget v0, p0, Lbxk;->g:I

    .line 181
    .line 182
    const/4 v1, 0x3

    .line 183
    if-ne v0, v2, :cond_e

    .line 184
    .line 185
    invoke-direct {p0}, Lbxk;->f()Z

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    if-eqz v0, :cond_d

    .line 190
    .line 191
    iget-object v0, p0, Lbxk;->d:Lbxt;

    .line 192
    .line 193
    iget-wide v2, p0, Lbxk;->b:J

    .line 194
    .line 195
    invoke-static {v2, v3}, Lbxt;->a(J)I

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    invoke-virtual {v0, v2}, Lbxt;->c(I)Lbxw;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    iput-object v0, p0, Lbxk;->c:Lbxw;

    .line 204
    .line 205
    invoke-direct {p0}, Lbxk;->g()V

    .line 206
    .line 207
    .line 208
    goto :goto_5

    .line 209
    :cond_d
    invoke-direct {p0}, Lbxk;->g()V

    .line 210
    .line 211
    .line 212
    goto :goto_6

    .line 213
    :cond_e
    iget-object v0, p0, Lbxk;->d:Lbxt;

    .line 214
    .line 215
    iget-wide v2, p0, Lbxk;->b:J

    .line 216
    .line 217
    invoke-static {v2, v3}, Lbxt;->a(J)I

    .line 218
    .line 219
    .line 220
    move-result v2

    .line 221
    invoke-virtual {v0, v2}, Lbxt;->c(I)Lbxw;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    iput-object v0, p0, Lbxk;->c:Lbxw;

    .line 226
    .line 227
    invoke-direct {p0}, Lbxk;->g()V

    .line 228
    .line 229
    .line 230
    :goto_5
    move v2, v1

    .line 231
    goto :goto_6

    .line 232
    :cond_f
    invoke-direct {p0}, Lbxk;->g()V

    .line 233
    .line 234
    .line 235
    :goto_6
    iput p1, p0, Lbxk;->f:I

    .line 236
    .line 237
    return v2
.end method

.method final b()Lbxw;
    .locals 2

    .line 1
    iget-wide v0, p0, Lbxk;->b:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Lbxt;->a(J)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, -0x1

    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Lbxk;->d:Lbxt;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lbxt;->c(I)Lbxw;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    return-object p0
.end method

.method public final c()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Lbxk;->b:J

    .line 2
    .line 3
    const/16 p0, 0x10

    .line 4
    .line 5
    ushr-long/2addr v0, p0

    .line 6
    const-wide/32 v2, 0xffff

    .line 7
    .line 8
    .line 9
    and-long/2addr v0, v2

    .line 10
    const-wide/16 v2, 0x0

    .line 11
    .line 12
    cmp-long p0, v0, v2

    .line 13
    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public final d()Z
    .locals 3

    .line 1
    iget v0, p0, Lbxk;->a:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    iget v0, p0, Lbxk;->e:I

    .line 8
    .line 9
    const/4 v1, -0x1

    .line 10
    if-eq v0, v1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0}, Lbxk;->c()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget v0, p0, Lbxk;->g:I

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    if-gt v0, v1, :cond_0

    .line 22
    .line 23
    invoke-direct {p0}, Lbxk;->f()Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    :cond_0
    move v2, v1

    .line 30
    :cond_1
    return v2
.end method
