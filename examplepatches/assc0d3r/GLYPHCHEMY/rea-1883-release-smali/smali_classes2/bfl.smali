.class public final Lbfl;
.super Lbfr;
.source "PG"


# direct methods
.method public constructor <init>(Lbev;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lbfr;-><init>(Lbev;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lbev;->h:Lbfn;

    .line 5
    .line 6
    invoke-virtual {v0}, Lbfn;->d()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p1, Lbev;->i:Lbfp;

    .line 10
    .line 11
    invoke-virtual {v0}, Lbfp;->d()V

    .line 12
    .line 13
    .line 14
    check-cast p1, Lbey;

    .line 15
    .line 16
    iget p1, p1, Lbey;->aO:I

    .line 17
    .line 18
    iput p1, p0, Lbfl;->h:I

    .line 19
    .line 20
    return-void
.end method

.method private final g(Lbfi;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lbfl;->j:Lbfi;

    .line 2
    .line 3
    iget-object v0, p0, Lbfi;->j:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    iget-object p1, p1, Lbfi;->k:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 6

    .line 1
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lbey;

    .line 5
    .line 6
    iget v2, v1, Lbey;->b:I

    .line 7
    .line 8
    iget v3, v1, Lbey;->c:I

    .line 9
    .line 10
    iget v4, v1, Lbey;->a:F

    .line 11
    .line 12
    iget v1, v1, Lbey;->aO:I

    .line 13
    .line 14
    const/4 v4, -0x1

    .line 15
    const/4 v5, 0x1

    .line 16
    if-ne v1, v5, :cond_2

    .line 17
    .line 18
    if-eq v2, v4, :cond_0

    .line 19
    .line 20
    iget-object v1, p0, Lbfl;->j:Lbfi;

    .line 21
    .line 22
    iget-object v3, v1, Lbfi;->k:Ljava/util/List;

    .line 23
    .line 24
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 25
    .line 26
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 27
    .line 28
    iget-object v0, v0, Lbfn;->j:Lbfi;

    .line 29
    .line 30
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 34
    .line 35
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 36
    .line 37
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 38
    .line 39
    iget-object v0, v0, Lbfn;->j:Lbfi;

    .line 40
    .line 41
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 42
    .line 43
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    iput v2, v1, Lbfi;->e:I

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object v1, p0, Lbfl;->j:Lbfi;

    .line 50
    .line 51
    if-eq v3, v4, :cond_1

    .line 52
    .line 53
    iget-object v2, v1, Lbfi;->k:Ljava/util/List;

    .line 54
    .line 55
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 56
    .line 57
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 58
    .line 59
    iget-object v0, v0, Lbfn;->k:Lbfi;

    .line 60
    .line 61
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 65
    .line 66
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 67
    .line 68
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 69
    .line 70
    iget-object v0, v0, Lbfn;->k:Lbfi;

    .line 71
    .line 72
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 73
    .line 74
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    neg-int v0, v3

    .line 78
    iput v0, v1, Lbfi;->e:I

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    iput-boolean v5, v1, Lbfi;->b:Z

    .line 82
    .line 83
    iget-object v2, v1, Lbfi;->k:Ljava/util/List;

    .line 84
    .line 85
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 86
    .line 87
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 88
    .line 89
    iget-object v0, v0, Lbfn;->k:Lbfi;

    .line 90
    .line 91
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 95
    .line 96
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 97
    .line 98
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 99
    .line 100
    iget-object v0, v0, Lbfn;->k:Lbfi;

    .line 101
    .line 102
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 103
    .line 104
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    :goto_0
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 108
    .line 109
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 110
    .line 111
    iget-object v0, v0, Lbfn;->j:Lbfi;

    .line 112
    .line 113
    invoke-direct {p0, v0}, Lbfl;->g(Lbfi;)V

    .line 114
    .line 115
    .line 116
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 117
    .line 118
    iget-object v0, v0, Lbev;->h:Lbfn;

    .line 119
    .line 120
    iget-object v0, v0, Lbfn;->k:Lbfi;

    .line 121
    .line 122
    invoke-direct {p0, v0}, Lbfl;->g(Lbfi;)V

    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_2
    if-eq v2, v4, :cond_3

    .line 127
    .line 128
    iget-object v1, p0, Lbfl;->j:Lbfi;

    .line 129
    .line 130
    iget-object v3, v1, Lbfi;->k:Ljava/util/List;

    .line 131
    .line 132
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 133
    .line 134
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 135
    .line 136
    iget-object v0, v0, Lbfp;->j:Lbfi;

    .line 137
    .line 138
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 142
    .line 143
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 144
    .line 145
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 146
    .line 147
    iget-object v0, v0, Lbfp;->j:Lbfi;

    .line 148
    .line 149
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 150
    .line 151
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    iput v2, v1, Lbfi;->e:I

    .line 155
    .line 156
    goto :goto_1

    .line 157
    :cond_3
    iget-object v1, p0, Lbfl;->j:Lbfi;

    .line 158
    .line 159
    if-eq v3, v4, :cond_4

    .line 160
    .line 161
    iget-object v2, v1, Lbfi;->k:Ljava/util/List;

    .line 162
    .line 163
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 164
    .line 165
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 166
    .line 167
    iget-object v0, v0, Lbfp;->k:Lbfi;

    .line 168
    .line 169
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 173
    .line 174
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 175
    .line 176
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 177
    .line 178
    iget-object v0, v0, Lbfp;->k:Lbfi;

    .line 179
    .line 180
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 181
    .line 182
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    neg-int v0, v3

    .line 186
    iput v0, v1, Lbfi;->e:I

    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    iput-boolean v5, v1, Lbfi;->b:Z

    .line 190
    .line 191
    iget-object v2, v1, Lbfi;->k:Ljava/util/List;

    .line 192
    .line 193
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 194
    .line 195
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 196
    .line 197
    iget-object v0, v0, Lbfp;->k:Lbfi;

    .line 198
    .line 199
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 200
    .line 201
    .line 202
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 203
    .line 204
    iget-object v0, v0, Lbev;->Y:Lbev;

    .line 205
    .line 206
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 207
    .line 208
    iget-object v0, v0, Lbfp;->k:Lbfi;

    .line 209
    .line 210
    iget-object v0, v0, Lbfi;->j:Ljava/util/List;

    .line 211
    .line 212
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    :goto_1
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 216
    .line 217
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 218
    .line 219
    iget-object v0, v0, Lbfp;->j:Lbfi;

    .line 220
    .line 221
    invoke-direct {p0, v0}, Lbfl;->g(Lbfi;)V

    .line 222
    .line 223
    .line 224
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 225
    .line 226
    iget-object v0, v0, Lbev;->i:Lbfp;

    .line 227
    .line 228
    iget-object v0, v0, Lbfp;->k:Lbfi;

    .line 229
    .line 230
    invoke-direct {p0, v0}, Lbfl;->g(Lbfi;)V

    .line 231
    .line 232
    .line 233
    :goto_2
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-object v0, p0, Lbfl;->d:Lbev;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lbey;

    .line 5
    .line 6
    iget v1, v1, Lbey;->aO:I

    .line 7
    .line 8
    iget-object p0, p0, Lbfl;->j:Lbfi;

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    iget p0, p0, Lbfi;->f:I

    .line 14
    .line 15
    iput p0, v0, Lbev;->ad:I

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget p0, p0, Lbfi;->f:I

    .line 19
    .line 20
    iput p0, v0, Lbev;->ae:I

    .line 21
    .line 22
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lbfl;->j:Lbfi;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbfi;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lbfl;->j:Lbfi;

    .line 2
    .line 3
    iget-boolean v1, v0, Lbfi;->c:Z

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-boolean v1, v0, Lbfi;->i:Z

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v1, v0, Lbfi;->k:Ljava/util/List;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    check-cast v1, Lbfi;

    .line 19
    .line 20
    iget-object p0, p0, Lbfl;->d:Lbev;

    .line 21
    .line 22
    check-cast p0, Lbey;

    .line 23
    .line 24
    iget v1, v1, Lbfi;->f:I

    .line 25
    .line 26
    int-to-float v1, v1

    .line 27
    iget p0, p0, Lbey;->a:F

    .line 28
    .line 29
    mul-float/2addr v1, p0

    .line 30
    const/high16 p0, 0x3f000000    # 0.5f

    .line 31
    .line 32
    add-float/2addr v1, p0

    .line 33
    float-to-int p0, v1

    .line 34
    invoke-virtual {v0, p0}, Lbfi;->c(I)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method
