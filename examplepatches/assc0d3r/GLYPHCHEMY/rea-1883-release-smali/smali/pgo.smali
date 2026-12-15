.class public final Lpgo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lpgo;


# instance fields
.field public final b:Ljava/lang/CharSequence;

.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:Z

.field public final g:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lpgo;->i(Ljava/lang/CharSequence;I)Lpgo;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lpgo;->a:Lpgo;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lpgn;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lpgn;->a:Ljava/lang/CharSequence;

    .line 5
    .line 6
    iput-object v0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iget v1, p1, Lpgn;->b:I

    .line 13
    .line 14
    iget v2, p1, Lpgn;->c:I

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    if-gt v1, v2, :cond_2

    .line 18
    .line 19
    if-gez v1, :cond_0

    .line 20
    .line 21
    move v1, v3

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-le v1, v0, :cond_1

    .line 24
    .line 25
    move v1, v0

    .line 26
    :cond_1
    :goto_0
    iput v1, p0, Lpgo;->c:I

    .line 27
    .line 28
    if-ltz v2, :cond_5

    .line 29
    .line 30
    if-gt v2, v0, :cond_7

    .line 31
    .line 32
    move v0, v2

    .line 33
    goto :goto_2

    .line 34
    :cond_2
    if-gez v2, :cond_3

    .line 35
    .line 36
    move v2, v3

    .line 37
    goto :goto_1

    .line 38
    :cond_3
    if-le v2, v0, :cond_4

    .line 39
    .line 40
    move v2, v0

    .line 41
    :cond_4
    :goto_1
    iput v2, p0, Lpgo;->c:I

    .line 42
    .line 43
    iget v1, p1, Lpgn;->b:I

    .line 44
    .line 45
    if-gez v1, :cond_6

    .line 46
    .line 47
    :cond_5
    move v0, v3

    .line 48
    goto :goto_2

    .line 49
    :cond_6
    if-gt v1, v0, :cond_7

    .line 50
    .line 51
    move v0, v1

    .line 52
    :cond_7
    :goto_2
    iput v0, p0, Lpgo;->d:I

    .line 53
    .line 54
    iget v0, p1, Lpgn;->d:I

    .line 55
    .line 56
    iput v0, p0, Lpgo;->e:I

    .line 57
    .line 58
    iget-boolean v0, p1, Lpgn;->e:Z

    .line 59
    .line 60
    iput-boolean v0, p0, Lpgo;->f:Z

    .line 61
    .line 62
    iget-boolean p1, p1, Lpgn;->f:Z

    .line 63
    .line 64
    iput-boolean p1, p0, Lpgo;->g:Z

    .line 65
    .line 66
    return-void
.end method

.method public static a(III)I
    .locals 0

    .line 1
    if-le p0, p1, :cond_1

    .line 2
    .line 3
    if-lt p0, p2, :cond_0

    .line 4
    .line 5
    sub-int/2addr p2, p1

    .line 6
    sub-int/2addr p0, p2

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    move p0, p1

    .line 9
    :cond_1
    :goto_0
    return p0
.end method

.method public static g(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;IZ)Lpgo;
    .locals 4

    .line 1
    new-instance v0, Lpgn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lslw;->q(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const/4 v1, 0x3

    .line 11
    new-array v1, v1, [Ljava/lang/CharSequence;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    aput-object p0, v1, v2

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    aput-object p2, v1, v2

    .line 18
    .line 19
    const/4 v3, 0x2

    .line 20
    aput-object p1, v1, v3

    .line 21
    .line 22
    invoke-static {v1}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, v0, Lpgn;->a:Ljava/lang/CharSequence;

    .line 27
    .line 28
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    iput p1, v0, Lpgn;->b:I

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    add-int/2addr p0, p1

    .line 43
    iput p0, v0, Lpgn;->c:I

    .line 44
    .line 45
    iput p3, v0, Lpgn;->d:I

    .line 46
    .line 47
    iput-boolean v2, v0, Lpgn;->e:Z

    .line 48
    .line 49
    iput-boolean p4, v0, Lpgn;->f:Z

    .line 50
    .line 51
    new-instance p0, Lpgo;

    .line 52
    .line 53
    invoke-direct {p0, v0}, Lpgo;-><init>(Lpgn;)V

    .line 54
    .line 55
    .line 56
    return-object p0
.end method

.method public static h(Ljava/lang/CharSequence;IIIZZ)Lpgo;
    .locals 1

    .line 1
    new-instance v0, Lpgn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p0, v0, Lpgn;->a:Ljava/lang/CharSequence;

    .line 7
    .line 8
    iput p1, v0, Lpgn;->b:I

    .line 9
    .line 10
    iput p2, v0, Lpgn;->c:I

    .line 11
    .line 12
    iput p3, v0, Lpgn;->d:I

    .line 13
    .line 14
    iput-boolean p4, v0, Lpgn;->e:Z

    .line 15
    .line 16
    iput-boolean p5, v0, Lpgn;->f:Z

    .line 17
    .line 18
    new-instance p0, Lpgo;

    .line 19
    .line 20
    invoke-direct {p0, v0}, Lpgo;-><init>(Lpgn;)V

    .line 21
    .line 22
    .line 23
    return-object p0
.end method

.method public static i(Ljava/lang/CharSequence;I)Lpgo;
    .locals 2

    .line 1
    new-instance v0, Lpgn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p0, v0, Lpgn;->a:Ljava/lang/CharSequence;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    iput v1, v0, Lpgn;->b:I

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    iput p0, v0, Lpgn;->c:I

    .line 19
    .line 20
    iput p1, v0, Lpgn;->d:I

    .line 21
    .line 22
    const/4 p0, 0x0

    .line 23
    iput-boolean p0, v0, Lpgn;->e:Z

    .line 24
    .line 25
    iput-boolean p0, v0, Lpgn;->f:Z

    .line 26
    .line 27
    new-instance p0, Lpgo;

    .line 28
    .line 29
    invoke-direct {p0, v0}, Lpgo;-><init>(Lpgn;)V

    .line 30
    .line 31
    .line 32
    return-object p0
.end method

.method public static j(Lpgo;)Lpgo;
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lpgo;->a:Lpgo;

    .line 4
    .line 5
    :cond_0
    return-object p0
.end method

.method public static r(Lpgo;Lpgo;)Z
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_5

    .line 6
    .line 7
    return v0

    .line 8
    :cond_0
    if-eqz p1, :cond_6

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lpgo;->equals(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_5

    .line 15
    .line 16
    iget v2, p0, Lpgo;->e:I

    .line 17
    .line 18
    const/4 v3, -0x1

    .line 19
    if-ne v2, v3, :cond_2

    .line 20
    .line 21
    iget v2, p1, Lpgo;->e:I

    .line 22
    .line 23
    if-eq v2, v3, :cond_1

    .line 24
    .line 25
    move v2, v3

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    invoke-virtual {p0}, Lpgo;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {p1}, Lpgo;->toString()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    return v0

    .line 40
    :cond_2
    :goto_0
    if-eq v2, v3, :cond_6

    .line 41
    .line 42
    iget v4, p1, Lpgo;->e:I

    .line 43
    .line 44
    if-eq v4, v3, :cond_6

    .line 45
    .line 46
    iget-boolean v3, p0, Lpgo;->g:Z

    .line 47
    .line 48
    if-nez v3, :cond_4

    .line 49
    .line 50
    iget-boolean v3, p1, Lpgo;->g:Z

    .line 51
    .line 52
    if-nez v3, :cond_4

    .line 53
    .line 54
    invoke-virtual {p0}, Lpgo;->e()I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    add-int/2addr v2, v1

    .line 59
    invoke-virtual {p1}, Lpgo;->e()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    add-int/2addr v4, v1

    .line 64
    if-ne v2, v4, :cond_6

    .line 65
    .line 66
    invoke-virtual {p0}, Lpgo;->e()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    invoke-virtual {p1}, Lpgo;->e()I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    if-gt v0, v1, :cond_3

    .line 75
    .line 76
    invoke-virtual {p1}, Lpgo;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-virtual {p0}, Lpgo;->toString()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {p1, p0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    goto :goto_1

    .line 89
    :cond_3
    invoke-virtual {p0}, Lpgo;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-virtual {p1}, Lpgo;->toString()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    invoke-virtual {p0, p1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    goto :goto_1

    .line 102
    :cond_4
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-virtual {p0}, Lpgo;->e()I

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    add-int/2addr v3, v2

    .line 111
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    invoke-static {v0, v3}, Lxdz;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    invoke-virtual {p1}, Lpgo;->e()I

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    add-int/2addr v5, v4

    .line 128
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 129
    .line 130
    .line 131
    move-result-object v5

    .line 132
    invoke-static {v3, v5}, Lxdz;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lxdz;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    invoke-virtual {v0, v3}, Lxdz;->l(Lxdz;)Z

    .line 137
    .line 138
    .line 139
    move-result v5

    .line 140
    if-eqz v5, :cond_5

    .line 141
    .line 142
    invoke-virtual {v0, v3}, Lxdz;->d(Lxdz;)Lxdz;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    invoke-virtual {v0}, Lxdz;->m()Z

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    if-nez v3, :cond_5

    .line 151
    .line 152
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 153
    .line 154
    invoke-virtual {v0}, Lxdz;->f()Ljava/lang/Comparable;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    check-cast v1, Ljava/lang/Integer;

    .line 159
    .line 160
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 161
    .line 162
    .line 163
    move-result v1

    .line 164
    sub-int/2addr v1, v2

    .line 165
    invoke-virtual {v0}, Lxdz;->g()Ljava/lang/Comparable;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    check-cast v3, Ljava/lang/Integer;

    .line 170
    .line 171
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 172
    .line 173
    .line 174
    move-result v3

    .line 175
    sub-int/2addr v3, v2

    .line 176
    iget-object p1, p1, Lpgo;->b:Ljava/lang/CharSequence;

    .line 177
    .line 178
    invoke-interface {p0, v1, v3}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-virtual {v0}, Lxdz;->f()Ljava/lang/Comparable;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    check-cast v1, Ljava/lang/Integer;

    .line 187
    .line 188
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    sub-int/2addr v1, v4

    .line 193
    invoke-virtual {v0}, Lxdz;->g()Ljava/lang/Comparable;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Ljava/lang/Integer;

    .line 198
    .line 199
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 200
    .line 201
    .line 202
    move-result v0

    .line 203
    sub-int/2addr v0, v4

    .line 204
    invoke-interface {p1, v1, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    goto :goto_1

    .line 213
    :cond_5
    move v0, v1

    .line 214
    :cond_6
    :goto_1
    return v0
.end method


# virtual methods
.method public final b()I
    .locals 2

    .line 1
    iget v0, p0, Lpgo;->e:I

    .line 2
    .line 3
    iget p0, p0, Lpgo;->d:I

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    add-int/2addr p0, v0

    .line 11
    return p0
.end method

.method public final c()I
    .locals 2

    .line 1
    iget v0, p0, Lpgo;->e:I

    .line 2
    .line 3
    iget p0, p0, Lpgo;->c:I

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    add-int/2addr p0, v0

    .line 11
    return p0
.end method

.method public final d()I
    .locals 1

    .line 1
    iget v0, p0, Lpgo;->d:I

    .line 2
    .line 3
    iget p0, p0, Lpgo;->c:I

    .line 4
    .line 5
    sub-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lpgo;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lpgo;

    .line 7
    .line 8
    iget-object v0, p1, Lpgo;->b:Ljava/lang/CharSequence;

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v2, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 15
    .line 16
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    iget v0, p1, Lpgo;->c:I

    .line 27
    .line 28
    iget v2, p0, Lpgo;->c:I

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget v0, p1, Lpgo;->d:I

    .line 33
    .line 34
    iget v2, p0, Lpgo;->d:I

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget v0, p1, Lpgo;->e:I

    .line 39
    .line 40
    iget v2, p0, Lpgo;->e:I

    .line 41
    .line 42
    if-ne v0, v2, :cond_0

    .line 43
    .line 44
    iget-boolean p1, p1, Lpgo;->g:Z

    .line 45
    .line 46
    iget-boolean p0, p0, Lpgo;->g:Z

    .line 47
    .line 48
    if-ne p1, p0, :cond_0

    .line 49
    .line 50
    const/4 v1, 0x1

    .line 51
    :cond_0
    return v1
.end method

.method public final f()Lpgn;
    .locals 2

    .line 1
    new-instance v0, Lpgn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget v1, p0, Lpgo;->e:I

    .line 7
    .line 8
    iput v1, v0, Lpgn;->d:I

    .line 9
    .line 10
    iget-object v1, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 11
    .line 12
    iput-object v1, v0, Lpgn;->a:Ljava/lang/CharSequence;

    .line 13
    .line 14
    iget v1, p0, Lpgo;->c:I

    .line 15
    .line 16
    iput v1, v0, Lpgn;->b:I

    .line 17
    .line 18
    iget v1, p0, Lpgo;->d:I

    .line 19
    .line 20
    iput v1, v0, Lpgn;->c:I

    .line 21
    .line 22
    iget-boolean v1, p0, Lpgo;->f:Z

    .line 23
    .line 24
    iput-boolean v1, v0, Lpgn;->e:Z

    .line 25
    .line 26
    iget-boolean p0, p0, Lpgo;->g:Z

    .line 27
    .line 28
    iput-boolean p0, v0, Lpgn;->f:Z

    .line 29
    .line 30
    return-object v0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-object v0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget v1, p0, Lpgo;->c:I

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x5

    .line 10
    new-array v2, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    aput-object v1, v2, v3

    .line 14
    .line 15
    iget v1, p0, Lpgo;->d:I

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v3, 0x2

    .line 22
    aput-object v1, v2, v3

    .line 23
    .line 24
    iget v1, p0, Lpgo;->e:I

    .line 25
    .line 26
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    const/4 v3, 0x3

    .line 31
    aput-object v1, v2, v3

    .line 32
    .line 33
    iget-boolean p0, p0, Lpgo;->g:Z

    .line 34
    .line 35
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    const/4 v1, 0x0

    .line 40
    aput-object v0, v2, v1

    .line 41
    .line 42
    const/4 v0, 0x4

    .line 43
    aput-object p0, v2, v0

    .line 44
    .line 45
    invoke-static {v2}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    return p0
.end method

.method public final k(II)Lpgo;
    .locals 7

    .line 1
    iget v0, p0, Lpgo;->d:I

    .line 2
    .line 3
    add-int/2addr p2, v0

    .line 4
    iget v1, p0, Lpgo;->c:I

    .line 5
    .line 6
    sub-int p1, v1, p1

    .line 7
    .line 8
    iget-object v2, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-static {v3, p1}, Ljava/lang/Math;->max(II)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    invoke-static {p2, v4}, Ljava/lang/Math;->min(II)I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    iget v4, p0, Lpgo;->e:I

    .line 24
    .line 25
    const/4 v5, -0x1

    .line 26
    if-eq v4, v5, :cond_0

    .line 27
    .line 28
    add-int v5, v4, p1

    .line 29
    .line 30
    :cond_0
    new-instance v4, Lpgn;

    .line 31
    .line 32
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-interface {v2, p1, p2}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    invoke-static {v6}, Lslw;->q(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    iput-object v6, v4, Lpgn;->a:Ljava/lang/CharSequence;

    .line 44
    .line 45
    sub-int/2addr v1, p1

    .line 46
    iput v1, v4, Lpgn;->b:I

    .line 47
    .line 48
    sub-int/2addr v0, p1

    .line 49
    iput v0, v4, Lpgn;->c:I

    .line 50
    .line 51
    iput v5, v4, Lpgn;->d:I

    .line 52
    .line 53
    iget-boolean p1, p0, Lpgo;->f:Z

    .line 54
    .line 55
    iput-boolean p1, v4, Lpgn;->e:Z

    .line 56
    .line 57
    iget-boolean p0, p0, Lpgo;->g:Z

    .line 58
    .line 59
    const/4 p1, 0x1

    .line 60
    if-nez p0, :cond_1

    .line 61
    .line 62
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-ge p2, p0, :cond_2

    .line 67
    .line 68
    :cond_1
    move v3, p1

    .line 69
    :cond_2
    iput-boolean v3, v4, Lpgn;->f:Z

    .line 70
    .line 71
    new-instance p0, Lpgo;

    .line 72
    .line 73
    invoke-direct {p0, v4}, Lpgo;-><init>(Lpgn;)V

    .line 74
    .line 75
    .line 76
    return-object p0
.end method

.method public final l(II)Lpgo;
    .locals 1

    .line 1
    invoke-virtual {p0, p1, p2}, Lpgo;->k(II)Lpgo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lpgo;->f()Lpgn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x0

    .line 10
    iput v0, p0, Lpgn;->b:I

    .line 11
    .line 12
    add-int/2addr p1, p2

    .line 13
    iput p1, p0, Lpgn;->c:I

    .line 14
    .line 15
    new-instance p1, Lpgo;

    .line 16
    .line 17
    invoke-direct {p1, p0}, Lpgo;-><init>(Lpgn;)V

    .line 18
    .line 19
    .line 20
    return-object p1
.end method

.method public final m()Ljava/lang/CharSequence;
    .locals 2

    .line 1
    iget-object v0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget v1, p0, Lpgo;->c:I

    .line 4
    .line 5
    iget p0, p0, Lpgo;->d:I

    .line 6
    .line 7
    invoke-interface {v0, v1, p0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final n()Ljava/lang/CharSequence;
    .locals 2

    .line 1
    iget-object v0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget p0, p0, Lpgo;->d:I

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-interface {v0, p0, v1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final o()Ljava/lang/CharSequence;
    .locals 2

    .line 1
    iget v0, p0, Lpgo;->c:I

    .line 2
    .line 3
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {p0, v1, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final p()Z
    .locals 1

    .line 1
    iget v0, p0, Lpgo;->c:I

    .line 2
    .line 3
    iget p0, p0, Lpgo;->d:I

    .line 4
    .line 5
    if-ge v0, p0, :cond_0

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

.method public final q()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
