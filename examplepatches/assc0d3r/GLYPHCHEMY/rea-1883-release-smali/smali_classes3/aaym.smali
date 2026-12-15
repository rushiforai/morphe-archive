.class final Laaym;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laayx;


# instance fields
.field private final a:Laayi;

.field private final b:Laazi;

.field private final c:Z


# direct methods
.method public constructor <init>(Laazi;Laayi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laaym;->b:Laazi;

    .line 5
    .line 6
    instance-of p1, p2, Laaxc;

    .line 7
    .line 8
    iput-boolean p1, p0, Laaym;->c:Z

    .line 9
    .line 10
    iput-object p2, p0, Laaym;->a:Laayi;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)I
    .locals 8

    .line 1
    invoke-static {p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v1, v0, Laazj;->e:I

    .line 6
    .line 7
    const/4 v2, -0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x2

    .line 10
    if-ne v1, v2, :cond_1

    .line 11
    .line 12
    move v1, v3

    .line 13
    move v2, v1

    .line 14
    :goto_0
    iget v5, v0, Laazj;->b:I

    .line 15
    .line 16
    if-ge v2, v5, :cond_0

    .line 17
    .line 18
    iget-object v5, v0, Laazj;->c:[I

    .line 19
    .line 20
    aget v5, v5, v2

    .line 21
    .line 22
    const/4 v6, 0x3

    .line 23
    ushr-int/2addr v5, v6

    .line 24
    iget-object v7, v0, Laazj;->d:[Ljava/lang/Object;

    .line 25
    .line 26
    aget-object v7, v7, v2

    .line 27
    .line 28
    check-cast v7, Laawg;

    .line 29
    .line 30
    invoke-static {v4, v5}, Laawo;->M(II)I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    add-int/2addr v5, v4

    .line 35
    invoke-static {v6, v7}, Laawo;->E(ILaawg;)I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    add-int/2addr v5, v6

    .line 40
    add-int/2addr v1, v5

    .line 41
    add-int/lit8 v2, v2, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iput v1, v0, Laazj;->e:I

    .line 45
    .line 46
    :cond_1
    iget-boolean p0, p0, Laaym;->c:Z

    .line 47
    .line 48
    if-eqz p0, :cond_5

    .line 49
    .line 50
    invoke-static {p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    iget-object p0, p0, Laawv;->b:Laazc;

    .line 55
    .line 56
    invoke-virtual {p0}, Laazc;->size()I

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    move v0, v3

    .line 61
    :goto_1
    if-ge v3, p1, :cond_4

    .line 62
    .line 63
    invoke-virtual {p0, v3}, Laazc;->a(I)Ljava/util/Map$Entry;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Laayz;

    .line 68
    .line 69
    iget-object v5, v2, Laayz;->c:Laaxd;

    .line 70
    .line 71
    iget-object v2, v2, Laayz;->a:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-virtual {v5}, Laaxd;->a()Laazr;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    sget-object v7, Laazr;->i:Laazr;

    .line 78
    .line 79
    if-ne v6, v7, :cond_3

    .line 80
    .line 81
    instance-of v6, v2, Laaxy;

    .line 82
    .line 83
    const/4 v7, 0x1

    .line 84
    if-eqz v6, :cond_2

    .line 85
    .line 86
    check-cast v2, Laaxy;

    .line 87
    .line 88
    iget v5, v5, Laaxd;->a:I

    .line 89
    .line 90
    invoke-static {v4, v5}, Laawo;->M(II)I

    .line 91
    .line 92
    .line 93
    move-result v5

    .line 94
    add-int/2addr v5, v4

    .line 95
    invoke-virtual {v2}, Laaxy;->a()I

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    add-int/2addr v7, v2

    .line 100
    goto :goto_2

    .line 101
    :cond_2
    iget v5, v5, Laaxd;->a:I

    .line 102
    .line 103
    check-cast v2, Laayi;

    .line 104
    .line 105
    invoke-static {v4, v5}, Laawo;->M(II)I

    .line 106
    .line 107
    .line 108
    move-result v5

    .line 109
    add-int/2addr v5, v4

    .line 110
    invoke-interface {v2}, Laayi;->m()I

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    invoke-static {v2}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    mul-int/lit8 v6, v6, 0x9

    .line 119
    .line 120
    rsub-int v6, v6, 0x160

    .line 121
    .line 122
    ushr-int/lit8 v6, v6, 0x6

    .line 123
    .line 124
    add-int/2addr v6, v2

    .line 125
    add-int/2addr v7, v6

    .line 126
    :goto_2
    add-int/2addr v5, v7

    .line 127
    goto :goto_3

    .line 128
    :cond_3
    invoke-static {v5, v2}, Laawv;->i(Laaxd;Ljava/lang/Object;)I

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    :goto_3
    add-int/2addr v0, v5

    .line 133
    add-int/lit8 v3, v3, 0x1

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_4
    add-int/2addr v1, v0

    .line 137
    :cond_5
    return v1
.end method

.method public final b(Ljava/lang/Object;)I
    .locals 1

    .line 1
    invoke-static {p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-boolean p0, p0, Laaym;->c:Z

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    mul-int/lit8 v0, v0, 0x35

    .line 18
    .line 19
    invoke-virtual {p0}, Laawv;->hashCode()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    add-int/2addr v0, p0

    .line 24
    :cond_0
    return v0
.end method

.method public final e()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Laaym;->a:Laayi;

    .line 2
    .line 3
    instance-of v0, p0, Laaxe;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Laaxe;

    .line 8
    .line 9
    invoke-virtual {p0}, Laaxe;->t()Laaxe;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-interface {p0}, Laayi;->F()Laayh;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-interface {p0}, Laayh;->M()Laayi;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final g(Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-static {p1}, Laazi;->h(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Laatr;->d(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final h(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 2

    .line 1
    sget-object v0, Laayy;->a:Laazi;

    .line 2
    .line 3
    invoke-static {p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {p2}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {v0, v1}, Laazi;->e(Laazj;Laazj;)Laazj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {p1, v0}, Laazi;->f(Ljava/lang/Object;Laazj;)V

    .line 16
    .line 17
    .line 18
    iget-boolean p0, p0, Laaym;->c:Z

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    invoke-static {p1, p2}, Laayy;->k(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final i(Ljava/lang/Object;Laawk;Laawt;)V
    .locals 12

    .line 1
    iget-object v0, p0, Laaym;->b:Laazi;

    .line 2
    .line 3
    invoke-static {p1}, Laazi;->g(Ljava/lang/Object;)Laazj;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {p1}, Laatr;->b(Ljava/lang/Object;)Laawv;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    :goto_0
    :try_start_0
    invoke-virtual {p2}, Laawk;->c()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const v4, 0x7fffffff

    .line 16
    .line 17
    .line 18
    if-eq v3, v4, :cond_a

    .line 19
    .line 20
    iget v3, p2, Laawk;->b:I

    .line 21
    .line 22
    const/16 v5, 0xb

    .line 23
    .line 24
    const/4 v6, 0x0

    .line 25
    const/4 v7, 0x1

    .line 26
    if-eq v3, v5, :cond_2

    .line 27
    .line 28
    and-int/lit8 v4, v3, 0x7

    .line 29
    .line 30
    const/4 v5, 0x2

    .line 31
    if-ne v4, v5, :cond_1

    .line 32
    .line 33
    iget-object v4, p0, Laaym;->a:Laayi;

    .line 34
    .line 35
    ushr-int/lit8 v3, v3, 0x3

    .line 36
    .line 37
    invoke-virtual {p3, v4, v3}, Laawt;->b(Laayi;I)Laegx;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-eqz v3, :cond_0

    .line 42
    .line 43
    invoke-static {p2, v3, p3, v2}, Laatr;->c(Laawk;Ljava/lang/Object;Laawt;Laawv;)V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_3

    .line 47
    .line 48
    :cond_0
    invoke-virtual {v0, v1, p2, v6}, Laazi;->a(Ljava/lang/Object;Laawk;I)Z

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    goto/16 :goto_3

    .line 53
    .line 54
    :cond_1
    invoke-virtual {p2}, Laawk;->O()Z

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    goto/16 :goto_3

    .line 59
    .line 60
    :cond_2
    const/4 v3, 0x0

    .line 61
    move-object v5, v3

    .line 62
    move v8, v6

    .line 63
    :goto_1
    invoke-virtual {p2}, Laawk;->c()I

    .line 64
    .line 65
    .line 66
    move-result v9

    .line 67
    const/16 v10, 0xc

    .line 68
    .line 69
    if-eq v9, v4, :cond_6

    .line 70
    .line 71
    iget v9, p2, Laawk;->b:I

    .line 72
    .line 73
    const/16 v11, 0x10

    .line 74
    .line 75
    if-ne v9, v11, :cond_3

    .line 76
    .line 77
    invoke-virtual {p2}, Laawk;->i()I

    .line 78
    .line 79
    .line 80
    move-result v8

    .line 81
    iget-object v3, p0, Laaym;->a:Laayi;

    .line 82
    .line 83
    invoke-virtual {p3, v3, v8}, Laawt;->b(Laayi;I)Laegx;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    goto :goto_2

    .line 88
    :cond_3
    const/16 v11, 0x1a

    .line 89
    .line 90
    if-ne v9, v11, :cond_5

    .line 91
    .line 92
    if-eqz v3, :cond_4

    .line 93
    .line 94
    invoke-static {p2, v3, p3, v2}, Laatr;->c(Laawk;Ljava/lang/Object;Laawt;Laawv;)V

    .line 95
    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_4
    invoke-virtual {p2}, Laawk;->o()Laawg;

    .line 99
    .line 100
    .line 101
    move-result-object v5

    .line 102
    goto :goto_2

    .line 103
    :cond_5
    if-eq v9, v10, :cond_6

    .line 104
    .line 105
    invoke-virtual {p2}, Laawk;->O()Z

    .line 106
    .line 107
    .line 108
    move-result v9

    .line 109
    if-eqz v9, :cond_6

    .line 110
    .line 111
    :goto_2
    goto :goto_1

    .line 112
    :cond_6
    iget v4, p2, Laawk;->b:I

    .line 113
    .line 114
    if-ne v4, v10, :cond_b

    .line 115
    .line 116
    if-eqz v5, :cond_9

    .line 117
    .line 118
    if-eqz v3, :cond_8

    .line 119
    .line 120
    iget-object v4, p2, Laawk;->a:Laawj;

    .line 121
    .line 122
    iget v8, v4, Laawj;->i:I

    .line 123
    .line 124
    iget v9, v4, Laawj;->g:I

    .line 125
    .line 126
    sub-int/2addr v8, v9

    .line 127
    iget v4, v4, Laawj;->h:I

    .line 128
    .line 129
    sub-int/2addr v8, v4

    .line 130
    add-int/lit8 v8, v8, -0x1

    .line 131
    .line 132
    if-ltz v8, :cond_7

    .line 133
    .line 134
    invoke-virtual {v5}, Laawg;->g()Laawj;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    iput v8, v4, Laawj;->i:I

    .line 139
    .line 140
    iget-object v5, v3, Laegx;->c:Ljava/lang/Object;

    .line 141
    .line 142
    invoke-interface {v5}, Laayi;->F()Laayh;

    .line 143
    .line 144
    .line 145
    move-result-object v5

    .line 146
    invoke-interface {v5, v4, p3}, Laayh;->H(Laawj;Laawt;)V

    .line 147
    .line 148
    .line 149
    iget-object v3, v3, Laegx;->a:Ljava/lang/Object;

    .line 150
    .line 151
    invoke-interface {v5}, Laayh;->M()Laayi;

    .line 152
    .line 153
    .line 154
    move-result-object v5

    .line 155
    check-cast v3, Laaxd;

    .line 156
    .line 157
    invoke-virtual {v2, v3, v5}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v4, v6}, Laawj;->z(I)V

    .line 161
    .line 162
    .line 163
    goto :goto_3

    .line 164
    :cond_7
    new-instance p0, Laaya;

    .line 165
    .line 166
    const-string p2, "Protocol message had too many levels of nesting.  May be malicious.  Use setRecursionLimit() to increase the recursion depth limit."

    .line 167
    .line 168
    invoke-direct {p0, p2}, Laaya;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw p0

    .line 172
    :cond_8
    invoke-static {v1, v8, v5}, Laazi;->b(Ljava/lang/Object;ILaawg;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 173
    .line 174
    .line 175
    :cond_9
    :goto_3
    if-eqz v7, :cond_a

    .line 176
    .line 177
    goto/16 :goto_0

    .line 178
    .line 179
    :cond_a
    invoke-static {p1, v1}, Laazi;->i(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :cond_b
    :try_start_1
    new-instance p0, Laaya;

    .line 184
    .line 185
    const-string p2, "Protocol message end-group tag did not match expected tag."

    .line 186
    .line 187
    invoke-direct {p0, p2}, Laaya;-><init>(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 191
    :catchall_0
    move-exception p0

    .line 192
    invoke-static {p1, v1}, Laazi;->i(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    throw p0
.end method

.method public final j(Ljava/lang/Object;[BIILaavt;)V
    .locals 10

    .line 1
    move-object v0, p1

    .line 2
    check-cast v0, Laaxe;

    .line 3
    .line 4
    iget-object v1, v0, Laaxe;->cR:Laazj;

    .line 5
    .line 6
    sget-object v2, Laazj;->a:Laazj;

    .line 7
    .line 8
    if-ne v1, v2, :cond_0

    .line 9
    .line 10
    new-instance v1, Laazj;

    .line 11
    .line 12
    invoke-direct {v1}, Laazj;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v1, v0, Laaxe;->cR:Laazj;

    .line 16
    .line 17
    :cond_0
    move-object v4, v1

    .line 18
    check-cast p1, Laaxc;

    .line 19
    .line 20
    invoke-virtual {p1}, Laaxc;->c()Laawv;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const/4 v6, 0x0

    .line 25
    move-object v0, v6

    .line 26
    :goto_0
    if-ge p3, p4, :cond_9

    .line 27
    .line 28
    invoke-static {p2, p3, p5}, Laavu;->l([BILaavt;)I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    move-object p3, v0

    .line 33
    iget v0, p5, Laavt;->a:I

    .line 34
    .line 35
    const/16 v1, 0xb

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    if-eq v0, v1, :cond_3

    .line 39
    .line 40
    and-int/lit8 v1, v0, 0x7

    .line 41
    .line 42
    if-ne v1, v3, :cond_2

    .line 43
    .line 44
    iget-object p3, p5, Laavt;->d:Laawt;

    .line 45
    .line 46
    iget-object v1, p0, Laaym;->a:Laayi;

    .line 47
    .line 48
    ushr-int/lit8 v3, v0, 0x3

    .line 49
    .line 50
    invoke-virtual {p3, v1, v3}, Laawt;->b(Laayi;I)Laegx;

    .line 51
    .line 52
    .line 53
    move-result-object p3

    .line 54
    if-eqz p3, :cond_1

    .line 55
    .line 56
    iget-object v0, p3, Laegx;->c:Ljava/lang/Object;

    .line 57
    .line 58
    sget-object v1, Laayq;->a:Laayq;

    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {v1, v0}, Laayq;->b(Ljava/lang/Class;)Laayx;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-static {v0, p2, v2, p4, p5}, Laavu;->f(Laayx;[BIILaavt;)I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    iget-object v1, p5, Laavt;->c:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object v2, p3, Laegx;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v2, Laaxd;

    .line 77
    .line 78
    invoke-virtual {p1, v2, v1}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    move v1, v0

    .line 82
    move-object v0, p3

    .line 83
    move p3, v1

    .line 84
    move-object v1, p2

    .line 85
    move-object v5, p5

    .line 86
    goto/16 :goto_5

    .line 87
    .line 88
    :cond_1
    move-object v1, p2

    .line 89
    move v3, p4

    .line 90
    move-object v5, p5

    .line 91
    invoke-static/range {v0 .. v5}, Laavu;->k(I[BIILaazj;Laavt;)I

    .line 92
    .line 93
    .line 94
    move-result p2

    .line 95
    goto :goto_1

    .line 96
    :cond_2
    move-object v1, p2

    .line 97
    move-object v5, p5

    .line 98
    invoke-static {v0, v1, v2, p4, v5}, Laavu;->r(I[BIILaavt;)I

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    :goto_1
    move-object v0, p3

    .line 103
    move p3, p2

    .line 104
    goto/16 :goto_5

    .line 105
    .line 106
    :cond_3
    move-object v1, p2

    .line 107
    move-object v5, p5

    .line 108
    const/4 p2, 0x0

    .line 109
    move-object v0, p3

    .line 110
    move-object p3, v6

    .line 111
    :goto_2
    if-ge v2, p4, :cond_7

    .line 112
    .line 113
    invoke-static {v1, v2, v5}, Laavu;->l([BILaavt;)I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    iget p5, v5, Laavt;->a:I

    .line 118
    .line 119
    ushr-int/lit8 v7, p5, 0x3

    .line 120
    .line 121
    and-int/lit8 v8, p5, 0x7

    .line 122
    .line 123
    if-eq v7, v3, :cond_5

    .line 124
    .line 125
    const/4 v9, 0x3

    .line 126
    if-ne v7, v9, :cond_6

    .line 127
    .line 128
    if-eqz v0, :cond_4

    .line 129
    .line 130
    iget-object p5, v0, Laegx;->c:Ljava/lang/Object;

    .line 131
    .line 132
    sget-object v7, Laayq;->a:Laayq;

    .line 133
    .line 134
    invoke-virtual {p5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 135
    .line 136
    .line 137
    move-result-object p5

    .line 138
    invoke-virtual {v7, p5}, Laayq;->b(Ljava/lang/Class;)Laayx;

    .line 139
    .line 140
    .line 141
    move-result-object p5

    .line 142
    invoke-static {p5, v1, v2, p4, v5}, Laavu;->f(Laayx;[BIILaavt;)I

    .line 143
    .line 144
    .line 145
    move-result p5

    .line 146
    iget-object v2, v5, Laavt;->c:Ljava/lang/Object;

    .line 147
    .line 148
    iget-object v7, v0, Laegx;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v7, Laaxd;

    .line 151
    .line 152
    invoke-virtual {p1, v7, v2}, Laawv;->k(Laaxd;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_4
    if-ne v8, v3, :cond_6

    .line 157
    .line 158
    invoke-static {v1, v2, v5}, Laavu;->b([BILaavt;)I

    .line 159
    .line 160
    .line 161
    move-result p3

    .line 162
    iget-object p5, v5, Laavt;->c:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p5, Laawg;

    .line 165
    .line 166
    move v2, p3

    .line 167
    move-object p3, p5

    .line 168
    goto :goto_4

    .line 169
    :cond_5
    if-nez v8, :cond_6

    .line 170
    .line 171
    invoke-static {v1, v2, v5}, Laavu;->l([BILaavt;)I

    .line 172
    .line 173
    .line 174
    move-result p2

    .line 175
    iget p5, v5, Laavt;->a:I

    .line 176
    .line 177
    iget-object v0, v5, Laavt;->d:Laawt;

    .line 178
    .line 179
    iget-object v2, p0, Laaym;->a:Laayi;

    .line 180
    .line 181
    invoke-virtual {v0, v2, p5}, Laawt;->b(Laayi;I)Laegx;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    move v2, p2

    .line 186
    move p2, p5

    .line 187
    goto :goto_4

    .line 188
    :cond_6
    const/16 v7, 0xc

    .line 189
    .line 190
    if-eq p5, v7, :cond_7

    .line 191
    .line 192
    invoke-static {p5, v1, v2, p4, v5}, Laavu;->r(I[BIILaavt;)I

    .line 193
    .line 194
    .line 195
    move-result p5

    .line 196
    :goto_3
    move v2, p5

    .line 197
    :goto_4
    goto :goto_2

    .line 198
    :cond_7
    if-eqz p3, :cond_8

    .line 199
    .line 200
    shl-int/lit8 p2, p2, 0x3

    .line 201
    .line 202
    or-int/2addr p2, v3

    .line 203
    invoke-virtual {v4, p2, p3}, Laazj;->e(ILjava/lang/Object;)V

    .line 204
    .line 205
    .line 206
    :cond_8
    move p3, v2

    .line 207
    :goto_5
    move-object p2, v1

    .line 208
    move-object p5, v5

    .line 209
    goto/16 :goto_0

    .line 210
    .line 211
    :cond_9
    if-ne p3, p4, :cond_a

    .line 212
    .line 213
    return-void

    .line 214
    :cond_a
    new-instance p0, Laaya;

    .line 215
    .line 216
    const-string p1, "Failed to parse the message."

    .line 217
    .line 218
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    throw p0
.end method

.method public final k(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 2

    .line 1
    invoke-static {p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p2}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-boolean p0, p0, Laaym;->c:Z

    .line 18
    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    invoke-static {p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-static {p2}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-virtual {p0, p1}, Laawv;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    const/4 p0, 0x1

    .line 35
    :goto_0
    return p0
.end method

.method public final l(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Laawv;->h()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final m(Ljava/lang/Object;Lzxb;)V
    .locals 4

    .line 1
    invoke-static {p1}, Laatr;->a(Ljava/lang/Object;)Laawv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Laawv;->d()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Ljava/util/Map$Entry;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Laaxd;

    .line 26
    .line 27
    invoke-virtual {v1}, Laaxd;->a()Laazr;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    sget-object v3, Laazr;->i:Laazr;

    .line 32
    .line 33
    if-ne v2, v3, :cond_3

    .line 34
    .line 35
    instance-of v2, v0, Laaxw;

    .line 36
    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    iget v1, v1, Laaxd;->a:I

    .line 40
    .line 41
    check-cast v0, Laaxw;

    .line 42
    .line 43
    iget-object v0, v0, Laaxw;->a:Ljava/util/Map$Entry;

    .line 44
    .line 45
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    move-object v2, v0

    .line 50
    check-cast v2, Laaxy;

    .line 51
    .line 52
    iget-object v0, v2, Laaxy;->a:Laawg;

    .line 53
    .line 54
    if-eqz v0, :cond_0

    .line 55
    .line 56
    iget-object v0, v2, Laaxy;->a:Laawg;

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_0
    monitor-enter v2

    .line 60
    :try_start_0
    iget-object v0, v2, Laaxy;->a:Laawg;

    .line 61
    .line 62
    if-eqz v0, :cond_1

    .line 63
    .line 64
    iget-object v0, v2, Laaxy;->a:Laawg;

    .line 65
    .line 66
    monitor-exit v2

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    iget-object v0, v2, Laaxy;->b:Laayi;

    .line 69
    .line 70
    invoke-interface {v0}, Laayi;->h()Laawg;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    iput-object v0, v2, Laaxy;->a:Laawg;

    .line 75
    .line 76
    iget-object v0, v2, Laaxy;->a:Laawg;

    .line 77
    .line 78
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    :goto_1
    invoke-virtual {p2, v1, v0}, Lzxb;->l(ILjava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_3

    .line 83
    :goto_2
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 84
    throw p0

    .line 85
    :catchall_0
    move-exception p0

    .line 86
    goto :goto_2

    .line 87
    :cond_2
    iget v1, v1, Laaxd;->a:I

    .line 88
    .line 89
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-virtual {p2, v1, v0}, Lzxb;->l(ILjava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    :goto_3
    goto :goto_0

    .line 97
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 98
    .line 99
    const-string p1, "Found invalid MessageSet item."

    .line 100
    .line 101
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_4
    invoke-static {p1}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    const/4 p1, 0x0

    .line 110
    :goto_4
    iget v0, p0, Laazj;->b:I

    .line 111
    .line 112
    if-ge p1, v0, :cond_5

    .line 113
    .line 114
    iget-object v0, p0, Laazj;->c:[I

    .line 115
    .line 116
    aget v0, v0, p1

    .line 117
    .line 118
    ushr-int/lit8 v0, v0, 0x3

    .line 119
    .line 120
    iget-object v1, p0, Laazj;->d:[Ljava/lang/Object;

    .line 121
    .line 122
    aget-object v1, v1, p1

    .line 123
    .line 124
    invoke-virtual {p2, v0, v1}, Lzxb;->l(ILjava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    add-int/lit8 p1, p1, 0x1

    .line 128
    .line 129
    goto :goto_4

    .line 130
    :cond_5
    return-void
.end method
