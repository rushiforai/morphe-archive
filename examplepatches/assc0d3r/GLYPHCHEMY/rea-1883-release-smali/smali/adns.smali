.class public Ladns;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Ladbg;

.field public final b:Ladbg;

.field public final c:Ladbf;

.field public final d:Ladbe;

.field public final e:Lacxx;

.field private final f:Ladbf;


# direct methods
.method public constructor <init>()V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladbh;->a:Ladbh;

    .line 5
    .line 6
    new-instance v1, Ladbf;

    .line 7
    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Ladns;->f:Ladbf;

    .line 14
    .line 15
    new-instance v1, Ladbf;

    .line 16
    .line 17
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Ladns;->c:Ladbf;

    .line 21
    .line 22
    new-instance v1, Ladnu;

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    const/4 v5, 0x2

    .line 26
    invoke-direct {v1, v2, v3, v4, v5}, Ladnu;-><init>(JLadnu;I)V

    .line 27
    .line 28
    .line 29
    new-instance v2, Ladbg;

    .line 30
    .line 31
    invoke-direct {v2, v1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 32
    .line 33
    .line 34
    iput-object v2, p0, Ladns;->a:Ladbg;

    .line 35
    .line 36
    new-instance v2, Ladbg;

    .line 37
    .line 38
    invoke-direct {v2, v1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 39
    .line 40
    .line 41
    iput-object v2, p0, Ladns;->b:Ladbg;

    .line 42
    .line 43
    new-instance v1, Ladbe;

    .line 44
    .line 45
    const/4 v2, 0x1

    .line 46
    invoke-direct {v1, v2, v0}, Ladbe;-><init>(ILacyz;)V

    .line 47
    .line 48
    .line 49
    iput-object v1, p0, Ladns;->d:Ladbe;

    .line 50
    .line 51
    new-instance v0, Ladnm;

    .line 52
    .line 53
    invoke-direct {v0, p0, v5}, Ladnm;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Ladns;->e:Lacxx;

    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final e()V
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p0, Ladns;->d:Ladbe;

    .line 2
    .line 3
    iget v1, v0, Ladbe;->b:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-le v1, v2, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0, v1, v2}, Ladbe;->d(II)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    :goto_0
    iget-object v1, v0, Ladns;->d:Ladbe;

    .line 4
    .line 5
    invoke-virtual {v1}, Ladbe;->b()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-gtz v1, :cond_d

    .line 10
    .line 11
    if-gez v1, :cond_9

    .line 12
    .line 13
    iget-object v1, v0, Ladns;->a:Ladbg;

    .line 14
    .line 15
    iget-object v2, v1, Ladbg;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v2, Ladnu;

    .line 18
    .line 19
    iget-object v3, v0, Ladns;->f:Ladbf;

    .line 20
    .line 21
    invoke-virtual {v3}, Ladbf;->b()J

    .line 22
    .line 23
    .line 24
    move-result-wide v3

    .line 25
    sget v5, Ladnt;->f:I

    .line 26
    .line 27
    int-to-long v5, v5

    .line 28
    div-long v7, v3, v5

    .line 29
    .line 30
    sget-object v9, Ladnr;->a:Ladnr;

    .line 31
    .line 32
    :goto_1
    invoke-static {v2, v7, v8, v9}, Ladkz;->a(Ladla;JLacxw;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v10

    .line 36
    sget-object v11, Ladkz;->a:Ladme;

    .line 37
    .line 38
    if-ne v10, v11, :cond_0

    .line 39
    .line 40
    move-wide/from16 v16, v3

    .line 41
    .line 42
    goto :goto_3

    .line 43
    :cond_0
    invoke-static {v10}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 44
    .line 45
    .line 46
    move-result-object v11

    .line 47
    :goto_2
    iget-object v12, v1, Ladbg;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v12, Ladla;

    .line 50
    .line 51
    iget-wide v13, v12, Ladla;->b:J

    .line 52
    .line 53
    move-object v15, v2

    .line 54
    move-wide/from16 v16, v3

    .line 55
    .line 56
    iget-wide v2, v11, Ladla;->b:J

    .line 57
    .line 58
    cmp-long v2, v13, v2

    .line 59
    .line 60
    if-gez v2, :cond_2

    .line 61
    .line 62
    invoke-virtual {v11}, Ladla;->u()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-nez v2, :cond_1

    .line 67
    .line 68
    move-object v2, v15

    .line 69
    move-wide/from16 v3, v16

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_1
    invoke-virtual {v1, v12, v11}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    if-eqz v2, :cond_b

    .line 77
    .line 78
    invoke-virtual {v12}, Ladla;->s()Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_2

    .line 83
    .line 84
    invoke-virtual {v12}, Ladla;->p()V

    .line 85
    .line 86
    .line 87
    :cond_2
    :goto_3
    invoke-static {v10}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v1, Ladnu;

    .line 92
    .line 93
    invoke-virtual {v1}, Ladla;->o()V

    .line 94
    .line 95
    .line 96
    iget-wide v2, v1, Ladnu;->b:J

    .line 97
    .line 98
    cmp-long v2, v2, v7

    .line 99
    .line 100
    const/4 v3, 0x0

    .line 101
    if-gtz v2, :cond_8

    .line 102
    .line 103
    rem-long v4, v16, v5

    .line 104
    .line 105
    long-to-int v2, v4

    .line 106
    iget-object v1, v1, Ladnu;->c:Lzxb;

    .line 107
    .line 108
    sget-object v4, Ladnt;->b:Ladme;

    .line 109
    .line 110
    invoke-virtual {v1, v2}, Lzxb;->z(I)Ladbg;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    invoke-virtual {v5, v4}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    const/4 v6, 0x1

    .line 119
    if-nez v5, :cond_4

    .line 120
    .line 121
    sget v5, Ladnt;->a:I

    .line 122
    .line 123
    move v7, v3

    .line 124
    :goto_4
    if-ge v7, v5, :cond_3

    .line 125
    .line 126
    invoke-virtual {v1, v2}, Lzxb;->z(I)Ladbg;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    iget-object v8, v8, Ladbg;->a:Ljava/lang/Object;

    .line 131
    .line 132
    sget-object v9, Ladnt;->c:Ladme;

    .line 133
    .line 134
    if-eq v8, v9, :cond_7

    .line 135
    .line 136
    add-int/lit8 v7, v7, 0x1

    .line 137
    .line 138
    goto :goto_4

    .line 139
    :cond_3
    sget-object v5, Ladnt;->d:Ladme;

    .line 140
    .line 141
    invoke-virtual {v1, v2}, Lzxb;->z(I)Ladbg;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    invoke-virtual {v1, v4, v5}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-nez v1, :cond_8

    .line 150
    .line 151
    goto :goto_5

    .line 152
    :cond_4
    sget-object v1, Ladnt;->e:Ladme;

    .line 153
    .line 154
    if-eq v5, v1, :cond_8

    .line 155
    .line 156
    invoke-static {v5}, Laeib;->k(Ljava/lang/Object;)I

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-eqz v1, :cond_6

    .line 161
    .line 162
    if-ne v1, v6, :cond_5

    .line 163
    .line 164
    check-cast v5, Ladnk;

    .line 165
    .line 166
    sget-object v1, Lactx;->a:Lactx;

    .line 167
    .line 168
    invoke-virtual {v5, v0, v1}, Ladnk;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v3

    .line 172
    goto :goto_6

    .line 173
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 174
    .line 175
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    const-string v2, "unexpected: "

    .line 183
    .line 184
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw v0

    .line 192
    :cond_6
    check-cast v5, Ladbr;

    .line 193
    .line 194
    iget-object v1, v0, Ladns;->e:Lacxx;

    .line 195
    .line 196
    sget-object v2, Lactx;->a:Lactx;

    .line 197
    .line 198
    invoke-interface {v5, v2, v1}, Ladbr;->l(Ljava/lang/Object;Lacxx;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    if-eqz v1, :cond_8

    .line 203
    .line 204
    invoke-interface {v5, v1}, Ladbr;->e(Ljava/lang/Object;)V

    .line 205
    .line 206
    .line 207
    :cond_7
    :goto_5
    move v3, v6

    .line 208
    :cond_8
    :goto_6
    if-eqz v3, :cond_a

    .line 209
    .line 210
    :cond_9
    return-void

    .line 211
    :cond_a
    goto/16 :goto_0

    .line 212
    .line 213
    :cond_b
    invoke-virtual {v11}, Ladla;->s()Z

    .line 214
    .line 215
    .line 216
    move-result v2

    .line 217
    if-eqz v2, :cond_c

    .line 218
    .line 219
    invoke-virtual {v11}, Ladla;->p()V

    .line 220
    .line 221
    .line 222
    :cond_c
    move-object v2, v15

    .line 223
    move-wide/from16 v3, v16

    .line 224
    .line 225
    goto/16 :goto_2

    .line 226
    .line 227
    :cond_d
    invoke-virtual {v0}, Ladns;->e()V

    .line 228
    .line 229
    .line 230
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 231
    .line 232
    const-string v1, "The number of released permits cannot be greater than 1"

    .line 233
    .line 234
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    throw v0
.end method
